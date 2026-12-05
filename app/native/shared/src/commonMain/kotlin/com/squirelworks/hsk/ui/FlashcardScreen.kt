package com.squirelworks.hsk.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.squirelworks.hsk.data.Bopomofo
import com.squirelworks.hsk.data.StudySection
import com.squirelworks.hsk.data.displayNumber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashcardScreen(model: StudyAppModel) {
    LaunchedEffect(model.settings.languageCode, model.editionId) {
        val level = model.deck.firstOrNull()?.level ?: return@LaunchedEffect
        model.ensurePage(level, model.pageSection)
    }
    val deck = model.deck
    val index = model.cardIndex.coerceIn(0, (deck.size - 1).coerceAtLeast(0))
    val card = deck.getOrNull(index)
    Scaffold(
        topBar = {
            TopAppBar(
                title = { StudyText("Flashcards", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = { StudyTextButton("Back") { model.back() } },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (card == null) {
                StudyText("No cards with the current filters.")
                StudyOutlinedButton("Back to the list", onClick = { model.back() })
            } else {
                StudyText(
                    "Item ${index + 1} of ${deck.size}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                WideCard(
                    Modifier
                        .fillMaxWidth()
                        .clickable { model.cardRevealed = !model.cardRevealed }
                        .semantics {
                            contentDescription = if (model.cardRevealed) {
                                "Hide pinyin and gloss"
                            } else {
                                "Show pinyin and gloss"
                            }
                        },
                ) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        StudyText(
                            displayNumber(card.level, card.no),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (card.section == StudySection.GRAMMAR) {
                            HanText(card.hanzi, "zh-Hans", style = MaterialTheme.typography.headlineMedium)
                        } else if (card.section == StudySection.SYLLABLES) {
                            HanText(
                                Bopomofo.format(card.pinyin, model.settings.reading),
                                if (model.settings.reading == "pinyin") "en" else "zh-TW",
                                style = MaterialTheme.typography.headlineLarge,
                            )
                        } else if (card.section == StudySection.HANZI_BY_GRADE) {
                            TraditionalText(card.hanzi, style = MaterialTheme.typography.headlineLarge)
                        } else {
                            SimplifiedText(card.hanzi, style = MaterialTheme.typography.headlineLarge)
                        }
                        if (model.cardRevealed) {
                            if (card.traditional.isNotBlank()) {
                                TraditionalText(
                                    card.traditional,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (card.pinyin.isNotBlank()) {
                                HanText(
                                    Bopomofo.format(card.pinyin, model.settings.reading),
                                    if (model.settings.reading == "pinyin") "en" else "zh-TW",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                            }
                            if (card.pos.isNotBlank()) {
                                GlossText(card.pos, model.language.code)
                            }
                            if (card.gloss.isNotBlank()) {
                                GlossText(card.gloss, model.language.code, style = MaterialTheme.typography.bodyLarge)
                            } else if (card.section != StudySection.VOCABULARY) {
                                StudyText("No gloss for this list.")
                            }
                            card.examples.firstOrNull()?.let { example ->
                                HanText(example.zh, "zh-Hans")
                                if (example.pinyin.isNotBlank()) {
                                    HanText(
                                        Bopomofo.format(example.pinyin, model.settings.reading),
                                        if (model.settings.reading == "pinyin") "en" else "zh-TW",
                                    )
                                }
                                if (example.translation.isNotBlank()) GlossText(example.translation, model.language.code)
                            }
                            model.uncertainNote(card)?.let { note ->
                                StudyText("Uncertain gloss", color = MaterialTheme.colorScheme.primary)
                                StudyText(note)
                            }
                        } else {
                            StudyText("Tap to reveal", color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudyOutlinedButton(
                        "Mark unknown",
                        modifier = Modifier.weight(1f),
                        onClick = { model.mark(card.key, false) },
                    )
                    StudyButton(
                        "Mark known",
                        modifier = Modifier.weight(1f),
                        onClick = { model.mark(card.key, true) },
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudyTextButton(
                        "Previous",
                        onClick = {
                            if (model.cardIndex > 0) {
                                model.cardIndex -= 1
                                model.cardRevealed = false
                            }
                        },
                    )
                    StudyTextButton(
                        "Next",
                        onClick = {
                            model.cardRevealed = false
                            if (model.cardIndex < deck.size - 1) model.cardIndex += 1
                        },
                    )
                }
            }
        }
    }
}
