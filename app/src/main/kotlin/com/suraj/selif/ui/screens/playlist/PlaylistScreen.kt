package com.suraj.selif.ui.screens.playlist

/**
 * Selif — Playlist Screen
 * Displays playlist details and songs.
 * Phase 2 feature — stub for Phase 1.
 */

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun PlaylistScreen(
    playlistId: String,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Text("Playlist: $playlistId (Phase 2)")
}
