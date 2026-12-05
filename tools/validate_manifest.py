#!/usr/bin/env python3
"""Check data/manifest.json against the study files.

The repository-wide manifest lists HSK 1.0, 2.0 and 3.0, their levels,
sections, entry counts, and the fourteen gloss languages. This script fails
if those counts or language folders drift, if Arabic is not marked rtl, or
if the Tanos traditional/ folder is listed as a language. It also checks
that data/hsk3.0/manifest.json still agrees with the HSK 3.0 section.

usage: validate_manifest.py [DATA_ROOT]
"""
import csv
import json
import os
import sys

EDITION_IDS = ["hsk1.0", "hsk2.0", "hsk3.0"]
HSK1_LABELS = {
    "hsk1": "Basic",
    "hsk2": "Elementary",
    "hsk3": "Intermediate",
    "hsk4": "Advanced",
}
HSK1_LEVELS = ["hsk1", "hsk2", "hsk3", "hsk4"]
HSK2_LEVELS = ["L1", "L2", "L3", "L4", "L5", "L6"]
HSK3_LEVELS = ["L1", "L2", "L3", "L4", "L5", "L6", "L7-9"]
LEVEL_SECTIONS = {
    "hsk1.0": ["vocabulary"],
    "hsk2.0": ["vocabulary"],
    "hsk3.0": ["vocabulary", "characters", "syllables", "grammar"],
}
EDITION_SECTIONS = {
    "hsk1.0": ["vocabulary", "hanzi-by-grade"],
    "hsk2.0": ["vocabulary", "unofficial-hanzi"],
    "hsk3.0": ["vocabulary", "characters", "syllables", "grammar", "handwriting"],
}
NON_LEVEL_DIRS = {
    "hsk1.0": {"hanzi-by-grade"},
    "hsk2.0": {"hanzi"},
    "hsk3.0": {"handwriting"},
}
SECTION_FILES = {
    "vocabulary": ("vocabulary", "vocabulary.csv", "csv"),
    "characters": ("characters", "characters.csv", "csv"),
    "syllables": ("syllables", "syllables.csv", "csv"),
    "grammar": ("grammar", "grammar.json", "json"),
}
LANG_FIELDS = (
    "code",
    "folder",
    "name",
    "native_name",
    "direction",
    "complete",
    "vocabulary_complete",
    "grammar_complete",
)


def fail(errors, message):
    errors.append(message)


def load_json(path, errors):
    try:
        with open(path, encoding="utf-8") as handle:
            return json.load(handle)
    except (OSError, json.JSONDecodeError) as exc:
        fail(errors, f"{path}: {exc}")
        return None


def csv_rows(path, errors):
    try:
        with open(path, encoding="utf-8", newline="") as handle:
            rows = list(csv.reader(handle))
    except OSError as exc:
        fail(errors, f"{path}: {exc}")
        return None
    if len(rows) < 2:
        fail(errors, f"{path}: no data rows")
        return None
    return rows[1:]


def json_items(path, errors):
    data = load_json(path, errors)
    if data is None:
        return None
    if not isinstance(data, list):
        fail(errors, f"{path}: expected a list")
        return None
    return data


def dirs_in(path):
    if not os.path.isdir(path):
        return []
    return sorted(
        name for name in os.listdir(path) if os.path.isdir(os.path.join(path, name))
    )


def edition_by_id(manifest):
    found = {}
    for edition in manifest.get("editions", []):
        found[edition.get("id")] = edition
    return found


def check_languages(manifest, errors):
    languages = manifest.get("languages")
    if not isinstance(languages, list) or len(languages) != 14:
        fail(errors, f"languages: expected 14, got {languages!r}")
        return []
    folders = []
    codes = []
    for lang in languages:
        for field in LANG_FIELDS:
            if field not in lang:
                fail(errors, f"language {lang.get('code')}: missing {field}")
        folders.append(lang.get("folder"))
        codes.append(lang.get("code"))
        if lang.get("folder") == "traditional":
            fail(errors, "traditional is listed as a language")
        direction = lang.get("direction")
        if lang.get("folder") == "arabic":
            if direction != "rtl":
                fail(errors, "arabic must be marked rtl")
        elif direction != "ltr":
            fail(errors, f"{lang.get('folder')}: direction {direction}, expected ltr")
        if lang.get("complete") is not True:
            fail(errors, f"{lang.get('folder')}: complete is not true")
        if lang.get("vocabulary_complete") is not True:
            fail(errors, f"{lang.get('folder')}: vocabulary_complete is not true")
        if lang.get("grammar_complete") is not True:
            fail(errors, f"{lang.get('folder')}: grammar_complete is not true")
    if len(set(folders)) != 14:
        fail(errors, f"language folders are not unique: {folders}")
    if len(set(codes)) != 14:
        fail(errors, f"language codes are not unique: {codes}")
    if "ar" not in codes or "arabic" not in folders:
        fail(errors, "Arabic is missing from languages")
    return languages


