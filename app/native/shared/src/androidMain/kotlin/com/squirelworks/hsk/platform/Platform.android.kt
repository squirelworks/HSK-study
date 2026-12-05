package com.squirelworks.hsk.platform

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import com.squirelworks.hsk.data.StudySource
import com.squirelworks.hsk.settings.SettingsJson
import com.squirelworks.hsk.settings.SettingsStore
import com.squirelworks.hsk.settings.StudySettings

class ClasspathStudySource : StudySource {
    override fun read(path: String): ByteArray? =
        javaClass.classLoader?.getResourceAsStream(path)?.use { it.readBytes() }
}

class AndroidSettingsStore(context: Context) : SettingsStore {
    private val prefs = context.applicationContext.getSharedPreferences("hsk-study", Context.MODE_PRIVATE)

    override fun load(): StudySettings {
        val text = prefs.getString(KEY, null) ?: return StudySettings()
        return runCatching { SettingsJson.decode(text) }.getOrDefault(StudySettings())
    }

    override fun save(settings: StudySettings) {
        prefs.edit().putString(KEY, SettingsJson.encode(settings)).commit()
    }

    private companion object {
        const val KEY = "settings_json"
    }
}

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {
    BackHandler(enabled = enabled, onBack = onBack)
}
