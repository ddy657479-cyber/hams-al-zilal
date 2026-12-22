package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.content.BookCatalog
import com.example.data.content.allAnimeQuotes
import com.example.data.content.arabicQuotes
import com.example.data.content.realFiguresQuotes
import com.example.data.model.AppFont
import com.example.data.model.Book
import com.example.data.model.BookId
import com.example.data.model.FavoriteItem
import com.example.data.model.QuoteItem
import com.example.data.storage.ReadingProgressRepository
import com.example.notifications.DailyNotificationScheduler
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.random.Random

enum class MainTab {
    BOOKS,
    QUOTES,
    REAL_FIGURES,
    ANIME,
    FAVORITES
}

sealed interface AppDestination {
    data object MainTabs : AppDestination
    data class Reader(val bookId: BookId) : AppDestination
    data object JourneyMap : AppDestination
    data object DreamInterpreter : AppDestination
    data object Settings : AppDestination
}

data class WhisperUiState(
    val books: List<Book> = BookCatalog.allBooks,
    val lastReadPages: Map<BookId, Int> = BookId.entries.associateWith { 0 },
    val favorites: List<FavoriteItem> = emptyList(),
    val selectedFont: AppFont = AppFont.CAIRO,
    val fontScale: Float = 1.0f,
    val pagesReadToday: Int = 0,
    val minutesToday: Int = 0,
    val notificationsEnabled: Boolean = false,
    val notificationHour: Int = 9,
    val notificationMinute: Int = 0,
    val lockEnabled: Boolean = false,
    val pinHash: String? = null,
    val biometricEnabled: Boolean = false,
    val isUnlocked: Boolean = true,
    val selectedTab: MainTab = MainTab.BOOKS,
    val currentDestination: AppDestination = AppDestination.MainTabs,
    val quoteIndex: Int = 0,
    val figureIndex: Int = 0,
    val animeIndex: Int = 0,
    val dailyQuoteOffset: Int = 0,
    val isLoaded: Boolean = false
) {
    val favoriteIds: Set<String> get() = favorites.map { it.id }.toSet()

    val dailyQuote: QuoteItem
        get() {
            val pool = arabicQuotes + realFiguresQuotes
            val daySeed = Calendar.getInstance().get(Calendar.DAY_OF_YEAR) +
                Calendar.getInstance().get(Calendar.YEAR) * 367
            val idx = ((daySeed + dailyQuoteOffset) % pool.size + pool.size) % pool.size
            return pool[idx]
        }
}

class WhisperViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val repository = ReadingProgressRepository(appContext)

    private val _uiState = MutableStateFlow(WhisperUiState())
    val uiState: StateFlow<WhisperUiState> = _uiState.asStateFlow()

    private var initialLockChecked = false

    init {
        viewModelScope.launch {
            repository.appDataFlow.collect { stored ->
                _uiState.update { current ->
                    val unlockedState = if (!initialLockChecked) {
                        initialLockChecked = true
                        !(stored.lockEnabled && stored.pinHash != null)
                    } else {
                        current.isUnlocked
                    }
                    current.copy(
                        lastReadPages = stored.lastReadPages,
                        favorites = stored.favorites,
                        selectedFont = stored.selectedFont,
                        fontScale = stored.fontScale,
                        pagesReadToday = stored.pagesReadToday,
                        minutesToday = stored.minutesToday,
                        notificationsEnabled = stored.notificationsEnabled,
                        notificationHour = stored.notificationHour,
                        notificationMinute = stored.notificationMinute,
                        lockEnabled = stored.lockEnabled,
                        pinHash = stored.pinHash,
                        biometricEnabled = stored.biometricEnabled,
                        isUnlocked = unlockedState,
                        isLoaded = true
                    )
                }
            }
        }

        // Track active usage minutes locally while app runs
        viewModelScope.launch {
            while (true) {
                delay(60_000L)
                if (_uiState.value.isUnlocked) {
                    repository.incrementMinutesToday()
                }
            }
        }
    }

    fun selectTab(tab: MainTab) {
        _uiState.update {
            it.copy(
                selectedTab = tab,
                currentDestination = AppDestination.MainTabs
            )
        }
    }

    fun openBook(bookId: BookId) {
        _uiState.update { it.copy(currentDestination = AppDestination.Reader(bookId)) }
    }

    fun openJourneyMap() {
        _uiState.update { it.copy(currentDestination = AppDestination.JourneyMap) }
    }

    fun openDreamInterpreter() {
        _uiState.update { it.copy(currentDestination = AppDestination.DreamInterpreter) }
    }

    fun openSettings() {
        _uiState.update { it.copy(currentDestination = AppDestination.Settings) }
    }

    fun navigateHome() {
        _uiState.update {
            it.copy(
                currentDestination = AppDestination.MainTabs
            )
        }
    }

    fun savePage(bookId: BookId, pageIndex: Int) {
        val clamped = pageIndex.coerceIn(0, 49)
        _uiState.update { current ->
            val updated = current.lastReadPages.toMutableMap()
            updated[bookId] = clamped
            current.copy(lastReadPages = updated)
        }
        viewModelScope.launch {
            repository.saveLastPage(bookId, clamped)
        }
    }

    fun toggleFavorite(item: FavoriteItem) {
        viewModelScope.launch {
            repository.toggleFavorite(item)
        }
    }

    fun removeFavorite(id: String) {
        viewModelScope.launch {
            repository.removeFavorite(id)
        }
    }

    fun nextDailyQuote() {
        _uiState.update { current ->
            current.copy(dailyQuoteOffset = current.dailyQuoteOffset + 1 + Random.nextInt(5))
        }
    }

    fun randomizeTab(tab: MainTab) {
        _uiState.update { current ->
            when (tab) {
                MainTab.QUOTES -> current.copy(quoteIndex = nextRandomIndex(current.quoteIndex, arabicQuotes.size))
                MainTab.REAL_FIGURES -> current.copy(figureIndex = nextRandomIndex(current.figureIndex, realFiguresQuotes.size))
                MainTab.ANIME -> current.copy(animeIndex = nextRandomIndex(current.animeIndex, allAnimeQuotes.size))
                else -> current
            }
        }
    }

    fun stepQuote(tab: MainTab, delta: Int) {
        _uiState.update { current ->
            when (tab) {
                MainTab.QUOTES -> current.copy(quoteIndex = wrapIndex(current.quoteIndex + delta, arabicQuotes.size))
                MainTab.REAL_FIGURES -> current.copy(figureIndex = wrapIndex(current.figureIndex + delta, realFiguresQuotes.size))
                MainTab.ANIME -> current.copy(animeIndex = wrapIndex(current.animeIndex + delta, allAnimeQuotes.size))
                else -> current
            }
        }
    }

    fun setFont(font: AppFont) {
        viewModelScope.launch { repository.setFont(font) }
    }

    fun adjustFontScale(delta: Float) {
        val next = (_uiState.value.fontScale + delta).coerceIn(0.85f, 1.4f)
        viewModelScope.launch { repository.setFontScale(next) }
    }

    fun setNotificationEnabled(enabled: Boolean) {
        val state = _uiState.value
        viewModelScope.launch {
            repository.setNotificationSettings(enabled, state.notificationHour, state.notificationMinute)
            if (enabled) {
                DailyNotificationScheduler.schedule(appContext, state.notificationHour, state.notificationMinute)
            } else {
                DailyNotificationScheduler.cancel(appContext)
            }
        }
    }

    fun setNotificationTime(hour: Int, minute: Int) {
        val enabled = _uiState.value.notificationsEnabled
        viewModelScope.launch {
            repository.setNotificationSettings(enabled, hour, minute)
            if (enabled) {
                DailyNotificationScheduler.schedule(appContext, hour, minute)
            }
        }
    }

    fun enableLockWithPin(pin: String) {
        viewModelScope.launch {
            repository.setLockSettings(
                enabled = true,
                rawPin = pin,
                biometricEnabled = _uiState.value.biometricEnabled
            )
            _uiState.update { it.copy(isUnlocked = true) }
        }
    }

    fun disableLock() {
        viewModelScope.launch {
            repository.setLockSettings(enabled = false, rawPin = null, biometricEnabled = false)
            _uiState.update { it.copy(isUnlocked = true) }
        }
    }

    fun setBiometricEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setBiometricEnabled(enabled) }
    }

    fun verifyPin(enteredPin: String): Boolean {
        val storedHash = _uiState.value.pinHash ?: return true
        val ok = ReadingProgressRepository.sha256(enteredPin) == storedHash
        if (ok) {
            _uiState.update { it.copy(isUnlocked = true) }
        }
        return ok
    }

    fun unlockWithBiometric() {
        _uiState.update { it.copy(isUnlocked = true) }
    }

    fun clearAllData() {
        DailyNotificationScheduler.cancel(appContext)
        viewModelScope.launch {
            repository.clearAllData()
            _uiState.update {
                it.copy(
                    isUnlocked = true,
                    selectedTab = MainTab.BOOKS,
                    currentDestination = AppDestination.MainTabs
                )
            }
        }
    }

    private fun wrapIndex(value: Int, size: Int): Int = ((value % size) + size) % size

    private fun nextRandomIndex(current: Int, size: Int): Int {
        if (size <= 1) return 0
        var candidate = Random.nextInt(size)
        if (candidate == current) {
            candidate = (current + 1 + Random.nextInt(size - 1)) % size
        }
        return candidate
    }
}
