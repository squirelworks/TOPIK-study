package com.squirelworks.topik.data

enum class Section { Vocabulary, Grammar, Hanja, Legacy }

/** Consumer prepares for TOPIK. Expert adds the extra lists and the fuller cards. */
enum class StudyTier { Consumer, Expert }

enum class ListFilter { All, Known, Learning, New }

enum class Mark { Known, Learning }

data class SenseLine(
    val gloss: String,
    val definition: String,
    val languageCode: String,
    val examples: List<String> = emptyList(),
)

data class StudyRow(
    val key: String,
    val section: Section,
    val level: Int,
    val no: Int,
    val title: String,
    val listForm: String = "",
    val pos: String = "",
    val hanja: String = "",
    val pronunciation: String = "",
    val senses: List<SenseLine> = emptyList(),
    val hint: String = "",
    val extra: String = "",
    val note: String = "",
    val search: String = "",
    /** Related forms, notes, and Unihan definitions. The screen shows this in Expert only. */
    val expertDetail: String = "",
    /** False when any character in [hanja] is outside the Ministry 1,800. */
    val hanjaInMinistry: Boolean = true,
)

fun StudyRow.visibleHanja(showHanja: Boolean, tier: StudyTier): String {
    if (!showHanja || hanja.isBlank()) return ""
    if (tier == StudyTier.Expert || hanjaInMinistry) return hanja
    return ""
}

fun StudyRow.visibleExpertDetail(tier: StudyTier): String =
    if (tier == StudyTier.Expert) expertDetail else ""

/** Consumer cards show the first sense. Expert cards show every sense. Examples stay on the sense either way. */
fun List<SenseLine>.forTier(tier: StudyTier): List<SenseLine> = when {
    tier == StudyTier.Expert || size <= 1 -> this
    else -> listOf(first())
}

fun displayNumber(level: Int, no: Int): String = when {
    level == 0 && no >= UNRANKED_LEGACY -> "2003"
    level == 0 -> "2003 · $no"
    else -> "L$level · $no"
}

fun numberDescription(level: Int, no: Int): String = when {
    level == 0 && no >= UNRANKED_LEGACY -> "2003 learner list, no frequency rank"
    level == 0 -> "2003 learner list, rank $no"
    else -> "Level L$level, number $no"
}

private const val UNRANKED_LEGACY = 100_000

fun sectionTitle(section: Section): String = when (section) {
    Section.Vocabulary -> "Vocabulary"
    Section.Grammar -> "Grammar"
    Section.Hanja -> "Hanja"
    Section.Legacy -> "Legacy"
}

fun examBand(level: Int): String = if (level <= 2) "TOPIK I" else "TOPIK II"

fun unofficialLabel(level: Int): String = "Unofficial, based on NIKL 2017 level $level"

/** Chosen level first, then easier levels. [easiestFirst] reverses that. */
fun levelsIncluded(chosen: Int, cumulative: Boolean, easiestFirst: Boolean): List<Int> {
    if (chosen !in 1..6) throw IllegalArgumentException("Unknown level $chosen")
    if (!cumulative) return listOf(chosen)
    val included = (1..chosen).toList()
    return if (easiestFirst) included else included.asReversed()
}

fun filterRows(
    entries: List<StudyRow>,
    filter: ListFilter,
    knownKeys: Set<String>,
    learningKeys: Set<String>,
    query: String,
): List<StudyRow> {
    val marked = when (filter) {
        ListFilter.All -> entries
        ListFilter.Known -> entries.filter { it.key in knownKeys }
        ListFilter.Learning -> entries.filter { it.key in learningKeys }
        ListFilter.New -> entries.filter { it.key !in knownKeys && it.key !in learningKeys }
    }
    val needle = query.trim()
    if (needle.isEmpty()) return marked
    return marked.filter { it.search.contains(needle, ignoreCase = true) }
}

private data class RawSense(val no: Int, val gloss: String, val definition: String)

private data class RawWord(
    val level: Int,
    val no: Int,
    val word: String,
    val headword: String,
    val pos: String,
    val hint: String,
    val band: String,
    val ids: List<String>,
)

private data class RawGrammar(
    val level: Int,
    val no: Int,
    val category: String,
    val form: String,
    val related: String,
    val meaning: String,
    val band: String,
    val note: String,
    val ids: List<String>,
)

