package com.quillwrite.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsStore by preferencesDataStore(name = "redraft_settings")

data class UserSettings(
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val fontSize: FontSizeOption = FontSizeOption.MEDIUM,
    val defaultRewriteMode: RewriteMode = RewriteMode.BALANCED
)

class SettingsRepository(private val context: Context) {
    private val themeKey = stringPreferencesKey("theme")
    private val fontKey = stringPreferencesKey("font_size")
    private val rewriteModeKey = stringPreferencesKey("rewrite_mode")

    val settings: Flow<UserSettings> = context.settingsStore.data.map { prefs ->
        UserSettings(
            theme = ThemeMode.entries.firstOrNull { it.id == prefs[themeKey] } ?: ThemeMode.SYSTEM,
            fontSize = FontSizeOption.entries.firstOrNull { it.id == prefs[fontKey] }
                ?: FontSizeOption.MEDIUM,
            defaultRewriteMode = RewriteMode.entries.firstOrNull { it.name == prefs[rewriteModeKey] }
                ?: RewriteMode.BALANCED
        )
    }

    suspend fun setTheme(value: ThemeMode) {
        context.settingsStore.edit { it[themeKey] = value.id }
    }

    suspend fun setFontSize(value: FontSizeOption) {
        context.settingsStore.edit { it[fontKey] = value.id }
    }

    suspend fun setDefaultRewriteMode(value: RewriteMode) {
        context.settingsStore.edit { it[rewriteModeKey] = value.name }
    }
}
