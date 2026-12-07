package com.freeflix.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.freeflix.app.data.CatalogBounds
import com.freeflix.app.data.MovieFilters
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterSheet(
    bounds: CatalogBounds,
    filters: MovieFilters,
    onChange: (MovieFilters) -> Unit,
    onDismiss: () -> Unit,
) {
    val yearStart = (filters.yearMin ?: bounds.yearMin).coerceIn(bounds.yearMin, bounds.yearMax)
    val yearEnd = (filters.yearMax ?: bounds.yearMax).coerceIn(bounds.yearMin, bounds.yearMax)
    val runtimeStart = (filters.runtimeMin ?: bounds.runtimeMin).coerceIn(bounds.runtimeMin, bounds.runtimeMax)
    val runtimeEnd = (filters.runtimeMax ?: bounds.runtimeMax).coerceIn(bounds.runtimeMin, bounds.runtimeMax)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = InkRaised,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
        ) {
            Text(
                text = "Filters",
                color = Cream,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
            TextButton(onClick = { onChange(MovieFilters()) }) {
                Text("Reset", color = Gold)
            }
            FilterLabel("Genre")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = filters.genre == null,
                    onClick = { onChange(filters.copy(genre = null)) },
                    label = { Text("All") },
                )
                bounds.genres.forEach { genre ->
                    FilterChip(
                        selected = filters.genre == genre,
                        onClick = {
                            onChange(filters.copy(genre = if (filters.genre == genre) null else genre))
                        },
                        label = { Text(genre) },
                    )
                }
            }
            FilterLabel("Year")
            if (bounds.yearMax > bounds.yearMin) {
                RangeSlider(
                    value = yearStart.toFloat().coerceAtMost(yearEnd.toFloat())..yearEnd.toFloat().coerceAtLeast(yearStart.toFloat()),
                    onValueChange = { range ->
                        onChange(
                            filters.copy(
                                yearMin = range.start.roundToInt().coerceIn(bounds.yearMin, bounds.yearMax),
                                yearMax = range.endInclusive.roundToInt().coerceIn(bounds.yearMin, bounds.yearMax),
                            ),
                        )
                    },
                    valueRange = bounds.yearMin.toFloat()..bounds.yearMax.toFloat(),
                    steps = (bounds.yearMax - bounds.yearMin - 1).coerceAtLeast(0),
                )
                Text("$yearStart – $yearEnd", color = Mist)
            } else {
                Text("${bounds.yearMin}", color = Mist)
            }
            FilterLabel("Minimum IMDb rating")
            Slider(
                value = filters.minRating.toFloat().coerceIn(0f, 10f),
                onValueChange = { value ->
                    val snapped = (value * 2f).roundToInt() / 2f
                    onChange(filters.copy(minRating = snapped.toDouble()))
                },
                valueRange = 0f..10f,
                steps = 19,
            )
            Text(
                text = if (filters.minRating <= 0.0) {
                    "Any rating"
                } else {
                    String.format(Locale.US, "%.1f+", filters.minRating)
                },
                color = Mist,
            )
            FilterLabel("Runtime (minutes)")
            if (bounds.runtimeMax > bounds.runtimeMin) {
                RangeSlider(
                    value = runtimeStart.toFloat().coerceAtMost(runtimeEnd.toFloat())..
                        runtimeEnd.toFloat().coerceAtLeast(runtimeStart.toFloat()),
                    onValueChange = { range ->
                        onChange(
                            filters.copy(
                                runtimeMin = range.start.roundToInt().coerceIn(bounds.runtimeMin, bounds.runtimeMax),
                                runtimeMax = range.endInclusive.roundToInt().coerceIn(bounds.runtimeMin, bounds.runtimeMax),
                            ),
                        )
                    },
                    valueRange = bounds.runtimeMin.toFloat()..bounds.runtimeMax.toFloat(),
                    steps = (bounds.runtimeMax - bounds.runtimeMin - 1).coerceAtLeast(0),
                )
                Text("$runtimeStart – $runtimeEnd min", color = Mist)
            } else {
                Text("${bounds.runtimeMin} min", color = Mist)
            }
            FilterLabel("Source")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = filters.source == null,
                    onClick = { onChange(filters.copy(source = null)) },
                    label = { Text("All") },
                )
                bounds.sources.forEach { source ->
                    FilterChip(
                        selected = filters.source == source,
                        onClick = {
                            onChange(filters.copy(source = if (filters.source == source) null else source))
                        },
                        label = { Text(source) },
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterLabel(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
        color = Cream,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
    )
}
