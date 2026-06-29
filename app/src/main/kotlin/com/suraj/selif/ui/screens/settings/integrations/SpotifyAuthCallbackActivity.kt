package com.suraj.selif.ui.screens.settings.integrations

/**
 * Selif — Spotify OAuth Callback Activity
 * Handles the redirect from Spotify's authorization flow.
 * Phase 3 feature — stub for Phase 1.
 */

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Text
import com.suraj.selif.ui.theme.SelifTheme
import timber.log.Timber

class SpotifyAuthCallbackActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val uri = intent.data
        Timber.d("Spotify callback received: $uri")

        // Extract authorization code from the callback
        val code = uri?.getQueryParameter("code")
        val error = uri?.getQueryParameter("error")

        if (code != null) {
            // TODO: Phase 3 — Exchange code for tokens
            Timber.d("Authorization code received: $code")
        } else if (error != null) {
            Timber.e("Spotify auth error: $error")
        }

        setContent {
            SelifTheme {
                // Minimal content — activity auto-finishes
                Text("")
            }
        }

        finish()
    }
}
