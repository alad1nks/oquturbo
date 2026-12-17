package com.alad1nks.oquturbo.feature.dualfocus.ui

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.feature.dualfocus.model.DualFocusGame
import com.alad1nks.oquturbo.feature.dualfocus.model.DualFocusLane
import com.alad1nks.oquturbo.feature.dualfocus.model.DualFocusRandom
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class DualFocusScreenSemanticsTest {
    @Test
    fun compactLargeTextReadyStartRemainsReachable() =
        runSkikoComposeUiTest(size = Size(320f, 640f), density = Density(1f, fontScale = 1.5f)) {
            var starts = 0
            setContent {
                OquTurboTheme {
                    DualFocusScreen(
                        state =
                            DualFocusUiState(
                                game = DualFocusGame().apply { prepare() }.state,
                                record = 5,
                                isRecordLoading = false,
                            ),
                        onStartClick = { starts++ },
                        onCardClick = { _, _ -> },
                        onBackClick = {},
                    )
                }
            }
            onNodeWithText("Start").performScrollTo().assertIsDisplayed().performClick()
            assertEquals(1, starts)
        }

    @Test
    fun equalShapesHaveDistinctActionsAndPauseRemovesStimulusSemantics() =
        runSkikoComposeUiTest(size = Size(320f, 640f), density = Density(1f, fontScale = 1.5f)) {
            val sequence = mutableListOf(3, 2, 1, 0, 0)
            val game =
                DualFocusGame(
                    object : DualFocusRandom {
                        override fun nextInt(until: Int): Int = sequence.removeAt(0)
                    },
                )
            game.start()
            game.advanceTo(700)
            val state = mutableStateOf(DualFocusUiState(game = game.state, isRecordLoading = false))
            val taps = mutableListOf<Pair<DualFocusLane, Long>>()
            setContent {
                OquTurboTheme {
                    DualFocusScreen(state.value, {}, { lane, id -> taps.add(lane to id) }, null)
                }
            }
            val left = "Left target, shown Circle"
            val right = "Right target, shown Circle"
            onNodeWithContentDescription(left, substring = true).assertIsDisplayed().performClick()
            onNodeWithContentDescription(right, substring = true).assertIsDisplayed().performClick()
            assertEquals(listOf(DualFocusLane.One to 1L, DualFocusLane.Two to 2L), taps)
            val before = onNodeWithContentDescription(right, substring = true).fetchSemanticsNode().boundsInRoot
            runOnIdle {
                game.tap(DualFocusLane.One, 1, 701)
                state.value = state.value.copy(game = game.state, correctFeedbackLane = DualFocusLane.One)
            }
            onNodeWithText("Correct").assertIsDisplayed()
            assertEquals(
                before,
                onNodeWithContentDescription(right, substring = true).fetchSemanticsNode().boundsInRoot,
            )
            runOnIdle {
                game.pause()
                state.value = state.value.copy(game = game.state, correctFeedbackLane = DualFocusLane.One)
            }
            onNodeWithContentDescription(left, substring = true).assertDoesNotExist()
            onNodeWithContentDescription(right, substring = true).assertDoesNotExist()
            onAllNodesWithText("Hidden").assertCountEquals(2)
            onNodeWithText("Left tapped").assertDoesNotExist()
            onNodeWithText("Leave round").assertDoesNotExist()
            onNodeWithText("Resume").performScrollTo().assertIsDisplayed()
            runOnIdle {
                game.resume()
                game.tap(DualFocusLane.Two, 2, 702)
                state.value = state.value.copy(game = game.state, correctFeedbackLane = null)
            }
            onNodeWithText("Right tapped").performScrollTo().assertIsDisplayed()
            onNodeWithText("See result").performScrollTo().performClick()
            onNodeWithText("Play again").performScrollTo().assertIsDisplayed()
            onNodeWithText("Back to Games").assertDoesNotExist()
        }

    @Test
    fun landscapeKeepsTargetsWhileWaitingAndPausedAndRestoresOnlyLiveActions() =
        runSkikoComposeUiTest(size = Size(640f, 360f), density = Density(1f)) {
            val game =
                DualFocusGame(
                    object : DualFocusRandom {
                        override fun nextInt(until: Int): Int = until - 1
                    },
                )
            game.start()
            val state = mutableStateOf(DualFocusUiState(game = game.state, isRecordLoading = false))
            setContent {
                OquTurboTheme {
                    DualFocusScreen(
                        state.value,
                        {},
                        { _, _ -> },
                        null,
                        onPauseClick = {
                            game.pause()
                            state.value = state.value.copy(game = game.state)
                        },
                        onResumeClick = {
                            game.resume()
                            state.value = state.value.copy(game = game.state)
                        },
                    )
                }
            }
            val live = "Left target, shown Diamond"
            onNodeWithContentDescription(live, substring = true).assertHasClickAction()
            onNodeWithContentDescription("Right target: Square").assertHasNoClickAction()
            onNodeWithText("Pause").performClick()
            onNodeWithContentDescription("shown", substring = true).assertDoesNotExist()
            onNodeWithContentDescription("Left target: Circle").assertHasNoClickAction()
            onNodeWithContentDescription("Right target: Square").assertHasNoClickAction()
            onAllNodesWithText("Hidden").assertCountEquals(2)
            onNodeWithText("Resume").performScrollTo().performClick()
            onNodeWithContentDescription(live, substring = true).assertIsDisplayed().assertHasClickAction()
            onNodeWithContentDescription("Right target: Square").assertHasNoClickAction()
        }
}
