package com.squirelworks.hsk.data

data class VocabularyEntry(
    val key: String,
    val edition: String,
    val level: String,
    val no: Int,
    val hanzi: String,
    val traditional: String,
    val pinyin: String,
    val pos: String,
    val gloss: String,
)

enum class ListFilter { All, Known, Unknown }

class MissingStudyFileException(val path: String) : IllegalStateException("Missing study file $path")

object VocabularyTable {
    const val SECTION = "vocabulary"
    const val NOT_A_LANGUAGE = "traditional"
    val HEADER = listOf("no", "hanzi", "traditional", "pinyin", "pos", "gloss")

    fun path(edition: String, level: String, languageFolder: String): String =
        "$edition/$level/$SECTION/$languageFolder/vocabulary.csv"

    fun key(edition: String, level: String, no: Int): String = "$edition/$level/$SECTION/$no"

    fun parse(text: String, edition: String, level: String): List<VocabularyEntry> {
        val rows = Csv.parse(text)
        if (rows.isEmpty()) throw IllegalArgumentException("Empty vocabulary file for $level")
        if (rows[0] != HEADER) {
            throw IllegalArgumentException("Header ${rows[0]} , expected $HEADER")
        }
        return rows.drop(1).mapIndexed { index, row ->
            if (row.size != HEADER.size) {
                throw IllegalArgumentException("$level row ${index + 2} has ${row.size} columns")
            }
            val no = row[0].toIntOrNull()
                ?: throw IllegalArgumentException("$level row ${index + 2} has no number ${row[0]}")
            val expected = index + 1
            if (no != expected) {
                throw IllegalArgumentException("$level number $no is out of sequence at position $expected")
            }
            if (row[1].isBlank() || row[3].isBlank() || row[5].isBlank()) {
                throw IllegalArgumentException("$level row $no is missing hanzi, pinyin, or gloss")
            }
            VocabularyEntry(
                key = key(edition, level, no),
                edition = edition,
                level = level,
                no = no,
                hanzi = row[1],
                traditional = row[2],
                pinyin = row[3],
                pos = row[4],
                gloss = row[5],
            )
        }
    }
}

/** Chosen level first, then easier levels. [easiestFirst] reverses that. File numbers are not rewritten. */
fun levelsFor(
    levelIds: List<String>,
    chosen: String,
    cumulative: Boolean,
    easiestFirst: Boolean,
): List<String> {
    val index = levelIds.indexOf(chosen)
    if (index < 0) throw IllegalArgumentException("Unknown level $chosen")
    if (!cumulative) return listOf(chosen)
    val included = levelIds.take(index + 1)
    return if (easiestFirst) included else included.asReversed()
}

fun displayNumber(level: String, no: Int): String = "$level · $no"

fun filterVocabulary(
    entries: List<VocabularyEntry>,
    filter: ListFilter,
    knownKeys: Set<String>,
    query: String,
): List<VocabularyEntry> {
    val marked = when (filter) {
        ListFilter.All -> entries
        ListFilter.Known -> entries.filter { it.key in knownKeys }
        ListFilter.Unknown -> entries.filter { it.key !in knownKeys }
    }
    val needle = query.trim()
    if (needle.isEmpty()) return marked
    val folded = foldTones(needle.lowercase())
    return marked.filter { entry ->
        entry.hanzi.contains(needle, ignoreCase = true) ||
            entry.traditional.contains(needle, ignoreCase = true) ||
            entry.gloss.contains(needle, ignoreCase = true) ||
            entry.pos.contains(needle, ignoreCase = true) ||
            foldTones(entry.pinyin.lowercase()).contains(folded) ||
            displayNumber(entry.level, entry.no).contains(needle, ignoreCase = true)
    }
}

private val toneFold = mapOf(
    'ā' to 'a', 'á' to 'a', 'ǎ' to 'a', 'à' to 'a',
    'ē' to 'e', 'é' to 'e', 'ě' to 'e', 'è' to 'e',
    'ī' to 'i', 'í' to 'i', 'ǐ' to 'i', 'ì' to 'i',
    'ō' to 'o', 'ó' to 'o', 'ǒ' to 'o', 'ò' to 'o',
    'ū' to 'u', 'ú' to 'u', 'ǔ' to 'u', 'ù' to 'u',
    'ǖ' to 'u', 'ǘ' to 'u', 'ǚ' to 'u', 'ǜ' to 'u', 'ü' to 'u',
    'ń' to 'n', 'ň' to 'n', 'ǹ' to 'n',
)

