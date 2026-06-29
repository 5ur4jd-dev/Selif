package com.suraj.selif.network.lyrics

/**
 * Selif — Lyrics API Client
 * Fetches synchronized lyrics for songs.
 * Phase 5 feature — stub for Phase 1.
 *
 * NOTE: A lyrics provider will be selected during Phase 5 implementation.
 * Must use a provider with a usable public/free API, not a scraped source.
 */

import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LyricsApiClient @Inject constructor(
    private val okHttpClient: OkHttpClient,
    private val json: Json
) {
    init {
        Timber.d("LyricsApiClient initialized — Phase 5 feature")
    }

    // TODO: Implement lyrics fetching in Phase 5
    // TODO: Select appropriate lyrics API provider
}
