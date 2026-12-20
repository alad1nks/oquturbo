package com.alad1nks.oquturbo.feature.games.ui

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.runDesktopComposeUiTest
import androidx.compose.ui.unit.dp
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.feature.games.model.TrainingGame
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class GamesKeyboardTest {
    @Test
    fun filteredCardsKeepFocusAcrossWidthsAndResetReturnsToFirstFilter() =
        runDesktopComposeUiTest(1440, 860) {
            var width by mutableStateOf(320)
            val launches = mutableListOf<TrainingGame>()
            setContent {
                OquTurboTheme {
                    GamesRoute({ launches.add(it) }, Modifier.size(width.dp, 860.dp))
                }
            }

            fun press(key: Key) = onRoot().performKeyInput { pressKey(key) }

            fun bounds(label: String) = onNodeWithText(label).fetchSemanticsNode().boundsInRoot
            press(Key.Tab)
            press(Key.Tab)
            onNodeWithText("Memory").assertIsFocused()
            press(Key.Enter)
            press(Key.Tab)
            onNodeWithText("All skills").assertIsFocused()
            press(Key.Tab)
            onNodeWithText("Memory Grid").assertIsFocused()
            press(Key.Enter)
            press(Key.Tab)
            for ((size, left, cardWidth) in listOf(
                Triple(320, 20f, 280f),
                Triple(800, 40f, 348f),
                Triple(1440, 160f, 548f),
            )) {
                runOnIdle { width = size }
                onNodeWithText("Memory · Selected").assertIsSelected()
                onNodeWithText("Number Sprint").assertIsFocused()
                val grid = bounds("Memory Grid")
                val sprint = bounds("Number Sprint")
                assertEquals(left, grid.left)
                assertEquals(cardWidth, grid.width)
                assertEquals(cardWidth, sprint.width)
                if (size == 320) {
                    assertTrue(sprint.top > grid.bottom)
                } else {
                    assertEquals(grid.top, sprint.top)
                    assertEquals(grid.right + 24f, sprint.left)
                }
            }
            press(Key.Enter)
            assertEquals(listOf(TrainingGame.MemoryGrid, TrainingGame.NumberSprint), launches)
            press(Key.Tab)
            val reset = onNode(hasText("All games") and isFocused()).assertExists().fetchSemanticsNode().boundsInRoot
            assertEquals(350f, reset.width)
            assertEquals(720f, reset.center.x)
            assertTrue(reset.height >= 48f)
            press(Key.Enter)
            onNodeWithText("All games · Selected").assertIsSelected().assertIsFocused()
            onNodeWithText("Number Trail").assertExists()
        }

    @Test
    fun attentionUsesRowMajorTraversalAndLeavesAnEmptyFinalCell() =
        runDesktopComposeUiTest(800, 480) {
            setContent { OquTurboTheme { GamesRoute({}) } }

            fun press(key: Key) = onRoot().performKeyInput { pressKey(key) }
            repeat(3) { press(Key.Tab) }
            press(Key.Enter)
            press(Key.Tab)
            onNodeWithText("Attention").assertIsFocused()
            press(Key.Enter)
            repeat(3) { press(Key.Tab) }
            for (name in listOf(
                "Memory Grid",
                "Number Trail",
                "Wide Eye",
                "Don't Tap",
                "Dual Focus",
                "Symbol Count",
                "Rule Switch",
            )) {
                press(Key.Tab)
                onNodeWithText(name).assertIsFocused()
            }
            val last = onNodeWithText("Rule Switch").fetchSemanticsNode().boundsInRoot
            assertEquals(40f, last.left)
            assertEquals(348f, last.width)
            press(Key.Tab)
            onNode(hasText("All games") and isFocused()).assertExists()
            press(Key.Enter)
            onNodeWithText("All games · Selected").assertIsFocused()
            assertEquals(20f, onNodeWithText("FREE PRACTICE").fetchSemanticsNode().boundsInRoot.top)
        }
}
