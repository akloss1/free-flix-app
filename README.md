# Free Flix

Free Flix is a small Android app that browses a catalog of free, legally streamable movies and opens each title’s watch page in another app or the browser. It does not play or download video, and it has no accounts, analytics, or payments.

The only network calls are:

- the catalog at `https://raw.githubusercontent.com/akloss1/free-flix-app/main/data/catalog.json`
- poster image URLs from that catalog

On launch the app reads the last saved catalog (or the copy bundled in the APK, on a first offline launch), then tries to refresh from the URL above. A successful response replaces the on-device cache. A failed refresh keeps the saved copy.

`data/catalog.json` is the catalog. `app/src/main/assets/catalog.json` is the same file, byte for byte, so the app still has movies with no network.

## Screens

- **Home** shows a Featured row, then a horizontal poster row for each genre, plus **All** for a poster grid.
- **Search** matches title, cast, or director.
- **Filters** narrow by genre, year, minimum IMDb rating, runtime, and source. They apply to Home, Search, and All.
- **Details** shows the poster and the title’s year, rating, runtime, MPAA rating, genres, director, cast, and plot. Each source has a **Watch** button that sends `ACTION_VIEW` for the https link.

Missing posters and missing text use placeholders.

## Featured

Featured is the 10 movies with the highest IMDb rating. Ties break by `added_at` (newer first), then title (A–Z, accents folded), then `imdb_id`. A null rating sorts after every rated title. Genre rows use the same ordering. Filters are applied before Featured and the genre rows are built.

## Build

Kotlin, Jetpack Compose, a standard Gradle Android project. JDK 17 or newer.

Release builds are signed. The keystore and passwords stay out of git. Put them in an untracked `keystore.properties` in the repo root:

```
storeFile=/absolute/path/free-flix-release.jks
storePassword=
keyAlias=freeflix
keyPassword=
storeType=PKCS12
```

Or export `FREEFLIX_STORE_FILE`, `FREEFLIX_STORE_PASSWORD`, `FREEFLIX_KEY_ALIAS`, `FREEFLIX_KEY_PASSWORD`, and optionally `FREEFLIX_STORE_TYPE`. Environment variables win over the properties file.

```
export ANDROID_HOME=$HOME/android-sdk
./gradlew assembleRelease
```

The signed APK is `app/build/outputs/apk/release/app-release.apk`. Future updates have to use the same release key.
