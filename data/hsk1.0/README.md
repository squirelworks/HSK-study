# data

The recovered Tanos HSK lists. Everything here is a document (CSV or JSON). PDFs are not generated yet; when they are, they are not committed.

## Layout

```
data/hsk1.0/
  hsk1/ hsk2/ hsk3/ hsk4/     one folder per band, as the site numbered them
    vocabulary/
      vocabulary.csv            simplified hanzi, pinyin, English
      traditional/vocabulary.csv
  hanzi-by-grade/
    hanzi.csv                   traditional characters by school grade
  sources.json                  capture used for each file, and the pages that were not parsed
```

`hsk1` is Basic, `hsk2` Elementary, `hsk3` Intermediate, `hsk4` Advanced. The names are the ones on the site. The lists are kept as separate bands. They are not merged into the cumulative totals printed on the about page.

There is no `english/` folder. The English gloss is part of the list Tanos published, so it sits in the vocabulary file. A later translation would be a folder next to `traditional/`, changing only the gloss, and keeping `no`, hanzi and pinyin. `traditional/` is the traditional-character list, not a translation: its pinyin and English match the simplified file row for row.

## Columns

Vocabulary:

- `no` — position in the Tanos list for that level and script, from 1. Added here. The same entry has the same `no` in the simplified and traditional files.
- `hanzi` — simplified in `vocabulary.csv`, traditional in `traditional/vocabulary.csv`. The source headers were "Hanzi (Simplified)" and "Hanzi (Traditional)".
- `pinyin` — as published, including tone marks and any spaces inside the cell.
- `english` — the gloss as published.

Hanzi by grade:

- `grade` — the grade heading on the page, 1 to 9.
- `no` — position within that grade, from 1.
- `hanzi` — one character, in the order printed. No reading or gloss was on the page, and none was added.

The same hanzi and pinyin can occur on more than one row, with a different gloss, and a headword can occur in more than one level. Both are how the lists were published.

## Checks

From the repository root:

```bash
python3 tools/validate_csv.py
```

The command prints the row counts. It does not contain those counts itself. It checks UTF-8, headers, empty fields, numbering, and that the traditional list still matches the simplified list on `no`, pinyin and English.
