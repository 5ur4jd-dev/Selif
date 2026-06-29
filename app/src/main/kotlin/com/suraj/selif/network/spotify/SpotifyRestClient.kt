package com.suraj.selif.network.spotify

/**
 * Selif — Spotify REST API Client
 * Fetches user's top artists, tracks, and listening history.
 * Phase 3 feature — stub for Phase 1.
 */

import retrofit2.Retrofit
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class SpotifyRestClient @Inject constructor(
    @Named("spotify") private val retrofit: Retrofit
) {
    init {
        Timber.d("SpotifyRestClient initialized — Phase 3 feature")
    }

    // TODO: Implement user profile fetch
    // TODO: Implement top artists fetch
    // TODO: Implement top tracks fetch
    // TODO: Implement recently played fetch
}
