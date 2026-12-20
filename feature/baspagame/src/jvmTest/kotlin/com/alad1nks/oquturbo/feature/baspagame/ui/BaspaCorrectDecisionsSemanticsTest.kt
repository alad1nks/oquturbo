package com.alad1nks.oquturbo.feature.baspagame.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.runDesktopComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.feature.baspagame.model.BaspaGameMode
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

@OptIn(ExperimentalTestApi::class)
class BaspaCorrectDecisionsSemanticsTest {
    @Test
    fun compactLocalizedSummaryAndActionRemainReachableWhileTrainingReadinessChanges() {
        val originalLocale = Locale.getDefault()
        try {
            listOf(
                Triple("en", "Correct decisions: 123", "Includes correct taps and correctly skipped stimuli."),
                Triple(
                    "ru",
                    "Правильные решения: 123",
                    "Включает правильные нажатия и элементы, которые вы правильно пропустили.",
                ),
                Triple(
                    "kk",
                    "Дұрыс шешімдер: 123",
                    "Дұрыс басулар мен дұрыс өткізіп жіберілген элементтер есептеледі.",
                ),
            ).forEach { (locale, label, explanation) ->
                Locale.setDefault(Locale.forLanguageTag(locale))
                runDesktopComposeUiTest(width = 320, height = 640) {
                    val state =
                        mutableStateOf(
                            BaspaGameUiState(
                                mode = BaspaGameMode.TextColor,
                                phase = BaspaGameUiState.Phase.Mistake,
                                mistakeReason = BaspaMistakeReason.MissedMatch,
                                stimulus = "ҚЫЗЫЛ",
                                targetColorName = "қызыл",
                                stimulusColorName = "қызыл",
                                stimulusColorId = "red",
                                shouldTap = true,
                                score = 24,
                                record = 24,
                                completedCorrectAnswers = 123,
                                isNewRecord = true,
                                trainingRequiredScore = 20,
                            ),
                        )
                    var continues = 0
                    setContent {
                        CompositionLocalProvider(LocalDensity provides Density(1f)) {
                            OquTurboTheme {
                                Box(Modifier.requiredSize(320.dp, 640.dp)) {
                                    BaspaGameScreen(
                                        uiState = state.value,
                                        onBackClick = {},
                                        onPauseClick = {},
                                        onTap = {},
                                        onRestart = {},
                                        onTrainingContinue = { continues++ },
                                    )
                                }
                            }
                        }
                    }
                    listOf(label, explanation).forEach { text ->
                        val node = onNodeWithText(text, useUnmergedTree = true)
                        node.performScrollTo().assertIsDisplayed()
                        val layouts = mutableListOf<TextLayoutResult>()
                        node.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
                        assertFalse(layouts.single().hasVisualOverflow)
                    }
                    val action =
                        when (locale) {
                            "ru" -> "Цель достигнута"
                            "kk" -> "Мақсат орындалды"
                            else -> "Goal reached"
                        }
                    onNodeWithText(action, useUnmergedTree = true).performScrollTo().assertIsDisplayed().performClick()
                    assertEquals(0, continues)
                    runOnIdle { state.value = state.value.copy(isTrainingCompletionReady = true) }
                    onNodeWithText(label, useUnmergedTree = true).performScrollTo().assertIsDisplayed()
                    onNodeWithText(action, useUnmergedTree = true).performScrollTo().performClick()
                    assertEquals(1, continues)
                }
            }
        } finally {
            Locale.setDefault(originalLocale)
        }
    }

