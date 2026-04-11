package com.staninna.flowerfriends.core

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class AppUpdateInfo(
    val version: String,
    val versionCode: Int,
    val tag: String,
    val releaseUrl: String,
    val apkUrl: String,
)

class AppUpdateChecker(
    private val latestJsonUrl: String,
) {
    suspend fun fetchLatest(): AppUpdateInfo = withContext(Dispatchers.IO) {
        val urlWithCacheBuster = if (latestJsonUrl.contains("?")) {
            "$latestJsonUrl&t=${System.currentTimeMillis()}"
        } else {
            "$latestJsonUrl?t=${System.currentTimeMillis()}"
        }
        val connection = URL(urlWithCacheBuster).openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.connectTimeout = 10_000
        connection.readTimeout = 10_000
        connection.instanceFollowRedirects = true
        connection.useCaches = false
        connection.setRequestProperty("Accept", "application/json")
        connection.setRequestProperty("Cache-Control", "no-cache, no-store, must-revalidate")
        connection.setRequestProperty("Pragma", "no-cache")
        connection.setRequestProperty("Expires", "0")

        try {
            val code = connection.responseCode
            if (code !in 200..299) {
                error("Update check failed with HTTP $code")
            }

            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            AppUpdateInfo(
                version = json.getString("version"),
                versionCode = json.getInt("versionCode"),
                tag = json.getString("tag"),
                releaseUrl = json.getString("releaseUrl"),
                apkUrl = json.getString("apkUrl"),
            )
        } finally {
            connection.disconnect()
        }
    }

    companion object {
        const val LatestJsonUrl = "https://github.com/Staninna/FlowerFriends/releases/latest/download/latest.json"
        const val ReleasesUrl = "https://github.com/Staninna/FlowerFriends/releases"
    }
}