private data class RawHanja(
    val level: Int,
    val no: Int,
    val character: String,
    val codepoint: String,
    val reading: String,
    val romanization: String,
    val examples: String,
    val wordCount: String,
    val inMoe: String,
)

class StudyRepository(private val source: StudySource) {
    private val vocabulary: Map<Int, List<RawWord>>
    private val grammar: Map<Int, List<RawGrammar>>
    private val hanja: Map<Int, List<RawHanja>>
    private val legacy: List<RawWord>
    private val hanjaById: Map<String, String>
    private val pronunciationById: Map<String, String>
    private val ministry: Set<String>
    private val hanjaDefinitions: Map<String, String>
    private val hanjaNameUse: Set<String>
    private val examplesById: Map<String, Map<Int, List<String>>>
    private val glossCache = HashMap<String, Map<String, List<RawSense>>>()

    init {
        val words = HashMap<Int, List<RawWord>>()
        val grammarRows = HashMap<Int, List<RawGrammar>>()
        val ids = HashSet<String>()
        for (level in 1..6) {
            val vocabPath = "nikl-standard-2017/L$level/vocabulary.csv"
            val grammarPath = "nikl-standard-2017/L$level/grammar.csv"
            val parsedWords = parseVocabulary(readRequired(vocabPath), level)
            val parsedGrammar = parseGrammar(readRequired(grammarPath), level)
            words[level] = parsedWords
            grammarRows[level] = parsedGrammar
            parsedWords.forEach { ids.addAll(it.ids) }
            parsedGrammar.forEach { ids.addAll(it.ids) }
        }
        vocabulary = words
        grammar = grammarRows
        val curriculumIds = ids.toSet()
        legacy = parseLegacy(source.read(LEARNER_2003)?.decodeToString(), curriculumIds)
        legacy.forEach { ids.addAll(it.ids) }
        hanja = parseHanjaLevels(source.read(HANJA_LEVELS)?.decodeToString())
        hanjaById = indexValues(source.read(HANJA_WORDS)?.decodeToString(), HANJA_WORDS, "hanja", ids)
        pronunciationById = indexValues(source.read(HEADWORDS)?.decodeToString(), HEADWORDS, "pronunciation", ids)
        val unihan = parseUnihan(source.read(UNIHAN)?.decodeToString())
        ministry = unihan.ministry
        hanjaDefinitions = unihan.definitions
        hanjaNameUse = unihan.nameUse
        examplesById = parseExamples(source.read(SENSES)?.decodeToString())
    }

    fun count(section: Section, level: Int, tier: StudyTier = StudyTier.Consumer): Int = when (section) {
        Section.Vocabulary -> vocabulary[level]?.size ?: 0
        Section.Grammar -> grammar[level]?.size ?: 0
        Section.Hanja -> hanja[level].orEmpty().count { tier == StudyTier.Expert || it.inMoe == "yes" }
        Section.Legacy -> if (tier == StudyTier.Expert) legacy.size else 0
    }

    fun rows(
        section: Section,
        level: Int,
        language: GlossLanguage,
        cumulative: Boolean,
        easiestFirst: Boolean,
        tier: StudyTier = StudyTier.Consumer,
    ): List<StudyRow> {
        val english = loadGlosses(GlossLanguages.english)
        val requested = if (language.folder == null) emptyMap() else loadGlosses(language)
        return when (section) {
            Section.Vocabulary -> levelsIncluded(level, cumulative, easiestFirst).flatMap { id ->
                vocabulary[id].orEmpty().map { word -> word.toRow(language, requested, english, tier, legacy = false) }
            }
            Section.Grammar -> levelsIncluded(level, cumulative, easiestFirst).flatMap { id ->
                grammar[id].orEmpty().map { item -> item.toRow(language, requested, english, tier) }
            }
            Section.Hanja -> levelsIncluded(level, cumulative, easiestFirst).flatMap { id ->
                hanja[id].orEmpty()
                    .filter { tier == StudyTier.Expert || it.inMoe == "yes" }
                    .map { item -> item.toRow(tier) }
            }
            Section.Legacy -> if (tier == StudyTier.Expert) {
                legacy.map { word -> word.toRow(language, requested, english, tier, legacy = true) }
            } else {
                emptyList()
            }
        }
    }

    private fun readRequired(path: String): String =
        source.read(path)?.decodeToString() ?: throw MissingStudyFileException(path)

