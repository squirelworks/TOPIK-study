# tools/

Python 3.10+. `pip install -r tools/requirements.txt`. Run from the repository root (the scripts find the repo by their own location).

| Script | Does |
| --- | --- |
| `fetch_sources.py` | Downloads the NIKL spreadsheets, the frequency zip and the krdict JSON dump into `raw/` (gitignored) and prints SHA-256 |
| `build_krdict.py headwords` / `glosses [--all]` | krdict JSON to `data/krdict/` |
| `build_nikl.py` | NIKL 2003 and 2017 spreadsheets to CSV, linked to krdict ids |
| `build_frequency.py` | NIKL 2005 frequency tables to CSV |
| `build_hanja.py` | krdict 원어 + Unihan → hanja-by-word, unofficial by-level list, MoE 1,800, readings |
| `report_coverage.py` | Writes `docs/coverage.md` |
| `validate.py` | Checks the CSV files (counts, columns, ids, links); run in CI |

The PDF build is not set up yet. Generated PDFs are never committed.
