package com.squirelworks.hsk.settings

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

data class StudySettings(
    val version: Int = 1,
    val languageChosen: Boolean = false,
    val languageCode: String = "en",
    val editionId: String = "hsk3.0",
    val cumulative: Boolean = false,
    val easiestFirst: Boolean = false,
    val reading: String = "pinyin",
    val knownKeys: Set<String> = emptySet(),
) {
    fun withKnown(key: String, known: Boolean): StudySettings {
        val next = if (known) knownKeys + key else knownKeys - key
        return copy(knownKeys = next)
    }

    fun clearedMarks(): StudySettings = copy(knownKeys = emptySet())
}

interface SettingsStore {
    fun load(): StudySettings
    fun save(settings: StudySettings)
}

class MemorySettingsStore(initial: StudySettings = StudySettings()) : SettingsStore {
    var current: StudySettings = initial
        private set

    override fun load(): StudySettings = current

    override fun save(settings: StudySettings) {
        current = settings
    }
}

object SettingsJson {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }

    fun encode(settings: StudySettings): String = json.encodeToString(SettingsDto.serializer(), settings.toDto())

    fun decode(text: String): StudySettings = json.decodeFromString(SettingsDto.serializer(), text).toSettings()
}

@Serializable
private data class SettingsDto(
    val version: Int = 1,
    val languageChosen: Boolean = false,
    val languageCode: String = "en",
    val editionId: String = "hsk3.0",
    val cumulative: Boolean = false,
    val easiestFirst: Boolean = false,
    val reading: String = "pinyin",
    val knownKeys: List<String> = emptyList(),
)

private fun StudySettings.toDto() = SettingsDto(
    version = version,
    languageChosen = languageChosen,
    languageCode = languageCode,
    editionId = editionId,
    cumulative = cumulative,
    easiestFirst = easiestFirst,
    reading = reading,
    knownKeys = knownKeys.sorted(),
)

private fun SettingsDto.toSettings() = StudySettings(
    version = version,
    languageChosen = languageChosen,
    languageCode = languageCode,
    editionId = editionId,
    cumulative = cumulative,
    easiestFirst = easiestFirst,
    reading = reading,
    knownKeys = knownKeys.toSet(),
)
