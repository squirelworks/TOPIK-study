package com.squirelworks.topik.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.TextButton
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
import com.squirelworks.topik.data.StudyTier

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(model: StudyAppModel) {
    var confirmClear by remember { mutableStateOf(false) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { StudyText("Settings", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = { StudyTextButton("Back") { model.back() } },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).swipePrevNext { model.onSwipe(it) }.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            StudyText("Study depth", style = MaterialTheme.typography.titleMedium)
            StudyText(
                "Consumer follows the 2017 lists for TOPIK. Expert adds the 2003 words that are not in that curriculum, every dictionary sense, example sentences, and hanja outside the Ministry 1,800.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = model.settings.tier == StudyTier.Consumer,
                    onClick = { model.setTier(StudyTier.Consumer) },
                    label = { StudyText("Consumer") },
                    modifier = Modifier.semantics { contentDescription = "Consumer study depth" },
                )
                FilterChip(
                    selected = model.settings.tier == StudyTier.Expert,
                    onClick = { model.setTier(StudyTier.Expert) },
                    label = { StudyText("Expert") },
                    modifier = Modifier.semantics { contentDescription = "Expert study depth" },
                )
            }
            StudyText("Language", style = MaterialTheme.typography.titleMedium)
            GlossText(model.language.nativeName, model.language.code, style = MaterialTheme.typography.bodyLarge)
            if (model.language.usesEnglishGlosses) {
                StudyText("This language uses English glosses.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            StudyOutlinedButton(
                "Change language",
                onClick = { model.open(Route.Language) },
                modifier = Modifier.fillMaxWidth(),
            )
            StudyText("Hanja", style = MaterialTheme.typography.titleMedium)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Switch(
                    checked = model.settings.showHanja,
                    onCheckedChange = model::setShowHanja,
                    modifier = Modifier.semantics { contentDescription = "Show hanja on word cards" },
                )
                StudyText("Show hanja on word cards", modifier = Modifier.padding(start = 8.dp))
            }
            StudyText(
                "Hanja is optional. TOPIK does not test it. Consumer shows it on a word only when every character is in the Ministry 1,800. Expert also shows the rest. The Hanja list on each level stays available.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            StudyOutlinedButton("References", onClick = { model.open(Route.References) }, modifier = Modifier.fillMaxWidth())
            StudyOutlinedButton("About", onClick = { model.open(Route.About) }, modifier = Modifier.fillMaxWidth())
            StudyOutlinedButton("Privacy", onClick = { model.open(Route.Privacy) }, modifier = Modifier.fillMaxWidth())
            StudyText(
                "${model.settings.knownKeys.size} known · ${model.settings.learningKeys.size} learning, on this device",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            StudyOutlinedButton(
                "Clear marks",
                onClick = { confirmClear = true },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { StudyText("Clear marks?") },
            text = { StudyText("This removes every known and learning mark on this device.") },
            confirmButton = {
                TextButton(onClick = {
                    model.clearMarks()
                    confirmClear = false
                }) { StudyText("Clear") }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { StudyText("Cancel") }
            },
        )
    }
}
