package com.alad1nks.oquturbo.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import com.alad1nks.oquturbo.core.data.model.DailyTrainingEntry
import com.alad1nks.oquturbo.core.data.model.GameId
import com.alad1nks.oquturbo.core.data.model.GameModeId
import com.alad1nks.oquturbo.core.ui.component.GameExitHost
import com.alad1nks.oquturbo.feature.baspagame.model.BaspaGameMode
import com.alad1nks.oquturbo.feature.baspagame.navigation.BaspaGameRoute
import com.alad1nks.oquturbo.feature.baspagame.navigation.baspaGameScreen
import com.alad1nks.oquturbo.feature.baspagame.navigation.navigateToBaspaGame
import com.alad1nks.oquturbo.feature.baspagame.navigation.navigateToBaspaTraining
import com.alad1nks.oquturbo.feature.baspagamemenu.navigation.BaspaGameMenuRoute
import com.alad1nks.oquturbo.feature.baspagamemenu.navigation.baspaGameMenuScreen
import com.alad1nks.oquturbo.feature.baspagamemenu.navigation.navigateToBaspaGameMenu
import com.alad1nks.oquturbo.feature.dualfocus.navigation.dualFocusScreen
import com.alad1nks.oquturbo.feature.dualfocus.navigation.navigateToDualFocus
import com.alad1nks.oquturbo.feature.games.model.TrainingGame
import com.alad1nks.oquturbo.feature.games.navigation.GamesRoute
import com.alad1nks.oquturbo.feature.games.navigation.gamesScreen
import com.alad1nks.oquturbo.feature.home.navigation.DailyTrainingCompleteRoute
import com.alad1nks.oquturbo.feature.home.navigation.HomeRoute
import com.alad1nks.oquturbo.feature.home.navigation.dailyTrainingCompleteScreen
import com.alad1nks.oquturbo.feature.home.navigation.homeScreen
import com.alad1nks.oquturbo.feature.home.navigation.navigateToDailyTrainingComplete
import com.alad1nks.oquturbo.feature.kenkozgame.model.KenKozGameMode
import com.alad1nks.oquturbo.feature.kenkozgame.navigation.KenKozGameRoute
import com.alad1nks.oquturbo.feature.kenkozgame.navigation.kenKozGameScreen
import com.alad1nks.oquturbo.feature.kenkozgame.navigation.navigateToKenKozGame
import com.alad1nks.oquturbo.feature.kenkozgame.navigation.navigateToKenKozTraining
import com.alad1nks.oquturbo.feature.kenkozgamemenu.navigation.KenKozGameMenuRoute
import com.alad1nks.oquturbo.feature.kenkozgamemenu.navigation.kenKozGameMenuScreen
import com.alad1nks.oquturbo.feature.kenkozgamemenu.navigation.navigateToKenKozGameMenu
import com.alad1nks.oquturbo.feature.main.ui.MainScreen
import com.alad1nks.oquturbo.feature.memorygrid.navigation.memoryGridScreen
import com.alad1nks.oquturbo.feature.memorygrid.navigation.navigateToMemoryGrid
import com.alad1nks.oquturbo.feature.memorygridmenu.navigation.MemoryGridMenuRoute
import com.alad1nks.oquturbo.feature.memorygridmenu.navigation.memoryGridMenuScreen
import com.alad1nks.oquturbo.feature.memorygridmenu.navigation.navigateToMemoryGridMenu
import com.alad1nks.oquturbo.feature.numbertrail.navigation.navigateToNumberTrail
import com.alad1nks.oquturbo.feature.numbertrail.navigation.numberTrailScreen
import com.alad1nks.oquturbo.feature.profile.navigation.navigateToEditProfile
import com.alad1nks.oquturbo.feature.profile.navigation.navigateToProfileAchievements
import com.alad1nks.oquturbo.feature.profile.navigation.navigateToProfilePersonalization
import com.alad1nks.oquturbo.feature.profile.navigation.navigateToProfileRanks
import com.alad1nks.oquturbo.feature.profile.navigation.navigateToProfileSettings
import com.alad1nks.oquturbo.feature.profile.navigation.navigateToProfileTitles
import com.alad1nks.oquturbo.feature.profile.navigation.profileAchievementsScreen
import com.alad1nks.oquturbo.feature.profile.navigation.profileEditScreen
import com.alad1nks.oquturbo.feature.profile.navigation.profilePersonalizationScreen
import com.alad1nks.oquturbo.feature.profile.navigation.profileRanksScreen
import com.alad1nks.oquturbo.feature.profile.navigation.profileScreen
import com.alad1nks.oquturbo.feature.profile.navigation.profileSettingsScreen
import com.alad1nks.oquturbo.feature.profile.navigation.profileTitlesScreen
import com.alad1nks.oquturbo.feature.remembernumber.navigation.RememberNumberRoute
import com.alad1nks.oquturbo.feature.remembernumber.navigation.navigateToRememberNumber
import com.alad1nks.oquturbo.feature.remembernumber.navigation.navigateToRememberNumberTraining
import com.alad1nks.oquturbo.feature.remembernumber.navigation.rememberNumberScreen
import com.alad1nks.oquturbo.feature.remembernumbermenu.navigation.RememberNumberMenuRoute
import com.alad1nks.oquturbo.feature.remembernumbermenu.navigation.navigateToRememberNumberMenu
import com.alad1nks.oquturbo.feature.remembernumbermenu.navigation.rememberNumberMenuScreen
import com.alad1nks.oquturbo.feature.rotationmatch.navigation.navigateToRotationMatch
import com.alad1nks.oquturbo.feature.rotationmatch.navigation.rotationMatchScreen
import com.alad1nks.oquturbo.feature.ruleswitch.navigation.navigateToRuleSwitch
import com.alad1nks.oquturbo.feature.ruleswitch.navigation.ruleSwitchScreen
import com.alad1nks.oquturbo.feature.stats.model.StatsPeriod
import com.alad1nks.oquturbo.feature.stats.navigation.navigateToStatsGame
import com.alad1nks.oquturbo.feature.stats.navigation.navigateToStatsMode
import com.alad1nks.oquturbo.feature.stats.navigation.navigateToWeeklyReview
import com.alad1nks.oquturbo.feature.stats.navigation.statsGameDetailScreen
import com.alad1nks.oquturbo.feature.stats.navigation.statsModeDetailScreen
import com.alad1nks.oquturbo.feature.stats.navigation.statsScreen
import com.alad1nks.oquturbo.feature.stats.navigation.weeklyReviewScreen
import com.alad1nks.oquturbo.feature.symbolcount.navigation.navigateToSymbolCount
import com.alad1nks.oquturbo.feature.symbolcount.navigation.symbolCountScreen
import com.alad1nks.oquturbo.feature.wordflow.navigation.navigateToWordFlow
import com.alad1nks.oquturbo.feature.wordflow.navigation.wordFlowScreen
import com.alad1nks.oquturbo.shared.navigation.OquTurboTopLevelDestination
import com.alad1nks.oquturbo.shared.navigation.toProgressStatsGame
import com.alad1nks.oquturbo.shared.navigation.toProgressStatsMode
import com.alad1nks.oquturbo.shared.ui.NavigationFocus
import com.alad1nks.oquturbo.shared.ui.OquTurboAppState
import com.alad1nks.oquturbo.shared.ui.OquTurboNavigationBar
import com.alad1nks.oquturbo.shared.ui.rememberOquTurboAppState
import org.koin.core.module.Module

