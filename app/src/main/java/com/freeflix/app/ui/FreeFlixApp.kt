package com.freeflix.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.freeflix.app.data.Movie
import com.freeflix.app.data.MovieFilters
import com.freeflix.app.data.applyFilters
import com.freeflix.app.data.catalogBounds
import com.freeflix.app.data.catalogRepository
import com.freeflix.app.data.isActive
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private sealed interface Route {
    fun encode(): String

    data object Home : Route {
        override fun encode() = "home"
    }

    data object Search : Route {
        override fun encode() = "search"
    }

    data object All : Route {
        override fun encode() = "all"
    }

    data class Details(val imdbId: String) : Route {
        override fun encode() = "details:$imdbId"
    }

    companion object {
        fun decode(value: String): Route = when {
            value == "home" -> Home
            value == "search" -> Search
            value == "all" -> All
            value.startsWith("details:") -> Details(value.removePrefix("details:"))
            else -> Home
        }
    }
}

private val routeStackSaver = listSaver<SnapshotStateList<Route>, String>(
    save = { list -> list.map { it.encode() } },
    restore = { saved ->
        val routes = saved.map { Route.decode(it) }
        if (routes.isEmpty()) mutableStateListOf(Route.Home) else routes.toMutableStateList()
    },
)

@Composable
fun FreeFlixApp() {
    val context = LocalContext.current
    val repository = remember { catalogRepository(context) }
    var movies by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var offline by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf(false) }
    var showFilters by rememberSaveable { mutableStateOf(false) }
    var genre by rememberSaveable { mutableStateOf("") }
    var source by rememberSaveable { mutableStateOf("") }
    var minRating by rememberSaveable { mutableStateOf(0f) }
    var yearMin by rememberSaveable { mutableStateOf(-1) }
    var yearMax by rememberSaveable { mutableStateOf(-1) }
    var runtimeMin by rememberSaveable { mutableStateOf(-1) }
    var runtimeMax by rememberSaveable { mutableStateOf(-1) }
    var query by rememberSaveable { mutableStateOf("") }
    val backStack = rememberSaveable(saver = routeStackSaver) { mutableStateListOf(Route.Home) }

    LaunchedEffect(repository) {
        val local = withContext(Dispatchers.IO) { repository.loadLocal() }
        if (local.movies.isNotEmpty()) {
            movies = local.movies
            loading = false
        }
        val fresh = withContext(Dispatchers.IO) { repository.refresh() }
        if (fresh != null && fresh.movies.isNotEmpty()) {
            movies = fresh.movies
            offline = false
            loadError = false
        } else if (movies.isEmpty()) {
            loadError = true
            offline = true
        } else {
            offline = true
        }
        loading = false
    }

    val filters = MovieFilters(
        genre = genre.ifBlank { null },
        source = source.ifBlank { null },
        minRating = minRating.toDouble(),
        yearMin = yearMin.takeIf { it >= 0 },
        yearMax = yearMax.takeIf { it >= 0 },
        runtimeMin = runtimeMin.takeIf { it >= 0 },
        runtimeMax = runtimeMax.takeIf { it >= 0 },
    )
    val bounds = remember(movies) { catalogBounds(movies) }
    val visible = remember(movies, filters, bounds) { applyFilters(movies, filters, bounds) }
    val route = backStack.last()

    fun pop() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }

    fun openMovie(movie: Movie) {
        backStack.add(Route.Details(movie.imdbId))
    }

    fun updateFilters(next: MovieFilters) {
        genre = next.genre.orEmpty()
        source = next.source.orEmpty()
        minRating = next.minRating.toFloat()
        yearMin = next.yearMin ?: -1
        yearMax = next.yearMax ?: -1
        runtimeMin = next.runtimeMin ?: -1
        runtimeMax = next.runtimeMax ?: -1
    }

    BackHandler(enabled = backStack.size > 1 || showFilters) {
        if (showFilters) showFilters = false else pop()
    }

    when (route) {
        Route.Home -> HomeScreen(
            movies = visible,
            offline = offline,
            filtersActive = filters.isActive(bounds),
            loading = loading,
            loadError = loadError,
            onMovie = ::openMovie,
            onSearch = { backStack.add(Route.Search) },
            onFilter = { showFilters = true },
            onAll = { backStack.add(Route.All) },
            onClearFilters = { updateFilters(MovieFilters()) },
        )
        Route.Search -> SearchScreen(
            movies = visible,
            query = query,
            onQuery = { query = it },
            onMovie = ::openMovie,
            onBack = ::pop,
        )
        Route.All -> AllMoviesScreen(
            movies = visible,
            onMovie = ::openMovie,
            onBack = ::pop,
        )
        is Route.Details -> {
            val movie = movies.firstOrNull { it.imdbId == route.imdbId }
            if (movie == null) {
                MissingMovie(onBack = ::pop)
            } else {
                DetailsScreen(movie = movie, onBack = ::pop)
            }
        }
    }

    if (showFilters && movies.isNotEmpty()) {
        FilterSheet(
            bounds = bounds,
            filters = filters,
            onChange = ::updateFilters,
            onDismiss = { showFilters = false },
        )
    }
}

@Composable
private fun MissingMovie(onBack: () -> Unit) {
    Scaffold(
        containerColor = Ink,
        topBar = { FreeFlixTopBar(title = { Text("Movie") }, onBack = onBack) },
    ) { padding ->
        Text(
            text = "This movie isn't in the catalog.",
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            color = Cream,
        )
    }
}
