package com.squirelworks.hsk.data

import com.squirelworks.hsk.platform.ClasspathStudySource
import com.squirelworks.hsk.settings.SettingsJson
import com.squirelworks.hsk.settings.StudySettings
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BopomofoTest {
    @Test
    fun samplesMatchTheProjectTable() {
        val samples = mapOf(
            "mā" to "ㄇㄚˉ",
            "má" to "ㄇㄚˊ",
            "mǎ" to "ㄇㄚˇ",
            "mà" to "ㄇㄚˋ",
            "ma" to "˙ㄇㄚ",
            "zhōng" to "ㄓㄨㄥˉ",
            "nǚ" to "ㄋㄩˇ",
            "lüè" to "ㄌㄩㄝˋ",
            "xué" to "ㄒㄩㄝˊ",
            "yuán" to "ㄩㄢˊ",
            "wèi" to "ㄨㄟˋ",
            "ér" to "ㄦˊ",
            "yī" to "ㄧˉ",
            "wǒ" to "ㄨㄛˇ",
            "jiǒng" to "ㄐㄩㄥˇ",
            "jūn" to "ㄐㄩㄣˉ",
            "xiān" to "ㄒㄧㄢˉ",
            "zhuōzi" to "ㄓㄨㄛˉ˙ㄗ",
            "bàba" to "ㄅㄚˋ˙ㄅㄚ",
            "wánr" to "ㄨㄢˊㄦ",
            "yánr" to "ㄧㄢˊㄦ",
            "yā" to "ㄧㄚˉ",
            "yáng" to "ㄧㄤˊ",
            "yào" to "ㄧㄠˋ",
            "yo" to "˙ㄧㄛ",
            "āiyō" to "ㄞˉㄧㄛˉ",
            "hng" to "˙ㄏㄥ",
        )
        samples.forEach { (pinyin, zhuyin) ->
            assertEquals(zhuyin, Bopomofo.convert(pinyin), pinyin)
        }
        assertEquals("mā  ㄇㄚˉ", Bopomofo.format("mā", "both"))
        assertEquals("mā", Bopomofo.format("mā", "pinyin"))
        assertEquals("ㄇㄚˉ", Bopomofo.format("mā", "bopomofo"))
    }

    @Test
    fun everyBundledPinyinConverts() {
        val source = ClasspathStudySource()
        val repository = StudyRepository(source)
        var fields = 0
        for (edition in repository.manifest.editions) {
            for (level in edition.levels) {
                for (row in repository.vocabulary(edition.id, level.id, "english")) {
                    if (row.pinyin.isBlank()) continue
                    Bopomofo.convert(row.pinyin)
                    fields++
                }
                val syllables = source.read("${edition.id}/${level.id}/syllables/syllables.csv")?.decodeToString()
                if (syllables != null) fields += convertColumn(syllables, "syllable")
                val grammar = source.read("${edition.id}/${level.id}/grammar/english/grammar.json")?.decodeToString()
                if (grammar != null) {
                    for (row in Json.parseToJsonElement(grammar).jsonArray) {
                        val examples = row.jsonObject["examples"]?.jsonArray ?: continue
                        for (example in examples) {
                            val pinyin = example.jsonObject["pinyin"]?.jsonPrimitive?.content ?: continue
                            if (pinyin.isBlank()) continue
                            Bopomofo.convert(pinyin)
                            fields++
                        }
                    }
                }
            }
        }
        assertTrue(fields > 1000, "expected bundled pinyin, checked $fields")
    }

    @Test
    fun readingSettingRoundTrips() {
        val settings = StudySettings(languageChosen = true, reading = "both")
        assertEquals("both", SettingsJson.decode(SettingsJson.encode(settings)).reading)
    }

    @Test
    fun privacyAndReferencesAreTheRepositoryFiles() {
        val source = ClasspathStudySource()
        val privacy = source.read("PRIVACY.md")!!.decodeToString()
        assertTrue(privacy.contains("brianhack@hackingcovfefe.com"))
        assertTrue(privacy.contains("INTERNET"))
        val references = source.read("references.json")!!.decodeToString()
        assertTrue(references.contains("https://www.tanos.co.uk/hsk/"))
        assertTrue(references.contains("HSK-2012.xls"))
        assertTrue(!references.contains("\"url\": \"\""))
    }

    private fun convertColumn(csv: String, column: String): Int {
        val lines = csv.lineSequence().iterator()
        if (!lines.hasNext()) return 0
        val header = lines.next().split(",")
        val index = header.indexOf(column)
        if (index < 0) return 0
        var count = 0
        for (line in lines) {
            if (line.isBlank()) continue
            val cells = splitCsv(line)
            val value = cells.getOrNull(index).orEmpty()
            if (value.isBlank()) continue
            Bopomofo.convert(value)
            count++
        }
        return count
    }

    private fun splitCsv(line: String): List<String> {
        val cells = ArrayList<String>()
        val current = StringBuilder()
        var quoted = false
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            when {
                ch == '"' && quoted && i + 1 < line.length && line[i + 1] == '"' -> {
                    current.append('"')
                    i++
                }
                ch == '"' -> quoted = !quoted
                ch == ',' && !quoted -> {
                    cells.add(current.toString())
                    current.clear()
                }
                else -> current.append(ch)
            }
            i++
        }
        cells.add(current.toString())
        return cells
    }
}
