# Consumer and expert tiers

Decision for issue #8. The files under `data/` stay complete. The app chooses what to show. Consumer is the default. Expert is a setting in the same app, not a second app and not a set of independent filters. Marks are shared. Hanja and the 2003 leftovers are optional and are labelled as such. Consumer stays aligned with preparing for TOPIK.

Nothing here is an official TOPIK syllabus. TOPIK publishes no word list. Levels stay "unofficial, based on NIKL 2017 level n".

## Vocabulary

The consumer word list is the full NIKL 2017 set, 10,635 words, levels 1–6. A shorter core would hide curriculum words. The learner still picks a level, and "This level and below" still unions easier levels.

Words that are in the 2003 A/B/C list but not in the 2017 list (no shared `krdict_id`, including rows with no krdict link) are expert only. They appear as Legacy vocabulary, labelled as the 2003 learner list and not a TOPIK level. That is 1,326 words, the same count as `docs/level-mapping.md`. They are not mixed into levels 1–6.

A word with several krdict senses shows the first sense in consumer and every sense in expert.

krdict example sentences (Korean, from `examples_ko`) are on the entry in both tiers. Consumer keeps them behind a tap. Expert shows them on the card.

## Grammar

The consumer grammar list is all 336 NIKL 2017 items. Dropping items that lack a krdict explanation would hide real curriculum grammar.

A consumer card shows the pattern, the category, the NIKL meaning, and the first krdict sense when there is one. Expert adds related forms, the NIKL note, the band, the other senses, and the example sentences.

## Hanja

Consumer shows hanja. TOPIK does not test them, and the cards say so. On a word, consumer shows the krdict 원어 only when every character is in the Ministry 1,800 (the set stored from Unihan `kKoreanEducationHanja`, not from the official PDFs). The existing "Show hanja on word cards" switch still hides all of them. The default is on, so Sino-Korean words in that set show the characters without an extra step.

The consumer Hanja list is the unofficial first-level list restricted to characters in that Ministry 1,800. It is labelled as not a syllabus. The middle-school 900 / high-school 900 split is not stored. References links the KICE PDFs.

Expert adds the characters in the unofficial list that are outside the Ministry 1,800 (the 451), hanja on words that use those characters, Unihan `kDefinition`, and a line when Unihan marks the character for Korean names. It does not add a separate name-character catalogue.

한자능력검정시험 grades are not shown as a table. References links the 한국어문회 grade page and the other-materials page. The app does not copy a grade list.

## Glosses and languages

Both tiers offer the eleven krdict translation languages plus Korean definitions. Those glosses are already licensed and written. English is the default until the learner picks.

The six languages in the HSK set that krdict does not gloss (Traditional Chinese, German, Greek, Hindi, Kazakh, Latin) stay in the picker and show English, with that fallback labelled. They are not written in this pass. `docs/sources.md` found no openly licensed Korean dictionary data in those languages, and this pass does not invent glosses.

## What this pass does not do

It does not delete or shrink the stored data. It does not treat `hanja-by-topik-level.csv` as an official TOPIK syllabus. It does not copy NIIED past papers or 한국어문회 grade lists. Those stay in `data/references.json` as links.
