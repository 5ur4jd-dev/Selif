package com.suraj.selif.data.repository

/**
 * Selif — Spotify Repository
 * Manages Spotify personalization data.
 * Phase 3 feature — stub for Phase 1.
 */

import com.suraj.selif.data.datastore.UserPreferences
import com.suraj.selif.network.spotify.SpotifyAuthClient
import com.suraj.selif.network.spotify.SpotifyRestClient
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SpotifyRepository @Inject constructor(
    private val authClient: SpotifyAuthClient,
    private val restClient: SpotifyRestClient,
    private val userPreferences: UserPreferences
) {
    init {
        Timber.d("SpotifyRepository initialized — Phase 3 feature")
    }

    // TODO: Implement Spotify login flow in Phase 3
    // TODO: Implement top artists/tracks fetching
    // TODO: Implement genre affinity calculation
    // TODO: Implement periodic data sync
}
