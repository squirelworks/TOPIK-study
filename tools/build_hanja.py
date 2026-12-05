#!/usr/bin/env python3
"""Build hanja files from the krdict dump (already converted) and Unicode Unihan 18.0.0.

Outputs:
  data/krdict/hanja-by-word.csv          — 원어 hanja for every krdict headword (CC BY-SA 2.0 KR)
  data/krdict/hanja-by-topik-level.csv   — unofficial first-level character list (CC BY-SA 2.0 KR)
  data/unihan/korean-education-hanja.csv — 한문 교육용 기초 한자 1,800 from Unihan (Unicode License V3)
  data/unihan/characters.csv             — readings and definitions for every character we use

See docs/hanja.md. Unihan.zip must be in raw/ (tools/fetch_sources.py).
"""
import csv
import re
import unicodedata
import zipfile
from collections import defaultdict

from common import DATA, RAW, read_csv, sha256, write_csv

HANJA_RE = re.compile(r"[\u3400-\u4DBF\u4E00-\u9FFF\uF900-\uFAFF\U00020000-\U0002EBEF]")
UNIHAN_ZIP = RAW / "unihan-18.0.0.zip"
LEVELS = list(range(1, 7))


def hanja_chars(text):
    """Unique CJK ideographs in order of first appearance."""
    seen, out = set(), []
    for ch in HANJA_RE.findall(text or ""):
        if ch not in seen:
            seen.add(ch)
            out.append(ch)
    return out


def unified(ch):
    n = unicodedata.normalize("NFKC", ch)
    return n if len(n) == 1 else ch


def codepoint(ch):
    return f"U+{ord(ch):04X}"


def load_unihan(needed):
    """needed: set of characters. Returns dict char -> fields."""
    fields = defaultdict(dict)
    wanted = {
        "kHangul", "kKorean", "kDefinition",
        "kKoreanEducationHanja", "kKoreanName",
        "kCompatibilityVariant",
    }
    files = {
        "Unihan_Readings.txt": {"kHangul", "kKorean", "kDefinition"},
        "Unihan_OtherMappings.txt": {"kKoreanEducationHanja", "kKoreanName"},
        "Unihan_Variants.txt": {"kCompatibilityVariant"},
    }
    with zipfile.ZipFile(UNIHAN_ZIP) as z:
        for name, keys in files.items():
            for line in z.read(name).decode("utf-8").splitlines():
                if not line.startswith("U+"):
                    continue
                cp, key, val = line.split("\t", 2)
                if key not in keys:
                    continue
                ch = chr(int(cp[2:], 16))
                fields[ch][key] = val
    # education 1800, even if not yet in needed
    edu = {ch for ch, f in fields.items() if "kKoreanEducationHanja" in f}
    return fields, edu


def format_hangul(val):
    """Keep Hangul readings; turn '온:E 은:N' into '온:E 은:N' (already composed)."""
    return (val or "").strip()


def by_word(headwords):
    rows = []
    for r in headwords:
        origin = (r.get("origin") or "").strip()
        chars = hanja_chars(origin)
        rows.append([
            r["krdict_id"], r["word"], r["homonym_no"], r["unit"],
            origin, "".join(chars), " ".join(chars),
        ])
    write_csv(
        DATA / "krdict" / "hanja-by-word.csv",
        ["krdict_id", "word", "homonym_no", "unit", "origin", "hanja", "hanja_chars"],
        rows,
    )
    return {r[0]: r for r in rows}


def load_2017():
    items = []
    for n in LEVELS:
        for r in read_csv(DATA / "nikl-standard-2017" / f"L{n}" / "vocabulary.csv"):
            items.append((n, r))
    return items


def by_level(word_rows, items_2017):
    """Unofficial: each character at the first 2017/TOPIK level whose words use it."""
    first = {}
    counts = defaultdict(lambda: [0] * 7)  # index 1-6
    examples = defaultdict(list)
    for level, r in items_2017:
        ids = [i for i in (r.get("krdict_id") or "").split("|") if i]
        chars = []
        seen = set()
        for i in ids:
            row = word_rows.get(i)
            if not row:
                continue
            for ch in row[6].split():
                if ch not in seen:
                    seen.add(ch)
                    chars.append(ch)
        for ch in chars:
            counts[ch][level] += 1
            if ch not in first or level < first[ch]:
                first[ch] = level
            if level == (first[ch] if ch in first else level) and len(examples[ch]) < 8:
                # keep examples from the first level only, added as we go in list order
                if r["headword"] not in examples[ch]:
                    examples[ch].append(r["headword"])
    # second pass: examples only from first level (the loop above may have added later-level
    # words before first_level was lowered). Rebuild examples cleanly.
    examples = defaultdict(list)
    for level, r in items_2017:
        ids = [i for i in (r.get("krdict_id") or "").split("|") if i]
        chars = []
        seen = set()
        for i in ids:
            row = word_rows.get(i)
            if not row:
                continue
            for ch in row[6].split():
                if ch not in seen:
                    seen.add(ch)
                    chars.append(ch)
        for ch in chars:
            if first.get(ch) == level and r["headword"] not in examples[ch] and len(examples[ch]) < 8:
                examples[ch].append(r["headword"])
    return first, counts, examples


