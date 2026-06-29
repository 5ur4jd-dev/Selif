package com.suraj.selif.di

/**
 * Selif — Database Module (Hilt)
 * Provides Room database and DAOs
 */

import android.content.Context
import androidx.room.Room
import com.suraj.selif.data.local.SelifDatabase
import com.suraj.selif.data.local.dao.AlbumDao
import com.suraj.selif.data.local.dao.ArtistDao
import com.suraj.selif.data.local.dao.PlaylistDao
import com.suraj.selif.data.local.dao.SongDao
import com.suraj.selif.data.local.dao.SpotifyMatchDao
import com.suraj.selif.util.Constants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): SelifDatabase {
        return Room.databaseBuilder(
            context,
            SelifDatabase::class.java,
            Constants.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideSongDao(database: SelifDatabase): SongDao = database.songDao()

    @Provides
    @Singleton
    fun provideArtistDao(database: SelifDatabase): ArtistDao = database.artistDao()

    @Provides
    @Singleton
    fun provideAlbumDao(database: SelifDatabase): AlbumDao = database.albumDao()

    @Provides
    @Singleton
    fun providePlaylistDao(database: SelifDatabase): PlaylistDao = database.playlistDao()

    @Provides
    @Singleton
    fun provideSpotifyMatchDao(database: SelifDatabase): SpotifyMatchDao = database.spotifyMatchDao()
}
