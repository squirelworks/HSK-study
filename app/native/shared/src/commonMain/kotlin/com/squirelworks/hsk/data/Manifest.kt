package com.squirelworks.hsk.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

enum class ScriptDirection { Ltr, Rtl }

data class UncertainGloss(
    val edition: String,
    val level: String,
    val section: String,
    val no: Int,
    val hanzi: String,
    val exceptFolders: Set<String>,
    val explanation: String,
) {
    fun applies(
        entryEdition: String,
        entryLevel: String,
        entryNo: Int,
        entryHanzi: String,
        entrySection: String,
        languageFolder: String,
    ): Boolean =
        edition == entryEdition &&
            level == entryLevel &&
            section == entrySection &&
            no == entryNo &&
            hanzi == entryHanzi &&
            languageFolder !in exceptFolders
}

data class StudyManifest(
    val schemaVersion: Int,
    val languages: List<ManifestLanguage>,
    val editions: List<ManifestEdition>,
    val uncertainGlosses: List<UncertainGloss> = emptyList(),
) {
    fun language(code: String): ManifestLanguage? = languages.firstOrNull { it.code == code }

    fun edition(id: String): ManifestEdition? = editions.firstOrNull { it.id == id }
}

data class ManifestLanguage(
    val code: String,
    val folder: String,
    val name: String,
    val nativeName: String,
    val direction: ScriptDirection,
    val complete: Boolean,
)

data class ManifestEdition(
    val id: String,
    val name: String,
    val sections: List<String>,
    val levels: List<ManifestLevel>,
    val notALanguage: NotALanguage?,
    val unofficialHanzi: Map<String, Int> = emptyMap(),
)

data class ManifestLevel(
    val id: String,
    val label: String,
    val sections: Map<String, Int>,
)

data class NotALanguage(
    val folder: String,
    val note: String,
)

object ManifestParser {
    private val json = Json { ignoreUnknownKeys = true }

    fun parse(text: String): StudyManifest {
        val dto = json.decodeFromString(ManifestDto.serializer(), text)
        return StudyManifest(
            schemaVersion = dto.schemaVersion,
            languages = dto.languages.map { it.toLanguage() },
            editions = dto.editions.map { it.toEdition() },
            uncertainGlosses = dto.uncertainGlosses.map { it.toFlag() },
        )
    }
}

@Serializable
private data class ManifestDto(
    @SerialName("schema_version") val schemaVersion: Int,
    val languages: List<LanguageDto> = emptyList(),
    val editions: List<EditionDto> = emptyList(),
    @SerialName("uncertain_glosses") val uncertainGlosses: List<UncertainDto> = emptyList(),
)

@Serializable
private data class UncertainDto(
    val edition: String,
    val level: String,
    val section: String,
    val no: Int,
    val hanzi: String,
    @SerialName("except_folders") val exceptFolders: List<String> = emptyList(),
    val explanation: String,
) {
    fun toFlag() = UncertainGloss(
        edition = edition,
        level = level,
        section = section,
        no = no,
        hanzi = hanzi,
        exceptFolders = exceptFolders.toSet(),
        explanation = explanation,
    )
}

@Serializable
private data class LanguageDto(
    val code: String,
    val folder: String,
    val name: String,
    @SerialName("native_name") val nativeName: String,
    val direction: String,
    val complete: Boolean = false,
) {
    fun toLanguage(): ManifestLanguage = ManifestLanguage(
        code = code,
        folder = folder,
        name = name,
        nativeName = nativeName,
        direction = when (direction) {
            "rtl" -> ScriptDirection.Rtl
            "ltr" -> ScriptDirection.Ltr
            else -> error("Unknown direction '$direction' for $code")
        },
        complete = complete,
    )
}

@Serializable
private data class EditionDto(
    val id: String,
    val name: String,
    val sections: List<String> = emptyList(),
    val levels: List<LevelDto> = emptyList(),
    @SerialName("not_a_language") val notALanguage: NotALanguageDto? = null,
    @SerialName("unofficial_hanzi") val unofficialHanzi: UnofficialHanziDto? = null,
) {
    fun toEdition(): ManifestEdition = ManifestEdition(
        id = id,
        name = name,
        sections = sections,
        levels = levels.map { it.toLevel() },
        notALanguage = notALanguage?.toNote(),
        unofficialHanzi = unofficialHanzi?.levels ?: emptyMap(),
    )
}

@Serializable
private data class UnofficialHanziDto(
    val levels: Map<String, Int> = emptyMap(),
)

@Serializable
private data class LevelDto(
    val id: String,
    val label: String,
    val sections: Map<String, Int> = emptyMap(),
) {
    fun toLevel(): ManifestLevel = ManifestLevel(id = id, label = label, sections = sections)
}

@Serializable
private data class NotALanguageDto(
    val folder: String,
    val note: String,
) {
    fun toNote(): NotALanguage = NotALanguage(folder = folder, note = note)
}
