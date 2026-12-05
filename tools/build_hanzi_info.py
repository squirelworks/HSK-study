#!/usr/bin/env python3
"""Build data/hanzi/hanzi-info.csv from Unicode Unihan.

Readings: kMandarin first, then extra readings from kHanyuPinyin.
Traditional forms: kTraditionalVariant, omitting the character itself.
English gloss: kDefinition, shortened. Characters with no kDefinition are
left blank and listed in data/hanzi/uncertain.txt.

The Unihan zip is not committed. Pass its path, or place it at
raw/unihan-18.0.0.zip. Unicode 18.0.0 SHA-256:
4c93ea9c1f636451729a840978f1667a53886af37ba854fdcce109721c63d43e

usage: build_hanzi_info.py [UNIHAN_ZIP]
"""
import csv
import hashlib
import os
import re
import sys
import zipfile

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
DATA = os.path.join(ROOT, "data")
OUT = os.path.join(DATA, "hanzi", "hanzi-info.csv")
EXPECTED_SHA = "4c93ea9c1f636451729a840978f1667a53886af37ba854fdcce109721c63d43e"


def listed_characters():
    found = []
    paths = [
        os.path.join(DATA, "hsk1.0", "hanzi-by-grade", "hanzi.csv"),
        os.path.join(DATA, "hsk2.0", "hanzi", "characters.csv"),
        os.path.join(DATA, "hsk3.0", "handwriting", "characters.csv"),
    ]
    for level in ("L1", "L2", "L3", "L4", "L5", "L6", "L7-9"):
        paths.append(os.path.join(DATA, "hsk3.0", level, "characters", "characters.csv"))
    for path in paths:
        with open(path, encoding="utf-8", newline="") as handle:
            for row in csv.DictReader(handle):
                found.append(row["hanzi"])
    return list(dict.fromkeys(found))


def load_fields(zip_path, needed):
    want = {"kMandarin", "kHanyuPinyin", "kDefinition", "kTraditionalVariant"}
    fields = {ch: {} for ch in needed}
    files = {
        "Unihan_Readings.txt": {"kMandarin", "kHanyuPinyin", "kDefinition"},
        "Unihan_Variants.txt": {"kTraditionalVariant"},
    }
    with zipfile.ZipFile(zip_path) as archive:
        for name, keys in files.items():
            for line in archive.read(name).decode("utf-8").splitlines():
                if not line.startswith("U+"):
                    continue
                codepoint, key, value = line.split("\t", 2)
                if key not in keys:
                    continue
                char = chr(int(codepoint[2:], 16))
                if char in fields and key in want:
                    fields[char][key] = value
    return fields


def extra_readings(hanyu):
    readings = []
    for chunk in (hanyu or "").split():
        if ":" not in chunk:
            continue
        _, pinyin = chunk.split(":", 1)
        for reading in pinyin.split(","):
            reading = reading.strip()
            if reading:
                readings.append(reading)
    return readings


def readings_of(mandarin, hanyu):
    ordered = []
    seen = set()
    for reading in (mandarin or "").split() + extra_readings(hanyu):
        if reading not in seen:
            seen.add(reading)
            ordered.append(reading)
    return " ".join(ordered)


def traditional_of(char, field):
    forms = []
    for token in (field or "").split():
        if not token.startswith("U+"):
            continue
        other = chr(int(token[2:], 16))
        if other != char and other not in forms:
            forms.append(other)
    return " ".join(forms)


def short_gloss(definition):
    text = re.sub(r"\([^)]*\)", " ", definition or "")
    parts = []
    for segment in text.split(";"):
        segment = re.sub(r"\s+", " ", segment).strip(" ,")
        if not segment:
            continue
        if re.search(r"Kangxi radical|radical \d+", segment, re.I):
            continue
        parts.append(segment)
    gloss = "; ".join(parts[:2])
    if not gloss:
        gloss = re.sub(r"\s+", " ", re.sub(r"[()]", " ", definition or "")).strip(" ,;")
    if len(gloss) > 72:
        gloss = gloss[:72].rsplit(" ", 1)[0].rstrip(" ,;")
    return gloss


def main():
    zip_path = sys.argv[1] if len(sys.argv) > 1 else os.path.join(ROOT, "raw", "unihan-18.0.0.zip")
    if not os.path.isfile(zip_path):
        raise SystemExit(f"missing {zip_path}")
    digest = hashlib.sha256(open(zip_path, "rb").read()).hexdigest()
    if digest != EXPECTED_SHA:
        raise SystemExit(f"Unihan SHA-256 {digest} != {EXPECTED_SHA}")
    characters = listed_characters()
    fields = load_fields(zip_path, set(characters))
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    missing = []
    with open(OUT, "w", encoding="utf-8", newline="") as handle:
        writer = csv.writer(handle, lineterminator="\n")
        writer.writerow(["hanzi", "pinyin", "traditional", "gloss"])
        for char in sorted(characters, key=ord):
            info = fields[char]
            gloss = short_gloss(info.get("kDefinition", ""))
            if not gloss:
                missing.append(char)
            writer.writerow([
                char,
                readings_of(info.get("kMandarin", ""), info.get("kHanyuPinyin", "")),
                traditional_of(char, info.get("kTraditionalVariant", "")),
                gloss,
            ])
    print(f"wrote {OUT} characters={len(characters)} without_gloss={len(missing)} {''.join(missing)}")
    print(f"Unihan SHA-256 {digest}")


if __name__ == "__main__":
    main()
