#!/usr/bin/env python3
"""Convert the 한국어기초사전 (krdict) JSON dump into data/krdict/.

  build_krdict.py headwords   -> data/krdict/headwords.csv  (every word and grammar entry)
  build_krdict.py glosses     -> data/krdict/senses.csv and data/krdict/glosses/<language>.csv
                                 for the entries linked from the NIKL lists (krdict_id column)

Run `headwords` first, then tools/build_nikl.py (which links the NIKL lists to krdict ids),
then `glosses`. Licence of the output: CC BY-SA 2.0 KR (see data/krdict/README.md).
Pass --all to `glosses` to extract every entry (large).
"""
import json
import sys
import zipfile

from common import BAND_EN, DATA, KRDICT_LANGS, L, RAW, feats, read_csv, write_csv

UNITS = {"단어": "word", "문법‧표현": "grammar"}


def entries():
    with zipfile.ZipFile(RAW / "krdict-json.zip") as z:
        for name in sorted(z.namelist(), key=lambda n: int(n.split("_")[0]) if n[0].isdigit() else 0):
            if not name.endswith(".json"):
                continue
            d = json.loads(z.read(name))
            yield from L(d["LexicalResource"]["Lexicon"]["LexicalEntry"])


def head(e):
    ef = feats(e)
    lemma = feats(L(e["Lemma"])[0]).get("writtenForm", "")
    return ef, lemma


def headwords():
    rows = []
    for e in entries():
        ef, lemma = head(e)
        unit = UNITS.get(ef.get("lexicalUnit"))
        if not unit:
            continue
        pron = ""
        for wf in L(e.get("WordForm")):
            f = feats(wf)
            if f.get("type") == "발음":
                pron = f.get("pronunciation", "")
                break
        rows.append([
            e["val"], lemma, ef.get("homonym_number", "0"), unit, ef.get("partOfSpeech", ""),
            BAND_EN.get(ef.get("vocabularyLevel", "없음"), "none"), ef.get("origin", ""), pron,
            len(L(e["Sense"])),
        ])
    rows.sort(key=lambda r: (r[1], int(r[2] or 0), int(r[0])))
    write_csv(DATA / "krdict" / "headwords.csv",
              ["krdict_id", "word", "homonym_no", "unit", "pos", "level", "origin", "pronunciation", "senses"], rows)
    print(f"headwords.csv: {len(rows)} rows")


def wanted_ids(all_ids):
    ids = set()
    if all_ids:
        return None
    for p in DATA.glob("nikl-*/**/*.csv"):
        for r in read_csv(p):
            for i in (r.get("krdict_id") or "").split("|"):
                if i:
                    ids.add(i)
    return ids


def glosses(all_ids=False):
    want = wanted_ids(all_ids)
    senses, per_lang = [], {l: [] for l in KRDICT_LANGS.values()}
    seen = set()
    for e in entries():
        ef, lemma = head(e)
        if ef.get("lexicalUnit") not in UNITS or e["val"] in seen:
            continue
        if want is not None and e["val"] not in want:
            continue
        seen.add(e["val"])
        for s in L(e["Sense"]):
            sf = feats(s)
            sno = s.get("val", "1")
            exs = []
            for ex in L(s.get("SenseExample")):
                f = feats(ex)
                exs.extend(x.get("val", "").strip() for x in L(ex.get("feat")) if x.get("att") == "example")
                if len(exs) >= 2:
                    break
            senses.append([e["val"], sno, lemma, sf.get("definition", "").strip(),
                           sf.get("annotation", "").strip(), " | ".join(exs[:2])])
            for eq in L(s.get("Equivalent")):
                f = feats(eq)
                lang = KRDICT_LANGS.get(f.get("language"))
                if lang and (f.get("lemma") or "").strip():
                    per_lang[lang].append([e["val"], sno, lemma, f["lemma"].strip(), (f.get("definition") or "").strip()])
    write_csv(DATA / "krdict" / "senses.csv",
              ["krdict_id", "sense_no", "word", "definition_ko", "usage_note_ko", "examples_ko"], senses)
    for lang, rows in per_lang.items():
        write_csv(DATA / "krdict" / "glosses" / f"{lang}.csv",
                  ["krdict_id", "sense_no", "word", "gloss", "definition"], rows)
        print(f"glosses/{lang}.csv: {len(rows)} sense rows")
    print(f"senses.csv: {len(senses)} rows for {len(seen)} entries")


if __name__ == "__main__":
    cmd = sys.argv[1] if len(sys.argv) > 1 else ""
    if cmd == "headwords":
        headwords()
    elif cmd == "glosses":
        glosses("--all" in sys.argv)
    else:
        sys.exit(__doc__)
