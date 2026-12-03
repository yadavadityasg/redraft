package com.quillwrite.app.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.quillwrite.app.RedraftApp
import com.quillwrite.app.data.HistoryEntity
import com.quillwrite.app.data.HistoryPeriod
import com.quillwrite.app.data.HistoryType
import com.quillwrite.app.data.RestoreDraft
import com.quillwrite.app.data.historyType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HistoryUi(
    val period: HistoryPeriod = HistoryPeriod.LAST_7_DAYS,
    val confirmClear: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as RedraftApp
    private val period = MutableStateFlow(HistoryPeriod.LAST_7_DAYS)
    private val confirmClear = MutableStateFlow(false)

    val ui: StateFlow<HistoryUi> = combine(period, confirmClear) { selected, confirm ->
        HistoryUi(period = selected, confirmClear = confirm)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUi())

    val items: StateFlow<List<HistoryEntity>> = period
        .flatMapLatest { app.history.observe(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setPeriod(value: HistoryPeriod) {
        period.value = value
        confirmClear.value = false
    }

    fun askClear() {
        confirmClear.value = true
    }

    fun cancelClear() {
        confirmClear.value = false
    }

    fun delete(id: Long) {
        viewModelScope.launch { app.history.delete(id) }
    }

    fun clearPeriod() {
        viewModelScope.launch {
            app.history.deletePeriod(period.value)
            confirmClear.value = false
        }
    }

    fun reopen(item: HistoryEntity, onOpened: (HistoryType) -> Unit) {
        val type = item.historyType()
        app.restore.offer(
            RestoreDraft(
                type = type,
                input = item.input,
                output = item.output,
                detail = item.detail
            )
        )
        onOpened(type)
    }
}
