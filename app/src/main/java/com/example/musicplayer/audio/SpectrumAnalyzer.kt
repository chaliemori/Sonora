package com.example.musicplayer.audio

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Реалтайм DSP-анализатор спектра и стерео Peak/RMS индикатор уровня.
 * Берёт PCM-поток напрямую с выхода [ParametricEqAudioProcessor] (не требует `RECORD_AUDIO`),
 * считает 1024-точечное БПФ (FFT) по 32 логарифмическим полосам с удержанием пиков (peak hold),
 * а также поканальный уровень L/R Peak, RMS в dBFS и флаг клиппинга.
 */
object SpectrumAnalyzer {

    const val BAR_COUNT = 32
    private const val FFT_SIZE = 1024
    private const val MIN_HZ = 32f
    private const val MAX_HZ = 18000f
    private const val UPDATE_INTERVAL_MS = 33L
    private const val CLIP_HOLD_MS = 1400L

    var supported by mutableStateOf(true)
        private set

    var hasSignal by mutableStateOf(false)
        private set

    var levels by mutableStateOf(List(BAR_COUNT) { 0f })
        private set

    var peakHold by mutableStateOf(List(BAR_COUNT) { 0f })
        private set

    var leftPeakDb by mutableFloatStateOf(-60f)
        private set

    var rightPeakDb by mutableFloatStateOf(-60f)
        private set

    var leftRmsDb by mutableFloatStateOf(-60f)
        private set

    var rightRmsDb by mutableFloatStateOf(-60f)
        private set

    var isClipping by mutableStateOf(false)
        private set

    var sampleRateHz by mutableIntStateOf(48000)
        private set

    @Volatile
    var isObserving: Boolean = false
        private set

    private val mainHandler = Handler(Looper.getMainLooper())
    private val feedLock = Any()

    // Кольцевой буфер моно-сигнала для БПФ.
    private val ring = FloatArray(FFT_SIZE)
    private var ringWrite = 0
    private var currentSampleRate = 48000

    // Пик-аккумуляторы между кадрами отрисовки.
    private var accPeakL = 0f
    private var accPeakR = 0f
    private var accSqSumL = 0.0
    private var accSqSumR = 0.0
    private var accSamples = 0
    private var clipUntilMs = 0L
    private var lastFrameMs = 0L
    private var lastDecayMs = 0L

    // Рабочие буферы для БПФ (переиспользуются без аллокаций).
    private val fftRe = FloatArray(FFT_SIZE)
    private val fftIm = FloatArray(FFT_SIZE)
    private val hannWindow = FloatArray(FFT_SIZE) { i ->
        (0.5 * (1.0 - cos(2.0 * PI * i / (FFT_SIZE - 1)))).toFloat()
    }
    private val smoothedBars = FloatArray(BAR_COUNT)
    private val holdBars = FloatArray(BAR_COUNT)
    private var smoothRmsL = -60f
    private var smoothRmsR = -60f
    private var smoothPeakL = -60f
    private var smoothPeakR = -60f

    // Предрассчитанные таблицы для FFT_SIZE.
    private val bitReversed = IntArray(FFT_SIZE).apply {
        val bits = 10
        for (i in 0 until FFT_SIZE) {
            var rev = 0
            var x = i
            for (b in 0 until bits) {
                rev = (rev shl 1) or (x and 1)
                x = x ushr 1
            }
            this[i] = rev
        }
    }

    private var attachDepth = 0

    private val decayRunnable = object : Runnable {
        override fun run() {
            if (!isObserving) return
            val now = SystemClock.uptimeMillis()
            if (now - lastFrameMs > 90L) {
                decayMeters(now)
            }
            mainHandler.postDelayed(this, 60L)
        }
    }

    fun attach(@Suppress("UNUSED_PARAMETER") audioSessionId: Int = 0) {
        synchronized(feedLock) {
            attachDepth++
            isObserving = true
            supported = true
        }
        mainHandler.post {
            mainHandler.removeCallbacks(decayRunnable)
            mainHandler.postDelayed(decayRunnable, 60L)
        }
    }

