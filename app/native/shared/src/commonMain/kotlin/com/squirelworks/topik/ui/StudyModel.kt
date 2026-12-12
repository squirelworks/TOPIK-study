package com.squirelworks.topik.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.squirelworks.topik.data.GlossLanguage
import com.squirelworks.topik.data.GlossLanguages
import com.squirelworks.topik.data.ListFilter
import com.squirelworks.topik.data.Mark
import com.squirelworks.topik.data.Section
import com.squirelworks.topik.data.StudyRepository
import com.squirelworks.topik.data.StudyRow
import com.squirelworks.topik.data.StudySource
import com.squirelworks.topik.data.StudyTier
import com.squirelworks.topik.data.examBand
import com.squirelworks.topik.data.filterRows
import com.squirelworks.topik.data.sectionTitle
import com.squirelworks.topik.settings.SettingsStore
import com.squirelworks.topik.settings.StudySettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

sealed interface Route {
    data object Language : Route
    data object Levels : Route
    data class LevelHome(val level: Int) : Route
    data class Browse(val level: Int, val section: Section) : Route
    data class Entry(val key: String, val item: Int, val total: Int) : Route
    data object Cards : Route
    data object Settings : Route
    data object About : Route
    data object Privacy : Route
    data object References : Route
}

class StudyAppModel(
    private val repository: StudyRepository,
    private val source: StudySource,
    private val store: SettingsStore,
) {
    var settings by mutableStateOf(store.load())
        private set
    var route by mutableStateOf<Route>(if (settings.languageChosen) Route.Levels else Route.Language)
        private set
    private val stack = ArrayDeque<Route>()
    var entries by mutableStateOf<List<StudyRow>>(emptyList())
        private set
    var pageLevel by mutableStateOf<Int?>(null)
        private set
    var pageSection by mutableStateOf(Section.Vocabulary)
        private set
    var loading by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)
    var query by mutableStateOf("")
    var listFilter by mutableStateOf(ListFilter.All)
    var cardIndex by mutableStateOf(0)
    var cardRevealed by mutableStateOf(false)
    var deck by mutableStateOf<List<StudyRow>>(emptyList())
        private set
    private var loadedKey: String? = null

    fun repositorySource(path: String): String? = source.read(path)?.decodeToString()

    val language: GlossLanguage
        get() = GlossLanguages.byCode(settings.languageCode)

    val directionRtl: Boolean get() = language.rtl

    fun languages(): List<GlossLanguage> = GlossLanguages.all

    fun levelTitle(level: Int): String = "Level $level"

    fun levelDetail(level: Int): String {
        val words = repository.count(Section.Vocabulary, level)
        return "${examBand(level)} · $words words"
    }

    fun sectionCount(level: Int, section: Section): Int = repository.count(section, level, settings.tier)

    fun legacyCount(): Int = repository.count(Section.Legacy, 0, settings.tier)

    fun sections(): List<Section> = listOf(Section.Vocabulary, Section.Grammar, Section.Hanja)

    fun sectionLabel(section: Section): String = sectionTitle(section)

    fun canBack(): Boolean = stack.isNotEmpty()

    fun open(next: Route) {
        stack.addLast(route)
        route = next
    }

    fun back() {
        if (stack.isEmpty()) return
        route = stack.removeLast()
    }

    /**
     * Swipe left is -1 (previous, or back when there is nothing previous).
     * Swipe right is +1 (next). The system back gesture uses [back], same as the Back button.
     */
    fun onSwipe(delta: Int) {
        when (route) {
            is Route.Entry -> stepEntry(delta)
            Route.Cards -> stepCard(delta)
            else -> if (delta < 0) back()
        }
    }

    private fun stepEntry(delta: Int) {
        val current = route as? Route.Entry ?: return
        val list = displayed()
        val index = list.indexOfFirst { it.key == current.key }
        if (index < 0) {
            if (delta < 0) back()
            return
        }
        val next = index + delta
        if (next !in list.indices) {
            if (delta < 0) back()
            return
        }
        route = Route.Entry(list[next].key, next + 1, list.size)
    }

    private fun stepCard(delta: Int) {
        if (deck.isEmpty()) {
            if (delta < 0) back()
            return
        }
        val index = cardIndex.coerceIn(0, deck.lastIndex)
        val next = index + delta
        if (next !in deck.indices) {
            if (delta < 0) back()
            return
        }
        cardIndex = next
        cardRevealed = false
    }

    fun update(block: (StudySettings) -> StudySettings) {
        settings = block(settings)
        store.save(settings)
    }

    fun chooseLanguage(code: String) {
        val firstRun = !settings.languageChosen
        update { it.copy(languageCode = code, languageChosen = true) }
        loadedKey = null
        if (firstRun) {
            stack.clear()
            route = Route.Levels
        } else {
            back()
        }
    }

    fun setCumulative(value: Boolean) = update { it.copy(cumulative = value) }

    fun setEasiestFirst(value: Boolean) = update { it.copy(easiestFirst = value) }

    fun setShowHanja(value: Boolean) = update { it.copy(showHanja = value) }

    fun setTier(tier: StudyTier) = update { it.copy(tier = tier) }

    fun toggleMark(key: String, mark: Mark) {
        val next = if (settings.markOf(key) == mark) null else mark
        update { it.withMark(key, next) }
    }

    fun clearMarks() = update { it.clearedMarks() }

    fun openBrowse(level: Int, section: Section) {
        if (pageLevel != level || pageSection != section) {
            query = ""
            listFilter = ListFilter.All
        }
        open(Route.Browse(level, section))
    }

    fun openCards() {
        deck = displayed()
        cardIndex = 0
        cardRevealed = false
        open(Route.Cards)
    }

    suspend fun ensurePage(level: Int, section: Section) {
        val code = language.code
        val key = "$section|$level|$code|${settings.cumulative}|${settings.easiestFirst}|${settings.tier}"
        if (loadedKey == key && error == null) return
        loading = true
        error = null
        val result = withContext(Dispatchers.Default) {
            runCatching {
                repository.rows(section, level, language, settings.cumulative, settings.easiestFirst, settings.tier)
            }
        }
        val previousDeck = deck.map { it.key }
        result.onSuccess {
            entries = it
            pageLevel = level
            pageSection = section
            loadedKey = key
            if (previousDeck.isNotEmpty()) {
                val byKey = it.associateBy { row -> row.key }
                deck = previousDeck.mapNotNull { rowKey -> byKey[rowKey] }
            }
        }
        result.onFailure {
            error = it.message ?: it.toString()
            entries = emptyList()
            pageLevel = null
            loadedKey = null
        }
        loading = false
    }

    fun displayed(): List<StudyRow> = filterRows(
        entries,
        listFilter,
        settings.knownKeys,
        settings.learningKeys,
        query,
    )
}
