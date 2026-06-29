package com.suraj.selif.network.spotify

/**
 * Selif — Spotify GraphQL Client
 * Unofficial GraphQL endpoints for additional Spotify data.
 * Phase 3 feature — stub for Phase 1.
 */

import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SpotifyGraphQLClient @Inject constructor() {
    init {
        Timber.d("SpotifyGraphQLClient initialized — Phase 3 feature")
    }

    // TODO: Implement GraphQL queries for artist metadata in Phase 3
}
