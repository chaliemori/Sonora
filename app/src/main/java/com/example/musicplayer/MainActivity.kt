package com.example.musicplayer

import android.Manifest
import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import coil.Coil
import coil.ImageLoader
import com.example.musicplayer.audio.PlaybackService
import com.example.musicplayer.data.LocalMusicScanner
import com.example.musicplayer.data.LocalTrack
import com.example.musicplayer.data.UserPlaylist
import com.example.musicplayer.ui.components.AudioCoverFetcher
import com.example.musicplayer.ui.components.SonoraMotion
import com.example.musicplayer.ui.components.sonoraPressScale
import com.example.musicplayer.ui.screens.LibraryScreen
import com.example.musicplayer.ui.screens.NowPlayingScreen
import com.example.musicplayer.ui.theme.LyricsStyle
import com.example.musicplayer.ui.theme.MonetMode
import com.example.musicplayer.ui.theme.MusicPlayerTheme
import com.example.musicplayer.ui.theme.NowPlayingStyle
import com.example.musicplayer.ui.theme.PaletteStyle
import com.example.musicplayer.ui.theme.extractDominantColorFromBitmap
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class MainActivity : ComponentActivity() {

    private var externalOpenUri by mutableStateOf<Uri?>(null)
    private var externalSharedUris by mutableStateOf<List<Uri>>(emptyList())

    private fun extractExternalAudioUri(intent: Intent?): Uri? {
        if (intent?.action != Intent.ACTION_VIEW) return null
        return intent.data ?: intent.clipData?.getItemAt(0)?.uri
    }

    @Suppress("DEPRECATION")
    private fun extractSharedAudioUris(intent: Intent?): List<Uri> {
        if (intent == null) return emptyList()
        val result = mutableListOf<Uri>()
        when (intent.action) {
            Intent.ACTION_SEND -> {
                (intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM))?.let { result.add(it) }
            }
            Intent.ACTION_SEND_MULTIPLE -> {
                val list = intent.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM)
                if (list != null) result.addAll(list)
            }
        }
        intent.clipData?.let { clip ->
            for (i in 0 until clip.itemCount) {
                clip.getItemAt(i)?.uri?.let { result.add(it) }
            }
        }
        return result.distinctBy { it.toString() }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractExternalAudioUri(intent)?.let { uri ->
            externalOpenUri = uri
        }
        extractSharedAudioUris(intent).let { shared ->
            if (shared.isNotEmpty()) externalSharedUris = externalSharedUris + shared
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        com.example.musicplayer.audio.ParametricEqController.ensureLoaded(applicationContext)
        com.example.musicplayer.data.LibraryFilterPrefs.ensureLoaded(applicationContext)
        externalOpenUri = extractExternalAudioUri(intent)
        externalSharedUris = extractSharedAudioUris(intent)

        val customImageLoader = ImageLoader.Builder(applicationContext)
            .components {
                add(AudioCoverFetcher.Factory(applicationContext))
            }
            .crossfade(false)
            .build()
        Coil.setImageLoader(customImageLoader)

        setContent {
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            val systemDark = isSystemInDarkTheme()
            val prefs = remember {
                context.getSharedPreferences("music_player_prefs", Context.MODE_PRIVATE)
            }

            var darkTheme by remember {
                mutableStateOf(
                    if (prefs.contains("dark_theme")) {
                        prefs.getBoolean("dark_theme", systemDark)
                    } else {
                        systemDark
                    }
                )
            }
            var amoledTheme by remember {
                mutableStateOf(prefs.getBoolean("amoled_theme", false))
            }
            var landscapeNavOnRight by remember {
                mutableStateOf(prefs.getBoolean("landscape_nav_right", true))
            }
            var monetMode by remember {
                mutableStateOf(
                    prefs.getString("monet_mode", null)?.let { saved ->
                        MonetMode.entries.firstOrNull { it.name == saved }
                    } ?: MonetMode.COVER_AUTO
                )
            }
            var paletteStyle by remember {
                mutableStateOf(
                    prefs.getString("palette_style", null)?.let { saved ->
                        PaletteStyle.entries.firstOrNull { it.name == saved }
                    } ?: PaletteStyle.TONAL_SPOT
                )
            }
            var customSeedColor by remember {
                mutableStateOf(
                    Color(prefs.getInt("custom_seed_argb", Color(0xFF6750A4).toArgb()))
                )
            }

            val initialCachedTracks = remember { loadCachedTracksFromDisk(context) }
            var tracks by remember { mutableStateOf(initialCachedTracks) }
            var activeQueue by remember { mutableStateOf(initialCachedTracks) }
            var isScanning by remember { mutableStateOf(false) }
            var scannedFilesCount by remember { mutableIntStateOf(initialCachedTracks.size) }
            var scanStatusText by remember {
                mutableStateOf(
                    if (initialCachedTracks.isNotEmpty()) {
                        "Загружено из кэша (${initialCachedTracks.size} треков)"
                    } else {
                        "Ожидание запуска сканирования"
                    }
                )
            }
            var scanJob by remember { mutableStateOf<Job?>(null) }
            var currentTrack by remember { mutableStateOf<LocalTrack?>(null) }
            var isNowPlayingOpen by remember { mutableStateOf(false) }

            var selectedFolderUris by remember {
                mutableStateOf(
                    prefs.getStringSet("folder_uris", emptySet())
                        ?.map { Uri.parse(it) }
                        ?.sortedBy { it.toString() }
                        ?: emptyList()
                )
            }

            var importedUris by remember {
                mutableStateOf(
                    prefs.getStringSet("imported_uris", emptySet())
                        ?.map { Uri.parse(it) }
                        ?.sortedBy { it.toString() }
                        ?: emptyList()
                )
            }

            var favoriteIds by remember {
                mutableStateOf(
                    prefs.getStringSet("favorite_ids", emptySet())
                        ?.mapNotNull { it.toLongOrNull() }
                        ?.toSet()
                        ?: emptySet()
                )
            }

            DisposableEffect(prefs) {
                val listener = SharedPreferences.OnSharedPreferenceChangeListener { sp, key ->
                    if (key == "favorite_ids") {
                        favoriteIds = sp.getStringSet("favorite_ids", emptySet())
                            ?.mapNotNull { it.toLongOrNull() }
                            ?.toSet()
                            ?: emptySet()
                    }
                }
                prefs.registerOnSharedPreferenceChangeListener(listener)
                onDispose {
                    prefs.unregisterOnSharedPreferenceChangeListener(listener)
                }
            }

            var playlists by remember {
                mutableStateOf(loadPlaylistsFromPrefs(prefs.getString("playlists_json", null)))
            }

            var showCreatePlaylistDialog by remember { mutableStateOf(false) }
            var newPlaylistName by remember { mutableStateOf("") }
            var renamingPlaylist by remember { mutableStateOf<UserPlaylist?>(null) }
            var renameText by remember { mutableStateOf("") }
            var showAddToPlaylistDialog by remember { mutableStateOf(false) }
            var playlistTargetTrack by remember { mutableStateOf<LocalTrack?>(null) }
            var sleepTimerRemainingSec by remember { mutableStateOf<Int?>(null) }
            var sleepUntilTrackEnd by remember { mutableStateOf(false) }
            var sleepFadeOut by remember { mutableStateOf(prefs.getBoolean("sleep_fade_out", true)) }
            var playbackSpeed by remember {
                mutableStateOf(prefs.getFloat("playback_speed", 1.0f).coerceIn(0.5f, 2.0f))
            }
            var playbackPitch by remember {
                mutableStateOf(prefs.getFloat("playback_pitch", 1.0f).coerceIn(0.5f, 1.5f))
            }
            var loopStartMs by remember { mutableStateOf<Long?>(null) }
            var loopEndMs by remember { mutableStateOf<Long?>(null) }
            var libraryNavTarget by remember { mutableStateOf<Pair<String, String>?>(null) }

            var isPlaying by remember { mutableStateOf(false) }
            var positionMs by remember { mutableLongStateOf(0L) }
            var durationMs by remember { mutableLongStateOf(0L) }
            // Покадровый тик: инвалидирует только перерисовку прогресс-баров (чтение
            // в draw-скоупе), без рекомпозиции всего экрана. Прогресс идёт плавно по часам плеера.
            var frameTick by remember { mutableIntStateOf(0) }
            // Тик живёт только пока играет трек. Раньше он крутился вечно: на паузе
            // приложение 120 раз в секунду инвалидировало весь экран — нагрев, троттлинг
            // и ни одного свободного vsync для анимаций. Прогресс-барам тик на паузе
            // не нужен, позиция берётся из контроллера отдельным состоянием.
            LaunchedEffect(isPlaying) {
                while (isPlaying) {
                    androidx.compose.runtime.withFrameNanos { frameTick++ }
                }
            }
            var shuffleEnabled by remember { mutableStateOf(prefs.getBoolean("shuffle_enabled", false)) }
            var repeatMode by remember {
                mutableIntStateOf(
                    prefs.getInt("repeat_mode_int", Player.REPEAT_MODE_OFF)
                )
            }
            var controller by remember { mutableStateOf<MediaController?>(null) }
            var coverBitmap by remember { mutableStateOf<Bitmap?>(null) }

            var hideDuplicates by remember {
                mutableStateOf(prefs.getBoolean("hide_duplicates", true))
            }
            var ignoreJunkFolders by remember {
                mutableStateOf(prefs.getBoolean("ignore_junk_folders", true))
            }
            var autoRefreshLibrary by remember {
                mutableStateOf(prefs.getBoolean("auto_refresh_library", true))
            }
            var minDurationSec by remember {
                mutableIntStateOf(prefs.getInt("min_duration_sec", 15))
            }
            var playerStyle by remember {
                mutableStateOf(
                    prefs.getString("player_style", null)?.let { saved ->
                        NowPlayingStyle.entries.firstOrNull { it.name == saved }
                    } ?: NowPlayingStyle.CARD
                )
            }
            var coverShapeStyle by remember {
                mutableStateOf(
                    prefs.getString("cover_shape_style", null)?.let { saved ->
                        com.example.musicplayer.ui.theme.CoverShapeStyle.entries.firstOrNull { it.name == saved }
                    } ?: com.example.musicplayer.ui.theme.CoverShapeStyle.COOKIE_12
                )
            }
            var lyricsStyle by remember {
                mutableStateOf(
                    prefs.getString("lyrics_style", null)?.let { saved ->
                        LyricsStyle.entries.firstOrNull { it.name == saved }
                    } ?: LyricsStyle.APPLE_MUSIC
                )
            }
            var crossfadeSec by remember {
                mutableIntStateOf(prefs.getInt("crossfade_sec", 0).coerceIn(0, 12))
            }
            var lastScanFinishedAtMs by remember { mutableLongStateOf(0L) }
            var mediaStoreDirty by remember { mutableStateOf(false) }
            var pendingDeleteTrack by remember { mutableStateOf<LocalTrack?>(null) }
            val lifecycleOwner = LocalLifecycleOwner.current

            fun savePlayerStylePref(style: NowPlayingStyle) {
                playerStyle = style
                prefs.edit().putString("player_style", style.name).commit()
            }

            fun saveLyricsStylePref(style: LyricsStyle) {
                lyricsStyle = style
                prefs.edit().putString("lyrics_style", style.name).commit()
            }

            fun saveCrossfadePref(sec: Int) {
                crossfadeSec = sec
                prefs.edit().putInt("crossfade_sec", sec).commit()
            }

            fun saveThemePref(isDark: Boolean) {
                darkTheme = isDark
                prefs.edit().putBoolean("dark_theme", isDark).commit()
            }

            fun saveAmoledPref(isAmoled: Boolean) {
                amoledTheme = isAmoled
                prefs.edit().putBoolean("amoled_theme", isAmoled).commit()
            }

            fun saveLandscapeNavRightPref(onRight: Boolean) {
                landscapeNavOnRight = onRight
                prefs.edit().putBoolean("landscape_nav_right", onRight).commit()
            }

            fun saveMonetPref(mode: MonetMode) {
                monetMode = mode
                prefs.edit().putString("monet_mode", mode.name).commit()
            }

            fun savePaletteStylePref(style: PaletteStyle) {
                paletteStyle = style
                prefs.edit().putString("palette_style", style.name).commit()
            }

            fun saveCustomColorPref(color: Color) {
                customSeedColor = color
                prefs.edit().putInt("custom_seed_argb", color.toArgb()).commit()
            }

            fun saveFolders(updated: List<Uri>) {
                val distinct = updated.distinctBy { it.toString() }
                selectedFolderUris = distinct
                prefs.edit().putStringSet("folder_uris", distinct.map { it.toString() }.toSet()).commit()
            }

            fun saveImportedUris(updated: List<Uri>) {
                val distinct = updated.distinctBy { it.toString() }
                importedUris = distinct
                prefs.edit().putStringSet("imported_uris", distinct.map { it.toString() }.toSet()).commit()
            }

            fun saveFavorites(updated: Set<Long>) {
                favoriteIds = updated
                prefs.edit().putStringSet("favorite_ids", updated.map { it.toString() }.toSet()).commit()
            }

            fun savePlaylists(updated: List<UserPlaylist>) {
                playlists = updated
                prefs.edit().putString("playlists_json", encodePlaylistsToJson(updated)).commit()
            }

            val scanner = remember { LocalMusicScanner(context) }

            fun savePlaybackState(
                track: LocalTrack? = currentTrack,
                posMs: Long = controller?.currentPosition?.coerceAtLeast(0L) ?: positionMs,
                queue: List<LocalTrack> = activeQueue
            ) {
                val tId = track?.id ?: -1L
                val qIds = queue.take(500).joinToString(",") { it.id.toString() }
                prefs.edit()
                    .putLong("last_track_id", tId)
                    .putLong("last_position_ms", posMs.coerceAtLeast(0L))
                    .putString("last_queue_ids", qIds)
                    .apply()
            }

            fun triggerScan(
                folders: List<Uri> = selectedFolderUris,
                forceClearCovers: Boolean = false,
                durSec: Int = minDurationSec,
                dedup: Boolean = hideDuplicates,
                ignoreJunk: Boolean = ignoreJunkFolders
            ) {
                scanJob?.cancel()
                scanJob = scope.launch {
                    isScanning = true
                    scannedFilesCount = 0
                    scanStatusText = "Запуск сканирования..."
                    try {
                        val result = withTimeoutOrNull(35_000L) {
                            if (forceClearCovers) {
                                scanner.clearCoverCache()
                            }
                            scanner.scanTracks(
                                folderUris = folders,
                                minDurationMs = durSec * 1000L,
                                hideDuplicates = dedup,
                                ignoreJunkFolders = ignoreJunk,
                                importedUris = importedUris
                            ) { count, msg ->
                                scannedFilesCount = count
                                scanStatusText = msg
                            }
                        }
                        if (result != null) {
                            tracks = result.tracks
                            if (activeQueue.isEmpty() && (controller?.mediaItemCount ?: 0) == 0) {
                                activeQueue = result.tracks
                            }
                            scannedFilesCount = result.scannedFilesCount
                            scanStatusText = result.statusText
                            val activeId = currentTrack?.id
                            if (activeId != null) {
                                tracks.firstOrNull { it.id == activeId }?.let { refreshed ->
                                    currentTrack = refreshed
                                }
                            }
                            withContext(Dispatchers.IO) {
                                saveCachedTracksToDisk(context, result.tracks)
                            }
                        } else {
                            scanStatusText = "Таймаут сканирования (проверено $scannedFilesCount файлов)"
                        }
                    } catch (e: Exception) {
                        scanStatusText = "Сбой: ${e.message ?: "ошибка"}"
                    } finally {
                        isScanning = false
                        mediaStoreDirty = false
                        lastScanFinishedAtMs = System.currentTimeMillis()
                    }
                }
            }

            fun importUris(newUris: List<Uri>) {
                val fresh = newUris.filter { candidate ->
                    importedUris.none { it.toString() == candidate.toString() } &&
                        tracks.none { it.contentUri.toString() == candidate.toString() }
                }
                if (fresh.isEmpty()) {
                    Toast.makeText(context, "Эти файлы уже в библиотеке", Toast.LENGTH_SHORT).show()
                    return
                }
                fresh.forEach { uri ->
                    try {
                        context.contentResolver.takePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )
                    } catch (_: Exception) {
                    }
                }
                saveImportedUris(importedUris + fresh)
                triggerScan(folders = selectedFolderUris, forceClearCovers = false)
            }

            fun saveHideDuplicatesPref(enabled: Boolean) {
                hideDuplicates = enabled
                prefs.edit().putBoolean("hide_duplicates", enabled).commit()
                triggerScan(dedup = enabled)
            }

            fun saveIgnoreJunkFoldersPref(enabled: Boolean) {
                ignoreJunkFolders = enabled
                prefs.edit().putBoolean("ignore_junk_folders", enabled).commit()
                triggerScan(ignoreJunk = enabled)
            }

            fun saveAutoRefreshLibraryPref(enabled: Boolean) {
                autoRefreshLibrary = enabled
                prefs.edit().putBoolean("auto_refresh_library", enabled).commit()
            }

            fun saveMinDurationSecPref(sec: Int) {
                minDurationSec = sec
                prefs.edit().putInt("min_duration_sec", sec).commit()
                triggerScan(durSec = sec)
            }

            val folderPickerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocumentTree()
            ) { treeUri ->
                if (treeUri != null) {
                    try {
                        context.contentResolver.takePersistableUriPermission(
                            treeUri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )
                    } catch (_: Exception) {
                    }
                    val updated = (selectedFolderUris + treeUri).distinctBy { it.toString() }
                    saveFolders(updated)
                    triggerScan(folders = updated, forceClearCovers = false)
                }
            }

            fun buildMediaItem(track: LocalTrack): MediaItem {
                return MediaItem.Builder()
                    .setMediaId(track.id.toString())
                    .setUri(track.contentUri)
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle(track.title)
                            .setArtist(track.artist)
                            .setAlbumTitle(track.album)
                            .setArtworkUri(track.artworkUri ?: track.contentUri)
                            .build()
                    )
                    .build()
            }

            fun cleanupDeletedTrack(target: LocalTrack) {
                val updatedTracks = tracks.filterNot { it.id == target.id && it.contentUri == target.contentUri }
                tracks = updatedTracks
                if (target.id in favoriteIds) {
                    saveFavorites(favoriteIds - target.id)
                }
                if (playlists.any { target.id in it.trackIds }) {
                    savePlaylists(playlists.map { it.copy(trackIds = it.trackIds - target.id) })
                }
                val mc = controller
                val removeIndices = activeQueue.mapIndexedNotNull { idx, item ->
                    if (item.id == target.id && item.contentUri == target.contentUri) idx else null
                }.sortedDescending()
                removeIndices.forEach { idx ->
                    if (mc != null && idx in 0 until mc.mediaItemCount) {
                        mc.removeMediaItem(idx)
                    }
                }
                val newQueue = activeQueue.filterNot { it.id == target.id && it.contentUri == target.contentUri }
                activeQueue = newQueue
                if (currentTrack?.id == target.id && currentTrack?.contentUri == target.contentUri) {
                    val activeId = mc?.currentMediaItem?.mediaId?.toLongOrNull()
                    currentTrack = activeId?.let { id -> newQueue.firstOrNull { it.id == id } }
                        ?: newQueue.firstOrNull()
                    if (currentTrack == null) {
                        isPlaying = false
                        positionMs = 0L
                        durationMs = 0L
                    }
                }
                scope.launch(Dispatchers.IO) {
                    saveCachedTracksToDisk(context, updatedTracks)
                }
                Toast.makeText(context, "Файл удалён", Toast.LENGTH_SHORT).show()
            }

            val importFilesLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenMultipleDocuments()
            ) { picked ->
                if (picked.isNotEmpty()) importUris(picked)
            }

            val deleteLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartIntentSenderForResult()
            ) { result ->
                val target = pendingDeleteTrack
                pendingDeleteTrack = null
                if (result.resultCode == Activity.RESULT_OK && target != null) {
                    cleanupDeletedTrack(target)
                }
            }

            val audioPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Manifest.permission.READ_MEDIA_AUDIO
            } else {
                Manifest.permission.READ_EXTERNAL_STORAGE
            }

            val permissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { granted ->
                if (granted && tracks.isEmpty()) {
                    triggerScan(folders = selectedFolderUris, forceClearCovers = false)
                }
            }

            LaunchedEffect(Unit) {
                val hasPerm = ContextCompat.checkSelfPermission(context, audioPermission) ==
                    PackageManager.PERMISSION_GRANTED
                if (!hasPerm && selectedFolderUris.isEmpty()) {
                    permissionLauncher.launch(audioPermission)
                } else if (tracks.isEmpty()) {
                    triggerScan(folders = selectedFolderUris, forceClearCovers = false)
                }
            }

            DisposableEffect(autoRefreshLibrary) {
                if (!autoRefreshLibrary) {
                    onDispose { }
                } else {
                    val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
                        override fun onChange(selfChange: Boolean) {
                            mediaStoreDirty = true
                        }
                    }
                    try {
                        context.contentResolver.registerContentObserver(
                            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                            true,
                            observer
                        )
                    } catch (_: Exception) {
                    }
                    onDispose {
                        try {
                            context.contentResolver.unregisterContentObserver(observer)
                        } catch (_: Exception) {
                        }
                    }
                }
            }

            LaunchedEffect(mediaStoreDirty, autoRefreshLibrary, isScanning) {
                if (mediaStoreDirty && autoRefreshLibrary && !isScanning) {
                    delay(1800L)
                    val hasPerm = ContextCompat.checkSelfPermission(context, audioPermission) ==
                        PackageManager.PERMISSION_GRANTED
                    if (mediaStoreDirty && autoRefreshLibrary && !isScanning && (hasPerm || selectedFolderUris.isNotEmpty())) {
                        triggerScan(folders = selectedFolderUris, forceClearCovers = false)
                    }
                }
            }

            DisposableEffect(lifecycleOwner, autoRefreshLibrary) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_STOP -> {
                            savePlaybackState()
                        }
                        Lifecycle.Event.ON_RESUME -> {
                            val hasPerm = ContextCompat.checkSelfPermission(context, audioPermission) ==
                                PackageManager.PERMISSION_GRANTED
                            if (autoRefreshLibrary && !isScanning && (hasPerm || selectedFolderUris.isNotEmpty()) && (mediaStoreDirty || tracks.isEmpty())) {
                                triggerScan(folders = selectedFolderUris, forceClearCovers = false)
                            }
                        }
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                }
            }

            LaunchedEffect(Unit) {
                val sessionToken = SessionToken(
                    context,
                    ComponentName(context, PlaybackService::class.java)
                )
                val future = MediaController.Builder(context, sessionToken).buildAsync()
                future.addListener({
                    val mc = future.get()
                    controller = mc

                    mc.shuffleModeEnabled = shuffleEnabled
                    mc.repeatMode = repeatMode
                    mc.playbackParameters = PlaybackParameters(playbackSpeed, playbackPitch)

                    val syncPlayerState = {
                        isPlaying = mc.isPlaying
                        durationMs = mc.duration.coerceAtLeast(0L)
                        positionMs = mc.currentPosition.coerceAtLeast(0L)

                        val activeId = mc.currentMediaItem?.mediaId?.toLongOrNull()
                        if (activeId != null) {
                            currentTrack = tracks.firstOrNull { it.id == activeId }
                                ?: activeQueue.firstOrNull { it.id == activeId }
                                ?: currentTrack
                        }
                    }

                    mc.addListener(object : Player.Listener {
                        override fun onIsPlayingChanged(playing: Boolean) {
                            isPlaying = playing
                            if (playing && mc.duration > 0L) {
                                durationMs = mc.duration
                            }
                            positionMs = mc.currentPosition.coerceAtLeast(0L)
                            if (!playing) {
                                savePlaybackState()
                            }
                        }

                        override fun onPlaybackStateChanged(playbackState: Int) {
                            if (playbackState == Player.STATE_ENDED && sleepUntilTrackEnd) {
                                sleepUntilTrackEnd = false
                                mc.volume = 1f
                                Toast.makeText(context, "Таймер сна: трек завершён", Toast.LENGTH_SHORT).show()
                            }
                        }

                        override fun onPositionDiscontinuity(
                            oldPosition: Player.PositionInfo,
                            newPosition: Player.PositionInfo,
                            reason: Int
                        ) {
                            if (sleepUntilTrackEnd && reason == Player.DISCONTINUITY_REASON_AUTO_TRANSITION) {
                                sleepUntilTrackEnd = false
                                mc.pause()
                                mc.volume = 1f
                                Toast.makeText(context, "Таймер сна: воспроизведение остановлено", Toast.LENGTH_SHORT).show()
                            }
                        }

                        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                            loopStartMs = null
                            loopEndMs = null
                            if (sleepUntilTrackEnd && reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO) {
                                sleepUntilTrackEnd = false
                                mc.pause()
                                mc.volume = 1f
                                Toast.makeText(context, "Таймер сна: воспроизведение остановлено", Toast.LENGTH_SHORT).show()
                            }
                            val activeId = mediaItem?.mediaId?.toLongOrNull()
                            if (activeId != null) {
                                currentTrack = tracks.firstOrNull { it.id == activeId }
                                    ?: activeQueue.firstOrNull { it.id == activeId }
                                    ?: currentTrack
                            }
                            durationMs = mc.duration.coerceAtLeast(0L)
                            positionMs = mc.currentPosition.coerceAtLeast(0L)
                            savePlaybackState()
                        }

                        override fun onTracksChanged(playerTracks: Tracks) {
                            val active = currentTrack ?: return
                            if (active.formatLabel == "DSF" || active.formatLabel == "DFF") return
                            for (group in playerTracks.groups) {
                                if (group.isSelected && group.length > 0) {
                                    val fmt = group.getTrackFormat(0)
                                    val liveSr = fmt.sampleRate
                                    val liveBr = if (fmt.bitrate > 0) fmt.bitrate / 1000 else 0
                                    if (liveSr in 8000..384000 || liveBr in 32..6000) {
                                        currentTrack = active.copy(
                                            sampleRateHz = if (liveSr in 8000..384000) liveSr else active.sampleRateHz,
                                            bitrateKbps = if (liveBr in 32..6000) liveBr else active.bitrateKbps
                                        )
                                    }
                                    break
                                }
                            }
                        }

                        override fun onShuffleModeEnabledChanged(enabled: Boolean) {
                            shuffleEnabled = enabled
                            prefs.edit().putBoolean("shuffle_enabled", enabled).commit()
                        }

                        override fun onRepeatModeChanged(newMode: Int) {
                            repeatMode = newMode
                            prefs.edit().putInt("repeat_mode_int", newMode).commit()
                        }
                    })

                    if (mc.mediaItemCount == 0 && tracks.isNotEmpty()) {
                        val savedTrackId = prefs.getLong("last_track_id", -1L)
                        if (savedTrackId != -1L) {
                            val savedPos = prefs.getLong("last_position_ms", 0L).coerceAtLeast(0L)
                            val savedQueueIds = prefs.getString("last_queue_ids", null)
                                ?.split(",")
                                ?.mapNotNull { it.toLongOrNull() }
                                .orEmpty()
                            val trackMap = tracks.associateBy { it.id }
                            val restoredQueue = savedQueueIds.mapNotNull { trackMap[it] }
                                .ifEmpty { tracks }
                            val restoredIndex = restoredQueue.indexOfFirst { it.id == savedTrackId }
                            if (restoredIndex >= 0) {
                                val restoredTrack = restoredQueue[restoredIndex]
                                activeQueue = restoredQueue
                                currentTrack = restoredTrack
                                durationMs = restoredTrack.durationMs
                                positionMs = savedPos.coerceIn(0L, restoredTrack.durationMs.coerceAtLeast(1L))
                                mc.setMediaItems(
                                    restoredQueue.map(::buildMediaItem),
                                    restoredIndex,
                                    positionMs
                                )
                                mc.prepare()
                            }
                        }
                    } else {
                        syncPlayerState()
                    }
                }, MoreExecutors.directExecutor())
            }

            var lastSeekWallMs by remember { mutableLongStateOf(0L) }
            LaunchedEffect(isPlaying, isNowPlayingOpen, controller, loopStartMs, loopEndMs) {
                while (isPlaying) {
                    val mc = controller
                    if (mc != null) {
                        val curPos = mc.currentPosition.coerceAtLeast(0L)
                        val aMs = loopStartMs
                        val bMs = loopEndMs
                        if (aMs != null && bMs != null && bMs > aMs + 200L && curPos >= bMs) {
                            mc.seekTo(aMs)
                            positionMs = aMs
                        } else if (android.os.SystemClock.elapsedRealtime() - lastSeekWallMs >= 250L) {
                            positionMs = curPos
                        }
                        if (mc.duration > 0L) {
                            durationMs = mc.duration
                        }
                    }
                    delay(if (isNowPlayingOpen || (loopStartMs != null && loopEndMs != null)) 75L else 500L)
                }
            }

            val isSleepCountdownActive = sleepTimerRemainingSec != null
            LaunchedEffect(isSleepCountdownActive, sleepFadeOut) {
                if (!isSleepCountdownActive) return@LaunchedEffect
                while (true) {
                    val rem = sleepTimerRemainingSec ?: break
                    if (rem <= 0) {
                        controller?.pause()
                        controller?.volume = 1f
                        sleepTimerRemainingSec = null
                        Toast.makeText(context, "Таймер сна завершён", Toast.LENGTH_SHORT).show()
                        break
                    }
                    if (sleepFadeOut && rem <= 15) {
                        controller?.volume = (rem / 15f).coerceIn(0.05f, 1f)
                    } else {
                        controller?.volume = 1f
                    }
                    delay(1000L)
                    sleepTimerRemainingSec = (sleepTimerRemainingSec ?: break) - 1
                }
            }

            LaunchedEffect(currentTrack?.id, isPlaying) {
                val playedTrack = currentTrack ?: return@LaunchedEffect
                if (!isPlaying) return@LaunchedEffect
                delay(10_000L)
                if (isPlaying && currentTrack?.id == playedTrack.id) {
                    com.example.musicplayer.data.PlaybackHistoryManager.recordPlayback(context, playedTrack)
                }
            }

            val coverAccentCache = remember { mutableMapOf<Long, Color>() }
            var lastCoverAccent by remember { mutableStateOf(Color(0xFF6750A4)) }
            var isPlayerMorphAnimating by remember { mutableStateOf(false) }
            var controllerQueueIds by remember { mutableStateOf<List<Long>>(emptyList()) }
            var playQueueSyncJob by remember { mutableStateOf<Job?>(null) }

            LaunchedEffect(currentTrack?.id, currentTrack?.contentUri) {
                val track = currentTrack ?: run {
                    coverBitmap = null
                    return@LaunchedEffect
                }
                val result = withContext(Dispatchers.IO) {
                    val artworkInfo = extractArtworkBytesAndBitmap(context, track)
                    val bmp = artworkInfo?.second
                    val dom = coverAccentCache[track.id] ?: extractDominantColorFromBitmap(
                        bitmap = bmp,
                        fallback = lastCoverAccent
                    )
                    coverAccentCache[track.id] = dom
                    bmp to dom
                }
                while (isPlayerMorphAnimating) {
                    delay(16L)
                }
                coverBitmap = result.first
                lastCoverAccent = result.second
            }

            val coverAccent = currentTrack?.id?.let { coverAccentCache[it] } ?: lastCoverAccent

            fun playQueue(queue: List<LocalTrack>, startIndex: Int, shuffle: Boolean) {
                val mc = controller ?: return
                if (queue.isEmpty()) return

                activeQueue = queue
                loopStartMs = null
                loopEndMs = null
                val safeIndex = startIndex.coerceIn(0, queue.lastIndex)
                val targetTrack = queue[safeIndex]

                shuffleEnabled = shuffle
                prefs.edit().putBoolean("shuffle_enabled", shuffle).apply()

                currentTrack = targetTrack
                isPlaying = true
                durationMs = targetTrack.durationMs
                positionMs = 0L

                val queueIds = queue.map { it.id }
                if (mc.mediaItemCount == queue.size && controllerQueueIds == queueIds) {
                    mc.shuffleModeEnabled = shuffle
                    mc.repeatMode = repeatMode
                    mc.seekTo(safeIndex, 0L)
                    mc.prepare()
                    mc.play()
                    playQueueSyncJob?.cancel()
                    playQueueSyncJob = scope.launch {
                        while (isPlayerMorphAnimating) delay(16L)
                        savePlaybackState(track = targetTrack, posMs = 0L, queue = queue)
                    }
                    return
                }

                playQueueSyncJob?.cancel()
                controllerQueueIds = emptyList()
                mc.setMediaItem(buildMediaItem(targetTrack))
                mc.shuffleModeEnabled = shuffle
                mc.repeatMode = repeatMode
                mc.prepare()
                mc.play()

                playQueueSyncJob = scope.launch {
                    val (beforeItems, afterItems) = withContext(Dispatchers.Default) {
                        val before = if (safeIndex > 0) queue.subList(0, safeIndex).map(::buildMediaItem) else emptyList()
                        val after = if (safeIndex + 1 < queue.size) queue.subList(safeIndex + 1, queue.size).map(::buildMediaItem) else emptyList()
                        before to after
                    }
                    while (isPlayerMorphAnimating) delay(16L)
                    if (currentTrack?.id == targetTrack.id && activeQueue == queue) {
                        if (beforeItems.isNotEmpty()) {
                            mc.addMediaItems(0, beforeItems)
                        }
                        if (afterItems.isNotEmpty()) {
                            mc.addMediaItems(mc.mediaItemCount, afterItems)
                        }
                        controllerQueueIds = queueIds
                        savePlaybackState(track = targetTrack, posMs = 0L, queue = queue)
                    }
                }
            }

            fun playNext(track: LocalTrack) {
                val mc = controller
                if (mc == null || mc.mediaItemCount == 0 || activeQueue.isEmpty()) {
                    playQueue(listOf(track), 0, false)
                    isNowPlayingOpen = true
                    return
                }
                val insertIdx = (mc.currentMediaItemIndex + 1).coerceIn(0, mc.mediaItemCount)
                mc.addMediaItem(insertIdx, buildMediaItem(track))
                controllerQueueIds = emptyList()
                val updated = activeQueue.toMutableList()
                updated.add(insertIdx.coerceIn(0, updated.size), track)
                activeQueue = updated
                savePlaybackState(queue = updated)
                Toast.makeText(context, "Сыграет следующим: ${track.title}", Toast.LENGTH_SHORT).show()
            }

            fun addToQueue(track: LocalTrack) {
                val mc = controller
                if (mc == null || mc.mediaItemCount == 0 || activeQueue.isEmpty()) {
                    playQueue(listOf(track), 0, false)
                    isNowPlayingOpen = true
                    return
                }
                mc.addMediaItem(buildMediaItem(track))
                controllerQueueIds = emptyList()
                val updated = activeQueue + track
                activeQueue = updated
                savePlaybackState(queue = updated)
                Toast.makeText(context, "Добавлено в очередь: ${track.title}", Toast.LENGTH_SHORT).show()
            }

            fun removeFromQueue(index: Int) {
                val mc = controller ?: return
                if (index !in activeQueue.indices) return
                if (index in 0 until mc.mediaItemCount) {
                    mc.removeMediaItem(index)
                    controllerQueueIds = emptyList()
                }
                val updated = activeQueue.toMutableList().also { it.removeAt(index) }
                activeQueue = updated
                if (updated.isEmpty() || mc.mediaItemCount == 0) {
                    currentTrack = null
                    isPlaying = false
                    positionMs = 0L
                    durationMs = 0L
                } else {
                    val activeId = mc.currentMediaItem?.mediaId?.toLongOrNull()
                    if (activeId != null) {
                        currentTrack = tracks.firstOrNull { it.id == activeId }
                            ?: updated.firstOrNull { it.id == activeId }
                            ?: currentTrack
                    }
                }
                savePlaybackState(queue = updated)
            }

            fun removeTrackFromPlaylist(track: LocalTrack, playlistId: String) {
                val updatedPlaylists = playlists.map { pl ->
                    if (pl.id == playlistId) pl.copy(trackIds = pl.trackIds - track.id) else pl
                }
                savePlaylists(updatedPlaylists)
                Toast.makeText(context, "Удалено из плейлиста", Toast.LENGTH_SHORT).show()
            }

            fun deleteTrackFromDevice(track: LocalTrack) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    try {
                        val pi = MediaStore.createDeleteRequest(context.contentResolver, listOf(track.contentUri))
                        pendingDeleteTrack = track
                        deleteLauncher.launch(IntentSenderRequest.Builder(pi.intentSender).build())
                        return
                    } catch (_: Exception) {
                        pendingDeleteTrack = null
                    }
                }
                val deletedDirect = try {
                    context.contentResolver.delete(track.contentUri, null, null) > 0
                } catch (_: Exception) {
                    try {
                        DocumentFile.fromSingleUri(context, track.contentUri)?.delete() == true
                    } catch (_: Exception) {
                        false
                    }
                }
                if (deletedDirect) {
                    cleanupDeletedTrack(track)
                } else {
                    Toast.makeText(context, "Не удалось удалить файл со смартфона", Toast.LENGTH_SHORT).show()
                }
            }

            LaunchedEffect(externalSharedUris) {
                val shared = externalSharedUris
                if (shared.isEmpty()) return@LaunchedEffect
                externalSharedUris = emptyList()
                importUris(shared)
            }

            LaunchedEffect(externalOpenUri, controller) {
                val extUri = externalOpenUri ?: return@LaunchedEffect
                if (controller == null) return@LaunchedEffect
                externalOpenUri = null
                val existingIdx = tracks.indexOfFirst { it.contentUri == extUri }
                if (existingIdx >= 0) {
                    playQueue(tracks, existingIdx, shuffle = false)
                    isNowPlayingOpen = true
                    return@LaunchedEffect
                }
                val resolvedTrack = withContext(Dispatchers.IO) {
                    resolveExternalTrack(context, extUri)
                }
                if (resolvedTrack != null) {
                    playQueue(listOf(resolvedTrack), 0, shuffle = false)
                    isNowPlayingOpen = true
                } else {
                    Toast.makeText(context, "Не удалось открыть аудиофайл", Toast.LENGTH_SHORT).show()
                }
            }

            fun cycleMonet() {
                val values = MonetMode.entries
                saveMonetPref(values[(monetMode.ordinal + 1) % values.size])
            }

            fun applyPlaybackParameters(speed: Float, pitch: Float) {
                val clampedSpeed = speed.coerceIn(0.5f, 2.0f)
                val clampedPitch = pitch.coerceIn(0.5f, 1.5f)
                playbackSpeed = clampedSpeed
                playbackPitch = clampedPitch
                prefs.edit()
                    .putFloat("playback_speed", clampedSpeed)
                    .putFloat("playback_pitch", clampedPitch)
                    .apply()
                controller?.playbackParameters = PlaybackParameters(clampedSpeed, clampedPitch)
            }

            fun moveQueueItem(fromIndex: Int, toIndex: Int) {
                val mc = controller ?: return
                if (fromIndex !in activeQueue.indices || toIndex !in activeQueue.indices || fromIndex == toIndex) return
                if (fromIndex in 0 until mc.mediaItemCount && toIndex in 0 until mc.mediaItemCount) {
                    mc.moveMediaItem(fromIndex, toIndex)
                    controllerQueueIds = emptyList()
                }
                val updated = activeQueue.toMutableList()
                val moved = updated.removeAt(fromIndex)
                updated.add(toIndex, moved)
                activeQueue = updated
                savePlaybackState(queue = updated)
            }

            fun shuffleUpcomingQueue() {
                val mc = controller ?: return
                if (activeQueue.size <= 2) return
                val curIdx = mc.currentMediaItemIndex.coerceIn(0, activeQueue.lastIndex)
                if (curIdx >= activeQueue.lastIndex) return
                val head = activeQueue.subList(0, curIdx + 1)
                val upcoming = activeQueue.subList(curIdx + 1, activeQueue.size).shuffled()
                val updated = head + upcoming
                mc.replaceMediaItems(curIdx + 1, mc.mediaItemCount, upcoming.map(::buildMediaItem))
                controllerQueueIds = emptyList()
                activeQueue = updated
                savePlaybackState(queue = updated)
                Toast.makeText(context, "Следующие треки перемешаны", Toast.LENGTH_SHORT).show()
            }

            fun clearUpcomingQueue() {
                val mc = controller ?: return
                if (activeQueue.isEmpty()) return
                val curIdx = mc.currentMediaItemIndex.coerceIn(0, activeQueue.lastIndex)
                if (curIdx + 1 < mc.mediaItemCount) {
                    mc.removeMediaItems(curIdx + 1, mc.mediaItemCount)
                    controllerQueueIds = emptyList()
                }
                val updated = activeQueue.take(curIdx + 1)
                activeQueue = updated
                savePlaybackState(queue = updated)
                Toast.makeText(context, "Следующие треки убраны из очереди", Toast.LENGTH_SHORT).show()
            }

            fun saveQueueAsPlaylist(name: String) {
                val cleanName = name.trim().ifBlank { "Очередь (${activeQueue.size})" }
                val ids = activeQueue.map { it.id }.distinct()
                if (ids.isEmpty()) return
                val created = UserPlaylist(
                    id = UUID.randomUUID().toString(),
                    name = cleanName,
                    trackIds = ids
                )
                savePlaylists(playlists + created)
                Toast.makeText(context, "Плейлист «$cleanName» сохранён", Toast.LENGTH_SHORT).show()
            }

            fun cycleSleepTimer() {
                when {
                    sleepUntilTrackEnd -> {
                        sleepUntilTrackEnd = false
                    }
                    sleepTimerRemainingSec == null -> {
                        sleepTimerRemainingSec = 15 * 60
                    }
                    sleepTimerRemainingSec!! <= 15 * 60 -> {
                        sleepTimerRemainingSec = 30 * 60
                    }
                    sleepTimerRemainingSec!! <= 30 * 60 -> {
                        sleepTimerRemainingSec = 60 * 60
                    }
                    else -> {
                        sleepTimerRemainingSec = null
                        controller?.volume = 1f
                    }
                }
            }

            fun skipPrevious() {
                controller?.seekToPrevious()
            }

            fun skipNext() {
                val mc = controller ?: return
                if (mc.mediaItemCount > 0) {
                    if (mc.hasNextMediaItem()) {
                        mc.seekToNext()
                    } else {
                        val timeline = mc.currentTimeline
                        val firstIndex = if (!timeline.isEmpty) {
                            timeline.getFirstWindowIndex(mc.shuffleModeEnabled)
                        } else {
                            0
                        }
                        mc.seekTo(firstIndex, 0L)
                        if (mc.playbackState == Player.STATE_IDLE || mc.playbackState == Player.STATE_ENDED) {
                            mc.prepare()
                        }
                        mc.play()
                        activeQueue.getOrNull(firstIndex)?.let { selected ->
                            currentTrack = selected
                            durationMs = selected.durationMs
                            positionMs = 0L
                        }
                    }
                }
            }

            fun toggleTrackFavorite(target: LocalTrack) {
                val updated = if (target.id in favoriteIds) {
                    favoriteIds - target.id
                } else {
                    favoriteIds + target.id
                }
                saveFavorites(updated)
            }

            var miniContainerRect by remember { mutableStateOf<Rect?>(null) }
            var miniCoverRect by remember { mutableStateOf<Rect?>(null) }
            var originContainerRect by remember { mutableStateOf<Rect?>(null) }
            var originCoverRect by remember { mutableStateOf<Rect?>(null) }
            var originCornerDp by remember { mutableFloatStateOf(28f) }
            var originCoverCornerDp by remember { mutableFloatStateOf(22f) }
            var originIsMiniPlayer by remember { mutableStateOf(true) }
            var hasFreshTrackOrigin by remember { mutableStateOf(false) }
            var dismissedBySwipe by remember { mutableStateOf(false) }
            var isSwipeDragging by remember { mutableStateOf(false) }
            val playerOpenProgress = remember { Animatable(0f) }
            val swipeOffsetPx = remember { Animatable(0f) }
            var swipeStartOffsetPx by remember { mutableFloatStateOf(0f) }
            val density = LocalDensity.current
            val swipeThresholdPx = with(density) { 120.dp.toPx() }
            val overlayScope = rememberCoroutineScope()

            BackHandler(enabled = isNowPlayingOpen) {
                isSwipeDragging = false
                dismissedBySwipe = false
                originIsMiniPlayer = true
                miniContainerRect?.let { originContainerRect = it }
                miniCoverRect?.let { originCoverRect = it }
                originCornerDp = 28f
                originCoverCornerDp = 22f
                isNowPlayingOpen = false
            }

            val view = LocalView.current
            if (!view.isInEditMode) {
                SideEffect {
                    val insetsController = WindowCompat.getInsetsController(window, view)
                    insetsController.isAppearanceLightStatusBars = !darkTheme
                    insetsController.isAppearanceLightNavigationBars = !darkTheme
                }
            }

            MusicPlayerTheme(
                darkTheme = darkTheme,
                amoledTheme = amoledTheme,
                monetMode = monetMode,
                paletteStyle = paletteStyle,
                coverAccent = coverAccent,
                customSeedColor = customSeedColor
            ) {
                val activeTrack = currentTrack
                val playerVisibleTarget = isNowPlayingOpen && activeTrack != null
                LaunchedEffect(playerVisibleTarget) {
                    if (playerVisibleTarget) {
                        isSwipeDragging = false
                        dismissedBySwipe = false
                        swipeStartOffsetPx = 0f
                        swipeOffsetPx.snapTo(0f)
                        isPlayerMorphAnimating = true
                        try {
                            // Даём 1 кадру скомпоновать NowPlayingScreen, чтобы часы анимации
                            // стартовали только когда первый кадр готов (без телепорта).
                            androidx.compose.runtime.withFrameNanos { }
                            playerOpenProgress.animateTo(
                                targetValue = 1f,
                                animationSpec = SonoraMotion.containerTween()
                            )
                        } finally {
                            isPlayerMorphAnimating = false
                        }
                    } else if (playerOpenProgress.value > 0f) {
                        isSwipeDragging = false
                        originIsMiniPlayer = true
                        miniContainerRect?.let { originContainerRect = it }
                        miniCoverRect?.let { originCoverRect = it }
                        originCornerDp = 28f
                        originCoverCornerDp = 22f
                        isPlayerMorphAnimating = true
                        try {
                            playerOpenProgress.animateTo(
                                targetValue = 0f,
                                animationSpec = SonoraMotion.containerTween()
                            )
                        } finally {
                            isPlayerMorphAnimating = false
                        }
                        swipeStartOffsetPx = 0f
                        swipeOffsetPx.snapTo(0f)
                        dismissedBySwipe = false
                        hasFreshTrackOrigin = false
                    }
                }

                val showNowPlayingOverlay by remember {
                    derivedStateOf {
                        currentTrack != null && (isNowPlayingOpen || playerOpenProgress.value > 0.004f)
                    }
                }

                val containerMorphShape = remember {
                    object : Shape {
                        override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
                            val prog = playerOpenProgress.value
                            val startRect = originContainerRect
                            val targetOpen = isNowPlayingOpen && currentTrack != null
                            val activeDragY = when {
                                dismissedBySwipe -> swipeStartOffsetPx
                                targetOpen -> swipeOffsetPx.value * prog
                                else -> 0f
                            }
                            val dragCornerFrac = (activeDragY / swipeThresholdPx).coerceIn(0f, 1f)
                            val releaseCornerDp = 32f * dragCornerFrac
                            if (startRect == null || size.width <= 0f || size.height <= 0f) {
                                val fallbackCornerDp = if (prog >= 0.999f) releaseCornerDp else 28f * (1f - prog)
                                if (fallbackCornerDp > 0.2f && size.width > 0f && size.height > 0f) {
                                    val rPx = with(density) { fallbackCornerDp.dp.toPx() }
                                    return Outline.Rounded(
                                        RoundRect(
                                            left = 0f,
                                            top = 0f,
                                            right = size.width,
                                            bottom = size.height,
                                            cornerRadius = CornerRadius(rPx, rPx)
                                        )
                                    )
                                }
                                return Outline.Rectangle(Rect(0f, 0f, size.width, size.height))
                            }
                            if (prog >= 0.999f && !dismissedBySwipe) {
                                if (releaseCornerDp > 0.2f) {
                                    val rPx = with(density) { releaseCornerDp.dp.toPx() }
                                    return Outline.Rounded(
                                        RoundRect(
                                            left = 0f,
                                            top = 0f,
                                            right = size.width,
                                            bottom = size.height,
                                            cornerRadius = CornerRadius(rPx, rPx)
                                        )
                                    )
                                }
                                return Outline.Rectangle(Rect(0f, 0f, size.width, size.height))
                            }
                            // При закрытии свайпом интерполируем напрямую из экранного прямоугольника
                            // в момент отпускания пальца в мини-плеер (без двойного смещения/скачка).
                            val endLeft: Float
                            val endTop: Float
                            val endRight: Float
                            val endBottom: Float
                            val endCornerDp: Float
                            if (dismissedBySwipe) {
                                val relShrink = (swipeStartOffsetPx / (swipeThresholdPx * 2.4f)).coerceIn(0f, 1f) * 0.085f
                                val relScale = 1f - relShrink
                                val relW = size.width * relScale
                                val relH = size.height * relScale
                                endLeft = (size.width - relW) * 0.5f
                                endTop = (size.height - relH) * 0.5f + swipeStartOffsetPx
                                endRight = endLeft + relW
                                endBottom = endTop + relH
                                endCornerDp = releaseCornerDp
                            } else {
                                endLeft = 0f
                                endTop = 0f
                                endRight = size.width
                                endBottom = size.height
                                endCornerDp = 0f
                            }
                            // Лист растёт из мини-плеера во все четыре стороны, как в эталоне:
                            // на кадре старта рамка совпадает с плашкой 1:1 (никакого «прыжка»
                            // из середины экрана), на кадре финиша — с экраном.
                            val l = startRect.left + (endLeft - startRect.left) * prog
                            val t = startRect.top + (endTop - startRect.top) * prog
                            val r = startRect.right + (endRight - startRect.right) * prog
                            val b = startRect.bottom + (endBottom - startRect.bottom) * prog
                            val cornerDp = originCornerDp + (endCornerDp - originCornerDp) * prog
                            val rad = with(density) { cornerDp.coerceAtLeast(0f).dp.toPx() }
                            return Outline.Rounded(
                                RoundRect(
                                    left = l,
                                    top = t,
                                    right = r,
                                    bottom = b,
                                    cornerRadius = CornerRadius(rad, rad)
                                )
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = androidx.compose.material3.MaterialTheme.colorScheme.background
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Как в эталонном видео: библиотека остаётся неподвижной под листом,
                        // поэтому координаты мини-плеера (boundsInRoot) никогда не искажаются
                        // во время перекомпозиций при открытом плеере.
                        Box(modifier = Modifier.fillMaxSize()) {
                            LibraryScreen(
                                tracks = tracks,
                            playlists = playlists,
                            favoriteIds = favoriteIds,
                            selectedFolderUris = selectedFolderUris,
                            isScanning = isScanning,
                            scannedFilesCount = scannedFilesCount,
                            scanStatusText = scanStatusText,
                            currentTrack = currentTrack,
                            isPlaying = isPlaying,
                            playbackProgressProvider = {
                                frameTick // перерисовка по кадрам, см. выше
                                val cur = currentTrack
                                val dur = if (durationMs > 0L) durationMs else (cur?.durationMs ?: 0L)
                                val pos = controller?.let { it.currentPosition.coerceAtLeast(0L) } ?: positionMs
                                if (dur > 0L) (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f) else 0f
                            },
                            darkTheme = darkTheme,
                            amoledTheme = amoledTheme,
                            playerStyle = playerStyle,
                            lyricsStyle = lyricsStyle,
                            crossfadeSec = crossfadeSec,
                            landscapeNavOnRight = landscapeNavOnRight,
                            monetMode = monetMode,
                            paletteStyle = paletteStyle,
                            coverAccent = coverAccent,
                            customSeedColor = customSeedColor,
                            hideDuplicates = hideDuplicates,
                            ignoreJunkFolders = ignoreJunkFolders,
                            autoRefreshLibrary = autoRefreshLibrary,
                            minDurationSec = minDurationSec,
                            onSetDarkTheme = ::saveThemePref,
                            onSetAmoledTheme = ::saveAmoledPref,
                            onSelectPlayerStyle = ::savePlayerStylePref,
                            onSelectLyricsStyle = ::saveLyricsStylePref,
                            onSelectCrossfadeSec = ::saveCrossfadePref,
                            onSetLandscapeNavOnRight = ::saveLandscapeNavRightPref,
                            onSelectMonetMode = ::saveMonetPref,
                            onSelectPaletteStyle = ::savePaletteStylePref,
                            onSelectCustomColor = ::saveCustomColorPref,
                            onCycleMonetMode = ::cycleMonet,
                            onSetHideDuplicates = ::saveHideDuplicatesPref,
                            onSetIgnoreJunkFolders = ::saveIgnoreJunkFoldersPref,
                            onSetAutoRefreshLibrary = ::saveAutoRefreshLibraryPref,
                            onSetMinDurationSec = ::saveMinDurationSecPref,
                            onRefreshLibrary = {
                                triggerScan(folders = selectedFolderUris, forceClearCovers = true)
                            },
                            onClearCoverCache = {
                                scanner.clearCoverCache()
                            },
                            onAddFolderClick = { folderPickerLauncher.launch(null) },
                            onRemoveFolderClick = { uriToRemove ->
                                val updated = selectedFolderUris.filterNot { it == uriToRemove }
                                saveFolders(updated)
                                triggerScan(folders = updated, forceClearCovers = false)
                            },
                            importedUris = importedUris,
                            onImportFilesClick = {
                                importFilesLauncher.launch(arrayOf("audio/*"))
                            },
                            onRemoveImportedUri = { uriToRemove ->
                                val updated = importedUris.filterNot { it.toString() == uriToRemove.toString() }
                                saveImportedUris(updated)
                                triggerScan(folders = selectedFolderUris, forceClearCovers = false)
                            },
                            onSelectTrack = { index, list ->
                                if (!hasFreshTrackOrigin) {
                                    originIsMiniPlayer = true
                                    originContainerRect = miniContainerRect
                                    originCoverRect = miniCoverRect
                                    originCornerDp = 28f
                                    originCoverCornerDp = 22f
                                }
                                hasFreshTrackOrigin = false
                                playQueue(queue = list, startIndex = index, shuffle = shuffleEnabled)
                                isNowPlayingOpen = true
                            },
                            onShuffleAll = { list ->
                                if (list.isNotEmpty()) {
                                    hasFreshTrackOrigin = false
                                    originIsMiniPlayer = true
                                    originContainerRect = miniContainerRect
                                    originCoverRect = miniCoverRect
                                    originCornerDp = 28f
                                    originCoverCornerDp = 22f
                                    val randomIndex = list.indices.random()
                                    playQueue(queue = list, startIndex = randomIndex, shuffle = true)
                                    isNowPlayingOpen = true
                                }
                            },
                            onCreatePlaylistClick = { showCreatePlaylistDialog = true },
                            onRenamePlaylistClick = { playlist ->
                                renamingPlaylist = playlist
                                renameText = playlist.name
                            },
                            onDeletePlaylistClick = { playlist ->
                                savePlaylists(playlists.filterNot { it.id == playlist.id })
                            },
                            onTogglePlayPause = {
                                controller?.let { mc ->
                                    if (mc.isPlaying) mc.pause() else mc.play()
                                }
                            },
                            onNextTrack = ::skipNext,
                            onPreviousTrack = ::skipPrevious,
                            onToggleTrackFavorite = ::toggleTrackFavorite,
                            onAddTrackToPlaylist = { target ->
                                playlistTargetTrack = target
                                if (playlists.isEmpty()) {
                                    showCreatePlaylistDialog = true
                                } else {
                                    showAddToPlaylistDialog = true
                                }
                            },
                            onPlayNext = ::playNext,
                            onAddToQueue = ::addToQueue,
                            onRemoveTrackFromPlaylist = ::removeTrackFromPlaylist,
                            onDeleteTrackFromDevice = ::deleteTrackFromDevice,
                            externalNavTarget = libraryNavTarget,
                            onConsumeExternalNav = { libraryNavTarget = null },
                            miniPlayerAlphaProvider = {
                                val p = playerOpenProgress.value
                                val targetOpen = isNowPlayingOpen && currentTrack != null
                                // Плавные фейды вместо ступенек: мини-плеер гаснет в начале
                                // открытия и проявляется к концу закрытия (без «попа»).
                                if (!originIsMiniPlayer && targetOpen) {
                                    1f
                                } else if (targetOpen) {
                                    1f - ((p - 0.05f) / 0.4f).coerceIn(0f, 1f)
                                } else {
                                    ((0.85f - p) / 0.4f).coerceIn(0f, 1f)
                                }
                            },
                            isMiniPlayerInteractive = !playerVisibleTarget,
                            playerOpenProgressProvider = { playerOpenProgress.value },
                            playerOpenTargetProvider = { isNowPlayingOpen && currentTrack != null },
                            onMiniPlayerBounds = { cRect, kRect ->
                                miniContainerRect = cRect
                                miniCoverRect = kRect
                            },
                            onTrackTapOrigin = { rowRect, coverRect ->
                                hasFreshTrackOrigin = true
                                originIsMiniPlayer = rowRect == null
                                originContainerRect = rowRect ?: miniContainerRect
                                originCoverRect = coverRect ?: miniCoverRect
                                originCornerDp = if (rowRect != null) 20f else 28f
                                originCoverCornerDp = if (coverRect != null) 14f else 22f
                            },
                            onOpenNowPlaying = {
                                if (currentTrack != null) {
                                    hasFreshTrackOrigin = false
                                    originIsMiniPlayer = true
                                    originContainerRect = miniContainerRect
                                    originCoverRect = miniCoverRect
                                    originCornerDp = 28f
                                    originCoverCornerDp = 22f
                                    isNowPlayingOpen = true
                                }
                            }
                        )
                        }

                        if (showNowPlayingOverlay) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        val p = playerOpenProgress.value
                                        val targetOpen = isNowPlayingOpen && currentTrack != null
                                        val dragRel = if (targetOpen) {
                                            (swipeOffsetPx.value / (swipeThresholdPx * 2.5f)).coerceIn(0f, 1f)
                                        } else {
                                            0f
                                        }
                                        alpha = (0.32f * p * (1f - dragRel * 0.55f)).coerceIn(0f, 0.32f)
                                    }
                                    .background(Color.Black)
                            )
                        }

                        if (showNowPlayingOverlay && activeTrack != null) {
                            val dismissStartScale = if (dismissedBySwipe) {
                                1f - (swipeStartOffsetPx / (swipeThresholdPx * 2.4f)).coerceIn(0f, 1f) * 0.085f
                            } else {
                                1f
                            }
                            val dismissStartOffsetY = if (dismissedBySwipe) swipeStartOffsetPx else 0f
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .zIndex(2f)
                                    .graphicsLayer {
                                        val prog = playerOpenProgress.value
                                        val targetOpen = isNowPlayingOpen && currentTrack != null
                                        val activeDragY = when {
                                            dismissedBySwipe -> 0f
                                            targetOpen -> swipeOffsetPx.value * prog
                                            else -> 0f
                                        }
                                        val dragShrink = (activeDragY / (swipeThresholdPx * 2.4f)).coerceIn(0f, 1f) * 0.085f
                                        val dScale = 1f - dragShrink
                                        if (originContainerRect != null) {
                                            // Контент не масштабируется во время морфа: рамка и так
                                            // растёт от мини-плеера до экрана, а при свайп-закрытии
                                            // containerMorphShape сам интерполирует экранный rect отпускания.
                                            scaleX = dScale
                                            scaleY = dScale
                                            translationY = activeDragY
                                            clip = true
                                            shape = containerMorphShape
                                            alpha = 1f
                                        } else {
                                            scaleX = dScale
                                            scaleY = dScale
                                            translationY = if (dismissedBySwipe) {
                                                swipeStartOffsetPx * prog + (1f - prog) * size.height * 0.16f
                                            } else {
                                                activeDragY + (1f - prog) * size.height * 0.16f
                                            }
                                            clip = true
                                            shape = containerMorphShape
                                            alpha = (prog * 1.6f).coerceIn(0f, 1f)
                                        }
                                    }
                            ) {
                                NowPlayingScreen(
                                    track = activeTrack,
                                    queue = activeQueue,
                                    isPlaying = isPlaying,
                                    isFavorite = activeTrack.id in favoriteIds,
                                    sleepTimerRemainingSec = sleepTimerRemainingSec,
                                    sleepUntilTrackEnd = sleepUntilTrackEnd,
                                    sleepFadeOut = sleepFadeOut,
                                    playbackSpeed = playbackSpeed,
                                    playbackPitch = playbackPitch,
                                    loopStartMs = loopStartMs,
                                    loopEndMs = loopEndMs,
                                    positionMsProvider = {
                                        frameTick // см. выше: покадровый прогресс без рекомпозиции
                                        controller?.let { it.currentPosition.coerceAtLeast(0L) } ?: positionMs
                                    },
                                    durationMs = if (durationMs > 0L) durationMs else activeTrack.durationMs,
                                    shuffleEnabled = shuffleEnabled,
                                    repeatMode = repeatMode,
                                    monetMode = monetMode,
                                    playerStyle = playerStyle,
                                    coverShapeStyle = coverShapeStyle,
                                    lyricsStyle = lyricsStyle,
                                    openProgressProvider = { playerOpenProgress.value },
                                    originCoverRect = originCoverRect,
                                    originCoverCornerDp = originCoverCornerDp,
                                    isOpenTarget = playerVisibleTarget,
                                    isSwipeActiveProvider = { isSwipeDragging || dismissedBySwipe || swipeOffsetPx.value > 0.5f },
                                    isMorphAnimating = isPlayerMorphAnimating,
                                    dismissStartScale = dismissStartScale,
                                    dismissStartOffsetYPx = dismissStartOffsetY,
                                    onClose = {
                                        isSwipeDragging = false
                                        dismissedBySwipe = false
                                        originIsMiniPlayer = true
                                        miniContainerRect?.let { originContainerRect = it }
                                        miniCoverRect?.let { originCoverRect = it }
                                        originCornerDp = 28f
                                        originCoverCornerDp = 22f
                                        isNowPlayingOpen = false
                                    },
                                    onSwipeDragDelta = { dragDelta ->
                                        isSwipeDragging = true
                                        overlayScope.launch {
                                            swipeOffsetPx.snapTo((swipeOffsetPx.value + dragDelta).coerceAtLeast(0f))
                                        }
                                    },
                                    onSwipeDragCancel = {
                                        isSwipeDragging = false
                                        overlayScope.launch {
                                            swipeOffsetPx.animateTo(0f, SonoraMotion.softSpring())
                                        }
                                    },
                                    onCloseBySwipe = {
                                        isSwipeDragging = false
                                        swipeStartOffsetPx = swipeOffsetPx.value
                                        dismissedBySwipe = true
                                        originIsMiniPlayer = true
                                        miniContainerRect?.let { originContainerRect = it }
                                        miniCoverRect?.let { originCoverRect = it }
                                        originCornerDp = 28f
                                        originCoverCornerDp = 22f
                                        isNowPlayingOpen = false
                                    },
                                    onTogglePlayPause = {
                                        controller?.let { mc ->
                                            if (mc.isPlaying) mc.pause() else mc.play()
                                        }
                                    },
                                    onToggleFavorite = { toggleTrackFavorite(activeTrack) },
                                    onAddToPlaylist = {
                                        playlistTargetTrack = activeTrack
                                        if (playlists.isEmpty()) {
                                            showCreatePlaylistDialog = true
                                        } else {
                                            showAddToPlaylistDialog = true
                                        }
                                    },
                                    onCycleSleepTimer = ::cycleSleepTimer,
                                    onStartSleepTimer = { mins ->
                                        sleepUntilTrackEnd = false
                                        sleepTimerRemainingSec = (mins * 60).coerceAtLeast(60)
                                        controller?.volume = 1f
                                    },
                                    onAddSleepTimerMinutes = { delta ->
                                        val cur = sleepTimerRemainingSec ?: 0
                                        sleepUntilTrackEnd = false
                                        sleepTimerRemainingSec = (cur + delta * 60).coerceAtLeast(60)
                                    },
                                    onToggleSleepUntilTrackEnd = {
                                        val next = !sleepUntilTrackEnd
                                        sleepUntilTrackEnd = next
                                        if (next) {
                                            sleepTimerRemainingSec = null
                                            controller?.volume = 1f
                                        }
                                    },
                                    onToggleSleepFadeOut = { fade ->
                                        sleepFadeOut = fade
                                        prefs.edit().putBoolean("sleep_fade_out", fade).apply()
                                        if (!fade) controller?.volume = 1f
                                    },
                                    onCancelSleepTimer = {
                                        sleepTimerRemainingSec = null
                                        sleepUntilTrackEnd = false
                                        controller?.volume = 1f
                                    },
                                    onSetPlaybackSpeed = { s -> applyPlaybackParameters(s, playbackPitch) },
                                    onSetPlaybackPitch = { p -> applyPlaybackParameters(playbackSpeed, p) },
                                    onSetLoopStart = {
                                        val pos = controller?.currentPosition?.coerceAtLeast(0L) ?: positionMs
                                        loopStartMs = pos
                                        if (loopEndMs != null && loopEndMs!! <= pos + 300L) {
                                            loopEndMs = null
                                        }
                                    },
                                    onSetLoopEnd = {
                                        val pos = controller?.currentPosition?.coerceAtLeast(0L) ?: positionMs
                                        val a = loopStartMs
                                        if (a == null) {
                                            loopStartMs = 0L
                                            if (pos > 300L) loopEndMs = pos
                                        } else if (pos > a + 300L) {
                                            loopEndMs = pos
                                        } else {
                                            Toast.makeText(context, "Точка B должна быть позже точки A", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    onClearAbLoop = {
                                        loopStartMs = null
                                        loopEndMs = null
                                    },
                                    onSelectQueueIndex = { index ->
                                        val mc = controller ?: return@NowPlayingScreen
                                        if (index in 0 until mc.mediaItemCount) {
                                            mc.seekToDefaultPosition(index)
                                            mc.play()
                                            activeQueue.getOrNull(index)?.let { selected ->
                                                currentTrack = selected
                                                durationMs = selected.durationMs
                                                positionMs = 0L
                                            }
                                        }
                                    },
                                    onRemoveQueueIndex = ::removeFromQueue,
                                    onMoveQueueItem = ::moveQueueItem,
                                    onShuffleUpcomingQueue = ::shuffleUpcomingQueue,
                                    onClearUpcomingQueue = ::clearUpcomingQueue,
                                    onSaveQueueAsPlaylist = ::saveQueueAsPlaylist,
                                    onNavigateToArtist = { artistName ->
                                        libraryNavTarget = "artist" to artistName
                                        isSwipeDragging = false
                                        dismissedBySwipe = false
                                        originIsMiniPlayer = true
                                        miniContainerRect?.let { originContainerRect = it }
                                        miniCoverRect?.let { originCoverRect = it }
                                        originCornerDp = 28f
                                        originCoverCornerDp = 22f
                                        isNowPlayingOpen = false
                                    },
                                    onNavigateToAlbum = { albumName ->
                                        libraryNavTarget = "album" to albumName
                                        isSwipeDragging = false
                                        dismissedBySwipe = false
                                        originIsMiniPlayer = true
                                        miniContainerRect?.let { originContainerRect = it }
                                        miniCoverRect?.let { originCoverRect = it }
                                        originCornerDp = 28f
                                        originCoverCornerDp = 22f
                                        isNowPlayingOpen = false
                                    },
                                    onPrevious = ::skipPrevious,
                                    onNext = ::skipNext,
                                    onSeekBy = { deltaMs ->
                                        val mc = controller ?: return@NowPlayingScreen
                                        val total = if (mc.duration > 0L) mc.duration else activeTrack.durationMs
                                        val targetPos = (mc.currentPosition + deltaMs).coerceIn(0L, total.coerceAtLeast(0L))
                                        lastSeekWallMs = android.os.SystemClock.elapsedRealtime()
                                        mc.seekTo(targetPos)
                                        positionMs = targetPos
                                    },
                                    onSeekToMs = { targetMs ->
                                        val mc = controller ?: return@NowPlayingScreen
                                        val total = if (mc.duration > 0L) mc.duration else activeTrack.durationMs
                                        val clamped = targetMs.coerceIn(0L, total.coerceAtLeast(0L))
                                        lastSeekWallMs = android.os.SystemClock.elapsedRealtime()
                                        mc.seekTo(clamped)
                                        positionMs = clamped
                                    },
                                    onSeekToFraction = { fraction ->
                                        val mc = controller ?: return@NowPlayingScreen
                                        val targetDuration = if (mc.duration > 0L) mc.duration else activeTrack.durationMs
                                        val targetPos = (targetDuration * fraction).toLong()
                                        lastSeekWallMs = android.os.SystemClock.elapsedRealtime()
                                        mc.seekTo(targetPos)
                                        positionMs = targetPos
                                    },
                                    onToggleShuffle = {
                                        val nextState = !shuffleEnabled
                                        shuffleEnabled = nextState
                                        prefs.edit().putBoolean("shuffle_enabled", nextState).commit()
                                        controller?.shuffleModeEnabled = nextState
                                    },
                                    onCycleRepeatMode = {
                                        val nextMode = when (repeatMode) {
                                            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                                            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                                            else -> Player.REPEAT_MODE_OFF
                                        }
                                        repeatMode = nextMode
                                        prefs.edit().putInt("repeat_mode_int", nextMode).commit()
                                        controller?.repeatMode = nextMode
                                    },
                                    onCycleMonetMode = ::cycleMonet
                                )
                            }
                        }

                    if (showCreatePlaylistDialog) {
                        AlertDialog(
                            onDismissRequest = { showCreatePlaylistDialog = false },
                            title = { Text("Новый плейлист") },
                            text = {
                                OutlinedTextField(
                                    value = newPlaylistName,
                                    onValueChange = { newPlaylistName = it },
                                    singleLine = true,
                                    placeholder = { Text("Название плейлиста") }
                                )
                            },
                            confirmButton = {
                                TextButton(
                                    onClick = {
                                        val cleanName = newPlaylistName.trim()
                                        if (cleanName.isNotEmpty()) {
                                            val seedTrack = playlistTargetTrack ?: activeTrack
                                            val initialIds = seedTrack?.id?.let { listOf(it) } ?: emptyList()
                                            val created = UserPlaylist(
                                                id = UUID.randomUUID().toString(),
                                                name = cleanName,
                                                trackIds = initialIds
                                            )
                                            savePlaylists(playlists + created)
                                            newPlaylistName = ""
                                        }
                                        showCreatePlaylistDialog = false
                                    }
                                ) {
                                    Text("Создать")
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { showCreatePlaylistDialog = false }) {
                                    Text("Отмена")
                                }
                            }
                        )
                    }

                    val targetRename = renamingPlaylist
                    if (targetRename != null) {
                        AlertDialog(
                            onDismissRequest = { renamingPlaylist = null },
                            title = { Text("Переименовать плейлист") },
                            text = {
                                OutlinedTextField(
                                    value = renameText,
                                    onValueChange = { renameText = it },
                                    singleLine = true,
                                    placeholder = { Text("Новое название") }
                                )
                            },
                            confirmButton = {
                                TextButton(
                                    onClick = {
                                        val clean = renameText.trim()
                                        if (clean.isNotEmpty()) {
                                            savePlaylists(
                                                playlists.map {
                                                    if (it.id == targetRename.id) it.copy(name = clean) else it
                                                }
                                            )
                                        }
                                        renamingPlaylist = null
                                    }
                                ) {
                                    Text("Сохранить")
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { renamingPlaylist = null }) {
                                    Text("Отмена")
                                }
                            }
                        )
                    }

                    val targetPlaylistTrack = playlistTargetTrack ?: activeTrack
                    if (showAddToPlaylistDialog && targetPlaylistTrack != null) {
                        AlertDialog(
                            onDismissRequest = { showAddToPlaylistDialog = false },
                            title = { Text("Добавить в плейлист") },
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    playlists.forEach { playlist ->
                                        val alreadyIn = targetPlaylistTrack.id in playlist.trackIds
                                        val rowInt = remember { MutableInteractionSource() }
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .sonoraPressScale(rowInt, 0.96f)
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable(interactionSource = rowInt, indication = null) {
                                                    val updatedList = playlists.map { item ->
                                                        if (item.id == playlist.id) {
                                                            val newIds = if (alreadyIn) {
                                                                item.trackIds - targetPlaylistTrack.id
                                                            } else {
                                                                item.trackIds + targetPlaylistTrack.id
                                                            }
                                                            item.copy(trackIds = newIds)
                                                        } else {
                                                            item
                                                        }
                                                    }
                                                    savePlaylists(updatedList)
                                                    showAddToPlaylistDialog = false
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(playlist.name)
                                                Text(if (alreadyIn) "✓" else "+")
                                            }
                                        }
                                    }
                                    TextButton(
                                        onClick = {
                                            showAddToPlaylistDialog = false
                                            showCreatePlaylistDialog = true
                                        }
                                    ) {
                                        Text("+ Новый плейлист")
                                    }
                                }
                            },
                            confirmButton = {
                                TextButton(onClick = { showAddToPlaylistDialog = false }) {
                                    Text("Закрыть")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
}

private fun saveCachedTracksToDisk(context: Context, list: List<LocalTrack>) {
    try {
        val arr = JSONArray()
        list.forEach { t ->
            val obj = JSONObject()
            obj.put("id", t.id)
            obj.put("title", t.title)
            obj.put("artist", t.artist)
            obj.put("album", t.album)
            obj.put("durationMs", t.durationMs)
            obj.put("contentUri", t.contentUri.toString())
            obj.put("artworkUri", t.artworkUri?.toString() ?: "")
            obj.put("folderName", t.folderName)
            obj.put("formatLabel", t.formatLabel)
            obj.put("bitrateKbps", t.bitrateKbps)
            obj.put("sampleRateHz", t.sampleRateHz)
            obj.put("dateAddedSec", t.dateAddedSec)
            arr.put(obj)
        }
        File(context.filesDir, "library_cache.json").writeText(arr.toString())
    } catch (_: Exception) {
    }
}

private fun loadCachedTracksFromDisk(context: Context): List<LocalTrack> {
    val file = File(context.filesDir, "library_cache.json")
    if (!file.exists()) return emptyList()
    return try {
        val arr = JSONArray(file.readText())
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val artRaw = obj.optString("artworkUri", "")
                add(
                    LocalTrack(
                        id = obj.getLong("id"),
                        title = obj.getString("title"),
                        artist = obj.getString("artist"),
                        album = obj.getString("album"),
                        durationMs = obj.getLong("durationMs"),
                        contentUri = Uri.parse(obj.getString("contentUri")),
                        artworkUri = if (artRaw.isNotBlank()) Uri.parse(artRaw) else null,
                        folderName = obj.getString("folderName"),
                        formatLabel = obj.getString("formatLabel"),
                        bitrateKbps = obj.optInt("bitrateKbps", 320),
                        sampleRateHz = obj.optInt("sampleRateHz", 44100),
                        dateAddedSec = obj.optLong("dateAddedSec", 0L)
                    )
                )
            }
        }
    } catch (_: Exception) {
        emptyList()
    }
}

private fun extractArtworkBytesAndBitmap(
    context: Context,
    track: LocalTrack
): Triple<ByteArray, Bitmap, Uri>? {
    val coverDir = File(context.cacheDir, "covers").apply { mkdirs() }
    val cacheKey = track.contentUri.toString().hashCode().toString()
    val cachedFile = File(coverDir, "art_$cacheKey.jpg")

    if (cachedFile.exists() && cachedFile.length() > 0L) {
        val bytes = try {
            cachedFile.readBytes()
        } catch (_: Exception) {
            null
        }
        val bmp = if (bytes != null) BitmapFactory.decodeByteArray(bytes, 0, bytes.size) else null
        if (bytes != null && bmp != null) {
            return Triple(bytes, bmp, Uri.fromFile(cachedFile))
        }
    }

    val retriever = MediaMetadataRetriever()
    return try {
        retriever.setDataSource(context, track.contentUri)
        val rawBytes = retriever.embeddedPicture ?: return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
        val maxSide = maxOf(bounds.outWidth, bounds.outHeight)
        val sampleSize = if (maxSide > 720) maxSide / 720 else 1
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize.coerceAtLeast(1) }
        val bmp = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts) ?: return null

        val outStream = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.JPEG, 85, outStream)
        val jpegBytes = outStream.toByteArray()
        try {
            FileOutputStream(cachedFile).use { it.write(jpegBytes) }
        } catch (_: Exception) {
        }
        Triple(jpegBytes, bmp, Uri.fromFile(cachedFile))
    } catch (_: Exception) {
        null
    } finally {
        try {
            retriever.release()
        } catch (_: Exception) {
        }
    }
}

