package com.discovertunisia.app

import android.app.Application
import android.net.ConnectivityManager
import android.net.Network
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.discovertunisia.app.data.AppDatabase
import com.discovertunisia.app.data.Repository
import com.discovertunisia.app.data.WikipediaImages
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient

class DiscoverApp : Application(), ImageLoaderFactory {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    lateinit var repository: Repository
        private set

    override fun onCreate() {
        super.onCreate()
        repository = Repository(this, AppDatabase.create(this))
        startSeeding()
        retryImagesWhenOnline()
    }

    fun startSeeding() {
        appScope.launch {
            repository.seedCatalog()
            repository.resolveMissingImages()
        }
    }

    /** Si l'application a démarré hors ligne, récupère les images dès que le réseau revient. */
    private fun retryImagesWhenOnline() {
        val cm = getSystemService(ConnectivityManager::class.java) ?: return
        try {
            cm.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    appScope.launch { repository.resolveMissingImages() }
                }
            })
        } catch (e: RuntimeException) {
            // Pas de suivi réseau possible : les images seront retentées au prochain lancement.
        }
    }

    /** Chargeur d'images Coil qui s'identifie auprès de Wikimedia (sinon HTTP 403). */
    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            .okHttpClient {
                OkHttpClient.Builder()
                    .addInterceptor { chain ->
                        chain.proceed(
                            chain.request().newBuilder()
                                .header("User-Agent", WikipediaImages.USER_AGENT)
                                .build(),
                        )
                    }
                    .build()
            }
            .crossfade(true)
            .build()
}