def check_notes(manifest, errors):
    notes = manifest.get("notes")
    if not isinstance(notes, list) or not notes:
        fail(errors, "notes: expected a list describing traditional/")
        return
    blob = " ".join(str(item) for item in notes).lower()
    if "traditional" not in blob or "not a gloss language" not in blob:
        fail(errors, "notes must say vocabulary/traditional/ is not a gloss language")


def check_level_files(root, edition_id, level, languages, errors):
    level_dir = os.path.join(root, edition_id, level["id"])
    if not os.path.isdir(level_dir):
        fail(errors, f"{edition_id}/{level['id']}: missing directory")
        return
    expected_sections = LEVEL_SECTIONS[edition_id]
    got = level.get("sections")
    if not isinstance(got, dict) or list(got) != expected_sections:
        # dict order is insertion order, which JSON preserves
        fail(
            errors,
            f"{edition_id}/{level['id']}: sections {list(got) if isinstance(got, dict) else got}, "
            f"expected {expected_sections}",
        )
        return
    present_dirs = dirs_in(level_dir)
    expected_dirs = sorted(name for name, _, _ in (SECTION_FILES[key] for key in expected_sections))
    if present_dirs != expected_dirs:
        fail(errors, f"{edition_id}/{level['id']}: directories {present_dirs}, expected {expected_dirs}")
    folders = [lang["folder"] for lang in languages]
    for key in expected_sections:
        sub, filename, kind = SECTION_FILES[key]
        path = os.path.join(level_dir, sub, filename)
        if kind == "csv":
            body = csv_rows(path, errors)
            count = None if body is None else len(body)
        else:
            body = json_items(path, errors)
            count = None if body is None else len(body)
        if count is not None and count != got[key]:
            fail(errors, f"{path}: {count} entries, manifest {got[key]}")
        if key not in ("vocabulary", "grammar"):
            extra = dirs_in(os.path.join(level_dir, sub))
            if extra:
                fail(errors, f"{level_dir}/{sub}: unexpected folders {extra}")
        if key == "vocabulary" and body is not None:
            check_language_copies(
                os.path.join(level_dir, "vocabulary"),
                folders,
                count,
                "csv",
                edition_id == "hsk1.0",
                errors,
            )
        if key == "grammar" and body is not None:
            check_language_copies(
                os.path.join(level_dir, "grammar"),
                folders,
                count,
                "json",
                False,
                errors,
            )


def check_language_copies(directory, folders, master_count, kind, allow_traditional, errors):
    present = dirs_in(directory)
    expected = list(folders)
    if allow_traditional:
        expected = expected + ["traditional"]
    if sorted(present) != sorted(expected):
        fail(errors, f"{directory}: language folders {present}, expected {sorted(expected)}")
    if "traditional" in present and not allow_traditional:
        fail(errors, f"{directory}: traditional/ is not a language folder here")
    for folder in folders:
        if kind == "csv":
            path = os.path.join(directory, folder, "vocabulary.csv")
            body = csv_rows(path, errors)
        else:
            path = os.path.join(directory, folder, "grammar.json")
            body = json_items(path, errors)
        if body is not None and master_count is not None and len(body) != master_count:
            fail(errors, f"{path}: {len(body)} entries, master {master_count}")
    if allow_traditional and master_count is not None:
        path = os.path.join(directory, "traditional", "vocabulary.csv")
        body = csv_rows(path, errors)
        if body is not None and len(body) != master_count:
            fail(errors, f"{path}: {len(body)} entries, master {master_count}")


