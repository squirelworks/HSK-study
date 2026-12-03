#!/usr/bin/env python3
"""Validate HSK 3.0 grammar explainers.

The English master is data/<level>/grammar/grammar.json. The same explainer
in each language is data/<level>/grammar/<language>/grammar.json. Formation,
Chinese examples and pinyin are shared. Meaning, notes and example
translations are the language text.

Usage:
  python3 tools/validate_grammar.py            # every level, all 14 languages
  python3 tools/validate_grammar.py --partial  # only files that have been started
"""
import json
import os
import re
import sys

LEVELS = ["L1", "L2", "L3", "L4", "L5", "L6", "L7-9"]
# English is the master file. The other thirteen are folders, in project order.
# An english/ copy is also required and must match the master text.
LANG_FOLDERS = [
    "english",
    "japanese",
    "german",
    "latin",
    "chinese",
    "chinese-traditional",
    "korean",
    "russian",
    "vietnamese",
    "greek",
    "hindi",
    "arabic",
    "kazakh",
    "mongolian",
]
TONE = re.compile(r"[āáǎàēéěèīíǐìōóǒòūúǔùǖǘǚǜĀÁǍÀĒÉĚÈĪÍǏÌŌÓǑÒŪÚǓÙ]")
CJK = re.compile(r"[\u4e00-\u9fff]")
# Scripts that should appear in every meaning and every example translation.
SCRIPT = {
    "japanese": re.compile(r"[\u3040-\u30ff]"),
    "korean": re.compile(r"[\uac00-\ud7af]"),
    "arabic": re.compile(r"[\u0600-\u06ff]"),
    "hindi": re.compile(r"[\u0900-\u097f]"),
    "greek": re.compile(r"[\u0370-\u03ff\u1f00-\u1fff]"),
    "russian": re.compile(r"[\u0400-\u04ff]"),
    "chinese": CJK,
    "chinese-traditional": CJK,
    "kazakh": re.compile(r"[\u0400-\u04ff]"),
    "mongolian": re.compile(r"[\u0400-\u04ff]"),
}
FILE_MARK = {
    "kazakh": re.compile(r"[әғқңөұүһіӘҒҚҢӨҰҮҺІ]"),
    "mongolian": re.compile(r"[өүӨҮ]"),
    "vietnamese": re.compile(r"[ăâêôơưđạảấầẩẫậắằẳẵặẹẻẽếềểễệọỏốồổỗộớờởỡợụủứừửữựỳỷỹ]"),
    "german": re.compile(r"[äöüÄÖÜß]"),
    "chinese-traditional": re.compile(r"[這還說語裡後對過發問時動書個國門東馬魚鳥頁飛無雲與為會學]"),
    "latin": re.compile(r"\best\b"),
}


def fail(errors, message):
    errors.append(message)


def load_json(path, errors):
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
        text = raw.decode("utf-8")
    except UnicodeDecodeError as exc:
        fail(errors, f"{path}: not UTF-8 ({exc})")
        return None
    try:
        data = json.loads(text)
    except json.JSONDecodeError as exc:
        fail(errors, f"{path}: {exc}")
        return None
    if not isinstance(data, list):
        fail(errors, f"{path}: expected a list")
        return None
    return data


def started(items):
    return any(str(item.get("meaning", "")).strip() for item in items)


def check_explainer(item, path, n, errors, script=None):
    label = f"{path}:{n} ({item.get('id')})"
    meaning = item.get("meaning")
    if not isinstance(meaning, str) or not meaning.strip():
        fail(errors, f"{label}: empty meaning")
    formation = item.get("formation")
    if not isinstance(formation, str) or not formation.strip():
        fail(errors, f"{label}: empty formation")
    notes = item.get("notes")
    if not isinstance(notes, list) or not notes:
        fail(errors, f"{label}: notes must be a non-empty list")
    elif any(not isinstance(note, str) or not note.strip() for note in notes):
        fail(errors, f"{label}: empty note")
    examples = item.get("examples")
    if not isinstance(examples, list) or not examples:
        fail(errors, f"{label}: examples must be a non-empty list")
        examples = []
    for i, ex in enumerate(examples, 1):
        if not isinstance(ex, dict):
            fail(errors, f"{label}: example {i} is not an object")
            continue
        zh = ex.get("zh", "")
        py = ex.get("pinyin", "")
        tr = ex.get("translation", "")
        if not isinstance(zh, str) or not CJK.search(zh or ""):
            fail(errors, f"{label}: example {i} zh")
        if not isinstance(py, str) or not TONE.search(py or ""):
            fail(errors, f"{label}: example {i} pinyin has no tone mark")
        if not isinstance(tr, str) or not tr.strip():
            fail(errors, f"{label}: example {i} translation")
        if script is not None and isinstance(tr, str) and not script.search(tr):
            fail(errors, f"{label}: example {i} translation is not in the language script")
    if script is not None and isinstance(meaning, str) and not script.search(meaning):
        fail(errors, f"{label}: meaning is not in the language script")
    related = item.get("related")
    if not isinstance(related, list):
        fail(errors, f"{label}: related must be a list")
        return []
    return related


