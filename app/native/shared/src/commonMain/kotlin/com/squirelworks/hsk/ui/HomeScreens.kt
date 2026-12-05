package com.squirelworks.hsk.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.squirelworks.hsk.data.ManifestLanguage
import com.squirelworks.hsk.data.StudySection

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageScreen(model: StudyAppModel) {
    val languages = model.languagesForPicker()
    var selected by remember(model.settings.languageCode) { mutableStateOf(model.settings.languageCode) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { StudyText("Choose a language", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    if (model.canBack()) StudyTextButton("Back") { model.back() }
                },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(languages, key = { it.code }) { language ->
                    LanguageRow(language, selected = language.code == selected) { selected = language.code }
                }
            }
            StudyButton(
                "Continue",
                onClick = { model.chooseLanguage(selected) },
                modifier = Modifier.fillMaxWidth().padding(16.dp),
            )
        }
    }
}

@Composable
private fun ReferenceCard(title: String, detail: String, onClick: () -> Unit) {
    WideCard(
        Modifier
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .semantics { contentDescription = "$title. $detail" },
    ) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
            StudyText(title, style = MaterialTheme.typography.headlineSmall)
            StudyText(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun EditionSwitcher(model: StudyAppModel) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        model.editions().forEach { edition ->
            FilterChip(
                selected = edition.id == model.editionId,
                onClick = { model.setEdition(edition.id) },
                label = { StudyText(edition.name) },
                modifier = Modifier.semantics { contentDescription = "Edition ${edition.name}" },
            )
        }
    }
}

@Composable
private fun LanguageRow(language: ManifestLanguage, selected: Boolean, onClick: () -> Unit) {
    WideCard(
        Modifier
            .clickable(onClick = onClick)
            .semantics { contentDescription = language.nativeName },
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clickable(onClick = onClick)
                .padding(horizontal = 8.dp, vertical = 4.dp)
                .semantics(mergeDescendants = true) { contentDescription = language.name },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RadioButton(selected = selected, onClick = onClick)
            Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
                GlossText(language.nativeName, language.code, style = MaterialTheme.typography.titleMedium)
                if (language.nativeName != language.name) {
                    StudyText(
                        language.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LevelsScreen(model: StudyAppModel) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { StudyText(model.editions().first { it.id == model.editionId }.name, style = MaterialTheme.typography.titleLarge) },
            )
        },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudyOutlinedButton("References") { model.open(Route.References) }
                    StudyOutlinedButton("About") { model.open(Route.About) }
                    StudyOutlinedButton("Settings") { model.open(Route.Settings) }
                }
            }
            item {
                GlossText(
                    model.language.nativeName,
                    model.language.code,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            item {
                EditionSwitcher(model)
            }
            if (model.editionId == "hsk3.0") {
                item {
                    ReferenceCard(
                        title = "Handwriting",
                        detail = "初等, 中等 and 高等. These bands are not L1–L6.",
                        onClick = { model.openBrowse("handwriting", StudySection.HANDWRITING) },
                    )
                }
            }
            if (model.editionId == "hsk1.0") {
                item {
                    ReferenceCard(
                        title = "Hanzi by grade",
                        detail = "A traditional-character school-grade list, not an HSK syllabus.",
                        onClick = { model.openBrowse("grades", StudySection.HANZI_BY_GRADE) },
                    )
                }
            }
            items(model.levelIds(), key = { "${model.editionId}/$it" }) { level ->
                val count = model.vocabularyCount(level)
                val title = model.levelTitle(level)
                WideCard(
                    Modifier
                        .heightIn(min = 48.dp)
                        .clickable { model.open(Route.LevelHome(level)) }
                        .semantics { contentDescription = "$title, $count vocabulary" },
                ) {
                    Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
                        StudyText(title, style = MaterialTheme.typography.headlineSmall)
                        StudyText(
                            "$count vocabulary",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LevelHomeScreen(model: StudyAppModel, level: String) {
    val count = model.vocabularyCount(level)
    val title = model.levelTitle(level)
    Scaffold(
        topBar = {
            TopAppBar(
                title = { StudyText(title, style = MaterialTheme.typography.titleLarge) },
                navigationIcon = { StudyTextButton("Back") { model.back() } },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            model.sectionsForLevel().forEach { section ->
                val sectionCount = model.sectionCount(level, section)
                val label = StudySection.title(section)
                val note = if (section == StudySection.UNOFFICIAL_HANZI) {
                    "Unofficial, derived from the vocabulary lists"
                } else {
                    "$sectionCount entries"
                }
                WideCard(
                    Modifier
                        .heightIn(min = 48.dp)
                        .clickable { model.openBrowse(level, section) }
                        .semantics { contentDescription = "$label, $note" },
                ) {
                    Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
                        StudyText(label, style = MaterialTheme.typography.headlineSmall)
                        StudyText(
                            if (section == StudySection.UNOFFICIAL_HANZI) "$note · $sectionCount characters" else note,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
