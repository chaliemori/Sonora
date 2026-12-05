package com.example.musicplayer.ui.screens

import android.net.Uri
import android.provider.DocumentsContract
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import com.example.musicplayer.ui.components.SonoraMotion
import com.example.musicplayer.ui.components.sonoraPressScale
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.musicplayer.audio.AudioEffectsController
import com.example.musicplayer.data.LibraryFilterPrefs
import com.example.musicplayer.data.LocalTrack
import com.example.musicplayer.ui.components.EqualizerBottomSheet
import com.example.musicplayer.ui.theme.LyricsStyle
import com.example.musicplayer.ui.theme.MonetMode
import com.example.musicplayer.ui.theme.MonetPresetSwatches
import com.example.musicplayer.ui.theme.NowPlayingStyle
import com.example.musicplayer.ui.theme.PaletteStyle
import com.example.musicplayer.ui.theme.resolveMusicColorScheme

private enum class SettingsSection(val title: String) {
    MAIN("Настройки"),
    APPEARANCE("Темы и палитры"),
    PLAYER_STYLE("Экран «Сейчас играет»"),
    SOUND("Звук, эквалайзер и кроссфейд"),
    FOLDERS("Папки с музыкой"),
    LIBRARY("Библиотека и фильтры"),
    SYSTEM("Интерфейс и память")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    darkTheme: Boolean,
    amoledTheme: Boolean,
    playerStyle: NowPlayingStyle = NowPlayingStyle.CARD,
    lyricsStyle: LyricsStyle = LyricsStyle.APPLE_MUSIC,
    crossfadeSec: Int = 0,
    landscapeNavOnRight: Boolean,
    hideDuplicates: Boolean = true,
    ignoreJunkFolders: Boolean = true,
    autoRefreshLibrary: Boolean = true,
    minDurationSec: Int = 15,
    monetMode: MonetMode,
    paletteStyle: PaletteStyle = PaletteStyle.TONAL_SPOT,
    coverAccent: Color = Color(0xFF6750A4),
    customSeedColor: Color,
    tracksCount: Int,
    coverCacheSizeMb: String,
    selectedFolderUris: List<Uri> = emptyList(),
    folderGroups: Map<String, List<LocalTrack>> = emptyMap(),
    bottomPaddingDp: Int,
    onToggleDarkTheme: (Boolean) -> Unit,
    onToggleAmoledTheme: (Boolean) -> Unit,
    onSelectPlayerStyle: (NowPlayingStyle) -> Unit = {},
    onSelectLyricsStyle: (LyricsStyle) -> Unit = {},
    onSelectCrossfadeSec: (Int) -> Unit = {},
    onToggleLandscapeNavOnRight: (Boolean) -> Unit,
    onToggleHideDuplicates: (Boolean) -> Unit = {},
    onToggleIgnoreJunkFolders: (Boolean) -> Unit = {},
    onToggleAutoRefreshLibrary: (Boolean) -> Unit = {},
    onSelectMinDurationSec: (Int) -> Unit = {},
    onSelectMonetMode: (MonetMode) -> Unit,
    onSelectPaletteStyle: (PaletteStyle) -> Unit = {},
    onSelectCustomColor: (Color) -> Unit,
    onAddFolderClick: () -> Unit = {},
    onRemoveFolderClick: (Uri) -> Unit = {},
    importedUris: List<Uri> = emptyList(),
    onImportFilesClick: () -> Unit = {},
    onRemoveImportedUri: (Uri) -> Unit = {},
    onOpenFolderTracks: (String, List<LocalTrack>) -> Unit = { _, _ -> },
    onRefreshLibrary: () -> Unit,
    onClearCoverCache: () -> Unit
) {
    var currentSection by remember { mutableStateOf(SettingsSection.MAIN) }
    var showEqSheet by remember { mutableStateOf(false) }

    BackHandler(enabled = currentSection != SettingsSection.MAIN) {
        currentSection = SettingsSection.MAIN
    }

    val cardShape = RoundedCornerShape(24.dp)
    val cardColor = MaterialTheme.colorScheme.surfaceContainerLow

    AnimatedContent(
        targetState = currentSection,
        transitionSpec = {
            val forward = targetState != SettingsSection.MAIN
            SonoraMotion.spatialSlideFade(if (forward) 1 else -1)
        },
        label = "settingsSubMenu"
    ) { section ->
        Column(modifier = Modifier.fillMaxSize()) {
            if (section != SettingsSection.MAIN) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { currentSection = SettingsSection.MAIN }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Назад",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = section.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 6.dp,
                    bottom = bottomPaddingDp.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (section) {
                    SettingsSection.MAIN -> {
                        item(key = "menu_appearance") {
                            SettingsCategoryCard(
                                title = "Темы и палитры",
                                subtitle = "${monetMode.title} • ${if (darkTheme) if (amoledTheme) "AMOLED" else "Тёмная" else "Светлая"}",
                                icon = Icons.Rounded.Palette,
                                badgeColor = Color(0xFF7C4DFF),
                                onClick = { currentSection = SettingsSection.APPEARANCE }
                            )
                        }
                        item(key = "menu_player_style") {
                            SettingsCategoryCard(
                                title = "Экран «Сейчас играет»",
                                subtitle = "${playerStyle.title} • Текст: ${lyricsStyle.title}",
                                icon = Icons.Rounded.Album,
                                badgeColor = Color(0xFF0288D1),
                                onClick = { currentSection = SettingsSection.PLAYER_STYLE }
                            )
                        }
                        item(key = "menu_folders") {
                            SettingsCategoryCard(
                                title = "Папки с музыкой",
                                subtitle = "Выбрано: ${selectedFolderUris.size} • Найдено: ${folderGroups.size}",
                                icon = Icons.Rounded.Folder,
                                badgeColor = Color(0xFF2E7D32),
                                onClick = { currentSection = SettingsSection.FOLDERS }
                            )
                        }
                        item(key = "menu_library") {
                            SettingsCategoryCard(
                                title = "Библиотека и фильтры",
                                subtitle = "Треков: $tracksCount • Дубликаты, мусор, порог ${minDurationSec}с",
                                icon = Icons.Rounded.FilterList,
                                badgeColor = Color(0xFFEF6C00),
                                onClick = { currentSection = SettingsSection.LIBRARY }
                            )
                        }
                        item(key = "menu_eq") {
                            val peqActive = com.example.musicplayer.audio.ParametricEqController.enabled
                            val eqPart = when {
                                peqActive -> "Параметрический EQ: ${com.example.musicplayer.audio.ParametricEqController.selectedPresetName}"
                                AudioEffectsController.eqEnabled -> "Эквалайзер: ${AudioEffectsController.selectedPresetName}"
                                else -> "Графический и параметрический EQ"
                            }
                            val cfPart = if (crossfadeSec > 0) "Кроссфейд ${crossfadeSec}с" else "Кроссфейд выкл."
                            SettingsCategoryCard(
                                title = "Звук, эквалайзер и кроссфейд",
                                subtitle = "$eqPart • $cfPart",
                                icon = Icons.Rounded.GraphicEq,
                                badgeColor = Color(0xFFC2185B),
                                onClick = { currentSection = SettingsSection.SOUND }
                            )
                        }
                        item(key = "menu_system") {
                            SettingsCategoryCard(
                                title = "Интерфейс и память",
                                subtitle = "Кэш обложек: $coverCacheSizeMb МБ • Sonora v1.3",
                                icon = Icons.Rounded.Info,
                                badgeColor = Color(0xFF546E7A),
                                onClick = { currentSection = SettingsSection.SYSTEM }
                            )
                        }
                    }

                    SettingsSection.APPEARANCE -> {
                        item(key = "palette_style_preview_card") {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = cardShape,
                                color = cardColor
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    PlayerThemePreviewMockup(
                                        playerStyle = playerStyle,
                                        monetMode = monetMode,
                                        paletteStyle = paletteStyle,
                                        darkTheme = darkTheme,
                                        amoledTheme = amoledTheme,
                                        coverAccent = coverAccent,
                                        customSeedColor = customSeedColor
                                    )

                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = "Palette style",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Стиль генерации палитры для интерфейса плеера.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            PaletteStyle.entries.forEach { pStyle ->
                                                val isSelected = paletteStyle == pStyle
                                                val previewSch = resolveMusicColorScheme(
                                                    darkTheme = darkTheme,
                                                    amoledTheme = amoledTheme,
                                                    monetMode = monetMode,
                                                    paletteStyle = pStyle,
                                                    coverAccent = coverAccent,
                                                    customSeedColor = customSeedColor
                                                )
                                                val swatchScale by animateFloatAsState(
                                                    targetValue = if (isSelected) 1.07f else 1f,
                                                    animationSpec = spring(dampingRatio = 0.88f, stiffness = 336f),
                                                    label = "paletteSwatchScale"
                                                )
                                                val borderW by animateDpAsState(
                                                    targetValue = if (isSelected) 2.5.dp else 1.dp,
                                                    animationSpec = SonoraMotion.emphasizedTween(180 + 100),
                                                    label = "paletteBorderW"
                                                )
                                                val borderColor by animateColorAsState(
                                                    targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                                    animationSpec = SonoraMotion.emphasizedTween(200 + 100),
                                                    label = "paletteBorderColor"
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .size(48.dp)
                                                        .graphicsLayer {
                                                            scaleX = swatchScale
                                                            scaleY = swatchScale
                                                        }
                                                        .clip(RoundedCornerShape(16.dp))
                                                        .border(
                                                            width = borderW,
                                                            color = borderColor,
                                                            shape = RoundedCornerShape(16.dp)
                                                        )
                                                        .clickable { onSelectPaletteStyle(pStyle) }
                                                        .padding(4.dp)
                                                ) {
                                                    Canvas(modifier = Modifier.fillMaxSize().clip(CircleShape)) {
                                                        val halfW = size.width / 2f
                                                        val halfH = size.height / 2f
                                                        drawRect(previewSch.primary, Offset(0f, 0f), Size(halfW, halfH))
                                                        drawRect(previewSch.tertiary, Offset(halfW, 0f), Size(halfW, halfH))
                                                        drawRect(previewSch.secondaryContainer, Offset(0f, halfH), Size(halfW, halfH))
                                                        drawRect(previewSch.surfaceContainerHighest, Offset(halfW, halfH), Size(halfW, halfH))
                                                    }
                                                }
                                            }
                                        }

                                        Text(
                                            text = paletteStyle.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.surfaceContainerHighest
                                        ) {
                                            Text(
                                                text = paletteStyle.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        item(key = "theme_switches") {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = cardShape,
                                color = cardColor
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "Режимы темы",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    SettingsSwitchRow(
                                        icon = Icons.Rounded.DarkMode,
                                        title = "Тёмная тема",
                                        subtitle = if (darkTheme) "Включена" else "Светлый режим",
                                        checked = darkTheme,
                                        onCheckedChange = onToggleDarkTheme
                                    )

                                    SettingsSwitchRow(
                                        icon = Icons.Rounded.Contrast,
                                        title = "AMOLED чёрный фон",
                                        subtitle = "Чистый #000000 фон для OLED-экранов",
                                        checked = darkTheme && amoledTheme,
                                        onCheckedChange = { enabled ->
                                            if (enabled && !darkTheme) onToggleDarkTheme(true)
                                            onToggleAmoledTheme(enabled)
                                        }
                                    )
                                }
                            }
                        }

                        item(key = "design_system_card") {
                            val dsCtx = LocalContext.current
                            com.example.musicplayer.ui.theme.SonoraDesignPrefs.ensureLoaded(dsCtx)
                            val curDesign = com.example.musicplayer.ui.theme.SonoraDesignPrefs.designSystem
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = cardShape,
                                color = cardColor
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "Стиль интерфейса всего приложения",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    com.example.musicplayer.ui.theme.AppDesignSystem.entries.forEach { sys ->
                                        val isSel = curDesign == sys
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(
                                                    if (isSel) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                                                    else MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f)
                                                )
                                                .border(
                                                    width = if (isSel) 1.5.dp else 0.dp,
                                                    color = if (isSel) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                    shape = RoundedCornerShape(16.dp)
                                                )
                                                .clickable {
                                                    com.example.musicplayer.ui.theme.SonoraDesignPrefs.setDesignSystem(dsCtx, sys)
                                                    if (sys == com.example.musicplayer.ui.theme.AppDesignSystem.APPLE_FROST_GLASS) {
                                                        onSelectPlayerStyle(NowPlayingStyle.APPLE_MUSIC)
                                                    } else if (playerStyle == NowPlayingStyle.APPLE_MUSIC) {
                                                        onSelectPlayerStyle(NowPlayingStyle.EXPRESSIVE)
                                                    }
                                                }
                                                .padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = sys.title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = sys.subtitle,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            RadioButton(
                                                selected = isSel,
                                                onClick = {
                                                    com.example.musicplayer.ui.theme.SonoraDesignPrefs.setDesignSystem(dsCtx, sys)
                                                    if (sys == com.example.musicplayer.ui.theme.AppDesignSystem.APPLE_FROST_GLASS) {
                                                        onSelectPlayerStyle(NowPlayingStyle.APPLE_MUSIC)
                                                    } else if (playerStyle == NowPlayingStyle.APPLE_MUSIC) {
                                                        onSelectPlayerStyle(NowPlayingStyle.EXPRESSIVE)
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item(key = "font_selector_card") {
                            val fontCtx = LocalContext.current
                            com.example.musicplayer.ui.theme.SonoraFontManager.ensureLoaded(fontCtx)
                            val currentFontMode = com.example.musicplayer.ui.theme.SonoraFontManager.fontMode
                            val customFontTitle = com.example.musicplayer.ui.theme.SonoraFontManager.customFontName

                            val fontPickerLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
                                contract = androidx.activity.result.contract.ActivityResultContracts.OpenDocument()
                            ) { uri ->
                                if (uri != null) {
                                    var dispName: String? = null
                                    runCatching {
                                        fontCtx.contentResolver.query(
                                            uri,
                                            arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),
                                            null, null, null
                                        )?.use { c ->
                                            if (c.moveToFirst()) {
                                                val idx = c.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                                                if (idx >= 0) dispName = c.getString(idx)
                                            }
                                        }
                                    }
                                    val res = com.example.musicplayer.ui.theme.SonoraFontManager.importCustomFontSafely(
                                        context = fontCtx,
                                        uri = uri,
                                        displayName = dispName
                                    )
                                    res.onSuccess { name ->
                                        Toast.makeText(fontCtx, "Шрифт «$name» применён", Toast.LENGTH_SHORT).show()
                                    }.onFailure { err ->
                                        Toast.makeText(fontCtx, err.message ?: "Некорректный файл шрифта", Toast.LENGTH_LONG).show()
                                    }
                                }
                            }

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = cardShape,
                                color = cardColor
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "Шрифт интерфейса",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    com.example.musicplayer.ui.theme.AppFontMode.entries.forEach { fMode ->
                                        val isSel = currentFontMode == fMode
                                        val isCustomAvailable = fMode != com.example.musicplayer.ui.theme.AppFontMode.CUSTOM || customFontTitle != null
                                        val subLabel = if (fMode == com.example.musicplayer.ui.theme.AppFontMode.CUSTOM && customFontTitle != null) {
                                            "Файл: $customFontTitle"
                                        } else {
                                            fMode.subtitle
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(
                                                    if (isSel) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                                                    else MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f)
                                                )
                                                .border(
                                                    width = if (isSel) 1.5.dp else 0.dp,
                                                    color = if (isSel) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                    shape = RoundedCornerShape(16.dp)
                                                )
                                                .clickable {
                                                    if (isCustomAvailable) {
                                                        com.example.musicplayer.ui.theme.SonoraFontManager.setFontMode(fontCtx, fMode)
                                                    } else {
                                                        fontPickerLauncher.launch(arrayOf("font/ttf", "font/otf", "application/x-font-ttf", "application/octet-stream", "*/*"))
                                                    }
                                                }
                                                .padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = fMode.title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = subLabel,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            RadioButton(
                                                selected = isSel,
                                                onClick = {
                                                    if (isCustomAvailable) {
                                                        com.example.musicplayer.ui.theme.SonoraFontManager.setFontMode(fontCtx, fMode)
                                                    } else {
                                                        fontPickerLauncher.launch(arrayOf("font/ttf", "font/otf", "application/x-font-ttf", "application/octet-stream", "*/*"))
                                                    }
                                                }
                                            )
                                        }
                                    }

                                    FilledTonalButton(
                                        onClick = {
                                            fontPickerLauncher.launch(arrayOf("font/ttf", "font/otf", "application/x-font-ttf", "application/octet-stream", "*/*"))
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = CircleShape
                                    ) {
                                        Text(
                                            text = if (customFontTitle != null) "Заменить свой шрифт (.ttf / .otf)" else "Выбрать файл шрифта (.ttf / .otf)"
                                        )
                                    }
                                }
                            }
                        }

                        item(key = "palettes_card") {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = cardShape,
                                color = cardColor
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "Источник цвета",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = monetMode.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    val monetSwatchCtx = LocalContext.current
                                    val systemDynamicSwatch = remember(monetSwatchCtx) {
                                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                                            runCatching { Color(monetSwatchCtx.getColor(android.R.color.system_accent1_500)) }
                                                .getOrDefault(MonetMode.SYSTEM_DYNAMIC.previewColor)
                                        } else {
                                            MonetMode.SYSTEM_DYNAMIC.previewColor
                                        }
                                    }

                                    LazyRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        items(MonetMode.entries.filter { it != MonetMode.CUSTOM }) { mode ->
                                            val isSelected = monetMode == mode
                                            val modeSwatchColor = when (mode) {
                                                MonetMode.COVER_AUTO -> coverAccent
                                                MonetMode.SYSTEM_DYNAMIC -> systemDynamicSwatch
                                                else -> mode.previewColor
                                            }
                                            val modeScale by animateFloatAsState(
                                                targetValue = if (isSelected) 1.06f else 1f,
                                                animationSpec = spring(dampingRatio = 0.88f, stiffness = 336f),
                                                label = "monetModeScale"
                                            )
                                            val modeBorderW by animateDpAsState(
                                                targetValue = if (isSelected) 2.5.dp else 1.dp,
                                                animationSpec = SonoraMotion.emphasizedTween(180 + 100),
                                                label = "monetModeBorderW"
                                            )
                                            val modeBorderColor by animateColorAsState(
                                                targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                                animationSpec = SonoraMotion.emphasizedTween(200 + 100),
                                                label = "monetModeBorderColor"
                                            )
                                            val modeLabelColor by animateColorAsState(
                                                targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                animationSpec = SonoraMotion.emphasizedTween(180 + 100),
                                                label = "monetModeLabelColor"
                                            )
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .clickable { onSelectMonetMode(mode) }
                                                    .padding(4.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(46.dp)
                                                        .graphicsLayer {
                                                            scaleX = modeScale
                                                            scaleY = modeScale
                                                        }
                                                        .clip(RoundedCornerShape(15.dp))
                                                        .background(modeSwatchColor.copy(alpha = 0.22f))
                                                        .border(
                                                            width = modeBorderW,
                                                            color = modeBorderColor,
                                                            shape = RoundedCornerShape(15.dp)
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(24.dp)
                                                            .clip(CircleShape)
                                                            .background(modeSwatchColor)
                                                    )
                                                }
                                                Text(
                                                    text = mode.title.substringBefore(" "),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = modeLabelColor,
                                                    maxLines = 1
                                                )
                                            }
                                        }

                                        items(MonetPresetSwatches) { (name, swatchColor) ->
                                            val isChosen = monetMode == MonetMode.CUSTOM &&
                                                customSeedColor.toArgb() == swatchColor.toArgb()
                                            val swatchScale by animateFloatAsState(
                                                targetValue = if (isChosen) 1.06f else 1f,
                                                animationSpec = spring(dampingRatio = 0.88f, stiffness = 336f),
                                                label = "customSwatchScale"
                                            )
                                            val swatchBorderW by animateDpAsState(
                                                targetValue = if (isChosen) 2.5.dp else 1.dp,
                                                animationSpec = SonoraMotion.emphasizedTween(180 + 100),
                                                label = "customSwatchBorderW"
                                            )
                                            val swatchBorderColor by animateColorAsState(
                                                targetValue = if (isChosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                                animationSpec = SonoraMotion.emphasizedTween(200 + 100),
                                                label = "customSwatchBorderColor"
                                            )
                                            val swatchLabelColor by animateColorAsState(
                                                targetValue = if (isChosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                animationSpec = SonoraMotion.emphasizedTween(180 + 100),
                                                label = "customSwatchLabelColor"
                                            )
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .clickable {
                                                        onSelectCustomColor(swatchColor)
                                                        onSelectMonetMode(MonetMode.CUSTOM)
                                                    }
                                                    .padding(4.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(46.dp)
                                                        .graphicsLayer {
                                                            scaleX = swatchScale
                                                            scaleY = swatchScale
                                                        }
                                                        .clip(RoundedCornerShape(15.dp))
                                                        .background(swatchColor.copy(alpha = 0.22f))
                                                        .border(
                                                            width = swatchBorderW,
                                                            color = swatchBorderColor,
                                                            shape = RoundedCornerShape(15.dp)
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(24.dp)
                                                            .clip(CircleShape)
                                                            .background(swatchColor)
                                                    )
                                                }
                                                Text(
                                                    text = name.substringBefore(" "),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Medium,
                                                    color = swatchLabelColor,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }

                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceContainerHighest
                                    ) {
                                        Text(
                                            text = "Выбрано: ${monetMode.title}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    SettingsSection.PLAYER_STYLE -> {
                        item(key = "player_style_preview_card") {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = cardShape,
                                color = cardColor
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    PlayerThemePreviewMockup(
                                        playerStyle = playerStyle,
                                        monetMode = monetMode,
                                        paletteStyle = paletteStyle,
                                        darkTheme = darkTheme,
                                        amoledTheme = amoledTheme,
                                        coverAccent = coverAccent,
                                        customSeedColor = customSeedColor
                                    )
                                }
                            }
                        }
                        item(key = "player_style_options") {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = cardShape,
                                color = cardColor
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Text(
                                        text = "Оформление плеера",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    NowPlayingStyle.entries.forEach { style ->
                                        val selected = playerStyle == style
                                        val rowBg by animateColorAsState(
                                            targetValue = if (selected) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                                            else MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f),
                                            animationSpec = SonoraMotion.emphasizedTween(200 + 100),
                                            label = "playerStyleBg"
                                        )
                                        val rowBorderW by animateDpAsState(
                                            targetValue = if (selected) 1.5.dp else 0.dp,
                                            animationSpec = SonoraMotion.emphasizedTween(180 + 100),
                                            label = "playerStyleBorderW"
                                        )
                                        val rowBorderColor by animateColorAsState(
                                            targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                            animationSpec = SonoraMotion.emphasizedTween(200 + 100),
                                            label = "playerStyleBorderColor"
                                        )
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(18.dp))
                                                .background(rowBg)
                                                .border(
                                                    width = rowBorderW,
                                                    color = rowBorderColor,
                                                    shape = RoundedCornerShape(18.dp)
                                                )
                                                .clickable { onSelectPlayerStyle(style) }
                                                .padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(width = 44.dp, height = 74.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                                                    .padding(4.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                val accent = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                                                val soft = MaterialTheme.colorScheme.secondaryContainer
                                                when (style) {
                                                    NowPlayingStyle.FULL_BLEED -> Box(
                                                        Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp))
                                                            .background(Brush.verticalGradient(listOf(accent, Color.Transparent)))
                                                    )
                                                    NowPlayingStyle.ORBIT -> Box(
                                                        Modifier.size(26.dp).border(2.dp, accent, CircleShape).padding(4.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) { Box(Modifier.fillMaxSize().clip(CircleShape).background(accent)) }
                                                    NowPlayingStyle.MATERIAL_CLEAN -> Column(
                                                        Modifier.fillMaxSize(),
                                                        verticalArrangement = Arrangement.SpaceBetween,
                                                        horizontalAlignment = Alignment.CenterHorizontally
                                                    ) {
                                                        Box(Modifier.padding(top = 4.dp).size(22.dp).clip(CircleShape).background(accent))
                                                        Box(Modifier.fillMaxWidth().height(10.dp).clip(CircleShape).background(soft))
                                                    }
                                                    NowPlayingStyle.VISUALIZER -> Row(
                                                        Modifier.fillMaxWidth().height(26.dp),
                                                        horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        listOf(10.dp, 22.dp, 16.dp, 26.dp, 14.dp, 20.dp).forEach { h ->
                                                            Box(Modifier.width(3.dp).height(h).clip(CircleShape).background(accent))
                                                        }
                                                    }
                                                    NowPlayingStyle.THUMB_RAIL -> Row(
                                                        Modifier.fillMaxSize(),
                                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                    ) {
                                                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                            Box(Modifier.fillMaxWidth().height(24.dp).clip(RoundedCornerShape(5.dp)).background(accent))
                                                            Box(Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(5.dp)).background(soft))
                                                        }
                                                        Box(Modifier.width(8.dp).fillMaxHeight().clip(CircleShape).background(accent))
                                                    }
                                                    NowPlayingStyle.HIFI_RACK -> Column(
                                                        Modifier.fillMaxSize(),
                                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                                    ) {
                                                        Box(Modifier.fillMaxWidth().height(16.dp).clip(RoundedCornerShape(4.dp)).background(accent))
                                                        Box(Modifier.fillMaxWidth().height(14.dp).clip(RoundedCornerShape(4.dp)).background(soft))
                                                        Box(Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(6.dp)).background(accent.copy(alpha = 0.55f)))
                                                    }
                                                    NowPlayingStyle.EXPRESSIVE_COMPACT -> Column(
                                                        Modifier.fillMaxSize(),
                                                        verticalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        Box(Modifier.fillMaxWidth().height(34.dp).clip(RoundedCornerShape(7.dp)).background(accent))
                                                        Box(Modifier.fillMaxWidth().height(14.dp).clip(CircleShape).background(soft))
                                                    }
                                                    NowPlayingStyle.APPLE_MUSIC -> Column(
                                                        Modifier.fillMaxSize(),
                                                        verticalArrangement = Arrangement.SpaceBetween,
                                                        horizontalAlignment = Alignment.CenterHorizontally
                                                    ) {
                                                        Box(Modifier.padding(top = 4.dp).size(26.dp).clip(RoundedCornerShape(5.dp)).background(accent))
                                                        Box(Modifier.fillMaxWidth().height(3.dp).clip(CircleShape).background(accent))
                                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                                            Box(Modifier.size(5.dp).clip(CircleShape).background(soft))
                                                            Box(Modifier.size(5.dp).clip(CircleShape).background(soft))
                                                            Box(Modifier.size(5.dp).clip(CircleShape).background(soft))
                                                        }
                                                    }
                                                    else -> Box(
                                                        Modifier.size(26.dp).clip(RoundedCornerShape(7.dp)).background(accent)
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(14.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = style.title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = style.subtitle,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            RadioButton(
                                                selected = selected,
                                                onClick = { onSelectPlayerStyle(style) }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item(key = "cover_shape_options") {
                            val shapeCtx = LocalContext.current
                            val shapePrefs = remember { shapeCtx.getSharedPreferences("music_player_prefs", android.content.Context.MODE_PRIVATE) }
                            var selectedShape by remember {
                                mutableStateOf(
                                    shapePrefs.getString("cover_shape_style", null)?.let { saved ->
                                        com.example.musicplayer.ui.theme.CoverShapeStyle.entries.firstOrNull { it.name == saved }
                                    } ?: com.example.musicplayer.ui.theme.CoverShapeStyle.COOKIE_12
                                )
                            }
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = cardShape,
                                color = cardColor
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "Форма мини-обложки (M3 Expressive)",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "10 фигур для тем Орбита, Minimal, Визуализатор, Рейка и Hi-Fi",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    LazyRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        items(com.example.musicplayer.ui.theme.CoverShapeStyle.entries) { cShape ->
                                            val isSel = selectedShape == cShape
                                            val m3Shape = remember(cShape) { com.example.musicplayer.ui.screens.resolveM3CoverShape(cShape) }
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .background(
                                                        if (isSel) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                                                        else MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f)
                                                    )
                                                    .border(
                                                        width = if (isSel) 1.5.dp else 0.dp,
                                                        color = if (isSel) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                        shape = RoundedCornerShape(16.dp)
                                                    )
                                                    .clickable {
                                                        selectedShape = cShape
                                                        shapePrefs.edit().putString("cover_shape_style", cShape.name).commit()
                                                    }
                                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(42.dp)
                                                        .clip(m3Shape)
                                                        .background(
                                                            if (isSel) MaterialTheme.colorScheme.primary
                                                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                                        )
                                                )
                                                Text(
                                                    text = cShape.title,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item(key = "seekbar_style_options") {
                            val sbCtx = LocalContext.current
                            val sbPrefs = remember { sbCtx.getSharedPreferences("music_player_prefs", android.content.Context.MODE_PRIVATE) }
                            var selectedSb by remember {
                                mutableStateOf(
                                    sbPrefs.getString("seekbar_style", null)?.let { saved ->
                                        com.example.musicplayer.ui.theme.SeekbarStyle.entries.firstOrNull { it.name == saved }
                                    } ?: com.example.musicplayer.ui.theme.SeekbarStyle.WAVY
                                )
                            }
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = cardShape,
                                color = cardColor
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "Полоска воспроизведения",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Применяется во всех стилях плеера, кроме Apple Music (Beta)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    com.example.musicplayer.ui.theme.SeekbarStyle.entries.forEach { sbStyle ->
                                        val isSel = selectedSb == sbStyle
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(
                                                    if (isSel) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                                                    else MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f)
                                                )
                                                .border(
                                                    width = if (isSel) 1.5.dp else 0.dp,
                                                    color = if (isSel) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                    shape = RoundedCornerShape(16.dp)
                                                )
                                                .clickable {
                                                    selectedSb = sbStyle
                                                    sbPrefs.edit().putString("seekbar_style", sbStyle.name).commit()
                                                }
                                                .padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(text = sbStyle.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                                Text(text = sbStyle.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            RadioButton(
                                                selected = isSel,
                                                onClick = {
                                                    selectedSb = sbStyle
                                                    sbPrefs.edit().putString("seekbar_style", sbStyle.name).commit()
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item(key = "lyrics_style_options") {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = cardShape,
                                color = cardColor
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "Стиль текста песни",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    LyricsStyle.entries.forEach { lStyle ->
                                        val selected = lyricsStyle == lStyle
                                        val lyricsBg by animateColorAsState(
                                            targetValue = if (selected) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                                            else MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f),
                                            animationSpec = SonoraMotion.emphasizedTween(200 + 100),
                                            label = "lyricsStyleBg"
                                        )
                                        val lyricsBorderW by animateDpAsState(
                                            targetValue = if (selected) 1.5.dp else 0.dp,
                                            animationSpec = SonoraMotion.emphasizedTween(180 + 100),
                                            label = "lyricsStyleBorderW"
                                        )
                                        val lyricsBorderColor by animateColorAsState(
                                            targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                            animationSpec = SonoraMotion.emphasizedTween(200 + 100),
                                            label = "lyricsStyleBorderColor"
                                        )
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(18.dp))
                                                .background(lyricsBg)
                                                .border(
                                                    width = lyricsBorderW,
                                                    color = lyricsBorderColor,
                                                    shape = RoundedCornerShape(18.dp)
                                                )
                                                .clickable { onSelectLyricsStyle(lStyle) }
                                                .padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = lStyle.title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = lStyle.subtitle,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            RadioButton(
                                                selected = selected,
                                                onClick = { onSelectLyricsStyle(lStyle) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    SettingsSection.SOUND -> {
                        item(key = "eq_card") {
                            val ctx = LocalContext.current
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = cardShape,
                                color = cardColor
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "Эквалайзер",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Про-режим с параметрическими полосами (до 16), своим лимитом усиления, авто-запасом громкости, сатурацией и кроссфидом. Плюс классический системный эквалайзер и ID аудиосессии для Wavelet/Poweramp EQ.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Button(
                                        onClick = { showEqSheet = true },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = CircleShape
                                    ) {
                                        Icon(Icons.Rounded.GraphicEq, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            when {
                                                com.example.musicplayer.audio.ParametricEqController.enabled ->
                                                    "Параметрический EQ (${com.example.musicplayer.audio.ParametricEqController.selectedPresetName})"
                                                AudioEffectsController.eqEnabled ->
                                                    "Встроенный эквалайзер (${AudioEffectsController.selectedPresetName})"
                                                else -> "Открыть встроенный эквалайзер"
                                            }
                                        )
                                    }
                                    FilledTonalButton(
                                        onClick = {
                                            if (!AudioEffectsController.openSystemEqualizer(ctx)) {
                                                Toast.makeText(
                                                    ctx,
                                                    "Системный эквалайзер не найден на устройстве",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = CircleShape
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Открыть системный / внешний эквалайзер")
                                    }
                                }
                            }
                        }

                        item(key = "volume_norm_card") {
                            val normCtx = LocalContext.current
                            com.example.musicplayer.audio.ParametricEqController.ensureLoaded(normCtx)
                            val normEnabled = com.example.musicplayer.audio.ParametricEqController.volumeNormalization
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = cardShape,
                                color = cardColor
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    SettingsSwitchRow(
                                        icon = Icons.Rounded.GraphicEq,
                                        title = "Автовыравнивание громкости",
                                        subtitle = "Выравнивает громкие и тихие треки в реальном времени без перегрузов",
                                        checked = normEnabled,
                                        onCheckedChange = {
                                            com.example.musicplayer.audio.ParametricEqController.setVolumeNormalization(normCtx, it)
                                        }
                                    )
                                }
                            }
                        }

                        item(key = "crossfade_card") {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = cardShape,
                                color = cardColor
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "Кроссфейд",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Плавное наложение конца текущего трека на начало следующего без пауз.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        listOf(0, 2, 4, 6, 8, 10).forEach { sec ->
                                            FilterChip(
                                                selected = crossfadeSec == sec,
                                                onClick = { onSelectCrossfadeSec(sec) },
                                                label = {
                                                    Text(if (sec == 0) "Выкл" else "${sec}с")
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    SettingsSection.FOLDERS -> {
                        item(key = "folders_actions") {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = onAddFolderClick,
                                        modifier = Modifier.weight(1f),
                                        shape = CircleShape,
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                                    ) {
                                        Icon(Icons.Rounded.CreateNewFolder, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Добавить папку", maxLines = 1)
                                    }
                                    FilledTonalButton(
                                        onClick = onRefreshLibrary,
                                        modifier = Modifier.weight(1f),
                                        shape = CircleShape,
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                                    ) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Обновить", maxLines = 1)
                                    }
                                }
                                Button(
                                    onClick = onImportFilesClick,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = CircleShape,
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                                ) {
                                    Icon(Icons.Rounded.AudioFile, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Добавить аудиофайлы с устройства", maxLines = 1)
                                }
                                Text(
                                    text = "Отдельные аудиофайлы с телефона — например, из загрузок или мессенджеров. Также можно поделиться аудиофайлами в Sonora из другого приложения.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (importedUris.isNotEmpty()) {
                            item(key = "imported_files_header") {
                                Text(
                                    text = "Добавленные вручную (${importedUris.size})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            items(importedUris, key = { "imp_$it" }) { importedUri ->
                                val fileName = remember(importedUri) {
                                    importedUri.lastPathSegment?.substringAfterLast('/') ?: "Файл"
                                }
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.AudioFile, contentDescription = null)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = fileName,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "Импортированный трек",
                                                style = MaterialTheme.typography.bodySmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                                            )
                                        }
                                        IconButton(onClick = { onRemoveImportedUri(importedUri) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Убрать из импорта")
                                        }
                                    }
                                }
                            }
                        }

                        if (selectedFolderUris.isNotEmpty()) {
                            item(key = "selected_folders_header") {
                                Text(
                                    text = "Добавленные вручную (${selectedFolderUris.size})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            items(selectedFolderUris, key = { it.toString() }) { folderUri ->
                                val readablePath = remember(folderUri) {
                                    try {
                                        DocumentsContract.getTreeDocumentId(folderUri)
                                            .substringAfter(':')
                                            .ifBlank { "Внутренняя память" }
                                    } catch (_: Exception) {
                                        folderUri.lastPathSegment ?: "Папка"
                                    }
                                }
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.Folder, contentDescription = null)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = readablePath.substringAfterLast('/'),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = readablePath,
                                                style = MaterialTheme.typography.bodySmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                                            )
                                        }
                                        IconButton(onClick = { onRemoveFolderClick(folderUri) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Удалить папку")
                                        }
                                    }
                                }
                            }
                        }

                        if (folderGroups.isNotEmpty()) {
                            item(key = "detected_folders_header") {
                                Text(
                                    text = "Папки с треками (${folderGroups.size})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            items(folderGroups.keys.toList(), key = { "fg_$it" }) { folderName ->
                                val folderTracks = folderGroups[folderName].orEmpty()
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(20.dp))
                                        .clickable { onOpenFolderTracks(folderName, folderTracks) },
                                    shape = RoundedCornerShape(20.dp),
                                    color = cardColor
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Folder,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = folderName,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${folderTracks.size} треков • нажми чтобы открыть",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    SettingsSection.LIBRARY -> {
                        item(key = "library_filters_card") {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = cardShape,
                                color = cardColor
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "Сканирование и фильтры",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Треков в базе: $tracksCount",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    SettingsSwitchRow(
                                        icon = Icons.Rounded.Refresh,
                                        title = "Автообновление медиатеки",
                                        subtitle = "Подхватывать новые треки автоматически",
                                        checked = autoRefreshLibrary,
                                        onCheckedChange = onToggleAutoRefreshLibrary
                                    )

                                    SettingsSwitchRow(
                                        icon = Icons.Rounded.FilterList,
                                        title = "Скрывать дубликаты",
                                        subtitle = "Оставлять версию лучшего качества",
                                        checked = hideDuplicates,
                                        onCheckedChange = onToggleHideDuplicates
                                    )

                                    SettingsSwitchRow(
                                        icon = Icons.Rounded.Folder,
                                        title = "Скрывать системные папки",
                                        subtitle = "Игнорировать диктофон, рингтоны и мессенджеры",
                                        checked = ignoreJunkFolders,
                                        onCheckedChange = onToggleIgnoreJunkFolders
                                    )

                                    Text(
                                        text = "Минимальная длительность трека",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        listOf(3, 15, 30, 60).forEach { sec ->
                                            FilterChip(
                                                selected = minDurationSec == sec,
                                                onClick = { onSelectMinDurationSec(sec) },
                                                label = { Text("от ${sec}с") }
                                            )
                                        }
                                    }

                                    Button(
                                        onClick = onRefreshLibrary,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = CircleShape
                                    ) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Пересканировать медиатеку")
                                    }
                                }
                            }
                        }

                        item(key = "playlist_display_filters_card") {
                            val prefsCtx = LocalContext.current
                            LibraryFilterPrefs.ensureLoaded(prefsCtx)
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = cardShape,
                                color = cardColor
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "Отображение фильтров и плейлистов",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    SettingsSwitchRow(
                                        icon = Icons.Rounded.FilterList,
                                        title = "Панель фильтров в списках",
                                        subtitle = "Чипы по артистам, альбомам и качеству внутри плейлистов",
                                        checked = LibraryFilterPrefs.showFilterBar,
                                        onCheckedChange = { LibraryFilterPrefs.setShowFilterBar(prefsCtx, it) }
                                    )
                                    SettingsSwitchRow(
                                        icon = Icons.Rounded.Person,
                                        title = "Фильтр «По артистам»",
                                        subtitle = "Группировка треков и плейлистов по исполнителям",
                                        checked = LibraryFilterPrefs.showArtistsFilter,
                                        onCheckedChange = { LibraryFilterPrefs.setShowArtistsFilter(prefsCtx, it) }
                                    )
                                    SettingsSwitchRow(
                                        icon = Icons.Rounded.Album,
                                        title = "Фильтр «По альбомам»",
                                        subtitle = "Группировка треков и плейлистов по альбомам",
                                        checked = LibraryFilterPrefs.showAlbumsFilter,
                                        onCheckedChange = { LibraryFilterPrefs.setShowAlbumsFilter(prefsCtx, it) }
                                    )
                                    SettingsSwitchRow(
                                        icon = Icons.Rounded.LibraryMusic,
                                        title = "Фильтр «Артисты и их альбомы»",
                                        subtitle = "Дерево исполнителей с вложенными альбомами",
                                        checked = LibraryFilterPrefs.showArtistsAlbumsFilter,
                                        onCheckedChange = { LibraryFilterPrefs.setShowArtistsAlbumsFilter(prefsCtx, it) }
                                    )
                                    SettingsSwitchRow(
                                        icon = Icons.Rounded.Favorite,
                                        title = "Показывать «Избранное»",
                                        subtitle = "Умный плейлист на вкладке Плейлисты",
                                        checked = LibraryFilterPrefs.showFavoritesPlaylist,
                                        onCheckedChange = { LibraryFilterPrefs.setShowFavoritesPlaylist(prefsCtx, it) }
                                    )
                                    SettingsSwitchRow(
                                        icon = Icons.Rounded.GraphicEq,
                                        title = "Показывать «Lossless / FLAC»",
                                        subtitle = "Умный плейлист высокого качества",
                                        checked = LibraryFilterPrefs.showLosslessPlaylist,
                                        onCheckedChange = { LibraryFilterPrefs.setShowLosslessPlaylist(prefsCtx, it) }
                                    )
                                    SettingsSwitchRow(
                                        icon = Icons.Rounded.Folder,
                                        title = "Папки на экране плейлистов",
                                        subtitle = "Быстрый переход к папкам прямо из Плейлистов",
                                        checked = LibraryFilterPrefs.showFoldersInPlaylists,
                                        onCheckedChange = { LibraryFilterPrefs.setShowFoldersInPlaylists(prefsCtx, it) }
                                    )
                                    SettingsSwitchRow(
                                        icon = Icons.Rounded.ViewList,
                                        title = "Показывать альбом у треков",
                                        subtitle = "Отображать название альбома в строке трека",
                                        checked = LibraryFilterPrefs.showAlbumSubtitle,
                                        onCheckedChange = { LibraryFilterPrefs.setShowAlbumSubtitle(prefsCtx, it) }
                                    )
                                }
                            }
                        }
                    }

                    SettingsSection.SYSTEM -> {
                        item(key = "interface_memory_card") {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = cardShape,
                                color = cardColor
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "Интерфейс и кэш",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    SettingsSwitchRow(
                                        icon = Icons.Rounded.SwapHoriz,
                                        title = "Панель навигации справа",
                                        subtitle = if (landscapeNavOnRight) "В альбомном режиме справа" else "В альбомном режиме слева",
                                        checked = landscapeNavOnRight,
                                        onCheckedChange = onToggleLandscapeNavOnRight
                                    )

                                    Text(
                                        text = "Размер кэша обложек: $coverCacheSizeMb МБ",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    FilledTonalButton(
                                        onClick = onClearCoverCache,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = CircleShape
                                    ) {
                                        Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Очистить кэш обложек")
                                    }
                                }
                            }
                        }

                        item(key = "about_card") {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = cardShape,
                                color = cardColor
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Sonora v1.3",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Плеер с поддержкой Hi-Res / DSD, эквалайзером и автопоиском синхронизированных текстов (LRCMux • LRCLIB • KuGou).",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    val linkCtx = LocalContext.current
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        FilledTonalButton(
                                            onClick = {
                                                runCatching {
                                                    linkCtx.startActivity(
                                                        android.content.Intent(
                                                            android.content.Intent.ACTION_VIEW,
                                                            android.net.Uri.parse("https://t.me/SonoraProject")
                                                        )
                                                    )
                                                }
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = CircleShape
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Telegram чат", maxLines = 1)
                                        }
                                        FilledTonalButton(
                                            onClick = {
                                                runCatching {
                                                    linkCtx.startActivity(
                                                        android.content.Intent(
                                                            android.content.Intent.ACTION_VIEW,
                                                            android.net.Uri.parse("https://github.com/chaliemori/Sonora")
                                                        )
                                                    )
                                                }
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = CircleShape
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("GitHub", maxLines = 1)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEqSheet) {
        EqualizerBottomSheet(onDismiss = { showEqSheet = false })
    }
}

@Composable
private fun SettingsCategoryCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    badgeColor: Color,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = spring(dampingRatio = 0.88f, stiffness = 350f),
        label = "settingsCategoryScale"
    )
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(24.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            ),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(badgeColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = badgeColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val rowInt = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .sonoraPressScale(rowInt, 0.978f)
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = rowInt,
                indication = LocalIndication.current
            ) { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
fun PlayerThemePreviewMockup(
    playerStyle: NowPlayingStyle,
    monetMode: MonetMode = MonetMode.COVER_AUTO,
    paletteStyle: PaletteStyle,
    darkTheme: Boolean,
    amoledTheme: Boolean = false,
    coverAccent: Color = Color(0xFF6750A4),
    customSeedColor: Color = Color(0xFF6750A4),
    modifier: Modifier = Modifier
) {
    val targetScheme = resolveMusicColorScheme(
        darkTheme = darkTheme,
        amoledTheme = amoledTheme,
        monetMode = monetMode,
        paletteStyle = paletteStyle,
        coverAccent = coverAccent,
        customSeedColor = customSeedColor
    )
    val animPrimary by animateColorAsState(targetScheme.primary, SonoraMotion.emphasizedTween(260 + 100), label = "mockupPrimary")
    val animSurfaceLow by animateColorAsState(targetScheme.surfaceContainerLow, SonoraMotion.emphasizedTween(260 + 100), label = "mockupSurfaceLow")
    val animSurfaceHigh by animateColorAsState(targetScheme.surfaceContainerHighest, SonoraMotion.emphasizedTween(260 + 100), label = "mockupSurfaceHigh")
    val animOutlineVar by animateColorAsState(targetScheme.outlineVariant, SonoraMotion.emphasizedTween(260 + 100), label = "mockupOutlineVar")
    val animPrimaryCont by animateColorAsState(targetScheme.primaryContainer, SonoraMotion.emphasizedTween(260 + 100), label = "mockupPrimaryCont")
    val animSecondaryCont by animateColorAsState(targetScheme.secondaryContainer, SonoraMotion.emphasizedTween(260 + 100), label = "mockupSecondaryCont")
    val animTertiaryCont by animateColorAsState(targetScheme.tertiaryContainer, SonoraMotion.emphasizedTween(260 + 100), label = "mockupTertiaryCont")
    val animOnSurface by animateColorAsState(targetScheme.onSurface, SonoraMotion.emphasizedTween(260 + 100), label = "mockupOnSurface")
    val animOnSurfaceVar by animateColorAsState(targetScheme.onSurfaceVariant, SonoraMotion.emphasizedTween(260 + 100), label = "mockupOnSurfaceVar")
    val animSurfaceContainer by animateColorAsState(targetScheme.surfaceContainer, SonoraMotion.emphasizedTween(260 + 100), label = "mockupSurfaceCont")

    Box(
        modifier = modifier
            .width(196.dp)
            .height(388.dp)
            .clip(RoundedCornerShape(34.dp))
            .background(animSurfaceLow)
            .border(3.dp, animOutlineVar, RoundedCornerShape(34.dp))
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Аккуратный вырез камеры / динамический остров сверху для реалистичных пропорций
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 8.dp)
                    .width(42.dp)
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(animSurfaceHigh)
            )

            AnimatedContent(
                targetState = playerStyle,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                transitionSpec = {
                    (fadeIn(SonoraMotion.emphasizedTween(220 + 100)) + scaleIn(initialScale = 0.96f, animationSpec = SonoraMotion.emphasizedTween(220 + 100)))
                        .togetherWith(fadeOut(SonoraMotion.emphasizedTween(150 + 100)))
                },
                label = "mockupPlayerStyle"
            ) { animatedStyle ->
                when (animatedStyle) {
                    NowPlayingStyle.FULL_BLEED -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(205.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(animPrimary.copy(alpha = 0.72f), animSurfaceLow)
                                        )
                                    )
                                    .padding(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Box(Modifier.size(18.dp).clip(CircleShape).background(animSurfaceHigh))
                                    Box(Modifier.width(62.dp).height(15.dp).clip(CircleShape).background(animSurfaceHigh))
                                    Box(Modifier.size(18.dp).clip(CircleShape).background(animSurfaceHigh))
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(Modifier.width(108.dp).height(11.dp).clip(CircleShape).background(animOnSurface.copy(alpha = 0.78f)))
                                Box(Modifier.width(72.dp).height(8.dp).clip(CircleShape).background(animOnSurfaceVar.copy(alpha = 0.5f)))
                                Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(animPrimary))
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(Modifier.size(26.dp).clip(RoundedCornerShape(9.dp)).background(animSurfaceHigh))
                                    Box(Modifier.size(36.dp).clip(CircleShape).background(animPrimary))
                                    Box(Modifier.size(26.dp).clip(RoundedCornerShape(9.dp)).background(animSurfaceHigh))
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(Modifier.weight(1f).height(20.dp).clip(CircleShape).background(animSecondaryCont))
                                    Box(Modifier.weight(1f).height(20.dp).clip(CircleShape).background(animSecondaryCont))
                                }
                            }
                        }
                    }

                    NowPlayingStyle.CARD -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(Modifier.size(18.dp).clip(CircleShape).background(animSurfaceHigh))
                                Box(Modifier.width(66.dp).height(15.dp).clip(CircleShape).background(animSurfaceHigh))
                                Box(Modifier.size(18.dp).clip(CircleShape).background(animSurfaceHigh))
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(156.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(animSurfaceHigh)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(Modifier.width(86.dp).height(10.dp).clip(CircleShape).background(animOnSurface.copy(alpha = 0.78f)))
                                        Box(Modifier.width(56.dp).height(7.dp).clip(CircleShape).background(animOnSurfaceVar.copy(alpha = 0.5f)))
                                    }
                                    Box(Modifier.size(18.dp).clip(CircleShape).background(animPrimaryCont))
                                }
                                Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(animPrimary))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(Modifier.size(26.dp).clip(RoundedCornerShape(9.dp)).background(animSurfaceHigh))
                                    Box(Modifier.size(36.dp).clip(CircleShape).background(animPrimary))
                                    Box(Modifier.size(26.dp).clip(RoundedCornerShape(9.dp)).background(animSurfaceHigh))
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(Modifier.weight(1f).height(20.dp).clip(CircleShape).background(animSecondaryCont))
                                    Box(Modifier.weight(1f).height(20.dp).clip(CircleShape).background(animSecondaryCont))
                                }
                            }
                        }
                    }

                    NowPlayingStyle.EXPRESSIVE, NowPlayingStyle.EXPRESSIVE_COMPACT -> {
                        val isCompact = animatedStyle == NowPlayingStyle.EXPRESSIVE_COMPACT
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(Modifier.size(18.dp).clip(CircleShape).background(animSurfaceHigh))
                                Box(Modifier.width(50.dp).height(10.dp).clip(CircleShape).background(animOnSurface.copy(alpha = 0.7f)))
                                Box(Modifier.size(18.dp).clip(CircleShape).background(animPrimaryCont))
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(if (isCompact) 196.dp else 160.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(animSurfaceHigh)
                                    .padding(10.dp),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(Modifier.width(92.dp).height(9.dp).clip(CircleShape).background(animOnSurface.copy(alpha = 0.8f)))
                                    Box(Modifier.width(54.dp).height(11.dp).clip(CircleShape).background(animPrimaryCont))
                                }
                            }
                            Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(animPrimary))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(38.dp)
                                    .clip(CircleShape)
                                    .background(animSurfaceHigh)
                                    .padding(horizontal = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(Modifier.size(24.dp).clip(CircleShape).background(animTertiaryCont))
                                    Box(Modifier.size(15.dp).clip(CircleShape).background(animSurfaceContainer))
                                    Box(Modifier.width(32.dp).height(24.dp).clip(CircleShape).background(animPrimary))
                                    Box(Modifier.size(15.dp).clip(CircleShape).background(animSurfaceContainer))
                                    Box(Modifier.size(24.dp).clip(CircleShape).background(animTertiaryCont))
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(Modifier.weight(1f).height(20.dp).clip(CircleShape).background(animSurfaceHigh))
                                Box(Modifier.weight(1f).height(20.dp).clip(CircleShape).background(animSurfaceHigh))
                                Box(Modifier.weight(1f).height(20.dp).clip(CircleShape).background(animSurfaceHigh))
                            }
                            if (!isCompact) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(Modifier.weight(1f).height(28.dp).clip(CircleShape).background(animPrimaryCont))
                                    Box(Modifier.weight(1f).height(28.dp).clip(CircleShape).background(animPrimaryCont))
                                }
                            }
                        }
                    }

                    NowPlayingStyle.ORBIT -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Box(Modifier.size(18.dp).clip(CircleShape).background(animSurfaceHigh))
                                Box(Modifier.width(64.dp).height(14.dp).clip(CircleShape).background(animSurfaceHigh))
                                Box(Modifier.size(18.dp).clip(CircleShape).background(animSurfaceHigh))
                            }
                            Box(
                                modifier = Modifier
                                    .size(136.dp)
                                    .border(3.dp, animPrimary.copy(alpha = 0.45f), CircleShape)
                                    .padding(14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(Modifier.fillMaxSize().clip(CircleShape).background(animPrimaryCont))
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(animPrimary)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(Modifier.width(74.dp).height(10.dp).clip(CircleShape).background(animOnSurface.copy(alpha = 0.8f)))
                                Box(Modifier.width(46.dp).height(12.dp).clip(CircleShape).background(animSurfaceHigh))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(Modifier.size(24.dp).clip(RoundedCornerShape(9.dp)).background(animSurfaceHigh))
                                Box(Modifier.size(36.dp).clip(CircleShape).background(animPrimary))
                                Box(Modifier.size(24.dp).clip(RoundedCornerShape(9.dp)).background(animSurfaceHigh))
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                repeat(4) {
                                    Box(Modifier.weight(1f).height(18.dp).clip(CircleShape).background(animSurfaceHigh))
                                }
                            }
                        }
                    }

                    NowPlayingStyle.MATERIAL_CLEAN -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Box(Modifier.size(18.dp).clip(CircleShape).background(animSurfaceHigh))
                                Box(Modifier.width(54.dp).height(10.dp).clip(CircleShape).background(animOnSurfaceVar.copy(alpha = 0.45f)))
                                Box(Modifier.size(18.dp).clip(CircleShape).background(animSurfaceHigh))
                            }
                            Box(Modifier.size(134.dp).clip(CircleShape).background(animPrimaryCont))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(Modifier.width(88.dp).height(11.dp).clip(CircleShape).background(animOnSurface.copy(alpha = 0.8f)))
                                        Box(Modifier.width(56.dp).height(7.dp).clip(CircleShape).background(animOnSurfaceVar.copy(alpha = 0.5f)))
                                    }
                                    Box(Modifier.size(22.dp).clip(CircleShape).background(animPrimaryCont))
                                }
                                Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(animPrimary))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(Modifier.weight(1f).height(34.dp).clip(RoundedCornerShape(12.dp)).background(animSecondaryCont))
                                Box(Modifier.weight(1.3f).height(38.dp).clip(CircleShape).background(animPrimary))
                                Box(Modifier.weight(1f).height(34.dp).clip(RoundedCornerShape(12.dp)).background(animSecondaryCont))
                            }
                            Box(
                                modifier = Modifier
                                    .width(126.dp)
                                    .height(26.dp)
                                    .clip(CircleShape)
                                    .background(animSurfaceHigh)
                                    .padding(4.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Box(Modifier.size(18.dp).clip(CircleShape).background(animPrimary))
                            }
                        }
                    }

                    NowPlayingStyle.VISUALIZER -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Box(Modifier.size(18.dp).clip(CircleShape).background(animSurfaceHigh))
                                Box(Modifier.size(18.dp).clip(CircleShape).background(animSurfaceHigh))
                            }
                            Box(
                                modifier = Modifier.fillMaxWidth().height(160.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    listOf(42.dp, 78.dp, 118.dp, 92.dp, 64.dp, 108.dp, 84.dp, 52.dp).forEachIndexed { i, h ->
                                        Box(
                                            Modifier.width(5.dp).height(h).clip(CircleShape)
                                                .background(if (i < 4) animPrimary else animSurfaceHigh)
                                        )
                                    }
                                }
                                Box(Modifier.size(86.dp).clip(CircleShape).background(animPrimaryCont))
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(Modifier.width(78.dp).height(11.dp).clip(CircleShape).background(animOnSurface.copy(alpha = 0.8f)))
                                Box(Modifier.width(56.dp).height(7.dp).clip(CircleShape).background(animOnSurfaceVar.copy(alpha = 0.5f)))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(Modifier.size(30.dp).clip(CircleShape).background(animSurfaceHigh))
                                Box(Modifier.size(38.dp).clip(CircleShape).background(animPrimary))
                                Box(Modifier.size(30.dp).clip(CircleShape).background(animSurfaceHigh))
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                repeat(5) { idx ->
                                    Box(
                                        Modifier.size(22.dp).clip(CircleShape)
                                            .background(if (idx == 2) animPrimaryCont else animSurfaceHigh)
                                    )
                                }
                            }
                        }
                    }

                    NowPlayingStyle.THUMB_RAIL -> {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(Modifier.size(18.dp).clip(CircleShape).background(animSurfaceHigh))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(animPrimaryCont)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(Modifier.width(72.dp).height(10.dp).clip(CircleShape).background(animOnSurface.copy(alpha = 0.8f)))
                                    Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(animPrimary))
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(104.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(animSurfaceContainer)
                                        .padding(8.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Box(Modifier.width(44.dp).height(5.dp).clip(CircleShape).background(animPrimary))
                                        Box(Modifier.width(74.dp).height(7.dp).clip(CircleShape).background(animOnSurfaceVar.copy(alpha = 0.45f)))
                                        Box(Modifier.width(82.dp).height(8.dp).clip(CircleShape).background(animOnSurface.copy(alpha = 0.85f)))
                                    }
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .width(34.dp)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(animSurfaceHigh)
                                    .padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                repeat(3) {
                                    Box(Modifier.size(16.dp).clip(CircleShape).background(animSurfaceContainer))
                                }
                                Box(Modifier.width(22.dp).height(38.dp).clip(CircleShape).background(animPrimary))
                                repeat(3) {
                                    Box(Modifier.size(16.dp).clip(CircleShape).background(animSurfaceContainer))
                                }
                            }
                        }
                    }

                    NowPlayingStyle.APPLE_MUSIC -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(Modifier.width(26.dp).height(3.dp).clip(CircleShape).background(animOnSurfaceVar.copy(alpha = 0.4f)))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(animSurfaceHigh)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Box(Modifier.width(74.dp).height(10.dp).clip(CircleShape).background(animOnSurface.copy(alpha = 0.85f)))
                                        Box(Modifier.width(46.dp).height(7.dp).clip(CircleShape).background(animOnSurfaceVar.copy(alpha = 0.55f)))
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(Modifier.size(16.dp).clip(CircleShape).background(animSurfaceHigh))
                                        Box(Modifier.size(16.dp).clip(CircleShape).background(animSurfaceHigh))
                                    }
                                }
                                Box(Modifier.fillMaxWidth().height(3.dp).clip(CircleShape).background(animPrimary))
                                Box(Modifier.align(Alignment.CenterHorizontally).width(42.dp).height(10.dp).clip(CircleShape).background(animSurfaceHigh))
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(18.dp).clip(CircleShape).background(animOnSurface.copy(alpha = 0.7f)))
                                Box(Modifier.size(24.dp).clip(CircleShape).background(animOnSurface))
                                Box(Modifier.size(18.dp).clip(CircleShape).background(animOnSurface.copy(alpha = 0.7f)))
                            }
                            Box(Modifier.fillMaxWidth().height(3.dp).clip(CircleShape).background(animOnSurfaceVar.copy(alpha = 0.45f)))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                                Box(Modifier.size(14.dp).clip(CircleShape).background(animSurfaceHigh))
                                Box(Modifier.size(14.dp).clip(CircleShape).background(animSurfaceHigh))
                                Box(Modifier.size(14.dp).clip(CircleShape).background(animSurfaceHigh))
                            }
                        }
                    }

                    NowPlayingStyle.HIFI_RACK -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Box(Modifier.size(18.dp).clip(CircleShape).background(animSurfaceHigh))
                                Box(Modifier.width(54.dp).height(10.dp).clip(CircleShape).background(animOnSurfaceVar.copy(alpha = 0.5f)))
                                Box(Modifier.size(18.dp).clip(CircleShape).background(animSurfaceHigh))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(Modifier.size(54.dp).clip(CircleShape).background(animPrimaryCont))
                                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Box(Modifier.width(68.dp).height(10.dp).clip(CircleShape).background(animOnSurface.copy(alpha = 0.8f)))
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(Modifier.size(16.dp).clip(CircleShape).background(animPrimary))
                                        Box(Modifier.size(16.dp).clip(CircleShape).background(animSurfaceHigh))
                                        Box(Modifier.size(16.dp).clip(CircleShape).background(animSurfaceHigh))
                                    }
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(74.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(animSurfaceContainer)
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                                    listOf(18.dp, 36.dp, 26.dp, 46.dp, 30.dp, 22.dp, 40.dp, 28.dp, 18.dp).forEachIndexed { idx, h ->
                                        Box(Modifier.width(4.dp).height(h).clip(CircleShape).background(if (idx < 4) animPrimary else animSurfaceHigh))
                                    }
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(animSurfaceContainer)
                                    .padding(horizontal = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Box(Modifier.size(20.dp).clip(CircleShape).background(animPrimary))
                                    Box(Modifier.size(20.dp).clip(CircleShape).background(animSurfaceHigh))
                                    Box(Modifier.size(20.dp).clip(CircleShape).background(animSurfaceHigh))
                                }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(Modifier.weight(1f).height(34.dp).clip(RoundedCornerShape(10.dp)).background(animSecondaryCont))
                                Box(Modifier.weight(1.2f).height(34.dp).clip(RoundedCornerShape(14.dp)).background(animPrimary))
                                Box(Modifier.weight(1f).height(34.dp).clip(RoundedCornerShape(10.dp)).background(animSecondaryCont))
                            }
                            Box(Modifier.fillMaxWidth().height(24.dp).clip(CircleShape).background(animSurfaceHigh))
                        }
                    }
                }
            }
        }
    }
}