    fun detach() {
        val stop = synchronized(feedLock) {
            attachDepth = max(0, attachDepth - 1)
            if (attachDepth == 0) {
                isObserving = false
                accPeakL = 0f
                accPeakR = 0f
                accSqSumL = 0.0
                accSqSumR = 0.0
                accSamples = 0
                true
            } else {
                false
            }
        }
        if (stop) {
            mainHandler.post {
                mainHandler.removeCallbacks(decayRunnable)
                hasSignal = false
                levels = List(BAR_COUNT) { 0f }
                peakHold = List(BAR_COUNT) { 0f }
                leftPeakDb = -60f
                rightPeakDb = -60f
                leftRmsDb = -60f
                rightRmsDb = -60f
                isClipping = false
            }
        }
    }

    /**
     * Скармливает сэмплы из аудиопроцессора. Вызывается только при открытом экране эквалайзера.
     */
    fun feedStereoSample(left: Float, right: Float, channelCount: Int, sampleRate: Int) {
        if (!isObserving) return
        val mono = if (channelCount <= 1) left else 0.5f * (left + right)
        val rVal = if (channelCount <= 1) left else right

        synchronized(feedLock) {
            if (!isObserving) return
            currentSampleRate = sampleRate.coerceAtLeast(8000)
            ring[ringWrite] = mono.coerceIn(-2f, 2f)
            ringWrite = (ringWrite + 1) and (FFT_SIZE - 1)

            val al = abs(left)
            val ar = abs(rVal)
            if (al > accPeakL) accPeakL = al
            if (ar > accPeakR) accPeakR = ar
            accSqSumL += left.toDouble() * left.toDouble()
            accSqSumR += rVal.toDouble() * rVal.toDouble()
            accSamples++

            val now = SystemClock.uptimeMillis()
            if (al >= 0.992f || ar >= 0.992f) {
                clipUntilMs = now + CLIP_HOLD_MS
            }

            if (now - lastFrameMs >= UPDATE_INTERVAL_MS && accSamples >= 64) {
                lastFrameMs = now
                computeAndDispatchLocked(now)
            }
        }
    }

