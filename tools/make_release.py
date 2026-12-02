#!/usr/bin/env python3
"""Build per-language release files. Does not publish a release or a tag.

    python tools/make_release.py english --output ~/hsk-release
    python tools/make_release.py all --output ~/hsk-release --edition v1

The output directory must be outside this repository. PDFs are never committed.
The tool prints a gh release create command and does not run it.

usage: make_release.py LANGUAGE|all --output DIR [--edition v1] [--root DATA_ROOT] [--date YYYY-MM-DD]
"""
from __future__ import annotations

import argparse
import hashlib
import subprocess
import sys
import zipfile
from datetime import date
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from hskbuild import DATA_ROOT, LEVELS, REPO_ROOT, SECTIONS, attribution_text, build_language, languages, pdf_name
import validate_hsk30


def sha256(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as handle:
        for block in iter(lambda: handle.read(1 << 20), b""):
            digest.update(block)
    return digest.hexdigest()


def git_commit() -> str:
    try:
        out = subprocess.run(
            ["git", "-C", str(REPO_ROOT), "rev-parse", "--short=12", "HEAD"],
            capture_output=True, text=True, check=True,
        )
        return out.stdout.strip()
    except (OSError, subprocess.CalledProcessError):
        return "unknown"


def notes(lang: dict, edition: str, when: str) -> str:
    return (
        f"# HSK-study {lang['name']} ({edition})\n\n"
        f"- Language: {lang['name']} ({lang['native_name']})\n"
        f"- Date: {when}\n"
        f"- Commit: {git_commit()}\n"
        f"- Files: vocabulary, characters, and grammar PDFs for L1–L6 and the 7–9 band.\n"
        f"- Grammar explainers may still be empty. The official pattern is what is printed.\n"
        f"- Headwords: GF 0025-2021. 版权所有：中华人民共和国教育部.\n"
        f"- Glosses: this project, CC BY 4.0.\n"
    )


def release_command(lang: dict, edition: str, folder: Path) -> str:
    tag = f"{edition}-{lang['folder']}"
    return (
        f'gh release create {tag} "{folder}"/*.pdf "{folder}/HSK-study-{lang["folder"]}.zip" '
        f'"{folder}/SHA256SUMS.txt" -R squirelworks/HSK-study --target main '
        f'--title "HSK study: {lang["name"]} ({edition})" --notes-file "{folder}/RELEASE-NOTES.md"'
    )


def make_one(root: Path, output: Path, lang: dict, edition: str, when: str) -> list[str]:
    folder = output / lang["folder"]
    folder.mkdir(parents=True, exist_ok=True)
    for old in folder.glob("*"):
        if old.is_file():
            old.unlink()
    written = build_language(root, output, lang)
    expected = [pdf_name(level, section, lang["folder"]) for level in LEVELS for section in SECTIONS]
    missing = [name for name in expected if not (folder / name).is_file()]
    if missing:
        return [f"{lang['folder']}: missing {', '.join(missing)}"]
    zip_path = folder / f"HSK-study-{lang['folder']}.zip"
    with zipfile.ZipFile(zip_path, "w", compression=zipfile.ZIP_DEFLATED) as archive:
        for name in expected:
            archive.write(folder / name, name)
        archive.writestr("ATTRIBUTION.txt", attribution_text())
    names = expected + [zip_path.name]
    sums = [f"{sha256(folder / name)}  {name}" for name in names]
    (folder / "SHA256SUMS.txt").write_text("\n".join(sums) + "\n", encoding="utf-8")
    (folder / "RELEASE-NOTES.md").write_text(notes(lang, edition, when), encoding="utf-8")
    return []


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description="Build HSK release files. Does not publish them.")
    parser.add_argument("language", help="a language folder or 'all'")
    parser.add_argument("--output", type=Path, required=True)
    parser.add_argument("--edition", default="v1")
    parser.add_argument("--root", type=Path, default=DATA_ROOT)
    parser.add_argument("--date", default=date.today().isoformat())
    args = parser.parse_args(argv)
    output = args.output.expanduser().resolve()
    if output == REPO_ROOT or REPO_ROOT in output.parents:
        print(f"error: --output {output} is inside the repository; PDFs are never committed", file=sys.stderr)
        return 2
    known = languages(args.root)
    if args.language == "all":
        chosen = known
    else:
        chosen = [item for item in known if item["folder"] == args.language]
        if not chosen:
            print(f"error: unknown language {args.language}", file=sys.stderr)
            return 2
    saved_argv = sys.argv
    sys.argv = ["validate_hsk30.py", str(args.root)]
    try:
        valid = validate_hsk30.main()
    finally:
        sys.argv = saved_argv
    if valid != 0:
        print("error: the data does not validate; fix it before building a release", file=sys.stderr)
        return 1
    failed = False
    commands = []
    for lang in chosen:
        print(f"== {lang['folder']}", flush=True)
        problems = make_one(args.root, output, lang, args.edition, args.date)
        for problem in problems:
            print(f"error: {problem}", file=sys.stderr)
        failed = failed or bool(problems)
        if not problems:
            commands.append(release_command(lang, args.edition, output / lang["folder"]))
    if commands:
        print("\nThis tool does not publish. After a merge to main, the commands would be:")
        for command in commands:
            print(f"  {command}")
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
