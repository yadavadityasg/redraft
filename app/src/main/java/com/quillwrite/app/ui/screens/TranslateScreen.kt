package com.quillwrite.app.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.quillwrite.app.data.WritingLanguages
import com.quillwrite.app.ui.components.EditorCard
import com.quillwrite.app.ui.components.ErrorBanner
import com.quillwrite.app.ui.components.KeyboardAwareScrollColumn
import com.quillwrite.app.ui.components.PrimaryActionButton

@Composable
fun TranslateScreen(
    viewModel: TranslateViewModel = viewModel()
) {
    val state by viewModel.ui.collectAsStateWithLifecycle()

    KeyboardAwareScrollColumn {
        Text("Translate", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Move the draft into another language without changing the point.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WritingLanguages.all.forEach { language ->
                FilterChip(
                    selected = state.language == language.name,
                    onClick = { viewModel.setLanguage(language.name) },
                    label = { Text(language.label) }
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        EditorCard(
            title = "Source",
            value = state.input,
            onValueChange = viewModel::setInput,
            placeholder = "Paste text to translate"
        )
        Spacer(modifier = Modifier.height(12.dp))
        PrimaryActionButton(
            label = "Translate",
            enabled = state.input.isNotBlank(),
            loading = state.loading,
            onClick = viewModel::run
        )
        Spacer(modifier = Modifier.height(12.dp))
        ErrorBanner(state.error)
        Spacer(modifier = Modifier.height(12.dp))
        EditorCard(
            title = "Translation",
            value = state.output,
            onValueChange = {},
            placeholder = "Translated text will appear here",
            readOnly = true,
            onUseAsInput = viewModel::useOutputAsInput
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}
