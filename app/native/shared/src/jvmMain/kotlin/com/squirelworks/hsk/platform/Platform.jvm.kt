package com.squirelworks.hsk.platform

import androidx.compose.runtime.Composable
import com.squirelworks.hsk.data.StudySource
import com.squirelworks.hsk.settings.SettingsJson
import com.squirelworks.hsk.settings.SettingsStore
import com.squirelworks.hsk.settings.StudySettings
import java.io.File

class ClasspathStudySource : StudySource {
    override fun read(path: String): ByteArray? =
        javaClass.classLoader?.getResourceAsStream(path)?.use { it.readBytes() }
}

class FileSettingsStore(private val file: File) : SettingsStore {
    override fun load(): StudySettings {
        if (!file.isFile) return StudySettings()
        return runCatching { SettingsJson.decode(file.readText()) }.getOrDefault(StudySettings())
    }

    override fun save(settings: StudySettings) {
        file.parentFile?.mkdirs()
        val tmp = File(file.parentFile, file.name + ".tmp")
        tmp.writeText(SettingsJson.encode(settings))
        if (!tmp.renameTo(file)) {
            file.writeText(tmp.readText())
            tmp.delete()
        }
    }
}

fun defaultSettingsFile(): File = File(System.getProperty("user.home"), ".hsk-study/settings.json")

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) = Unit

@Composable
actual fun rememberExternalUrlOpener(): (String) -> Unit = { url ->
    runCatching { java.awt.Desktop.getDesktop().browse(java.net.URI(url)) }
}