    @Test
    fun spaceAnswersConsecutiveMatchesWithoutRetabbingOrCarryingHeldKeys() {
        runDesktopComposeUiTest(width = 320, height = 680) {
            val playing =
                BaspaGameUiState(
                    mode = BaspaGameMode.WordLength,
                    wordLength = 4,
                    phase = BaspaGameUiState.Phase.Playing,
                    stimulus = "book",
                    shouldTap = true,
                )
            val feedback = playing.copy(stimulus = "", previousStimulus = "book", decision = Decision.Tap)
            val state = mutableStateOf(playing)
            var taps = 0
            var pauses = 0
            setContent {
                OquTurboTheme {
                    BaspaGameScreen(state.value, {}, { pauses++ }, { taps++ }, {}, {})
                }
            }
            onRoot().performKeyInput {
                pressKey(Key.Tab)
                pressKey(Key.Spacebar)
            }
            runOnIdle {
                assertEquals(1, taps)
                state.value = feedback
            }
            onRoot().performKeyInput {
                pressKey(Key.Spacebar)
                keyDown(Key.Spacebar)
            }
            runOnIdle { state.value = playing.copy(stimulus = "lake", stimulusRoundId = 1) }
            onRoot().performKeyInput {
                advanceEventTime(800)
                keyUp(Key.Spacebar)
            }
            runOnIdle { assertEquals(1, taps) }
            onRoot().performKeyInput { pressKey(Key.Spacebar) }
            runOnIdle {
                assertEquals(2, taps)
                state.value = feedback.copy(previousStimulus = "lake", stimulusRoundId = 1)
            }
            runOnIdle { state.value = playing.copy(stimulus = "sun", shouldTap = false, stimulusRoundId = 2) }
            onRoot().performKeyInput { keyDown(Key.Spacebar) }
            runOnIdle {
                state.value = feedback.copy(previousStimulus = "sun", decision = Decision.Skip, stimulusRoundId = 2)
            }
            runOnIdle { state.value = playing.copy(stimulusRoundId = 3) }
            onRoot().performKeyInput {
                advanceEventTime(800)
                keyUp(Key.Spacebar)
                pressKey(Key.Tab)
            }
            onRoot().performKeyInput { pressKey(Key.Spacebar) }
            runOnIdle {
                assertEquals(1, pauses)
                assertEquals(2, taps)
            }
        }
    }

    @Test
    fun pauseRetainsFocusThroughFeedbackAndNextRound() {
        val originalLocale = Locale.getDefault()
        try {
            Locale.setDefault(Locale.ENGLISH)
            runDesktopComposeUiTest(width = 720, height = 360) {
                val playing =
                    BaspaGameUiState(
                        mode = BaspaGameMode.WordLength,
                        wordLength = 4,
                        phase = BaspaGameUiState.Phase.Playing,
                        stimulus = "sun",
                    )
                val state = mutableStateOf(playing)
                setContent {
                    OquTurboTheme {
                        BaspaGameScreen(state.value, {}, {}, {}, {}, {})
                    }
                }
                val pause = onNodeWithContentDescription("Pause")
                pause.performSemanticsAction(SemanticsActions.RequestFocus)
                pause.assertIsFocused()
                runOnIdle {
                    state.value = playing.copy(stimulus = "", previousStimulus = "sun", decision = Decision.Skip)
                }
                pause.assertIsFocused()
                runOnIdle {
                    state.value = playing.copy(stimulus = "book", stimulusRoundId = 1)
                }
                pause.assertIsFocused()
            }
        } finally {
            Locale.setDefault(originalLocale)
        }
    }

    @Test
    fun pressStartedDuringFeedbackCannotActivateNextStimulus() {
        runDesktopComposeUiTest(width = 390, height = 844) {
            val state =
                mutableStateOf(
                    BaspaGameUiState(
                        mode = BaspaGameMode.WordLength,
                        wordLength = 4,
                        phase = BaspaGameUiState.Phase.Playing,
                        decision = Decision.Skip,
                        previousStimulus = "sun",
                    ),
                )
            var taps = 0
            setContent {
                OquTurboTheme {
                    BaspaGameScreen(state.value, {}, {}, { taps++ }, {}, {})
                }
            }
            onNodeWithText("sun", useUnmergedTree = true).performTouchInput { down(center) }
            runOnIdle {
                state.value =
                    state.value.copy(
                        stimulus = "book",
                        previousStimulus = "",
                        stimulusRoundId = 1,
                        decision = null,
                    )
            }
            val next = onNodeWithText("book", useUnmergedTree = true)
            next.performTouchInput { up() }
            runOnIdle { assertEquals(0, taps) }
            next.performTouchInput { click() }
            runOnIdle { assertEquals(1, taps) }
        }
    }

