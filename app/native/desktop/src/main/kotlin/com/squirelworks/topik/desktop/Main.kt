package com.squirelworks.topik.desktop

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.squirelworks.topik.platform.ClasspathStudySource
import com.squirelworks.topik.platform.FileSettingsStore
import com.squirelworks.topik.platform.defaultSettingsFile
import com.squirelworks.topik.ui.App

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "TOPIK Study",
        state = rememberWindowState(width = 900.dp, height = 720.dp),
    ) {
        App(
            source = ClasspathStudySource(),
            settings = FileSettingsStore(defaultSettingsFile()),
        )
    }
}
