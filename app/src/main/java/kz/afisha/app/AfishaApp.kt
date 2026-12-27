package kz.afisha.app

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import kz.afisha.app.data.AppDb
import kz.afisha.app.data.Prefs
import kz.afisha.app.data.Repository
import okhttp3.OkHttpClient

class AfishaApp : Application(), ImageLoaderFactory {
    val repository: Repository by lazy {
        Repository(this, AppDb.create(this).dao(), Prefs(this))
    }

    /** Фото бір рет жүктелген соң дискіде қалады, келесіде интернетсіз де көрінеді. */
    override fun newImageLoader(): ImageLoader = ImageLoader.Builder(this)
        .okHttpClient {
            OkHttpClient.Builder().addInterceptor { chain ->
                // Wikimedia қай қосымша сұрап тұрғанын көрсетуді талап етеді
                chain.proceed(
                    chain.request().newBuilder()
                        .header("User-Agent", "AlemKZ/2.1 (Android; kz.afisha.app)")
                        .build()
                )
            }.build()
        }
        .respectCacheHeaders(false)
        .crossfade(true)
        .build()
}
