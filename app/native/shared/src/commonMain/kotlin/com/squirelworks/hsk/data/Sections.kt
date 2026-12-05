package com.squirelworks.hsk.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

object StudySection {
    const val VOCABULARY = "vocabulary"
    const val GRAMMAR = "grammar"
    const val CHARACTERS = "characters"
    const val SYLLABLES = "syllables"
    const val HANDWRITING = "handwriting"
    const val HANZI_BY_GRADE = "hanzi-by-grade"
    const val UNOFFICIAL_HANZI = "unofficial-hanzi"

    fun offeredOnLevel(editionId: String): List<String> = when (editionId) {
        "hsk3.0" -> listOf(VOCABULARY, CHARACTERS, SYLLABLES, GRAMMAR)
        "hsk2.0" -> listOf(VOCABULARY, UNOFFICIAL_HANZI)
        else -> listOf(VOCABULARY)
    }

    fun title(section: String): String = when (section) {
        GRAMMAR -> "Grammar"
        CHARACTERS -> "Characters"
        SYLLABLES -> "Syllables"
        HANDWRITING -> "Handwriting"
        HANZI_BY_GRADE -> "Hanzi by grade"
        UNOFFICIAL_HANZI -> "Unofficial hanzi"
        else -> "Vocabulary"
    }
}

data class GrammarExampleLine(
    val zh: String,
    val pinyin: String,
    val translation: String,
)

data class StudyRow(
    val key: String,
    val edition: String,
    val section: String,
    val level: String,
    val no: Int,
    val hanzi: String = "",
    val traditional: String = "",
    val pinyin: String = "",
    val pos: String = "",
    val gloss: String = "",
    val formation: String = "",
    val notes: List<String> = emptyList(),
    val examples: List<GrammarExampleLine> = emptyList(),
    val related: List<String> = emptyList(),
    val searchBlob: String = "",
)

private val grammarJson = Json { ignoreUnknownKeys = true }

@Serializable
private data class GrammarDto(
    val id: String = "",
    val no: Int = 0,
    val group: String = "",
    val category: String = "",
    val pattern: String = "",
    val meaning: String = "",
    val formation: String = "",
    val notes: List<String> = emptyList(),
    val examples: List<ExampleDto> = emptyList(),
    val related: List<String> = emptyList(),
)

@Serializable
private data class ExampleDto(
    val zh: String = "",
    val pinyin: String = "",
    val translation: String = "",
)

fun VocabularyEntry.toRow(): StudyRow = StudyRow(
    key = key,
    edition = edition,
    section = StudySection.VOCABULARY,
    level = level,
    no = no,
    hanzi = hanzi,
    traditional = traditional,
    pinyin = pinyin,
    pos = pos,
    gloss = gloss,
    searchBlob = listOf(hanzi, traditional, pinyin, gloss, displayNumber(level, no)).joinToString(" "),
)

fun StudyRepository.findGrammar(editionId: String, languageFolder: String, id: String): StudyRow? {
    for (level in levelIds(editionId)) {
        val rows = sectionRows(editionId, StudySection.GRAMMAR, level, languageFolder, false, false)
        rows.firstOrNull { it.key.endsWith("/$id") }?.let { return it }
    }
    return null
}

fun filterRows(
    entries: List<StudyRow>,
    filter: ListFilter,
    knownKeys: Set<String>,
    query: String,
    band: String? = null,
    grade: String? = null,
): List<StudyRow> {
    val narrowed = entries.filter { row ->
        (band == null || band == "all" || row.level == band) &&
            (grade == null || grade == "all" || row.level == grade)
    }
    val marked = when (filter) {
        ListFilter.All -> narrowed
        ListFilter.Known -> narrowed.filter { it.key in knownKeys }
        ListFilter.Unknown -> narrowed.filter { it.key !in knownKeys }
    }
    val needle = query.trim()
    if (needle.isEmpty()) return marked
    val folded = foldTones(needle.lowercase())
    return marked.filter { row ->
        row.searchBlob.contains(needle, ignoreCase = true) ||
            foldTones(row.searchBlob.lowercase()).contains(folded)
    }
}

