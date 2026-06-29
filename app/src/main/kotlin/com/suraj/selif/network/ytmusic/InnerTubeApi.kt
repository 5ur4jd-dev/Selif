package com.suraj.selif.network.ytmusic

/**
 * Selif — InnerTube Retrofit API Interface
 * Defines the YouTube Music internal API endpoints
 *
 * NOTE: These endpoints are reverse-engineered from YouTube Music's web client.
 * They may change without notice. Verify against live API behavior.
 */

import com.suraj.selif.network.ytmusic.model.BrowseRequestBody
import com.suraj.selif.network.ytmusic.model.BrowseResponse
import com.suraj.selif.network.ytmusic.model.PlayerRequestBody
import com.suraj.selif.network.ytmusic.model.PlayerResponse
import com.suraj.selif.network.ytmusic.model.SearchRequestBody
import com.suraj.selif.network.ytmusic.model.SearchResponse
import com.suraj.selif.util.Constants
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query

interface InnerTubeApi {

    /**
     * Search for songs, albums, artists, playlists on YouTube Music
     */
    @POST("search")
    suspend fun search(
        @Query("key") apiKey: String = Constants.INNERTUBE_API_KEY,
        @Body body: SearchRequestBody
    ): SearchResponse

    /**
     * Get player/streaming data for a video (audio URL)
     */
    @POST("player")
    suspend fun getPlayer(
        @Query("key") apiKey: String = Constants.INNERTUBE_API_KEY,
        @Body body: PlayerRequestBody
    ): PlayerResponse

    /**
     * Browse an album, artist, or playlist page
     */
    @POST("browse")
    suspend fun browse(
        @Query("key") apiKey: String = Constants.INNERTUBE_API_KEY,
        @Body body: BrowseRequestBody
    ): BrowseResponse

    /**
     * Get the home feed / recommendations
     */
    @POST("browse")
    suspend fun browseHome(
        @Query("key") apiKey: String = Constants.INNERTUBE_API_KEY,
        @Body body: BrowseRequestBody
    ): BrowseResponse

    /**
     * Get the next continuation of a feed (pagination)
     */
    @POST("browse")
    suspend fun browseContinuation(
        @Query("key") apiKey: String = Constants.INNERTUBE_API_KEY,
        @Body body: BrowseRequestBody
    ): BrowseResponse
}
