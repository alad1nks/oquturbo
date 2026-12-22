package com.alad1nks.oquturbo.shared

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import com.alad1nks.oquturbo.core.data.repository.DailyTrainingRepository
import com.alad1nks.oquturbo.core.data.repository.GameActivityRepository
import com.alad1nks.oquturbo.core.storage.common.AppPreferences
import com.alad1nks.oquturbo.feature.baspagame.di.BaspaGameModule
import com.alad1nks.oquturbo.feature.baspagame.model.BaspaGameContent
import com.alad1nks.oquturbo.feature.baspagame.model.BaspaGameMode
import com.alad1nks.oquturbo.feature.remembernumber.navigation.navigateToRememberNumber
import com.alad1nks.oquturbo.shared.ui.OquTurboAppState
import com.alad1nks.oquturbo.shared.ui.rememberOquTurboAppState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.koin.core.context.stopKoin
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import org.koin.mp.KoinPlatform
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes

@OptIn(ExperimentalTestApi::class)
class DailyJourneyTest {
    @Test
    fun dailyRetryLeaveResumeAndReload() {
        val preferences = JourneyPreferences()
        launch(preferences) {
            await(hasText("Level 5 · 470 / 500 XP"))
            click("Start Training")
            click("Start Game!")
            classic(9)
            val retry = button("Score at least 12 points to continue")
            await(retry)
            checkProgress(0, listOf(9))
            onNode(retry).performClick()
            classic(12)
            await(button("Goal reached"))
            checkProgress(1, listOf(9, 12))
            back()
            await(hasText("COMPLETED: 1 / 3"))
            val beforeExit = preferences.snapshot()
            click("Resume Wide Eye")
            click("Start Game!")
            await(hasText("Remember where each word appears."))
            if (onAllNodes(isFocused()).fetchSemanticsNodes().isEmpty()) {
                onRoot().performKeyInput { pressKey(Key.Tab) }
            }
            onRoot().performKeyInput { pressKey(Key.Escape) }
            click("Leave")
            await(button("Resume Wide Eye"))
            assertEquals(beforeExit, preferences.snapshot())
            click("Resume Wide Eye")
            click("Start Game!")
            words()
            await(button("Continue"))
            checkProgress(2, listOf(9, 12, 7))
            click("Continue")
            click("Start Game!")
            val tap =
                SemanticsMatcher("active stimulus") {
                    it.config.getOrNull(SemanticsActions.OnClick)?.label == "Tap the screen if it matches"
                }
            repeat(8) {
                await(tap)
                onNode(tap).performClick()
            }
            // Missing the ninth match ends the session normally.
            click("Goal reached")
            await(hasText("Training complete!"))
            click("Back to Today")
            await(hasText("Today’s training completed"))
            checkProgress(3, listOf(9, 12, 7, 8))
        }
        launch(JourneyPreferences(preferences.snapshot())) {
            await(hasText("Today’s training completed"))
            await(hasText("Level 6 · 6 / 500 XP"))
            checkProgress(3, listOf(9, 12, 7, 8))
        }
    }

    @Test
    fun qualifyingIndependentClassicDoesNotAdvanceToday() {
        launch(JourneyPreferences()) { state ->
            await(button("Start Training"))
            runOnIdle { state.navController.navigateToRememberNumber(4, "0123456789") }
            click("Start Game!")
            classic(12)
            await(button("Try Again?"))
            checkProgress(0, listOf(12))
        }
    }

