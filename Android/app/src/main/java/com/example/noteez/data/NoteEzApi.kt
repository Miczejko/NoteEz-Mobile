package com.example.noteez.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class ApiException(val status: Int, message: String) : Exception(message)

class NoteEzApi(private val baseUrl: String = "https://noteez.online") {

    /** Wymienia jednorazowy kod parowania na klucz API. */
    suspend fun claim(code: String, deviceName: String): String {
        val body = JSONObject()
            .put("code", code)
            .put("deviceName", deviceName)
        val response = request("POST", "/api/devices/claim", body = body.toString())
        return JSONObject(response).getString("apiKey")
    }

    /** Na razie tylko test klucza. Lista notatek będzie w następnym feature. */
    suspend fun noteCount(apiKey: String): Int {
        val response = request("GET", "/api/device-notes/lite", apiKey = apiKey)
        return JSONArray(response).length()
    }

    private suspend fun request(
        method: String,
        path: String,
        apiKey: String? = null,
        body: String? = null
    ): String = withContext(Dispatchers.IO) {
        val connection = URL(baseUrl + path).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = method
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000
            apiKey?.let { connection.setRequestProperty("X-Api-Key", it) }
            if (body != null) {
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json")
                connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            }

            val status = connection.responseCode
            if (status in 200..299) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                val errorBody = connection.errorStream?.bufferedReader()?.use { it.readText() }
                throw ApiException(status, errorMessage(status, errorBody))
            }
        } finally {
            connection.disconnect()
        }
    }

    /** Backend zwraca {"error": "..."} albo ProblemDetails z polem "errors". */
    private fun errorMessage(status: Int, body: String?): String {
        if (status == 429) return "Za dużo żądań, spróbuj za minutę."
        val json = try {
            JSONObject(body.orEmpty())
        } catch (e: org.json.JSONException) {
            null
        }
        return when {
            json?.has("error") == true -> json.getString("error")
            json?.has("errors") == true -> "Nieprawidłowe dane."
            else -> "Błąd serwera ($status)."
        }
    }
}