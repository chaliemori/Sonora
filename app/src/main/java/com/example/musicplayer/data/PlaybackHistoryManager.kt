package com.example.musicplayer.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class PlaybackHistoryEntry(
    val trackId: Long,
    val title: String,
    val artist: String,
    val album: String,
    val playedAtMs: Long
)

data class AlbumOfTheDay(
    val albumName: String,
    val artistName: String,
    val tracks: List<LocalTrack>,
    val daysSinceLastPlay: Int?
)

object PlaybackHistoryManager {
    private const val HISTORY_FILE = "playback_history_v1.json"
    private const val PREFS_NAME = "music_player_prefs"
    private const val KEY_AOTD_DATE = "aotd_date_str"
    private const val KEY_AOTD_ALBUM = "aotd_album_name"
    private const val MAX_ENTRIES = 400

    var entries by mutableStateOf<List<PlaybackHistoryEntry>>(emptyList())
        private set

    @Volatile
    private var loaded = false

    fun ensureLoaded(context: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            val file = File(context.applicationContext.filesDir, HISTORY_FILE)
            if (file.exists()) {
                entries = runCatching {
                    val arr = JSONArray(file.readText())
                    buildList {
                        for (i in 0 until arr.length()) {
                            val obj = arr.optJSONObject(i) ?: continue
                            add(
                                PlaybackHistoryEntry(
                                    trackId = obj.getLong("trackId"),
                                    title = obj.optString("title", "Без названия"),
                                    artist = obj.optString("artist", ""),
                                    album = obj.optString("album", ""),
                                    playedAtMs = obj.getLong("playedAtMs")
                                )
                            )
                        }
                    }
                }.getOrDefault(emptyList())
            }
            loaded = true
        }
    }

    fun recordPlayback(context: Context, track: LocalTrack) {
        ensureLoaded(context)
        val now = System.currentTimeMillis()
        val latest = entries.firstOrNull()
        if (latest != null && latest.trackId == track.id && (now - latest.playedAtMs) < 120_000L) {
            return
        }
        val newEntry = PlaybackHistoryEntry(
            trackId = track.id,
            title = track.title,
            artist = track.artist,
            album = track.album,
            playedAtMs = now
        )
        val updated = (listOf(newEntry) + entries).take(MAX_ENTRIES)
        entries = updated
        saveToDisk(context, updated)
    }

    fun clearHistory(context: Context) {
        entries = emptyList()
        saveToDisk(context, emptyList())
    }

    private fun saveToDisk(context: Context, list: List<PlaybackHistoryEntry>) {
        runCatching {
            val arr = JSONArray()
            list.forEach { e ->
                val obj = JSONObject()
                obj.put("trackId", e.trackId)
                obj.put("title", e.title)
                obj.put("artist", e.artist)
                obj.put("album", e.album)
                obj.put("playedAtMs", e.playedAtMs)
                arr.put(obj)
            }
            File(context.applicationContext.filesDir, HISTORY_FILE).writeText(arr.toString())
        }
    }

    fun formatExactTime(timestampMs: Long): String {
        return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestampMs))
    }

    fun formatDayHeader(timestampMs: Long): String {
        val calTarget = Calendar.getInstance().apply { timeInMillis = timestampMs }
        val calNow = Calendar.getInstance()
        val sameYear = calTarget.get(Calendar.YEAR) == calNow.get(Calendar.YEAR)
        val dayDiff = calNow.get(Calendar.DAY_OF_YEAR) - calTarget.get(Calendar.DAY_OF_YEAR)
        return when {
            sameYear && dayDiff == 0 -> "Сегодня"
            sameYear && dayDiff == 1 -> "Вчера"
            sameYear -> SimpleDateFormat("d MMMM", Locale("ru")).format(Date(timestampMs))
            else -> SimpleDateFormat("d MMM yyyy", Locale("ru")).format(Date(timestampMs))
        }
    }

    fun resolveAlbumOfTheDay(
        context: Context,
        tracks: List<LocalTrack>,
        forceReroll: Boolean = false
    ): AlbumOfTheDay? {
        ensureLoaded(context)
        val albumsMap = tracks
            .filter { it.album.isNotBlank() && !it.album.equals("Внешний файл", true) }
            .groupBy { it.album.trim() }
            .filterValues { it.size >= 2 }
        if (albumsMap.isEmpty()) return null

        val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val sp = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedDate = sp.getString(KEY_AOTD_DATE, null)
        val savedAlbum = sp.getString(KEY_AOTD_ALBUM, null)

        val now = System.currentTimeMillis()
        val lastPlayedByAlbum = mutableMapOf<String, Long>()
        entries.forEach { entry ->
            val alb = entry.album.trim()
            if (alb.isNotEmpty() && alb !in lastPlayedByAlbum) {
                lastPlayedByAlbum[alb] = entry.playedAtMs
            }
        }

        val chosenName: String = if (!forceReroll && savedDate == todayKey && savedAlbum != null && savedAlbum in albumsMap) {
            savedAlbum
        } else {
            // Сортируем альбомы по давности прослушивания (сначала те, что никогда не слушались или слушались давно)
            val ranked = albumsMap.keys.sortedBy { alb -> lastPlayedByAlbum[alb] ?: 0L }
            val topPool = ranked.take((ranked.size / 2).coerceAtLeast(1).coerceAtMost(8))
            val candidates = if (forceReroll && topPool.size > 1 && savedAlbum != null) {
                topPool.filterNot { it == savedAlbum }
            } else {
                topPool
            }
            val picked = candidates.random()
            sp.edit()
                .putString(KEY_AOTD_DATE, todayKey)
                .putString(KEY_AOTD_ALBUM, picked)
                .apply()
            picked
        }

        val albumTracks = albumsMap[chosenName] ?: return null
        val leadArtist = albumTracks.firstOrNull()?.artist?.takeIf { it.isNotBlank() } ?: "Разные исполнители"
        val lastTs = lastPlayedByAlbum[chosenName]
        val daysAgo = lastTs?.let { ((now - it) / 86_400_000L).toInt().coerceAtLeast(0) }

        return AlbumOfTheDay(
            albumName = chosenName,
            artistName = leadArtist,
            tracks = albumTracks,
            daysSinceLastPlay = daysAgo
        )
    }
}
