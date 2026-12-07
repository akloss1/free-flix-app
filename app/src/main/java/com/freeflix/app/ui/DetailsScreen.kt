package com.freeflix.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.freeflix.app.data.Movie

@Composable
fun DetailsScreen(movie: Movie, onBack: () -> Unit) {
    val context = LocalContext.current
    val links = movie.sources.filter { it.name.isNotBlank() && it.url.isNotBlank() }
    Scaffold(
        containerColor = Ink,
        topBar = {
            FreeFlixTopBar(
                title = { Text(movie.title, maxLines = 1) },
                onBack = onBack,
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            PosterArt(
                movie = movie,
                modifier = Modifier
                    .width(168.dp)
                    .aspectRatio(2f / 3f)
                    .align(Alignment.CenterHorizontally),
            )
            Text(
                text = movie.title,
                modifier = Modifier.padding(top = 16.dp),
                color = Cream,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = metaLine(movie),
                modifier = Modifier.padding(top = 6.dp),
                color = Gold,
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = movie.genres.filter { it.isNotBlank() }.joinToString(" · ").ifBlank { "Genre unknown" },
                modifier = Modifier.padding(top = 6.dp),
                color = Mist,
                style = MaterialTheme.typography.bodyMedium,
            )
            Fact(label = "Director", value = displayText(movie.director, "Unknown"))
            Fact(
                label = "Cast",
                value = movie.cast.filter { it.isNotBlank() }.joinToString(", ").ifBlank { "Unknown" },
            )
            Fact(label = "Plot", value = displayText(movie.plot, "No plot summary."))
            HorizontalDivider(
                modifier = Modifier.padding(top = 20.dp),
                color = InkCard,
            )
            Text(
                text = "Watch",
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
                color = Cream,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            if (links.isEmpty()) {
                Text("No watch links for this title.", color = Mist)
            } else {
                links.forEach { source ->
                    val https = source.url.startsWith("https://")
                    Button(
                        onClick = { openWatchLink(context, source.url) },
                        enabled = https,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Gold,
                            contentColor = Ink,
                            disabledContainerColor = InkCard,
                            disabledContentColor = Mist,
                        ),
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (https) "Watch on ${source.name}" else "${source.name} link unavailable")
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun Fact(label: String, value: String) {
    Column(Modifier.padding(top = 14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, color = Mist, style = MaterialTheme.typography.labelLarge)
        Text(value, color = Cream, style = MaterialTheme.typography.bodyLarge)
    }
}
