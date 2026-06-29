package com.suraj.selif.matching

/**
 * Selif — Match Scorer
 * Scores the similarity between a Spotify track and a YouTube Music candidate.
 * Phase 3 feature — stub for Phase 1.
 */

import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MatchScorer @Inject constructor() {
    init {
        Timber.d("MatchScorer initialized — Phase 3 feature")
    }

    // TODO: Implement title similarity scoring (Levenshtein, etc.)
    // TODO: Implement artist name matching
    // TODO: Implement duration comparison
    // TODO: Combine scores into final confidence value
}
