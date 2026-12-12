package com.squirelworks.topik.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.squirelworks.topik.data.StudyRepository
import com.squirelworks.topik.data.StudySource
import com.squirelworks.topik.platform.PlatformBackHandler
import com.squirelworks.topik.settings.SettingsStore

@Composable
fun App(source: StudySource, settings: SettingsStore) {
    val startup = remember { runCatching { StudyRepository(source) } }
    val repository = startup.getOrNull()
    if (repository == null) {
        MaterialTheme {
            Box(Modifier.fillMaxSize().padding(24.dp)) {
                Text(startup.exceptionOrNull()?.message ?: "Could not read the study data.")
            }
        }
        return
    }
    val model = remember { StudyAppModel(repository, source, settings) }
    val direction = if (model.directionRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    TopikTheme {
        Surface(Modifier.fillMaxSize()) {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                PlatformBackHandler(enabled = model.canBack(), onBack = model::back)
                when (val route = model.route) {
                    Route.Language -> LanguageScreen(model)
                    Route.Levels -> LevelsScreen(model)
                    is Route.LevelHome -> LevelHomeScreen(model, route.level)
                    is Route.Browse -> BrowseScreen(model, route.level, route.section)
                    is Route.Entry -> DetailScreen(model, route)
                    Route.Cards -> FlashcardScreen(model)
                    Route.Settings -> SettingsScreen(model)
                    Route.About -> AboutScreen(model)
                    Route.Privacy -> PrivacyScreen(model)
                    Route.References -> ReferencesScreen(model)
                }
            }
        }
    }
}