    private fun computeAndDispatchLocked(now: Long) {
        val sr = currentSampleRate
        val count = accSamples.coerceAtLeast(1)
        val peakL = accPeakL
        val peakR = accPeakR
        val rmsL = sqrt(accSqSumL / count).toFloat()
        val rmsR = sqrt(accSqSumR / count).toFloat()
        accPeakL = 0f
        accPeakR = 0f
        accSqSumL = 0.0
        accSqSumR = 0.0
        accSamples = 0

        val peakLDb = linearToDb(peakL)
        val peakRDb = linearToDb(peakR)
        val rmsLDb = linearToDb(rmsL)
        val rmsRDb = linearToDb(rmsR)
        smoothPeakL = max(peakLDb, smoothPeakL - 1.8f).coerceIn(-60f, 3f)
        smoothPeakR = max(peakRDb, smoothPeakR - 1.8f).coerceIn(-60f, 3f)
        smoothRmsL = smoothRmsL + (rmsLDb - smoothRmsL) * 0.35f
        smoothRmsR = smoothRmsR + (rmsRDb - smoothRmsR) * 0.35f

        // Копируем кольцо в порядке времени с окном Ханна.
        var idx = ringWrite
        for (i in 0 until FFT_SIZE) {
            val rev = bitReversed[i]
            fftRe[rev] = ring[idx] * hannWindow[i]
            fftIm[rev] = 0f
            idx = (idx + 1) and (FFT_SIZE - 1)
        }

        // Итеративный Radix-2 Cooley-Tukey FFT.
        var size = 2
        while (size <= FFT_SIZE) {
            val half = size ushr 1
            val angle = -2.0 * PI / size
            val wStepRe = cos(angle).toFloat()
            val wStepIm = sin(angle).toFloat()
            var start = 0
            while (start < FFT_SIZE) {
                var wRe = 1f
                var wIm = 0f
                for (k in 0 until half) {
                    val even = start + k
                    val odd = even + half
                    val tRe = wRe * fftRe[odd] - wIm * fftIm[odd]
                    val tIm = wRe * fftIm[odd] + wIm * fftRe[odd]
                    fftRe[odd] = fftRe[even] - tRe
                    fftIm[odd] = fftIm[even] - tIm
                    fftRe[even] += tRe
                    fftIm[even] += tIm
                    val nextWRe = wRe * wStepRe - wIm * wStepIm
                    wIm = wRe * wStepIm + wIm * wStepRe
                    wRe = nextWRe
                }
                start += size
            }
            size = size shl 1
        }

        val halfBins = FFT_SIZE / 2
        val binHz = sr.toFloat() / FFT_SIZE.toFloat()
        val minLog = log10(MIN_HZ)
        val maxLog = log10(min(MAX_HZ, sr * 0.46f).coerceAtLeast(MIN_HZ + 500f))
        val scaleNorm = 2.0f / (FFT_SIZE * 0.5f) // Нормализация под окно Ханна

        var signalFound = peakL > 0.0005f || peakR > 0.0005f
        val nextBars = ArrayList<Float>(BAR_COUNT)
        val nextHold = ArrayList<Float>(BAR_COUNT)

        for (bar in 0 until BAR_COUNT) {
            val fLow = 10f.pow(minLog + (maxLog - minLog) * (bar / BAR_COUNT.toFloat()))
            val fHigh = 10f.pow(minLog + (maxLog - minLog) * ((bar + 1) / BAR_COUNT.toFloat()))
            val from = (fLow / binHz).toInt().coerceIn(1, halfBins - 1)
            val to = (fHigh / binHz).toInt().coerceIn(from + 1, halfBins)

            var maxMag = 0f
            for (b in from until to) {
                val re = fftRe[b]
                val im = fftIm[b]
                val m = sqrt(re * re + im * im) * scaleNorm
                if (m > maxMag) maxMag = m
            }

            // Компенсация наклона спектра (~+2.5 dB/окт вверх для визуально ровного розового баланса)
            val tiltGain = 1f + (bar / BAR_COUNT.toFloat()) * 1.4f
            val db = 20f * log10((maxMag * tiltGain).coerceAtLeast(1e-5f))
            // Отображаем диапазон -62 dBFS .. -2 dBFS -> 0f .. 1f
            val target = ((db + 62f) / 60f).coerceIn(0f, 1f)
            val prev = smoothedBars[bar]
            val smooth = if (target >= prev) prev + (target - prev) * 0.55f else prev * 0.78f + target * 0.22f
            smoothedBars[bar] = smooth
            if (smooth > holdBars[bar]) {
                holdBars[bar] = smooth
            } else {
                holdBars[bar] = (holdBars[bar] - 0.018f).coerceAtLeast(smooth)
            }
            if (smooth > 0.02f) signalFound = true
            nextBars.add(smooth)
            nextHold.add(holdBars[bar])
        }

        val pL = smoothPeakL
        val pR = smoothPeakR
        val rL = smoothRmsL
        val rR = smoothRmsR
        val clip = now < clipUntilMs

        mainHandler.post {
            sampleRateHz = sr
            hasSignal = signalFound
            levels = nextBars
            peakHold = nextHold
            leftPeakDb = pL
            rightPeakDb = pR
            leftRmsDb = rL
            rightRmsDb = rR
            isClipping = clip
        }
    }

    private fun decayMeters(now: Long) {
        if (now - lastDecayMs < 45L) return
        lastDecayMs = now
        val nextBars = MutableList(BAR_COUNT) { 0f }
        val nextHold = MutableList(BAR_COUNT) { 0f }
        var anyAlive = false
        synchronized(feedLock) {
            for (i in 0 until BAR_COUNT) {
                smoothedBars[i] *= 0.80f
                holdBars[i] = max(0f, holdBars[i] - 0.03f)
                if (smoothedBars[i] < 0.005f) smoothedBars[i] = 0f
                if (smoothedBars[i] > 0f || holdBars[i] > 0f) anyAlive = true
                nextBars[i] = smoothedBars[i]
                nextHold[i] = holdBars[i]
            }
            smoothPeakL = max(-60f, smoothPeakL - 3.5f)
            smoothPeakR = max(-60f, smoothPeakR - 3.5f)
            smoothRmsL = max(-60f, smoothRmsL - 3.5f)
            smoothRmsR = max(-60f, smoothRmsR - 3.5f)
        }
        val clip = now < clipUntilMs
        levels = nextBars
        peakHold = nextHold
        leftPeakDb = smoothPeakL
        rightPeakDb = smoothPeakR
        leftRmsDb = smoothRmsL
        rightRmsDb = smoothRmsR
        isClipping = clip
        hasSignal = anyAlive
    }

    private fun linearToDb(amp: Float): Float {
        if (amp <= 0.001f) return -60f
        return (20f * log10(amp)).coerceIn(-60f, 3f)
    }
}
