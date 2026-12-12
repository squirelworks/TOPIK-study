package com.squirelworks.topik.data

import com.squirelworks.topik.platform.ClasspathStudySource
import com.squirelworks.topik.ui.swipeNavStep
import com.squirelworks.topik.ui.withLocale
import androidx.compose.ui.text.TextStyle
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CatalogTest {
    @Test
    fun cumulativeOrderPutsTheChosenLevelFirst() {
        assertEquals(listOf(3), levelsIncluded(3, cumulative = false, easiestFirst = false))
        assertEquals(listOf(3, 2, 1), levelsIncluded(3, cumulative = true, easiestFirst = false))
        assertEquals(listOf(1, 2, 3), levelsIncluded(3, cumulative = true, easiestFirst = true))
    }

    @Test
    fun readingDropsTheUnihanToneLetter() {
        assertEquals("일", displayReading("일:0E"))
        assertEquals("칠", displayReading("칠:0E"))
    }

    @Test
    fun languagesWithoutAKrdictFileUseEnglish() {
        val repo = tinyRepository()
        val german = GlossLanguages.byCode("de")
        val rows = repo.rows(Section.Vocabulary, 1, german, cumulative = false, easiestFirst = false)
        assertEquals("en", rows.single().senses.single().languageCode)
        assertEquals("shop", rows.single().senses.single().gloss)
    }

    @Test
    fun aMissingGlossInTheChosenLanguageFallsBackToEnglish() {
        val repo = tinyRepository()
        val french = GlossLanguages.byCode("fr")
        val level1 = repo.rows(Section.Vocabulary, 1, french, false, false).single()
        val level2 = repo.rows(Section.Vocabulary, 2, french, false, false).single()
        assertEquals("fr", level1.senses.single().languageCode)
        assertEquals("magasin", level1.senses.single().gloss)
        assertEquals("en", level2.senses.single().languageCode)
        assertEquals("price", level2.senses.single().gloss)
    }

    @Test
    fun filtersSplitKnownLearningAndNew() {
        val rows = listOf(
            row("a"),
            row("b"),
            row("c"),
        )
        val known = setOf("a")
        val learning = setOf("b")
        assertEquals(listOf("a"), filterRows(rows, ListFilter.Known, known, learning, "").map { it.key })
        assertEquals(listOf("b"), filterRows(rows, ListFilter.Learning, known, learning, "").map { it.key })
        assertEquals(listOf("c"), filterRows(rows, ListFilter.New, known, learning, "").map { it.key })
        assertEquals(listOf("b"), filterRows(rows, ListFilter.All, known, learning, "beta").map { it.key })
    }

    @Test
    fun bundledLevel1MatchesTheNikLCounts() {
        val repo = StudyRepository(ClasspathStudySource())
        assertEquals(735, repo.count(Section.Vocabulary, 1))
        assertEquals(1100, repo.count(Section.Vocabulary, 2))
        assertEquals(45, repo.count(Section.Grammar, 1))
        assertTrue(repo.count(Section.Hanja, 1) > 100)
        val english = repo.rows(Section.Vocabulary, 1, GlossLanguages.english, false, false)
        assertEquals(735, english.size)
        assertEquals("가게", english[0].title)
        assertEquals("명사", english[0].pos)
        assertTrue(english[0].senses.first().gloss.isNotBlank())
        assertEquals("en", english[0].senses.first().languageCode)
        assertTrue(english.any { it.hanja.isNotBlank() })
        val grammar = repo.rows(Section.Grammar, 1, GlossLanguages.english, false, false)
        assertEquals("이", grammar[0].title)
        val french = repo.rows(Section.Vocabulary, 1, GlossLanguages.byCode("fr"), false, false)
        assertEquals("fr", french[0].senses.first().languageCode)
        val german = repo.rows(Section.Vocabulary, 1, GlossLanguages.byCode("de"), false, false)
        assertEquals("en", german[0].senses.first().languageCode)
        assertEquals(english[0].senses.first().gloss, german[0].senses.first().gloss)
        val cumulative = repo.rows(Section.Vocabulary, 2, GlossLanguages.english, cumulative = true, easiestFirst = false)
        assertEquals(735 + 1100, cumulative.size)
        assertEquals(2, cumulative.first().level)
        assertEquals(1, cumulative.last().level)
        assertEquals(305, repo.count(Section.Hanja, 1, StudyTier.Consumer))
        assertEquals(339, repo.count(Section.Hanja, 1, StudyTier.Expert))
        assertEquals(0, repo.count(Section.Legacy, 0, StudyTier.Consumer))
        assertEquals(1326, repo.count(Section.Legacy, 0, StudyTier.Expert))
        val consumerWords = repo.rows(Section.Vocabulary, 1, GlossLanguages.english, false, false, StudyTier.Consumer)
        val expertWords = repo.rows(Section.Vocabulary, 1, GlossLanguages.english, false, false, StudyTier.Expert)
        assertEquals(consumerWords.map { it.key }, expertWords.map { it.key })
        assertTrue(consumerWords.all { it.senses.size <= 1 })
        assertTrue(expertWords.any { it.senses.size > 1 })
        assertTrue(consumerWords.any { row -> row.senses.any { it.examples.isNotEmpty() } })
        assertEquals(
            emptyList(),
            repo.rows(Section.Legacy, 0, GlossLanguages.english, false, false, StudyTier.Consumer),
        )
        val legacy = repo.rows(Section.Legacy, 0, GlossLanguages.english, false, false, StudyTier.Expert)
        assertEquals(1326, legacy.size)
        assertTrue(legacy.all { it.note.contains("2003") })
        assertTrue(legacy.none { it.key.startsWith("vocabulary/") })
        val expertGrammar = repo.rows(Section.Grammar, 1, GlossLanguages.english, false, false, StudyTier.Expert)
        assertTrue(expertGrammar.any { it.visibleExpertDetail(StudyTier.Expert).isNotBlank() })
        assertTrue(expertGrammar.all { it.visibleExpertDetail(StudyTier.Consumer).isEmpty() })
        val references = loadReferences(ClasspathStudySource().read("references.json")?.decodeToString())
        assertTrue(references.size >= 10)
        assertTrue(references.all { it.title.isNotBlank() && it.publisher.isNotBlank() && it.description.isNotBlank() && it.url.startsWith("http") && it.licence.isNotBlank() })
        assertTrue(references.any { it.url == "https://www.topik.go.kr" })
        assertTrue(references.any { it.url.contains("hanja.re.kr/kccpt/exam/levelConfirm.do") })
        assertTrue(references.any { it.url.contains("suneung.re.kr/boardCnts/view.do") })
        val sources = java.io.File("../../docs/sources.md").readText()
        assertTrue(sources.contains("data/references.json"))
        assertTrue(references.all { sources.contains(it.url) })
    }

    @Test
    fun consumerKeepsTheFirstSenseAndExpertKeepsAllOfThem() {
        val repo = tinyRepository()
        val consumer = repo.rows(Section.Vocabulary, 1, GlossLanguages.english, false, false, StudyTier.Consumer)
        val expert = repo.rows(Section.Vocabulary, 1, GlossLanguages.english, false, false, StudyTier.Expert)
        assertEquals(listOf("shop"), consumer.single().senses.map { it.gloss })
        assertEquals(listOf("shop", "store"), expert.single().senses.map { it.gloss })
        assertEquals(listOf("가게에 가다."), consumer.single().senses.single().examples)
    }

    @Test
    fun ministryCheckAndSwipeAndLocale() {
        assertEquals(true, hanjaInMinistryList("家", setOf("家")))
        assertEquals(false, hanjaInMinistryList("家門", setOf("家")))
        assertEquals(true, hanjaInMinistryList("집", setOf("家")))
        assertEquals(listOf("가를 꾸미다.", "가를 장식하다."), splitExamples("가를 꾸미다. | 가를 장식하다."))
        assertEquals(-1, swipeNavStep(-200f, 100f))
        assertEquals(1, swipeNavStep(200f, 100f))
        assertEquals(0, swipeNavStep(40f, 100f))
        assertEquals("ko", TextStyle().withLocale("ko").localeList!![0].toLanguageTag())
    }

    private fun row(key: String) = StudyRow(
        key = key,
        section = Section.Vocabulary,
        level = 1,
        no = 1,
        title = key,
        search = if (key == "b") "beta" else key,
    )

    private fun tinyRepository(): StudyRepository {
        val files = HashMap<String, String>()
        for (level in 1..6) {
            val id = if (level == 1) "1" else "2"
            val word = if (level == 1) "가게" else "가격"
            files["nikl-standard-2017/L$level/vocabulary.csv"] = """
                no,overall_no,word,headword,entries,pos,hint,band,krdict_id,krdict_link
                1,$level,$word,$word,$word,명사,hint,초급,$id,exact
            """.trimIndent()
            files["nikl-standard-2017/L$level/grammar.csv"] = """
                no,overall_no,category,form,related_forms,meaning,band_2017,band_2015,nikl_note,krdict_id,krdict_link
                1,$level,조사,이,,,초급,초급,,,none
            """.trimIndent()
        }
        files["krdict/glosses/english.csv"] = """
            krdict_id,sense_no,word,gloss,definition
            1,1,가게,shop,A shop.
            1,2,가게,store,A store.
            2,1,가격,price,A price.
        """.trimIndent()
        files["krdict/glosses/french.csv"] = """
            krdict_id,sense_no,word,gloss,definition
            1,1,가게,magasin,Un magasin.
        """.trimIndent()
        files["krdict/senses.csv"] = """
            krdict_id,sense_no,word,definition_ko,usage_note_ko,examples_ko
            1,1,가게,가게,,"가게에 가다."
        """.trimIndent()
        return StudyRepository(MapStudySource(files))
    }
}

private class MapStudySource(private val files: Map<String, String>) : StudySource {
    override fun read(path: String): ByteArray? = files[path]?.encodeToByteArray()
}
