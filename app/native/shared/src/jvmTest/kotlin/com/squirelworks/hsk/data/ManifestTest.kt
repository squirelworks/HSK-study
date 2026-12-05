package com.squirelworks.hsk.data

import com.squirelworks.hsk.platform.ClasspathStudySource
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ManifestTest {
    @Test
    fun fixtureReadsEditionsDirectionAndTraditionalNote() {
        val manifest = ManifestParser.parse(resource("fixtures/mini/manifest.json"))
        assertEquals(1, manifest.schemaVersion)
        assertEquals(listOf("hsk1.0", "hsk2.0"), manifest.editions.map { it.id })
        assertEquals(ScriptDirection.Ltr, manifest.language("en")!!.direction)
        assertEquals(ScriptDirection.Rtl, manifest.language("ar")!!.direction)
        assertEquals("traditional", manifest.edition("hsk1.0")!!.notALanguage!!.folder)
        assertNull(manifest.edition("hsk2.0")!!.notALanguage)
        assertEquals(2, manifest.edition("hsk2.0")!!.levels.single().sections["vocabulary"])
        assertTrue(manifest.languages.none { it.folder == "traditional" })
    }

    @Test
    fun unknownDirectionFails() {
        val json = """
            {"schema_version":1,"languages":[
              {"code":"ar","folder":"arabic","name":"Arabic","native_name":"العربية","direction":"sideways"}
            ],"editions":[]}
        """.trimIndent()
        assertFailsWith<IllegalStateException> { ManifestParser.parse(json) }
    }
}

class BundleTest {
    @Test
    fun summaryCountsLevelTwoRowsFromTheSource() {
        val csv = "no,hanzi,traditional,pinyin,pos\n1,对,對,duì,\n2,对,對,duì,\n"
        val source = MapStudySource(fixtureFiles(csv.encodeToByteArray()))
        val summary = summarizeBundle(source)
        assertEquals(2, summary.hsk2Level2Vocabulary)
        assertEquals(2, summary.languageCount)
        assertTrue(summary.arabicRtl)
        assertEquals(listOf("HSK 1.0", "HSK 2.0"), summary.editions.map { it.name })
    }

    @Test
    fun missingSentinelFails() {
        val source = MapStudySource(
            mapOf("manifest.json" to resource("fixtures/mini/manifest.json").encodeToByteArray()),
        )
        assertFailsWith<IllegalStateException> { summarizeBundle(source) }
    }

    @Test
    fun absentPathReadsAsNull() {
        val source = MapStudySource(emptyMap())
        assertNull(source.read("hsk2.0/L2/vocabulary/vocabulary.csv"))
    }
}

class BundledDataTest {
    @Test
    fun copiedStudyDataMatchesTheRepositoryManifest() {
        val source = ClasspathStudySource()
        val text = source.read("manifest.json")?.decodeToString()
        assertNotNull(text)
        val manifest = ManifestParser.parse(text)
        assertEquals(listOf("hsk1.0", "hsk2.0", "hsk3.0"), manifest.editions.map { it.id })
        assertEquals(14, manifest.languages.size)
        assertTrue(manifest.languages.none { it.folder == "traditional" })
        assertEquals(ScriptDirection.Rtl, manifest.language("ar")!!.direction)
        assertEquals("traditional", manifest.edition("hsk1.0")!!.notALanguage!!.folder)
        assertNull(manifest.edition("hsk2.0")!!.notALanguage)
        assertEquals(
            listOf("vocabulary", "characters", "syllables", "grammar", "handwriting"),
            manifest.edition("hsk3.0")!!.sections,
        )
        assertEquals(152, manifest.edition("hsk2.0")!!.levels.first { it.id == "L2" }.sections["vocabulary"])
        assertEquals(302, manifest.edition("hsk2.0")!!.levels.first { it.id == "L3" }.sections["vocabulary"])

        val summary = summarizeBundle(source)
        assertEquals(152, summary.hsk2Level2Vocabulary)
        assertEquals(3, summary.editions.size)
        assertTrue(summary.arabicRtl)
        assertNotNull(source.read("hsk1.0/hanzi-by-grade/hanzi.csv"))
        assertNotNull(source.read("hsk3.0/handwriting/characters.csv"))
        assertNotNull(source.read("hsk3.0/manifest.json"))
    }
}

class AndroidShellTest {
    @Test
    fun manifestDoesNotRequestInternet() {
        val text = File("android/src/main/AndroidManifest.xml").readText()
        assertFalse(text.contains("INTERNET"))
        assertFalse(text.contains("uses-permission"))
    }
}

private class MapStudySource(private val files: Map<String, ByteArray>) : StudySource {
    override fun read(path: String): ByteArray? = files[path]
}

private fun resource(path: String): String =
    checkNotNull(object {}.javaClass.classLoader.getResourceAsStream(path)) { "Missing test resource $path" }
        .bufferedReader()
        .readText()

private fun fixtureFiles(levelTwo: ByteArray): Map<String, ByteArray> {
    val present = ByteArray(1)
    return mapOf(
        "manifest.json" to resource("fixtures/mini/manifest.json").encodeToByteArray(),
        "hsk2.0/L2/vocabulary/vocabulary.csv" to levelTwo,
        "hsk1.0/hsk1/vocabulary/vocabulary.csv" to present,
        "hsk1.0/hsk1/vocabulary/traditional/vocabulary.csv" to present,
        "hsk1.0/hanzi-by-grade/hanzi.csv" to present,
        "hsk3.0/L1/vocabulary/vocabulary.csv" to present,
        "hsk3.0/L7-9/grammar/grammar.json" to present,
        "hsk3.0/handwriting/characters.csv" to present,
    )
}
