package com.suraj.selif.data.repository

/**
 * Selif — Lyrics Repository
 * Manages lyrics fetching and caching.
 * Phase 5 feature — stub for Phase 1.
 */

import com.suraj.selif.network.lyrics.LyricsApiClient
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LyricsRepository @Inject constructor(
    private val lyricsApiClient: LyricsApiClient
) {
    init {
        Timber.d("LyricsRepository initialized — Phase 5 feature")
    }

    // TODO: Implement lyrics fetching in Phase 5
    // TODO: Implement lyrics caching
}
