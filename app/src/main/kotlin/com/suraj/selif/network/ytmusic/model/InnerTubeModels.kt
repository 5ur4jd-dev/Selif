package com.suraj.selif.network.ytmusic.model

/**
 * Selif — InnerTube Request/Response Models
 * Clean-room DTOs for YouTube Music's internal API
 *
 * These models represent the request/response structures observed
 * from YouTube Music's web client. Field names match the API contract.
 *
 * NOTE: Verify against live API responses as InnerTube changes frequently.
 */

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

// ============================================================
// Context (sent with every request)
// ============================================================

@Serializable
data class InnerTubeContext(
    val client: ClientContext = ClientContext(),
    val user: UserContext = UserContext(),
    val request: RequestContext = RequestContext()
)

@Serializable
data class ClientContext(
    @SerialName("clientName") val clientName: String = "WEB_REMIX",
    @SerialName("clientVersion") val clientVersion: String = "1.20231204.01.00",
    @SerialName("hl") val hl: String = "en",
    @SerialName("gl") val gl: String = "US",
    @SerialName("visitorData") val visitorData: String? = null,
    @SerialName("userAgent") val userAgent: String = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36"
)

@Serializable
data class UserContext(
    @SerialName("lockedSafetyMode") val lockedSafetyMode: Boolean = false
)

@Serializable
data class RequestContext(
    @SerialName("useSsl") val useSsl: Boolean = true,
    @SerialName("internalExperimentFlags") val internalExperimentFlags: List<String> = emptyList()
)

// ============================================================
// Search Request/Response
// ============================================================

@Serializable
data class SearchRequestBody(
    val context: InnerTubeContext = InnerTubeContext(),
    val query: String,
    val params: String? = null
)

@Serializable
data class SearchResponse(
    val contents: SearchContents? = null
)

@Serializable
data class SearchContents(
    @SerialName("tabbedSearchResultsRenderer") val tabbedSearchResultsRenderer: TabbedSearchResults? = null
)

@Serializable
data class TabbedSearchResults(
    val tabs: List<SearchTab>? = null
)

@Serializable
data class SearchTab(
    @SerialName("tabRenderer") val tabRenderer: TabRenderer? = null
)

@Serializable
data class TabRenderer(
    val content: TabContent? = null,
    val title: String? = null
)

@Serializable
data class TabContent(
    @SerialName("sectionListRenderer") val sectionListRenderer: SectionListRenderer? = null
)

@Serializable
data class SectionListRenderer(
    val contents: List<SectionContent>? = null
)

@Serializable
data class SectionContent(
    @SerialName("musicShelfRenderer") val musicShelfRenderer: MusicShelfRenderer? = null,
    @SerialName("musicCardShelfRenderer") val musicCardShelfRenderer: MusicCardShelfRenderer? = null
)

@Serializable
data class MusicShelfRenderer(
    val title: RunsContainer? = null,
    val contents: List<MusicShelfContent>? = null,
    @SerialName("bottomEndpoint") val bottomEndpoint: BottomEndpoint? = null,
    val continuations: List<Continuation>? = null
)

@Serializable
data class MusicCardShelfRenderer(
    val title: RunsContainer? = null
)

@Serializable
data class MusicShelfContent(
    @SerialName("musicResponsiveListItemRenderer") val musicResponsiveListItemRenderer: MusicResponsiveListItem? = null
)

@Serializable
data class MusicResponsiveListItem(
    @SerialName("trackingParams") val trackingParams: String? = null,
    @SerialName("thumbnail") val thumbnail: MusicThumbnail? = null,
    @SerialName("flexColumns") val flexColumns: List<FlexColumn>? = null,
    @SerialName("fixedColumns") val fixedColumns: List<FixedColumn>? = null,
    @SerialName("menu") val menu: ItemMenu? = null,
    @SerialName("playlistItemData") val playlistItemData: PlaylistItemData? = null,
    @SerialName("overlay") val overlay: ItemOverlay? = null
)

@Serializable
data class FlexColumn(
    @SerialName("musicResponsiveListItemFlexColumnRenderer") val renderer: FlexColumnRenderer? = null
)

@Serializable
data class FlexColumnRenderer(
    val text: RunsContainer? = null
)

@Serializable
data class FixedColumn(
    @SerialName("musicResponsiveListItemFixedColumnRenderer") val renderer: FixedColumnRenderer? = null
)

@Serializable
data class FixedColumnRenderer(
    val text: RunsContainer? = null,
    @SerialName("displayPriority") val displayPriority: String? = null,
    @SerialName("size") val size: String? = null
)

@Serializable
data class ItemMenu(
    @SerialName("menuRenderer") val menuRenderer: MenuRenderer? = null
)

@Serializable
data class MenuRenderer(
    val items: List<MenuItem>? = null
)

@Serializable
data class MenuItem(
    @SerialName("menuNavigationItemRenderer") val menuNavigationItemRenderer: MenuNavigationItem? = null,
    @SerialName("menuServiceItemRenderer") val menuServiceItemRenderer: MenuServiceItem? = null
)

