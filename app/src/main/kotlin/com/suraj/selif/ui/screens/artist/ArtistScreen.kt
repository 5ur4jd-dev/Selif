package com.suraj.selif.ui.screens.artist

/**
 * Selif — Artist Screen
 * Displays artist details, top songs, and albums.
 * Phase 2 feature — stub for Phase 1.
 */

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun ArtistScreen(
    artistId: String,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Text("Artist: $artistId (Phase 2)")
}
