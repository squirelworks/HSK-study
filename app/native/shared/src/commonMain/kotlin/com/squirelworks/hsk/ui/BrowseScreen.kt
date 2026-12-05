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
import androidx.compose.foundation.layout.heightIn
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
import com.squirelworks.hsk.data.Bopomofo
import com.squirelworks.hsk.data.StudyRow
import com.squirelworks.hsk.data.StudySection
import com.squirelworks.hsk.data.displayNumber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowseScreen(model: StudyAppModel, level: String, section: String) {
    LaunchedEffect(level, section, model.editionId, model.settings.languageCode, model.settings.cumulative, model.settings.easiestFirst) {
        model.ensurePage(level, section)
    }
    val ready = model.pageLevel == level && model.pageSection == section && !model.loading
    val displayed = if (ready) model.displayed() else emptyList()
    val known = if (ready) model.entries.count { it.key in model.settings.knownKeys } else 0
    val total = if (ready) model.entries.size else 0
    Scaffold(
        topBar = {
            TopAppBar(
                title = { StudyText("$level · ${StudySection.title(section)}", style = MaterialTheme.typography.titleLarge) },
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
                    section = section,
                    band = model.bandFilter,
                    onBand = { model.bandFilter = it },
                    grade = model.gradeFilter,
                    onGrade = { model.gradeFilter = it },
                    flashcardsEnabled = ready,
                    onFlashcards = model::openCards,
                )
            }
            when {
                model.loading || ((model.pageLevel != level || model.pageSection != section) && model.error == null) -> item(key = "loading") {
                    CircularProgressIndicator(Modifier.padding(vertical = 12.dp))
                }
                model.error != null -> item(key = "error") {
                    StudyText(model.error.orEmpty())
                }
                displayed.isEmpty() -> item(key = "empty") {
                    StudyText("No entries match these filters.")
                }
                else -> itemsIndexed(displayed, key = { _, entry -> entry.key }) { index, entry ->
                    EntryRow(
                        entry = entry,
                        glossLocale = model.language.code,
                        reading = model.settings.reading,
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
    section: String,
    band: String,
    onBand: (String) -> Unit,
    grade: String,
    onGrade: (String) -> Unit,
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
        if (section == StudySection.HANDWRITING) {
            StudyText("Handwriting bands are 初等, 中等 and 高等. They are not L1–L6.")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("all", "初等", "中等", "高等").forEach { value ->
                    FilterChip(
                        selected = band == value,
                        onClick = { onBand(value) },
                        label = { StudyText(if (value == "all") "All bands" else value) },
                        modifier = Modifier.heightIn(min = 48.dp).semantics {
                            contentDescription = if (value == "all") "All handwriting bands" else "Handwriting band $value"
                        },
                    )
                }
            }
        }
        if (section == StudySection.HANZI_BY_GRADE) {
            StudyText("School grades 1–9. Traditional characters. This is not an HSK-level syllabus.")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("all", "1", "2", "3", "4", "5", "6", "7", "8", "9").forEach { value ->
                    FilterChip(
                        selected = grade == value,
                        onClick = { onGrade(value) },
                        label = { StudyText(if (value == "all") "All grades" else "Grade $value") },
                        modifier = Modifier.heightIn(min = 48.dp).semantics {
                            contentDescription = if (value == "all") "All grades" else "Grade $value"
                        },
                    )
                }
            }
        }
        if (section == StudySection.UNOFFICIAL_HANZI) {
            StudyText("Unofficial, derived from the vocabulary lists. There is no official HSK 2.0 character list.")
        }
        OutlinedTextField(
            value = query,
            onValueChange = onQuery,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).semantics { contentDescription = "Search" },
            singleLine = true,
            placeholder = { StudyText("Search", style = MaterialTheme.typography.bodyMedium) },
            textStyle = MaterialTheme.typography.bodyMedium,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(
                selected = filter == ListFilter.All,
                onClick = { onFilter(ListFilter.All) },
                label = { StudyText("All") },
                modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = "Show all" },
            )
            FilterChip(
                selected = filter == ListFilter.Unknown,
                onClick = { onFilter(ListFilter.Unknown) },
                label = { StudyText("Unknown") },
                modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = "Show unknown" },
            )
            FilterChip(
                selected = filter == ListFilter.Known,
                onClick = { onFilter(ListFilter.Known) },
                label = { StudyText("Known") },
                modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = "Show known" },
            )
        }
        if (section != StudySection.HANDWRITING && section != StudySection.HANZI_BY_GRADE) Row(verticalAlignment = Alignment.CenterVertically) {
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
    entry: StudyRow,
    glossLocale: String,
    reading: String,
    known: Boolean,
    uncertain: Boolean,
    onClick: () -> Unit,
) {
    val label = displayNumber(entry.level, entry.no)
    WideCard(
        Modifier
            .clickable(onClick = onClick)
            .heightIn(min = 48.dp)
            .semantics { contentDescription = "Level ${entry.level}, number ${entry.no}, ${entry.hanzi}" },
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NumberBadge(label)
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                when (entry.section) {
                    StudySection.SYLLABLES -> ReadingText(entry.pinyin, reading, style = MaterialTheme.typography.titleMedium)
                    StudySection.HANZI_BY_GRADE -> TraditionalText(entry.hanzi, style = MaterialTheme.typography.titleMedium, maxLines = 2)
                    else -> SimplifiedText(
                        if (entry.hanzi.isBlank()) entry.pinyin else entry.hanzi,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 3,
                    )
                }
                if (uncertain) {
                    StudyText("Uncertain gloss", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
                if (entry.traditional.isNotBlank() &&
                    entry.section != StudySection.VOCABULARY &&
                    entry.section != StudySection.GRAMMAR &&
                    entry.section != StudySection.SYLLABLES
                ) {
                    TraditionalText(
                        entry.traditional,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                    )
                }
                if (entry.section != StudySection.SYLLABLES && entry.pinyin.isNotBlank()) {
                    ReadingText(
                        entry.pinyin,
                        reading,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                    )
                }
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
private fun ReadingText(
    pinyin: String,
    mode: String,
    style: androidx.compose.ui.text.TextStyle,
    color: androidx.compose.ui.graphics.Color = androidx.compose.ui.graphics.Color.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
) {
    HanText(
        Bopomofo.format(pinyin, mode),
        if (mode == "pinyin") "en" else "zh-TW",
        style = style,
        color = color,
        maxLines = maxLines,
    )
}

@Composable
private fun NumberBadge(label: String) {
    androidx.compose.material3.Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = MaterialTheme.shapes.small,
    ) {
        StudyText(
            label,
            modifier = Modifier
                .padding(horizontal = 8.dp, vertical = 6.dp)
                .semantics { contentDescription = "Level ${label.replace(" · ", ", number ")}" },
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}