@Serializable
data class MenuNavigationItem(
    val text: RunsContainer? = null,
    @SerialName("icon") val icon: Icon? = null,
    @SerialName("navigationEndpoint") val navigationEndpoint: NavigationEndpoint? = null
)

@Serializable
data class MenuServiceItem(
    val text: RunsContainer? = null,
    @SerialName("icon") val icon: Icon? = null,
    @SerialName("serviceEndpoint") val serviceEndpoint: ServiceEndpoint? = null
)

@Serializable
data class ServiceEndpoint(
    @SerialName("queueAddEndpoint") val queueAddEndpoint: QueueAddEndpoint? = null,
    @SerialName("likeEndpoint") val likeEndpoint: LikeEndpoint? = null,
    @SerialName("shareEntityEndpoint") val shareEntityEndpoint: ShareEntityEndpoint? = null
)

@Serializable
data class QueueAddEndpoint(
    @SerialName("queueTarget") val queueTarget: QueueTarget? = null,
    @SerialName("queueInsertPosition") val queueInsertPosition: String? = null,
    @SerialName("commands") val commands: List<QueueCommand>? = null
)

@Serializable
data class QueueTarget(
    @SerialName("videoId") val videoId: String? = null,
    @SerialName("playlistId") val playlistId: String? = null
)

@Serializable
data class QueueCommand(
    @SerialName("addToToastAction") val addToToastAction: AddToToastAction? = null,
    @SerialName("musicCreatePrivacisedPlaylistCommand") val musicCreatePrivacisedPlaylistCommand: MusicCreatePrivacisedPlaylistCommand? = null
)

@Serializable
data class AddToToastAction(
    val item: AddToToastItem? = null
)

@Serializable
data class AddToToastItem(
    @SerialName("notificationTextRenderer") val notificationTextRenderer: NotificationTextRenderer? = null
)

@Serializable
data class NotificationTextRenderer(
    @SerialName("successResponseText") val successResponseText: RunsContainer? = null
)

@Serializable
data class MusicCreatePrivacisedPlaylistCommand(
    @SerialName("playlistId") val playlistId: String? = null
)

@Serializable
data class LikeEndpoint(
    val status: String? = null,
    @SerialName("target") val target: LikeTarget? = null
)

@Serializable
data class LikeTarget(
    @SerialName("videoId") val videoId: String? = null
)

@Serializable
data class ShareEntityEndpoint(
    @SerialName("serializedShareEntity") val serializedShareEntity: String? = null,
    @SerialName("sharePanelType") val sharePanelType: String? = null
)

@Serializable
data class ItemOverlay(
    @SerialName("musicItemThumbnailOverlayRenderer") val renderer: MusicItemThumbnailOverlayRenderer? = null
)

@Serializable
data class MusicItemThumbnailOverlayRenderer(
    @SerialName("content") val content: OverlayContent? = null
)

@Serializable
data class OverlayContent(
    @SerialName("musicPlayButtonRenderer") val musicPlayButtonRenderer: MusicPlayButtonRenderer? = null
)

@Serializable
data class MusicPlayButtonRenderer(
    @SerialName("playNavigationEndpoint") val playNavigationEndpoint: PlayNavigationEndpoint? = null
)

@Serializable
data class PlayNavigationEndpoint(
    @SerialName("watchPlaylistEndpoint") val watchPlaylistEndpoint: WatchPlaylistEndpoint? = null,
    @SerialName("watchEndpoint") val watchEndpoint: WatchEndpoint? = null
)

@Serializable
data class WatchPlaylistEndpoint(
    @SerialName("playlistId") val playlistId: String? = null,
    @SerialName("params") val params: String? = null
)

@Serializable
data class WatchEndpoint(
    @SerialName("videoId") val videoId: String? = null,
    @SerialName("playlistId") val playlistId: String? = null,
    @SerialName("params") val params: String? = null
)

@Serializable
data class PlaylistItemData(
    @SerialName("videoId") val videoId: String? = null,
    @SerialName("playlistSetVideoId") val playlistSetVideoId: String? = null
)

@Serializable
data class BottomEndpoint(
    @SerialName("searchEndpoint") val searchEndpoint: SearchEndpoint? = null
)

@Serializable
data class SearchEndpoint(
    val query: String? = null,
    val params: String? = null
)

// ============================================================
// Common Types
// ============================================================

@Serializable
data class RunsContainer(
    val runs: List<TextRun>? = null
)

@Serializable
data class TextRun(
    val text: String? = null,
    val navigationEndpoint: NavigationEndpoint? = null
)

@Serializable
data class NavigationEndpoint(
    @SerialName("browseEndpoint") val browseEndpoint: BrowseEndpoint? = null,
    @SerialName("watchEndpoint") val watchEndpoint: WatchEndpoint? = null,
    @SerialName("searchEndpoint") val searchEndpoint: SearchEndpoint? = null
)

@Serializable
data class BrowseEndpoint(
    @SerialName("browseId") val browseId: String? = null,
    @SerialName("browseEndpointContextSupportedConfigs") val browseEndpointContextSupportedConfigs: BrowseEndpointContextSupportedConfigs? = null,
    @SerialName("params") val params: String? = null
)

