package com.suraj.selif.data.repository

/**
 * Selif — Music Repository (Unified)
 * Combines YouTube Music and (future) Spotify data sources
 * into a single interface for the UI layer.
 */

import com.suraj.selif.data.local.entity.SongEntity
import com.suraj.selif.network.ytmusic.InnerTubeSong
import com.suraj.selif.util.NetworkResult
import com.suraj.selif.util.map as networkMap
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Unified song model for the UI layer
 */
data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val artistId: String?,
    val album: String?,
    val albumId: String?,
    val durationMs: Long,
    val thumbnailUrl: String,
    val videoId: String,
    val liked: Boolean = false,
    val explicit: Boolean = false
)

@Singleton
class MusicRepository @Inject constructor(
    private val youTubeMusicRepository: YouTubeMusicRepository
) {

    // ============================================================
    // Search
    // ============================================================

    suspend fun search(query: String): NetworkResult<List<Song>> {
        return youTubeMusicRepository.searchSongs(query).networkMap { songs ->
            songs.map { it.toSong() }
        }
    }

    // ============================================================
    // Playback
    // ============================================================

    suspend fun getAudioStreamUrl(videoId: String): NetworkResult<String> {
        return youTubeMusicRepository.getAudioStreamUrl(videoId)
    }

    suspend fun getSongMetadata(videoId: String): NetworkResult<Song> {
        return youTubeMusicRepository.getSongMetadata(videoId).networkMap { it.toSong() }
    }

    // ============================================================
    // Library
    // ============================================================

    fun getLikedSongs(): Flow<List<Song>> {
        return youTubeMusicRepository.getLikedSongs().map { entities ->
            entities.map { it.toSong() }
        }
    }

    suspend fun toggleLike(videoId: String) {
        youTubeMusicRepository.toggleLike(videoId)
    }

    suspend fun recordPlay(videoId: String) {
        youTubeMusicRepository.recordPlay(videoId)
    }

    fun getRecentlyPlayed(limit: Int = 50): Flow<List<Song>> {
        return youTubeMusicRepository.getRecentlyPlayed(limit).map { entities ->
            entities.map { it.toSong() }
        }
    }

    // ============================================================
    // Mappers
    // ============================================================

    private fun InnerTubeSong.toSong(): Song {
        return Song(
            id = videoId,
            title = title,
            artist = artistName,
            artistId = artistId,
            album = albumName,
            albumId = albumId,
            durationMs = durationMs,
            thumbnailUrl = thumbnailUrl,
            videoId = videoId,
            explicit = explicit
        )
    }

    private fun SongEntity.toSong(): Song {
        return Song(
            id = videoId,
            title = title,
            artist = artistName,
            artistId = artistId,
            album = albumName,
            albumId = albumId,
            durationMs = durationMs,
            thumbnailUrl = thumbnailUrl,
            videoId = videoId,
            liked = liked,
            explicit = explicit
        )
    }
}
