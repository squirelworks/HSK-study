#!/usr/bin/env python3
"""Every character in the study lists has one shared Unihan row and one gloss per language.

usage: validate_hanzi_info.py [DATA_ROOT]
"""
import csv
import os
import sys

FOLDERS = (
    "english", "arabic", "chinese", "chinese-traditional", "german", "greek",
    "hindi", "japanese", "kazakh", "korean", "latin", "mongolian", "russian", "vietnamese",
)
# Unihan 18.0.0 has no kDefinition for these. 矽's only definition is an obsolete-form note.
UNCERTAIN = set("扙潻腄鏍颲矽")


def fail(errors, message):
    errors.append(message)


def read_rows(path):
    with open(path, encoding="utf-8", newline="") as handle:
        return list(csv.DictReader(handle))


def listed(root):
    found = []
    paths = [
        os.path.join(root, "hsk1.0", "hanzi-by-grade", "hanzi.csv"),
        os.path.join(root, "hsk2.0", "hanzi", "characters.csv"),
        os.path.join(root, "hsk3.0", "handwriting", "characters.csv"),
    ]
    for level in ("L1", "L2", "L3", "L4", "L5", "L6", "L7-9"):
        paths.append(os.path.join(root, "hsk3.0", level, "characters", "characters.csv"))
    for path in paths:
        for row in read_rows(path):
            found.append((path, row))
    return found


def main():
    root = sys.argv[1] if len(sys.argv) > 1 else os.path.join(
        os.path.dirname(os.path.abspath(__file__)), "..", "data"
    )
    errors = []
    info_path = os.path.join(root, "hanzi", "hanzi-info.csv")
    info = read_rows(info_path)
    by_char = {}
    for row in info:
        char = row.get("hanzi", "")
        if char in by_char:
            fail(errors, f"duplicate hanzi-info {char}")
        if not (row.get("pinyin") or "").strip():
            fail(errors, f"{char}: missing pinyin")
        by_char[char] = row
    occurrences = listed(root)
    characters = []
    seen = set()
    for _path, row in occurrences:
        char = row["hanzi"]
        if char not in seen:
            seen.add(char)
            characters.append(char)
        if char not in by_char:
            fail(errors, f"listed character missing from hanzi-info: {char}")
    extra = set(by_char) - seen
    if extra:
        fail(errors, f"hanzi-info has {len(extra)} characters that are not in a list")
    missing_gloss = [char for char, row in by_char.items() if not (row.get("gloss") or "").strip()]
    unexpected = [char for char in missing_gloss if char not in UNCERTAIN]
    absent = [char for char in UNCERTAIN if char not in missing_gloss and char != "矽"]
    if unexpected:
        fail(errors, f"unexpected empty glosses: {''.join(unexpected)}")
    if absent:
        fail(errors, f"expected an empty gloss for: {''.join(absent)}")
    silicon = by_char.get("矽", {})
    if silicon and not (silicon.get("gloss") or "").startswith("[?]"):
        fail(errors, "矽 gloss should stay marked uncertain")
    for folder in FOLDERS:
        path = os.path.join(root, "hanzi", folder, "gloss.csv")
        if not os.path.isfile(path):
            fail(errors, f"missing {path}")
            continue
        glosses = read_rows(path)
        got = {}
        for row in glosses:
            char = row.get("hanzi", "")
            if char in got:
                fail(errors, f"{folder}: duplicate {char}")
            got[char] = (row.get("gloss") or "").strip()
        if set(got) != seen:
            fail(errors, f"{folder}: gloss rows {len(got)} expected {len(seen)}")
        for char in seen:
            gloss = got.get(char, "")
            if char in UNCERTAIN and char != "矽":
                if gloss:
                    fail(errors, f"{folder}: {char} should have no invented gloss")
            elif char == "矽":
                if not gloss.startswith("[?]"):
                    fail(errors, f"{folder}: 矽 should be marked [?]")
            elif not gloss:
                fail(errors, f"{folder}: {char} missing gloss")
    print(f"characters={len(seen)} without_meaning={len(missing_gloss)} {''.join(missing_gloss)}")
    for message in errors[:40]:
        print("ERROR", message)
    if errors:
        print(f"FAILED: {len(errors)} errors")
        return 1
    print("OK")
    return 0


if __name__ == "__main__":
    sys.exit(main())
