package com.example.mangareader

import android.app.Application
import android.content.Context
import com.example.mangareader.di.appModule
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import okhttp3.OkHttpClient
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class MangaReaderApplication : Application(), SingletonImageLoader.Factory {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@MangaReaderApplication)
            modules(appModule)
        }
    }

    override fun newImageLoader(context: Context): ImageLoader {
        val imageClient = OkHttpClient.Builder()
            .build()

        return ImageLoader.Builder(context)
            .components {
                add(
                    OkHttpNetworkFetcherFactory(
                        callFactory = { imageClient }
                    )
                )
            }
            .build()
    }
}
