package com.alad1nks.oquturbo.feature.kenkozgame.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.feature.kenkozgame.model.KenKozGameMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class KenKozRecallTest {
    @Test
    fun oddWordVanishesUntilReviewAndDirectionsAreTranslated() =
        runComposeUiTest {
            var state by mutableStateOf(
                KenKozGameUiState(
                    mode = KenKozGameMode.FindDifference,
                    phase = KenKozGameUiState.Phase.Showing,
                    items = listOf("coat", "boat", "boat", "boat"),
                    answers = KenKozGameUiState.Direction.entries.map { it.name },
                    correctAnswer = "Top",
                ),
            )
            setContent {
                OquTurboTheme {
                    KenKozGameScreen(state, {}, {}, {}, { state = state.withMistake(it) })
                }
            }
            val coat = onNodeWithText("coat").fetchSemanticsNode().boundsInRoot
            onAllNodesWithText("boat").fetchSemanticsNodes().forEach {
                assertTrue(it.boundsInRoot.top >= coat.bottom)
            }
            runOnIdle { state = state.copy(phase = KenKozGameUiState.Phase.Answering) }
            onNodeWithText("coat", useUnmergedTree = true).assertDoesNotExist()
            onNodeWithText("boat", useUnmergedTree = true).assertDoesNotExist()
            onNodeWithText("Where was the different word?").assertExists()
            onNodeWithText("on the right").performClick()
            onNodeWithText("coat").assertExists()
            onNodeWithText("on top", useUnmergedTree = true).assertExists()
            onNodeWithText("on the right", useUnmergedTree = true).assertExists()
            assertEquals("Right", state.selectedAnswer)
        }

    @Test
    fun positionAndOrdinalPromptsOnlyShowEachChoiceOnce() =
        runComposeUiTest {
            val words = listOf("sky", "lake", "hill", "oak")
            var state by mutableStateOf(
                KenKozGameUiState(
                    mode = KenKozGameMode.Words,
                    phase = KenKozGameUiState.Phase.Showing,
                    items = words,
                    answers = words.reversed(),
                    questionDirection = KenKozGameUiState.Direction.Left,
                ),
            )
            var selected = ""
            setContent {
                OquTurboTheme {
                    KenKozGameScreen(state, {}, {}, {}, { selected = it })
                }
            }
            val lake = onNodeWithText("lake").fetchSemanticsNode().boundsInRoot
            assertTrue(lake.right < onNodeWithText("hill").fetchSemanticsNode().boundsInRoot.left)
            runOnIdle { state = state.copy(phase = KenKozGameUiState.Phase.Answering) }
            onNodeWithText("Which word was on the left?").assertExists()
            words.forEach { onAllNodesWithText(it, useUnmergedTree = true).assertCountEquals(1) }
            onNodeWithText("lake").performClick()
            assertEquals("lake", selected)
            runOnIdle { state = state.copy(mode = KenKozGameMode.Characters) }
            onNodeWithText("Which character was on the left?").assertExists()
            listOf("first", "second", "third", "fourth").forEachIndexed { index, ordinal ->
                runOnIdle { state = state.copy(mode = KenKozGameMode.WideLine, wideLineWordIndex = index) }
                onNodeWithText("Which word was $ordinal?").assertExists()
            }
        }
}
