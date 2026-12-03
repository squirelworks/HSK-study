#!/usr/bin/env python3
"""Build HSK 2.0 release files outside the repository. Does not publish them.

usage: make_release.py LANGUAGE|all --output DIR [--edition v1]
"""
import argparse
import hashlib
import sys
import zipfile
from datetime import date
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import validate_hsk20
from hsk20build import DATA_ROOT, LEVELS, REPO_ROOT, build_language, languages, pdf_name


def sha256(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as handle:
        for block in iter(lambda: handle.read(1 << 20), b""):
            digest.update(block)
    return digest.hexdigest()


def main(argv=None) -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("language")
    parser.add_argument("--output", type=Path, required=True)
    parser.add_argument("--edition", default="v1")
    parser.add_argument("--root", type=Path, default=DATA_ROOT)
    parser.add_argument("--date", default=date.today().isoformat())
    args = parser.parse_args(argv)
    output = args.output.expanduser().resolve()
    if output == REPO_ROOT or REPO_ROOT in output.parents:
        print(f"error: --output {output} is inside the repository; PDFs are never committed", file=sys.stderr)
        return 2
    saved = sys.argv
    sys.argv = ["validate_hsk20.py", str(args.root)]
    try:
        valid = validate_hsk20.main()
    finally:
        sys.argv = saved
    if valid != 0:
        return 1
    chosen = languages() if args.language == "all" else [item for item in languages() if item["folder"] == args.language]
    if not chosen:
        print("error: unknown language", file=sys.stderr)
        return 2
    for lang in chosen:
        folder = output / lang["folder"]
        folder.mkdir(parents=True, exist_ok=True)
        build_language(args.root, output, lang)
        names = [pdf_name(level, lang["folder"]) for level in LEVELS]
        zip_path = folder / f"HSK-study-{lang['folder']}.zip"
        with zipfile.ZipFile(zip_path, "w", zipfile.ZIP_DEFLATED) as archive:
            for name in names:
                archive.write(folder / name, name)
            archive.write(REPO_ROOT / "ATTRIBUTION.txt", "ATTRIBUTION.txt")
        sums = [f"{sha256(folder / name)}  {name}" for name in names + [zip_path.name]]
        (folder / "SHA256SUMS.txt").write_text("\n".join(sums) + "\n", encoding="utf-8")
        (folder / "RELEASE-NOTES.md").write_text(
            f"# HSK 2.0 {lang['name']} ({args.edition})\n\nDate: {args.date}\n\n"
            "Glosses are written for this project, CC BY 4.0. Headword licence is flagged in ATTRIBUTION.txt.\n"
            "This file was built locally. This tool does not publish a release.\n",
            encoding="utf-8",
        )
        print(
            f'gh release create {args.edition}-{lang["folder"]} "{folder}"/*.pdf '
            f'"{zip_path}" "{folder}/SHA256SUMS.txt" -R squirelworks/HSK-study --target main '
            f'--title "HSK 2.0: {lang["name"]} ({args.edition})" --notes-file "{folder}/RELEASE-NOTES.md"'
        )
    print("Not published. The commands above are not run.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
