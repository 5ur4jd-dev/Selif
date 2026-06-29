package com.suraj.selif.data.local.entity

/**
 * Selif — Song Entity (Room)
 * Stores song metadata for caching and library
 */

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "songs",
    indices = [
        Index(value = ["videoId"], unique = true),
        Index(value = ["artistId"]),
        Index(value = ["albumId"])
    ]
)
data class SongEntity(
    @PrimaryKey
    val id: String,  // videoId used as primary key
    val videoId: String,
    val title: String,
    val artistName: String,
    val artistId: String?,
    val albumName: String?,
    val albumId: String?,
    val durationMs: Long,
    val thumbnailUrl: String,
    val explicit: Boolean = false,
    val liked: Boolean = false,
    val playCount: Int = 0,
    val lastPlayedAt: Long? = null,
    val cachedAt: Long = System.currentTimeMillis()
)
