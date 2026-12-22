@file:Suppress("INVISIBLE_REFERENCE", "INVISIBLE_MEMBER")

package com.alad1nks.oquturbo.shared

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isNotEnabled
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.runDesktopComposeUiTest
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.toRoute
import com.alad1nks.oquturbo.core.data.model.GameId
import com.alad1nks.oquturbo.core.data.model.GameModeId
import com.alad1nks.oquturbo.core.data.model.GameRecord
import com.alad1nks.oquturbo.core.data.model.PlayerProgress
import com.alad1nks.oquturbo.core.data.repository.DailyTrainingRepository
import com.alad1nks.oquturbo.core.data.repository.GameActivityRepository
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.core.storage.common.AppPreferences
import com.alad1nks.oquturbo.core.storage.common.StorageImpl
import com.alad1nks.oquturbo.feature.home.ui.HomeViewModel
import com.alad1nks.oquturbo.feature.memorygrid.model.MemoryGridGame
import com.alad1nks.oquturbo.feature.memorygrid.model.MemoryGridGameMode
import com.alad1nks.oquturbo.feature.memorygrid.model.MemoryGridPhase
import com.alad1nks.oquturbo.feature.memorygrid.model.MemoryGridState
import com.alad1nks.oquturbo.feature.memorygrid.ui.MemoryGridScreen
import com.alad1nks.oquturbo.feature.memorygrid.ui.MemoryGridViewModel
import com.alad1nks.oquturbo.feature.stats.model.StatsGame
import com.alad1nks.oquturbo.feature.stats.model.StatsMode
import com.alad1nks.oquturbo.feature.stats.model.StatsPeriod
import com.alad1nks.oquturbo.feature.stats.navigation.StatsModeDetailRoute
import com.alad1nks.oquturbo.shared.ui.OquTurboAppState
import com.alad1nks.oquturbo.shared.ui.rememberOquTurboAppState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.koin.core.context.stopKoin
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Clock

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class PersonalBestJourneyTest {
    private val preferences = JourneyPreferences()
    private val storage = StorageImpl(preferences)
    private val activity = GameActivityRepository(storage)

    // Keep the same training day if the journey crosses UTC midnight.
    private val trainingClock =
        object : Clock {
            private val started = Clock.System.now()

            override fun now() = started
        }
    private val training = DailyTrainingRepository(storage, trainingClock)
    private val reverse = GameModeId.MemoryGridReverse

    private suspend fun seed() {
        // Lifetime XP predates the retained journal.
        storage.setGameSessionsJson("""{"totalCorrectAnswers":2323}""")

        suspend fun record(mode: GameModeId, score: Int, taps: Int) {
            activity.recordCompletedSession(
                GameId.MemoryGrid,
                mode,
                score = score,
                correctAnswers = taps,
                durationMillis = 60_000,
                isNewRecord = true,
            )
        }

        record(GameModeId.MemoryGridRoute, 13, 88)
        record(reverse, 8, 33)
        record(reverse, 10, 52)
        assertEquals(PlayerProgress(2496, 2496, 5, 496), activity.observeProgress().first())
    }

    private fun sequence(length: Int) = if (length == 3) listOf(0, 4, 8) else (0 until length).toList()

    @Test
    fun reverseRecordAndAbandonedReplayLeaveDailyPlanIntact() {
        val plan =
            runBlocking {
                seed()
                val first = training.ensureTodayTraining().entries.first()
                training.completeEntry(first.id, first.requiredScore)
            }
        assertEquals(listOf(true, false, false), plan.entries.map { it.isCompleted })
        val original = Locale.getDefault()
        val owner =
            object : ViewModelStoreOwner {
                override val viewModelStore = ViewModelStore()
            }
        val dispatcher = UnconfinedTestDispatcher()
        val scheduler = dispatcher.scheduler
        try {
            stopKoin()
            Locale.setDefault(Locale.ENGLISH)
            runDesktopComposeUiTest(width = 390, height = 1000) {
                val common = getCommonModules()
                // Retain the route's mode, real ViewModel, timers, repository and storage wiring.
                val platform =
                    listOf(
                        module {
                            single<AppPreferences> { preferences }
                            single { DailyTrainingRepository(get(), trainingClock) }
                            viewModel { HomeViewModel(get(), get(), trainingClock) }
                            viewModel { parameters ->
                                val mode = parameters.get<MemoryGridGameMode>()
                                val game = MemoryGridGame({ _, length, _ -> sequence(length) }, mode)
                                MemoryGridViewModel(mode, get(), game, scheduler.timeSource)
                            }
                        },
                    )
                lateinit var state: OquTurboAppState
                setContent {
                    CompositionLocalProvider(LocalViewModelStoreOwner provides owner) {
                        state = rememberOquTurboAppState()
                        App(state, common, platform)
                    }
                }

                fun awaitText(label: String) {
                    waitUntil(timeoutMillis = 10_000) { onAllNodes(hasText(label)).fetchSemanticsNodes().isNotEmpty() }
                }

                fun click(label: String) {
                    onNodeWithText(label).performScrollTo().assertIsDisplayed().performClick()
                }

                awaitText("Level 5 · 496 / 500 XP")
                awaitText("COMPLETED: 1 / 3")
                onNodeWithText("Games").performClick()
                click("Memory Grid")
                // Install after Compose starts so the game timer is independent of the UI test clock.
                Dispatchers.setMain(dispatcher)
                click("Reverse")
                awaitText("Best: 10")
                click("Start")

                fun advance(millis: Long) {
                    runOnIdle {
                        scheduler.advanceTimeBy(millis)
                        scheduler.runCurrent()
                    }
                }

                for (diagonal in 1..3) {
                    val cell = "Row $diagonal, column $diagonal. Highlighted"
                    val marked = hasContentDescription(cell) and isNotEnabled()
                    onNode(marked).assertIsDisplayed()
                    advance(MemoryGridGame.presentationMillisFor(3))
                }
                for (length in 3..12) {
                    awaitText("Your turn")
                    val width = MemoryGridGame.gridSizeFor(length)
                    for (index in sequence(length).asReversed()) {
                        val cell = "Row ${index / width + 1}, column ${index % width + 1}"
                        onNodeWithContentDescription(cell).assertIsDisplayed().performClick()
                    }
                    val next = length + 1
                    // Allow the 500 ms success feedback, then present every cell in the next round.
                    advance(500 + next * MemoryGridGame.presentationMillisFor(next))
                }
                awaitText("Your turn")
                onNodeWithContentDescription("Row 1, column 1").performClick()
                awaitText("+75 XP")
                onNodeWithText("New record!").assertExists()
                onNodeWithText("Best completed route: 12").assertExists()
                onNodeWithText("Correct taps this session: 75").assertExists()
                click("View history · Reverse")
                runOnIdle {
                    assertEquals(
                        StatsModeDetailRoute(StatsGame.MemoryGrid, StatsMode.Reverse, StatsPeriod.ThirtyDays),
                        state.navController.currentBackStackEntry!!.toRoute<StatsModeDetailRoute>(),
                    )
                }
                onNodeWithText("30 days · Selected").assertIsSelected()
                val series =
                    listOf(8, 10, 12).map { score ->
                        onNodeWithText("· $score pts", substring = true).fetchSemanticsNode().positionInRoot.y
                    }
                assertTrue(series.zipWithNext().all { (a, b) -> a < b })
                onNodeWithText("+75 XP", substring = true).performScrollTo().assertIsDisplayed()
                onNodeWithContentDescription("Back").performClick()
                val savedSessions = runBlocking { activity.observeSessions().first() }
                assertEquals(4, savedSessions.size)
                click("Try again")
                advance(3 * MemoryGridGame.presentationMillisFor(3))
                awaitText("Your turn")
                onNodeWithText("Best: 12").assertExists()
                onRoot().performKeyInput {
                    pressKey(Key.Tab)
                    pressKey(Key.Escape)
                }
                onNodeWithText("Leave").performClick()
                onNodeWithContentDescription("Back").performClick()
                onNodeWithText("Today").performClick()
                awaitText("Level 6 · 71 / 500 XP")
                awaitText("COMPLETED: 1 / 3")
                onNode(hasScrollAction()).performScrollToNode(hasText("12"))
                onNodeWithText("12").assertIsDisplayed()
                onAllNodes(hasText("Reverse")).onFirst().assertIsDisplayed()
                onAllNodes(hasText("Memory Grid")).onFirst().assertIsDisplayed()
                assertEquals(savedSessions, runBlocking { activity.observeSessions().first() })
            }
        } finally {
            owner.viewModelStore.clear()
            stopKoin()
            Dispatchers.resetMain()
            Locale.setDefault(original)
        }
        runBlocking {
            val reloaded = GameActivityRepository(StorageImpl(preferences))
            val sessions = reloaded.observeSessions().first()
            assertEquals(4, sessions.size)
            assertEquals(listOf(8, 10, 12), sessions.filter { it.mode == reverse }.map { it.score })
            val result = sessions.last()
            assertEquals(GameId.MemoryGrid, result.game)
            assertEquals(reverse, result.mode)
            assertTrue(result.isNewRecord)
            assertEquals(75, result.correctAnswers)
            // Ten success pauses plus presentations for lengths 3 through 13, with instantaneous taps.
            assertEquals(47_350L, result.durationMillis)
            assertEquals(
                setOf(
                    GameRecord(GameId.MemoryGrid, reverse, score = 12),
                    GameRecord(GameId.MemoryGrid, GameModeId.MemoryGridRoute, score = 13),
                ),
                reloaded.observeRecords().first().toSet(),
            )
            assertEquals(4L, reloaded.observeTotals().first().sessionCount)
            assertEquals(PlayerProgress(2571, 2571, 6, 71), reloaded.observeProgress().first())
            assertEquals(plan, DailyTrainingRepository(storage, trainingClock).observeTodayTraining().first())
        }
    }

    @Test
    fun illustrativeEightTapResultIsPresentationOnly() {
        val original = Locale.getDefault()
        try {
            Locale.setDefault(Locale.ENGLISH)
            runDesktopComposeUiTest(width = 390, height = 1100) {
                setContent {
                    OquTurboTheme {
                        MemoryGridScreen(
                            MemoryGridState(
                                phase = MemoryGridPhase.GameOver,
                                gridSize = 5,
                                sequence = sequence(13),
                                score = 12,
                                record = 12,
                                isNewRecord = true,
                                saved = true,
                                correctCellCount = 8,
                                completedDurationMillis = 42_000,
                            ),
                            MemoryGridGameMode.Reverse,
                            {},
                            {},
                            {},
                        )
                    }
                }
                onNodeWithText("Best completed route: 12").assertIsDisplayed()
                onNodeWithText("Correct taps this session: 8").assertIsDisplayed()
                onNodeWithText("Duration: 42 seconds").assertIsDisplayed()
                onNodeWithText("+8 XP").assertIsDisplayed()
            }
            runBlocking {
                seed()
                activity.recordCompletedSession(GameId.MemoryGrid, reverse, null, 12, 8, 42_000, true)
                assertEquals(PlayerProgress(2504, 2504, 6, 4), activity.observeProgress().first())
            }
        } finally {
            Locale.setDefault(original)
        }
    }

    private class JourneyPreferences : AppPreferences {
        private val values = ConcurrentHashMap<String, MutableStateFlow<String?>>()

        override fun getString(key: String): Flow<String?> = values.getOrPut(key) { MutableStateFlow(null) }

        override suspend fun setString(key: String, value: String) {
            values.getOrPut(key) { MutableStateFlow(null) }.value = value
        }

        override fun getInt(key: String): Flow<Int?> = flowOf(null)

        override fun getBoolean(key: String): Flow<Boolean?> = flowOf(false)

        override suspend fun setInt(key: String, value: Int) = error("Unexpected integer write")

        override suspend fun setBoolean(key: String, value: Boolean) = error("Unexpected boolean write")
    }
}
