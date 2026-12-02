# data

The recovered lists. Everything here is a document (CSV, JSON, Markdown). PDFs are not stored here.

```
data/
  HSK1/ HSK2/ HSK3/ HSK4/          one folder per level the site published
    vocabulary/
      vocabulary.csv                  simplified characters
      traditional/vocabulary.csv      traditional characters, same order
  hanzi-by-grade/
    grade-1.csv … grade-9.csv         the grade list, which the site says is not by HSK level
  errata/                          places the published pages disagree with themselves
  sources.json                     Wayback inventory: timestamps, digests, raw URLs, fallbacks
```

## Vocabulary

`vocabulary.csv` columns are `no`, `hanzi`, `pinyin`, `english`.

`no` is this project's entry number: the row's position in that level's Tanos list, counting from 1. The order is the order of the CSV download on Tanos. The source files had no number column.

`hanzi`, `pinyin` and `english` are the three published columns (`Hanzi (Simplified)` or `Hanzi (Traditional)`, `Pinyin`, `English`). The wording is the wording of the capture named in [`docs/provenance.md`](../docs/provenance.md).

The traditional file is Waller's traditional list, in the same order. Pinyin and English match the simplified row with the same `no`. Only `hanzi` changes. It is not a translation added here. Further languages would be new folders beside `traditional/`, and none have been added.

The same hanzi and pinyin can occur on more than one row when the English gloss differs. Those rows stay as published.

The level folders use the site's names: HSK 1 (Basic), HSK 2 (Elementary), HSK 3 (Intermediate), HSK 4 (Advanced). What those names refer to, and what the archive does not contain, is in [`docs/provenance.md`](../docs/provenance.md).

## Hanzi by grade

`grade-N.csv` columns are `no`, `hanzi`. One character per row, in the order on the list page. There is no pinyin and no English on that page. `no` restarts at 1 in each grade.

## Errata

[`errata/`](errata/README.md) records places a heading count and the characters on the page disagree. The character rows are the characters on the page.

## Sources

[`sources.json`](sources.json) is the archive inventory. [`docs/archive-inventory.md`](../docs/archive-inventory.md) is the same record in prose.

## Checks

From the repository root:

```bash
python3 tools/validate_csv.py
```

That prints the row counts.
