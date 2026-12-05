package com.squirelworks.hsk.data

import com.squirelworks.hsk.platform.ClasspathStudySource
import com.squirelworks.hsk.platform.FileSettingsStore
import com.squirelworks.hsk.settings.MemorySettingsStore
import com.squirelworks.hsk.settings.SettingsJson
import com.squirelworks.hsk.settings.StudySettings
import com.squirelworks.hsk.ui.StudyAppModel
import com.squirelworks.hsk.ui.withLocale
import androidx.compose.ui.text.TextStyle
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

class VocabularyParseTest {
    @Test
    fun parsesLanguageFileAndBuildsEditionKeys() {
        val rows = VocabularyTable.parse(FIXTURE_EN, "hsk3.0", "L1")
        assertEquals(listOf("no", "hanzi", "traditional", "pinyin", "pos", "gloss"), VocabularyTable.HEADER)
        assertEquals(2, rows.size)
        assertEquals("hsk3.0/L1/vocabulary/1", rows[0].key)
        assertEquals("爱", rows[0].hanzi)
        assertEquals("愛", rows[0].traditional)
        assertEquals("ài", rows[0].pinyin)
        assertEquals("V", rows[0].pos)
        assertEquals("to love, to like", rows[0].gloss)
        assertEquals(listOf(1, 2), rows.map { it.no })
    }

    @Test
    fun languageFolderChangesTheGlossOnly() {
        val source = MapSource(
            mapOf(
                "manifest.json" to MINI_MANIFEST.encodeToByteArray(),
                "hsk3.0/L1/vocabulary/english/vocabulary.csv" to FIXTURE_EN.encodeToByteArray(),
                "hsk3.0/L1/vocabulary/japanese/vocabulary.csv" to FIXTURE_JA.encodeToByteArray(),
                "hsk3.0/L2/vocabulary/english/vocabulary.csv" to FIXTURE_L2.encodeToByteArray(),
            ),
        )
        val repository = StudyRepository(source)
        assertEquals("english", repository.languageFolder("en"))
        val english = repository.vocabulary("hsk3.0", "L1", repository.languageFolder("en"))
        val japanese = repository.vocabulary("hsk3.0", "L1", "japanese")
        assertEquals(english.map { it.key }, japanese.map { it.key })
        assertEquals("to love, to like", english[0].gloss)
        assertEquals("愛する", japanese[0].gloss)
    }

    @Test
    fun badHeaderAndBrokenSequenceFail() {
        assertFailsWith<IllegalArgumentException> {
            VocabularyTable.parse("no,hanzi\n1,爱\n", "hsk3.0", "L1")
        }
        val skipped = """
            no,hanzi,traditional,pinyin,pos,gloss
            1,爱,愛,ài,V,love
            3,八,八,bā,Num,eight
        """.trimIndent()
        assertFailsWith<IllegalArgumentException> { VocabularyTable.parse(skipped, "hsk3.0", "L1") }
    }

    @Test
    fun missingFileFails() {
        val source = MapSource(mapOf("manifest.json" to MINI_MANIFEST.encodeToByteArray()))
        val repository = StudyRepository(source)
        val error = assertFailsWith<IllegalStateException> { repository.vocabulary("hsk3.0", "L1", "english") }
        assertTrue(error.message!!.contains("hsk3.0/L1/vocabulary/english/vocabulary.csv"))
    }

    @Test
    fun realL1EnglishFileMatchesTheManifest() {
        val repository = StudyRepository(ClasspathStudySource())
        val rows = repository.vocabulary("hsk3.0", "L1", "english")
        assertEquals(500, rows.size)
        assertEquals(500, repository.vocabularyCount("hsk3.0", "L1"))
        assertEquals("hsk3.0/L1/vocabulary/1", rows.first().key)
        assertEquals("爱", rows.first().hanzi)
        assertEquals("愛", rows.first().traditional)
        assertTrue(rows.first().pinyin.isNotBlank())
        assertTrue(rows.first().gloss.isNotBlank())
        assertEquals((1..500).toList(), rows.map { it.no })
        assertEquals(listOf("L1", "L2", "L3", "L4", "L5", "L6", "L7-9"), repository.levelIds("hsk3.0"))
    }
}

