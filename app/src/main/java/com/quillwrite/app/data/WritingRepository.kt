package com.quillwrite.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.CertificatePinner
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

class WritingRepository(private val secrets: SecretStore) {
    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    private val api: DeepSeekApi = Retrofit.Builder()
        .baseUrl("https://api.deepseek.com/")
        .client(
            OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(120, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .certificatePinner(
                    CertificatePinner.Builder()
                        .add(
                            "api.deepseek.com",
                            "sha256/oZ5/lkiQN2drjggEEnNXCIk0xiU/nJEx/+WKUJsllwI=",
                            "sha256/v9ynqV4bb3tgtzvRDPip5WM67mIqDACOWO+xCSIrJL4="
                        )
                        .build()
                )
                .addInterceptor(AuthInterceptor(secrets))
                .build()
        )
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(DeepSeekApi::class.java)

    suspend fun rewrite(
        text: String,
        mode: RewriteMode,
        synonymLevel: Float,
        previous: List<String> = emptyList()
    ): Result<String> {
        val extra = (previous.size * 0.08).coerceAtMost(0.35)
        val temperature = (0.25 + (synonymLevel.coerceIn(0f, 1f) * 0.85) + extra).coerceAtMost(1.15)
        return complete(
            system = WritingPrompts.SYSTEM_REWRITE,
            user = WritingPrompts.rewriteUser(text, mode, synonymLevel, previous),
            temperature = temperature,
            maxTokens = 4096
        )
    }

    suspend fun summarize(text: String, mode: SummaryMode): Result<String> {
        return complete(
            system = WritingPrompts.SYSTEM_SUMMARY,
            user = WritingPrompts.summarizeUser(text, mode),
            temperature = 0.3,
            maxTokens = 2048
        )
    }

    suspend fun translate(text: String, language: String): Result<String> {
        return complete(
            system = WritingPrompts.SYSTEM_TRANSLATE,
            user = WritingPrompts.translateUser(text, language),
            temperature = 0.2,
            maxTokens = 4096
        )
    }

    suspend fun checkGrammar(text: String): Result<GrammarResult> {
        val raw = complete(
            system = WritingPrompts.SYSTEM_GRAMMAR,
            user = WritingPrompts.grammarUser(text),
            temperature = 0.1,
            maxTokens = 4096
        )
        return raw.map { payload ->
            runCatching {
                json.decodeFromString<GrammarResult>(extractJson(payload))
            }.getOrElse {
                GrammarResult(corrected = payload, issues = emptyList())
            }
        }
    }

    private suspend fun complete(
        system: String,
        user: String,
        temperature: Double,
        maxTokens: Int
    ): Result<String> {
        if (!secrets.hasKey()) {
            return Result.failure(IllegalStateException(NO_KEY_MESSAGE))
        }
        return try {
            withContext(Dispatchers.IO) {
                val response = api.chat(
                    ChatRequest(
                        model = secrets.modelId,
                        messages = listOf(
                            ChatMessage(role = "system", content = system),
                            ChatMessage(role = "user", content = user)
                        ),
                        temperature = temperature,
                        maxTokens = maxTokens
                    )
                )
                if (!response.isSuccessful) {
                    val body = response.errorBody()?.string().orEmpty()
                    val parsed = runCatching { json.decodeFromString<ApiErrorBody>(body) }.getOrNull()
                    val message = parsed?.error?.message?.let { publicError(it) }
                        ?: fallbackHttpMessage(response.code())
                    Result.failure(IOException(message))
                } else {
                    val content = response.body()?.choices?.firstOrNull()?.message?.content?.trim().orEmpty()
                    if (content.isBlank()) {
                        Result.failure(IOException("No text came back. Try a shorter draft."))
                    } else {
                        Result.success(stripWrapping(content))
                    }
                }
            }
        } catch (error: Exception) {
            Result.failure(
                IOException(
                    "Could not reach the writing service. Check your connection.",
                    error
                )
            )
        }
    }

    private fun publicError(message: String): String {
        val lower = message.lowercase()
        return when {
            "key" in lower || "auth" in lower || "token" in lower ->
                "Writing is temporarily unavailable. Try again later."
            else -> message
        }
    }

    private fun fallbackHttpMessage(code: Int): String = when (code) {
        401, 403 -> "Writing is temporarily unavailable. Try again later."
        402 -> "The writing service is out of credit right now."
        429 -> "Too many requests. Wait a moment and try again."
        else -> "Request failed. Try again."
    }

    private fun stripWrapping(text: String): String {
        var trimmed = text.trim()
        if (trimmed.startsWith("```")) {
            trimmed = trimmed.removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
        }
        return if (
            (trimmed.startsWith('"') && trimmed.endsWith('"') && trimmed.length > 1) ||
            (trimmed.startsWith('“') && trimmed.endsWith('”') && trimmed.length > 1)
        ) {
            trimmed.substring(1, trimmed.lastIndex).trim()
        } else {
            trimmed
        }
    }

    private fun extractJson(text: String): String {
        val start = text.indexOf('{')
        val end = text.lastIndexOf('}')
        return if (start >= 0 && end > start) text.substring(start, end + 1) else text
    }

    private class AuthInterceptor(private val secrets: SecretStore) : Interceptor {
        override fun intercept(chain: Interceptor.Chain): okhttp3.Response {
            val token = secrets.deepSeekKey()
            val request = if (token.isBlank()) {
                chain.request()
            } else {
                chain.request().newBuilder()
                    .header("Authorization", "Bearer $token")
                    .build()
            }
            return chain.proceed(request)
        }
    }

    companion object {
        const val NO_KEY_MESSAGE = "Writing is not available on this build."
    }
}
