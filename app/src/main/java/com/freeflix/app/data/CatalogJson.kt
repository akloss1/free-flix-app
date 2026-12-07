package com.freeflix.app.data

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement

internal val catalogJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
    coerceInputValues = true
    explicitNulls = false
}

fun parseCatalog(text: String): List<Movie> {
    val element = try {
        catalogJson.parseToJsonElement(text)
    } catch (_: Exception) {
        return emptyList()
    }
    val array = element as? JsonArray ?: return emptyList()
    return array.mapNotNull { item ->
        if (item !is JsonObject) return@mapNotNull null
        try {
            catalogJson.decodeFromJsonElement(Movie.serializer(), item)
                .takeIf { it.imdbId.isNotBlank() && it.title.isNotBlank() }
        } catch (_: Exception) {
            null
        }
    }
}
