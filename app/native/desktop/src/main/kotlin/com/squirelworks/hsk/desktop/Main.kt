package com.squirelworks.hsk.desktop

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.squirelworks.hsk.platform.ClasspathStudySource
import com.squirelworks.hsk.platform.FileSettingsStore
import com.squirelworks.hsk.platform.defaultSettingsFile
import com.squirelworks.hsk.ui.App

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "HSK Study",
        state = rememberWindowState(width = 900.dp, height = 640.dp),
    ) {
        App(
            source = ClasspathStudySource(),
            settings = FileSettingsStore(defaultSettingsFile()),
        )
    }
}
