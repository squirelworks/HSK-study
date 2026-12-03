#!/usr/bin/env python3
"""Build HSK 3.0 study PDFs. Output is never committed."""
from __future__ import annotations

import csv
import html
import json
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parent.parent
DATA_ROOT = REPO_ROOT / "data" / "hsk3.0"
LEVELS = ["L1", "L2", "L3", "L4", "L5", "L6", "L7-9"]
SECTIONS = ("vocabulary", "characters", "grammar")

FONT_STACK = {
    "chinese": '"Noto Sans CJK SC", "Noto Sans CJK JP", "Droid Sans Fallback", "Noto Sans"',
    "chinese-traditional": '"Noto Sans CJK TC", "Noto Sans CJK SC", "Droid Sans Fallback", "Noto Sans"',
    "japanese": '"Noto Sans CJK JP", "Noto Sans CJK SC", "Droid Sans Fallback", "Noto Sans"',
    "korean": '"Noto Sans CJK KR", "Noto Sans CJK SC", "Droid Sans Fallback", "Noto Sans"',
    "arabic": '"Noto Sans Arabic", "Noto Sans", "Noto Sans CJK SC", "Droid Sans Fallback"',
    "hindi": '"Noto Sans Devanagari", "Noto Sans", "Noto Sans CJK SC", "Droid Sans Fallback"',
}
DEFAULT_FONT = '"Noto Sans", "Noto Sans CJK SC", "Droid Sans Fallback"'


def load_manifest(root: Path) -> dict:
    return json.loads((root / "manifest.json").read_text(encoding="utf-8"))


def languages(root: Path) -> list[dict]:
    return load_manifest(root)["languages"]


def font_stack(folder: str) -> str:
    return FONT_STACK.get(folder, DEFAULT_FONT)


def read_csv(path: Path) -> list[dict]:
    with path.open(encoding="utf-8", newline="") as handle:
        return list(csv.DictReader(handle))


def esc(value) -> str:
    return html.escape("" if value is None else str(value))


def section_rows(root: Path, level: str, section: str, folder: str) -> list[list[str]]:
    if section == "vocabulary":
        path = root / level / "vocabulary" / folder / "vocabulary.csv"
        return [[r["no"], r["hanzi"], r["pinyin"], r["gloss"]] for r in read_csv(path)]
    if section == "characters":
        path = root / level / "characters" / "characters.csv"
        return [[r["no"], r["hanzi"]] for r in read_csv(path)]
    path = root / level / "grammar" / "grammar.json"
    items = json.loads(path.read_text(encoding="utf-8"))
    return [[item.get("id", ""), item.get("pattern", ""), item.get("meaning", "")] for item in items]


def section_headers(section: str) -> list[str]:
    if section == "vocabulary":
        return ["No.", "Hanzi", "Pinyin", "Gloss"]
    if section == "characters":
        return ["No.", "Hanzi"]
    return ["Id", "Pattern", "Meaning"]


def page_html(lang: dict, level: str, section: str, rows: list[list[str]]) -> str:
    direction = lang.get("direction", "ltr")
    headers = "".join(f"<th>{esc(name)}</th>" for name in section_headers(section))
    body = []
    for row in rows:
        cells = "".join(f"<td>{esc(cell)}</td>" for cell in row)
        body.append(f"<tr>{cells}</tr>")
    notice = (
        "There is no official HSK word list in the Tanos files. "
        "HSK 3.0 headwords follow GF 0025-2021. "
        "版权所有：中华人民共和国教育部. "
        "Glosses in this PDF are by this project (CC BY 4.0)."
    )
    return f"""<!DOCTYPE html>
<html lang="{esc(lang['code'])}" dir="{esc(direction)}">
<head>
<meta charset="utf-8"/>
<style>
@page {{ size: A4; margin: 14mm; }}
body {{ font-family: {font_stack(lang['folder'])}; font-size: 10pt; }}
h1 {{ font-size: 16pt; }}
.notice {{ font-size: 8.5pt; margin-bottom: 1em; }}
table {{ border-collapse: collapse; width: 100%; }}
th, td {{ border: 0.2pt solid #999; padding: 2px 4px; vertical-align: top; }}
td:first-child, th:first-child {{ white-space: nowrap; }}
.ltr {{ direction: ltr; unicode-bidi: isolate; }}
</style>
</head>
<body>
<p class="notice ltr">{esc(notice)}</p>
<h1 class="ltr">HSK {esc(level)} {esc(section)} — {esc(lang['name'])}</h1>
<table>
<thead><tr>{headers}</tr></thead>
<tbody>
{''.join(body)}
</tbody>
</table>
</body>
</html>
"""


def write_pdf(html_text: str, path: Path) -> None:
    from weasyprint import HTML
    path.parent.mkdir(parents=True, exist_ok=True)
    HTML(string=html_text).write_pdf(path)


def pdf_name(level: str, section: str, folder: str) -> str:
    return f"{level}-{section}-{folder}.pdf"


def build_language(root: Path, output: Path, lang: dict) -> list[Path]:
    written = []
    folder = output / lang["folder"]
    folder.mkdir(parents=True, exist_ok=True)
    for level in LEVELS:
        for section in SECTIONS:
            rows = section_rows(root, level, section, lang["folder"])
            target = folder / pdf_name(level, section, lang["folder"])
            write_pdf(page_html(lang, level, section, rows), target)
            written.append(target)
    return written


def attribution_text() -> str:
    path = REPO_ROOT / "ATTRIBUTION.txt"
    return path.read_text(encoding="utf-8")
