# Level mapping evidence

Which source should be canonical, and how do its levels map to TOPIK I (levels 1, 2) and TOPIK II (levels 3 to 6)? Numbers are from `docs/coverage.md` (regenerate with `tools/report_coverage.py`).

## The three graded sources

| Source | Levels | Words | Licence |
| --- | --- | --- | --- |
| NIKL 2017 curriculum grades (`data/nikl-standard-2017/`) | 1 to 6 | 10,635 plus 336 grammar items | KOGL 1 |
| NIKL 2003 learner list (`data/nikl-learner-2003/`) | A, B, C (three steps) | 5,965 | KOGL 1 |
| krdict level tag (`data/krdict/headwords.csv`) | beginner, intermediate, advanced (and none) | 47,615 of 52,551 word and grammar entries tagged | CC BY-SA 2.0 KR |

## Findings

- **2017 vs krdict.** The 2017 lists were built on krdict: 735 + 1,100 words (levels 1 and 2) are 1,751 of 1,835 tagged beginner, level 3 and 4 words are overwhelmingly intermediate (3,729 of 3,855), and levels 5 and 6 are overwhelmingly advanced (4,781 of 4,945). Levels 1 and 2 together are the krdict beginner band, 3 and 4 are intermediate, 5 and 6 are advanced. That is the same TOPIK I / II (3-4) / II (5-6) banding NIIED uses.
- **2017 vs 2003.** The 2003 list is older and smaller. Grade A (982 words) mostly falls in 2017 levels 1 and 2 (843 of 982 linked), B spreads over levels 2 to 4, and C over levels 3 to 6, so A, B and C line up roughly with beginner, intermediate and the lower half of advanced. 1,326 of its words (those that could not be matched, mostly different dictionary numbering or since dropped) are not in the 2017 list.
- **Against NIIED's own size hints.** NIIED says level 1 is about 800 words and level 2 about 1,500 to 2,000. The 2017 cumulative counts are 735 and 1,835, which fit.
- **Caveat.** NIKL calls its 2017 levels curriculum levels (국제 통용 한국어 표준 교육과정). They are not an NIIED TOPIK syllabus, and TOPIK questions can use words from outside a given level. Treat the mapping as "study level that prepares for TOPIK level n".

## Decision (issue #4)

**Adopted by the owner on 2026-12-05.** The mapping below is **unofficial**: NIIED publishes no TOPIK word list, so the app and docs must label levels as "unofficial, based on NIKL 2017 level n".

## Recommendation (issue #4)

- **Canonical:** the NIKL 2017 six-level lists for words and grammar, because they are official, have exactly six levels, are the newest, are KOGL type 1 (free to redistribute), and agree with krdict's bands and NIIED's size hints.
- **Level mapping:** 2017 level n = TOPIK level n. TOPIK I = levels 1 and 2; TOPIK II = levels 3 to 6.
- **Use the 2003 A/B/C list** only as a cross-check and a frequency-rank source (`freq_rank`), not as a level system.
- **Use krdict** for glosses, hanja, pronunciation and example sentences, and as the band cross-check.
