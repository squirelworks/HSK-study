# Provenance

## HSK 3.0 (GF 0025-2021)

This set is named **HSK 3.0** and lives in `data/hsk3.0/`. It is separate from the Tanos lists in `data/hsk1.0/`, which are **HSK 1.0** (the pre-2009 syllabus). Those files were not changed. HSK 2.0 is in `data/hsk2.0/`.

### Official publication

- Title: 国际中文教育中文水平等级标准
- English title, as printed in the standard: Chinese Proficiency Grading Standards for International Chinese Language Education
- Number: GF 0025—2021
- Issued by: 中华人民共和国教育部 and 国家语言文字工作委员会
- Drafted by: 教育部中外语言交流合作中心
- Release notice: 31 March 2021, <http://www.moe.gov.cn/jyb_xwfb/gzdt_gzdt/s5987/202103/t20210329_523304.html>
- Standards page: <http://www.moe.gov.cn/jyb_xwfb/moe_2082/siju/yywzxxgls/ztzl_yywzgfbz/202111/t20211118_580755.html>
- PDF (same file on both pages): <http://www.moe.gov.cn/jyb_xwfb/gzdt_gzdt/s5987/202103/W020210329527301787356.pdf>
- File checked on 2 December 2026: 51,104,405 bytes, MD5 `d98cbc7f2de28776e441a2eba8a1406b`, 260 pages, PDF 1.6, creation date 26 March 2021. The PDF has no text layer (glyphs are outlines). A diagonal notice on the pages reads 仅供查阅.
- The ministry site states 版权所有：中华人民共和国教育部. The PDF is watermarked 仅供查阅. Neither the PDF nor the download pages state a Creative Commons licence.
- Decision, 3 December 2026: the owner decided to republish the official headword lists on the basis of the MIT-licensed machine-readable copies named below, with the ministry copyright notice and the source credited. The PDF itself is not committed. Our glosses, notes, and tooling are CC BY 4.0. That licence is not a claim about the standard or about the ministry text.

The standard's own table 《语言量化指标总表》 (pages 1–2 of the PDF) gives new/cumulative counts:

| Band | Level | Syllables | Characters | Vocabulary | Grammar |
| --- | --- | --- | --- | --- | --- |
| 初等 | 1 | 269 | 300 | 500 | 48 |
| 初等 | 2 | 199/468 | 300/600 | 772/1272 | 81/129 |
| 初等 | 3 | 140/608 | 300/900 | 973/2245 | 81/210 |
| 中等 | 4 | 116/724 | 300/1200 | 1000/3245 | 76/286 |
| 中等 | 5 | 98/822 | 300/1500 | 1071/4316 | 71/357 |
| 中等 | 6 | 86/908 | 300/1800 | 1140/5456 | 67/424 |
| 高等 | 7–9 | 202/1110 | 1200/3000 | 5636/11092 | 148/572 |

Levels 7–9 are one band in that table and in the vocabulary and character headings (七—九级). They are stored as `data/hsk3.0/L7-9/`, not split into three levels. The standard does not number 7, 8 and 9 separately inside those lists.

### Machine-readable transcription

