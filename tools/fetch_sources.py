#!/usr/bin/env python3
"""Download the source files into raw/ (gitignored) and print their SHA-256.

Only files whose terms allow redistribution are copied into data/ by the build
scripts. The krdict dump is large (about 85 MB zipped), so it is not committed.
Sources and licences: docs/sources.md.
"""
import sys
import urllib.parse
import urllib.request

from common import RAW, sha256

UA = {"User-Agent": "Mozilla/5.0 (TOPIK-study data fetch)"}
KO = "https://www.korean.go.kr/common/download.do?file_path={p}&c_file_name={c}&o_file_name={o}"

SOURCES = {
    # NIKL 한국어 학습용 어휘 목록 (2003), KOGL type 1.
    "nikl-learner-vocab-2003.xls": KO.format(
        p="etcData", c="5a4a2f5c-66c9-425d-88fb-854289ea2521_0.xls",
        o=urllib.parse.quote("한국어 학습용 어휘 목록.xls")),
    # NIKL 2017 International Standard Curriculum application study, vocab + grammar grades, KOGL type 1.
    "nikl-standard-2017-grades.xlsx": KO.format(
        p="reportData", c="157339df-1904-443a-b1a9-d6d34578ba93.xlsx", o="grades.xlsx"),
    # NIKL 현대 국어 사용 빈도 조사 2 (2005) frequency statistics zip, KOGL type 1.
    "nikl-frequency-2005.zip": KO.format(
        p="reportData", c="2c6f86ef-d5fe-489d-a545-9f6115c3d594_0.zip", o="freq.zip"),
    # 한국어기초사전 full JSON dump (button on the site's "사전 전체 내려받기" popup), CC BY-SA 2.0 KR.
    "krdict-json.zip": "https://krdict.korean.go.kr/dicBatchDownload?seq=223",
    # Unicode Unihan database, Unicode License V3. Latest UCD (18.0.0 as of 2026-07-31).
    "unihan-18.0.0.zip": "https://www.unicode.org/Public/UCD/latest/ucd/Unihan.zip",
}


def main():
    RAW.mkdir(exist_ok=True)
    only = set(sys.argv[1:])
    for name, url in SOURCES.items():
        if only and name not in only:
            continue
        dest = RAW / name
        print(f"fetching {name} ...", flush=True)
        req = urllib.request.Request(url, headers=UA)
        with urllib.request.urlopen(req, timeout=600) as r, open(dest, "wb") as fh:
            while chunk := r.read(1 << 20):
                fh.write(chunk)
        print(f"  {dest.stat().st_size} bytes  sha256 {sha256(dest)}")


if __name__ == "__main__":
    main()
