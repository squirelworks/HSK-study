#!/usr/bin/env python3
"""Validate the HSK 1.0 Tanos lists and any project gloss files.

The published lists are data/hsk1–hsk4 vocabulary (simplified and traditional).
English glosses must match the published Tanos wording. The other thirteen
language files are checked when present: same official columns, no empty gloss.
Pass --strict to fail while any of those thirteen files is still missing.

usage: validate_hsk10.py [--strict] [DATA_ROOT]
"""
import csv
import os
import sys

LEVELS = ["hsk1", "hsk2", "hsk3", "hsk4"]
LANGS = [
    "english", "japanese", "german", "latin", "chinese", "chinese-traditional",
    "korean", "russian", "vietnamese", "greek", "hindi", "arabic", "kazakh", "mongolian",
]
HEADER = ["no", "hanzi", "traditional", "pinyin", "pos", "gloss"]


def fail(errors, message):
    errors.append(message)


def load(path, errors):
    try:
        raw = open(path, "rb").read()
    except OSError as exc:
        fail(errors, f"{path}: {exc}")
        return None
    if raw.startswith(b"\xef\xbb\xbf"):
        fail(errors, f"{path}: UTF-8 BOM")
    if b"\r" in raw:
        fail(errors, f"{path}: CR line ending")
    try:
        raw.decode("utf-8")
    except UnicodeDecodeError as exc:
        fail(errors, f"{path}: not UTF-8 ({exc})")
        return None
    with open(path, encoding="utf-8", newline="") as handle:
        return list(csv.reader(handle))


def main():
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    strict = "--strict" in sys.argv
    root = args[0] if args else os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "data", "hsk1.0")
    errors = []
    missing = []
    for level in LEVELS:
        simp_path = os.path.join(root, level, "vocabulary", "vocabulary.csv")
        trad_path = os.path.join(root, level, "vocabulary", "traditional", "vocabulary.csv")
        simp = load(simp_path, errors)
        trad = load(trad_path, errors)
        if not simp or not trad:
            continue
        if simp[0] != ["no", "hanzi", "pinyin", "english"] or trad[0] != ["no", "hanzi", "pinyin", "english"]:
            fail(errors, f"{level}: published header changed")
            continue
        if len(simp) != len(trad):
            fail(errors, f"{level}: simplified {len(simp)-1} traditional {len(trad)-1}")
        print(f"{level} published rows={len(simp)-1}")
        eng_path = os.path.join(root, level, "vocabulary", "english", "vocabulary.csv")
        eng = load(eng_path, errors)
        if not eng:
            continue
        if eng[0] != HEADER:
            fail(errors, f"{eng_path}: header {eng[0]}")
            continue
        if len(eng) != len(simp):
            fail(errors, f"{eng_path}: {len(eng)-1} rows, published {len(simp)-1}")
        else:
            for n, (s, t, e) in enumerate(zip(simp[1:], trad[1:], eng[1:]), 2):
                if e != [s[0], s[1], t[1], s[2], "", s[3]]:
                    fail(errors, f"{eng_path}:{n}: English gloss is not the published Tanos text")
                    break
        for folder in LANGS:
            if folder == "english":
                continue
            path = os.path.join(root, level, "vocabulary", folder, "vocabulary.csv")
            if not os.path.exists(path):
                missing.append(f"{level}/{folder}")
                continue
            rows = load(path, errors)
            if not rows:
                continue
            if rows[0] != HEADER:
                fail(errors, f"{path}: header {rows[0]}")
                continue
            if len(rows) != len(simp):
                fail(errors, f"{path}: {len(rows)-1} rows, published {len(simp)-1}")
                continue
            for n, (s, t, row) in enumerate(zip(simp[1:], trad[1:], rows[1:]), 2):
                if row[:5] != [s[0], s[1], t[1], s[2], ""]:
                    fail(errors, f"{path}:{n}: official columns differ")
                    break
                if not row[5].strip():
                    fail(errors, f"{path}:{n}: empty gloss")
                    break
            print(f"{level} {folder} rows={len(rows)-1}")
    if missing:
        print(f"language files not created yet: {len(missing)}")
    for message in errors[:40]:
        print("ERROR", message)
    if errors or (strict and missing):
        print(f"FAILED: {len(errors)} errors, {len(missing)} missing language files")
        return 1
    print("OK")
    return 0


if __name__ == "__main__":
    sys.exit(main())
