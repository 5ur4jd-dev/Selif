package com.suraj.selif.network.ytmusic

/**
 * Selif — InnerTube Client
 * Clean-room implementation of a YouTube Music client.
 * Handles request building, response parsing, and data transformation.
 *
 * NOTE: InnerTube is an unofficial/reverse-engineered API.
 * Endpoint behavior should be verified against live API responses.
 */

import com.suraj.selif.network.ytmusic.model.*
import com.suraj.selif.util.Constants
import com.suraj.selif.util.NetworkResult
import com.suraj.selif.util.retryWithBackoff
import kotlinx.serialization.json.Json
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Unified song model returned by the InnerTube client
 */
data class InnerTubeSong(
    val videoId: String,
    val title: String,
    val artistName: String,
    val artistId: String?,
    val albumName: String?,
    val albumId: String?,
    val durationMs: Long,
    val thumbnailUrl: String,
    val explicit: Boolean = false
)

/**
 * Unified album model
 */
data class InnerTubeAlbum(
    val browseId: String,
    val title: String,
    val artistName: String,
    val year: String?,
    val thumbnailUrl: String,
    val songCount: Int? = null
)

/**
 * Unified artist model
 */
data class InnerTubeArtist(
    val browseId: String,
    val name: String,
    val thumbnailUrl: String,
    val subscriberCount: String? = null
)

/**
 * Search category filter
 */
enum class SearchFilter(val params: String?) {
    SONGS("EgWKAQIIAWoKEAMQBBAJEAoQBQ%3D%3D"),
    ALBUMS("EgWKAQIYAWoKEAMQBBAJEAoQBQ%3D%3D"),
    ARTISTS("EgWKAQIgAWoKEAMQBBAJEAoQBQ%3D%3D"),
    PLAYLISTS("EgWKAQIoAWoKEAMQBBAJEAoQBQ%3D%3D"),
    VIDEOS("EgWKAQIQAWoKEAMQBBAJEAoQBQ%3D%3D"),
    ALL(null)
}

