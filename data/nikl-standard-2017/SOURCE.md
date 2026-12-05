# nikl-standard-2017

- **Source:** 국립국어원, 2017년 국제 통용 한국어 표준 교육과정 적용 연구(4단계), appendix 어휘, 문법 등급 목록 (vocabulary and grammar grade lists for the International Standard Curriculum for Korean), research director 김중섭, published 2017; spreadsheet revised 2018-02-27 and 2020-11-17.
- **Page:** <https://www.korean.go.kr/front/reportData/reportDataView.do?mn_id=45&report_seq=932>
- **File:** `2017년 국제 통용 한국어 표준 교육과정 적용 연구(4단계) 어휘, 문법 등급 목록_20180227_20201117 수정.xlsx`, 701,945 bytes, SHA-256 `2cde28ab90e04728513e65ef5df4baaa400a4055fe2abd1856889cb983c4c3ac`, retrieved 2026-12-05.
- **Licence:** 공공누리 (KOGL) type 1 (attribution). The NIKL report page states: "제1유형: 출처표시 공공저작물 자유이용허락 표시 기준에 따라 저작물의 출처를 구체적으로 표시한 후 이용할 수 있습니다." The report PDF on the same page is not copied here.
- **Contents:** 10,635 vocabulary entries in levels 1 to 6 (735 / 1,100 / 1,655 / 2,200 / 2,365 / 2,580) and 336 grammar and expression items (45 / 45 / 67 / 67 / 56 / 56). The levels are the curriculum's six levels, which line up with TOPIK levels 1 to 6; NIKL does not call it a TOPIK list (see docs/level-mapping.md).
- **Our changes:** XLSX to per-level CSV; `word` keeps NIKL's text, `headword` is the first entry without its homograph number, `entries` lists all entries when NIKL packs several (`무조건02/무조건01`); added `krdict_id` (several ids joined with `|`) and `krdict_link` (`exact` = word and homograph number agree, `word` = unique match by word, `partial` = some entries unmatched, `none`). Grammar column `nikl_note` is NIKL's own memo column.
- **Build:** `tools/build_nikl.py`.
