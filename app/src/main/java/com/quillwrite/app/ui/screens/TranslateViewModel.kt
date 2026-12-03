package com.quillwrite.app.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.quillwrite.app.RedraftApp
import com.quillwrite.app.data.HistoryType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TranslateUi(
    val input: String = "",
    val output: String = "",
    val language: String = "English",
    val loading: Boolean = false,
    val error: String? = null
)

class TranslateViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as RedraftApp
    private val writing = app.writing
    private val history = app.history
    private val _ui = MutableStateFlow(TranslateUi())
    val ui: StateFlow<TranslateUi> = _ui

    init {
        viewModelScope.launch {
            app.restore.draft.collect {
                val restore = app.restore.consume(HistoryType.TRANSLATE) ?: return@collect
                _ui.update {
                    it.copy(
                        input = restore.input,
                        output = restore.output,
                        language = restore.detail.ifBlank { "English" },
                        error = null
                    )
                }
            }
        }
    }

    fun setInput(value: String) = _ui.update { it.copy(input = value, error = null) }
    fun setLanguage(value: String) = _ui.update { it.copy(language = value) }

    fun useOutputAsInput() {
        _ui.update { it.copy(input = it.output, output = "", error = null) }
    }

    fun run() {
        val snapshot = _ui.value
        if (snapshot.input.isBlank() || snapshot.loading) return
        viewModelScope.launch {
            _ui.update { it.copy(loading = true, error = null) }
            writing.translate(snapshot.input, snapshot.language)
                .onSuccess { text ->
                    history.add(HistoryType.TRANSLATE, snapshot.input, text, snapshot.language)
                    _ui.update { it.copy(output = text, loading = false) }
                }
                .onFailure { error ->
                    _ui.update { it.copy(loading = false, error = error.message) }
                }
        }
    }
}
