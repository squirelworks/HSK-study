package com.squirelworks.hsk.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.squirelworks.hsk.data.ListFilter
import com.squirelworks.hsk.data.VocabularyEntry
import com.squirelworks.hsk.data.displayNumber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowseScreen(model: StudyAppModel, level: String) {
    LaunchedEffect(level, model.editionId, model.settings.languageCode, model.settings.cumulative, model.settings.easiestFirst) {
        model.ensurePage(level)
    }
    val ready = model.pageLevel == level && !model.loading
    val displayed = if (ready) model.displayed() else emptyList()
    val known = if (ready) model.entries.count { it.key in model.settings.knownKeys } else 0
    val total = if (ready) model.entries.size else 0
    Scaffold(
        topBar = {
            TopAppBar(
                title = { StudyText("$level · Vocabulary", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = { StudyTextButton("Back") { model.back() } },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            item(key = "controls") {
                BrowseControls(
                    query = model.query,
                    onQuery = { model.query = it },
                    filter = model.listFilter,
                    onFilter = { model.listFilter = it },
                    cumulative = model.settings.cumulative,
                    onCumulative = model::setCumulative,
                    easiestFirst = model.settings.easiestFirst,
                    onEasiest = model::setEasiestFirst,
                    knownLabel = "$known known of $total",
                    flashcardsEnabled = ready,
                    onFlashcards = model::openCards,
                )
            }
            when {
                model.loading || (model.pageLevel != level && model.error == null) -> item(key = "loading") {
                    CircularProgressIndicator(Modifier.padding(vertical = 12.dp))
                }
                model.error != null -> item(key = "error") {
                    StudyText(model.error.orEmpty())
                }
                displayed.isEmpty() -> item(key = "empty") {
                    StudyText("No vocabulary matches these filters.")
                }
                else -> itemsIndexed(displayed, key = { _, entry -> entry.key }) { index, entry ->
                    EntryRow(
                        entry = entry,
                        glossLocale = model.language.code,
                        known = entry.key in model.settings.knownKeys,
                        uncertain = model.uncertainNote(entry) != null,
                        onClick = { model.open(Route.Entry(entry.key, index + 1, displayed.size)) },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BrowseControls(
    query: String,
    onQuery: (String) -> Unit,
    filter: ListFilter,
    onFilter: (ListFilter) -> Unit,
    cumulative: Boolean,
    onCumulative: (Boolean) -> Unit,
    easiestFirst: Boolean,
    onEasiest: (Boolean) -> Unit,
    knownLabel: String,
    flashcardsEnabled: Boolean,
    onFlashcards: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = onQuery,
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Search" },
            singleLine = true,
            placeholder = { StudyText("Search", style = MaterialTheme.typography.bodyMedium) },
            textStyle = MaterialTheme.typography.bodyMedium,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(
                selected = filter == ListFilter.All,
                onClick = { onFilter(ListFilter.All) },
                label = { StudyText("All") },
                modifier = Modifier.semantics { contentDescription = "Show all" },
            )
            FilterChip(
                selected = filter == ListFilter.Unknown,
                onClick = { onFilter(ListFilter.Unknown) },
                label = { StudyText("Unknown") },
                modifier = Modifier.semantics { contentDescription = "Show unknown" },
            )
            FilterChip(
                selected = filter == ListFilter.Known,
                onClick = { onFilter(ListFilter.Known) },
                label = { StudyText("Known") },
                modifier = Modifier.semantics { contentDescription = "Show known" },
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Switch(
                checked = cumulative,
                onCheckedChange = onCumulative,
                modifier = Modifier.semantics { contentDescription = "This level and below" },
            )
            StudyText(
                if (cumulative) "This level and below" else "This level only",
                modifier = Modifier.padding(start = 8.dp),
            )
        }
        if (cumulative) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(
                    checked = easiestFirst,
                    onCheckedChange = onEasiest,
                    modifier = Modifier.semantics { contentDescription = "Easiest first" },
                )
                StudyText("Easiest first", modifier = Modifier.padding(start = 8.dp))
            }
        }
        StudyText(
            knownLabel,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        StudyText(
            "● known    no mark is not marked known",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        StudyOutlinedButton(
            "Flashcards",
            onClick = onFlashcards,
            modifier = Modifier.fillMaxWidth(),
            enabled = flashcardsEnabled,
        )
    }
}

@Composable
private fun EntryRow(
    entry: VocabularyEntry,
    glossLocale: String,
    known: Boolean,
    uncertain: Boolean,
    onClick: () -> Unit,
) {
    val label = displayNumber(entry.level, entry.no)
    WideCard(
        Modifier
            .clickable(onClick = onClick)
            .semantics { contentDescription = "$label ${entry.hanzi}" },
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NumberBadge(label)
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                SimplifiedText(entry.hanzi, style = MaterialTheme.typography.titleMedium, maxLines = 2)
                if (uncertain) {
                    StudyText("Uncertain gloss", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
                HanText(
                    entry.pinyin,
                    "en",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                )
                GlossText(
                    entry.gloss,
                    glossLocale,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                )
            }
            if (known) {
                StudyText("●", color = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}

@Composable
private fun NumberBadge(label: String) {
    androidx.compose.material3.Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = MaterialTheme.shapes.small,
    ) {
        StudyText(
            label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}
