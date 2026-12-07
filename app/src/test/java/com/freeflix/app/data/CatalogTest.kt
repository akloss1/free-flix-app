package com.freeflix.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class CatalogTest {
    @Test
    fun parsesRealCatalog() {
        val movies = parseCatalog(catalogFile().readText())
        assertEquals(79, movies.size)
        val shawshank = movies.first { it.imdbId == "tt0111161" }
        assertEquals("The Shawshank Redemption", shawshank.title)
        assertEquals(1994, shawshank.year)
        assertEquals(9.3, shawshank.imdbRating!!, 0.001)
        assertEquals(listOf("Drama"), shawshank.genres)
        assertEquals("Frank Darabont", shawshank.director)
        assertTrue(shawshank.cast.contains("Morgan Freeman"))
        assertEquals("Tubi", shawshank.sources.single().name)
        assertTrue(shawshank.sources.single().url.startsWith("https://"))
        assertNull(movies.first { it.imdbId == "tt0050083" }.mpaa)
    }

    @Test
    fun ignoresUnknownFieldsAndSkipsBadEntries() {
        val text = """
            [
              {"imdb_id":"tt1","title":"Ok","year":2000,"extra":true,"imdb_rating":null,"genres":null,"sources":[{"name":"Tubi","url":"https://example.com"}]},
              {"title":"missing id","year":1999},
              "nope",
              {"imdb_id":"","title":"blank","year":1999}
            ]
        """.trimIndent()
        val movies = parseCatalog(text)
        assertEquals(1, movies.size)
        assertEquals("Ok", movies[0].title)
        assertNull(movies[0].imdbRating)
        assertTrue(movies[0].genres.isEmpty())
        assertTrue(parseCatalog("""{"title":"not-an-array"}""").isEmpty())
    }

    @Test
    fun featuredIsHighestRatedThenNewerThenTitle() {
        val movies = listOf(
            Movie(imdbId = "b", title = "Bravo", year = 2000, imdbRating = 8.0, addedAt = "2020-01-01"),
            Movie(imdbId = "a", title = "Alpha", year = 2000, imdbRating = 8.0, addedAt = "2021-01-01"),
            Movie(imdbId = "c", title = "Charlie", year = 2000, imdbRating = 9.0, addedAt = "2019-01-01"),
            Movie(imdbId = "d", title = "Delta", year = 2000, imdbRating = null, addedAt = "2024-01-01"),
        )
        assertEquals(listOf("c", "a", "b", "d"), featuredMovies(movies).map { it.imdbId })

        val catalog = parseCatalog(catalogFile().readText())
        val featured = featuredMovies(catalog)
        assertEquals(10, featured.size)
        assertEquals("The Shawshank Redemption", featured.first().title)
        val ratings = featured.map { it.imdbRating ?: Double.NEGATIVE_INFINITY }
        assertEquals(ratings.sortedDescending(), ratings)
    }

    @Test
    fun searchMatchesTitleActorAndDirector() {
        val movies = parseCatalog(catalogFile().readText())
        assertEquals("tt0111161", searchMovies(movies, "shawshank").single().imdbId)
        assertTrue(searchMovies(movies, "Morgan Freeman").any { it.imdbId == "tt0111161" })
        assertTrue(searchMovies(movies, "darabont").any { it.imdbId == "tt0111161" })
        assertTrue(searchMovies(movies, "toshiro").any { it.title == "Seven Samurai" })
        assertTrue(searchMovies(movies, "zzzz-nope").isEmpty())
        assertEquals(listOf("Morgan Freeman"), matchingCast(movies.first { it.imdbId == "tt0111161" }, "freeman"))
    }

    @Test
    fun filtersGenreYearRatingRuntimeAndSource() {
        val movies = parseCatalog(catalogFile().readText())
        val bounds = catalogBounds(movies)
        val filtered = applyFilters(
            movies,
            MovieFilters(genre = "Drama", yearMin = 1990, yearMax = 1999, minRating = 9.0, source = "Tubi"),
            bounds,
        )
        assertTrue(filtered.any { it.imdbId == "tt0111161" })
        assertTrue(
            filtered.all { movie ->
                "Drama" in movie.genres &&
                    movie.year in 1990..1999 &&
                    (movie.imdbRating ?: 0.0) >= 9.0 &&
                    movie.sources.any { it.name == "Tubi" }
            },
        )
        assertFalse(applyFilters(movies, MovieFilters(source = "Internet Archive"), bounds).any { it.imdbId == "tt0111161" })

        val rows = genreRows(movies)
        assertEquals("Drama", rows.first().genre)
        assertTrue(rows.first().movies.all { "Drama" in it.genres })
        assertTrue(
            rows.zipWithNext().all { (a, b) ->
                a.movies.size > b.movies.size || (a.movies.size == b.movies.size && a.genre <= b.genre)
            },
        )
    }

    @Test
    fun nullRuntimeStaysUnlessRuntimeNarrows() {
        val movies = listOf(
            Movie(imdbId = "a", title = "A", year = 2000, runtimeMin = null, genres = listOf("Drama")),
            Movie(imdbId = "b", title = "B", year = 2000, runtimeMin = 90, genres = listOf("Drama")),
            Movie(imdbId = "c", title = "C", year = 2000, runtimeMin = 140, genres = listOf("Drama")),
        )
        val bounds = catalogBounds(movies)
        assertEquals(3, applyFilters(movies, MovieFilters(), bounds).size)
        val short = applyFilters(movies, MovieFilters(runtimeMin = 80, runtimeMax = 100), bounds)
        assertEquals(listOf("b"), short.map { it.imdbId })
    }

    @Test
    fun repositoryUsesBundleThenNetworkThenCache() {
        val dir = File(System.getProperty("java.io.tmpdir"), "freeflix-catalog-${System.nanoTime()}").apply { mkdirs() }
        val cache = File(dir, "catalog.json")
        val bundled = """[{"imdb_id":"ttB","title":"Bundled","year":2001,"sources":[{"name":"Tubi","url":"https://example.com/b"}]}]"""
        val remote = """[{"imdb_id":"ttN","title":"Remote","year":2002,"sources":[{"name":"Tubi","url":"https://example.com/n"}]}]"""
        var fetch: () -> String = { error("offline") }
        val repo = CatalogRepository(cache, { bundled }, { fetch() })

        val first = repo.loadLocal()
        assertEquals(CatalogOrigin.BUNDLED, first.origin)
        assertEquals("Bundled", first.movies.single().title)
        assertNull(repo.refresh())
        assertFalse(cache.exists())

        fetch = { remote }
        val fresh = repo.refresh()
        assertEquals(CatalogOrigin.NETWORK, fresh!!.origin)
        assertEquals("Remote", fresh.movies.single().title)

        fetch = { "<html>nope</html>" }
        assertNull(repo.refresh())
        val cached = repo.loadLocal()
        assertEquals(CatalogOrigin.CACHE, cached.origin)
        assertEquals("Remote", cached.movies.single().title)
    }

    private fun catalogFile(): File {
        val candidates = listOf(
            File("data/catalog.json"),
            File("../data/catalog.json"),
            File("../../data/catalog.json"),
        )
        return candidates.firstOrNull { it.isFile }
            ?: error("catalog.json not found from ${File(".").absolutePath}")
    }
}