    @Test
    fun fourLettersFeedbackKeepsTheTimerAndStimulusInPlace() {
        val originalLocale = Locale.getDefault()
        try {
            Locale.setDefault(Locale.ENGLISH)
            runDesktopComposeUiTest(width = 320, height = 640) {
                val playing =
                    BaspaGameUiState(
                        mode = BaspaGameMode.WordLength,
                        wordLength = 4,
                        stimulus = "book",
                        trainingRequiredScore = 8,
                        phase = BaspaGameUiState.Phase.Playing,
                    )
                val state = mutableStateOf(playing)
                setContent {
                    CompositionLocalProvider(LocalDensity provides Density(1f, 1.5f)) {
                        OquTurboTheme {
                            BaspaGameScreen(state.value, {}, {}, {}, {}, {})
                        }
                    }
                }
                val book = onNodeWithText("book", useUnmergedTree = true).assertIsDisplayed()
                val timer = onNodeWithText("Time left", useUnmergedTree = true).assertIsDisplayed()
                val before = book.fetchSemanticsNode().boundsInRoot
                val timerBounds = timer.fetchSemanticsNode().boundsInRoot
                runOnIdle {
                    state.value =
                        playing.copy(
                            stimulus = "",
                            previousStimulus = "book",
                            decision = Decision.Tap,
                            score = 1,
                            intervalMillis = 1900,
                        )
                }
                onNodeWithText("Tap · +1", useUnmergedTree = true).assertIsDisplayed()
                assertEquals(before, book.fetchSemanticsNode().boundsInRoot)
                assertEquals(timerBounds, timer.fetchSemanticsNode().boundsInRoot)
                runOnIdle {
                    state.value = state.value.copy(previousStimulus = "sun", decision = Decision.Skip)
                }
                onNodeWithText("Skipped", useUnmergedTree = true).assertIsDisplayed()
                assertEquals(timerBounds, timer.fetchSemanticsNode().boundsInRoot)
            }
        } finally {
            Locale.setDefault(originalLocale)
        }
    }

    @Test
    fun completedZeroIsExposedOnlyInResult() {
        val originalLocale = Locale.getDefault()
        try {
            Locale.setDefault(Locale.ENGLISH)
            runDesktopComposeUiTest(width = 320, height = 640) {
                val state =
                    mutableStateOf(
                        BaspaGameUiState(
                            mode = BaspaGameMode.Categories,
                            categoryName = "animals",
                            stimulus = "CAR",
                            isRecordLoaded = true,
                        ),
                    )
                setContent {
                    OquTurboTheme {
                        BaspaGameScreen(
                            uiState = state.value,
                            onBackClick = {},
                            onPauseClick = {},
                            onTap = {},
                            onRestart = {},
                            onTrainingContinue = {},
                        )
                    }
                }
                listOf(
                    BaspaGameUiState.Phase.Initial,
                    BaspaGameUiState.Phase.Playing,
                    BaspaGameUiState.Phase.Paused,
                ).forEach { phase ->
                    runOnIdle { state.value = state.value.copy(phase = phase) }
                    onNodeWithText("Correct decisions:", substring = true).assertDoesNotExist()
                    val stimulus = onNodeWithText("CAR", useUnmergedTree = true)
                    if (phase == BaspaGameUiState.Phase.Playing) {
                        stimulus.assertIsDisplayed()
                    } else {
                        stimulus.assertDoesNotExist()
                    }
                }
                runOnIdle {
                    state.value =
                        state.value.copy(
                            phase = BaspaGameUiState.Phase.Mistake,
                            mistakeReason = BaspaMistakeReason.IncorrectTap,
                            completedCorrectAnswers = 0,
                        )
                }
                onNodeWithText("Correct decisions: 0", useUnmergedTree = true).performScrollTo().assertIsDisplayed()
                onNodeWithText("Includes correct taps and correctly skipped stimuli.", useUnmergedTree = true)
                    .performScrollTo()
                    .assertIsDisplayed()
            }
        } finally {
            Locale.setDefault(originalLocale)
        }
    }
}
