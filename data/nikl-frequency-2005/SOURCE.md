# nikl-frequency-2005

- **Source:** 국립국어원, 현대 국어 사용 빈도 조사 2 (Modern Korean usage frequency survey 2), 2005, research director 김한샘.
- **Page:** <https://www.korean.go.kr/front/reportData/reportDataView.do?mn_id=45&report_seq=1>
- **File:** `현대 국어 사용 빈도 조사 2.zip`, 39,882,513 bytes, SHA-256 `e9d5b0baf3880dee5bff7681fc641f6b014a365705b674e0ea7105ba2c8a9251`, retrieved 2026-12-05. Only the text tables `일반어휘통계`, `조사통계`, `어미통계` are converted. The report PDF in the zip is not copied.
- **Licence:** 공공누리 (KOGL) type 1 (attribution), as stated on the page: "제1유형: 출처표시 공공저작물 자유이용허락 표시 기준에 따라 저작물의 출처를 구체적으로 표시한 후 이용할 수 있습니다."
- **Contents:** corpus counts per word (82,501 rows), particle (235) and ending (1,054) usage. `count_rank` is the source's 순위 column (words with equal counts share a rank). Homograph numbers follow the Standard Korean Dictionary.
- **Our changes:** text (UTF-16 / CP949) to UTF-8 CSV; split the homograph number into `headword` and `homograph_no`.
- **Build:** `tools/build_frequency.py`.