    private fun loadGlosses(language: GlossLanguage): Map<String, List<RawSense>> {
        val folder = language.folder ?: return emptyMap()
        glossCache[folder]?.let { return it }
        val text = when (folder) {
            "korean" -> source.read(SENSES)?.decodeToString()
            else -> source.read(glossPath(folder))?.decodeToString()
        }
        val parsed = when {
            text.isNullOrBlank() -> emptyMap()
            folder == "korean" -> parseKoreanSenses(text)
            else -> parseGlosses(text)
        }
        glossCache[folder] = parsed
        return parsed
    }

    private fun RawWord.toRow(
        language: GlossLanguage,
        requested: Map<String, List<RawSense>>,
        english: Map<String, List<RawSense>>,
        tier: StudyTier,
        legacy: Boolean,
    ): StudyRow {
        val senses = resolveSenses(ids, language, requested, english).forTier(tier)
        val hanjaText = joinIds(ids, hanjaById)
        val spoken = joinIds(ids, pronunciationById)
        val title = headword.ifBlank { word }
        val grade = if (legacy && band.isNotBlank()) "Grade $band" else ""
        val note = if (legacy) {
            "In the 2003 NIKL learner list, not in the 2017 curriculum. Not a TOPIK level."
        } else {
            ""
        }
        val extra = if (!legacy && band.isNotBlank()) "NIKL band: $band" else ""
        val key = if (legacy) "legacy/2003/$no" else "vocabulary/L$level/$no"
        val section = if (legacy) Section.Legacy else Section.Vocabulary
        val rowLevel = if (legacy) 0 else level
        return StudyRow(
            key = key,
            section = section,
            level = rowLevel,
            no = no,
            title = title,
            listForm = word,
            pos = pos,
            hanja = hanjaText,
            hanjaInMinistry = hanjaInMinistryList(hanjaText, ministry),
            pronunciation = spoken,
            senses = senses,
            hint = if (legacy) grade else hint,
            extra = extra,
            note = note,
            search = searchBlob(title, word, pos, hanjaText, spoken, hint, "$extra $grade $note", senses, rowLevel, no),
        )
    }

    private fun RawGrammar.toRow(
        language: GlossLanguage,
        requested: Map<String, List<RawSense>>,
        english: Map<String, List<RawSense>>,
        tier: StudyTier,
    ): StudyRow {
        val senses = resolveSenses(ids, language, requested, english).forTier(tier)
        val pieces = listOf(
            related.takeIf { it.isNotBlank() }?.let { "Related forms: $it" },
            note.takeIf { it.isNotBlank() },
            band.takeIf { it.isNotBlank() }?.let { "NIKL band: $it" },
        ).filterNotNull()
        val detail = pieces.joinToString("\n")
        val searchableDetail = if (tier == StudyTier.Expert) detail else ""
        return StudyRow(
            key = "grammar/L$level/$no",
            section = Section.Grammar,
            level = level,
            no = no,
            title = form,
            pos = category,
            senses = senses,
            hint = meaning,
            expertDetail = detail,
            search = searchBlob(form, form, category, "", "", meaning, searchableDetail, senses, level, no),
        )
    }

    private fun RawHanja.toRow(tier: StudyTier): StudyRow {
        val readingLine = listOf(reading, romanization).filter { it.isNotBlank() }.joinToString(" · ")
        val moe = if (inMoe == "yes") "In the Ministry 1,800" else "Not in the Ministry 1,800"
        val extra = listOf("$wordCount words in the lists", moe).joinToString("\n")
        val definition = hanjaDefinitions[character].orEmpty()
        val nameLine = if (character in hanjaNameUse) {
            "Unihan also lists this character for Korean names."
        } else {
            ""
        }
        val detail = listOf(definition, nameLine).filter { it.isNotBlank() }.joinToString("\n")
        val searchableDetail = if (tier == StudyTier.Expert) detail else ""
        return StudyRow(
            key = "hanja/L$level/$codepoint",
            section = Section.Hanja,
            level = level,
            no = no,
            title = character,
            pronunciation = readingLine,
            hint = examples,
            extra = extra,
            expertDetail = detail,
            hanjaInMinistry = inMoe == "yes",
            note = "Not tested by TOPIK. Unofficial: first NIKL 2017 level whose words use this character. Not a syllabus. Readings are from Unicode Unihan.",
            search = searchBlob(character, character, readingLine, character, romanization, examples, "$extra $searchableDetail", emptyList(), level, no),
        )
    }

