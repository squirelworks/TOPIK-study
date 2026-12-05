# data/

One folder per source, each with a `SOURCE.md` (URL, licence, checksum of the original, what we changed). Licences differ by folder; do not merge folders without reading `SOURCE.md`. Credits: `../ATTRIBUTION.txt`. Source table: `../docs/sources.md`.

| Folder | Contents | Licence |
| --- | --- | --- |
| `nikl-standard-2017/L1 … L6/` | `vocabulary.csv` (735 / 1,100 / 1,655 / 2,200 / 2,365 / 2,580) and `grammar.csv` (45 / 45 / 67 / 67 / 56 / 56) per level | KOGL type 1 |
| `nikl-learner-2003/` | `vocabulary.csv`, 5,965 words, grade A/B/C | KOGL type 1 |
| `nikl-frequency-2005/` | corpus frequency of words, particles, endings | KOGL type 1 |
| `krdict/` | `headwords.csv`, `senses.csv`, `glosses/<language>.csv` (11 languages), `hanja-by-word.csv`, unofficial `hanja-by-topik-level.csv` | CC BY-SA 2.0 KR |
| `topik-exam/` | `levels.csv` (pass lines, descriptors), `sections.csv` (item counts, timings) | facts, paraphrased |
| `unihan/` | educational 1,800 hanja; Hangul/Yale readings and English definitions for characters we use | Unicode License V3 |

## Joining

`krdict_id` in the NIKL level files points to `krdict/headwords.csv` and `krdict/glosses/*.csv` (several ids are joined with `|`). `krdict_link` says how sure the link is: `exact` (word and homograph number agree), `word` (one candidate by word), `partial`, `none`. All CSV files are UTF-8, comma separated, with a header row.

## Rebuilding

```
python tools/fetch_sources.py          # downloads into raw/ (gitignored)
python tools/build_krdict.py headwords
python tools/build_nikl.py
python tools/build_frequency.py
python tools/build_krdict.py glosses
python tools/build_hanja.py
python tools/report_coverage.py
python tools/validate.py
```
