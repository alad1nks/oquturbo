package com.alad1nks.oquturbo.shared

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.runDesktopComposeUiTest
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.NavDestination.Companion.hasRoute
import com.alad1nks.oquturbo.core.data.repository.DailyTrainingRepository
import com.alad1nks.oquturbo.core.storage.common.AppPreferences
import com.alad1nks.oquturbo.feature.games.navigation.GamesRoute
import com.alad1nks.oquturbo.feature.home.navigation.DailyTrainingCompleteRoute
import com.alad1nks.oquturbo.feature.home.navigation.HomeRoute
import com.alad1nks.oquturbo.feature.profile.navigation.ProfileRoute
import com.alad1nks.oquturbo.feature.profile.navigation.ProfileSettingsRoute
import com.alad1nks.oquturbo.feature.remembernumber.navigation.RememberNumberRoute
import com.alad1nks.oquturbo.feature.remembernumber.navigation.navigateToRememberNumberTraining
import com.alad1nks.oquturbo.feature.remembernumbermenu.navigation.RememberNumberMenuRoute
import com.alad1nks.oquturbo.feature.stats.navigation.StatsRoute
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
