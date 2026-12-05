package com.example.musicplayer.audio

import android.content.Context
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import org.json.JSONArray
import org.json.JSONObject
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.math.tanh

enum class EqUiMode {
    GRAPHIC,
    PARAMETRIC
}

enum class AudioOutputKind(val title: String, val shortLabel: String) {
    SPEAKER("Динамик", "Динамик"),
    WIRED("Проводные", "3.5mm"),
    BLUETOOTH("Bluetooth", "BT"),
    USB_DAC("USB-ЦАП", "USB")
}

enum class EqFilterType(val title: String, val shortLabel: String, val usesGain: Boolean) {
    PEAKING("Пиковый (Bell)", "Peak", true),
    LOW_SHELF("Низкий шельф", "LowShelf", true),
    HIGH_SHELF("Высокий шельф", "HighShelf", true),
    TILT("Наклон (Tilt)", "Tilt", true),
    HIGH_PASS("ФВЧ (срез низа)", "HPF", false),
    LOW_PASS("ФНЧ (срез верха)", "LPF", false),
    BAND_PASS("Полосовой (BPF)", "BPF", false),
    NOTCH("Режекторный", "Notch", false)
}

data class ParametricBand(
    val index: Int,
    val freqHz: Float,
    val gainDb: Float,
    val q: Float,
    val filterType: EqFilterType,
    val enabled: Boolean = true
)

data class ParametricPreset(
    val name: String,
    val preampDb: Float,
    val bands: List<ParametricBand>,
    val isCustom: Boolean = false
)

internal data class BiquadCoeffs(
    val b0: Double,
    val b1: Double,
    val b2: Double,
    val a1: Double,
    val a2: Double,
    val isIdentity: Boolean
)

internal data class ParametricSnapshot(
    val version: Int,
    val enabled: Boolean,
    val preampLinear: Double,
    val bands: List<ParametricBand>,
    val channelBalance: Float = 0f,
    val stereoWidth: Float = 1f,
    val monoAudio: Boolean = false,
    val volumeNormalization: Boolean = false,
    /** 0..1: сила «лампового» мягкого ограничения (сатурация) поверх готового сигнала. */
    val saturationAmount: Double = 0.0,
    /** 0..1: кроссфид для наушников — подмешивание канала в канал через ФНЧ. */
    val crossfeedAmount: Double = 0.0,
    /** Быстрый тон: бас/середина/верха, дБ. Применяются как 3 доп. секции поверх полос. */
    val bassDb: Float = 0f,
    val midDb: Float = 0f,
    val trebleDb: Float = 0f,
    /** True-peak / safety limiter (-0.35 dBFS soft knee). */
    val limiterEnabled: Boolean = true,
    /** 0..1: тонкомпенсация малых громкостей (ISO-226 style). */
    val loudnessContourAmount: Double = 0.0,
    /** >=0: прослушивание одной полосы в режиме Solo (только мониторинг). */
    val soloBandIndex: Int = -1,
    /** 10-полосный DSP графический эквалайзер (если включён вместо системного 5-полосного). */
    val graphic10Active: Boolean = false,
    val graphic10Gains: List<Float> = emptyList()
)

object ParametricEqController {
    private const val PREFS_NAME = "music_player_prefs"
    private const val KEY_ENABLED = "peq_enabled"
    private const val KEY_UI_MODE = "peq_ui_mode"
    private const val KEY_PREAMP = "peq_preamp_db"
    private const val KEY_PRESET = "peq_preset_name"
    private const val KEY_BANDS = "peq_bands_v2"
    private const val KEY_BANDS_V1 = "peq_bands_v1"
    private const val KEY_USER_PRESETS = "peq_user_presets_v1"
    private const val KEY_AUTO_GAIN = "peq_auto_gain"
    private const val KEY_MAX_GAIN = "peq_max_gain_db"
    private const val KEY_MAX_BANDS = "peq_max_bands"
    private const val KEY_SATURATION = "dsp_saturation"
    private const val KEY_CROSSFEED = "dsp_crossfeed"
    private const val KEY_BALANCE = "dsp_channel_balance"
    private const val KEY_STEREO_WIDTH = "dsp_stereo_width"
    private const val KEY_MONO = "dsp_mono_audio"
    private const val KEY_NORM = "dsp_volume_normalization"
    private const val KEY_BASS_DB = "dsp_bass_db"
    private const val KEY_MID_DB = "dsp_mid_db"
    private const val KEY_TREBLE_DB = "dsp_treble_db"
    private const val KEY_LIMITER = "dsp_limiter_enabled"
    private const val KEY_LOUDNESS_CONTOUR = "dsp_loudness_contour"
    private const val KEY_GRAPHIC10_ACTIVE = "dsp_graphic10_active"
    private const val KEY_GRAPHIC10_GAINS = "dsp_graphic10_gains_v1"
    private const val KEY_DEVICE_AUTO_PROFILE = "peq_device_auto_profile"
    private const val KEY_DEVICE_BINDINGS = "peq_device_bindings_v1"

    const val MIN_BANDS = 2
    const val HARD_MAX_BANDS = 16
    const val HARD_MAX_GAIN_DB = 15f
    const val MIN_Q = 0.25f
    const val MAX_Q = 12.0f

    val GRAPHIC_10_FREQS_HZ: FloatArray = floatArrayOf(
        31f, 62f, 125f, 250f, 500f, 1000f, 2000f, 4000f, 8000f, 16000f
    )

    /** Наименьшая допустимая граница усиления полосы (дБ). */
    const val MIN_GAIN_DB = 3f

    var enabled by mutableStateOf(false)
        private set

    var uiMode by mutableStateOf(EqUiMode.GRAPHIC)
        private set

    var preampDb by mutableFloatStateOf(0f)
        private set

    var selectedPresetName by mutableStateOf("Ровная (Flat)")
        private set

    var bands by mutableStateOf(defaultBands())
        private set

    var userPresets by mutableStateOf<List<ParametricPreset>>(emptyList())
        private set

    var channelBalance by mutableFloatStateOf(0f)
        private set

    var stereoWidth by mutableFloatStateOf(1f)
        private set

    var monoAudio by mutableStateOf(false)
        private set

    var volumeNormalization by mutableStateOf(false)
        private set

    /** Автоматически подрезает преамп, чтобы кривая не клипповала. */
    var autoGain by mutableStateOf(true)
        private set

    /** Максимальное усиление/ослабление одной полосы, дБ. */
    var maxGainDb by mutableFloatStateOf(12f)
        private set

    /** Сколько полос разрешено держать в параметрическом режиме. */
    var maxBands by mutableIntStateOf(10)
        private set

    /** «Ламповая» сатурация: 0..100. */
    var saturation by mutableIntStateOf(0)
        private set

    /** Кроссфид для наушников: 0..100. */
    var crossfeed by mutableIntStateOf(0)
        private set

    /** Быстрый тон (Бас / Середина / Верха), дБ: -12..+12. */
    var bassDb by mutableFloatStateOf(0f)
        private set
    var midDb by mutableFloatStateOf(0f)
        private set
    var trebleDb by mutableFloatStateOf(0f)
        private set

    /** True-peak safety limiter (-0.35 dBFS). */
    var limiterEnabled by mutableStateOf(true)
        private set

    /** Тонкомпенсация ISO-226 (0..100%). */
    var loudnessContour by mutableIntStateOf(0)
        private set

    /** Индекс прослушиваемой полосы в Solo (-1 = выкл, не сохраняется на диск). */
    var soloBandIndex by mutableIntStateOf(-1)
        private set

    /** 10-полосный DSP графический режим (31..16k Гц). */
    var graphic10Active by mutableStateOf(false)
        private set
    var graphic10Gains by mutableStateOf(List(GRAPHIC_10_FREQS_HZ.size) { 0f })
        private set

    /** Авто-профиль под текущее устройство вывода. */
    var deviceAutoProfileEnabled by mutableStateOf(false)
        private set
    var currentOutputKind by mutableStateOf(AudioOutputKind.SPEAKER)
        private set
    var deviceBindings by mutableStateOf<Map<AudioOutputKind, String>>(emptyMap())
        private set

    var revision by mutableIntStateOf(0)
        private set

    @Volatile
    private var loaded = false

    /** Троттлинг сохранения на диск во время перетаскивания полос (иначе дёргается). */
    private var lastSaveMs = 0L
    private var lastHeadroomMs = 0L

    @Volatile
    internal var snapshot = ParametricSnapshot(
        version = 0,
        enabled = false,
        preampLinear = 1.0,
        bands = defaultBands()
    )
        private set

