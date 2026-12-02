# tools

`validate_csv.py` checks the lists in `data/`. From the repository root:

```bash
python3 tools/validate_csv.py
```

It prints a row count per level and per hanzi grade, then `OK`. It checks encoding, headers, empty fields, the `no` sequence, and that each traditional vocabulary file still agrees with the simplified file. Counts live in the files and in `data/sources.json`, not in this script.

There is no PDF generator and no release script yet. JLPT-study builds PDFs into `dist/` and does not commit them. The same rule applies here when a generator is added. `.github/workflows/ci.yml` runs this validator only.
