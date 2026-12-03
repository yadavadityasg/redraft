package com.quillwrite.app.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.quillwrite.app.RedraftApp
import com.quillwrite.app.data.GrammarIssue
import com.quillwrite.app.data.HistoryType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GrammarUi(
    val input: String = "",
    val output: String = "",
    val issues: List<GrammarIssue> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null
)

class GrammarViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as RedraftApp
    private val writing = app.writing
    private val history = app.history
    private val _ui = MutableStateFlow(GrammarUi())
    val ui: StateFlow<GrammarUi> = _ui

    init {
        viewModelScope.launch {
            app.restore.draft.collect {
                val restore = app.restore.consume(HistoryType.PROOFREAD) ?: return@collect
                _ui.update {
                    it.copy(
                        input = restore.input,
                        output = restore.output,
                        issues = emptyList(),
                        error = null
                    )
                }
            }
        }
    }

    fun setInput(value: String) = _ui.update { it.copy(input = value, error = null) }

    fun useOutputAsInput() {
        _ui.update { it.copy(input = it.output, output = "", issues = emptyList(), error = null) }
    }

    fun run() {
        val snapshot = _ui.value
        if (snapshot.input.isBlank() || snapshot.loading) return
        viewModelScope.launch {
            _ui.update { it.copy(loading = true, error = null) }
            writing.checkGrammar(snapshot.input)
                .onSuccess { result ->
                    val corrected = result.corrected.ifBlank { snapshot.input }
                    history.add(HistoryType.PROOFREAD, snapshot.input, corrected, "Proofread")
                    _ui.update {
                        it.copy(output = corrected, issues = result.issues, loading = false)
                    }
                }
                .onFailure { error ->
                    _ui.update { it.copy(loading = false, error = error.message) }
                }
        }
    }
}