@Serializable
data class BrowseEndpointContextSupportedConfigs(
    @SerialName("browseEndpointContextMusicConfig") val browseEndpointContextMusicConfig: BrowseEndpointContextMusicConfig? = null
)

@Serializable
data class BrowseEndpointContextMusicConfig(
    @SerialName("pageType") val pageType: String? = null
)

@Serializable
data class MusicThumbnail(
    @SerialName("musicThumbnailRenderer") val musicThumbnailRenderer: MusicThumbnailRenderer? = null
)

@Serializable
data class MusicThumbnailRenderer(
    val thumbnail: ThumbnailContainer? = null
)

@Serializable
data class ThumbnailContainer(
    val thumbnails: List<Thumbnail>? = null
)

@Serializable
data class Thumbnail(
    val url: String? = null,
    val width: Int? = null,
    val height: Int? = null
)

@Serializable
data class Icon(
    @SerialName("iconType") val iconType: String? = null
)

@Serializable
data class Continuation(
    @SerialName("nextContinuationData") val nextContinuationData: NextContinuationData? = null
)

@Serializable
data class NextContinuationData(
    val continuation: String? = null,
    @SerialName("clickTrackingParams") val clickTrackingParams: String? = null
)

// ============================================================
// Song Info / Streaming
// ============================================================

@Serializable
data class PlayerRequestBody(
    val context: InnerTubeContext = InnerTubeContext(),
    @SerialName("videoId") val videoId: String,
    @SerialName("playlistId") val playlistId: String? = null,
    val params: String? = null
)

@Serializable
data class PlayerResponse(
    @SerialName("streamingData") val streamingData: StreamingData? = null,
    @SerialName("videoDetails") val videoDetails: VideoDetails? = null,
    @SerialName("playabilityStatus") val playabilityStatus: PlayabilityStatus? = null
)

@Serializable
data class StreamingData(
    val expiresInSeconds: String? = null,
    val formats: List<Format>? = null,
    @SerialName("adaptiveFormats") val adaptiveFormats: List<Format>? = null
)

@Serializable
data class Format(
    val itag: Int? = null,
    val url: String? = null,
    val mimeType: String? = null,
    val bitrate: Long? = null,
    val width: Int? = null,
    val height: Int? = null,
    @SerialName("audioQuality") val audioQuality: String? = null,
    @SerialName("approxDurationMs") val approxDurationMs: String? = null,
    @SerialName("audioSampleRate") val audioSampleRate: String? = null,
    @SerialName("audioChannels") val audioChannels: Int? = null,
    val quality: String? = null,
    @SerialName("signatureCipher") val signatureCipher: String? = null,
    val cipher: String? = null
)

@Serializable
data class VideoDetails(
    @SerialName("videoId") val videoId: String? = null,
    val title: String? = null,
    val lengthSeconds: String? = null,
    val channelId: String? = null,
    @SerialName("author") val author: String? = null,
    @SerialName("thumbnail") val thumbnail: ThumbnailContainer? = null
)

@Serializable
data class PlayabilityStatus(
    val status: String? = null,
    val reason: String? = null
)

// ============================================================
// Browse / Next Response
// ============================================================

@Serializable
data class BrowseRequestBody(
    val context: InnerTubeContext = InnerTubeContext(),
    @SerialName("browseId") val browseId: String,
    val params: String? = null
)

@Serializable
data class BrowseResponse(
    val contents: BrowseContents? = null,
    @SerialName("header") val header: BrowseHeader? = null
)

@Serializable
data class BrowseContents(
    @SerialName("singleColumnBrowseResultsRenderer") val singleColumnBrowseResultsRenderer: SingleColumnBrowseResults? = null,
    @SerialName("sectionListRenderer") val sectionListRenderer: SectionListRenderer? = null
)

@Serializable
data class SingleColumnBrowseResults(
    val tabs: List<BrowseTab>? = null
)

@Serializable
data class BrowseTab(
    @SerialName("tabRenderer") val tabRenderer: BrowseTabRenderer? = null
)

@Serializable
data class BrowseTabRenderer(
    val content: BrowseTabContent? = null
)

@Serializable
data class BrowseTabContent(
    @SerialName("sectionListRenderer") val sectionListRenderer: SectionListRenderer? = null
)

@Serializable
data class BrowseHeader(
    @SerialName("musicDetailHeaderRenderer") val musicDetailHeaderRenderer: MusicDetailHeaderRenderer? = null,
    @SerialName("musicImmersiveHeaderRenderer") val musicImmersiveHeaderRenderer: MusicImmersiveHeaderRenderer? = null
)

@Serializable
data class MusicDetailHeaderRenderer(
    val title: RunsContainer? = null,
    val subtitle: RunsContainer? = null,
    val menu: ItemMenu? = null,
    @SerialName("thumbnail") val thumbnail: MusicThumbnail? = null
)

@Serializable
data class MusicImmersiveHeaderRenderer(
    val title: RunsContainer? = null,
    val description: RunsContainer? = null,
    @SerialName("thumbnail") val thumbnail: MusicThumbnail? = null
)
