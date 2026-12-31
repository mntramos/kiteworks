package com.app.kiteworks

import android.content.Context
import com.app.kiteworks.data.CatalogRepository
import com.app.kiteworks.data.InstalledApps
import com.app.kiteworks.install.Installer
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()
    val installed = InstalledApps(appContext)
    val catalog = CatalogRepository(appContext, client)
    val installer = Installer(appContext, client, installed)
}
