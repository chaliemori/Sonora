package com.example.musicplayer.ui.apple
import android.net.Uri
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.example.musicplayer.data.*
import com.example.musicplayer.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppleSettingsScreen(
    darkTheme: Boolean, amoledTheme: Boolean, playerStyle: NowPlayingStyle, lyricsStyle: LyricsStyle,
    crossfadeSec: Int, landscapeNavOnRight: Boolean, hideDuplicates: Boolean, ignoreJunkFolders: Boolean,
    autoRefreshLibrary: Boolean, minDurationSec: Int, monetMode: MonetMode, paletteStyle: PaletteStyle,
    customSeedColor: Color, tracksCount: Int, coverCacheSizeMb: String, selectedFolderUris: List<Uri>,
    folderGroups: Map<String, List<LocalTrack>>, importedUris: List<Uri>, bottomPadding: Dp,
    onSetDarkTheme: (Boolean) -> Unit, onSetAmoledTheme: (Boolean) -> Unit, onSelectPlayerStyle: (NowPlayingStyle) -> Unit,
    onSelectLyricsStyle: (LyricsStyle) -> Unit, onSelectCrossfadeSec: (Int) -> Unit,
    onSetLandscapeNavOnRight: (Boolean) -> Unit, onSetHideDuplicates: (Boolean) -> Unit,
    onSetIgnoreJunkFolders: (Boolean) -> Unit, onSetAutoRefreshLibrary: (Boolean) -> Unit,
    onSetMinDurationSec: (Int) -> Unit, onSelectMonetMode: (MonetMode) -> Unit,
    onSelectPaletteStyle: (PaletteStyle) -> Unit, onSelectCustomColor: (Color) -> Unit,
    onAddFolderClick: () -> Unit, onRemoveFolderClick: (Uri) -> Unit, onImportFilesClick: () -> Unit,
    onRemoveImportedUri: (Uri) -> Unit, onOpenFolderTracks: (String, List<LocalTrack>) -> Unit,
    onRefreshLibrary: () -> Unit, onClearCoverCache: () -> Unit
) {
    val ctx = LocalContext.current
    var picker by remember { mutableStateOf<String?>(null) }
    var showAlb by remember { mutableStateOf(LibraryFilterPrefs.showAlbumSubtitle) }
    val ds = SonoraDesignPrefs.designSystem
    val dsLabel = if (ds == AppDesignSystem.APPLE_FROST_GLASS) "Apple Music" else "Material 3"
    val psLabel = when (playerStyle) { NowPlayingStyle.EXPRESSIVE -> "Expressive"; NowPlayingStyle.APPLE_MUSIC -> "Apple Music"; NowPlayingStyle.FULL_BLEED -> "Full Bleed"; NowPlayingStyle.CARD -> "Карточка"; else -> playerStyle.name }
    val lsLabel = when (lyricsStyle) { LyricsStyle.APPLE_MUSIC -> "Apple Music"; LyricsStyle.CLASSIC -> "Классика"; else -> lyricsStyle.name }
    Column(Modifier.fillMaxSize().background(AppleColors.Background)) {
        AppleTopBar("Настройки"); AppleHairlineDivider()
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(top = 16.dp, bottom = bottomPadding), verticalArrangement = Arrangement.spacedBy(22.dp)) {
            item(key = "as_app") {
                AppleSettingsGroup(header = "Оформление") {
                    AppleSettingsRow(Icons.Rounded.AutoAwesome, AppleColors.Accent, "Стиль интерфейса", dsLabel) { picker = "design" }
                    AppleSettingsRow(Icons.Rounded.Album, Color(0xFF5856D6), "Экран плеера", psLabel) { picker = "player_style" }
                    AppleSettingsRow(Icons.Rounded.Lyrics, Color(0xFF32ADE6), "Стиль текста песни", lsLabel) { picker = "lyrics_style" }
                    AppleSettingsRow(Icons.Rounded.Palette, Color(0xFFFF9500), "Цветовая палитра", monetMode.title, showDivider = false) { picker = "monet" }
                }
            }
            item(key = "as_pb") {
                AppleSettingsGroup(header = "Воспроизведение") {
                    AppleSettingsRow(Icons.Rounded.GraphicEq, Color(0xFF34C759), "Плавный переход (Crossfade)", if (crossfadeSec <= 0) "Выкл" else "$crossfadeSec сек") { picker = "crossfade" }
                    AppleSettingsRow(Icons.AutoMirrored.Rounded.Sort, Color(0xFF007AFF), "Альбом в подзаголовке", showChevron = false, trailing = { AppleSwitch(showAlb) { showAlb = it; LibraryFilterPrefs.setShowAlbumSubtitle(ctx, it) } })
                    AppleSettingsRow(Icons.Rounded.ScreenRotation, Color(0xFF8E8E93), "Навигация справа в альбоме", showDivider = false, showChevron = false, trailing = { AppleSwitch(landscapeNavOnRight, onSetLandscapeNavOnRight) })
                }
            }
            item(key = "as_lib") {
                AppleSettingsGroup(header = "Медиатека ($tracksCount треков)") {
                    AppleSettingsRow(Icons.Rounded.CreateNewFolder, Color(0xFF007AFF), "Добавить папку с музыкой", if (selectedFolderUris.isEmpty()) "Все" else "${selectedFolderUris.size}", onClick = onAddFolderClick)
                    AppleSettingsRow(Icons.Rounded.AudioFile, Color(0xFF5856D6), "Импортировать аудиофайлы", if (importedUris.isEmpty()) null else "${importedUris.size}", onClick = onImportFilesClick)
                    AppleSettingsRow(Icons.Rounded.Timer, Color(0xFFFF9500), "Минимальная длительность", if (minDurationSec <= 0) "Все треки" else "От $minDurationSec сек") { picker = "min_dur" }
                    AppleSettingsRow(Icons.Rounded.ContentCopy, Color(0xFFFF3B30), "Скрывать дубликаты", showChevron = false, trailing = { AppleSwitch(hideDuplicates, onSetHideDuplicates) })
                    AppleSettingsRow(Icons.Rounded.FolderOff, Color(0xFFFF9F0A), "Игнорировать системные папки", showChevron = false, trailing = { AppleSwitch(ignoreJunkFolders, onSetIgnoreJunkFolders) })
                    AppleSettingsRow(Icons.Rounded.Sync, Color(0xFF30D158), "Автообновление при запуске", showDivider = false, showChevron = false, trailing = { AppleSwitch(autoRefreshLibrary, onSetAutoRefreshLibrary) })
                }
            }
            if (selectedFolderUris.isNotEmpty() || folderGroups.isNotEmpty()) {
                item(key = "as_fld") {
                    AppleSettingsGroup(header = "Папки библиотеки") {
                        selectedFolderUris.forEachIndexed { idx, uri ->
                            val lbl = uri.lastPathSegment?.substringAfterLast(":") ?: uri.toString()
                            AppleSettingsRow(Icons.Rounded.Folder, Color(0xFF0A84FF), lbl, showDivider = !(idx == selectedFolderUris.lastIndex && folderGroups.isEmpty()), showChevron = false, trailing = {
                                val di = remember { MutableInteractionSource() }
                                Box(Modifier.size(30.dp).clickable(di, null) { onRemoveFolderClick(uri) }, contentAlignment = Alignment.Center) { Icon(Icons.Rounded.DeleteOutline, "Удалить", tint = AppleColors.Accent, modifier = Modifier.size(19.dp)) }
                            })
                        }
                        val ents = folderGroups.entries.toList()
                        ents.forEachIndexed { idx, (fn, list) -> AppleSettingsRow(Icons.Rounded.Folder, Color(0xFF636366), fn, "${list.size}", showDivider = idx != ents.lastIndex) { onOpenFolderTracks(fn, list) } }
                    }
                }
            }
            item(key = "as_mnt") {
                AppleSettingsGroup(header = "Хранилище и сканирование") {
                    AppleSettingsRow(Icons.Rounded.Refresh, Color(0xFF34C759), "Пересканировать медиатеку", onClick = onRefreshLibrary)
                    AppleSettingsRow(Icons.Rounded.CleaningServices, Color(0xFFFF453A), "Очистить кэш обложек", "$coverCacheSizeMb МБ", showDivider = false, onClick = onClearCoverCache)
                }
            }
        }
    }

    val pk = picker
    if (pk != null) {
        ModalBottomSheet(onDismissRequest = { picker = null }, containerColor = AppleColors.GroupSurface) {
            Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = AppleDimens.screenPadding, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                when (pk) {
                    "design" -> {
                        ApplePickerTitle("Стиль интерфейса")
                        ApplePickerOption("Apple Music", ds == AppDesignSystem.APPLE_FROST_GLASS) { SonoraDesignPrefs.setDesignSystem(ctx, AppDesignSystem.APPLE_FROST_GLASS); onSelectPlayerStyle(NowPlayingStyle.APPLE_MUSIC); picker = null }
                        AppleHairlineDivider()
                        ApplePickerOption("Material 3 Expressive", ds == AppDesignSystem.M3_EXPRESSIVE) { SonoraDesignPrefs.setDesignSystem(ctx, AppDesignSystem.M3_EXPRESSIVE); if (playerStyle == NowPlayingStyle.APPLE_MUSIC) onSelectPlayerStyle(NowPlayingStyle.EXPRESSIVE); picker = null }
                    }
                    "player_style" -> {
                        ApplePickerTitle("Экран плеера")
                        NowPlayingStyle.entries.forEachIndexed { idx, st ->
                            val t = when (st) { NowPlayingStyle.EXPRESSIVE -> "Expressive"; NowPlayingStyle.APPLE_MUSIC -> "Apple Music"; NowPlayingStyle.FULL_BLEED -> "Full Bleed"; NowPlayingStyle.CARD -> "Карточка"; else -> st.name }
                            ApplePickerOption(t, playerStyle == st) { onSelectPlayerStyle(st); picker = null }
                            if (idx != NowPlayingStyle.entries.lastIndex) AppleHairlineDivider()
                        }
                    }
                    "lyrics_style" -> {
                        ApplePickerTitle("Стиль текста песни")
                        LyricsStyle.entries.forEachIndexed { idx, st ->
                            val t = when (st) { LyricsStyle.APPLE_MUSIC -> "Apple Music"; LyricsStyle.CLASSIC -> "Классика"; else -> st.name }
                            ApplePickerOption(t, lyricsStyle == st) { onSelectLyricsStyle(st); picker = null }
                            if (idx != LyricsStyle.entries.lastIndex) AppleHairlineDivider()
                        }
                    }
                    "monet" -> {
                        ApplePickerTitle("Цветовая палитра")
                        MonetMode.entries.forEachIndexed { idx, m -> ApplePickerOption(m.title, monetMode == m) { onSelectMonetMode(m); picker = null }; if (idx != MonetMode.entries.lastIndex) AppleHairlineDivider() }
                    }
                    "crossfade" -> {
                        ApplePickerTitle("Плавный переход (Crossfade)")
                        listOf(0, 2, 4, 6, 8, 12).forEachIndexed { idx, s -> ApplePickerOption(if (s == 0) "Выключен" else "$s секунд", crossfadeSec == s) { onSelectCrossfadeSec(s); picker = null }; if (idx != 5) AppleHairlineDivider() }
                    }
                    "min_dur" -> {
                        ApplePickerTitle("Минимальная длительность трека")
                        listOf(0, 15, 30, 60).forEachIndexed { idx, s -> ApplePickerOption(if (s == 0) "Без фильтра (все треки)" else "Не короче $s сек", minDurationSec == s) { onSetMinDurationSec(s); picker = null }; if (idx != 3) AppleHairlineDivider() }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppleSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Switch(checked = checked, onCheckedChange = onCheckedChange, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF34C759), uncheckedThumbColor = Color.White, uncheckedTrackColor = Color(0xFF39393D), uncheckedBorderColor = Color.Transparent))
}

@Composable
private fun ApplePickerTitle(text: String) {
    Text(text, color = AppleColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
}

@Composable
private fun ApplePickerOption(label: String, selected: Boolean, onClick: () -> Unit) {
    val i = remember { MutableInteractionSource() }
    Row(Modifier.fillMaxWidth().clickable(i, null, onClick = onClick).padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = if (selected) AppleColors.Accent else AppleColors.TextPrimary, fontSize = 16.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
        if (selected) Icon(Icons.Rounded.Check, null, tint = AppleColors.Accent, modifier = Modifier.size(20.dp))
    }
}
