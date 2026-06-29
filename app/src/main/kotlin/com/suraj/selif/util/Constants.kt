package com.suraj.selif.util

/**
 * Selif — Application Constants
 */

object Constants {

    // App Info
    const val APP_NAME = "Selif"
    const val DEVELOPER_NAME = "Suraj"
    const val DEVELOPER_PORTFOLIO = "https://mrsuraj.rf.gd"
    const val DEVELOPER_GITHUB = "https://github.com/5ur4jd-dev"
    const val COPYRIGHT = "© 2026 Suraj"

    // YouTube Music / InnerTube
    const val INNERTUBE_BASE_URL = "https://music.youtube.com/youtubei/v1/"
    const val INNERTUBE_API_KEY = "AIzaSyC9XL3ZjWDDXDd8sCcwZMkD1IhdxSYLHwE"
    const val INNERTUBE_CLIENT_NAME = "WEB_REMIX"
    const val INNERTUBE_CLIENT_VERSION = "1.20231204.01.00"
    const val INNERTUBE_USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
    const val INNERTUBE_VISITOR_ID = ""

    // Spotify
    const val SPOTIFY_CLIENT_ID = "YOUR_SPOTIFY_CLIENT_ID" // Replace with your own
    const val SPOTIFY_REDIRECT_URI = "selif://spotify-callback"
    const val SPOTIFY_AUTH_URL = "https://accounts.spotify.com/authorize"
    const val SPOTIFY_TOKEN_URL = "https://accounts.spotify.com/api/token"
    const val SPOTIFY_API_URL = "https://api.spotify.com/v1/"
    const val SPOTIFY_SCOPES = "user-top-read user-read-recently-played user-read-private"

    // Playback
    const val PLAYBACK_CHANNEL_ID = "selif_playback_channel"
    const val PLAYBACK_NOTIFICATION_ID = 1001
    const val MEDIA_SESSION_TAG = "SelifMediaSession"

    // Database
    const val DATABASE_NAME = "selif_database"
    const val DATABASE_VERSION = 1

    // DataStore
    const val DATASTORE_NAME = "selif_preferences"

    // Cache
    const val SEARCH_CACHE_DURATION_MS = 5 * 60 * 1000L // 5 minutes
    const val METADATA_CACHE_DURATION_MS = 30 * 60 * 1000L // 30 minutes

    // Audio
    const val AUDIO_QUALITY_LOW = "low"
    const val AUDIO_QUALITY_MEDIUM = "medium"
    const val AUDIO_QUALITY_HIGH = "high"
    const val DEFAULT_AUDIO_QUALITY = AUDIO_QUALITY_MEDIUM
}
