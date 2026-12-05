package com.squirelworks.hsk.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import com.squirelworks.hsk.platform.rememberExternalUrlOpener
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

private const val RELEASES_URL = "https://github.com/squirelworks/HSK-study/releases"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(model: StudyAppModel) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { StudyText("About", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = { StudyTextButton("Back") { model.back() } },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StudyText("HSK Study is an offline study tool. These are study lists, not official exam papers.", style = MaterialTheme.typography.bodyLarge)
            StudyText("Credits", style = MaterialTheme.typography.titleMedium)
            StudyText("HSK 1.0 lists and the English glosses are Jonathan Waller's Tanos.co.uk lists for the pre-2009 syllabus. On \"Use my data!\" he states that everything on the site that he is not selling is licensed under Creative Commons \"BY\", with no version number. The English glosses are reproduced as he published them.")
            StudyText("HSK 2.0 and HSK 3.0 headwords were republished on 3 December 2026 from MIT-licensed machine-readable copies. HSK 3.0 follows GF 0025-2021: row order and characters from elkmovie/hsk30 (Pleco Inc.), and pinyin, part of speech, syllables, and the 572 grammar points from ivankra/hsk30 and Shawky’s HSK-official-Query-System. HSK 2.0 headword order, traditional characters, and tone-mark pinyin are from Alan Davies, glxxyz/hskhsk.com. The ministry notice is 版权所有：中华人民共和国教育部. Those MIT notices belong to the transcriptions. They are not a licence printed by the ministry, Hanban, or chinesetest.cn.")
            StudyText("Glosses in the fourteen languages, and the HSK 3.0 grammar explainers, were written for this project and are CC BY 4.0.")
            StudyText("The uncertain gloss", style = MaterialTheme.typography.titleMedium)
            StudyText("HSK 3.0 level 7–9, row 2751, 罗, is flagged in the data. The gloss is uncertain in every language except Korean. The app shows that note and does not replace the gloss.")
            StudyText("Fonts and third-party notices", style = MaterialTheme.typography.titleMedium)
            StudyText("No font files are bundled. Android and desktop use the system font, with a locale on each text run, including Bopomofo. Details are in app/THIRD-PARTY.md.")
            StudyText("PDF releases", style = MaterialTheme.typography.titleMedium)
            StudyText("PDFs are not published yet, and they are not inside this app. When they exist, they will be on this Releases page. You can copy the address:")
            SelectionContainer {
                StudyText(
                    RELEASES_URL,
                    modifier = Modifier.semantics { contentDescription = "Releases URL $RELEASES_URL" },
                )
            }
            StudyOutlinedButton("Privacy policy", onClick = { model.open(Route.Privacy) }, modifier = Modifier.fillMaxWidth())
            StudyOutlinedButton("References", onClick = { model.open(Route.References) }, modifier = Modifier.fillMaxWidth())
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyScreen(model: StudyAppModel) {
    val raw = remember {
        model.repositorySource("PRIVACY.md") ?: "The privacy policy file was not bundled."
    }
    val openUrl = rememberExternalUrlOpener()
    val text = remember(raw) { annotatedPrivacyPolicy(raw, openUrl) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { StudyText("Privacy", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = { StudyTextButton("Back") { model.back() } },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
        ) {
            Text(text, style = MaterialTheme.typography.bodyLarge.withLocale("en"))
        }
    }
}

private val markdownLink = Regex("""\[([^\]]+)]\(([^)]+)\)""")
private val bareEmail = Regex("""[A-Za-z0-9._%+\-]+@[A-Za-z0-9.\-]+\.[A-Za-z]{2,}""")

internal fun annotatedPrivacyPolicy(raw: String, openUrl: (String) -> Unit = {}): AnnotatedString {
    data class Link(val start: Int, val end: Int, val visible: String, val url: String)
    val links = mutableListOf<Link>()
    markdownLink.findAll(raw).forEach { match ->
        links.add(Link(match.range.first, match.range.last + 1, match.groupValues[1], match.groupValues[2]))
    }
    bareEmail.findAll(raw).forEach { match ->
        if (links.any { match.range.first < it.end && match.range.last + 1 > it.start }) return@forEach
        links.add(Link(match.range.first, match.range.last + 1, match.value, "mailto:${match.value}"))
    }
    links.sortBy { it.start }
    return buildAnnotatedString {
        var cursor = 0
        for (link in links) {
            if (link.start > cursor) append(raw.substring(cursor, link.start))
            withLink(
                LinkAnnotation.Clickable(
                    tag = "link",
                    styles = TextLinkStyles(style = SpanStyle(textDecoration = TextDecoration.Underline)),
                    linkInteractionListener = { openUrl(link.url) },
                ),
            ) {
                append(link.visible)
            }
            cursor = link.end
        }
        if (cursor < raw.length) append(raw.substring(cursor))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReferencesScreen(model: StudyAppModel) {
    val openUrl = rememberExternalUrlOpener()
    val entries = remember { loadReferences(model.repositorySource("references.json")) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { StudyText("References", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = { StudyTextButton("Back") { model.back() } },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StudyText("These sources are linked, not bundled. Opening one uses the system browser. This app still has no internet permission of its own.")
            entries.forEach { entry ->
                WideCard {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        StudyText(entry.title, style = MaterialTheme.typography.titleMedium)
                        StudyText(entry.publisher, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        StudyText(entry.description)
                        StudyText(entry.licence, style = MaterialTheme.typography.bodyMedium)
                        StudyOutlinedButton(
                            "Open link",
                            modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Open ${entry.title} in the browser" },
                            onClick = { openUrl(entry.url) },
                        )
                    }
                }
            }
        }
    }
}

@Serializable
private data class ReferenceFile(val entries: List<ReferenceEntry> = emptyList())

@Serializable
private data class ReferenceEntry(
    val title: String,
    val publisher: String,
    val description: String,
    val url: String,
    val licence: String,
)

private val referenceJson = Json { ignoreUnknownKeys = true }

private fun loadReferences(text: String?): List<ReferenceEntry> {
    if (text.isNullOrBlank()) return emptyList()
    return runCatching { referenceJson.decodeFromString(ReferenceFile.serializer(), text).entries }.getOrDefault(emptyList())
}
