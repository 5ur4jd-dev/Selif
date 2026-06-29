package com.suraj.selif

/**
 * Selif — Music Streaming Application
 * Developed by Suraj — https://mrsuraj.rf.gd
 * GitHub: https://github.com/5ur4jd-dev
 *
 * © 2026 Suraj. All rights reserved.
 * Built from scratch. Concept-inspired only — no code copied from any GPL project.
 */

import android.app.Application
import androidx.media3.common.util.UnstableApi
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

@HiltAndroidApp
class SelifApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }

        Timber.i("Selif starting up — developed by Suraj")
    }
}
