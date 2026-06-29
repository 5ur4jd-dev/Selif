package com.suraj.selif.matching

/**
 * Selif — Track Matcher
 * Fuzzy-matches Spotify tracks to YouTube Music results.
 * Phase 3 feature — stub for Phase 1.
 */

import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TrackMatcher @Inject constructor() {
    init {
        Timber.d("TrackMatcher initialized — Phase 3 feature")
    }

    // TODO: Implement fuzzy matching logic in Phase 3
    // TODO: Integrate with MatchScorer for confidence scoring
    // TODO: Check ManualOverrideStore before running fuzzy match
}
