#!/usr/bin/env python3
"""Validate the recovered Tanos HSK lists.

Walks data/ (or DATA_ROOT):

  * HSK*/vocabulary/vocabulary.csv — simplified, columns no, hanzi, pinyin, english
  * HSK*/vocabulary/traditional/vocabulary.csv — the traditional list, same columns
  * hanzi-by-grade/grade-N.csv — columns no, hanzi

Checks UTF-8, the header, no empty fields, and that `no` runs 1..N in order.
A traditional file must carry the same `no`, pinyin and english as the
simplified file in the same level. Rows in data/errata/hanzi-grades.csv must
name a grade file, and characters_recovered must match that file. A heading
count that differs from the recovered characters is recorded there; it is not
a failure of the list.

Prints a row count for each file. Exit status 1 on any structural problem.

usage: validate_csv.py [DATA_ROOT]
"""
import csv
import os
import sys

VOCAB_HEADER = ["no", "hanzi", "pinyin", "english"]
HANZI_HEADER = ["no", "hanzi"]
ERRATA_HEADER = ["grade", "heading_count", "characters_recovered", "note"]


def load(path):
    # utf-8-sig so a BOM is visible as a failure rather than silently stripped
    with open(path, encoding="utf-8", newline="") as handle:
        return list(csv.reader(handle))


def check_numbers(rows, path, errors):
    """rows include the header. Returns the body, or None when the header is wrong."""
    if not rows or rows[0] != (VOCAB_HEADER if path.endswith("vocabulary.csv") else HANZI_HEADER):
        expected = VOCAB_HEADER if path.endswith("vocabulary.csv") else HANZI_HEADER
        errors.append(f"{path}: header is {rows[0] if rows else None}, expected {expected}")
        return None
    body = rows[1:]
    width = len(rows[0])
    for n, row in enumerate(body, 2):
        if len(row) != width:
            errors.append(f"{path}:{n}: {len(row)} columns, expected {width}")
            continue
        if any(not cell.strip() for cell in row):
            errors.append(f"{path}:{n}: empty field in {row}")
        if row[0] != str(n - 1):
            errors.append(f"{path}:{n}: no is {row[0]!r}, expected {n - 1}")
    return body


def main(argv):
    root = argv[1] if len(argv) > 1 else os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "data")
    errors = []

    levels = sorted(
        name for name in os.listdir(root)
        if name.startswith("HSK") and os.path.isdir(os.path.join(root, name))
    )
    if not levels:
        errors.append(f"{root}: no HSK level folders")

    for level in levels:
        simplified = os.path.join(root, level, "vocabulary", "vocabulary.csv")
        traditional = os.path.join(root, level, "vocabulary", "traditional", "vocabulary.csv")
        for path in (simplified, traditional):
            if not os.path.isfile(path):
                errors.append(f"{path}: missing")
        if not os.path.isfile(simplified):
            continue
        try:
            master = check_numbers(load(simplified), simplified, errors)
        except UnicodeError as exc:
            errors.append(f"{simplified}: {exc}")
            master = None
        if master is None:
            continue
        print(f"{level} vocabulary simplified  rows={len(master)}")
        if not os.path.isfile(traditional):
            continue
        try:
            copy = check_numbers(load(traditional), traditional, errors)
        except UnicodeError as exc:
            errors.append(f"{traditional}: {exc}")
            continue
        if copy is None:
            continue
        print(f"{level} vocabulary traditional rows={len(copy)}")
        if len(copy) != len(master):
            errors.append(f"{traditional}: {len(copy)} rows, simplified has {len(master)}")
        for n, (left, right) in enumerate(zip(master, copy), 2):
            # no, pinyin, english stay with the simplified row; hanzi is the traditional form
            if len(left) == 4 and len(right) == 4 and (left[0], left[2], left[3]) != (right[0], right[2], right[3]):
                errors.append(
                    f"{traditional}:{n}: no/pinyin/english differ from simplified: "
                    f"{[left[0], left[2], left[3]]} vs {[right[0], right[2], right[3]]}"
                )

    grade_dir = os.path.join(root, "hanzi-by-grade")
    grade_rows = {}
    if not os.path.isdir(grade_dir):
        errors.append(f"{grade_dir}: missing")
    else:
        names = sorted(name for name in os.listdir(grade_dir) if name.endswith(".csv"))
        if not names:
            errors.append(f"{grade_dir}: no grade files")
        for name in names:
            path = os.path.join(grade_dir, name)
            try:
                body = check_numbers(load(path), path, errors)
            except UnicodeError as exc:
                errors.append(f"{path}: {exc}")
                continue
            if body is None:
                continue
            for n, row in enumerate(body, 2):
                if len(row) == 2 and len(row[1]) != 1:
                    errors.append(f"{path}:{n}: hanzi is {row[1]!r}, expected one character")
            grade = name[len("grade-"):-len(".csv")]
            grade_rows[grade] = len(body)
            print(f"hanzi {name[:-4]:8} rows={len(body)}")

    errata = os.path.join(root, "errata", "hanzi-grades.csv")
    if os.path.isfile(errata):
        try:
            rows = load(errata)
        except UnicodeError as exc:
            errors.append(f"{errata}: {exc}")
            rows = []
        if not rows or rows[0] != ERRATA_HEADER:
            errors.append(f"{errata}: header is {rows[0] if rows else None}, expected {ERRATA_HEADER}")
        else:
            seen = set()
            for n, row in enumerate(rows[1:], 2):
                if len(row) != 4:
                    errors.append(f"{errata}:{n}: {len(row)} columns, expected 4")
                    continue
                grade, _heading, recovered, _note = row
                if grade in seen:
                    errors.append(f"{errata}:{n}: duplicate grade {grade}")
                seen.add(grade)
                if grade not in grade_rows:
                    errors.append(f"{errata}:{n}: no grade-{grade}.csv")
                    continue
                if recovered != str(grade_rows[grade]):
                    errors.append(
                        f"{errata}:{n}: characters_recovered is {recovered}, "
                        f"grade-{grade}.csv has {grade_rows[grade]}"
                    )
            print(f"errata hanzi-grades rows={len(rows) - 1}")

    for error in errors[:50]:
        print("ERROR", error)
    if len(errors) > 50:
        print(f"... {len(errors) - 50} more errors")
    if errors:
        print(f"FAILED: {len(errors)} errors")
        return 1
    print("OK")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
