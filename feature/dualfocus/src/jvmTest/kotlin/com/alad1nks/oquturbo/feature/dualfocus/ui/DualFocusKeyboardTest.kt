package com.alad1nks.oquturbo.feature.dualfocus.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.runSkikoComposeUiTest
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.feature.dualfocus.model.DualFocusGame
import com.alad1nks.oquturbo.feature.dualfocus.model.DualFocusLane
import com.alad1nks.oquturbo.feature.dualfocus.model.DualFocusPhase
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class DualFocusKeyboardTest {
    @Test
    fun arrowsAddressCurrentCardsAndSpacePauses() {
        for (size in listOf(Size(320f, 680f), Size(800f, 320f))) {
            runSkikoComposeUiTest(size = size) {
                val game = DualFocusGame()
                game.start()
                game.advanceTo(700)
                val state = mutableStateOf(DualFocusUiState(game = game.state, isRecordLoading = false))
                val taps = mutableListOf<Pair<DualFocusLane, Long>>()
                var pauses = 0
                setContent {
                    OquTurboTheme {
                        DualFocusScreen(
                            state.value,
                            {},
                            { lane, id -> taps.add(lane to id) },
                            null,
                            onPauseClick = { pauses++ },
                        )
                    }
                }
                onRoot().performKeyInput {
                    pressKey(Key.DirectionLeft)
                    pressKey(Key.DirectionRight)
                    pressKey(Key.Spacebar)
                }
                assertEquals(listOf(DualFocusLane.One to 1L, DualFocusLane.Two to 2L), taps, "$size")
                assertEquals(1, pauses)
            }
        }
    }

    @Test
    fun releasesSurvivePauseAndHeldArrowsCannotAnswerOnReplay() =
        runSkikoComposeUiTest(size = Size(800f, 320f)) {
            val game = DualFocusGame()
            game.start()
            game.advanceTo(700)
            val active = DualFocusUiState(game = game.state, isRecordLoading = false)
            val state = mutableStateOf(active)
            val taps = mutableListOf<Long>()
            setContent {
                OquTurboTheme {
                    DualFocusScreen(
                        state.value,
                        {
                            game.start()
                            state.value = active.copy(game = game.state)
                        },
                        { _, id -> taps.add(id) },
                        {},
                        onPauseClick = {
                            state.value =
                                active.copy(
                                    game = active.game.copy(phase = DualFocusPhase.Paused),
                                )
                        },
                        onResumeClick = { state.value = active },
                    )
                }
            }
            onRoot().performKeyInput { keyDown(Key.DirectionLeft) }
            assertEquals(listOf(1L), taps)
            onRoot().performKeyInput { pressKey(Key.Spacebar) }
            onNodeWithText("Resume").assertExists()
            onRoot().performKeyInput {
                keyUp(Key.DirectionLeft)
                keyDown(Key.DirectionRight)
            }
            onNodeWithText("Resume").performScrollTo().performClick()
            onNodeWithText("Pause").assertExists()
            onRoot().performKeyInput {
                advanceEventTime(1000)
                keyUp(Key.DirectionRight)
                pressKey(Key.DirectionLeft)
            }
            assertEquals(listOf(1L, 1L), taps)
            state.value = active.copy(correctFeedbackLane = DualFocusLane.One)
            onRoot().performKeyInput {
                pressKey(Key.DirectionLeft)
                pressKey(Key.DirectionRight)
            }
            assertEquals(listOf(1L, 1L, 2L), taps)
            state.value = active
            onRoot().performKeyInput { keyDown(Key.DirectionLeft) }
            game.advanceTo(60_000)
            state.value = active.copy(game = game.state)
            onNodeWithText("See result").performScrollTo().performClick()
            onNodeWithText("Play again").performScrollTo().performClick()
            onRoot().performKeyInput {
                advanceEventTime(1000)
                keyUp(Key.DirectionLeft)
                pressKey(Key.DirectionRight)
                pressKey(Key.DirectionLeft)
            }
            assertEquals(listOf(1L, 1L, 2L, 1L, game.state.cards.getValue(DualFocusLane.One).id), taps)
        }

    @Test
    fun childFocusSurvivesCardChangesAndMissedReleaseRearmsOnNextKeyUp() =
        runSkikoComposeUiTest(size = Size(320f, 680f)) {
            val focused = mutableStateOf(true)
            val window =
                object : WindowInfo {
                    override val isWindowFocused get() = focused.value
                }
            val game = DualFocusGame()
            game.start()
            game.advanceTo(700)
            val state = mutableStateOf(DualFocusUiState(game = game.state, isRecordLoading = false))
            val taps = mutableListOf<Long>()
            setContent {
                Box(Modifier.onPreviewKeyEvent { !focused.value && it.key == Key.DirectionRight }) {
                    CompositionLocalProvider(LocalWindowInfo provides window) {
                        OquTurboTheme {
                            DualFocusScreen(state.value, {}, { _, id -> taps.add(id) }, null)
                        }
                    }
                }
            }
            val left = onNodeWithContentDescription("Left target,", substring = true)
            val right = onNodeWithContentDescription("Right target,", substring = true)
            left.requestFocus().assertIsFocused()
            onRoot().performKeyInput { pressKey(Key.Tab) }
            right.assertIsFocused()
            val snapshot = state.value.game
            state.value = state.value.copy(game = snapshot.copy(cards = snapshot.cards - DualFocusLane.One))
            right.assertIsFocused().performKeyInput { pressKey(Key.Enter) }
            assertEquals(listOf(2L), taps)
            state.value = state.value.copy(game = snapshot.copy(cards = snapshot.cards - DualFocusLane.Two))
            onRoot().performKeyInput { pressKey(Key.DirectionLeft) }
            assertEquals(listOf(2L, 1L), taps)
            state.value = state.value.copy(game = snapshot)
            onRoot().performKeyInput { keyDown(Key.DirectionRight) }
            focused.value = false
            onRoot().performKeyInput { pressKey(Key.DirectionLeft) }
            onRoot().performKeyInput { keyUp(Key.DirectionRight) }
            focused.value = true
            onRoot().performKeyInput { pressKey(Key.DirectionRight) }
            assertEquals(listOf(2L, 1L, 2L), taps)
            onRoot().performKeyInput { pressKey(Key.DirectionRight) }
            assertEquals(listOf(2L, 1L, 2L, 2L), taps)
        }

    @Test
    fun heldArrowAndSpaceCannotActAgainWhenWindowReturns() =
        runSkikoComposeUiTest(size = Size(800f, 320f)) {
            val focused = mutableStateOf(true)
            val window =
                object : WindowInfo {
                    override val isWindowFocused get() = focused.value
                }
            val game = DualFocusGame()
            game.start()
            game.advanceTo(700)
            val state = mutableStateOf(DualFocusUiState(game = game.state, isRecordLoading = false))
            val taps = mutableListOf<Long>()
            var pauses = 0
            setContent {
                CompositionLocalProvider(LocalWindowInfo provides window) {
                    OquTurboTheme {
                        DualFocusScreen(state.value, {}, { _, id -> taps.add(id) }, null, onPauseClick = { pauses++ })
                    }
                }
            }
            for (key in listOf(Key.DirectionRight, Key.Spacebar)) {
                onRoot().performKeyInput { keyDown(key) }
                focused.value = false
                waitForIdle()
                game.start()
                game.advanceTo(700)
                state.value = state.value.copy(game = game.state)
                focused.value = true
                waitForIdle()
                onRoot().performKeyInput {
                    advanceEventTime(1000)
                    keyUp(key)
                }
            }
            assertEquals(listOf(2L), taps)
            assertEquals(1, pauses)
            onRoot().performKeyInput {
                keyDown(Key.DirectionRight)
                keyDown(Key.Spacebar)
            }
            focused.value = false
            waitForIdle()
            onRoot().performKeyInput {
                keyUp(Key.DirectionRight)
                keyUp(Key.Spacebar)
            }
            focused.value = true
            onRoot().performKeyInput {
                pressKey(Key.DirectionRight)
                pressKey(Key.Spacebar)
            }
            assertEquals(listOf(2L, 6L, 6L), taps)
            assertEquals(3, pauses)
        }

    @Test
    fun readyTabSkipsRootAndEnterActivatesStart() =
        runSkikoComposeUiTest(size = Size(320f, 680f)) {
            val game = DualFocusGame().apply { prepare() }
            var starts = 0
            setContent {
                OquTurboTheme {
                    DualFocusScreen(
                        DualFocusUiState(game = game.state, isRecordLoading = false),
                        { starts++ },
                        { _, _ -> },
                        {},
                    )
                }
            }
            onRoot().performKeyInput { pressKey(Key.Tab) }
            onNodeWithText("Start").assertIsFocused().performKeyInput { pressKey(Key.Enter) }
            assertEquals(1, starts)
            onRoot().performKeyInput { pressKey(Key.Tab) }
            onNodeWithText("Back to Games").assertIsFocused()
        }
}