def check_hsk1(root, edition, errors):
    if edition.get("sections") != EDITION_SECTIONS["hsk1.0"]:
        fail(errors, f"hsk1.0 sections {edition.get('sections')}")
    levels = edition.get("levels") or []
    ids = [level.get("id") for level in levels]
    if ids != HSK1_LEVELS:
        fail(errors, f"hsk1.0 levels {ids}")
    for level in levels:
        label = HSK1_LABELS.get(level.get("id"))
        if level.get("label") != label:
            fail(errors, f"hsk1.0 {level.get('id')}: label {level.get('label')!r}, expected {label!r}")
    note = edition.get("not_a_language") or {}
    if note.get("folder") != "traditional":
        fail(errors, "hsk1.0 not_a_language.folder must be traditional")
    if "not a gloss language" not in str(note.get("note", "")).lower() and "not a language" not in str(note.get("note", "")).lower():
        fail(errors, "hsk1.0 not_a_language.note must say traditional/ is not a language")
    hanzi = edition.get("hanzi_by_grade") or {}
    path = os.path.join(root, "hsk1.0", hanzi.get("file", "hanzi-by-grade/hanzi.csv"))
    body = csv_rows(path, errors)
    if body is None:
        return
    grades = {}
    for row in body:
        if not row:
            fail(errors, f"{path}: empty row")
            continue
        grades[row[0]] = grades.get(row[0], 0) + 1
    if len(body) != hanzi.get("rows"):
        fail(errors, f"{path}: {len(body)} rows, manifest {hanzi.get('rows')}")
    if grades != hanzi.get("grades"):
        fail(errors, f"{path}: grades {grades}, manifest {hanzi.get('grades')}")


def check_hsk2(root, edition, errors):
    if edition.get("sections") != EDITION_SECTIONS["hsk2.0"]:
        fail(errors, f"hsk2.0 sections {edition.get('sections')}")
    if "not_a_language" in edition:
        fail(errors, "hsk2.0 must not declare not_a_language")
    if "hanzi_by_grade" in edition or "handwriting" in edition:
        fail(errors, "hsk2.0 must not declare hanzi-by-grade or handwriting")
    ids = [level.get("id") for level in edition.get("levels") or []]
    if ids != HSK2_LEVELS:
        fail(errors, f"hsk2.0 levels {ids}")
    for level, label in zip(edition.get("levels") or [], ["1", "2", "3", "4", "5", "6"]):
        if level.get("label") != label:
            fail(errors, f"hsk2.0 {level.get('id')}: label {level.get('label')!r}")
    hanzi = edition.get("unofficial_hanzi") or {}
    if "unofficial" not in str(hanzi.get("label", "")).lower():
        fail(errors, "hsk2.0 unofficial_hanzi label must say unofficial")
    path = os.path.join(root, "hsk2.0", hanzi.get("file", "hanzi/characters.csv"))
    body = csv_rows(path, errors)
    if body is not None:
        counts = {}
        for row in body:
            if len(row) < 3:
                fail(errors, f"{path}: short row {row}")
                continue
            counts[row[0]] = counts.get(row[0], 0) + 1
        if counts != hanzi.get("levels"):
            fail(errors, f"{path}: counts {counts}, manifest {hanzi.get('levels')}")


def check_hsk3(edition, hsk3_manifest, errors):
    if edition.get("sections") != EDITION_SECTIONS["hsk3.0"]:
        fail(errors, f"hsk3.0 sections {edition.get('sections')}")
    if edition.get("standard") != "GF 0025-2021":
        fail(errors, f"hsk3.0 standard {edition.get('standard')!r}")
    if "not_a_language" in edition:
        fail(errors, "hsk3.0 must not declare not_a_language")
    ids = [level.get("id") for level in edition.get("levels") or []]
    if ids != HSK3_LEVELS:
        fail(errors, f"hsk3.0 levels {ids}")
    handwriting = edition.get("handwriting") or {}
    if hsk3_manifest is None:
        return
    if hsk3_manifest.get("edition") != edition.get("name"):
        fail(errors, "hsk3.0/manifest.json edition name disagrees")
    if hsk3_manifest.get("standard") != edition.get("standard"):
        fail(errors, "hsk3.0/manifest.json standard disagrees")
    if hsk3_manifest.get("sections") != ["vocabulary", "characters", "syllables", "grammar"]:
        fail(errors, f"hsk3.0/manifest.json sections {hsk3_manifest.get('sections')}")
    old_levels = {item["id"]: item for item in hsk3_manifest.get("levels", [])}
    if list(old_levels) != HSK3_LEVELS:
        fail(errors, f"hsk3.0/manifest.json levels {list(old_levels)}")
    for level in edition.get("levels") or []:
        old = old_levels.get(level["id"])
        if old is None:
            fail(errors, f"hsk3.0/manifest.json missing {level['id']}")
            continue
        if old.get("band") != level.get("band") or old.get("standard_level") != level.get("standard_level"):
            fail(errors, f"{level['id']}: band or standard_level disagrees with hsk3.0/manifest.json")
        for key in LEVEL_SECTIONS["hsk3.0"]:
            if old.get(key) != level["sections"][key]:
                fail(
                    errors,
                    f"{level['id']} {key}: data/manifest.json {level['sections'][key]}, "
                    f"hsk3.0/manifest.json {old.get(key)}",
                )
    if hsk3_manifest.get("handwriting") != handwriting.get("bands"):
        fail(errors, "handwriting bands disagree with hsk3.0/manifest.json")