internal fun foldTones(text: String): String = buildString(text.length) {
    for (ch in text) append(toneFold[ch] ?: ch)
}

class StudyRepository(source: StudySource) {
    internal val source = source
    val manifest: StudyManifest = ManifestParser.parse(
        source.read("manifest.json")?.decodeToString()
            ?: throw MissingStudyFileException("manifest.json"),
    )
    private val cache = HashMap<String, List<VocabularyEntry>>()
    private var characterInfoCache: Map<String, HanziInfo>? = null
    private val characterGlossCache = HashMap<String, Map<String, String>>()

    fun edition(id: String): ManifestEdition =
        manifest.edition(id) ?: throw IllegalArgumentException("Unknown edition $id")

    fun levelIds(editionId: String): List<String> = edition(editionId).levels.map { it.id }

    fun levelLabel(editionId: String, levelId: String): String =
        edition(editionId).levels.firstOrNull { it.id == levelId }?.label ?: levelId

    fun vocabularyCount(editionId: String, levelId: String): Int =
        edition(editionId).levels.firstOrNull { it.id == levelId }?.sections?.get(VocabularyTable.SECTION) ?: 0

    fun languageFolder(code: String): String {
        val language = manifest.language(code) ?: throw IllegalArgumentException("Unknown language $code")
        if (language.folder == VocabularyTable.NOT_A_LANGUAGE) {
            throw IllegalArgumentException("traditional is not a gloss language")
        }
        return language.folder
    }

    fun languagesForPicker(): List<ManifestLanguage> =
        manifest.languages
            .filter { it.complete && it.folder != VocabularyTable.NOT_A_LANGUAGE }
            .sortedBy { it.name.lowercase() }

    fun uncertainExplanation(entry: VocabularyEntry, languageFolder: String): String? =
        manifest.uncertainGlosses.firstOrNull {
            it.applies(entry.edition, entry.level, entry.no, entry.hanzi, VocabularyTable.SECTION, languageFolder)
        }?.explanation

    fun characterInfo(): Map<String, HanziInfo> {
        characterInfoCache?.let { return it }
        val text = source.read("hanzi/hanzi-info.csv")?.decodeToString()
            ?: throw MissingStudyFileException("hanzi/hanzi-info.csv")
        return HanziTable.info(text).also { characterInfoCache = it }
    }

    fun characterGloss(folder: String): Map<String, String> {
        characterGlossCache[folder]?.let { return it }
        val text = source.read("hanzi/$folder/gloss.csv")?.decodeToString() ?: return emptyMap()
        return HanziTable.glosses(text).also { characterGlossCache[folder] = it }
    }

    fun vocabulary(editionId: String, level: String, languageFolder: String): List<VocabularyEntry> {
        if (languageFolder == VocabularyTable.NOT_A_LANGUAGE) {
            throw IllegalArgumentException("traditional is not a gloss language")
        }
        val cacheKey = "$editionId|$level|$languageFolder"
        synchronized(cache) {
            cache[cacheKey]?.let { return it }
        }
        val path = VocabularyTable.path(editionId, level, languageFolder)
        val text = source.read(path)?.decodeToString() ?: throw MissingStudyFileException(path)
        val rows = VocabularyTable.parse(text, editionId, level)
        synchronized(cache) { cache[cacheKey] = rows }
        return rows
    }

    fun page(
        editionId: String,
        level: String,
        languageFolder: String,
        cumulative: Boolean,
        easiestFirst: Boolean,
    ): List<VocabularyEntry> {
        val ordered = ArrayList<VocabularyEntry>()
        for (id in levelsFor(levelIds(editionId), level, cumulative, easiestFirst)) {
            ordered.addAll(vocabulary(editionId, id, languageFolder))
        }
        return ordered
    }
}
