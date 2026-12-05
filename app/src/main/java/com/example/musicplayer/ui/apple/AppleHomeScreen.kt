package com.example.musicplayer.ui.apple
import android.net.Uri
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.musicplayer.data.*
import com.example.musicplayer.ui.screens.formatTodayDateRussian
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppleHomeContent(
    tracks: List<LocalTrack>, tracksById: Map<Long, LocalTrack>, currentTrack: LocalTrack?, isPlaying: Boolean,
    bottomPadding: Dp, onSelectTrack: (Int, List<LocalTrack>) -> Unit, onShuffleAll: (List<LocalTrack>) -> Unit,
    onOpenAlbum: (String) -> Unit, onOpenHistory: () -> Unit, onTrackTapOrigin: (Rect?, Rect?) -> Unit, onOpenTrackMenu: (LocalTrack) -> Unit
) {
    val ctx = LocalContext.current; val haptic = LocalHapticFeedback.current; PlaybackHistoryManager.ensureLoaded(ctx)
    var reroll by remember { mutableIntStateOf(0) }
    val aotd = remember(tracks.size, reroll) { PlaybackHistoryManager.resolveAlbumOfTheDay(ctx, tracks, reroll > 0) }
    val recent = remember(PlaybackHistoryManager.entries, tracksById, tracks) {
        val h = PlaybackHistoryManager.entries.mapNotNull { tracksById[it.trackId] }.distinctBy { it.id }.take(6)
        if (h.size >= 4) h else (h + tracks.sortedByDescending { it.dateAddedSec }.take(6)).distinctBy { it.id }.take(6)
    }
    val mix = remember(tracks.size) { if (tracks.isEmpty()) emptyList() else tracks.shuffled(kotlin.random.Random(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()).hashCode().toLong() xor (tracks.size.toLong() * 31L))).take(25) }
    Column(Modifier.fillMaxSize().background(AppleColors.Background)) {
        AppleTopBar("Главная"); AppleHairlineDivider()
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = bottomPadding)) {
            item(key = "ah_dt") { Text(formatTodayDateRussian().uppercase(Locale("ru")), color = AppleColors.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = AppleDimens.screenPadding).padding(top = 14.dp, bottom = 6.dp)) }
            if (aotd != null) {
                item(key = "ah_aotd") {
                    val req = remember(aotd.albumName) { aotd.tracks.firstOrNull()?.let { it.artworkUri ?: it.contentUri }?.let { ImageRequest.Builder(ctx).data(it).size(540).build() } }
                    val min = (aotd.tracks.sumOf { it.durationMs } / 60_000L).coerceAtLeast(1L)
                    val ci = remember { MutableInteractionSource() }
                    Column(Modifier.fillMaxWidth().padding(horizontal = AppleDimens.screenPadding).combinedClickable(ci, null, onClick = { onOpenAlbum(aotd.albumName) }, onLongClick = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); reroll++ }), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Альбом дня", style = AppleTypography.sectionTitle)
                        Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(AppleDimens.radiusCover)).background(AppleColors.GroupSurface), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Album, null, tint = AppleColors.TextSecondary, modifier = Modifier.size(64.dp))
                            if (req != null) AsyncImage(req, aotd.albumName, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(aotd.albumName, color = AppleColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${aotd.artistName} • ${aotd.tracks.size} треков, $min мин", color = AppleColors.TextSecondary, fontSize = 14.sp, maxLines = 1)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            AppleButton("Слушать", { onSelectTrack(0, aotd.tracks) }, Modifier.weight(1f), Icons.Rounded.PlayArrow)
                            AppleButton("Перемешать", { onShuffleAll(aotd.tracks) }, Modifier.weight(1f), Icons.Rounded.Shuffle)
                        }
                        Spacer(Modifier.height(4.dp))
                    }
                    AppleHairlineDivider()
                }
            }
            if (mix.isNotEmpty()) {
                item(key = "ah_mix") { AppleListRow("Микс дня", "Персональная подборка • ${mix.size} треков", mix.firstOrNull()?.let { it.artworkUri ?: it.contentUri }, fallbackIcon = Icons.Rounded.GraphicEq, onClick = { _, _ -> onSelectTrack(0, mix) }, trailingAction = { Icon(Icons.Rounded.PlayArrow, null, tint = AppleColors.Accent, modifier = Modifier.size(22.dp)) }) }
            }
            if (recent.isNotEmpty()) {
                item(key = "ah_rec_h") {
                    Row(Modifier.fillMaxWidth().padding(horizontal = AppleDimens.screenPadding).padding(top = 16.dp, bottom = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Недавнее", style = AppleTypography.sectionTitle)
                        val ai = remember { MutableInteractionSource() }
                        Text("Все", color = AppleColors.Accent, fontSize = 15.sp, modifier = Modifier.clickable(ai, null, onClick = onOpenHistory))
                    }
                }
                items(recent, key = { "ahr_${it.id}" }) { t ->
                    val idx = recent.indexOfFirst { it.id == t.id }.coerceAtLeast(0)
                    AppleTrackListRow(t, currentTrack?.id == t.id, LibraryFilterPrefs.showAlbumSubtitle, { r, k -> onTrackTapOrigin(r, k); onSelectTrack(idx, recent) }, { onOpenTrackMenu(t) })
                }
            }
        }
    }
}

