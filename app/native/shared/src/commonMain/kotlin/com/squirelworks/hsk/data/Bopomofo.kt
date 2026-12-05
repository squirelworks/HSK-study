package com.squirelworks.hsk.data

/** Tone-marked Hanyu Pinyin to Bopomofo. Same rules as tools/bopomofo.py. */
object Bopomofo {
    private val initials = listOf(
        "zh", "ch", "sh", "b", "p", "m", "f", "d", "t", "n", "l",
        "g", "k", "h", "j", "q", "x", "r", "z", "c", "s",
    )
    private val initialZh = mapOf(
        "b" to "ㄅ", "p" to "ㄆ", "m" to "ㄇ", "f" to "ㄈ",
        "d" to "ㄉ", "t" to "ㄊ", "n" to "ㄋ", "l" to "ㄌ",
        "g" to "ㄍ", "k" to "ㄎ", "h" to "ㄏ",
        "j" to "ㄐ", "q" to "ㄑ", "x" to "ㄒ",
        "zh" to "ㄓ", "ch" to "ㄔ", "sh" to "ㄕ", "r" to "ㄖ",
        "z" to "ㄗ", "c" to "ㄘ", "s" to "ㄙ",
    )
    private val finals = mapOf(
        "a" to "ㄚ", "o" to "ㄛ", "e" to "ㄜ", "ai" to "ㄞ", "ei" to "ㄟ", "ao" to "ㄠ", "ou" to "ㄡ",
        "an" to "ㄢ", "en" to "ㄣ", "ang" to "ㄤ", "eng" to "ㄥ", "er" to "ㄦ",
        "i" to "ㄧ", "ia" to "ㄧㄚ", "ie" to "ㄧㄝ", "iao" to "ㄧㄠ", "io" to "ㄧㄛ", "iu" to "ㄧㄡ",
        "ian" to "ㄧㄢ", "in" to "ㄧㄣ", "iang" to "ㄧㄤ", "ing" to "ㄧㄥ",
        "u" to "ㄨ", "ua" to "ㄨㄚ", "uo" to "ㄨㄛ", "uai" to "ㄨㄞ", "ui" to "ㄨㄟ",
        "uan" to "ㄨㄢ", "un" to "ㄨㄣ", "uang" to "ㄨㄤ", "ong" to "ㄨㄥ",
        "v" to "ㄩ", "ve" to "ㄩㄝ", "van" to "ㄩㄢ", "vn" to "ㄩㄣ", "iong" to "ㄩㄥ",
    )
    private val emptyRhyme = setOf("zh", "ch", "sh", "r", "z", "c", "s")
    private val toneMarks = mapOf(
        'ā' to ('a' to 1), 'á' to ('a' to 2), 'ǎ' to ('a' to 3), 'à' to ('a' to 4),
        'ē' to ('e' to 1), 'é' to ('e' to 2), 'ě' to ('e' to 3), 'è' to ('e' to 4),
        'ī' to ('i' to 1), 'í' to ('i' to 2), 'ǐ' to ('i' to 3), 'ì' to ('i' to 4),
        'ō' to ('o' to 1), 'ó' to ('o' to 2), 'ǒ' to ('o' to 3), 'ò' to ('o' to 4),
        'ū' to ('u' to 1), 'ú' to ('u' to 2), 'ǔ' to ('u' to 3), 'ù' to ('u' to 4),
        'ǖ' to ('v' to 1), 'ǘ' to ('v' to 2), 'ǚ' to ('v' to 3), 'ǜ' to ('v' to 4),
        'ń' to ('n' to 2), 'ň' to ('n' to 3), 'ǹ' to ('n' to 4),
        'ü' to ('v' to 0),
    )
    private val toneChars = mapOf(1 to "ˉ", 2 to "ˊ", 3 to "ˇ", 4 to "ˋ")

