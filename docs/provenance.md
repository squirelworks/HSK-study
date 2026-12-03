# Provenance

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

The six-level lists in `data/L1`–`data/L6` are the 2009/2012 HSK vocabulary (often called HSK 2.0). The Tanos files above are the HSK 1.0 recovery this branch was cut from. They are unchanged.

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
