package com.freeflix.app.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WatchSource(
    val name: String = "",
    val url: String = "",
)

@Serializable
data class Movie(
    @SerialName("imdb_id") val imdbId: String,
    val title: String,
    val year: Int,
    @SerialName("imdb_rating") val imdbRating: Double? = null,
    @SerialName("imdb_url") val imdbUrl: String? = null,
    @SerialName("runtime_min") val runtimeMin: Int? = null,
    val genres: List<String> = emptyList(),
    val mpaa: String? = null,
    val director: String? = null,
    val cast: List<String> = emptyList(),
    val plot: String? = null,
    @SerialName("poster_url") val posterUrl: String? = null,
    @SerialName("added_at") val addedAt: String? = null,
    val sources: List<WatchSource> = emptyList(),
)
