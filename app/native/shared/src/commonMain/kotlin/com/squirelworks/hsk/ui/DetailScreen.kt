package com.squirelworks.hsk.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.squirelworks.hsk.data.Bopomofo
import com.squirelworks.hsk.data.displayNumber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(model: StudyAppModel, route: Route.Entry) {
    val level = route.key.split("/").getOrNull(1)
    LaunchedEffect(model.settings.languageCode, model.editionId, level) {
        if (level != null) model.ensurePage(level, model.pageSection)
    }
    val entry = model.entries.firstOrNull { it.key == route.key }
        ?: model.deck.firstOrNull { it.key == route.key }
        ?: model.focused?.takeIf { it.key == route.key }
    val known = entry != null && entry.key in model.settings.knownKeys
    Scaffold(
        topBar = {
            TopAppBar(
                title = { StudyText("Vocabulary", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = { StudyTextButton("Back") { model.back() } },
            )
        },
    ) { padding ->
        if (entry == null) {
            StudyText("This entry is not in the current list.", Modifier.padding(padding).padding(16.dp))
            return@Scaffold
        }
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StudyText(
                "Item ${route.item} of ${route.total}",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            StudyText(displayNumber(entry.level, entry.no), style = MaterialTheme.typography.labelLarge)
            SimplifiedText(entry.hanzi, style = MaterialTheme.typography.headlineLarge)
            if (entry.traditional.isNotBlank() && entry.traditional != entry.hanzi) {
                TraditionalText(
                    entry.traditional,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else if (entry.traditional.isNotBlank()) {
                TraditionalText(
                    entry.traditional,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (entry.pinyin.isNotBlank()) {
                HanText(
                    Bopomofo.format(entry.pinyin, model.settings.reading),
                    if (model.settings.reading == "pinyin") "en" else "zh-TW",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            if (entry.pos.isNotBlank()) {
                GlossText(entry.pos, model.language.code, style = MaterialTheme.typography.bodyLarge)
            }
            if (entry.gloss.isNotBlank()) {
                GlossText(entry.gloss, model.language.code, style = MaterialTheme.typography.bodyLarge)
            }
            if (entry.formation.isNotBlank()) {
                StudyText("Formation", style = MaterialTheme.typography.titleMedium)
                HanText(entry.formation, "zh-Hans")
            }
            entry.notes.forEach { note -> GlossText(note, model.language.code) }
            entry.examples.forEach { example ->
                HanText(example.zh, "zh-Hans")
                if (example.pinyin.isNotBlank()) {
                    HanText(
                        Bopomofo.format(example.pinyin, model.settings.reading),
                        if (model.settings.reading == "pinyin") "en" else "zh-TW",
                    )
                }
                if (example.translation.isNotBlank()) GlossText(example.translation, model.language.code)
            }
            entry.related.forEach { id ->
                StudyTextButton(id) { model.openRelated(id) }
            }
            model.uncertainNote(entry)?.let { note ->
                StudyText("Uncertain gloss", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                StudyText(note)
            }
            if (known) {
                StudyOutlinedButton(
                    "Mark unknown",
                    onClick = { model.mark(entry.key, false) },
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                StudyButton(
                    "Mark known",
                    onClick = { model.mark(entry.key, true) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
