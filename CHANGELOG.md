# Changelog

All notable changes to Selif will be documented in this file.

## [1.0.0-alpha01] — 2026-06-21

### Phase 1 — Core Playback

- Initial project setup with Gradle version catalogs
- Hilt dependency injection configuration
- Room database with Song, Artist, Album, Playlist, and SpotifyMatch entities
- DataStore for user preferences (theme, audio quality, Spotify tokens)
- InnerTube client for YouTube Music search and streaming
- Media3 ExoPlayer-based playback service with MediaSession
- PlayerConnection with Flow-based state observation
- Queue manager with shuffle and repeat support
- Sleep timer functionality
- Material 3 Compose UI with dynamic theming
- Home screen with recently played section
- Search screen with debounced real-time search
- Now Playing screen with full playback controls
- Library screen with liked songs
- Settings with Appearance (theme selection) and About screen
- Copyright notice and developer attribution throughout

### Added
- Search and stream from YouTube Music
- Background playback with notification
- Light / Dark / Black (AMOLED) / System themes
- Dynamic color support (Android 12+)
- Basic library management

### Known Issues
- Spotify integration not yet implemented (Phase 3)
- Offline downloads not yet implemented (Phase 5)
- Lyrics not yet implemented (Phase 5)
- Home feed recommendations are placeholder (Phase 2/4)

---

## Upcoming

### Phase 2 — Search, Library, Browse
- Enhanced home feed with curated sections
- Album, Artist, and Playlist detail screens
- Improved browse functionality

### Phase 3 — Spotify Integration
- Spotify OAuth login flow
- Top artists, tracks, and genre affinity fetching
- Track matching between Spotify and YouTube Music

### Phase 4 — Recommendation Engine
- Custom AffinityScorer
- Selif Mix (personalized radio)
- Smart queue generation

### Phase 5 — Offline & Polish
- Offline downloads (with ToS disclosure)
- Lyrics display
- Onboarding flow
- Final UI polish

---

© 2026 Suraj — https://mrsuraj.rf.gd
