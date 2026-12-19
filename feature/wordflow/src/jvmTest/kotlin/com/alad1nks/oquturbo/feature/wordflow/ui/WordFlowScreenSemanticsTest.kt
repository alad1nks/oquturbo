package com.alad1nks.oquturbo.feature.wordflow.ui

import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.feature.wordflow.model.WordFlowFailure
import com.alad1nks.oquturbo.feature.wordflow.model.WordFlowPhase
import com.alad1nks.oquturbo.feature.wordflow.model.WordFlowPrompt
import com.alad1nks.oquturbo.feature.wordflow.model.WordFlowRound
import com.alad1nks.oquturbo.feature.wordflow.model.WordFlowState
import com.alad1nks.oquturbo.feature.wordflow.model.WordFlowTier
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class WordFlowScreenSemanticsTest {
    @Test
    fun compactPauseConcealsChallengeAndResumeRestoresControlsWithScrolling() =
        runComposeUiTest {
            val state = mutableStateOf(activeState())
            var pauses = 0
            var resumes = 0
            var backs = 0
            var choices = 0
            setContent {
                OquTurboTheme {
                    WordFlowScreen(
                        state.value,
                        {},
                        { choices++ },
                        { backs++ },
                        modifier = Modifier.requiredSize(320.dp, 420.dp),
                        onPauseClick = {
                            pauses++
                            state.value = state.value.copy(game = state.value.game.copy(phase = WordFlowPhase.Paused))
                        },
                        onResumeClick = {
                            resumes++
                            state.value = state.value.copy(game = state.value.game.copy(phase = WordFlowPhase.Active))
                        },
                    )
                }
            }
            onNodeWithContentDescription("Pause").assertIsEnabled().performClick()
            assertEquals(1, pauses)
            onNodeWithText("Paused").assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
            onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
                .assertCountEquals(1)
            for (unmerged in listOf(false, true)) {
                for (text in listOf("book", "window", "spoon", "Time")) {
                    onNodeWithText(text, useUnmergedTree = unmerged).assertDoesNotExist()
                }
                onAllNodes(hasContentDescription("Sentence", substring = true), useUnmergedTree = unmerged)
                    .assertCountEquals(0)
                onAllNodes(hasContentDescription("seconds", substring = true), useUnmergedTree = unmerged)
                    .assertCountEquals(0)
                onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo), unmerged)
                    .assertCountEquals(0)
            }
            onNodeWithText("Score").assertExists()
            onNodeWithText("Record").assertExists()
            onNodeWithContentDescription("Back").performClick()
            assertEquals(1, backs)
            onNodeWithText("Resume").performScrollTo().assertIsDisplayed().assertIsEnabled().performClick()
            assertEquals(1, resumes)
            onNodeWithText("spoon").performScrollTo().assertIsDisplayed().performClick()
            assertEquals(1, choices)
            onNodeWithContentDescription("Pause").performScrollTo().assertIsDisplayed()
            onNodeWithText("Resume").assertDoesNotExist()
        }

    @Test
    fun standalonePausedOmitsBackAndNonActiveStatesOmitPause() =
        runComposeUiTest {
            val state = mutableStateOf(activeState())
            setContent { OquTurboTheme { WordFlowScreen(state.value, {}, {}, null) } }
            for (phase in listOf(
                WordFlowPhase.Ready,
                WordFlowPhase.CorrectFeedback,
                WordFlowPhase.Result,
                WordFlowPhase.Paused,
            )) {
                runOnIdle { state.value = state.value.copy(game = state.value.game.copy(phase = phase)) }
                onNodeWithContentDescription("Pause").assertDoesNotExist()
                onNodeWithContentDescription("Back").assertDoesNotExist()
            }
            onNodeWithText("Resume").assertIsEnabled()
        }

    @Test
    fun compactLargeTextLongScoresDoNotOverlapAndReadyActionRemainsReachable() =
        runComposeUiTest {
            var starts = 0
            setContent {
                val density = LocalDensity.current
                CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 1.5f)) {
                    OquTurboTheme {
                        WordFlowScreen(
                            state =
                                WordFlowUiState(
                                    game = WordFlowState(score = 2147483647),
                                    record = 2147483646,
                                    isRecordLoading = false,
                                ),
                            onStartClick = { starts++ },
                            onChoiceClick = {},
                            onBackClick = {},
                            modifier = Modifier.requiredSize(320.dp, 640.dp),
                        )
                    }
                }
            }
            for (value in listOf("2147483647", "2147483646")) {
                val layouts = mutableListOf<TextLayoutResult>()
                onNodeWithText(value).performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
                assertEquals(1, layouts.single().lineCount, "A numeric value must remain one readable number")
                assertTrue(
                    layouts.single().size.width <= onNodeWithText(value).fetchSemanticsNode().boundsInRoot.width,
                    "The complete number must fit without horizontal scrolling",
                )
            }
            val score = onNodeWithText("2147483647").fetchSemanticsNode().boundsInRoot
            val record = onNodeWithText("2147483646").fetchSemanticsNode().boundsInRoot
            assertTrue(score.bottom <= record.top, "Long record must flow below the score")
            val ready = onNodeWithText("Word Flow").fetchSemanticsNode().boundsInRoot
            assertTrue(record.bottom < ready.top, "The ready panel must clear the measured header")
            onNodeWithText("Start").performScrollTo().assertIsDisplayed().assertIsEnabled().performClick()
            assertEquals(1, starts)
        }

    @Test
    fun compactKazakhActiveKeepsAllThreeAnswersVisibleWithoutScrolling() {
        checkKazakhPrompt(1f)
    }

    @Test
    fun enlargedKazakhPromptGrowsAndFitsWithAllChoicesAfterScrolling() {
        var previousSize = 0f
        for (scale in listOf(1f, 1.15f, 1.3f, 1.5f)) {
            val size = checkKazakhPrompt(scale)
            assertTrue(size > previousSize, "Prompt must grow at scale $scale")
            previousSize = size
        }
    }

    private fun checkKazakhPrompt(scale: Float): Float {
        var sizePx = 0f
        val previousLocale = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("kk"))
            runSkikoComposeUiTest(size = Size(320f, 844f), density = Density(1f, fontScale = scale)) {
                val prompt =
                    WordFlowPrompt(
                        "compact-kk",
                        WordFlowTier.Hard,
                        "Өлшемдер әртүрлі болғандықтан, зерттеушілер қорытындыны қосымша деректер %1\$s дейін алдын ала деп санады.",
                        "жиналғанға",
                        listOf("жоғалғанға", "ұмытылғанға"),
                    )
                setContent {
                    OquTurboTheme {
                        WordFlowScreen(
                            WordFlowUiState(
                                game =
                                    WordFlowState(
                                        phase = WordFlowPhase.Active,
                                        score = 20,
                                        correctAnswers = 20,
                                        round =
                                            WordFlowRound(
                                                prompt,
                                                listOf("жоғалғанға", "жиналғанға", "ұмытылғанға"),
                                                6_000,
                                                4_000,
                                            ),
                                    ),
                                record = 25,
                                locale = "kk",
                                isRecordLoading = false,
                            ),
                            {},
                            {},
                            {},
                        )
                    }
                }
                onNodeWithText("Ұпай").assertIsDisplayed()
                val sentence = onNodeWithText(prompt.sentenceWithBlank("_____"))
                val layouts = mutableListOf<TextLayoutResult>()
                sentence.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
                val input = layouts.single().layoutInput
                sizePx = with(input.density) { input.style.fontSize.toPx() }
                if (scale > 1f) {
                    onNodeWithText("ұмытылғанға").performScrollTo()
                    sentence.assertIsDisplayed()
                    val node = sentence.fetchSemanticsNode()
                    assertEquals(node.size.height.toFloat(), node.boundsInRoot.height, 1f)
                }
                for (answer in listOf("жоғалғанға", "жиналғанға", "ұмытылғанға")) {
                    val node = onNodeWithText(answer).assertIsDisplayed()
                    assertTrue(node.fetchSemanticsNode().boundsInRoot.bottom <= 844f)
                }
            }
        } finally {
            Locale.setDefault(previousLocale)
        }
        return sizePx
    }

    @Test
    fun enlargedFeedbackLocksChoicesAndReviewDistinguishesMistakesFromTimeouts() =
        runSkikoComposeUiTest(size = Size(320f, 640f)) {
            val active = activeState()
            val state = mutableStateOf(active)
            var selected = ""
            setContent {
                CompositionLocalProvider(LocalDensity provides Density(1f, fontScale = 1.5f)) {
                    OquTurboTheme(darkTheme = true) {
                        WordFlowScreen(state.value, { state.value = active }, { selected = it }, {})
                    }
                }
            }
            val action = SemanticsMatcher.keyNotDefined(SemanticsProperties.Selected)
            onNodeWithContentDescription("Pause").assert(action)
            onNodeWithText("spoon").assert(SemanticsMatcher.expectValue(SemanticsProperties.Selected, false))
            onNodeWithText("spoon").performScrollTo().assertIsDisplayed().performClick()
            assertEquals("spoon", selected)
            runOnIdle {
                state.value =
                    active.copy(
                        game = active.game.copy(phase = WordFlowPhase.CorrectFeedback, selectedAnswer = "book"),
                    )
            }
            onNodeWithContentDescription("book. Correct").assertIsNotEnabled()
            onNodeWithText("window").assertIsNotEnabled()
            for (failure in listOf(WordFlowFailure.Wrong, WordFlowFailure.Timeout)) {
                val wrong = failure == WordFlowFailure.Wrong
                runOnIdle {
                    state.value =
                        active.copy(
                            game =
                                active.game.copy(
                                    phase = WordFlowPhase.Result,
                                    failure = failure,
                                    selectedAnswer = if (wrong) "spoon" else null,
                                ),
                        )
                }
                onNodeWithText(if (wrong) "Not quite" else "Time’s up").performScrollTo().assertIsDisplayed()
                onNodeWithContentDescription(
                    "book. Correct answer",
                ).performScrollTo().assertIsDisplayed().assertIsNotEnabled()
                if (wrong) {
                    onNodeWithContentDescription(
                        "spoon. Your answer",
                    ).performScrollTo().assertIsDisplayed().assertIsNotEnabled()
                } else {
                    onNodeWithText("Your answer").assertDoesNotExist()
                }
                onNodeWithText("The reader closed the book.").performScrollTo().assertIsDisplayed()
                onNodeWithText("Back").assert(action)
                onNodeWithText("Replay").performScrollTo().assertIsDisplayed().performClick()
                onNodeWithContentDescription("Pause").assertIsDisplayed()
            }
        }

    @Test
    fun activeKeyboardMapsEachPressOnceAndKeepsFocusOnResize() {
        for (hub in listOf(false, true)) {
            runSkikoComposeUiTest(size = Size(800f, 680f)) {
                val answers = mutableListOf<String>()
                val active = activeState()
                val state = mutableStateOf(active)
                val wide = mutableStateOf(false)
                setContent {
                    OquTurboTheme {
                        WordFlowScreen(
                            state.value,
                            {},
                            { answers.add(it) },
                            if (hub) ({}) else null,
                            modifier =
                                if (wide.value) {
                                    Modifier.requiredSize(
                                        800.dp,
                                        320.dp,
                                    )
                                } else {
                                    Modifier.requiredSize(320.dp, 680.dp)
                                },
                        )
                    }
                }
                onNodeWithText("window").assertIsFocused()
                onRoot().performKeyInput {
                    keyDown(Key.One)
                    advanceEventTime(800)
                    keyUp(Key.One)
                    pressKey(Key.Two)
                    pressKey(Key.Three)
                    pressKey(Key.NumPad1)
                    pressKey(Key.NumPad2)
                    pressKey(Key.NumPad3)
                    keyDown(Key.ShiftLeft)
                    pressKey(Key.One)
                    keyUp(Key.ShiftLeft)
                    pressKey(Key.Tab)
                }
                onNodeWithText("book").assertIsFocused()
                runOnIdle { wide.value = true }
                onNodeWithText("book").assertIsFocused()
                onRoot().performKeyInput {
                    pressKey(Key.Enter)
                    pressKey(Key.Spacebar)
                    keyDown(Key.Two)
                }
                runOnIdle {
                    state.value =
                        active.copy(
                            game = active.game.copy(phase = WordFlowPhase.CorrectFeedback, selectedAnswer = "book"),
                        )
                }
                // The active choice lost focus before the physical key was released.
                onRoot().performKeyInput {
                    keyUp(Key.Two)
                    pressKey(Key.One)
                }
                runOnIdle { state.value = active }
                onRoot().performKeyInput { pressKey(Key.Two) }
                waitForIdle()
                val choices = requireNotNull(active.game.round).choices
                assertEquals(choices + choices + List(4) { "book" }, answers)
            }
        }
    }

    @Test
    fun heldDigitFromFeedbackOrModifiedShortcutRequiresFreshPress() =
        runSkikoComposeUiTest(size = Size(320f, 680f)) {
            val active = activeState()
            val feedback = active.game.copy(phase = WordFlowPhase.CorrectFeedback, selectedAnswer = "book")
            val state = mutableStateOf(active.copy(game = feedback))
            val answers = mutableListOf<String>()
            setContent {
                OquTurboTheme {
                    WordFlowScreen(state.value, {}, { answers.add(it) }, null)
                }
            }
            onRoot().performKeyInput { keyDown(Key.One) }
            runOnIdle { state.value = active }
            onNodeWithText("window").assertIsFocused()
            onRoot().performKeyInput {
                advanceEventTime(800)
                keyUp(Key.One)
                pressKey(Key.One)
                keyDown(Key.ShiftLeft)
                keyDown(Key.NumPad2)
                keyUp(Key.ShiftLeft)
                advanceEventTime(800)
                keyUp(Key.NumPad2)
                pressKey(Key.NumPad2)
            }
            waitForIdle()
            assertEquals(listOf("window", "book"), answers)
        }

    @Test
    fun releaseOnResultDoesNotBlockFirstPressOnReplay() =
        runSkikoComposeUiTest(size = Size(320f, 680f)) {
            val active = activeState()
            val state = mutableStateOf(active)
            val answers = mutableListOf<String>()
            setContent {
                OquTurboTheme {
                    WordFlowScreen(
                        state.value,
                        onStartClick = { state.value = active },
                        onChoiceClick = { answer ->
                            answers.add(answer)
                            state.value =
                                active.copy(
                                    game =
                                        active.game.copy(
                                            phase = WordFlowPhase.Result,
                                            failure = WordFlowFailure.Wrong,
                                            selectedAnswer = answer,
                                        ),
                                )
                        },
                        onBackClick = null,
                    )
                }
            }
            onRoot().performKeyInput { keyDown(Key.One) }
            onNodeWithText("Not quite").assertIsDisplayed()
            onRoot().performKeyInput { keyUp(Key.One) }
            onNodeWithText("Replay").performScrollTo().performClick()
            onNodeWithText("window").assertIsFocused()
            onRoot().performKeyInput { pressKey(Key.One) }
            waitForIdle()
            assertEquals(listOf("window", "window"), answers)
        }

    @Test
    fun longLocalizedRoundsKeepPromptAndAnswersInViewThroughFeedback() {
        val previousLocale = Locale.getDefault()
        try {
            for (locale in listOf("en", "ru", "kk")) {
                Locale.setDefault(Locale.forLanguageTag(locale))
                for (size in listOf(Size(320f, 680f), Size(800f, 320f))) {
                    runSkikoComposeUiTest(size = size, density = Density(1f, 1.5f)) {
                        val active = longWordFlowPreview(locale)
                        val round = requireNotNull(active.game.round)
                        val state = mutableStateOf(active)
                        setContent {
                            OquTurboTheme(darkTheme = false, languageCode = locale) {
                                WordFlowScreen(state.value, {}, {}, {})
                            }
                        }

                        fun bounds() =
                            (listOf(round.prompt.sentenceWithBlank("_____")) + round.choices).mapIndexed {
                                index,
                                text,
                                ->
                                val node = onNodeWithText(text).assertIsDisplayed().fetchSemanticsNode()
                                val rect = node.boundsInRoot
                                assertEquals(node.size.height.toFloat(), rect.height, 1f, text)
                                assertEquals(node.size.width.toFloat(), rect.width, 1f, text)
                                assertTrue(rect.top >= 0f && rect.bottom <= size.height, text)
                                if (index > 0) assertTrue(rect.height >= 48f, text)
                                rect
                            }
                        val before = bounds()
                        assertTrue(before.drop(1).zipWithNext().all { (a, b) -> b.top >= a.bottom + 12 })
                        runOnIdle {
                            state.value =
                                active.copy(
                                    game =
                                        active.game.copy(
                                            phase = WordFlowPhase.CorrectFeedback,
                                            selectedAnswer = round.prompt.correctAnswer,
                                            score = 7,
                                        ),
                                )
                        }
                        assertEquals(before, bounds())
                    }
                }
            }
        } finally {
            Locale.setDefault(previousLocale)
        }
    }

    private fun activeState(): WordFlowUiState {
        val prompt =
            WordFlowPrompt("test", WordFlowTier.Easy, "The reader closed the %1\$s.", "book", listOf("window", "spoon"))
        return WordFlowUiState(
            game =
                WordFlowState(
                    phase = WordFlowPhase.Active,
                    score = 3,
                    correctAnswers = 3,
                    round = WordFlowRound(prompt, listOf("window", "book", "spoon"), 10_000, 7_000),
                ),
            record = 5,
            isRecordLoading = false,
            completedDurationMillis = 1_000,
        )
    }
}
