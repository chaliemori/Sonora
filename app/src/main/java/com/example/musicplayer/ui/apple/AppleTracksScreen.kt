package com.example.musicplayer.ui.apple
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.musicplayer.data.*
import com.example.musicplayer.ui.theme.*
import dev.chrisbanes.haze.*
import java.io.File
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppleLibraryShell(
    tracks: List<LocalTrack>, playlists: List<UserPlaylist>, favoriteIds: Set<Long>, selectedFolderUris: List<Uri>,
    isScanning: Boolean, scannedFilesCount: Int, scanStatusText: String, currentTrack: LocalTrack?, isPlaying: Boolean,
    playbackProgressProvider: () -> Float, darkTheme: Boolean, amoledTheme: Boolean, playerStyle: NowPlayingStyle,
    lyricsStyle: LyricsStyle, crossfadeSec: Int, landscapeNavOnRight: Boolean, hideDuplicates: Boolean,
    ignoreJunkFolders: Boolean, autoRefreshLibrary: Boolean, minDurationSec: Int, monetMode: MonetMode,
    paletteStyle: PaletteStyle, coverAccent: Color, customSeedColor: Color, onSetDarkTheme: (Boolean) -> Unit,
    onSetAmoledTheme: (Boolean) -> Unit, onSelectPlayerStyle: (NowPlayingStyle) -> Unit,
    onSelectLyricsStyle: (LyricsStyle) -> Unit, onSelectCrossfadeSec: (Int) -> Unit,
    onSetLandscapeNavOnRight: (Boolean) -> Unit, onSetHideDuplicates: (Boolean) -> Unit,
    onSetIgnoreJunkFolders: (Boolean) -> Unit, onSetAutoRefreshLibrary: (Boolean) -> Unit,
    onSetMinDurationSec: (Int) -> Unit, onSelectMonetMode: (MonetMode) -> Unit,
    onSelectPaletteStyle: (PaletteStyle) -> Unit, onSelectCustomColor: (Color) -> Unit,
    onRefreshLibrary: () -> Unit, onClearCoverCache: () -> Unit, onAddFolderClick: () -> Unit,
    onRemoveFolderClick: (Uri) -> Unit, importedUris: List<Uri>, onImportFilesClick: () -> Unit,
    onRemoveImportedUri: (Uri) -> Unit, onSelectTrack: (Int, List<LocalTrack>) -> Unit,
    onShuffleAll: (List<LocalTrack>) -> Unit, onCreatePlaylistClick: () -> Unit,
    onRenamePlaylistClick: (UserPlaylist) -> Unit, onDeletePlaylistClick: (UserPlaylist) -> Unit,
    onTogglePlayPause: () -> Unit, onPlayNext: (LocalTrack) -> Unit, onAddToQueue: (LocalTrack) -> Unit,
    onRemoveTrackFromPlaylist: (LocalTrack, String) -> Unit, onDeleteTrackFromDevice: (LocalTrack) -> Unit,
    onToggleTrackFavorite: (LocalTrack) -> Unit, onAddTrackToPlaylist: (LocalTrack) -> Unit,
    externalNavTarget: Pair<String, String>?, onConsumeExternalNav: () -> Unit,
    onMiniPlayerBounds: (Rect, Rect) -> Unit, onTrackTapOrigin: (Rect?, Rect?) -> Unit, onOpenNowPlaying: () -> Unit
) {
    val ctx = LocalContext.current
    val haze = rememberHazeState()
    var tab by remember { mutableIntStateOf(0) }
    var seg by remember { mutableIntStateOf(0) }
    var q by remember { mutableStateOf("") }
    var sort by remember { mutableStateOf(LibrarySortMode.TITLE_ASC) }
    var sortMenu by remember { mutableStateOf(false) }
    var dArtist by remember { mutableStateOf<String?>(null) }
    var dAlbum by remember { mutableStateOf<String?>(null) }
    var customTitle by remember { mutableStateOf<String?>(null) }
    var customTracks by remember { mutableStateOf<List<LocalTrack>>(emptyList()) }
    var menuTrack by remember { mutableStateOf<LocalTrack?>(null) }
    var delTrack by remember { mutableStateOf<LocalTrack?>(null) }
    var tick by remember { mutableIntStateOf(0) }
    val tracksById = remember(tracks) { tracks.associateBy { it.id } }
    val folders = remember(tracks) { tracks.groupBy { it.folderName }.toSortedMap(String.CASE_INSENSITIVE_ORDER) }
    val cacheMb = remember(tracks.size, tick) { String.format(Locale.US, "%.1f", (File(ctx.cacheDir, "covers").listFiles()?.sumOf { it.length() } ?: 0L) / (1024.0 * 1024.0)) }
    LaunchedEffect(externalNavTarget) {
        val t = externalNavTarget ?: return@LaunchedEffect
        if (t.second.isNotBlank()) { tab = 0; customTitle = null; q = ""; if (t.first == "artist") { seg = 1; dAlbum = null; dArtist = t.second } else if (t.first == "album") { seg = 2; dArtist = null; dAlbum = t.second } }
        onConsumeExternalNav()
    }
    BackHandler(enabled = customTitle != null || dAlbum != null || dArtist != null) { if (customTitle != null) customTitle = null else if (dAlbum != null) dAlbum = null else dArtist = null }
    val botPad = appleBottomListPadding(currentTrack != null)
    Box(Modifier.fillMaxSize().background(AppleColors.Background)) {
        Box(Modifier.fillMaxSize().hazeSource(haze)) {
            when {
                customTitle != null -> AppleTracksContent(customTracks, currentTrack, isPlaying, false, 0, q, { q = it }, 0, {}, sort, sortMenu, { sortMenu = it }, { sort = it; sortMenu = false }, null, customTitle, {}, {}, { customTitle = null }, botPad, onRefreshLibrary, onSelectTrack, onShuffleAll, onTrackTapOrigin, { menuTrack = it })
                tab == 3 -> AppleHomeContent(tracks, tracksById, currentTrack, isPlaying, botPad, onSelectTrack, onShuffleAll, { alb -> tab = 0; seg = 2; dAlbum = alb; dArtist = null }, { PlaybackHistoryManager.ensureLoaded(ctx); customTitle = "История прослушивания"; customTracks = PlaybackHistoryManager.entries.mapNotNull { tracksById[it.trackId] } }, onTrackTapOrigin, { menuTrack = it })
                tab == 1 -> ApplePlaylistsContent(tracks, tracksById, playlists, favoriteIds, botPad, onCreatePlaylistClick, onRenamePlaylistClick, onDeletePlaylistClick, { title, list -> customTitle = title; customTracks = list })
                tab == 2 -> AppleSettingsScreen(darkTheme, amoledTheme, playerStyle, lyricsStyle, crossfadeSec, landscapeNavOnRight, hideDuplicates, ignoreJunkFolders, autoRefreshLibrary, minDurationSec, monetMode, paletteStyle, customSeedColor, tracks.size, cacheMb, selectedFolderUris, folders, importedUris, botPad, onSetDarkTheme, onSetAmoledTheme, onSelectPlayerStyle, onSelectLyricsStyle, onSelectCrossfadeSec, onSetLandscapeNavOnRight, onSetHideDuplicates, onSetIgnoreJunkFolders, onSetAutoRefreshLibrary, onSetMinDurationSec, onSelectMonetMode, onSelectPaletteStyle, onSelectCustomColor, onAddFolderClick, onRemoveFolderClick, onImportFilesClick, onRemoveImportedUri, { fn, list -> customTitle = fn; customTracks = list }, onRefreshLibrary, { onClearCoverCache(); tick++ })
                else -> AppleTracksContent(tracks, currentTrack, isPlaying, isScanning, scannedFilesCount, q, { q = it }, seg, { seg = it; dArtist = null; dAlbum = null }, sort, sortMenu, { sortMenu = it }, { sort = it; sortMenu = false }, dArtist, dAlbum, { dArtist = it; dAlbum = null }, { dAlbum = it }, { if (dAlbum != null) dAlbum = null else dArtist = null }, botPad, onRefreshLibrary, onSelectTrack, onShuffleAll, onTrackTapOrigin, { menuTrack = it })
            }
        }
        AppleFloatingDock(haze, currentTrack, isPlaying, playbackProgressProvider, tab, { customTitle = null; tab = it }, onTogglePlayPause, onOpenNowPlaying, onMiniPlayerBounds, Modifier.align(Alignment.BottomCenter))
    }

    val mt = menuTrack
    if (mt != null) {
        val fav = mt.id in favoriteIds
        ModalBottomSheet(onDismissRequest = { menuTrack = null }, containerColor = AppleColors.GroupSurface) {
            Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = AppleDimens.screenPadding, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(mt.title, color = AppleColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${mt.artist} • ${mt.formatLabel} • ${mt.bitrateKbps} kbps", color = AppleColors.TextSecondary, fontSize = 13.sp, maxLines = 1)
                Spacer(Modifier.height(10.dp)); AppleHairlineDivider()
                AppleSheetAction(Icons.Rounded.QueuePlayNext, "Воспроизвести следующим") { onPlayNext(mt); menuTrack = null }; AppleHairlineDivider()
                AppleSheetAction(Icons.AutoMirrored.Rounded.QueueMusic, "Добавить в очередь") { onAddToQueue(mt); menuTrack = null }; AppleHairlineDivider()
                AppleSheetAction(if (fav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, if (fav) "Убрать из избранного" else "В избранное", if (fav) AppleColors.Accent else AppleColors.TextPrimary) { onToggleTrackFavorite(mt); menuTrack = null }; AppleHairlineDivider()
                AppleSheetAction(Icons.AutoMirrored.Rounded.PlaylistAdd, "Добавить в плейлист") { onAddTrackToPlaylist(mt); menuTrack = null }; AppleHairlineDivider()
                AppleSheetAction(Icons.Rounded.DeleteForever, "Удалить с устройства", AppleColors.Accent) { delTrack = mt; menuTrack = null }
            }
        }
    }
    val cd = delTrack
    if (cd != null) AlertDialog(onDismissRequest = { delTrack = null }, title = { Text("Удалить файл?") }, text = { Text("Трек «${cd.title}» будет удалён с устройства.") }, confirmButton = { TextButton({ onDeleteTrackFromDevice(cd); delTrack = null }) { Text("Удалить", color = AppleColors.Accent) } }, dismissButton = { TextButton({ delTrack = null }) { Text("Отмена") } })
}

@Composable
private fun AppleSheetAction(icon: ImageVector, label: String, tint: Color = AppleColors.TextPrimary, onClick: () -> Unit) {
    val i = remember { MutableInteractionSource() }
    Row(Modifier.fillMaxWidth().clickable(i, null, onClick = onClick).padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp)); Text(label, color = tint, fontSize = 16.sp)
    }
}

