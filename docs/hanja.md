# Hanja in TOPIK-study

TOPIK itself does not test hanja. We still include them. Many of the words in the official NIKL level lists are Sino-Korean, and being able to read the characters helps with those words, with street signs, names and news, and with any later work that goes beyond the test. The data here is as complete as we can make it from openly licensed sources. What an app actually shows — a short consumer set versus the full expert set — is a later editorial decision (see the open issue on consumer vs expert tiers). Nothing in this folder is an official TOPIK syllabus.

## What is stored

| File | What it is | Licence |
| --- | --- | --- |
| `data/krdict/hanja-by-word.csv` | The krdict 원어 (original-script) field, with CJK ideographs extracted, for every headword. Native Korean and Western loanwords are left blank. Join to the NIKL 2017 and 2003 lists by `krdict_id`. | CC BY-SA 2.0 KR (derived from krdict) |
| `data/krdict/hanja-by-topik-level.csv` | **Unofficial, derived, not part of TOPIK.** Each character at the first NIKL 2017 / TOPIK level whose listed words use it, with per-level word counts and example words. | CC BY-SA 2.0 KR (derived from krdict 원어 + the KOGL type 1 level lists) |
| `data/unihan/korean-education-hanja.csv` | The Ministry of Education 한문 교육용 기초 한자 1,800, as published in Unicode Unihan (`kKoreanEducationHanja`, year 2007). No middle-school / high-school split. | Unicode License V3 |
| `data/unihan/characters.csv` | `kHangul`, `kKorean` and `kDefinition` for every character used above. | Unicode License V3 |

The NIKL list CSVs themselves are unchanged (they stay KOGL type 1). Hanja from krdict are kept in the CC BY-SA 2.0 KR folder.

## Counting rules (unofficial level list)

- A word contributes its hanja only when its linked krdict 원어 contains CJK ideographs (Unicode ranges 한자, Extension A, compatibility ideographs, Extension B–F). Latin-script 원어 (loanwords) and empty 원어 (native words, particles, endings) contribute nothing.
- Each distinct character in a word's 원어 is counted once for that word, even if the string repeats it.
- When a list row has several `krdict_id` values, the characters of all of them are used.
- `first_level` is the lowest NIKL 2017 level (1 to 6) at which any listed word uses the character. That is our stand-in for a TOPIK level, not an official assignment.
- `word_count` and `words_L1`…`words_L6` count list rows, not distinct headword strings.
- `example_words` are up to eight headwords from that first level, in list order.
- `in_moe_1800` is `yes` when the character, or its NFKC unified form, is in the Unihan 1,800.
- Grammar items are not included. The 2003 A/B/C list is not used to assign a first level (it has only three grades); it can still be joined to `hanja-by-word.csv` by `krdict_id`.

## Coverage (built 2026-12-05)

| | Count |
| --- | --- |
| krdict headwords with hanja 원어 | 33,113 of 52,551 |
| NIKL 2017 words with hanja | 6,547 of 10,635 (L1 298 / L2 495 / L3 978 / L4 1,256 / L5 1,672 / L6 1,848) |
| NIKL 2003 words with hanja (via `krdict_id`) | 2,955 of 5,965 (406 rows have no krdict link) |
| Distinct characters in the 2017 lists (unofficial level list) | 1,968 |
| New characters at first_level 1 to 6 | 339 / 355 / 382 / 303 / 276 / 313 |
| Of those 1,968, also in the MoE 1,800 | 1,517 |
| Characters in the lists but not in the MoE 1,800 | 451 |
| MoE 1,800 not used in the 2017 lists | 283 |
| Characters in `unihan/characters.csv` | 3,104 (list hanja + all other krdict 원어 hanja + the 1,800) |

The 2003 list's own 풀이 column already has hanja for many rows (KOGL type 1). It almost always agrees with krdict; only three linked rows have hanja in the 풀이 and none in krdict (동전/銅錢, 면/面, 홍수/洪水). We did not copy those three into the BY-SA files.

## Official 1,800: licence and the 900 / 900 split

The list is the Ministry of Education (then 교육인적자원부) 한문 교육용 기초 한자 1,800, announced on 30 December 2000: 44 characters replaced in the 1972 list of 1,800, then some glyph forms revised on 30 August 2007. It is 900 characters for middle school and 900 for high school.

**Stored:** the 1,800-character set only, from Unicode Unihan 18.0.0 (`kKoreanEducationHanja` = 2007), under the Unicode License V3. Unicode describes this property as that official educational list.

**Linked, not stored:** the official PDFs that show the middle-school / high-school split, and the 1972 list.

- Korea Institute for Curriculum and Evaluation (KICE), CSAT help page “[한문 교육용 기초 한자 1,800자는 무엇인가요?](https://www.suneung.re.kr/boardCnts/view.do?boardID=1500231&boardSeq=3016442&lev=0)”, with attachments `한문교육용기초한자(2014학년도부터_적용).pdf` and `한문교육용기초한자(1972년)[1].pdf`. The PDFs are scans (no text layer). The KICE site footer states “COPYRIGHT(C) 2019 by KICE. ALL RIGHTS RESERVED.” There is no 공공누리 (KOGL) mark on the page or in the PDFs.
- The Ministry of Education's general [copyright policy](https://www.moe.go.kr/sub/infoRenew.do?m=070105&page=070105&s=moe) allows free use of works that carry a KOGL mark, and asks for prior consultation when there is no mark. We did not contact anyone, so we did not copy the PDFs or transcribe the 900 / 900 split from them.
- A 편수자료 (textbook-editing) PDF circulating at provincial offices of education reprints the split list; the copy we tried to fetch from jne.go.kr did not download, and we did not treat a reprint as a licence.

If a KOGL type 1 (or type 0) official file of the 900 / 900 split turns up later, it can be added. Until then the split stays linked only.

## 한자능력검정시험 grade lists

The main test is the 전국한자능력검정시험, run by 사단법인 한국어문회 (<https://www.hanja.re.kr/>). Grades run from 8급 (50 characters, a starter grade) through 7급 II and 7급, 6급 II to 1급, then 특급 II and 특급 (reading targets up to 5,978). 3급 is described on their grade page as including all 1,800 Ministry characters. Higher grades include all characters of the grades below them.

**Linked only; the grade-to-character lists are not stored.** 한국어문회 states that copyright and ownership of the past papers belong to it, and that unauthorised copying and use are forbidden; publication or online use of the papers needs a separate contract and a fee (see [기타자료](https://www.hanja.re.kr/kccpt/exam/otherData.do)). No licence was found that allows us to republish the 급수별 배정한자 lists. Community conversions (for example rycont/hanja-grade-dataset) themselves say the copyright stays with 한국어문회.

We also do not store a “plain facts” character-to-grade lookup. Which character belongs to which grade is the content of that list; republishing the whole assignment would be copying it. The public grade *structure* (how many characters each grade is supposed to cover) is exam-format information, paraphrased above, and can be checked on their [급수배정](https://www.hanja.re.kr/kccpt/exam/levelConfirm.do) page.

Other associations run their own hanja tests with their own lists. Treat those the same way: link, do not copy, unless a licence is verified.

## The app, later

Data stays complete. An editorial pass should decide what a consumer-facing TOPIK app shows (for example: hanja only on Sino-Korean words, or only characters from levels 1–2 and the middle-school 900) and what an expert mode adds (the rest of the 1,800, the 451 list characters outside the school list, readings, name-use characters). That pass is tracked in the issue on consumer vs expert tiers. Until it happens, do not treat `hanja-by-topik-level.csv` as a syllabus.
