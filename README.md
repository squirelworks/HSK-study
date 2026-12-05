This repository holds three HSK editions side by side.

**HSK 1.0** is in `data/hsk1.0/`. It is Jonathan Waller's Tanos.co.uk lists for the pre-2009 syllabus (Basic, Elementary, Intermediate, Advanced). The English glosses are his published wording, flagged as Tanos text. The other thirteen languages are written for this project (CC BY 4.0).

**HSK 2.0** is in `data/hsk2.0/`. It is the 2009/2012 six-level vocabulary (150, 152, 302, 600, 1,300, 2,500 rows in the file that was used; the usual totals are 150 / 150 / 300 / 600 / 1,300 / 2,500). On 3 December 2026 the owner decided to republish the headwords from the MIT copy. Glosses in all fourteen languages are written for this project (CC BY 4.0).

**HSK 3.0** is in `data/hsk3.0/`. It is GF 0025-2021: levels 1–6 and the combined 7–9 band, with vocabulary, characters, syllables, handwriting, and grammar explainers in all fourteen languages. On 3 December 2026 the owner decided to republish the headwords from the MIT transcriptions, with the ministry copyright notice credited. One vocabulary gloss stays uncertain in every language except Korean: 7–9 row 2751, 罗.

See ATTRIBUTION.txt. PDFs are generated outside the repository and are not committed. There is no release and no tag.

## App

An offline Kotlin/Compose Multiplatform scaffold is in [`app/`](app/README.md). It has Android and desktop shells and no study screens yet. Study files stay in `data/` and are copied into the app at build time. The repository-wide manifest is [`data/manifest.json`](data/manifest.json). The plan is [`docs/app-roadmap.md`](docs/app-roadmap.md).

The sections below are the HSK 1.0 recovery notes. HSK 2.0, HSK 3.0, and the fourteen-language glosses are in the tree now.

# HSK-study

Study lists for the Chinese proficiency test (HSK). HSK 1.0 was recovered from Jonathan Waller's Tanos.co.uk through the Internet Archive. This is a sibling of [JLPT-study](https://github.com/squirelworks/JLPT-study).

The archived Tanos site has one HSK section. Its latest captures still use Waller's four bands, which he labels HSK 1–4. Those folders are HSK 1.0, now under `data/hsk1.0/`. The six-level HSK 2.0 lists are in `data/hsk2.0/L1` through `data/hsk2.0/L6` and were not on that site.

| Folder | What the site calls it |
| --- | --- |
| [`data/hsk1.0/hsk1/`](data/hsk1.0/hsk1/vocabulary/vocabulary.csv) | Basic (Old. Was HSK 1) |
| [`data/hsk1.0/hsk2/`](data/hsk1.0/hsk2/vocabulary/vocabulary.csv) | Elementary (HSK 2) |
| [`data/hsk1.0/hsk3/`](data/hsk1.0/hsk3/vocabulary/vocabulary.csv) | Intermediate (HSK 3) |
| [`data/hsk1.0/hsk4/`](data/hsk1.0/hsk4/vocabulary/vocabulary.csv) | Advanced (HSK 4) |
| [`data/hsk1.0/hanzi-by-grade/`](data/hsk1.0/hanzi-by-grade/hanzi.csv) | A character list by school grade, not by HSK level |

Each vocabulary folder has the simplified list and, beside it, the traditional-character list in the same order. `no` is the row's place in that Tanos list, from 1. Row counts are not written in this file. `python3 tools/validate_csv.py` prints them, and [`data/hsk1.0/sources.json`](data/hsk1.0/sources.json) records them with the capture each file came from.

## What was recovered

Vocabulary for those four bands, simplified and traditional: hanzi, pinyin and the English gloss, in the order Tanos published. The HTML read-view and the CSV download of each list were compared and matched. A separate hanzi list, grades 1–9, traditional characters only, with no readings and no glosses.

## What is missing or uncertain

- No level 5–9 vocabulary, and no separate HSK 3.0 edition. The only trace of an HSK 5 URL is an HTTP 404.
- No grammar list. The grammar page is links to other sites.
- No HSK hanzi broken down by level. Waller's hanzi page says he could not find one, and published the grade list instead. On that page the parenthetical count does not match the characters for every grade. The characters are kept as printed. See [`docs/provenance.md`](docs/provenance.md).
- No audio. Level-page titles mention MP3 files. No audio capture turned up under `/hsk/`.
- The level checker is an interactive page, and its later captures are truncated. It was not parsed.
- A 2011 VocabBubble zip holds an older, different copy of the four lists (numeric pinyin, different glosses). The lists in `data/` are the later CSV downloads, not that zip.
- The Tanos site published English glosses only. Fourteen-language glosses are now in the vocabulary folders. See [`data/manifest.json`](data/manifest.json). The folder `traditional/` is the Tanos traditional-character list, not a language.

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
| [`data/manifest.json`](data/manifest.json) | Editions, levels, sections, counts, and the fourteen languages. |
| [`data/hsk1.0/`](data/hsk1.0/README.md) | HSK 1.0 lists and [`sources.json`](data/hsk1.0/sources.json). |
| [`data/hsk2.0/`](data/hsk2.0/L1/vocabulary/vocabulary.csv) | HSK 2.0 levels 1–6. |
| [`data/hsk3.0/`](data/hsk3.0/manifest.json) | HSK 3.0 lists. Its manifest stays in agreement with `data/manifest.json`. |
| [`app/`](app/README.md) | Kotlin/Compose app scaffold. |
| [`docs/`](docs/app-roadmap.md) | The app plan, the archive inventory, and the provenance. |
| [`tools/`](tools/README.md) | The validators. |

PDFs are not built here yet. When a generator is added, its files belong in `dist/` (gitignored) and are not committed. This repository has no release and no tag.

## Settled since the recovery

- HSK 1 (Basic) stays beside the other three Tanos bands.
- Fourteen-language glosses are in the tree.
- No errata file. Published cells were not corrected.

Remaining app decisions are in [`docs/app-roadmap.md`](docs/app-roadmap.md).
