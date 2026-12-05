#!/usr/bin/env python3
"""raw/nikl-frequency-2005.zip -> data/nikl-frequency-2005/*.csv

NIKL 현대 국어 사용 빈도 조사 2 (2005), KOGL type 1. Only the plain-text statistics tables are
converted (general vocabulary, particles, endings). The 36 MB report PDF is not copied.
"""
import zipfile

from common import DATA, RAW, split_headword, write_csv

TABLES = {
    "일반어휘통계.txt": ("general-vocabulary.csv", "utf-16"),
    "조사통계.txt": ("particles.csv", "cp949"),
    "어미통계.txt": ("endings.csv", "cp949"),
}


def main():
    with zipfile.ZipFile(RAW / "nikl-frequency-2005.zip") as z:
        for src, (dest, enc) in TABLES.items():
            raw_name = src
            text = z.read(raw_name).decode(enc)
            lines = [l for l in text.splitlines() if l.strip()]
            rows = []
            for l in lines[1:]:
                c = l.split("\t")
                if dest == "general-vocabulary.csv":
                    rank, count, word, note, pos = (c + [""] * 5)[:5]
                    head, hom = split_headword(word.strip())
                    rows.append([rank.strip(), count.strip(), word.strip(), head, "" if hom == "0" else hom, note.strip(), pos.strip()])
                else:
                    rank, count, item, cat = (c + [""] * 4)[:4]
                    rows.append([rank.strip(), count.strip(), item.strip(), cat.strip()])
            hdr = (["count_rank", "count", "word", "headword", "homograph_no", "note", "pos"]
                   if dest == "general-vocabulary.csv" else ["count_rank", "count", "item", "category"])
            write_csv(DATA / "nikl-frequency-2005" / dest, hdr, rows)
            print(dest, len(rows))


if __name__ == "__main__":
    main()
