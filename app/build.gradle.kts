import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

val keystoreProperties = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}

fun signingValue(property: String, env: String): String? =
    System.getenv(env)?.takeIf { it.isNotBlank() }
        ?: keystoreProperties.getProperty(property)?.takeIf { it.isNotBlank() }

android {
    namespace = "com.freeflix.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.freeflix.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
    }

    signingConfigs {
        create("release") {
            val path = signingValue("storeFile", "FREEFLIX_STORE_FILE")
            val storePass = signingValue("storePassword", "FREEFLIX_STORE_PASSWORD")
            val alias = signingValue("keyAlias", "FREEFLIX_KEY_ALIAS")
            val keyPass = signingValue("keyPassword", "FREEFLIX_KEY_PASSWORD")
            if (path != null && storePass != null && alias != null && keyPass != null) {
                storeFile = rootProject.file(path)
                storePassword = storePass
                keyAlias = alias
                keyPassword = keyPass
                storeType = signingValue("storeType", "FREEFLIX_STORE_TYPE") ?: "PKCS12"
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            val releaseSigning = signingConfigs.getByName("release")
            if (releaseSigning.storeFile != null) {
                signingConfig = releaseSigning
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }
}

val verifyBundledCatalog = tasks.register("verifyBundledCatalog") {
    doLast {
        val sourceCatalog = rootProject.file("data/catalog.json")
        val bundledCatalog = file("src/main/assets/catalog.json")
        if (!sourceCatalog.isFile || !bundledCatalog.isFile) {
            throw GradleException("data/catalog.json and app/src/main/assets/catalog.json are both required.")
        }
        if (!sourceCatalog.readBytes().contentEquals(bundledCatalog.readBytes())) {
            throw GradleException("app/src/main/assets/catalog.json must be an exact copy of data/catalog.json")
        }
    }
}

tasks.matching { it.name == "preBuild" }.configureEach {
    dependsOn(verifyBundledCatalog)
}

tasks.matching { it.name == "assembleRelease" }.configureEach {
    doFirst {
        val store = android.signingConfigs.getByName("release").storeFile
        if (store == null || !store.isFile) {
            throw GradleException(
                "Release signing is not configured. Set keystore.properties or " +
                    "FREEFLIX_STORE_FILE, FREEFLIX_STORE_PASSWORD, FREEFLIX_KEY_ALIAS, and FREEFLIX_KEY_PASSWORD.",
            )
        }
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("io.coil-kt:coil-compose:2.7.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")

    testImplementation("junit:junit:4.13.2")
}