class OrderingTest {
    private val levels = listOf("L1", "L2", "L3", "L4", "L5", "L6", "L7-9")

    @Test
    fun cumulativeKeepsFileNumbersAndOrdersChosenLevelFirst() {
        assertEquals(listOf("L3", "L2", "L1"), levelsFor(levels, "L3", cumulative = true, easiestFirst = false))
        assertEquals(listOf("L1", "L2", "L3"), levelsFor(levels, "L3", cumulative = true, easiestFirst = true))
        assertEquals(listOf("L1"), levelsFor(levels, "L1", cumulative = true, easiestFirst = false))
        assertEquals(levels, levelsFor(levels, "L7-9", cumulative = true, easiestFirst = true))
        assertEquals(listOf("L4"), levelsFor(levels, "L4", cumulative = false, easiestFirst = true))
        assertEquals("L3 · 12", displayNumber("L3", 12))
    }

    @Test
    fun filtersAndSearchDoNotRenumber() {
        val rows = listOf(
            entry("L1", 1, "爱", "ài", "love"),
            entry("L2", 1, "安静", "ānjìng", "quiet"),
        )
        val known = filterVocabulary(rows, ListFilter.Known, setOf("hsk3.0/L2/vocabulary/1"), "")
        assertEquals(listOf(1), known.map { it.no })
        assertEquals("L2", known.single().level)
        val found = filterVocabulary(rows, ListFilter.All, emptySet(), "anjing")
        assertEquals("安静", found.single().hanzi)
        assertEquals("L2 · 1", displayNumber(found.single().level, found.single().no))
    }

    @Test
    fun pageUnionsEasierLevelsInFileOrder() {
        val source = MapSource(
            mapOf(
                "manifest.json" to MINI_MANIFEST.encodeToByteArray(),
                "hsk3.0/L1/vocabulary/english/vocabulary.csv" to FIXTURE_EN.encodeToByteArray(),
                "hsk3.0/L2/vocabulary/english/vocabulary.csv" to FIXTURE_L2.encodeToByteArray(),
            ),
        )
        val page = StudyRepository(source).page("hsk3.0", "L2", "english", cumulative = true, easiestFirst = false)
        assertEquals(listOf("L2", "L2", "L1", "L1"), page.map { it.level })
        assertEquals(listOf(1, 2, 1, 2), page.map { it.no })
    }
}

class SettingsTest {
    @Test
    fun withKnownAndLanguageChange() {
        val start = StudySettings(languageCode = "en", knownKeys = setOf("hsk3.0/L1/vocabulary/1"))
        val marked = start.withKnown("hsk2.0/L1/vocabulary/1", true)
        assertEquals(setOf("hsk3.0/L1/vocabulary/1", "hsk2.0/L1/vocabulary/1"), marked.knownKeys)
        val unknown = marked.withKnown("hsk3.0/L1/vocabulary/1", false)
        assertFalse("hsk3.0/L1/vocabulary/1" in unknown.knownKeys)
        val switched = unknown.copy(languageCode = "ja", languageChosen = true)
        assertEquals(unknown.knownKeys, switched.knownKeys)
        assertEquals(emptySet<String>(), switched.clearedMarks().knownKeys)
    }

    @Test
    fun encodeDecodeRoundTrip() {
        val settings = StudySettings(
            languageChosen = true,
            languageCode = "ar",
            cumulative = true,
            easiestFirst = true,
            knownKeys = setOf("hsk3.0/L7-9/vocabulary/12", "hsk3.0/L1/vocabulary/1"),
        )
        val decoded = SettingsJson.decode(SettingsJson.encode(settings))
        assertEquals(settings, decoded)
    }

    @Test
    fun fileStoreSurvivesANewStore() {
        val file = File.createTempFile("hsk-settings", ".json")
        file.deleteOnExit()
        val first = FileSettingsStore(file)
        first.save(StudySettings(languageChosen = true, knownKeys = setOf("hsk3.0/L1/vocabulary/4")))
        val second = FileSettingsStore(file)
        assertEquals(setOf("hsk3.0/L1/vocabulary/4"), second.load().knownKeys)
        assertTrue(second.load().languageChosen)
    }

