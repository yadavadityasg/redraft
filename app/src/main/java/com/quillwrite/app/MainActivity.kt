package com.quillwrite.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Notes
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Spellcheck
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import com.quillwrite.app.data.HistoryType
import com.quillwrite.app.data.UserSettings
import com.quillwrite.app.ui.components.FeatureIntroDialog
import com.quillwrite.app.ui.screens.GrammarScreen
import com.quillwrite.app.ui.screens.HistoryScreen
import com.quillwrite.app.ui.screens.ParaphraseScreen
import com.quillwrite.app.ui.screens.SettingsScreen
import com.quillwrite.app.ui.screens.SummarizeScreen
import com.quillwrite.app.ui.screens.TranslateScreen
import com.quillwrite.app.ui.theme.RedraftTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as RedraftApp
        setContent {
            val settings by app.settings.settings.collectAsStateWithLifecycle(
                initialValue = UserSettings()
            )
            RedraftTheme(themeMode = settings.theme, fontSize = settings.fontSize) {
                val scope = rememberCoroutineScope()
                RedraftRoot()
                if (!settings.seenFeatureIntro) {
                    FeatureIntroDialog(
                        onFinished = {
                            scope.launch { app.settings.markFeatureIntroSeen() }
                        }
                    )
                }
            }
        }
    }
}

private enum class Dest(val label: String, val icon: ImageVector) {
    Rewrite("Rewrite", Icons.Outlined.AutoFixHigh),
    Grammar("Proofread", Icons.Outlined.Spellcheck),
    Summary("Condense", Icons.AutoMirrored.Outlined.Notes),
    Translate("Translate", Icons.Outlined.Translate),
    History("History", Icons.Outlined.History),
    Settings("Settings", Icons.Outlined.Settings)
}

@Composable
private fun RedraftRoot() {
    var dest by rememberSaveable { mutableStateOf(Dest.Rewrite.name) }
    val current = Dest.valueOf(dest)

    Scaffold(
        topBar = {
            RedraftTopBar(
                onHistory = { dest = Dest.History.name }
            )
        },
        bottomBar = {
            NavigationBar {
                listOf(Dest.Rewrite, Dest.Grammar, Dest.Summary, Dest.Translate, Dest.Settings)
                    .forEach { item ->
                        NavigationBarItem(
                            selected = current == item,
                            onClick = { dest = item.name },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) }
                        )
                    }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .consumeWindowInsets(padding)
        ) {
            when (current) {
                Dest.Rewrite -> ParaphraseScreen()
                Dest.Grammar -> GrammarScreen()
                Dest.Summary -> SummarizeScreen()
                Dest.Translate -> TranslateScreen()
                Dest.History -> HistoryScreen(
                    onOpenItem = { type ->
                        dest = when (type) {
                            HistoryType.REWRITE -> Dest.Rewrite.name
                            HistoryType.PROOFREAD -> Dest.Grammar.name
                            HistoryType.CONDENSE -> Dest.Summary.name
                            HistoryType.TRANSLATE -> Dest.Translate.name
                        }
                    }
                )
                Dest.Settings -> SettingsScreen()
            }
        }
    }
}

@Composable
private fun RedraftTopBar(onHistory: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.ic_logo),
                contentDescription = "Redraft",
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Text(
                "Redraft",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
        IconButton(onClick = onHistory) {
            Icon(Icons.Outlined.History, contentDescription = "History")
        }
    }
}
