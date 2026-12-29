# SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
# SPDX-License-Identifier: GPL-3.0-or-later
# Producer: thorsten.schnebeck@gmx.net
# Generator: Claude Opus 5.6

"""Checks spelling with umlauts and the ASCII rule.

Localisation files: a word written with ae, oe, ue or ss fails if the system dictionary does not
know it but knows the form with umlaut or sharp s.
Program files: without the flag "l10n: <language>" in the first three lines they must be pure ASCII;
with the flag, only their string literals may contain other characters.

Usage: python3 core/tools/check_l10n.py [project folder]
"""

import itertools
import pathlib
import re
import sys

DICTIONARY = pathlib.Path("/usr/share/dict/ngerman")
PROGRAM_SUFFIXES = {".kt", ".kts", ".java", ".py", ".pro", ".sh"}
GERMAN_FILES = ("**/src/main/res/values-de/strings.xml", "README.de.md", "docs/*.md", "docs/**/de.md")
SKIPPED_FOLDERS = {"build", ".gradle", ".git", ".kotlin", "dist"}
REPLACEMENTS = {"ae": "\u00e4", "oe": "\u00f6", "ue": "\u00fc", "ss": "\u00df"}
FLAG = re.compile(r"l10n: [a-z]{2}\b")
WORD = re.compile(r"[^\W\d_]+")
CODE_IN_TEXT = re.compile(r"```.*?```|`[^`]*`|https?://\S+|<!--.*?-->|<[^>]*>", re.DOTALL)
STRING_LITERAL = re.compile(r'"""(?s:.*?)"""|"(?:\\.|[^"\\\n])*"')
MIN_PART_LENGTH = 4
MAX_SPOTS = 6


def load_dictionary():
    if not DICTIONARY.is_file():
        sys.exit(f"The dictionary {DICTIONARY} is missing (Debian and Ubuntu: package wngerman)")
    return {line.strip().lower() for line in DICTIONARY.open(encoding="utf-8")}


def is_known(word, dictionary):
    """True for words of the dictionary and for compounds of two of them."""
    if word in dictionary:
        return True
    cuts = range(MIN_PART_LENGTH, len(word) - MIN_PART_LENGTH + 1)
    return any(word[:cut] in dictionary and word[cut:] in dictionary for cut in cuts)


def variants(word):
    """All spellings with at least one replacement, for a limited number of possible places."""
    spots = [m.start() for m in re.finditer("(?=ae|oe|ue|ss)", word)][:MAX_SPOTS]
    for count in range(1, len(spots) + 1):
        for chosen in itertools.combinations(spots, count):
            if any(b - a < 2 for a, b in zip(chosen, chosen[1:])):
                continue
            result = word
            for spot in reversed(chosen):
                result = result[:spot] + REPLACEMENTS[word[spot:spot + 2]] + result[spot + 2:]
            yield result


def spelling_errors(text, dictionary):
    prose = CODE_IN_TEXT.sub(lambda m: "\n" * m.group().count("\n"), text)
    for number, line in enumerate(prose.splitlines(), 1):
        for word in WORD.findall(line):
            lower = word.lower()
            if is_known(lower, dictionary):
                continue
            better = next((v for v in variants(lower) if is_known(v, dictionary)), None)
            if better:
                yield number, f"'{word}' should be written like '{better}'"


def ascii_errors(text):
    has_flag = any(FLAG.search(line) for line in text.splitlines()[:3])
    checked = STRING_LITERAL.sub(lambda m: "\n" * m.group().count("\n"), text) if has_flag else text
    for number, line in enumerate(checked.splitlines(), 1):
        if not line.isascii():
            yield number, "non-ASCII character outside of a string" if has_flag else "non-ASCII without a flag"


def program_files(root):
    for path in sorted(root.rglob("*")):
        if path.suffix in PROGRAM_SUFFIXES and not SKIPPED_FOLDERS & set(path.relative_to(root).parts):
            yield path


def main():
    root = pathlib.Path(sys.argv[1] if len(sys.argv) > 1 else ".").resolve()
    dictionary = load_dictionary()
    errors = []
    german = [path for pattern in GERMAN_FILES for path in sorted(root.glob(pattern))]
    for path in german:
        errors += [(path, *e) for e in spelling_errors(path.read_text(encoding="utf-8"), dictionary)]
    programs = list(program_files(root))
    for path in programs:
        errors += [(path, *e) for e in ascii_errors(path.read_text(encoding="utf-8"))]
    for path, line, message in errors:
        print(f"{path.relative_to(root)}:{line}: {message}")
    print(f"{len(german)} German texts and {len(programs)} program files checked, {len(errors)} errors")
    return 1 if errors else 0


if __name__ == "__main__":
    sys.exit(main())
