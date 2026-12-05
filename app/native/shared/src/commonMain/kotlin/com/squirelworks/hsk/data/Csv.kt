package com.squirelworks.hsk.data

/** CSV reader that keeps quoted commas inside a field and drops a leading UTF-8 BOM. */
internal object Csv {
    fun parse(text: String): List<List<String>> {
        val src = if (text.startsWith("\uFEFF")) text.substring(1) else text
        val rows = ArrayList<List<String>>()
        val row = ArrayList<String>()
        val field = StringBuilder()
        var quoted = false
        var i = 0

        fun endField() {
            row.add(field.toString())
            field.clear()
        }

        fun endRow() {
            endField()
            val blankLine = row.size == 1 && row[0].isEmpty()
            if (!blankLine) rows.add(row.toList())
            row.clear()
        }

        while (i < src.length) {
            val c = src[i]
            if (quoted) {
                if (c == '"') {
                    if (i + 1 < src.length && src[i + 1] == '"') {
                        field.append('"')
                        i += 2
                    } else {
                        quoted = false
                        i++
                    }
                } else {
                    field.append(c)
                    i++
                }
            } else {
                when (c) {
                    '"' -> {
                        if (field.isEmpty()) quoted = true else field.append(c)
                        i++
                    }
                    ',' -> {
                        endField()
                        i++
                    }
                    '\n' -> {
                        endRow()
                        i++
                    }
                    '\r' -> {
                        endRow()
                        i++
                        if (i < src.length && src[i] == '\n') i++
                    }
                    else -> {
                        field.append(c)
                        i++
                    }
                }
            }
        }
        if (quoted) error("CSV has an unclosed quote")
        if (field.isNotEmpty() || row.isNotEmpty()) endRow()
        return rows
    }
}