    @Test
    fun modelKeepsMarksWhenTheLanguageChanges() = runBlocking {
        val source = MapSource(
            mapOf(
                "manifest.json" to MINI_MANIFEST.encodeToByteArray(),
                "hsk3.0/L1/vocabulary/english/vocabulary.csv" to FIXTURE_EN.encodeToByteArray(),
                "hsk3.0/L1/vocabulary/japanese/vocabulary.csv" to FIXTURE_JA.encodeToByteArray(),
                "hsk3.0/L2/vocabulary/english/vocabulary.csv" to FIXTURE_L2.encodeToByteArray(),
            ),
        )
        val store = MemorySettingsStore(StudySettings(languageChosen = true, languageCode = "en"))
        val model = StudyAppModel(StudyRepository(source), store)
        model.ensurePage("L2")
        model.setCumulative(true)
        model.ensurePage("L2")
        model.mark("hsk3.0/L1/vocabulary/1", true)
        model.query = "love"
        model.listFilter = ListFilter.All
        model.openCards()
        assertEquals(listOf("hsk3.0/L1/vocabulary/1"), model.deck.map { it.key })
        model.chooseLanguage("ja")
        assertEquals(setOf("hsk3.0/L1/vocabulary/1"), model.settings.knownKeys)
        assertEquals(setOf("hsk3.0/L1/vocabulary/1"), store.load().knownKeys)
        model.clearMarks()
        assertTrue(store.load().knownKeys.isEmpty())
    }
}

class EditionSearchTest {
    @Test
    fun traditionalPinyinAndGlossSearchRespectTheKnownFilter() {
        val rows = listOf(
            entry("L1", 1, "爱", "ài", "love").copy(traditional = "愛"),
            entry("L1", 2, "八", "bā", "eight"),
        )
        assertEquals("爱", filterVocabulary(rows, ListFilter.All, emptySet(), "愛").single().hanzi)
        assertEquals("爱", filterVocabulary(rows, ListFilter.All, emptySet(), "ai").single().hanzi)
        assertEquals("爱", filterVocabulary(rows, ListFilter.All, emptySet(), "lov").single().hanzi)
        assertTrue(filterVocabulary(rows, ListFilter.Known, setOf("hsk3.0/L1/vocabulary/2"), "爱").isEmpty())
        assertTrue(filterVocabulary(rows, ListFilter.All, emptySet(), "no-such-gloss").isEmpty())
    }

    @Test
    fun duplicateHeadwordsStaySeparateAndMarksDoNotCrossEditions() {
        val repository = StudyRepository(ClasspathStudySource())
        val dui = repository.vocabulary("hsk2.0", "L2", "english").filter { it.hanzi == "对" }
        assertEquals(listOf(24, 25), dui.map { it.no })
        assertEquals(
            listOf("hsk2.0/L2/vocabulary/24", "hsk2.0/L2/vocabulary/25"),
            dui.map { it.key },
        )
        val level3 = repository.vocabulary("hsk2.0", "L3", "english")
        assertEquals(2, level3.count { it.hanzi == "花" })
        assertEquals(2, level3.count { it.hanzi == "只" })
        val marked = StudySettings().withKnown("hsk3.0/L1/vocabulary/1", true)
        assertFalse("hsk1.0/hsk1/vocabulary/1" in marked.knownKeys)
        assertFalse("hsk2.0/L1/vocabulary/1" in marked.knownKeys)
        val picker = repository.languagesForPicker()
        assertEquals(14, picker.size)
        assertTrue(picker.none { it.folder == "traditional" })
        assertFailsWith<IllegalArgumentException> {
            repository.vocabulary("hsk1.0", "hsk1", "traditional")
        }
        assertEquals(listOf("hsk3", "hsk2", "hsk1"), levelsFor(listOf("hsk1", "hsk2", "hsk3", "hsk4"), "hsk3", true, false))
    }

