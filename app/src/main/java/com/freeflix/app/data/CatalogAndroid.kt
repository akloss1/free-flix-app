package com.freeflix.app.data

import android.content.Context
import java.io.File

fun catalogRepository(context: Context): CatalogRepository {
    val appContext = context.applicationContext
    return CatalogRepository(
        cacheFile = File(appContext.filesDir, "catalog.json"),
        readBundled = {
            appContext.assets.open("catalog.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        },
    )
}
