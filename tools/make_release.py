#!/usr/bin/env python3
"""Build release files for one edition outside the repository. Does not publish them.

usage: make_release.py --edition hsk1.0|hsk2.0|hsk3.0 LANGUAGE|all --output DIR [--edition-tag v1]
"""
import argparse
import hashlib
import importlib
import sys
import zipfile
from datetime import date
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

EDITIONS = {
    "hsk1.0": ("hsk10build", "validate_hsk10", "HSK 1.0"),
    "hsk2.0": ("hsk20build", "validate_hsk20", "HSK 2.0"),
    "hsk3.0": ("hskbuild", "validate_hsk30", "HSK 3.0"),
}


def sha256(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as handle:
        for block in iter(lambda: handle.read(1 << 20), b""):
            digest.update(block)
    return digest.hexdigest()


def main(argv=None) -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--edition", required=True, choices=sorted(EDITIONS))
    parser.add_argument("language")
    parser.add_argument("--output", type=Path, required=True)
    parser.add_argument("--edition-tag", default="v1")
    parser.add_argument("--root", type=Path)
    parser.add_argument("--date", default=date.today().isoformat())
    args = parser.parse_args(argv)
    module_name, validator_name, title = EDITIONS[args.edition]
    build = importlib.import_module(module_name)
    validator = importlib.import_module(validator_name)
    root = args.root or build.DATA_ROOT
    output = args.output.expanduser().resolve()
    if output == build.REPO_ROOT or build.REPO_ROOT in output.parents:
        print(f"error: --output {output} is inside the repository; PDFs are never committed", file=sys.stderr)
        return 2
    saved = sys.argv
    sys.argv = [validator_name + ".py", str(root)]
    try:
        valid = validator.main()
    finally:
        sys.argv = saved
    if valid != 0:
        return 1
    catalog = build.languages(root) if args.edition == "hsk3.0" else build.languages()
    chosen = catalog if args.language == "all" else [item for item in catalog if item["folder"] == args.language]
    if not chosen:
        print("error: unknown language", file=sys.stderr)
        return 2
    for lang in chosen:
        folder = output / args.edition / lang["folder"]
        folder.mkdir(parents=True, exist_ok=True)
        written = build.build_language(root, output / args.edition, lang)
        names = [path.name for path in written]
        zip_path = folder / f"HSK-study-{args.edition}-{lang['folder']}.zip"
        with zipfile.ZipFile(zip_path, "w", zipfile.ZIP_DEFLATED) as archive:
            for path in written:
                archive.write(path, path.name)
            archive.write(build.REPO_ROOT / "ATTRIBUTION.txt", "ATTRIBUTION.txt")
        sums = [f"{sha256(folder / name)}  {name}" for name in names + [zip_path.name]]
        (folder / "SHA256SUMS.txt").write_text("\n".join(sums) + "\n", encoding="utf-8")
        (folder / "RELEASE-NOTES.md").write_text(
            f"# {title} {lang['name']} ({args.edition_tag})\n\nDate: {args.date}\n\n"
            "Glosses written for this project are CC BY 4.0. See ATTRIBUTION.txt.\n"
            "This file was built locally. This tool does not publish a release.\n",
            encoding="utf-8",
        )
        print(
            f'gh release create {args.edition_tag}-{args.edition}-{lang["folder"]} "{folder}"/*.pdf '
            f'"{zip_path}" "{folder}/SHA256SUMS.txt" -R squirelworks/HSK-study --target main '
            f'--title "{title}: {lang["name"]} ({args.edition_tag})" --notes-file "{folder}/RELEASE-NOTES.md"'
        )
    print("Not published. The commands above are not run.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