fun StudyRepository.sectionRows(
    editionId: String,
    section: String,
    level: String,
    languageFolder: String,
    cumulative: Boolean,
    easiestFirst: Boolean,
): List<StudyRow> = when (section) {
    StudySection.VOCABULARY -> page(editionId, level, languageFolder, cumulative, easiestFirst).map { it.toRow() }
    StudySection.CHARACTERS -> loadCharacters(editionId, level, languageFolder, cumulative, easiestFirst)
    StudySection.SYLLABLES -> loadSyllables(editionId, level, cumulative, easiestFirst)
    StudySection.GRAMMAR -> loadGrammar(editionId, level, languageFolder, cumulative, easiestFirst)
    StudySection.HANDWRITING -> loadHandwriting(editionId, languageFolder)
    StudySection.HANZI_BY_GRADE -> loadHanziByGrade(editionId, languageFolder)
    StudySection.UNOFFICIAL_HANZI -> loadUnofficialHanzi(editionId, level, languageFolder, cumulative, easiestFirst)
    else -> emptyList()
}

private fun StudyRepository.loadLeveled(
    editionId: String,
    section: String,
    level: String,
    cumulative: Boolean,
    easiestFirst: Boolean,
    parse: (String, String) -> List<StudyRow>,
): List<StudyRow> {
    val rows = ArrayList<StudyRow>()
    for (id in levelsFor(levelIds(editionId), level, cumulative, easiestFirst)) {
        val path = "$editionId/$id/$section/${fileName(section)}"
        val text = bytes(path) ?: throw MissingStudyFileException(path)
        rows.addAll(parse(text, id))
    }
    return rows
}

private fun fileName(section: String): String = when (section) {
    StudySection.CHARACTERS -> "characters.csv"
    StudySection.SYLLABLES -> "syllables.csv"
    else -> "characters.csv"
}

private fun StudyRepository.loadCharacters(
    editionId: String,
    level: String,
    languageFolder: String,
    cumulative: Boolean,
    easiestFirst: Boolean,
): List<StudyRow> = loadLeveled(editionId, StudySection.CHARACTERS, level, cumulative, easiestFirst) { text, id ->
    tableRows(text, listOf("no", "hanzi")).map { cells ->
        val no = cells[0].toInt()
        withCharacterGloss(
            StudyRow(
                key = "$editionId/$id/${StudySection.CHARACTERS}/$no",
                edition = editionId,
                section = StudySection.CHARACTERS,
                level = id,
                no = no,
                hanzi = cells[1],
            ),
            languageFolder,
        )
    }
}

private fun StudyRepository.loadSyllables(
    editionId: String,
    level: String,
    cumulative: Boolean,
    easiestFirst: Boolean,
): List<StudyRow> = loadLeveled(editionId, StudySection.SYLLABLES, level, cumulative, easiestFirst) { text, id ->
    tableRows(text, listOf("no", "syllable", "example")).map { cells ->
        val no = cells[0].toInt()
        StudyRow(
            key = "$editionId/$id/${StudySection.SYLLABLES}/$no",
            edition = editionId,
            section = StudySection.SYLLABLES,
            level = id,
            no = no,
            pinyin = cells[1],
            hanzi = cells[2],
            searchBlob = "${cells[1]} ${cells[2]} ${displayNumber(id, no)}",
        )
    }
}

private fun StudyRepository.loadHandwriting(editionId: String, languageFolder: String): List<StudyRow> {
    val path = "$editionId/handwriting/characters.csv"
    val text = bytes(path) ?: throw MissingStudyFileException(path)
    return tableRows(text, listOf("band", "no", "hanzi")).map { cells ->
        val no = cells[1].toInt()
        StudyRow(
            key = "$editionId/${StudySection.HANDWRITING}/${cells[0]}/$no",
            edition = editionId,
            section = StudySection.HANDWRITING,
            level = cells[0],
            no = no,
            hanzi = cells[2],
        ).let { withCharacterGloss(it, languageFolder) }
    }
}

private fun StudyRepository.loadHanziByGrade(editionId: String, languageFolder: String): List<StudyRow> {
    val path = "$editionId/hanzi-by-grade/hanzi.csv"
    val text = bytes(path) ?: throw MissingStudyFileException(path)
    return tableRows(text, listOf("grade", "no", "hanzi")).map { cells ->
        val no = cells[1].toInt()
        StudyRow(
            key = "$editionId/${StudySection.HANZI_BY_GRADE}/${cells[0]}/$no",
            edition = editionId,
            section = StudySection.HANZI_BY_GRADE,
            level = cells[0],
            no = no,
            hanzi = cells[2],
        ).let { withCharacterGloss(it, languageFolder) }
    }
}