@Composable
fun App() {
    App(rememberOquTurboAppState(), getCommonModules(), getPlatformModules())
}

@Composable
internal fun App(
    appState: OquTurboAppState,
    commonModules: List<Module>,
    platformModules: List<Module>,
    suppliedApplication: org.koin.core.KoinApplication? = null,
) {
    val focus = remember { NavigationFocus() }
    val navigation: @Composable (Boolean) -> Unit = { header ->
        appState.currentTab?.let { tab ->
            OquTurboNavigationBar(
                currentTab = tab,
                header = header,
                focus = focus,
                onNavigateToDestination = appState::navigateToTopLevelDestination,
            )
        }
    }
    GameExitHost {
        HubNavigation(appState, commonModules, platformModules, suppliedApplication, navigation)
    }
}

@Composable
private fun HubNavigation(
    appState: OquTurboAppState,
    commonModules: List<Module>,
    platformModules: List<Module>,
    suppliedApplication: org.koin.core.KoinApplication?,
    navigation: @Composable (Boolean) -> Unit,
) {
    MainScreen(
        commonModules = commonModules,
        suppliedApplication = suppliedApplication,
        platformModules = platformModules,
        startDestination = HomeRoute,
        navController = appState.navController,
        topBar = { navigation(true) },
        bottomBar = { navigation(false) },
    ) {
        homeScreen(
            onGamesClick = {
                appState.navigateToTopLevelDestination(OquTurboTopLevelDestination.GAMES)
            },
            onWeeklyReviewClick = { appState.navController.navigateToWeeklyReview { launchSingleTop = true } },
            onModeStatisticsClick = { series ->
                appState.navController.navigateToStatsMode(
                    game = series.game.toProgressStatsGame(),
                    mode = series.mode.toProgressStatsMode(),
                    period = StatsPeriod.ThirtyDays,
                ) { launchSingleTop = true }
            },
            onStartTrainingClick = { entry ->
                if (appState.navController.currentDestination?.hasRoute<HomeRoute>() == true) {
                    appState.navController.navigateToDailyTrainingEntry(entry)
                }
            },
            onViewProgressClick = {
                appState.navigateToTopLevelDestination(OquTurboTopLevelDestination.STATS)
            },
        )
        dailyTrainingCompleteScreen(
            onHomeClick = { appState.navController.returnFromTraining<DailyTrainingCompleteRoute>() },
            onGamesClick = {
                if (appState.navController.returnFromTraining<DailyTrainingCompleteRoute>()) {
                    appState.navigateToTopLevelDestination(OquTurboTopLevelDestination.GAMES)
                }
            },
        )
        gamesScreen(
            onGameClick = { game ->
                when (game) {
                    TrainingGame.NumberSprint -> appState.navController.navigateToRememberNumberMenu()
                    TrainingGame.WideEye -> appState.navController.navigateToKenKozGameMenu()
                    TrainingGame.DontTap -> appState.navController.navigateToBaspaGameMenu()
                    TrainingGame.MemoryGrid -> appState.navController.navigateToMemoryGridMenu()
                    TrainingGame.WordFlow -> appState.navController.navigateToWordFlow()
                    TrainingGame.DualFocus -> appState.navController.navigateToDualFocus()
                    TrainingGame.RotationMatch -> appState.navController.navigateToRotationMatch()
                    TrainingGame.NumberTrail -> appState.navController.navigateToNumberTrail()
                    TrainingGame.SymbolCount -> appState.navController.navigateToSymbolCount()
                    TrainingGame.RuleSwitch -> appState.navController.navigateToRuleSwitch()
                }
            },
        )
        rememberNumberMenuScreen(
            showBackButton = true,
            onBackClick = {
                appState.navController.popBackStack(route = GamesRoute, inclusive = false)
            },
            onPlayClick = appState.navController::navigateToRememberNumber,
        )
        kenKozGameMenuScreen(
            onModeClick = appState.navController::navigateToKenKozGame,
            showBackButton = true,
            onBackClick = {
                appState.navController.popBackStack(route = GamesRoute, inclusive = false)
            },
        )
        baspaGameMenuScreen(
            onModeClick = appState.navController::navigateToBaspaGame,
            showBackButton = true,
            onBackClick = {
                appState.navController.popBackStack(route = GamesRoute, inclusive = false)
            },
        )
        memoryGridMenuScreen(
            onModeClick = appState.navController::navigateToMemoryGrid,
            onBackClick = {
                appState.navController.popBackStack(route = GamesRoute, inclusive = false)
            },
        )
        statsScreen(
            onGamesClick = {
                appState.navigateToTopLevelDestination(OquTurboTopLevelDestination.GAMES)
            },
            onGameClick = { game, period -> appState.navController.navigateToStatsGame(game, period) },
            onActivityClick = { game, mode, period ->
                if (mode == null) {
                    appState.navController.navigateToStatsGame(game, period)
                } else {
                    appState.navController.navigateToStatsMode(game, mode, period)
                }
            },
        )
        statsGameDetailScreen(
            onBackClick = { appState.navController.popBackStack() },
            onModeClick = { game, mode, period ->
                appState.navController.navigateToStatsMode(game, mode, period)
            },
        )
        statsModeDetailScreen(onBackClick = { appState.navController.popBackStack() })
        weeklyReviewScreen(
            onBackClick = { appState.navController.popBackStack() },
            onHomeClick = { appState.navController.popBackStack(route = HomeRoute, inclusive = false) },
            onModeStatisticsClick = { series ->
                appState.navController.navigateToStatsMode(
                    game = series.game.toProgressStatsGame(),
                    mode = series.mode.toProgressStatsMode(),
                    period = StatsPeriod.ThirtyDays,
                ) { launchSingleTop = true }
            },
        )
        profileScreen(
            onEditProfileClick = appState.navController::navigateToEditProfile,
            onRanksClick = appState.navController::navigateToProfileRanks,
            onAchievementsClick = appState.navController::navigateToProfileAchievements,
            onTitlesClick = appState.navController::navigateToProfileTitles,
            onPersonalizationClick = appState.navController::navigateToProfilePersonalization,
            onSettingsClick = appState.navController::navigateToProfileSettings,
            onStatsClick = {
                appState.navigateToTopLevelDestination(OquTurboTopLevelDestination.STATS)
            },
        )
        profileEditScreen(onBackClick = { appState.navController.popBackStack() })
        profileRanksScreen(onBackClick = { appState.navController.popBackStack() })
        profileAchievementsScreen(onBackClick = { appState.navController.popBackStack() })
        profileTitlesScreen(onBackClick = { appState.navController.popBackStack() })
        profilePersonalizationScreen(onBackClick = { appState.navController.popBackStack() })
        profileSettingsScreen(onBackClick = { appState.navController.popBackStack() })
        rememberNumberScreen(
            onBackClick = {
                appState.navController.popBackStack(route = RememberNumberMenuRoute, inclusive = false)
            },
            onTrainingBackClick = { appState.navController.returnFromTraining<RememberNumberRoute>() },
            onTrainingContinue = { appState.navController.continueDailyTraining<RememberNumberRoute>(it) },
        )
        kenKozGameScreen(
            onBackClick = {
                appState.navController.popBackStack(route = KenKozGameMenuRoute, inclusive = false)
            },
            onTrainingBackClick = { appState.navController.returnFromTraining<KenKozGameRoute>() },
            onTrainingContinue = { appState.navController.continueDailyTraining<KenKozGameRoute>(it) },
        )
        baspaGameScreen(
            onBackClick = {
                appState.navController.popBackStack(route = BaspaGameMenuRoute, inclusive = false)
            },
            onTrainingBackClick = { appState.navController.returnFromTraining<BaspaGameRoute>() },
            onTrainingContinue = { appState.navController.continueDailyTraining<BaspaGameRoute>(it) },
        )
        memoryGridScreen(
            onHistoryClick = { mode ->
                appState.navController.navigateToStatsMode(
                    game = GameId.MemoryGrid.toProgressStatsGame(),
                    mode = mode.toProgressStatsMode(),
                    period = StatsPeriod.ThirtyDays,
                )
            },
            onBackClick = {
                appState.navController.popBackStack(route = MemoryGridMenuRoute, inclusive = false)
            },
        )
        wordFlowScreen(
            onBackClick = {
                appState.navController.popBackStack(route = GamesRoute, inclusive = false)
            },
        )
        dualFocusScreen(
            onBackClick = {
                appState.navController.popBackStack(route = GamesRoute, inclusive = false)
            },
        )
        rotationMatchScreen(
            onBackClick = {
                appState.navController.popBackStack(route = GamesRoute, inclusive = false)
            },
        )
        numberTrailScreen(
            onBackClick = {
                appState.navController.popBackStack(route = GamesRoute, inclusive = false)
            },
        )
        symbolCountScreen(
            onBackClick = {
                appState.navController.popBackStack(route = GamesRoute, inclusive = false)
            },
        )
        ruleSwitchScreen(
            onBackClick = {
                appState.navController.popBackStack(route = GamesRoute, inclusive = false)
            },
        )
    }
}

