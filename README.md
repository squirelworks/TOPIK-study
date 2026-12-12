# TOPIK study

Study lists for the TOPIK (Test of Proficiency in Korean), levels 1 to 6, with glosses drawn from the National Institute of Korean Language's openly licensed dictionary. The longer plan is to offer the same 14 languages as JLPT-study and HSK-study.

**Status: source data is in the tree, and an offline app is in [`app/`](app/README.md).** The repo holds leveled word and grammar lists from official NIKL sources, a multilingual gloss set from 한국어기초사전, frequency data and the exam facts. Levels follow NIKL 2017 level n = TOPIK level n, an **unofficial** mapping because TOPIK publishes no word list (#4). The app reads those files at build time. Languages krdict does not gloss fall back to English. The licence is split (#6).

## What is here

| | Count |
| --- | --- |
| Words, levels 1 to 6 (NIKL 2017) | 735 / 1,100 / 1,655 / 2,200 / 2,365 / 2,580 = 10,635 |
| Grammar and expression items | 45 / 45 / 67 / 67 / 56 / 56 = 336 |
| Learner list A/B/C (NIKL 2003) | 5,965 words |
| krdict glosses | 11 languages for 12,127 linked entries |
| Hanja (not tested by TOPIK) | 원어 on 6,547 of 10,635 level-list words; unofficial 1,968-character first-level list; MoE 1,800 from Unihan |

Hanja: [docs/hanja.md](docs/hanja.md). The app's consumer and expert split is [docs/tiers.md](docs/tiers.md). Details: [docs/coverage.md](docs/coverage.md), [docs/level-mapping.md](docs/level-mapping.md), [docs/topik-official.md](docs/topik-official.md) (what the exam covers and what may be reused), [docs/sources.md](docs/sources.md) (every source and its licence). Linked-only sources are also in [data/references.json](data/references.json).

## Layout

- `data/`: one folder per source with a `SOURCE.md` (URL, licence, checksum, changes). See [data/README.md](data/README.md).
- `docs/`: exam survey, source table, level mapping, coverage report and the original [sources plan](docs/sources-plan.md).
- `tools/`: fetch scripts, converters, validator. See [tools/README.md](tools/README.md).
- `app/`: Kotlin/Compose app for Android and desktop. It bundles nothing from `data/` into git; the build copies the lists. See [app/README.md](app/README.md).

Generated PDFs are never committed; they will be published as release assets.

## Licence

Split licence (owner decision, issue #6): our own writing and tools are CC BY-SA 4.0, the NIKL lists keep KOGL type 1, and krdict data and anything derived from it keep CC BY-SA 2.0 KR. See [LICENSE](LICENSE) and the credits in [ATTRIBUTION.txt](ATTRIBUTION.txt).
