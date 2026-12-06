package com.squirelworks.topik.data

enum class Section { Vocabulary, Grammar, Hanja }

enum class ListFilter { All, Known, Learning, New }

enum class Mark { Known, Learning }

data class SenseLine(
    val gloss: String,
    val definition: String,
    val languageCode: String,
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
)

fun displayNumber(level: Int, no: Int): String = "L$level · $no"

fun numberDescription(level: Int, no: Int): String = "Level L$level, number $no"

fun sectionTitle(section: Section): String = when (section) {
    Section.Vocabulary -> "Vocabulary"
    Section.Grammar -> "Grammar"
    Section.Hanja -> "Hanja"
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
    private val hanjaById: Map<String, String>
    private val pronunciationById: Map<String, String>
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
        hanja = parseHanjaLevels(source.read(HANJA_LEVELS)?.decodeToString())
        hanjaById = indexValues(source.read(HANJA_WORDS)?.decodeToString(), HANJA_WORDS, "hanja", ids)
        pronunciationById = indexValues(source.read(HEADWORDS)?.decodeToString(), HEADWORDS, "pronunciation", ids)
    }

    fun count(section: Section, level: Int): Int = when (section) {
        Section.Vocabulary -> vocabulary[level]?.size ?: 0
        Section.Grammar -> grammar[level]?.size ?: 0
        Section.Hanja -> hanja[level]?.size ?: 0
    }

    fun rows(
        section: Section,
        level: Int,
        language: GlossLanguage,
        cumulative: Boolean,
        easiestFirst: Boolean,
    ): List<StudyRow> {
        val levels = levelsIncluded(level, cumulative, easiestFirst)
        val english = loadGlosses(GlossLanguages.english)
        val requested = if (language.folder == null) emptyMap() else loadGlosses(language)
        return when (section) {
            Section.Vocabulary -> levels.flatMap { id ->
                vocabulary[id].orEmpty().map { word -> word.toRow(language, requested, english) }
            }
            Section.Grammar -> levels.flatMap { id ->
                grammar[id].orEmpty().map { item -> item.toRow(language, requested, english) }
            }
            Section.Hanja -> levels.flatMap { id ->
                hanja[id].orEmpty().map { item -> item.toRow() }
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
    ): StudyRow {
        val senses = resolveSenses(ids, language, requested, english)
        val hanjaText = joinIds(ids, hanjaById)
        val spoken = joinIds(ids, pronunciationById)
        val title = headword.ifBlank { word }
        val extra = if (band.isBlank()) "" else "NIKL band: $band"
        return StudyRow(
            key = "vocabulary/L$level/$no",
            section = Section.Vocabulary,
            level = level,
            no = no,
            title = title,
            listForm = word,
            pos = pos,
            hanja = hanjaText,
            pronunciation = spoken,
            senses = senses,
            hint = hint,
            extra = extra,
            search = searchBlob(title, word, pos, hanjaText, spoken, hint, extra, senses, level, no),
        )
    }

    private fun RawGrammar.toRow(
        language: GlossLanguage,
        requested: Map<String, List<RawSense>>,
        english: Map<String, List<RawSense>>,
    ): StudyRow {
        val senses = resolveSenses(ids, language, requested, english)
        val pieces = listOf(related, note, if (band.isBlank()) "" else "NIKL band: $band")
            .filter { it.isNotBlank() }
        return StudyRow(
            key = "grammar/L$level/$no",
            section = Section.Grammar,
            level = level,
            no = no,
            title = form,
            pos = category,
            senses = senses,
            hint = meaning,
            extra = pieces.joinToString("\n"),
            search = searchBlob(form, form, category, "", "", meaning, pieces.joinToString(" "), senses, level, no),
        )
    }

    private fun RawHanja.toRow(): StudyRow {
        val readingLine = listOf(reading, romanization).filter { it.isNotBlank() }.joinToString(" · ")
        val moe = if (inMoe == "yes") "In the Ministry 1,800" else "Not in the Ministry 1,800"
        val extra = listOf("$wordCount words in the lists", moe).joinToString("\n")
        return StudyRow(
            key = "hanja/L$level/$codepoint",
            section = Section.Hanja,
            level = level,
            no = no,
            title = character,
            pronunciation = readingLine,
            hint = examples,
            extra = extra,
            note = "Not tested by TOPIK. Unofficial: first NIKL 2017 level whose words use this character. Readings are from Unicode Unihan.",
            search = searchBlob(character, character, readingLine, character, romanization, examples, extra, emptyList(), level, no),
        )
    }

    private companion object {
        const val HANJA_WORDS = "krdict/hanja-by-word.csv"
        const val HANJA_LEVELS = "krdict/hanja-by-topik-level.csv"
        const val HEADWORDS = "krdict/headwords.csv"
        const val SENSES = "krdict/senses.csv"

        fun glossPath(folder: String) = "krdict/glosses/$folder.csv"
    }
}

private fun resolveSenses(
    ids: List<String>,
    language: GlossLanguage,
    requested: Map<String, List<RawSense>>,
    english: Map<String, List<RawSense>>,
): List<SenseLine> {
    if (language.folder != null) {
        val own = ids.flatMap { requested[it].orEmpty() }.sortedBy { it.no }
        if (own.isNotEmpty()) {
            return own.map { SenseLine(it.gloss, it.definition, language.code) }
        }
    }
    val fallback = ids.flatMap { english[it].orEmpty() }.sortedBy { it.no }
    return fallback.map { SenseLine(it.gloss, it.definition, "en") }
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
    val examplesCol = table.col("examples_ko")
    val grouped = HashMap<String, MutableList<RawSense>>()
    for (row in table.rows) {
        val id = table.cell(row, idCol)
        if (id.isBlank()) continue
        val definition = listOf(table.cell(row, usageCol), table.cell(row, examplesCol))
            .filter { it.isNotBlank() }
            .joinToString(" ")
        grouped.getOrPut(id) { ArrayList() }.add(
            RawSense(
                no = table.cell(row, senseCol).toIntOrNull() ?: 0,
                gloss = table.cell(row, defCol),
                definition = definition,
            ),
        )
    }
    return grouped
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
