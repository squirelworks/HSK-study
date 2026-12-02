# Provenance

Where each committed list came from, and the licence wording on the archived pages. The inventory of every captured URL is [archive-inventory.md](archive-inventory.md). The same record, with every distinct HTTP 200 digest as a fallback, is [`data/sources.json`](../data/sources.json).

Raw `id_` captures (the form `/web/<timestamp>id_/<url>`, without the Wayback banner) were parsed and were not committed.

## Licence wording

The HSK pages' footer is:

> © Jonathan Waller

On the HSK index the footer also says `Updated: November 21, 2010` (capture 2026-09-27 07:44:49 UTC, [raw](https://web.archive.org/web/20260927074449id_/https://www.tanos.co.uk/hsk/)). The vocabulary section footer says `Updated: January 04, 2011` (capture 2025-08-17 01:00:39 UTC). Searches of the recovered HSK HTML for "creative", "commons" and "licen" hit English glosses (`creative work`, `license`) and the footer copyright. They did not hit a licence paragraph. There is no archived `https://www.tanos.co.uk/hsk/sharing/`.

The statement the author did publish is on the JLPT sharing page, which the HSK navigation can reach through the site menu. Latest capture 2026-08-09 15:55:44 UTC:

- page: <https://web.archive.org/web/20260809155544/https://www.tanos.co.uk/jlpt/sharing/>
- raw: <https://web.archive.org/web/20260809155544id_/https://www.tanos.co.uk/jlpt/sharing/>

The capture of 2011-10-14 03:44:03 UTC (<https://web.archive.org/web/20111014034403id_/http://www.tanos.co.uk/jlpt/sharing/>) has the same paragraphs. The footer says `Updated: October 12, 2011`.

The heading is "Use my data!" and the section is "Sharing and copyrights". The first paragraph, verbatim:

> Everything on this site (that I'm not selling), is licenced under Creative Commons "BY". Basically this means... use anything here however you like (commercial or non-commercial), but credit my site. (A link would be nice.)

He states "BY" and no version number. This repository does not supply a version number for that grant.

The following paragraph says that using something he is selling (his example is Grammar Plus audio) for non-personal use needs a conversation with him. The HSK vocabulary-builder pages are a catalogue of audio sets he was selling. Those audio files were not copied. The free vocabulary CSVs and the hanzi list are the material covered by the first paragraph.

The English glosses are reproduced as published. None of the archived HSK pages states where those glosses came from.

On the hanzi section (complete capture 2022-06-26 16:36:45 UTC; the later HTTP 200 bodies are empty) he wrote:

> While I couldn't find a list of the HSK hanzi separated by level, I did find this list separated by grade. Hope it helps!

The list page (capture 2021-12-23 06:52:50 UTC) is titled "Hanzi list by grade" and its description meta is:

> List of hanzi. Sorted by grade. This is not divided by HSK level.

The page does not name the source of the grade list. The writing pad, which carries the same grades, says the pad itself was taken from popupchinese.com and edited so a grade can be chosen. That sentence is about the pad, and the grade-0 pad is labelled "Sample set from Popup Chinese." Grade 0 was left out of `data/`.

## Vocabulary files

Each file's rows come from one CSV capture. The HTML table at the sibling URL was compared field by field with that CSV, including order, and the two agreed. The HTML capture is the check, not a second source of rows.

| File | CSV capture (UTC) | Raw CSV | HTML capture used as the check (UTC) |
| --- | --- | --- | --- |
| `data/HSK1/vocabulary/vocabulary.csv` | 2025-11-10 19:28:07 | [id_](https://web.archive.org/web/20251110192807id_/http://www.tanos.co.uk/hsk/skills/vocab/hsk1/simp/csv/) | 2025-12-03 20:14:51 |
| `data/HSK1/vocabulary/traditional/vocabulary.csv` | 2025-11-10 19:58:29 | [id_](https://web.archive.org/web/20251110195829id_/http://www.tanos.co.uk/hsk/skills/vocab/hsk1/trad/csv/) | 2025-08-24 12:42:25 |
| `data/HSK2/vocabulary/vocabulary.csv` | 2025-08-17 02:12:10 | [id_](https://web.archive.org/web/20250817021210id_/http://www.tanos.co.uk/hsk/skills/vocab/hsk2/simp/csv/) | 2024-11-11 23:43:59 |
| `data/HSK2/vocabulary/traditional/vocabulary.csv` | 2025-08-17 01:52:29 | [id_](https://web.archive.org/web/20250817015229id_/http://www.tanos.co.uk/hsk/skills/vocab/hsk2/trad/csv/) | 2025-04-28 16:04:02 |
| `data/HSK3/vocabulary/vocabulary.csv` | 2025-08-17 13:27:34 | [id_](https://web.archive.org/web/20250817132734id_/http://www.tanos.co.uk/hsk/skills/vocab/hsk3/simp/csv/) | 2025-05-12 05:34:40 |
| `data/HSK3/vocabulary/traditional/vocabulary.csv` | 2025-08-17 01:52:12 | [id_](https://web.archive.org/web/20250817015212id_/http://www.tanos.co.uk/hsk/skills/vocab/hsk3/trad/csv/) | 2025-02-13 02:48:04 |
| `data/HSK4/vocabulary/vocabulary.csv` | 2026-06-18 05:02:02 | [id_](https://web.archive.org/web/20260618050202id_/https://www.tanos.co.uk/hsk/skills/vocab/hsk4/simp/csv/) | 2026-02-08 02:45:36 |
| `data/HSK4/vocabulary/traditional/vocabulary.csv` | 2026-02-08 02:44:16 | [id_](https://web.archive.org/web/20260208024416id_/https://www.tanos.co.uk/hsk/skills/vocab/hsk4/trad/csv/) | 2026-02-08 01:05:09 |

The published header was `Hanzi (Simplified)` or `Hanzi (Traditional)`, `Pinyin`, `English`. The files here use `no`, `hanzi`, `pinyin`, `english`. `no` was added. A leading UTF-8 BOM on the source CSV was not copied. Field text was copied as parsed, including spaces inside a gloss.

The level names are the site's. HSK 1 is "Basic (Old. Was HSK 1)", HSK 2 is Elementary, HSK 3 is Intermediate, HSK 4 is Advanced. The about page (2026-02-08 02:45:17 UTC) says the exam was offered at Elementary, Intermediate and Advanced, and that Basic had been removed. The HSK 1 lists were still linked from the level page and from the vocabulary index.

Three rows are identical, in all three published fields, in both the HSK 1 and the HSK 2 simplified lists (and in the traditional lists, since pinyin and English match):

- 可以, kěyǐ, can; may
- 思想, sīxiǎng, thought; thinking; idea; ideology
- 头, tóu, first; leading

They were left in both levels. Other rows share a hanzi and a pinyin across levels with a different English gloss. Those were left as published too. The audio-set FAQ (capture 2011-07-22) says an individual set does not contain the vocabulary of the lower levels. The word lists still share the rows above.

The source CSV had no part-of-speech column and no example sentences. None were added.

## Hanzi files

Every grade file was read from one capture of `http://www.tanos.co.uk/hsk/skills/hanzi/hanzilist/`:

- used: 2021-12-23 06:52:50 UTC, [raw](https://web.archive.org/web/20211223065250id_/http://www.tanos.co.uk/hsk/skills/hanzi/hanzilist/)
- latest HTTP 200: 2023-11-28 19:57:59 UTC, raw body was a UTF-8 BOM only, so it was not used
- the same characters are in the 2011-07-22 capture of that page
- the writing-pad captures of 2020-01-24 and 2020-01-25, grades 1–9, contain the same characters once a newline token in the grade 4 script (a line wrap between 姐 and 末) is ignored

`no` was added. It restarts at 1 in each grade. The heading count and the characters on the page disagree for grades 2–8. Both numbers are in [`data/errata/hanzi-grades.csv`](../data/errata/hanzi-grades.csv). The files contain the characters that are on the page.

## Pages read and not turned into rows

These were fetched so the edition and the licence could be read. They are not rows in `data/`.

| Page | Capture used (UTC) | Why a later HTTP 200 was passed over |
| --- | --- | --- |
| `/hsk/` | 2026-09-27 07:44:49 | Latest good capture. |
| `/hsk/abouthsk/` | 2026-02-08 02:45:17 | Latest good capture. |
| `/hsk/hsk-basic/` | 2026-02-08 01:30:49 | Latest good capture. Links the HSK 1 CSV downloads. |
| `/hsk/hsk-elementary/` | 2026-02-08 02:46:36 | Latest good capture. Links the HSK 2 CSV downloads. |
| `/hsk/hsk-intermediate/` | 2026-02-08 00:58:14 | Latest good capture. Links the HSK 3 CSV downloads. |
| `/hsk/hsk-advanced/` | 2026-01-23 19:27:54 | Latest good capture. Links the HSK 4 CSV downloads. |
| `/hsk/skills/vocab/` | 2025-08-17 01:00:39 | Latest good capture. Links the eight lists and an external "official" list. That external file was not fetched. |
| `/hsk/skills/grammar/` | 2025-10-17 07:35:42 | Latest good capture. Outbound links only. |
| `/hsk/skills/hanzi/` | 2022-06-26 16:36:45 | 2025-05-12 and 2023-11-28 bodies are empty. |
| `/hsk/skills/writing/` | 2022-06-26 16:36:46 | 2026-05-16 and 2025-05-12 bodies are empty. |
| `/hsk/levelcheck/` | 2021-09-23 10:48:33 | 2025-05-12 and 2023-11-28 bodies are empty. |
| `/hsk/skills/listening/`, reading, speaking, extras, feedback | latest HTTP 200 in 2025 or 2026 | Outbound links or a short feedback form. |
| `/jlpt/sharing/` | 2026-08-09 15:55:44, checked against 2011-10-14 | Licence text above. |
| sitemap | 2026-02-28 03:22:17 | Describes `/hsk/` and adds no further list URL. |

## What the archive does not have

- A Tanos grammar list, a per-level hanzi list, or a PDF in the HSK prefix.
- Snapshots of `/hsk/levelcheck/hanzi/hsk1/`–`hsk4/` and `/hsk/levelcheck/grammar/hsk1/`–`hsk4/`. The availability API returned none.
- Any HTTP 200 for `/hsk/skills/vocab/hsk5/simp` or `hsk6/simp` (404s in 2016).
- An HSK 3.0 section (levels 1–9 as an exam edition).