private fun StudyRepository.loadUnofficialHanzi(
    editionId: String,
    level: String,
    languageFolder: String,
    cumulative: Boolean,
    easiestFirst: Boolean,
): List<StudyRow> {
    val path = "$editionId/hanzi/characters.csv"
    val text = bytes(path) ?: throw MissingStudyFileException(path)
    val wanted = levelsFor(levelIds(editionId), level, cumulative, easiestFirst).toSet()
    return tableRows(text, listOf("level", "no", "hanzi")).mapNotNull { cells ->
        if (cells[0] !in wanted) return@mapNotNull null
        val no = cells[1].toInt()
        StudyRow(
            key = "$editionId/${cells[0]}/${StudySection.UNOFFICIAL_HANZI}/$no",
            edition = editionId,
            section = StudySection.UNOFFICIAL_HANZI,
            level = cells[0],
            no = no,
            hanzi = cells[2],
        ).let { withCharacterGloss(it, languageFolder) }
    }
}

private fun StudyRepository.withCharacterGloss(row: StudyRow, languageFolder: String): StudyRow {
    val info = characterInfo()[row.hanzi]
    val translated = characterGloss(languageFolder)[row.hanzi].orEmpty()
    val gloss = translated.ifBlank { info?.gloss.orEmpty() }
    val traditional = info?.traditional.orEmpty().split(" ").filter { it.isNotBlank() && it != row.hanzi }
    val pinyin = info?.pinyin.orEmpty()
    return row.copy(
        traditional = traditional.joinToString(" "),
        pinyin = pinyin,
        gloss = gloss,
        searchBlob = listOf(row.hanzi, traditional.joinToString(" "), pinyin, gloss, displayNumber(row.level, row.no)).joinToString(" "),
    )
}

private fun StudyRepository.loadGrammar(
    editionId: String,
    level: String,
    languageFolder: String,
    cumulative: Boolean,
    easiestFirst: Boolean,
): List<StudyRow> {
    val rows = ArrayList<StudyRow>()
    for (id in levelsFor(levelIds(editionId), level, cumulative, easiestFirst)) {
        val selected = readGrammar("$editionId/$id/grammar/$languageFolder/grammar.json")
        val english = if (languageFolder == "english") selected else readGrammar("$editionId/$id/grammar/english/grammar.json")
        val englishById = english.associateBy { it.id }
        for (point in selected) {
            val fallback = englishById[point.id]
            val meaning = point.meaning.ifBlank { fallback?.meaning.orEmpty() }
            val formation = point.formation.ifBlank { fallback?.formation.orEmpty() }
            val notes = if (point.notes.any { it.isNotBlank() }) point.notes else fallback?.notes.orEmpty()
            val examples = point.examples.mapIndexed { index, example ->
                val englishExample = fallback?.examples?.getOrNull(index)
                GrammarExampleLine(
                    zh = example.zh.ifBlank { englishExample?.zh.orEmpty() },
                    pinyin = example.pinyin.ifBlank { englishExample?.pinyin.orEmpty() },
                    translation = example.translation.ifBlank { englishExample?.translation.orEmpty() },
                )
            }
            rows.add(
                StudyRow(
                    key = "$editionId/$id/${StudySection.GRAMMAR}/${point.id}",
                    edition = editionId,
                    section = StudySection.GRAMMAR,
                    level = id,
                    no = point.no,
                    hanzi = point.pattern,
                    gloss = meaning,
                    formation = formation,
                    notes = notes,
                    examples = examples,
                    related = point.related,
                    searchBlob = listOf(point.id, point.pattern, meaning, point.group, point.category).joinToString(" "),
                ),
            )
        }
    }
    return rows
}

private fun StudyRepository.readGrammar(path: String): List<GrammarDto> {
    val text = bytes(path) ?: throw MissingStudyFileException(path)
    return grammarJson.decodeFromString(text)
}

private fun tableRows(text: String, header: List<String>): List<List<String>> {
    val rows = Csv.parse(text)
    if (rows.isEmpty() || rows[0] != header) {
        throw IllegalArgumentException("Header ${rows.firstOrNull()} , expected $header")
    }
    return rows.drop(1)
}

internal fun StudyRepository.bytes(path: String): String? = source.read(path)?.decodeToString()
