package com.civicwatch.app.data.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

/**
 * Real Google Gemini 1.5 Flash client for on-demand multimodal civic analysis.
 * Operates gracefully with null return if API key is not configured or network is unreachable.
 */
object GeminiAiClient {
    @Volatile
    var customApiKey: String? = null

    suspend fun analyzeMultimodal(
        context: Context,
        imageUriString: String?,
        prompt: String
    ): String? = withContext(Dispatchers.IO) {
        val apiKey = customApiKey?.trim()?.ifBlank { null } ?: return@withContext null
        try {
            val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=$apiKey"
            val url = URL(endpoint)
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                doOutput = true
                connectTimeout = 15000
                readTimeout = 20000
            }

            val partsArray = JSONArray()
            partsArray.put(JSONObject().put("text", prompt))

            // Convert image to base64 if present
            if (!imageUriString.isNullOrBlank()) {
                val base64Data = encodeUriToBase64(context, imageUriString)
                if (base64Data != null) {
                    val inlineData = JSONObject().apply {
                        put("mime_type", "image/jpeg")
                        put("data", base64Data)
                    }
                    partsArray.put(JSONObject().put("inline_data", inlineData))
                }
            }

            val contents = JSONArray().put(
                JSONObject().put("parts", partsArray)
            )
            val requestBody = JSONObject().put("contents", contents)

            connection.outputStream.use { os ->
                os.write(requestBody.toString().toByteArray(Charsets.UTF_8))
                os.flush()
            }

            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val responseStream: InputStream = connection.inputStream
                val responseText = responseStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                extractTextFromGeminiResponse(responseText)
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun extractTextFromGeminiResponse(jsonText: String): String? {
        return try {
            val root = JSONObject(jsonText)
            val candidates = root.optJSONArray("candidates") ?: return null
            val firstCandidate = candidates.optJSONObject(0) ?: return null
            val content = firstCandidate.optJSONObject("content") ?: return null
            val parts = content.optJSONArray("parts") ?: return null
            val firstPart = parts.optJSONObject(0) ?: return null
            firstPart.optString("text").ifBlank { null }
        } catch (_: Exception) {
            null
        }
    }

    private fun encodeUriToBase64(context: Context, uriString: String): String? {
        return try {
            val uri = Uri.parse(uriString)
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream.close()
            if (bitmap == null) return null

            // Scale down to max 800px dimension for fast transmission
            val maxDim = 800
            val scale = (maxDim.toFloat() / maxOf(bitmap.width, bitmap.height)).coerceAtMost(1f)
            val scaledBitmap = if (scale < 1f) {
                Bitmap.createScaledBitmap(bitmap, (bitmap.width * scale).toInt(), (bitmap.height * scale).toInt(), true)
            } else {
                bitmap
            }

            val outputStream = ByteArrayOutputStream()
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
            val bytes = outputStream.toByteArray()
            Base64.encodeToString(bytes, Base64.NO_WRAP)
        } catch (_: Exception) {
            null
        }
    }
}
