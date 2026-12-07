package com.freeflix.app.ui

import com.freeflix.app.data.Movie
import java.util.Locale

fun formatRuntime(minutes: Int?): String {
    if (minutes == null || minutes <= 0) return "Runtime unknown"
    val hours = minutes / 60
    val rest = minutes % 60
    return when {
        hours == 0 -> "${rest}m"
        rest == 0 -> "${hours}h"
        else -> "${hours}h ${rest}m"
    }
}

fun formatRating(rating: Double?): String =
    if (rating == null) "No rating" else String.format(Locale.US, "%.1f", rating)

fun metaLine(movie: Movie): String {
    val rating = formatRating(movie.imdbRating)
    val mpaa = movie.mpaa?.takeIf { it.isNotBlank() } ?: "Not rated"
    return "${movie.year} · $rating · ${formatRuntime(movie.runtimeMin)} · $mpaa"
}

fun displayText(value: String?, fallback: String): String =
    value?.takeIf { it.isNotBlank() } ?: fallback
