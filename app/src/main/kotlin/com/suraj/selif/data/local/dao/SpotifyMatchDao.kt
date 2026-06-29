package com.suraj.selif.data.local.dao

/**
 * Selif — Spotify Match DAO (Room)
 * Stores manual overrides for Spotify→YouTube track matching
 */

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.suraj.selif.data.local.entity.SpotifyMatchEntity

@Dao
interface SpotifyMatchDao {

    @Query("SELECT * FROM spotify_matches WHERE spotifyTrackId = :spotifyTrackId")
    suspend fun getMatch(spotifyTrackId: String): SpotifyMatchEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatch(match: SpotifyMatchEntity)

    @Query("SELECT * FROM spotify_matches WHERE youtubeVideoId = :youtubeVideoId")
    suspend fun getMatchByYoutubeId(youtubeVideoId: String): SpotifyMatchEntity?

    @Query("DELETE FROM spotify_matches WHERE spotifyTrackId = :spotifyTrackId")
    suspend fun deleteMatch(spotifyTrackId: String)

    @Query("SELECT * FROM spotify_matches")
    suspend fun getAllMatches(): List<SpotifyMatchEntity>
}
