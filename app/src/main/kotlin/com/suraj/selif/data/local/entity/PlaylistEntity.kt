package com.suraj.selif.data.local.entity

/**
 * Selif — Playlist Entity (Room)
 * Stores user-created playlists
 */

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "playlists",
    indices = [Index(value = ["playlistId"], unique = true)]
)
data class PlaylistEntity(
    @PrimaryKey
    val playlistId: String,
    val name: String,
    val description: String?,
    val thumbnailUrl: String?,
    val songIds: String,  // JSON array of videoIds
    val isUserPlaylist: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val cachedAt: Long = System.currentTimeMillis()
)
