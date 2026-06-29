package com.suraj.selif.data.local.entity

/**
 * Selif — Spotify Match Entity (Room)
 * Stores manual overrides for Spotify → YouTube Music track matching
 */

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "spotify_matches",
    indices = [Index(value = ["spotifyTrackId"], unique = true)]
)
data class SpotifyMatchEntity(
    @PrimaryKey
    val spotifyTrackId: String,
    val spotifyTrackName: String,
    val spotifyArtistName: String,
    val youtubeVideoId: String,  // Manual override target
    val youtubeTitle: String?,
    val youtubeArtistName: String?,
    val matchConfidence: Float = 1.0f,  // 1.0 = manual override
    val createdAt: Long = System.currentTimeMillis()
)
