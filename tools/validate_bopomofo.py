#!/usr/bin/env python3
"""Every pinyin syllable in the study lists must convert to Bopomofo.

usage: validate_bopomofo.py [DATA_ROOT]
"""
import csv
import json
import os
import sys

from bopomofo import convert


def fail(errors, message):
    errors.append(message)


def syllables_in(text):
    try:
        convert(text)
    except ValueError as exc:
        return str(exc)
    return None


def main():
    root = sys.argv[1] if len(sys.argv) > 1 else os.path.join(
        os.path.dirname(os.path.abspath(__file__)), "..", "data"
    )
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    errors = []
    checked = 0
    samples = {
        "mā": "ㄇㄚˉ",
        "má": "ㄇㄚˊ",
        "mǎ": "ㄇㄚˇ",
        "mà": "ㄇㄚˋ",
        "ma": "˙ㄇㄚ",
        "zhōng": "ㄓㄨㄥˉ",
        "nǚ": "ㄋㄩˇ",
        "lüè": "ㄌㄩㄝˋ",
        "xué": "ㄒㄩㄝˊ",
        "yuán": "ㄩㄢˊ",
        "wèi": "ㄨㄟˋ",
        "ér": "ㄦˊ",
        "yī": "ㄧˉ",
        "wǒ": "ㄨㄛˇ",
        "yánr": "ㄧㄢˊㄦ",
        "yā": "ㄧㄚˉ",
        "yáng": "ㄧㄤˊ",
        "yào": "ㄧㄠˋ",
        "yo": "˙ㄧㄛ",
        "āiyō": "ㄞˉㄧㄛˉ",
        "wánr": "ㄨㄢˊㄦ",
        "hng": "˙ㄏㄥ",
    }
    for src, want in samples.items():
        got = convert(src)
        if got != want:
            fail(errors, f"sample {src}: {got} != {want}")
    for edition in ("hsk1.0", "hsk2.0", "hsk3.0"):
        base = os.path.join(root, edition)
        for dirpath, _dirs, files in os.walk(base):
            for name in files:
                path = os.path.join(dirpath, name)
                if name == "vocabulary.csv":
                    with open(path, encoding="utf-8", newline="") as handle:
                        rows = list(csv.reader(handle))
                    if not rows or "pinyin" not in rows[0]:
                        continue
                    index = rows[0].index("pinyin")
                    for row in rows[1:]:
                        if index >= len(row) or not row[index].strip():
                            continue
                        checked += 1
                        problem = syllables_in(row[index])
                        if problem:
                            fail(errors, f"{path}: {row[index]} ({problem})")
                elif name == "syllables.csv":
                    with open(path, encoding="utf-8", newline="") as handle:
                        rows = list(csv.reader(handle))
                    if not rows or "syllable" not in rows[0]:
                        continue
                    index = rows[0].index("syllable")
                    for row in rows[1:]:
                        checked += 1
                        problem = syllables_in(row[index])
                        if problem:
                            fail(errors, f"{path}: {row[index]} ({problem})")
                elif name == "grammar.json":
                    try:
                        items = json.loads(open(path, encoding="utf-8").read())
                    except json.JSONDecodeError:
                        continue
                    if not isinstance(items, list):
                        continue
                    for item in items:
                        for example in item.get("examples") or []:
                            pinyin = example.get("pinyin") or ""
                            if not pinyin.strip():
                                continue
                            checked += 1
                            problem = syllables_in(pinyin)
                            if problem:
                                fail(errors, f"{path}: {pinyin} ({problem})")
    info_path = os.path.join(root, "hanzi", "hanzi-info.csv")
    if os.path.isfile(info_path):
        with open(info_path, encoding="utf-8", newline="") as handle:
            for row in csv.DictReader(handle):
                pinyin = (row.get("pinyin") or "").strip()
                if not pinyin:
                    continue
                checked += 1
                problem = syllables_in(pinyin)
                if problem:
                    fail(errors, f"{info_path}: {row.get('hanzi')} {pinyin} ({problem})")
    print(f"pinyin fields checked={checked}")
    for message in errors[:30]:
        print("ERROR", message)
    if errors:
        print(f"FAILED: {len(errors)} errors")
        return 1
    print("OK")
    return 0


if __name__ == "__main__":
    sys.exit(main())
