#!/usr/bin/env python3
"""Validate data/ (run in CI). Exits non-zero on the first set of problems."""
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

    if errors:
        print("\n".join(errors[:50]))
        print(f"{len(errors)} problem(s)")
        sys.exit(1)
    print("data OK")


if __name__ == "__main__":
    main()