    private fun resolveSenses(
        ids: List<String>,
        language: GlossLanguage,
        requested: Map<String, List<RawSense>>,
        english: Map<String, List<RawSense>>,
    ): List<SenseLine> {
        if (language.folder != null) {
            val own = sensesFor(ids, requested, language.code)
            if (own.isNotEmpty()) return own
        }
        return sensesFor(ids, english, "en")
    }

    private fun sensesFor(
        ids: List<String>,
        glosses: Map<String, List<RawSense>>,
        code: String,
    ): List<SenseLine> = ids.flatMap { id ->
        glosses[id].orEmpty().sortedBy { it.no }.map { raw ->
            SenseLine(
                gloss = raw.gloss,
                definition = raw.definition,
                languageCode = code,
                examples = examplesById[id]?.get(raw.no).orEmpty(),
            )
        }
    }

    private companion object {
        const val HANJA_WORDS = "krdict/hanja-by-word.csv"
        const val HANJA_LEVELS = "krdict/hanja-by-topik-level.csv"
        const val HEADWORDS = "krdict/headwords.csv"
        const val SENSES = "krdict/senses.csv"
        const val LEARNER_2003 = "nikl-learner-2003/vocabulary.csv"
        const val UNIHAN = "unihan/characters.csv"

        fun glossPath(folder: String) = "krdict/glosses/$folder.csv"
    }
}

private fun searchBlob(
    title: String,
    listForm: String,
    pos: String,
    hanja: String,
    pronunciation: String,
    hint: String,
    extra: String,
    senses: List<SenseLine>,
    level: Int,
    no: Int,
): String = buildString {
    append(title)
    append(' ')
    append(listForm)
    append(' ')
    append(pos)
    append(' ')
    append(hanja)
    append(' ')
    append(pronunciation)
    append(' ')
    append(hint)
    append(' ')
    append(extra)
    append(' ')
    for (sense in senses) {
        append(sense.gloss)
        append(' ')
        append(sense.definition)
        append(' ')
        for (example in sense.examples) {
            append(example)
            append(' ')
        }
    }
    append(displayNumber(level, no))
}

private fun joinIds(ids: List<String>, values: Map<String, String>): String {
    val seen = LinkedHashSet<String>()
    for (id in ids) {
        val value = values[id]?.trim().orEmpty()
        if (value.isNotEmpty()) seen.add(value)
    }
    return seen.joinToString(" ")
}

private fun splitIds(raw: String): List<String> = raw.split('|').map { it.trim() }.filter { it.isNotEmpty() }

private fun parseVocabulary(text: String, level: Int): List<RawWord> {
    val table = readTable(text, "L$level vocabulary")
    val noCol = table.col("no")
    val wordCol = table.col("word")
    val headCol = table.col("headword")
    val posCol = table.col("pos")
    val hintCol = table.col("hint")
    val bandCol = table.col("band")
    val idCol = table.col("krdict_id")
    return table.rows.mapIndexed { index, row ->
        val no = table.cell(row, noCol).toIntOrNull()
            ?: error("L$level vocabulary row ${index + 2} has no number")
        RawWord(
            level = level,
            no = no,
            word = table.cell(row, wordCol),
            headword = table.cell(row, headCol),
            pos = table.cell(row, posCol),
            hint = table.cell(row, hintCol),
            band = table.cell(row, bandCol),
            ids = splitIds(table.cell(row, idCol)),
        )
    }
}

private fun parseGrammar(text: String, level: Int): List<RawGrammar> {
    val table = readTable(text, "L$level grammar")
    val noCol = table.col("no")
    val categoryCol = table.col("category")
    val formCol = table.col("form")
    val relatedCol = table.col("related_forms")
    val meaningCol = table.col("meaning")
    val bandCol = table.col("band_2017")
    val noteCol = table.col("nikl_note")
    val idCol = table.col("krdict_id")
    return table.rows.map { row ->
        RawGrammar(
            level = level,
            no = table.cell(row, noCol).toIntOrNull() ?: 0,
            category = table.cell(row, categoryCol),
            form = table.cell(row, formCol),
            related = table.cell(row, relatedCol),
            meaning = table.cell(row, meaningCol),
            band = table.cell(row, bandCol),
            note = table.cell(row, noteCol),
            ids = splitIds(table.cell(row, idCol)),
        )
    }
}