def check_handwriting(root, edition, errors):
    handwriting = edition.get("handwriting") or {}
    path = os.path.join(root, "hsk3.0", handwriting.get("file", "handwriting/characters.csv"))
    body = csv_rows(path, errors)
    if body is None:
        return
    bands = {}
    for row in body:
        if not row:
            fail(errors, f"{path}: empty row")
            continue
        bands[row[0]] = bands.get(row[0], 0) + 1
    if bands != handwriting.get("bands"):
        fail(errors, f"{path}: bands {bands}, manifest {handwriting.get('bands')}")


def check_hsk3_language_block(hsk3_manifest, languages, errors):
    if hsk3_manifest is None:
        return
    old = hsk3_manifest.get("languages") or []
    if [item.get("code") for item in old] != [item.get("code") for item in languages]:
        fail(errors, "hsk3.0/manifest.json language codes disagree")
        return
    for lang, previous in zip(languages, old):
        for field in LANG_FIELDS:
            if previous.get(field) != lang.get(field):
                fail(
                    errors,
                    f"hsk3.0/manifest.json language {lang.get('code')} {field}: "
                    f"{previous.get(field)!r} != {lang.get(field)!r}",
                )


def check_hsk3_language_counts(hsk3_manifest, edition, errors):
    if hsk3_manifest is None:
        return
    counts = {level["id"]: level["sections"] for level in edition["levels"]}
    for lang in hsk3_manifest.get("languages") or []:
        sections = lang.get("sections") or {}
        for kind in ("vocabulary", "grammar"):
            by_level = sections.get(kind) or {}
            if list(by_level) != HSK3_LEVELS:
                fail(errors, f"hsk3.0/manifest.json {lang.get('code')} {kind} levels {list(by_level)}")
                continue
            for level_id, info in by_level.items():
                entries = info.get("entries") if isinstance(info, dict) else None
                if entries != counts[level_id][kind]:
                    fail(
                        errors,
                        f"hsk3.0/manifest.json {lang.get('code')} {kind} {level_id}: "
                        f"{entries} entries, file count {counts[level_id][kind]}",
                    )
                if isinstance(info, dict) and info.get("complete") is not True:
                    fail(errors, f"hsk3.0/manifest.json {lang.get('code')} {kind} {level_id} is not complete")


