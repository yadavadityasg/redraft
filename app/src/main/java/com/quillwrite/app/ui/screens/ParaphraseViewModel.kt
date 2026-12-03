package com.quillwrite.app.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.quillwrite.app.RedraftApp
import com.quillwrite.app.data.HistoryType
import com.quillwrite.app.data.RewriteMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ParaphraseUi(
    val input: String = "",
    val versions: List<String> = emptyList(),
    val selectedVersion: Int = 0,
    val mode: RewriteMode = RewriteMode.BALANCED,
    val synonyms: Float = 0.45f,
    val loading: Boolean = false,
    val error: String? = null
) {
    val output: String
        get() = versions.getOrNull(selectedVersion).orEmpty()
}

class ParaphraseViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as RedraftApp
    private val writing = app.writing
    private val history = app.history
    private val _ui = MutableStateFlow(ParaphraseUi())
    val ui: StateFlow<ParaphraseUi> = _ui
    private var lastSource: String = ""

    init {
        viewModelScope.launch {
            app.settings.settings.collect { settings ->
                _ui.update { current ->
                    if (current.input.isBlank() && current.versions.isEmpty()) {
                        current.copy(mode = settings.defaultRewriteMode)
                    } else {
                        current
                    }
                }
            }
        }
        viewModelScope.launch {
            app.restore.draft.collect { draft ->
                val restore = app.restore.consume(HistoryType.REWRITE) ?: return@collect
                val mode = RewriteMode.entries.firstOrNull { it.label == restore.detail }
                    ?: RewriteMode.BALANCED
                lastSource = restore.input.trim()
                _ui.update {
                    it.copy(
                        input = restore.input,
                        versions = listOf(restore.output).filter { draft -> draft.isNotBlank() },
                        selectedVersion = 0,
                        mode = mode,
                        error = null
                    )
                }
            }
        }
    }

    fun setInput(value: String) = _ui.update { it.copy(input = value, error = null) }
    fun setMode(mode: RewriteMode) = _ui.update { it.copy(mode = mode) }
    fun setSynonyms(value: Float) = _ui.update { it.copy(synonyms = value) }
    fun selectVersion(index: Int) = _ui.update { it.copy(selectedVersion = index) }

    fun useOutputAsInput() {
        val current = _ui.value.output
        lastSource = ""
        _ui.update {
            it.copy(input = current, versions = emptyList(), selectedVersion = 0, error = null)
        }
    }

    fun run() {
        val snapshot = _ui.value
        if (snapshot.input.isBlank() || snapshot.loading) return
        viewModelScope.launch {
            _ui.update { it.copy(loading = true, error = null) }
            val source = snapshot.input.trim()
            val startNew = source != lastSource
            val previous = if (startNew) emptyList() else snapshot.versions
            writing.rewrite(snapshot.input, snapshot.mode, snapshot.synonyms, previous)
                .onSuccess { text ->
                    lastSource = source
                    val versions = if (startNew) {
                        listOf(text)
                    } else {
                        (snapshot.versions + text)
                            .map { it.trim() }
                            .filter { it.isNotBlank() }
                            .distinct()
                            .take(6)
                    }
                    history.add(HistoryType.REWRITE, snapshot.input, text, snapshot.mode.label)
                    _ui.update {
                        it.copy(
                            versions = versions,
                            selectedVersion = versions.lastIndex.coerceAtLeast(0),
                            loading = false
                        )
                    }
                }
                .onFailure { error ->
                    _ui.update { it.copy(loading = false, error = error.message) }
                }
        }
    }
}
