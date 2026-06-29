package com.suraj.selif.di

/**
 * Selif — Network Module (Hilt)
 * Provides Retrofit, OkHttp, and API clients
 */

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.suraj.selif.network.lyrics.LyricsApiClient
import com.suraj.selif.network.spotify.SpotifyAuthClient
import com.suraj.selif.network.spotify.SpotifyRestClient
import com.suraj.selif.network.ytmusic.InnerTubeApi
import com.suraj.selif.network.ytmusic.InnerTubeClient
import com.suraj.selif.util.Constants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        encodeDefaults = true
        isLenient = true
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (com.suraj.selif.BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("User-Agent", Constants.INNERTUBE_USER_AGENT)
                    .header("Accept", "application/json")
                    .header("Accept-Language", "en-US,en;q=0.9")
                    .build()
                chain.proceed(request)
            }
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    @Named("innertube")
    fun provideInnerTubeRetrofit(
        okHttpClient: OkHttpClient,
        json: Json
    ): Retrofit {
        val contentType = "application/json".toMediaType()
        return Retrofit.Builder()
            .baseUrl(Constants.INNERTUBE_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

    @Provides
    @Singleton
    @Named("spotify")
    fun provideSpotifyRetrofit(
        okHttpClient: OkHttpClient,
        json: Json
    ): Retrofit {
        val contentType = "application/json".toMediaType()
        return Retrofit.Builder()
            .baseUrl(Constants.SPOTIFY_API_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

    @Provides
    @Singleton
    fun provideInnerTubeApi(
        @Named("innertube") retrofit: Retrofit
    ): InnerTubeApi {
        return retrofit.create(InnerTubeApi::class.java)
    }

    @Provides
    @Singleton
    fun provideInnerTubeClient(
        api: InnerTubeApi,
        json: Json
    ): InnerTubeClient {
        return InnerTubeClient(api, json)
    }

    @Provides
    @Singleton
    fun provideSpotifyAuthClient(
        okHttpClient: OkHttpClient,
        json: Json
    ): SpotifyAuthClient {
        return SpotifyAuthClient(okHttpClient, json)
    }

    @Provides
    @Singleton
    fun provideSpotifyRestClient(
        @Named("spotify") retrofit: Retrofit
    ): SpotifyRestClient {
        return SpotifyRestClient(retrofit)
    }

    @Provides
    @Singleton
    fun provideLyricsApiClient(
        okHttpClient: OkHttpClient,
        json: Json
    ): LyricsApiClient {
        return LyricsApiClient(okHttpClient, json)
    }
}
