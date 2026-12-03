package com.quillwrite.app.data

enum class RewriteMode(
    val label: String,
    val hint: String,
    val instruction: String
) {
    BALANCED(
        "Balanced",
        "Keep length and meaning",
        "Rewrite with similar length and meaning, using natural wording."
    ),
    SMOOTH(
        "Smooth",
        "Fix awkward phrasing",
        "Rewrite so the text sounds natural. Fix awkward phrasing while keeping the meaning."
    ),
    FORMAL(
        "Formal",
        "Professional tone",
        "Rewrite in a polished, professional, formal tone."
    ),
    PLAIN(
        "Plain",
        "Shorter words",
        "Rewrite with simpler vocabulary and shorter sentences."
    ),
    VIVID(
        "Vivid",
        "More original phrasing",
        "Rewrite with vivid, original phrasing while keeping the core meaning."
    ),
    LONGER(
        "Longer",
        "Add useful detail",
        "Expand the text with more explanation and connective detail. Do not invent facts."
    ),
    SHORTER(
        "Shorter",
        "Cut filler",
        "Rewrite more concisely. Cut filler. Keep the meaning."
    ),
    ACADEMIC(
        "Academic",
        "Essay and paper tone",
        "Rewrite in a clear academic style suitable for essays and papers."
    )
}

enum class SummaryMode(val label: String, val instruction: String) {
    SHORT("Short", "Summarize in 2-4 sentences."),
    MEDIUM("Medium", "Summarize in one concise paragraph."),
    DETAILED("Detailed", "Write a thorough summary that keeps important nuance."),
    BULLETS("Key points", "Summarize as a short bullet list. Each bullet is one idea.")
}

data class TranslateLanguage(val label: String, val name: String)

object WritingLanguages {
    val all = listOf(
        TranslateLanguage("English", "English"),
        TranslateLanguage("Hindi", "Hindi"),
        TranslateLanguage("Spanish", "Spanish"),
        TranslateLanguage("French", "French"),
        TranslateLanguage("German", "German"),
        TranslateLanguage("Portuguese", "Portuguese"),
        TranslateLanguage("Italian", "Italian"),
        TranslateLanguage("Chinese", "Simplified Chinese"),
        TranslateLanguage("Japanese", "Japanese"),
        TranslateLanguage("Korean", "Korean"),
        TranslateLanguage("Arabic", "Arabic"),
        TranslateLanguage("Filipino", "Filipino")
    )
}

object WritingPrompts {
    const val SYSTEM_REWRITE =
        "You are Redraft, a careful writing assistant. Return only the rewritten text. " +
            "No quotes, titles, preamble, or explanation."

    const val SYSTEM_SUMMARY =
        "You are Redraft, a careful writing assistant. Return only the summary. " +
            "No preamble or commentary."

    const val SYSTEM_TRANSLATE =
        "You are Redraft, a careful translator. Return only the translated text. " +
            "Preserve meaning, tone, and paragraph breaks. No preamble."

    const val SYSTEM_GRAMMAR =
        "You are Redraft, a careful grammar editor. Return valid JSON only, with this shape: " +
            """{"corrected":"...","issues":[{"original":"...","suggestion":"...","reason":"..."}]}""" +
            " If the text is already correct, return the original in corrected and an empty issues array. " +
            "Do not wrap the JSON in markdown."

    fun rewriteUser(
        text: String,
        mode: RewriteMode,
        synonymLevel: Float,
        previous: List<String> = emptyList()
    ): String {
        val variation = when {
            synonymLevel < 0.34f ->
                "Keep wording close to the original. Change only what improves the text."
            synonymLevel < 0.67f ->
                "Use a moderate amount of synonym variation and light restructuring."
            else ->
                "Use substantial synonym variation and freely restructure sentences."
        }
        return buildString {
            appendLine(mode.instruction)
            appendLine(variation)
            appendLine("Preserve the original language unless a rewrite requires a tiny clarification.")
            if (previous.isNotEmpty()) {
                appendLine("Write a clearly different version from these earlier drafts. Do not copy them.")
                previous.takeLast(3).forEachIndexed { index, draft ->
                    appendLine("Earlier ${index + 1}: $draft")
                }
            }
            appendLine()
            appendLine("Text:")
            append(text)
        }
    }

    fun summarizeUser(text: String, mode: SummaryMode): String {
        return "${mode.instruction}\n\nText:\n$text"
    }

    fun translateUser(text: String, language: String): String {
        return "Translate the following text into $language.\n\nText:\n$text"
    }

    fun grammarUser(text: String): String {
        return "Proofread this text and return JSON only.\n\nText:\n$text"
    }

    fun offlineGrammarUser(text: String): String {
        return "Fix grammar and spelling. Return only the corrected text.\n\nText:\n$text"
    }
}
