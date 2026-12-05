package com.example.musicplayer.ui.apple
import android.content.Context
import android.media.AudioManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.musicplayer.data.*
import com.example.musicplayer.ui.components.EqualizerBottomSheet
import com.example.musicplayer.ui.screens.formatDuration
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppleNowPlayingScreen(
    track: LocalTrack, queue: List<LocalTrack>, isPlaying: Boolean, isFavorite: Boolean,
    positionMsProvider: () -> Long, durationMs: Long, onClose: () -> Unit,
    onSwipeDragDelta: (Float) -> Unit, onSwipeDragCancel: () -> Unit, onCloseBySwipe: () -> Unit,
    onTogglePlayPause: () -> Unit, onToggleFavorite: () -> Unit, onSelectQueueIndex: (Int) -> Unit,
    onNavigateToArtist: (String) -> Unit, onPrevious: () -> Unit, onNext: () -> Unit,
    onSeekToMs: (Long) -> Unit, onSeekToFraction: (Float) -> Unit
) {
    val ctx = LocalContext.current; val haptic = LocalHapticFeedback.current; val density = LocalDensity.current
    var dragging by remember { mutableStateOf(false) }
    var dragFrac by remember { mutableFloatStateOf(0f) }
    var showLyrics by remember { mutableStateOf(false) }
    var showEq by remember { mutableStateOf(false) }
    var showQueue by remember { mutableStateOf(false) }
    var lyrics by remember(track.id) { mutableStateOf<TrackLyrics?>(null) }
    var loadingLyr by remember(track.id) { mutableStateOf(true) }
    LaunchedEffect(track.id) { loadingLyr = true; lyrics = LyricsRepository.searchLyrics(ctx, track, false).lyrics; loadingLyr = false }
    BackHandler(enabled = showLyrics) { showLyrics = false }
    var liveMs by remember(track.id) { mutableLongStateOf(positionMsProvider()) }
    LaunchedEffect(track.id, isPlaying) { while (true) { liveMs = positionMsProvider(); delay(180L) } }
    val safeDur = durationMs.coerceAtLeast(1L)
    val shownMs = if (dragging) (dragFrac * safeDur).toLong() else liveMs.coerceIn(0L, safeDur)
    val progress = if (dragging) dragFrac else (shownMs.toFloat() / safeDur.toFloat()).coerceIn(0f, 1f)
    val coverScale by animateFloatAsState(if (isPlaying) 1.0f else 0.82f, spring(0.68f, 310f), label = "acs")
    val barThick by animateFloatAsState(if (dragging) 7f else 4f, tween(150), label = "ast")
    val coverReq = remember(track.id) { ImageRequest.Builder(ctx).data(track.artworkUri ?: track.contentUri).size(720).crossfade(true).build() }
    val qualityText = remember(track.formatLabel, track.bitrateKbps, track.sampleRateHz) {
        val sr = when { track.sampleRateHz >= 1_000_000 -> String.format(Locale.US, "%.1f MHz", track.sampleRateHz / 1_000_000.0); track.sampleRateHz % 1000 == 0 -> "${track.sampleRateHz / 1000} kHz"; else -> String.format(Locale.US, "%.1f kHz", track.sampleRateHz / 1000.0) }
        buildString { append(track.formatLabel); if (track.bitrateKbps > 0) append(" • ${track.bitrateKbps} kbps"); if (track.sampleRateHz > 0) append(" • $sr") }
    }
    val am = remember(ctx) { ctx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager }
    val maxVol = remember(am) { (am?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15).coerceAtLeast(1) }
    var volFrac by remember { mutableFloatStateOf(((am?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: maxVol / 2).toFloat() / maxVol.toFloat()).coerceIn(0f, 1f)) }
    val dismissPx = with(density) { 120.dp.toPx() }; val dismissVel = with(density) { 800.dp.toPx() }

    Box(Modifier.fillMaxSize().background(AppleColors.Background).pointerInput(Unit) {
        val tr = VelocityTracker(); var ty = 0f
        detectVerticalDragGestures(onDragStart = { tr.resetTracking(); ty = 0f }, onVerticalDrag = { c, dy -> c.consume(); tr.addPosition(c.uptimeMillis, c.position); ty = (ty + dy).coerceAtLeast(0f); onSwipeDragDelta(dy) }, onDragEnd = { if (ty >= dismissPx || tr.calculateVelocity().y >= dismissVel) onCloseBySwipe() else onSwipeDragCancel() }, onDragCancel = { onSwipeDragCancel() })
    }) {
        AsyncImage(model = coverReq, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().graphicsLayer { scaleX = 1.25f; scaleY = 1.25f }.let { if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) it.blur(72.dp) else it })
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0.0f to Color.Black.copy(0.58f), 0.5f to Color.Black.copy(0.68f), 1.0f to Color.Black.copy(0.84f))))
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 24.dp, vertical = 12.dp), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
            val hi = remember { MutableInteractionSource() }
            Box(Modifier.padding(top = 4.dp).width(38.dp).height(5.dp).clip(CircleShape).background(Color.White.copy(0.34f)).clickable(hi, null, onClick = onClose))
            if (showLyrics) {
                AppleLyricsPanel(lyrics, loadingLyr, shownMs, onSeekToMs, Modifier.weight(1f).fillMaxWidth().padding(vertical = 16.dp))
            } else {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Box(Modifier.fillMaxWidth().aspectRatio(1f).graphicsLayer { scaleX = coverScale; scaleY = coverScale }.shadow(24.dp, RoundedCornerShape(AppleDimens.radiusCover), false, Color.Black.copy(0.55f), Color.Black.copy(0.65f)).clip(RoundedCornerShape(AppleDimens.radiusCover)).background(AppleColors.GroupSurface), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.MusicNote, null, tint = AppleColors.TextSecondary, modifier = Modifier.size(80.dp))
                        AsyncImage(model = coverReq, contentDescription = track.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    }
                }
            }
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(track.title, style = AppleTypography.playerTitle, maxLines = 1, modifier = Modifier.basicMarquee())
                        Spacer(Modifier.height(2.dp))
                        val ai = remember { MutableInteractionSource() }
                        Text(track.artist, color = AppleColors.TextSecondary, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.clickable(ai, null) { onNavigateToArtist(track.artist) })
                    }
                    Spacer(Modifier.width(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        val fi = remember { MutableInteractionSource() }
                        Box(Modifier.size(32.dp).clickable(fi, null) { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onToggleFavorite() }, contentAlignment = Alignment.Center) { Icon(if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, "Избранное", tint = if (isFavorite) AppleColors.Accent else Color.White.copy(0.82f), modifier = Modifier.size(22.dp)) }
                        val mi = remember { MutableInteractionSource() }
                        Box(Modifier.size(32.dp).clickable(mi, null) { showQueue = true }, contentAlignment = Alignment.Center) { Icon(Icons.Rounded.MoreHoriz, "Ещё", tint = Color.White.copy(0.82f), modifier = Modifier.size(22.dp)) }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Canvas(Modifier.fillMaxWidth().height(20.dp).pointerInput(Unit) { detectTapGestures { onSeekToFraction((it.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)) } }.pointerInput(Unit) { detectHorizontalDragGestures(onDragStart = { dragging = true; dragFrac = (it.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f) }, onHorizontalDrag = { c, _ -> c.consume(); dragFrac = (c.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f) }, onDragEnd = { onSeekToFraction(dragFrac); dragging = false }, onDragCancel = { dragging = false }) }) {
                        val hPx = barThick.dp.toPx(); val topY = (size.height - hPx) / 2f; val r = CornerRadius(hPx / 2f, hPx / 2f)
                        drawRoundRect(Color.White.copy(0.22f), Offset(0f, topY), Size(size.width, hPx), r)
                        if (progress > 0.001f) drawRoundRect(Color.White.copy(if (dragging) 1f else 0.78f), Offset(0f, topY), Size(size.width * progress, hPx), r)
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(formatDuration(shownMs), color = AppleColors.TextSecondary, fontSize = 11.sp)
                        val ei = remember { MutableInteractionSource() }
                        Text(qualityText, color = AppleColors.TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1, modifier = Modifier.clickable(ei, null) { showEq = true })
                        Text("-${formatDuration((safeDur - shownMs).coerceAtLeast(0L))}", color = AppleColors.TextSecondary, fontSize = 11.sp)
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                    val pi = remember { MutableInteractionSource() }
                    Box(Modifier.size(56.dp).clickable(pi, null) { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onPrevious() }, contentAlignment = Alignment.Center) { Icon(Icons.Rounded.SkipPrevious, "Назад", tint = Color.White, modifier = Modifier.size(40.dp)) }
                    val pli = remember { MutableInteractionSource() }
                    Box(Modifier.size(76.dp).clickable(pli, null) { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onTogglePlayPause() }, contentAlignment = Alignment.Center) { Icon(if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, "Play", tint = Color.White, modifier = Modifier.size(58.dp)) }
                    val ni = remember { MutableInteractionSource() }
                    Box(Modifier.size(56.dp).clickable(ni, null) { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onNext() }, contentAlignment = Alignment.Center) { Icon(Icons.Rounded.SkipNext, "Вперёд", tint = Color.White, modifier = Modifier.size(40.dp)) }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    val vdi = remember { MutableInteractionSource() }
                    Icon(Icons.Rounded.Remove, "Тише", tint = AppleColors.TextSecondary, modifier = Modifier.size(18.dp).clickable(vdi, null) { val n = (volFrac - 1f / maxVol).coerceIn(0f, 1f); volFrac = n; am?.setStreamVolume(AudioManager.STREAM_MUSIC, (n * maxVol).roundToInt(), 0) })
                    Canvas(Modifier.weight(1f).height(20.dp).pointerInput(Unit) { detectTapGestures { val f = (it.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f); volFrac = f; am?.setStreamVolume(AudioManager.STREAM_MUSIC, (f * maxVol).roundToInt(), 0) } }.pointerInput(Unit) { detectHorizontalDragGestures { c, _ -> c.consume(); val f = (c.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f); volFrac = f; am?.setStreamVolume(AudioManager.STREAM_MUSIC, (f * maxVol).roundToInt(), 0) } }) {
                        val hPx = 4.dp.toPx(); val topY = (size.height - hPx) / 2f; val r = CornerRadius(hPx / 2f, hPx / 2f)
                        drawRoundRect(Color.White.copy(0.22f), Offset(0f, topY), Size(size.width, hPx), r)
                        if (volFrac > 0.001f) drawRoundRect(Color.White.copy(0.78f), Offset(0f, topY), Size(size.width * volFrac, hPx), r)
                    }
                    val vui = remember { MutableInteractionSource() }
                    Icon(Icons.Rounded.Add, "Громче", tint = AppleColors.TextSecondary, modifier = Modifier.size(18.dp).clickable(vui, null) { val n = (volFrac + 1f / maxVol).coerceIn(0f, 1f); volFrac = n; am?.setStreamVolume(AudioManager.STREAM_MUSIC, (n * maxVol).roundToInt(), 0) })
                }
                Row(Modifier.fillMaxWidth().padding(bottom = 4.dp), horizontalArrangement = Arrangement.SpaceAround, verticalAlignment = Alignment.CenterVertically) {
                    val li = remember { MutableInteractionSource() }
                    Box(Modifier.size(40.dp).clickable(li, null) { showLyrics = !showLyrics }, contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Lyrics, "Текст", tint = if (showLyrics) Color.White else AppleColors.TextSecondary, modifier = Modifier.size(22.dp)) }
                    val ei = remember { MutableInteractionSource() }
                    Box(Modifier.size(40.dp).clickable(ei, null) { showEq = true }, contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Tune, "Эквалайзер", tint = AppleColors.TextSecondary, modifier = Modifier.size(22.dp)) }
                    val qi = remember { MutableInteractionSource() }
                    Box(Modifier.size(40.dp).clickable(qi, null) { showQueue = true }, contentAlignment = Alignment.Center) { Icon(Icons.AutoMirrored.Rounded.QueueMusic, "Очередь", tint = AppleColors.TextSecondary, modifier = Modifier.size(23.dp)) }
                }
            }
        }
    }
    if (showEq) EqualizerBottomSheet(onDismiss = { showEq = false })
    if (showQueue) {
        ModalBottomSheet(onDismissRequest = { showQueue = false }, containerColor = AppleColors.GroupSurface) {
            Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 16.dp)) {
                Text("Далее в очереди", color = AppleColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = AppleDimens.screenPadding, vertical = 10.dp))
                AppleHairlineDivider()
                LazyColumn(Modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = 4.dp)) {
                    itemsIndexed(queue, key = { idx, item -> "apq_${idx}_${item.id}" }) { idx, item -> AppleTrackListRow(item, item.id == track.id, false, { _, _ -> onSelectQueueIndex(idx); showQueue = false }, {}) }
                }
            }
        }
    }
}

