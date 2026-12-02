#!/usr/bin/env python3
"""Structural checks for tools/validate_csv.py, on tiny fixtures."""
import csv
import os
import sys
import tempfile
import unittest

sys.path.insert(0, os.path.join(os.path.dirname(__file__), "..", "tools"))
import validate_csv  # noqa: E402


def write_csv(path, header, rows):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="") as handle:
        writer = csv.writer(handle, lineterminator="\n")
        writer.writerow(header)
        writer.writerows(rows)


def fixture(root):
    vocab = [
        ["1", "爱", "ài", "love"],
        ["2", "八", "bā", "eight"],
    ]
    trad = [
        ["1", "愛", "ài", "love"],
        ["2", "八", "bā", "eight"],
    ]
    write_csv(os.path.join(root, "HSK1", "vocabulary", "vocabulary.csv"), validate_csv.VOCAB_HEADER, vocab)
    write_csv(
        os.path.join(root, "HSK1", "vocabulary", "traditional", "vocabulary.csv"),
        validate_csv.VOCAB_HEADER,
        trad,
    )
    write_csv(
        os.path.join(root, "hanzi-by-grade", "grade-1.csv"),
        validate_csv.HANZI_HEADER,
        [["1", "一"], ["2", "人"]],
    )
    write_csv(
        os.path.join(root, "errata", "hanzi-grades.csv"),
        validate_csv.ERRATA_HEADER,
        [["1", "2", "2", "counts agree"]],
    )


class ValidateTests(unittest.TestCase):
    def test_ok(self):
        with tempfile.TemporaryDirectory() as root:
            fixture(root)
            self.assertEqual(validate_csv.main(["validate_csv.py", root]), 0)

    def test_empty_field(self):
        with tempfile.TemporaryDirectory() as root:
            fixture(root)
            path = os.path.join(root, "HSK1", "vocabulary", "vocabulary.csv")
            write_csv(path, validate_csv.VOCAB_HEADER, [["1", "爱", "", "love"]])
            # traditional still has 2 rows; both problems should fail the run
            self.assertEqual(validate_csv.main(["validate_csv.py", root]), 1)

    def test_broken_number(self):
        with tempfile.TemporaryDirectory() as root:
            fixture(root)
            path = os.path.join(root, "hanzi-by-grade", "grade-1.csv")
            write_csv(path, validate_csv.HANZI_HEADER, [["1", "一"], ["3", "人"]])
            self.assertEqual(validate_csv.main(["validate_csv.py", root]), 1)

    def test_traditional_gloss_must_match(self):
        with tempfile.TemporaryDirectory() as root:
            fixture(root)
            path = os.path.join(root, "HSK1", "vocabulary", "traditional", "vocabulary.csv")
            write_csv(
                path,
                validate_csv.VOCAB_HEADER,
                [["1", "愛", "ài", "love"], ["2", "八", "bā", "eight (changed)"]],
            )
            self.assertEqual(validate_csv.main(["validate_csv.py", root]), 1)

    def test_errata_count_must_match_the_file(self):
        with tempfile.TemporaryDirectory() as root:
            fixture(root)
            write_csv(
                os.path.join(root, "errata", "hanzi-grades.csv"),
                validate_csv.ERRATA_HEADER,
                [["1", "9", "9", "stale"]],
            )
            self.assertEqual(validate_csv.main(["validate_csv.py", root]), 1)

    def test_rejects_non_utf8(self):
        with tempfile.TemporaryDirectory() as root:
            fixture(root)
            path = os.path.join(root, "HSK1", "vocabulary", "vocabulary.csv")
            with open(path, "wb") as handle:
                handle.write("no,hanzi,pinyin,english\n1,".encode("utf-8") + b"\xff\n")
            self.assertEqual(validate_csv.main(["validate_csv.py", root]), 1)


if __name__ == "__main__":
    unittest.main()
