# Unofficial HSK 2.0 hanzi

This list is **unofficial, derived from the vocabulary lists**. HSK 2.0 has no official character syllabus. `characters.csv` is built by `tools/build_hsk20_hanzi.py` from `data/hsk2.0/L1`–`L6/vocabulary/vocabulary.csv`.

## Counting rules

- Only the simplified `hanzi` column is read. Traditional forms are not added as extra characters.
- A character is a Han code point (CJK Unified Ideographs, Extension A, or Compatibility Ideographs).
- Each character is placed at the first level, in file order, whose vocabulary contains it. Later levels do not list it again.
- Repeated headwords (L2 对, L3 花 and 只) do not add a second character.
- `no` restarts at 1 inside each level.

## Counts

| Level | This file | Community cross-check |
| --- | --- | --- |
| L1 | 174 | 176 |
| L2 | 173 | 176 |
| L3 | 270 | 269 |
| L4 | 447 | 446 |
| L5 | 621 | 620 |
| L6 | 978 | 976 |
| Total | 2,663 | 2,663 |

The total matches the community derivations (becky82/mteh and leonsilicon/hsk2.0). The per-level split differs by a few characters. Those lists use their own first-seen assignment. This file follows the vocabulary in this repository, including the extra L2 and L3 rows, and the counts were not edited to match 176/176/269/446/620/976.

Regenerate with `python3 tools/build_hsk20_hanzi.py`. `python3 tools/build_hsk20_hanzi.py --check` fails if the CSV drifts from the vocabulary.