@Composable
private fun AppleLyricsPanel(lyrics: TrackLyrics?, isLoading: Boolean, positionMs: Long, onSeekToMs: (Long) -> Unit, modifier: Modifier = Modifier) {
    val synced = lyrics?.synced.orEmpty()
    val plain = remember(lyrics?.plain) { lyrics?.plain?.lines()?.filter { it.isNotBlank() }.orEmpty() }
    val listState = rememberLazyListState()
    val activeIdx = remember(synced, positionMs) { if (synced.isEmpty()) -1 else synced.indexOfLast { it.timeMs <= positionMs }.coerceAtLeast(0) }
    LaunchedEffect(activeIdx) { if (activeIdx in synced.indices) listState.animateScrollToItem((activeIdx - 2).coerceAtLeast(0)) }
    Box(modifier, contentAlignment = Alignment.Center) {
        when {
            isLoading -> Text("Поиск текста...", color = AppleColors.TextSecondary, fontSize = 16.sp)
            synced.isEmpty() && plain.isEmpty() -> Text("Текст песни не найден", color = AppleColors.TextSecondary, fontSize = 16.sp)
            synced.isNotEmpty() -> LazyColumn(state = listState, modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = 32.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                itemsIndexed(synced, key = { idx, l -> "apl_l_${idx}_${l.timeMs}" }) { idx, line ->
                    val act = idx == activeIdx
                    val col by animateColorAsState(if (act) Color.White else Color.White.copy(0.34f), tween(220), label = "alc")
                    val li = remember { MutableInteractionSource() }
                    Text(line.text, color = col, fontSize = if (act) 26.sp else 22.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth().clickable(li, null) { if (line.timeMs > 0L) onSeekToMs(line.timeMs) })
                }
            }
            else -> LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = 32.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                itemsIndexed(plain, key = { idx, _ -> "apl_p_$idx" }) { _, line -> Text(line, color = Color.White.copy(0.88f), fontSize = 22.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold) }
            }
        }
    }
}
