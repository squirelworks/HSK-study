#!/usr/bin/env python3
"""Generate HSK study PDFs. They go to dist/ by default and are not committed.

usage: generate_pdfs.py [--root data] [--output dist] [--language FOLDER]
"""
from __future__ import annotations

import argparse
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from hskbuild import DATA_ROOT, REPO_ROOT, build_language, languages


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description="Generate HSK 3.0 study PDFs.")
    parser.add_argument("--root", type=Path, default=DATA_ROOT)
    parser.add_argument("--output", type=Path, default=REPO_ROOT / "dist")
    parser.add_argument("--language", help="one language folder; default is every language")
    args = parser.parse_args(argv)
    chosen = languages(args.root)
    if args.language:
        chosen = [item for item in chosen if item["folder"] == args.language]
        if not chosen:
            print(f"error: unknown language {args.language}", file=sys.stderr)
            return 2
    output = args.output.expanduser().resolve()
    for lang in chosen:
        print(f"== {lang['folder']}", flush=True)
        written = build_language(args.root, output, lang)
        print(f"   {len(written)} PDFs in {output / lang['folder']}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
