#!/usr/bin/env python3
"""Validate the recovered HSK lists.

For each level under data/hsk*/vocabulary/:
  * vocabulary.csv (simplified hanzi) and traditional/vocabulary.csv
    are UTF-8, with no BOM, LF line endings, the header
    no,hanzi,pinyin,english, no empty fields and no ragged rows;
  * no runs 1..N in order;
  * the traditional file has the same no, pinyin and English on each row.

For data/hanzi-by-grade/hanzi.csv:
  * header grade,no,hanzi;
  * grades are contiguous groups in ascending order;
  * within a grade, no runs 1..N and hanzi is a single character.

Prints row counts. The expected counts are not hardcoded. When
data/sources.json gives a row count for a data file, that count must match
the file. Exit status 1 on any problem.

usage: validate_csv.py [DATA_ROOT]
"""
import csv
import json
import os
import sys

VOCAB_HEADER = ["no", "hanzi", "pinyin", "english"]
HANZI_HEADER = ["grade", "no", "hanzi"]


def fail(errors, message):
    errors.append(message)


def read_bytes(path, errors):
    try:
        data = open(path, "rb").read()
    except OSError as exc:
        fail(errors, f"{path}: {exc}")
        return None
    if data.startswith(b"\xef\xbb\xbf"):
        fail(errors, f"{path}: UTF-8 BOM")
    if b"\r" in data:
        fail(errors, f"{path}: CR line ending")
    try:
        data.decode("utf-8")
    except UnicodeDecodeError as exc:
        fail(errors, f"{path}: not UTF-8 ({exc})")
        return None
    return data


def load_csv(path, errors):
    raw = read_bytes(path, errors)
    if raw is None:
        return None
    with open(path, encoding="utf-8", newline="") as handle:
        return list(csv.reader(handle))


def check_header(rows, header, path, errors):
    if not rows or rows[0] != header:
        fail(errors, f"{path}: header is {rows[0] if rows else None}, expected {header}")
        return None
    body = rows[1:]
    for n, row in enumerate(body, 2):
        if len(row) != len(header):
            fail(errors, f"{path}:{n}: {len(row)} columns, expected {len(header)}")
        elif any(not cell.strip() for cell in row):
            fail(errors, f"{path}:{n}: empty field in {row}")
    return body


def check_sequence(body, path, errors, column=0):
    for n, row in enumerate(body, 2):
        if len(row) <= column:
            continue
        expected = str(n - 1)
        if row[column] != expected:
            fail(errors, f"{path}:{n}: no is {row[column]!r}, expected {expected}")
            return


def main():
    root = sys.argv[1] if len(sys.argv) > 1 else os.path.join(
        os.path.dirname(os.path.abspath(__file__)), "..", "data", "hsk1.0"
    )
    errors = []
    counts = {}

    levels = sorted(
        name for name in os.listdir(root)
        if name.startswith("hsk") and os.path.isdir(os.path.join(root, name))
    )
    if not levels:
        fail(errors, f"{root}: no hsk* level folders")

    for level in levels:
        simple_path = os.path.join(root, level, "vocabulary", "vocabulary.csv")
        trad_path = os.path.join(root, level, "vocabulary", "traditional", "vocabulary.csv")
        simple = load_csv(simple_path, errors)
        trad = load_csv(trad_path, errors)
        if simple is None or trad is None:
            continue
        simple_body = check_header(simple, VOCAB_HEADER, simple_path, errors)
        trad_body = check_header(trad, VOCAB_HEADER, trad_path, errors)
        if simple_body is None or trad_body is None:
            continue
        check_sequence(simple_body, simple_path, errors)
        check_sequence(trad_body, trad_path, errors)
        if len(simple_body) != len(trad_body):
            fail(errors, f"{level}: simplified has {len(simple_body)} rows, traditional has {len(trad_body)}")
        else:
            for n, (a, b) in enumerate(zip(simple_body, trad_body), 2):
                if len(a) != 4 or len(b) != 4:
                    continue
                if (a[0], a[2], a[3]) != (b[0], b[2], b[3]):
                    fail(errors, f"{trad_path}:{n}: no/pinyin/english differ from simplified: {a} vs {b}")
                    break
        counts[f"data/hsk1.0/{level}/vocabulary/vocabulary.csv"] = len(simple_body)
        counts[f"data/hsk1.0/{level}/vocabulary/traditional/vocabulary.csv"] = len(trad_body)
        print(f"{level} vocabulary simplified rows={len(simple_body)} traditional rows={len(trad_body)}")

    body = None
    hanzi_path = os.path.join(root, "hanzi-by-grade", "hanzi.csv")
    hanzi = load_csv(hanzi_path, errors)
    if hanzi is not None:
        body = check_header(hanzi, HANZI_HEADER, hanzi_path, errors)
        if body is not None:
            current = None
            group = []
            groups = []

            def close_group():
                if current is None:
                    return
                check_sequence(group, f"{hanzi_path} grade {current}", errors, column=1)
                for row in group:
                    if len(row) == 3 and len(row[2]) != 1:
                        fail(errors, f"{hanzi_path}: grade {current} hanzi is not one character: {row[2]!r}")
                        break
                groups.append((current, len(group)))

            for row in body:
                if len(row) != 3:
                    continue
                grade = row[0]
                if grade != current:
                    if current is not None and grade < current:
                        fail(errors, f"{hanzi_path}: grade {grade} follows grade {current}")
                    close_group()
                    current = grade
                    group = []
                group.append(row)
            close_group()
            for grade, n in groups:
                print(f"hanzi-by-grade grade {grade} rows={n}")
            counts["data/hsk1.0/hanzi-by-grade/hanzi.csv"] = len(body)
            print(f"hanzi-by-grade rows={len(body)}")

    sources_path = os.path.join(root, "sources.json")
    if os.path.exists(sources_path):
        try:
            sources = json.loads(open(sources_path, encoding="utf-8").read())
        except json.JSONDecodeError as exc:
            fail(errors, f"{sources_path}: {exc}")
            sources = None
        if isinstance(sources, dict):
            for item in sources.get("items", []):
                rel = item.get("data_file")
                if not rel or "rows" not in item:
                    continue
                got = counts.get(rel)
                if got is None:
                    fail(errors, f"{sources_path}: {rel} is not a validated data file")
                elif got != item["rows"]:
                    fail(errors, f"{sources_path}: {rel} records {item['rows']} rows, file has {got}")
                recovered = item.get("recovered_counts")
                if recovered and rel == "data/hsk1.0/hanzi-by-grade/hanzi.csv":
                    file_counts = {}
                    for row in body or []:
                        if len(row) == 3:
                            file_counts[row[0]] = file_counts.get(row[0], 0) + 1
                    for grade, n in recovered.items():
                        if file_counts.get(str(grade)) != n:
                            fail(errors, f"{sources_path}: grade {grade} records {n}, file has {file_counts.get(str(grade))}")

    for message in errors[:50]:
        print("ERROR", message)
    if len(errors) > 50:
        print(f"... {len(errors) - 50} more errors")
    if errors:
        print(f"FAILED: {len(errors)} errors")
        return 1
    print("OK")
    return 0


if __name__ == "__main__":
    sys.exit(main())
