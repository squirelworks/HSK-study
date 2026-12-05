package com.squirelworks.hsk.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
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
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            StudyText("Language", style = MaterialTheme.typography.titleMedium)
            GlossText(model.language.nativeName, model.language.code, style = MaterialTheme.typography.bodyLarge)
            StudyOutlinedButton(
                "Change language",
                onClick = { model.open(Route.Language) },
                modifier = Modifier.fillMaxWidth(),
            )
            StudyText("Readings", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("pinyin" to "Pinyin", "bopomofo" to "Bopomofo", "both" to "Both").forEach { (mode, label) ->
                    FilterChip(
                        selected = model.settings.reading == mode,
                        onClick = { model.setReading(mode) },
                        label = { StudyText(label) },
                        modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = "Show $label" },
                    )
                }
            }
            StudyText("Bopomofo is generated from the tone-marked pinyin.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            StudyOutlinedButton("About", onClick = { model.open(Route.About) }, modifier = Modifier.fillMaxWidth())
            StudyOutlinedButton("Privacy", onClick = { model.open(Route.Privacy) }, modifier = Modifier.fillMaxWidth())
            StudyOutlinedButton("References", onClick = { model.open(Route.References) }, modifier = Modifier.fillMaxWidth())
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
