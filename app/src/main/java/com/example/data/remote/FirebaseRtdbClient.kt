package com.example.data.remote

import com.example.AppConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

/**
 * Lightweight Firebase Realtime Database REST API client using HttpURLConnection.
 * No Firebase SDK login required — talks directly to *.json endpoints on Dispatchers.IO.
 */
class FirebaseRtdbClient(
    private val baseUrl: String = AppConfig.FIREBASE_RTDB_URL.trimEnd('/')
) {
    private fun endpoint(path: String, query: String? = null): String {
        val cleanPath = path.trim('/')
        val suffix = if (cleanPath.isEmpty()) ".json" else "$cleanPath.json"
        return if (query.isNullOrBlank()) "$baseUrl/$suffix" else "$baseUrl/$suffix?$query"
    }

    suspend fun getJsonObject(path: String, query: String? = null): Result<JSONObject?> =
        request("GET", endpoint(path, query), null).mapCatching { body ->
            val trimmed = body.trim()
            if (trimmed.isEmpty() || trimmed == "null") null else JSONObject(trimmed)
        }

    suspend fun getBoolean(path: String): Result<Boolean?> =
        request("GET", endpoint(path), null).mapCatching { body ->
            val trimmed = body.trim()
            when (trimmed) {
                "true" -> true
                "false" -> false
                else -> null
            }
        }

    suspend fun getString(path: String): Result<String?> =
        request("GET", endpoint(path), null).mapCatching { body ->
            val trimmed = body.trim()
            if (trimmed.isEmpty() || trimmed == "null") {
                null
            } else if (trimmed.startsWith("\"") && trimmed.endsWith("\"") && trimmed.length >= 2) {
                JSONObject("{\"v\":$trimmed}").optString("v", null)
            } else {
                trimmed
            }
        }

    /**
     * POST creates a new child with a Firebase-generated unique push key.
     * Returns the generated key name.
     */
    suspend fun push(path: String, payload: JSONObject): Result<String> =
        request("POST", endpoint(path), payload.toString()).mapCatching { body ->
            JSONObject(body).getString("name")
        }

    suspend fun put(path: String, payload: String): Result<Unit> =
        request("PUT", endpoint(path), payload).map { }

    suspend fun putJson(path: String, payload: JSONObject): Result<Unit> =
        put(path, payload.toString())

    suspend fun patch(path: String, payload: JSONObject): Result<Unit> =
        request("PATCH", endpoint(path), payload.toString()).map { }

    suspend fun delete(path: String): Result<Unit> =
        request("DELETE", endpoint(path), null).map { }

    private suspend fun request(
        method: String,
        urlString: String,
        jsonBody: String?
    ): Result<String> = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            val url = URL(urlString)
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/json")
                if (jsonBody != null) {
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                }
            }

            if (jsonBody != null) {
                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                    writer.write(jsonBody)
                    writer.flush()
                }
            }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val responseText = if (stream != null) {
                BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
            } else {
                ""
            }

            if (code in 200..299) {
                Result.success(responseText)
            } else {
                Result.failure(
                    IllegalStateException("Firebase RTDB HTTP $code: ${responseText.take(180)}")
                )
            }
        } catch (t: Throwable) {
            Result.failure(t)
        } finally {
            conn?.disconnect()
        }
    }
}
