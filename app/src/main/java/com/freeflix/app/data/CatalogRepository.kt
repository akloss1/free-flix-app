package com.freeflix.app.data

import java.io.File
import java.net.HttpURLConnection
import java.net.URL

const val CATALOG_URL = "https://raw.githubusercontent.com/akloss1/free-flix-app/main/data/catalog.json"

enum class CatalogOrigin {
    NETWORK,
    CACHE,
    BUNDLED,
}

data class CatalogLoad(
    val movies: List<Movie>,
    val origin: CatalogOrigin,
)

/**
 * Loads the catalog from [CATALOG_URL], stores the last good response, and falls back to
 * that cache or the bundled asset. [fetchRemote] is replaceable so tests can simulate offline.
 */
class CatalogRepository(
    private val cacheFile: File,
    private val readBundled: () -> String,
    private val fetchRemote: () -> String = ::fetchCatalogUrl,
) {
    fun loadLocal(): CatalogLoad {
        readCache()?.let { return CatalogLoad(it, CatalogOrigin.CACHE) }
        return CatalogLoad(readBundledMovies(), CatalogOrigin.BUNDLED)
    }

    fun refresh(): CatalogLoad? {
        return try {
            val body = fetchRemote()
            val movies = parseCatalog(body)
            if (movies.isEmpty()) return null
            writeCache(body)
            CatalogLoad(movies, CatalogOrigin.NETWORK)
        } catch (_: Exception) {
            null
        }
    }

    private fun readCache(): List<Movie>? {
        if (!cacheFile.isFile) return null
        return try {
            parseCatalog(cacheFile.readText()).takeIf { it.isNotEmpty() }
        } catch (_: Exception) {
            null
        }
    }

    private fun readBundledMovies(): List<Movie> =
        try {
            parseCatalog(readBundled())
        } catch (_: Exception) {
            emptyList()
        }

    private fun writeCache(body: String) {
        cacheFile.parentFile?.mkdirs()
        val tmp = File(cacheFile.parentFile, "${cacheFile.name}.tmp")
        tmp.writeText(body)
        if (!tmp.renameTo(cacheFile)) {
            cacheFile.writeText(body)
            tmp.delete()
        }
    }
}

fun fetchCatalogUrl(): String {
    val connection = (URL(CATALOG_URL).openConnection() as HttpURLConnection).apply {
        instanceFollowRedirects = true
        connectTimeout = 15_000
        readTimeout = 20_000
        requestMethod = "GET"
        setRequestProperty("Accept", "application/json")
        setRequestProperty("User-Agent", "FreeFlix/1.0 (Android)")
    }
    try {
        val code = connection.responseCode
        if (code !in 200..299) error("HTTP $code")
        return connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
    } finally {
        connection.disconnect()
    }
}
