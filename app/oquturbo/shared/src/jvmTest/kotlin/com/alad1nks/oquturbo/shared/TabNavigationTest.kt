package com.alad1nks.oquturbo.shared

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.runDesktopComposeUiTest
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import com.alad1nks.oquturbo.core.data.repository.DailyTrainingRepository
import com.alad1nks.oquturbo.core.storage.common.AppPreferences
import com.alad1nks.oquturbo.feature.baspagame.model.BaspaGameMode
import com.alad1nks.oquturbo.feature.baspagame.navigation.navigateToBaspaGame
import com.alad1nks.oquturbo.feature.baspagamemenu.navigation.BaspaGameMenuRoute
import com.alad1nks.oquturbo.feature.dualfocus.navigation.navigateToDualFocus
import com.alad1nks.oquturbo.feature.games.navigation.GamesRoute
import com.alad1nks.oquturbo.feature.home.navigation.DailyTrainingCompleteRoute
import com.alad1nks.oquturbo.feature.home.navigation.HomeRoute
import com.alad1nks.oquturbo.feature.kenkozgame.model.KenKozGameMode
import com.alad1nks.oquturbo.feature.kenkozgame.navigation.navigateToKenKozGame
import com.alad1nks.oquturbo.feature.kenkozgamemenu.navigation.KenKozGameMenuRoute
import com.alad1nks.oquturbo.feature.memorygrid.model.MemoryGridGameMode
import com.alad1nks.oquturbo.feature.memorygrid.navigation.navigateToMemoryGrid
import com.alad1nks.oquturbo.feature.memorygridmenu.navigation.MemoryGridMenuRoute
import com.alad1nks.oquturbo.feature.numbertrail.navigation.navigateToNumberTrail
import com.alad1nks.oquturbo.feature.profile.navigation.ProfileRoute
import com.alad1nks.oquturbo.feature.profile.navigation.ProfileSettingsRoute
import com.alad1nks.oquturbo.feature.remembernumber.navigation.RememberNumberRoute
import com.alad1nks.oquturbo.feature.remembernumber.navigation.navigateToRememberNumber
import com.alad1nks.oquturbo.feature.remembernumber.navigation.navigateToRememberNumberTraining
import com.alad1nks.oquturbo.feature.remembernumbermenu.navigation.RememberNumberMenuRoute
import com.alad1nks.oquturbo.feature.rotationmatch.navigation.navigateToRotationMatch
import com.alad1nks.oquturbo.feature.ruleswitch.navigation.navigateToRuleSwitch
import com.alad1nks.oquturbo.feature.stats.navigation.StatsRoute
import com.alad1nks.oquturbo.feature.symbolcount.navigation.navigateToSymbolCount
import com.alad1nks.oquturbo.feature.wordflow.navigation.navigateToWordFlow
import com.alad1nks.oquturbo.shared.reminders.ReminderHomeActions
import com.alad1nks.oquturbo.shared.reminders.ReminderHomeNavigation
import com.alad1nks.oquturbo.shared.ui.OquTurboAppState
import com.alad1nks.oquturbo.shared.ui.rememberOquTurboAppState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import org.koin.core.context.stopKoin
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class TabNavigationTest {
    @Test
    fun tabsKeepTheirRootsAndLeavingTrainingDoesNotGrantCredit() = exerciseTabs(completed = false)

    @Test
    fun completedPlanOpensGamesAndReturnsToTodayWithoutChangingProgress() = exerciseTabs(completed = true)

    @Test
    fun resizeKeepsTheSameGraphAndMovesKeyboardNavigation() {
        val original = Locale.getDefault()
        val owner =
            object : ViewModelStoreOwner {
                override val viewModelStore = ViewModelStore()
            }
        try {
            stopKoin()
            Locale.setDefault(Locale.ENGLISH)
            runDesktopComposeUiTest(width = 1440, height = 900) {
                val preferences = Preferences()
                val platform = listOf(module { single<AppPreferences> { preferences } })
                val common = getCommonModules()
                val reminders = ReminderHomeActions()
                val size = mutableStateOf(DpSize(320.dp, 640.dp))
                lateinit var state: OquTurboAppState
                setContent {
                    CompositionLocalProvider(LocalViewModelStoreOwner provides owner) {
                        Box {
                            Box(Modifier.size(size.value)) {
                                state = rememberOquTurboAppState()
                                ReminderHomeNavigation(reminders, state)
                                App(state, common, platform)
                            }
                        }
                    }
                }
                val controller = runOnIdle { state.navController }
                val home = runOnIdle { controller.currentBackStackEntry!! }
                val tab = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)

                fun item(label: String) = onNode(tab and hasText(label))

                fun resize(width: Int, height: Int, left: Int) {
                    runOnIdle { size.value = DpSize(width.dp, height.dp) }
                    onAllNodes(tab).assertCountEquals(4)
                    onAllNodes(tab and isSelected()).assertCountEquals(1)
                    val bounds = item("Today").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
                    assertEquals(left.toFloat(), bounds.left, 1f)
                    assertEquals(if (width < 800) 584f else 40f, bounds.top, 1f)
                    runOnIdle { assertSame(controller, state.navController) }
                }

                resize(320, 640, 6)
                resize(799, 640, 46)
                resize(800, 800, 378)
                item("Today").assertIsSelected()
                onRoot().performKeyInput { pressKey(Key.Tab) }
                item("Today").assertIsFocused()
                onRoot().performKeyInput { pressKey(Key.Tab) }
                item("Games").assertIsFocused()
                onRoot().performKeyInput { pressKey(Key.Enter) }
                item("Games").assertIsSelected()
                val games = runOnIdle { controller.currentBackStackEntry!! }
                resize(1440, 900, 806)
                runOnIdle { assertSame(games, controller.currentBackStackEntry) }
                item("Games").assertIsFocused()
                onRoot().performKeyInput { pressKey(Key.Tab) }
                item("Progress").assertIsFocused()
                onRoot().performKeyInput { pressKey(Key.Spacebar) }
                item("Progress").assertIsSelected()
                resize(800, 320, 378)
                onRoot().performKeyInput { pressKey(Key.Tab) }
                item("Profile").assertIsFocused()
                onRoot().performKeyInput { pressKey(Key.Enter) }
                item("Profile").assertIsSelected()
                onRoot().performKeyInput { pressKey(Key.Tab) }
                onAllNodes(tab and isFocused()).assertCountEquals(0)
                onNode(isFocused()).assertIsDisplayed()
                onRoot().performKeyInput {
                    keyDown(Key.ShiftLeft)
                    pressKey(Key.Tab)
                    keyUp(Key.ShiftLeft)
                }
                item("Profile").assertIsFocused()
                runOnIdle { controller.navigate(ProfileSettingsRoute) }
                onAllNodes(tab).assertCountEquals(0)
                runOnIdle { assertTrue(controller.popBackStack()) }
                item("Profile").assertIsSelected().assertIsFocused()
                resize(320, 640, 6)
                item("Profile").assertIsSelected().assertIsFocused()
                runOnIdle { reminders.offer() }
                runOnIdle { assertSame(home, controller.currentBackStackEntry) }
                item("Today").assertIsSelected()
            }
        } finally {
            owner.viewModelStore.clear()
            stopKoin()
            Locale.setDefault(original)
        }
    }

    @Test
    fun escapeCancelsOrLeavesEachGameWithoutCredit() {
        val original = Locale.getDefault()
        val owner =
            object : ViewModelStoreOwner {
                override val viewModelStore = ViewModelStore()
            }
        try {
            stopKoin()
            Locale.setDefault(Locale.ENGLISH)
            runDesktopComposeUiTest(width = 1440, height = 900) {
                val preferences = Preferences()
                val platform = listOf(module { single<AppPreferences> { preferences } })
                val common = getCommonModules()
                lateinit var state: OquTurboAppState
                setContent {
                    CompositionLocalProvider(LocalViewModelStoreOwner provides owner) {
                        state = rememberOquTurboAppState()
                        App(state, common, platform)
                    }
                }
                val controller = runOnIdle { state.navController }
                waitUntil(timeoutMillis = 10_000) {
                    onAllNodes(hasText("Start Training")).fetchSemanticsNodes().isNotEmpty()
                }
                val before = preferences.snapshot()

                fun escape() {
                    if (onAllNodes(isFocused()).fetchSemanticsNodes().isEmpty()) {
                        onRoot().performKeyInput { pressKey(Key.Tab) }
                    }
                    onRoot().performKeyInput { pressKey(Key.Escape) }
                    onNodeWithText("Cancel").assertIsFocused()
                }

                fun exercise(start: String = "Start", trail: Boolean = false, launch: NavController.() -> Unit) {
                    val caller = runOnIdle { controller.currentBackStackEntry!! }
                    runOnIdle { controller.launch() }
                    val game = runOnIdle { controller.currentBackStackEntry!! }
                    if (trail) {
                        onRoot().performKeyInput {
                            pressKey(Key.Tab)
                            pressKey(Key.Escape)
                        }
                        onAllNodes(hasText("Cancel")).assertCountEquals(0)
                    }
                    onNodeWithText(start).performClick()
                    val tile = if (trail) onNode(isFocused()).fetchSemanticsNode().boundsInRoot else null
                    escape()
                    if (trail) {
                        onNodeWithText("Resume").assertExists()
                        onNodeWithText("Cancel").performKeyInput { pressKey(Key.Escape) }
                        onAllNodes(hasText("Cancel")).assertCountEquals(0)
                        assertEquals(tile, onNode(isFocused()).fetchSemanticsNode().boundsInRoot)
                    } else {
                        onNodeWithText("Cancel").performClick()
                    }
                    runOnIdle { assertSame(game, controller.currentBackStackEntry) }
                    onAllNodes(hasText(start)).assertCountEquals(0)
                    escape()
                    onNodeWithText("Leave").performClick()
                    runOnIdle { assertSame(caller, controller.currentBackStackEntry) }
                    assertEquals(before, preferences.snapshot())
                }

                onNodeWithText("Games").performClick()
                exercise(trail = true) { navigateToNumberTrail() }
                exercise { navigateToDualFocus() }
                exercise { navigateToRotationMatch() }
                exercise { navigateToRuleSwitch() }
                exercise { navigateToWordFlow() }
                exercise { navigateToSymbolCount() }
                runOnIdle { controller.navigate(MemoryGridMenuRoute) }
                exercise { navigateToMemoryGrid(MemoryGridGameMode.Reverse) }
                runOnIdle {
                    controller.popBackStack()
                    controller.navigate(RememberNumberMenuRoute)
                }
                exercise("Start Game!") { navigateToRememberNumber(4, "01") }
                runOnIdle {
                    controller.popBackStack()
                    controller.navigate(KenKozGameMenuRoute)
                }
                exercise("Start Game!") { navigateToKenKozGame(KenKozGameMode.Words) }
                runOnIdle {
                    controller.popBackStack()
                    controller.navigate(BaspaGameMenuRoute)
                }
                exercise("Start Game!") { navigateToBaspaGame(BaspaGameMode.Letter) }
                runOnIdle {
                    controller.popBackStack()
                    controller.popBackStack()
                }
                exercise("Start Game!") { navigateToRememberNumberTraining(4, "01", "daily", 12) }
            }
        } finally {
            owner.viewModelStore.clear()
            stopKoin()
            Locale.setDefault(original)
        }
    }

    private fun exerciseTabs(completed: Boolean) {
        val original = Locale.getDefault()
        val owner =
            object : ViewModelStoreOwner {
                override val viewModelStore = ViewModelStore()
            }
        try {
            stopKoin()
            Locale.setDefault(Locale.ENGLISH)
            runDesktopComposeUiTest(width = 320, height = 640) {
                val preferences = Preferences()
                val platform = listOf(module { single<AppPreferences> { preferences } })
                if (completed) {
                    val seed = koinApplication { modules(getCommonModules() + platform) }
                    try {
                        val training = seed.koin.get<DailyTrainingRepository>()
                        training.ensureTodayTraining().entries.forEach {
                            training.completeEntry(it.id, it.requiredScore)
                        }
                    } finally {
                        seed.close()
                    }
                }
                val common = getCommonModules()
                val reminders = ReminderHomeActions()
                lateinit var state: OquTurboAppState
                setContent {
                    CompositionLocalProvider(LocalViewModelStoreOwner provides owner) {
                        state = rememberOquTurboAppState()
                        ReminderHomeNavigation(reminders, state)
                        App(state, common, platform)
                    }
                }
                val tab = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)
                val controller = runOnIdle { state.navController }
                val home = runOnIdle { controller.currentBackStackEntry!! }
                assertTrue(home.destination.hasRoute<HomeRoute>())
                if (completed) {
                    val count = hasText("COMPLETED: 3 / 3")
                    waitUntil(timeoutMillis = 10_000) { onAllNodes(count).fetchSemanticsNodes().isNotEmpty() }
                    val before = preferences.snapshot()
                    onNode(hasScrollAction()).performScrollToNode(hasText("Explore games"))
                    onNodeWithText("Explore games").performClick()
                    onNode(tab and hasText("Games")).assertIsSelected()
                    runOnIdle {
                        assertTrue(controller.currentDestination!!.hasRoute<GamesRoute>())
                        assertTrue(controller.popBackStack())
                    }
                    runOnIdle { assertSame(home, controller.currentBackStackEntry) }
                    onNode(tab and hasText("Today")).assertIsSelected()
                    onNode(hasScrollAction()).performScrollToNode(count)
                    onNode(count).assertIsDisplayed()
                    for (action in listOf("Back to Today", "Explore games")) {
                        runOnIdle {
                            controller.navigateToRememberNumberTraining(4, "01", "finished", 12)
                            controller.continueDailyTraining<RememberNumberRoute>(null)
                            val summary = controller.currentBackStackEntry!!
                            assertTrue(summary.destination.hasRoute<DailyTrainingCompleteRoute>())
                            controller.continueDailyTraining<RememberNumberRoute>(null)
                            assertSame(summary, controller.currentBackStackEntry)
                        }
                        waitUntil(timeoutMillis = 10_000) {
                            onAllNodes(hasText("Training complete!")).fetchSemanticsNodes().isNotEmpty()
                        }
                        onNode(hasScrollAction()).performScrollToNode(hasText(action))
                        onNodeWithText(action).performClick()
                        if (action == "Explore games") {
                            runOnIdle {
                                assertTrue(controller.currentDestination!!.hasRoute<GamesRoute>())
                                assertTrue(controller.popBackStack())
                            }
                        }
                        runOnIdle { assertSame(home, controller.currentBackStackEntry) }
                    }
                    assertEquals(before, preferences.snapshot())
                    return@runDesktopComposeUiTest
                }
                onRoot().performKeyInput { pressKey(Key.Tab) }
                onAllNodes(tab and isFocused()).assertCountEquals(0)
                onNode(isFocused()).assertIsDisplayed()
                val roots =
                    listOf(
                        "Today" to HomeRoute::class,
                        "Games" to GamesRoute::class,
                        "Progress" to StatsRoute::class,
                        "Profile" to ProfileRoute::class,
                    )
                for ((label, route) in roots) {
                    val item = onNode(tab and hasText(label))
                    item.assertIsDisplayed().performClick()
                    item.assertIsSelected()
                    onAllNodes(tab and isSelected()).assertCountEquals(1)
                    val root = runOnIdle { controller.currentBackStackEntry!! }
                    assertTrue(root.destination.hasRoute(route))
                    item.performClick()
                    runOnIdle {
                        assertSame(root, controller.currentBackStackEntry)
                        assertEquals(1, controller.currentBackStack.value.count { it.destination.hasRoute(route) })
                    }
                    when (route) {
                        GamesRoute::class -> runOnIdle { controller.navigate(RememberNumberMenuRoute) }
                        ProfileRoute::class -> runOnIdle { controller.navigate(ProfileSettingsRoute) }
                        else -> continue
                    }
                    onAllNodes(tab).assertCountEquals(0)
                    runOnIdle { assertTrue(controller.popBackStack()) }
                    runOnIdle { assertSame(root, controller.currentBackStackEntry) }
                    item.assertIsSelected()
                }
                runOnIdle { assertTrue(controller.popBackStack()) }
                runOnIdle { assertSame(home, controller.currentBackStackEntry) }
                onNode(tab and hasText("Today")).assertIsSelected()

                waitUntil(timeoutMillis = 10_000) {
                    onAllNodes(hasText("Start Training")).fetchSemanticsNodes().isNotEmpty()
                }
                val before = preferences.snapshot()
                repeat(2) { attempt ->
                    onNode(hasScrollAction()).performScrollToNode(hasText("Start Training"))
                    onNodeWithText("Start Training").performClick()
                    onAllNodes(tab).assertCountEquals(0)
                    runOnIdle {
                        if (attempt == 0) assertTrue(controller.popBackStack()) else reminders.offer()
                    }
                    runOnIdle { assertSame(home, controller.currentBackStackEntry) }
                    onNode(tab and hasText("Today")).assertIsSelected()
                    assertEquals(before, preferences.snapshot())
                }
            }
        } finally {
            owner.viewModelStore.clear()
            stopKoin()
            Locale.setDefault(original)
        }
    }

    private class Preferences : AppPreferences {
        private val values = ConcurrentHashMap<String, MutableStateFlow<String?>>()

        init {
            values["language"] = MutableStateFlow("en")
        }

        fun snapshot() = values.mapValues { it.value.value }.filterValues { it != null }

        override fun getString(key: String) = values.getOrPut(key) { MutableStateFlow(null) }

        override suspend fun setString(key: String, value: String) {
            getString(key).value = value
        }

        override fun getInt(key: String) = flowOf<Int?>(null)

        override fun getBoolean(key: String) = flowOf(false)

        override suspend fun setInt(key: String, value: Int) = error("No completed game")

        override suspend fun setBoolean(key: String, value: Boolean) = error("No settings changed")
    }
}
