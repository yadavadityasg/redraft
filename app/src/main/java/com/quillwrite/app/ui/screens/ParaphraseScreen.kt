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
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.quillwrite.app.data.RewriteMode
import com.quillwrite.app.ui.components.EditorCard
import com.quillwrite.app.ui.components.ErrorBanner
import com.quillwrite.app.ui.components.KeyboardAwareScrollColumn
import com.quillwrite.app.ui.components.PrimaryActionButton

@Composable
fun ParaphraseScreen(
    viewModel: ParaphraseViewModel = viewModel()
) {
    val state by viewModel.ui.collectAsStateWithLifecycle()

    KeyboardAwareScrollColumn {
        Text("Rewrite", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Change wording and tone while keeping the meaning.",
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
            RewriteMode.entries.forEach { mode ->
                FilterChip(
                    selected = state.mode == mode,
                    onClick = { viewModel.setMode(mode) },
                    label = { Text(mode.label) }
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            state.mode.hint,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("How much to change", style = MaterialTheme.typography.titleMedium)
        Text(
            synonymHint(state.synonyms),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
        Slider(
            value = state.synonyms,
            onValueChange = viewModel::setSynonyms,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        EditorCard(
            title = "Your text",
            value = state.input,
            onValueChange = viewModel::setInput,
            placeholder = "Paste or type the text you want to rewrite"
        )
        Spacer(modifier = Modifier.height(12.dp))
        PrimaryActionButton(
            label = if (state.versions.isEmpty()) "Rewrite this" else "Another version",
            enabled = state.input.isNotBlank(),
            loading = state.loading,
            onClick = viewModel::run
        )
        Spacer(modifier = Modifier.height(12.dp))
        ErrorBanner(state.error)
        if (state.versions.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                if (state.versions.size == 1) "1 version" else "${state.versions.size} versions",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.versions.indices.forEach { index ->
                    FilterChip(
                        selected = state.selectedVersion == index,
                        onClick = { viewModel.selectVersion(index) },
                        label = { Text("v${index + 1}") }
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            EditorCard(
                title = "Version ${state.selectedVersion + 1}",
                value = state.output,
                onValueChange = {},
                placeholder = "The rewritten draft will appear here",
                readOnly = true,
                onUseAsInput = viewModel::useOutputAsInput
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

private fun synonymHint(level: Float): String = when {
    level < 0.34f -> "Keep close to the original wording"
    level < 0.67f -> "Moderate wording changes"
    else -> "More variation and new sentence shapes"
}
