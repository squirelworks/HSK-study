package com.squirelworks.hsk.data

import com.squirelworks.hsk.platform.ClasspathStudySource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SectionTest {
    private val repository = StudyRepository(ClasspathStudySource())

    @Test
    fun grammarIsOnlyOnHsk30AndFallsBackToEnglish() {
        assertEquals(
            listOf(StudySection.VOCABULARY),
            StudySection.offeredOnLevel("hsk1.0"),
        )
        assertFalse(StudySection.GRAMMAR in StudySection.offeredOnLevel("hsk2.0"))
        assertTrue(StudySection.GRAMMAR in StudySection.offeredOnLevel("hsk3.0"))
        val blank = """[{"id":"hsk1-001","no":1,"pattern":"上","meaning":"","formation":"","notes":[],"examples":[{"zh":"书在桌子上。","pinyin":"Shū.","translation":""}],"related":["hsk1-016"]}]"""
        val english = """[{"id":"hsk1-001","no":1,"pattern":"上","meaning":"Place words.","formation":"Noun + 上","notes":["Follows the noun."],"examples":[{"zh":"书在桌子上。","pinyin":"Shū.","translation":"The book is on the table."}],"related":["hsk1-016"]}]"""
        val source = MapSectionSource(
            mapOf(
                "manifest.json" to MINI.encodeToByteArray(),
                "hsk3.0/L1/grammar/japanese/grammar.json" to blank.encodeToByteArray(),
                "hsk3.0/L1/grammar/english/grammar.json" to english.encodeToByteArray(),
                "hsk3.0/L2/grammar/english/grammar.json" to "[]".encodeToByteArray(),
            ),
        )
        val rows = StudyRepository(source).sectionRows("hsk3.0", StudySection.GRAMMAR, "L1", "japanese", false, false)
        assertEquals("hsk3.0/L1/grammar/hsk1-001", rows.single().key)
        assertEquals("Place words.", rows.single().gloss)
        assertEquals("The book is on the table.", rows.single().examples.single().translation)
        assertEquals(listOf("hsk1-016"), rows.single().related)
    }

    @Test
    fun publishedCountsAndSeparateKeys() {
        assertEquals(300, repository.sectionRows("hsk3.0", StudySection.CHARACTERS, "L1", "english", false, false).size)
        assertEquals(269, repository.sectionRows("hsk3.0", StudySection.SYLLABLES, "L1", "english", false, false).size)
        val handwriting = repository.sectionRows("hsk3.0", StudySection.HANDWRITING, "handwriting", "english", false, false)
        assertEquals(1200, handwriting.size)
        assertEquals(300, filterRows(handwriting, ListFilter.All, emptySet(), "", band = "初等").size)
        assertEquals(5568, repository.sectionRows("hsk1.0", StudySection.HANZI_BY_GRADE, "grades", "english", false, false).size)
        val grammar = repository.sectionRows("hsk3.0", StudySection.GRAMMAR, "L7-9", "english", true, true)
        assertEquals(572, grammar.size)
        assertEquals(48, grammar.count { it.level == "L1" })
        val character = repository.sectionRows("hsk3.0", StudySection.CHARACTERS, "L1", "english", false, false).first()
        val word = repository.vocabulary("hsk3.0", "L1", "english").first()
        assertFalse(character.key == word.key)
        val marked = setOf(word.key)
        assertFalse(character.key in marked)
    }

    @Test
    fun unofficialHanziMatchesTheDerivedFile() {
        val rows = repository.sectionRows("hsk2.0", StudySection.UNOFFICIAL_HANZI, "L6", "english", true, true)
        assertEquals(listOf(174, 173, 270, 447, 621, 978), listOf("L1", "L2", "L3", "L4", "L5", "L6").map { level ->
            rows.count { it.level == level }
        })
        assertEquals(2663, rows.size)
        assertTrue(rows.all { it.key.contains("/unofficial-hanzi/") })
        val love = rows.first { it.hanzi == "爱" }
        assertTrue(love.pinyin.split(" ").first() == "ài")
        assertEquals("愛", love.traditional)
        assertTrue(love.gloss.contains("love"))
        assertTrue(filterRows(rows, ListFilter.All, emptySet(), "gauze").isEmpty())
        assertTrue(filterRows(rows, ListFilter.All, emptySet(), "love").any { it.hanzi == "爱" })
        assertTrue(filterRows(rows, ListFilter.All, emptySet(), "ai").any { it.hanzi == "爱" })
    }
}

private class MapSectionSource(private val files: Map<String, ByteArray>) : StudySource {
    override fun read(path: String): ByteArray? = files[path]
}

private const val MINI = """
{"schema_version":1,"languages":[{"code":"en","folder":"english","name":"English","native_name":"English","direction":"ltr","complete":true},{"code":"ja","folder":"japanese","name":"Japanese","native_name":"日本語","direction":"ltr","complete":true}],"editions":[{"id":"hsk3.0","name":"HSK 3.0","sections":["grammar"],"levels":[{"id":"L1","label":"1","sections":{"grammar":1}},{"id":"L2","label":"2","sections":{"grammar":0}}]}]}
"""
