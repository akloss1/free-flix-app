package com.freeflix.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.freeflix.app.data.Movie
import com.freeflix.app.data.foldSearch
import com.freeflix.app.data.matchingCast
import com.freeflix.app.data.searchMovies

@Composable
fun SearchScreen(
    movies: List<Movie>,
    query: String,
    onQuery: (String) -> Unit,
    onMovie: (Movie) -> Unit,
    onBack: () -> Unit,
) {
    val results = remember(movies, query) { searchMovies(movies, query) }
    Scaffold(
        containerColor = Ink,
        topBar = {
            FreeFlixTopBar(
                title = { Text("Search") },
                onBack = onBack,
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = query,
                onValueChange = onQuery,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Title, actor, or director") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Cream,
                    unfocusedTextColor = Cream,
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Mist,
                    cursorColor = Gold,
                    focusedPlaceholderColor = Mist,
                    unfocusedPlaceholderColor = Mist,
                ),
            )
            when {
                query.isBlank() -> {
                    Text(
                        text = "Search by title, actor, or director.",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        color = Mist,
                    )
                }
                results.isEmpty() -> {
                    Text(
                        text = "No movies match “$query”.",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        color = Cream,
                    )
                }
                else -> {
                    Text(
                        text = "${results.size} found",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                        color = Mist,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                        items(results, key = { it.imdbId }) { movie ->
                            SearchResultRow(movie = movie, query = query, onClick = { onMovie(movie) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultRow(movie: Movie, query: String, onClick: () -> Unit) {
    val castHits = matchingCast(movie, query)
    val needle = query.foldSearch().trim()
    val directorHit = movie.director
        ?.takeIf { it.foldSearch().contains(needle) && castHits.isEmpty() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PosterArt(
            movie = movie,
            modifier = Modifier.width(64.dp).aspectRatio(2f / 3f),
        )
        Column(Modifier.padding(start = 12.dp).weight(1f)) {
            Text(
                text = movie.title,
                color = Cream,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = metaLine(movie),
                color = Mist,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val match = when {
                castHits.isNotEmpty() -> castHits.joinToString()
                directorHit != null -> directorHit
                else -> null
            }
            if (match != null) {
                Text(
                    text = match,
                    color = Gold,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
