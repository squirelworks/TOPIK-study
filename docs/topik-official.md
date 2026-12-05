# What the official TOPIK covers

A summary of what a TOPIK-study repo has to hit, paraphrased from NIIED (국립국제교육원, which runs TOPIK for the Ministry of Education). Retrieved 2026-12-05. Machine-readable versions of the tables are in `data/topik-exam/`.

**Access note.** `www.topik.go.kr` is a JavaScript site: every page returns an empty redirect shell to curl and to our fetch tool, so its pages could not be read directly (no browser on the build box). The facts below come from NIIED's own `niied.go.kr` TOPIK page and regulation, the official PDFs on `exam.topik.go.kr`, and the one `topik.go.kr` page that did load (the past-paper practice page). Level descriptors come through KAIST Language Center and Wikipedia quoting the official text. Anything not confirmed on an NIIED page is marked below.

## Levels and tests

TOPIK has six levels, decided from the total score of one of two tests. Scores stay valid for 2 years (regulation art. 4).

| Test | Levels | Sections (paper-based, PBT) | Pass lines (total) |
| --- | --- | --- | --- |
| TOPIK I | 1, 2 | Listening 30 items, 40 min; Reading 40 items, 60 min. 200 points | Level 1: 80+; level 2: 140+ |
| TOPIK II | 3, 4, 5, 6 | Listening 50 items, 60 min; Writing 4 items, 50 min; Reading 50 items, 70 min. 300 points | Level 3: 120+; 4: 150+; 5: 190+; 6: 230+ |
| TOPIK Speaking | 1 to 6 | 6 spoken tasks, 30 min, internet-based only. 200 points | 20 / 50 / 90 / 110 / 130 / 160 |

The internet-based tests (IBT) are shorter and scored out of 400 (TOPIK I: 26 listening and 26 reading items) or 600 (TOPIK II: 30 listening, 3 writing, 30 reading), with different pass lines. See `data/topik-exam/levels.csv` and `sections.csv`. TOPIK I and II are separate sittings: you pick the one that matches your target level, and a TOPIK II score below 120 earns no level.

## Question types

- **Listening and reading** are four-option multiple choice. From NIIED's guidance as relayed by test-prep sources (not confirmed on a page we could open): TOPIK I listening asks for replies to short questions, place, topic and picture matching from dialogues, and detail questions on dialogues and announcements; TOPIK I reading covers fill-in-the-blank with the right word or grammar form, central idea, and details from notices, adverts and messages. TOPIK II adds longer talks, interviews and documentaries (listening) and short texts, graphs, longer articles and purpose or attitude questions (reading), with a grammar-and-vocabulary opening block in reading.
- **TOPIK II writing** (official answer guide PDF, 2024 edition): Q51 and Q52 complete a sentence in each of two blanks (10 points per question; practical text and short expository text); Q53 describes data from a chart or table in 200 to 300 characters (30 points); Q54 is a 600 to 700 character argumentative essay (50 points). Scoring for Q53 and Q54 is by task completion, text structure and language use (accuracy and range of vocabulary and grammar, spelling, register). Writing must use formal written endings (not 해요-style or 합니다 in narration where the guide forbids it) and may lose points for fragmentary note style.
- **Speaking** (separate IBT): six tasks from simple answers to longer opinion tasks, graded on the same six-level scale.

## Level descriptors (paraphrased)

Full table with our English paraphrase: `data/topik-exam/levels.csv`. In short:

1. Survival tasks (introductions, shopping, ordering) on personal topics, about 800 basic words.
2. Everyday and public-facility tasks (phone calls, post office, bank), about 1,500 to 2,000 words, paragraph-level, formal versus informal register.
3. Daily life without much difficulty, public facilities and social relationships, familiar social topics, basic written versus spoken distinction.
4. General work tasks, plain news and newspaper content, abstract social topics, common idioms and cultural knowledge.
5. Research or work in a specialist area, unfamiliar topics across politics, economy, society and culture, context-appropriate register.
6. The same at near-fluent accuracy; not native-like, but no real trouble with function or meaning.

## Vocabulary and grammar guidance

NIIED publishes **no official TOPIK word list or grammar list**. The descriptors above give size hints only (about 800 words at level 1, 1,500 to 2,000 at level 2). The closest official material is from NIKL (국립국어원, a different body under the same ministry): the six-level vocabulary and grammar grades of the International Standard Curriculum for Korean, which this repo stores in `data/nikl-standard-2017/` (cumulative 735 and 1,835 words at levels 1 and 2, in line with the NIIED hints). Mapping those curriculum levels to TOPIK levels is our inference, not an NIIED statement. See `docs/level-mapping.md`.

## Past papers, answers and audio: reuse terms

- NIIED posts past papers, answer keys with point values, listening scripts and audio free of charge on `topik.go.kr` (about a dozen PBT sittings, 35th to 102nd). The practice page lets you take them online.
- The papers are copyrighted. NIIED's post for each test, as reported by independent trackers (studysunbae.com, checked 2026-10-08) and by the Korea Education Foundation in Japan (kref.or.jp), says: no copying, editing, transmission, distribution or display without NIIED's permission, no collection for generative-AI training or services, and commercial use needs NIIED's prior approval (contact `topikcopyright@korea.kr`). The kref.or.jp notice also says papers on the official site are free for anyone to use, which means free to read and download, not to republish.
- **Consequence for this repo:** past papers, audio and answer keys are **not copied**. They are linked and used only to check coverage (which words and grammar the questions actually use), and if we ever want to quote questions we need NIIED's written permission. The official TOPIK II writing guide PDF is likewise linked, not stored.
- We could not read NIIED's exact post wording ourselves because `topik.go.kr` could not be fetched; the restriction summary above is second-hand and consistent across independent sources. Treat it as binding.

## What a TOPIK-study repo should therefore cover

1. A leveled word list (levels 1 to 6) and a leveled grammar list: have (NIKL 2017), cross-checked against krdict bands and the 2003 A/B/C list.
2. Glosses in as many learner languages as we can get: krdict gives 11 (7 of our 13 non-Korean languages), the rest need writing.
3. Exam-format information (this document and `data/topik-exam/`): have.
4. Practice material that matches the question types: needs our own writing, since past papers cannot be reused. Candidate types: fill-in grammar, vocabulary-in-context, reading short notices, chart description and essay prompts for writing practice.
5. Hanja and pronunciation notes (krdict `origin` and `pronunciation`): have for linked words.
6. Frequency ordering inside levels (NIKL 2005 and 2002 frequency data): have.
