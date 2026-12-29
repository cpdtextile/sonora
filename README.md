# SONORA — Premium Offline Android Music Player

SONORA is a native Android offline music player built with **Kotlin**, **Jetpack Compose**, **AndroidX Media3 ExoPlayer**, **MediaSession**, **Room**, **DataStore**, and **Coil**. It plays locally stored audio files without internet, accounts, subscriptions, or telemetry.

## Features Implemented
- **Anti-Slop Design System**: Deep charcoal Hi-Fi dark theme (`#0E0F11`), warm white primary typography (`#F2EFE9`), warm paper light mode, system theme support, and user-selectable accent colors.
- **Five-Destination Navigation**: Home, Library, Search, Playlists, and Settings with a persistent Mini-Player.
- **Local Music Library**: Android MediaStore discovery organized by Songs, Albums, Artists, Genres, and Folders with metadata fallback handling and rescan action.
- **Media3 Playback Engine**: ExoPlayer background playback service (`SonoraPlaybackService`), `MediaSession` lock-screen/notification/Bluetooth controls, audio focus handling, queue management, shuffle, repeat (Off/One/All), and playback speed (`0.5x`–`2.0x`).
- **Now Playing Screen**: Full artwork display, seek timeline, favorites toggle, sleep timer dialog, and track file information dialog.
- **Room Persistence**: Playlists, favorites, play counts, recently played timestamps, hidden tracks, search history, and track lyrics storage.
- **DataStore Preferences**: Theme mode, accent color, playback speed, visualizer preferences, and last playback state.
- **LRC Lyrics Parser**: Timestamped `.lrc` parser with unit test (`LrcParserTest.kt`).
- **Audio Effects Utility**: Hardware-checked `Equalizer` and `BassBoost` wrapper (`AudioEffectManager.kt`).
- **Sleep Timer**: Reliable coroutine countdown timer integrated with playback pause.
- **GitHub Actions CI**: `.github/workflows/android-build.yml` builds and uploads `app/build/outputs/apk/debug/app-debug.apk`.

## Requirements
- Android Studio Ladybug (2024.2+) or newer
- JDK 17
- Android SDK API 35 (minSdk 26 / Android 8.0+)

## Build with GitHub Actions
1. Create a GitHub repository and upload the contents of the `SONORA/` folder (with `.github/workflows/android-build.yml` at the repository root).
2. Open the **Actions** tab and run **SONORA Android Build** (or push to `main`/`develop`).
3. Download the **SONORA-debug-apk** artifact containing `app/build/outputs/apk/debug/app-debug.apk`.

## Validation Status
- **Build Status**: `NOT RUN` (Android SDK and Gradle daemon are not available in the generation environment).
- **Gradle Wrapper Note**: `gradle-wrapper.jar` is intentionally omitted rather than fabricated. GitHub Actions uses `gradle/actions/setup-gradle@v4` with Gradle `8.9`, and local Android Studio users can run `gradle wrapper` once if needed.

## Known Limitations
- Full UI screens for custom equalizer sliders, LRC lyric file picker/editing, and live FFT visualizer canvas are structured via backend helpers (`AudioEffectManager`, `LrcParser`) and can be wired to dedicated modal sheets in a subsequent pass.
- Crossfade is not enabled by default to preserve deterministic Media3 gapless playback.
