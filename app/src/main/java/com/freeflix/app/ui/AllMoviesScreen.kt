package com.freeflix.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.freeflix.app.data.Movie
import com.freeflix.app.data.moviesByTitle

@Composable
fun AllMoviesScreen(
    movies: List<Movie>,
    onMovie: (Movie) -> Unit,
    onBack: () -> Unit,
) {
    val ordered = remember(movies) { moviesByTitle(movies) }
    Scaffold(
        containerColor = Ink,
        topBar = {
            FreeFlixTopBar(
                title = { Text("All movies") },
                onBack = onBack,
            )
        },
    ) { padding ->
        if (ordered.isEmpty()) {
            Text(
                text = "No movies to show.",
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                color = Cream,
                style = MaterialTheme.typography.bodyLarge,
            )
            return@Scaffold
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 108.dp),
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            items(ordered, key = { it.imdbId }) { movie ->
                PosterCard(movie = movie, onClick = { onMovie(movie) })
            }
        }
    }
}
