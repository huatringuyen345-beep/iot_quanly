package com.example.myapplication.data.repository

import com.example.myapplication.data.model.Esp32Data
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class Esp32Repository {

    private fun formatUrl(ipOrUrl: String, path: String): String {
        val trimmed = ipOrUrl.trim()
        val base = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed.removeSuffix("/")
        } else {
            "http://$trimmed".removeSuffix("/")
        }
        val cleanPath = if (path.startsWith("/")) path else "/$path"
        return "$base$cleanPath"
    }

    private fun httpGet(urlString: String, timeoutMs: Int = 3000): Result<String> {
        return try {
            val url = URL(urlString)
            val conn = url.openConnection() as HttpURLConnection
            conn.connectTimeout = timeoutMs
            conn.readTimeout = timeoutMs
            conn.requestMethod = "GET"
            conn.doInput = true

            val code = conn.responseCode
            if (code in 200..299) {
                val text = conn.inputStream.bufferedReader().use { it.readText() }
                conn.disconnect()
                Result.success(text)
            } else {
                conn.disconnect()
                Result.failure(Exception("HTTP $code"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchData(ipOrUrl: String): Result<Esp32Data> = withContext(Dispatchers.IO) {
        val fullUrl = formatUrl(ipOrUrl, "/data")
        httpGet(fullUrl).mapCatching { jsonStr ->
            val json = JSONObject(jsonStr)
            Esp32Data.fromJson(json)
        }
    }

    suspend fun sendControl(ipOrUrl: String, dev: String, state: Int): Result<String> = withContext(Dispatchers.IO) {
        val fullUrl = formatUrl(ipOrUrl, "/control?dev=$dev&state=$state")
        httpGet(fullUrl)
    }

    suspend fun toggleMode(ipOrUrl: String): Result<String> = withContext(Dispatchers.IO) {
        val fullUrl = formatUrl(ipOrUrl, "/mode")
        httpGet(fullUrl)
    }

    suspend fun saveSettings(
        ipOrUrl: String,
        soilLow: Int,
        soilHigh: Int,
        tempHigh: Double,
        tempLow: Double
    ): Result<String> = withContext(Dispatchers.IO) {
        val query = "soilLow=$soilLow&soilHigh=$soilHigh&tempHigh=$tempHigh&tempLow=$tempLow"
        val fullUrl = formatUrl(ipOrUrl, "/settings?$query")
        httpGet(fullUrl)
    }

    suspend fun calibrate(ipOrUrl: String, type: String): Result<String> = withContext(Dispatchers.IO) {
        val fullUrl = formatUrl(ipOrUrl, "/calib?type=$type")
        httpGet(fullUrl)
    }
}
