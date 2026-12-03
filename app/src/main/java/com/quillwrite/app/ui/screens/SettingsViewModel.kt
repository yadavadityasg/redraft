package com.quillwrite.app.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.quillwrite.app.BuildConfig
import com.quillwrite.app.RedraftApp
import com.quillwrite.app.data.FontSizeOption
import com.quillwrite.app.data.RewriteMode
import com.quillwrite.app.data.ThemeMode
import com.quillwrite.app.data.UserSettings
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val settings = (application as RedraftApp).settings

    val ui: StateFlow<UserSettings> = settings.settings.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        UserSettings()
    )

    val versionName: String = BuildConfig.VERSION_NAME

    fun setTheme(value: ThemeMode) {
        viewModelScope.launch { settings.setTheme(value) }
    }

    fun setFontSize(value: FontSizeOption) {
        viewModelScope.launch { settings.setFontSize(value) }
    }

    fun setDefaultRewriteMode(value: RewriteMode) {
        viewModelScope.launch { settings.setDefaultRewriteMode(value) }
    }
}
