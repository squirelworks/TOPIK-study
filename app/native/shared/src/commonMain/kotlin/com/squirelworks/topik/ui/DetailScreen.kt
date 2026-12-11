package com.squirelworks.topik.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.squirelworks.topik.data.Mark
import com.squirelworks.topik.data.Section
import com.squirelworks.topik.data.StudyRow
import com.squirelworks.topik.data.displayNumber
import com.squirelworks.topik.data.numberDescription
import com.squirelworks.topik.data.sectionTitle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DetailScreen(model: StudyAppModel, route: Route.Entry) {
    val level = route.key.substringAfter("/L").substringBefore("/").toIntOrNull()
    val section = when {
        route.key.startsWith("grammar/") -> Section.Grammar
        route.key.startsWith("hanja/") -> Section.Hanja
        else -> Section.Vocabulary
    }
    LaunchedEffect(model.settings.languageCode, model.settings.cumulative, model.settings.easiestFirst, level, section) {
        if (level != null) model.ensurePage(level, section)
    }
    val entry = model.entries.firstOrNull { it.key == route.key }
        ?: model.deck.firstOrNull { it.key == route.key }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { StudyText(sectionTitle(section), style = MaterialTheme.typography.titleLarge) },
                navigationIcon = { StudyTextButton("Back") { model.back() } },
            )
        },
    ) { padding ->
        if (entry == null) {
            StudyText("This entry is not in the current list.", Modifier.padding(padding).padding(16.dp))
            return@Scaffold
        }
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StudyText(
                "Item ${route.item} of ${route.total}",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            StudyText(
                displayNumber(entry.level, entry.no),
                modifier = Modifier.semantics { contentDescription = numberDescription(entry.level, entry.no) },
                style = MaterialTheme.typography.labelLarge,
            )
            EntryBody(entry, model)
            MarkChips(model, entry.key)
        }
    }
}

@Composable
fun EntryBody(entry: StudyRow, model: StudyAppModel) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        when (entry.section) {
            Section.Hanja -> HanjaText(entry.title, style = MaterialTheme.typography.headlineLarge)
            else -> HangulText(entry.title, style = MaterialTheme.typography.headlineLarge)
        }
        if (entry.listForm.isNotBlank() && entry.listForm != entry.title) {
            HangulText(entry.listForm, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (entry.pos.isNotBlank()) {
            HangulText(entry.pos, style = MaterialTheme.typography.titleMedium)
        }
        val spoken = entry.pronunciation
        val spokenIsDistinct = spoken.isNotBlank() && spoken != entry.title && spoken != entry.listForm
        if (entry.section == Section.Hanja && spoken.isNotBlank()) {
            HangulText(spoken, style = MaterialTheme.typography.titleMedium)
        } else if (spokenIsDistinct) {
            StudyText("Pronunciation", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            HangulText(spoken, style = MaterialTheme.typography.titleMedium)
        }
        if (model.settings.showHanja && entry.section == Section.Vocabulary && entry.hanja.isNotBlank()) {
            StudyText("Hanja", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            HanjaText(entry.hanja, style = MaterialTheme.typography.headlineSmall)
            StudyText(
                "Optional. TOPIK does not test hanja.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (model.language.usesEnglishGlosses && entry.senses.isNotEmpty()) {
            StudyText(
                "English glosses. krdict has no glosses in ${model.language.name}.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        entry.senses.forEachIndexed { index, sense ->
            val locale = sense.languageCode
            if (sense.languageCode == "en" && model.language.code != "en" && !model.language.usesEnglishGlosses) {
                StudyText("English", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (entry.senses.size > 1) {
                StudyText("Sense ${index + 1}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (sense.gloss.isNotBlank()) {
                GlossText(sense.gloss, locale, style = MaterialTheme.typography.titleMedium)
            }
            if (sense.definition.isNotBlank() && sense.definition != sense.gloss) {
                GlossText(sense.definition, locale)
            }
        }
        if (entry.hint.isNotBlank()) {
            val label = if (entry.section == Section.Grammar) "NIKL meaning" else if (entry.section == Section.Hanja) "Examples" else "Example"
            StudyText(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            HangulText(entry.hint)
        }
        if (entry.extra.isNotBlank()) {
            HangulText(entry.extra, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (entry.note.isNotBlank()) {
            StudyText(entry.note, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MarkChips(model: StudyAppModel, key: String, modifier: Modifier = Modifier) {
    val current = model.settings.markOf(key)
    FlowRow(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(Mark.Learning to "Learning", Mark.Known to "Known").forEach { (mark, label) ->
            FilterChip(
                selected = current == mark,
                onClick = { model.toggleMark(key, mark) },
                label = { StudyText(label) },
                modifier = Modifier.semantics {
                    contentDescription = if (current == mark) "Clear $label" else "Mark $label"
                },
            )
        }
    }
}
