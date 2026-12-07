package com.freeflix.app.data

import java.text.Normalizer

const val FEATURED_COUNT = 10

data class MovieFilters(
    val genre: String? = null,
    val yearMin: Int? = null,
    val yearMax: Int? = null,
    val minRating: Double = 0.0,
    val runtimeMin: Int? = null,
    val runtimeMax: Int? = null,
    val source: String? = null,
)

data class CatalogBounds(
    val yearMin: Int,
    val yearMax: Int,
    val runtimeMin: Int,
    val runtimeMax: Int,
    val genres: List<String>,
    val sources: List<String>,
)

data class GenreRow(
    val genre: String,
    val movies: List<Movie>,
)

private val byRating = compareByDescending<Movie> { it.imdbRating ?: Double.NEGATIVE_INFINITY }
    .thenByDescending { it.addedAt.orEmpty() }
    .thenBy { it.title.foldSearch() }
    .thenBy { it.imdbId }

internal fun String.foldSearch(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD)
        .replace("\\p{Mn}+".toRegex(), "")
        .lowercase()

fun catalogBounds(movies: List<Movie>): CatalogBounds {
    if (movies.isEmpty()) {
        return CatalogBounds(1900, 2026, 60, 180, emptyList(), emptyList())
    }
    val genreOrder = movies.asSequence()
        .flatMap { it.genres.asSequence() }
        .filter { it.isNotBlank() }
        .groupingBy { it }
        .eachCount()
        .entries
        .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
        .map { it.key }
    val sources = movies.asSequence()
        .flatMap { it.sources.asSequence() }
        .map { it.name }
        .filter { it.isNotBlank() }
        .distinct()
        .sorted()
        .toList()
    val runtimes = movies.mapNotNull { it.runtimeMin }
    return CatalogBounds(
        yearMin = movies.minOf { it.year },
        yearMax = movies.maxOf { it.year },
        runtimeMin = runtimes.minOrNull() ?: 0,
        runtimeMax = runtimes.maxOrNull() ?: 0,
        genres = genreOrder,
        sources = sources,
    )
}

fun MovieFilters.isActive(bounds: CatalogBounds): Boolean {
    if (genre != null || source != null || minRating > 0.0) return true
    if (yearMin != null && yearMin > bounds.yearMin) return true
    if (yearMax != null && yearMax < bounds.yearMax) return true
    if (runtimeMin != null && runtimeMin > bounds.runtimeMin) return true
    if (runtimeMax != null && runtimeMax < bounds.runtimeMax) return true
    return false
}

fun applyFilters(movies: List<Movie>, filters: MovieFilters, bounds: CatalogBounds): List<Movie> {
    val yearMin = filters.yearMin ?: bounds.yearMin
    val yearMax = filters.yearMax ?: bounds.yearMax
    val runtimeMin = filters.runtimeMin ?: bounds.runtimeMin
    val runtimeMax = filters.runtimeMax ?: bounds.runtimeMax
    val runtimeNarrowed = runtimeMin > bounds.runtimeMin || runtimeMax < bounds.runtimeMax
    return movies.filter { movie ->
        if (filters.genre != null && filters.genre !in movie.genres) return@filter false
        if (movie.year !in yearMin..yearMax) return@filter false
        if (filters.minRating > 0.0) {
            val rating = movie.imdbRating ?: return@filter false
            if (rating + 0.001 < filters.minRating) return@filter false
        }
        if (runtimeNarrowed) {
            val runtime = movie.runtimeMin ?: return@filter false
            if (runtime !in runtimeMin..runtimeMax) return@filter false
        }
        if (filters.source != null && movie.sources.none { it.name == filters.source }) return@filter false
        true
    }
}

/** Highest IMDb rating, then newer added_at, then title, then imdb id. */
fun featuredMovies(movies: List<Movie>, limit: Int = FEATURED_COUNT): List<Movie> =
    movies.sortedWith(byRating).take(limit)

fun genreRows(movies: List<Movie>): List<GenreRow> =
    catalogBounds(movies).genres.map { genre ->
        GenreRow(
            genre = genre,
            movies = movies.filter { genre in it.genres }.sortedWith(byRating),
        )
    }

fun moviesByTitle(movies: List<Movie>): List<Movie> =
    movies.sortedWith(compareBy<Movie> { it.title.foldSearch() }.thenBy { it.year }.thenBy { it.imdbId })

fun searchMovies(movies: List<Movie>, query: String): List<Movie> {
    val needle = query.foldSearch().trim()
    if (needle.isEmpty()) return emptyList()
    return movies.mapNotNull { movie ->
        val rank = when {
            movie.title.foldSearch().contains(needle) -> 0
            movie.director?.foldSearch()?.contains(needle) == true -> 1
            movie.cast.any { it.foldSearch().contains(needle) } -> 2
            else -> return@mapNotNull null
        }
        rank to movie
    }.sortedWith(
        compareBy<Pair<Int, Movie>> { it.first }
            .thenByDescending { it.second.imdbRating ?: Double.NEGATIVE_INFINITY }
            .thenBy { it.second.title.foldSearch() }
            .thenBy { it.second.imdbId },
    ).map { it.second }
}

fun matchingCast(movie: Movie, query: String): List<String> {
    val needle = query.foldSearch().trim()
    if (needle.isEmpty()) return emptyList()
    return movie.cast.filter { it.foldSearch().contains(needle) }
}