private fun loadPlaylistsFromPrefs(rawJson: String?): List<UserPlaylist> {
    if (rawJson.isNullOrBlank()) return emptyList()
    return try {
        val arr = JSONArray(rawJson)
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val idsArr = obj.optJSONArray("trackIds") ?: JSONArray()
                val ids = buildList {
                    for (j in 0 until idsArr.length()) {
                        add(idsArr.getLong(j))
                    }
                }
                add(
                    UserPlaylist(
                        id = obj.optString("id", UUID.randomUUID().toString()),
                        name = obj.optString("name", "Плейлист"),
                        trackIds = ids
                    )
                )
            }
        }
    } catch (_: Exception) {
        emptyList()
    }
}

private fun encodePlaylistsToJson(list: List<UserPlaylist>): String {
    val arr = JSONArray()
    list.forEach { playlist ->
        val obj = JSONObject()
        obj.put("id", playlist.id)
        obj.put("name", playlist.name)
        val idsArr = JSONArray()
        playlist.trackIds.forEach { idsArr.put(it) }
        obj.put("trackIds", idsArr)
        arr.put(obj)
    }
    return arr.toString()
}

private fun resolveExternalTrack(context: Context, uri: Uri): LocalTrack? {
    var displayName: String? = null
    try {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) displayName = cursor.getString(idx)
                }
            }
    } catch (_: Exception) {
    }

    val retriever = MediaMetadataRetriever()
    return try {
        retriever.setDataSource(context, uri)
        val rawTitle = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
        val rawArtist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
        val rawAlbum = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
        val rawDuration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
        val rawBitrate = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)?.toIntOrNull()?.div(1000) ?: 0
        val rawSampleRate = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_SAMPLERATE)?.toIntOrNull() ?: 44100
        } else {
            44100
        }
        val ext = (displayName ?: uri.lastPathSegment ?: "").substringAfterLast('.', "").uppercase()
        val format = when (ext) {
            "FLAC", "MP3", "WAV", "M4A", "AAC", "OGG", "OPUS", "DSF", "DFF", "ALAC", "APE", "WV" -> ext
            else -> "AUDIO"
        }
        val fallbackName = (displayName ?: uri.lastPathSegment ?: "Аудиофайл").substringBeforeLast('.')
        LocalTrack(
            id = -(uri.toString().hashCode().toLong() and 0x7FFFFFFFL).coerceAtLeast(1L),
            title = rawTitle?.takeIf { it.isNotBlank() } ?: fallbackName,
            artist = rawArtist?.takeIf { it.isNotBlank() } ?: "Неизвестный исполнитель",
            album = rawAlbum?.takeIf { it.isNotBlank() } ?: "Внешний файл",
            durationMs = rawDuration.coerceAtLeast(0L),
            contentUri = uri,
            artworkUri = null,
            folderName = "Внешние",
            formatLabel = format,
            bitrateKbps = rawBitrate,
            sampleRateHz = rawSampleRate,
            dateAddedSec = System.currentTimeMillis() / 1000L
        )
    } catch (_: Exception) {
        val fallbackName = (displayName ?: uri.lastPathSegment ?: "Аудиофайл").substringBeforeLast('.')
        LocalTrack(
            id = -(uri.toString().hashCode().toLong() and 0x7FFFFFFFL).coerceAtLeast(1L),
            title = fallbackName,
            artist = "Внешний файл",
            album = "Sonora",
            durationMs = 0L,
            contentUri = uri,
            artworkUri = null,
            folderName = "Внешние",
            formatLabel = "AUDIO",
            bitrateKbps = 0,
            sampleRateHz = 44100,
            dateAddedSec = System.currentTimeMillis() / 1000L
        )
    } finally {
        try {
            retriever.release()
        } catch (_: Exception) {
        }
    }
}
