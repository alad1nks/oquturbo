package com.alad1nks.oquturbo.feature.ruleswitch.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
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
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.feature.ruleswitch.model.RuleSwitchFailure
import com.alad1nks.oquturbo.feature.ruleswitch.model.RuleSwitchPhase
import com.alad1nks.oquturbo.feature.ruleswitch.model.SwitchAnswer
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class RuleSwitchScreenSemanticsTest {
    @Test
    fun shortWindowFitsBothRulesAfterLiveResize() {
        val original = Locale.getDefault()
        try {
            for (language in listOf("en", "ru", "kk")) {
                Locale.setDefault(Locale.forLanguageTag(language))
                runComposeUiTest {
                    val short = mutableStateOf(false)
                    val stage = mutableStateOf(3)
                    setContent {
                        CompositionLocalProvider(LocalDensity provides Density(1f)) {
                            OquTurboTheme {
                                RuleSwitchScreen(
                                    ruleSwitchPreviewState(RuleSwitchPhase.Active, stage.value),
                                    {},
                                    { _, _ -> },
                                    {},
                                    if (short.value) {
                                        Modifier.requiredSize(
                                            800.dp,
                                            320.dp,
                                        )
                                    } else {
                                        Modifier.requiredSize(390.dp, 768.dp)
                                    },
                                )
                            }
                        }
                    }
                    onNodeWithTag("answer-Odd").assertIsDisplayed()
                    short.value = true
                    for (size in listOf(3, 4)) {
                        stage.value = size
                        val board = requireNotNull(ruleSwitchPreviewState(RuleSwitchPhase.Active, size).game.board)
                        val header = listOf("pause", "score", "time")
                        for (tag in header + listOf("rule", "digit") + board.options.map { "answer-$it" }) {
                            val node = onNodeWithTag(tag).assertIsDisplayed().fetchSemanticsNode()
                            assertEquals(node.size.height.toFloat(), node.boundsInRoot.height, "$language $tag")
                            if (tag.startsWith("answer")) assertTrue(node.size.height >= 48)
                        }
                    }
                }
            }
        } finally {
            Locale.setDefault(original)
        }
    }

    @Test
    fun terminalAndCorrectKeepBoardBounds() = checkBoardBounds(1f)

    @Test
    fun reducedMotionKeepsBoardBounds() = checkBoardBounds(0f)

    private fun checkBoardBounds(scale: Float) {
        val motion =
            object : MotionDurationScale {
                override val scaleFactor = scale
            }
        runComposeUiTest(effectContext = motion) {
            val active = ruleSwitchPreviewState(RuleSwitchPhase.Active)
            val state = mutableStateOf(active)
            val height = mutableStateOf(844)
            val dark = mutableStateOf(false)
            setContent {
                CompositionLocalProvider(LocalDensity provides Density(1f)) {
                    OquTurboTheme(darkTheme = dark.value) {
                        RuleSwitchScreen(
                            state.value,
                            {},
                            { _, _ -> },
                            {},
                            Modifier.requiredSize(if (height.value == 320) 800.dp else 390.dp, height.value.dp),
                        )
                    }
                }
            }

            fun bounds() =
                listOf("digit", "rule", "answer-Even", "answer-Odd").map {
                    onNodeWithTag(it).fetchSemanticsNode().boundsInRoot
                }
            for (h in listOf(844, 768, 320)) {
                height.value = h
                for (night in listOf(false, true)) {
                    dark.value = night
                    state.value = active
                    val expected = bounds()
                    state.value = ruleSwitchPreviewState(RuleSwitchPhase.Correct)
                    assertEquals(expected, bounds())
                    for (failure in RuleSwitchFailure.entries) {
                        for (save in listOf(RuleSwitchSaveStatus.Pending, RuleSwitchSaveStatus.Saved)) {
                            state.value = ruleSwitchPreviewState(RuleSwitchPhase.Result, failure = failure, save = save)
                            assertEquals(expected, bounds())
                        }
                    }
                }
            }
        }
    }

    @Test
    fun releasedArrowDuringReviewCanAnswerAgainAfterReplay() {
        for (hub in listOf(true, false)) {
            runComposeUiTest {
                val active = ruleSwitchPreviewState(RuleSwitchPhase.Active)
                val state = mutableStateOf(active)
                val answers = mutableListOf<Long>()
                setContent {
                    OquTurboTheme {
                        RuleSwitchScreen(
                            state.value,
                            {
                                state.value =
                                    active.copy(
                                        game = active.game.copy(board = active.game.board!!.copy(id = 2)),
                                    )
                            },
                            { id, _ ->
                                answers.add(id)
                                state.value =
                                    ruleSwitchPreviewState(
                                        RuleSwitchPhase.Result,
                                        failure = RuleSwitchFailure.Wrong,
                                        save = RuleSwitchSaveStatus.Saved,
                                    )
                            },
                            if (hub) ({}) else null,
                        )
                    }
                }
                onRoot().performKeyInput { keyDown(Key.DirectionRight) }
                onNodeWithTag("see-result").assertExists()
                onRoot().performKeyInput { keyUp(Key.DirectionRight) }
                onNodeWithTag("see-result").performClick()
                onNodeWithText("Play again").performClick()
                onNodeWithTag("answer-Odd").assertIsEnabled()
                onRoot().performKeyInput { pressKey(Key.DirectionRight) }
                assertEquals(listOf(1L, 2L), answers)
            }
        }
    }

    @Test
    fun arrowHeldFromPauseDoesNotAnswerOnResume() {
        for (hub in listOf(true, false)) {
            runComposeUiTest {
                val active = ruleSwitchPreviewState(RuleSwitchPhase.Active)
                val state = mutableStateOf(active)
                var answers = 0
                setContent {
                    OquTurboTheme {
                        RuleSwitchScreen(
                            state.value,
                            {},
                            { _, _ -> answers++ },
                            if (hub) ({}) else null,
                            onPauseClick = { state.value = ruleSwitchPreviewState(RuleSwitchPhase.Paused) },
                            onResumeClick = { state.value = active },
                        )
                    }
                }
                onNodeWithTag("pause").performClick()
                onNodeWithText("Resume").assertExists()
                onRoot().performKeyInput { keyDown(Key.DirectionLeft) }
                onNodeWithText("Resume").performClick()
                onNodeWithTag("answer-Even").assertIsEnabled()
                onRoot().performKeyInput {
                    advanceEventTime(1000)
                    keyUp(Key.DirectionLeft)
                }
                assertEquals(0, answers)
                onRoot().performKeyInput { pressKey(Key.DirectionLeft) }
                assertEquals(1, answers)
            }
        }
    }

    @Test
    fun missingWindowReleaseDoesNotBlockNextPress() =
        runComposeUiTest {
            val focused = mutableStateOf(true)
            val window =
                object : WindowInfo {
                    override val isWindowFocused get() = focused.value
                }
            var answers = 0
            setContent {
                // While unfocused, simulate the host delivering the release to a different window.
                Box(Modifier.onPreviewKeyEvent { !focused.value }) {
                    CompositionLocalProvider(LocalWindowInfo provides window) {
                        OquTurboTheme {
                            RuleSwitchScreen(
                                ruleSwitchPreviewState(RuleSwitchPhase.Active),
                                {},
                                { _, _ -> answers++ },
                                null,
                            )
                        }
                    }
                }
            }
            onRoot().performKeyInput { keyDown(Key.DirectionRight) }
            assertEquals(1, answers)
            focused.value = false
            waitForIdle()
            onRoot().performKeyInput { keyUp(Key.DirectionRight) }
            focused.value = true
            waitForIdle()
            onRoot().performKeyInput { pressKey(Key.DirectionRight) }
            assertEquals(2, answers)
        }

    @Test
    fun arrowKeysAnswerCurrentBoardOnlyAndRespectPauseAndResume() {
        for (hub in listOf(true, false)) {
            runComposeUiTest {
                val first = ruleSwitchPreviewState(RuleSwitchPhase.Active)
                val next = ruleSwitchPreviewState(RuleSwitchPhase.Active, 4)
                val second = next.copy(game = next.game.copy(board = next.game.board!!.copy(id = 2)))
                val state = mutableStateOf(first)
                val answers = mutableListOf<Pair<Long, SwitchAnswer>>()
                setContent {
                    OquTurboTheme {
                        RuleSwitchScreen(
                            state.value,
                            {},
                            { id, value -> answers.add(id to value) },
                            if (hub) ({}) else null,
                        )
                    }
                }
                onRoot().performKeyInput { keyDown(Key.DirectionLeft) }
                assertEquals(listOf(1L to SwitchAnswer.Even), answers)
                state.value = ruleSwitchPreviewState(RuleSwitchPhase.Correct)
                onRoot().performKeyInput { pressKey(Key.DirectionRight) }
                state.value = second
                onRoot().performKeyInput {
                    advanceEventTime(1000)
                    keyUp(Key.DirectionLeft)
                    pressKey(Key.DirectionRight)
                }
                assertEquals(listOf(1L to SwitchAnswer.Even, 2L to SwitchAnswer.Above), answers)
                state.value = ruleSwitchPreviewState(RuleSwitchPhase.Paused)
                onRoot().performKeyInput { pressKey(Key.DirectionLeft) }
                state.value = second.copy(isForeground = false)
                onRoot().performKeyInput { pressKey(Key.DirectionLeft) }
                assertEquals(2, answers.size)
                state.value = second
                onRoot().performKeyInput { pressKey(Key.DirectionLeft) }
                assertEquals(2L to SwitchAnswer.Below, answers.last())
                val below = onNodeWithTag("answer-Below")
                val previous = below.fetchSemanticsNode().boundsInRoot
                below.requestFocus().assertIsFocused()
                assertEquals(previous, below.fetchSemanticsNode().boundsInRoot)
                below.performKeyInput { pressKey(Key.Tab) }
                onNodeWithTag("answer-Above").assertIsFocused().performKeyInput { pressKey(Key.Enter) }
                assertEquals(2L to SwitchAnswer.Above, answers.last())
                below.requestFocus()
                below.performKeyInput { pressKey(Key.Spacebar) }
                below.performClick()
                assertEquals(6, answers.size)
            }
        }
    }

    @Test
    fun bothRulesExposeOrderedLabelsAndTimeoutHasNoChosenAnswer() =
        runComposeUiTest {
            val state = mutableStateOf(ruleSwitchPreviewState(RuleSwitchPhase.Active))
            setContent { OquTurboTheme { RuleSwitchScreen(state.value, {}, { _, _ -> }, null) } }
            onNodeWithText("Even or odd?").assertExists()
            val even = onNodeWithTag("answer-Even").fetchSemanticsNode().boundsInRoot
            val odd = onNodeWithTag("answer-Odd").fetchSemanticsNode().boundsInRoot
            assertTrue(even.left < odd.left)
            state.value = ruleSwitchPreviewState(RuleSwitchPhase.Active, 4)
            onNodeWithText("Below or above 5?").assertExists()
            val below = onNodeWithTag("answer-Below").fetchSemanticsNode().boundsInRoot
            val above = onNodeWithTag("answer-Above").fetchSemanticsNode().boundsInRoot
            assertTrue(below.left < above.left)
            onNodeWithText("Even").assertDoesNotExist()
            state.value =
                ruleSwitchPreviewState(
                    RuleSwitchPhase.Result,
                    failure = RuleSwitchFailure.Timeout,
                    save = RuleSwitchSaveStatus.Saved,
                )
            onNodeWithTag("chosen", useUnmergedTree = true).assertDoesNotExist()
            onNodeWithText("Your answer:", substring = true).assertDoesNotExist()
            onNodeWithContentDescription("Back to Games").assertDoesNotExist()
        }

    @Test
    fun countdownRoundsUpAndTerminalReviewLocksAnswersUntilSummary() =
        runComposeUiTest {
            val initial = ruleSwitchPreviewState(RuleSwitchPhase.Active)
            val board = requireNotNull(initial.game.board)
            val state =
                mutableStateOf(initial.copy(game = initial.game.copy(board = board.copy(remainingTimeMillis = 1))))
            setContent { OquTurboTheme { RuleSwitchScreen(state.value, {}, { _, _ -> }, null) } }
            onNodeWithText("0.1 s").assertExists()
            state.value =
                ruleSwitchPreviewState(
                    RuleSwitchPhase.Result,
                    failure = RuleSwitchFailure.Wrong,
                    save = RuleSwitchSaveStatus.Saved,
                )
            onNodeWithTag("answer-Even").assertIsNotEnabled()
            onNodeWithTag("answer-Odd").assertIsNotEnabled()
            onNodeWithText("Your answer: Odd").assertExists()
            onNodeWithText("Correct answer: Even").assertExists()
            onNodeWithText("Play again").assertDoesNotExist()
            onNodeWithText("See result").performScrollTo().performClick()
            onNodeWithText("Play again").assertIsEnabled()
            onNodeWithTag("digit").assertDoesNotExist()
        }

    @Test
    fun failedRecordLoadOffersRetryAndStandaloneReadyHasNoBack() =
        runComposeUiTest {
            var reloads = 0
            setContent {
                OquTurboTheme {
                    RuleSwitchScreen(RuleSwitchUiState(isRecordLoading = false, recordLoadFailed = true), {
                    }, { _, _ -> }, null, onReloadClick = { reloads++ })
                }
            }
            onNodeWithText("Start").assertIsNotEnabled()
            onNodeWithText("Retry loading").performScrollTo().performClick()
            assertEquals(1, reloads)
            onNodeWithContentDescription("Back to Games").assertDoesNotExist()
        }

    @Test
    fun compactStageFiveKeepsWholeFieldAndAllAnswersVisibleWithStandardTargets() =
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalDensity provides Density(1f)) {
                    OquTurboTheme {
                        RuleSwitchScreen(
                            ruleSwitchPreviewState(RuleSwitchPhase.Active, 5),
                            {},
                            { _, _ -> },
                            {},
                            modifier = Modifier.requiredSize(320.dp, 640.dp),
                        )
                    }
                }
            }
            onNodeWithTag("digit").assertIsDisplayed()
            for (n in listOf("Even", "Odd")) {
                val node = onNodeWithTag("answer-$n").assertIsDisplayed().assertIsEnabled().fetchSemanticsNode()
                assertTrue(node.boundsInRoot.height >= 48)
                assertTrue(node.boundsInRoot.bottom <= 640)
            }
            onNodeWithContentDescription("Pause").assertIsDisplayed()
        }

    @Test
    fun pauseRemovesFieldTargetAndAnswersAndResumeRetainsChoices() =
        runComposeUiTest {
            val initial = ruleSwitchPreviewState(RuleSwitchPhase.Active)
            val state = mutableStateOf(initial)
            var answered: SwitchAnswer? = null
            setContent {
                OquTurboTheme {
                    RuleSwitchScreen(
                        state.value,
                        {},
                        { _, value -> answered = value },
                        null,
                        onPauseClick = {
                            state.value =
                                initial.copy(
                                    game = initial.game.copy(phase = RuleSwitchPhase.Paused),
                                )
                        },
                        onResumeClick = { state.value = initial },
                    )
                }
            }
            onNodeWithTag("answer-Even").performClick()
            assertEquals(SwitchAnswer.Even, answered)
            onNodeWithContentDescription("Pause").performClick()
            onNodeWithTag("digit").assertDoesNotExist()
            onNodeWithTag("rule").assertDoesNotExist()
            for (n in listOf("Even", "Odd", "Below", "Above")) onNodeWithTag("answer-$n").assertDoesNotExist()
            onNodeWithContentDescription("Back to Games").assertDoesNotExist()
            onNodeWithText("Resume").performClick()
            onNodeWithTag("answer-Even").assertIsEnabled()
        }

    @Test
    fun unfinishedExitNamesActualHubOrStandaloneDestination() =
        runComposeUiTest {
            val hub = mutableStateOf(true)
            var exits = 0
            setContent {
                OquTurboTheme {
                    RuleSwitchScreen(
                        ruleSwitchPreviewState(RuleSwitchPhase.Paused),
                        {},
                        { _, _ -> },
                        if (hub.value) ({}) else null,
                        onExitClick = { exits++ },
                    )
                }
            }
            onNodeWithText("Back to Games").performClick()
            assertEquals(1, exits)
            onNodeWithText("Exit to Ready").assertDoesNotExist()
            hub.value = false
            onNodeWithText("Exit to Ready").performClick()
            assertEquals(2, exits)
            onNodeWithText("Back to Games").assertDoesNotExist()
        }

    @Test
    fun pausedFeedbackHidesTaskAndBackgroundResumeIsDisabled() =
        runComposeUiTest {
            val feedback = ruleSwitchPreviewState(RuleSwitchPhase.Correct, 4)
            val state =
                mutableStateOf(
                    feedback.copy(
                        game =
                            feedback.game.copy(
                                phase = RuleSwitchPhase.Paused,
                                returnPhase = RuleSwitchPhase.Correct,
                            ),
                        isForeground = false,
                    ),
                )
            setContent { OquTurboTheme { RuleSwitchScreen(state.value, {}, { _, _ -> }, null) } }
            onNodeWithTag("digit").assertDoesNotExist()
            onNodeWithTag("rule").assertDoesNotExist()
            onNodeWithText("Correct").assertDoesNotExist()
            for (answer in listOf("Even", "Odd", "Below", "Above")) {
                onNodeWithTag("answer-$answer").assertDoesNotExist()
            }
            onNodeWithText("Resume").assertIsNotEnabled()
            state.value = state.value.copy(isForeground = true)
            onNodeWithText("Resume").assertIsEnabled()
            onNodeWithTag("digit").assertDoesNotExist()
        }

    @Test
    fun correctFeedbackDisablesAllOptionsButPreservesPause() =
        runComposeUiTest {
            setContent {
                OquTurboTheme {
                    RuleSwitchScreen(ruleSwitchPreviewState(RuleSwitchPhase.Correct), {}, { _, _ -> }, {})
                }
            }
            for (n in listOf("Even", "Odd")) onNodeWithTag("answer-$n").assertIsNotEnabled()
            onNodeWithText("Correct").assertExists()
            onNodeWithContentDescription("Pause").assertIsEnabled()
        }

    @Test
    fun savingAndLoadFailureHaveTruthfulSingleRecoveryActions() =
        runComposeUiTest {
            val state = mutableStateOf(RuleSwitchUiState())
            var retries = 0
            setContent {
                OquTurboTheme {
                    RuleSwitchScreen(state.value, {}, { _, _ -> }, null, onRetrySaveClick = { retries++ })
                }
            }
            onNodeWithText("Start").assertIsNotEnabled()
            state.value =
                ruleSwitchPreviewState(
                    RuleSwitchPhase.Result,
                    failure = RuleSwitchFailure.Timeout,
                    save = RuleSwitchSaveStatus.Pending,
                )
            onNodeWithTag("see-result").performClick()
            onNodeWithText("Play again").assertIsNotEnabled()
            state.value = state.value.copy(saveStatus = RuleSwitchSaveStatus.Failed)
            onNodeWithText("Retry saving").performClick()
            assertEquals(1, retries)
            onNodeWithText("New record!").assertDoesNotExist()
        }

    @Test
    fun terminalAndSaveTransitionsExposePoliteLocalizedAnnouncements() =
        runComposeUiTest {
            val state = mutableStateOf(ruleSwitchPreviewState(RuleSwitchPhase.Active))
            setContent {
                OquTurboTheme {
                    RuleSwitchScreen(state.value, {}, { _, _ -> }, null)
                }
            }
            onNodeWithTag("result-announcement").assertDoesNotExist()
            for (failure in listOf(RuleSwitchFailure.Wrong, RuleSwitchFailure.Timeout)) {
                state.value = ruleSwitchPreviewState(RuleSwitchPhase.Active)
                onNodeWithTag("see-result").assertDoesNotExist()
                state.value =
                    ruleSwitchPreviewState(
                        RuleSwitchPhase.Result,
                        failure = failure,
                        save = RuleSwitchSaveStatus.Pending,
                    )
                onNodeWithTag("see-result").performClick()
                val announcement = onNodeWithTag("result-announcement")
                announcement.assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
                val title = if (failure == RuleSwitchFailure.Timeout) "Time’s up" else "Wrong answer"
                assertTrue(announcement.fetchSemanticsNode().config[SemanticsProperties.Text].any { it.text == title })
                assertTrue(
                    announcement.fetchSemanticsNode().config[SemanticsProperties.Text].any {
                        it.text == "Saving result…"
                    },
                )
                state.value = state.value.copy(saveStatus = RuleSwitchSaveStatus.Failed)
                val text = announcement.fetchSemanticsNode().config[SemanticsProperties.Text].map { it.text }
                assertTrue("Result not saved. Retry saving to keep your progress." in text)
                assertTrue("Saving result…" !in text)
            }
        }

    @Test
    fun enlargedTextKeepsAnswersReachableWithoutClipping() =
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalDensity provides Density(1f, 2f)) {
                    OquTurboTheme {
                        RuleSwitchScreen(
                            ruleSwitchPreviewState(RuleSwitchPhase.Active, 5),
                            {},
                            { _, _ -> },
                            {},
                            modifier = Modifier.requiredSize(320.dp, 600.dp),
                        )
                    }
                }
            }
            onNodeWithTag("answer-Odd").performScrollTo().assertIsDisplayed().assertIsEnabled()
            onNodeWithContentDescription("Pause").performScrollTo().assertIsDisplayed()
        }

    @Test
    fun compactRussianAndKazakhReadyKeepStartReachable() {
        val originalLocale = Locale.getDefault()
        try {
            for ((locale, start) in listOf("ru" to "Начать", "kk" to "Бастау")) {
                Locale.setDefault(Locale.forLanguageTag(locale))
                runComposeUiTest {
                    var starts = 0
                    setContent {
                        CompositionLocalProvider(LocalDensity provides Density(1f)) {
                            OquTurboTheme {
                                RuleSwitchScreen(
                                    ruleSwitchPreviewState(),
                                    { starts++ },
                                    { _, _ -> },
                                    {},
                                    modifier = Modifier.requiredSize(320.dp, 640.dp),
                                )
                            }
                        }
                    }
                    onNodeWithText(start).performScrollTo().assertIsDisplayed().assertIsEnabled().performClick()
                    assertEquals(1, starts)
                }
            }
        } finally {
            Locale.setDefault(originalLocale)
        }
    }

    @Test
    fun compactRussianRecordFailureKeepsRetryReachableAndStartDisabled() {
        val originalLocale = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("ru"))
            runComposeUiTest {
                var reloads = 0
                setContent {
                    CompositionLocalProvider(LocalDensity provides Density(1f)) {
                        OquTurboTheme {
                            RuleSwitchScreen(
                                RuleSwitchUiState(isRecordLoading = false, recordLoadFailed = true),
                                {},
                                { _, _ -> },
                                null,
                                modifier = Modifier.requiredSize(320.dp, 640.dp),
                                onReloadClick = { reloads++ },
                            )
                        }
                    }
                }
                onNodeWithText("Начать").assertIsNotEnabled()
                onNodeWithText("Повторить загрузку")
                    .performScrollTo().assertIsDisplayed().assertIsEnabled().performClick()
                assertEquals(1, reloads)
                onNodeWithText("Начать").assertIsNotEnabled()
            }
        } finally {
            Locale.setDefault(originalLocale)
        }
    }

    @Test
    fun enlargedRussianActiveKeepsBothAnswersReachable() {
        val originalLocale = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("ru"))
            runComposeUiTest {
                var answered: SwitchAnswer? = null
                setContent {
                    CompositionLocalProvider(LocalDensity provides Density(1f, 1.5f)) {
                        OquTurboTheme {
                            val state = ruleSwitchPreviewState(RuleSwitchPhase.Active, 5)
                            RuleSwitchScreen(
                                state.copy(game = state.game.copy(score = 12344), record = 23456),
                                {},
                                { _, answer -> answered = answer },
                                {},
                                modifier = Modifier.requiredSize(320.dp, 640.dp),
                            )
                        }
                    }
                }
                for (answer in listOf(SwitchAnswer.Even, SwitchAnswer.Odd)) {
                    onNodeWithTag("answer-$answer")
                        .assertIsDisplayed().assertIsEnabled().performClick()
                    assertEquals(answer, answered)
                }
            }
        } finally {
            Locale.setDefault(originalLocale)
        }
    }

    @Test
    fun enlargedKazakhResultKeepsReplayAndBackReachable() {
        val originalLocale = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("kk"))
            runComposeUiTest {
                var replayCount = 0
                var backCount = 0
                setContent {
                    CompositionLocalProvider(LocalDensity provides Density(1f, 2f)) {
                        OquTurboTheme {
                            RuleSwitchScreen(
                                ruleSwitchPreviewState(
                                    RuleSwitchPhase.Result,
                                    5,
                                    RuleSwitchFailure.Wrong,
                                    RuleSwitchSaveStatus.Saved,
                                ).copy(record = 10),
                                { replayCount++ },
                                { _, _ -> },
                                { backCount++ },
                                modifier = Modifier.requiredSize(320.dp, 600.dp),
                            )
                        }
                    }
                }
                onNodeWithTag("see-result").performScrollTo().performClick()
                onNodeWithText("Қайта ойнау").performScrollTo().assertIsDisplayed().assertIsEnabled().performClick()
                assertEquals(1, replayCount)
                onNodeWithText("Ойындарға оралу").performScrollTo().assertIsDisplayed().assertIsEnabled().performClick()
                assertEquals(1, backCount)
            }
        } finally {
            Locale.setDefault(originalLocale)
        }
    }
}
