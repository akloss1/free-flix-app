package com.freeflix.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import coil.ImageLoader
import coil.Coil
import com.freeflix.app.ui.FreeFlixApp
import com.freeflix.app.ui.FreeFlixTheme
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = Color.parseColor("#0B0B0F")
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(bars),
            navigationBarStyle = SystemBarStyle.dark(bars),
        )
        Coil.setImageLoader(posterImageLoader())
        setContent {
            FreeFlixTheme {
                FreeFlixApp()
            }
        }
    }

    private fun posterImageLoader(): ImageLoader {
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header(
                        "User-Agent",
                        "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 " +
                            "(KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36",
                    )
                    .build()
                chain.proceed(request)
            }
            .build()
        return ImageLoader.Builder(this)
            .callFactory(client)
            .crossfade(true)
            .build()
    }
}
