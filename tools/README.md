# tools

`validate_csv.py` checks the lists in `data/`. From the repository root:

```bash
python3 tools/validate_csv.py
```

It prints a row count per level and per hanzi grade, then `OK`. It checks encoding, headers, empty fields, the `no` sequence, and that each traditional vocabulary file still agrees with the simplified file. Counts live in the files and in `data/sources.json`, not in this script.

`generate_pdfs.py` writes one PDF per language, level, and section (vocabulary, characters, grammar) under `dist/` by default. `dist/` is gitignored. `make_release.py` writes the same PDFs, a zip, `SHA256SUMS.txt`, and `RELEASE-NOTES.md` to a directory outside the repository. It prints a `gh release create` command and does not run it, and it does not create a tag.

```bash
python3 tools/generate_pdfs.py --language english --output /tmp/hsk-pdfs
python3 tools/make_release.py english --output ~/hsk-release
```

`.github/workflows/ci.yml` runs the validators, including gloss coverage for all 14 languages. It does not build PDFs.
