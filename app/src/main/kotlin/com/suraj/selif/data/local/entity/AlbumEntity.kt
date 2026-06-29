package com.suraj.selif.data.local.entity

/**
 * Selif — Album Entity (Room)
 * Stores album metadata
 */

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "albums",
    indices = [Index(value = ["browseId"], unique = true)]
)
data class AlbumEntity(
    @PrimaryKey
    val browseId: String,
    val title: String,
    val artistName: String,
    val artistId: String?,
    val year: String?,
    val thumbnailUrl: String?,
    val songCount: Int?,
    val cachedAt: Long = System.currentTimeMillis()
)
