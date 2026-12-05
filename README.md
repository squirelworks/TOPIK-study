# TOPIK study

Study lists for the TOPIK (Test of Proficiency in Korean), levels 1 to 6, with glosses drawn from the National Institute of Korean Language's openly licensed dictionary. The longer plan is to offer the same 14 languages as JLPT-study and HSK-study.

**Status: source data collected, nothing assembled yet.** The repo holds leveled word and grammar lists from official NIKL sources, a multilingual gloss set from 한국어기초사전, frequency data and the exam facts. How to assemble them into study sets, glossary languages and the licence are open decisions (issues #4 to #6).

## What is here

| | Count |
| --- | --- |
| Words, levels 1 to 6 (NIKL 2017) | 735 / 1,100 / 1,655 / 2,200 / 2,365 / 2,580 = 10,635 |
| Grammar and expression items | 45 / 45 / 67 / 67 / 56 / 56 = 336 |
| Learner list A/B/C (NIKL 2003) | 5,965 words |
| krdict glosses | 11 languages for 12,127 linked entries |
| Hanja (not tested by TOPIK) | 원어 on 6,547 of 10,635 level-list words; unofficial 1,968-character first-level list; MoE 1,800 from Unihan |

Hanja: [docs/hanja.md](docs/hanja.md). Details: [docs/coverage.md](docs/coverage.md), [docs/level-mapping.md](docs/level-mapping.md), [docs/topik-official.md](docs/topik-official.md) (what the exam covers and what may be reused), [docs/sources.md](docs/sources.md) (every source and its licence).

## Layout

- `data/`: one folder per source with a `SOURCE.md` (URL, licence, checksum, changes). See [data/README.md](data/README.md).
- `docs/`: exam survey, source table, level mapping, coverage report and the original [sources plan](docs/sources-plan.md).
- `tools/`: fetch scripts, converters, validator. See [tools/README.md](tools/README.md).

Generated PDFs are never committed; they will be published as release assets.

## Licence

Not decided yet (issue #6). Do not assume one repo-wide licence: the NIKL word lists are KOGL type 1 and the krdict files are CC BY-SA 2.0 KR (share-alike). Credits required by those terms are in [ATTRIBUTION.txt](ATTRIBUTION.txt). Until the owner chooses, nothing here is offered under a licence of our own.
