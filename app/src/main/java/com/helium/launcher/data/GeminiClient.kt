package com.helium.launcher.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Minimal Gemini REST client. The key is sent as a header, never in the URL,
 * so it stays out of logs and crash reports.
 */
class GeminiClient {

    suspend fun generate(
        apiKey: String,
        model: String,
        system: String,
        history: List<ChatTurn>,
        prompt: String,
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            require(apiKey.isNotBlank()) { "No Gemini API key configured yet." }

            val contents = JSONArray()
            history.takeLast(12).forEach { turn ->
                contents.put(
                    JSONObject()
                        .put("role", turn.role)
                        .put("parts", JSONArray().put(JSONObject().put("text", turn.text)))
                )
            }
            contents.put(
                JSONObject()
                    .put("role", "user")
                    .put("parts", JSONArray().put(JSONObject().put("text", prompt)))
            )

            val body = JSONObject()
                .put("contents", contents)
                .put(
                    "systemInstruction",
                    JSONObject().put("parts", JSONArray().put(JSONObject().put("text", system)))
                )
                .put(
                    "generationConfig",
                    JSONObject()
                        .put("temperature", 0.75)
                        .put("topP", 0.9)
                        .put("maxOutputTokens", 768)
                )

            val safeModel = model.trim().ifBlank { Prefs.DEFAULT_MODEL }
            val endpoint =
                "https://generativelanguage.googleapis.com/v1beta/models/$safeModel:generateContent"

            val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 30_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("x-goog-api-key", apiKey)
            }

            try {
                connection.outputStream.use { out ->
                    out.write(body.toString().toByteArray(Charsets.UTF_8))
                }

                val code = connection.responseCode
                val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                val raw = stream?.bufferedReader()?.use { it.readText() }.orEmpty()

                if (code !in 200..299) {
                    val apiMessage = runCatching {
                        JSONObject(raw).getJSONObject("error").optString("message")
                    }.getOrNull().orEmpty()
                    throw IllegalStateException(
                        when {
                            code == 429 ->
                                "Helium AI is rate limited right now. Give it a moment, then try again."
                            code == 401 || code == 403 ->
                                "That Gemini key was rejected. Check the key in Settings → Helium AI."
                            apiMessage.isNotBlank() -> apiMessage
                            else -> "Gemini returned HTTP $code."
                        }
                    )
                }

                val parts = JSONObject(raw)
                    .optJSONArray("candidates")
                    ?.optJSONObject(0)
                    ?.optJSONObject("content")
                    ?.optJSONArray("parts")

                val answer = buildString {
                    if (parts != null) {
                        for (index in 0 until parts.length()) {
                            append(parts.optJSONObject(index)?.optString("text").orEmpty())
                        }
                    }
                }.trim()

                if (answer.isBlank()) {
                    throw IllegalStateException("Helium AI came back empty. Try rephrasing that.")
                }
                answer
            } finally {
                connection.disconnect()
            }
        }
    }
}
