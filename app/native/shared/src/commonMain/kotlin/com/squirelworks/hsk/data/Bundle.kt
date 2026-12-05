package com.squirelworks.hsk.data

data class EditionSummary(
    val id: String,
    val name: String,
    val levelCount: Int,
    val sections: List<String>,
)

data class BundleSummary(
    val editions: List<EditionSummary>,
    val languageCount: Int,
    val arabicRtl: Boolean,
    val hsk2Level2Vocabulary: Int,
)

private val sentinelPaths = listOf(
    "hsk1.0/hsk1/vocabulary/vocabulary.csv",
    "hsk1.0/hsk1/vocabulary/traditional/vocabulary.csv",
    "hsk1.0/hanzi-by-grade/hanzi.csv",
    "hsk3.0/L1/vocabulary/vocabulary.csv",
    "hsk3.0/L7-9/grammar/grammar.json",
    "hsk3.0/handwriting/characters.csv",
)

private const val HSK2_L2_VOCABULARY = "hsk2.0/L2/vocabulary/vocabulary.csv"

/** Read the bundled manifest and a few sentinel files. Fails if the copy did not happen. */
fun summarizeBundle(source: StudySource): BundleSummary {
    val manifestText = source.read("manifest.json")?.decodeToString()
        ?: error("manifest.json was not bundled")
    val manifest = ManifestParser.parse(manifestText)
    val missing = sentinelPaths.filter { source.read(it) == null }
    if (missing.isNotEmpty()) error("Missing bundled files: $missing")
    val levelTwo = source.read(HSK2_L2_VOCABULARY)
        ?: error("Missing bundled file $HSK2_L2_VOCABULARY")
    val arabic = manifest.language("ar") ?: error("Arabic is missing from the bundled manifest")
    return BundleSummary(
        editions = manifest.editions.map { edition ->
            EditionSummary(
                id = edition.id,
                name = edition.name,
                levelCount = edition.levels.size,
                sections = edition.sections,
            )
        },
        languageCount = manifest.languages.size,
        arabicRtl = arabic.direction == ScriptDirection.Rtl,
        hsk2Level2Vocabulary = csvDataRows(levelTwo),
    )
}

internal fun csvDataRows(bytes: ByteArray): Int {
    val lines = bytes.decodeToString().lineSequence().filter { it.isNotBlank() }.count()
    return (lines - 1).coerceAtLeast(0)
}
