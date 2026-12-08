package com.redspace.gamespace

import android.graphics.Bitmap
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL

object GeminiClient {
    fun analyze(apiKey: String, model: String, prompt: String, screenshot: Bitmap?): String {
        if (apiKey.isBlank()) return "Falta tu Gemini API Key. Configúrala en el menú principal."
        return try {
            val parts = JSONArray()
            parts.put(JSONObject().put("text", prompt))

            if (screenshot != null) {
                val stream = ByteArrayOutputStream()
                screenshot.compress(Bitmap.CompressFormat.JPEG, 75, stream)
                val b64 = Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)
                val inlineData = JSONObject()
                    .put("mime_type", "image/jpeg")
                    .put("data", b64)
                parts.put(JSONObject().put("inline_data", inlineData))
            }

            val body = JSONObject().put(
                "contents",
                JSONArray().put(JSONObject().put("parts", parts))
            )

            val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey"
            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json")
                doOutput = true
                connectTimeout = 15000
                readTimeout = 20000
            }

            conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }

            val code = conn.responseCode
            val raw = (if (code in 200..299) conn.inputStream else conn.errorStream)
                .bufferedReader().use { it.readText() }

            val json = JSONObject(raw)
            if (code !in 200..299) {
                val err = json.optJSONObject("error")?.optString("message") ?: "HTTP $code"
                "Error Gemini: $err"
            } else {
                json.optJSONArray("candidates")
                    ?.optJSONObject(0)
                    ?.optJSONObject("content")
                    ?.optJSONArray("parts")
                    ?.optJSONObject(0)
                    ?.optString("text") ?: "Sin respuesta del modelo."
            }
        } catch (e: Exception) {
            "Error de conexión: ${e.message}"
        }
    }
}