private fun parseHanjaLevels(text: String?): Map<Int, List<RawHanja>> {
    if (text.isNullOrBlank()) return emptyMap()
    val table = readTable(text, "hanja-by-topik-level")
    val charCol = table.col("hanja")
    val codeCol = table.col("codepoint")
    val levelCol = table.col("first_level")
    val countCol = table.col("word_count")
    val examplesCol = table.col("example_words")
    val moeCol = table.col("in_moe_1800")
    val hangulCol = table.col("kHangul")
    val romanCol = table.col("kKorean")
    val counters = HashMap<Int, Int>()
    val grouped = HashMap<Int, MutableList<RawHanja>>()
    for (row in table.rows) {
        val level = table.cell(row, levelCol).toIntOrNull() ?: continue
        if (level !in 1..6) continue
        val no = (counters[level] ?: 0) + 1
        counters[level] = no
        val item = RawHanja(
            level = level,
            no = no,
            character = table.cell(row, charCol),
            codepoint = table.cell(row, codeCol).ifBlank { table.cell(row, charCol) },
            reading = displayReading(table.cell(row, hangulCol)),
            romanization = table.cell(row, romanCol),
            examples = table.cell(row, examplesCol),
            wordCount = table.cell(row, countCol),
            inMoe = table.cell(row, moeCol),
        )
        grouped.getOrPut(level) { ArrayList() }.add(item)
    }
    return grouped
}

internal fun displayReading(kHangul: String): String =
    kHangul.split(' ', '|').joinToString(" ") { it.substringBefore(':').trim() }.trim()

private fun parseGlosses(text: String): Map<String, List<RawSense>> {
    val table = readTable(text, "glosses")
    val idCol = table.col("krdict_id")
    val senseCol = table.col("sense_no")
    val glossCol = table.col("gloss")
    val defCol = table.col("definition")
    val grouped = HashMap<String, MutableList<RawSense>>()
    for (row in table.rows) {
        val id = table.cell(row, idCol)
        if (id.isBlank()) continue
        grouped.getOrPut(id) { ArrayList() }.add(
            RawSense(
                no = table.cell(row, senseCol).toIntOrNull() ?: 0,
                gloss = table.cell(row, glossCol),
                definition = table.cell(row, defCol),
            ),
        )
    }
    return grouped
}

private fun parseKoreanSenses(text: String): Map<String, List<RawSense>> {
    val table = readTable(text, "senses")
    val idCol = table.col("krdict_id")
    val senseCol = table.col("sense_no")
    val defCol = table.col("definition_ko")
    val usageCol = table.col("usage_note_ko")
    val grouped = HashMap<String, MutableList<RawSense>>()
    for (row in table.rows) {
        val id = table.cell(row, idCol)
        if (id.isBlank()) continue
        grouped.getOrPut(id) { ArrayList() }.add(
            RawSense(
                no = table.cell(row, senseCol).toIntOrNull() ?: 0,
                gloss = table.cell(row, defCol),
                definition = table.cell(row, usageCol),
            ),
        )
    }
    return grouped
}

private data class UnihanIndex(
    val ministry: Set<String>,
    val definitions: Map<String, String>,
    val nameUse: Set<String>,
)

private fun parseLegacy(text: String?, curriculumIds: Set<String>): List<RawWord> {
    if (text.isNullOrBlank()) return emptyList()
    val table = readTable(text, "nikl-learner-2003")
    val rankCol = table.col("freq_rank")
    val wordCol = table.col("word")
    val headCol = table.col("headword")
    val posCol = table.col("pos")
    val gradeCol = table.col("grade")
    val idCol = table.col("krdict_id")
    var unranked = 0
    return table.rows.mapNotNull { row ->
        val ids = splitIds(table.cell(row, idCol))
        val inCurriculum = ids.any { it in curriculumIds }
        if (inCurriculum) return@mapNotNull null
        val rank = table.cell(row, rankCol).toIntOrNull()
        val no = if (rank != null) {
            rank
        } else {
            unranked += 1
            UNRANKED_LEGACY + unranked
        }
        RawWord(
            level = 0,
            no = no,
            word = table.cell(row, wordCol),
            headword = table.cell(row, headCol),
            pos = table.cell(row, posCol),
            hint = "",
            band = table.cell(row, gradeCol),
            ids = ids,
        )
    }.sortedBy { it.no }
}

