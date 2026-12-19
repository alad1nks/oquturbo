package com.alad1nks.oquturbo.feature.memorygrid.ui

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.runDesktopComposeUiTest
import androidx.compose.ui.unit.dp
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.feature.memorygrid.model.MemoryGridGameMode
import com.alad1nks.oquturbo.feature.memorygrid.model.MemoryGridPhase
import com.alad1nks.oquturbo.feature.memorygrid.model.MemoryGridState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class MemoryGridInteractionTest {
    @Test
    fun keyboardRecallIsOneTabStopAcrossSizes() {
        checkKeyboard(MemoryGridGameMode.Route, 3)
        checkKeyboard(MemoryGridGameMode.Reverse, 5)
        checkKeyboard(MemoryGridGameMode.Flash, 4)
    }

    private fun checkKeyboard(mode: MemoryGridGameMode, size: Int) =
        runDesktopComposeUiTest(1440, 844) {
            var width by mutableStateOf(800)
            var height by mutableStateOf(844)
            var state by mutableStateOf(
                MemoryGridState(
                    phase = MemoryGridPhase.ShowingSequence,
                    gridSize = size,
                    sequence = listOf(0, 1, 2),
                    presentationIndex = 0,
                ),
            )
            val taps = mutableListOf<Int>()
            setContent {
                OquTurboTheme {
                    MemoryGridScreen(
                        state,
                        mode,
                        {},
                        {
                            taps.add(it)
                            state = state.copy(input = taps.toList())
                        },
                        {},
                        Modifier.size(width.dp, height.dp),
                    )
                }
            }

            fun press(key: Key) = onRoot().performKeyInput { pressKey(key) }

            fun focused(row: Int, col: Int) =
                onNodeWithContentDescription("Row $row, column $col", substring = true).assertIsFocused()

            press(Key.Enter)
            assertTrue(taps.isEmpty())
            runOnIdle { state = state.copy(phase = MemoryGridPhase.AwaitingInput, presentationIndex = -1) }
            val ring = focused(1, 1).captureToImage().toPixelMap()
            val stroke = (0 until ring.width).takeWhile { ring[it, ring.height / 2] == Color(0xFF271C45) }
            assertEquals(3, stroke.size)
            press(Key.DirectionUp)
            press(Key.DirectionLeft)
            focused(1, 1)
            onRoot().performKeyInput { keyDown(Key.Enter) }
            press(Key.DirectionRight)
            onRoot().performKeyInput {
                advanceEventTime(1000)
                keyUp(Key.Enter)
            }
            assertTrue(taps.isEmpty())
            focused(1, 2)
            press(Key.DirectionDown)
            onRoot().performKeyInput {
                keyDown(Key.Spacebar)
                advanceEventTime(1000)
                keyUp(Key.Spacebar)
            }
            focused(2, 2)
            runOnIdle {
                width = 1440
                height = 580
            }
            focused(2, 2)
            val board = onNodeWithTag("MemoryGridBoard").fetchSemanticsNode().boundsInRoot
            assertEquals(board.width, board.height)
            assertTrue(board.width in 516f..520f, "Wide split board bounds: $board")
            runOnIdle {
                width = 800
                height = 320
            }
            focused(2, 2)
            repeat(size) {
                press(Key.DirectionRight)
                press(Key.DirectionDown)
            }
            focused(size, size)
            press(Key.Enter)
            assertEquals(listOf(size + 1, size * size - 1), taps)
            press(Key.Tab)
            onNodeWithText("Leave round").assertIsFocused()
            onRoot().performKeyInput {
                keyDown(Key.ShiftLeft)
                pressKey(Key.Tab)
                keyUp(Key.ShiftLeft)
            }
            focused(size, size)
            onRoot().performKeyInput {
                keyDown(Key.ShiftLeft)
                pressKey(Key.Tab)
                keyUp(Key.ShiftLeft)
            }
            onNodeWithText("Leave round").assertIsFocused()
            press(Key.Tab)
            focused(size, size)
            onRoot().performKeyInput { keyDown(Key.Enter) }
            runOnIdle { state = state.copy(interrupted = true) }
            onNodeWithTag("MemoryGridBoard").assertDoesNotExist()
            onRoot().performKeyInput { keyUp(Key.Enter) }
            assertEquals(2, taps.size)
        }

    @Test
    fun confirmedSunBloomsOnlyOnce() = checkSun(1f)

    @Test
    fun reducedMotionShowsFinalSunImmediately() = checkSun(0f)

    private fun checkSun(scale: Float) {
        val motion =
            object : MotionDurationScale {
                override val scaleFactor = scale
            }
        runDesktopComposeUiTest(390, 1440, effectContext = motion) {
            mainClock.autoAdvance = false
            var state by mutableStateOf(MemoryGridState(phase = MemoryGridPhase.GameOver))
            setContent {
                OquTurboTheme {
                    MemoryGridScreen(state, MemoryGridGameMode.Reverse, {}, {}, {})
                }
            }

            fun rays(): Int {
                val pixels = onRoot().captureToImage().toPixelMap()
                var count = 0
                for (y in 0 until pixels.height) {
                    for (x in 0 until pixels.width) {
                        if (pixels[x, y] == Color(0xFFFF834A)) count++
                    }
                }
                return count
            }

            mainClock.advanceTimeByFrame()
            assertEquals(0, rays())
            runOnIdle { state = state.copy(isNewRecord = true, saved = true) }
            mainClock.advanceTimeByFrame()
            val start = rays()
            val bounds = onNodeWithTag("MemoryGridBoard").fetchSemanticsNode().boundsInRoot
            mainClock.advanceTimeBy(128)
            val middle = rays()
            mainClock.advanceTimeBy(128)
            val end = rays()
            assertTrue(end > 0)
            if (scale == 0f) {
                assertEquals(end, start)
                assertEquals(end, middle)
            } else {
                assertTrue(start < middle && middle < end, "rays $start $middle $end")
            }
            runOnIdle { state = state.copy(record = 12) }
            mainClock.advanceTimeBy(128)
            assertEquals(end, rays())
            assertEquals(bounds, onNodeWithTag("MemoryGridBoard").fetchSemanticsNode().boundsInRoot)
        }
    }
}
