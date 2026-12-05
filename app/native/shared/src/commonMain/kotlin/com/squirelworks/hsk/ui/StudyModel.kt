package com.squirelworks.hsk.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.squirelworks.hsk.data.ListFilter
import com.squirelworks.hsk.data.ManifestLanguage
import com.squirelworks.hsk.data.ScriptDirection
import com.squirelworks.hsk.data.StudyRepository
import com.squirelworks.hsk.data.StudyRow
import com.squirelworks.hsk.data.StudySection
import com.squirelworks.hsk.data.filterRows
import com.squirelworks.hsk.data.findGrammar
import com.squirelworks.hsk.data.sectionRows
import com.squirelworks.hsk.settings.SettingsStore
import com.squirelworks.hsk.settings.StudySettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

sealed interface Route {
    data object Language : Route
    data object Levels : Route
    data class LevelHome(val level: String) : Route
    data class Browse(val level: String, val section: String) : Route
    data class Entry(val key: String, val item: Int, val total: Int) : Route
    data object Cards : Route
    data object Settings : Route
    data object About : Route
    data object Privacy : Route
    data object References : Route
}

class StudyAppModel(
    private val repository: StudyRepository,
    private val store: SettingsStore,
) {
    var settings by mutableStateOf(store.load())
        private set
    var route by mutableStateOf<Route>(if (settings.languageChosen) Route.Levels else Route.Language)
        private set
    private val stack = ArrayDeque<Route>()
    var entries by mutableStateOf<List<StudyRow>>(emptyList())
        private set
    var pageLevel by mutableStateOf<String?>(null)
        private set
    var pageSection by mutableStateOf(StudySection.VOCABULARY)
        private set
    var bandFilter by mutableStateOf("all")
    var gradeFilter by mutableStateOf("all")
    var loading by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)
    var query by mutableStateOf("")
    var listFilter by mutableStateOf(ListFilter.All)
    var cardIndex by mutableStateOf(0)
    var cardRevealed by mutableStateOf(false)
    var deck by mutableStateOf<List<StudyRow>>(emptyList())
        private set
    private var loadedKey: String? = null

    val manifest get() = repository.manifest

    fun repositorySource(path: String): String? = repository.source.read(path)?.decodeToString()

    val language: ManifestLanguage
        get() = manifest.language(settings.languageCode)
            ?: manifest.languages.first { it.complete }

    val direction: ScriptDirection get() = language.direction

    fun languagesForPicker(): List<ManifestLanguage> = repository.languagesForPicker()

    fun editions(): List<com.squirelworks.hsk.data.ManifestEdition> = manifest.editions

    val editionId: String
        get() = settings.editionId.takeIf { manifest.edition(it) != null } ?: "hsk3.0"

    fun levelIds(): List<String> = repository.levelIds(editionId)

    fun levelTitle(levelId: String): String {
        val label = repository.levelLabel(editionId, levelId)
        val numeric = levelId.removePrefix("L")
        return if (label.isBlank() || label == levelId || label == numeric) levelId else "$label ($levelId)"
    }

    fun vocabularyCount(levelId: String): Int = repository.vocabularyCount(editionId, levelId)

    fun uncertainNote(entry: StudyRow): String? {
        if (entry.section != StudySection.VOCABULARY) return null
        return repository.manifest.uncertainGlosses.firstOrNull {
            it.applies(entry.edition, entry.level, entry.no, entry.hanzi, language.folder)
        }?.explanation
    }

    fun sectionsForLevel(): List<String> = StudySection.offeredOnLevel(editionId)

    fun sectionCount(levelId: String, section: String): Int = when (section) {
        StudySection.VOCABULARY -> repository.vocabularyCount(editionId, levelId)
        StudySection.CHARACTERS, StudySection.SYLLABLES, StudySection.GRAMMAR ->
            repository.edition(editionId).levels.firstOrNull { it.id == levelId }?.sections?.get(section) ?: 0
        StudySection.UNOFFICIAL_HANZI ->
            repository.edition(editionId).unofficialHanzi[levelId] ?: 0
        else -> 0
    }

    fun canBack(): Boolean = stack.isNotEmpty()

    fun open(next: Route) {
        stack.addLast(route)
        route = next
    }

    fun back() {
        if (stack.isEmpty()) return
        route = stack.removeLast()
    }

    fun update(block: (StudySettings) -> StudySettings) {
        settings = block(settings)
        store.save(settings)
    }

    fun chooseLanguage(code: String) {
        val firstRun = !settings.languageChosen
        update { it.copy(languageCode = code, languageChosen = true) }
        loadedKey = null
        if (firstRun) {
            stack.clear()
            route = Route.Levels
        } else {
            back()
        }
    }

    fun setEdition(id: String) {
        if (manifest.edition(id) == null || id == settings.editionId) return
        update { it.copy(editionId = id) }
        entries = emptyList()
        pageLevel = null
        loadedKey = null
        query = ""
        listFilter = ListFilter.All
        deck = emptyList()
        bandFilter = "all"
        gradeFilter = "all"
        stack.clear()
        route = Route.Levels
    }

    fun setCumulative(value: Boolean) = update { it.copy(cumulative = value) }

    fun setEasiestFirst(value: Boolean) = update { it.copy(easiestFirst = value) }

    fun setReading(mode: String) = update { it.copy(reading = mode) }

    fun mark(key: String, known: Boolean) = update { it.withKnown(key, known) }

    fun clearMarks() = update { it.clearedMarks() }

    suspend fun ensurePage(level: String, section: String = pageSection) {
        val folder = language.folder
        val edition = editionId
        val key = "$edition|$section|$level|$folder|${settings.cumulative}|${settings.easiestFirst}"
        if (loadedKey == key && error == null) return
        loading = true
        error = null
        val result = withContext(Dispatchers.Default) {
            runCatching {
                repository.sectionRows(
                    edition,
                    section,
                    level,
                    folder,
                    settings.cumulative,
                    settings.easiestFirst,
                )
            }
        }
        val previousDeck = deck.map { it.key }
        result.onSuccess {
            entries = it
            pageLevel = level
            pageSection = section
            loadedKey = key
            if (previousDeck.isNotEmpty()) {
                val byKey = it.associateBy { row -> row.key }
                deck = previousDeck.mapNotNull { rowKey -> byKey[rowKey] }
            }
        }
        result.onFailure {
            error = it.message ?: it.toString()
            entries = emptyList()
            pageLevel = null
            loadedKey = null
        }
        loading = false
    }

    fun displayed(): List<StudyRow> = filterRows(
        entries,
        listFilter,
        settings.knownKeys,
        query,
        band = if (pageSection == StudySection.HANDWRITING) bandFilter else null,
        grade = if (pageSection == StudySection.HANZI_BY_GRADE) gradeFilter else null,
    )

    fun openBrowse(level: String, section: String = StudySection.VOCABULARY) {
        if (pageLevel != level || pageSection != section) {
            query = ""
            listFilter = ListFilter.All
            bandFilter = "all"
            gradeFilter = "all"
        }
        open(Route.Browse(level, section))
    }

    var focused by mutableStateOf<StudyRow?>(null)
        private set

    fun openRelated(id: String) {
        val match = entries.firstOrNull { it.key.endsWith("/$id") }
            ?: repository.findGrammar(editionId, language.folder, id)
        if (match != null) {
            focused = match
            open(Route.Entry(match.key, 1, 1))
        }
    }

    fun openCards() {
        deck = displayed()
        cardIndex = 0
        cardRevealed = false
        open(Route.Cards)
    }
}