def check_uncertain_glosses(root, manifest, languages, errors):
    flags = manifest.get("uncertain_glosses")
    if not isinstance(flags, list) or not flags:
        fail(errors, "uncertain_glosses: expected the 罗 flag")
        return
    luo = None
    for flag in flags:
        if flag.get("edition") == "hsk3.0" and flag.get("level") == "L7-9" and flag.get("no") == 2751:
            luo = flag
    if luo is None:
        fail(errors, "uncertain_glosses: missing hsk3.0 L7-9 row 2751")
        return
    if luo.get("hanzi") != "罗" or luo.get("section") != "vocabulary":
        fail(errors, f"uncertain_glosses 2751: {luo.get('hanzi')!r} {luo.get('section')!r}")
    if luo.get("except_folders") != ["korean"]:
        fail(errors, f"uncertain_glosses except_folders {luo.get('except_folders')}")
    if "uncertain" not in str(luo.get("explanation", "")).lower():
        fail(errors, "uncertain_glosses explanation must say the gloss is uncertain")
    path = os.path.join(root, "hsk3.0", "L7-9", "vocabulary", "vocabulary.csv")
    body = csv_rows(path, errors)
    if body is None or len(body) < 2751 or body[2750][1] != "罗":
        fail(errors, f"{path}: row 2751 is not 罗")
    except_folders = set(luo.get("except_folders") or [])
    for lang in languages:
        folder = lang.get("folder")
        gloss_path = os.path.join(root, "hsk3.0", "L7-9", "vocabulary", folder, "vocabulary.csv")
        gloss_body = csv_rows(gloss_path, errors)
        if gloss_body is None or len(gloss_body) < 2751:
            fail(errors, f"{gloss_path}: missing row 2751")
            continue
        gloss = gloss_body[2750][-1] if gloss_body[2750] else ""
        if folder in except_folders:
            if gloss.startswith("[?]"):
                fail(errors, f"{gloss_path}: Korean gloss should not carry the uncertainty mark")
        elif "[?]" not in gloss:
            fail(errors, f"{gloss_path}: row 2751 gloss should stay marked uncertain")


def check_tree_shape(root, errors):
    for edition_id, extra in NON_LEVEL_DIRS.items():
        path = os.path.join(root, edition_id)
        if not os.path.isdir(path):
            fail(errors, f"{edition_id}: missing directory")
            continue
        present = set(dirs_in(path))
        expected_levels = {
            "hsk1.0": HSK1_LEVELS,
            "hsk2.0": HSK2_LEVELS,
            "hsk3.0": HSK3_LEVELS,
        }[edition_id]
        if present != set(expected_levels) | extra:
            fail(errors, f"{edition_id}: directories {sorted(present)}")


def main():
    root = sys.argv[1] if len(sys.argv) > 1 else os.path.join(
        os.path.dirname(os.path.abspath(__file__)), "..", "data"
    )
    errors = []
    manifest = load_json(os.path.join(root, "manifest.json"), errors)
    hsk3_manifest = load_json(os.path.join(root, "hsk3.0", "manifest.json"), errors)
    if manifest is None:
        print("FAILED: manifest.json unreadable")
        return 1
    if manifest.get("schema_version") != 1:
        fail(errors, f"schema_version {manifest.get('schema_version')}")
    check_notes(manifest, errors)
    languages = check_languages(manifest, errors)
    editions = edition_by_id(manifest)
    if list(editions) != EDITION_IDS:
        fail(errors, f"editions {list(editions)}, expected {EDITION_IDS}")
    for edition_id in EDITION_IDS:
        edition = editions.get(edition_id)
        if not edition or not edition.get("name"):
            fail(errors, f"{edition_id}: missing name")
            continue
        for level in edition.get("levels") or []:
            if languages:
                check_level_files(root, edition_id, level, languages, errors)
    check_tree_shape(root, errors)
    if "hsk1.0" in editions:
        check_hsk1(root, editions["hsk1.0"], errors)
    if "hsk2.0" in editions:
        check_hsk2(root, editions["hsk2.0"], errors)
    if "hsk3.0" in editions:
        check_hsk3(editions["hsk3.0"], hsk3_manifest, errors)
        check_handwriting(root, editions["hsk3.0"], errors)
        check_hsk3_language_block(hsk3_manifest, languages, errors)
        check_hsk3_language_counts(hsk3_manifest, editions["hsk3.0"], errors)
    check_uncertain_glosses(root, manifest, languages, errors)
    arabic = next((lang.get("direction") for lang in languages if lang.get("code") == "ar"), "missing")
    print(f"languages={len(languages)} arabic={arabic}")
    for edition_id in EDITION_IDS:
        edition = editions.get(edition_id)
        if not edition:
            continue
        vocab = sum(level["sections"]["vocabulary"] for level in edition.get("levels") or [])
        print(f"{edition_id} {edition.get('name')} levels={len(edition.get('levels') or [])} manifest_vocabulary={vocab}")
    for message in errors[:40]:
        print("ERROR", message)
    if errors:
        print(f"FAILED: {len(errors)} errors")
        return 1
    print("OK")
    return 0


if __name__ == "__main__":
    sys.exit(main())