    @Test
    fun illustrativeScoresAwardOnlyCorrectAnswerXpOnToday() {
        // Classic currently awards one point per correct answer. Keep the prototype's
        // alternative scores in a presentation fixture, separate from actual play.
        launch(JourneyPreferences()) {
            await(hasText("Level 5 · 470 / 500 XP"))
            runBlocking {
                val activity = KoinPlatform.getKoin().get<GameActivityRepository>()
                val training = KoinPlatform.getKoin().get<DailyTrainingRepository>()
                val entries = requireNotNull(training.observeTodayTraining().first()).entries
                val attempts = listOf(entries.first()) + entries
                val scores = listOf(9, 12, 7, 8)
                val correct = listOf(6, 8, 7, 8)
                attempts.forEachIndexed { index, entry ->
                    activity.recordCompletedSession(
                        game = entry.game,
                        mode = entry.mode,
                        score = scores[index],
                        correctAnswers = correct[index],
                        durationMillis = 42_000,
                        isNewRecord = false,
                    )
                }
                val sessions = activity.observeSessions().first()
                assertEquals(scores, sessions.map { it.score })
                assertEquals(29, sessions.sumOf { it.correctAnswers })
            }
            await(hasText("Level 5 · 499 / 500 XP"))
        }
    }

    private fun checkProgress(done: Int, scores: List<Int>) =
        runBlocking {
            val training = KoinPlatform.getKoin().get<DailyTrainingRepository>()
            val entries = requireNotNull(training.observeTodayTraining().first()).entries
            assertEquals(List(3) { it < done }, entries.map { it.isCompleted })
            assertEquals(if (done == 3) 1 else 0, training.observeProgress().first().totalCompletedTrainings)
            val activity = KoinPlatform.getKoin().get<GameActivityRepository>()
            val sessions = activity.observeSessions().first()
            assertEquals(scores, sessions.map { it.score })
            assertEquals(scores, sessions.map { it.correctAnswers })
            assertEquals(entries.map { it.mode }.take(done.coerceAtLeast(1)), sessions.map { it.mode }.distinct())
            assertTrue(sessions.none { it.isNewRecord })
            val bests = activity.observeRecords().first().associate { it.mode to it.score }
            assertEquals(listOf(14, 9, 10), entries.map { bests[it.mode] })
            assertEquals(2470 + scores.sum(), activity.observeProgress().first().totalXp)
        }

    private fun ComposeUiTest.classic(score: Int) {
        val digits =
            SemanticsMatcher("four spaced digits") {
                it.config.getOrNull(SemanticsProperties.ContentDescription)?.singleOrNull()
                    ?.matches(Regex("[0-9]( [0-9]){3}")) == true
            }
        repeat(score + 1) { round ->
            await(digits)
            val prompt = onNode(digits).fetchSemanticsNode().config[SemanticsProperties.ContentDescription].single()
            val answer = prompt.replace(" ", "")
            await(hasSetTextAction())
            val wrong = if (answer == "0000") "1111" else "0000"
            onNode(hasSetTextAction()).performTextInput(if (round == score) wrong else answer)
        }
    }

    private fun ComposeUiTest.words() {
        val questions = listOf("on top", "on the left", "on the right", "below").map { "Which word was $it?" }
        repeat(8) { round ->
            await(hasText("Remember where each word appears."))
            val display = labels()
            await(hasText("Which word was", substring = true))
            val choices = labels(hasClickAction())
            // The cross is composed top, left, right, bottom. Answer buttons are shuffled.
            val words = display.filter { it in choices }
            assertEquals(4, words.size)
            val index = questions.indexOf(labels().single { it in questions })
            click(words[if (round < 7) index else (index + 1) % 4])
        }
    }

