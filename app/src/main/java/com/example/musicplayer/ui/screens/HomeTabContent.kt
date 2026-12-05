package com.example.musicplayer.ui.screens

import android.content.Context
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.musicplayer.data.LocalTrack
import com.example.musicplayer.data.PlaybackHistoryManager
import com.example.musicplayer.ui.components.SonoraMotion
import com.example.musicplayer.ui.components.sonoraMorphPress
import com.example.musicplayer.ui.theme.CoverShapeStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeTabContent(
    tracks: List<LocalTrack>,
    tracksById: Map<Long, LocalTrack>,
    favoriteIds: Set<Long>,
    listBottomPadding: androidx.compose.ui.unit.Dp,
    onSelectTrack: (Int, List<LocalTrack>) -> Unit,
    onShuffleAll: (List<LocalTrack>) -> Unit,
    onOpenAlbum: (String) -> Unit,
    onOpenHistory: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    PlaybackHistoryManager.ensureLoaded(context)

    val prefs = remember(context) {
        context.getSharedPreferences("music_player_prefs", Context.MODE_PRIVATE)
    }
    val shapeStyle = remember {
        prefs.getString("cover_shape_style", null)?.let { saved ->
            CoverShapeStyle.entries.firstOrNull { it.name == saved }
        } ?: CoverShapeStyle.COOKIE_12
    }
    val isFrostGlass = com.example.musicplayer.ui.theme.SonoraDesignPrefs.designSystem == com.example.musicplayer.ui.theme.AppDesignSystem.APPLE_FROST_GLASS
    val m3CoverShape = remember(shapeStyle, isFrostGlass) {
        if (isFrostGlass) RoundedCornerShape(14.dp) else resolveM3CoverShape(shapeStyle)
    }

    var rerollTick by remember { mutableIntStateOf(0) }
    val albumOfTheDay = remember(tracks.size, rerollTick) {
        PlaybackHistoryManager.resolveAlbumOfTheDay(
            context = context,
            tracks = tracks,
            forceReroll = rerollTick > 0
        )
    }

    val historyEntries = PlaybackHistoryManager.entries
    val recentTracks = remember(historyEntries, tracksById, tracks) {
        val fromHistory = historyEntries
            .mapNotNull { tracksById[it.trackId] }
            .distinctBy { it.id }
            .take(8)
        if (fromHistory.size >= 4) {
            fromHistory
        } else {
            val fallback = tracks.sortedByDescending { it.dateAddedSec }.take(8)
            (fromHistory + fallback).distinctBy { it.id }.take(8)
        }
    }

    var mixRerollSalt by remember { mutableIntStateOf(0) }
    val dailyMixTracks = remember(tracks.size, mixRerollSalt) {
        if (tracks.isEmpty()) emptyList()
        else {
            val todaySeed = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()).hashCode().toLong()
            val rng = kotlin.random.Random(todaySeed xor (tracks.size.toLong() * 31L) xor (mixRerollSalt.toLong() * 10007L))
            tracks.shuffled(rng).take(25)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 4.dp,
            bottom = listBottomPadding
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Большая карточка «АЛЬБОМ ДНЯ»
        if (albumOfTheDay != null) {
            item(key = "home_album_of_day") {
                val aotdCoverUri = albumOfTheDay.tracks.firstOrNull()?.let { it.artworkUri ?: it.contentUri }
                val aotdReq = remember(aotdCoverUri) {
                    aotdCoverUri?.let { ImageRequest.Builder(context).data(it).size(360).build() }
                }
                val totalMin = (albumOfTheDay.tracks.sumOf { it.durationMs } / 60_000L).coerceAtLeast(1L)
                val cardInt = remember { MutableInteractionSource() }

                val aotdShape = RoundedCornerShape(if (isFrostGlass) 20.dp else 32.dp)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .sonoraMorphPress(cardInt, pressedScale = 0.98f, restingCornerDp = if (isFrostGlass) 20f else 32f, pressedCornerDp = 16f)
                        .then(
                            if (isFrostGlass) Modifier.border(
                                0.8.dp,
                                androidx.compose.ui.graphics.Brush.verticalGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.24f),
                                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
                                    )
                                ),
                                aotdShape
                            ) else Modifier
                        )
                        .combinedClickable(
                            interactionSource = cardInt,
                            indication = null,
                            onClick = { onOpenAlbum(albumOfTheDay.albumName) },
                            onLongClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                rerollTick++
                            }
                        ),
                    shape = aotdShape,
                    color = if (isFrostGlass) MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.82f) else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1.05f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                            ) {
                                Text(
                                    text = "АЛЬБОМ ДНЯ",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }

                            Text(
                                text = albumOfTheDay.albumName,
                                style = if (isFrostGlass) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = albumOfTheDay.artistName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.88f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${albumOfTheDay.tracks.size} треков • $totalMin мин",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.68f),
                                    maxLines = 1
                                )
                            }

                            Spacer(Modifier.height(2.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val playBtnInt = remember { MutableInteractionSource() }
                                Button(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectTrack(0, albumOfTheDay.tracks)
                                    },
                                    interactionSource = playBtnInt,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .sonoraMorphPress(playBtnInt, pressedScale = 0.92f, restingCornerDp = 24f, pressedCornerDp = 14f),
                                    shape = CircleShape,
                                    contentPadding = PaddingValues(horizontal = 14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(19.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Слушать", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                                }

                                val shufBtnInt = remember { MutableInteractionSource() }
                                FilledTonalIconButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onShuffleAll(albumOfTheDay.tracks)
                                    },
                                    interactionSource = shufBtnInt,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .sonoraMorphPress(shufBtnInt, pressedScale = 0.88f, restingCornerDp = 24f, pressedCornerDp = 14f),
                                    shape = CircleShape,
                                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                ) {
                                    Icon(Icons.Rounded.Shuffle, contentDescription = "Перемешать альбом", modifier = Modifier.size(21.dp))
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(0.95f)
                                .aspectRatio(1f)
                                .clip(m3CoverShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Album,
                                contentDescription = null,
                                modifier = Modifier.size(56.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                            )
                            if (aotdReq != null) {
                                AsyncImage(
                                    model = aotdReq,
                                    contentDescription = albumOfTheDay.albumName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Секция «Недавнее» (горизонтальные колонки по 2 пилюли в каждой)
        if (recentTracks.isNotEmpty()) {
            item(key = "home_recent_section") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Недавнее",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        val moreInt = remember { MutableInteractionSource() }
                        FilledTonalIconButton(
                            onClick = onOpenHistory,
                            interactionSource = moreInt,
                            modifier = Modifier
                                .size(38.dp)
                                .sonoraMorphPress(moreInt, pressedScale = 0.88f, restingCornerDp = 19f, pressedCornerDp = 11f),
                            shape = CircleShape
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Вся история",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    val pairedColumns = remember(recentTracks) { recentTracks.chunked(2) }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pairedColumns.forEach { colTracks ->
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                colTracks.forEach { rTrack ->
                                    val rIdx = recentTracks.indexOfFirst { it.id == rTrack.id }.coerceAtLeast(0)
                                    val rReq = remember(rTrack.id) {
                                        ImageRequest.Builder(context)
                                            .data(rTrack.artworkUri ?: rTrack.contentUri)
                                            .size(140)
                                            .build()
                                    }
                                    val pillInt = remember { MutableInteractionSource() }
                                    Surface(
                                        modifier = Modifier
                                            .width(178.dp)
                                            .height(62.dp)
                                            .sonoraMorphPress(pillInt, pressedScale = 0.94f, restingCornerDp = 31f, pressedCornerDp = 18f)
                                            .clickable(
                                                interactionSource = pillInt,
                                                indication = null
                                            ) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onSelectTrack(rIdx, recentTracks)
                                            },
                                        shape = if (isFrostGlass) RoundedCornerShape(14.dp) else CircleShape,
                                        color = if (isFrostGlass) MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f) else MaterialTheme.colorScheme.surfaceContainerLow
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(horizontal = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(46.dp)
                                                    .clip(m3CoverShape)
                                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.MusicNote,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(20.dp),
                                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                                )
                                                AsyncImage(
                                                    model = rReq,
                                                    contentDescription = rTrack.title,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = rTrack.title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = rTrack.artist,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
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

        // 3. Карточка «DAILY MIX — По истории прослушиваний»
        if (dailyMixTracks.isNotEmpty()) {
            item(key = "home_daily_mix_card") {
                val mixCovers = remember(dailyMixTracks) {
                    dailyMixTracks
                        .distinctBy { it.album.ifBlank { it.id.toString() } }
                        .take(3)
                        .map { it.artworkUri ?: it.contentUri }
                }
                val mixInt = remember { MutableInteractionSource() }
                val mixShape = RoundedCornerShape(if (isFrostGlass) 20.dp else 28.dp)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .sonoraMorphPress(mixInt, pressedScale = 0.96f, restingCornerDp = if (isFrostGlass) 20f else 28f, pressedCornerDp = 16f)
                        .then(
                            if (isFrostGlass) Modifier.border(
                                0.8.dp,
                                androidx.compose.ui.graphics.Brush.verticalGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.24f),
                                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
                                    )
                                ),
                                mixShape
                            ) else Modifier
                        )
                        .combinedClickable(
                            interactionSource = mixInt,
                            indication = null,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectTrack(0, dailyMixTracks)
                            },
                            onLongClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                mixRerollSalt++
                            }
                        ),
                    shape = mixShape,
                    color = if (isFrostGlass) MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.82f) else MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "DAILY MIX",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Случайный микс дня • ${dailyMixTracks.size} треков",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // 3 перекрывающихся фигурных бейджа справа
                        Row(
                            horizontalArrangement = Arrangement.spacedBy((-14).dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            mixCovers.forEachIndexed { idx, uri ->
                                val req = remember(uri) {
                                    ImageRequest.Builder(context).data(uri).size(140).build()
                                }
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(m3CoverShape)
                                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                        .border(2.dp, MaterialTheme.colorScheme.primaryContainer, m3CoverShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MusicNote,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    AsyncImage(
                                        model = req,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

fun formatTodayDateRussian(): String {
    return SimpleDateFormat("d MMMM", Locale("ru")).format(Date())
}
