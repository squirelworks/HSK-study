package com.squirelworks.hsk.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(model: StudyAppModel) {
    var confirmClear by remember { mutableStateOf(false) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { StudyText("Settings", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = { StudyTextButton("Back") { model.back() } },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            StudyText("Language", style = MaterialTheme.typography.titleMedium)
            GlossText(model.language.nativeName, model.language.code, style = MaterialTheme.typography.bodyLarge)
            StudyOutlinedButton(
                "Change language",
                onClick = { model.open(Route.Language) },
                modifier = Modifier.fillMaxWidth(),
            )
            StudyText(
                "${model.settings.knownKeys.size} known marks on this device",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            StudyOutlinedButton(
                "Clear known marks",
                onClick = { confirmClear = true },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { StudyText("Clear known marks?") },
            text = { StudyText("This removes every known mark on this device. It cannot be undone.") },
            confirmButton = {
                StudyTextButton("Clear marks") {
                    model.clearMarks()
                    confirmClear = false
                }
            },
            dismissButton = {
                StudyTextButton("Cancel") { confirmClear = false }
            },
        )
    }
}