    fun convert(pinyin: String): String {
        val text = pinyin
            .replace("Ā", "ā").replace("Á", "á").replace("Ǎ", "ǎ").replace("À", "à")
            .replace("Ē", "ē").replace("É", "é").replace("Ě", "ě").replace("È", "è")
            .replace("Ī", "ī").replace("Í", "í").replace("Ǐ", "ǐ").replace("Ì", "ì")
            .replace("Ō", "ō").replace("Ó", "ó").replace("Ǒ", "ǒ").replace("Ò", "ò")
            .replace("Ū", "ū").replace("Ú", "ú").replace("Ǔ", "ǔ").replace("Ù", "ù")
            .replace("Ǖ", "ǖ").replace("Ǘ", "ǘ").replace("Ǚ", "ǚ").replace("Ǜ", "ǜ").replace("Ü", "ü")
            .replace("…", " ")
            .replace("u:", "ü")
        val out = StringBuilder()
        var index = 0
        while (index < text.length) {
            if (!isLetter(text[index])) {
                out.append(text[index])
                index++
                continue
            }
            val start = index
            while (index < text.length && isLetter(text[index])) index++
            for (piece in segment(text.substring(start, index))) {
                out.append(syllableToZhuyin(piece))
            }
        }
        return out.toString()
    }

    fun format(pinyin: String, mode: String): String = when (mode) {
        "bopomofo" -> convert(pinyin)
        "both" -> pinyin + "  " + convert(pinyin)
        else -> pinyin
    }

    private fun isLetter(ch: Char): Boolean =
        ch in 'A'..'Z' || ch in 'a'..'z' || ch in toneMarks || ch == 'Ü' || ch == 'ü'

    private fun stripTone(text: String): Pair<String, Int> {
        var tone = 5
        val out = StringBuilder()
        for (ch in text) {
            val lower = ch.lowercaseChar()
            val mapped = toneMarks[lower]
            if (mapped != null) {
                out.append(mapped.first)
                if (mapped.second != 0) tone = mapped.second
            } else {
                out.append(lower)
            }
        }
        return out.toString().replace("u:", "v").replace("ü", "v") to tone
    }

    private fun isSyllable(base: String): Boolean {
        if (base.endsWith("r") && base != "er" && base != "r" && base.length > 2) {
            return isSyllable(base.dropLast(1))
        }
        return runCatching { zhuyinBase(base) }.isSuccess
    }

    private fun zhuyinBase(base: String): String {
        if (base == "yi" || base == "i") return "ㄧ"
        if (base == "wu" || base == "u") return "ㄨ"
        if (base == "yu" || base == "v") return "ㄩ"
        if (base == "hng") return "ㄏㄥ"
        if (base == "n" || base == "ng" || base == "m") {
            return mapOf("n" to "ㄣ", "ng" to "ㄥ", "m" to "ㄇ").getValue(base)
        }
        var initial = ""
        var rest = base
        for (ini in initials) {
            if (base.startsWith(ini) && base.length > ini.length) {
                initial = ini
                rest = base.removePrefix(ini)
                break
            }
        }
        if (initial.isEmpty() && base.startsWith("y")) {
            rest = base.drop(1)
            if (rest == "ong") return "ㄩㄥ"
            if (rest in setOf("u", "ue", "uan", "un")) rest = "v" + rest.drop(1)
            else if (base == "ye") rest = "ie"
            else if (base == "you") rest = "iu"
            else if (rest.isNotEmpty() && rest[0] !in "iuv") rest = "i$rest"
        }
        if (initial.isEmpty() && base.startsWith("w")) {
            rest = mapOf(
                "a" to "ua", "o" to "uo", "ai" to "uai", "ei" to "ui",
                "an" to "uan", "en" to "un", "ang" to "uang", "eng" to "ong",
            )[base.drop(1)] ?: error(base)
        }
        if (initial in setOf("j", "q", "x") && rest.startsWith("u")) rest = "v" + rest.drop(1)
        if (initial in emptyRhyme && rest == "i") return initialZh.getValue(initial)
        val final = finals[rest] ?: error(base)
        return initialZh[initial].orEmpty() + final
    }

    private fun syllableToZhuyin(piece: String): String {
        var (base, tone) = stripTone(piece)
        if (base.isEmpty()) error(piece)
        val erhua = base.endsWith("r") && base != "er" && base != "r" && isSyllable(base.dropLast(1))
        if (erhua) base = base.dropLast(1)
        val body = zhuyinBase(base)
        val marked = if (tone == 5) "˙$body" else body + toneChars.getValue(tone)
        return if (erhua) marked + "ㄦ" else marked
    }

    private fun segment(run: String): List<String> {
        val pieces = ArrayList<String>()
        var index = 0
        while (index < run.length) {
            var found = -1
            for (end in run.length downTo index + 1) {
                val base = stripTone(run.substring(index, end)).first
                if (base.isNotEmpty() && isSyllable(base)) {
                    found = end
                    break
                }
            }
            if (found < 0) error(run)
            pieces.add(run.substring(index, found))
            index = found
        }
        return pieces
    }
}
