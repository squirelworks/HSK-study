Two sets live in this repository. The HSK 3.0 set follows the 2021 standard GF 0025—2021. The older files are Jonathan Waller's Tanos.co.uk lists (Creative Commons "BY", as he states it), kept as the tanos-legacy set.

## HSK 3.0 status

Official headwords are in `data/L1`–`data/L6` and `data/L7-9` (vocabulary, characters, grammar patterns) plus `data/handwriting/`. Levels 7–9 are one band, as in the standard. Glosses in fourteen languages and grammar explainers are not written yet. The ministry PDF does not state an open licence; see `docs/provenance.md`. `python3 tools/validate_hsk30.py` prints the counts.

| Piece | State |
| --- | --- |
| Vocabulary and characters, levels 1–6 and the 7–9 band | Headwords, pinyin, and part of speech are in. Glosses are not. |
| Syllables | 1,110, one example character each, in level order. |
| Grammar patterns | 572 points, matching the standard's table. Explainers are not written. |
| Handwriting character lists (初等, 中等, 高等) | In. |
| English glosses | Every level is written: 500, 772, 973, 1,000, 1,071, 1,140, and 5,636. One 7–9 gloss, 罗, is marked uncertain. |
| Other languages | Traditional Chinese and Korean vocabulary glosses are in for every level (11,092 each). Korean has no uncertain glosses. Traditional Chinese still has one, 罗. Japanese is in for L1–L6. For the 7–9 band, rows 1410–2818 and 2819–4227 are written; rows 1–1409 and 4228–5636 are not, so the band file is not assembled. Kazakh, German, and Vietnamese vocabulary glosses are in for every level (11,092 each; one uncertain each, 罗). Simplified Chinese explanations are in for every level (11,092; one uncertain, 罗). Latin and Hindi vocabulary glosses are in for every level (11,092 each; one uncertain each, 罗). Russian and Arabic vocabulary glosses are in for every level (11,092 each; one uncertain each, 罗). Mongolian and Greek vocabulary glosses are in for every level (11,092 each; one uncertain each, 罗). None is marked complete. |
| PDF builder and release tooling | Not started. The Tanos validator and the HSK 3.0 validator both run in CI. |

There is no official HSK list in the Tanos files. Those pages use Jonathan Waller's lists from Tanos.co.uk (Creative Commons "BY", as the author states it).

# HSK-study

Study lists for the Chinese proficiency test (HSK), recovered from Jonathan Waller's Tanos.co.uk through the Internet Archive. This is a documents-only sibling of [JLPT-study](https://github.com/squirelworks/JLPT-study). It does not feed any other project.

The archived site has one HSK section. Its latest captures still use Waller's four bands, which he labels HSK 1–4. They are not the six-level HSK and not HSK 3.0 (levels 1–9). Nothing for those later editions was on the site.

| Folder | What the site calls it |
| --- | --- |
| [`data/hsk1/`](data/hsk1/vocabulary/vocabulary.csv) | Basic (Old. Was HSK 1) |
| [`data/hsk2/`](data/hsk2/vocabulary/vocabulary.csv) | Elementary (HSK 2) |
| [`data/hsk3/`](data/hsk3/vocabulary/vocabulary.csv) | Intermediate (HSK 3) |
| [`data/hsk4/`](data/hsk4/vocabulary/vocabulary.csv) | Advanced (HSK 4) |
| [`data/hanzi-by-grade/`](data/hanzi-by-grade/hanzi.csv) | A character list by school grade, not by HSK level |

Each vocabulary folder has the simplified list and, beside it, the traditional-character list in the same order. `no` is the row's place in that Tanos list, from 1. Row counts are not written in this file. `python3 tools/validate_csv.py` prints them, and [`data/sources.json`](data/sources.json) records them with the capture each file came from.

## What was recovered

