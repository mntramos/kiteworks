package com.app.kiteworks.data

import org.json.JSONObject

data class Screenshot(val url: String, val alt: String)

data class AppEntry(
    val id: String,
    val name: String,
    val category: String,
    val tagline: String,
    val description: List<String>,
    val packageId: String,
    val repo: String,
    val versionName: String,
    val versionCode: Long,
    val minSdk: Int,
    val prerelease: Boolean,
    val apkUrl: String,
    val releaseUrl: String,
    val sha256: String,
    val sizeBytes: Long,
    val updatedAt: String,
    val releaseNotes: String,
    val iconUrl: String?,
    val screenshots: List<Screenshot>,
)

private val SHA256 = Regex("[0-9a-f]{64}")

// The catalog drives what gets downloaded and installed, so parsed entries are checked before use.
fun parseCatalog(json: String): List<AppEntry> {
    val root = JSONObject(json)
    require(root.optInt("schema") == 1) { "Unsupported catalog schema ${root.optInt("schema")}" }
    val array = root.getJSONArray("apps")
    return (0 until array.length()).map { i ->
        val o = array.getJSONObject(i)
        val description = o.getJSONArray("description").let { a -> (0 until a.length()).map(a::getString) }
        val screenshots = o.optJSONArray("screenshots")?.let { a ->
            (0 until a.length()).map { j ->
                val s = a.getJSONObject(j)
                Screenshot(s.getString("url"), s.optString("alt"))
            }
        }.orEmpty()
        val entry = AppEntry(
            id = o.getString("id"),
            name = o.getString("name"),
            category = o.optString("category"),
            tagline = o.optString("tagline"),
            description = description,
            packageId = o.getString("packageId"),
            repo = o.optString("repo"),
            versionName = o.getString("versionName"),
            versionCode = o.getLong("versionCode"),
            minSdk = o.optInt("minSdk"),
            prerelease = o.optBoolean("prerelease"),
            apkUrl = o.getString("apkUrl"),
            releaseUrl = o.optString("releaseUrl"),
            sha256 = o.getString("sha256"),
            sizeBytes = o.optLong("sizeBytes"),
            updatedAt = o.optString("updatedAt"),
            releaseNotes = o.optString("releaseNotes"),
            iconUrl = if (o.isNull("iconUrl")) null else o.optString("iconUrl").ifEmpty { null },
            screenshots = screenshots,
        )
        require(entry.id.matches(Regex("[a-z0-9][a-z0-9-]*"))) { "Bad app id ${entry.id}" }
        require(entry.versionCode > 0) { "Bad versionCode for ${entry.id}" }
        require(entry.apkUrl.startsWith("https://github.com/")) { "Unexpected APK URL for ${entry.id}" }
        require(entry.sha256.matches(SHA256)) { "Bad sha256 for ${entry.id}" }
        entry
    }
}