@Composable
fun ApplePlaylistsContent(
    tracks: List<LocalTrack>, tracksById: Map<Long, LocalTrack>, playlists: List<UserPlaylist>, favoriteIds: Set<Long>,
    bottomPadding: Dp, onCreatePlaylistClick: () -> Unit, onRenamePlaylistClick: (UserPlaylist) -> Unit,
    onDeletePlaylistClick: (UserPlaylist) -> Unit, onOpenPlaylistTracks: (String, List<LocalTrack>) -> Unit
) {
    val ctx = LocalContext.current
    var q by remember { mutableStateOf("") }
    val fav = remember(tracks, favoriteIds) { tracks.filter { it.id in favoriteIds } }
    val loss = remember(tracks) { tracks.filter { it.formatLabel.uppercase(Locale.US) in setOf("FLAC", "WAV", "ALAC", "DSF", "DFF") } }
    PlaybackHistoryManager.ensureLoaded(ctx)
    val hist = remember(PlaybackHistoryManager.entries, tracksById) { PlaybackHistoryManager.entries.mapNotNull { tracksById[it.trackId] } }
    val filtered = remember(playlists, q) { val l = q.trim().lowercase(Locale.getDefault()); if (l.isEmpty()) playlists else playlists.filter { it.name.lowercase(Locale.getDefault()).contains(l) } }
    Column(Modifier.fillMaxSize().background(AppleColors.Background)) {
        AppleTopBar("Плейлисты", trailingActions = { AppleTopIconButton(icon = Icons.Rounded.Add, contentDescription = "Новый плейлист", onClick = onCreatePlaylistClick) })
        Box(Modifier.fillMaxWidth().padding(horizontal = AppleDimens.screenPadding)) { AppleSearchField(q, { q = it }, "Поиск по плейлистам") }
        Spacer(Modifier.height(10.dp)); AppleHairlineDivider()
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = bottomPadding)) {
            if (q.isBlank()) {
                item(key = "ap_f") { ApplePlaylistListRow("Избранное", "${fav.size} треков", fav.firstOrNull()?.let { it.artworkUri ?: it.contentUri }, Icons.Rounded.Favorite, { onOpenPlaylistTracks("Избранное", fav) }) }
                item(key = "ap_l") { ApplePlaylistListRow("Lossless / Hi-Res", "${loss.size} треков", loss.firstOrNull()?.let { it.artworkUri ?: it.contentUri }, Icons.Rounded.GraphicEq, { onOpenPlaylistTracks("Lossless / Hi-Res", loss) }) }
                item(key = "ap_h") { ApplePlaylistListRow("История прослушивания", "${hist.size} треков", hist.firstOrNull()?.let { it.artworkUri ?: it.contentUri }, Icons.Rounded.History, { onOpenPlaylistTracks("История прослушивания", hist) }) }
            }
            items(filtered, key = { "apu_${it.id}" }) { pl ->
                val list = remember(tracksById, pl.trackIds) { pl.trackIds.mapNotNull { tracksById[it] } }
                ApplePlaylistListRow(pl.name, "${list.size} треков", list.firstOrNull()?.let { it.artworkUri ?: it.contentUri }, Icons.AutoMirrored.Rounded.PlaylistPlay, { onOpenPlaylistTracks(pl.name, list) }, { onRenamePlaylistClick(pl) }, { onDeletePlaylistClick(pl) })
            }
        }
    }
}

@Composable
private fun ApplePlaylistListRow(title: String, subtitle: String, coverUri: Uri?, fallbackIcon: ImageVector, onClick: () -> Unit, onRename: (() -> Unit)? = null, onDelete: (() -> Unit)? = null) {
    AppleListRow(title, subtitle, coverUri, fallbackIcon = fallbackIcon, onClick = { _, _ -> onClick() }, trailingAction = if (onRename != null || onDelete != null) {{
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (onRename != null) { val i = remember { MutableInteractionSource() }; Box(Modifier.size(30.dp).clickable(i, null, onClick = onRename), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Edit, null, tint = AppleColors.TextSecondary, modifier = Modifier.size(18.dp)) } }
            if (onDelete != null) { val i = remember { MutableInteractionSource() }; Box(Modifier.size(30.dp).clickable(i, null, onClick = onDelete), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.DeleteOutline, null, tint = AppleColors.Accent, modifier = Modifier.size(18.dp)) } }
        }
    }} else null)
}
