# Selif

**A YouTube Music streaming client for Android, personalized with Spotify listening data.**

Developed by **Suraj**  
Portfolio: [https://mrsuraj.rf.gd](https://mrsuraj.rf.gd)  
GitHub: [@5ur4jd-dev](https://github.com/5ur4jd-dev)

---

## Overview

Selif is an original Android music streaming application that lets you search and stream music from YouTube Music's catalog while building personalized recommendations using your Spotify listening data. No Spotify Premium subscription is required for playback — all audio streams through YouTube Music.

**This is an original implementation**, built entirely from scratch. It is concept-inspired by the idea of combining YouTube Music's streaming catalog with Spotify's personalization data, but contains **zero copied code** from any existing project.

---

## Features (Phase 1 — Current)

- **Search & Stream**: Search YouTube Music and stream audio in real-time
- **Background Playback**: Persistent playback service with notification controls
- **Now Playing Screen**: Full-screen player with scrubber, queue, shuffle, repeat
- **Material 3 UI**: Modern Compose interface with dynamic theming support
- **Dark/Light/Black Themes**: Full theme customization including AMOLED black mode
- **Library**: Liked songs, recently played, playlist management

## Upcoming Features

- **Phase 2**: Browse, albums, artists, enhanced home feed
- **Phase 3**: Spotify integration for personalized recommendations
- **Phase 4**: Custom recommendation engine (Selif Mix)
- **Phase 5**: Offline downloads, lyrics, onboarding, polish

---

## Architecture

| Layer | Technology |
|-------|-----------|
| UI | Jetpack Compose + Material 3 |
| DI | Hilt |
| Networking | Retrofit + OkHttp + Kotlin Serialization |
| Database | Room |
| Preferences | DataStore |
| Playback | Media3 / ExoPlayer |
| Image Loading | Coil |

---

## Tech Stack

- **Language**: Kotlin
- **Min SDK**: 26 (Android 8.0)
- **Target SDK**: 35
- **Architecture**: MVVM with Repository pattern
- **Async**: Kotlin Coroutines + Flow
- **Build**: Gradle with Kotlin DSL + Version Catalog

---

## Building

```bash
# Clone the repository
git clone https://github.com/5ur4jd-dev/selif.git
cd selif

# Build the project
./gradlew assembleDebug
```

### Requirements

- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17
- Android SDK 35

---

## Configuration

### Spotify Integration (Phase 3)

To enable Spotify personalization:

1. Create a Spotify app at [developer.spotify.com](https://developer.spotify.com)
2. Add your redirect URI: `selif://spotify-callback`
3. Add your Client ID to `Constants.kt`:

```kotlin
const val SPOTIFY_CLIENT_ID = "your_client_id_here"
```

---

## License

This project is licensed under the MIT License — see the [LICENSE](LICENSE) file for details.

This is an **original, from-scratch implementation**. It is not a fork of any existing project and does not contain GPL-licensed code.

---

## Credits

- **Suraj** — Developer & Designer
- **YouTube Music** — Streaming catalog (via InnerTube)
- **Spotify** — Personalization data source

Third-party libraries used are listed in the app's About screen with their respective Apache 2.0 licenses.

---

## Legal

- Selif does not host any audio content. All streams are fetched from YouTube Music's public API.
- Spotify data is used for personalization only — Selif does not stream audio from Spotify.
- Users are responsible for complying with YouTube's Terms of Service.

---

© 2026 Suraj. All rights reserved.
