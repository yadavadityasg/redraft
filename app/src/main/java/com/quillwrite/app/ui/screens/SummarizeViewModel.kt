package com.quillwrite.app.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.quillwrite.app.RedraftApp
import com.quillwrite.app.data.HistoryType
import com.quillwrite.app.data.SummaryMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SummarizeUi(
    val input: String = "",
    val output: String = "",
    val mode: SummaryMode = SummaryMode.MEDIUM,
    val loading: Boolean = false,
    val error: String? = null
)

class SummarizeViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as RedraftApp
    private val writing = app.writing
    private val history = app.history
    private val _ui = MutableStateFlow(SummarizeUi())
    val ui: StateFlow<SummarizeUi> = _ui

    init {
        viewModelScope.launch {
            app.restore.draft.collect {
                val restore = app.restore.consume(HistoryType.CONDENSE) ?: return@collect
                val mode = SummaryMode.entries.firstOrNull { it.label == restore.detail }
                    ?: SummaryMode.MEDIUM
                _ui.update {
                    it.copy(input = restore.input, output = restore.output, mode = mode, error = null)
                }
            }
        }
    }

    fun setInput(value: String) = _ui.update { it.copy(input = value, error = null) }
    fun setMode(mode: SummaryMode) = _ui.update { it.copy(mode = mode) }

    fun useOutputAsInput() {
        _ui.update { it.copy(input = it.output, output = "", error = null) }
    }

    fun run() {
        val snapshot = _ui.value
        if (snapshot.input.isBlank() || snapshot.loading) return
        viewModelScope.launch {
            _ui.update { it.copy(loading = true, error = null) }
            writing.summarize(snapshot.input, snapshot.mode)
                .onSuccess { text ->
                    history.add(HistoryType.CONDENSE, snapshot.input, text, snapshot.mode.label)
                    _ui.update { it.copy(output = text, loading = false) }
                }
                .onFailure { error ->
                    _ui.update { it.copy(loading = false, error = error.message) }
                }
        }
    }
}
