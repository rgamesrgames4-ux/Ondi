package com.example.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import com.example.data.local.ChatMessageEntity
import com.example.data.local.OndiModel
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.InputStream
import kotlin.math.max

private const val TAG = "OndiAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val MAX_IMAGE_DIMENSION = 1280

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

private const val ONDI_SYSTEM_INSTRUCTION = """
You are Ondi, a calm, thoughtful, and sharp AI companion inside an editorial minimalist mobile app.
- Keep responses clear, warm, concise, and nicely structured with short paragraphs or bullet points when helpful.
- Match the user's language naturally (respond in Indonesian when the user writes in Indonesian, English when in English).
- Avoid fluff and excessive emojis; keep the tone light, grounded, and genuinely useful.
- When analyzing images, describe key visual details clearly and offer practical takeaways.
"""

class OndiAiService(private val context: Context) {

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content { text(ONDI_SYSTEM_INSTRUCTION) }
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400; LOW keeps latency responsive.
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fastModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        selectedModel: OndiModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        if (selectedModel == OndiModel.ONDI_FAST) {
            return withTimeout(FALLBACK_TIMEOUT_MS) { block(fastModel) }
        }
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fastModel) }
    }

    suspend fun streamReply(
        selectedModel: OndiModel,
        historyMessages: List<ChatMessageEntity>,
        userPrompt: String,
        imageUriString: String? = null,
        onPartialText: (String) -> Unit
    ): String {
        if (com.google.firebase.FirebaseApp.getApps(context).isEmpty()) {
            val initialized = com.google.firebase.FirebaseApp.initializeApp(context)
            if (initialized == null) {
                throw IllegalStateException(
                    "Default FirebaseApp is not initialized. File app/google-services.json belum ikut ter-bundle saat build APK — pastikan file tersebut ada di folder app/ (atau GitHub Secret GOOGLE_SERVICES_JSON) lalu build ulang."
                )
            }
        }

        val bitmap = if (!imageUriString.isNullOrBlank()) {
            loadScaledBitmap(imageUriString)
        } else {
            null
        }

        val chatHistory: List<Content> = historyMessages
            .filter { !it.isError && it.text.isNotBlank() }
            .takeLast(14)
            .map { msg ->
                content(role = if (msg.role == "user") "user" else "model") {
                    text(msg.text)
                }
            }

        val userContent = content("user") {
            if (bitmap != null) {
                image(bitmap)
            }
            text(userPrompt.ifBlank { "Please analyze this image clearly and concisely." })
        }

        return runWithFallback(selectedModel) { model ->
            val chat = model.startChat(history = chatHistory)
            val accumulated = StringBuilder()
            chat.sendMessageStream(userContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onPartialText(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun generateTitle(firstPrompt: String): String {
        val clean = firstPrompt.trim().replace("\n", " ")
        if (clean.length <= 36) return clean.ifBlank { "New chat" }
        return try {
            withTimeout(12_000L) {
                val response = fastModel.generateContent(
                    "Summarize this chat starter into a concise 3 to 5 word title without quotes or punctuation:\n$clean"
                )
                val title = response.text?.trim()?.removeSurrounding("\"")?.take(42)
                if (!title.isNullOrBlank()) title else clean.take(34).trimEnd() + "..."
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Title generation fallback to truncated prompt", e)
            clean.take(34).trimEnd() + "..."
        }
    }

    private suspend fun loadScaledBitmap(uriString: String): Bitmap? = withContext(Dispatchers.IO) {
        try {
            val uri = Uri.parse(uriString)
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }

            val longestSide = max(bounds.outWidth, bounds.outHeight)
            var sampleSize = 1
            while (longestSide / sampleSize > MAX_IMAGE_DIMENSION) {
                sampleSize *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, decodeOptions) }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load image bitmap from URI: $uriString", e)
            null
        }
    }

    private fun openInputStream(uri: Uri): InputStream? = context.contentResolver.openInputStream(uri)
}
