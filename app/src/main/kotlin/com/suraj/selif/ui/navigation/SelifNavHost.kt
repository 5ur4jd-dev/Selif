package com.suraj.selif.ui.navigation

/**
 * Selif — Navigation Host
 * Central navigation graph using Compose Navigation
 */

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.suraj.selif.ui.components.MiniPlayer
import com.suraj.selif.ui.screens.home.HomeScreen
import com.suraj.selif.ui.screens.home.HomeViewModel
import com.suraj.selif.ui.screens.library.LibraryScreen
import com.suraj.selif.ui.screens.library.LibraryViewModel
import com.suraj.selif.ui.screens.player.NowPlayingScreen
import com.suraj.selif.ui.screens.player.NowPlayingViewModel
import com.suraj.selif.ui.screens.search.SearchScreen
import com.suraj.selif.ui.screens.search.SearchViewModel
import com.suraj.selif.ui.screens.settings.about.AboutScreen
import com.suraj.selif.ui.screens.settings.account.AccountScreen
import com.suraj.selif.ui.screens.settings.appearance.AppearanceScreen
import com.suraj.selif.ui.screens.settings.integrations.SpotifyIntegrationScreen
import com.suraj.selif.ui.screens.settings.SettingsScreen

@Composable
fun SelifNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Show bottom nav on main tabs only
    val showBottomNav = currentRoute in listOf(
        Screen.Home.route,
        Screen.Search.route,
        Screen.Library.route
    )

    // Show mini player on main tabs (not on now playing)
    val showMiniPlayer = currentRoute in listOf(
        Screen.Home.route,
        Screen.Search.route,
        Screen.Library.route
    )

    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (showBottomNav) {
                SelifBottomNavigation(
                    currentRoute = currentRoute,
                    onNavigate = { screen ->
                        navController.navigate(screen.route) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                val viewModel: HomeViewModel = hiltViewModel()
                HomeScreen(
                    viewModel = viewModel,
                    onNavigateToNowPlaying = {
                        navController.navigate(Screen.NowPlaying.route)
                    },
                    onNavigateToAlbum = { albumId ->
                        navController.navigate(Screen.Album.createRoute(albumId))
                    },
                    onNavigateToArtist = { artistId ->
                        navController.navigate(Screen.Artist.createRoute(artistId))
                    },
                    onNavigateToPlaylist = { playlistId ->
                        navController.navigate(Screen.Playlist.createRoute(playlistId))
                    }
                )
            }

            composable(Screen.Search.route) {
                val viewModel: SearchViewModel = hiltViewModel()
                SearchScreen(
                    viewModel = viewModel,
                    onNavigateToNowPlaying = {
                        navController.navigate(Screen.NowPlaying.route)
                    },
                    onNavigateToAlbum = { albumId ->
                        navController.navigate(Screen.Album.createRoute(albumId))
                    },
                    onNavigateToArtist = { artistId ->
                        navController.navigate(Screen.Artist.createRoute(artistId))
                    },
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Screen.Library.route) {
                val viewModel: LibraryViewModel = hiltViewModel()
                LibraryScreen(
                    viewModel = viewModel,
                    onNavigateToNowPlaying = {
                        navController.navigate(Screen.NowPlaying.route)
                    },
                    onNavigateToSettings = {
                        navController.navigate(Screen.Settings.route)
                    }
                )
            }

            composable(Screen.NowPlaying.route) {
                val viewModel: NowPlayingViewModel = hiltViewModel()
                NowPlayingScreen(
                    viewModel = viewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onNavigateToLyrics = {
                        navController.navigate(Screen.Lyrics.route)
                    }
                )
            }

            composable(Screen.Album.route) { backStackEntry ->
                val albumId = backStackEntry.arguments?.getString("albumId") ?: ""
                // AlbumScreen placeholder - Phase 2
                AlbumPlaceholderScreen(
                    albumId = albumId,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToNowPlaying = {
                        navController.navigate(Screen.NowPlaying.route)
                    }
                )
            }

            composable(Screen.Artist.route) { backStackEntry ->
                val artistId = backStackEntry.arguments?.getString("artistId") ?: ""
                // ArtistScreen placeholder - Phase 2
                ArtistPlaceholderScreen(
                    artistId = artistId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Playlist.route) { backStackEntry ->
                val playlistId = backStackEntry.arguments?.getString("playlistId") ?: ""
                // PlaylistScreen placeholder - Phase 2
                PlaylistPlaceholderScreen(
                    playlistId = playlistId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Settings.route) {
                SettingsScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToSpotify = {
                        navController.navigate(Screen.SpotifyIntegration.route)
                    },
                    onNavigateToAccount = {
                        navController.navigate(Screen.Account.route)
                    },
                    onNavigateToAppearance = {
                        navController.navigate(Screen.Appearance.route)
                    },
                    onNavigateToAbout = {
                        navController.navigate(Screen.About.route)
                    }
                )
            }

            composable(Screen.SpotifyIntegration.route) {
                SpotifyIntegrationScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Account.route) {
                AccountScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Appearance.route) {
                AppearanceScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.About.route) {
                AboutScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Lyrics.route) {
                // LyricsScreen placeholder - Phase 5
                LyricsPlaceholderScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}

// Placeholder screens for routes not yet implemented in Phase 1
@Composable
private fun AlbumPlaceholderScreen(
    albumId: String,
    onNavigateBack: () -> Unit,
    onNavigateToNowPlaying: () -> Unit
) {
    androidx.compose.material3.Text("Album: $albumId (Phase 2)")
}

@Composable
private fun ArtistPlaceholderScreen(
    artistId: String,
    onNavigateBack: () -> Unit
) {
    androidx.compose.material3.Text("Artist: $artistId (Phase 2)")
}

@Composable
private fun PlaylistPlaceholderScreen(
    playlistId: String,
    onNavigateBack: () -> Unit
) {
    androidx.compose.material3.Text("Playlist: $playlistId (Phase 2)")
}

@Composable
private fun LyricsPlaceholderScreen(
    onNavigateBack: () -> Unit
) {
    androidx.compose.material3.Text("Lyrics (Phase 5)")
}