@Composable
fun AppleTracksContent(
    tracks: List<LocalTrack>, currentTrack: LocalTrack?, isPlaying: Boolean, isScanning: Boolean, scannedFilesCount: Int,
    searchQuery: String, onSearchQueryChange: (String) -> Unit, segmentIndex: Int, onSelectSegment: (Int) -> Unit,
    sortMode: LibrarySortMode, showSortMenu: Boolean, onToggleSortMenu: (Boolean) -> Unit, onSelectSortMode: (LibrarySortMode) -> Unit,
    drillArtist: String?, drillAlbum: String?, onSelectArtist: (String) -> Unit, onSelectAlbum: (String) -> Unit,
    onNavigateBack: () -> Unit, bottomPadding: Dp, onRefreshLibrary: () -> Unit,
    onSelectTrack: (Int, List<LocalTrack>) -> Unit, onShuffleAll: (List<LocalTrack>) -> Unit,
    onTrackTapOrigin: (Rect?, Rect?) -> Unit, onOpenTrackMenu: (LocalTrack) -> Unit
) {
    val ctx = LocalContext.current
    val searched = remember(tracks, searchQuery) {
        val q = searchQuery.trim().lowercase(Locale.getDefault())
        if (q.isEmpty()) tracks else tracks.filter { it.title.lowercase(Locale.getDefault()).contains(q) || it.artist.lowercase(Locale.getDefault()).contains(q) || it.album.lowercase(Locale.getDefault()).contains(q) }
    }
    val artists = remember(searched) { searched.groupBy { it.artist.trim().ifBlank { "Неизвестный исполнитель" } }.toSortedMap(String.CASE_INSENSITIVE_ORDER) }
    val albums = remember(searched) { searched.groupBy { it.album.trim().ifBlank { "Без альбома" } }.toSortedMap(String.CASE_INSENSITIVE_ORDER) }
    val displayed = remember(searched, sortMode, drillArtist, drillAlbum) {
        val d = searched.filter { t -> (drillArtist == null || t.artist.trim().ifBlank { "Неизвестный исполнитель" }.equals(drillArtist, true)) && (drillAlbum == null || t.album.trim().ifBlank { "Без альбома" }.equals(drillAlbum, true)) }
        when (sortMode) {
            LibrarySortMode.TITLE_DESC -> d.sortedByDescending { it.title.lowercase(Locale.getDefault()) }
            LibrarySortMode.NEWEST -> d.sortedByDescending { it.dateAddedSec }
            LibrarySortMode.ARTIST -> d.sortedBy { it.artist.lowercase(Locale.getDefault()) }
            LibrarySortMode.ALBUM -> d.sortedBy { it.album.lowercase(Locale.getDefault()) }
            LibrarySortMode.DURATION -> d.sortedByDescending { it.durationMs }
            else -> d.sortedBy { it.title.lowercase(Locale.getDefault()) }
        }
    }
    Column(Modifier.fillMaxSize().background(AppleColors.Background)) {
        AppleTopBar(
            title = drillAlbum ?: drillArtist ?: "Треки",
            leadingAction = if (drillArtist != null || drillAlbum != null) {{
                val bi = remember { MutableInteractionSource() }
                Row(Modifier.clickable(bi, null, onClick = onNavigateBack), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Назад", tint = AppleColors.Accent, modifier = Modifier.size(20.dp)); Text("Назад", color = AppleColors.Accent, fontSize = 16.sp) }
            }} else null,
            trailingActions = {
                AppleTopIconButton(icon = Icons.Rounded.Refresh, contentDescription = "Обновить", onClick = onRefreshLibrary)
                Box {
                    AppleTopIconButton(icon = Icons.AutoMirrored.Rounded.Sort, contentDescription = "Сортировка", onClick = { onToggleSortMenu(!showSortMenu) })
                    DropdownMenu(showSortMenu, { onToggleSortMenu(false) }) { LibrarySortMode.entries.forEach { m -> DropdownMenuItem({ Text(m.title) }, { onSelectSortMode(m) }) } }
                }
            }
        )
        Column(Modifier.fillMaxWidth().padding(horizontal = AppleDimens.screenPadding), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            AppleSearchField(searchQuery, onSearchQueryChange)
            if (drillArtist == null && drillAlbum == null) AppleSegmented(listOf("Треки", "Артисты", "Альбомы"), segmentIndex, onSelectSegment)
        }
        Spacer(Modifier.height(10.dp)); AppleHairlineDivider()
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = bottomPadding)) {
            if (segmentIndex == 0 && drillArtist == null && drillAlbum == null && displayed.isNotEmpty()) {
                item(key = "at_qa") {
                    Column {
                        Row(Modifier.fillMaxWidth().padding(horizontal = AppleDimens.screenPadding, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            AppleButton("Слушать", { onSelectTrack(0, displayed) }, Modifier.weight(1f), Icons.Rounded.PlayArrow)
                            AppleButton("Перемешать", { onShuffleAll(displayed) }, Modifier.weight(1f), Icons.Rounded.Shuffle)
                        }
                        AppleHairlineDivider()
                    }
                }
            }
            when {
                segmentIndex == 1 && drillArtist == null -> items(artists.entries.toList(), key = { "aa_${it.key}" }) { (name, list) -> AppleListRow(name, "${list.size} треков", list.firstOrNull()?.let { it.artworkUri ?: it.contentUri }, fallbackIcon = Icons.Rounded.Person, artworkShape = AppleDimens.pillShape, onClick = { _, _ -> onSelectArtist(name) }) }
                segmentIndex == 2 && drillAlbum == null -> items(albums.entries.toList(), key = { "ab_${it.key}" }) { (name, list) -> AppleListRow(name, "${list.firstOrNull()?.artist.orEmpty()} • ${list.size} треков", list.firstOrNull()?.let { it.artworkUri ?: it.contentUri }, fallbackIcon = Icons.Rounded.Album, onClick = { _, _ -> onSelectAlbum(name) }) }
                else -> itemsIndexed(displayed, key = { _, t -> "at_${t.id}" }) { idx, t -> AppleTrackListRow(t, currentTrack?.id == t.id, LibraryFilterPrefs.showAlbumSubtitle, { r, k -> onTrackTapOrigin(r, k); onSelectTrack(idx, displayed) }, { onOpenTrackMenu(t) }) }
            }
        }
    }
}