def main():
    if not UNIHAN_ZIP.exists():
        raise SystemExit(f"missing {UNIHAN_ZIP}; run tools/fetch_sources.py")
    headwords = read_csv(DATA / "krdict" / "headwords.csv")
    word_rows = by_word(headwords)
    items = load_2017()
    first, counts, examples = by_level(word_rows, items)

    used = set(first) | {ch for row in word_rows.values() for ch in (row[6].split() if row[6] else [])}
    fields, edu = load_unihan(used)
    used |= edu
    # include compatibility originals and their unified forms
    extra = set()
    for ch in list(used):
        u = unified(ch)
        extra.add(u)
        var = fields.get(ch, {}).get("kCompatibilityVariant", "")
        if var.startswith("U+"):
            extra.add(chr(int(var[2:], 16)))
    used |= extra
    fields, edu = load_unihan(used)  # edu unchanged; reload not needed but fields may miss unused
    # load_unihan already parsed the whole file

    # education 1800
    edu_rows = []
    for ch in sorted(edu, key=lambda c: (unicodedata.normalize("NFKC", c), ord(c))):
        f = fields[ch]
        edu_rows.append([
            ch, codepoint(ch), f.get("kKoreanEducationHanja", ""),
            format_hangul(f.get("kHangul", "")), f.get("kKorean", ""), f.get("kDefinition", ""),
        ])
    write_csv(
        DATA / "unihan" / "korean-education-hanja.csv",
        ["hanja", "codepoint", "list_year", "kHangul", "kKorean", "kDefinition"],
        edu_rows,
    )

    def in_edu(ch):
        return ch in edu or unified(ch) in edu

    # unofficial by-level
    level_rows = []
    for ch in sorted(first, key=lambda c: (first[c], unicodedata.normalize("NFKC", c), ord(c))):
        f = fields.get(ch, {})
        u = unified(ch)
        level_rows.append([
            ch, codepoint(ch), u if u != ch else "", first[ch],
            sum(counts[ch][1:]),
            *(counts[ch][n] for n in LEVELS),
            " | ".join(examples[ch]),
            "yes" if in_edu(ch) else "no",
            format_hangul(f.get("kHangul", "")),
            f.get("kKorean", ""),
        ])
    write_csv(
        DATA / "krdict" / "hanja-by-topik-level.csv",
        ["hanja", "codepoint", "unified", "first_level", "word_count",
         "words_L1", "words_L2", "words_L3", "words_L4", "words_L5", "words_L6",
         "example_words", "in_moe_1800", "kHangul", "kKorean"],
        level_rows,
    )

    # unihan character table for every character we use
    char_rows = []
    for ch in sorted(used, key=lambda c: (unicodedata.normalize("NFKC", c), ord(c))):
        f = fields.get(ch, {})
        u = unified(ch)
        var = f.get("kCompatibilityVariant", "")
        char_rows.append([
            ch, codepoint(ch), u if u != ch else "",
            f.get("kKoreanEducationHanja", ""),
            f.get("kKoreanName", ""),
            format_hangul(f.get("kHangul", "")),
            f.get("kKorean", ""),
            f.get("kDefinition", ""),
            var,
        ])
    write_csv(
        DATA / "unihan" / "characters.csv",
        ["hanja", "codepoint", "unified", "education_hanja_year", "korean_name_year",
         "kHangul", "kKorean", "kDefinition", "compatibility_variant"],
        char_rows,
    )

    # coverage numbers for the log
    list_words = 0
    list_with_hanja = 0
    for level, r in items:
        list_words += 1
        ids = [i for i in (r.get("krdict_id") or "").split("|") if i]
        if any(word_rows.get(i, [None] * 7)[6] for i in ids):
            list_with_hanja += 1
    learner = read_csv(DATA / "nikl-learner-2003" / "vocabulary.csv")
    learner_with = sum(1 for r in learner if word_rows.get(r.get("krdict_id") or "", [None] * 7)[6])
    head_with = sum(1 for r in word_rows.values() if r[6])
    in1800 = sum(1 for ch in first if in_edu(ch))
    print(f"hanja-by-word.csv: {len(word_rows)} headwords, {head_with} with hanja")
    print(f"NIKL 2017 words: {list_words}, {list_with_hanja} with hanja")
    print(f"NIKL 2003 words: {len(learner)}, {learner_with} with hanja (via krdict_id)")
    print(f"unofficial by-level characters: {len(first)}; in MoE 1800: {in1800}; outside: {len(first) - in1800}")
    print(f"MoE 1800 (Unihan): {len(edu)}; used in 2017 lists: {in1800}; unused in lists: {len(edu) - in1800}")
    by_lv = defaultdict(int)
    for ch, lv in first.items():
        by_lv[lv] += 1
    print("new characters at each first_level:", dict(sorted(by_lv.items())))
    print(f"unihan/characters.csv: {len(char_rows)}  sha256 Unihan.zip {sha256(UNIHAN_ZIP)}")


if __name__ == "__main__":
    main()
