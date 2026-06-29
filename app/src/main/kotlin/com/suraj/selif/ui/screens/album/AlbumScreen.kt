package com.suraj.selif.ui.screens.album

/**
 * Selif — Album Screen
 * Displays album details and songs.
 * Phase 2 feature — stub for Phase 1.
 */

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun AlbumScreen(
    albumId: String,
    onNavigateBack: () -> Unit,
    onNavigateToNowPlaying: () -> Unit,
    modifier: Modifier = Modifier
) {
    Text("Album: $albumId (Phase 2)")
}
