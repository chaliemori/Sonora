<div align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.png" width="96" height="96" alt="Sonora" />
  <h1>Sonora</h1>
  <p>Offline music player for Android.</p>
  <p><a href="README.md">English</a> / <a href="README.ru.md">Русский</a></p>
</div>

A simple local audio player built with Jetpack Compose and Media3. No ads, no analytics. Network is used only for link import and metadata lookups.

## Features

- Plays local audio (FLAC, WAV, MP3, AAC, M4A, OGG, OPUS) in the background with media notification controls.
- Dynamic Material 3 theming that picks colors from the current album cover, system wallpaper, or a custom color, plus an AMOLED black mode.
- Wavy seek bar, swipe down to close the player, and swipe left/right on the cover to switch tracks.
- Shows codec, bitrate, and sample rate on the player screen.
- Scans your device and selected folders, with search, A–Z sorting, favorites, custom playlists, and a sleep timer.
- Import individual files via multi-select picker and via the share sheet from other apps.
- Import from streaming services: paste links from VK, Spotify, Apple Music, Yandex Music, Deezer, YouTube Music, SoundCloud, Tidal, Bandcamp — Sonora reads public metadata, finds those tracks in your library and builds a playlist from them. Direct download only works when a link serves an open audio file; DRM platforms open in their own app.
- Equalizer with two modes. Quick: the system graphic EQ with 13 presets. Pro: a parametric DSP with 2–16 bands, Peak/LowShelf/HighShelf/HPF/LPF/Notch filters, snapped values, a 3–15 dB gain limit, auto headroom against clipping with a peak-frequency hint, A/B curve comparison, tube-style saturation, headphone crossfeed, channel balance, stereo width, mono and loudness normalization. Presets export and import as JSON.
- Adapts to landscape mode with a two-column player and a side navigation bar (can be placed on the left or right in settings).

## Build

Requires Android SDK (API 35) and JDK 17:

```bash
git clone https://github.com/chaliemori/Sonora.git
cd Sonora
gradle assembleDebug
```

For a release build:

```bash
gradle assembleRelease
```
