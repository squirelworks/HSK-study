#!/usr/bin/env python3
"""Validate the HSK 3.0 master lists.

Checks data/L1 .. data/L6 and data/L7-9, plus data/handwriting/characters.csv,
against the counts in data/hsk3.0/manifest.json. Glosses and grammar explainers are
not required yet: an empty part of speech, or an empty grammar meaning, is
reported and does not fail the run.

usage: validate_hsk30.py [DATA_ROOT]
"""
import csv
import json
import os
import sys

LEVELS = ["L1", "L2", "L3", "L4", "L5", "L6", "L7-9"]
VOCAB_HEADER = ["no", "hanzi", "traditional", "pinyin", "pos"]
GLOSS_HEADER = VOCAB_HEADER + ["gloss"]
LANG_FOLDERS = [
    "english", "japanese", "german", "latin", "chinese", "chinese-traditional",
    "korean", "russian", "vietnamese", "greek", "hindi", "arabic", "kazakh", "mongolian",
]
RTL_FOLDERS = {"arabic"}
CHAR_HEADER = ["no", "hanzi"]
HAND_HEADER = ["band", "no", "hanzi"]


def fail(errors, message):
    errors.append(message)


def load_csv(path, errors):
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


def check_rows(rows, header, path, errors, key_cols):
    if not rows or rows[0] != header:
        fail(errors, f"{path}: header {rows[0] if rows else None}, expected {header}")
        return None
    body = rows[1:]
    for n, row in enumerate(body, 2):
        if len(row) != len(header):
            fail(errors, f"{path}:{n}: {len(row)} columns, expected {len(header)}")
            continue
        for col in key_cols:
            if not row[col].strip():
                fail(errors, f"{path}:{n}: empty {header[col]}")
                break
    return body


def main():
    root = sys.argv[1] if len(sys.argv) > 1 else os.path.join(
        os.path.dirname(os.path.abspath(__file__)), "..", "data", "hsk3.0"
    )
    errors = []
    manifest_path = os.path.join(root, "manifest.json")
    manifest = json.loads(open(manifest_path, encoding="utf-8").read())
    expected = {item["id"]: item for item in manifest["levels"]}
    empty_pos = 0
    empty_meaning = 0

    for level in LEVELS:
        vpath = os.path.join(root, level, "vocabulary", "vocabulary.csv")
        body = check_rows(load_csv(vpath, errors) or [], VOCAB_HEADER, vpath, errors, key_cols=(0, 1, 2, 3))
        if body is not None:
            for n, row in enumerate(body, 1):
                if row[0] != str(n):
                    fail(errors, f"{vpath}: no {row[0]!r} at position {n}")
                    break
                if not row[4].strip():
                    empty_pos += 1
            want = expected[level]["vocabulary"]
            if len(body) != want:
                fail(errors, f"{vpath}: {len(body)} rows, manifest {want}")
            print(f"{level} vocabulary rows={len(body)}")
            for folder in LANG_FOLDERS:
                lpath = os.path.join(root, level, "vocabulary", folder, "vocabulary.csv")
                if not os.path.exists(lpath):
                    fail(errors, f"{lpath}: missing gloss file")
                    continue
                lbody = check_rows(load_csv(lpath, errors) or [], GLOSS_HEADER, lpath, errors, key_cols=(0, 1, 2, 3, 5))
                if lbody is None:
                    continue
                if len(lbody) != len(body):
                    fail(errors, f"{lpath}: {len(lbody)} rows, master has {len(body)}")
                else:
                    for n, (src, row) in enumerate(zip(body, lbody), 2):
                        if row[:5] != src:
                            fail(errors, f"{lpath}:{n}: official columns differ from the master")
                            break
                print(f"{level} vocabulary {folder} rows={len(lbody)}")

        cpath = os.path.join(root, level, "characters", "characters.csv")
        cbody = check_rows(load_csv(cpath, errors) or [], CHAR_HEADER, cpath, errors, key_cols=(0, 1))
        if cbody is not None:
            for n, row in enumerate(cbody, 1):
                if row[0] != str(n):
                    fail(errors, f"{cpath}: no {row[0]!r} at position {n}")
                    break
                if len(row[1]) != 1:
                    fail(errors, f"{cpath}:{n}: hanzi {row[1]!r} is not one character")
                    break
            want = expected[level]["characters"]
            if len(cbody) != want:
                fail(errors, f"{cpath}: {len(cbody)} rows, manifest {want}")
            print(f"{level} characters rows={len(cbody)}")

        spath = os.path.join(root, level, "syllables", "syllables.csv")
        sbody = check_rows(
            load_csv(spath, errors) or [],
            ["no", "syllable", "example"],
            spath,
            errors,
            key_cols=(0, 1, 2),
        )
        if sbody is not None:
            for n, row in enumerate(sbody, 1):
                if row[0] != str(n):
                    fail(errors, f"{spath}: no {row[0]!r} at position {n}")
                    break
            want = expected[level].get("syllables")
            if want is not None and len(sbody) != want:
                fail(errors, f"{spath}: {len(sbody)} rows, manifest {want}")
            print(f"{level} syllables rows={len(sbody)}")

        gpath = os.path.join(root, level, "grammar", "grammar.json")
        try:
            items = json.loads(open(gpath, encoding="utf-8").read())
        except (OSError, json.JSONDecodeError) as exc:
            fail(errors, f"{gpath}: {exc}")
            items = None
        if isinstance(items, list):
            for n, item in enumerate(items, 1):
                if item.get("no") != n:
                    fail(errors, f"{gpath}: no {item.get('no')!r} at position {n}")
                    break
                if not item.get("id") or not item.get("pattern"):
                    fail(errors, f"{gpath}: item {n} missing id or pattern")
                    break
                if not str(item.get("meaning", "")).strip():
                    empty_meaning += 1
            want = expected[level]["grammar"]
            if len(items) != want:
                fail(errors, f"{gpath}: {len(items)} items, manifest {want}")
            print(f"{level} grammar rows={len(items)}")

    hpath = os.path.join(root, "handwriting", "characters.csv")
    hbody = check_rows(load_csv(hpath, errors) or [], HAND_HEADER, hpath, errors, key_cols=(0, 1, 2))
    if hbody is not None:
        bands = {}
        for row in hbody:
            bands.setdefault(row[0], []).append(row)
        for band, rows in bands.items():
            for n, row in enumerate(rows, 1):
                if row[1] != str(n):
                    fail(errors, f"{hpath}: {band} no {row[1]!r} at position {n}")
                    break
                if len(row[2]) != 1:
                    fail(errors, f"{hpath}: {band} hanzi {row[2]!r}")
                    break
            want = manifest.get("handwriting", {}).get(band)
            print(f"handwriting {band} rows={len(rows)}")
            if want is not None and len(rows) != want:
                fail(errors, f"{hpath}: {band} has {len(rows)}, manifest {want}")

    for lang in manifest.get("languages", []):
        folder = lang.get("folder")
        if folder in RTL_FOLDERS and lang.get("direction") != "rtl":
            fail(errors, f"manifest: {folder} must be marked rtl")
        if folder == "arabic" and lang.get("direction") == "rtl":
            print("arabic direction=rtl")

    print(f"empty part-of-speech cells: {empty_pos}")
    print(f"grammar items without a meaning yet: {empty_meaning}")
    for message in errors[:40]:
        print("ERROR", message)
    if errors:
        print(f"FAILED: {len(errors)} errors")
        return 1
    print("OK")
    return 0


if __name__ == "__main__":
    sys.exit(main())