def main():
    partial = "--partial" in sys.argv
    root = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "data", "hsk3.0")
    errors = []
    masters = {}
    known_ids = set()

    for level in LEVELS:
        path = os.path.join(root, level, "grammar", "grammar.json")
        items = load_json(path, errors)
        if items is None:
            continue
        masters[level] = items
        for n, item in enumerate(items, 1):
            if item.get("no") != n:
                fail(errors, f"{path}: no {item.get('no')!r} at position {n}")
            ident = item.get("id")
            if not ident or not item.get("pattern"):
                fail(errors, f"{path}: item {n} missing id or pattern")
            else:
                known_ids.add(ident)
            if started(items):
                check_explainer(item, path, n, errors)
                if item.get("review") != "original":
                    fail(errors, f"{path}: item {n} review {item.get('review')!r}, expected 'original'")

    for level, items in masters.items():
        if not started(items):
            if not partial:
                fail(errors, f"{level}: English explainers are not written")
            continue
        for n, item in enumerate(items, 1):
            for rel in item.get("related") or []:
                if rel not in known_ids:
                    fail(errors, f"{level} {item.get('id')}: related {rel} does not exist")
        print(f"{level} english rows={len(items)}")

        for folder in LANG_FOLDERS:
            path = os.path.join(root, level, "grammar", folder, "grammar.json")
            if not os.path.exists(path):
                if not partial:
                    fail(errors, f"{path}: missing")
                else:
                    print(f"{level} {folder} missing")
                continue
            copy = load_json(path, errors)
            if copy is None:
                continue
            if len(copy) != len(items):
                fail(errors, f"{path}: {len(copy)} items, master {len(items)}")
                continue
            script = SCRIPT.get(folder)
            for n, (master, item) in enumerate(zip(items, copy), 1):
                for key in ("id", "no", "standard_no", "level", "group", "category", "details", "pattern", "formation"):
                    if item.get(key) != master.get(key):
                        fail(errors, f"{path}:{n}: {key} differs from the master")
                        break
                if item.get("related") != master.get("related"):
                    fail(errors, f"{path}:{n}: related differs from the master")
                mex = master.get("examples") or []
                cex = item.get("examples") or []
                if len(mex) != len(cex):
                    fail(errors, f"{path}:{n}: example count {len(cex)} != {len(mex)}")
                else:
                    for i, (a, b) in enumerate(zip(mex, cex), 1):
                        if b.get("zh") != a.get("zh") or b.get("pinyin") != a.get("pinyin"):
                            fail(errors, f"{path}:{n}: example {i} zh/pinyin differs")
                if folder == "english":
                    if item.get("meaning") != master.get("meaning") or item.get("notes") != master.get("notes"):
                        fail(errors, f"{path}:{n}: English copy does not match the master")
                    for a, b in zip(mex, cex):
                        if a.get("translation") != b.get("translation"):
                            fail(errors, f"{path}:{n}: English translation does not match the master")
                else:
                    check_explainer(item, path, n, errors, script=script)
                    if item.get("meaning") == master.get("meaning"):
                        fail(errors, f"{path}:{n}: meaning still English")
                    if isinstance(item.get("notes"), list) and item.get("notes") == master.get("notes"):
                        fail(errors, f"{path}:{n}: notes still English")
                    for i, (a, b) in enumerate(zip(mex, cex), 1):
                        if b.get("translation") == a.get("translation"):
                            fail(errors, f"{path}:{n}: example {i} translation still English")
            mark = FILE_MARK.get(folder)
            if mark is not None:
                blob = json.dumps(copy, ensure_ascii=False)
                if not mark.search(blob):
                    fail(errors, f"{path}: missing the expected letters for {folder}")
            if folder == "chinese-traditional":
                zh_path = os.path.join(root, level, "grammar", "chinese", "grammar.json")
                if os.path.exists(zh_path):
                    zh_copy = load_json(zh_path, errors)
                    if zh_copy is not None and json.dumps(zh_copy, ensure_ascii=False) == json.dumps(copy, ensure_ascii=False):
                        fail(errors, f"{path}: traditional copy is identical to simplified")
            print(f"{level} {folder} rows={len(copy)}")

    for message in errors[:60]:
        print("ERROR", message)
    if errors:
        print(f"FAILED: {len(errors)} errors")
        return 1
    print("OK")
    return 0


if __name__ == "__main__":
    sys.exit(main())
