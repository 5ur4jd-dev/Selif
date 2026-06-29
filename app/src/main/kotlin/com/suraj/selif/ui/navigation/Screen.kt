package com.suraj.selif.ui.navigation

/**
 * Selif — Navigation Routes
 * Sealed class defining all app screens
 */

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Search : Screen("search")
    data object Library : Screen("library")
    data object NowPlaying : Screen("now_playing")
    data object Album : Screen("album/{albumId}") {
        fun createRoute(albumId: String) = "album/$albumId"
    }
    data object Artist : Screen("artist/{artistId}") {
        fun createRoute(artistId: String) = "artist/$artistId"
    }
    data object Playlist : Screen("playlist/{playlistId}") {
        fun createRoute(playlistId: String) = "playlist/$playlistId"
    }
    data object Settings : Screen("settings")
    data object SpotifyIntegration : Screen("settings/spotify")
    data object Account : Screen("settings/account")
    data object Appearance : Screen("settings/appearance")
    data object About : Screen("settings/about")
    data object Onboarding : Screen("onboarding")
    data object Lyrics : Screen("lyrics")
}

val bottomNavItems = listOf(
    Screen.Home,
    Screen.Search,
    Screen.Library
)
