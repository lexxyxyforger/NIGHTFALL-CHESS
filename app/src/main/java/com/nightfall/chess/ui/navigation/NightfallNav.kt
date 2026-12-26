package com.nightfall.chess.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nightfall.chess.ui.screens.events.EventsScreen
import com.nightfall.chess.ui.screens.ranked.MatchmakingScreen
import com.nightfall.chess.ui.screens.ranked.RankedHubScreen
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nightfall.chess.core.rating.TimeControlPreset
import com.nightfall.chess.core.update.UpdateChecker
import com.nightfall.chess.engine.BotCatalog
import com.nightfall.chess.ui.MatchLaunchConfig
import com.nightfall.chess.ui.NightfallViewModel
import com.nightfall.chess.ui.screens.analysis.AnalysisDashboardScreen
import com.nightfall.chess.ui.screens.analysis.GameReviewScreen
import com.nightfall.chess.ui.screens.customization.CustomizationCenterScreen
import com.nightfall.chess.ui.screens.customization.ExperienceCenterScreen
import com.nightfall.chess.ui.screens.history.GameHistoryScreen
import com.nightfall.chess.ui.screens.history.PgnManagerScreen
import com.nightfall.chess.ui.screens.home.HomeDashboardScreen
import com.nightfall.chess.ui.screens.learn.LearnHubScreen
import com.nightfall.chess.ui.screens.learn.LessonsScreen
import com.nightfall.chess.ui.screens.learn.MasterGamesScreen
import com.nightfall.chess.ui.screens.play.LiveGameScreen
import com.nightfall.chess.ui.screens.play.PlayHubScreen
import com.nightfall.chess.ui.screens.profile.AchievementsScreen
import com.nightfall.chess.ui.screens.profile.FullStatisticsDashboardScreen
import com.nightfall.chess.ui.screens.profile.LocalLeaderboardScreen
import com.nightfall.chess.ui.screens.profile.ProfileScreen
import com.nightfall.chess.ui.screens.puzzles.PuzzleDashboardScreen
import com.nightfall.chess.ui.screens.puzzles.PuzzleMode
import com.nightfall.chess.ui.screens.puzzles.SoloChessScreen
import com.nightfall.chess.ui.screens.settings.AboutLicensesScreen
import com.nightfall.chess.ui.screens.settings.SettingsCategoryScreen
import com.nightfall.chess.ui.screens.settings.SettingsScreen
import com.nightfall.chess.core.settings.SettingsCategoryId
import com.nightfall.chess.ui.screens.events.ChessPassScreen
import com.nightfall.chess.ui.screens.events.EventDetailScreen
import com.nightfall.chess.ui.screens.events.EventLeaderboardScreen
import com.nightfall.chess.ui.screens.events.RewardsInventoryScreen
import com.nightfall.chess.ui.screens.splash.OnboardingScreen
import com.nightfall.chess.ui.screens.splash.SplashScreen
import com.nightfall.chess.ui.screens.tournaments.TournamentScreen
import com.nightfall.chess.ui.screens.train.CoordinateReflexScreen
import com.nightfall.chess.ui.screens.train.TrainHubScreen
import com.nightfall.chess.ui.screens.training.EndgameTrainerScreen
import com.nightfall.chess.ui.screens.training.OpeningExplorerScreen
import com.nightfall.chess.ui.screens.update.UpdateAvailableAlertDialog
import com.nightfall.chess.ui.screens.update.UpdateCenterScreen
import com.nightfall.chess.ui.screens.update.UpdateCompactBanner
import com.nightfall.chess.ui.screens.watch.CommunityScreen
import com.nightfall.chess.ui.screens.watch.WatchScreen
import com.nightfall.chess.ui.theme.NfColors
import com.nightfall.chess.ui.theme.NightfallEmblem
import com.nightfall.chess.ui.theme.nfBody
import com.nightfall.chess.ui.theme.nfDisplay
import com.nightfall.chess.ui.theme.nightfallBackground
import kotlinx.coroutines.launch

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val PLAY = "play"
    const val RANKED = "ranked"
    const val EVENTS = "events"
    const val MATCHMAKING = "matchmaking"
    const val EVENT_DETAIL = "event_detail/{eventId}"
    const val CHESS_PASS = "chess_pass"
    const val REWARDS = "rewards"
    const val EVENT_LEADERBOARD = "event_leaderboard"
    const val PUZZLES = "puzzles"
    const val LEARN = "learn"
    const val PROFILE = "profile"

    const val TRAIN = "train"
    const val COORDINATE_REFLEX = "coordinate_reflex"
    const val SOLO_CHESS = "solo_chess"
    const val WATCH = "watch"
    const val COMMUNITY = "community"
    const val CUSTOMIZATION = "customization"
    const val EXPERIENCE_CENTER = "experience_center"

    const val LIVE_GAME = "live_game"
    const val DAILY_PUZZLE = "daily_puzzle"
    const val ANALYSIS = "analysis"
    const val GAME_REVIEW = "game_review/{gameId}"
    const val LESSONS = "lessons"
    const val OPENINGS = "openings"
    const val ENDGAMES = "endgames"
    const val MASTER_GAMES = "master_games"
    const val TOURNAMENTS = "tournaments"
    const val STATS = "stats"
    const val ACHIEVEMENTS = "achievements"
    const val LEADERBOARD = "leaderboard"
    const val HISTORY = "history"
    const val PGN_MANAGER = "pgn_manager"
    const val SETTINGS = "settings"
    const val SETTINGS_CATEGORY = "settings_category/{categoryId}"
    const val ABOUT = "about"
    const val UPDATE_CENTER = "update_center"

    fun gameReview(id: String) = "game_review/$id"
    fun settingsCategory(categoryId: String) = "settings_category/$categoryId"
    fun eventDetail(eventId: String) = "event_detail/$eventId"
}