    val builtInPresets: List<ParametricPreset> = listOf(
        ParametricPreset(
            name = "Ровная (Flat)",
            preampDb = 0f,
            bands = defaultBands()
        ),
        ParametricPreset(
            name = "Harman АЧХ",
            preampDb = -3.0f,
            bands = listOf(
                ParametricBand(0, 45f, 3.5f, 0.71f, EqFilterType.LOW_SHELF, true),
                ParametricBand(1, 105f, 2.0f, 1.0f, EqFilterType.PEAKING, true),
                ParametricBand(2, 240f, -1.5f, 1.15f, EqFilterType.PEAKING, true),
                ParametricBand(3, 800f, -0.5f, 1.2f, EqFilterType.PEAKING, true),
                ParametricBand(4, 1800f, 1.0f, 1.3f, EqFilterType.PEAKING, true),
                ParametricBand(5, 3400f, 3.0f, 1.5f, EqFilterType.PEAKING, true),
                ParametricBand(6, 7000f, -1.5f, 2.2f, EqFilterType.PEAKING, true),
                ParametricBand(7, 12000f, 2.0f, 0.71f, EqFilterType.HIGH_SHELF, true)
            )
        ),
        ParametricPreset(
            name = "Глубокий саб-бас",
            preampDb = -4.5f,
            bands = listOf(
                ParametricBand(0, 24f, 0f, 0.71f, EqFilterType.HIGH_PASS, true),
                ParametricBand(1, 55f, 5.5f, 0.75f, EqFilterType.LOW_SHELF, true),
                ParametricBand(2, 130f, 2.5f, 1.1f, EqFilterType.PEAKING, true),
                ParametricBand(3, 350f, -1.8f, 1.3f, EqFilterType.PEAKING, true),
                ParametricBand(4, 1000f, 0f, 1.2f, EqFilterType.PEAKING, true),
                ParametricBand(5, 2800f, 1.5f, 1.4f, EqFilterType.PEAKING, true),
                ParametricBand(6, 6500f, 0.5f, 1.6f, EqFilterType.PEAKING, true),
                ParametricBand(7, 12000f, 2.0f, 0.71f, EqFilterType.HIGH_SHELF, true)
            )
        ),
        ParametricPreset(
            name = "Вокал и детали",
            preampDb = -2.5f,
            bands = listOf(
                ParametricBand(0, 40f, -1.5f, 0.71f, EqFilterType.LOW_SHELF, true),
                ParametricBand(1, 120f, -1.0f, 1.1f, EqFilterType.PEAKING, true),
                ParametricBand(2, 260f, -1.5f, 1.2f, EqFilterType.PEAKING, true),
                ParametricBand(3, 1400f, 2.5f, 1.25f, EqFilterType.PEAKING, true),
                ParametricBand(4, 3400f, 3.5f, 1.45f, EqFilterType.PEAKING, true),
                ParametricBand(5, 5800f, 1.5f, 1.6f, EqFilterType.PEAKING, true),
                ParametricBand(6, 8500f, 1.0f, 1.8f, EqFilterType.PEAKING, true),
                ParametricBand(7, 13500f, 2.5f, 0.71f, EqFilterType.HIGH_SHELF, true)
            )
        ),
        ParametricPreset(
            name = "Тёплый винил",
            preampDb = -2.5f,
            bands = listOf(
                ParametricBand(0, 50f, 2.5f, 0.65f, EqFilterType.LOW_SHELF, true),
                ParametricBand(1, 140f, 2.0f, 0.9f, EqFilterType.PEAKING, true),
                ParametricBand(2, 340f, 1.5f, 1.0f, EqFilterType.PEAKING, true),
                ParametricBand(3, 1100f, 0.5f, 1.2f, EqFilterType.PEAKING, true),
                ParametricBand(4, 3200f, -1.5f, 1.3f, EqFilterType.PEAKING, true),
                ParametricBand(5, 6200f, -2.5f, 1.5f, EqFilterType.PEAKING, true),
                ParametricBand(6, 10000f, -3.0f, 1.4f, EqFilterType.PEAKING, true),
                ParametricBand(7, 15000f, -3.5f, 0.71f, EqFilterType.HIGH_SHELF, true)
            )
        ),
        ParametricPreset(
            name = "V-Shape Hi-Fi",
            preampDb = -4.0f,
            bands = listOf(
                ParametricBand(0, 55f, 4.5f, 0.71f, EqFilterType.LOW_SHELF, true),
                ParametricBand(1, 130f, 2.0f, 1.1f, EqFilterType.PEAKING, true),
                ParametricBand(2, 420f, -2.0f, 1.1f, EqFilterType.PEAKING, true),
                ParametricBand(3, 1100f, -2.5f, 1.0f, EqFilterType.PEAKING, true),
                ParametricBand(4, 2800f, 1.5f, 1.4f, EqFilterType.PEAKING, true),
                ParametricBand(5, 5500f, 2.5f, 1.5f, EqFilterType.PEAKING, true),
                ParametricBand(6, 9000f, 3.5f, 1.6f, EqFilterType.PEAKING, true),
                ParametricBand(7, 14000f, 4.0f, 0.71f, EqFilterType.HIGH_SHELF, true)
            )
        ),
        ParametricPreset(
            name = "Электроника / EDM",
            preampDb = -4.0f,
            bands = listOf(
                ParametricBand(0, 26f, 0f, 0.71f, EqFilterType.HIGH_PASS, true),
                ParametricBand(1, 52f, 5.0f, 0.75f, EqFilterType.LOW_SHELF, true),
                ParametricBand(2, 110f, 3.0f, 1.3f, EqFilterType.PEAKING, true),
                ParametricBand(3, 380f, -2.0f, 1.2f, EqFilterType.PEAKING, true),
                ParametricBand(4, 1500f, 0.5f, 1.4f, EqFilterType.PEAKING, true),
                ParametricBand(5, 4200f, 2.5f, 1.5f, EqFilterType.PEAKING, true),
                ParametricBand(6, 8500f, 3.0f, 1.5f, EqFilterType.PEAKING, true),
                ParametricBand(7, 14000f, 3.5f, 0.71f, EqFilterType.HIGH_SHELF, true)
            )
        ),
        ParametricPreset(
            name = "Рок и металл",
            preampDb = -3.5f,
            bands = listOf(
                ParametricBand(0, 65f, 3.5f, 0.75f, EqFilterType.LOW_SHELF, true),
                ParametricBand(1, 140f, 1.5f, 1.2f, EqFilterType.PEAKING, true),
                ParametricBand(2, 400f, -2.5f, 1.3f, EqFilterType.PEAKING, true),
                ParametricBand(3, 950f, -1.0f, 1.4f, EqFilterType.PEAKING, true),
                ParametricBand(4, 2400f, 3.0f, 1.5f, EqFilterType.PEAKING, true),
                ParametricBand(5, 4800f, 2.0f, 1.7f, EqFilterType.PEAKING, true),
                ParametricBand(6, 7500f, -1.0f, 2.5f, EqFilterType.PEAKING, true),
                ParametricBand(7, 12000f, 2.5f, 0.71f, EqFilterType.HIGH_SHELF, true)
            )
        ),
        ParametricPreset(
            name = "Ночной / Мягкий",
            preampDb = -2.5f,
            bands = listOf(
                ParametricBand(0, 60f, 3.5f, 0.65f, EqFilterType.LOW_SHELF, true),
                ParametricBand(1, 150f, 1.5f, 1.0f, EqFilterType.PEAKING, true),
                ParametricBand(2, 500f, -0.5f, 1.2f, EqFilterType.PEAKING, true),
                ParametricBand(3, 1800f, 0.5f, 1.3f, EqFilterType.PEAKING, true),
                ParametricBand(4, 4200f, -1.5f, 1.4f, EqFilterType.PEAKING, true),
                ParametricBand(5, 7000f, -2.5f, 1.5f, EqFilterType.PEAKING, true),
                ParametricBand(6, 11000f, 1.0f, 0.8f, EqFilterType.HIGH_SHELF, true),
                ParametricBand(7, 16500f, 0f, 0.71f, EqFilterType.LOW_PASS, true)
            )
        ),
        ParametricPreset(
            name = "Хип-хоп",
            preampDb = -4.0f,
            bands = listOf(
                ParametricBand(0, 55f, 5.0f, 0.7f, EqFilterType.LOW_SHELF, true),
                ParametricBand(1, 120f, 2.5f, 1.2f, EqFilterType.PEAKING, true),
                ParametricBand(2, 320f, -1.5f, 1.3f, EqFilterType.PEAKING, true),
                ParametricBand(3, 900f, -1.0f, 1.4f, EqFilterType.PEAKING, true),
                ParametricBand(4, 2200f, 1.0f, 1.5f, EqFilterType.PEAKING, true),
                ParametricBand(5, 4200f, 1.5f, 1.6f, EqFilterType.PEAKING, true),
                ParametricBand(6, 7500f, 2.0f, 1.6f, EqFilterType.PEAKING, true),
                ParametricBand(7, 14000f, 2.5f, 0.71f, EqFilterType.HIGH_SHELF, true)
            )
        ),
        ParametricPreset(
            name = "Классика",
            preampDb = -2.0f,
            bands = listOf(
                ParametricBand(0, 45f, 1.0f, 0.71f, EqFilterType.LOW_SHELF, true),
                ParametricBand(1, 110f, 0.5f, 1.2f, EqFilterType.PEAKING, true),
                ParametricBand(2, 280f, -0.5f, 1.3f, EqFilterType.PEAKING, true),
                ParametricBand(3, 750f, -1.0f, 1.4f, EqFilterType.PEAKING, true),
                ParametricBand(4, 1600f, 1.0f, 1.5f, EqFilterType.PEAKING, true),
                ParametricBand(5, 3600f, 1.5f, 1.5f, EqFilterType.PEAKING, true),
                ParametricBand(6, 6800f, 2.0f, 1.6f, EqFilterType.PEAKING, true),
                ParametricBand(7, 13500f, 2.0f, 0.71f, EqFilterType.HIGH_SHELF, true)
            )
        ),
        ParametricPreset(
            name = "Акустика",
            preampDb = -2.0f,
            bands = listOf(
                ParametricBand(0, 60f, 1.5f, 0.7f, EqFilterType.LOW_SHELF, true),
                ParametricBand(1, 150f, 1.0f, 1.1f, EqFilterType.PEAKING, true),
                ParametricBand(2, 380f, -1.0f, 1.3f, EqFilterType.PEAKING, true),
                ParametricBand(3, 1000f, 0.5f, 1.4f, EqFilterType.PEAKING, true),
                ParametricBand(4, 2400f, 2.0f, 1.5f, EqFilterType.PEAKING, true),
                ParametricBand(5, 4600f, 2.5f, 1.6f, EqFilterType.PEAKING, true),
                ParametricBand(6, 8000f, 1.5f, 1.7f, EqFilterType.PEAKING, true),
                ParametricBand(7, 15000f, 1.0f, 0.71f, EqFilterType.HIGH_SHELF, true)
            )
        ),
        ParametricPreset(
            name = "Студийный контроль",
            preampDb = -1.5f,
            bands = listOf(
                ParametricBand(0, 28f, 0f, 0.71f, EqFilterType.HIGH_PASS, true),
                ParametricBand(1, 80f, 0.5f, 1.2f, EqFilterType.PEAKING, true),
                ParametricBand(2, 220f, -1.0f, 1.5f, EqFilterType.PEAKING, true),
                ParametricBand(3, 650f, 0f, 1.4f, EqFilterType.PEAKING, true),
                ParametricBand(4, 2200f, 1.0f, 1.6f, EqFilterType.PEAKING, true),
                ParametricBand(5, 4800f, 0.5f, 1.6f, EqFilterType.PEAKING, true),
                ParametricBand(6, 8200f, -1.0f, 2.8f, EqFilterType.PEAKING, true),
                ParametricBand(7, 13000f, 1.5f, 0.71f, EqFilterType.HIGH_SHELF, true)
            )
        ),
        ParametricPreset(
            name = "Метал",
            preampDb = -4.0f,
            bands = listOf(
                ParametricBand(0, 60f, 3.0f, 0.75f, EqFilterType.LOW_SHELF, true),
                ParametricBand(1, 150f, 1.0f, 1.3f, EqFilterType.PEAKING, true),
                ParametricBand(2, 350f, -3.0f, 1.4f, EqFilterType.PEAKING, true),
                ParametricBand(3, 900f, -1.5f, 1.5f, EqFilterType.PEAKING, true),
                ParametricBand(4, 2600f, 3.5f, 1.6f, EqFilterType.PEAKING, true),
                ParametricBand(5, 5200f, 2.5f, 1.7f, EqFilterType.PEAKING, true),
                ParametricBand(6, 7800f, -1.5f, 2.6f, EqFilterType.PEAKING, true),
                ParametricBand(7, 12500f, 2.0f, 0.71f, EqFilterType.HIGH_SHELF, true)
            )
        ),
        ParametricPreset(
            name = "Ло-фай / Винтаж",
            preampDb = -2.0f,
            bands = listOf(
                ParametricBand(0, 70f, 2.0f, 0.65f, EqFilterType.LOW_SHELF, true),
                ParametricBand(1, 170f, 1.5f, 1.0f, EqFilterType.PEAKING, true),
                ParametricBand(2, 420f, 1.0f, 1.1f, EqFilterType.PEAKING, true),
                ParametricBand(3, 1200f, 0f, 1.2f, EqFilterType.PEAKING, true),
                ParametricBand(4, 3200f, -1.0f, 1.3f, EqFilterType.PEAKING, true),
                ParametricBand(5, 6000f, -2.5f, 1.4f, EqFilterType.PEAKING, true),
                ParametricBand(6, 9500f, -1.0f, 0.8f, EqFilterType.HIGH_SHELF, true),
                ParametricBand(7, 15000f, -2.0f, 0.71f, EqFilterType.LOW_PASS, true)
            )
        ),
        ParametricPreset(
            name = "Джаз и блюз",
            preampDb = -2.0f,
            bands = listOf(
                ParametricBand(0, 55f, 2.0f, 0.7f, EqFilterType.LOW_SHELF, true),
                ParametricBand(1, 130f, 1.0f, 1.1f, EqFilterType.PEAKING, true),
                ParametricBand(2, 340f, -0.5f, 1.2f, EqFilterType.PEAKING, true),
                ParametricBand(3, 950f, 0.5f, 1.3f, EqFilterType.PEAKING, true),
                ParametricBand(4, 2100f, 1.5f, 1.4f, EqFilterType.PEAKING, true),
                ParametricBand(5, 4200f, 1.0f, 1.5f, EqFilterType.PEAKING, true),
                ParametricBand(6, 7600f, 1.5f, 1.6f, EqFilterType.PEAKING, true),
                ParametricBand(7, 14000f, 1.5f, 0.71f, EqFilterType.HIGH_SHELF, true)
            )
        ),
        ParametricPreset(
            name = "Пианино",
            preampDb = -1.5f,
            bands = listOf(
                ParametricBand(0, 45f, 1.5f, 0.71f, EqFilterType.LOW_SHELF, true),
                ParametricBand(1, 110f, 0.5f, 1.2f, EqFilterType.PEAKING, true),
                ParametricBand(2, 280f, -1.0f, 1.3f, EqFilterType.PEAKING, true),
                ParametricBand(3, 800f, -0.5f, 1.4f, EqFilterType.PEAKING, true),
                ParametricBand(4, 1900f, 1.5f, 1.5f, EqFilterType.PEAKING, true),
                ParametricBand(5, 4200f, 2.0f, 1.5f, EqFilterType.PEAKING, true),
                ParametricBand(6, 7200f, 1.0f, 1.7f, EqFilterType.PEAKING, true),
                ParametricBand(7, 13000f, 1.0f, 0.71f, EqFilterType.HIGH_SHELF, true)
            )
        ),
        ParametricPreset(
            name = "Кино / Объём",
            preampDb = -3.0f,
            bands = listOf(
                ParametricBand(0, 40f, 4.0f, 0.7f, EqFilterType.LOW_SHELF, true),
                ParametricBand(1, 100f, 2.0f, 1.2f, EqFilterType.PEAKING, true),
                ParametricBand(2, 300f, -1.0f, 1.2f, EqFilterType.PEAKING, true),
                ParametricBand(3, 1200f, 1.0f, 1.3f, EqFilterType.PEAKING, true),
                ParametricBand(4, 3000f, 1.5f, 1.4f, EqFilterType.PEAKING, true),
                ParametricBand(5, 5500f, 2.0f, 1.5f, EqFilterType.PEAKING, true),
                ParametricBand(6, 9000f, 2.5f, 1.6f, EqFilterType.PEAKING, true),
                ParametricBand(7, 15000f, 2.0f, 0.71f, EqFilterType.HIGH_SHELF, true)
            )
        ),
        ParametricPreset(
            name = "Авто",
            preampDb = -3.5f,
            bands = listOf(
                ParametricBand(0, 50f, 4.5f, 0.7f, EqFilterType.LOW_SHELF, true),
                ParametricBand(1, 130f, 1.5f, 1.2f, EqFilterType.PEAKING, true),
                ParametricBand(2, 380f, -2.0f, 1.3f, EqFilterType.PEAKING, true),
                ParametricBand(3, 1100f, 0f, 1.4f, EqFilterType.PEAKING, true),
                ParametricBand(4, 2800f, 2.5f, 1.5f, EqFilterType.PEAKING, true),
                ParametricBand(5, 6000f, 1.5f, 1.6f, EqFilterType.PEAKING, true),
                ParametricBand(6, 10000f, 1.0f, 0.8f, EqFilterType.HIGH_SHELF, true),
                ParametricBand(7, 16500f, 0f, 0.71f, EqFilterType.LOW_PASS, true)
            )
        ),
        ParametricPreset(
            name = "BT-колонка",
            preampDb = -2.5f,
            bands = listOf(
                ParametricBand(0, 80f, 4.0f, 0.7f, EqFilterType.LOW_SHELF, true),
                ParametricBand(1, 200f, 2.0f, 1.1f, EqFilterType.PEAKING, true),
                ParametricBand(2, 500f, -0.5f, 1.2f, EqFilterType.PEAKING, true),
                ParametricBand(3, 1500f, 1.5f, 1.3f, EqFilterType.PEAKING, true),
                ParametricBand(4, 3600f, 3.0f, 1.4f, EqFilterType.PEAKING, true),
                ParametricBand(5, 7000f, 2.0f, 1.5f, EqFilterType.PEAKING, true),
                ParametricBand(6, 11000f, -1.0f, 1.8f, EqFilterType.PEAKING, true),
                ParametricBand(7, 16000f, -1.5f, 0.71f, EqFilterType.LOW_PASS, true)
            )
        ),
        ParametricPreset(
            name = "Эмбиент / Медитация",
            preampDb = -2.0f,
            bands = listOf(
                ParametricBand(0, 60f, 2.5f, 0.65f, EqFilterType.LOW_SHELF, true),
                ParametricBand(1, 160f, 1.0f, 1.0f, EqFilterType.PEAKING, true),
                ParametricBand(2, 450f, 0.5f, 1.1f, EqFilterType.PEAKING, true),
                ParametricBand(3, 1300f, 0f, 1.2f, EqFilterType.PEAKING, true),
                ParametricBand(4, 3200f, -0.5f, 1.3f, EqFilterType.PEAKING, true),
                ParametricBand(5, 6000f, -1.0f, 1.4f, EqFilterType.PEAKING, true),
                ParametricBand(6, 10000f, 1.0f, 0.8f, EqFilterType.HIGH_SHELF, true),
                ParametricBand(7, 15500f, 0.5f, 0.71f, EqFilterType.HIGH_SHELF, true)
            )
        ),
        ParametricPreset(
            name = "Вечеринка",
            preampDb = -5.0f,
            bands = listOf(
                ParametricBand(0, 45f, 6.0f, 0.7f, EqFilterType.LOW_SHELF, true),
                ParametricBand(1, 110f, 3.0f, 1.2f, EqFilterType.PEAKING, true),
                ParametricBand(2, 380f, -2.5f, 1.3f, EqFilterType.PEAKING, true),
                ParametricBand(3, 1400f, 0.5f, 1.4f, EqFilterType.PEAKING, true),
                ParametricBand(4, 3600f, 2.5f, 1.5f, EqFilterType.PEAKING, true),
                ParametricBand(5, 6800f, 3.5f, 1.5f, EqFilterType.PEAKING, true),
                ParametricBand(6, 10500f, 3.0f, 1.6f, EqFilterType.PEAKING, true),
                ParametricBand(7, 15000f, 3.5f, 0.71f, EqFilterType.HIGH_SHELF, true)
            )
        )
    )