    private fun ComposeUiTest.labels(
        filter: SemanticsMatcher = SemanticsMatcher.keyIsDefined(SemanticsProperties.Text),
    ) =
        onAllNodes(filter).fetchSemanticsNodes().flatMap { node ->
            node.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text }
        }

    private fun ComposeUiTest.await(matcher: SemanticsMatcher) {
        try {
            waitUntil(timeoutMillis = 10_000) { onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }
        } catch (timeout: androidx.compose.ui.test.ComposeTimeoutException) {
            throw AssertionError("Expected $matcher, saw ${labels()}", timeout)
        }
    }

    private fun button(label: String) = hasText(label) and hasClickAction() and isEnabled()

    private fun ComposeUiTest.click(label: String) {
        await(button(label))
        onNode(button(label)).performClick()
    }

    private fun ComposeUiTest.back() {
        onNode(hasContentDescription("Back")).performClick()
    }

    private fun launch(preferences: JourneyPreferences, journey: ComposeUiTest.(OquTurboAppState) -> Unit) {
        val original = Locale.getDefault()
        val owner =
            object : ViewModelStoreOwner {
                override val viewModelStore = ViewModelStore()
            }
        try {
            stopKoin()
            Locale.setDefault(Locale.ENGLISH)
            runDesktopComposeUiTest(width = 420, height = 940, testTimeout = 3.minutes) {
                val platform = listOf(module { single<AppPreferences> { preferences } })
                val common = getCommonModules() - BaspaGameModule + fourLetters()
                lateinit var state: OquTurboAppState
                setContent {
                    CompositionLocalProvider(LocalViewModelStoreOwner provides owner) {
                        state = rememberOquTurboAppState()
                        App(state, common, platform)
                    }
                }
                waitForIdle()
                journey(state)
            }
        } finally {
            owner.viewModelStore.clear()
            stopKoin()
            Locale.setDefault(original)
        }
    }

    // The production binding randomizes both the requested length and match/skip decisions.
    @Suppress("INVISIBLE_REFERENCE", "INVISIBLE_MEMBER")
    private fun fourLetters() =
        module {
            viewModel { parameters ->
                com.alad1nks.oquturbo.feature.baspagame.ui.BaspaGameViewModel(
                    mode = parameters.get<BaspaGameMode>(0),
                    content = parameters.get<BaspaGameContent>(1).copy(wordLengths = listOf(4)),
                    trainingEntryId = parameters.get<String?>(2),
                    trainingRequiredScore = parameters.get<Int?>(3),
                    repository = get(),
                    gameActivityRepository = get(),
                    dailyTrainingRepository = get(),
                    chooseMatch = { true },
                )
            }
        }

    private class JourneyPreferences(seed: Map<String, String?>? = null) : AppPreferences {
        private val values = ConcurrentHashMap<String, MutableStateFlow<String?>>()

        init {
            val day = System.currentTimeMillis() / 86_400_000L
            val plan =
                """{"epochDay":$day,"entries":[
                {"id":"$day:NumberSprint:NumberSprintClassic","game":"NumberSprint",
                "mode":"NumberSprintClassic","requiredScore":12},
                {"id":"$day:WideEye:WideEyeWords","game":"WideEye","mode":"WideEyeWords","requiredScore":6},
                {"id":"$day:DontTap:DontTapWordLength","game":"DontTap",
                "mode":"DontTapWordLength","requiredScore":8}]}"""
            val initial =
                mapOf(
                    "language" to "en",
                    "daily_training_v1" to plan,
                    "game_sessions_v1" to """{"totalCorrectAnswers":2470}""",
                )
            (seed ?: initial).forEach { (key, value) -> values[key] = MutableStateFlow(value) }
        }

        fun snapshot() = values.mapValues { it.value.value }

        override fun getString(key: String): Flow<String?> = values.getOrPut(key) { MutableStateFlow(null) }

        override suspend fun setString(key: String, value: String) {
            values.getOrPut(key) { MutableStateFlow(null) }.value = value
        }

        override fun getInt(key: String): Flow<Int?> =
            flowOf(
                when (key) {
                    "remember_number_record_4_0123456789" -> 14
                    "kenkoz_game_record_Words" -> 9
                    "baspa_game_record_WordLength" -> 10
                    else -> null
                },
            )

        override fun getBoolean(key: String): Flow<Boolean?> = flowOf(false)

        override suspend fun setInt(key: String, value: Int) = error("Unexpected record write: $key")

        override suspend fun setBoolean(key: String, value: Boolean) = error("Unexpected settings write: $key")
    }
}
