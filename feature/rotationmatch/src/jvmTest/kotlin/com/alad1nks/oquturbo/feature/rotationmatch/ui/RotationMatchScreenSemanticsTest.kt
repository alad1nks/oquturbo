package com.alad1nks.oquturbo.feature.rotationmatch.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.semantics.LiveRegionMode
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
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.feature.rotationmatch.model.RotationMatchAnswer
import com.alad1nks.oquturbo.feature.rotationmatch.model.RotationMatchBoard
import com.alad1nks.oquturbo.feature.rotationmatch.model.RotationMatchDifficulty
import com.alad1nks.oquturbo.feature.rotationmatch.model.RotationMatchFailure
import com.alad1nks.oquturbo.feature.rotationmatch.model.RotationMatchPhase
import com.alad1nks.oquturbo.feature.rotationmatch.model.RotationMatchRound
import com.alad1nks.oquturbo.feature.rotationmatch.model.RotationMatchState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class RotationMatchScreenSemanticsTest {
    @Test
    fun pauseAndResumeCallbacksReplacePuzzleSemanticsAndKeepHubBack() =
        runComposeUiTest {
            val state = mutableStateOf(activeState())
            var pauses = 0
            var resumes = 0
            var backs = 0
            setContent {
                OquTurboTheme {
                    RotationMatchScreen(
                        state = state.value,
                        onStartClick = {},
                        onAnswerClick = { _, _ -> },
                        onBackClick = { backs++ },
                        onPauseClick = {
                            pauses++
                            state.value =
                                state.value.copy(
                                    game = state.value.game.copy(phase = RotationMatchPhase.Paused),
                                )
                        },
                        onResumeClick = {
                            resumes++
                            state.value =
                                state.value.copy(
                                    game = state.value.game.copy(phase = RotationMatchPhase.Active),
                                )
                        },
                    )
                }
            }
            onNodeWithContentDescription("Pause").assertIsEnabled().performClick()
            assertEquals(1, pauses)
            onNodeWithText("Paused").assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
            onNodeWithText("The timer is stopped. Resume when you’re ready.").assertExists()
            onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
                .assertCountEquals(1)
            onAllNodes(
                hasContentDescription("Reference", substring = true),
                useUnmergedTree = true,
            ).assertCountEquals(0)
            onAllNodes(
                hasContentDescription("Candidate", substring = true),
                useUnmergedTree = true,
            ).assertCountEquals(0)
            onNodeWithText("Reference").assertDoesNotExist()
            onNodeWithText("Candidate").assertDoesNotExist()
            onNodeWithText("Match").assertDoesNotExist()
            onNodeWithText("Different").assertDoesNotExist()
            onNodeWithText("Time").assertDoesNotExist()
            onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo)).assertCountEquals(0)
            onNodeWithContentDescription("Pause").assertDoesNotExist()
            onNodeWithContentDescription("Back").performClick()
            assertEquals(1, backs)
            onNodeWithText("Resume").assertIsEnabled().performClick()
            assertEquals(1, resumes)
            onNodeWithContentDescription("Reference, row 1, column 1, filled").assertExists()
            onNodeWithText("Match").assertIsEnabled()
            onNodeWithContentDescription("Pause").assertIsEnabled()
            onNodeWithText("Resume").assertDoesNotExist()
        }

    @Test
    fun pausedStandaloneHasResumeWithoutBack() =
        runComposeUiTest {
            setContent {
                val active = activeState()
                rotationMatchScreen(active.copy(game = active.game.copy(phase = RotationMatchPhase.Paused)))
            }
            onNodeWithText("Resume").assertIsEnabled()
            onNodeWithContentDescription("Back").assertDoesNotExist()
        }

    @Test
    fun loadingStandaloneDisablesStartAndOmitsBack() =
        runComposeUiTest {
            setContent { rotationMatchScreen(RotationMatchUiState(), onBackClick = null) }

            onNodeWithContentDescription("Pause").assertDoesNotExist()
            onNodeWithText("Start").assertIsNotEnabled()
            onNodeWithContentDescription("Back").assertDoesNotExist()
        }

    @Test
    fun readyHubEnablesStartAndExposesBack() =
        runComposeUiTest {
            setContent {
                rotationMatchScreen(
                    RotationMatchUiState(record = 4, isRecordLoading = false),
                    onBackClick = {},
                )
            }

            onNodeWithContentDescription("Pause").assertDoesNotExist()
            onNodeWithText("Start").assertIsEnabled()
            onNodeWithContentDescription("Back").assertExists()
        }

    @Test
    fun activeRoundExposesLocalizedBoardsCellsAndEqualChoices() =
        runComposeUiTest {
            setContent { rotationMatchScreen(activeState()) }

            val left = onNodeWithContentDescription("Reference, 3 by 3 grid").fetchSemanticsNode().boundsInRoot
            val right = onNodeWithContentDescription("Candidate, 3 by 3 grid").fetchSemanticsNode().boundsInRoot
            assertEquals(left.width, left.height)
            assertEquals(left.size, right.size)
            assertEquals(left.top, right.top)
            onNodeWithText("00:10").assertExists()
            onNodeWithContentDescription("Reference, row 1, column 1, filled").assertExists()
            onNodeWithContentDescription("Candidate, row 1, column 1, empty").assertExists()
            onNodeWithText("Match").assertIsEnabled()
            onNodeWithText("Different").assertIsEnabled()
            onNodeWithText("Turn the left grid 90° right.", substring = true).assertDoesNotExist()
            onNodeWithText(
                "The candidate is a reflected pattern, so it is different.",
                substring = true,
            ).assertDoesNotExist()
        }

    @Test
    fun correctFeedbackReplacesChoicesWithExplanation() =
        runComposeUiTest {
            val round = testRound()
            setContent {
                rotationMatchScreen(
                    RotationMatchUiState(
                        game =
                            RotationMatchState(
                                phase = RotationMatchPhase.CorrectFeedback,
                                score = 1,
                                correctAnswers = 1,
                                round = round,
                                selectedAnswer = RotationMatchAnswer.Match,
                            ),
                        record = 4,
                        isRecordLoading = false,
                    ),
                )
            }

            onNodeWithContentDescription("Pause").assertDoesNotExist()
            onNodeWithText("Match").assertDoesNotExist()
            onNodeWithText("Your answer. Match", substring = true).assertExists()
        }

    @Test
    fun wrongResultExplainsMatchFromCorrectAnswerAndLabelsAnswers() =
        runComposeUiTest {
            setContent {
                rotationMatchScreen(
                    resultState(
                        failure = RotationMatchFailure.Wrong,
                        selectedAnswer = RotationMatchAnswer.Different,
                    ),
                )
            }

            onNodeWithText("Your answer. Different", substring = true).assertExists()
            onNodeWithText("Correct answer. Match", substring = true).assertExists()
            onNodeWithText("Turn the left grid 90° right.", substring = true).assertExists()
            onNodeWithText(
                "The candidate is a reflected pattern, so it is different.",
                substring = true,
            ).assertDoesNotExist()
        }

    @Test
    fun wrongResultExplainsDifferentFromCorrectAnswer() =
        runComposeUiTest {
            setContent {
                rotationMatchScreen(
                    resultState(
                        failure = RotationMatchFailure.Wrong,
                        selectedAnswer = RotationMatchAnswer.Match,
                        correctAnswer = RotationMatchAnswer.Different,
                    ),
                )
            }

            onNodeWithText("Your answer. Match", substring = true).assertExists()
            onNodeWithText("Correct answer. Different", substring = true).assertExists()
            onNodeWithText("The candidate is a reflected pattern, so it is different.", substring = true).assertExists()
            onNodeWithText("Turn the left grid 90° right.", substring = true).assertDoesNotExist()
        }

    @Test
    fun timeoutResultExplainsMatchWithoutFabricatingAUserAnswer() =
        runComposeUiTest {
            setContent {
                rotationMatchScreen(
                    resultState(
                        failure = RotationMatchFailure.Timeout,
                        selectedAnswer = null,
                    ),
                )
            }

            onNodeWithContentDescription("Pause").assertDoesNotExist()
            onNodeWithText("Your answer", substring = true).assertDoesNotExist()
            onNodeWithText("Correct answer. Match", substring = true).assertExists()
            onNodeWithText("Turn the left grid 90° right.", substring = true).assertExists()
        }

    @Test
    fun timeoutResultExplanationDependsOnlyOnDifferentCorrectAnswer() =
        runComposeUiTest {
            setContent {
                rotationMatchScreen(
                    resultState(
                        failure = RotationMatchFailure.Timeout,
                        selectedAnswer = null,
                        correctAnswer = RotationMatchAnswer.Different,
                    ),
                )
            }

            onNodeWithContentDescription("Pause").assertDoesNotExist()
            onNodeWithText("Your answer", substring = true).assertDoesNotExist()
            onNodeWithText("Correct answer. Different", substring = true).assertExists()
            onNodeWithText("The candidate is a reflected pattern, so it is different.", substring = true).assertExists()
        }

    @Test
    fun urgencyUsesRemainingWholeSeconds() =
        runComposeUiTest {
            val active = activeState()
            setContent {
                rotationMatchScreen(active.copy(game = active.game.copy(round = testRound(1_001))))
            }
            onNodeWithText("Hurry").assertExists()
            onNodeWithText("00:02").assertExists()
            onNodeWithContentDescription("2 seconds remaining").assertExists()
        }

    @Test
    fun enlargedCountdownFitsWithoutHorizontalScrolling() =
        runComposeUiTest {
            val remaining = mutableStateOf(10_000L)
            val active = activeState()
            setContent {
                CompositionLocalProvider(LocalDensity provides Density(1f, fontScale = 2f)) {
                    Box(Modifier.size(320.dp, 720.dp)) {
                        rotationMatchScreen(active.copy(game = active.game.copy(round = testRound(remaining.value))))
                    }
                }
            }
            val horizontal = SemanticsProperties.HorizontalScrollAxisRange
            for ((millis, text) in listOf(10_000L to "00:10", 2_000L to "00:02", 1_000L to "00:01")) {
                remaining.value = millis
                onNodeWithText(text).assertIsDisplayed()
                val badges = onAllNodes(SemanticsMatcher.keyIsDefined(horizontal), useUnmergedTree = true)
                badges.assertCountEquals(2)
                badges.fetchSemanticsNodes().forEach { assertEquals(0f, it.config[horizontal].maxValue()) }
            }
            onNodeWithContentDescription("Reference, 3 by 3 grid").assertIsDisplayed()
            onNodeWithText("Match").performScrollTo().assertIsDisplayed()
            onNodeWithText("Different").performScrollTo().assertIsDisplayed()
        }

    @Test
    fun shortWindowKeepsTheBoardsAndBothActionsInView() {
        for (scale in listOf(1f, 1.5f, 2f)) {
            runSkikoComposeUiTest(size = Size(800f, 320f), density = Density(1f, scale)) {
                val state = mutableStateOf(activeState())
                setContent { rotationMatchScreen(state.value, {}) }
                for (label in listOf("Match", "Different")) {
                    val node = onNodeWithText(label).fetchSemanticsNode()
                    assertTrue(node.boundsInRoot.height >= 48f, "$label clipped: ${node.boundsInRoot}")
                    assertEquals(node.size.height.toFloat(), node.boundsInRoot.height, 1f)
                }
                val left = onNodeWithContentDescription("Reference, 3 by 3 grid")
                val right = onNodeWithContentDescription("Candidate, 3 by 3 grid")
                val bounds = left.fetchSemanticsNode().boundsInRoot
                assertEquals(bounds.width, bounds.height)
                assertEquals(bounds.size, right.fetchSemanticsNode().boundsInRoot.size)
                runOnIdle {
                    state.value =
                        state.value.copy(
                            game =
                                state.value.game.copy(
                                    phase = RotationMatchPhase.CorrectFeedback,
                                    selectedAnswer = RotationMatchAnswer.Match,
                                ),
                        )
                }
                assertEquals(bounds, left.fetchSemanticsNode().boundsInRoot)
            }
        }
    }

    @Test
    fun keyboardAnswersOncePerFreshUnmodifiedPress() =
        runSkikoComposeUiTest(size = Size(800f, 320f)) {
            val active = activeState()
            val state = mutableStateOf(active)
            val answers = mutableListOf<RotationMatchAnswer>()
            setContent {
                OquTurboTheme { RotationMatchScreen(state.value, {}, { _, answer -> answers.add(answer) }, null) }
            }
            onRoot().performKeyInput {
                pressKey(Key.M)
                keyDown(Key.ShiftLeft)
                keyDown(Key.D)
                keyUp(Key.ShiftLeft)
                advanceEventTime(800)
                keyUp(Key.D)
                keyDown(Key.D)
            }
            waitForIdle()
            assertEquals(listOf(RotationMatchAnswer.Match, RotationMatchAnswer.Different), answers)
            runOnIdle { state.value = active.copy(game = active.game.copy(phase = RotationMatchPhase.Paused)) }
            onRoot().performKeyInput {
                keyUp(Key.D)
                keyDown(Key.M)
            }
            runOnIdle { state.value = active }
            onRoot().performKeyInput {
                advanceEventTime(800)
                keyUp(Key.M)
                pressKey(Key.Tab)
            }
            onNodeWithText("Different").assertIsFocused()
            onRoot().performKeyInput {
                pressKey(Key.Enter)
                pressKey(Key.Spacebar)
            }
            waitForIdle()
            assertEquals(4, answers.size)
            assertEquals(RotationMatchAnswer.Different, answers.last())
        }

    @Test
    fun shortcutStateSurvivesResizeFeedbackAndReplayAndResetsOnBlur() =
        runSkikoComposeUiTest(size = Size(900f, 900f)) {
            val active = activeState()
            val next = active.copy(game = active.game.copy(round = testRound().copy(id = 8)))
            val state = mutableStateOf(active)
            val wide = mutableStateOf(true)
            val focused = mutableStateOf(true)
            val window =
                object : WindowInfo {
                    override val isWindowFocused get() = focused.value
                }
            val ids = mutableListOf<Long>()
            setContent {
                Box(Modifier.onPreviewKeyEvent { !focused.value }) {
                    CompositionLocalProvider(LocalWindowInfo provides window) {
                        OquTurboTheme {
                            RotationMatchScreen(
                                state.value,
                                {},
                                { id, _ -> ids.add(id) },
                                null,
                                if (wide.value) Modifier.size(800.dp, 264.dp) else Modifier.size(390.dp, 844.dp),
                            )
                        }
                    }
                }
            }
            onRoot().performKeyInput { pressKey(Key.Tab) }
            onNodeWithText("Different").assertIsFocused()
            runOnIdle { wide.value = false }
            onNodeWithText("Different").assertIsFocused()
            onRoot().performKeyInput { keyDown(Key.M) }
            runOnIdle { state.value = active.copy(game = active.game.copy(phase = RotationMatchPhase.CorrectFeedback)) }
            waitForIdle()
            runOnIdle { state.value = next }
            onRoot().performKeyInput {
                advanceEventTime(800)
                keyUp(Key.M)
                keyDown(Key.D)
            }
            runOnIdle { state.value = resultState(RotationMatchFailure.Timeout, null) }
            onRoot().performKeyInput { keyUp(Key.D) }
            runOnIdle { state.value = active }
            onRoot().performKeyInput { keyDown(Key.D) }
            runOnIdle { focused.value = false }
            onRoot().performKeyInput { keyUp(Key.D) }
            runOnIdle { focused.value = true }
            onRoot().performKeyInput { pressKey(Key.D) }
            waitForIdle()
            assertEquals(listOf(7L, 8L, 7L, 7L), ids)
        }

    private fun activeState() =
        RotationMatchUiState(
            game = RotationMatchState(phase = RotationMatchPhase.Active, round = testRound()),
            record = 4,
            isRecordLoading = false,
        )

    private fun resultState(
        failure: RotationMatchFailure,
        selectedAnswer: RotationMatchAnswer?,
        correctAnswer: RotationMatchAnswer = RotationMatchAnswer.Match,
    ) = RotationMatchUiState(
        game =
            RotationMatchState(
                phase = RotationMatchPhase.Result,
                round =
                    testRound(
                        remainingTimeMillis = if (failure == RotationMatchFailure.Timeout) 0 else 4_000,
                        correctAnswer = correctAnswer,
                    ),
                selectedAnswer = selectedAnswer,
                failure = failure,
            ),
        record = 4,
        isRecordLoading = false,
        completedDurationMillis = 1_000,
    )

    private fun testRound(
        remainingTimeMillis: Long = 10_000,
        correctAnswer: RotationMatchAnswer = RotationMatchAnswer.Match,
    ) =
        RotationMatchRound(
            reference = RotationMatchBoard(3, setOf(0, 1, 2, 3)),
            candidate =
                if (correctAnswer == RotationMatchAnswer.Match) {
                    RotationMatchBoard(3, setOf(1, 2, 5, 8))
                } else {
                    RotationMatchBoard(3, setOf(2, 5, 7, 8))
                },
            correctAnswer = correctAnswer,
            difficulty = RotationMatchDifficulty.Easy,
            totalTimeMillis = 10_000,
            remainingTimeMillis = remainingTimeMillis,
            id = 7,
        )

    @Composable
    private fun rotationMatchScreen(
        state: RotationMatchUiState,
        onBackClick: (() -> Unit)? = null,
    ) {
        OquTurboTheme {
            RotationMatchScreen(
                state = state,
                onStartClick = {},
                onAnswerClick = { _, _ -> },
                onBackClick = onBackClick,
            )
        }
    }
}
