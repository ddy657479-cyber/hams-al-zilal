package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.content.CategorizedQuote
import com.example.data.content.allCombinedQuotes
import com.example.data.content.animeQuotes
import com.example.data.content.books as allAppBooks
import com.example.data.content.phrases
import com.example.data.content.poems
import com.example.data.content.realQuotes
import com.example.data.content.shadowCards
import com.example.data.model.AchievementId
import com.example.data.model.AchievementStatus
import com.example.data.model.AppFont
import com.example.data.model.Book
import com.example.data.model.BookId
import com.example.data.model.FavoriteItem
import com.example.data.model.JournalEntry
import com.example.data.model.QuoteItem
import com.example.data.model.ShadowCard
import com.example.data.model.evaluateAchievements
import com.example.data.storage.ReadingProgressRepository
import com.example.data.storage.StoredAppData
import com.example.notifications.AbsenceReminderScheduler
import com.example.notifications.DailyNotificationScheduler
import com.example.ui.theme.GlowPalette
import com.example.utils.BackupManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.random.Random

enum class MainTab {
    BOOKS,
    DAILY_CARD,
    QUOTES,
    REAL_FIGURES,
    ANIME,
    POETRY,
    FAVORITES
}

sealed interface AppDestination {
    data object MainTabs : AppDestination
    data class Reader(val bookId: BookId, val initialPageOverride: Int? = null) : AppDestination
    data object JourneyMap : AppDestination
    data object DreamInterpreter : AppDestination
    data object Journal : AppDestination
    data class Search(val initialQuery: String = "") : AppDestination
    data object Achievements : AppDestination
    data object Settings : AppDestination
}

data class WhisperUiState(
    val books: List<Book> = allAppBooks,
    val lastReadPages: Map<BookId, Int> = BookId.entries.associateWith { 0 },
    val favorites: List<FavoriteItem> = emptyList(),
    val journalEntries: List<JournalEntry> = emptyList(),
    val selectedFont: AppFont = AppFont.CAIRO,
    val fontScale: Float = 1.0f,
    val glowPalette: GlowPalette = GlowPalette.VIOLET,
    val pagesReadToday: Int = 0,
    val minutesToday: Int = 0,
    val dailyGoalPages: Int = 10,
    val weeklyPages: Map<String, Int> = emptyMap(),
    val dreamsInterpretedCount: Int = 0,
    val streakDays: Int = 1,
    val readPoemIds: Set<String> = emptySet(),
    val settingsOpened: Boolean = false,
    val unlockedAchievementIds: Set<String> = emptySet(),
    val achievementPopupQueue: List<AchievementId> = emptyList(),
    val welcomeCompleted: Boolean = true,
    val notificationsEnabled: Boolean = false,
    val notificationHour: Int = 9,
    val notificationMinute: Int = 0,
    val absenceReminderEnabled: Boolean = true,
    val lockEnabled: Boolean = false,
    val pinHash: String? = null,
    val biometricEnabled: Boolean = false,
    val isUnlocked: Boolean = true,
    val isJournalUnlocked: Boolean = true,
    val selectedTab: MainTab = MainTab.BOOKS,
    val currentDestination: AppDestination = AppDestination.MainTabs,
    val quoteIndex: Int = 0,
    val figureIndex: Int = 0,
    val animeIndex: Int = 0,
    val poetryIndex: Int = 0,
    val dailyQuoteOffset: Int = 0,
    val dailyCardRandomIndex: Int? = null,
    val randomPopupQuote: CategorizedQuote? = null,
    val isLoaded: Boolean = false
) {
    val favoriteIds: Set<String> get() = favorites.map { it.id }.toSet()

    val completedBooksCount: Int
        get() = books.count { ((lastReadPages[it.id] ?: 0) + 1) >= it.pages.size }

    val totalPagesReadCount: Int
        get() = books.sumOf { book ->
            val idx = lastReadPages[book.id] ?: 0
            if (idx > 0) idx + 1 else 0
        }

    val achievements: List<AchievementStatus>
        get() = evaluateAchievements(
            completedBooksCount = completedBooksCount,
            totalPagesRead = totalPagesReadCount,
            streakDays = streakDays,
            favoritesCount = favorites.size,
            dreamsInterpretedCount = dreamsInterpretedCount,
            poemsReadCount = readPoemIds.size,
            settingsOpened = settingsOpened,
            persistedUnlockedIds = unlockedAchievementIds
        )

    val activeAchievementPopup: AchievementId?
        get() = achievementPopupQueue.firstOrNull()

    val dailyQuote: QuoteItem
        get() {
            val pool = phrases + realQuotes
            val cal = Calendar.getInstance()
            val daySeed = cal.get(Calendar.DAY_OF_YEAR) + cal.get(Calendar.YEAR) * 367
            val idx = ((daySeed + dailyQuoteOffset) % pool.size + pool.size) % pool.size
            return pool[idx]
        }

    val dailyShadowCardIndex: Int
        get() {
            val cal = Calendar.getInstance()
            val daySeed = cal.get(Calendar.DAY_OF_YEAR) + cal.get(Calendar.YEAR) * 367
            return ((daySeed % shadowCards.size) + shadowCards.size) % shadowCards.size
        }

    val currentShadowCard: ShadowCard
        get() {
            val idx = (dailyCardRandomIndex ?: dailyShadowCardIndex).coerceIn(0, shadowCards.lastIndex)
            return shadowCards[idx]
        }

    val isTodayShadowCard: Boolean
        get() = dailyCardRandomIndex == null || dailyCardRandomIndex == dailyShadowCardIndex
}

class WhisperViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val repository = ReadingProgressRepository(appContext)

    private val _uiState = MutableStateFlow(WhisperUiState())
    val uiState: StateFlow<WhisperUiState> = _uiState.asStateFlow()

    private var initialLockChecked = false
    private var initialAbsenceScheduled = false

    init {
        viewModelScope.launch {
            repository.recordDailyVisit()
        }

        viewModelScope.launch {
            repository.appDataFlow.collect { stored ->
                _uiState.update { current ->
                    val unlockedState = if (!initialLockChecked) {
                        initialLockChecked = true
                        !(stored.lockEnabled && stored.pinHash != null)
                    } else {
                        current.isUnlocked
                    }
                    if (!initialAbsenceScheduled) {
                        initialAbsenceScheduled = true
                        if (stored.absenceReminderEnabled) {
                            AbsenceReminderScheduler.resetAndSchedule(appContext)
                        } else {
                            AbsenceReminderScheduler.cancel(appContext)
                        }
                    }
                    val completedBooks = current.books.count { ((stored.lastReadPages[it.id] ?: 0) + 1) >= it.pages.size }
                    val totalPages = current.books.sumOf { book ->
                        val idx = stored.lastReadPages[book.id] ?: 0
                        if (idx > 0) idx + 1 else 0
                    }
                    val evaluated = evaluateAchievements(
                        completedBooksCount = completedBooks,
                        totalPagesRead = totalPages,
                        streakDays = stored.streakDays,
                        favoritesCount = stored.favorites.size,
                        dreamsInterpretedCount = stored.dreamsInterpretedCount,
                        poemsReadCount = stored.readPoemIds.size,
                        settingsOpened = stored.settingsOpened,
                        persistedUnlockedIds = stored.unlockedAchievementIds
                    )
                    val newlyUnlocked = evaluated
                        .filter { it.isUnlocked && !stored.unlockedAchievementIds.contains(it.id.storageValue) }
                        .map { it.id }
                    val mergedUnlockedIds = stored.unlockedAchievementIds + newlyUnlocked.map { it.storageValue }
                    if (newlyUnlocked.isNotEmpty()) {
                        viewModelScope.launch {
                            repository.addUnlockedAchievements(newlyUnlocked.map { it.storageValue }.toSet())
                        }
                    }
                    val updatedQueue = if (newlyUnlocked.isNotEmpty() && stored.welcomeCompleted) {
                        val existing = current.achievementPopupQueue.toSet()
                        current.achievementPopupQueue + newlyUnlocked.filterNot { it in existing }
                    } else {
                        current.achievementPopupQueue
                    }

                    current.copy(
                        lastReadPages = stored.lastReadPages,
                        favorites = stored.favorites,
                        journalEntries = stored.journalEntries,
                        selectedFont = stored.selectedFont,
                        fontScale = stored.fontScale,
                        glowPalette = stored.glowPalette,
                        pagesReadToday = stored.pagesReadToday,
                        minutesToday = stored.minutesToday,
                        dailyGoalPages = stored.dailyGoalPages,
                        weeklyPages = stored.weeklyPages,
                        dreamsInterpretedCount = stored.dreamsInterpretedCount,
                        streakDays = stored.streakDays,
                        readPoemIds = stored.readPoemIds,
                        settingsOpened = stored.settingsOpened,
                        unlockedAchievementIds = mergedUnlockedIds,
                        achievementPopupQueue = updatedQueue,
                        welcomeCompleted = stored.welcomeCompleted,
                        notificationsEnabled = stored.notificationsEnabled,
                        notificationHour = stored.notificationHour,
                        notificationMinute = stored.notificationMinute,
                        absenceReminderEnabled = stored.absenceReminderEnabled,
                        lockEnabled = stored.lockEnabled,
                        pinHash = stored.pinHash,
                        biometricEnabled = stored.biometricEnabled,
                        isUnlocked = unlockedState,
                        isJournalUnlocked = if (!(stored.lockEnabled && stored.pinHash != null)) true else current.isJournalUnlocked,
                        isLoaded = true
                    )
                }
            }
        }

        // تتبع دقائق الاستخدام اليومي محلياً
        viewModelScope.launch {
            while (true) {
                delay(60_000L)
                if (_uiState.value.isUnlocked) {
                    repository.incrementMinutesToday()
                }
            }
        }
    }

    fun completeWelcome() {
        _uiState.update { it.copy(welcomeCompleted = true) }
        viewModelScope.launch { repository.setWelcomeCompleted(true) }
    }

    fun showWelcomeAgain() {
        _uiState.update {
            it.copy(
                welcomeCompleted = false,
                currentDestination = AppDestination.MainTabs,
                selectedTab = MainTab.BOOKS
            )
        }
        viewModelScope.launch { repository.setWelcomeCompleted(false) }
    }

    fun selectTab(tab: MainTab) {
        _uiState.update {
            it.copy(
                selectedTab = tab,
                currentDestination = AppDestination.MainTabs
            )
        }
    }

    fun openBook(bookId: BookId, pageIndexOverride: Int? = null) {
        _uiState.update {
            it.copy(currentDestination = AppDestination.Reader(bookId, pageIndexOverride))
        }
    }

    fun openJourneyMap() {
        _uiState.update { it.copy(currentDestination = AppDestination.JourneyMap) }
    }

    fun openDreamInterpreter() {
        _uiState.update { it.copy(currentDestination = AppDestination.DreamInterpreter) }
    }

    fun openJournal() {
        val requireLock = _uiState.value.lockEnabled && _uiState.value.pinHash != null
        _uiState.update {
            it.copy(
                isJournalUnlocked = !requireLock,
                currentDestination = AppDestination.Journal
            )
        }
    }

    fun openSearch(initialQuery: String = "") {
        _uiState.update { it.copy(currentDestination = AppDestination.Search(initialQuery)) }
    }

    fun openAchievements() {
        _uiState.update { it.copy(currentDestination = AppDestination.Achievements) }
    }

    fun openSettings() {
        _uiState.update { it.copy(currentDestination = AppDestination.Settings, settingsOpened = true) }
        viewModelScope.launch { repository.markSettingsOpened() }
    }

    fun markPoemRead(poemId: String) {
        if (poemId.isBlank()) return
        if (_uiState.value.readPoemIds.contains(poemId)) return
        _uiState.update { it.copy(readPoemIds = it.readPoemIds + poemId) }
        viewModelScope.launch { repository.markPoemRead(poemId) }
    }

    fun dismissAchievementPopup() {
        _uiState.update { current ->
            if (current.achievementPopupQueue.isEmpty()) current
            else current.copy(achievementPopupQueue = current.achievementPopupQueue.drop(1))
        }
    }

    fun navigateHome() {
        _uiState.update { it.copy(currentDestination = AppDestination.MainTabs) }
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

    fun setDailyGoalPages(goal: Int) {
        viewModelScope.launch { repository.setDailyGoalPages(goal) }
    }

    fun showRandomShadowCard() {
        _uiState.update { current ->
            val currentIdx = current.dailyCardRandomIndex ?: current.dailyShadowCardIndex
            val next = nextRandomIndex(currentIdx, shadowCards.size)
            current.copy(dailyCardRandomIndex = next)
        }
    }

    fun showTodayShadowCard() {
        _uiState.update { it.copy(dailyCardRandomIndex = null) }
    }

    fun saveJournalEntry(id: String?, title: String, body: String) {
        val trimmedBody = body.trim()
        if (trimmedBody.isEmpty()) return
        val now = System.currentTimeMillis()
        val formattedDate = SimpleDateFormat("d MMMM yyyy • HH:mm", Locale("ar")).format(Date(now))
        val entry = JournalEntry(
            id = id ?: UUID.randomUUID().toString(),
            title = title.trim(),
            body = trimmedBody,
            dateLabel = formattedDate,
            timestamp = now
        )
        viewModelScope.launch { repository.saveJournalEntry(entry) }
    }

    fun deleteJournalEntry(id: String) {
        viewModelScope.launch { repository.deleteJournalEntry(id) }
    }

    fun recordDreamInterpreted() {
        viewModelScope.launch { repository.incrementDreamsInterpreted() }
    }

    fun showRandomPopupQuote() {
        val pick = allCombinedQuotes[Random.nextInt(allCombinedQuotes.size)]
        _uiState.update { it.copy(randomPopupQuote = pick) }
    }

    fun dismissRandomPopupQuote() {
        _uiState.update { it.copy(randomPopupQuote = null) }
    }

    fun toggleFavorite(item: FavoriteItem) {
        viewModelScope.launch { repository.toggleFavorite(item) }
    }

    fun removeFavorite(id: String) {
        viewModelScope.launch { repository.removeFavorite(id) }
    }

    fun nextDailyQuote() {
        _uiState.update { current ->
            current.copy(dailyQuoteOffset = current.dailyQuoteOffset + 1 + Random.nextInt(5))
        }
    }

    fun randomizeTab(tab: MainTab) {
        _uiState.update { current ->
            when (tab) {
                MainTab.QUOTES -> current.copy(quoteIndex = nextRandomIndex(current.quoteIndex, phrases.size))
                MainTab.REAL_FIGURES -> current.copy(figureIndex = nextRandomIndex(current.figureIndex, realQuotes.size))
                MainTab.ANIME -> current.copy(animeIndex = nextRandomIndex(current.animeIndex, animeQuotes.size))
                MainTab.POETRY -> current.copy(poetryIndex = nextRandomIndex(current.poetryIndex, poems.size))
                else -> current
            }
        }
    }

    fun selectQuoteIndex(tab: MainTab, index: Int) {
        _uiState.update { current ->
            when (tab) {
                MainTab.QUOTES -> current.copy(quoteIndex = index.coerceIn(0, phrases.lastIndex))
                MainTab.REAL_FIGURES -> current.copy(figureIndex = index.coerceIn(0, realQuotes.lastIndex))
                MainTab.ANIME -> current.copy(animeIndex = index.coerceIn(0, animeQuotes.lastIndex))
                MainTab.POETRY -> current.copy(poetryIndex = index.coerceIn(0, poems.lastIndex))
                else -> current
            }
        }
    }

    fun stepQuote(tab: MainTab, delta: Int) {
        _uiState.update { current ->
            when (tab) {
                MainTab.QUOTES -> current.copy(quoteIndex = wrapIndex(current.quoteIndex + delta, phrases.size))
                MainTab.REAL_FIGURES -> current.copy(figureIndex = wrapIndex(current.figureIndex + delta, realQuotes.size))
                MainTab.ANIME -> current.copy(animeIndex = wrapIndex(current.animeIndex + delta, animeQuotes.size))
                MainTab.POETRY -> current.copy(poetryIndex = wrapIndex(current.poetryIndex + delta, poems.size))
                else -> current
            }
        }
    }

    fun setFont(font: AppFont) {
        viewModelScope.launch { repository.setFont(font) }
    }

    fun setGlowPalette(palette: GlowPalette) {
        _uiState.update { it.copy(glowPalette = palette) }
        viewModelScope.launch { repository.setGlowPalette(palette) }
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

    fun setAbsenceReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setAbsenceReminderEnabled(enabled)
            if (enabled) {
                AbsenceReminderScheduler.resetAndSchedule(appContext)
            } else {
                AbsenceReminderScheduler.cancel(appContext)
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
            _uiState.update { it.copy(isUnlocked = true, isJournalUnlocked = true) }
        }
    }

    fun disableLock() {
        viewModelScope.launch {
            repository.setLockSettings(enabled = false, rawPin = null, biometricEnabled = false)
            _uiState.update { it.copy(isUnlocked = true, isJournalUnlocked = true) }
        }
    }

    fun setBiometricEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setBiometricEnabled(enabled) }
    }

    fun verifyPin(enteredPin: String): Boolean {
        val storedHash = _uiState.value.pinHash ?: return true
        val ok = ReadingProgressRepository.sha256(enteredPin) == storedHash
        if (ok) {
            _uiState.update { it.copy(isUnlocked = true, isJournalUnlocked = true) }
        }
        return ok
    }

    fun unlockWithBiometric() {
        _uiState.update { it.copy(isUnlocked = true, isJournalUnlocked = true) }
    }

    fun verifyJournalPin(enteredPin: String): Boolean {
        val storedHash = _uiState.value.pinHash ?: return true
        val ok = ReadingProgressRepository.sha256(enteredPin) == storedHash
        if (ok) {
            _uiState.update { it.copy(isJournalUnlocked = true) }
        }
        return ok
    }

    fun unlockJournalWithBiometric() {
        _uiState.update { it.copy(isJournalUnlocked = true) }
    }

    fun exportBackupJson(): String {
        val state = _uiState.value
        val snapshot = StoredAppData(
            lastReadPages = state.lastReadPages,
            favorites = state.favorites,
            journalEntries = state.journalEntries,
            selectedFont = state.selectedFont,
            fontScale = state.fontScale,
            glowPalette = state.glowPalette,
            pagesReadToday = state.pagesReadToday,
            minutesToday = state.minutesToday,
            dailyGoalPages = state.dailyGoalPages,
            weeklyPages = state.weeklyPages,
            dreamsInterpretedCount = state.dreamsInterpretedCount,
            streakDays = state.streakDays,
            readPoemIds = state.readPoemIds,
            settingsOpened = state.settingsOpened,
            unlockedAchievementIds = state.unlockedAchievementIds,
            welcomeCompleted = state.welcomeCompleted,
            notificationsEnabled = state.notificationsEnabled,
            notificationHour = state.notificationHour,
            notificationMinute = state.notificationMinute,
            absenceReminderEnabled = state.absenceReminderEnabled
        )
        return BackupManager.serialize(snapshot)
    }

    suspend fun importBackupJson(rawJson: String): Boolean {
        val parsed = withContext(Dispatchers.Default) {
            BackupManager.parse(rawJson)
        } ?: return false
        repository.restoreFromBackup(parsed)
        if (parsed.notificationsEnabled) {
            DailyNotificationScheduler.schedule(
                appContext,
                parsed.notificationHour,
                parsed.notificationMinute
            )
        } else {
            DailyNotificationScheduler.cancel(appContext)
        }
        if (parsed.absenceReminderEnabled) {
            AbsenceReminderScheduler.resetAndSchedule(appContext)
        } else {
            AbsenceReminderScheduler.cancel(appContext)
        }
        return true
    }

    fun clearAllData() {
        DailyNotificationScheduler.cancel(appContext)
        AbsenceReminderScheduler.cancel(appContext)
        viewModelScope.launch {
            repository.clearAllData()
            _uiState.update {
                it.copy(
                    isUnlocked = true,
                    isJournalUnlocked = true,
                    welcomeCompleted = false,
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
