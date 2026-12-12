package com.squirelworks.topik.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.squirelworks.topik.data.ListFilter
import com.squirelworks.topik.data.Mark
import com.squirelworks.topik.data.Section
import com.squirelworks.topik.data.StudyRow
import com.squirelworks.topik.data.StudyTier
import com.squirelworks.topik.data.displayNumber
import com.squirelworks.topik.data.numberDescription
import com.squirelworks.topik.data.sectionTitle
import com.squirelworks.topik.data.unofficialLabel
import com.squirelworks.topik.data.visibleHanja

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowseScreen(model: StudyAppModel, level: Int, section: Section) {
    LaunchedEffect(level, section, model.settings.languageCode, model.settings.cumulative, model.settings.easiestFirst, model.settings.tier) {
        model.ensurePage(level, section)
    }
    val ready = model.pageLevel == level && model.pageSection == section && !model.loading
    val displayed = if (ready) model.displayed() else emptyList()
    val known = if (ready) model.entries.count { it.key in model.settings.knownKeys } else 0
    val learning = if (ready) model.entries.count { it.key in model.settings.learningKeys } else 0
    val total = if (ready) model.entries.size else 0
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val heading = if (section == Section.Legacy) "Legacy · 2003" else "L$level · ${sectionTitle(section)}"
                    StudyText(heading, style = MaterialTheme.typography.titleLarge)
                },
                navigationIcon = { StudyTextButton("Back") { model.back() } },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).swipePrevNext { model.onSwipe(it) },
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            item(key = "controls") {
                BrowseControls(
                    query = model.query,
                    onQuery = { model.query = it },
                    filter = model.listFilter,
                    onFilter = { model.listFilter = it },
                    cumulative = model.settings.cumulative,
                    onCumulative = model::setCumulative,
                    easiestFirst = model.settings.easiestFirst,
                    onEasiest = model::setEasiestFirst,
                    summary = "$known known · $learning learning · $total entries",
                    section = section,
                    level = level,
                    flashcardsEnabled = ready && displayed.isNotEmpty(),
                    onFlashcards = model::openCards,
                    tier = model.settings.tier,
                )
            }
            when {
                model.loading || ((model.pageLevel != level || model.pageSection != section) && model.error == null) -> item(key = "loading") {
                    CircularProgressIndicator(Modifier.padding(vertical = 12.dp))
                }
                model.error != null -> item(key = "error") {
                    StudyText(model.error.orEmpty())
                }
                displayed.isEmpty() -> item(key = "empty") {
                    val message = when {
                        model.query.isNotBlank() -> "No entries match this search."
                        model.listFilter == ListFilter.Known -> "No entries are marked known."
                        model.listFilter == ListFilter.Learning -> "No entries are marked learning."
                        model.listFilter == ListFilter.New && total > 0 -> "Every entry in this list is marked."
                        total == 0 -> "Nothing is in this list."
                        else -> "No entries match these filters."
                    }
                    StudyText(message)
                }
                else -> itemsIndexed(displayed, key = { _, entry -> entry.key }) { index, entry ->
                    EntryRow(
                        entry = entry,
                        glossLocale = model.language.code,
                        hanja = entry.visibleHanja(model.settings.showHanja, model.settings.tier),
                        mark = model.settings.markOf(entry.key),
                        onClick = { model.open(Route.Entry(entry.key, index + 1, displayed.size)) },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BrowseControls(
    query: String,
    onQuery: (String) -> Unit,
    filter: ListFilter,
    onFilter: (ListFilter) -> Unit,
    cumulative: Boolean,
    onCumulative: (Boolean) -> Unit,
    easiestFirst: Boolean,
    onEasiest: (Boolean) -> Unit,
    summary: String,
    section: Section,
    level: Int,
    flashcardsEnabled: Boolean,
    onFlashcards: () -> Unit,
    tier: StudyTier,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
        val banner = when (section) {
            Section.Hanja -> if (tier == StudyTier.Expert) {
                "Not tested by TOPIK. Unofficial list, including characters outside the Ministry 1,800. Readings and definitions are from Unihan. Not a syllabus."
            } else {
                "Not tested by TOPIK. Ministry 1,800 characters only. ${unofficialLabel(level)}. Not a syllabus. Readings are from Unihan."
            }
            Section.Legacy -> "Words from the 2003 NIKL learner list that are not in the 2017 curriculum. Not a TOPIK level."
            else -> if (cumulative) {
                "This level and below. ${unofficialLabel(level)}."
            } else {
                unofficialLabel(level)
            }
        }
        StudyText(banner, color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedTextField(
            value = query,
            onValueChange = onQuery,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { StudyText("Search") },
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(
                ListFilter.All to "All",
                ListFilter.New to "New",
                ListFilter.Learning to "Learning",
                ListFilter.Known to "Known",
            ).forEach { (value, label) ->
                FilterChip(
                    selected = filter == value,
                    onClick = { onFilter(value) },
                    label = { StudyText(label) },
                    modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = "Show $label" },
                )
            }
        }
        if (section != Section.Legacy) {
            SwitchRow("This level and below", cumulative, onCumulative)
            SwitchRow("Easiest first", easiestFirst, onEasiest, enabled = cumulative)
        }
        StudyText(summary, color = MaterialTheme.colorScheme.onSurfaceVariant)
        StudyButton(
            "Flashcards",
            onClick = onFlashcards,
            enabled = flashcardsEnabled,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChecked: (Boolean) -> Unit, enabled: Boolean = true) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
    ) {
        Switch(
            checked = checked,
            onCheckedChange = onChecked,
            enabled = enabled,
            modifier = Modifier.semantics { contentDescription = label },
        )
        StudyText(label, modifier = Modifier.padding(start = 8.dp))
    }
}

@Composable
private fun EntryRow(
    entry: StudyRow,
    glossLocale: String,
    hanja: String,
    mark: Mark?,
    onClick: () -> Unit,
) {
    val gloss = entry.senses.firstOrNull()?.gloss?.ifBlank { entry.senses.firstOrNull()?.definition }.orEmpty()
    val secondary = when (entry.section) {
        Section.Vocabulary -> gloss.ifBlank { entry.hint }
        Section.Grammar -> gloss.ifBlank { entry.hint }
        Section.Hanja -> entry.pronunciation
        Section.Legacy -> listOf(entry.hint, gloss).filter { it.isNotBlank() }.joinToString(" · ")
    }
    val markLabel = when (mark) {
        Mark.Known -> "Known"
        Mark.Learning -> "Learning"
        null -> ""
    }
    WideCard(
        Modifier
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .semantics { contentDescription = "${numberDescription(entry.level, entry.no)}. ${entry.title}. $secondary. $markLabel" },
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                StudyText(
                    displayNumber(entry.level, entry.no),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (markLabel.isNotEmpty()) {
                    StudyText(markLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
            }
            when (entry.section) {
                Section.Hanja -> HanjaText(entry.title, style = MaterialTheme.typography.headlineSmall)
                else -> HangulText(entry.title, style = MaterialTheme.typography.headlineSmall)
            }
            if (hanja.isNotBlank() && (entry.section == Section.Vocabulary || entry.section == Section.Legacy)) {
                HanjaText(hanja, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (entry.pos.isNotBlank() && entry.section != Section.Hanja) {
                HangulText(entry.pos, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (secondary.isNotBlank()) {
                val locale = entry.senses.firstOrNull()?.languageCode ?: glossLocale
                if (entry.section == Section.Hanja) {
                    HangulText(secondary, style = MaterialTheme.typography.bodyLarge)
                } else {
                    GlossText(secondary, locale, style = MaterialTheme.typography.bodyLarge, maxLines = 3)
                }
            }
        }
    }
}
