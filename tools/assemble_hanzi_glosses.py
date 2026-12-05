#!/usr/bin/env python3
"""Join translated gloss parts onto data/hanzi/<folder>/gloss.csv.

Reads /tmp/hanzi-unique.tsv (id, english) and /tmp/hanzi-parts/out-*.tsv.
English glosses are copied from data/hanzi/hanzi-info.csv.
"""
import csv
import os
import sys

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
INFO = os.path.join(ROOT, "data", "hanzi", "hanzi-info.csv")
FOLDERS = (
    "arabic", "chinese", "chinese-traditional", "german", "greek", "hindi",
    "japanese", "kazakh", "korean", "latin", "mongolian", "russian", "vietnamese",
)
PARTS = "/tmp/hanzi-parts"
UNIQUE = "/tmp/hanzi-unique.tsv"


def main():
    english_by_id = {}
    for line in open(UNIQUE, encoding="utf-8"):
        gloss_id, english = line.rstrip("\n").split("\t", 1)
        english_by_id[gloss_id] = english
    translated = {folder: {} for folder in FOLDERS}
    seen_ids = []
    names = [name for name in os.listdir(PARTS) if name.startswith("out-") and name.endswith(".tsv")]
    # out-0.tsv and out-1.tsv also hold an earlier overlapping pass. Read the
    # later part files first so a duplicated id keeps that translation.
    names.sort(key=lambda name: (name in {"out-0.tsv", "out-1.tsv"}, name))
    for name in names:
        with open(os.path.join(PARTS, name), encoding="utf-8", newline="") as handle:
            for row in csv.DictReader(handle, delimiter="\t"):
                gloss_id = row["id"].strip()
                if gloss_id in seen_ids:
                    continue
                english = english_by_id.get(gloss_id)
                if english is None:
                    raise SystemExit(f"{name}: unknown id {gloss_id}")
                seen_ids.append(gloss_id)
                for folder in FOLDERS:
                    text = (row.get(folder) or "").strip()
                    if not text:
                        raise SystemExit(f"{name}: id {gloss_id} empty {folder}")
                    if "\n" in text or "\t" in text:
                        raise SystemExit(f"{name}: id {gloss_id} broken {folder}")
                    if english.startswith("[?]") and not text.startswith("[?]"):
                        text = "[?] " + text
                    translated[folder][english] = text
    missing = [i for i in english_by_id if i not in set(seen_ids)]
    if missing:
        raise SystemExit(f"missing {len(missing)} gloss ids, first {missing[:8]}")
    if len(seen_ids) != len(set(seen_ids)):
        raise SystemExit("duplicate gloss ids in the part files")
    info = list(csv.DictReader(open(INFO, encoding="utf-8")))
    targets = {"english": {row["hanzi"]: row["gloss"] for row in info}}
    for folder in FOLDERS:
        column = {}
        for row in info:
            gloss = row["gloss"]
            column[row["hanzi"]] = "" if not gloss else translated[folder][gloss]
        targets[folder] = column
    for folder, column in targets.items():
        directory = os.path.join(ROOT, "data", "hanzi", folder)
        os.makedirs(directory, exist_ok=True)
        path = os.path.join(directory, "gloss.csv")
        with open(path, "w", encoding="utf-8", newline="") as handle:
            writer = csv.writer(handle, lineterminator="\n")
            writer.writerow(["hanzi", "gloss"])
            for row in info:
                writer.writerow([row["hanzi"], column[row["hanzi"]]])
        print(f"wrote {path} {len(info)}")


if __name__ == "__main__":
    sys.exit(main())