    @Test
    fun luoGlossStaysUncertainExceptInKorean() {
        val repository = StudyRepository(ClasspathStudySource())
        val english = repository.vocabulary("hsk3.0", "L7-9", "english").first { it.no == 2751 }
        val korean = repository.vocabulary("hsk3.0", "L7-9", "korean").first { it.no == 2751 }
        assertEquals("罗", english.hanzi)
        assertTrue(english.gloss.contains("[?]"))
        assertEquals(
            "This gloss is uncertain. It is shown as written and is not replaced. Korean is the exception.",
            repository.uncertainExplanation(english, "english"),
        )
        assertEquals(null, repository.uncertainExplanation(korean, "korean"))
        assertFalse(korean.gloss.startsWith("[?]"))
    }

    @Test
    fun switchingEditionKeepsMarks() = runBlocking {
        val source = MapSource(
            mapOf(
                "manifest.json" to MINI_MANIFEST.encodeToByteArray(),
                "hsk3.0/L1/vocabulary/english/vocabulary.csv" to FIXTURE_EN.encodeToByteArray(),
                "hsk3.0/L1/vocabulary/japanese/vocabulary.csv" to FIXTURE_JA.encodeToByteArray(),
                "hsk3.0/L2/vocabulary/english/vocabulary.csv" to FIXTURE_L2.encodeToByteArray(),
            ),
        )
        val store = MemorySettingsStore(StudySettings(languageChosen = true, languageCode = "en"))
        val model = StudyAppModel(StudyRepository(source), store)
        model.mark("hsk3.0/L1/vocabulary/1", true)
        model.setEdition("hsk1.0")
        assertEquals("hsk1.0", store.load().editionId)
        assertEquals(setOf("hsk3.0/L1/vocabulary/1"), store.load().knownKeys)
    }
}

class LocaleStyleTest {
    @Test
    fun chineseRunsCarryALocale() {
        val simplified = TextStyle().withLocale("zh-Hans")
        val traditional = TextStyle().withLocale("zh-Hant")
        val gloss = TextStyle().withLocale("ja")
        assertEquals("zh-Hans", simplified.localeList!![0].toLanguageTag())
        assertEquals("zh-Hant", traditional.localeList!![0].toLanguageTag())
        assertEquals("ja", gloss.localeList!![0].toLanguageTag())
        for (tag in listOf("ar", "hi", "ru", "kk", "mn", "el", "ko")) {
            assertEquals(tag, TextStyle().withLocale(tag).localeList!![0].toLanguageTag())
        }
    }
}

private fun entry(level: String, no: Int, hanzi: String, pinyin: String, gloss: String) = VocabularyEntry(
    key = "hsk3.0/$level/vocabulary/$no",
    edition = "hsk3.0",
    level = level,
    no = no,
    hanzi = hanzi,
    traditional = hanzi,
    pinyin = pinyin,
    pos = "V",
    gloss = gloss,
)

private class MapSource(private val files: Map<String, ByteArray>) : StudySource {
    override fun read(path: String): ByteArray? = files[path]
}

private const val FIXTURE_EN = """
no,hanzi,traditional,pinyin,pos,gloss
1,爱,愛,ài,V,"to love, to like"
2,八,八,bā,Num,eight
"""

private const val FIXTURE_JA = """
no,hanzi,traditional,pinyin,pos,gloss
1,爱,愛,ài,V,愛する
2,八,八,bā,Num,八
"""

private const val FIXTURE_L2 = """
no,hanzi,traditional,pinyin,pos,gloss
1,安静,安靜,ānjìng,Adj,quiet
2,班,班,bān,N,class
"""

private const val MINI_MANIFEST = """
{
  "schema_version": 1,
  "languages": [
    {"code": "en", "folder": "english", "name": "English", "native_name": "English", "direction": "ltr", "complete": true},
    {"code": "ja", "folder": "japanese", "name": "Japanese", "native_name": "日本語", "direction": "ltr", "complete": true}
  ],
  "editions": [
    {
      "id": "hsk1.0",
      "name": "HSK 1.0",
      "sections": ["vocabulary"],
      "levels": [
        {"id": "hsk1", "label": "Basic", "sections": {"vocabulary": 1}}
      ]
    },
    {
      "id": "hsk3.0",
      "name": "HSK 3.0",
      "sections": ["vocabulary"],
      "levels": [
        {"id": "L1", "label": "1", "sections": {"vocabulary": 2}},
        {"id": "L2", "label": "2", "sections": {"vocabulary": 2}}
      ]
    }
  ]
}
"""