@Singleton
class InnerTubeClient @Inject constructor(
    private val api: InnerTubeApi,
    private val json: Json
) {
    private val context: InnerTubeContext
        get() = InnerTubeContext(
            client = ClientContext(
                clientName = Constants.INNERTUBE_CLIENT_NAME,
                clientVersion = Constants.INNERTUBE_CLIENT_VERSION
            )
        )

    // ============================================================
    // SEARCH
    // ============================================================

    /**
     * Search YouTube Music for content
     */
    suspend fun search(
        query: String,
        filter: SearchFilter = SearchFilter.ALL
    ): NetworkResult<List<InnerTubeSong>> {
        if (query.isBlank()) {
            return NetworkResult.Success(emptyList())
        }

        return try {
            val result = retryWithBackoff {
                api.search(
                    body = SearchRequestBody(
                        context = context,
                        query = query.sanitizeQuery(),
                        params = filter.params
                    )
                )
            }

            val songs = parseSearchResults(result)
            NetworkResult.Success(songs)

        } catch (e: Exception) {
            Timber.e(e, "Search failed for query: $query")
            NetworkResult.Error(
                message = "Search failed: ${e.localizedMessage}",
                exception = e
            )
        }
    }

    /**
     * Parse search response into unified song models
     */
    private fun parseSearchResults(response: SearchResponse): List<InnerTubeSong> {
        val songs = mutableListOf<InnerTubeSong>()

        try {
            val tabs = response.contents
                ?.tabbedSearchResultsRenderer
                ?.tabs ?: return emptyList()

            for (tab in tabs) {
                val sections = tab.tabRenderer
                    ?.content
                    ?.sectionListRenderer
                    ?.contents ?: continue

                for (section in sections) {
                    val shelfContents = section.musicShelfRenderer?.contents
                        ?: section.musicCardShelfRenderer?.let { emptyList() }
                        ?: continue

                    for (content in shelfContents) {
                        val song = parseSongItem(content) ?: continue
                        songs.add(song)
                    }
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "Error parsing search results")
        }

        return songs
    }

    /**
     * Parse a single music item into InnerTubeSong
     */
    private fun parseSongItem(content: MusicShelfContent): InnerTubeSong? {
        val renderer = content.musicResponsiveListItemRenderer ?: return null

        // Extract video ID from the play button overlay or playlist item data
        val videoId = renderer.playlistItemData?.videoId
            ?: renderer.overlay?.renderer?.content?.musicPlayButtonRenderer
                ?.playNavigationEndpoint?.watchEndpoint?.videoId
            ?: return null

        // Extract title from first flex column
        val title = renderer.flexColumns
            ?.firstOrNull()
            ?.renderer
            ?.text
            ?.runs
            ?.firstOrNull()
            ?.text
            ?: return null

        // Extract artist from navigation endpoints in flex columns
        val (artistName, artistId) = extractArtistInfo(renderer.flexColumns)

        // Extract album info (third column typically)
        val (albumName, albumId) = extractAlbumInfo(renderer.flexColumns)

        // Extract duration
        val durationMs = extractDuration(renderer)

        // Extract thumbnail
        val thumbnailUrl = renderer.thumbnail
            ?.musicThumbnailRenderer
            ?.thumbnail
            ?.thumbnails
            ?.lastOrNull()
            ?.url
            ?: ""

        return InnerTubeSong(
            videoId = videoId,
            title = title,
            artistName = artistName,
            artistId = artistId,
            albumName = albumName,
            albumId = albumId,
            durationMs = durationMs,
            thumbnailUrl = thumbnailUrl
        )
    }

    /**
     * Extract artist name and browse ID from flex columns
     */
    private fun extractArtistInfo(flexColumns: List<FlexColumn>?): Pair<String, String?> {
        if (flexColumns == null) return "Unknown Artist" to null

        // Artist info is usually in the second column's runs with a browseEndpoint
        val runs = flexColumns.getOrNull(1)?.renderer?.text?.runs
            ?: flexColumns.getOrNull(0)?.renderer?.text?.runs

        if (runs != null) {
            for (run in runs) {
                val browseId = run.navigationEndpoint?.browseEndpoint?.browseId
                if (browseId != null && "UC" in browseId) {
                    return (run.text ?: "Unknown Artist") to browseId
                }
            }
            // Fallback: just take the first text
            val firstText = runs.firstOrNull()?.text ?: "Unknown Artist"
            return firstText to null
        }

        return "Unknown Artist" to null
    }

    /**
     * Extract album name and browse ID from flex columns
     */
    private fun extractAlbumInfo(flexColumns: List<FlexColumn>?): Pair<String?, String?> {
        if (flexColumns == null) return null to null

        // Album info is usually in the third column
        val runs = flexColumns.getOrNull(2)?.renderer?.text?.runs
        if (runs != null) {
            for (run in runs) {
                val browseId = run.navigationEndpoint?.browseEndpoint?.browseId
                if (browseId != null && "MPRE" in browseId) {
                    return (run.text) to browseId
                }
            }
        }
        return null to null
    }

    /**
     * Extract duration from fixed columns (duration is typically in fixed columns)
     */
    private fun extractDuration(renderer: com.suraj.selif.network.ytmusic.model.MusicResponsiveListItem): Long {
        // Try fixed columns first (duration is usually displayed there)
        val durationText = renderer.fixedColumns
            ?.firstOrNull()
            ?.renderer
            ?.text
            ?.runs
            ?.firstOrNull()
            ?.text
            ?: return 0L

        return parseDurationText(durationText)
    }

    /**
     * Parse duration text (e.g., "3:45") to milliseconds
     */
    private fun parseDurationText(text: String): Long {
        val parts = text.split(":").mapNotNull { it.trim().toLongOrNull() }
        return when (parts.size) {
            2 -> (parts[0] * 60 + parts[1]) * 1000  // mm:ss
            3 -> (parts[0] * 3600 + parts[1] * 60 + parts[2]) * 1000  // hh:mm:ss
            else -> 0L
        }
    }

    // ============================================================
    // PLAYER / STREAMING
    // ============================================================

    /**
     * Get the audio stream URL for a video
     */
    suspend fun getAudioStreamUrl(videoId: String): NetworkResult<String> {
        return try {
            val result = retryWithBackoff {
                api.getPlayer(
                    body = PlayerRequestBody(
                        context = context,
                        videoId = videoId
                    )
                )
            }

            // Check playability
            if (result.playabilityStatus?.status == "UNPLAYABLE") {
                return NetworkResult.Error(
                    message = result.playabilityStatus.reason ?: "Content not playable"
                )
            }

            // Find best audio format
            val audioUrl = findBestAudioUrl(result)
                ?: return NetworkResult.Error(message = "No audio stream found")

            NetworkResult.Success(audioUrl)

        } catch (e: Exception) {
            Timber.e(e, "Failed to get audio stream for: $videoId")
            NetworkResult.Error(
                message = "Failed to get audio stream: ${e.localizedMessage}",
                exception = e
            )
        }
    }

    /**
     * Find the best audio-only URL from player response
     */
    private fun findBestAudioUrl(response: PlayerResponse): String? {
        val formats = mutableListOf<com.suraj.selif.network.ytmusic.model.Format>()

        response.streamingData?.formats?.let { formats.addAll(it) }
        response.streamingData?.adaptiveFormats?.let { formats.addAll(it) }

        // Filter audio-only formats, sort by bitrate descending
        return formats
            .filter { format ->
                format.mimeType?.startsWith("audio/") == true &&
                format.url != null
            }
            .sortedByDescending { it.bitrate ?: 0 }
            .firstOrNull()
            ?.url
    }

    /**
     * Get song metadata from player response
     */
    suspend fun getSongMetadata(videoId: String): NetworkResult<InnerTubeSong> {
        return try {
            val result = retryWithBackoff {
                api.getPlayer(
                    body = PlayerRequestBody(
                        context = context,
                        videoId = videoId
                    )
                )
            }

            val details = result.videoDetails ?: return NetworkResult.Error(
                message = "No video details found"
            )

            val song = InnerTubeSong(
                videoId = videoId,
                title = details.title ?: "Unknown",
                artistName = details.author ?: "Unknown Artist",
                artistId = details.channelId,
                albumName = null,
                albumId = null,
                durationMs = (details.lengthSeconds?.toLongOrNull() ?: 0L) * 1000,
                thumbnailUrl = details.thumbnail?.thumbnails?.lastOrNull()?.url ?: ""
            )

            NetworkResult.Success(song)

        } catch (e: Exception) {
            Timber.e(e, "Failed to get metadata for: $videoId")
            NetworkResult.Error(
                message = "Failed to get metadata: ${e.localizedMessage}",
                exception = e
            )
        }
    }

    // ============================================================
    // BROWSE (Albums, Artists, Playlists)
    // ============================================================

    /**
     * Browse an album, artist, or playlist
     */
    suspend fun browse(browseId: String, params: String? = null): NetworkResult<BrowseResult> {
        return try {
            val result = retryWithBackoff {
                api.browse(
                    body = BrowseRequestBody(
                        context = context,
                        browseId = browseId,
                        params = params
                    )
                )
            }

            val browseResult = parseBrowseResult(result)
            NetworkResult.Success(browseResult)

        } catch (e: Exception) {
            Timber.e(e, "Browse failed for: $browseId")
            NetworkResult.Error(
                message = "Browse failed: ${e.localizedMessage}",
                exception = e
            )
        }
    }

    /**
     * Get the home feed
     */
    suspend fun getHomeFeed(): NetworkResult<BrowseResult> {
        // FEmusic_home is the browse ID for YouTube Music home
        return browse("FEmusic_home")
    }

    private fun parseBrowseResult(response: com.suraj.selif.network.ytmusic.model.BrowseResponse): BrowseResult {
        val songs = mutableListOf<InnerTubeSong>()
        val albums = mutableListOf<InnerTubeAlbum>()
        val artists = mutableListOf<InnerTubeArtist>()
        var title: String? = null
        var description: String? = null
        var thumbnailUrl: String? = null

        // Extract header info
        val detailHeader = response.header?.musicDetailHeaderRenderer
        val immersiveHeader = response.header?.musicImmersiveHeaderRenderer

        if (detailHeader != null) {
            title = detailHeader.title?.runs?.firstOrNull()?.text
            description = detailHeader.subtitle?.runs?.firstOrNull()?.text
            thumbnailUrl = detailHeader.thumbnail?.musicThumbnailRenderer?.thumbnail?.thumbnails?.lastOrNull()?.url
        } else if (immersiveHeader != null) {
            title = immersiveHeader.title?.runs?.firstOrNull()?.text
            description = immersiveHeader.description?.runs?.firstOrNull()?.text
            thumbnailUrl = immersiveHeader.thumbnail?.musicThumbnailRenderer?.thumbnail?.thumbnails?.lastOrNull()?.url
        }

        // Extract sections
        val sections = response.contents?.sectionListRenderer?.contents
            ?: extractSectionsFromTabs(response)
            ?: emptyList()

        for (section in sections) {
            val shelfRenderer = section.musicShelfRenderer
            if (shelfRenderer != null) {
                val sectionSongs = shelfRenderer.contents?.mapNotNull { parseSongItem(it) } ?: emptyList()
                songs.addAll(sectionSongs)
            }
        }

        return BrowseResult(
            title = title,
            description = description,
            thumbnailUrl = thumbnailUrl,
            songs = songs,
            albums = albums,
            artists = artists
        )
    }

    private fun extractSectionsFromTabs(response: com.suraj.selif.network.ytmusic.model.BrowseResponse): List<SectionContent>? {
        return response.contents
            ?.singleColumnBrowseResultsRenderer
            ?.tabs
            ?.firstOrNull()
            ?.tabRenderer
            ?.content
            ?.sectionListRenderer
            ?.contents
    }

    private fun String.sanitizeQuery(): String {
        return this.trim().replace(Regex("\\s+"), " ")
    }
}

/**
 * Result of a browse operation
 */
data class BrowseResult(
    val title: String?,
    val description: String?,
    val thumbnailUrl: String?,
    val songs: List<InnerTubeSong>,
    val albums: List<InnerTubeAlbum>,
    val artists: List<InnerTubeArtist>
)