    fun defaultBands(): List<ParametricBand> = listOf(
        ParametricBand(0, 35f, 0f, 0.71f, EqFilterType.LOW_SHELF, true),
        ParametricBand(1, 80f, 0f, 1.2f, EqFilterType.PEAKING, true),
        ParametricBand(2, 180f, 0f, 1.3f, EqFilterType.PEAKING, true),
        ParametricBand(3, 500f, 0f, 1.4f, EqFilterType.PEAKING, true),
        ParametricBand(4, 1400f, 0f, 1.4f, EqFilterType.PEAKING, true),
        ParametricBand(5, 3400f, 0f, 1.5f, EqFilterType.PEAKING, true),
        ParametricBand(6, 7500f, 0f, 1.6f, EqFilterType.PEAKING, true),
        ParametricBand(7, 13500f, 0f, 0.71f, EqFilterType.HIGH_SHELF, true)
    )

    fun ensureLoaded(context: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            enabled = prefs.getBoolean(KEY_ENABLED, false)
            uiMode = runCatching {
                EqUiMode.valueOf(prefs.getString(KEY_UI_MODE, EqUiMode.GRAPHIC.name) ?: EqUiMode.GRAPHIC.name)
            }.getOrDefault(EqUiMode.GRAPHIC)
            preampDb = prefs.getFloat(KEY_PREAMP, 0f).coerceIn(-12f, 6f)
            selectedPresetName = prefs.getString(KEY_PRESET, "Ровная (Flat)") ?: "Ровная (Flat)"
            val serialized = prefs.getString(KEY_BANDS, null) ?: prefs.getString(KEY_BANDS_V1, null)
            bands = parseBands(serialized) ?: defaultBands()
            userPresets = parseUserPresets(prefs.getString(KEY_USER_PRESETS, null))
            channelBalance = prefs.getFloat(KEY_BALANCE, 0f).coerceIn(-1f, 1f)
            stereoWidth = prefs.getFloat(KEY_STEREO_WIDTH, 1f).coerceIn(0f, 1.8f)
            monoAudio = prefs.getBoolean(KEY_MONO, false)
            volumeNormalization = prefs.getBoolean(KEY_NORM, false)
            autoGain = prefs.getBoolean(KEY_AUTO_GAIN, true)
            maxGainDb = prefs.getFloat(KEY_MAX_GAIN, 12f).coerceIn(MIN_GAIN_DB, HARD_MAX_GAIN_DB)
            maxBands = prefs.getInt(KEY_MAX_BANDS, 10).coerceIn(MIN_BANDS, HARD_MAX_BANDS)
            saturation = prefs.getInt(KEY_SATURATION, 0).coerceIn(0, 100)
            crossfeed = prefs.getInt(KEY_CROSSFEED, 0).coerceIn(0, 100)
            bassDb = prefs.getFloat(KEY_BASS_DB, 0f).coerceIn(-12f, 12f)
            midDb = prefs.getFloat(KEY_MID_DB, 0f).coerceIn(-12f, 12f)
            trebleDb = prefs.getFloat(KEY_TREBLE_DB, 0f).coerceIn(-12f, 12f)
            limiterEnabled = prefs.getBoolean(KEY_LIMITER, true)
            loudnessContour = prefs.getInt(KEY_LOUDNESS_CONTOUR, 0).coerceIn(0, 100)
            graphic10Active = prefs.getBoolean(KEY_GRAPHIC10_ACTIVE, false)
            graphic10Gains = parseFloatList(prefs.getString(KEY_GRAPHIC10_GAINS, null), GRAPHIC_10_FREQS_HZ.size)
            deviceAutoProfileEnabled = prefs.getBoolean(KEY_DEVICE_AUTO_PROFILE, false)
            deviceBindings = parseDeviceBindings(prefs.getString(KEY_DEVICE_BINDINGS, null))
            currentOutputKind = detectOutputKind(context)
            loaded = true
            publishSnapshot()
        }
    }

    fun setChannelBalance(context: Context, balance: Float) {
        ensureLoaded(context)
        channelBalance = balance.coerceIn(-1f, 1f)
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putFloat(KEY_BALANCE, channelBalance).apply()
        publishSnapshot()
    }

    fun setStereoWidth(context: Context, width: Float) {
        ensureLoaded(context)
        stereoWidth = width.coerceIn(0f, 1.8f)
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putFloat(KEY_STEREO_WIDTH, stereoWidth).apply()
        publishSnapshot()
    }

    fun setMonoAudio(context: Context, mono: Boolean) {
        ensureLoaded(context)
        monoAudio = mono
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_MONO, mono).apply()
        publishSnapshot()
    }

    fun setVolumeNormalization(context: Context, enabled: Boolean) {
        ensureLoaded(context)
        volumeNormalization = enabled
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_NORM, enabled).apply()
        publishSnapshot()
    }

    fun resetAudioStage(context: Context) {
        ensureLoaded(context)
        channelBalance = 0f
        stereoWidth = 1f
        monoAudio = false
        saturation = 0
        crossfeed = 0
        loudnessContour = 0
        bassDb = 0f
        midDb = 0f
        trebleDb = 0f
        soloBandIndex = -1
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putFloat(KEY_BALANCE, 0f)
            .putFloat(KEY_STEREO_WIDTH, 1f)
            .putBoolean(KEY_MONO, false)
            .putInt(KEY_SATURATION, 0)
            .putInt(KEY_CROSSFEED, 0)
            .putInt(KEY_LOUDNESS_CONTOUR, 0)
            .putFloat(KEY_BASS_DB, 0f)
            .putFloat(KEY_MID_DB, 0f)
            .putFloat(KEY_TREBLE_DB, 0f)
            .apply()
        publishSnapshot()
    }

    fun setLimiterEnabled(context: Context, enabled: Boolean) {
        ensureLoaded(context)
        limiterEnabled = enabled
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_LIMITER, enabled).apply()
        publishSnapshot()
    }

    fun setLoudnessContour(context: Context, percent: Int) {
        ensureLoaded(context)
        loudnessContour = percent.coerceIn(0, 100)
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putInt(KEY_LOUDNESS_CONTOUR, loudnessContour).apply()
        publishSnapshot()
    }

    fun setSoloBand(bandIndex: Int) {
        soloBandIndex = if (bandIndex == soloBandIndex) -1 else bandIndex
        publishSnapshot()
    }

    fun clearSoloBand() {
        if (soloBandIndex != -1) {
            soloBandIndex = -1
            publishSnapshot()
        }
    }

    /** Включает/выключает 10-полосный DSP графический эквалайзер. */
    fun setGraphic10Active(context: Context, active: Boolean) {
        ensureLoaded(context)
        graphic10Active = active
        if (active && AudioEffectsController.eqEnabled) {
            AudioEffectsController.setEqEnabled(context, false)
        }
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_GRAPHIC10_ACTIVE, active).apply()
        publishSnapshot()
    }

    fun setGraphic10Band(context: Context, index: Int, db: Float) {
        ensureLoaded(context)
        if (index !in graphic10Gains.indices) return
        val clamped = ((db.coerceIn(-12f, 12f)) * 2f).roundToInt() / 2f
        val next = graphic10Gains.toMutableList()
        next[index] = clamped
        graphic10Gains = next
        if (!graphic10Active) {
            graphic10Active = true
            if (AudioEffectsController.eqEnabled) {
                AudioEffectsController.setEqEnabled(context, false)
            }
        }
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_GRAPHIC10_ACTIVE, true)
            .putString(KEY_GRAPHIC10_GAINS, next.joinToString(","))
            .apply()
        publishSnapshot()
    }

    fun resetGraphic10(context: Context) {
        ensureLoaded(context)
        val flat = List(GRAPHIC_10_FREQS_HZ.size) { 0f }
        graphic10Gains = flat
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_GRAPHIC10_GAINS, flat.joinToString(",")).apply()
        publishSnapshot()
    }

    /** Определяет активный тип аудиовыхода устройства (динамик / 3.5мм / Bluetooth / USB-ЦАП). */
    fun detectOutputKind(context: Context): AudioOutputKind {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return AudioOutputKind.SPEAKER
        val am = context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            ?: return AudioOutputKind.SPEAKER
        val devices = runCatching { am.getDevices(AudioManager.GET_DEVICES_OUTPUTS) }.getOrNull()
            ?: return AudioOutputKind.SPEAKER
        var hasBt = false
        var hasWired = false
        for (d in devices) {
            when (d.type) {
                AudioDeviceInfo.TYPE_USB_DEVICE,
                AudioDeviceInfo.TYPE_USB_ACCESSORY,
                AudioDeviceInfo.TYPE_USB_HEADSET -> return AudioOutputKind.USB_DAC
                AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
                AudioDeviceInfo.TYPE_BLUETOOTH_SCO -> hasBt = true
                AudioDeviceInfo.TYPE_WIRED_HEADSET,
                AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
                AudioDeviceInfo.TYPE_AUX_LINE -> hasWired = true
                else -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                        (d.type == AudioDeviceInfo.TYPE_BLE_HEADSET || d.type == AudioDeviceInfo.TYPE_BLE_SPEAKER)
                    ) {
                        hasBt = true
                    }
                }
            }
        }
        return when {
            hasBt -> AudioOutputKind.BLUETOOTH
            hasWired -> AudioOutputKind.WIRED
            else -> AudioOutputKind.SPEAKER
        }
    }

    fun setDeviceAutoProfileEnabled(context: Context, enabledAuto: Boolean) {
        ensureLoaded(context)
        deviceAutoProfileEnabled = enabledAuto
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_DEVICE_AUTO_PROFILE, enabledAuto).apply()
        if (enabledAuto) {
            onAudioOutputChanged(context, forceApply = true)
        }
    }

    fun bindCurrentPresetToOutput(context: Context, kind: AudioOutputKind = currentOutputKind) {
        ensureLoaded(context)
        val presetName = selectedPresetName.ifBlank { return }
        val updated = deviceBindings.toMutableMap()
        updated[kind] = presetName
        deviceBindings = updated
        persistDeviceBindings(context, updated)
    }

    fun clearOutputBinding(context: Context, kind: AudioOutputKind) {
        ensureLoaded(context)
        if (!deviceBindings.containsKey(kind)) return
        val updated = deviceBindings.toMutableMap()
        updated.remove(kind)
        deviceBindings = updated
        persistDeviceBindings(context, updated)
    }

    /** Обновляет активный тип выхода и автоматически применяет привязанный пресет при переключении. */
    fun onAudioOutputChanged(context: Context, forceApply: Boolean = false) {
        ensureLoaded(context)
        val detected = detectOutputKind(context)
        val changed = detected != currentOutputKind
        currentOutputKind = detected
        if (!deviceAutoProfileEnabled || (!changed && !forceApply)) return
        val targetName = deviceBindings[detected] ?: return
        val allPresets = builtInPresets + userPresets
        val preset = allPresets.firstOrNull { it.name.equals(targetName, ignoreCase = true) } ?: return
        if (!selectedPresetName.equals(preset.name, ignoreCase = true) || forceApply) {
            applyPreset(context, preset)
        }
    }

    private fun persistDeviceBindings(context: Context, map: Map<AudioOutputKind, String>) {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k.name, v) }
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_DEVICE_BINDINGS, obj.toString()).apply()
    }

    private fun parseDeviceBindings(raw: String?): Map<AudioOutputKind, String> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                for (kind in AudioOutputKind.entries) {
                    val v = obj.optString(kind.name).trim()
                    if (v.isNotBlank()) put(kind, v)
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun parseFloatList(raw: String?, expectedSize: Int): List<Float> {
        val def = List(expectedSize) { 0f }
        if (raw.isNullOrBlank()) return def
        val parts = raw.split(",")
        if (parts.size != expectedSize) return def
        return parts.map { (it.toFloatOrNull() ?: 0f).coerceIn(-12f, 12f) }
    }

    /** Быстрый тон: 3 ползунка поверх полос, шаг 0.5 дБ. */
    fun setBassDb(context: Context, db: Float) {
        ensureLoaded(context)
        bassDb = ((db.coerceIn(-12f, 12f)) * 2f).roundToInt() / 2f
        persistQuickTone(context)
    }

    fun setMidDb(context: Context, db: Float) {
        ensureLoaded(context)
        midDb = ((db.coerceIn(-12f, 12f)) * 2f).roundToInt() / 2f
        persistQuickTone(context)
    }

    fun setTrebleDb(context: Context, db: Float) {
        ensureLoaded(context)
        trebleDb = ((db.coerceIn(-12f, 12f)) * 2f).roundToInt() / 2f
        persistQuickTone(context)
    }

    private fun persistQuickTone(context: Context) {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putFloat(KEY_BASS_DB, bassDb)
            .putFloat(KEY_MID_DB, midDb)
            .putFloat(KEY_TREBLE_DB, trebleDb)
            .apply()
        publishSnapshot()
    }

    /** Случайная, но вменяемая кривая: решает «Хочу что-то новое». */
    fun randomizeBands(context: Context) {
        ensureLoaded(context)
        val rnd = kotlin.random.Random(System.currentTimeMillis())
        bands = bands.map { band ->
            if (!band.filterType.usesGain) return@map band
            val gain = (rnd.nextFloat() * 9f - 4f).let { (it * 2f).roundToInt() / 2f }
            band.copy(gainDb = gain.coerceIn(-maxGainDb, maxGainDb))
        }
        selectedPresetName = "Случайная"
        if (autoGain) applyAutoHeadroom()
        saveState(context)
        publishSnapshot()
    }

    /** Три секции быстрого тона, применяемые поверх полос. */
    internal fun quickToneBands(bass: Float = bassDb, mid: Float = midDb, treble: Float = trebleDb): List<ParametricBand> =
        listOf(
            ParametricBand(-1, 120f, bass, 0.71f, EqFilterType.LOW_SHELF, true),
            ParametricBand(-2, 1000f, mid, 0.9f, EqFilterType.PEAKING, true),
            ParametricBand(-3, 6000f, treble, 0.71f, EqFilterType.HIGH_SHELF, true)
        )

    /** 10-полосный графический DSP эквалайзер поверх стандартных октав. */
    internal fun graphic10Bands(gains: List<Float> = graphic10Gains): List<ParametricBand> =
        GRAPHIC_10_FREQS_HZ.indices.map { i ->
            val g = gains.getOrElse(i) { 0f }
            ParametricBand(-10 - i, GRAPHIC_10_FREQS_HZ[i], g, 1.41f, EqFilterType.PEAKING, true)
        }

    /** Тонкомпенсация ISO-226 (низкие + воздушные высокие на небольшой громкости). */
    internal fun loudnessContourBands(amount: Double): List<ParametricBand> {
        if (amount <= 0.005) return emptyList()
        val bassBoost = (amount * 6.0).toFloat()
        val airBoost = (amount * 3.5).toFloat()
        return listOf(
            ParametricBand(-30, 95f, bassBoost, 0.65f, EqFilterType.LOW_SHELF, true),
            ParametricBand(-31, 9500f, airBoost, 0.71f, EqFilterType.HIGH_SHELF, true)
        )
    }

    fun setAutoGain(context: Context, value: Boolean) {
        ensureLoaded(context)
        autoGain = value
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_AUTO_GAIN, value).apply()
        if (value) {
            applyAutoHeadroom()
            saveState(context)
            publishSnapshot()
        }
    }

    fun setMaxGainDb(context: Context, db: Float) {
        ensureLoaded(context)
        maxGainDb = db.coerceIn(MIN_GAIN_DB, HARD_MAX_GAIN_DB)
        bands = bands.map { it.copy(gainDb = it.gainDb.coerceIn(-maxGainDb, maxGainDb)) }
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putFloat(KEY_MAX_GAIN, maxGainDb).apply()
        if (autoGain) applyAutoHeadroom()
        saveState(context)
        publishSnapshot()
    }

    /** Меняет допустимое число полос, аккуратно обрезая или добавляя полосы. */
    fun setMaxBands(context: Context, count: Int): Int {
        ensureLoaded(context)
        maxBands = count.coerceIn(MIN_BANDS, HARD_MAX_BANDS)
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putInt(KEY_MAX_BANDS, maxBands).apply()
        if (bands.size > maxBands) {
            bands = bands.take(maxBands).mapIndexed { idx, b -> b.copy(index = idx) }
            if (autoGain) applyAutoHeadroom()
            saveState(context)
            publishSnapshot()
        }
        return maxBands
    }

    fun setSaturation(context: Context, percent: Int) {
        ensureLoaded(context)
        saturation = percent.coerceIn(0, 100)
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putInt(KEY_SATURATION, saturation).apply()
        publishSnapshot()
    }

    fun setCrossfeed(context: Context, percent: Int) {
        ensureLoaded(context)
        crossfeed = percent.coerceIn(0, 100)
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putInt(KEY_CROSSFEED, crossfeed).apply()
        publishSnapshot()
    }

    /** Снимок текущей кривой — для A/B сравнения. */
    fun currentPreset(name: String = selectedPresetName): ParametricPreset = ParametricPreset(
        name = name,
        preampDb = preampDb,
        bands = bands.mapIndexed { idx, b -> b.copy(index = idx) }
    )

    fun setUiMode(context: Context, mode: EqUiMode) {
        ensureLoaded(context)
        uiMode = mode
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_UI_MODE, mode.name).apply()
    }

    fun setEnabled(context: Context, isEnabled: Boolean) {
        ensureLoaded(context)
        enabled = isEnabled
        if (isEnabled && AudioEffectsController.eqEnabled) {
            AudioEffectsController.setEqEnabled(context, false)
        }
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_ENABLED, isEnabled).apply()
        publishSnapshot()
    }

    fun setPreamp(context: Context, db: Float) {
        ensureLoaded(context)
        preampDb = db.coerceIn(-12f, 6f)
        selectedPresetName = "Свой"
        saveState(context)
        publishSnapshot()
    }

    fun autoAdjustPreampHeadroom(context: Context) {
        ensureLoaded(context)
        applyAutoHeadroom()
        saveState(context)
        publishSnapshot()
    }

    /** Считает максимальный подъём кривой и подрезает преамп на этот запас. */
    private fun applyAutoHeadroom() {
        var maxBoost = 0f
        var peakFreq = 1000f
        for (i in 0 until 96) {
            val f = 20f * 1000f.pow(i / 95f)
            val db = computeMagnitudeDbAt(f, bands, preamp = 0f)
            if (db > maxBoost) {
                maxBoost = db
                peakFreq = f
            }
        }
        peakBoostHz = if (maxBoost > 0.25f) peakFreq else 0f
        val targetPreamp = if (maxBoost > 0.25f) {
            (-(maxBoost + 0.5f)).coerceIn(-12f, 0f)
        } else {
            0f
        }
        preampDb = (targetPreamp * 2f).toInt() / 2f
    }

    /** Частота максимального подъёма (для подсказки «где клиппует»), 0 — если подъёма нет. */
    var peakBoostHz by mutableFloatStateOf(0f)
        private set

    fun addBand(context: Context): Int {
        ensureLoaded(context)
        if (bands.size >= maxBands) return bands.lastIndex
        val newFreq = suggestNewBandFrequency(bands)
        val updated = (bands + ParametricBand(
            index = bands.size,
            freqHz = newFreq,
            gainDb = 0f,
            q = 1.4f,
            filterType = EqFilterType.PEAKING,
            enabled = true
        )).sortedBy { it.freqHz }.mapIndexed { idx, b -> b.copy(index = idx) }
        val addedIdx = updated.indexOfFirst { abs(it.freqHz - newFreq) < 1f }.coerceAtLeast(0)
        bands = updated
        selectedPresetName = "Свой"
        if (autoGain) applyAutoHeadroom()
        saveState(context)
        publishSnapshot()
        return addedIdx
    }

    fun removeBand(context: Context, bandIndex: Int): Int {
        ensureLoaded(context)
        if (bands.size <= MIN_BANDS) return bandIndex.coerceIn(0, bands.lastIndex)
        val filtered = bands.filterNot { it.index == bandIndex }
            .mapIndexed { idx, b -> b.copy(index = idx) }
        bands = filtered
        selectedPresetName = "Свой"
        if (autoGain) applyAutoHeadroom()
        saveState(context)
        publishSnapshot()
        return (bandIndex - 1).coerceIn(0, filtered.lastIndex)
    }

    private fun suggestNewBandFrequency(existing: List<ParametricBand>): Float {
        if (existing.isEmpty()) return 1000f
        val sorted = existing.map { log10(it.freqHz.coerceIn(20f, 20000f)) }.sorted()
        var bestMid = log10(1000f)
        var bestGap = -1f
        for (i in 0 until sorted.lastIndex) {
            val gap = sorted[i + 1] - sorted[i]
            if (gap > bestGap) {
                bestGap = gap
                bestMid = (sorted[i] + sorted[i + 1]) / 2f
            }
        }
        return 10f.pow(bestMid).coerceIn(20f, 20000f)
    }

    fun updateBand(
        context: Context,
        bandIndex: Int,
        freqHz: Float? = null,
        gainDb: Float? = null,
        q: Float? = null,
        filterType: EqFilterType? = null,
        bandEnabled: Boolean? = null
    ) {
        ensureLoaded(context)
        bands = bands.map { band ->
            if (band.index != bandIndex) band
            else band.copy(
                freqHz = (freqHz ?: band.freqHz).coerceIn(20f, 20000f),
                gainDb = (gainDb ?: band.gainDb).coerceIn(-maxGainDb, maxGainDb),
                q = (q ?: band.q).coerceIn(MIN_Q, MAX_Q),
                filterType = filterType ?: band.filterType,
                enabled = bandEnabled ?: band.enabled
            )
        }
        selectedPresetName = "Свой"
        if (!enabled) {
            enabled = true
            if (AudioEffectsController.eqEnabled) {
                AudioEffectsController.setEqEnabled(context, false)
            }
        }
        if (autoGain && (gainDb != null || filterType != null || bandEnabled != null)) {
            // Пересчёт запаса на каждый кадр drag — дорого. Троттлим, синхронная точность не нужна.
            val now = System.currentTimeMillis()
            if (now - lastHeadroomMs > 120) {
                lastHeadroomMs = now
                applyAutoHeadroom()
            }
        }
        // Запись состояния только раз в 200 мс, иначе SharedPreferences тормозит жест.
        val now = System.currentTimeMillis()
        if (now - lastSaveMs > 200) {
            lastSaveMs = now
            saveState(context)
        }
        publishSnapshot()
    }

    /** Сбросить отложенное сохранение (вызывать при отпускании пальца после drag). */
    fun flushState(context: Context) {
        saveState(context)
        lastSaveMs = System.currentTimeMillis()
    }

    fun applyPreset(context: Context, preset: ParametricPreset) {
        ensureLoaded(context)
        bands = preset.bands
            .take(maxBands)
            .mapIndexed { idx, b -> b.copy(index = idx, gainDb = b.gainDb.coerceIn(-maxGainDb, maxGainDb)) }
        preampDb = preset.preampDb.coerceIn(-12f, 6f)
        selectedPresetName = preset.name
        if (!enabled) {
            enabled = true
            if (AudioEffectsController.eqEnabled) {
                AudioEffectsController.setEqEnabled(context, false)
            }
        }
        if (autoGain) applyAutoHeadroom()
        saveState(context)
        publishSnapshot()
    }

    fun saveUserPreset(context: Context, rawName: String) {
        ensureLoaded(context)
        val cleanName = rawName.trim()
        if (cleanName.isBlank()) return
        val newPreset = ParametricPreset(
            name = cleanName,
            preampDb = preampDb,
            bands = bands.mapIndexed { idx, b -> b.copy(index = idx) },
            isCustom = true
        )
        val updated = userPresets.filterNot { it.name.equals(cleanName, ignoreCase = true) } + newPreset
        userPresets = updated
        selectedPresetName = cleanName
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_USER_PRESETS, serializeUserPresets(updated))
            .putString(KEY_PRESET, cleanName)
            .apply()
    }

    fun deleteUserPreset(context: Context, presetName: String) {
        ensureLoaded(context)
        val updated = userPresets.filterNot { it.name == presetName }
        userPresets = updated
        if (selectedPresetName == presetName) {
            selectedPresetName = "Свой"
        }
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_USER_PRESETS, serializeUserPresets(updated))
            .putString(KEY_PRESET, selectedPresetName)
            .apply()
    }

    fun resetFlat(context: Context) {
        applyPreset(context, builtInPresets.first())
    }

    fun exportPresetJson(preset: ParametricPreset? = null): String {
        val p = preset ?: ParametricPreset(
            name = selectedPresetName,
            preampDb = preampDb,
            bands = bands.mapIndexed { idx, b -> b.copy(index = idx) }
        )
        val obj = JSONObject()
        obj.put("app", "sonora-eq")
        obj.put("version", 1)
        obj.put("name", p.name)
        obj.put("preamp", p.preampDb.toDouble())
        obj.put("bands", serializeBands(p.bands))
        return obj.toString()
    }

    fun importPresetJson(raw: String): ParametricPreset? {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return null
        return runCatching {
            val obj = JSONObject(trimmed)
            val name = obj.optString("name", "Импорт").trim().ifBlank { "Импорт" }
            val preamp = obj.optDouble("preamp", 0.0).toFloat().coerceIn(-12f, 6f)
            val parsedBands = parseBands(obj.optString("bands")) ?: return null
            ParametricPreset(
                name = name,
                preampDb = preamp,
                bands = parsedBands.mapIndexed { idx, b -> b.copy(index = idx) },
                isCustom = true
            )
        }.getOrNull()
    }

    /**
     * Универсальный импорт пресета: Sonora JSON, EqualizerAPO / AutoEq (`Filter N:` + `Preamp:`)
     * и Wavelet (`GraphicEQ: f1 g1; f2 g2; ...`).
     */
    fun importPresetAny(raw: String, fallbackName: String = "AutoEq"): ParametricPreset? {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return null

        importPresetJson(trimmed)?.let { return it }
        parseEqualizerApoPreset(trimmed, fallbackName)?.let { return it }
        parseWaveletGraphicEqPreset(trimmed, fallbackName)?.let { return it }
        return null
    }

    private fun parseEqualizerApoPreset(raw: String, fallbackName: String): ParametricPreset? {
        var preamp = 0f
        var detectedName: String? = null
        val parsed = mutableListOf<ParametricBand>()

        val filterRegex = Regex(
            """(?i)^Filter\s*\d*\s*:\s*(ON|OFF)\s+([A-Z0-9]+)\s+Fc\s+(\d+(?:[.,]\d+)?)\s*Hz(?:\s+Gain\s+([+-]?\d+(?:[.,]\d+)?)\s*dB)?(?:\s+Q\s+(\d+(?:[.,]\d+)?))?"""
        )
        val preampRegex = Regex("""(?i)^Preamp\s*:\s*([+-]?\d+(?:[.,]\d+)?)\s*dB""")

        for (rawLine in raw.lineSequence()) {
            val line = rawLine.trim()
            if (line.isBlank()) continue
            if (line.startsWith("#") || line.startsWith(";")) {
                val commentName = line.trimStart('#', ';', ' ').take(40).trim()
                if (detectedName == null && commentName.length in 3..40 && !commentName.contains("://")) {
                    detectedName = commentName
                }
                continue
            }

            preampRegex.find(line)?.let { m ->
                preamp = (m.groupValues[1].replace(',', '.').toFloatOrNull() ?: 0f).coerceIn(-12f, 6f)
                return@let
            }

            val m = filterRegex.find(line) ?: continue
            val isOn = m.groupValues[1].equals("ON", ignoreCase = true)
            val code = m.groupValues[2].uppercase()
            val freq = (m.groupValues[3].replace(',', '.').toFloatOrNull() ?: continue).coerceIn(20f, 20000f)
            val gain = (m.groupValues[4].replace(',', '.').toFloatOrNull() ?: 0f).coerceIn(-HARD_MAX_GAIN_DB, HARD_MAX_GAIN_DB)
            val q = (m.groupValues[5].replace(',', '.').toFloatOrNull() ?: 0.71f).coerceIn(MIN_Q, MAX_Q)

            val filterType = when {
                code == "PK" || code == "PEQ" -> EqFilterType.PEAKING
                code == "LS" || code == "LSC" -> EqFilterType.LOW_SHELF
                code == "HS" || code == "HSC" -> EqFilterType.HIGH_SHELF
                code == "HP" || code == "HPQ" -> EqFilterType.HIGH_PASS
                code == "LP" || code == "LPQ" -> EqFilterType.LOW_PASS
                code == "BP" -> EqFilterType.BAND_PASS
                code == "NO" -> EqFilterType.NOTCH
                code == "TILT" -> EqFilterType.TILT
                else -> EqFilterType.PEAKING
            }

            parsed += ParametricBand(
                index = parsed.size,
                freqHz = freq,
                gainDb = gain,
                q = q,
                filterType = filterType,
                enabled = isOn
            )
            if (parsed.size >= HARD_MAX_BANDS) break
        }

        if (parsed.size < MIN_BANDS) return null
        val sorted = parsed.sortedBy { it.freqHz }.mapIndexed { idx, b -> b.copy(index = idx) }
        return ParametricPreset(
            name = (detectedName ?: fallbackName).ifBlank { "AutoEq" },
            preampDb = preamp,
            bands = sorted,
            isCustom = true
        )
    }

    private fun parseWaveletGraphicEqPreset(raw: String, fallbackName: String): ParametricPreset? {
        val markerIdx = raw.indexOf("GraphicEQ:", ignoreCase = true)
        if (markerIdx < 0) return null
        val body = raw.substring(markerIdx + "GraphicEQ:".length).trim()
        val points = body.split(";").mapNotNull { token ->
            val parts = token.trim().split(Regex("""\s+"""))
            if (parts.size < 2) return@mapNotNull null
            val f = parts[0].replace(',', '.').toFloatOrNull() ?: return@mapNotNull null
            val g = parts[1].replace(',', '.').toFloatOrNull() ?: return@mapNotNull null
            f.coerceIn(20f, 20000f) to g.coerceIn(-HARD_MAX_GAIN_DB, HARD_MAX_GAIN_DB)
        }.sortedBy { it.first }

        if (points.size < 4) return null

        // Сэмплируем до 14 логарифмически распределённых узлов + сохраняем крайние пики.
        val targetCount = min(14, points.size)
        val minLog = log10(points.first().first.coerceAtLeast(20f))
        val maxLog = log10(points.last().first.coerceAtLeast(25f))
        val sampled = ArrayList<ParametricBand>(targetCount)
        val usedIndices = HashSet<Int>()

        for (i in 0 until targetCount) {
            val targetF = 10f.pow(minLog + (maxLog - minLog) * (i / (targetCount - 1f).coerceAtLeast(1f)))
            var bestIdx = 0
            var bestDist = Float.MAX_VALUE
            for (pIdx in points.indices) {
                val d = abs(points[pIdx].first - targetF)
                if (d < bestDist && !usedIndices.contains(pIdx)) {
                    bestDist = d
                    bestIdx = pIdx
                }
            }
            usedIndices.add(bestIdx)
            val (f, g) = points[bestIdx]
            val type = when (i) {
                0 -> EqFilterType.LOW_SHELF
                targetCount - 1 -> EqFilterType.HIGH_SHELF
                else -> EqFilterType.PEAKING
            }
            val q = if (type == EqFilterType.PEAKING) 1.5f else 0.71f
            sampled += ParametricBand(
                index = sampled.size,
                freqHz = f,
                gainDb = (g * 10f).roundToInt() / 10f,
                q = q,
                filterType = type,
                enabled = true
            )
        }

        val maxPeak = sampled.maxOfOrNull { it.gainDb } ?: 0f
        val autoPreamp = if (maxPeak > 0.25f) (-(maxPeak + 0.5f)).coerceIn(-12f, 0f) else 0f
        return ParametricPreset(
            name = fallbackName.ifBlank { "Wavelet Import" },
            preampDb = (autoPreamp * 2f).roundToInt() / 2f,
            bands = sampled.sortedBy { it.freqHz }.mapIndexed { idx, b -> b.copy(index = idx) },
            isCustom = true
        )
    }

    fun saveImportedPreset(context: Context, preset: ParametricPreset): Boolean {
        ensureLoaded(context)
        val cleanName = preset.name.trim().ifBlank { return false }
        val updated = userPresets.filterNot { it.name.equals(cleanName, ignoreCase = true) } + preset.copy(isCustom = true)
        userPresets = updated
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_USER_PRESETS, serializeUserPresets(updated))
            .apply()
        applyPreset(context, preset.copy(isCustom = true))
        return true
    }

    private fun saveState(context: Context) {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ENABLED, enabled)
            .putFloat(KEY_PREAMP, preampDb)
            .putString(KEY_PRESET, selectedPresetName)
            .putString(KEY_BANDS, serializeBands(bands))
            .apply()
    }

    private fun serializeBands(list: List<ParametricBand>): String {
        return list.joinToString(";") { b ->
            "${b.index},${b.freqHz},${b.gainDb},${b.q},${b.filterType.name},${if (b.enabled) 1 else 0}"
        }
    }

    private fun parseBands(raw: String?): List<ParametricBand>? {
        if (raw.isNullOrBlank()) return null
        return runCatching {
            val parsed = raw.split(";").mapIndexedNotNull { idx, token ->
                val parts = token.split(",")
                if (parts.size < 6) return@mapIndexedNotNull null
                ParametricBand(
                    index = idx,
                    freqHz = parts[1].toFloat().coerceIn(20f, 20000f),
                    gainDb = parts[2].toFloat().coerceIn(-12f, 12f),
                    q = parts[3].toFloat().coerceIn(MIN_Q, MAX_Q),
                    filterType = EqFilterType.valueOf(parts[4]),
                    enabled = parts[5] == "1"
                )
            }
            if (parsed.size >= MIN_BANDS) parsed.take(HARD_MAX_BANDS) else null
        }.getOrNull()
    }

    private fun serializeUserPresets(presets: List<ParametricPreset>): String {
        val arr = JSONArray()
        presets.forEach { p ->
            val obj = JSONObject()
            obj.put("name", p.name)
            obj.put("preamp", p.preampDb.toDouble())
            obj.put("bands", serializeBands(p.bands))
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun parseUserPresets(raw: String?): List<ParametricPreset> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val name = obj.optString("name").trim()
                    val preamp = obj.optDouble("preamp", 0.0).toFloat().coerceIn(-12f, 6f)
                    val bList = parseBands(obj.optString("bands")) ?: continue
                    if (name.isNotBlank()) {
                        add(ParametricPreset(name = name, preampDb = preamp, bands = bList, isCustom = true))
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun publishSnapshot() {
        val nextVersion = revision + 1
        revision = nextVersion
        snapshot = ParametricSnapshot(
            version = nextVersion,
            enabled = enabled,
            preampLinear = 10.0.pow(preampDb / 20.0),
            bands = bands.toList(),
            channelBalance = channelBalance,
            stereoWidth = stereoWidth,
            monoAudio = monoAudio,
            volumeNormalization = volumeNormalization,
            saturationAmount = saturation / 100.0,
            crossfeedAmount = crossfeed / 100.0,
            bassDb = bassDb,
            midDb = midDb,
            trebleDb = trebleDb,
            limiterEnabled = limiterEnabled,
            loudnessContourAmount = loudnessContour / 100.0,
            soloBandIndex = soloBandIndex,
            graphic10Active = graphic10Active,
            graphic10Gains = graphic10Gains.toList()
        )
    }

    internal fun computeBiquadCoeffs(band: ParametricBand, sampleRate: Int): BiquadCoeffs {
        if (!band.enabled || sampleRate <= 0) {
            return BiquadCoeffs(1.0, 0.0, 0.0, 0.0, 0.0, isIdentity = true)
        }
        if (band.filterType.usesGain && abs(band.gainDb) < 0.05f) {
            return BiquadCoeffs(1.0, 0.0, 0.0, 0.0, 0.0, isIdentity = true)
        }

        val fs = sampleRate.toDouble()
        val f0 = band.freqHz.toDouble().coerceIn(20.0, fs * 0.45)
        val gainDb = band.gainDb.toDouble().coerceIn(-15.0, 15.0)
        val q = band.q.toDouble().coerceIn(MIN_Q.toDouble(), MAX_Q.toDouble())

        val w0 = 2.0 * PI * f0 / fs
        val cosW0 = cos(w0)
        val sinW0 = sin(w0)
        val amp = 10.0.pow(gainDb / 40.0)
        val alpha = sinW0 / (2.0 * q)

        val b0: Double
        val b1: Double
        val b2: Double
        val a0: Double
        val a1: Double
        val a2: Double

        when (band.filterType) {
            EqFilterType.PEAKING -> {
                b0 = 1.0 + alpha * amp
                b1 = -2.0 * cosW0
                b2 = 1.0 - alpha * amp
                a0 = 1.0 + alpha / amp
                a1 = -2.0 * cosW0
                a2 = 1.0 - alpha / amp
            }
            EqFilterType.LOW_SHELF -> {
                val twoSqrtAAlpha = 2.0 * sqrt(amp) * alpha
                b0 = amp * ((amp + 1.0) - (amp - 1.0) * cosW0 + twoSqrtAAlpha)
                b1 = 2.0 * amp * ((amp - 1.0) - (amp + 1.0) * cosW0)
                b2 = amp * ((amp + 1.0) - (amp - 1.0) * cosW0 - twoSqrtAAlpha)
                a0 = (amp + 1.0) + (amp - 1.0) * cosW0 + twoSqrtAAlpha
                a1 = -2.0 * ((amp - 1.0) + (amp + 1.0) * cosW0)
                a2 = (amp + 1.0) + (amp - 1.0) * cosW0 - twoSqrtAAlpha
            }
            EqFilterType.HIGH_SHELF -> {
                val twoSqrtAAlpha = 2.0 * sqrt(amp) * alpha
                b0 = amp * ((amp + 1.0) + (amp - 1.0) * cosW0 + twoSqrtAAlpha)
                b1 = -2.0 * amp * ((amp - 1.0) + (amp + 1.0) * cosW0)
                b2 = amp * ((amp + 1.0) + (amp - 1.0) * cosW0 - twoSqrtAAlpha)
                a0 = (amp + 1.0) - (amp - 1.0) * cosW0 + twoSqrtAAlpha
                a1 = 2.0 * ((amp - 1.0) - (amp + 1.0) * cosW0)
                a2 = (amp + 1.0) - (amp - 1.0) * cosW0 - twoSqrtAAlpha
            }
            EqFilterType.TILT -> {
                // Первого порядка симметричный Tilt с центром на f0: -G/2 на НЧ, +G/2 на ВЧ.
                val k = tan(w0 * 0.5)
                val gTilt = 10.0.pow(gainDb / 80.0)
                b0 = gTilt + k / gTilt
                b1 = -gTilt + k / gTilt
                b2 = 0.0
                a0 = 1.0 / gTilt + k * gTilt
                a1 = -1.0 / gTilt + k * gTilt
                a2 = 0.0
            }
            EqFilterType.HIGH_PASS -> {
                b0 = (1.0 + cosW0) / 2.0
                b1 = -(1.0 + cosW0)
                b2 = (1.0 + cosW0) / 2.0
                a0 = 1.0 + alpha
                a1 = -2.0 * cosW0
                a2 = 1.0 - alpha
            }
            EqFilterType.LOW_PASS -> {
                b0 = (1.0 - cosW0) / 2.0
                b1 = 1.0 - cosW0
                b2 = (1.0 - cosW0) / 2.0
                a0 = 1.0 + alpha
                a1 = -2.0 * cosW0
                a2 = 1.0 - alpha
            }
            EqFilterType.BAND_PASS -> {
                b0 = alpha
                b1 = 0.0
                b2 = -alpha
                a0 = 1.0 + alpha
                a1 = -2.0 * cosW0
                a2 = 1.0 - alpha
            }
            EqFilterType.NOTCH -> {
                b0 = 1.0
                b1 = -2.0 * cosW0
                b2 = 1.0
                a0 = 1.0 + alpha
                a1 = -2.0 * cosW0
                a2 = 1.0 - alpha
            }
        }

        return BiquadCoeffs(
            b0 = b0 / a0,
            b1 = b1 / a0,
            b2 = b2 / a0,
            a1 = a1 / a0,
            a2 = a2 / a0,
            isIdentity = false
        )
    }

    fun computeMagnitudeDbAt(
        freqHz: Float,
        bandList: List<ParametricBand> = bands,
        preamp: Float = preampDb,
        sampleRate: Int = 48000
    ): Float {
        // График показывает и быстрый тон + тонкомпенсацию, а не только полосы.
        val effectiveBands = if (bandList == bands) {
            bandList + quickToneBands() + loudnessContourBands(loudnessContour / 100.0)
        } else {
            bandList
        }
        val w = 2.0 * PI * freqHz.toDouble().coerceIn(20.0, sampleRate * 0.45) / sampleRate.toDouble()
        val cosW = cos(w)
        val sinW = sin(w)
        val cos2W = cos(2.0 * w)
        val sin2W = sin(2.0 * w)

        var magSqProduct = 1.0
        for (band in effectiveBands) {
            val c = computeBiquadCoeffs(band, sampleRate)
            if (c.isIdentity) continue
            val nr = c.b0 + c.b1 * cosW + c.b2 * cos2W
            val ni = -c.b1 * sinW - c.b2 * sin2W
            val dr = 1.0 + c.a1 * cosW + c.a2 * cos2W
            val di = -c.a1 * sinW - c.a2 * sin2W
            val num = nr * nr + ni * ni
            val den = max(dr * dr + di * di, 1e-20)
            magSqProduct *= (num / den)
        }
        return (preamp + 10.0 * log10(max(magSqProduct, 1e-12))).toFloat()
    }
}

@UnstableApi
class ParametricEqAudioProcessor : BaseAudioProcessor() {

    private var appliedVersion = -1
    private var coeffsList: Array<BiquadCoeffs> = emptyArray()
    private var z1: DoubleArray = DoubleArray(0)
    private var z2: DoubleArray = DoubleArray(0)
    private var lastChannelCount = 0
    private var lastSampleRate = 0
    private var rmsEnergySq = 0.045
    private var currentNormGain = 1.0
    private var cfLow = 0.0

    override fun onConfigure(
        inputAudioFormat: AudioProcessor.AudioFormat
    ): AudioProcessor.AudioFormat {
        val enc = inputAudioFormat.encoding
        if (enc != C.ENCODING_PCM_16BIT && enc != C.ENCODING_PCM_FLOAT) {
            throw AudioProcessor.UnhandledAudioFormatException(inputAudioFormat)
        }
        return inputAudioFormat
    }

    override fun onFlush() {
        z1.fill(0.0)
        z2.fill(0.0)
        rmsEnergySq = 0.045
        currentNormGain = 1.0
        cfLow = 0.0
    }

    override fun onReset() {
        coeffsList = emptyArray()
        z1 = DoubleArray(0)
        z2 = DoubleArray(0)
        appliedVersion = -1
        lastChannelCount = 0
        lastSampleRate = 0
    }

    private fun syncCoefficients(snap: ParametricSnapshot, sampleRate: Int, channelCount: Int) {
        val activeBands: List<ParametricBand> = when {
            snap.soloBandIndex >= 0 && snap.bands.any { it.index == snap.soloBandIndex } -> {
                val solo = snap.bands.first { it.index == snap.soloBandIndex }
                listOf(
                    ParametricBand(
                        index = solo.index,
                        freqHz = solo.freqHz,
                        gainDb = 0f,
                        q = solo.q.coerceIn(0.9f, 6.0f),
                        filterType = EqFilterType.BAND_PASS,
                        enabled = true
                    )
                )
            }
            snap.enabled -> {
                snap.bands +
                    ParametricEqController.quickToneBands(snap.bassDb, snap.midDb, snap.trebleDb) +
                    ParametricEqController.loudnessContourBands(snap.loudnessContourAmount)
            }
            snap.graphic10Active -> {
                ParametricEqController.graphic10Bands(snap.graphic10Gains) +
                    ParametricEqController.loudnessContourBands(snap.loudnessContourAmount)
            }
            else -> {
                ParametricEqController.loudnessContourBands(snap.loudnessContourAmount)
            }
        }

        val bandCount = activeBands.size
        val neededStates = bandCount * channelCount
        if (lastChannelCount != channelCount || z1.size != neededStates) {
            z1 = DoubleArray(neededStates)
            z2 = DoubleArray(neededStates)
            lastChannelCount = channelCount
        }
        if (appliedVersion != snap.version || lastSampleRate != sampleRate || coeffsList.size != bandCount) {
            coeffsList = Array(bandCount) { idx ->
                ParametricEqController.computeBiquadCoeffs(activeBands[idx], sampleRate)
            }
            appliedVersion = snap.version
            lastSampleRate = sampleRate
        }
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val remaining = inputBuffer.remaining()
        if (remaining == 0) return

        val snap = ParametricEqController.snapshot
        val channelCount = inputAudioFormat.channelCount.coerceAtLeast(1)
        val sampleRate = inputAudioFormat.sampleRate.coerceAtLeast(8000)
        val observingSpectrum = SpectrumAnalyzer.isObserving
        val isFloat = inputAudioFormat.encoding == C.ENCODING_PCM_FLOAT

        val hasEqBands = snap.enabled || snap.graphic10Active || snap.loudnessContourAmount > 0.005 || snap.soloBandIndex >= 0
        val hasSpatialDsp = snap.volumeNormalization ||
            snap.saturationAmount > 0.0005 ||
            (channelCount == 2 && (
                snap.monoAudio ||
                    abs(snap.channelBalance) > 0.01f ||
                    abs(snap.stereoWidth - 1f) > 0.01f ||
                    snap.crossfeedAmount > 0.0005
                ))

        val activeStages: Array<BiquadCoeffs>
        val preamp: Double
        val runEq: Boolean
        if (hasEqBands) {
            syncCoefficients(snap, sampleRate, channelCount)
            activeStages = coeffsList
            preamp = if (snap.enabled && snap.soloBandIndex < 0) snap.preampLinear else 1.0
            runEq = !(abs(preamp - 1.0) < 1e-4 && activeStages.all { it.isIdentity })
        } else {
            activeStages = emptyArray()
            preamp = 1.0
            runEq = false
        }

        if (!runEq && !hasSpatialDsp) {
            if (observingSpectrum) {
                tapBypassToSpectrum(inputBuffer.slice().order(ByteOrder.LITTLE_ENDIAN), isFloat, channelCount, sampleRate)
            }
            val out = replaceOutputBuffer(remaining)
            out.put(inputBuffer)
            out.flip()
            return
        }

        val inBuf = inputBuffer.order(ByteOrder.LITTLE_ENDIAN)
        val out = replaceOutputBuffer(remaining).order(ByteOrder.LITTLE_ENDIAN)
        val bal = snap.channelBalance.coerceIn(-1f, 1f).toDouble()
        val leftGain = (1.0 - bal).coerceIn(0.0, 1.0)
        val rightGain = (1.0 + bal).coerceIn(0.0, 1.0)
        val width = snap.stereoWidth.coerceIn(0f, 1.8f).toDouble()
        val isMono = snap.monoAudio
        val cfAmount = snap.crossfeedAmount.coerceIn(0.0, 1.0)
        val satAmount = snap.saturationAmount.coerceIn(0.0, 1.0)
        val useLimiter = snap.limiterEnabled
        val cfCoef = if (cfAmount > 0.0) {
            (1.0 - exp(-2.0 * PI * 700.0 / sampleRate.toDouble())).coerceIn(0.0, 1.0)
        } else {
            0.0
        }

        val bytesPerSample = if (isFloat) 4 else 2
        if (channelCount == 2) {
            val frames = remaining / (bytesPerSample * 2)
            for (f in 0 until frames) {
                var l = readSampleNormalized(inBuf, isFloat)
                var r = readSampleNormalized(inBuf, isFloat)

                if (runEq) {
                    l *= preamp
                    r *= preamp
                    for (b in activeStages.indices) {
                        val c = activeStages[b]
                        if (c.isIdentity) continue
                        val idxL = b * 2
                        val yl = c.b0 * l + z1[idxL]
                        z1[idxL] = c.b1 * l - c.a1 * yl + z2[idxL]
                        z2[idxL] = c.b2 * l - c.a2 * yl
                        l = yl

                        val idxR = idxL + 1
                        val yr = c.b0 * r + z1[idxR]
                        z1[idxR] = c.b1 * r - c.a1 * yr + z2[idxR]
                        z2[idxR] = c.b2 * r - c.a2 * yr
                        r = yr
                    }
                }
                if (isMono) {
                    val m = (l + r) * 0.5
                    l = m
                    r = m
                } else if (abs(width - 1.0) > 0.01) {
                    val mid = (l + r) * 0.5
                    val side = (l - r) * 0.5 * width
                    l = mid + side
                    r = mid - side
                }
                l *= leftGain
                r *= rightGain
                if (snap.volumeNormalization) {
                    val energy = 0.5 * (l * l + r * r)
                    rmsEnergySq = rmsEnergySq * 0.9994 + energy * 0.0006
                    val rms = sqrt(rmsEnergySq.coerceAtLeast(1e-8))
                    val desiredGain = if (rms > 0.005) (0.21 / rms).coerceIn(0.32, 2.45) else 1.0
                    val rate = if (desiredGain < currentNormGain) 0.0018 else 0.00025
                    currentNormGain += (desiredGain - currentNormGain) * rate
                    l = softLimitSample(l * currentNormGain, 0.88)
                    r = softLimitSample(r * currentNormGain, 0.88)
                }
                if (cfAmount > 0.0) {
                    val mid = (l + r) * 0.5
                    val side = (l - r) * 0.5
                    cfLow += (side - cfLow) * cfCoef
                    val wet = side + (cfLow - side) * cfAmount
                    l = mid + wet
                    r = mid - wet
                }
                if (satAmount > 0.0) {
                    l = softSaturate(l, satAmount)
                    r = softSaturate(r, satAmount)
                }
                if (useLimiter) {
                    l = softLimitSample(l, 0.955)
                    r = softLimitSample(r, 0.955)
                }

                val outL = l.coerceIn(-1.0, 1.0)
                val outR = r.coerceIn(-1.0, 1.0)
                if (observingSpectrum) {
                    SpectrumAnalyzer.feedStereoSample(outL.toFloat(), outR.toFloat(), 2, sampleRate)
                }
                writeSampleNormalized(out, outL, isFloat)
                writeSampleNormalized(out, outR, isFloat)
            }
        } else {
            val totalSamples = remaining / bytesPerSample
            var ch = 0
            for (i in 0 until totalSamples) {
                var x = readSampleNormalized(inBuf, isFloat) * preamp
                for (b in activeStages.indices) {
                    val c = activeStages[b]
                    if (c.isIdentity) continue
                    val idx = b * channelCount + ch
                    val y = c.b0 * x + z1[idx]
                    z1[idx] = c.b1 * x - c.a1 * y + z2[idx]
                    z2[idx] = c.b2 * x - c.a2 * y
                    x = y
                }
                if (satAmount > 0.0) x = softSaturate(x, satAmount)
                if (useLimiter) x = softLimitSample(x, 0.955)
                val clipped = x.coerceIn(-1.0, 1.0)
                if (observingSpectrum && ch == 0) {
                    SpectrumAnalyzer.feedStereoSample(clipped.toFloat(), clipped.toFloat(), 1, sampleRate)
                }
                writeSampleNormalized(out, clipped, isFloat)
                ch++
                if (ch >= channelCount) ch = 0
            }
        }

        out.flip()
    }

    private fun tapBypassToSpectrum(slice: ByteBuffer, isFloat: Boolean, channelCount: Int, sampleRate: Int) {
        val bytesPerFrame = (if (isFloat) 4 else 2) * channelCount
        val frames = slice.remaining() / bytesPerFrame
        for (f in 0 until frames) {
            val l = readSampleNormalized(slice, isFloat).toFloat()
            val r = if (channelCount >= 2) {
                val second = readSampleNormalized(slice, isFloat).toFloat()
                for (extra in 2 until channelCount) {
                    if (isFloat) slice.float else slice.short
                }
                second
            } else {
                l
            }
            SpectrumAnalyzer.feedStereoSample(l, r, channelCount, sampleRate)
        }
    }

    private fun readSampleNormalized(buf: ByteBuffer, isFloat: Boolean): Double {
        return if (isFloat) buf.float.toDouble() else buf.short.toDouble() / 32768.0
    }

    private fun writeSampleNormalized(buf: ByteBuffer, value: Double, isFloat: Boolean) {
        if (isFloat) {
            buf.putFloat(value.toFloat())
        } else {
            buf.putShort((value * 32767.0).coerceIn(-32768.0, 32767.0).toInt().toShort())
        }
    }

    /** Мягкая «ламповая» сатурация: синусоидальное ограничение с плавным входом. */
    private fun softSaturate(x: Double, amount: Double): Double {
        val drive = 1.0 + amount * 6.0
        val saturated = tanh(drive * x) / tanh(drive)
        return x * (1.0 - amount) + saturated * amount
    }

    private fun softLimitSample(x: Double, threshold: Double = 0.88): Double {
        val ax = abs(x)
        if (ax <= threshold) return x
        val sign = if (x >= 0.0) 1.0 else -1.0
        val headroom = (1.0 - threshold).coerceAtLeast(0.005)
        val over = ax - threshold
        return sign * (threshold + headroom * (over / (over + headroom)))
    }
}
