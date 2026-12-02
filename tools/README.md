# tools

`validate_csv.py` checks the lists in [`data/`](../data/README.md).

```bash
python3 tools/validate_csv.py
```

It prints a row count for each file and exits 1 if a file is not UTF-8, a field is empty, `no` is not 1..N in order, a traditional vocabulary row disagrees with the simplified row on `no`, pinyin or English, or an errata row names the wrong number of characters. It uses the Python 3 standard library.

`tests/test_validate.py` runs the same checks on small temporary fixtures.

PDFs are not built here. If a generator is added later, it should write under `dist/` (gitignored) and leave the PDFs uncommitted.
