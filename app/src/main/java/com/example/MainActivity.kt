package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.content.BookCatalog
import com.example.data.content.allAnimeQuotes
import com.example.data.content.arabicQuotes
import com.example.data.content.realFiguresQuotes
import com.example.data.model.FavoriteType
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.WhisperBottomBar
import com.example.ui.screens.DreamInterpreterScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JourneyMapScreen
import com.example.ui.screens.LockScreen
import com.example.ui.screens.QuoteShowcaseScreen
import com.example.ui.screens.ReaderScreen
import com.example.ui.screens.SettingsScreen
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

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun WhisperOfShadowsRoot(
    viewModel: WhisperViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    WhisperOfShadowsTheme(appFont = uiState.selectedFont) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = VoidNight
        ) {
            if (uiState.isLoaded && uiState.lockEnabled && !uiState.isUnlocked) {
                LockScreen(
                    biometricEnabled = uiState.biometricEnabled,
                    onVerifyPin = viewModel::verifyPin,
                    onBiometricSuccess = viewModel::unlockWithBiometric
                )
            } else {
                WhisperOfShadowsApp(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun WhisperOfShadowsApp(
    viewModel: WhisperViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomBarReservedHeight = navBarBottom + 86.dp

    SharedTransitionLayout(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = uiState.currentDestination,
            transitionSpec = {
                (fadeIn(tween(340)) + slideInHorizontally(tween(340)) { it / 16 }) togetherWith
                    (fadeOut(tween(240)) + slideOutHorizontally(tween(240)) { -it / 16 })
            },
            label = "app_destination"
        ) { destination ->
            val destinationVisibilityScope = this@AnimatedContent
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
                                fadeIn(animationSpec = tween(260)) togetherWith
                                    fadeOut(animationSpec = tween(180))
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
                                        minutesToday = uiState.minutesToday,
                                        onNextDailyQuote = viewModel::nextDailyQuote,
                                        onBookClick = viewModel::openBook,
                                        onOpenJourneyMap = viewModel::openJourneyMap,
                                        onOpenDreamInterpreter = viewModel::openDreamInterpreter,
                                        onOpenSettings = viewModel::openSettings,
                                        sharedTransitionScope = this@SharedTransitionLayout,
                                        animatedVisibilityScope = destinationVisibilityScope,
                                        topPadding = statusBarTop,
                                        bottomPadding = bottomBarReservedHeight
                                    )
                                }

                                MainTab.QUOTES -> {
                                    QuoteShowcaseScreen(
                                        title = stringResource(R.string.quotes_title),
                                        subtitle = stringResource(R.string.quotes_subtitle),
                                        quotes = arabicQuotes,
                                        favoriteType = FavoriteType.QUOTE,
                                        favoriteIds = uiState.favoriteIds,
                                        selectedFont = uiState.selectedFont,
                                        fontScale = uiState.fontScale,
                                        currentIndex = uiState.quoteIndex,
                                        randomButtonLabel = stringResource(R.string.btn_new_phrase),
                                        onRandomClick = { viewModel.randomizeTab(MainTab.QUOTES) },
                                        onPreviousClick = { viewModel.stepQuote(MainTab.QUOTES, -1) },
                                        onNextClick = { viewModel.stepQuote(MainTab.QUOTES, 1) },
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
                                        quotes = realFiguresQuotes,
                                        favoriteType = FavoriteType.REAL_FIGURE,
                                        favoriteIds = uiState.favoriteIds,
                                        selectedFont = uiState.selectedFont,
                                        fontScale = uiState.fontScale,
                                        currentIndex = uiState.figureIndex,
                                        randomButtonLabel = stringResource(R.string.btn_new_quote),
                                        onRandomClick = { viewModel.randomizeTab(MainTab.REAL_FIGURES) },
                                        onPreviousClick = { viewModel.stepQuote(MainTab.REAL_FIGURES, -1) },
                                        onNextClick = { viewModel.stepQuote(MainTab.REAL_FIGURES, 1) },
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
                                        quotes = allAnimeQuotes,
                                        favoriteType = FavoriteType.ANIME,
                                        favoriteIds = uiState.favoriteIds,
                                        selectedFont = uiState.selectedFont,
                                        fontScale = uiState.fontScale,
                                        currentIndex = uiState.animeIndex,
                                        randomButtonLabel = stringResource(R.string.btn_new_quote),
                                        onRandomClick = { viewModel.randomizeTab(MainTab.ANIME) },
                                        onPreviousClick = { viewModel.stepQuote(MainTab.ANIME, -1) },
                                        onNextClick = { viewModel.stepQuote(MainTab.ANIME, 1) },
                                        onToggleFavorite = viewModel::toggleFavorite,
                                        topPadding = statusBarTop,
                                        bottomPadding = bottomBarReservedHeight,
                                        screenTagPrefix = "anime"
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
                    val savedPage = uiState.lastReadPages[destination.bookId] ?: 0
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
                        onBack = viewModel::navigateHome,
                        sharedTransitionScope = this@SharedTransitionLayout,
                        animatedVisibilityScope = destinationVisibilityScope
                    )
                }

                is AppDestination.JourneyMap -> {
                    JourneyMapScreen(
                        books = uiState.books,
                        lastReadPages = uiState.lastReadPages,
                        onBookClick = viewModel::openBook,
                        onBack = viewModel::navigateHome
                    )
                }

                is AppDestination.DreamInterpreter -> {
                    DreamInterpreterScreen(
                        favoriteIds = uiState.favoriteIds,
                        selectedFont = uiState.selectedFont,
                        fontScale = uiState.fontScale,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onBack = viewModel::navigateHome
                    )
                }

                is AppDestination.Settings -> {
                    SettingsScreen(
                        selectedFont = uiState.selectedFont,
                        fontScale = uiState.fontScale,
                        notificationsEnabled = uiState.notificationsEnabled,
                        notificationHour = uiState.notificationHour,
                        notificationMinute = uiState.notificationMinute,
                        lockEnabled = uiState.lockEnabled,
                        biometricEnabled = uiState.biometricEnabled,
                        onSelectFont = viewModel::setFont,
                        onAdjustFontScale = viewModel::adjustFontScale,
                        onSetNotificationEnabled = viewModel::setNotificationEnabled,
                        onSetNotificationTime = viewModel::setNotificationTime,
                        onEnableLockWithPin = viewModel::enableLockWithPin,
                        onDisableLock = viewModel::disableLock,
                        onSetBiometricEnabled = viewModel::setBiometricEnabled,
                        onClearAllData = viewModel::clearAllData,
                        onBack = viewModel::navigateHome
                    )
                }
            }
        }
    }
}
