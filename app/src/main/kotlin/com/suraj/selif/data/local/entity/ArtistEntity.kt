package com.suraj.selif.data.local.entity

/**
 * Selif — Artist Entity (Room)
 * Stores artist metadata
 */

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "artists",
    indices = [Index(value = ["browseId"], unique = true)]
)
data class ArtistEntity(
    @PrimaryKey
    val browseId: String,
    val name: String,
    val thumbnailUrl: String?,
    val subscriberCount: String?,
    val cachedAt: Long = System.currentTimeMillis()
)