The PDF cannot be copied out as text. The row order comes from [elkmovie/hsk30](https://github.com/elkmovie/hsk30) (`wordlist.txt`, `charlist.txt`), an OCR of that PDF. The repository states: "OCR'ed but not extensively proofread (yet)", "Copyright (c) 2021 Pleco Inc.", MIT. Its level counts match the table above, including the handwriting lists 初等 300, 中等 400, 高等 500, which are not part of the 3,000-character list.

Pinyin (tone marks) and the part-of-speech code come from [ivankra/hsk30](https://github.com/ivankra/hsk30) `hsk30.csv`, which aligns with the OCR order. That file says the pinyin and part of speech were taken from the official query system on chinesetest.cn, via [shawkynasr/HSK-official-Query-System](https://github.com/shawkynasr/HSK-official-Query-System/), also MIT. Tone sandhi for 不 and 一 is not marked in the `Pinyin` column. 1,359 vocabulary rows have an empty part of speech in that source. Those cells were left empty. They were not filled in from a dictionary.

The `CEDICT` column in `hsk30.csv` was not copied. CC-CEDICT text is not used. English glosses for every level, in `data/<level>/vocabulary/english/`, are short glosses written for this project. They are not taken from a dictionary. One 7–9 gloss, row 2751 罗, is marked `[?]` because a net and the verb "gather" both fit the bare headword. Traditional Chinese and Korean glosses are in for every level. Japanese glosses are in for every level. The Japanese gloss for 7–9 row 2751 罗 follows the uncertain English gloss. Kazakh, German, Vietnamese, and Simplified Chinese explanations are in for every level. The Kazakh, German, Vietnamese, and Simplified Chinese glosses for 7–9 row 2751 罗 follow the uncertain English gloss. Latin and Hindi glosses are in for every level. Russian glosses are in for every level. Arabic glosses are in for every level. Mongolian glosses are in for every level. Greek glosses are in for every level. The Mongolian and Greek glosses for 7–9 row 2751 罗 follow the uncertain English gloss. The Arabic gloss for 7–9 row 2751 罗 follows the uncertain English gloss. The Russian gloss for 7–9 row 2751 罗 follows the uncertain English gloss. The Latin and Hindi glosses for 7–9 row 2751 罗 follow the uncertain English gloss. All fourteen languages have vocabulary glosses and grammar explainers. The Traditional Chinese gloss for 7–9 row 2751 罗 follows the uncertain English gloss.

Grammar patterns follow [shawkynasr/HSK-official-Query-System](https://github.com/shawkynasr/HSK-official-Query-System) `HSK 3.0-Yufa 2025 final.csv` (MIT, copyright 2021 Shawky). That file has 572 points, and the level cuts match the table: level 2 is points 49–129 (81 points), and the last point is 572. When 语法内容 is empty, `pattern` is 细目 or 类别. [ivankra/hsk30](https://github.com/ivankra/hsk30) `hsk30-grammar.csv` has 573 points. The extra point splits one emphasis note into its own row, and two wordings differ (level-2 能愿动词 includes （3）会 in the 572-point file; 存现句1 includes a 处所+是 clause there). The files here follow the 572-point outline.

Syllables are `音节 2022.csv` from the same repository: 1,110 rows, tone marks, one example character each, in level order (269, 199, 140, 116, 98, 86, 202). That file is an export from chinesetest.cn, not an OCR of the PDF. The Pleco OCR writes the higher band heading as 七一九级; an open note on that repository says the PDF has 七至九级. The band is the same.

`no` is the position in the level list, from 1, which is the number printed in the OCR except for one row.

The `traditional` column is this project's conversion of the simplified headword with OpenCC `s2tw` (Taiwan characters, not the phrase-level `s2twp` list). It is the same in every language file. One-to-many characters keep OpenCC's default (for example 发→發, 干→幹, 钟→鍾, 后→後) and have not been hand-reviewed. Taiwan wording belongs in the Traditional Chinese gloss, and only where it keeps the same meaning.

### Flags, not corrections

- `data/hsk3.0/L7-9` vocabulary position 1836 is 火药. The OCR file printed the number 1856 on that line, between 1835 火焰 and 1837 伙食, and printed 1856 again later on 肌肤. The word stays where it is. `no` is the position, 1836.
- Homograph marks in the PDF use a superscript (称¹, 面²). The hanzi column uses an ASCII digit (称1, 面2), as in the query-system transcription.
- Some entries are a headword plus an example in parentheses, as printed: 第（第二）, 们（朋友们）. The parentheses are part of the headword, not a gloss.
- Variant bars are kept: 爸爸|爸.

### Glosses and explainers

Vocabulary glosses and grammar explainers are filled for all fourteen languages. The lists are under `data/hsk3.0/`.

## HSK 1.0 (Tanos)

These lists are **HSK 1.0**, in `data/hsk1.0/`. They are Jonathan Waller's Tanos.co.uk vocabulary for the pre-2009 syllabus (Basic, Elementary, Intermediate, Advanced), read from the Internet Archive. Cells were not rewritten. The only column added on the published files is `no` (and `grade` on the hanzi list, which was a heading on the page rather than a column).

The English glosses in `vocabulary/english/` are that published Tanos wording, copied exactly and flagged as Tanos text, including spellings such as "safty". Glosses in the other thirteen languages are written for this project under CC BY 4.0 and are not taken from a dictionary. No HSK 1.0 grammar syllabus was on the archived Tanos pages, and none was imported. See `docs/hsk10-grammar.md`.


Raw captures are not in the repository. Each row of a data file comes from the single capture named below. Where the HTML read-view is a different capture from the CSV download, the two were compared cell by cell.

Capture times are Wayback timestamps, `YYYYMMDDHHMMSS`. The raw form used for reading is `https://web.archive.org/web/<timestamp>id_/<url>` (no Wayback banner). A view link is the same URL without `id_`.

## Vocabulary

The source files have three columns, "Hanzi (Simplified)" or "Hanzi (Traditional)", "Pinyin" and "English", with a UTF-8 BOM. The BOM was not kept. `no` was prefixed in file order, which is the published order.

The HTML page of the same list (a table with the same three headers) matched the CSV on every data cell. So a later HTML capture, where one exists, does not change the list.

| File | Rows from this capture | HTML read-view, matched |
| --- | --- | --- |
| `data/hsk1/vocabulary/vocabulary.csv` | [2025-11-10 19:28:07](https://web.archive.org/web/20251110192807id_/https://www.tanos.co.uk/hsk/skills/vocab/hsk1/simp/csv/) | [2025-12-03 20:14:51](https://web.archive.org/web/20251203201451id_/https://www.tanos.co.uk/hsk/skills/vocab/hsk1/simp/) |
| `data/hsk1/vocabulary/traditional/vocabulary.csv` | [2025-11-10 19:58:29](https://web.archive.org/web/20251110195829id_/https://www.tanos.co.uk/hsk/skills/vocab/hsk1/trad/csv/) | [2025-08-24 12:42:25](https://web.archive.org/web/20250824124225id_/https://www.tanos.co.uk/hsk/skills/vocab/hsk1/trad/) |
| `data/hsk2/vocabulary/vocabulary.csv` | [2025-08-17 02:12:10](https://web.archive.org/web/20250817021210id_/https://www.tanos.co.uk/hsk/skills/vocab/hsk2/simp/csv/) | [2024-11-11 23:43:59](https://web.archive.org/web/20241111234359id_/https://www.tanos.co.uk/hsk/skills/vocab/hsk2/simp/) |
| `data/hsk2/vocabulary/traditional/vocabulary.csv` | [2025-08-17 01:52:29](https://web.archive.org/web/20250817015229id_/https://www.tanos.co.uk/hsk/skills/vocab/hsk2/trad/csv/) | [2025-04-28 16:04:02](https://web.archive.org/web/20250428160402id_/https://www.tanos.co.uk/hsk/skills/vocab/hsk2/trad/) |
| `data/hsk3/vocabulary/vocabulary.csv` | [2025-08-17 13:27:34](https://web.archive.org/web/20250817132734id_/https://www.tanos.co.uk/hsk/skills/vocab/hsk3/simp/csv/) | [2025-05-12 05:34:40](https://web.archive.org/web/20250512053440id_/https://www.tanos.co.uk/hsk/skills/vocab/hsk3/simp/) |
| `data/hsk3/vocabulary/traditional/vocabulary.csv` | [2025-08-17 01:52:12](https://web.archive.org/web/20250817015212id_/https://www.tanos.co.uk/hsk/skills/vocab/hsk3/trad/csv/) | [2025-02-13 02:48:04](https://web.archive.org/web/20250213024804id_/https://www.tanos.co.uk/hsk/skills/vocab/hsk3/trad/) |
| `data/hsk4/vocabulary/vocabulary.csv` | [2026-06-18 05:02:02](https://web.archive.org/web/20260618050202id_/https://www.tanos.co.uk/hsk/skills/vocab/hsk4/simp/csv/) | [2026-02-08 02:45:36](https://web.archive.org/web/20260208024536id_/https://www.tanos.co.uk/hsk/skills/vocab/hsk4/simp/) |
| `data/hsk4/vocabulary/traditional/vocabulary.csv` | [2026-02-08 02:44:16](https://web.archive.org/web/20260208024416id_/https://www.tanos.co.uk/hsk/skills/vocab/hsk4/trad/csv/) | [2026-02-08 01:05:09](https://web.archive.org/web/20260208010509id_/https://www.tanos.co.uk/hsk/skills/vocab/hsk4/trad/) |

Simplified and traditional of a level have the same pinyin and the same English. The hanzi differs where the script differs. No row was taken from a fallback capture. The fallback timestamps are in [`archive-inventory.md`](archive-inventory.md) and [`data/sources.json`](../data/sources.json).

## Hanzi by grade

`data/hanzi-by-grade/hanzi.csv` is entirely from [2021-12-23 06:52:50](https://web.archive.org/web/20211223065250id_/https://www.tanos.co.uk/hsk/skills/hanzi/hanzilist/).

The later status-200 capture (2023-11-28) is a UTF-8 BOM and nothing else, so it was not used. Other recent captures of this URL share the 2021 digest.

The page is one block of characters per grade, traditional script, with a parenthetical count in the heading. Characters were taken in reading order, one per row. `no` restarts at 1 inside each grade. No pinyin or English was on the page.

Heading count, then characters recovered: grade 1, 198 and 198; grade 2, 166 and 175; grade 3, 267 and 266; grade 4, 351 and 350; grade 5, 421 and 420; grade 6, 548 and 547; grade 7, 616 and 615; grade 8, 956 and 955; grade 9, 2042 and 2042.

The [hanzi index](https://web.archive.org/web/20220626163645id_/https://www.tanos.co.uk/hsk/skills/hanzi/), captured 2022-06-26 (later captures of that index are empty), says: "While I couldn't find a list of the HSK hanzi separated by level, I did find this list separated by grade." The page does not name the source of the grade list.

Grades 1 and 9 have as many characters as the heading states. Grades 3 to 8 each have one fewer character than the heading states. Grade 2 has more characters than the heading states. Nothing was inserted or deleted to force those headings. The figures are in `data/sources.json` under `stated_counts` and `recovered_counts`.

## Licence wording

Checked on the latest status-200 capture of the sharing page, [2026-08-09 15:55:44](https://web.archive.org/web/20260809155544/http://www.tanos.co.uk/jlpt/sharing/), raw body [here](https://web.archive.org/web/20260809155544id_/http://www.tanos.co.uk/jlpt/sharing/).

The page title is "Use my data!". The heading is "Sharing and copyrights". The paragraph is:

> Everything on this site (that I'm not selling), is licenced under Creative Commons "BY". Basically this means... use anything here however you like (commercial or non-commercial), but credit my site. (A link would be nice.)

The next paragraphs ask the reader to write to him before using something he is selling (he gives "Grammar Plus audio" as the example), and invite JLPT material from other people. The footer of that capture says "© Jonathan Waller" and "Updated: October 12, 2011".

He writes "Creative Commons "BY"" and does not give a version number. This file does not add one.

The HSK pages that were read do not repeat that sentence. Their footer says "© Jonathan Waller" and "Updated: November 21, 2010" (seen on the about page of 2026-02-08, the HSK index of 2026-09-27, and the HSK 4 simplified list of 2026-02-08). CDX has no status-200 capture of `www.tanos.co.uk/hsk/sharing/`.

The vocabulary pages do not say where the English glosses came from. They are stored as published.

The image-flashcard pages under `/hsk/vocabulary-builders/` are product pages (last captured in 2011). They were not copied. The sentence above excludes things the author is selling.

## Flags, not corrections

These are recorded so the published text can be read against the page. The rows were not changed.

- The about page of [2026-02-08 02:45:17](https://web.archive.org/web/20260208024517id_/https://www.tanos.co.uk/hsk/abouthsk/) says: "The HSK is offered at three levels; Elementary, Intermediate and Advanced. Previously the exam had a Basic level, but this has been removed." Its "Test content summary" table is Elementary 1603 hanzi / 3052 vocabulary, Intermediate 2194 / 5257, Advanced 2865 / 8840. The four downloadable lists are a different presentation (HSK 1 Basic through HSK 4 Advanced). Their sizes are whatever `tools/validate_csv.py` prints. Some headwords also occur in more than one list, so the four files are not a clean split of those three totals. The lists were not resized.
- Spellings in the glosses are as published. One example, kept on purpose: the HSK 2 gloss of 安全 includes "safty". This recovery did not read the glosses against another dictionary, and there is no errata file of proposed corrections.
- The grade-list counts above.
- The 2011 file `vocabbubble-chinese.zip` ([2011-07-22 16:35:48](https://web.archive.org/web/20110722163548id_/http://www.tanos.co.uk/hsk/skills/vocab/vocabbubble/vocabbubble-chinese.zip)) contains `hsk1.csv`–`hsk4.csv` and `VocabBubble.exe`. Those CSVs have no header, use numeric pinyin such as `a1`, and use different English. They are shorter than the later downloads, and the HSK 2 file in the zip ends at 连续. They were not merged in. The program was not run.

## Pages that are not lists

Grammar, listening, reading, speaking, writing and extras are link pages. They were read so the inventory could say what the section contained. They did not contribute rows. The level checker was read from the last capture that has a body (2021-09-23); later captures stop in the HTML head. Its quiz URLs were not parsed.


## HSK 2.0 (this branch)

The six-level lists in `data/hsk2.0/L1`–`data/hsk2.0/L6` are the 2009/2012 HSK vocabulary (often called HSK 2.0). The Tanos files above are the HSK 1.0 recovery this branch was cut from. They are unchanged.

### What was used

Headword order is `HSK Official 2012 L1.txt` through `L6.txt` in [glxxyz/hskhsk.com](https://github.com/glxxyz/hskhsk.com) (`data/lists/`). That repository is MIT, Copyright (c) 2020 Alan Davies. The MIT licence is his repository licence. It is not a licence from Hanban or chinesetest.cn.

Pinyin with tone marks, and the traditional column, come from the same repository's `HSK Official With Definitions 2012 L1.txt` through `L6.txt`. The English column of those files was not copied. It reads like a dictionary.

### Counts

The word files have 150, 152, 302, 600, 1,300 and 2,500 lines (5,004). The figure usually quoted is 150 / 150 / 300 / 600 / 1,300 / 2,500 new words, cumulative 150 / 300 / 600 / 1,200 / 2,500 / 5,000.

The difference is in the files, and it was kept:

- Level 2 has 152 lines and 151 distinct headwords. 对 is listed twice (rows 24 and 25). The tab file has one line for 对, so both rows share its traditional form and pinyin.
- Level 3 has 302 lines and 300 distinct headwords. 花 is listed twice (rows 97 and 98) and 只 is listed twice (rows 284 and 285). Each pair shares the one tab-file line.
- Levels 1, 4, 5 and 6 match the tab file one for one. Level 1's word file orders 不 before 不客气; the tab file swaps those two. The word-file order is the one stored.

Part of speech is empty. The word file does not give it.

### Decision, 3 December 2026

The file usually cited as the official 2012 list is `https://www.chinesetest.cn/userfiles/file/HSK/HSK-2012.xls`. No open licence was found on that file. [leonsilicon/hsk2.0](https://github.com/leonsilicon/hsk2.0) has no licence file. The owner decided to republish the official HSK 2.0 headword lists on the basis of the MIT-licensed machine-readable copy named above, the same way as for HSK 3.0. Headword order is taken from glxxyz/hskhsk.com. The spreadsheet itself is not committed. The MIT notice is Alan Davies's repository licence, Copyright (c) 2020 Alan Davies. It is not a licence from Hanban or chinesetest.cn.

Our glosses, notes, and tooling are CC BY 4.0. That licence is not a claim about the official list. The glosses are not taken from the English column of the tab file and not from CC-CEDICT.

No separate character list and no grammar syllabus were imported. See `docs/hsk20-grammar.md`.

## Character readings (Unihan)

The character lists themselves stay `no,hanzi` (or grade/band plus those columns). Readings and meanings for every character in the HSK 3.0 character lists, the HSK 3.0 handwriting list, the HSK 2.0 unofficial hanzi list, and the HSK 1.0 hanzi-by-grade list are stored once in `data/hanzi/hanzi-info.csv`, keyed by character.

- Source: Unicode Han Database, Unicode Character Database 18.0.0. Download: <https://www.unicode.org/Public/18.0.0/ucd/Unihan.zip>. Field documentation: UTS #38.
- File checked: `Unihan.zip`, SHA-256 `4c93ea9c1f636451729a840978f1667a53886af37ba854fdcce109721c63d43e`, dated 2026-07-31 in the archive. The zip is not committed.
- Licence: Unicode License V3, copied to `data/hanzi/UNICODE-LICENSE.txt` from <https://www.unicode.org/license.txt>.
- Fields: `kMandarin` first, then extra readings from `kHanyuPinyin` that are not already in `kMandarin`. `kTraditionalVariant` with the character itself left out. `kDefinition` with parenthetical asides and Kangxi-radical clauses removed, kept to two clauses.
- Build: `tools/build_hanzi_info.py`.
- Glosses in Arabic, German, Greek, Hindi, Japanese, Kazakh, Korean, Latin, Mongolian, Russian, Vietnamese, Simplified Chinese, and Traditional Chinese (Taiwan wording) were written for this project from that short English gloss. They are CC BY 4.0, in `data/hanzi/<folder>/gloss.csv`, the same folder names as the vocabulary glosses. They are not copied from CC-CEDICT or from another dictionary.
- No definition in this Unihan: 扙, 潻, 腄, 鏍, 颲. 矽 is only “(obsolete form of 硅)”. Those six are flagged in `uncertain_glosses`.
