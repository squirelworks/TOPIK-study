#!/usr/bin/env python3
"""Validate data/ (run in CI). Exits non-zero on the first set of problems."""
import re
import sys

from common import DATA, read_csv

EXPECT_VOCAB = {1: 735, 2: 1100, 3: 1655, 4: 2200, 5: 2365, 6: 2580}
EXPECT_GRAMMAR = {1: 45, 2: 45, 3: 67, 4: 67, 5: 56, 6: 56}
LANGS = ["english", "japanese", "chinese", "vietnamese", "mongolian", "arabic", "russian", "french", "spanish", "thai", "indonesian"]
errors = []


def need(cond, msg):
    if not cond:
        errors.append(msg)


def main():
    head = {r["krdict_id"]: r for r in read_csv(DATA / "krdict" / "headwords.csv")}
    need(len(head) > 50000, "krdict/headwords.csv too small")
    sense_ids = {r["krdict_id"] for r in read_csv(DATA / "krdict" / "senses.csv")}
    gloss_ids = {l: {r["krdict_id"] for r in read_csv(DATA / "krdict" / "glosses" / f"{l}.csv")} for l in LANGS}

    for n in range(1, 7):
        d = DATA / "nikl-standard-2017" / f"L{n}"
        for name, exp, cols in (
            ("vocabulary", EXPECT_VOCAB[n], ["no", "overall_no", "word", "headword", "entries", "pos", "hint", "band", "krdict_id", "krdict_link"]),
            ("grammar", EXPECT_GRAMMAR[n], ["no", "overall_no", "category", "form", "related_forms", "meaning", "band_2017", "band_2015", "nikl_note", "krdict_id", "krdict_link"]),
        ):
            rows = read_csv(d / f"{name}.csv")
            need(len(rows) == exp, f"L{n} {name}: {len(rows)} rows, expected {exp}")
            need(list(rows[0].keys()) == cols, f"L{n} {name}: columns changed")
            nos = [int(r["no"]) for r in rows]
            need(nos == list(range(1, len(rows) + 1)), f"L{n} {name}: `no` is not 1..N")
            for r in rows:
                need(r.get("word", r.get("form", "")).strip(), f"L{n} {name} no {r['no']}: empty word")
                for i in filter(None, r["krdict_id"].split("|")):
                    need(i in head, f"L{n} {name} no {r['no']}: unknown krdict_id {i}")
                    if name == "vocabulary":
                        need(i in sense_ids, f"L{n} no {r['no']}: krdict_id {i} has no senses row")
                need(bool(r["krdict_id"]) == (r["krdict_link"] != "none"), f"L{n} {name} no {r['no']}: krdict_link inconsistent")

    l03 = read_csv(DATA / "nikl-learner-2003" / "vocabulary.csv")
    need(len(l03) == 5965, f"nikl-learner-2003: {len(l03)} rows, expected 5965")
    need({r["grade"] for r in l03} == {"A", "B", "C"}, "nikl-learner-2003: grades")
    for r in l03:
        need(not r["krdict_id"] or r["krdict_id"] in head, f"learner 2003 {r['word']}: unknown krdict_id")

    for l in LANGS:
        need(len(gloss_ids[l]) >= 12000, f"glosses/{l}.csv covers only {len(gloss_ids[l])} entries")
    need(len(read_csv(DATA / "nikl-frequency-2005" / "general-vocabulary.csv")) == 82501, "frequency table rows")
    levels = read_csv(DATA / "topik-exam" / "levels.csv")
    need([r["level"] for r in levels] == list("123456"), "topik-exam/levels.csv levels")


    # Hanja (docs/hanja.md). Files may be rebuilt with tools/build_hanja.py.
    HANJA_RE = re.compile(r"[\u3400-\u4DBF\u4E00-\u9FFF\uF900-\uFAFF]")
    by_word = {r["krdict_id"]: r for r in read_csv(DATA / "krdict" / "hanja-by-word.csv")}
    need(len(by_word) == len(head), f"hanja-by-word.csv: {len(by_word)} rows, expected {len(head)} (one per headword)")
    mismatch = 0
    for i, r in head.items():
        hw = by_word.get(i)
        if not hw:
            mismatch += 1
            continue
        has = bool(HANJA_RE.search(r.get("origin") or ""))
        if has != bool(hw.get("hanja")):
            mismatch += 1
    need(mismatch == 0, f"hanja-by-word.csv: {mismatch} rows disagree with headwords.csv 원어")

    by_level = read_csv(DATA / "krdict" / "hanja-by-topik-level.csv")
    need(len(by_level) >= 1500, f"hanja-by-topik-level.csv too small: {len(by_level)}")
    need(len({r["hanja"] for r in by_level}) == len(by_level), "hanja-by-topik-level.csv: duplicate characters")
    for r in by_level:
        need(r["first_level"] in list("123456"), f"first_level {r['first_level']} on {r['hanja']}")
        need(r["in_moe_1800"] in ("yes", "no"), f"in_moe_1800 {r['in_moe_1800']} on {r['hanja']}")
        parts = [int(r[f"words_L{n}"]) for n in range(1, 7)]
        need(int(r["word_count"]) == sum(parts), f"{r['hanja']}: word_count != sum of per-level counts")

    edu = read_csv(DATA / "unihan" / "korean-education-hanja.csv")
    need(len(edu) == 1800, f"korean-education-hanja.csv: {len(edu)} rows, expected 1800")
    need(len({r["hanja"] for r in edu}) == 1800, "korean-education-hanja.csv: duplicate characters")
    chars = {r["hanja"] for r in read_csv(DATA / "unihan" / "characters.csv")}
    need(len(chars) >= 1800, "unihan/characters.csv too small")
    missing = [r["hanja"] for r in by_level if r["hanja"] not in chars]
    need(not missing, f"unihan/characters.csv missing {len(missing)} by-level characters")
    missing = [r["hanja"] for r in edu if r["hanja"] not in chars]
    need(not missing, f"unihan/characters.csv missing {len(missing)} educational-list characters")
    need((DATA / "unihan" / "UNICODE-LICENSE.txt").is_file(), "data/unihan/UNICODE-LICENSE.txt is missing")

    if errors:
        print("\n".join(errors[:50]))
        print(f"{len(errors)} problem(s)")
        sys.exit(1)
    print("data OK")


if __name__ == "__main__":
    main()
