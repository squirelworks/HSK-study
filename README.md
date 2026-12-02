There is no official HSK list. These pages use Jonathan Waller's lists from Tanos.co.uk (Creative Commons "BY").

# HSK-study

Study lists recovered from Jonathan Waller's Tanos.co.uk HSK section: vocabulary for the four levels the site published, in simplified and traditional characters, and a hanzi list sorted by grade. This is the sibling of [JLPT-study](https://github.com/squirelworks/JLPT-study). It is documents only. It does not feed any other project.

The site calls the levels HSK 1 (Basic), HSK 2 (Elementary), HSK 3 (Intermediate) and HSK 4 (Advanced). The about page, in the latest capture, says the exam was later offered at three levels and that Basic had been removed; the HSK 1 lists were still on the site. These are Waller's lists under those names. The archive of the site has no six-level HSK 1–6 vocabulary and no HSK 3.0 levels 1–9. Read [docs/provenance.md](docs/provenance.md) before treating a folder as a current official band.

| Folder | What it is |
| --- | --- |
| [`data/`](data/README.md) | The lists (CSV), the errata, and the machine-readable archive inventory. |
| [`tools/`](tools/README.md) | The validator. |
| [`docs/`](docs/archive-inventory.md) | How the lists were recovered, the capture dates, and the licence wording. |
| `tests/` | Tests for the validator, on small temporary fixtures. |

## What was recovered

Vocabulary for each level the site published, simplified and traditional, with pinyin and the English gloss as published, plus a number `no` for the Tanos order. A hanzi list in grades 1–9, which the list page says is not divided by HSK level. The capture behind each file is in [docs/provenance.md](docs/provenance.md). Row counts are printed by the validator, so this page does not keep its own.

```bash
python3 tools/validate_csv.py
```

## What is missing or uncertain

- The grammar page is a set of links to other sites. There is no Tanos grammar list in the archive. The level-check links for hanzi and for grammar have no Wayback snapshot.
- Waller wrote that he could not find a hanzi list separated by HSK level. The grade list is the list he published instead. On several grades the heading count and the characters on the page disagree; the characters were kept and the disagreement is in [`data/errata/`](data/errata/README.md).
- Vocabulary URLs for HSK 5 and HSK 6 were captured only as HTTP 404. There is no later HSK edition on the site.
- Listening, reading and speaking pages link out. They are not lists.
- The audio flashcard sets were for sale. They were left in the archive. The VocabBubble zip is a small Windows program and was not committed.
- The writing pad's grade 0 is labelled as a sample from Popup Chinese and was left out of `data/`.
- A few latest captures (the hanzi list, the hanzi section, the writing section, the level checker) download as an empty BOM. The previous complete capture was used. See [docs/archive-inventory.md](docs/archive-inventory.md).

## How it was recovered

From the Internet Archive Wayback Machine. The CDX index was queried for `www.tanos.co.uk/hsk` and for the bare host `tanos.co.uk`. For each list, the newest HTTP 200 capture whose raw `id_` body still contained the list was parsed. Raw captures were not committed.

The CDX server timed out and returned HTTP 503 on the first attempts. The same query succeeded after short waits. The Wayback site itself was up. This recovery did not end on a Temporarily Offline page.

Timestamps, Wayback URLs and the fallback digest for each URL are in [docs/archive-inventory.md](docs/archive-inventory.md) and [`data/sources.json`](data/sources.json).

## Attribution and licence

Source lists: Jonathan Waller, [https://www.tanos.co.uk/hsk/](https://www.tanos.co.uk/hsk/). On "Use my data!" he wrote that everything on the site that he is not selling is licenced under Creative Commons "BY" ([http://www.tanos.co.uk/jlpt/sharing/](http://www.tanos.co.uk/jlpt/sharing/), latest archive capture [2026-08-09](https://web.archive.org/web/20260809155544/https://www.tanos.co.uk/jlpt/sharing/)). He states only "BY", without a version number. The page footer says Updated: October 12, 2011. The exact paragraph, and the footer on the HSK pages, is in [ATTRIBUTION.txt](ATTRIBUTION.txt) and [docs/provenance.md](docs/provenance.md).

The English glosses are reproduced as published by Tanos. The source of those glosses is not stated by the author.

What this project changed in the Tanos material (CC BY asks us to say so):

- saved the published CSV downloads and the hanzi grade page as CSV, one row per entry;
- added an entry number `no` (the Tanos order within each level, or within each grade);
- recorded heading mismatches in [`data/errata/`](data/errata/README.md). The characters and the glosses are as published.

Our own additions (the numbers, the CSV layout, the errata, the inventory) are licensed under Creative Commons Attribution 4.0 International (CC BY 4.0), [https://creativecommons.org/licenses/by/4.0/](https://creativecommons.org/licenses/by/4.0/). See [LICENSE](LICENSE). Credit Jonathan Waller for the source lists and this project for the additions.

The code in `tools/` has no licence of its own in this repository. It stays under the licence statement the repository already had (CC BY 4.0 for the repository as a whole); no separate code licence has been added.

## Releases

No release and no tag. The HSK archive contains HTML and CSV, and no PDFs. A PDF build, if one is added later, would write to `dist/` and would not be committed.
