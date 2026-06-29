package com.suraj.selif.network.spotify

/**
 * Selif — Spotify Authentication Client
 * Handles OAuth flow and token management.
 * Phase 3 feature — stub for Phase 1.
 */

import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SpotifyAuthClient @Inject constructor(
    private val okHttpClient: OkHttpClient,
    private val json: Json
) {
    init {
        Timber.d("SpotifyAuthClient initialized — Phase 3 feature")
    }

    // TODO: Implement Spotify OAuth WebView flow in Phase 3
    // TODO: Implement token refresh
    // TODO: Implement PKCE flow
}
