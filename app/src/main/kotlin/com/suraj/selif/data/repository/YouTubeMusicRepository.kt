package com.suraj.selif.data.repository

/**
 * Selif — YouTube Music Repository
 * Abstracts InnerTube API calls behind repository pattern.
 * Handles data caching and error mapping.
 */

import com.suraj.selif.data.local.dao.SongDao
import com.suraj.selif.data.local.entity.SongEntity
import com.suraj.selif.network.ytmusic.InnerTubeClient
import com.suraj.selif.network.ytmusic.InnerTubeSong
import com.suraj.selif.network.ytmusic.SearchFilter
import com.suraj.selif.util.NetworkResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class YouTubeMusicRepository @Inject constructor(
    private val innerTubeClient: InnerTubeClient,
    private val songDao: SongDao
) {

    /**
     * Search for songs across YouTube Music
     */
    suspend fun searchSongs(query: String): NetworkResult<List<InnerTubeSong>> {
        val result = innerTubeClient.search(query, SearchFilter.SONGS)

        // Cache successful results locally
        if (result is NetworkResult.Success) {
            cacheSongs(result.data)
        }

        return result
    }

    /**
     * Get audio stream URL for playback
     */
    suspend fun getAudioStreamUrl(videoId: String): NetworkResult<String> {
        return innerTubeClient.getAudioStreamUrl(videoId)
    }

    /**
     * Get song metadata
     */
    suspend fun getSongMetadata(videoId: String): NetworkResult<InnerTubeSong> {
        return innerTubeClient.getSongMetadata(videoId)
    }

    /**
     * Get liked songs from local database
     */
    fun getLikedSongs(): Flow<List<SongEntity>> {
        return songDao.getLikedSongs()
    }

    /**
     * Toggle like status of a song
     */
    suspend fun toggleLike(videoId: String) {
        val existing = songDao.getSongById(videoId)
        if (existing != null) {
            songDao.updateLikeStatus(videoId, !existing.liked)
        }
    }

    /**
     * Record a play event
     */
    suspend fun recordPlay(videoId: String) {
        songDao.incrementPlayCount(videoId)
    }

    /**
     * Get recently played songs
     */
    fun getRecentlyPlayed(limit: Int = 50): Flow<List<SongEntity>> {
        return songDao.getRecentlyPlayed(limit)
    }

    /**
     * Search local cached songs
     */
    suspend fun searchLocalSongs(query: String): List<SongEntity> {
        return songDao.searchSongs(query)
    }

    /**
     * Cache songs from search results to local database
     */
    private suspend fun cacheSongs(songs: List<InnerTubeSong>) {
        withContext(Dispatchers.IO) {
            try {
                val entities = songs.map { it.toEntity() }
                songDao.insertSongs(entities)
            } catch (e: Exception) {
                Timber.e(e, "Failed to cache songs")
            }
        }
    }

    /**
     * Convert InnerTubeSong to local entity
     */
    private fun InnerTubeSong.toEntity(): SongEntity {
        return SongEntity(
            id = videoId,
            videoId = videoId,
            title = title,
            artistName = artistName,
            artistId = artistId,
            albumName = albumName,
            albumId = albumId,
            durationMs = durationMs,
            thumbnailUrl = thumbnailUrl,
            explicit = explicit
        )
    }
}
