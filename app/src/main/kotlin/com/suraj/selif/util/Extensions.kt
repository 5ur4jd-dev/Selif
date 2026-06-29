package com.suraj.selif.util

/**
 * Selif — Kotlin Extensions
 * Utility extensions used across the app
 */

import android.text.format.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.TimeUnit

// Long (duration) extensions
fun Long.formatDuration(): String {
    if (this <= 0) return "0:00"
    val hours = TimeUnit.MILLISECONDS.toHours(this)
    val minutes = TimeUnit.MILLISECONDS.toMinutes(this) % 60
    val seconds = TimeUnit.MILLISECONDS.toSeconds(this) % 60

    return if (hours > 0) {
        String.format("%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format("%d:%02d", minutes, seconds)
    }
}

fun Long.formatDurationCompact(): String {
    if (this <= 0) return "0:00"
    val minutes = TimeUnit.MILLISECONDS.toMinutes(this)
    val seconds = TimeUnit.MILLISECONDS.toSeconds(this) % 60
    return String.format("%d:%02d", minutes, seconds)
}

// Int (seconds) extensions
fun Int.formatSeconds(): String {
    if (this <= 0) return "0:00"
    val minutes = this / 60
    val secs = this % 60
    return String.format("%d:%02d", minutes, secs)
}

// String extensions
fun String.ellipsize(maxLength: Int): String {
    return if (this.length > maxLength) {
        this.take(maxLength - 3) + "..."
    } else {
        this
    }
}

fun String?.orEmpty(default: String = ""): String = this ?: default

fun String.sanitizeForSearch(): String {
    return this.trim().replace(Regex("\\s+"), " ")
}

// Timestamp formatting
fun Long.formatRelativeTime(): String {
    return DateUtils.getRelativeTimeSpanString(
        this,
        System.currentTimeMillis(),
        DateUtils.MINUTE_IN_MILLIS
    ).toString()
}

fun Long.formatDate(pattern: String = "MMM dd, yyyy"): String {
    val sdf = SimpleDateFormat(pattern, Locale.getDefault())
    return sdf.format(this)
}

// Flow extensions
suspend fun <T> Flow<T>.currentValue(): T = this.first()

// Collections
fun <T> List<T>.moveItem(fromIndex: Int, toIndex: Int): List<T> {
    if (fromIndex == toIndex) return this
    val mutable = this.toMutableList()
    val item = mutable.removeAt(fromIndex)
    mutable.add(toIndex, item)
    return mutable
}

fun <T> List<T>.toggleItem(item: T): List<T> {
    return if (this.contains(item)) {
        this - item
    } else {
        this + item
    }
}

// Retry with exponential backoff
suspend fun <T> retryWithBackoff(
    times: Int = 3,
    initialDelay: Long = 100,
    maxDelay: Long = 1000,
    factor: Double = 2.0,
    block: suspend () -> T
): T {
    var currentDelay = initialDelay
    repeat(times - 1) {
        try {
            return block()
        } catch (e: Exception) {
            kotlinx.coroutines.delay(currentDelay)
            currentDelay = (currentDelay * factor).toLong().coerceAtMost(maxDelay)
        }
    }
    return block() // last attempt
}
