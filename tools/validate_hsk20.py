#!/usr/bin/env python3
"""Validate the HSK 2.0 six-level lists and any project gloss files.

Master files are data/L1–L6/vocabulary/vocabulary.csv.
Language files, when present, must copy no, hanzi, traditional, pinyin, pos
and add a non-empty gloss. Pass --strict to fail while any of the 14
language files is missing.

usage: validate_hsk20.py [--strict] [DATA_ROOT]
"""
import csv
import os
import sys

LEVELS = ["L1", "L2", "L3", "L4", "L5", "L6"]
# Line counts of "HSK Official 2012 L*.txt", including repeated headwords.
EXPECTED = {"L1": 150, "L2": 152, "L3": 302, "L4": 600, "L5": 1300, "L6": 2500}
LANGS = [
    "english", "japanese", "german", "latin", "chinese", "chinese-traditional",
    "korean", "russian", "vietnamese", "greek", "hindi", "arabic", "kazakh", "mongolian",
]
MASTER = ["no", "hanzi", "traditional", "pinyin", "pos"]
HEADER = MASTER + ["gloss"]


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
    root = args[0] if args else os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "data", "hsk2.0")
    errors = []
    missing = []
    for level in LEVELS:
        path = os.path.join(root, level, "vocabulary", "vocabulary.csv")
        rows = load(path, errors)
        if not rows:
            continue
        if rows[0] != MASTER:
            fail(errors, f"{path}: header {rows[0]}")
            continue
        if len(rows) - 1 != EXPECTED[level]:
            fail(errors, f"{path}: {len(rows)-1} rows, expected {EXPECTED[level]}")
        print(f"{level} rows={len(rows)-1}")
        official = rows[1:]
        for folder in LANGS:
            gpath = os.path.join(root, level, "vocabulary", folder, "vocabulary.csv")
            if not os.path.exists(gpath):
                missing.append(f"{level}/{folder}")
                continue
            grows = load(gpath, errors)
            if not grows:
                continue
            if grows[0] != HEADER:
                fail(errors, f"{gpath}: header {grows[0]}")
                continue
            if len(grows) != len(rows):
                fail(errors, f"{gpath}: {len(grows)-1} rows, master {len(rows)-1}")
                continue
            for n, (base, row) in enumerate(zip(official, grows[1:]), 2):
                if row[:5] != base:
                    fail(errors, f"{gpath}:{n}: official columns differ")
                    break
                if not row[5].strip():
                    fail(errors, f"{gpath}:{n}: empty gloss")
                    break
            print(f"{level} {folder} rows={len(grows)-1}")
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
