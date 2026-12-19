package com.alad1nks.oquturbo.feature.numbertrail.ui

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.runDesktopComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.feature.numbertrail.model.NumberTrailBoard
import com.alad1nks.oquturbo.feature.numbertrail.model.NumberTrailPhase
import com.alad1nks.oquturbo.feature.numbertrail.model.NumberTrailState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class NumberTrailGridTest {
    private val board = NumberTrailBoard(99, 3, listOf(3, 1, 2, 4, 6, 5, 8, 9, 7), 20_000, 13_000, 4)
    private val game = NumberTrailState(NumberTrailPhase.Active, board, score = 15, completedBoards = 3)

    @Test
    fun resizingKeepsEveryTileVisibleAndSquare() =
        runDesktopComposeUiTest(1440, 918) {
            var size by mutableStateOf(800 to 320)
            setContent {
                OquTurboTheme {
                    NumberTrailScreen(
                        NumberTrailUiState(game = game),
                        {},
                        { _, _ -> error("Unexpected answer") },
                        {},
                        Modifier.size(size.first.dp, size.second.dp),
                    )
                }
            }
            for (viewport in listOf(size, 320 to 680, 800 to 846, 1440 to 918, 800 to 320, 320 to 480, 320 to 680)) {
                runOnIdle { size = viewport }
                val cells =
                    board.numbers.map {
                        onNodeWithContentDescription("Number $it").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
                    }
                cells.forEachIndexed { index, bounds ->
                    assertTrue(bounds.width >= 48 && bounds.height >= 48, "$size $bounds")
                    assertEquals(bounds.width, bounds.height, 1f)
                    assertEquals(cells[index % 3].left, bounds.left)
                    assertEquals(cells[index / 3 * 3].top, bounds.top)
                }
                val side = cells.last().right - cells.first().left
                assertEquals(side, cells.last().bottom - cells.first().top)
                when (viewport) {
                    320 to 680 -> assertEquals(280f, side)
                    800 to 846 -> assertEquals(448f, side)
                    1440 to 918 -> assertEquals(520f, side)
                }
                onNodeWithContentDescription("Pause").assertIsDisplayed()
                for (label in listOf("Find 4", "15", "00:13")) onNodeWithText(label).assertIsDisplayed()
            }
        }

    @Test
    fun keyboardMovesAcrossAcceptedCellsAndResizesWithoutSubmitting() =
        runDesktopComposeUiTest(800, 846) {
            var height by mutableStateOf(846)
            var state by mutableStateOf(game)
            val answers = mutableListOf<Pair<Long, Int>>()
            setContent {
                OquTurboTheme {
                    NumberTrailScreen(
                        NumberTrailUiState(game = state),
                        {},
                        { id, index ->
                            answers.add(id to index)
                            state = state.copy(board = board.copy(target = 5))
                        },
                        {},
                        Modifier.size(800.dp, height.dp),
                    )
                }
            }

            fun press(key: Key) = onRoot().performKeyInput { pressKey(key) }

            fun focused(number: Int) = onNodeWithContentDescription("Number $number").assertIsFocused()
            focused(4)
            onRoot().performKeyInput { keyDown(Key.Enter) }
            press(Key.DirectionRight)
            focused(6)
            onRoot().performKeyInput { keyUp(Key.Enter) }
            assertTrue(answers.isEmpty())
            runOnIdle { height = 320 }
            focused(6)
            press(Key.DirectionDown)
            focused(9)
            press(Key.DirectionLeft)
            focused(8)
            press(Key.DirectionLeft)
            focused(8)
            press(Key.DirectionUp)
            focused(4)
            assertTrue(answers.isEmpty())
            press(Key.Enter)
            focused(4)
            press(Key.Spacebar)
            press(Key.DirectionUp)
            focused(3)
            press(Key.Enter)
            assertEquals(listOf(99L to 3), answers)
            press(Key.DirectionRight)
            press(Key.DirectionRight)
            press(Key.DirectionDown)
            focused(5)
            press(Key.Spacebar)
            assertEquals(listOf(99L to 3, 99L to 5), answers)
            press(Key.Tab)
            onNodeWithContentDescription("Back").assertIsFocused()
        }

    @Test
    fun standaloneShortWindowKeepsFourRowsAndSingleTabStopAtLargeType() =
        runDesktopComposeUiTest(800, 320) {
            val fresh = NumberTrailBoard(100, 4, (16 downTo 1).toList(), 30_000)
            var answers = 0
            setContent {
                CompositionLocalProvider(LocalDensity provides Density(1f, 1.5f)) {
                    OquTurboTheme {
                        NumberTrailScreen(
                            NumberTrailUiState(game = game.copy(board = fresh)),
                            {},
                            { _, _ -> answers++ },
                            null,
                        )
                    }
                }
            }
            for (number in 1..16) {
                val cell = onNodeWithContentDescription("Number $number").assertIsDisplayed()
                val bounds = cell.fetchSemanticsNode().boundsInRoot
                assertTrue(bounds.width >= 48 && bounds.height >= 48, bounds.toString())
            }
            onNodeWithContentDescription("Number 16").assertIsFocused()
            onRoot().performKeyInput {
                keyDown(Key.Enter)
                advanceEventTime(1000)
                keyUp(Key.Enter)
            }
            assertEquals(1, answers)
            onRoot().performKeyInput { pressKey(Key.Tab) }
            onNodeWithContentDescription("Pause").assertIsFocused()
        }
}
