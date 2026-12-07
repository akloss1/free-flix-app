package com.freeflix.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.freeflix.app.data.Movie
import com.freeflix.app.data.featuredMovies
import com.freeflix.app.data.genreRows

@Composable
fun HomeScreen(
    movies: List<Movie>,
    offline: Boolean,
    filtersActive: Boolean,
    loading: Boolean,
    loadError: Boolean,
    onMovie: (Movie) -> Unit,
    onSearch: () -> Unit,
    onFilter: () -> Unit,
    onAll: () -> Unit,
    onClearFilters: () -> Unit,
) {
    val featured = remember(movies) { featuredMovies(movies) }
    val rows = remember(movies) { genreRows(movies) }
    Scaffold(
        containerColor = Ink,
        topBar = {
            FreeFlixTopBar(
                title = { FreeFlixWordmark() },
                actions = {
                    IconButton(onClick = onSearch) {
                        Icon(Icons.Filled.Search, contentDescription = "Search")
                    }
                    TextButton(onClick = onFilter, enabled = !loadError) {
                        Text(
                            "Filter",
                            color = if (filtersActive) Gold else Cream,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    TextButton(onClick = onAll) {
                        Text("All", color = Gold, fontWeight = FontWeight.SemiBold)
                    }
                },
            )
        },
    ) { padding ->
        if (loading && movies.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Gold)
            }
            return@Scaffold
        }
        if (loadError) {
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Text("Couldn't load the movie catalog.", color = Cream, style = MaterialTheme.typography.titleMedium)
            }
            return@Scaffold
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 28.dp),
        ) {
            if (offline) {
                item {
                    Text(
                        text = "Showing the saved catalog.",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                        color = Gold,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            if (filtersActive) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${movies.size} movies match",
                            color = Mist,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = onClearFilters) {
                            Text("Clear", color = Gold)
                        }
                    }
                }
            }
            if (!loading && movies.isEmpty()) {
                item {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 24.dp)) {
                        Text("No movies match these filters.", color = Cream)
                        Button(
                            onClick = onClearFilters,
                            modifier = Modifier.padding(top = 12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Ink),
                        ) {
                            Text("Clear filters")
                        }
                    }
                }
            }
            if (featured.isNotEmpty()) {
                item { SectionTitle("Featured") }
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(featured, key = { it.imdbId }) { movie ->
                            PosterCard(
                                movie = movie,
                                modifier = Modifier.width(136.dp),
                                overlayTitle = true,
                                onClick = { onMovie(movie) },
                            )
                        }
                    }
                }
            }
            rows.forEach { row ->
                item(key = "header-${row.genre}") { SectionTitle(row.genre) }
                item(key = "row-${row.genre}") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(row.movies, key = { it.imdbId }) { movie ->
                            PosterCard(
                                movie = movie,
                                modifier = Modifier.width(108.dp),
                                onClick = { onMovie(movie) },
                            )
                        }
                    }
                }
            }
        }
    }
}
