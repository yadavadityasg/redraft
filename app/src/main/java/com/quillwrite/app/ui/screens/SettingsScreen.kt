package com.quillwrite.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.quillwrite.app.data.FontSizeOption
import com.quillwrite.app.data.RewriteMode
import com.quillwrite.app.data.ThemeMode

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel = viewModel()) {
    val state by viewModel.ui.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall)
        Text(
            "These stay on this phone.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        SettingsCard(title = "Theme") {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = state.theme == mode,
                        onClick = { viewModel.setTheme(mode) },
                        label = { Text(mode.label) }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        SettingsCard(title = "Text size") {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FontSizeOption.entries.forEach { option ->
                    FilterChip(
                        selected = state.fontSize == option,
                        onClick = { viewModel.setFontSize(option) },
                        label = { Text(option.label) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Sample: The quick brown fox rewrites the lazy sentence.",
                style = MaterialTheme.typography.bodyLarge
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        SettingsCard(title = "Default rewrite style") {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RewriteMode.entries.forEach { mode ->
                    FilterChip(
                        selected = state.defaultRewriteMode == mode,
                        onClick = { viewModel.setDefaultRewriteMode(mode) },
                        label = { Text(mode.label) }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        SettingsCard(title = "About") {
            Text("Redraft ${viewModel.versionName}", style = MaterialTheme.typography.bodyLarge)
            Text(
                "Writing runs on this phone. History is stored only here.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
            )
        }
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}
