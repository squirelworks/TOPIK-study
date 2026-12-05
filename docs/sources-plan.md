> **Update 2026-12-05:** the survey is done. Results are in [sources.md](sources.md), [topik-official.md](topik-official.md) and [level-mapping.md](level-mapping.md). This file is the original plan, kept for history.

# TOPIK sources plan

Unlike JLPT (Tanos) and HSK (official headword lists), TOPIK has no single official vocabulary list, so sourcing is the main work. Everything below is a **candidate to verify**, not a confirmed fact.

## Candidates

1. **National Institute of Korean Language (국립국어원) learner vocabulary lists**, such as the 한국어 학습용 어휘 목록 (graded learner vocabulary) and the vocabulary and grammar grades in the International Standard Curriculum for Korean (국제 통용 한국어 교육 표준 모형). Check the exact files, levels and licence (e.g. KOGL type).
2. **NIIED / TOPIK official site**: released past papers and any published vocabulary or grammar guidance. Past papers are probably not republishable; use them only for coverage checks.
3. **Openly licensed community lists** (CC BY or CC BY-SA, e.g. Wiktionary frequency lists). These are fallbacks only, and the licence must be compatible.

## Rules

- Record provenance (URL, retrieval date, licence, checksum) for every file before it goes into `data/`.
- Only republish material whose licence allows it. If unclear, flag it for the owner (`needs-owner`).
- Map levels to TOPIK I (1 and 2) and TOPIK II (3 to 6).

## Open owner decisions

- Gloss languages: the same 14 as HSK (with Korean as the target, Korean gloss is dropped or replaced).
- Which source is canonical if several are usable.
