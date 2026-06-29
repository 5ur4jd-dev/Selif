package com.suraj.selif.matching

/**
 * Selif — Manual Override Store
 * Stores user-corrected Spotify→YouTube Music matches in local database.
 * Phase 3 feature — stub for Phase 1.
 */

import com.suraj.selif.data.local.dao.SpotifyMatchDao
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ManualOverrideStore @Inject constructor(
    private val spotifyMatchDao: SpotifyMatchDao
) {
    init {
        Timber.d("ManualOverrideStore initialized — Phase 3 feature")
    }

    // TODO: Implement manual override CRUD in Phase 3
    // TODO: Provide fallback when automatic matching fails
}
