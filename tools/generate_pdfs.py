#!/usr/bin/env python3
"""Generate HSK 1.0 vocabulary PDFs. Default output is dist/, which is not committed.

usage: generate_pdfs.py [--output dist] [--language FOLDER]
"""
import argparse
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from hsk10build import DATA_ROOT, REPO_ROOT, build_language, languages


def main(argv=None) -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--output", type=Path, default=REPO_ROOT / "dist")
    parser.add_argument("--language")
    parser.add_argument("--root", type=Path, default=DATA_ROOT)
    args = parser.parse_args(argv)
    chosen = languages()
    if args.language:
        chosen = [item for item in chosen if item["folder"] == args.language]
        if not chosen:
            print(f"error: unknown language {args.language}", file=sys.stderr)
            return 2
    output = args.output.expanduser().resolve()
    for lang in chosen:
        print(f"== {lang['folder']}", flush=True)
        written = build_language(args.root, output, lang)
        print(f"   {len(written)} PDFs")
    return 0


if __name__ == "__main__":
    sys.exit(main())