// A valid plan contains each game once. Ignore repeat callbacks from a departing destination.
private inline fun <reified Source : Any> NavController.returnFromTraining(): Boolean =
    currentDestination?.hasRoute<Source>() == true && popBackStack(route = HomeRoute, inclusive = false)

internal inline fun <reified Source : Any> NavController.continueDailyTraining(nextEntry: DailyTrainingEntry?) {
    if (!returnFromTraining<Source>()) return
    if (nextEntry == null) {
        navigateToDailyTrainingComplete()
    } else {
        navigateToDailyTrainingEntry(nextEntry)
    }
}

private fun NavController.navigateToDailyTrainingEntry(entry: DailyTrainingEntry) {
    check(entry.game.isDailyTrainingGameSupported()) {
        "${entry.game} is not available in daily training"
    }
    when (entry.game) {
        GameId.NumberSprint ->
            when (entry.mode) {
                GameModeId.NumberSprintClassic ->
                    navigateToRememberNumberTraining(
                        maxLength = 4,
                        availableDigits = "0123456789",
                        trainingEntryId = entry.id,
                        trainingRequiredScore = entry.requiredScore,
                    )
                GameModeId.NumberSprintBinary ->
                    navigateToRememberNumberTraining(
                        maxLength = 4,
                        availableDigits = "01",
                        trainingEntryId = entry.id,
                        trainingRequiredScore = entry.requiredScore,
                    )
                else -> error("Unsupported Number Sprint daily training mode: ${entry.mode}")
            }
        GameId.WideEye ->
            navigateToKenKozTraining(
                mode = entry.mode.toKenKozGameMode(),
                trainingEntryId = entry.id,
                trainingRequiredScore = entry.requiredScore,
            )
        GameId.DontTap ->
            navigateToBaspaTraining(
                mode = entry.mode.toBaspaGameMode(),
                trainingEntryId = entry.id,
                trainingRequiredScore = entry.requiredScore,
            )
        GameId.MemoryGrid -> error("Memory Grid is not available in daily training")
        GameId.WordFlow -> error("Word Flow is not available in daily training")
        GameId.DualFocus -> error("Dual Focus is not available in daily training")
        GameId.RotationMatch -> error("Rotation Match is not available in daily training")
        GameId.NumberTrail -> error("Number Trail is not available in daily training")
        GameId.SymbolCount -> error("Symbol Count is not available in daily training")
        GameId.RuleSwitch -> error("Rule Switch is not available in daily training")
    }
}

