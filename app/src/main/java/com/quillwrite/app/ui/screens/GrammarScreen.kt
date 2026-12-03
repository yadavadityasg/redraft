package com.quillwrite.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.quillwrite.app.ui.components.EditorCard
import com.quillwrite.app.ui.components.ErrorBanner
import com.quillwrite.app.ui.components.KeyboardAwareScrollColumn
import com.quillwrite.app.ui.components.PrimaryActionButton

@Composable
fun GrammarScreen(
    viewModel: GrammarViewModel = viewModel()
) {
    val state by viewModel.ui.collectAsStateWithLifecycle()

    KeyboardAwareScrollColumn {
        Text("Proofread", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Fix grammar, spelling, and unclear sentences.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        EditorCard(
            title = "Draft",
            value = state.input,
            onValueChange = viewModel::setInput,
            placeholder = "Paste a draft to proofread"
        )
        Spacer(modifier = Modifier.height(12.dp))
        PrimaryActionButton(
            label = "Proofread",
            enabled = state.input.isNotBlank(),
            loading = state.loading,
            onClick = viewModel::run
        )
        Spacer(modifier = Modifier.height(12.dp))
        ErrorBanner(state.error)
        if (state.issues.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text("${state.issues.size} suggestions", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            state.issues.forEach { issue ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(issue.original, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "→ ${issue.suggestion}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            issue.reason,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        EditorCard(
            title = "Corrected",
            value = state.output,
            onValueChange = {},
            placeholder = "Corrected text will appear here",
            readOnly = true,
            onUseAsInput = viewModel::useOutputAsInput
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}
