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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.squirelworks.topik.data.GlossLanguage
import com.squirelworks.topik.data.Section
import com.squirelworks.topik.data.StudyTier
import com.squirelworks.topik.data.unofficialLabel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageScreen(model: StudyAppModel) {
    val languages = model.languages()
    var selected by remember(model.settings.languageCode) { mutableStateOf(model.settings.languageCode) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { StudyText("Choose a language", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    if (model.canBack()) StudyTextButton("Back") { model.back() }
                },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            LazyColumn(
                modifier = Modifier.weight(1f).swipePrevNext { model.onSwipe(it) },
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    StudyText(
                        "Glosses come from krdict. A language with no krdict glosses uses English.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                items(languages, key = { it.code }) { language ->
                    LanguageRow(language, selected = language.code == selected) { selected = language.code }
                }
            }
            StudyButton(
                "Continue",
                onClick = { model.chooseLanguage(selected) },
                modifier = Modifier.fillMaxWidth().padding(16.dp),
            )
        }
    }
}

@Composable
private fun LanguageRow(language: GlossLanguage, selected: Boolean, onClick: () -> Unit) {
    val description = buildString {
        append(language.name)
        if (language.usesEnglishGlosses) append(". English glosses")
    }
    WideCard(
        Modifier.clickable(onClick = onClick).semantics { contentDescription = description },
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RadioButton(selected = selected, onClick = onClick)
            Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
                GlossText(language.nativeName, language.code, style = MaterialTheme.typography.titleMedium)
                val secondary = if (language.usesEnglishGlosses) {
                    "${language.name} · English glosses"
                } else if (language.nativeName != language.name) {
                    language.name
                } else {
                    ""
                }
                if (secondary.isNotEmpty()) {
                    StudyText(
                        secondary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LevelsScreen(model: StudyAppModel) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { StudyText("TOPIK Study", style = MaterialTheme.typography.titleLarge) },
            )
        },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding).swipePrevNext { model.onSwipe(it) },
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudyOutlinedButton("References") { model.open(Route.References) }
                    StudyOutlinedButton("About") { model.open(Route.About) }
                    StudyOutlinedButton("Privacy") { model.open(Route.Privacy) }
                    StudyOutlinedButton("Settings") { model.open(Route.Settings) }
                }
            }
            item {
                GlossText(
                    model.language.nativeName,
                    model.language.code,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            item {
                StudyText(
                    "Levels are unofficial. TOPIK publishes no word list, so NIKL 2017 level n stands in for TOPIK level n. TOPIK I is levels 1 and 2. TOPIK II is levels 3 to 6.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            items((1..6).toList(), key = { it }) { level ->
                val title = model.levelTitle(level)
                val detail = model.levelDetail(level)
                WideCard(
                    Modifier
                        .heightIn(min = 48.dp)
                        .clickable { model.open(Route.LevelHome(level)) }
                        .semantics { contentDescription = "$title, $detail. ${unofficialLabel(level)}" },
                ) {
                    Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
                        StudyText(title, style = MaterialTheme.typography.headlineSmall)
                        StudyText(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        StudyText(
                            unofficialLabel(level),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            if (model.settings.tier == StudyTier.Expert) {
                item(key = "legacy") {
                    val count = model.legacyCount()
                    WideCard(
                        Modifier
                            .heightIn(min = 48.dp)
                            .clickable { model.openBrowse(0, Section.Legacy) }
                            .semantics {
                                contentDescription = "Legacy vocabulary, $count words from the 2003 list. Not a TOPIK level."
                            },
                    ) {
                        Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
                            StudyText("Legacy vocabulary", style = MaterialTheme.typography.headlineSmall)
                            StudyText(
                                "$count words from the 2003 learner list that are not in the 2017 curriculum. Not a TOPIK level.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LevelHomeScreen(model: StudyAppModel, level: Int) {
    val title = model.levelTitle(level)
    Scaffold(
        topBar = {
            TopAppBar(
                title = { StudyText(title, style = MaterialTheme.typography.titleLarge) },
                navigationIcon = { StudyTextButton("Back") { model.back() } },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).swipePrevNext { model.onSwipe(it) }.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StudyText(unofficialLabel(level), color = MaterialTheme.colorScheme.onSurfaceVariant)
            StudyText(model.levelDetail(level), color = MaterialTheme.colorScheme.onSurfaceVariant)
            model.sections().forEach { section ->
                val count = model.sectionCount(level, section)
                val label = model.sectionLabel(section)
                val note = when (section) {
                    Section.Hanja -> if (model.settings.tier == StudyTier.Expert) {
                        "$count characters, including ones outside the Ministry 1,800 · not tested by TOPIK · not a syllabus"
                    } else {
                        "$count characters in the Ministry 1,800 · not tested by TOPIK · not a syllabus"
                    }
                    Section.Vocabulary -> "$count words"
                    Section.Grammar -> "$count items"
                    Section.Legacy -> "$count words"
                }
                WideCard(
                    Modifier
                        .heightIn(min = 48.dp)
                        .clickable { model.openBrowse(level, section) }
                        .semantics { contentDescription = "$label, $note" },
                ) {
                    Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
                        StudyText(label, style = MaterialTheme.typography.headlineSmall)
                        StudyText(note, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
