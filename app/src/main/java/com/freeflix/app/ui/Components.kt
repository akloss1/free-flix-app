package com.freeflix.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.freeflix.app.data.Movie

@Composable
fun FreeFlixWordmark() {
    val style = MaterialTheme.typography.titleLarge
    Row {
        Text("Free ", color = Cream, fontWeight = FontWeight.SemiBold, style = style)
        Text("Flix", color = Gold, fontWeight = FontWeight.SemiBold, style = style)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FreeFlixTopBar(
    title: @Composable () -> Unit,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    TopAppBar(
        title = title,
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Ink,
            titleContentColor = Cream,
            navigationIconContentColor = Cream,
            actionIconContentColor = Cream,
        ),
    )
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 8.dp),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = Cream,
    )
}

@Composable
fun PosterArt(
    movie: Movie,
    modifier: Modifier = Modifier,
    showTitleInFallback: Boolean = true,
    overlayTitle: Boolean = false,
) {
    val shape = RoundedCornerShape(12.dp)
    val url = movie.posterUrl?.takeIf { it.startsWith("https://") }
    Box(
        modifier = modifier
            .clip(shape)
            .background(InkCard),
    ) {
        if (url == null) {
            PosterFallback(if (showTitleInFallback) movie.title else null)
        } else {
            SubcomposeAsyncImage(
                model = url,
                contentDescription = "${movie.title}, ${movie.year}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = { Box(Modifier.fillMaxSize().background(InkCard)) },
                error = { PosterFallback(if (showTitleInFallback) movie.title else null) },
            )
        }
        if (overlayTitle) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color(0xE6000000)),
                        ),
                    )
                    .padding(horizontal = 8.dp, vertical = 8.dp),
            ) {
                Text(
                    text = movie.title,
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${formatRating(movie.imdbRating)} · ${movie.year}",
                    color = Gold,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun PosterFallback(title: String?) {
    Column(
        modifier = Modifier.fillMaxSize().padding(8.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "No poster",
            color = Mist,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
        )
        if (!title.isNullOrBlank()) {
            Text(
                text = title,
                color = Cream,
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
}

@Composable
fun PosterCard(
    movie: Movie,
    modifier: Modifier = Modifier,
    overlayTitle: Boolean = false,
    onClick: () -> Unit,
) {
    Column(
        modifier = modifier.clickable(role = Role.Button, onClick = onClick),
    ) {
        PosterArt(
            movie = movie,
            modifier = Modifier.fillMaxWidth().aspectRatio(2f / 3f),
            showTitleInFallback = !overlayTitle,
            overlayTitle = overlayTitle,
        )
        if (!overlayTitle) {
            Text(
                text = movie.title,
                modifier = Modifier.padding(top = 6.dp),
                color = Cream,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${movie.year} · ${formatRating(movie.imdbRating)}",
                color = Mist,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
            )
        }
    }
}