private data class NavEntry(
    val route: String,
    val label: String,
    val icon: ImageVector,
)

private val bottomTabs =
    listOf(
        NavEntry(Routes.HOME, "Home", Icons.Rounded.Home),
        NavEntry(Routes.PLAY, "Play", Icons.Rounded.SportsEsports),
        NavEntry(Routes.RANKED, "Ranked", Icons.Rounded.EmojiEvents),
        NavEntry(Routes.EVENTS, "Events", Icons.Rounded.Celebration),
        NavEntry(Routes.PROFILE, "Profile", Icons.Rounded.Person),
    )

private val drawerEntries =
    listOf(
        NavEntry(Routes.HOME, "Home Dashboard", Icons.Rounded.Home),
        NavEntry(Routes.PLAY, "Play Chess & Anime Bots", Icons.Rounded.SportsEsports),
        NavEntry(Routes.RANKED, "Ranked Arena & Daily", Icons.Rounded.EmojiEvents),
        NavEntry(Routes.EVENTS, "Events (Phantom Ascension)", Icons.Rounded.Celebration),
        NavEntry(Routes.CHESS_PASS, "Nightfall Chess Pass (100T)", Icons.Rounded.MilitaryTech),
        NavEntry(Routes.REWARDS, "Rewards Vault & Inventory", Icons.Rounded.EmojiEvents),
        NavEntry(Routes.EVENT_LEADERBOARD, "Event Leaderboard", Icons.Rounded.Leaderboard),
        NavEntry(Routes.LEADERBOARD, "Offline Leaderboard", Icons.Rounded.Leaderboard),
        NavEntry(Routes.PUZZLES, "Puzzles & Tactics", Icons.Rounded.Extension),
        NavEntry(Routes.LEARN, "Learn Courses", Icons.Rounded.School),
        NavEntry(Routes.TRAIN, "Train Studio", Icons.Rounded.Psychology),
        NavEntry(Routes.WATCH, "Watch & Replays", Icons.Rounded.PlayCircle),
        NavEntry(Routes.COMMUNITY, "Community & Bots", Icons.Rounded.Groups),
        NavEntry(Routes.PROFILE, "Player Profile", Icons.Rounded.Person),
        NavEntry(Routes.STATS, "Statistics (12 Charts)", Icons.Rounded.AutoGraph),
        NavEntry(Routes.HISTORY, "Game History & PGN", Icons.Rounded.History),
        NavEntry(Routes.ACHIEVEMENTS, "Achievements", Icons.Rounded.MilitaryTech),
        NavEntry(Routes.TOURNAMENTS, "Local Tournaments", Icons.Rounded.EmojiEvents),
        NavEntry(Routes.CUSTOMIZATION, "Customization & Emojis", Icons.Rounded.Palette),
        NavEntry(Routes.EXPERIENCE_CENTER, "Experience Presets", Icons.Rounded.EmojiEvents),
        NavEntry(Routes.UPDATE_CENTER, "Update Center", Icons.Rounded.SystemUpdate),
        NavEntry(Routes.SETTINGS, "Settings", Icons.Rounded.Settings),
    )

