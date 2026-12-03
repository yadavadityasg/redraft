package com.quillwrite.app.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class RestoreBus {
    private val _draft = MutableStateFlow<RestoreDraft?>(null)
    val draft: StateFlow<RestoreDraft?> = _draft

    fun offer(value: RestoreDraft) {
        _draft.value = value
    }

    fun consume(type: HistoryType): RestoreDraft? {
        val current = _draft.value
        if (current == null || current.type != type) return null
        _draft.update { if (it?.type == type) null else it }
        return current
    }
}
