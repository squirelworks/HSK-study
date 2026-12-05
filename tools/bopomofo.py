#!/usr/bin/env python3
"""Convert tone-marked Hanyu Pinyin to Bopomofo (Zhuyin).

The syllable rules are written for this project. No outside table is loaded.
"""
import re

INITIALS = (
    "zh", "ch", "sh", "b", "p", "m", "f", "d", "t", "n", "l",
    "g", "k", "h", "j", "q", "x", "r", "z", "c", "s",
)
INITIAL_ZH = {
    "b": "ㄅ", "p": "ㄆ", "m": "ㄇ", "f": "ㄈ",
    "d": "ㄉ", "t": "ㄊ", "n": "ㄋ", "l": "ㄌ",
    "g": "ㄍ", "k": "ㄎ", "h": "ㄏ",
    "j": "ㄐ", "q": "ㄑ", "x": "ㄒ",
    "zh": "ㄓ", "ch": "ㄔ", "sh": "ㄕ", "r": "ㄖ",
    "z": "ㄗ", "c": "ㄘ", "s": "ㄙ",
}
FINALS = {
    "a": "ㄚ", "o": "ㄛ", "e": "ㄜ", "ai": "ㄞ", "ei": "ㄟ", "ao": "ㄠ", "ou": "ㄡ",
    "an": "ㄢ", "en": "ㄣ", "ang": "ㄤ", "eng": "ㄥ", "er": "ㄦ",
        "i": "ㄧ", "ia": "ㄧㄚ", "ie": "ㄧㄝ", "iao": "ㄧㄠ", "io": "ㄧㄛ", "iu": "ㄧㄡ",
    "ian": "ㄧㄢ", "in": "ㄧㄣ", "iang": "ㄧㄤ", "ing": "ㄧㄥ",
    "u": "ㄨ", "ua": "ㄨㄚ", "uo": "ㄨㄛ", "uai": "ㄨㄞ", "ui": "ㄨㄟ",
    "uan": "ㄨㄢ", "un": "ㄨㄣ", "uang": "ㄨㄤ", "ong": "ㄨㄥ",
    "v": "ㄩ", "ve": "ㄩㄝ", "van": "ㄩㄢ", "vn": "ㄩㄣ", "iong": "ㄩㄥ",
}
EMPTY_RHYME = {"zh", "ch", "sh", "r", "z", "c", "s"}
TONE_MARKS = {
    "ā": ("a", 1), "á": ("a", 2), "ǎ": ("a", 3), "à": ("a", 4),
    "ē": ("e", 1), "é": ("e", 2), "ě": ("e", 3), "è": ("e", 4),
    "ī": ("i", 1), "í": ("i", 2), "ǐ": ("i", 3), "ì": ("i", 4),
    "ō": ("o", 1), "ó": ("o", 2), "ǒ": ("o", 3), "ò": ("o", 4),
    "ū": ("u", 1), "ú": ("u", 2), "ǔ": ("u", 3), "ù": ("u", 4),
    "ǖ": ("v", 1), "ǘ": ("v", 2), "ǚ": ("v", 3), "ǜ": ("v", 4),
    "ń": ("n", 2), "ň": ("n", 3), "ǹ": ("n", 4),
    "ü": ("v", 0),
}
TONE_CHARS = {1: "ˉ", 2: "ˊ", 3: "ˇ", 4: "ˋ"}
TOKEN = re.compile(r"[A-Za-zāáǎàēéěèīíǐìōóǒòūúǔùǖǘǚǜüńňǹÜ]+")


def strip_tone(text):
    tone = 5
    out = []
    for ch in text.lower():
        mapped = TONE_MARKS.get(ch)
        if mapped:
            out.append(mapped[0])
            if mapped[1]:
                tone = mapped[1]
        else:
            out.append(ch)
    base = "".join(out).replace("u:", "v").replace("ü", "v")
    return base, tone


def is_syllable(base):
    if base.endswith("r") and base not in ("er", "r") and len(base) > 2:
        return is_syllable(base[:-1])
    try:
        zhuyin_base(base)
    except ValueError:
        return False
    return True


def zhuyin_base(base):
    if base in ("yi", "i"):
        return "ㄧ"
    if base in ("wu", "u"):
        return "ㄨ"
    if base in ("yu", "v"):
        return "ㄩ"
    if base == "hng":
        return "ㄏㄥ"
    if base in ("n", "ng", "m"):
        return {"n": "ㄣ", "ng": "ㄥ", "m": "ㄇ"}[base]
    initial = ""
    rest = base
    for ini in INITIALS:
        if base.startswith(ini) and len(base) > len(ini):
            initial = ini
            rest = base[len(ini):]
            break
    if not initial and base.startswith("y"):
        rest = base[1:]
        if rest == "ong":
            return "ㄩㄥ"
        if rest in ("u", "ue", "uan", "un"):
            rest = "v" + rest[1:]
        elif base == "ye":
            rest = "ie"
        elif base == "you":
            rest = "iu"
        elif rest and rest[0] not in "iuv":
            rest = "i" + rest
        initial = ""
    if not initial and base.startswith("w"):
        rest = {"a": "ua", "o": "uo", "ai": "uai", "ei": "ui", "an": "uan", "en": "un", "ang": "uang", "eng": "ong"}.get(base[1:], None)
        if rest is None:
            raise ValueError(base)
    if initial in ("j", "q", "x") and rest.startswith("u"):
        rest = "v" + rest[1:]
    if initial in EMPTY_RHYME and rest == "i":
        return INITIAL_ZH[initial]
    final = FINALS.get(rest)
    if final is None:
        raise ValueError(base)
    return INITIAL_ZH.get(initial, "") + final


def syllable_to_zhuyin(piece):
    base, tone = strip_tone(piece)
    if not base:
        raise ValueError(piece)
    erhua = base.endswith("r") and base not in ("er", "r") and is_syllable(base[:-1])
    if erhua:
        base = base[:-1]
    body = zhuyin_base(base)
    marked = ("˙" + body) if tone == 5 else body + TONE_CHARS[tone]
    return marked + ("ㄦ" if erhua else "")


def segment(run):
    pieces = []
    i = 0
    while i < len(run):
        found = None
        for end in range(len(run), i, -1):
            chunk = run[i:end]
            base, _tone = strip_tone(chunk)
            if base and is_syllable(base):
                found = end
                break
        if found is None:
            raise ValueError(run)
        pieces.append(run[i:found])
        i = found
    return pieces


def convert(pinyin):
    if pinyin is None:
        return ""
    text = pinyin.translate(str.maketrans({
        "Ā": "ā", "Á": "á", "Ǎ": "ǎ", "À": "à",
        "Ē": "ē", "É": "é", "Ě": "ě", "È": "è",
        "Ī": "ī", "Í": "í", "Ǐ": "ǐ", "Ì": "ì",
        "Ō": "ō", "Ó": "ó", "Ǒ": "ǒ", "Ò": "ò",
        "Ū": "ū", "Ú": "ú", "Ǔ": "ǔ", "Ù": "ù",
        "Ǖ": "ǖ", "Ǘ": "ǘ", "Ǚ": "ǚ", "Ǜ": "ǜ", "Ü": "ü",
    })).replace("…", " ").replace("u:", "ü")
    out = []
    pos = 0
    for match in TOKEN.finditer(text):
        if match.start() > pos:
            out.append(text[pos:match.start()])
        for piece in segment(match.group(0)):
            out.append(syllable_to_zhuyin(piece))
        pos = match.end()
    out.append(text[pos:])
    return "".join(out)
