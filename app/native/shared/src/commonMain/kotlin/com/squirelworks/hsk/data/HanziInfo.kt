package com.squirelworks.hsk.data

data class HanziInfo(
    val pinyin: String,
    val traditional: String,
    val gloss: String,
)

internal object HanziTable {
    private val infoHeader = listOf("hanzi", "pinyin", "traditional", "gloss")
    private val glossHeader = listOf("hanzi", "gloss")

    fun info(text: String): Map<String, HanziInfo> {
        val rows = Csv.parse(text)
        if (rows.isEmpty() || rows[0] != infoHeader) {
            throw IllegalArgumentException("hanzi-info header ${rows.firstOrNull()}")
        }
        return rows.drop(1).associate { row ->
            row[0] to HanziInfo(row[1], row[2], row[3])
        }
    }

    fun glosses(text: String): Map<String, String> {
        val rows = Csv.parse(text)
        if (rows.isEmpty() || rows[0] != glossHeader) {
            throw IllegalArgumentException("hanzi gloss header ${rows.firstOrNull()}")
        }
        return rows.drop(1).associate { row -> row[0] to row[1] }
    }
}
