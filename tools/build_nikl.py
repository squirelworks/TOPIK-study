#!/usr/bin/env python3
"""Convert the two NIKL (국립국어원) source spreadsheets into CSV under data/.

  raw/nikl-learner-vocab-2003.xls          -> data/nikl-learner-2003/vocabulary.csv
  raw/nikl-standard-2017-grades.xlsx       -> data/nikl-standard-2017/L1..L6/{vocabulary,grammar}.csv

Both sources are KOGL type 1. Our additions: the CSV conversion, per-level split, the cleaned
`headword` / `homograph` columns, and the `krdict_id` link into 한국어기초사전 (needs
data/krdict/headwords.csv; run `build_krdict.py headwords` first).
"""
import collections
import re

import openpyxl
import pandas as pd

from common import DATA, RAW, read_csv, split_headword, split_tokens, write_csv

POS2003 = {"감": "감탄사", "고": "고유 명사", "관": "관형사", "대": "대명사", "동": "동사", "명": "명사",
           "보": "보조 용언", "부": "부사", "불": "분석 불능", "수": "수사", "의": "의존 명사", "형": "형용사"}
GRADE2003 = {"A": 1, "B": 2, "C": 3}


def norm_pos(s):
    return re.sub(r"\s+", "", s or "")


class Krdict:
    def __init__(self):
        self.by_word = collections.defaultdict(list)
        for r in read_csv(DATA / "krdict" / "headwords.csv"):
            self.by_word[r["word"]].append(r)

    def find(self, word, hom, pos_ok=None, grammar=False):
        """Return (krdict_id or '', how). Exact = word + homonym number agree."""
        cands = [r for r in self.by_word.get(word, [])]
        if pos_ok:
            cands = [r for r in cands if pos_ok(norm_pos(r["pos"]), r["unit"])]
        else:
            cands = [r for r in cands if r["unit"] == "word"]
        exact = [r for r in cands if r["homonym_no"] == hom]
        if len(exact) == 1:
            return exact[0]["krdict_id"], "exact"
        if len(cands) == 1:
            return cands[0]["krdict_id"], "word"
        return "", "none"


def pos_compat(pos2003):
    want = set(norm_pos(pos2003).replace("∙", "/").replace("·", "/").split("/"))
    base = {"의존명사": {"의존명사"}, "보조용언": {"보조동사", "보조형용사"}}

    def ok(krpos, unit):
        if unit != "word":
            return False
        for w in want:
            if krpos == w or krpos in base.get(w, set()):
                return True
        return False
    return ok


def grade_label(n):
    return f"L{n}"


def learner_2003(kr):
    df = pd.read_excel(RAW / "nikl-learner-vocab-2003.xls", header=0, dtype=str)
    rows, stats = [], collections.Counter()
    for _, r in df.iterrows():
        word_raw = str(r["단어"]).strip()
        word, hom = split_headword(word_raw)
        pos = POS2003.get(str(r["품사"]).strip(), str(r["품사"]).strip())
        note = "" if pd.isna(r["풀이"]) else str(r["풀이"]).strip()
        g = str(r["등급"]).strip()
        kid, how = kr.find(word, hom, pos_ok=lambda kp, u, p=pos: u == "word" and (kp == norm_pos(p) or p in ("분석 불능", "보조 용언", "고유 명사")))
        if not kid:
            kid, how = kr.find(word, hom)  # POS-blind retry, unique match only
            how = "word-nopos" if kid else "none"
        stats[how] += 1
        rank = "" if pd.isna(r["순위"]) else int(float(r["순위"]))
        rows.append([rank, word_raw, word, "" if hom == "0" else hom, pos, note, g, GRADE2003[g], kid, how])
    rows.sort(key=lambda x: (x[7], x[0] if x[0] != "" else 10**9))
    write_csv(DATA / "nikl-learner-2003" / "vocabulary.csv",
              ["freq_rank", "word", "headword", "homograph_no", "pos", "note", "grade", "step", "krdict_id", "krdict_link"], rows)
    print("nikl-learner-2003:", len(rows), dict(stats))


def standard_2017(kr):
    wb = openpyxl.load_workbook(RAW / "nikl-standard-2017-grades.xlsx", read_only=True)
    vocab = collections.defaultdict(list)
    vstats = collections.Counter()
    for r in wb["어휘"].iter_rows(min_row=2, values_only=True):
        if not r[3]:
            continue
        overall, no, lvl, word_raw, pos, hint, band, _ = r[:8]
        n = int(str(lvl)[0])
        word_raw = str(word_raw).strip()
        toks = split_tokens(word_raw)
        ids, hows = [], []
        poss = [p for p in re.split(r"[/]", norm_pos(pos))]
        for i, t in enumerate(toks):
            w, hom = split_headword(t)
            p = poss[i] if len(poss) == len(toks) else norm_pos(pos)
            kid, how = kr.find(w, hom, pos_ok=pos_compat(p))
            if not kid:
                kid, how = kr.find(w, hom)
                how = "word-nopos" if kid else "none"
            if kid and kid not in ids:
                ids.append(kid)
            hows.append(how)
        link = "none" if not ids else ("exact" if all(h == "exact" for h in hows) and len(ids) == len(toks) else "partial")
        vstats[link] += 1
        first_w, first_h = split_headword(toks[0]) if toks else (word_raw, "0")
        vocab[n].append([int(no), int(overall), word_raw, first_w, " | ".join(t for t in toks), (pos or "").strip(),
                         (hint or "").strip(), band, "|".join(ids), link])
    for n, rows in sorted(vocab.items()):
        rows.sort(key=lambda x: x[0])
        write_csv(DATA / "nikl-standard-2017" / grade_label(n) / "vocabulary.csv",
                  ["no", "overall_no", "word", "headword", "entries", "pos", "hint", "band", "krdict_id", "krdict_link"], rows)
    print("nikl-standard-2017 vocabulary:", {grade_label(n): len(r) for n, r in sorted(vocab.items())}, dict(vstats))

    gram = collections.defaultdict(list)
    gstats = collections.Counter()
    for r in wb["문법"].iter_rows(min_row=2, values_only=True):
        if not r[4]:
            continue
        overall, no, lvl, cat, rep, rel, meaning, band17, band15, memo = (list(r) + [None] * 10)[:10]
        n = int(str(lvl)[0])
        form = str(rep).strip()
        m = re.match(r"^(.*?)(\d)?$", form)
        base, hom = m.group(1), m.group(2) or "0"
        want = {"조사": {"조사"}, "연결어미": {"어미"}, "종결어미": {"어미"}, "전성어미": {"어미"}, "선어말어미": {"어미"}}
        if cat in want:
            ok = lambda kp, u, w=want[cat]: u == "word" and kp in w
        else:
            ok = lambda kp, u: u == "grammar"
        kid, how = kr.find(base, hom, pos_ok=ok)
        gstats[how] += 1
        gram[n].append([int(no), int(overall), cat, form, (rel or ""), (meaning or ""), band17 or "", band15 or "",
                        (memo or ""), kid, how])
    for n, rows in sorted(gram.items()):
        rows.sort(key=lambda x: x[0])
        write_csv(DATA / "nikl-standard-2017" / grade_label(n) / "grammar.csv",
                  ["no", "overall_no", "category", "form", "related_forms", "meaning", "band_2017", "band_2015", "nikl_note",
                   "krdict_id", "krdict_link"], rows)
    print("nikl-standard-2017 grammar:", {grade_label(n): len(r) for n, r in sorted(gram.items())}, dict(gstats))


if __name__ == "__main__":
    kr = Krdict()
    learner_2003(kr)
    standard_2017(kr)