@Composable
fun NightfallNavHost(
    vm: NightfallViewModel,
    incomingPgn: String?,
    onClearIncomingPgn: () -> Unit,
    openUpdateCenter: Boolean = false,
    onClearOpenUpdateCenter: () -> Unit = {},
) {
    val nav = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val settings by vm.settings.collectAsState()
    val profile by vm.profile.collectAsState()
    val allProfiles by vm.allProfiles.collectAsState()
    val games by vm.games.collectAsState()
    val ratingHistory by vm.ratingHistory.collectAsState()
    val rankHistory by vm.rankHistory.collectAsState()
    val puzzleAttempts by vm.puzzleAttempts.collectAsState()
    val missedPuzzles by vm.missedPuzzles.collectAsState()
    val customPuzzles by vm.customPuzzles.collectAsState()
    val achievements by vm.achievements.collectAsState()
    val endgameCompletions by vm.endgameCompletions.collectAsState()
    val lessonCompletions by vm.lessonCompletions.collectAsState()
    val tournaments by vm.tournaments.collectAsState()
    val activeMatch by vm.activeMatch.collectAsState()
    val updateState by vm.updateState.collectAsState()

    LaunchedEffect(openUpdateCenter) {
        if (openUpdateCenter) {
            onClearOpenUpdateCenter()
            nav.navigate(Routes.UPDATE_CENTER) { launchSingleTop = true }
        }
    }

    LaunchedEffect(settings.customBotsJson) {
        if (settings.customBotsJson.isNotBlank()) {
            BotCatalog.importLocalBots(BotCatalog.parseImportedBotsJson(settings.customBotsJson))
        }
    }

    LaunchedEffect(Unit) {
        vm.toast.collect { msg -> snackbarHostState.showSnackbar(msg) }
    }

    LaunchedEffect(incomingPgn) {
        val raw = incomingPgn?.takeIf { it.isNotBlank() } ?: return@LaunchedEffect
        onClearIncomingPgn()
        vm.repo.importPgnGames(raw).onSuccess { list ->
            list.firstOrNull()?.let { nav.navigate(Routes.gameReview(it.id)) }
        }.onFailure { err ->
            vm.showMessage(err.message ?: "Could not import shared PGN")
        }
    }

    val backEntry by nav.currentBackStackEntryAsState()
    val curRoute = backEntry?.destination?.route
    val showChrome = curRoute !in setOf(Routes.SPLASH, Routes.ONBOARDING, Routes.LIVE_GAME, Routes.MATCHMAKING)
    val inEventsShell = curRoute in setOf(Routes.EVENTS, Routes.CHESS_PASS, Routes.REWARDS, Routes.EVENT_LEADERBOARD)
    val showBottomBar = curRoute in bottomTabs.map { it.route }

    fun navigateTop(route: String) {
        nav.navigate(route) {
            popUpTo(Routes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = showChrome && !inEventsShell,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = NfColors.Charcoal,
                modifier = Modifier.width(290.dp).fillMaxHeight(),
            ) {
                Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    NightfallEmblem(size = 40.dp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("NIGHTFALL CHESS", style = nfDisplay(16))
                        Text("All Features Free · 100% Offline", style = nfBody(11, FontWeight.Bold, NfColors.Emerald))
                    }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(drawerEntries) { item ->
                        val active = curRoute == item.route
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) NfColors.ElectricPurple.copy(alpha = 0.2f) else Color.Transparent)
                                .clickable {
                                    scope.launch { drawerState.close() }
                                    if (!active) navigateTop(item.route)
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(item.icon, contentDescription = null, tint = if (active) NfColors.ElectricPurple else NfColors.TextSecondary)
                            Spacer(Modifier.width(12.dp))
                            Text(
                                item.label,
                                style = nfBody(14, if (active) FontWeight.Bold else FontWeight.Medium, if (active) NfColors.TextPrimary else NfColors.TextSecondary),
                            )
                        }
                    }
                    item { Spacer(Modifier.height(20.dp)) }
                }
            }
        },
    ) {
        Scaffold(
            containerColor = NfColors.Obsidian,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showBottomBar) {
                    val navHeight = if (settings.compactNavigation) 62.dp else 78.dp
                    NavigationBar(containerColor = NfColors.Charcoal, modifier = Modifier.fillMaxWidth().height(navHeight)) {
                        for (tab in bottomTabs) {
                            val selected = curRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { if (!selected) navigateTop(tab.route) },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                alwaysShowLabel = settings.showNavLabels,
                                label = if (settings.showNavLabels) { { Text(tab.label, style = nfBody(11)) } } else null,
                                colors =
                                    NavigationBarItemDefaults.colors(
                                        selectedIconColor = NfColors.ElectricPurple,
                                        selectedTextColor = NfColors.ElectricPurple,
                                        indicatorColor = NfColors.ElectricPurple.copy(alpha = 0.16f),
                                        unselectedIconColor = NfColors.TextMuted,
                                        unselectedTextColor = NfColors.TextMuted,
                                    ),
                            )
                        }
                    }
                }
            },
        ) { padding ->
            Box(Modifier.fillMaxSize().nightfallBackground().padding(padding)) {
                NavHost(navController = nav, startDestination = Routes.SPLASH) {
                    composable(Routes.SPLASH) {
                        SplashScreen(
                            onFinished = {
                                val dest = if (settings.onboardingDone) Routes.HOME else Routes.ONBOARDING
                                nav.navigate(dest) { popUpTo(Routes.SPLASH) { inclusive = true } }
                            },
                        )
                    }

                    composable(Routes.ONBOARDING) {
                        OnboardingScreen(
                            onComplete = { username, avatar, country ->
                                vm.completeOnboarding(username, avatar, country)
                                nav.navigate(Routes.HOME) { popUpTo(Routes.ONBOARDING) { inclusive = true } }
                            },
                        )
                    }

                    composable(Routes.HOME) {
                        HomeDashboardScreen(
                            profile = profile,
                            recentGames = games,
                            ratingHistory = ratingHistory,
                            puzzleAttempts = puzzleAttempts,
                            lessonCompletions = lessonCompletions,
                            endgameCompletions = endgameCompletions,
                            unlockedAchievementsCount = achievements.size,
                            lessonsCompletedCount = lessonCompletions.size,
                            onOpenDrawer = { scope.launch { drawerState.open() } },
                            onQuickPlayPreset = { preset ->
                                val pRapid = profile?.rapidRating ?: 1200
                                val challengeBot = BotCatalog.bots.firstOrNull { it.rating > pRapid } ?: BotCatalog.bots.last()
                                vm.pendingMatchConfig = MatchLaunchConfig(
                                    isTwoPlayer = false,
                                    bot = challengeBot,
                                    playerIsWhite = true,
                                    timePreset = preset,
                                    rated = true,
                                )
                                nav.navigate(Routes.LIVE_GAME)
                            },
                            onChallengeBot = { bot ->
                                val defaultPreset = TimeControlPreset.presets.firstOrNull { it.id == settings.defaultTimePresetId } ?: TimeControlPreset.presets[7]
                                vm.pendingMatchConfig = MatchLaunchConfig(
                                    isTwoPlayer = false,
                                    bot = bot,
                                    playerIsWhite = true,
                                    timePreset = defaultPreset,
                                    rated = true,
                                )
                                nav.navigate(Routes.LIVE_GAME)
                            },
                            onPlayScreen = { navigateTop(Routes.PLAY) },
                            onOpenPuzzles = { navigateTop(Routes.PUZZLES) },
                            onOpenDailyPuzzle = { nav.navigate(Routes.DAILY_PUZZLE) },
                            onOpenLearn = { navigateTop(Routes.LEARN) },
                            onOpenTrain = { nav.navigate(Routes.TRAIN) },
                            onOpenWatch = { nav.navigate(Routes.WATCH) },
                            onOpenCommunity = { nav.navigate(Routes.COMMUNITY) },
                            onOpenAnalysis = {
                                vm.pendingAnalysisFen = null
                                nav.navigate(Routes.ANALYSIS)
                            },
                            onOpenTournaments = { nav.navigate(Routes.TOURNAMENTS) },
                            onOpenProfile = { navigateTop(Routes.PROFILE) },
                            onOpenCustomization = { nav.navigate(Routes.CUSTOMIZATION) },
                            onOpenStats = { nav.navigate(Routes.STATS) },
                            onOpenAchievements = { nav.navigate(Routes.ACHIEVEMENTS) },
                            activeMatch = activeMatch,
                            playerCoins = settings.playerCoins,
                            onResumeInterruptedMatch = { saved ->
                                vm.prepareResumeMatch(saved)
                                nav.navigate(Routes.LIVE_GAME)
                            },
                            onDiscardInterruptedMatch = { vm.discardInterruptedMatch() },
                            onOpenHistory = { nav.navigate(Routes.HISTORY) },
                            onOpenGameReview = { id -> nav.navigate(Routes.gameReview(id)) },
                            onOpenSettings = { nav.navigate(Routes.SETTINGS) },
                            onOpenExperienceCenter = { nav.navigate(Routes.EXPERIENCE_CENTER) },
                        )
                    }

                    composable(Routes.PLAY) {
                        PlayHubScreen(
                            profile = profile,
                            games = games,
                            settings = settings,
                            onUpdateSettings = vm::updateSettings,
                            onStartMatch = { cfg ->
                                vm.pendingMatchConfig = cfg
                                nav.navigate(Routes.LIVE_GAME)
                            },
                            onOpenTournaments = { nav.navigate(Routes.TOURNAMENTS) },
                            onOpenAnalysisBoard = {
                                vm.pendingAnalysisFen = null
                                nav.navigate(Routes.ANALYSIS)
                            },
                            onOpenCustomize = { nav.navigate(Routes.CUSTOMIZATION) },
                        )
                    }

                    composable(Routes.LIVE_GAME) {
                        LiveGameScreen(
                            config = vm.pendingMatchConfig,
                            profile = profile,
                            settings = settings,
                            repo = vm.repo,
                            stockfish = vm.container.stockfish,
                            soundPlayer = vm.container.soundPlayer,
                            onBack = { nav.popBackStack() },
                            onReviewGame = { gid ->
                                nav.navigate(Routes.gameReview(gid)) {
                                    popUpTo(Routes.LIVE_GAME) { inclusive = true }
                                }
                            },
                            onOpenAnalysis = { fen ->
                                vm.pendingAnalysisFen = fen
                                nav.navigate(Routes.ANALYSIS)
                            },
                            onToggleSound = { muted ->
                                vm.updateSettings { it.copy(playSounds = !muted) }
                            },
                            onReturnHome = {
                                nav.popBackStack(Routes.HOME, inclusive = false)
                            },
                        )
                    }

                    composable(Routes.RANKED) {
                        RankedHubScreen(
                            vm = vm,
                            onOpenDrawer = { scope.launch { drawerState.open() } },
                            onStartMatchmaking = { nav.navigate(Routes.MATCHMAKING) },
                            onChallengeRotatedOpponent = { nav.navigate(Routes.LIVE_GAME) },
                            onOpenLeaderboard = { nav.navigate(Routes.LEADERBOARD) },
                            onOpenEvents = { nav.navigate(Routes.EVENTS) },
                        )
                    }

                    composable(Routes.MATCHMAKING) {
                        MatchmakingScreen(
                            vm = vm,
                            onCancel = { nav.popBackStack() },
                            onMatchReady = {
                                nav.navigate(Routes.LIVE_GAME) {
                                    popUpTo(Routes.MATCHMAKING) { inclusive = true }
                                }
                            },
                        )
                    }

                    composable(Routes.EVENTS) {
                        EventsScreen(
                            vm = vm,
                            onNavigate = { dest -> nav.navigate(dest) { launchSingleTop = true } },
                            onOpenEventDetail = { eid -> nav.navigate(Routes.eventDetail(eid)) },
                            onOpenChessPass = { nav.navigate(Routes.CHESS_PASS) { launchSingleTop = true } },
                            onOpenRewards = { nav.navigate(Routes.REWARDS) { launchSingleTop = true } },
                            onOpenLeaderboard = { nav.navigate(Routes.EVENT_LEADERBOARD) { launchSingleTop = true } },
                            onPlayRanked = { nav.navigate(Routes.RANKED) },
                        )
                    }

                    composable(
                        route = Routes.EVENT_DETAIL,
                        arguments = listOf(navArgument("eventId") { type = NavType.StringType }),
                    ) { entry ->
                        val eid = entry.arguments?.getString("eventId").orEmpty()
                        EventDetailScreen(
                            vm = vm,
                            eventId = eid,
                            onBack = { nav.popBackStack() },
                            onLaunchDestination = { dest ->
                                when (dest) {
                                    "ranked" -> nav.navigate(Routes.RANKED)
                                    "rush", "puzzles" -> nav.navigate(Routes.PUZZLES)
                                    "play" -> nav.navigate(Routes.PLAY)
                                    "analysis" -> nav.navigate(Routes.ANALYSIS)
                                    else -> nav.popBackStack()
                                }
                            },
                            onLaunchBossPhase = { bossId ->
                                vm.launchBossMatch(bossId)
                                nav.navigate(Routes.LIVE_GAME)
                            },
                        )
                    }

                    composable(Routes.CHESS_PASS) {
                        ChessPassScreen(
                            vm = vm,
                            onNavigate = { dest -> nav.navigate(dest) { launchSingleTop = true } },
                            onOpenRewards = { nav.navigate(Routes.REWARDS) { launchSingleTop = true } },
                        )
                    }

                    composable(Routes.REWARDS) {
                        RewardsInventoryScreen(
                            vm = vm,
                            onNavigate = { dest -> nav.navigate(dest) { launchSingleTop = true } },
                            onOpenChessPass = { nav.navigate(Routes.CHESS_PASS) { launchSingleTop = true } },
                        )
                    }

                    composable(Routes.EVENT_LEADERBOARD) {
                        EventLeaderboardScreen(
                            vm = vm,
                            onNavigate = { dest -> nav.navigate(dest) { launchSingleTop = true } },
                            onOpenChessPass = { nav.navigate(Routes.CHESS_PASS) { launchSingleTop = true } },
                        )
                    }

                    composable(Routes.PUZZLES) {
                        PuzzleDashboardScreen(
                            profile = profile,
                            attempts = puzzleAttempts,
                            missedAttempts = missedPuzzles,
                            customPuzzles = customPuzzles,
                            settings = settings,
                            repo = vm.repo,
                            soundPlayer = vm.container.soundPlayer,
                        )
                    }

                    composable(Routes.DAILY_PUZZLE) {
                        PuzzleDashboardScreen(
                            profile = profile,
                            attempts = puzzleAttempts,
                            missedAttempts = missedPuzzles,
                            customPuzzles = customPuzzles,
                            settings = settings,
                            repo = vm.repo,
                            soundPlayer = vm.container.soundPlayer,
                            initialMode = PuzzleMode.DAILY,
                            onBack = { nav.popBackStack() },
                        )
                    }

                    composable(Routes.LEARN) {
                        LearnHubScreen(
                            profile = profile,
                            lessonCompletions = lessonCompletions,
                            endgamesCompleted = endgameCompletions.size,
                            onOpenLessons = { nav.navigate(Routes.LESSONS) },
                            onOpenOpenings = { nav.navigate(Routes.OPENINGS) },
                            onOpenEndgames = { nav.navigate(Routes.ENDGAMES) },
                            onOpenMasterGames = { nav.navigate(Routes.MASTER_GAMES) },
                            onOpenAnalysis = {
                                vm.pendingAnalysisFen = null
                                nav.navigate(Routes.ANALYSIS)
                            },
                            onOpenHistoryForReview = { nav.navigate(Routes.HISTORY) },
                        )
                    }

                    composable(Routes.TRAIN) {
                        TrainHubScreen(
                            missedAttempts = missedPuzzles,
                            settings = settings,
                            repo = vm.repo,
                            soundPlayer = vm.container.soundPlayer,
                            onOpenEndgames = { nav.navigate(Routes.ENDGAMES) },
                            onLaunchCheckmateTrain = { nav.navigate(Routes.PUZZLES) },
                            onLaunchTacticsTrain = { _ -> nav.navigate(Routes.PUZZLES) },
                            onStartCustomPositionMatch = { cfg ->
                                vm.pendingMatchConfig = cfg
                                nav.navigate(Routes.LIVE_GAME)
                            },
                            onOpenCoordinateReflex = { nav.navigate(Routes.COORDINATE_REFLEX) },
                            onOpenSoloChess = { nav.navigate(Routes.SOLO_CHESS) },
                            onBack = { nav.popBackStack() },
                        )
                    }

                    composable(Routes.COORDINATE_REFLEX) {
                        CoordinateReflexScreen(
                            settings = settings,
                            onUpdateBestScore = { best ->
                                vm.updateSettings { it.copy(bestReflexScore = maxOf(it.bestReflexScore, best)) }
                            },
                            onBack = { nav.popBackStack() },
                        )
                    }

                    composable(Routes.SOLO_CHESS) {
                        SoloChessScreen(
                            settings = settings,
                            soundPlayer = vm.container.soundPlayer,
                            onUpdateBestStreak = { best ->
                                vm.updateSettings { it.copy(bestSoloChessStreak = maxOf(it.bestSoloChessStreak, best)) }
                            },
                            onBack = { nav.popBackStack() },
                        )
                    }

                    composable(Routes.WATCH) {
                        WatchScreen(
                            games = games,
                            onReviewGame = { gid -> nav.navigate(Routes.gameReview(gid)) },
                            onOpenMasterGames = { nav.navigate(Routes.MASTER_GAMES) },
                            onOpenPositionAnalysis = { fen ->
                                vm.pendingAnalysisFen = fen
                                nav.navigate(Routes.ANALYSIS)
                            },
                            onBack = { nav.popBackStack() },
                        )
                    }

                    composable(Routes.COMMUNITY) {
                        CommunityScreen(
                            activeProfile = profile,
                            allProfiles = allProfiles,
                            games = games,
                            tournaments = tournaments,
                            achievements = achievements,
                            onSwitchProfile = { id -> vm.switchProfile(id) },
                            onChallengeBot = { bot ->
                                vm.pendingMatchConfig = MatchLaunchConfig(isTwoPlayer = false, bot = bot, playerIsWhite = true, rated = true)
                                nav.navigate(Routes.LIVE_GAME)
                            },
                            onOpenTournaments = { nav.navigate(Routes.TOURNAMENTS) },
                            onOpenAchievements = { nav.navigate(Routes.ACHIEVEMENTS) },
                            onOpenPgnShare = { nav.navigate(Routes.PGN_MANAGER) },
                            onBack = { nav.popBackStack() },
                        )
                    }

                    composable(Routes.CUSTOMIZATION) {
                        CustomizationCenterScreen(
                            profile = profile,
                            settings = settings,
                            soundPlayer = vm.container.soundPlayer,
                            onUpdateSettings = vm::updateSettings,
                            onSaveProfileCustom = vm::saveProfileCustomization,
                            onSaveAvatar = vm::saveAvatar,
                            onNotify = vm::showMessage,
                            onBack = { nav.popBackStack() },
                        )
                    }

                    composable(Routes.LESSONS) {
                        LessonsScreen(
                            completions = lessonCompletions,
                            settings = settings,
                            repo = vm.repo,
                            soundPlayer = vm.container.soundPlayer,
                            onBack = { nav.popBackStack() },
                        )
                    }

                    composable(Routes.MASTER_GAMES) {
                        MasterGamesScreen(
                            settings = settings,
                            onBack = { nav.popBackStack() },
                            onAnalyzePosition = { fen ->
                                vm.pendingAnalysisFen = fen
                                nav.navigate(Routes.ANALYSIS)
                            },
                            onPlayFromHere = { cfg ->
                                vm.pendingMatchConfig = cfg
                                nav.navigate(Routes.LIVE_GAME)
                            },
                        )
                    }

                    composable(Routes.TOURNAMENTS) {
                        TournamentScreen(
                            tournaments = tournaments,
                            repo = vm.repo,
                            onBack = { nav.popBackStack() },
                            onPlayRound = { cfg ->
                                vm.pendingMatchConfig = cfg
                                nav.navigate(Routes.LIVE_GAME)
                            },
                        )
                    }

                    composable(Routes.ANALYSIS) {
                        AnalysisDashboardScreen(
                            initialFen = vm.pendingAnalysisFen,
                            settings = settings,
                            repo = vm.repo,
                            stockfish = vm.container.stockfish,
                            soundPlayer = vm.container.soundPlayer,
                            onBack = { nav.popBackStack() },
                            onNotify = { vm.showMessage(it) },
                        )
                    }

                    composable(
                        route = Routes.GAME_REVIEW,
                        arguments = listOf(navArgument("gameId") { type = NavType.StringType }),
                    ) { entry ->
                        val gameId = entry.arguments?.getString("gameId") ?: return@composable
                        GameReviewScreen(
                            gameId = gameId,
                            settings = settings,
                            repo = vm.repo,
                            stockfish = vm.container.stockfish,
                            soundPlayer = vm.container.soundPlayer,
                            onBack = { nav.popBackStack() },
                        )
                    }

                    composable(Routes.OPENINGS) {
                        OpeningExplorerScreen(
                            games = games,
                            repo = vm.repo,
                            onBack = { nav.popBackStack() },
                            onPracticeOpening = { fen ->
                                vm.pendingAnalysisFen = fen
                                nav.navigate(Routes.ANALYSIS)
                            },
                        )
                    }

                    composable(Routes.ENDGAMES) {
                        EndgameTrainerScreen(
                            completions = endgameCompletions,
                            onBack = { nav.popBackStack() },
                            onLaunchDrill = { cfg ->
                                vm.pendingMatchConfig = cfg
                                nav.navigate(Routes.LIVE_GAME)
                            },
                        )
                    }

                    composable(Routes.PROFILE) {
                        ProfileScreen(
                            profile = profile,
                            allProfiles = allProfiles,
                            games = games,
                            unlockedAchievements = achievements,
                            rankHistory = rankHistory,
                            onSaveProfile = { u, dn, t, b, c, a -> vm.saveProfile(u, dn, t, b, c, a) },
                            onCreateProfile = { u, c, a -> vm.createProfile(u, c, a) },
                            onSwitchProfile = { id -> vm.switchProfile(id) },
                            onOpenCustomize = { nav.navigate(Routes.CUSTOMIZATION) },
                            onOpenStats = { nav.navigate(Routes.STATS) },
                            onOpenAchievements = { nav.navigate(Routes.ACHIEVEMENTS) },
                            onOpenLeaderboard = { nav.navigate(Routes.LEADERBOARD) },
                            onOpenHistory = { nav.navigate(Routes.HISTORY) },
                            onOpenSettings = { nav.navigate(Routes.SETTINGS) },
                            onOpenGameReview = { id -> nav.navigate(Routes.gameReview(id)) },
                        )
                    }

                    composable(Routes.STATS) {
                        FullStatisticsDashboardScreen(
                            profile = profile,
                            history = ratingHistory,
                            games = games,
                            puzzleAttempts = puzzleAttempts,
                            onBack = { nav.popBackStack() },
                        )
                    }

                    composable(Routes.ACHIEVEMENTS) {
                        AchievementsScreen(
                            profile = profile,
                            unlocked = achievements,
                            onBack = { nav.popBackStack() },
                        )
                    }

                    composable(Routes.LEADERBOARD) {
                        LocalLeaderboardScreen(
                            activeProfile = profile,
                            allProfiles = allProfiles,
                            onBack = { nav.popBackStack() },
                        )
                    }

                    composable(Routes.HISTORY) {
                        GameHistoryScreen(
                            games = games,
                            onReviewGame = { gid -> nav.navigate(Routes.gameReview(gid)) },
                            onOpenPgnManager = { nav.navigate(Routes.PGN_MANAGER) },
                            onToggleFavorite = { gid, fav -> scope.launch { vm.repo.setGameFavorite(gid, fav) } },
                            onSaveNotes = { gid, notes -> scope.launch { vm.repo.updateGameNotes(gid, notes) } },
                            onDeleteGame = { gid -> scope.launch { vm.repo.db.gameDao().deleteById(gid) } },
                            onBack = { nav.popBackStack() },
                        )
                    }

                    composable(Routes.PGN_MANAGER) {
                        PgnManagerScreen(
                            games = games,
                            repo = vm.repo,
                            onBack = { nav.popBackStack() },
                            onOpenGameReview = { gid -> nav.navigate(Routes.gameReview(gid)) },
                            onNotify = { vm.showMessage(it) },
                        )
                    }

                    composable(Routes.SETTINGS) {
                        SettingsScreen(
                            settings = settings,
                            repo = vm.repo,
                            onUpdateSettings = vm::updateSettings,
                            onOpenThemeStudio = { nav.navigate(Routes.CUSTOMIZATION) },
                            onOpenPgnManager = { nav.navigate(Routes.PGN_MANAGER) },
                            onOpenAbout = { nav.navigate(Routes.ABOUT) },
                            onNotify = { vm.showMessage(it) },
                            onOpenCategory = { cat -> nav.navigate(Routes.settingsCategory(cat.id)) },
                            onOpenExperienceCenter = { nav.navigate(Routes.EXPERIENCE_CENTER) },
                            onOpenUpdateCenter = { nav.navigate(Routes.UPDATE_CENTER) },
                            updateAvailableBadge = if (updateState.hasNewerVersion) updateState.availableUpdate?.manifest?.versionName else null,
                            onBack = { nav.popBackStack() },
                        )
                    }

                    composable(
                        route = Routes.SETTINGS_CATEGORY,
                        arguments = listOf(navArgument("categoryId") { type = NavType.StringType }),
                    ) { entry ->
                        val cid = entry.arguments?.getString("categoryId")
                        val category = SettingsCategoryId.entries.firstOrNull { it.id == cid } ?: SettingsCategoryId.APPEARANCE
                        SettingsCategoryScreen(
                            categoryId = category,
                            settings = settings,
                            repo = vm.repo,
                            stockfish = vm.container.stockfish,
                            soundPlayer = vm.container.soundPlayer,
                            updateState = updateState,
                            onCheckUpdates = vm::checkForUpdatesManual,
                            onUpdateWorkerConfig = vm::setUpdateWorkerConfig,
                            onOpenUpdateCenter = { nav.navigate(Routes.UPDATE_CENTER) },
                            onUpdateSettings = vm::updateSettings,
                            onOpenPgnManager = { nav.navigate(Routes.PGN_MANAGER) },
                            onOpenCustomization = { nav.navigate(Routes.CUSTOMIZATION) },
                            onNotify = { vm.showMessage(it) },
                            onBack = { nav.popBackStack() },
                        )
                    }

                    composable(Routes.EXPERIENCE_CENTER) {
                        ExperienceCenterScreen(
                            settings = settings,
                            onApplyPreset = vm::updateSettings,
                            onOpenCustomize = { nav.navigate(Routes.CUSTOMIZATION) },
                            onOpenSettings = { nav.navigate(Routes.SETTINGS) },
                            onNotify = { vm.showMessage(it) },
                            onBack = { nav.popBackStack() },
                        )
                    }

                    composable(Routes.ABOUT) {
                        AboutLicensesScreen(
                            onBack = { nav.popBackStack() },
                            onOpenUpdateCenter = { nav.navigate(Routes.UPDATE_CENTER) },
                        )
                    }

                    composable(Routes.UPDATE_CENTER) {
                        UpdateCenterScreen(
                            updateState = updateState,
                            onCheckNow = vm::checkForUpdatesManual,
                            onDownloadApk = vm::downloadUpdateApk,
                            onInstallApk = vm::installDownloadedApk,
                            onRemindLater = vm::remindUpdateLater,
                            onLoadHistory = vm::loadReleaseHistory,
                            onOpenUpdateSettings = { nav.navigate(Routes.settingsCategory(SettingsCategoryId.NOTIFICATIONS.id)) },
                            onNotify = { vm.showMessage(it) },
                            onBack = { nav.popBackStack() },
                        )
                    }
                }

                val available = updateState.availableUpdate
                val isPlayingProtected = curRoute in setOf(
                    Routes.SPLASH,
                    Routes.ONBOARDING,
                    Routes.LIVE_GAME,
                    Routes.MATCHMAKING,
                    Routes.UPDATE_CENTER,
                )
                if (available != null && updateState.hasNewerVersion) {
                    if (curRoute == Routes.LIVE_GAME) {
                        Box(Modifier.align(Alignment.TopCenter)) {
                            UpdateCompactBanner(
                                versionName = available.manifest.versionName,
                                onClick = { nav.navigate(Routes.UPDATE_CENTER) },
                            )
                        }
                    } else if (
                        UpdateChecker.shouldShowInAppAlert(
                            hasUpdate = updateState.hasNewerVersion,
                            candidateVersionCode = available.manifest.versionCode,
                            dismissedVersionCode = settings.dismissedUpdateVersionCode,
                            isMatchInProgress = isPlayingProtected,
                        )
                    ) {
                        UpdateAvailableAlertDialog(
                            update = available,
                            onDownloadUpdate = {
                                vm.downloadUpdateApk()
                                nav.navigate(Routes.UPDATE_CENTER)
                            },
                            onWhatsNew = { nav.navigate(Routes.UPDATE_CENTER) },
                            onRemindLater = { vm.remindUpdateLater(available.manifest.versionCode) },
                        )
                    }
                }
            }
        }
    }
}
