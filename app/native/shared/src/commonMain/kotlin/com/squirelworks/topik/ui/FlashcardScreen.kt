package com.squirelworks.topik.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.squirelworks.topik.data.Section
import com.squirelworks.topik.data.StudyTier
import com.squirelworks.topik.data.displayNumber
import com.squirelworks.topik.data.visibleHanja

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashcardScreen(model: StudyAppModel) {
    val deck = model.deck
    val index = model.cardIndex.coerceIn(0, (deck.size - 1).coerceAtLeast(0))
    val card = deck.getOrNull(index)
    var showExample by remember(card?.key) { mutableStateOf(false) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { StudyText("Flashcards", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = { StudyTextButton("Back") { model.back() } },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).swipePrevNext { model.onSwipe(it) }.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (card == null) {
                StudyText("No cards with the current filters.")
                StudyOutlinedButton("Back to the list", onClick = { model.back() })
            } else {
                StudyText(
                    "Card ${index + 1} of ${deck.size}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                WideCard(
                    Modifier
                        .fillMaxWidth()
                        .clickable { model.cardRevealed = !model.cardRevealed }
                        .semantics {
                            contentDescription = if (model.cardRevealed) "Hide the gloss" else "Show the gloss"
                        },
                ) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        StudyText(
                            displayNumber(card.level, card.no),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        when (card.section) {
                            Section.Hanja -> HanjaText(card.title, style = MaterialTheme.typography.headlineLarge)
                            else -> HangulText(card.title, style = MaterialTheme.typography.headlineLarge)
                        }
                        if (model.cardRevealed) {
                            val hanja = card.visibleHanja(model.settings.showHanja, model.settings.tier)
                            if (hanja.isNotBlank() && card.section != Section.Hanja) {
                                HanjaText(hanja, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (card.pronunciation.isNotBlank() && (card.section == Section.Hanja || (card.pronunciation != card.title && card.pronunciation != card.listForm))) {
                                HangulText(card.pronunciation, style = MaterialTheme.typography.titleMedium)
                            }
                            if (card.pos.isNotBlank()) {
                                HangulText(card.pos)
                            }
                            val sense = card.senses.firstOrNull()
                            if (sense != null && sense.gloss.isNotBlank()) {
                                GlossText(sense.gloss, sense.languageCode, style = MaterialTheme.typography.titleMedium)
                            } else if (card.hint.isNotBlank()) {
                                HangulText(card.hint)
                            }
                            if (card.section == Section.Hanja && card.hint.isNotBlank()) {
                                HangulText(card.hint)
                            }
                            val examples = card.senses.flatMap { it.examples }.distinct()
                            if (examples.isNotEmpty()) {
                                if (model.settings.tier == StudyTier.Expert || showExample) {
                                    examples.forEach { HangulText(it) }
                                } else {
                                    StudyTextButton(if (examples.size == 1) "Show example" else "Show examples") {
                                        showExample = true
                                    }
                                }
                            }
                        } else {
                            StudyText("Tap to show the gloss", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                MarkChips(model, card.key)
                StudyButton(
                    "Previous",
                    enabled = index > 0,
                    onClick = {
                        model.cardIndex = index - 1
                        model.cardRevealed = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                StudyButton(
                    "Next",
                    enabled = index < deck.size - 1,
                    onClick = {
                        model.cardIndex = index + 1
                        model.cardRevealed = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
