package com.suraj.selif.data.local

/**
 * Selif — Room Database
 * Central database for cached metadata, library, and Spotify matches
 */

import androidx.room.Database
import androidx.room.RoomDatabase
import com.suraj.selif.data.local.dao.AlbumDao
import com.suraj.selif.data.local.dao.ArtistDao
import com.suraj.selif.data.local.dao.PlaylistDao
import com.suraj.selif.data.local.dao.SongDao
import com.suraj.selif.data.local.dao.SpotifyMatchDao
import com.suraj.selif.data.local.entity.AlbumEntity
import com.suraj.selif.data.local.entity.ArtistEntity
import com.suraj.selif.data.local.entity.PlaylistEntity
import com.suraj.selif.data.local.entity.SongEntity
import com.suraj.selif.data.local.entity.SpotifyMatchEntity
import com.suraj.selif.util.Constants

@Database(
    entities = [
        SongEntity::class,
        ArtistEntity::class,
        AlbumEntity::class,
        PlaylistEntity::class,
        SpotifyMatchEntity::class
    ],
    version = Constants.DATABASE_VERSION,
    exportSchema = true
)
abstract class SelifDatabase : RoomDatabase() {
    abstract fun songDao(): SongDao
    abstract fun artistDao(): ArtistDao
    abstract fun albumDao(): AlbumDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun spotifyMatchDao(): SpotifyMatchDao
}
