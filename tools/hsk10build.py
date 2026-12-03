#!/usr/bin/env python3
"""Build HSK 1.0 study PDFs. Output is never committed."""
from __future__ import annotations

import csv
import html
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parent.parent
DATA_ROOT = REPO_ROOT / "data" / "hsk1.0"
LEVELS = ["hsk1", "hsk2", "hsk3", "hsk4"]
LEVEL_NAME = {
    "hsk1": "HSK 1.0 Basic",
    "hsk2": "HSK 1.0 Elementary",
    "hsk3": "HSK 1.0 Intermediate",
    "hsk4": "HSK 1.0 Advanced",
}
LANGS = [
    {"folder": "english", "name": "English", "code": "en", "direction": "ltr", "native": "English"},
    {"folder": "japanese", "name": "Japanese", "code": "ja", "direction": "ltr", "native": "日本語"},
    {"folder": "german", "name": "German", "code": "de", "direction": "ltr", "native": "Deutsch"},
    {"folder": "latin", "name": "Latin", "code": "la", "direction": "ltr", "native": "Latina"},
    {"folder": "chinese", "name": "Chinese (Simplified)", "code": "zh-Hans", "direction": "ltr", "native": "中文"},
    {"folder": "chinese-traditional", "name": "Traditional Chinese (Taiwan)", "code": "zh-Hant", "direction": "ltr", "native": "繁體中文"},
    {"folder": "korean", "name": "Korean", "code": "ko", "direction": "ltr", "native": "한국어"},
    {"folder": "russian", "name": "Russian", "code": "ru", "direction": "ltr", "native": "Русский"},
    {"folder": "vietnamese", "name": "Vietnamese", "code": "vi", "direction": "ltr", "native": "Tiếng Việt"},
    {"folder": "greek", "name": "Greek", "code": "el", "direction": "ltr", "native": "Ελληνικά"},
    {"folder": "hindi", "name": "Hindi", "code": "hi", "direction": "ltr", "native": "हिन्दी"},
    {"folder": "arabic", "name": "Arabic", "code": "ar", "direction": "rtl", "native": "العربية"},
    {"folder": "kazakh", "name": "Kazakh", "code": "kk", "direction": "ltr", "native": "Қазақша"},
    {"folder": "mongolian", "name": "Mongolian", "code": "mn", "direction": "ltr", "native": "Монгол"},
]
FONT = {
    "chinese": '"Noto Sans CJK SC", "Droid Sans Fallback", "Noto Sans"',
    "chinese-traditional": '"Noto Sans CJK TC", "Droid Sans Fallback", "Noto Sans"',
    "japanese": '"Noto Sans CJK JP", "Droid Sans Fallback", "Noto Sans"',
    "korean": '"Noto Sans CJK KR", "Droid Sans Fallback", "Noto Sans"',
    "arabic": '"Noto Sans Arabic", "Noto Sans", "Droid Sans Fallback"',
    "hindi": '"Noto Sans Devanagari", "Noto Sans", "Droid Sans Fallback"',
}


def languages():
    return LANGS


def pdf_name(level: str, folder: str) -> str:
    return f"{level}-vocabulary-{folder}.pdf"


def page(lang: dict, level: str, rows: list[list[str]]) -> str:
    direction = lang["direction"]
    body = "".join("<tr>" + "".join(f"<td>{html.escape(cell)}</td>" for cell in row) + "</tr>" for row in rows)
    notice = (
        "HSK 1.0 lists by Jonathan Waller, Tanos.co.uk, Creative Commons BY as he states it. "
        "English glosses are his published wording. Other glosses are by this project (CC BY 4.0)."
    )
    font = FONT.get(lang["folder"], '"Noto Sans", "Droid Sans Fallback"')
    return f"""<!DOCTYPE html>
<html lang="{html.escape(lang['code'])}" dir="{direction}">
<head><meta charset="utf-8"/>
<style>
@page {{ size: A4; margin: 14mm; }}
body {{ font-family: {font}; font-size: 10pt; }}
.notice {{ font-size: 8.5pt; }}
table {{ border-collapse: collapse; width: 100%; }}
th, td {{ border: 0.2pt solid #999; padding: 2px 4px; vertical-align: top; }}
.ltr {{ direction: ltr; unicode-bidi: isolate; }}
</style></head>
<body>
<p class="notice ltr">{html.escape(notice)}</p>
<h1 class="ltr">{html.escape(LEVEL_NAME[level])} — {html.escape(lang['name'])}</h1>
<table><thead><tr><th>No.</th><th>Hanzi</th><th>Pinyin</th><th>Gloss</th></tr></thead>
<tbody>{body}</tbody></table>
</body></html>
"""


def build_language(root: Path, output: Path, lang: dict) -> list[Path]:
    import csv
    from weasyprint import HTML
    written = []
    folder = output / lang["folder"]
    folder.mkdir(parents=True, exist_ok=True)
    for level in LEVELS:
        path = root / level / "vocabulary" / lang["folder"] / "vocabulary.csv"
        with path.open(encoding="utf-8", newline="") as handle:
            rows = [[r["no"], r["hanzi"], r["pinyin"], r["gloss"]] for r in csv.DictReader(handle)]
        target = folder / pdf_name(level, lang["folder"])
        HTML(string=page(lang, level, rows)).write_pdf(target)
        written.append(target)
    return written
