package com.yalantis.ucrop.sample

import android.app.Application
import com.yalantis.ucrop.UCropHttpClientStore
import okhttp3.ConnectionSpec
import okhttp3.OkHttpClient

/**
 * Application class of the sample app: provides the HTTP client uCrop uses to load images from the internet.
 */
class SampleApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val spec =
            ConnectionSpec
                .Builder(ConnectionSpec.MODERN_TLS)
                .allEnabledCipherSuites()
                .allEnabledTlsVersions()
                .build()
        UCropHttpClientStore.INSTANCE.client = OkHttpClient.Builder().connectionSpecs(listOf(spec)).build()
    }
}