internal fun GameId.isDailyTrainingGameSupported(): Boolean =
    when (this) {
        GameId.NumberSprint,
        GameId.WideEye,
        GameId.DontTap,
        -> true
        GameId.MemoryGrid,
        GameId.WordFlow,
        GameId.DualFocus,
        GameId.RotationMatch,
        GameId.NumberTrail,
        GameId.SymbolCount,
        GameId.RuleSwitch,
        -> false
    }

private fun GameModeId.toKenKozGameMode(): KenKozGameMode =
    when (this) {
        GameModeId.WideEyeCharacters -> KenKozGameMode.Characters
        GameModeId.WideEyeWords -> KenKozGameMode.Words
        GameModeId.WideEyeFindDifference -> KenKozGameMode.FindDifference
        GameModeId.WideEyeWideLine -> KenKozGameMode.WideLine
        else -> error("Unsupported Wide Eye daily training mode: $this")
    }

private fun GameModeId.toBaspaGameMode(): BaspaGameMode =
    when (this) {
        GameModeId.DontTapCategories -> BaspaGameMode.Categories
        GameModeId.DontTapLetter -> BaspaGameMode.Letter
        GameModeId.DontTapWordLength -> BaspaGameMode.WordLength
        GameModeId.DontTapTextColor -> BaspaGameMode.TextColor
        GameModeId.DontTapTrueFalse -> BaspaGameMode.TrueFalse
        GameModeId.DontTapMath -> BaspaGameMode.Math
        GameModeId.DontTapSpeedReading -> BaspaGameMode.SpeedReading
        else -> error("Unsupported Don't Tap daily training mode: $this")
    }
