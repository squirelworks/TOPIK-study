# nikl-learner-2003

- **Source:** 국립국어원 (National Institute of Korean Language), 한국어 학습용 어휘 목록 (Korean learner vocabulary list), published May 2003; page last modified 2015-03-02.
- **Page:** <https://www.korean.go.kr/front/etcData/etcDataView.do?etc_seq=71>
- **File:** `한국어 학습용 어휘 목록.xls` (also published by NIKL as .txt and .hwp), 652,288 bytes, SHA-256 `df05d31942db919668a91234539ed63a200c77f4058a9a135b64c3ed08219475`, retrieved 2026-12-05.
- **Licence:** 공공누리 (KOGL) type 1 (attribution). The NIKL page states: "공공저작물 자유이용허락 표시 기준(공공누리, KOGL) 제1 유형 조건에 따라 저작물의 출처를 구체적으로 표시한 후 이용할 수 있습니다." Type 1 allows commercial use and derivative works with attribution.
- **Contents:** 5,965 words, grade A (step 1) 982, B (step 2) 2,111, C (step 3) 2,872. `freq_rank` is the rank from NIKL's 2002 frequency survey (blank where the source has none). `pos` expands the one-letter code of the source. `note` is the source's 풀이 column (hanja, short gloss or example).
- **Our changes:** XLS to CSV; split the homograph number off the headword (`가격03` -> `가격`, 3); expanded POS codes; added `krdict_id` / `krdict_link` (our link into 한국어기초사전, see data/krdict). Because this list numbers homographs by the Standard Korean Dictionary, a link is made only when word and part of speech identify a single krdict entry.
- **Build:** `tools/build_nikl.py`.
