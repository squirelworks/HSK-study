#!/usr/bin/env python3
"""Derive an unofficial HSK 2.0 character list from the vocabulary files.

Each simplified character is placed at the first level whose vocabulary uses it.
The result is data/hsk2.0/hanzi/characters.csv. This is not an official list.

usage: build_hsk20_hanzi.py [--check]
"""
import csv
import os
import sys

LEVELS = ["L1", "L2", "L3", "L4", "L5", "L6"]


def is_han(ch):
    code = ord(ch)
    return 0x3400 <= code <= 0x9FFF or 0xF900 <= code <= 0xFAFF


def derive(root):
    seen = {}
    ordered = {level: [] for level in LEVELS}
    for level in LEVELS:
        path = os.path.join(root, level, "vocabulary", "vocabulary.csv")
        with open(path, encoding="utf-8", newline="") as handle:
            for row in csv.DictReader(handle):
                used = set()
                for ch in row["hanzi"]:
                    if not is_han(ch) or ch in used:
                        continue
                    used.add(ch)
                    if ch not in seen:
                        seen[ch] = level
                        ordered[level].append(ch)
    return ordered


def write_csv(path, ordered):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="") as handle:
        writer = csv.writer(handle, lineterminator="\n")
        writer.writerow(["level", "no", "hanzi"])
        for level in LEVELS:
            for number, ch in enumerate(ordered[level], 1):
                writer.writerow([level, number, ch])


def read_csv(path):
    with open(path, encoding="utf-8", newline="") as handle:
        return list(csv.reader(handle))


def main():
    root = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "data", "hsk2.0")
    dest = os.path.join(root, "hanzi", "characters.csv")
    ordered = derive(root)
    counts = {level: len(ordered[level]) for level in LEVELS}
    total = sum(counts.values())
    print(" ".join(f"{level}={counts[level]}" for level in LEVELS), f"total={total}")
    if "--check" in sys.argv:
        rows = read_csv(dest)
        expected = [["level", "no", "hanzi"]]
        for level in LEVELS:
            for number, ch in enumerate(ordered[level], 1):
                expected.append([level, str(number), ch])
        if rows != expected:
            print("FAILED: characters.csv does not match the vocabulary")
            return 1
        print("OK")
        return 0
    write_csv(dest, ordered)
    print(dest)
    return 0


if __name__ == "__main__":
    sys.exit(main())