private fun parseUnihan(text: String?): UnihanIndex {
    if (text.isNullOrBlank()) return UnihanIndex(emptySet(), emptyMap(), emptySet())
    val table = readTable(text, "unihan characters")
    val charCol = table.col("hanja")
    val yearCol = table.col("education_hanja_year")
    val nameCol = table.col("korean_name_year")
    val defCol = table.col("kDefinition")
    val ministry = HashSet<String>()
    val definitions = HashMap<String, String>()
    val nameUse = HashSet<String>()
    for (row in table.rows) {
        val character = table.cell(row, charCol)
        if (character.isBlank()) continue
        if (table.cell(row, yearCol).isNotBlank()) ministry.add(character)
        val definition = table.cell(row, defCol).trim()
        if (definition.isNotEmpty()) definitions[character] = definition
        if (table.cell(row, nameCol).isNotBlank()) nameUse.add(character)
    }
    return UnihanIndex(ministry, definitions, nameUse)
}

private fun parseExamples(text: String?): Map<String, Map<Int, List<String>>> {
    if (text.isNullOrBlank()) return emptyMap()
    val table = readTable(text, "senses")
    val idCol = table.col("krdict_id")
    val senseCol = table.col("sense_no")
    val examplesCol = table.col("examples_ko")
    val grouped = HashMap<String, HashMap<Int, List<String>>>()
    for (row in table.rows) {
        val id = table.cell(row, idCol)
        if (id.isBlank()) continue
        val examples = splitExamples(table.cell(row, examplesCol))
        if (examples.isEmpty()) continue
        val sense = table.cell(row, senseCol).toIntOrNull() ?: 0
        grouped.getOrPut(id) { HashMap() }[sense] = examples
    }
    return grouped
}

internal fun splitExamples(raw: String): List<String> =
    raw.split('|').map { it.trim() }.filter { it.isNotEmpty() }

internal fun hanjaCharacters(text: String): List<String> {
    val out = ArrayList<String>()
    var i = 0
    while (i < text.length) {
        val current = text[i]
        val codePoint = if (current.isHighSurrogate() && i + 1 < text.length && text[i + 1].isLowSurrogate()) {
            val value = 0x10000 + ((current.code - 0xD800) shl 10) + (text[i + 1].code - 0xDC00)
            i += 2
            value
        } else {
            i += 1
            current.code
        }
        if (isHanjaCodePoint(codePoint)) {
            out.add(if (codePoint <= 0xFFFF) codePoint.toChar().toString() else surrogateString(codePoint))
        }
    }
    return out
}

private fun surrogateString(codePoint: Int): String {
    val value = codePoint - 0x10000
    return charArrayOf(
        ((value shr 10) + 0xD800).toChar(),
        ((value and 0x3FF) + 0xDC00).toChar(),
    ).concatToString()
}

internal fun isHanjaCodePoint(codePoint: Int): Boolean =
    codePoint in 0x3400..0x4DBF ||
        codePoint in 0x4E00..0x9FFF ||
        codePoint in 0xF900..0xFAFF ||
        codePoint in 0x20000..0x2A6DF ||
        codePoint in 0x2A700..0x2B73F ||
        codePoint in 0x2B740..0x2B81F ||
        codePoint in 0x2B820..0x2CEAF

internal fun hanjaInMinistryList(hanja: String, ministry: Set<String>): Boolean {
    if (ministry.isEmpty()) return true
    val characters = hanjaCharacters(hanja)
    if (characters.isEmpty()) return true
    return characters.all { it in ministry }
}

private fun indexValues(text: String?, label: String, valueColumn: String, needed: Set<String>): Map<String, String> {
    if (text.isNullOrBlank() || needed.isEmpty()) return emptyMap()
    val table = readTable(text, label)
    val idCol = table.col("krdict_id")
    val valueCol = table.col(valueColumn)
    val out = HashMap<String, String>()
    for (row in table.rows) {
        val id = table.cell(row, idCol)
        if (id !in needed || id in out) continue
        val value = table.cell(row, valueCol).trim()
        if (value.isNotEmpty()) out[id] = value
    }
    return out
}
