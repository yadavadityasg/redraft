package com.quillwrite.app.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChatRequest(
    val model: String,
    val messages: List<ChatMessage>,
    val temperature: Double = 0.7,
    @SerialName("max_tokens") val maxTokens: Int = 4096,
    val thinking: ThinkingConfig = ThinkingConfig(type = "disabled"),
    val stream: Boolean = false
)

@Serializable
data class ThinkingConfig(val type: String)

@Serializable
data class ChatMessage(
    val role: String,
    val content: String
)

@Serializable
data class ChatResponse(
    val choices: List<ChatChoice> = emptyList()
)

@Serializable
data class ChatChoice(
    val message: ChatMessage? = null,
    @SerialName("finish_reason") val finishReason: String? = null
)

@Serializable
data class ApiErrorBody(
    val error: ApiError? = null
)

@Serializable
data class ApiError(
    val message: String? = null,
    val type: String? = null,
    val code: String? = null
)

@Serializable
data class GrammarResult(
    val corrected: String = "",
    val issues: List<GrammarIssue> = emptyList()
)

@Serializable
data class GrammarIssue(
    val original: String = "",
    val suggestion: String = "",
    val reason: String = ""
)

enum class ThemeMode(val id: String, val label: String) {
    SYSTEM("system", "System"),
    LIGHT("light", "Light"),
    DARK("dark", "Dark")
}

enum class FontSizeOption(val id: String, val label: String, val scale: Float) {
    SMALL("small", "Small", 0.88f),
    MEDIUM("medium", "Default", 1.0f),
    LARGE("large", "Large", 1.18f)
}

enum class HistoryType(val id: String, val label: String) {
    REWRITE("rewrite", "Rewrite"),
    PROOFREAD("proofread", "Proofread"),
    CONDENSE("condense", "Condense"),
    TRANSLATE("translate", "Translate")
}

enum class HistoryPeriod(val label: String) {
    YESTERDAY("Yesterday"),
    LAST_7_DAYS("Last 7 days"),
    LAST_MONTH("Last month"),
    ALL("All")
}
