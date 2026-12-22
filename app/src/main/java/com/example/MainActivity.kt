// MainActivity — المرحلة الثالثة (شاشة الترحيب الأولى + انتقالات خفيفة + كل الشاشات الجديدة) — همس الظلال
package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.content.BookCatalog
import com.example.data.content.animeQuotes
import com.example.data.content.phrases
import com.example.data.content.poems
import com.example.data.content.realQuotes
import com.example.data.content.shadowCards
import com.example.data.model.FavoriteType
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.WhisperBottomBar
import com.example.ui.screens.AchievementUnlockedDialog
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.DailyCardScreen
import com.example.ui.screens.DreamInterpreterScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JournalScreen
import com.example.ui.screens.JourneyMapScreen
import com.example.ui.screens.LockScreen
import com.example.ui.screens.PoetryScreen
import com.example.ui.screens.QuoteShowcaseScreen
import com.example.ui.screens.ReaderScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.VoidNight
import com.example.ui.theme.WhisperOfShadowsTheme
import com.example.ui.viewmodel.AppDestination
import com.example.ui.viewmodel.MainTab
import com.example.ui.viewmodel.WhisperViewModel

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            WhisperOfShadowsRoot()
        }
    }
}

@Composable
fun WhisperOfShadowsRoot(
    viewModel: WhisperViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    WhisperOfShadowsTheme(
        appFont = uiState.selectedFont,
        glowPalette = uiState.glowPalette
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = VoidNight
        ) {
            when {
                !uiState.isLoaded -> {
                    Box(modifier = Modifier.fillMaxSize()) {
                        CosmicBackdrop(showHeroMist = true)
                    }
                }
                !uiState.welcomeCompleted -> {
                    WelcomeScreen(
                        onStartJourney = viewModel::completeWelcome
                    )
                }
                uiState.lockEnabled && !uiState.isUnlocked -> {
                    LockScreen(
                        biometricEnabled = uiState.biometricEnabled,
                        onVerifyPin = viewModel::verifyPin,
                        onBiometricSuccess = viewModel::unlockWithBiometric
                    )
                }
                else -> {
                    WhisperOfShadowsApp(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
private fun WhisperOfShadowsApp(
    viewModel: WhisperViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomBarReservedHeight = navBarBottom + 86.dp

    val completedBooksCount = uiState.completedBooksCount
    val totalPagesRead = uiState.totalPagesReadCount
    val unlockedAchievementsCount by remember(uiState.achievements) {
        derivedStateOf { uiState.achievements.count { it.isUnlocked } }
    }

    LaunchedEffect(uiState.currentDestination, uiState.selectedTab, uiState.poetryIndex) {
        if (uiState.currentDestination is AppDestination.MainTabs && uiState.selectedTab == MainTab.POETRY) {
            val safeIdx = uiState.poetryIndex.coerceIn(0, (poems.size - 1).coerceAtLeast(0))
            poems.getOrNull(safeIdx)?.let { viewModel.markPoemRead(it.id) }
        }
    }

    AnimatedContent(
        targetState = uiState.currentDestination,
        transitionSpec = {
            (fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 20 }) togetherWith
                (fadeOut(tween(160)) + slideOutHorizontally(tween(160)) { -it / 20 })
        },
        label = "app_destination",
        modifier = Modifier.fillMaxSize()
    ) { destination ->
        when (destination) {
            is AppDestination.MainTabs -> {
                BackHandler(enabled = uiState.selectedTab != MainTab.BOOKS) {
                    viewModel.selectTab(MainTab.BOOKS)
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    CosmicBackdrop(showHeroMist = uiState.selectedTab == MainTab.BOOKS)

                    AnimatedContent(
                        targetState = uiState.selectedTab,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(180)) togetherWith
                                fadeOut(animationSpec = tween(120))
                        },
                        label = "main_tab_content",
                        modifier = Modifier.fillMaxSize()
                    ) { tab ->
                        when (tab) {
                            MainTab.BOOKS -> {
                                HomeScreen(
                                    books = uiState.books,
                                    lastReadPages = uiState.lastReadPages,
                                    dailyQuote = uiState.dailyQuote,
                                    pagesReadToday = uiState.pagesReadToday,
                                    dailyGoalPages = uiState.dailyGoalPages,
                                    minutesToday = uiState.minutesToday,
                                    randomPopupQuote = uiState.randomPopupQuote,
                                    favoriteIds = uiState.favoriteIds,
                                    selectedFont = uiState.selectedFont,
                                    onNextDailyQuote = viewModel::nextDailyQuote,
                                    onOpenRandomPopupQuote = viewModel::showRandomPopupQuote,
                                    onDismissRandomPopupQuote = viewModel::dismissRandomPopupQuote,
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onBookClick = { bookId -> viewModel.openBook(bookId) },
                                    onOpenSearch = { viewModel.openSearch() },
                                    onOpenDailyCard = { viewModel.selectTab(MainTab.DAILY_CARD) },
                                    onOpenJournal = viewModel::openJournal,
                                    onOpenJourneyMap = viewModel::openJourneyMap,
                                    onOpenAchievements = viewModel::openAchievements,
                                    onOpenDreamInterpreter = viewModel::openDreamInterpreter,
                                    onOpenSettings = viewModel::openSettings,
                                    topPadding = statusBarTop,
                                    bottomPadding = bottomBarReservedHeight
                                )
                            }

                            MainTab.DAILY_CARD -> {
                                DailyCardScreen(
                                    card = uiState.currentShadowCard,
                                    totalCards = shadowCards.size,
                                    isTodayCard = uiState.isTodayShadowCard,
                                    selectedFont = uiState.selectedFont,
                                    fontScale = uiState.fontScale,
                                    onAnotherCard = viewModel::showRandomShadowCard,
                                    onBackToToday = viewModel::showTodayShadowCard,
                                    topPadding = statusBarTop,
                                    bottomPadding = bottomBarReservedHeight
                                )
                            }

                            MainTab.QUOTES -> {
                                QuoteShowcaseScreen(
                                    title = stringResource(R.string.quotes_title),
                                    subtitle = stringResource(R.string.quotes_subtitle),
                                    quotes = phrases,
                                    favoriteType = FavoriteType.QUOTE,
                                    favoriteIds = uiState.favoriteIds,
                                    selectedFont = uiState.selectedFont,
                                    fontScale = uiState.fontScale,
                                    currentIndex = uiState.quoteIndex,
                                    randomButtonLabel = stringResource(R.string.btn_new_phrase),
                                    onRandomClick = { viewModel.randomizeTab(MainTab.QUOTES) },
                                    onPreviousClick = { viewModel.stepQuote(MainTab.QUOTES, -1) },
                                    onNextClick = { viewModel.stepQuote(MainTab.QUOTES, 1) },
                                    onSelectIndex = { viewModel.selectQuoteIndex(MainTab.QUOTES, it) },
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    topPadding = statusBarTop,
                                    bottomPadding = bottomBarReservedHeight,
                                    screenTagPrefix = "quotes"
                                )
                            }

                            MainTab.REAL_FIGURES -> {
                                QuoteShowcaseScreen(
                                    title = stringResource(R.string.figures_title),
                                    subtitle = stringResource(R.string.figures_subtitle),
                                    quotes = realQuotes,
                                    favoriteType = FavoriteType.REAL_FIGURE,
                                    favoriteIds = uiState.favoriteIds,
                                    selectedFont = uiState.selectedFont,
                                    fontScale = uiState.fontScale,
                                    currentIndex = uiState.figureIndex,
                                    randomButtonLabel = stringResource(R.string.btn_new_quote),
                                    onRandomClick = { viewModel.randomizeTab(MainTab.REAL_FIGURES) },
                                    onPreviousClick = { viewModel.stepQuote(MainTab.REAL_FIGURES, -1) },
                                    onNextClick = { viewModel.stepQuote(MainTab.REAL_FIGURES, 1) },
                                    onSelectIndex = { viewModel.selectQuoteIndex(MainTab.REAL_FIGURES, it) },
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    topPadding = statusBarTop,
                                    bottomPadding = bottomBarReservedHeight,
                                    screenTagPrefix = "figures"
                                )
                            }

                            MainTab.ANIME -> {
                                QuoteShowcaseScreen(
                                    title = stringResource(R.string.anime_title),
                                    subtitle = stringResource(R.string.anime_subtitle),
                                    quotes = animeQuotes,
                                    favoriteType = FavoriteType.ANIME,
                                    favoriteIds = uiState.favoriteIds,
                                    selectedFont = uiState.selectedFont,
                                    fontScale = uiState.fontScale,
                                    currentIndex = uiState.animeIndex,
                                    randomButtonLabel = stringResource(R.string.btn_new_quote),
                                    onRandomClick = { viewModel.randomizeTab(MainTab.ANIME) },
                                    onPreviousClick = { viewModel.stepQuote(MainTab.ANIME, -1) },
                                    onNextClick = { viewModel.stepQuote(MainTab.ANIME, 1) },
                                    onSelectIndex = { viewModel.selectQuoteIndex(MainTab.ANIME, it) },
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    topPadding = statusBarTop,
                                    bottomPadding = bottomBarReservedHeight,
                                    screenTagPrefix = "anime"
                                )
                            }

                            MainTab.POETRY -> {
                                PoetryScreen(
                                    poems = poems,
                                    favoriteIds = uiState.favoriteIds,
                                    selectedFont = uiState.selectedFont,
                                    fontScale = uiState.fontScale,
                                    currentIndex = uiState.poetryIndex,
                                    onRandomClick = { viewModel.randomizeTab(MainTab.POETRY) },
                                    onPreviousClick = { viewModel.stepQuote(MainTab.POETRY, -1) },
                                    onNextClick = { viewModel.stepQuote(MainTab.POETRY, 1) },
                                    onSelectIndex = { viewModel.selectQuoteIndex(MainTab.POETRY, it) },
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    topPadding = statusBarTop,
                                    bottomPadding = bottomBarReservedHeight
                                )
                            }

                            MainTab.FAVORITES -> {
                                FavoritesScreen(
                                    favorites = uiState.favorites,
                                    selectedFont = uiState.selectedFont,
                                    fontScale = uiState.fontScale,
                                    onRemove = viewModel::removeFavorite,
                                    topPadding = statusBarTop,
                                    bottomPadding = bottomBarReservedHeight
                                )
                            }
                        }
                    }

                    WhisperBottomBar(
                        selectedTab = uiState.selectedTab,
                        onTabSelected = viewModel::selectTab,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }

            is AppDestination.Reader -> {
                val book = BookCatalog.getBook(destination.bookId)
                val savedPage = destination.initialPageOverride ?: (uiState.lastReadPages[destination.bookId] ?: 0)
                ReaderScreen(
                    book = book,
                    initialPageIndex = savedPage,
                    favoriteIds = uiState.favoriteIds,
                    selectedFont = uiState.selectedFont,
                    fontScale = uiState.fontScale,
                    onAdjustFontScale = viewModel::adjustFontScale,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onPageChanged = { pageIndex ->
                        viewModel.savePage(destination.bookId, pageIndex)
                    },
                    onBack = viewModel::navigateHome
                )
            }

            is AppDestination.JourneyMap -> {
                JourneyMapScreen(
                    books = uiState.books,
                    lastReadPages = uiState.lastReadPages,
                    onBookClick = { bookId -> viewModel.openBook(bookId) },
                    onBack = viewModel::navigateHome
                )
            }

            is AppDestination.DreamInterpreter -> {
                DreamInterpreterScreen(
                    favoriteIds = uiState.favoriteIds,
                    selectedFont = uiState.selectedFont,
                    fontScale = uiState.fontScale,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onDreamInterpreted = viewModel::recordDreamInterpreted,
                    onBack = viewModel::navigateHome
                )
            }

            is AppDestination.Journal -> {
                val lockRequired = uiState.lockEnabled && uiState.pinHash != null && !uiState.isJournalUnlocked
                JournalScreen(
                    entries = uiState.journalEntries,
                    fontScale = uiState.fontScale,
                    lockRequired = lockRequired,
                    biometricEnabled = uiState.biometricEnabled,
                    onVerifyPin = viewModel::verifyJournalPin,
                    onBiometricSuccess = viewModel::unlockJournalWithBiometric,
                    onSaveEntry = viewModel::saveJournalEntry,
                    onDeleteEntry = viewModel::deleteJournalEntry,
                    onBack = viewModel::navigateHome
                )
            }

            is AppDestination.Search -> {
                SearchScreen(
                    initialQuery = destination.initialQuery,
                    onOpenBookPage = { bookId, pageIndex ->
                        viewModel.openBook(bookId, pageIndex)
                    },
                    onOpenQuoteItem = { tab, index ->
                        viewModel.selectQuoteIndex(tab, index)
                        viewModel.selectTab(tab)
                    },
                    onOpenDreamInterpreter = viewModel::openDreamInterpreter,
                    onBack = viewModel::navigateHome
                )
            }

            is AppDestination.Achievements -> {
                AchievementsScreen(
                    achievements = uiState.achievements,
                    onBack = viewModel::navigateHome
                )
            }

            is AppDestination.Settings -> {
                SettingsScreen(
                    selectedFont = uiState.selectedFont,
                    fontScale = uiState.fontScale,
                    selectedPalette = uiState.glowPalette,
                    unlockedAchievementsCount = unlockedAchievementsCount,
                    totalAchievementsCount = uiState.achievements.size,
                    dailyGoalPages = uiState.dailyGoalPages,
                    weeklyPages = uiState.weeklyPages,
                    notificationsEnabled = uiState.notificationsEnabled,
                    notificationHour = uiState.notificationHour,
                    notificationMinute = uiState.notificationMinute,
                    absenceReminderEnabled = uiState.absenceReminderEnabled,
                    lockEnabled = uiState.lockEnabled,
                    biometricEnabled = uiState.biometricEnabled,
                    completedBooksCount = completedBooksCount,
                    totalBooksCount = uiState.books.size,
                    totalPagesRead = totalPagesRead,
                    savedFavoritesCount = uiState.favorites.size,
                    dreamsInterpretedCount = uiState.dreamsInterpretedCount,
                    streakDays = uiState.streakDays,
                    onSelectFont = viewModel::setFont,
                    onAdjustFontScale = viewModel::adjustFontScale,
                    onSelectPalette = viewModel::setGlowPalette,
                    onOpenAchievements = viewModel::openAchievements,
                    onSelectDailyGoal = viewModel::setDailyGoalPages,
                    onSetNotificationEnabled = viewModel::setNotificationEnabled,
                    onSetNotificationTime = viewModel::setNotificationTime,
                    onSetAbsenceReminderEnabled = viewModel::setAbsenceReminderEnabled,
                    onShowWelcomeAgain = viewModel::showWelcomeAgain,
                    onEnableLockWithPin = viewModel::enableLockWithPin,
                    onDisableLock = viewModel::disableLock,
                    onSetBiometricEnabled = viewModel::setBiometricEnabled,
                    onExportBackupJson = viewModel::exportBackupJson,
                    onImportBackupJson = viewModel::importBackupJson,
                    onClearAllData = viewModel::clearAllData,
                    onBack = viewModel::navigateHome
                )
            }
        }
    }

    uiState.activeAchievementPopup?.let { achievement ->
        AchievementUnlockedDialog(
            achievement = achievement,
            onDismiss = viewModel::dismissAchievementPopup
        )
    }
}
