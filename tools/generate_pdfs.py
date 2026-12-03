#!/usr/bin/env python3
"""Generate study PDFs for one edition. Default output is dist/, which is not committed.

usage: generate_pdfs.py --edition hsk1.0|hsk2.0|hsk3.0 [--output dist] [--language FOLDER]
"""
import argparse
import importlib
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

EDITIONS = {
    "hsk1.0": "hsk10build",
    "hsk2.0": "hsk20build",
    "hsk3.0": "hskbuild",
}


def main(argv=None) -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--edition", required=True, choices=sorted(EDITIONS))
    parser.add_argument("--output", type=Path)
    parser.add_argument("--language")
    parser.add_argument("--root", type=Path)
    args = parser.parse_args(argv)
    build = importlib.import_module(EDITIONS[args.edition])
    output = (args.output or build.REPO_ROOT / "dist").expanduser().resolve()
    root = args.root or build.DATA_ROOT
    catalog = build.languages(root) if args.edition == "hsk3.0" else build.languages()
    chosen = catalog
    if args.language:
        chosen = [item for item in catalog if item["folder"] == args.language]
        if not chosen:
            print(f"error: unknown language {args.language}", file=sys.stderr)
            return 2
    for lang in chosen:
        print(f"== {args.edition} {lang['folder']}", flush=True)
        written = build.build_language(root, output, lang)
        print(f"   {len(written)} PDFs")
    return 0


if __name__ == "__main__":
    sys.exit(main())
