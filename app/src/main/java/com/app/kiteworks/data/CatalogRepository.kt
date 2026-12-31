package com.app.kiteworks.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException

class CatalogRepository(context: Context, private val client: OkHttpClient) {
    private val catalogFile = File(context.filesDir, "catalog.json")
    private val etagFile = File(context.filesDir, "catalog.etag")

    private val _apps = MutableStateFlow<List<AppEntry>?>(null)
    val apps: StateFlow<List<AppEntry>?> = _apps.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    private val _refreshing = MutableStateFlow(false)
    val refreshing: StateFlow<Boolean> = _refreshing.asStateFlow()

    suspend fun refresh() {
        _refreshing.value = true
        try {
            withContext(Dispatchers.IO) {
                if (_apps.value == null) loadCached()
                fetch()
            }
            _error.value = null
        } catch (e: Exception) {
            val hadCatalog = _apps.value != null
            _error.value = if (hadCatalog) "Couldn't refresh: ${e.message ?: "network error"}" else e.message ?: "Couldn't load the catalog"
        } finally {
            _refreshing.value = false
        }
    }

    private fun loadCached() {
        if (!catalogFile.exists()) return
        runCatching { parseCatalog(catalogFile.readText()) }.onSuccess { _apps.value = it }
    }

    private fun fetch() {
        val builder = Request.Builder().url(CATALOG_URL)
        val etag = if (etagFile.exists()) etagFile.readText() else null
        if (etag != null) builder.header("If-None-Match", etag)
        client.newCall(builder.build()).execute().use { response ->
            when {
                response.code == 304 -> Unit
                response.isSuccessful -> {
                    val body = response.body?.string() ?: throw IOException("Empty catalog response")
                    val parsed = parseCatalog(body)
                    catalogFile.writeText(body)
                    response.header("ETag")?.let { etagFile.writeText(it) }
                    _apps.value = parsed
                }
                else -> throw IOException("Catalog returned HTTP ${response.code}")
            }
        }
    }

    companion object {
        const val CATALOG_URL = "https://raw.githubusercontent.com/mntramos/kiteworks/main/catalog/apps.json"
    }
}
