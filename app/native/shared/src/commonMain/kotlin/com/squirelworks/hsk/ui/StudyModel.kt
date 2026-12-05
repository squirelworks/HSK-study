package com.squirelworks.hsk.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.squirelworks.hsk.data.ListFilter
import com.squirelworks.hsk.data.ManifestLanguage
import com.squirelworks.hsk.data.ScriptDirection
import com.squirelworks.hsk.data.StudyRepository
import com.squirelworks.hsk.data.VocabularyEntry
import com.squirelworks.hsk.data.filterVocabulary
import com.squirelworks.hsk.settings.SettingsStore
import com.squirelworks.hsk.settings.StudySettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

sealed interface Route {
    data object Language : Route
    data object Levels : Route
    data class LevelHome(val level: String) : Route
    data class Browse(val level: String) : Route
    data class Entry(val key: String, val item: Int, val total: Int) : Route
    data object Cards : Route
    data object Settings : Route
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
    var entries by mutableStateOf<List<VocabularyEntry>>(emptyList())
        private set
    var pageLevel by mutableStateOf<String?>(null)
        private set
    var loading by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)
    var query by mutableStateOf("")
    var listFilter by mutableStateOf(ListFilter.All)
    var cardIndex by mutableStateOf(0)
    var cardRevealed by mutableStateOf(false)
    var deck by mutableStateOf<List<VocabularyEntry>>(emptyList())
        private set
    private var loadedKey: String? = null

    val manifest get() = repository.manifest

    val language: ManifestLanguage
        get() = manifest.language(settings.languageCode)
            ?: manifest.languages.first { it.complete }

    val direction: ScriptDirection get() = language.direction

    fun languagesForPicker(): List<ManifestLanguage> =
        manifest.languages.filter { it.complete }.sortedBy { it.name.lowercase() }

    fun levelIds(): List<String> = repository.hsk30LevelIds()

    fun vocabularyCount(levelId: String): Int = repository.vocabularyCount(levelId)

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
        entries = emptyList()
        pageLevel = null
        loadedKey = null
        if (firstRun) {
            stack.clear()
            route = Route.Levels
        } else {
            back()
        }
    }

    fun setCumulative(value: Boolean) = update { it.copy(cumulative = value) }

    fun setEasiestFirst(value: Boolean) = update { it.copy(easiestFirst = value) }

    fun mark(key: String, known: Boolean) = update { it.withKnown(key, known) }

    fun clearMarks() = update { it.clearedMarks() }

    suspend fun ensurePage(level: String) {
        val folder = language.folder
        val key = "$level|$folder|${settings.cumulative}|${settings.easiestFirst}"
        if (loadedKey == key && error == null) return
        loading = true
        error = null
        val result = withContext(Dispatchers.Default) {
            runCatching {
                repository.page(level, folder, settings.cumulative, settings.easiestFirst)
            }
        }
        result.onSuccess {
            entries = it
            pageLevel = level
            loadedKey = key
        }
        result.onFailure {
            error = it.message ?: it.toString()
            entries = emptyList()
            pageLevel = null
            loadedKey = null
        }
        loading = false
    }

    fun displayed(): List<VocabularyEntry> =
        filterVocabulary(entries, listFilter, settings.knownKeys, query)

    fun openBrowse(level: String) {
        if (pageLevel != level) {
            query = ""
            listFilter = ListFilter.All
        }
        open(Route.Browse(level))
    }

    fun openCards() {
        deck = displayed()
        cardIndex = 0
        cardRevealed = false
        open(Route.Cards)
    }
}
