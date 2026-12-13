package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.LibraryTab
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.GoogleAuthHelper
import com.example.ui.auth.authStateFlow
import com.example.ui.components.LanguageSelectorOverlay
import com.example.ui.components.PersistentMiniPlayerBar
import com.example.ui.screens.CarDriveModeOverlay
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.EarnFreeCoinsScreen
import com.example.ui.screens.FullAudioPlayerModal
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SeriesDetailScreen
import com.example.ui.screens.StoreScreen
import com.example.ui.screens.StreaksScreen
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceHigh
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.DeviceFormFactor
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.LocalAdaptiveMetrics
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PremiumPurple
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.calculateAdaptiveMetrics

object KathaRoutes {
    const val HOME = "home"
    const val DISCOVER = "discover"
    const val LIBRARY = "library"
    const val PROFILE = "profile"
    const val STORE = "store"
    const val SEARCH = "search"
    const val STREAKS = "streaks"
    const val EARN_COINS = "earn_coins"
    const val SERIES_DETAIL = "series/{seriesId}"

    fun seriesDetail(seriesId: String) = "series/$seriesId"
}

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val bottomTabs = listOf(
    BottomNavTab(KathaRoutes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavTab(KathaRoutes.DISCOVER, "Discover", Icons.Filled.Explore, Icons.Outlined.Explore),
    BottomNavTab(KathaRoutes.LIBRARY, "Library", Icons.Filled.LibraryBooks, Icons.Outlined.LibraryBooks),
    BottomNavTab(KathaRoutes.PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person),
    BottomNavTab(KathaRoutes.STORE, "My Store", Icons.Filled.ShoppingBag, Icons.Outlined.ShoppingBag)
)

@Composable
fun KathaApp() {
    val authFlow = remember { Firebase.auth.authStateFlow() }
    val currentUser by authFlow.collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    if (currentUser == null) {
        AuthScreen()
    } else {
        val user = currentUser!!
        key(user.uid) {
            AuthenticatedKathaApp(user = user)
        }
    }
}

@Composable
private fun AuthenticatedKathaApp(user: FirebaseUser) {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val scope = rememberCoroutineScope()
    val viewModel: KathaViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                KathaViewModel(
                    application = application,
                    userId = user.uid,
                    userDisplayName = user.displayName,
                    userEmail = user.email
                )
            }
        }
    )

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: KathaRoutes.HOME

    val allSeries by viewModel.allSeries.collectAsStateWithLifecycle()
    val allProfiles by viewModel.allProfiles.collectAsStateWithLifecycle()
    val activeProfile by viewModel.activeProfile.collectAsStateWithLifecycle()
    val userPrefs by viewModel.userPreferences.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val libraryTab by viewModel.selectedLibraryTab.collectAsStateWithLifecycle()
    val librarySort by viewModel.librarySort.collectAsStateWithLifecycle()
    val streakYearMonth by viewModel.streakYearMonth.collectAsStateWithLifecycle()
    val streakDays by viewModel.streakDays.collectAsStateWithLifecycle()
    val showLanguageModal by viewModel.showLanguageModal.collectAsStateWithLifecycle()
    val showFullPlayer by viewModel.showFullPlayer.collectAsStateWithLifecycle()
    val showCarMode by viewModel.showCarMode.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    fun navigateTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val showMiniPlayer = currentRoute != KathaRoutes.DISCOVER &&
        currentRoute != KathaRoutes.EARN_COINS &&
        playerState.series != null

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val adaptiveMetrics = remember(maxWidth, maxHeight) {
            calculateAdaptiveMetrics(maxWidth, maxHeight)
        }

        CompositionLocalProvider(LocalAdaptiveMetrics provides adaptiveMetrics) {
            Row(modifier = Modifier.fillMaxSize()) {
                // Tablet / Foldable NavigationRail (MEDIUM) or Laptop / Desktop Sidebar (EXPANDED)
                when (adaptiveMetrics.formFactor) {
                    DeviceFormFactor.MEDIUM -> {
                        KathaNavigationRail(
                            currentRoute = currentRoute,
                            onSelectTab = ::navigateTopTab,
                            onOpenCarMode = viewModel::openCarMode
                        )
                        VerticalDivider(color = SubtleBorder, thickness = 1.dp)
                    }
                    DeviceFormFactor.EXPANDED -> {
                        KathaDesktopSidebar(
                            currentRoute = currentRoute,
                            coinBalance = activeProfile?.coinBalance ?: 1,
                            streakDays = activeProfile?.streakDays ?: 565,
                            onSelectTab = ::navigateTopTab,
                            onOpenStreaks = { navController.navigate(KathaRoutes.STREAKS) { launchSingleTop = true } },
                            onOpenCarMode = viewModel::openCarMode
                        )
                        VerticalDivider(color = SubtleBorder, thickness = 1.dp)
                    }
                    DeviceFormFactor.COMPACT -> Unit
                }

                // Main App Pane
                Scaffold(
                    containerColor = ObsidianBg,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    modifier = Modifier.weight(1f),
                    snackbarHost = {
                        SnackbarHost(hostState = snackbarHostState) { data ->
                            Snackbar(
                                snackbarData = data,
                                containerColor = CardSurfaceHigh,
                                contentColor = TextPrimary
                            )
                        }
                    },
                    bottomBar = {
                        Column(modifier = Modifier.background(CinemaSurface)) {
                            if (showMiniPlayer) {
                                PersistentMiniPlayerBar(
                                    playerState = playerState,
                                    onTogglePlay = viewModel::togglePlayPause,
                                    onOpenFullPlayer = viewModel::openFullPlayer,
                                    onOpenCarMode = viewModel::openCarMode,
                                    isWideScreen = adaptiveMetrics.isWideScreen,
                                    modifier = if (adaptiveMetrics.isWideScreen) {
                                        Modifier.navigationBarsPadding()
                                    } else {
                                        Modifier
                                    }
                                )
                            }
                            if (adaptiveMetrics.isCompact) {
                                NavigationBar(
                                    containerColor = CinemaSurface,
                                    tonalElevation = 0.dp
                                ) {
                                    bottomTabs.forEach { tab ->
                                        val isSelected = currentRoute == tab.route
                                        NavigationBarItem(
                                            selected = isSelected,
                                            onClick = { navigateTopTab(tab.route) },
                                            modifier = Modifier.testTag("bottom_nav_${tab.route}"),
                                            icon = {
                                                Icon(
                                                    imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = tab.label,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = Color.White,
                                                selectedTextColor = Color.White,
                                                unselectedIconColor = TextMuted,
                                                unselectedTextColor = TextMuted,
                                                indicatorColor = CrimsonPrimary.copy(alpha = 0.2f)
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = innerPadding.calculateBottomPadding())
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = KathaRoutes.HOME
                        ) {
                            composable(KathaRoutes.HOME) {
                                HomeScreen(
                                    allSeries = allSeries,
                                    activeProfile = activeProfile,
                                    selectedLanguage = userPrefs.selectedLanguage,
                                    onOpenSearch = { navController.navigate(KathaRoutes.SEARCH) { launchSingleTop = true } },
                                    onOpenLanguagePicker = viewModel::openLanguageModal,
                                    onOpenStreaks = { navController.navigate(KathaRoutes.STREAKS) { launchSingleTop = true } },
                                    onOpenStore = { navigateTopTab(KathaRoutes.STORE) },
                                    onOpenDiscover = { navigateTopTab(KathaRoutes.DISCOVER) },
                                    onOpenLibrary = {
                                        viewModel.selectLibraryTab(LibraryTab.HISTORY)
                                        navigateTopTab(KathaRoutes.LIBRARY)
                                    },
                                    onSeriesClick = { s -> navController.navigate(KathaRoutes.seriesDetail(s.id)) { launchSingleTop = true } },
                                    onPlaySeries = { s -> viewModel.playSeries(s, openPlayer = true) },
                                    onToggleMyList = viewModel::toggleMyList
                                )
                            }

                            composable(KathaRoutes.DISCOVER) {
                                DiscoverScreen(
                                    allSeries = allSeries,
                                    isMuted = playerState.isMuted,
                                    onToggleMute = viewModel::toggleMute,
                                    onToggleLike = viewModel::toggleLike,
                                    onToggleMyList = viewModel::toggleMyList,
                                    onPlaySeries = { s -> viewModel.playSeries(s, openPlayer = true) }
                                )
                            }

                            composable(KathaRoutes.LIBRARY) {
                                LibraryScreen(
                                    allSeries = allSeries,
                                    profiles = allProfiles,
                                    activeProfile = activeProfile,
                                    selectedTab = libraryTab,
                                    sortOption = librarySort,
                                    reminderDismissed = userPrefs.reminderDismissed,
                                    onSelectTab = viewModel::selectLibraryTab,
                                    onCycleSort = viewModel::cycleLibrarySort,
                                    onSwitchProfile = viewModel::switchProfile,
                                    onEditProfilesClick = { navigateTopTab(KathaRoutes.PROFILE) },
                                    onDismissReminder = viewModel::dismissReminderBanner,
                                    onSeriesClick = { s -> navController.navigate(KathaRoutes.seriesDetail(s.id)) },
                                    onPlaySeries = { s -> viewModel.playSeries(s, openPlayer = true) },
                                    onToggleMyList = viewModel::toggleMyList,
                                    onToggleDownload = viewModel::toggleSeriesDownload,
                                    onRemoveFromHistory = viewModel::removeFromHistory
                                )
                            }

                            composable(KathaRoutes.PROFILE) {
                                ProfileScreen(
                                    profiles = allProfiles,
                                    activeProfile = activeProfile,
                                    preferences = userPrefs,
                                    userDisplayName = viewModel.userDisplayName,
                                    userEmail = viewModel.userEmail,
                                    onSwitchProfile = viewModel::switchProfile,
                                    onSaveProfile = viewModel::addOrUpdateProfile,
                                    onDeleteProfile = viewModel::deleteProfile,
                                    onOpenLanguagePicker = viewModel::openLanguageModal,
                                    onOpenDownloads = {
                                        viewModel.selectLibraryTab(LibraryTab.DOWNLOADS)
                                        navigateTopTab(KathaRoutes.LIBRARY)
                                    },
                                    onSetAutoPlayNext = viewModel::setAutoPlayNext,
                                    onSetDownloadWifiOnly = viewModel::setDownloadWifiOnly,
                                    onSetAudioQuality = viewModel::setAudioQuality,
                                    onSignOut = {
                                        scope.launch {
                                            GoogleAuthHelper.signOut(context)
                                        }
                                    }
                                )
                            }

                            composable(KathaRoutes.STORE) {
                                StoreScreen(
                                    activeProfile = activeProfile,
                                    transactions = transactions,
                                    adsWatchedToday = userPrefs.adsWatchedToday,
                                    claimedAdMilestone7 = userPrefs.claimedAdMilestone7,
                                    claimedAdMilestone13 = userPrefs.claimedAdMilestone13,
                                    onWatchAdCompleted = viewModel::completeWatchedAd,
                                    onClaimPack = viewModel::claimCoinPack,
                                    onRedeemPromoCode = viewModel::redeemPromoCode,
                                    onOpenEarnFreeCoins = { navController.navigate(KathaRoutes.EARN_COINS) { launchSingleTop = true } },
                                    onShowMessage = viewModel::showMessage
                                )
                            }

                            composable(KathaRoutes.SEARCH) {
                                SearchScreen(
                                    query = searchQuery,
                                    allSeries = allSeries,
                                    onQueryChange = viewModel::updateSearchQuery,
                                    onBack = { navController.popBackStack() },
                                    onSeriesClick = { s -> navController.navigate(KathaRoutes.seriesDetail(s.id)) }
                                )
                            }

                            composable(KathaRoutes.STREAKS) {
                                StreaksScreen(
                                    streakDaysCount = activeProfile?.streakDays ?: 565,
                                    yearMonth = streakYearMonth,
                                    days = streakDays,
                                    onChangeMonth = viewModel::changeStreakMonth,
                                    onClaimToday = viewModel::claimTodayStreak,
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(KathaRoutes.EARN_COINS) {
                                EarnFreeCoinsScreen(
                                    adsWatchedToday = userPrefs.adsWatchedToday,
                                    claimedAdMilestone7 = userPrefs.claimedAdMilestone7,
                                    claimedAdMilestone13 = userPrefs.claimedAdMilestone13,
                                    onWatchAdCompleted = viewModel::completeWatchedAd,
                                    onClaimAdMilestone = viewModel::claimAdMilestone,
                                    onResetDailyAds = viewModel::resetDailyAds,
                                    onEarnCoins = viewModel::rewardQuizCoins,
                                    onShowMessage = viewModel::showMessage,
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(
                                route = KathaRoutes.SERIES_DETAIL,
                                arguments = listOf(navArgument("seriesId") { type = NavType.StringType })
                            ) { entry ->
                                val seriesId = entry.arguments?.getString("seriesId") ?: return@composable
                                val series by viewModel.observeSeries(seriesId).collectAsStateWithLifecycle(initialValue = null)
                                val episodes by viewModel.observeEpisodes(seriesId).collectAsStateWithLifecycle(initialValue = emptyList())
                                SeriesDetailScreen(
                                    series = series,
                                    episodes = episodes,
                                    currentPlayingEpisodeId = playerState.episode?.id,
                                    isPlaying = playerState.isPlaying,
                                    coinBalance = activeProfile?.coinBalance ?: 0,
                                    onBack = { navController.popBackStack() },
                                    onPlaySeries = { s -> viewModel.playSeries(s, openPlayer = true) },
                                    onPlayEpisode = { s, ep -> viewModel.playEpisode(s, ep) },
                                    onToggleMyList = viewModel::toggleMyList,
                                    onToggleSeriesDownload = viewModel::toggleSeriesDownload,
                                    onToggleEpisodeDownload = viewModel::toggleEpisodeDownload,
                                    onToggleEpisodeSaved = viewModel::toggleEpisodeSaved
                                )
                            }
                        }
                    }
                }
            }

            if (showLanguageModal) {
                LanguageSelectorOverlay(
                    selectedLanguage = userPrefs.selectedLanguage,
                    onSelectLanguage = viewModel::selectLanguage,
                    onDismiss = viewModel::closeLanguageModal
                )
            }

            if (showFullPlayer && playerState.series != null && playerState.episode != null) {
                FullAudioPlayerModal(
                    playerState = playerState,
                    onDismiss = viewModel::closeFullPlayer,
                    onOpenCarMode = viewModel::openCarMode,
                    onTogglePlay = viewModel::togglePlayPause,
                    onSeekTo = viewModel::seekTo,
                    onSeekBy = viewModel::seekBy,
                    onPrevious = viewModel::playPreviousEpisode,
                    onNext = viewModel::playNextEpisode,
                    onSpeedChange = viewModel::setPlaybackSpeed,
                    onSleepTimerChange = viewModel::setSleepTimer,
                    onToggleMute = viewModel::toggleMute
                )
            }

            if (showCarMode && playerState.series != null && playerState.episode != null) {
                Dialog(
                    onDismissRequest = viewModel::closeCarMode,
                    properties = DialogProperties(usePlatformDefaultWidth = false)
                ) {
                    CarDriveModeOverlay(
                        playerState = playerState,
                        isLandscape = adaptiveMetrics.isLandscape,
                        onTogglePlay = viewModel::togglePlayPause,
                        onSeekBy = viewModel::seekBy,
                        onPrevious = viewModel::playPreviousEpisode,
                        onNext = viewModel::playNextEpisode,
                        onExitCarMode = viewModel::closeCarMode
                    )
                }
            }
        }
    }
}

@Composable
private fun KathaNavigationRail(
    currentRoute: String,
    onSelectTab: (String) -> Unit,
    onOpenCarMode: () -> Unit
) {
    NavigationRail(
        containerColor = CinemaSurface,
        modifier = Modifier
            .fillMaxHeight()
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("tablet_navigation_rail"),
        header = {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(CrimsonPrimary, PremiumPurple)))
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "KathaFM",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        bottomTabs.forEach { tab ->
            val isSelected = currentRoute == tab.route
            NavigationRailItem(
                selected = isSelected,
                onClick = { onSelectTab(tab.route) },
                icon = {
                    Icon(
                        imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label
                    )
                },
                label = {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = Color.White,
                    selectedTextColor = Color.White,
                    unselectedIconColor = TextMuted,
                    unselectedTextColor = TextMuted,
                    indicatorColor = CrimsonPrimary.copy(alpha = 0.24f)
                )
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        IconButton(
            onClick = onOpenCarMode,
            modifier = Modifier
                .padding(bottom = 12.dp)
                .size(48.dp)
                .testTag("rail_car_mode_button")
        ) {
            Icon(
                imageVector = Icons.Default.DirectionsCar,
                contentDescription = "Car Drive Mode",
                tint = Color(0xFF38BDF8)
            )
        }
    }
}

@Composable
private fun KathaDesktopSidebar(
    currentRoute: String,
    coinBalance: Int,
    streakDays: Int,
    onSelectTab: (String) -> Unit,
    onOpenStreaks: () -> Unit,
    onOpenCarMode: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(224.dp)
            .fillMaxHeight()
            .background(CinemaSurface)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 16.dp)
            .testTag("desktop_navigation_sidebar")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(CrimsonPrimary, PremiumPurple)))
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "KathaFM",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "KathaFM",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = Color.White
                )
                Text(
                    text = "PREMIUM",
                    style = MaterialTheme.typography.labelSmall,
                    color = CoinGold,
                    letterSpacing = 1.2.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        bottomTabs.forEach { tab ->
            val isSelected = currentRoute == tab.route
            Surface(
                color = if (isSelected) CrimsonPrimary.copy(alpha = 0.22f) else Color.Transparent,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .clickable { onSelectTab(tab.route) }
                    .testTag("sidebar_nav_${tab.route}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                ) {
                    Icon(
                        imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label,
                        tint = if (isSelected) Color.White else TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (isSelected) Color.White else TextSecondary,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))
        HorizontalDivider(color = SubtleBorder)
        Spacer(modifier = Modifier.height(12.dp))

        // Quick Stats & Car Mode Pill
        Surface(
            color = CardSurface,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenStreaks)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = FlameOrange, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("$streakDays", color = Color.White, style = MaterialTheme.typography.labelLarge)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = CoinGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("$coinBalance", color = CoinGold, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            color = CardSurfaceHigh,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenCarMode)
                .testTag("sidebar_car_mode_button")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(vertical = 10.dp)
            ) {
                Icon(Icons.Default.DirectionsCar, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Car Drive Mode", color = Color.White, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