Vocabulary for those four bands, simplified and traditional: hanzi, pinyin and the English gloss, in the order Tanos published. The HTML read-view and the CSV download of each list were compared and matched. A separate hanzi list, grades 1–9, traditional characters only, with no readings and no glosses.

## What is missing or uncertain

- No level 5–9 vocabulary, and no separate HSK 3.0 edition. The only trace of an HSK 5 URL is an HTTP 404.
- No grammar list. The grammar page is links to other sites.
- No HSK hanzi broken down by level. Waller's hanzi page says he could not find one, and published the grade list instead. On that page the parenthetical count does not match the characters for every grade. The characters are kept as printed. See [`docs/provenance.md`](docs/provenance.md).
- No audio. Level-page titles mention MP3 files. No audio capture turned up under `/hsk/`.
- The level checker is an interactive page, and its later captures are truncated. It was not parsed.
- A 2011 VocabBubble zip holds an older, different copy of the four lists (numeric pinyin, different glosses). The lists in `data/` are the later CSV downloads, not that zip.
- No translations. The site published English glosses only. Per-language folders, as in JLPT-study, are not here yet.

The about page gives cumulative hanzi and vocabulary totals for Elementary, Intermediate and Advanced. Those totals are not the same thing as the four downloadable lists. The relationship is described in the provenance, and the lists were not edited to match the totals.

## How it was recovered

The seed was the 23 January 2026 capture of the advanced level page: <https://web.archive.org/web/20260123192754/https://www.tanos.co.uk/hsk/hsk-advanced/>. Its navigation links the other levels and the vocabulary downloads. For each page or file, the Wayback CDX API was asked for the latest status-200 captures, and the raw capture (the `id_` form, without the Wayback banner) was read. A newer capture was skipped only when its body was empty or cut off. The Internet Archive returned "Temporarily Offline" on some requests; those were retried and then succeeded. The captures that were actually read are listed in [`docs/archive-inventory.md`](docs/archive-inventory.md).

Raw archive pages are not in this repository. They include the rest of the site around the lists, and the 2011 zip includes a program. The parsed lists are in `data/`.

## Attribution and licence

Source lists: Jonathan Waller, <https://www.tanos.co.uk/hsk/>. On "Use my data!" he writes that everything on the site that he is not selling is licensed under Creative Commons "BY". The exact wording, the URL and the capture are in [`ATTRIBUTION.txt`](ATTRIBUTION.txt) and [`docs/provenance.md`](docs/provenance.md). He states "BY" only, with no version number. The page that says this is under `/jlpt/sharing/`; there is no captured HSK licence page. The HSK pages carry "© Jonathan Waller".

The English glosses are reproduced as published. The pages do not say where those glosses came from.

What this project changed in the Tanos material: the published tables were saved as CSV, and an entry number `no` was added. Order and wording were not corrected. Where a page's own count disagrees with the characters on it, that is recorded in the provenance and left as published.

Our own additions (the numbers, these notes, the inventory, the validator) are licensed under Creative Commons Attribution 4.0 International (CC BY 4.0), <https://creativecommons.org/licenses/by/4.0/>. See [LICENSE](LICENSE). Credit Jonathan Waller for the source lists and this project for our additions.

The code in `tools/` has no licence of its own. It stays under the CC BY 4.0 statement for the repository as a whole.

## Layout

| Folder | What it is |
| --- | --- |
| [`data/`](data/README.md) | The lists (CSV) and [`sources.json`](data/sources.json). |
| [`docs/`](docs/archive-inventory.md) | The archive inventory and the provenance. |
| [`tools/`](tools/README.md) | The validator. |

PDFs are not built here yet. When a generator is added, its files belong in `dist/` (gitignored) and are not committed. This repository has no release and no tag.

## Open choices

- Whether HSK 1 (Basic) stays beside the other three. The about page says that exam level was removed. The site still published the list, so it is included.
- Whether to add translations, as JLPT-study did. The recovered pages have English only.
- Whether to start an errata file of suspected mistakes. None of the published cells were changed during this recovery.
