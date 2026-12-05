package com.example.musicplayer.ui.screens

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.MediaMetadataRetriever
import android.os.Build
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp as dpLerp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.musicplayer.ui.components.SonoraMotion
import com.example.musicplayer.ui.components.sonoraPressScale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.ln
import kotlin.math.roundToInt
import androidx.media3.common.Player
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.musicplayer.audio.AudioEffectsController
import com.example.musicplayer.data.LocalTrack
import com.example.musicplayer.data.LyricLine
import com.example.musicplayer.data.LyricsLookupResult
import com.example.musicplayer.data.LyricsRepository
import com.example.musicplayer.data.TrackLyrics
import com.example.musicplayer.ui.components.EqualizerBottomSheet
import com.example.musicplayer.ui.theme.LyricsStyle
import com.example.musicplayer.ui.theme.MonetMode
import com.example.musicplayer.ui.theme.NowPlayingStyle
import java.util.Locale
import kotlin.math.abs
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun NowPlayingScreen(
    track: LocalTrack,
    queue: List<LocalTrack>,
    isPlaying: Boolean,
    isFavorite: Boolean,
    sleepTimerRemainingSec: Int? = null,
    sleepUntilTrackEnd: Boolean = false,
    sleepFadeOut: Boolean = true,
    playbackSpeed: Float = 1.0f,
    playbackPitch: Float = 1.0f,
    loopStartMs: Long? = null,
    loopEndMs: Long? = null,
    positionMsProvider: () -> Long,
    durationMs: Long,
    shuffleEnabled: Boolean,
    repeatMode: Int,
    monetMode: MonetMode,
    playerStyle: NowPlayingStyle = NowPlayingStyle.CARD,
    coverShapeStyle: com.example.musicplayer.ui.theme.CoverShapeStyle = com.example.musicplayer.ui.theme.CoverShapeStyle.COOKIE_12,
    lyricsStyle: LyricsStyle = LyricsStyle.APPLE_MUSIC,
    openProgressProvider: () -> Float = { 1f },
    originCoverRect: Rect? = null,
    originCoverCornerDp: Float = 22f,
    isOpenTarget: Boolean = true,
    isSwipeActiveProvider: () -> Boolean = { false },
    isMorphAnimating: Boolean = false,
    dismissStartScale: Float = 1f,
    dismissStartOffsetYPx: Float = 0f,
    onClose: () -> Unit,
    onSwipeDragDelta: (Float) -> Unit = {},
    onSwipeDragCancel: () -> Unit = {},
    onCloseBySwipe: () -> Unit = onClose,
    onTogglePlayPause: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onCycleSleepTimer: () -> Unit = {},
    onStartSleepTimer: (Int) -> Unit = {},
    onAddSleepTimerMinutes: (Int) -> Unit = {},
    onToggleSleepUntilTrackEnd: () -> Unit = {},
    onToggleSleepFadeOut: (Boolean) -> Unit = {},
    onCancelSleepTimer: () -> Unit = {},
    onSetPlaybackSpeed: (Float) -> Unit = {},
    onSetPlaybackPitch: (Float) -> Unit = {},
    onSetLoopStart: () -> Unit = {},
    onSetLoopEnd: () -> Unit = {},
    onClearAbLoop: () -> Unit = {},
    onSelectQueueIndex: (Int) -> Unit,
    onRemoveQueueIndex: (Int) -> Unit = {},
    onMoveQueueItem: (Int, Int) -> Unit = { _, _ -> },
    onShuffleUpcomingQueue: () -> Unit = {},
    onClearUpcomingQueue: () -> Unit = {},
    onSaveQueueAsPlaylist: (String) -> Unit = {},
    onNavigateToArtist: (String) -> Unit = {},
    onNavigateToAlbum: (String) -> Unit = {},
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeekBy: (Long) -> Unit = {},
    onSeekToMs: (Long) -> Unit = {},
    onSeekToFraction: (Float) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeatMode: () -> Unit,
    onCycleMonetMode: () -> Unit
) {
    if (com.example.musicplayer.ui.theme.SonoraDesignPrefs.designSystem == com.example.musicplayer.ui.theme.AppDesignSystem.APPLE_FROST_GLASS) {
        com.example.musicplayer.ui.apple.AppleNowPlayingScreen(
            track = track, queue = queue, isPlaying = isPlaying, isFavorite = isFavorite,
            positionMsProvider = positionMsProvider, durationMs = durationMs, onClose = onClose,
            onSwipeDragDelta = onSwipeDragDelta, onSwipeDragCancel = onSwipeDragCancel,
            onCloseBySwipe = onCloseBySwipe, onTogglePlayPause = onTogglePlayPause,
            onToggleFavorite = onToggleFavorite, onSelectQueueIndex = onSelectQueueIndex,
            onNavigateToArtist = onNavigateToArtist, onPrevious = onPrevious, onNext = onNext,
            onSeekToMs = onSeekToMs, onSeekToFraction = onSeekToFraction
        )
        return
    }
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val clipboard = LocalClipboardManager.current
    val prefs = remember(context) {
        context.getSharedPreferences("music_player_prefs", Context.MODE_PRIVATE)
    }
    val isWavySeekbar = remember(playerStyle) {
        prefs.getString("seekbar_style", null) != com.example.musicplayer.ui.theme.SeekbarStyle.STRAIGHT.name
    }
    var isDraggingSlider by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }
    var showQueueSheet by remember { mutableStateOf(false) }
    var showEqSheet by remember { mutableStateOf(false) }
    var showSleepTimerSheet by remember { mutableStateOf(false) }
    var showToolsSheet by remember { mutableStateOf(false) }
    var showTrackInfoDialog by remember { mutableStateOf(false) }
    var showSaveQueueDialog by remember { mutableStateOf(false) }
    var queuePlaylistName by remember { mutableStateOf("") }
    var showRemainingTime by remember { mutableStateOf(false) }
    var showLyrics by remember { mutableStateOf(false) }
    var showLyricsSyncBar by remember(track.id) { mutableStateOf(false) }
    var lyricOffsetMs by remember(track.id) {
        mutableLongStateOf(prefs.getLong("lyric_offset_${track.id}", 0L).coerceIn(-5000L, 5000L))
    }
    var lyricsState by remember(track.id) { mutableStateOf<TrackLyrics?>(null) }
    var lyricAlternatives by remember(track.id) { mutableStateOf<List<TrackLyrics>>(emptyList()) }
    var activeAltIndex by remember(track.id) { mutableIntStateOf(0) }
    var lyricsNetworkError by remember(track.id) { mutableStateOf(false) }
    var isLoadingLyrics by remember(track.id) { mutableStateOf(true) }
    var hasTriedLyricsForTrack by remember(track.id) { mutableStateOf(false) }
    var showLyricsSearchDialog by remember { mutableStateOf(false) }
    var manualLyricsQuery by remember { mutableStateOf("") }
    var transitionDir by remember { mutableIntStateOf(1) } // 1 = следующий (влево уходит, справа летит), -1 = предыдущий

    suspend fun loadLyrics(forceRefresh: Boolean, customQuery: String? = null) {
        isLoadingLyrics = true
        val res = LyricsRepository.searchLyrics(
            context = context,
            track = track,
            forceRefresh = forceRefresh,
            customQuery = customQuery
        )
        lyricsState = res.lyrics
        lyricAlternatives = res.alternatives
        activeAltIndex = 0
        lyricsNetworkError = res.hadNetworkError
        hasTriedLyricsForTrack = true
        isLoadingLyrics = false
    }

    LaunchedEffect(track.id) {
        while (isMorphAnimating) {
            kotlinx.coroutines.delay(16L)
        }
        loadLyrics(forceRefresh = false)
    }

    LaunchedEffect(showLyrics, track.id) {
        if (showLyrics && !isLoadingLyrics && lyricsState == null && (!hasTriedLyricsForTrack || lyricsNetworkError)) {
            loadLyrics(forceRefresh = true)
        }
    }

    val safeDuration = durationMs.coerceAtLeast(1L)
    val seekProgressProvider: () -> Float = {
        if (isDraggingSlider) dragFraction
        else (positionMsProvider().toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)
    }

    val sleepActive = sleepTimerRemainingSec != null || sleepUntilTrackEnd
    val sleepShortLabel = when {
        sleepUntilTrackEnd -> "До конца"
        sleepTimerRemainingSec != null -> formatCountdownSec(sleepTimerRemainingSec)
        else -> "Таймер"
    }

    BackHandler(enabled = showLyrics) {
        showLyrics = false
    }

    val coverScale by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.955f,
        animationSpec = SonoraMotion.expressiveSpring(dampingRatio = 0.65f, stiffness = 290f),
        label = "coverScale"
    )

    var seekBurstDir by remember { mutableIntStateOf(0) }
    var seekBurstTick by remember { mutableIntStateOf(0) }
    val seekBurstAnim = remember { Animatable(0f) }
    LaunchedEffect(seekBurstTick) {
        if (seekBurstTick == 0 || seekBurstDir == 0) return@LaunchedEffect
        seekBurstAnim.snapTo(0f)
        seekBurstAnim.animateTo(1f, SonoraMotion.expressiveSpring(dampingRatio = 0.62f, stiffness = 420f))
        kotlinx.coroutines.delay(260L)
        seekBurstAnim.animateTo(0f, SonoraMotion.emphasizedTween(200))
        seekBurstDir = 0
    }

    val lyricsExpandProgress by animateFloatAsState(
        targetValue = if (showLyrics) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (showLyrics) 320 else 260,
            easing = CubicBezierEasing(0.20f, 0.92f, 0.28f, 1.0f)
        ),
        label = "lyricsExpandMorph"
    )

    val lyricsRevealAlpha by animateFloatAsState(
        targetValue = if (showLyrics) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (showLyrics) 220 else 110,
            delayMillis = if (showLyrics) 90 else 0,
            easing = FastOutSlowInEasing
        ),
        label = "lyricsRevealAlpha"
    )

    val lyricsRevealShiftDp by animateFloatAsState(
        targetValue = if (showLyrics) 0f else 14f,
        animationSpec = tween(
            durationMillis = if (showLyrics) 240 else 120,
            delayMillis = if (showLyrics) 80 else 0,
            easing = CubicBezierEasing(0.18f, 0.94f, 0.28f, 1.0f)
        ),
        label = "lyricsRevealShift"
    )

    var paletteSpinClicks by remember { mutableIntStateOf(0) }
    val paletteSpinDeg by animateFloatAsState(
        targetValue = paletteSpinClicks * 90f,
        animationSpec = SonoraMotion.softSpring(0.80f, 360f),
        label = "paletteSpin"
    )

    val playButtonCorner by animateFloatAsState(
        targetValue = if (isPlaying) 25f else 42f,
        animationSpec = SonoraMotion.softSpring(0.84f, 360f),
        label = "playCornerMorph"
    )

    val shuffleTint by animateColorAsState(
        targetValue = if (shuffleEnabled) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "shuffleTint"
    )

    val isRepeatActive = repeatMode != Player.REPEAT_MODE_OFF
    val repeatTint by animateColorAsState(
        targetValue = if (isRepeatActive) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "repeatTint"
    )

    val coverRequest = remember(track.artworkUri, track.contentUri) {
        ImageRequest.Builder(context)
            .data(track.artworkUri ?: track.contentUri)
            .size(720)
            // Плавная смена обложки при переключении трека вместо жёсткой замены.
            .crossfade(true)
            .build()
    }

    val sampleRateKhz = remember(track.sampleRateHz) {
        when {
            track.sampleRateHz >= 1_000_000 ->
                String.format(Locale.US, "%.1f MHz", track.sampleRateHz / 1_000_000.0)
            track.sampleRateHz % 1000 == 0 ->
                "${track.sampleRateHz / 1000} kHz"
            else ->
                String.format(Locale.US, "%.1f kHz", track.sampleRateHz / 1000.0)
        }
    }

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val isCompactPortrait = !isLandscape && (configuration.screenHeightDp < 740 || configuration.screenWidthDp < 370)
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val dismissThresholdPx = with(density) { 120.dp.toPx() }
    val dismissFlingVelocityPx = with(density) { 800.dp.toPx() }

    val safeQueue = remember(queue, track) { if (queue.isNotEmpty()) queue else listOf(track) }
    val currentQueueIdx = remember(safeQueue, track.id) {
        safeQueue.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
    }
    val pagerState = rememberPagerState(
        initialPage = currentQueueIdx,
        pageCount = { safeQueue.size }
    )
    var isProgrammaticScroll by remember { mutableStateOf(false) }
    var userSwipedPager by remember { mutableStateOf(false) }

    LaunchedEffect(pagerState) {
        pagerState.interactionSource.interactions.collect { interaction ->
            if (interaction is DragInteraction.Start) {
                userSwipedPager = true
            }
        }
    }

    LaunchedEffect(track.id, safeQueue.size, showLyrics) {
        if (!showLyrics && currentQueueIdx != pagerState.currentPage) {
            userSwipedPager = false
            isProgrammaticScroll = true
            try {
                if (abs(currentQueueIdx - pagerState.currentPage) > 2) {
                    val preIdx = (currentQueueIdx - transitionDir).coerceIn(0, safeQueue.lastIndex)
                    if (preIdx != currentQueueIdx) {
                        pagerState.scrollToPage(preIdx)
                    }
                }
                pagerState.animateScrollToPage(
                    page = currentQueueIdx,
                    animationSpec = tween(durationMillis = 240, easing = CubicBezierEasing(0.20f, 0.92f, 0.28f, 1.0f))
                )
            } finally {
                isProgrammaticScroll = false
            }
        }
    }

    LaunchedEffect(pagerState.settledPage, showLyrics) {
        val settled = pagerState.settledPage
        if (!showLyrics && userSwipedPager && !isProgrammaticScroll && settled != currentQueueIdx && settled in safeQueue.indices) {
            userSwipedPager = false
            transitionDir = if (settled > currentQueueIdx) 1 else -1
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onSelectQueueIndex(settled)
        } else {
            userSwipedPager = false
        }
    }

    // Внешний неподвижный Box принимает жесты, чтобы смещение карты не сбивало координаты
    val rootSizeRef = remember { arrayOfNulls<IntSize>(1) }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { rootSizeRef[0] = it }
            .pointerInput(Unit) {
                val velocityTracker = VelocityTracker()
                var totalDragY = 0f
                detectVerticalDragGestures(
                    onDragStart = {
                        velocityTracker.resetTracking()
                        totalDragY = 0f
                    },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        velocityTracker.addPosition(change.uptimeMillis, change.position)
                        totalDragY = (totalDragY + dragAmount).coerceAtLeast(0f)
                        onSwipeDragDelta(dragAmount)
                    },
                    onDragEnd = {
                        val velocityY = velocityTracker.calculateVelocity().y
                        if (totalDragY >= dismissThresholdPx || velocityY >= dismissFlingVelocityPx) {
                            onCloseBySwipe()
                        } else {
                            onSwipeDragCancel()
                        }
                    },
                    onDragCancel = {
                        onSwipeDragCancel()
                    }
                )
            }
    ) {
        val glowColor by animateColorAsState(
            targetValue = MaterialTheme.colorScheme.primary.copy(alpha = if (isPlaying) 0.22f else 0.08f),
            animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
            label = "ambientGlow"
        )
        val secondaryGlowColor by animateColorAsState(
            targetValue = MaterialTheme.colorScheme.tertiary.copy(alpha = if (isPlaying) 0.14f else 0.045f),
            animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
            label = "secondaryAmbientGlow"
        )
        val ambientPulseState = rememberInfiniteTransition(label = "ambientBreath").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 6400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ambientBreathFactor"
        )
        val pillStartBg = MaterialTheme.colorScheme.surfaceContainerHigh
        val fullBg = MaterialTheme.colorScheme.background
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = fullBg
        ) {
            val isFullBleed = playerStyle == NowPlayingStyle.FULL_BLEED && !isLandscape
            val bgColor = fullBg
            val isDarkBg = bgColor.luminance() < 0.45f

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val p = openProgressProvider()
                        if (p < 0.58f) {
                            val overlayAlpha = (1f - (p / 0.58f)).coerceIn(0f, 1f)
                            drawRect(color = pillStartBg.copy(alpha = overlayAlpha))
                        }
                    }
            ) {
                // GPU-слой фонового свечения (масштаб >= 1.24f, чтобы края никогда не обрезались внутри экрана)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val t = ambientPulseState.value
                            val s = 1.24f + t * 0.15f
                            scaleX = s
                            scaleY = s
                            translationX = (t - 0.5f) * 30f
                            translationY = kotlin.math.sin(t * kotlin.math.PI.toFloat()) * 16f
                            alpha = openProgressProvider().coerceIn(0f, 1f)
                        }
                        .drawWithCache {
                            val brush1 = Brush.radialGradient(
                                colors = listOf(glowColor, Color.Transparent),
                                center = Offset(size.width * 0.55f, size.height * 0.22f),
                                radius = size.maxDimension * 0.48f
                            )
                            val brush2 = Brush.radialGradient(
                                colors = listOf(secondaryGlowColor, Color.Transparent),
                                center = Offset(size.width * 0.25f, size.height * 0.62f),
                                radius = size.maxDimension * 0.40f
                            )
                            onDrawBehind {
                                drawRect(brush1)
                                drawRect(brush2)
                            }
                        }
                )
                if (isFullBleed) {
                    AnimatedContent(
                        targetState = coverRequest,
                        transitionSpec = { fadeIn(SonoraMotion.emphasizedTween(420)).togetherWith(fadeOut(SonoraMotion.emphasizedTween(280))) },
                        label = "fullBleedBgCrossfade"
                    ) { bgReq ->
                        AsyncImage(
                            model = bgReq,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .let { if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) it.blur(64.dp) else it }
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(bgColor.copy(alpha = if (isDarkBg) 0.72f else 0.78f))
                    )
                }

                if (isFullBleed && !showLyrics) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.66f)
                    ) {
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    compositingStrategy = CompositingStrategy.Offscreen
                                }
                                .drawWithContent {
                                    drawContent()
                                    drawRect(
                                        brush = Brush.verticalGradient(
                                            0.0f to Color.Black,
                                            0.42f to Color.Black,
                                            0.76f to Color.Black.copy(alpha = 0.28f),
                                            1.0f to Color.Transparent
                                        ),
                                        blendMode = BlendMode.DstIn
                                    )
                                },
                            pageSpacing = 0.dp,
                            beyondViewportPageCount = 1
                        ) { page ->
                            val pageTrack = safeQueue[page]
                            val pageRequest = remember(pageTrack.artworkUri, pageTrack.contentUri) {
                                ImageRequest.Builder(context)
                                    .data(pageTrack.artworkUri ?: pageTrack.contentUri)
                                    .size(720)
                                    .build()
                            }
                            val pageOffset = kotlin.math.abs(
                                (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                            ).coerceIn(0f, 1f)
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                                    .graphicsLayer { alpha = 1f - pageOffset * 0.25f }
                                    .pointerInput(Unit) {
                                        detectTapGestures(
                                            onDoubleTap = { offset ->
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                if (offset.x < size.width / 2f) {
                                                    onSeekBy(-10_000L)
                                                } else {
                                                    onSeekBy(10_000L)
                                                }
                                            }
                                        )
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    modifier = Modifier.size(96.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                )
                                AsyncImage(
                                    model = pageRequest,
                                    contentDescription = pageTrack.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }

                        // Лёгкий верхний градиент, чтобы верхние кнопки читались на светлых обложках
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(124.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            bgColor.copy(alpha = if (isDarkBg) 0.46f else 0.36f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                    }
                }

        val chromeFill = if (isFullBleed) {
            MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.82f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        }

        val closeButton: @Composable () -> Unit = {
            val closeInteraction = remember { MutableInteractionSource() }
            val closePressed by closeInteraction.collectIsPressedAsState()
            val closeScale by animateFloatAsState(
                targetValue = if (closePressed) 0.88f else 1f,
                animationSpec = SonoraMotion.tactileSpring(),
                label = "closeBounce"
            )
            FilledTonalIconButton(
                onClick = onClose,
                interactionSource = closeInteraction,
                modifier = Modifier
                    .size(if (isLandscape) 42.dp else 46.dp)
                    .graphicsLayer { scaleX = closeScale; scaleY = closeScale },
                shape = CircleShape,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = chromeFill,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Закрыть плеер",
                    modifier = Modifier.size(if (isLandscape) 20.dp else 22.dp)
                )
            }
        }

        val paletteButton: @Composable () -> Unit = {
            val palInteraction = remember { MutableInteractionSource() }
            val palPressed by palInteraction.collectIsPressedAsState()
            val palScale by animateFloatAsState(
                targetValue = if (palPressed) 0.88f else 1f,
                animationSpec = SonoraMotion.tactileSpring(),
                label = "paletteBounce"
            )
            FilledTonalIconButton(
                onClick = {
                    paletteSpinClicks++
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onCycleMonetMode()
                },
                interactionSource = palInteraction,
                modifier = Modifier
                    .size(if (isLandscape) 42.dp else 46.dp)
                    .graphicsLayer { scaleX = palScale; scaleY = palScale },
                shape = CircleShape,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = chromeFill,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Palette,
                    contentDescription = "Monet: ${monetMode.title}",
                    modifier = Modifier
                        .size(if (isLandscape) 20.dp else 22.dp)
                        .graphicsLayer { rotationZ = paletteSpinDeg }
                )
            }
        }

        val formatBadge: @Composable (Modifier) -> Unit = { badgeMod ->
            val badgeInteraction = remember { MutableInteractionSource() }
            val badgePressed by badgeInteraction.collectIsPressedAsState()
            val badgeScale by animateFloatAsState(
                targetValue = if (badgePressed) 0.94f else 1f,
                animationSpec = SonoraMotion.tactileSpring(),
                label = "badgeBounce"
            )
            Box(
                modifier = badgeMod,
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier
                        .graphicsLayer { scaleX = badgeScale; scaleY = badgeScale }
                        .animateContentSize(SonoraMotion.softSpring())
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = badgeInteraction,
                            indication = null
                        ) { showEqSheet = true },
                    shape = CircleShape,
                    color = chromeFill,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ) {
                    AnimatedContent(
                        targetState = "${track.formatLabel} • ${track.bitrateKbps} kbps • $sampleRateKhz",
                        transitionSpec = {
                            fadeIn(SonoraMotion.emphasizedTween(180)).togetherWith(fadeOut(SonoraMotion.emphasizedTween(110)))
                        },
                        label = "formatBadgeText"
                    ) { badgeLabel ->
                        Text(
                            text = badgeLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        val topBar: @Composable () -> Unit = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                closeButton()
                formatBadge(Modifier.weight(1f))
                paletteButton()
            }
        }

        val morphingCoverOrLyrics: @Composable (Modifier, Dp, Dp) -> Unit = { boxModifier, topCorner, bottomCorner ->
            val cardShape = RoundedCornerShape(
                topStart = topCorner,
                topEnd = topCorner,
                bottomStart = bottomCorner,
                bottomEnd = bottomCorner
            )
            val isSwipeDismiss = dismissStartOffsetYPx > 0.5f || dismissStartScale < 0.999f
            val restingCoverRectRef = remember { arrayOfNulls<Rect>(1) }
            val coverMorphShape = remember(topCorner, bottomCorner, originCoverCornerDp, dismissStartScale, isSwipeDismiss) {
                object : Shape {
                    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
                        val p = openProgressProvider()
                        val src = originCoverRect
                        val dst = restingCoverRectRef[0]
                        if ((!isSwipeDismiss && p >= 0.999f) || src == null || dst == null || dst.width <= 1f || showLyrics || isFullBleed) {
                            val topPx = with(density) { topCorner.toPx() }
                            val botPx = with(density) { bottomCorner.toPx() }
                            return Outline.Rounded(
                                RoundRect(
                                    0f, 0f, size.width, size.height,
                                    topLeftCornerRadius = CornerRadius(topPx, topPx),
                                    topRightCornerRadius = CornerRadius(topPx, topPx),
                                    bottomLeftCornerRadius = CornerRadius(botPx, botPx),
                                    bottomRightCornerRadius = CornerRadius(botPx, botPx)
                                )
                            )
                        }
                        val sx = (src.width / dst.width).coerceAtLeast(0.05f)
                        val sy = (src.height / dst.height).coerceAtLeast(0.05f)
                        val curScaleX = sx + (dismissStartScale - sx) * p
                        val curScaleY = sy + (dismissStartScale - sy) * p
                        val curScale = ((curScaleX + curScaleY) * 0.5f).coerceAtLeast(0.05f)
                        val visualTopDp = originCoverCornerDp + (topCorner.value - originCoverCornerDp) * p
                        val visualBotDp = originCoverCornerDp + (bottomCorner.value - originCoverCornerDp) * p
                        val curTopPx = with(density) { (visualTopDp / curScale).coerceAtLeast(0f).dp.toPx() }
                        val curBotPx = with(density) { (visualBotDp / curScale).coerceAtLeast(0f).dp.toPx() }
                        return Outline.Rounded(
                            RoundRect(
                                0f, 0f, size.width, size.height,
                                topLeftCornerRadius = CornerRadius(curTopPx, curTopPx),
                                topRightCornerRadius = CornerRadius(curTopPx, curTopPx),
                                bottomLeftCornerRadius = CornerRadius(curBotPx, curBotPx),
                                bottomRightCornerRadius = CornerRadius(curBotPx, curBotPx)
                            )
                        )
                    }
                }
            }
            Box(
                modifier = boxModifier.onGloballyPositioned { coords ->
                    if (coords.isAttached) {
                        if (restingCoverRectRef[0] == null || (openProgressProvider() >= 0.995f && !isSwipeActiveProvider())) {
                            restingCoverRectRef[0] = coords.boundsInRoot()
                        }
                    }
                }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val p = openProgressProvider()
                            val src = originCoverRect
                            val dst = restingCoverRectRef[0]
                            if ((p < 0.999f || isSwipeDismiss) && src != null && !showLyrics && !isFullBleed) {
                                if (dst == null || dst.width <= 1f || dst.height <= 1f) {
                                    alpha = if (p < 0.12f) 0f else 1f
                                } else {
                                    clip = true
                                    shape = coverMorphShape
                                    val sx = src.width / dst.width
                                    val sy = src.height / dst.height
                                    val srcCx = (src.left + src.right) * 0.5f
                                    val srcCy = (src.top + src.bottom) * 0.5f
                                    val dstCx = (dst.left + dst.right) * 0.5f
                                    val dstCy = (dst.top + dst.bottom) * 0.5f
                                    val endScale: Float
                                    val endCx: Float
                                    val endCy: Float
                                    if (dismissStartScale < 0.999f || dismissStartOffsetYPx > 0.5f) {
                                        val rootW = rootSizeRef[0]?.width?.toFloat() ?: dst.width
                                        val rootH = rootSizeRef[0]?.height?.toFloat() ?: dst.height
                                        val rCx = rootW * 0.5f
                                        val rCy = rootH * 0.5f
                                        endScale = dismissStartScale
                                        endCx = rCx + (dstCx - rCx) * dismissStartScale
                                        endCy = rCy + (dstCy - rCy) * dismissStartScale + dismissStartOffsetYPx
                                    } else {
                                        endScale = 1f
                                        endCx = dstCx
                                        endCy = dstCy
                                    }
                                    scaleX = sx + (endScale - sx) * p
                                    scaleY = sy + (endScale - sy) * p
                                    val curCx = srcCx + (endCx - srcCx) * p
                                    val curCy = srcCy + (endCy - srcCy) * p
                                    translationX = curCx - dstCx
                                    translationY = curCy - dstCy
                                }
                            }
                        }
                ) {
                if (!isFullBleed && lyricsExpandProgress < 0.99f) {
                    val coverAlpha = (1f - lyricsExpandProgress * 1.18f).coerceIn(0f, 1f)
                    val coverZoom = 1f - lyricsExpandProgress * 0.055f
                    HorizontalPager(
                        state = pagerState,
                        userScrollEnabled = !showLyrics,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(cardShape)
                            .graphicsLayer {
                                alpha = coverAlpha
                                scaleX = coverZoom
                                scaleY = coverZoom
                            },
                        pageSpacing = 16.dp,
                        beyondViewportPageCount = 1
                    ) { page ->
                        val pageTrack = safeQueue[page]
                        val pageRequest = remember(pageTrack.artworkUri, pageTrack.contentUri) {
                            ImageRequest.Builder(context)
                                .data(pageTrack.artworkUri ?: pageTrack.contentUri)
                                .size(720)
                                .build()
                        }
                        val signedOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                            .coerceIn(-1f, 1f)
                        val pageOffset = kotlin.math.abs(signedOffset)
                        val pageScale = 1f - pageOffset * 0.085f
                        val activeScale = if (page == currentQueueIdx) coverScale else 1f
                        val pMorph = openProgressProvider().coerceIn(0f, 1f)
                        val effectiveActiveScale = 1f + (activeScale - 1f) * pMorph

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = effectiveActiveScale * pageScale
                                    scaleY = effectiveActiveScale * pageScale
                                    rotationY = -signedOffset * 6.5f * pMorph
                                    cameraDistance = 18f * density.density
                                    alpha = 1f - pageOffset * 0.28f
                                }
                                .clip(cardShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                                .pointerInput(Unit) {
                                    detectTapGestures(
                                        onDoubleTap = { offset ->
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            if (offset.x < size.width / 2f) {
                                                seekBurstDir = -1
                                                seekBurstTick++
                                                onSeekBy(-10_000L)
                                            } else {
                                                seekBurstDir = 1
                                                seekBurstTick++
                                                onSeekBy(10_000L)
                                            }
                                        }
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                modifier = Modifier.size(if (isLandscape) 64.dp else 88.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                            AsyncImage(
                                model = pageRequest,
                                contentDescription = pageTrack.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            if (page == currentQueueIdx && seekBurstDir != 0 && seekBurstAnim.value > 0.01f) {
                                val bProg = seekBurstAnim.value
                                val alignEnd = seekBurstDir > 0
                                Box(
                                    modifier = Modifier
                                        .align(if (alignEnd) Alignment.CenterEnd else Alignment.CenterStart)
                                        .padding(horizontal = 24.dp)
                                        .graphicsLayer {
                                            val sc = 0.72f + 0.28f * bProg
                                            scaleX = sc
                                            scaleY = sc
                                            alpha = bProg.coerceIn(0f, 1f)
                                        }
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.52f))
                                        .padding(horizontal = 16.dp, vertical = 10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (alignEnd) Icons.Rounded.Forward10 else Icons.Rounded.Replay10,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Text(
                                            text = if (alignEnd) "+10с" else "-10с",
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (lyricsExpandProgress > 0.01f || lyricsRevealAlpha > 0.01f || showLyrics) {
                    val isAppleLyrics = lyricsStyle == LyricsStyle.APPLE_MUSIC
                    val baseCardColor = when {
                        isAppleLyrics && isFullBleed -> Color.Transparent
                        isAppleLyrics -> MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.56f)
                        isFullBleed -> MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.88f)
                        else -> MaterialTheme.colorScheme.surfaceContainerLow
                    }
                    val cardAlphaScale = if (isFullBleed) lyricsRevealAlpha else lyricsExpandProgress
                    val animatedCardColor = baseCardColor.copy(alpha = baseCardColor.alpha * cardAlphaScale)
                    val borderAlpha = if (isFullBleed) 0f else 0.14f * lyricsRevealAlpha
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (borderAlpha > 0.01f) {
                                    Modifier.border(
                                        width = 1.dp,
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = borderAlpha),
                                        shape = cardShape
                                    )
                                } else {
                                    Modifier
                                }
                            ),
                        shape = cardShape,
                        color = animatedCardColor,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    alpha = lyricsRevealAlpha
                                    translationY = with(density) { lyricsRevealShiftDp.dp.toPx() }
                                    val sc = 0.97f + 0.03f * lyricsRevealAlpha
                                    scaleX = sc
                                    scaleY = sc
                                }
                                .padding(horizontal = if (isAppleLyrics) 14.dp else 16.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = when {
                                        isLoadingLyrics || !hasTriedLyricsForTrack -> "Ищем..."
                                        lyricsState?.isSynced == true -> "Текст • ${lyricsState?.source} (синхр.)"
                                        lyricsState != null -> "Текст • ${lyricsState?.source}"
                                        lyricsNetworkError -> "Нет связи с серверами текста"
                                        else -> "Текст не найден"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (!isLoadingLyrics && lyricsState?.isSynced == true) {
                                        val offsetSecText = when {
                                            lyricOffsetMs == 0L -> "±0с"
                                            lyricOffsetMs > 0L -> String.format(Locale.US, "+%.1fс", lyricOffsetMs / 1000f)
                                            else -> String.format(Locale.US, "%.1fс", lyricOffsetMs / 1000f)
                                        }
                                        Surface(
                                            shape = CircleShape,
                                            color = if (showLyricsSyncBar || lyricOffsetMs != 0L) {
                                                MaterialTheme.colorScheme.primaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.surfaceContainerHigh
                                            },
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .clickable { showLyricsSyncBar = !showLyricsSyncBar }
                                        ) {
                                            Text(
                                                text = offsetSecText,
                                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                                fontWeight = FontWeight.Bold,
                                                color = if (showLyricsSyncBar || lyricOffsetMs != 0L) {
                                                    MaterialTheme.colorScheme.onPrimaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    if (!isLoadingLyrics && lyricsState != null && !lyricsState!!.isEmpty) {
                                        IconButton(
                                            onClick = {
                                                val fullText = buildString {
                                                    val lyr = lyricsState ?: return@buildString
                                                    if (lyr.isSynced) {
                                                        lyr.synced.forEach { appendLine(it.text) }
                                                    } else {
                                                        append(lyr.plain.orEmpty())
                                                    }
                                                }.trim()
                                                if (fullText.isNotEmpty()) {
                                                    clipboard.setText(AnnotatedString(fullText))
                                                    Toast.makeText(context, "Текст скопирован", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.ContentCopy,
                                                contentDescription = "Копировать текст",
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    if (!isLoadingLyrics && lyricAlternatives.size > 1) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .clickable {
                                                    val nextIdx = (activeAltIndex + 1) % lyricAlternatives.size
                                                    activeAltIndex = nextIdx
                                                    val chosen = lyricAlternatives[nextIdx]
                                                    lyricsState = chosen
                                                    scope.launch {
                                                        LyricsRepository.cacheSelection(context, track, chosen)
                                                    }
                                                }
                                        ) {
                                            Text(
                                                text = "${activeAltIndex + 1}/${lyricAlternatives.size}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = {
                                            val cleanArtist = track.artist
                                                .takeUnless { it.equals("Неизвестный исполнитель", ignoreCase = true) }
                                                .orEmpty()
                                            manualLyricsQuery = listOf(cleanArtist, track.title)
                                                .filter { it.isNotBlank() }
                                                .joinToString(" - ")
                                            showLyricsSearchDialog = true
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Search,
                                            contentDescription = "Найти текст вручную",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            scope.launch { loadLyrics(forceRefresh = true) }
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = "Обновить текст",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            AnimatedVisibility(visible = showLyricsSyncBar && lyricsState?.isSynced == true) {
                                fun shiftOffset(deltaMs: Long) {
                                    val next = (lyricOffsetMs + deltaMs).coerceIn(-5000L, 5000L)
                                    lyricOffsetMs = next
                                    prefs.edit().putLong("lyric_offset_${track.id}", next).apply()
                                }
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp),
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        TextButton(
                                            onClick = { shiftOffset(-500L) },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) { Text("-0.5с", style = MaterialTheme.typography.labelSmall) }
                                        TextButton(
                                            onClick = { shiftOffset(-200L) },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) { Text("-0.2с", style = MaterialTheme.typography.labelSmall) }
                                        Text(
                                            text = "Сброс",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .clickable {
                                                    lyricOffsetMs = 0L
                                                    prefs.edit().remove("lyric_offset_${track.id}").apply()
                                                }
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                        TextButton(
                                            onClick = { shiftOffset(200L) },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) { Text("+0.2с", style = MaterialTheme.typography.labelSmall) }
                                        TextButton(
                                            onClick = { shiftOffset(500L) },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) { Text("+0.5с", style = MaterialTheme.typography.labelSmall) }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            val currentLyrics = lyricsState
                            when {
                                isLoadingLyrics || !hasTriedLyricsForTrack -> {
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(34.dp),
                                            strokeWidth = 3.dp,
                                            strokeCap = StrokeCap.Round
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = "Ищем...",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                currentLyrics == null || currentLyrics.isEmpty -> {
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = if (lyricsNetworkError) {
                                                "Нет связи с серверами текста.\nПроверьте интернет или VPN."
                                            } else {
                                                "Текст не найден в LRCMux, LRCLIB и KuGou"
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            FilledTonalButton(
                                                onClick = {
                                                    scope.launch { loadLyrics(forceRefresh = true) }
                                                },
                                                shape = CircleShape
                                            ) {
                                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Повторить")
                                            }
                                            FilledTonalButton(
                                                onClick = {
                                                    val cleanArtist = track.artist
                                                        .takeUnless { it.equals("Неизвестный исполнитель", ignoreCase = true) }
                                                        .orEmpty()
                                                    manualLyricsQuery = listOf(cleanArtist, track.title)
                                                        .filter { it.isNotBlank() }
                                                        .joinToString(" - ")
                                                    showLyricsSearchDialog = true
                                                },
                                                shape = CircleShape
                                            ) {
                                                Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Вручную")
                                            }
                                        }
                                    }
                                }
                                currentLyrics.isSynced -> {
                                    val synced = currentLyrics.synced
                                    val isAppleLyrics = lyricsStyle == LyricsStyle.APPLE_MUSIC
                                    val cues = remember(synced) { buildLyricCues(synced) }
                                    val lyricsPosMs = (positionMsProvider() + lyricOffsetMs).coerceAtLeast(0L)
                                    val latestPositionState = rememberUpdatedState(lyricsPosMs)
                                    val lastStartedCueIdx = remember(cues, lyricsPosMs) {
                                        cues.indexOfLast { it.startMs <= lyricsPosMs }
                                    }
                                    val activeExplicitIdx = remember(cues, lyricsPosMs) {
                                        cues.indexOfLast { cue ->
                                            isExplicitlySinging(cue.primary, lyricsPosMs) ||
                                                cue.backgroundTracks.any { isExplicitlySinging(it, lyricsPosMs) }
                                        }
                                    }
                                    val scrollCueIdx = remember(cues, lyricsPosMs, activeExplicitIdx) {
                                        val leadIdx = cues.indexOfLast { it.startMs <= lyricsPosMs + 95L }
                                        if (activeExplicitIdx >= 0 &&
                                            leadIdx > activeExplicitIdx &&
                                            lyricsPosMs <= cues[activeExplicitIdx].endMs - 45L &&
                                            lyricsPosMs < cues[leadIdx].startMs
                                        ) {
                                            activeExplicitIdx
                                        } else {
                                            leadIdx
                                        }
                                    }
                                    val hasAnyExplicitActiveNow = activeExplicitIdx >= 0
                                    val focusCueIdx = scrollCueIdx

                                    val density = LocalDensity.current
                                    val lyricsListState = rememberLazyListState()
                                    val appleCurve = remember { CubicBezierEasing(0.20f, 0.90f, 0.30f, 1.0f) }
                                    var waveAnimT by remember(synced) { mutableFloatStateOf(1f) }
                                    var waveTotalDeltaPx by remember(synced) { mutableFloatStateOf(0f) }
                                    var waveAnchorIdx by remember(synced) { mutableIntStateOf(-1) }
                                    val lastWaveOffsetMap = remember(synced) { HashMap<Int, Float>() }
                                    val carryOffsetMap = remember(synced) { HashMap<Int, Float>() }

                                    LaunchedEffect(scrollCueIdx, isAppleLyrics) {
                                        if (scrollCueIdx >= 0) {
                                            if (isAppleLyrics) {
                                                val layoutInfo = lyricsListState.layoutInfo
                                                val targetInfo = layoutInfo.visibleItemsInfo.firstOrNull { it.index == scrollCueIdx }
                                                val desiredTopPx = (layoutInfo.viewportSize.height * 0.22f).toInt()
                                                if (targetInfo != null) {
                                                    val delta = (targetInfo.offset - desiredTopPx).toFloat()
                                                    if (abs(delta) > 3f) {
                                                        carryOffsetMap.clear()
                                                        carryOffsetMap.putAll(lastWaveOffsetMap)
                                                        waveTotalDeltaPx = delta
                                                        waveAnchorIdx = scrollCueIdx
                                                        waveAnimT = 0f

                                                        var scrolledSoFar = 0f
                                                        try {
                                                            lyricsListState.scroll {
                                                                var startFrameNs = 0L
                                                                val durNs = 390_000_000.0
                                                                while (true) {
                                                                    val rawT = withFrameNanos { nowNs ->
                                                                        if (startFrameNs == 0L) startFrameNs = nowNs
                                                                        ((nowNs - startFrameNs).toDouble() / durNs)
                                                                            .toFloat()
                                                                            .coerceIn(0f, 1f)
                                                                    }
                                                                    val eased = appleCurve.transform(rawT)
                                                                    val targetScrolled = delta * eased
                                                                    val step = targetScrolled - scrolledSoFar
                                                                    if (abs(step) > 0.05f) {
                                                                        scrolledSoFar += scrollBy(step)
                                                                    }
                                                                    waveAnimT = rawT
                                                                    if (rawT >= 1f) break
                                                                }
                                                            }
                                                        } finally {
                                                            if (waveAnimT >= 0.99f) {
                                                                waveAnimT = 1f
                                                                waveTotalDeltaPx = 0f
                                                                carryOffsetMap.clear()
                                                            }
                                                        }
                                                    } else {
                                                        waveAnimT = 1f
                                                        waveTotalDeltaPx = 0f
                                                        carryOffsetMap.clear()
                                                    }
                                                } else {
                                                    waveAnimT = 1f
                                                    waveTotalDeltaPx = 0f
                                                    carryOffsetMap.clear()
                                                    lyricsListState.animateScrollToItem(
                                                        index = (scrollCueIdx - 1).coerceAtLeast(0)
                                                    )
                                                }
                                            } else {
                                                waveAnimT = 1f
                                                waveTotalDeltaPx = 0f
                                                carryOffsetMap.clear()
                                                lyricsListState.animateScrollToItem(
                                                    index = (scrollCueIdx - 2).coerceAtLeast(0)
                                                )
                                            }
                                        }
                                    }

                                    val listModifier = if (isAppleLyrics) {
                                        Modifier
                                            .fillMaxSize()
                                            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                                            .drawWithContent {
                                                drawContent()
                                                drawRect(
                                                    brush = Brush.verticalGradient(
                                                        0.0f to Color.Transparent,
                                                        0.10f to Color.Black,
                                                        0.86f to Color.Black,
                                                        1.0f to Color.Transparent
                                                    ),
                                                    blendMode = BlendMode.DstIn
                                                )
                                            }
                                    } else {
                                        Modifier.fillMaxSize()
                                    }

                                    LazyColumn(
                                        state = lyricsListState,
                                        modifier = listModifier,
                                        contentPadding = PaddingValues(
                                            top = 24.dp,
                                            bottom = if (isAppleLyrics) 72.dp else 24.dp
                                        ),
                                        verticalArrangement = Arrangement.spacedBy(if (isAppleLyrics) 18.dp else 12.dp)
                                    ) {
                                        itemsIndexed(cues, key = { idx, item -> "${idx}_${item.primary.sourceIndex}_${item.startMs}" }) { index, cue ->
                                            val isPrimarySinging = isTimedItemActive(
                                                item = cue.primary,
                                                cueIndex = index,
                                                focusCueIdx = focusCueIdx,
                                                lastStartedCueIdx = lastStartedCueIdx,
                                                hasAnyExplicitActiveNow = hasAnyExplicitActiveNow,
                                                nowMs = lyricsPosMs,
                                                cueEndMs = cue.endMs
                                            )
                                            val bgSingingStates = cue.backgroundTracks.map { bgItem ->
                                                isTimedItemActive(
                                                    item = bgItem,
                                                    cueIndex = index,
                                                    focusCueIdx = focusCueIdx,
                                                    lastStartedCueIdx = lastStartedCueIdx,
                                                    hasAnyExplicitActiveNow = hasAnyExplicitActiveNow,
                                                    nowMs = lyricsPosMs,
                                                    cueEndMs = cue.endMs
                                                )
                                            }
                                            val isActive = isPrimarySinging || bgSingingStates.any { it }

                                            val dist = if (focusCueIdx >= 0) abs(index - focusCueIdx) else 0
                                            val staggerDelay = if (isAppleLyrics && !isActive && focusCueIdx >= 0 && index > focusCueIdx) {
                                                dist.coerceIn(0, 4) * 32
                                            } else {
                                                0
                                            }
                                            val targetAlpha = when {
                                                isActive -> 1f
                                                isAppleLyrics && dist == 1 -> 0.44f
                                                isAppleLyrics && dist == 2 -> 0.28f
                                                isAppleLyrics -> 0.16f
                                                else -> 0.42f
                                            }
                                            val lineAlpha by animateFloatAsState(
                                                targetValue = targetAlpha,
                                                animationSpec = tween(
                                                    durationMillis = if (isActive) 180 else if (isAppleLyrics) 280 else 200,
                                                    delayMillis = if (isActive) 0 else staggerDelay,
                                                    easing = FastOutSlowInEasing
                                                ),
                                                label = "lyricAlpha"
                                            )
                                            val targetScale = when {
                                                isActive && isAppleLyrics && isPlaying -> 1.03f
                                                isActive && isAppleLyrics -> 1.015f
                                                isActive -> 1.03f
                                                isAppleLyrics -> 0.96f
                                                else -> 1f
                                            }
                                            val lineScale by animateFloatAsState(
                                                targetValue = targetScale,
                                                animationSpec = tween(
                                                    durationMillis = 360,
                                                    easing = appleCurve
                                                ),
                                                label = "lyricScale"
                                            )
                                            val targetBlurDp = when {
                                                !isAppleLyrics || isActive -> 0f
                                                dist == 1 -> 1.4f
                                                dist == 2 -> 2.1f
                                                else -> 2.8f
                                            }
                                            val lineBlurDp by animateFloatAsState(
                                                targetValue = targetBlurDp,
                                                animationSpec = tween(
                                                    durationMillis = if (isActive) 160 else 280,
                                                    delayMillis = if (isActive) 0 else staggerDelay,
                                                    easing = FastOutSlowInEasing
                                                ),
                                                label = "lyricBlur"
                                            )

                                            val litColor = if (isAppleLyrics) {
                                                if (isDarkBg) Color.White else MaterialTheme.colorScheme.onSurface
                                            } else {
                                                MaterialTheme.colorScheme.primary
                                            }
                                            val unlitColor = if (isAppleLyrics) {
                                                litColor.copy(alpha = 0.34f)
                                            } else {
                                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                                            }

                                            val primaryFontSizeSp = when {
                                                cue.isPureBackgroundCue && isAppleLyrics && isLandscape -> 15.5.sp
                                                cue.isPureBackgroundCue && isAppleLyrics -> 17.5.sp
                                                cue.isPureBackgroundCue -> 14.sp
                                                isAppleLyrics && isLandscape -> 19.sp
                                                isAppleLyrics -> 22.sp
                                                else -> 16.sp
                                            }
                                            val primaryLineHeightSp = when {
                                                cue.isPureBackgroundCue && isAppleLyrics && isLandscape -> 20.5.sp
                                                cue.isPureBackgroundCue && isAppleLyrics -> 23.sp
                                                cue.isPureBackgroundCue -> 18.5.sp
                                                isAppleLyrics && isLandscape -> 25.sp
                                                isAppleLyrics -> 29.sp
                                                else -> 22.sp
                                            }
                                            val primaryWeight = if (cue.isPureBackgroundCue) FontWeight.SemiBold else FontWeight.Bold

                                            val bgFontSizeSp = when {
                                                isAppleLyrics && isLandscape -> 15.sp
                                                isAppleLyrics -> 17.sp
                                                else -> 13.5.sp
                                            }
                                            val bgLineHeightSp = when {
                                                isAppleLyrics && isLandscape -> 20.sp
                                                isAppleLyrics -> 22.sp
                                                else -> 18.sp
                                            }

                                            val cueInteractionSource = remember { MutableInteractionSource() }
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable(
                                                        interactionSource = cueInteractionSource,
                                                        indication = null
                                                    ) {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        onSeekToMs((cue.primary.startMs - lyricOffsetMs).coerceAtLeast(0L))
                                                    }
                                                    .padding(vertical = 4.dp, horizontal = 4.dp)
                                                    .graphicsLayer {
                                                        val t = waveAnimT
                                                        val easedDecay = if (t < 1f) (1f - appleCurve.transform(t)) else 0f
                                                        val carryPx = carryOffsetMap[index] ?: 0f
                                                        val newLagPx = if (isAppleLyrics && t < 1f && waveAnchorIdx >= 0 && abs(waveTotalDeltaPx) > 1f) {
                                                            val rawD = index - waveAnchorIdx
                                                            if (rawD > 0) {
                                                                val d = rawD.coerceAtMost(5)
                                                                val lagFrac = d * 0.085f
                                                                val td = ((t - lagFrac) / (1f - lagFrac)).coerceIn(0f, 1f)
                                                                waveTotalDeltaPx * (appleCurve.transform(t) - appleCurve.transform(td))
                                                            } else {
                                                                0f
                                                            }
                                                        } else {
                                                            0f
                                                        }
                                                        val waveY = carryPx * easedDecay + newLagPx
                                                        lastWaveOffsetMap[index] = waveY

                                                        alpha = lineAlpha
                                                        translationY = waveY
                                                        transformOrigin = TransformOrigin(0f, 0.5f)
                                                        scaleX = lineScale
                                                        scaleY = lineScale
                                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                                            val rawBlurPx = with(density) { lineBlurDp.dp.toPx() }
                                                            val qBlurPx = (kotlin.math.round(rawBlurPx * 2f) / 2f)
                                                            renderEffect = if (qBlurPx >= 0.8f) {
                                                                android.graphics.RenderEffect.createBlurEffect(
                                                                    qBlurPx,
                                                                    qBlurPx,
                                                                    android.graphics.Shader.TileMode.DECAL
                                                                ).asComposeRenderEffect()
                                                            } else {
                                                                null
                                                            }
                                                        }
                                                    }
                                            ) {
                                                Column(
                                                    modifier = Modifier.fillMaxWidth(0.95f),
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    val primaryBarColor = litColor.copy(alpha = if (isPrimarySinging) 0.72f else 0.25f)
                                                    val primaryModifier = if (cue.isPureBackgroundCue) {
                                                        Modifier
                                                            .fillMaxWidth()
                                                            .drawBehind {
                                                                drawRoundRect(
                                                                    color = primaryBarColor,
                                                                    topLeft = Offset(0f, 2.dp.toPx()),
                                                                    size = Size(2.5.dp.toPx(), (size.height - 4.dp.toPx()).coerceAtLeast(4f)),
                                                                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                                                                )
                                                            }
                                                            .padding(start = 10.dp)
                                                    } else {
                                                        Modifier.fillMaxWidth()
                                                    }
                                                    val primaryLit = if (cue.isPureBackgroundCue) {
                                                        litColor.copy(alpha = 0.90f)
                                                    } else if (isActive && !isPrimarySinging && bgSingingStates.any { it }) {
                                                        litColor.copy(alpha = 0.72f)
                                                    } else {
                                                        litColor
                                                    }
                                                    val primaryUnlit = if (cue.isPureBackgroundCue) {
                                                        litColor.copy(alpha = 0.30f)
                                                    } else {
                                                        unlitColor
                                                    }

                                                    Box(modifier = primaryModifier) {
                                                        if (isActive && cue.primary.line.words.isNotEmpty()) {
                                                            ActiveKaraokeLyricText(
                                                                line = cue.primary.line,
                                                                isPlaying = isPlaying,
                                                                positionProvider = { latestPositionState.value },
                                                                litColor = primaryLit,
                                                                unlitColor = primaryUnlit,
                                                                fontSize = primaryFontSizeSp,
                                                                lineHeight = primaryLineHeightSp,
                                                                fontWeight = primaryWeight,
                                                                enableGlow = isAppleLyrics
                                                            )
                                                        } else {
                                                            Text(
                                                                text = cue.primary.line.text,
                                                                fontSize = primaryFontSizeSp,
                                                                lineHeight = primaryLineHeightSp,
                                                                fontWeight = primaryWeight,
                                                                color = if (isActive) primaryLit else MaterialTheme.colorScheme.onSurface
                                                            )
                                                        }
                                                    }

                                                    cue.backgroundTracks.forEachIndexed { bgIdx, bgItem ->
                                                        val isBgActive = bgSingingStates.getOrElse(bgIdx) { false }
                                                        val bgBarColor = litColor.copy(alpha = if (isBgActive) 0.85f else 0.28f)
                                                        val bgLit = litColor.copy(alpha = if (isBgActive) 0.92f else 0.56f)
                                                        val bgUnlit = litColor.copy(alpha = 0.30f)
                                                        val bgWeight = if (isBgActive) FontWeight.Bold else FontWeight.Medium

                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .clip(RoundedCornerShape(8.dp))
                                                                .clickable {
                                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                    onSeekToMs((bgItem.startMs - lyricOffsetMs).coerceAtLeast(0L))
                                                                }
                                                                .padding(top = 2.dp, bottom = 2.dp)
                                                                .drawBehind {
                                                                    drawRoundRect(
                                                                        color = bgBarColor,
                                                                        topLeft = Offset(0f, 2.dp.toPx()),
                                                                        size = Size(2.5.dp.toPx(), (size.height - 4.dp.toPx()).coerceAtLeast(4f)),
                                                                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                                                                    )
                                                                }
                                                                .padding(start = 10.dp)
                                                        ) {
                                                            if (isActive && bgItem.line.words.isNotEmpty()) {
                                                                ActiveKaraokeLyricText(
                                                                    line = bgItem.line,
                                                                    isPlaying = isPlaying,
                                                                    positionProvider = { latestPositionState.value },
                                                                    litColor = bgLit,
                                                                    unlitColor = bgUnlit,
                                                                    fontSize = bgFontSizeSp,
                                                                    lineHeight = bgLineHeightSp,
                                                                    fontWeight = bgWeight,
                                                                    enableGlow = isAppleLyrics
                                                                )
                                                            } else {
                                                                Text(
                                                                    text = bgItem.line.text,
                                                                    fontSize = bgFontSizeSp,
                                                                    lineHeight = bgLineHeightSp,
                                                                    fontWeight = bgWeight,
                                                                    color = if (isActive) bgLit else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.82f)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                else -> {
                                    Text(
                                        text = currentLyrics.plain.orEmpty(),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .verticalScroll(rememberScrollState())
                                            .padding(vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            }
        }

        val coverOrLyrics: @Composable (Modifier) -> Unit = { boxModifier ->
            val corner = if (isLandscape) 26.dp else 32.dp
            morphingCoverOrLyrics(boxModifier, corner, corner)
        }

        val trackInfoRow: @Composable () -> Unit = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AnimatedContent(
                    targetState = track,
                    contentKey = { it.id },
                    modifier = Modifier.weight(1f),
                    transitionSpec = {
                        val dir = transitionDir
                        val ease = CubicBezierEasing(0.20f, 0.90f, 0.30f, 1.0f)
                        (slideInHorizontally(
                            animationSpec = tween(durationMillis = 220, easing = ease),
                            initialOffsetX = { (it * 0.24f * dir).toInt() }
                        ) + fadeIn(SonoraMotion.emphasizedTween(180)) + scaleIn(initialScale = 0.97f, animationSpec = SonoraMotion.emphasizedTween(200)))
                            .togetherWith(
                                slideOutHorizontally(
                                    animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
                                    targetOffsetX = { (-it * 0.22f * dir).toInt() }
                                ) + fadeOut(SonoraMotion.emphasizedTween(100)) + scaleOut(targetScale = 0.97f, animationSpec = SonoraMotion.emphasizedTween(120))
                            )
                    },
                    label = "trackTextSlide"
                ) { shownTrack ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = shownTrack.title,
                            style = if (isLandscape) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "${shownTrack.artist} • ${shownTrack.folderName}",
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(if (isLandscape) 8.dp else 6.dp)) {
                    if (isLandscape) {
                        paletteButton()
                    }
                    val smallBtnSize = if (isLandscape || isCompactPortrait) 40.dp else 42.dp
                    val smallInactiveFill = MaterialTheme.colorScheme.surfaceContainerHigh

                    val lyricsInteraction = remember { MutableInteractionSource() }
                    val lyricsPressed by lyricsInteraction.collectIsPressedAsState()
                    val lyricsBtnScale by animateFloatAsState(
                        targetValue = if (lyricsPressed) 0.88f else 1f,
                        animationSpec = SonoraMotion.tactileSpring(),
                        label = "lyricsBtnBounce"
                    )
                    val lyricsContainerColor by animateColorAsState(
                        targetValue = if (showLyrics) MaterialTheme.colorScheme.primaryContainer else smallInactiveFill,
                        animationSpec = SonoraMotion.emphasizedTween(240),
                        label = "lyricsBtnContainer"
                    )
                    val lyricsContentColor by animateColorAsState(
                        targetValue = if (showLyrics) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                        animationSpec = SonoraMotion.emphasizedTween(240),
                        label = "lyricsBtnContent"
                    )
                    FilledTonalIconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showLyrics = !showLyrics
                        },
                        interactionSource = lyricsInteraction,
                        modifier = Modifier
                            .size(smallBtnSize)
                            .graphicsLayer { scaleX = lyricsBtnScale; scaleY = lyricsBtnScale },
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = lyricsContainerColor,
                            contentColor = lyricsContentColor
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lyrics,
                            contentDescription = "Текст песни",
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    val eqActive = AudioEffectsController.eqEnabled || com.example.musicplayer.audio.ParametricEqController.enabled
                    val eqInteraction = remember { MutableInteractionSource() }
                    val eqPressed by eqInteraction.collectIsPressedAsState()
                    val eqScale by animateFloatAsState(
                        targetValue = if (eqPressed) 0.88f else 1f,
                        animationSpec = SonoraMotion.tactileSpring(),
                        label = "eqBtnBounce"
                    )
                    val eqContainerColor by animateColorAsState(
                        targetValue = if (eqActive) MaterialTheme.colorScheme.primaryContainer else smallInactiveFill,
                        animationSpec = SonoraMotion.emphasizedTween(240),
                        label = "eqBtnContainer"
                    )
                    val eqContentColor by animateColorAsState(
                        targetValue = if (eqActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                        animationSpec = SonoraMotion.emphasizedTween(240),
                        label = "eqBtnContent"
                    )
                    FilledTonalIconButton(
                        onClick = { showEqSheet = true },
                        interactionSource = eqInteraction,
                        modifier = Modifier
                            .size(smallBtnSize)
                            .graphicsLayer { scaleX = eqScale; scaleY = eqScale },
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = eqContainerColor,
                            contentColor = eqContentColor
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Эквалайзер",
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    val heartInteraction = remember { MutableInteractionSource() }
                    val heartPressed by heartInteraction.collectIsPressedAsState()
                    val heartScale by animateFloatAsState(
                        targetValue = when {
                            heartPressed -> 0.84f
                            isFavorite -> 1.14f
                            else -> 1f
                        },
                        animationSpec = spring(
                            dampingRatio = 0.74f,
                            stiffness = 460f
                        ),
                        label = "heartBounce"
                    )
                    val heartContentColor by animateColorAsState(
                        targetValue = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        animationSpec = SonoraMotion.emphasizedTween(220),
                        label = "heartColor"
                    )
                    FilledTonalIconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleFavorite()
                        },
                        interactionSource = heartInteraction,
                        modifier = Modifier.size(smallBtnSize),
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = smallInactiveFill,
                            contentColor = heartContentColor
                        )
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Избранное",
                            modifier = Modifier
                                .size(20.dp)
                                .graphicsLayer {
                                    scaleX = heartScale
                                    scaleY = heartScale
                                }
                        )
                    }
                }
            }
        }

        val loopStartFrac = loopStartMs?.let { (it.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f) }
        val loopEndFrac = loopEndMs?.let { (it.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f) }
        val toolsModified = kotlin.math.abs(playbackSpeed - 1f) > 0.02f ||
            kotlin.math.abs(playbackPitch - 1f) > 0.02f ||
            loopStartMs != null

        val seekSection: @Composable () -> Unit = {
            Column(modifier = Modifier.fillMaxWidth()) {
                AnimatedVisibility(visible = toolsModified) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (kotlin.math.abs(playbackSpeed - 1f) > 0.02f) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { showToolsSheet = true }
                            ) {
                                Text(
                                    text = String.format(Locale.US, "%.2fx", playbackSpeed),
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                        }
                        if (kotlin.math.abs(playbackPitch - 1f) > 0.02f) {
                            val semitones = (12.0 * ln(playbackPitch.toDouble()) / ln(2.0)).roundToInt()
                            val pLabel = if (semitones > 0) "Тон +$semitones" else "Тон $semitones"
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { showToolsSheet = true }
                            ) {
                                Text(
                                    text = pLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                        }
                        if (loopStartMs != null) {
                            val abText = if (loopEndMs != null) {
                                "A–B ${formatDuration(loopStartMs)}–${formatDuration(loopEndMs)}"
                            } else {
                                "A ${formatDuration(loopStartMs)}…"
                            }
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { showToolsSheet = true }
                            ) {
                                Text(
                                    text = abText,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }

                SquigglyProgressBar(
                    progressProvider = seekProgressProvider,
                    isPlaying = isPlaying && isWavySeekbar,
                    isDragging = isDraggingSlider,
                    activeColor = MaterialTheme.colorScheme.primary,
                    inactiveColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    loopStartFraction = loopStartFrac,
                    loopEndFraction = loopEndFrac,
                    onSeekStart = { fraction ->
                        isDraggingSlider = true
                        dragFraction = fraction
                    },
                    onSeekChange = { fraction ->
                        dragFraction = fraction
                    },
                    onSeekEnd = {
                        onSeekToFraction(dragFraction)
                        isDraggingSlider = false
                    }
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val shownMs by remember(safeDuration) {
                        derivedStateOf {
                            if (isDraggingSlider) {
                                (safeDuration * dragFraction).toLong()
                            } else {
                                (positionMsProvider() / 1000L) * 1000L
                            }
                        }
                    }
                    Text(
                        text = formatDuration(shownMs),
                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val remainingLabel = if (showRemainingTime) {
                        "-${formatDuration((durationMs - shownMs).coerceAtLeast(0L))}"
                    } else {
                        formatDuration(durationMs)
                    }
                    Text(
                        text = remainingLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { showRemainingTime = !showRemainingTime }
                            .padding(horizontal = 4.dp)
                    )
                }
            }
        }

        val playbackControlsRow: @Composable () -> Unit = {
            val prevNextSize = if (isLandscape || isCompactPortrait) 50.dp else 58.dp
            val playSize = if (isLandscape || isCompactPortrait) 68.dp else 80.dp
            val playCorner = if (isLandscape || isCompactPortrait) (playButtonCorner * 0.84f) else playButtonCorner
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val shuffleInteraction = remember { MutableInteractionSource() }
                val shufflePressed by shuffleInteraction.collectIsPressedAsState()
                val shuffleScale by animateFloatAsState(
                    targetValue = if (shufflePressed) 0.88f else 1f,
                    animationSpec = SonoraMotion.tactileSpring(),
                    label = "shuffleBounce"
                )
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleShuffle()
                    },
                    interactionSource = shuffleInteraction,
                    modifier = Modifier
                        .size(44.dp)
                        .graphicsLayer { scaleX = shuffleScale; scaleY = shuffleScale }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = "Перемешать",
                        tint = shuffleTint,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(if (isLandscape || isCompactPortrait) 12.dp else 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val prevInteraction = remember { MutableInteractionSource() }
                    val prevPressed by prevInteraction.collectIsPressedAsState()
                    val prevScale by animateFloatAsState(
                        targetValue = if (prevPressed) 0.90f else 1f,
                        animationSpec = SonoraMotion.tactileSpring(),
                        label = "prevBounce"
                    )
                    val prevNudgePx by animateFloatAsState(
                        targetValue = if (prevPressed) with(density) { -4.dp.toPx() } else 0f,
                        animationSpec = SonoraMotion.tactileSpring(),
                        label = "prevNudge"
                    )
                    val prevShape = RoundedCornerShape(if (isLandscape || isCompactPortrait) 18.dp else 22.dp)
                    val sideControlFill = MaterialTheme.colorScheme.surfaceContainerHigh
                    FilledTonalIconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            transitionDir = -1
                            onPrevious()
                        },
                        interactionSource = prevInteraction,
                        modifier = Modifier
                            .size(prevNextSize)
                            .graphicsLayer {
                                scaleX = prevScale
                                scaleY = prevScale
                                translationX = prevNudgePx
                            },
                        shape = prevShape,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = sideControlFill,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = "Предыдущий",
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    val playInteraction = remember { MutableInteractionSource() }
                    val playPressed by playInteraction.collectIsPressedAsState()
                    val playScale by animateFloatAsState(
                        targetValue = if (playPressed) 0.92f else 1f,
                        animationSpec = SonoraMotion.tactileSpring(),
                        label = "playBounce"
                    )
                    val playShape = RoundedCornerShape(playCorner.dp)
                    FilledIconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onTogglePlayPause()
                        },
                        interactionSource = playInteraction,
                        modifier = Modifier
                            .size(playSize)
                            .graphicsLayer { scaleX = playScale; scaleY = playScale },
                        shape = playShape,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        AnimatedContent(
                            targetState = isPlaying,
                            transitionSpec = {
                                (scaleIn(initialScale = 0.78f, animationSpec = SonoraMotion.tactileSpring()) + fadeIn(SonoraMotion.emphasizedTween(140)))
                                    .togetherWith(scaleOut(targetScale = 0.78f, animationSpec = SonoraMotion.emphasizedTween(90)) + fadeOut(SonoraMotion.emphasizedTween(80)))
                            },
                            label = "playPauseIconMorph"
                        ) { playing ->
                            Icon(
                                imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (playing) "Пауза" else "Играть",
                                modifier = Modifier.size(if (isLandscape || isCompactPortrait) 32.dp else 36.dp)
                            )
                        }
                    }

                    val nextInteraction = remember { MutableInteractionSource() }
                    val nextPressed by nextInteraction.collectIsPressedAsState()
                    val nextScale by animateFloatAsState(
                        targetValue = if (nextPressed) 0.90f else 1f,
                        animationSpec = SonoraMotion.tactileSpring(),
                        label = "nextBounce"
                    )
                    val nextNudgePx by animateFloatAsState(
                        targetValue = if (nextPressed) with(density) { 4.dp.toPx() } else 0f,
                        animationSpec = SonoraMotion.tactileSpring(),
                        label = "nextNudge"
                    )
                    FilledTonalIconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            transitionDir = 1
                            onNext()
                        },
                        interactionSource = nextInteraction,
                        modifier = Modifier
                            .size(prevNextSize)
                            .graphicsLayer {
                                scaleX = nextScale
                                scaleY = nextScale
                                translationX = nextNudgePx
                            },
                        shape = prevShape,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = sideControlFill,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Следующий",
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                val repeatInteraction = remember { MutableInteractionSource() }
                val repeatPressed by repeatInteraction.collectIsPressedAsState()
                val repeatScale by animateFloatAsState(
                    targetValue = if (repeatPressed) 0.88f else 1f,
                    animationSpec = SonoraMotion.tactileSpring(),
                    label = "repeatBounce"
                )
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onCycleRepeatMode()
                    },
                    interactionSource = repeatInteraction,
                    modifier = Modifier
                        .size(44.dp)
                        .graphicsLayer { scaleX = repeatScale; scaleY = repeatScale }
                ) {
                    AnimatedContent(
                        targetState = repeatMode == Player.REPEAT_MODE_ONE,
                        transitionSpec = {
                            (scaleIn(initialScale = 0.72f, animationSpec = SonoraMotion.emphasizedTween(150)) + fadeIn(SonoraMotion.emphasizedTween(140)))
                                .togetherWith(scaleOut(targetScale = 0.72f, animationSpec = SonoraMotion.emphasizedTween(90)) + fadeOut(SonoraMotion.emphasizedTween(80)))
                        },
                        label = "repeatIconMorph"
                    ) { repeatOne ->
                        Icon(
                            imageVector = if (repeatOne) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                            contentDescription = "Повтор",
                            tint = repeatTint,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }

        val actionPillsRow: @Composable () -> Unit = {
            val pillHeight = if (isLandscape) 42.dp else 46.dp
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = if (isLandscape) 4.dp else 0.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val addInteraction = remember { MutableInteractionSource() }
                val addPressed by addInteraction.collectIsPressedAsState()
                val addScale by animateFloatAsState(
                    targetValue = if (addPressed) 0.96f else 1f,
                    animationSpec = SonoraMotion.tactileSpring(),
                    label = "addPillBounce"
                )
                FilledTonalButton(
                    onClick = onAddToPlaylist,
                    interactionSource = addInteraction,
                    modifier = Modifier
                        .weight(1f)
                        .height(pillHeight)
                        .graphicsLayer { scaleX = addScale; scaleY = addScale },
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.PlaylistAdd,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Плейлист",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }

                val timerActive = sleepActive
                val timerInteraction = remember { MutableInteractionSource() }
                val timerPressed by timerInteraction.collectIsPressedAsState()
                val timerScale by animateFloatAsState(
                    targetValue = if (timerPressed) 0.96f else 1f,
                    animationSpec = SonoraMotion.tactileSpring(),
                    label = "timerPillBounce"
                )
                val timerContainer by animateColorAsState(
                    targetValue = if (timerActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                    animationSpec = SonoraMotion.emphasizedTween(240),
                    label = "timerContainer"
                )
                val timerContent by animateColorAsState(
                    targetValue = if (timerActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                    animationSpec = SonoraMotion.emphasizedTween(240),
                    label = "timerContent"
                )
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(pillHeight)
                        .graphicsLayer { scaleX = timerScale; scaleY = timerScale }
                        .clip(CircleShape)
                        .combinedClickable(
                            interactionSource = timerInteraction,
                            indication = null,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showSleepTimerSheet = true
                            },
                            onLongClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onCycleSleepTimer()
                            }
                        ),
                    shape = CircleShape,
                    color = timerContainer,
                    contentColor = timerContent
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bedtime,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        AnimatedContent(
                            targetState = sleepShortLabel,
                            transitionSpec = {
                                (fadeIn(SonoraMotion.emphasizedTween(180)) + slideInVertically(SonoraMotion.emphasizedTween(180)) { it / 2 })
                                    .togetherWith(fadeOut(SonoraMotion.emphasizedTween(110)) + slideOutVertically(SonoraMotion.emphasizedTween(110)) { -it / 2 })
                            },
                            label = "timerLabel"
                        ) { label ->
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }

                val queueInteraction = remember { MutableInteractionSource() }
                val queuePressed by queueInteraction.collectIsPressedAsState()
                val queueScale by animateFloatAsState(
                    targetValue = if (queuePressed) 0.92f else 1f,
                    animationSpec = SonoraMotion.tactileSpring(),
                    label = "queuePillBounce"
                )
                FilledTonalIconButton(
                    onClick = { showQueueSheet = true },
                    interactionSource = queueInteraction,
                    modifier = Modifier
                        .size(pillHeight)
                        .graphicsLayer { scaleX = queueScale; scaleY = queueScale },
                    shape = CircleShape
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                        contentDescription = "Очередь воспроизведения",
                        modifier = Modifier.size(21.dp)
                    )
                }

                val toolsInteraction = remember { MutableInteractionSource() }
                val toolsPressed by toolsInteraction.collectIsPressedAsState()
                val toolsScale by animateFloatAsState(
                    targetValue = if (toolsPressed) 0.92f else 1f,
                    animationSpec = SonoraMotion.tactileSpring(),
                    label = "toolsPillBounce"
                )
                val toolsBg by animateColorAsState(
                    targetValue = if (toolsModified) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                    animationSpec = SonoraMotion.emphasizedTween(220),
                    label = "toolsPillBg"
                )
                val toolsFg by animateColorAsState(
                    targetValue = if (toolsModified) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                    animationSpec = SonoraMotion.emphasizedTween(220),
                    label = "toolsPillFg"
                )
                FilledTonalIconButton(
                    onClick = { showToolsSheet = true },
                    interactionSource = toolsInteraction,
                    modifier = Modifier
                        .size(pillHeight)
                        .graphicsLayer { scaleX = toolsScale; scaleY = toolsScale },
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = toolsBg,
                        contentColor = toolsFg
                    )
                ) {
                    Icon(
                        imageVector = if (toolsModified) Icons.Rounded.Speed else Icons.Rounded.MoreHoriz,
                        contentDescription = "Управление и инструменты",
                        modifier = Modifier.size(21.dp)
                    )
                }

                if (isLandscape) {
                    closeButton()
                }
            }
        }

        val isSwipeDismissGlobal = dismissStartOffsetYPx > 0.5f || dismissStartScale < 0.999f
        val panelHeaderStaggerMod = Modifier.graphicsLayer {
            val p = openProgressProvider()
            if (isSwipeDismissGlobal) {
                alpha = ((p - 0.76f) / 0.24f).coerceIn(0f, 1f)
                translationY = dismissStartOffsetYPx
                scaleX = dismissStartScale
                scaleY = dismissStartScale
            } else {
                val t = if (isOpenTarget) ((p - 0.66f) / 0.32f).coerceIn(0f, 1f) else ((p - 0.74f) / 0.24f).coerceIn(0f, 1f)
                alpha = t
                translationY = (1f - t) * -10.dp.toPx()
            }
        }
        val panelControlsStaggerMod = Modifier.graphicsLayer {
            val p = openProgressProvider()
            if (isSwipeDismissGlobal) {
                alpha = ((p - 0.76f) / 0.24f).coerceIn(0f, 1f)
                translationY = dismissStartOffsetYPx
                scaleX = dismissStartScale
                scaleY = dismissStartScale
            } else {
                val t = if (isOpenTarget) ((p - 0.68f) / 0.30f).coerceIn(0f, 1f) else ((p - 0.74f) / 0.24f).coerceIn(0f, 1f)
                alpha = t
                translationY = (1f - t) * 12.dp.toPx()
            }
        }

        if (isLandscape) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .then(panelHeaderStaggerMod)
                        .width(36.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f))
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.42f)
                            .fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically)
                    ) {
                        formatBadge(Modifier.fillMaxWidth())
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false),
                            contentAlignment = Alignment.Center
                        ) {
                            coverOrLyrics(
                                Modifier
                                    .fillMaxHeight()
                                    .aspectRatio(1f, matchHeightConstraintsFirst = true)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(0.58f)
                            .fillMaxHeight()
                            .then(panelControlsStaggerMod),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        trackInfoRow()
                        seekSection()
                        playbackControlsRow()
                        actionPillsRow()
                    }
                }
            }
        } else if (playerStyle == NowPlayingStyle.EXPRESSIVE || playerStyle == NowPlayingStyle.EXPRESSIVE_COMPACT) {
            val isCompactExpressive = playerStyle == NowPlayingStyle.EXPRESSIVE_COMPACT
            val nextTrackTitle = safeQueue.getOrNull((currentQueueIdx + 1) % safeQueue.size)?.title
            val screenBg = MaterialTheme.colorScheme.background
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1. Верхняя панель
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(panelHeaderStaggerMod),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    closeButton()
                    AnimatedContent(
                        targetState = showLyrics to track.id,
                        modifier = Modifier.weight(1f),
                        transitionSpec = {
                            (fadeIn(SonoraMotion.emphasizedTween(220)) + slideInVertically(SonoraMotion.emphasizedTween(220)) { it / 4 })
                                .togetherWith(fadeOut(SonoraMotion.emphasizedTween(130)))
                        },
                        label = "expressiveTopHeader"
                    ) { (lyricsOpen, _) ->
                        if (lyricsOpen) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = track.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = track.artist,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Player",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Column(
                                    modifier = Modifier.weight(1f).padding(start = 8.dp),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    Text(
                                        text = track.folderName,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (nextTrackTitle != null && safeQueue.size > 1) {
                                        Text(
                                            text = nextTrackTitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                    paletteButton()
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 2. Высокая обложка с плавным растворением в фон без резкой нижней границы
                val exprBottomCorner = dpLerp(0.dp, 28.dp, lyricsExpandProgress)
                val exprOverlayAlpha = (1f - lyricsExpandProgress * 1.45f).coerceIn(0f, 1f)
                val exprOverlayShiftPx = with(density) { dpLerp(0.dp, 18.dp, lyricsExpandProgress).toPx() }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .zIndex(if (!showLyrics) 2f else 0f),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (lyricsExpandProgress < 0.05f) {
                                    Modifier
                                        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                                        .drawWithContent {
                                            drawContent()
                                            drawRect(
                                                brush = Brush.verticalGradient(
                                                    0.0f to Color.Black,
                                                    0.56f to Color.Black,
                                                    0.82f to Color.Black.copy(alpha = 0.42f),
                                                    0.94f to Color.Black.copy(alpha = 0.08f),
                                                    1.0f to Color.Transparent
                                                ),
                                                blendMode = BlendMode.DstIn
                                            )
                                        }
                                } else {
                                    Modifier
                                }
                            )
                    ) {
                        morphingCoverOrLyrics(Modifier.fillMaxSize(), 28.dp, exprBottomCorner)
                    }

                    if (exprOverlayAlpha > 0.01f) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .height(190.dp)
                                .graphicsLayer {
                                    val p = openProgressProvider()
                                    val openFade = if (isOpenTarget) ((p - 0.66f) / 0.30f).coerceIn(0f, 1f) else ((p - 0.74f) / 0.24f).coerceIn(0f, 1f)
                                    alpha = exprOverlayAlpha * openFade
                                }
                                .background(
                                    Brush.verticalGradient(
                                        0.0f to Color.Transparent,
                                        0.38f to screenBg.copy(alpha = 0.55f),
                                        0.74f to screenBg.copy(alpha = 0.92f),
                                        1.0f to screenBg
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .graphicsLayer {
                                    val p = openProgressProvider()
                                    val openFade = if (isOpenTarget) ((p - 0.66f) / 0.30f).coerceIn(0f, 1f) else ((p - 0.74f) / 0.24f).coerceIn(0f, 1f)
                                    alpha = exprOverlayAlpha * openFade
                                    translationY = if (isSwipeDismissGlobal) dismissStartOffsetYPx else exprOverlayShiftPx
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            AnimatedContent(
                                targetState = track,
                                contentKey = { it.id },
                                transitionSpec = {
                                    val dir = transitionDir
                                    (slideInHorizontally(tween(260, easing = CubicBezierEasing(0.20f, 0.90f, 0.30f, 1.0f))) { (it * 0.25f * dir).toInt() } + fadeIn(SonoraMotion.emphasizedTween(200)))
                                        .togetherWith(slideOutHorizontally(SonoraMotion.emphasizedTween(170)) { (-it * 0.25f * dir).toInt() } + fadeOut(SonoraMotion.emphasizedTween(120)))
                                },
                                label = "exprTitleSlide"
                            ) { shownTrack ->
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = shownTrack.title,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1,
                                        modifier = Modifier.basicMarquee()
                                    )
                                    Text(
                                        text = shownTrack.artist,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .clickable { showEqSheet = true },
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Tune,
                                            contentDescription = "Эквалайзер",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }

                                Surface(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { showEqSheet = true },
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = "${track.formatLabel} • ${track.bitrateKbps} kbps • $sampleRateKhz",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }

                                val exprHeartScale by animateFloatAsState(
                                    targetValue = if (isFavorite) 1.16f else 1f,
                                    animationSpec = spring(dampingRatio = 0.84f, stiffness = 322f),
                                    label = "exprHeartBounce"
                                )
                                Surface(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onToggleFavorite()
                                        },
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = "Избранное",
                                            tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier
                                                .size(15.dp)
                                                .graphicsLayer { scaleX = exprHeartScale; scaleY = exprHeartScale }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 3. Плотно сгруппированный центральный блок: тайминг + пилюля управления + 3 кнопки
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(panelControlsStaggerMod),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val shownMs by remember(safeDuration) {
                            derivedStateOf {
                                if (isDraggingSlider) (safeDuration * dragFraction).toLong()
                                else (positionMsProvider() / 1000L) * 1000L
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                        ) {
                            Text(
                                text = formatDuration(shownMs),
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            SquigglyProgressBar(
                                progressProvider = seekProgressProvider,
                                isPlaying = isPlaying && isWavySeekbar,
                                isDragging = isDraggingSlider,
                                activeColor = MaterialTheme.colorScheme.primary,
                                inactiveColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                loopStartFraction = loopStartFrac,
                                loopEndFraction = loopEndFrac,
                                onSeekStart = { f -> isDraggingSlider = true; dragFraction = f },
                                onSeekChange = { f -> dragFraction = f },
                                onSeekEnd = { onSeekToFraction(dragFraction); isDraggingSlider = false }
                            )
                        }
                        val exprRightDur = if (showRemainingTime) {
                            "-${formatDuration((durationMs - shownMs).coerceAtLeast(0L))}"
                        } else {
                            formatDuration(durationMs)
                        }
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { showRemainingTime = !showRemainingTime }
                        ) {
                            Text(
                                text = exprRightDur,
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val exprPrevInt = remember { MutableInteractionSource() }
                            val exprPrevPressed by exprPrevInt.collectIsPressedAsState()
                            val exprPrevScale by animateFloatAsState(
                                targetValue = if (exprPrevPressed) 0.90f else 1f,
                                animationSpec = SonoraMotion.tactileSpring(),
                                label = "exprPrevBounce"
                            )
                            val exprPrevNudge by animateFloatAsState(
                                targetValue = if (exprPrevPressed) with(density) { -4.dp.toPx() } else 0f,
                                animationSpec = SonoraMotion.tactileSpring(),
                                label = "exprPrevNudge"
                            )
                            FilledTonalIconButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    transitionDir = -1
                                    onPrevious()
                                },
                                interactionSource = exprPrevInt,
                                modifier = Modifier
                                    .size(50.dp)
                                    .graphicsLayer { scaleX = exprPrevScale; scaleY = exprPrevScale; translationX = exprPrevNudge },
                                shape = CircleShape,
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            ) {
                                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Предыдущий", modifier = Modifier.size(25.dp))
                            }

                            IconButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSeekBy(-10_000L)
                                },
                                modifier = Modifier.size(42.dp)
                            ) {
                                Icon(Icons.Rounded.Replay10, contentDescription = "-10 сек", modifier = Modifier.size(23.dp))
                            }

                            val exprPlayInt = remember { MutableInteractionSource() }
                            val exprPlayPressed by exprPlayInt.collectIsPressedAsState()
                            val exprPlayScale by animateFloatAsState(
                                targetValue = if (exprPlayPressed) 0.92f else 1f,
                                animationSpec = SonoraMotion.tactileSpring(),
                                label = "exprPlayBounce"
                            )
                            FilledIconButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onTogglePlayPause()
                                },
                                interactionSource = exprPlayInt,
                                modifier = Modifier
                                    .size(width = 72.dp, height = 52.dp)
                                    .graphicsLayer { scaleX = exprPlayScale; scaleY = exprPlayScale },
                                shape = RoundedCornerShape(playButtonCorner.dp),
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            ) {
                                AnimatedContent(
                                    targetState = isPlaying,
                                    transitionSpec = {
                                        (scaleIn(initialScale = 0.78f, animationSpec = SonoraMotion.tactileSpring()) + fadeIn(SonoraMotion.emphasizedTween(160)))
                                            .togetherWith(scaleOut(targetScale = 0.78f, animationSpec = SonoraMotion.emphasizedTween(110)) + fadeOut(SonoraMotion.emphasizedTween(100)))
                                    },
                                    label = "exprPlayPauseMorph"
                                ) { playing ->
                                    Icon(
                                        imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = if (playing) "Пауза" else "Играть",
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }

                            IconButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSeekBy(10_000L)
                                },
                                modifier = Modifier.size(42.dp)
                            ) {
                                Icon(Icons.Rounded.Forward10, contentDescription = "+10 сек", modifier = Modifier.size(23.dp))
                            }

                            val exprNextInt = remember { MutableInteractionSource() }
                            val exprNextPressed by exprNextInt.collectIsPressedAsState()
                            val exprNextScale by animateFloatAsState(
                                targetValue = if (exprNextPressed) 0.90f else 1f,
                                animationSpec = SonoraMotion.tactileSpring(),
                                label = "exprNextBounce"
                            )
                            val exprNextNudge by animateFloatAsState(
                                targetValue = if (exprNextPressed) with(density) { 4.dp.toPx() } else 0f,
                                animationSpec = SonoraMotion.tactileSpring(),
                                label = "exprNextNudge"
                            )
                            FilledTonalIconButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    transitionDir = 1
                                    onNext()
                                },
                                interactionSource = exprNextInt,
                                modifier = Modifier
                                    .size(50.dp)
                                    .graphicsLayer { scaleX = exprNextScale; scaleY = exprNextScale; translationX = exprNextNudge },
                                shape = CircleShape,
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            ) {
                                Icon(Icons.Rounded.SkipNext, contentDescription = "Следующий", modifier = Modifier.size(25.dp))
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val exprShuffleBg by animateColorAsState(
                            targetValue = if (shuffleEnabled) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                            animationSpec = SonoraMotion.emphasizedTween(240),
                            label = "exprShuffleBg"
                        )
                        val exprShuffleFg by animateColorAsState(
                            targetValue = if (shuffleEnabled) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            animationSpec = SonoraMotion.emphasizedTween(240),
                            label = "exprShuffleFg"
                        )
                        FilledTonalButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleShuffle()
                            },
                            modifier = Modifier.weight(1f).height(42.dp),
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = exprShuffleBg,
                                contentColor = exprShuffleFg
                            )
                        ) {
                            Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Shuffle", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        }

                        val exprLyricsBg by animateColorAsState(
                            targetValue = if (showLyrics) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                            animationSpec = SonoraMotion.emphasizedTween(240),
                            label = "exprLyricsBg"
                        )
                        val exprLyricsFg by animateColorAsState(
                            targetValue = if (showLyrics) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            animationSpec = SonoraMotion.emphasizedTween(240),
                            label = "exprLyricsFg"
                        )
                        FilledTonalButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showLyrics = !showLyrics
                            },
                            modifier = Modifier.weight(1f).height(42.dp),
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = exprLyricsBg,
                                contentColor = exprLyricsFg
                            )
                        ) {
                            Icon(Icons.Rounded.Lyrics, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Lyrics", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        }

                        val exprRepeatBg by animateColorAsState(
                            targetValue = if (isRepeatActive) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                            animationSpec = SonoraMotion.emphasizedTween(240),
                            label = "exprRepeatBg"
                        )
                        val exprRepeatFg by animateColorAsState(
                            targetValue = if (isRepeatActive) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            animationSpec = SonoraMotion.emphasizedTween(240),
                            label = "exprRepeatFg"
                        )
                        FilledTonalButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onCycleRepeatMode()
                            },
                            modifier = Modifier.weight(1f).height(42.dp),
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = exprRepeatBg,
                                contentColor = exprRepeatFg
                            )
                        ) {
                            Icon(
                                imageVector = if (repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Repeat", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        }

                        if (isCompactExpressive) {
                            FilledTonalIconButton(
                                onClick = { showQueueSheet = true },
                                modifier = Modifier.size(42.dp),
                                shape = CircleShape,
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = "Очередь", modifier = Modifier.size(18.dp))
                            }
                            FilledTonalIconButton(
                                onClick = { showToolsSheet = true },
                                modifier = Modifier.size(42.dp),
                                shape = CircleShape,
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = if (toolsModified) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    contentColor = if (toolsModified) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            ) {
                                Icon(Icons.Rounded.MoreHoriz, contentDescription = "Ещё", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                if (!isCompactExpressive) {
                Spacer(modifier = Modifier.height(18.dp))

                // 4. Две симметричные нижние плашки без обрезки текста (долгое нажатие на Плейлист включает таймер)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(panelControlsStaggerMod)
                        .padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val exprPlInt = remember { MutableInteractionSource() }
                    val exprPlPressed by exprPlInt.collectIsPressedAsState()
                    val exprPlScale by animateFloatAsState(
                        targetValue = if (exprPlPressed) 0.96f else 1f,
                        animationSpec = SonoraMotion.tactileSpring(),
                        label = "exprPlBounce"
                    )
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                            .graphicsLayer { scaleX = exprPlScale; scaleY = exprPlScale }
                            .clip(CircleShape)
                            .combinedClickable(
                                interactionSource = exprPlInt,
                                indication = null,
                                onClick = { onAddToPlaylist() },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    showSleepTimerSheet = true
                                }
                            ),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.PlaylistAdd,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Плейлист",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1
                                )
                                AnimatedContent(
                                    targetState = if (sleepActive) "Сон: $sleepShortLabel" else "Таймер (удерж.)",
                                    transitionSpec = { fadeIn(SonoraMotion.emphasizedTween(180)).togetherWith(fadeOut(SonoraMotion.emphasizedTween(110))) },
                                    label = "exprTimerSub"
                                ) { sub ->
                                    Text(
                                        text = sub,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    val exprToolsInt = remember { MutableInteractionSource() }
                    val exprToolsPressed by exprToolsInt.collectIsPressedAsState()
                    val exprToolsScale by animateFloatAsState(
                        targetValue = if (exprToolsPressed) 0.92f else 1f,
                        animationSpec = SonoraMotion.tactileSpring(),
                        label = "exprToolsBounce"
                    )
                    FilledTonalIconButton(
                        onClick = { showToolsSheet = true },
                        interactionSource = exprToolsInt,
                        modifier = Modifier
                            .size(54.dp)
                            .graphicsLayer { scaleX = exprToolsScale; scaleY = exprToolsScale },
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = if (toolsModified) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                            contentColor = if (toolsModified) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        Icon(
                            imageVector = if (toolsModified) Icons.Rounded.Speed else Icons.Rounded.MoreHoriz,
                            contentDescription = "Инструменты плеера",
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    val exprQInt = remember { MutableInteractionSource() }
                    val exprQPressed by exprQInt.collectIsPressedAsState()
                    val exprQScale by animateFloatAsState(
                        targetValue = if (exprQPressed) 0.96f else 1f,
                        animationSpec = SonoraMotion.tactileSpring(),
                        label = "exprQBounce"
                    )
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                            .graphicsLayer { scaleX = exprQScale; scaleY = exprQScale }
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = exprQInt,
                                indication = null
                            ) { showQueueSheet = true },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Очередь",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${currentQueueIdx + 1} из ${safeQueue.size}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
                } else {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        } else if (
            playerStyle == NowPlayingStyle.ORBIT ||
            playerStyle == NowPlayingStyle.MATERIAL_CLEAN ||
            playerStyle == NowPlayingStyle.VISUALIZER ||
            playerStyle == NowPlayingStyle.THUMB_RAIL ||
            playerStyle == NowPlayingStyle.HIFI_RACK ||
            playerStyle == NowPlayingStyle.APPLE_MUSIC
        ) {
            val activeShapeStyle = remember(coverShapeStyle, playerStyle) {
                prefs.getString("cover_shape_style", null)?.let { saved ->
                    com.example.musicplayer.ui.theme.CoverShapeStyle.entries.firstOrNull { it.name == saved }
                } ?: coverShapeStyle
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val p = openProgressProvider()
                        alpha = if (p >= 0.999f) 1f else ((p - 0.60f) / 0.36f).coerceIn(0f, 1f)
                        if (isSwipeDismissGlobal) {
                            translationY = dismissStartOffsetYPx * p
                            val s = 1f - (1f - dismissStartScale) * p
                            scaleX = s
                            scaleY = s
                        }
                    }
            ) {
            ExpressiveShowcaseLayouts(
                playerStyle = playerStyle,
                onNavigateToArtist = onNavigateToArtist,
                isWavySeekbar = isWavySeekbar,
                coverShapeStyle = activeShapeStyle,
                lyricsState = lyricsState,
                lyricOffsetMs = lyricOffsetMs,
                track = track,
                safeQueue = safeQueue,
                currentQueueIdx = currentQueueIdx,
                isPlaying = isPlaying,
                isFavorite = isFavorite,
                shuffleEnabled = shuffleEnabled,
                repeatMode = repeatMode,
                showLyrics = showLyrics,
                                coverRequest = coverRequest,
                formatLine = "${track.formatLabel} • ${track.bitrateKbps} kbps • $sampleRateKhz",
                sampleRateKhz = sampleRateKhz,
                positionMsProvider = positionMsProvider,
                durationMs = durationMs,
                safeDuration = safeDuration,
                isDraggingSlider = isDraggingSlider,
                dragFraction = dragFraction,
                seekProgressProvider = seekProgressProvider,
                playButtonCorner = playButtonCorner,
                toolsModified = toolsModified,
                onClose = onClose,
                onCycleMonetMode = {
                    paletteSpinClicks++
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onCycleMonetMode()
                },
                onTogglePlayPause = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onTogglePlayPause()
                },
                onPrevious = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    transitionDir = -1
                    onPrevious()
                },
                onNext = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    transitionDir = 1
                    onNext()
                },
                onSeekBy = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSeekBy(it)
                },
                onSeekStart = { isDraggingSlider = true; dragFraction = it },
                onSeekChange = { dragFraction = it },
                onSeekEnd = { onSeekToFraction(dragFraction); isDraggingSlider = false },
                onToggleShuffle = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleShuffle()
                },
                onCycleRepeatMode = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onCycleRepeatMode()
                },
                onToggleFavorite = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleFavorite()
                },
                onToggleLyrics = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    showLyrics = !showLyrics
                },
                onAddToPlaylist = onAddToPlaylist,
                onOpenQueue = { showQueueSheet = true },
                onOpenEq = { showEqSheet = true },
                onOpenTools = { showToolsSheet = true },
                onOpenSleepTimer = { showSleepTimerSheet = true },
                lyricsOverlay = { modifier ->
                    morphingCoverOrLyrics(modifier, 28.dp, 28.dp)
                }
            )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(
                        horizontal = if (isCompactPortrait) 18.dp else 22.dp,
                        vertical = if (isCompactPortrait) 8.dp else 12.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val staggerHeaderMod = Modifier.graphicsLayer {
                    val p = openProgressProvider()
                    if (isSwipeDismissGlobal) {
                        alpha = ((p - 0.76f) / 0.24f).coerceIn(0f, 1f)
                        translationY = dismissStartOffsetYPx
                        scaleX = dismissStartScale
                        scaleY = dismissStartScale
                    } else {
                        val t = if (isOpenTarget) ((p - 0.54f) / 0.44f).coerceIn(0f, 1f) else ((p - 0.72f) / 0.26f).coerceIn(0f, 1f)
                        alpha = t
                        translationY = with(density) { -(1f - t) * 8.dp.toPx() }
                    }
                }
                val staggerControlsMod = Modifier.graphicsLayer {
                    val p = openProgressProvider()
                    if (isSwipeDismissGlobal) {
                        alpha = ((p - 0.76f) / 0.24f).coerceIn(0f, 1f)
                        translationY = dismissStartOffsetYPx
                        scaleX = dismissStartScale
                        scaleY = dismissStartScale
                    } else {
                        val t = if (isOpenTarget) ((p - 0.56f) / 0.42f).coerceIn(0f, 1f) else ((p - 0.72f) / 0.26f).coerceIn(0f, 1f)
                        alpha = t
                        translationY = with(density) { (1f - t) * 10.dp.toPx() }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(staggerHeaderMod),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(if (isCompactPortrait) 6.dp else 10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(36.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f))
                    )
                    topBar()
                }

                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .zIndex(if (!showLyrics) 2f else 0f)
                        .padding(
                            vertical = dpLerp(
                                if (isCompactPortrait) 4.dp else 8.dp,
                                2.dp,
                                lyricsExpandProgress
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isFullBleed) {
                        if (showLyrics || lyricsExpandProgress > 0.01f || lyricsRevealAlpha > 0.01f) {
                            morphingCoverOrLyrics(Modifier.fillMaxSize(), 30.dp, 30.dp)
                        }
                    } else {
                        val baseCoverSize = minOf(maxWidth, maxHeight) * 0.94f
                        val targetWidth = maxWidth * 0.985f
                        val targetHeight = maxHeight * 0.99f
                        val morphWidth = dpLerp(baseCoverSize, targetWidth, lyricsExpandProgress)
                        val morphHeight = dpLerp(baseCoverSize, targetHeight, lyricsExpandProgress)
                        val morphCorner = dpLerp(
                            if (isCompactPortrait) 28.dp else 32.dp,
                            28.dp,
                            lyricsExpandProgress
                        )
                        morphingCoverOrLyrics(
                            Modifier.size(width = morphWidth, height = morphHeight),
                            morphCorner,
                            morphCorner
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(staggerControlsMod),
                    verticalArrangement = Arrangement.spacedBy(if (isCompactPortrait) 10.dp else 13.dp)
                ) {
                    trackInfoRow()
                    seekSection()
                    playbackControlsRow()
                    actionPillsRow()
                }
                Spacer(modifier = Modifier.height(if (isCompactPortrait) 18.dp else 30.dp))
            }
        }
            }
        }
    }

    if (showEqSheet) {
        EqualizerBottomSheet(onDismiss = { showEqSheet = false })
    }

    if (showLyricsSearchDialog) {
        AlertDialog(
            onDismissRequest = { showLyricsSearchDialog = false },
            title = { Text("Поиск текста") },
            text = {
                OutlinedTextField(
                    value = manualLyricsQuery,
                    onValueChange = { manualLyricsQuery = it },
                    singleLine = true,
                    placeholder = { Text("Исполнитель - Название") }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val q = manualLyricsQuery.trim()
                        showLyricsSearchDialog = false
                        if (q.isNotEmpty()) {
                            scope.launch { loadLyrics(forceRefresh = true, customQuery = q) }
                        }
                    }
                ) {
                    Text("Найти")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLyricsSearchDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }

    if (showQueueSheet) {
        val queueListState = rememberLazyListState()
        val activeIndex = remember(queue, track.id) {
            queue.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
        }
        val queuePosSecMs = (positionMsProvider() / 1000L) * 1000L
        val upcomingDurationMs = remember(queue, activeIndex, durationMs, queuePosSecMs) {
            val curRem = (durationMs - queuePosSecMs).coerceAtLeast(0L)
            val tailSum = if (activeIndex + 1 < queue.size) {
                queue.subList(activeIndex + 1, queue.size).sumOf { it.durationMs.coerceAtLeast(0L) }
            } else 0L
            curRem + tailSum
        }
        val upcomingMin = (upcomingDurationMs / 60_000L).coerceAtLeast(0L)
        LaunchedEffect(showQueueSheet) {
            if (activeIndex > 0) {
                queueListState.scrollToItem(activeIndex)
            }
        }
        ModalBottomSheet(
            onDismissRequest = { showQueueSheet = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Очередь (${queue.size})",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Осталось ~$upcomingMin мин",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = { onShuffleUpcomingQueue() },
                        enabled = activeIndex < queue.lastIndex - 1,
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Перемешать далее", style = MaterialTheme.typography.labelMedium)
                    }
                    FilledTonalButton(
                        onClick = {
                            queuePlaylistName = "Очередь (${queue.size})"
                            showSaveQueueDialog = true
                        },
                        enabled = queue.isNotEmpty(),
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("В плейлист", style = MaterialTheme.typography.labelMedium)
                    }
                    FilledTonalButton(
                        onClick = { onClearUpcomingQueue() },
                        enabled = activeIndex < queue.lastIndex,
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Очистить далее", style = MaterialTheme.typography.labelMedium)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    state = queueListState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(360.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(
                        queue,
                        key = { idx, item -> "${item.id}_${queue.subList(0, idx).count { it.id == item.id }}" }
                    ) { index, item ->
                        val active = item.id == track.id && index == activeIndex
                        val rowInt = remember { MutableInteractionSource() }
                        val rowBg by animateColorAsState(
                            targetValue = if (active) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            },
                            animationSpec = SonoraMotion.emphasizedTween(240),
                            label = "queueRowBg"
                        )
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem(
                                    fadeInSpec = null,
                                    placementSpec = SonoraMotion.softSpring(),
                                    fadeOutSpec = null
                                )
                                .sonoraPressScale(rowInt, 0.978f)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable(interactionSource = rowInt, indication = null) {
                                    onSelectQueueIndex(index)
                                    showQueueSheet = false
                                },
                            color = rowBg
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (active) Icons.Rounded.GraphicEq else Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = if (active) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${item.artist} • ${formatDuration(item.durationMs)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (index > 0) {
                                    IconButton(
                                        onClick = { onMoveQueueItem(index, index - 1) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.KeyboardArrowUp,
                                            contentDescription = "Вверх",
                                            modifier = Modifier.size(18.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (index < queue.lastIndex) {
                                    IconButton(
                                        onClick = { onMoveQueueItem(index, index + 1) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.KeyboardArrowDown,
                                            contentDescription = "Вниз",
                                            modifier = Modifier.size(18.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (!active) {
                                    IconButton(
                                        onClick = { onRemoveQueueIndex(index) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Убрать из очереди",
                                            modifier = Modifier.size(16.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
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

    if (showSaveQueueDialog) {
        AlertDialog(
            onDismissRequest = { showSaveQueueDialog = false },
            title = { Text("Сохранить очередь в плейлист") },
            text = {
                OutlinedTextField(
                    value = queuePlaylistName,
                    onValueChange = { queuePlaylistName = it },
                    singleLine = true,
                    placeholder = { Text("Название плейлиста") }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSaveQueueAsPlaylist(queuePlaylistName)
                        showSaveQueueDialog = false
                    }
                ) { Text("Сохранить") }
            },
            dismissButton = {
                TextButton(onClick = { showSaveQueueDialog = false }) { Text("Отмена") }
            }
        )
    }

    if (showSleepTimerSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSleepTimerSheet = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 26.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.Bedtime, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Таймер сна", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                    if (sleepActive) {
                        Text(
                            text = sleepShortLabel,
                            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(10, 15, 30, 45, 60, 90).forEach { mins ->
                        val isPresetSelected = sleepTimerRemainingSec != null &&
                            !sleepUntilTrackEnd &&
                            kotlin.math.abs((sleepTimerRemainingSec / 60f).roundToInt() - mins) <= 1
                        FilterChip(
                            selected = isPresetSelected,
                            onClick = {
                                onStartSleepTimer(mins)
                                Toast.makeText(context, "Таймер сна: $mins мин", Toast.LENGTH_SHORT).show()
                            },
                            label = { Text("$mins мин", fontWeight = FontWeight.Medium) }
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onToggleSleepUntilTrackEnd() },
                    shape = RoundedCornerShape(18.dp),
                    color = if (sleepUntilTrackEnd) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("До конца текущего трека", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "Остановит плеер сразу после завершения песни",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = sleepUntilTrackEnd, onCheckedChange = { onToggleSleepUntilTrackEnd() })
                    }
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onToggleSleepFadeOut(!sleepFadeOut) },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Плавное затухание звука", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "Мягко снижает громкость за 15 секунд до паузы",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = sleepFadeOut, onCheckedChange = onToggleSleepFadeOut)
                    }
                }

                if (sleepActive) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (sleepTimerRemainingSec != null) {
                            FilledTonalButton(
                                onClick = { onAddSleepTimerMinutes(5) },
                                modifier = Modifier.weight(1f),
                                shape = CircleShape
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("+5 мин")
                            }
                        }
                        FilledTonalButton(
                            onClick = { onCancelSleepTimer() },
                            modifier = Modifier.weight(1f),
                            shape = CircleShape,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                contentColor = MaterialTheme.colorScheme.onErrorContainer
                            )
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Отключить")
                        }
                    }
                }
            }
        }
    }

    if (showToolsSheet) {
        val currentSemitones = (12.0 * ln(playbackPitch.toDouble()) / ln(2.0)).roundToInt().coerceIn(-6, 6)
        ModalBottomSheet(
            onDismissRequest = { showToolsSheet = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 26.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Управление и инструменты",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                // Скорость и тон (Pitch)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Скорость воспроизведения", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = String.format(Locale.US, "%.2fx", playbackSpeed),
                                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = playbackSpeed,
                            onValueChange = { raw ->
                                val snapped = (raw * 20f).roundToInt() / 20f
                                onSetPlaybackSpeed(snapped)
                            },
                            valueRange = 0.5f..2.0f
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(0.75f, 0.9f, 1.0f, 1.15f, 1.25f, 1.5f).forEach { sp ->
                                FilterChip(
                                    selected = kotlin.math.abs(playbackSpeed - sp) < 0.02f,
                                    onClick = { onSetPlaybackSpeed(sp) },
                                    label = { Text("${sp}x") }
                                )
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Тон (Pitch)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = when {
                                    currentSemitones > 0 -> "+$currentSemitones ст."
                                    currentSemitones < 0 -> "$currentSemitones ст."
                                    else -> "Обычный (0)"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = currentSemitones.toFloat(),
                            onValueChange = { semi ->
                                val st = semi.roundToInt().coerceIn(-6, 6)
                                val p = Math.pow(2.0, st / 12.0).toFloat()
                                onSetPlaybackPitch(p)
                            },
                            valueRange = -6f..6f,
                            steps = 11
                        )
                        if (kotlin.math.abs(playbackSpeed - 1f) > 0.02f || kotlin.math.abs(playbackPitch - 1f) > 0.02f) {
                            FilledTonalButton(
                                onClick = {
                                    onSetPlaybackSpeed(1.0f)
                                    onSetPlaybackPitch(1.0f)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = CircleShape
                            ) {
                                Text("Сбросить скорость и тон (1.0x)")
                            }
                        }
                    }
                }

                // A-B Loop (Повтор фрагмента)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Повтор фрагмента (A–B)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            if (loopStartMs != null) {
                                TextButton(onClick = onClearAbLoop) { Text("Сбросить") }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FilledTonalButton(
                                onClick = { onSetLoopStart() },
                                modifier = Modifier.weight(1f),
                                shape = CircleShape,
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = if (loopStartMs != null) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                            ) {
                                Text(
                                    text = if (loopStartMs != null) "A: ${formatDuration(loopStartMs)}" else "Поставить A",
                                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                    maxLines = 1
                                )
                            }
                            FilledTonalButton(
                                onClick = { onSetLoopEnd() },
                                modifier = Modifier.weight(1f),
                                shape = CircleShape,
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = if (loopEndMs != null) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                            ) {
                                Text(
                                    text = if (loopEndMs != null) "B: ${formatDuration(loopEndMs)}" else "Поставить B",
                                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                    maxLines = 1
                                )
                            }
                        }

                        // Быстрая перемотка
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(-30_000L to "-30с", -10_000L to "-10с", 10_000L to "+10с", 30_000L to "+30с").forEach { (delta, lbl) ->
                                FilledTonalButton(
                                    onClick = { onSeekBy(delta) },
                                    modifier = Modifier.weight(1f),
                                    shape = CircleShape,
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                                ) {
                                    Text(lbl, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }

                // Быстрые действия с треком
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    showToolsSheet = false
                                    showEqSheet = true
                                }
                                .padding(horizontal = 10.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Text("Эквалайзер, стерео-сцена и усиление", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    showToolsSheet = false
                                    showSleepTimerSheet = true
                                }
                                .padding(horizontal = 10.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Bedtime, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = if (sleepActive) "Таймер сна ($sleepShortLabel)" else "Таймер сна",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        if (track.artist.isNotBlank()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        showToolsSheet = false
                                        onNavigateToArtist(track.artist)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.width(12.dp))
                                Text("Открыть исполнителя: ${track.artist}", style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        if (track.album.isNotBlank()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        showToolsSheet = false
                                        onNavigateToAlbum(track.album)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Album, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.width(12.dp))
                                Text("Открыть альбом: ${track.album}", style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    showToolsSheet = false
                                    try {
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "audio/*"
                                            putExtra(Intent.EXTRA_STREAM, track.contentUri)
                                            putExtra(Intent.EXTRA_SUBJECT, "${track.artist} — ${track.title}")
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        context.startActivity(Intent.createChooser(shareIntent, "Поделиться треком"))
                                    } catch (_: Exception) {
                                        Toast.makeText(context, "Не удалось открыть меню отправки", Toast.LENGTH_SHORT).show()
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.width(12.dp))
                            Text("Поделиться аудиофайлом", style = MaterialTheme.typography.bodyMedium)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    showToolsSheet = false
                                    showTrackInfoDialog = true
                                }
                                .padding(horizontal = 10.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.width(12.dp))
                            Text("Свойства файла и аудиопотока", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }

    if (showTrackInfoDialog) {
        var fileSizeBytes by remember(track.id) { mutableLongStateOf(-1L) }
        var fileDisplayName by remember(track.id) { mutableStateOf("") }
        var mimeType by remember(track.id) { mutableStateOf("") }
        var trackYear by remember(track.id) { mutableStateOf("") }
        var trackGenre by remember(track.id) { mutableStateOf("") }
        LaunchedEffect(track.id, track.contentUri) {
            withContext(Dispatchers.IO) {
                try {
                    context.contentResolver.query(
                        track.contentUri,
                        arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                        null, null, null
                    )?.use { c ->
                        if (c.moveToFirst()) {
                            val nameIdx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                            val sizeIdx = c.getColumnIndex(OpenableColumns.SIZE)
                            if (nameIdx >= 0) fileDisplayName = c.getString(nameIdx).orEmpty()
                            if (sizeIdx >= 0) fileSizeBytes = c.getLong(sizeIdx)
                        }
                    }
                } catch (_: Exception) {
                }
                val mmr = MediaMetadataRetriever()
                try {
                    mmr.setDataSource(context, track.contentUri)
                    mimeType = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_MIMETYPE).orEmpty()
                    trackYear = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_YEAR).orEmpty()
                    trackGenre = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_GENRE).orEmpty()
                } catch (_: Exception) {
                } finally {
                    try { mmr.release() } catch (_: Exception) {}
                }
            }
        }
        AlertDialog(
            onDismissRequest = { showTrackInfoDialog = false },
            title = { Text("Свойства трека") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val infoRows = buildList {
                        add("Название" to track.title)
                        add("Исполнитель" to track.artist)
                        if (track.album.isNotBlank()) add("Альбом" to track.album)
                        if (trackGenre.isNotBlank()) add("Жанр" to trackGenre)
                        if (trackYear.isNotBlank()) add("Год" to trackYear)
                        add("Формат" to "${track.formatLabel} (${track.bitrateKbps} kbps • ${track.sampleRateHz} Hz)")
                        if (mimeType.isNotBlank()) add("MIME" to mimeType)
                        add("Длительность" to formatDuration(track.durationMs))
                        if (fileSizeBytes > 0L) {
                            add("Размер" to String.format(Locale.US, "%.2f МБ", fileSizeBytes / (1024.0 * 1024.0)))
                        }
                        if (fileDisplayName.isNotBlank()) add("Файл" to fileDisplayName)
                        add("Папка" to track.folderName)
                    }
                    infoRows.forEach { (label, value) ->
                        Column {
                            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTrackInfoDialog = false }) { Text("Закрыть") }
            }
        )
    }
}

@Composable
private fun SquigglyProgressBar(
    progressProvider: () -> Float,
    isPlaying: Boolean,
    isDragging: Boolean = false,
    activeColor: Color,
    inactiveColor: Color,
    loopStartFraction: Float? = null,
    loopEndFraction: Float? = null,
    onSeekStart: (Float) -> Unit,
    onSeekChange: (Float) -> Unit,
    onSeekEnd: () -> Unit
) {
    val amplitude by animateFloatAsState(
        targetValue = when {
            !isPlaying -> 0f
            isDragging -> 1.6f
            else -> 4.5f
        },
        animationSpec = spring(stiffness = 220f),
        label = "waveAmp"
    )
    val thumbHeightDp by animateFloatAsState(
        targetValue = if (isDragging) 22f else 16f,
        animationSpec = SonoraMotion.tactileSpring(),
        label = "thumbHeight"
    )
    val thumbWidthDp by animateFloatAsState(
        targetValue = if (isDragging) 5f else 4f,
        animationSpec = SonoraMotion.tactileSpring(),
        label = "thumbWidth"
    )

    var phase by remember { mutableFloatStateOf(0f) }
    val latestIsPlaying by rememberUpdatedState(isPlaying)
    LaunchedEffect(isPlaying) {
        if (!isPlaying) return@LaunchedEffect
        var lastNs = 0L
        while (latestIsPlaying) {
            withFrameMillis { nowMs ->
                val nowNs = System.nanoTime()
                if (lastNs != 0L) {
                    val dtSec = ((nowNs - lastNs).coerceIn(0L, 64_000_000L)) / 1_000_000_000f
                    phase = (phase + dtSec * (2f * Math.PI.toFloat() / 1.2f)) % (2f * Math.PI.toFloat())
                }
                lastNs = nowNs
            }
        }
    }

    val wavePath = remember { Path() }
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(28.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val fraction = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    onSeekStart(fraction)
                    onSeekEnd()
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        val fraction = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        onSeekStart(fraction)
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        val fraction = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        onSeekChange(fraction)
                    },
                    onDragEnd = { onSeekEnd() },
                    onDragCancel = { onSeekEnd() }
                )
            }
    ) {
        val w = size.width
        val centerY = size.height / 2f
        val thumbX = (w * progressProvider().coerceIn(0f, 1f))
        val strokePx = 3.2.dp.toPx()
        val ampPx = amplitude.dp.toPx()
        val wavelengthPx = 28.dp.toPx()

        val gapAfterThumb = if (thumbX > 2f) 5.dp.toPx() else 0f
        if (thumbX + gapAfterThumb < w) {
            drawLine(
                color = inactiveColor,
                start = Offset(thumbX + gapAfterThumb, centerY),
                end = Offset(w, centerY),
                strokeWidth = strokePx,
                cap = StrokeCap.Round
            )
        }

        if (loopStartFraction != null && loopEndFraction != null && loopEndFraction > loopStartFraction) {
            val ax = (w * loopStartFraction).coerceIn(0f, w)
            val bx = (w * loopEndFraction).coerceIn(0f, w)
            drawLine(
                color = activeColor.copy(alpha = 0.34f),
                start = Offset(ax, centerY),
                end = Offset(bx, centerY),
                strokeWidth = strokePx * 1.9f,
                cap = StrokeCap.Round
            )
        }
        if (loopStartFraction != null) {
            val ax = (w * loopStartFraction).coerceIn(0f, w)
            drawLine(
                color = activeColor.copy(alpha = 0.9f),
                start = Offset(ax, centerY - 7.dp.toPx()),
                end = Offset(ax, centerY + 7.dp.toPx()),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        if (loopEndFraction != null) {
            val bx = (w * loopEndFraction).coerceIn(0f, w)
            drawLine(
                color = activeColor.copy(alpha = 0.9f),
                start = Offset(bx, centerY - 7.dp.toPx()),
                end = Offset(bx, centerY + 7.dp.toPx()),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        if (thumbX > 0f) {
            wavePath.rewind()
            var x = 0f
            val step = 2.dp.toPx()
            while (x <= thumbX) {
                val angle = (x / wavelengthPx) * (2f * Math.PI).toFloat() + phase
                val y = centerY + sin(angle) * ampPx
                if (x == 0f) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
                x += step
            }
            val endAngle = (thumbX / wavelengthPx) * (2f * Math.PI).toFloat() + phase
            wavePath.lineTo(thumbX, centerY + sin(endAngle) * ampPx)

            drawPath(
                path = wavePath,
                color = activeColor,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }

        val thumbWidth = thumbWidthDp.dp.toPx()
        val thumbHeight = thumbHeightDp.dp.toPx()
        drawRoundRect(
            color = activeColor,
            topLeft = Offset(
                (thumbX - thumbWidth / 2f).coerceIn(0f, w - thumbWidth),
                centerY - thumbHeight / 2f
            ),
            size = Size(thumbWidth, thumbHeight),
            cornerRadius = CornerRadius(thumbWidth / 2f, thumbWidth / 2f)
        )
    }
}

private data class TimedLyricItem(
    val sourceIndex: Int,
    val line: LyricLine,
    val startMs: Long,
    val endMs: Long,
    val hasExplicitEnd: Boolean
)

private data class LyricCue(
    val cueIndex: Int,
    val primary: TimedLyricItem,
    val backgroundTracks: List<TimedLyricItem> = emptyList()
) {
    val startMs: Long get() = primary.startMs
    val endMs: Long
        get() = maxOf(
            primary.endMs,
            backgroundTracks.maxOfOrNull { it.endMs } ?: 0L
        )
    val isPureBackgroundCue: Boolean
        get() = primary.line.isBackground && backgroundTracks.isEmpty()
}

private fun buildLyricCues(synced: List<LyricLine>): List<LyricCue> {
    if (synced.isEmpty()) return emptyList()
    val timed = synced.mapIndexed { idx, line ->
        val wordsEnd = line.words.maxOfOrNull { it.endMs } ?: 0L
        val explicitEnd = maxOf(line.endMs, wordsEnd)
        val hasExplicit = explicitEnd > line.timeMs
        val effectiveEnd = if (hasExplicit) {
            explicitEnd
        } else {
            synced.getOrNull(idx + 1)?.timeMs ?: Long.MAX_VALUE
        }
        TimedLyricItem(
            sourceIndex = idx,
            line = line,
            startMs = line.timeMs,
            endMs = effectiveEnd,
            hasExplicitEnd = hasExplicit
        )
    }

    val cues = mutableListOf<LyricCue>()
    var i = 0
    while (i < timed.size) {
        val current = timed[i]
        if (!current.line.isBackground) {
            val attachedBg = mutableListOf<TimedLyricItem>()
            var cueSpanEnd = current.endMs
            var j = i + 1
            while (j < timed.size && timed[j].line.isBackground) {
                val bgCand = timed[j]
                val overlapsCue = if (current.hasExplicitEnd) {
                    bgCand.startMs <= cueSpanEnd + 380L
                } else {
                    bgCand.startMs - current.startMs <= 450L
                }
                if (!overlapsCue) break
                attachedBg.add(bgCand)
                cueSpanEnd = maxOf(cueSpanEnd, bgCand.endMs)
                j++
            }
            cues.add(
                LyricCue(
                    cueIndex = cues.size,
                    primary = current,
                    backgroundTracks = attachedBg
                )
            )
            i = j
        } else {
            cues.add(
                LyricCue(
                    cueIndex = cues.size,
                    primary = current,
                    backgroundTracks = emptyList()
                )
            )
            i++
        }
    }
    return cues
}

private fun isExplicitlySinging(item: TimedLyricItem, nowMs: Long): Boolean {
    return item.hasExplicitEnd && nowMs in item.startMs..item.endMs
}

private fun isTimedItemActive(
    item: TimedLyricItem,
    cueIndex: Int,
    focusCueIdx: Int,
    lastStartedCueIdx: Int,
    hasAnyExplicitActiveNow: Boolean,
    nowMs: Long,
    cueEndMs: Long
): Boolean {
    if (isExplicitlySinging(item, nowMs)) return true
    if (!hasAnyExplicitActiveNow) {
        val targetIdx = if (focusCueIdx > lastStartedCueIdx && focusCueIdx >= 0) focusCueIdx else lastStartedCueIdx
        if (cueIndex == targetIdx) {
            return !item.hasExplicitEnd || cueIndex == focusCueIdx || (nowMs - cueEndMs) <= 1600L
        }
    }
    return false
}

@Composable
private fun ActiveKaraokeLyricText(
    line: LyricLine,
    isPlaying: Boolean,
    positionProvider: () -> Long,
    litColor: Color,
    unlitColor: Color,
    fontSize: TextUnit,
    lineHeight: TextUnit,
    fontWeight: FontWeight,
    enableGlow: Boolean = false
) {
    val latestIsPlaying by rememberUpdatedState(isPlaying)
    var framePosMs by remember(line.timeMs, line.text) { mutableLongStateOf(positionProvider()) }

    LaunchedEffect(line.timeMs, line.text, isPlaying) {
        var lastPolled = positionProvider()
        var anchorNs = System.nanoTime()
        framePosMs = lastPolled
        if (!isPlaying) return@LaunchedEffect

        while (latestIsPlaying) {
            withFrameMillis {
                val polled = positionProvider()
                val nowNs = System.nanoTime()
                if (polled != lastPolled) {
                    lastPolled = polled
                    anchorNs = nowNs
                }
                val elapsed = ((nowNs - anchorNs) / 1_000_000L).coerceIn(0L, 180L)
                framePosMs = lastPolled + elapsed
            }
        }
    }

    val sweptText = buildCharacterSweepText(
        line = line,
        nowMs = if (isPlaying) framePosMs else positionProvider(),
        litColor = litColor,
        unlitColor = unlitColor,
        enableGlow = enableGlow
    )

    Text(
        text = sweptText,
        fontSize = fontSize,
        lineHeight = lineHeight,
        fontWeight = fontWeight
    )
}

private fun buildCharacterSweepText(
    line: LyricLine,
    nowMs: Long,
    litColor: Color,
    unlitColor: Color,
    enableGlow: Boolean
): AnnotatedString {
    if (line.words.isEmpty()) return AnnotatedString(line.text)
    val litShadow = if (enableGlow) {
        Shadow(
            color = litColor.copy(alpha = 0.34f),
            blurRadius = 11f
        )
    } else {
        null
    }
    return buildAnnotatedString {
        for (w in line.words) {
            when {
                nowMs >= w.endMs -> {
                    withStyle(SpanStyle(color = litColor, shadow = litShadow)) {
                        append(w.text)
                    }
                }
                nowMs <= w.startMs -> {
                    withStyle(SpanStyle(color = unlitColor)) {
                        append(w.text)
                    }
                }
                else -> {
                    val wordDur = (w.endMs - w.startMs).coerceAtLeast(1L).toFloat()
                    val wordProg = ((nowMs - w.startMs).toFloat() / wordDur).coerceIn(0f, 1f)
                    val len = w.text.length
                    if (len <= 1) {
                        val sh = if (enableGlow && wordProg > 0.35f) {
                            Shadow(
                                color = litColor.copy(alpha = 0.34f * ((wordProg - 0.35f) / 0.65f)),
                                blurRadius = 11f
                            )
                        } else {
                            null
                        }
                        withStyle(SpanStyle(color = lerp(unlitColor, litColor, wordProg), shadow = sh)) {
                            append(w.text)
                        }
                    } else {
                        val feather = if (enableGlow) 2.4f else 1.6f
                        val sweepFront = wordProg * (len + feather)
                        for (i in 0 until len) {
                            val charProgress = ((sweepFront - i) / feather).coerceIn(0f, 1f)
                            val sh = if (enableGlow && charProgress > 0.35f) {
                                Shadow(
                                    color = litColor.copy(alpha = 0.34f * ((charProgress - 0.35f) / 0.65f)),
                                    blurRadius = 11f
                                )
                            } else {
                                null
                            }
                            withStyle(
                                SpanStyle(
                                    color = lerp(unlitColor, litColor, charProgress),
                                    shadow = sh
                                )
                            ) {
                                append(w.text[i])
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatCountdownSec(totalSec: Int): String {
    val safe = totalSec.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return if (mins >= 60) {
        val h = mins / 60
        val m = mins % 60
        String.format(Locale.US, "%d:%02d:%02d", h, m, secs)
    } else {
        String.format(Locale.US, "%02d:%02d", mins, secs)
    }
}


internal fun resolveM3CoverShape(style: com.example.musicplayer.ui.theme.CoverShapeStyle): Shape {
    return when (style) {
        com.example.musicplayer.ui.theme.CoverShapeStyle.COOKIE_12 -> ScallopedCookieShape(lobes = 12, lobeDepthFraction = 0.062f)
        com.example.musicplayer.ui.theme.CoverShapeStyle.FLOWER_8 -> ScallopedCookieShape(lobes = 8, lobeDepthFraction = 0.095f)
        com.example.musicplayer.ui.theme.CoverShapeStyle.SUNNY_16 -> ScallopedCookieShape(lobes = 16, lobeDepthFraction = 0.045f)
        com.example.musicplayer.ui.theme.CoverShapeStyle.SQUIRCLE -> RoundedCornerShape(36.dp)
        com.example.musicplayer.ui.theme.CoverShapeStyle.CIRCLE -> CircleShape
        com.example.musicplayer.ui.theme.CoverShapeStyle.DIAMOND -> RoundedPolygonShape(sides = 4, rotationDeg = 45f, cornerRadiusRatio = 0.24f)
        com.example.musicplayer.ui.theme.CoverShapeStyle.HEXAGON -> RoundedPolygonShape(sides = 6, rotationDeg = 0f, cornerRadiusRatio = 0.22f)
        com.example.musicplayer.ui.theme.CoverShapeStyle.OCTAGON -> RoundedPolygonShape(sides = 8, rotationDeg = 22.5f, cornerRadiusRatio = 0.20f)
        com.example.musicplayer.ui.theme.CoverShapeStyle.ARCH -> RoundedCornerShape(topStartPercent = 50, topEndPercent = 50, bottomStartPercent = 18, bottomEndPercent = 18)
        com.example.musicplayer.ui.theme.CoverShapeStyle.LEAF -> RoundedCornerShape(topStartPercent = 48, bottomEndPercent = 48, topEndPercent = 14, bottomStartPercent = 14)
    }
}

private class ScallopedCookieShape(
    private val lobes: Int = 12,
    private val lobeDepthFraction: Float = 0.065f
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val maxR = minOf(cx, cy)
        val baseR = maxR * (1f - lobeDepthFraction)
        val amp = maxR * lobeDepthFraction
        val path = Path()
        val steps = 180
        for (i in 0..steps) {
            val theta = (i.toFloat() / steps.toFloat()) * 2f * PI.toFloat()
            val r = baseR + amp * cos(lobes * theta)
            val x = cx + r * cos(theta)
            val y = cy + r * sin(theta)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }
}

private class RoundedPolygonShape(
    private val sides: Int,
    private val rotationDeg: Float = 0f,
    private val cornerRadiusRatio: Float = 0.22f
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = minOf(cx, cy)
        val rotRad = Math.toRadians(rotationDeg.toDouble()).toFloat()
        val pts = List(sides) { i ->
            val a = rotRad + (i.toFloat() / sides.toFloat()) * 2f * PI.toFloat()
            Offset(cx + r * cos(a), cy + r * sin(a))
        }
        val path = Path()
        for (i in 0 until sides) {
            val prev = pts[(i - 1 + sides) % sides]
            val cur = pts[i]
            val next = pts[(i + 1) % sides]
            val v1 = Offset(prev.x - cur.x, prev.y - cur.y)
            val v2 = Offset(next.x - cur.x, next.y - cur.y)
            val len1 = kotlin.math.hypot(v1.x, v1.y).coerceAtLeast(1f)
            val len2 = kotlin.math.hypot(v2.x, v2.y).coerceAtLeast(1f)
            val cut = minOf(len1, len2) * cornerRadiusRatio
            val p1 = Offset(cur.x + (v1.x / len1) * cut, cur.y + (v1.y / len1) * cut)
            val p2 = Offset(cur.x + (v2.x / len2) * cut, cur.y + (v2.y / len2) * cut)
            if (i == 0) path.moveTo(p1.x, p1.y) else path.lineTo(p1.x, p1.y)
            path.quadraticTo(cur.x, cur.y, p2.x, p2.y)
        }
        path.close()
        return Outline.Generic(path)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ExpressiveShowcaseLayouts(
    playerStyle: NowPlayingStyle,
    onNavigateToArtist: (String) -> Unit = {},
    isWavySeekbar: Boolean = true,
    coverShapeStyle: com.example.musicplayer.ui.theme.CoverShapeStyle,
    lyricsState: TrackLyrics?,
    lyricOffsetMs: Long,
    track: LocalTrack,
    safeQueue: List<LocalTrack>,
    currentQueueIdx: Int,
    isPlaying: Boolean,
    isFavorite: Boolean,
    shuffleEnabled: Boolean,
    repeatMode: Int,
    showLyrics: Boolean,
    coverRequest: ImageRequest,
    formatLine: String,
    sampleRateKhz: String,
    positionMsProvider: () -> Long,
    durationMs: Long,
    safeDuration: Long,
    isDraggingSlider: Boolean,
    dragFraction: Float,
    seekProgressProvider: () -> Float,
    playButtonCorner: Float,
    toolsModified: Boolean,
    onClose: () -> Unit,
    onCycleMonetMode: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeekBy: (Long) -> Unit,
    onSeekStart: (Float) -> Unit,
    onSeekChange: (Float) -> Unit,
    onSeekEnd: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeatMode: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleLyrics: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenEq: () -> Unit,
    onOpenTools: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    lyricsOverlay: @Composable (Modifier) -> Unit
) {
    val context = LocalContext.current
    val cookieShape = remember(coverShapeStyle) { resolveM3CoverShape(coverShapeStyle) }
    val isRepeatActive = repeatMode != Player.REPEAT_MODE_OFF

    val shownMs by remember(safeDuration, isDraggingSlider, dragFraction) {
        derivedStateOf {
            if (isDraggingSlider) (safeDuration * dragFraction).toLong()
            else (positionMsProvider() / 1000L) * 1000L
        }
    }

    val outputDeviceLabel = remember(context) {
        runCatching {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            val devices = am?.getDevices(AudioManager.GET_DEVICES_OUTPUTS).orEmpty()
            val bt = devices.firstOrNull {
                it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                    it.type == AudioDeviceInfo.TYPE_BLE_HEADSET ||
                    it.type == AudioDeviceInfo.TYPE_BLE_SPEAKER
            }
            val wired = devices.firstOrNull {
                it.type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
                    it.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
                    it.type == AudioDeviceInfo.TYPE_USB_HEADSET ||
                    it.type == AudioDeviceInfo.TYPE_USB_DEVICE
            }
            when {
                wired != null -> "USB / Проводные" to "подключены"
                bt != null -> (bt.productName?.toString()?.take(14) ?: "Bluetooth") to "подключены"
                else -> "Динамик" to "встроенный"
            }
        }.getOrDefault("Наушники" to "активно")
    }

    val wavePhase by if (isPlaying) {
        rememberInfiniteTransition(label = "showcaseWave").animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart),
            label = "showcasePhase"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    when (playerStyle) {
        NowPlayingStyle.ORBIT -> {
            val primaryColor = MaterialTheme.colorScheme.primary
            val trackBgColor = MaterialTheme.colorScheme.surfaceContainerHighest
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = if (showLyrics) Arrangement.spacedBy(12.dp) else Arrangement.SpaceBetween
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilledTonalIconButton(onClick = onClose, modifier = Modifier.size(44.dp), shape = CircleShape) {
                        Icon(Icons.Rounded.Close, contentDescription = "Закрыть", modifier = Modifier.size(20.dp))
                    }
                    Surface(
                        modifier = Modifier.weight(1f).clip(CircleShape).clickable { onOpenEq() },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(text = formatLine, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    FilledTonalIconButton(onClick = onCycleMonetMode, modifier = Modifier.size(44.dp), shape = CircleShape) {
                        Icon(Icons.Rounded.Palette, contentDescription = "Палитра", modifier = Modifier.size(20.dp))
                    }
                }

                if (showLyrics) {
                    lyricsOverlay(Modifier.weight(1f).fillMaxWidth())
                } else {
                    Box(modifier = Modifier.size(292.dp), contentAlignment = Alignment.Center) {
                        Canvas(
                            modifier = Modifier.fillMaxSize().pointerInput(Unit) {
                                detectTapGestures { offset ->
                                    val dx = offset.x - size.width / 2f
                                    val dy = offset.y - size.height / 2f
                                    val angleDeg = (Math.toDegrees(kotlin.math.atan2(dy.toDouble(), dx.toDouble())).toFloat() + 90f + 360f) % 360f
                                    onSeekStart((angleDeg / 360f).coerceIn(0f, 1f))
                                    onSeekEnd()
                                }
                            }
                        ) {
                            val r = size.minDimension / 2f - 14.dp.toPx()
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val prog = seekProgressProvider().coerceIn(0f, 1f)
                            val sweepDeg = prog * 360f
                            val arcPadDeg = if (prog > 0.01f && prog < 0.99f) 4f else 0f
                            val remSweepDeg = (360f - sweepDeg - arcPadDeg * 2f).coerceAtLeast(0f)
                            if (remSweepDeg > 1f) {
                                drawArc(
                                    color = trackBgColor,
                                    startAngle = -90f + sweepDeg + arcPadDeg,
                                    sweepAngle = remSweepDeg,
                                    useCenter = false,
                                    topLeft = Offset(center.x - r, center.y - r),
                                    size = Size(r * 2f, r * 2f),
                                    style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                            val sweepRad = prog * 2f * PI.toFloat()
                            if (sweepRad > 0.02f) {
                                val path = Path()
                                val steps = (sweepRad * 42f).toInt().coerceIn(12, 160)
                                val amp = if (isPlaying && isWavySeekbar) 3.6.dp.toPx() else 0f
                                for (i in 0..steps) {
                                    val t = i.toFloat() / steps.toFloat()
                                    val a = -PI.toFloat() / 2f + t * sweepRad
                                    val ripple = sin(t * sweepRad * 10f - wavePhase) * amp
                                    val curR = r + ripple
                                    val x = center.x + curR * cos(a)
                                    val y = center.y + curR * sin(a)
                                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                }
                                drawPath(path = path, color = primaryColor, style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round))
                            }
                        }

                        Box(
                            modifier = Modifier.size(214.dp).clip(cookieShape).background(MaterialTheme.colorScheme.surfaceContainerHighest),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.MusicNote, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                            AsyncImage(model = coverRequest, contentDescription = track.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        }

                        FilledTonalIconButton(onClick = onOpenEq, modifier = Modifier.align(Alignment.BottomStart).offset(x = 24.dp, y = (-34).dp).size(42.dp), shape = CircleShape) {
                            Icon(Icons.Rounded.Tune, contentDescription = "EQ", modifier = Modifier.size(18.dp))
                        }
                        FilledTonalIconButton(onClick = onAddToPlaylist, modifier = Modifier.align(Alignment.BottomCenter).offset(y = 2.dp).size(44.dp), shape = CircleShape) {
                            Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, contentDescription = "В плейлист", modifier = Modifier.size(20.dp))
                        }
                        FilledIconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier.align(Alignment.BottomEnd).offset(x = (-24).dp, y = (-34).dp).size(44.dp),
                            shape = CircleShape,
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = if (isFavorite) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        ) { Icon(if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, contentDescription = "Избранное", modifier = Modifier.size(20.dp)) }
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = track.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, maxLines = 1, modifier = Modifier.basicMarquee())
                    Text(text = track.artist, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(4.dp))
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                        Text(
                            text = "${formatDuration(shownMs)} /${formatDuration(durationMs)}",
                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onSeekBy(-10_000L) }, modifier = Modifier.size(44.dp)) { Icon(Icons.Rounded.Replay10, contentDescription = "-10с", modifier = Modifier.size(24.dp)) }
                    FilledTonalIconButton(onClick = onPrevious, modifier = Modifier.size(width = 56.dp, height = 64.dp), shape = RoundedCornerShape(20.dp)) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = "Назад", modifier = Modifier.size(28.dp))
                    }
                    FilledIconButton(
                        onClick = onTogglePlayPause,
                        modifier = Modifier.size(82.dp),
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary)
                    ) { Icon(if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "Play", modifier = Modifier.size(36.dp)) }
                    FilledTonalIconButton(onClick = onNext, modifier = Modifier.size(width = 56.dp, height = 64.dp), shape = RoundedCornerShape(20.dp)) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = "Вперёд", modifier = Modifier.size(28.dp))
                    }
                    IconButton(onClick = { onSeekBy(10_000L) }, modifier = Modifier.size(44.dp)) { Icon(Icons.Rounded.Forward10, contentDescription = "+10с", modifier = Modifier.size(24.dp)) }
                }

                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalIconButton(
                        onClick = onToggleShuffle,
                        modifier = Modifier.size(46.dp),
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = if (shuffleEnabled) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh)
                    ) { Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle", modifier = Modifier.size(20.dp)) }
                    FilledTonalButton(
                        onClick = onToggleLyrics,
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(containerColor = if (showLyrics) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh)
                    ) {
                        Icon(Icons.Rounded.Lyrics, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Текст", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                    FilledTonalButton(
                        onClick = onOpenQueue,
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Очередь", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                    FilledTonalIconButton(
                        onClick = onCycleRepeatMode,
                        modifier = Modifier.size(46.dp),
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = if (isRepeatActive) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh)
                    ) { Icon(if (repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat, contentDescription = "Repeat", modifier = Modifier.size(20.dp)) }
                }
            }
        }

        NowPlayingStyle.MATERIAL_CLEAN -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 22.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = if (showLyrics) Arrangement.spacedBy(12.dp) else Arrangement.SpaceBetween
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    FilledTonalIconButton(onClick = onClose, modifier = Modifier.size(44.dp), shape = CircleShape) {
                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Свернуть", modifier = Modifier.size(24.dp))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f).padding(horizontal = 8.dp)) {
                        Text("Играет из папки", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(track.folderName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    FilledTonalIconButton(onClick = onOpenTools, modifier = Modifier.size(44.dp), shape = CircleShape) {
                        Icon(Icons.Rounded.MoreHoriz, contentDescription = "Меню", modifier = Modifier.size(22.dp))
                    }
                }

                if (showLyrics) {
                    lyricsOverlay(Modifier.weight(1f).fillMaxWidth())
                } else {
                    Box(
                        modifier = Modifier.size(276.dp).clip(cookieShape).background(MaterialTheme.colorScheme.surfaceContainerHighest),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.MusicNote, contentDescription = null, modifier = Modifier.size(72.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                        AsyncImage(model = coverRequest, contentDescription = track.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    }
                }

                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = track.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, maxLines = 1, modifier = Modifier.basicMarquee())
                            Text(text = track.artist, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Spacer(Modifier.width(12.dp))
                        FilledTonalIconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier.size(48.dp),
                            shape = CircleShape,
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = if (isFavorite) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        ) { Icon(if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, contentDescription = "Лайк", modifier = Modifier.size(22.dp)) }
                    }

                    SquigglyProgressBar(
                        progressProvider = seekProgressProvider,
                        isPlaying = isPlaying && isWavySeekbar,
                        isDragging = isDraggingSlider,
                        activeColor = MaterialTheme.colorScheme.primary,
                        inactiveColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        onSeekStart = onSeekStart,
                        onSeekChange = onSeekChange,
                        onSeekEnd = onSeekEnd
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(formatDuration(shownMs), style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(formatDuration(durationMs), style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalIconButton(
                        onClick = onPrevious,
                        modifier = Modifier.weight(1f).height(76.dp),
                        shape = RoundedCornerShape(26.dp),
                        colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
                    ) { Icon(Icons.Rounded.SkipPrevious, contentDescription = "Назад", modifier = Modifier.size(30.dp)) }
                    FilledIconButton(
                        onClick = onTogglePlayPause,
                        modifier = Modifier.weight(1.45f).height(82.dp),
                        shape = RoundedCornerShape(40.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary)
                    ) { Icon(if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "Play", modifier = Modifier.size(36.dp)) }
                    FilledTonalIconButton(
                        onClick = onNext,
                        modifier = Modifier.weight(1f).height(76.dp),
                        shape = RoundedCornerShape(26.dp),
                        colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
                    ) { Icon(Icons.Rounded.SkipNext, contentDescription = "Вперёд", modifier = Modifier.size(30.dp)) }
                }

                Surface(modifier = Modifier.padding(bottom = 8.dp), shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                    Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        FilledIconButton(
                            onClick = onToggleShuffle,
                            modifier = Modifier.size(44.dp),
                            shape = CircleShape,
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = if (shuffleEnabled) MaterialTheme.colorScheme.primary else Color.Transparent,
                                contentColor = if (shuffleEnabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) { Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle", modifier = Modifier.size(20.dp)) }
                        FilledIconButton(
                            onClick = onCycleRepeatMode,
                            modifier = Modifier.size(44.dp),
                            shape = CircleShape,
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = if (isRepeatActive) MaterialTheme.colorScheme.primary else Color.Transparent,
                                contentColor = if (isRepeatActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) { Icon(if (repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat, contentDescription = "Repeat", modifier = Modifier.size(20.dp)) }
                        FilledIconButton(
                            onClick = onToggleLyrics,
                            modifier = Modifier.size(44.dp),
                            shape = CircleShape,
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = if (showLyrics) MaterialTheme.colorScheme.primary else Color.Transparent,
                                contentColor = if (showLyrics) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) { Icon(Icons.Rounded.Lyrics, contentDescription = "Текст", modifier = Modifier.size(20.dp)) }
                        IconButton(onClick = onOpenQueue, modifier = Modifier.size(44.dp)) {
                            Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = "Очередь", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }

        NowPlayingStyle.VISUALIZER -> {
            val primaryColor = MaterialTheme.colorScheme.primary
            val inactiveBarColor = MaterialTheme.colorScheme.surfaceContainerHighest
            val barWeights = remember {
                listOf(0.26f, 0.54f, 0.88f, 0.64f, 0.96f, 0.72f, 0.44f, 0.82f, 0.58f, 0.90f, 0.66f, 0.48f, 0.76f, 0.34f)
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 22.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = if (showLyrics) Arrangement.spacedBy(12.dp) else Arrangement.SpaceBetween
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalIconButton(onClick = onClose, modifier = Modifier.size(44.dp), shape = CircleShape) {
                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Свернуть", modifier = Modifier.size(24.dp))
                    }
                    FilledTonalIconButton(onClick = onCycleMonetMode, modifier = Modifier.size(44.dp), shape = CircleShape) {
                        Icon(Icons.Rounded.Palette, contentDescription = "Палитра", modifier = Modifier.size(20.dp))
                    }
                }

                if (showLyrics) {
                    lyricsOverlay(Modifier.weight(1f).fillMaxWidth())
                } else {
                    Box(modifier = Modifier.fillMaxWidth().height(310.dp), contentAlignment = Alignment.Center) {
                        Canvas(
                            modifier = Modifier.fillMaxSize().pointerInput(Unit) {
                                detectTapGestures { offset ->
                                    onSeekStart((offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f))
                                    onSeekEnd()
                                }
                            }
                        ) {
                            val prog = seekProgressProvider().coerceIn(0f, 1f)
                            val count = barWeights.size
                            val barW = 7.dp.toPx()
                            val gap = (size.width - count * barW) / (count + 1)
                            val maxH = size.height * 0.92f
                            for (i in 0 until count) {
                                val x = gap + i * (barW + gap)
                                val dynamicPulse = if (isPlaying) 0.82f + 0.18f * sin(wavePhase + i * 0.85f) else 0.72f
                                val h = (maxH * barWeights[i] * dynamicPulse).coerceAtLeast(24.dp.toPx())
                                val frac = (i + 0.5f) / count.toFloat()
                                drawRoundRect(
                                    color = if (frac <= prog) primaryColor else inactiveBarColor,
                                    topLeft = Offset(x, (size.height - h) / 2f),
                                    size = Size(barW, h),
                                    cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier.size(174.dp).clip(cookieShape).background(MaterialTheme.colorScheme.surfaceContainerHighest),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.MusicNote, contentDescription = null, modifier = Modifier.size(56.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                            AsyncImage(model = coverRequest, contentDescription = track.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = track.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, maxLines = 1, modifier = Modifier.basicMarquee())
                    Text(
                        text = "${track.artist} • ${formatDuration(shownMs)} / ${formatDuration(durationMs)}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalIconButton(onClick = onPrevious, modifier = Modifier.size(66.dp), shape = CircleShape) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = "Назад", modifier = Modifier.size(28.dp))
                    }
                    FilledIconButton(
                        onClick = onTogglePlayPause,
                        modifier = Modifier.size(86.dp),
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary)
                    ) { Icon(if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "Play", modifier = Modifier.size(36.dp)) }
                    FilledTonalIconButton(onClick = onNext, modifier = Modifier.size(66.dp), shape = CircleShape) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = "Вперёд", modifier = Modifier.size(28.dp))
                    }
                }

                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalIconButton(
                        onClick = onToggleShuffle,
                        modifier = Modifier.size(48.dp),
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = if (shuffleEnabled) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh)
                    ) { Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle", modifier = Modifier.size(20.dp)) }

                    FilledTonalIconButton(
                        onClick = onToggleLyrics,
                        modifier = Modifier.size(48.dp),
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = if (showLyrics) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh)
                    ) { Icon(Icons.Rounded.Lyrics, contentDescription = "Текст", modifier = Modifier.size(20.dp)) }

                    FilledTonalIconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.size(52.dp),
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = if (isFavorite) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    ) { Icon(if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, contentDescription = "Лайк", modifier = Modifier.size(22.dp)) }

                    FilledTonalIconButton(
                        onClick = onOpenQueue,
                        modifier = Modifier.size(48.dp),
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                    ) { Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = "Очередь", modifier = Modifier.size(20.dp)) }

                    FilledTonalIconButton(
                        onClick = onCycleRepeatMode,
                        modifier = Modifier.size(48.dp),
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = if (isRepeatActive) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh)
                    ) { Icon(if (repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat, contentDescription = "Repeat", modifier = Modifier.size(20.dp)) }
                }
            }
        }

        NowPlayingStyle.THUMB_RAIL -> {
            val synced = lyricsState?.synced.orEmpty()
            val curLyricsPosMs = (positionMsProvider() + lyricOffsetMs).coerceAtLeast(0L)
            val activeCueIdx = remember(synced, curLyricsPosMs) {
                if (synced.isEmpty()) -1 else synced.indexOfLast { it.timeMs <= curLyricsPosMs }.coerceAtLeast(0)
            }
            val railLyricTriple = remember(synced, activeCueIdx, track.title, track.artist) {
                if (synced.isEmpty() || activeCueIdx < 0) {
                    Triple<LyricLine?, LyricLine?, LyricLine?>(null, null, null)
                } else {
                    Triple(
                        synced.getOrNull(activeCueIdx - 1),
                        synced.getOrNull(activeCueIdx),
                        synced.getOrNull(activeCueIdx + 1)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f).fillMaxHeight().padding(bottom = 8.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        FilledTonalIconButton(onClick = onClose, modifier = Modifier.size(44.dp), shape = CircleShape) {
                            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Свернуть", modifier = Modifier.size(24.dp))
                        }
                        FilledTonalIconButton(onClick = onCycleMonetMode, modifier = Modifier.size(42.dp), shape = CircleShape) {
                            Icon(Icons.Rounded.Palette, contentDescription = "Палитра", modifier = Modifier.size(19.dp))
                        }
                    }

                    if (showLyrics) {
                        lyricsOverlay(Modifier.weight(1f).fillMaxWidth().padding(vertical = 8.dp))
                    } else {
                        Box(
                            modifier = Modifier.fillMaxWidth().aspectRatio(1.06f).clip(cookieShape).background(MaterialTheme.colorScheme.surfaceContainerHighest),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.MusicNote, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                            AsyncImage(model = coverRequest, contentDescription = track.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(text = track.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, maxLines = 1, modifier = Modifier.basicMarquee())
                            Text(text = "${track.artist} • ${track.formatLabel} $sampleRateKhz", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            SquigglyProgressBar(
                                progressProvider = seekProgressProvider,
                                isPlaying = isPlaying && isWavySeekbar,
                                isDragging = isDraggingSlider,
                                activeColor = MaterialTheme.colorScheme.primary,
                                inactiveColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                onSeekStart = onSeekStart,
                                onSeekChange = onSeekChange,
                                onSeekEnd = onSeekEnd
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(formatDuration(shownMs), style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(formatDuration(durationMs), style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        // Приподнятая живая карточка «СЕЙЧАС В ТЕКСТЕ» с анимацией смены строк и подсветкой
                        val glowHighlight = MaterialTheme.colorScheme.primary.copy(alpha = if (isPlaying) 0.16f else 0.08f)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(148.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .clickable { onToggleLyrics() },
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, glowHighlight, Color.Transparent)
                                        )
                                    )
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "СЕЙЧАС В ТЕКСТЕ",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.Lyrics,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }

                                    AnimatedContent(
                                        targetState = activeCueIdx,
                                        modifier = Modifier.weight(1f).fillMaxWidth(),
                                        transitionSpec = {
                                            val ease = CubicBezierEasing(0.18f, 0.92f, 0.28f, 1.0f)
                                            (slideInVertically(tween(340, easing = ease)) { (it * 0.42f).toInt() } +
                                                fadeIn(SonoraMotion.emphasizedTween(260)) +
                                                scaleIn(initialScale = 0.96f, animationSpec = SonoraMotion.emphasizedTween(300)))
                                                .togetherWith(
                                                    slideOutVertically(tween(220, easing = FastOutSlowInEasing)) { (-it * 0.36f).toInt() } +
                                                        fadeOut(SonoraMotion.emphasizedTween(140))
                                                )
                                        },
                                        label = "thumbRailLyricRoll"
                                    ) { _ ->
                                        val (prevLine, curLine, nextLine) = railLyricTriple
                                        Column(
                                            modifier = Modifier.fillMaxSize(),
                                            verticalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterVertically)
                                        ) {
                                            if (curLine == null) {
                                                Text(
                                                    text = track.title,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "Нажмите, чтобы открыть полный текст",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1
                                                )
                                            } else {
                                                if (prevLine != null) {
                                                    Text(
                                                        text = prevLine.text,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.48f),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                                ) {
                                                    if (curLine.words.isNotEmpty()) {
                                                        ActiveKaraokeLyricText(
                                                            line = curLine,
                                                            isPlaying = isPlaying,
                                                            positionProvider = { (positionMsProvider() + lyricOffsetMs).coerceAtLeast(0L) },
                                                            litColor = MaterialTheme.colorScheme.primary,
                                                            unlitColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.42f),
                                                            fontSize = 15.sp,
                                                            lineHeight = 19.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            enableGlow = true
                                                        )
                                                    } else {
                                                        Text(
                                                            text = curLine.text,
                                                            style = MaterialTheme.typography.titleSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.primary,
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                                if (nextLine != null) {
                                                    Text(
                                                        text = nextLine.text,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.62f),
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

                Surface(
                    modifier = Modifier.width(64.dp).fillMaxHeight().padding(vertical = 8.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Column(
                        modifier = Modifier.fillMaxHeight().padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        FilledTonalIconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier.size(46.dp),
                            shape = CircleShape,
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = if (isFavorite) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                                contentColor = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        ) { Icon(if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, contentDescription = "Лайк", modifier = Modifier.size(20.dp)) }

                        FilledTonalIconButton(
                            onClick = onToggleShuffle,
                            modifier = Modifier.size(46.dp),
                            shape = CircleShape,
                            colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = if (shuffleEnabled) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainer)
                        ) { Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle", modifier = Modifier.size(20.dp)) }

                        FilledTonalIconButton(onClick = onPrevious, modifier = Modifier.size(46.dp), shape = CircleShape, colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Назад", modifier = Modifier.size(22.dp))
                        }

                        FilledIconButton(
                            onClick = onTogglePlayPause,
                            modifier = Modifier.size(width = 48.dp, height = 84.dp),
                            shape = CircleShape,
                            colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary)
                        ) { Icon(if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "Play", modifier = Modifier.size(28.dp)) }

                        FilledTonalIconButton(onClick = onNext, modifier = Modifier.size(46.dp), shape = CircleShape, colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = "Вперёд", modifier = Modifier.size(22.dp))
                        }

                        FilledTonalIconButton(
                            onClick = onCycleRepeatMode,
                            modifier = Modifier.size(46.dp),
                            shape = CircleShape,
                            colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = if (isRepeatActive) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainer)
                        ) { Icon(if (repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat, contentDescription = "Repeat", modifier = Modifier.size(20.dp)) }

                        FilledTonalIconButton(onClick = onOpenQueue, modifier = Modifier.size(46.dp), shape = CircleShape, colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                            Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = "Очередь", modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }

        NowPlayingStyle.APPLE_MUSIC -> {
            AppleMusicPlayerLayout(
                track = track,
                isPlaying = isPlaying,
                isFavorite = isFavorite,
                showLyrics = showLyrics,
                coverRequest = coverRequest,
                positionMsProvider = positionMsProvider,
                durationMs = durationMs,
                safeDuration = safeDuration,
                isDraggingSlider = isDraggingSlider,
                dragFraction = dragFraction,
                seekProgressProvider = seekProgressProvider,
                onTogglePlayPause = onTogglePlayPause,
                onPrevious = onPrevious,
                onNext = onNext,
                onSeekStart = onSeekStart,
                onSeekChange = onSeekChange,
                onSeekEnd = onSeekEnd,
                onToggleFavorite = onToggleFavorite,
                onToggleLyrics = onToggleLyrics,
                onOpenQueue = onOpenQueue,
                onOpenEq = onOpenEq,
                onOpenTools = onOpenTools,
                onNavigateToArtist = onNavigateToArtist,
                lyricsOverlay = lyricsOverlay
            )
        }

        else -> {
            val primaryColor = MaterialTheme.colorScheme.primary
            val inactiveWaveColor = MaterialTheme.colorScheme.surfaceContainerHighest
            val wfHeights = remember {
                listOf(0.28f, 0.44f, 0.62f, 0.38f, 0.78f, 0.92f, 0.55f, 0.84f, 0.68f, 0.42f, 0.74f, 0.88f, 0.50f, 0.34f, 0.66f, 0.82f, 0.58f, 0.46f, 0.76f, 0.64f, 0.38f, 0.70f, 0.86f, 0.52f, 0.40f, 0.60f, 0.48f, 0.30f)
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = if (showLyrics) Arrangement.spacedBy(12.dp) else Arrangement.SpaceBetween
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalIconButton(onClick = onClose, modifier = Modifier.size(44.dp), shape = CircleShape) {
                        Icon(Icons.Rounded.Close, contentDescription = "Закрыть", modifier = Modifier.size(20.dp))
                    }
                    Text("Сейчас играет", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    FilledTonalIconButton(onClick = onCycleMonetMode, modifier = Modifier.size(44.dp), shape = CircleShape) {
                        Icon(Icons.Rounded.Palette, contentDescription = "Палитра", modifier = Modifier.size(20.dp))
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(114.dp).clip(cookieShape).background(MaterialTheme.colorScheme.surfaceContainerHighest),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.MusicNote, contentDescription = null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                        AsyncImage(model = coverRequest, contentDescription = track.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(text = track.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, maxLines = 1, modifier = Modifier.basicMarquee())
                        Text(text = track.artist, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilledIconButton(
                                onClick = onToggleFavorite,
                                modifier = Modifier.size(42.dp),
                                shape = CircleShape,
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    contentColor = if (isFavorite) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            ) { Icon(if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, contentDescription = "Лайк", modifier = Modifier.size(19.dp)) }

                            FilledTonalIconButton(
                                onClick = onToggleLyrics,
                                modifier = Modifier.size(42.dp),
                                shape = CircleShape,
                                colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = if (showLyrics) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh)
                            ) { Icon(Icons.Rounded.Lyrics, contentDescription = "Текст", modifier = Modifier.size(19.dp)) }

                            FilledTonalIconButton(onClick = onOpenEq, modifier = Modifier.size(42.dp), shape = CircleShape, colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                                Icon(Icons.Rounded.Tune, contentDescription = "EQ", modifier = Modifier.size(19.dp))
                            }
                        }
                    }
                }

                if (showLyrics) {
                    lyricsOverlay(Modifier.weight(1f).fillMaxWidth())
                } else {
                    Surface(modifier = Modifier.fillMaxWidth().height(152.dp), shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
                        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.SpaceBetween) {
                            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                Canvas(
                                    modifier = Modifier.fillMaxSize()
                                        .pointerInput(Unit) {
                                            detectTapGestures { offset ->
                                                onSeekStart((offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f))
                                                onSeekEnd()
                                            }
                                        }
                                        .pointerInput(Unit) {
                                            detectHorizontalDragGestures(
                                                onDragStart = { onSeekStart((it.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)) },
                                                onHorizontalDrag = { ch, _ -> ch.consume(); onSeekChange((ch.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)) },
                                                onDragEnd = { onSeekEnd() }
                                            )
                                        }
                                ) {
                                    val prog = seekProgressProvider().coerceIn(0f, 1f)
                                    val count = wfHeights.size
                                    val barW = 4.dp.toPx()
                                    val gap = (size.width - count * barW) / (count + 1)
                                    val maxH = size.height * 0.72f
                                    for (i in 0 until count) {
                                        val x = gap + i * (barW + gap)
                                        val h = maxH * wfHeights[i]
                                        val frac = (i + 0.5f) / count.toFloat()
                                        drawRoundRect(
                                            color = if (frac <= prog) primaryColor else inactiveWaveColor,
                                            topLeft = Offset(x, (size.height - h) / 2f + 6.dp.toPx()),
                                            size = Size(barW, h),
                                            cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                                        )
                                    }
                                    val cursorX = size.width * prog
                                    drawLine(color = primaryColor, start = Offset(cursorX, 16.dp.toPx()), end = Offset(cursorX, size.height), strokeWidth = 2.5.dp.toPx(), cap = StrokeCap.Round)
                                }
                                Surface(modifier = Modifier.align(Alignment.TopCenter), shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                                    Text(
                                        text = formatDuration(shownMs),
                                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("00:00", style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(formatDuration(durationMs), style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
                        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("ТРАКТ СИГНАЛА", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                    Surface(modifier = Modifier.size(44.dp), shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                                        Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(20.dp)) }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(track.formatLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    Text("${track.bitrateKbps} kbps", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                HorizontalDivider(modifier = Modifier.width(20.dp), color = MaterialTheme.colorScheme.outlineVariant)
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                    Surface(modifier = Modifier.size(44.dp), shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHighest) {
                                        Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp)) }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text("Декодер", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    Text(sampleRateKhz, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                HorizontalDivider(modifier = Modifier.width(20.dp), color = MaterialTheme.colorScheme.outlineVariant)
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                    Surface(modifier = Modifier.size(44.dp), shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHighest) {
                                        Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Album, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp)) }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(outputDeviceLabel.first, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(outputDeviceLabel.second, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalIconButton(
                        onClick = onPrevious,
                        modifier = Modifier.weight(1f).height(72.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
                    ) { Icon(Icons.Rounded.SkipPrevious, contentDescription = "Назад", modifier = Modifier.size(28.dp)) }

                    FilledIconButton(
                        onClick = onTogglePlayPause,
                        modifier = Modifier.weight(1.25f).height(76.dp),
                        shape = RoundedCornerShape(26.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary)
                    ) { Icon(if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "Play", modifier = Modifier.size(34.dp)) }

                    FilledTonalIconButton(
                        onClick = onNext,
                        modifier = Modifier.weight(1f).height(72.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
                    ) { Icon(Icons.Rounded.SkipNext, contentDescription = "Вперёд", modifier = Modifier.size(28.dp)) }
                }

                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalIconButton(
                        onClick = onToggleShuffle,
                        modifier = Modifier.size(48.dp),
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = if (shuffleEnabled) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh)
                    ) { Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle", modifier = Modifier.size(20.dp)) }

                    Surface(
                        modifier = Modifier.weight(1f).height(48.dp).clip(CircleShape).combinedClickable(onClick = onOpenQueue, onLongClick = onOpenSleepTimer),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "Далее • ${currentQueueIdx + 1} из ${safeQueue.size}", style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"), color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                Text(text = track.folderName, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }

                    FilledTonalIconButton(
                        onClick = onCycleRepeatMode,
                        modifier = Modifier.size(48.dp),
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = if (isRepeatActive) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh)
                    ) { Icon(if (repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat, contentDescription = "Repeat", modifier = Modifier.size(20.dp)) }
                }
            }
        }
    }
}

@Composable
private fun AppleMusicPlayerLayout(
    track: LocalTrack,
    isPlaying: Boolean,
    isFavorite: Boolean,
    showLyrics: Boolean,
    coverRequest: ImageRequest,
    positionMsProvider: () -> Long,
    durationMs: Long,
    safeDuration: Long,
    isDraggingSlider: Boolean,
    dragFraction: Float,
    seekProgressProvider: () -> Float,
    onTogglePlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeekStart: (Float) -> Unit,
    onSeekChange: (Float) -> Unit,
    onSeekEnd: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleLyrics: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenEq: () -> Unit,
    onOpenTools: () -> Unit,
    onNavigateToArtist: (String) -> Unit = {},
    lyricsOverlay: @Composable (Modifier) -> Unit
) {
    val context = LocalContext.current
    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }
    val maxVol = remember(audioManager) {
        (audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15).coerceAtLeast(1)
    }
    var volumeFrac by remember(audioManager) {
        val cur = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: (maxVol / 2)
        mutableFloatStateOf((cur.toFloat() / maxVol.toFloat()).coerceIn(0f, 1f))
    }

    val shownMs by remember(safeDuration, isDraggingSlider, dragFraction) {
        derivedStateOf {
            if (isDraggingSlider) (safeDuration * dragFraction).toLong()
            else (positionMsProvider() / 1000L) * 1000L
        }
    }

    val artScale by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.88f,
        animationSpec = spring(dampingRatio = 0.88f, stiffness = 251f),
        label = "appleMusicArtScale"
    )

    val qualityBadgeText = remember(track.formatLabel, track.bitrateKbps, track.sampleRateHz) {
        val sr = when {
            track.sampleRateHz >= 1_000_000 -> String.format(Locale.US, "%.1f MHz", track.sampleRateHz / 1_000_000.0)
            track.sampleRateHz % 1000 == 0 -> "${track.sampleRateHz / 1000} kHz"
            else -> String.format(Locale.US, "%.1f kHz", track.sampleRateHz / 1000.0)
        }
        val prefix = when {
            track.formatLabel in setOf("DSF", "DFF") -> "DSD"
            track.sampleRateHz > 48000 && track.formatLabel in setOf("FLAC", "WAV", "ALAC") -> "Hi-Res ${track.formatLabel}"
            else -> track.formatLabel
        }
        if (track.bitrateKbps > 0) "$prefix • ${track.bitrateKbps} kbps • $sr" else "$prefix • $sr"
    }

    val primaryText = MaterialTheme.colorScheme.onBackground
    val secondaryText = MaterialTheme.colorScheme.onSurfaceVariant
    val pillBg = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)

    Box(modifier = Modifier.fillMaxSize()) {
        // Атмосферное размытие обложки как в Apple Music
        AsyncImage(
            model = coverRequest,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = 0.34f }
                .let { if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) it.blur(76.dp) else it }
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to MaterialTheme.colorScheme.background.copy(alpha = 0.62f),
                        0.55f to MaterialTheme.colorScheme.background.copy(alpha = 0.80f),
                        1.0f to MaterialTheme.colorScheme.background.copy(alpha = 0.94f)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 26.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = if (showLyrics) Arrangement.spacedBy(14.dp) else Arrangement.SpaceBetween
        ) {
            // Верхняя iOS-пилюля для свайпа вниз
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .width(38.dp)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(primaryText.copy(alpha = 0.28f))
            )

            // Обложка или окно лирики
            if (showLyrics) {
                lyricsOverlay(Modifier.weight(1f).fillMaxWidth())
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .graphicsLayer {
                            scaleX = artScale
                            scaleY = artScale
                        }
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        modifier = Modifier.size(76.dp),
                        tint = secondaryText.copy(alpha = 0.4f)
                    )
                    AsyncImage(
                        model = coverRequest,
                        contentDescription = track.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Блок названия, кнопок и прямой шкалы прогресса
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = track.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = primaryText,
                            maxLines = 1,
                            modifier = Modifier.basicMarquee()
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = track.artist,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Normal,
                            color = secondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onNavigateToArtist(track.artist) }
                        )
                    }

                    Spacer(Modifier.width(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(pillBg)
                                .clickable { onToggleFavorite() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "Избранное",
                                tint = if (isFavorite) MaterialTheme.colorScheme.primary else primaryText,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(pillBg)
                                .clickable { onOpenTools() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreHoriz,
                                contentDescription = "Ещё",
                                tint = primaryText,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }

                // Прямой гладкий прогресс-бар в стиле Apple Music
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val barHeight by animateFloatAsState(
                        targetValue = if (isDraggingSlider) 7f else 4f,
                        animationSpec = SonoraMotion.emphasizedTween(180),
                        label = "amSeekBarH"
                    )
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(18.dp)
                            .pointerInput(Unit) {
                                detectTapGestures { offset ->
                                    onSeekStart((offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f))
                                    onSeekEnd()
                                }
                            }
                            .pointerInput(Unit) {
                                detectHorizontalDragGestures(
                                    onDragStart = { onSeekStart((it.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)) },
                                    onHorizontalDrag = { ch, _ ->
                                        ch.consume()
                                        onSeekChange((ch.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f))
                                    },
                                    onDragEnd = { onSeekEnd() }
                                )
                            }
                    ) {
                        val prog = seekProgressProvider().coerceIn(0f, 1f)
                        val hPx = barHeight.dp.toPx()
                        val topY = (size.height - hPx) / 2f
                        val r = CornerRadius(hPx / 2f, hPx / 2f)
                        drawRoundRect(
                            color = primaryText.copy(alpha = 0.18f),
                            topLeft = Offset(0f, topY),
                            size = Size(size.width, hPx),
                            cornerRadius = r
                        )
                        if (prog > 0.001f) {
                            drawRoundRect(
                                color = primaryText.copy(alpha = if (isDraggingSlider) 0.95f else 0.72f),
                                topLeft = Offset(0f, topY),
                                size = Size(size.width * prog, hPx),
                                cornerRadius = r
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatDuration(shownMs),
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = secondaryText
                        )

                        Surface(
                            modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable { onOpenEq() },
                            shape = RoundedCornerShape(6.dp),
                            color = pillBg
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.GraphicEq,
                                    contentDescription = null,
                                    tint = secondaryText,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = qualityBadgeText,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = secondaryText
                                )
                            }
                        }

                        val remMs = (durationMs - shownMs).coerceAtLeast(0L)
                        Text(
                            text = "-${formatDuration(remMs)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = secondaryText
                        )
                    }
                }
            }

            // Крупный чистый транспорт без подложек
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onPrevious, modifier = Modifier.size(56.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Назад",
                        tint = primaryText,
                        modifier = Modifier.size(40.dp)
                    )
                }

                IconButton(onClick = onTogglePlayPause, modifier = Modifier.size(72.dp)) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Play",
                        tint = primaryText,
                        modifier = Modifier.size(54.dp)
                    )
                }

                IconButton(onClick = onNext, modifier = Modifier.size(56.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Вперёд",
                        tint = primaryText,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }

            // Регулятор системной громкости в стиле iOS
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Remove,
                    contentDescription = "Тише",
                    tint = secondaryText,
                    modifier = Modifier
                        .size(18.dp)
                        .clickable {
                            val next = (volumeFrac - 1f / maxVol).coerceIn(0f, 1f)
                            volumeFrac = next
                            audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, (next * maxVol).roundToInt(), 0)
                        }
                )

                Canvas(
                    modifier = Modifier
                        .weight(1f)
                        .height(20.dp)
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                val f = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                volumeFrac = f
                                audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, (f * maxVol).roundToInt(), 0)
                            }
                        }
                        .pointerInput(Unit) {
                            detectHorizontalDragGestures { ch, _ ->
                                ch.consume()
                                val f = (ch.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                volumeFrac = f
                                audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, (f * maxVol).roundToInt(), 0)
                            }
                        }
                ) {
                    val hPx = 4.dp.toPx()
                    val topY = (size.height - hPx) / 2f
                    val r = CornerRadius(hPx / 2f, hPx / 2f)
                    drawRoundRect(
                        color = primaryText.copy(alpha = 0.18f),
                        topLeft = Offset(0f, topY),
                        size = Size(size.width, hPx),
                        cornerRadius = r
                    )
                    if (volumeFrac > 0.001f) {
                        drawRoundRect(
                            color = primaryText.copy(alpha = 0.72f),
                            topLeft = Offset(0f, topY),
                            size = Size(size.width * volumeFrac, hPx),
                            cornerRadius = r
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Громче",
                    tint = secondaryText,
                    modifier = Modifier
                        .size(18.dp)
                        .clickable {
                            val next = (volumeFrac + 1f / maxVol).coerceIn(0f, 1f)
                            volumeFrac = next
                            audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, (next * maxVol).roundToInt(), 0)
                        }
                )
            }

            // Нижний ряд из 3 минималистичных кнопок (Текст, Эквалайзер, Очередь)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (showLyrics) primaryText.copy(alpha = 0.18f) else Color.Transparent)
                        .clickable { onToggleLyrics() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lyrics,
                        contentDescription = "Текст",
                        tint = if (showLyrics) primaryText else secondaryText,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onOpenEq() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Эквалайзер",
                        tint = secondaryText,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onOpenQueue() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                        contentDescription = "Очередь",
                        tint = secondaryText,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }
        }
    }
}
