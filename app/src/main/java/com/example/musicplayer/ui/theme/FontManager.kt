package com.example.musicplayer.ui.theme

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import androidx.compose.material3.Typography
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import java.io.File
import java.io.FileOutputStream

enum class AppFontMode(val title: String, val subtitle: String) {
    GOOGLE_SANS("Google Sans", "Фирменный геометрический шрифт Material 3"),
    SYSTEM("Системный", "Стандартный шрифт вашего устройства"),
    CUSTOM("Свой шрифт (.ttf / .otf)", "Загруженный вручную файл шрифта")
}

object SonoraFontManager {
    private const val PREFS_NAME = "music_player_prefs"
    private const val KEY_FONT_MODE = "app_font_mode"
    private const val KEY_CUSTOM_FONT_NAME = "custom_font_display_name"
    private const val CUSTOM_FONT_FILENAME = "user_custom_font.ttf"
    private const val MAX_FONT_BYTES = 25L * 1024L * 1024L

    var fontMode by mutableStateOf(AppFontMode.GOOGLE_SANS)
        private set

    var customFontName by mutableStateOf<String?>(null)
        private set

    var fontRevision by mutableIntStateOf(0)
        private set

    @Volatile
    private var loaded = false

    fun ensureLoaded(context: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            val appCtx = context.applicationContext
            val sp = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val savedMode = sp.getString(KEY_FONT_MODE, AppFontMode.GOOGLE_SANS.name)
                ?.let { raw -> AppFontMode.entries.firstOrNull { it.name == raw } }
                ?: AppFontMode.GOOGLE_SANS
            val fontFile = File(appCtx.filesDir, CUSTOM_FONT_FILENAME)
            val savedName = sp.getString(KEY_CUSTOM_FONT_NAME, null)
            customFontName = if (fontFile.exists() && fontFile.length() > 128L) savedName else null
            fontMode = if (savedMode == AppFontMode.CUSTOM && customFontName == null) {
                AppFontMode.GOOGLE_SANS
            } else {
                savedMode
            }
            loaded = true
        }
    }

    fun setFontMode(context: Context, mode: AppFontMode) {
        ensureLoaded(context)
        val appCtx = context.applicationContext
        if (mode == AppFontMode.CUSTOM) {
            val f = File(appCtx.filesDir, CUSTOM_FONT_FILENAME)
            if (!f.exists() || f.length() <= 128L) return
        }
        fontMode = mode
        appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_FONT_MODE, mode.name).apply()
        fontRevision++
    }

    /**
     * Безопасно импортирует пользовательский .ttf/.otf шрифт с проверкой заголовков,
     * созданием нативного Typeface и тестовой отрисовкой глифов, чтобы исключить краш.
     */
    fun importCustomFontSafely(context: Context, uri: Uri, displayName: String?): Result<String> {
        val appCtx = context.applicationContext
        val tempFile = File(appCtx.cacheDir, "font_verify_tmp.ttf")
        return try {
            appCtx.contentResolver.openInputStream(uri)?.use { input ->
                val header = ByteArray(4)
                val readHead = input.read(header)
                if (readHead < 4 || !isValidSfntHeader(header)) {
                    return Result.failure(IllegalArgumentException("Файл не является корректным шрифтом TTF или OTF"))
                }
                var totalBytes = 4L
                FileOutputStream(tempFile).use { out ->
                    out.write(header, 0, readHead)
                    val buf = ByteArray(16 * 1024)
                    while (true) {
                        val n = input.read(buf)
                        if (n <= 0) break
                        totalBytes += n
                        if (totalBytes > MAX_FONT_BYTES) {
                            return Result.failure(IllegalArgumentException("Файл шрифта слишком большой (макс. 25 МБ)"))
                        }
                        out.write(buf, 0, n)
                    }
                }
            } ?: return Result.failure(IllegalArgumentException("Не удалось открыть выбранный файл"))

            // Проверяем парсинг движком Android и отрисовку кириллицы/латиницы/цифр
            val nativeTf = Typeface.createFromFile(tempFile)
                ?: return Result.failure(IllegalArgumentException("Система отклонила структуру шрифта"))
            if (nativeTf == Typeface.DEFAULT) {
                return Result.failure(IllegalArgumentException("Повреждённая таблица глифов шрифта"))
            }
            val paint = Paint().apply {
                typeface = nativeTf
                textSize = 36f
            }
            val w = paint.measureText("Sonora Аа Бб 0123")
            if (!w.isFinite() || w <= 4f) {
                return Result.failure(IllegalArgumentException("Шрифт не содержит читаемых глифов"))
            }

            val destFile = File(appCtx.filesDir, CUSTOM_FONT_FILENAME)
            if (destFile.exists()) destFile.delete()
            if (!tempFile.renameTo(destFile)) {
                tempFile.copyTo(destFile, overwrite = true)
            }

            val cleanTitle = (displayName ?: uri.lastPathSegment ?: "Мой шрифт")
                .substringAfterLast('/')
                .substringBeforeLast('.')
                .ifBlank { "Пользовательский шрифт" }

            customFontName = cleanTitle
            fontMode = AppFontMode.CUSTOM
            appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_CUSTOM_FONT_NAME, cleanTitle)
                .putString(KEY_FONT_MODE, AppFontMode.CUSTOM.name)
                .apply()
            fontRevision++
            Result.success(cleanTitle)
        } catch (e: Throwable) {
            Result.failure(IllegalArgumentException("Ошибка проверки шрифта: ${e.message ?: "повреждённый файл"}"))
        } finally {
            runCatching { if (tempFile.exists()) tempFile.delete() }
        }
    }

    private fun isValidSfntHeader(h: ByteArray): Boolean {
        val b0 = h[0].toInt() and 0xFF
        val b1 = h[1].toInt() and 0xFF
        val b2 = h[2].toInt() and 0xFF
        val b3 = h[3].toInt() and 0xFF
        val isTtf = (b0 == 0x00 && b1 == 0x01 && b2 == 0x00 && b3 == 0x00)
        val tag = String(h, Charsets.US_ASCII)
        return isTtf || tag == "OTTO" || tag == "true" || tag == "ttcf"
    }

    fun resolveTypography(context: Context, mode: AppFontMode, revision: Int): Typography {
        val base = Typography()
        val family: FontFamily = when (mode) {
            AppFontMode.SYSTEM -> FontFamily.Default
            AppFontMode.GOOGLE_SANS -> resolveGoogleSansFamily()
            AppFontMode.CUSTOM -> {
                val f = File(context.applicationContext.filesDir, CUSTOM_FONT_FILENAME)
                if (f.exists() && f.length() > 128L) {
                    runCatching {
                        FontFamily(
                            Font(file = f, weight = FontWeight.Normal),
                            Font(file = f, weight = FontWeight.Medium),
                            Font(file = f, weight = FontWeight.SemiBold),
                            Font(file = f, weight = FontWeight.Bold)
                        )
                    }.getOrElse { resolveGoogleSansFamily() }
                } else {
                    resolveGoogleSansFamily()
                }
            }
        }
        if (family == FontFamily.Default) return base
        return Typography(
            displayLarge = base.displayLarge.copy(fontFamily = family),
            displayMedium = base.displayMedium.copy(fontFamily = family),
            displaySmall = base.displaySmall.copy(fontFamily = family),
            headlineLarge = base.headlineLarge.copy(fontFamily = family),
            headlineMedium = base.headlineMedium.copy(fontFamily = family),
            headlineSmall = base.headlineSmall.copy(fontFamily = family),
            titleLarge = base.titleLarge.copy(fontFamily = family),
            titleMedium = base.titleMedium.copy(fontFamily = family),
            titleSmall = base.titleSmall.copy(fontFamily = family),
            bodyLarge = base.bodyLarge.copy(fontFamily = family),
            bodyMedium = base.bodyMedium.copy(fontFamily = family),
            bodySmall = base.bodySmall.copy(fontFamily = family),
            labelLarge = base.labelLarge.copy(fontFamily = family),
            labelMedium = base.labelMedium.copy(fontFamily = family),
            labelSmall = base.labelSmall.copy(fontFamily = family)
        )
    }

    private fun resolveGoogleSansFamily(): FontFamily {
        return runCatching {
            val tf = Typeface.create("google-sans", Typeface.NORMAL)
            if (tf != null && tf != Typeface.DEFAULT && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                FontFamily(tf)
            } else {
                FontFamily.SansSerif
            }
        }.getOrDefault(FontFamily.SansSerif)
    }
}
