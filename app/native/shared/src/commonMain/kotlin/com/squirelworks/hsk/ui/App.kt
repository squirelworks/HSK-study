package com.squirelworks.hsk.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.squirelworks.hsk.data.StudySource
import com.squirelworks.hsk.data.summarizeBundle

/** Placeholder shell. Browse, flashcards and the edition switcher are later milestones. */
@Composable
fun App(source: StudySource) {
    val summary = remember(source) { runCatching { summarizeBundle(source) } }
    HskTheme {
        Surface(Modifier.fillMaxSize()) {
            Column(
                Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("HSK Study", style = MaterialTheme.typography.headlineMedium)
                summary.fold(
                    onSuccess = { value ->
                        Text("Study data is bundled. This build has no study screens yet.")
                        value.editions.forEach { edition ->
                            Text(
                                "${edition.name} · ${edition.levelCount} levels · " +
                                    edition.sections.joinToString(", "),
                            )
                        }
                        val direction = if (value.arabicRtl) "right to left" else "not marked right to left"
                        Text("${value.languageCount} languages. Arabic is $direction.")
                        Text("HSK 2.0 level 2 vocabulary rows: ${value.hsk2Level2Vocabulary}.")
                    },
                    onFailure = { error ->
                        Text("Study data was not bundled.\n${error.message ?: error::class.simpleName}")
                    },
                )
            }
        }
    }
}
