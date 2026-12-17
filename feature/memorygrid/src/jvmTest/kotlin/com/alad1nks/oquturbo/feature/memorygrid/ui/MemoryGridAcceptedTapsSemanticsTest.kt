package com.alad1nks.oquturbo.feature.memorygrid.ui

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.test.runDesktopComposeUiTest
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.feature.memorygrid.model.MemoryGridGameMode
import com.alad1nks.oquturbo.feature.memorygrid.model.MemoryGridPhase
import com.alad1nks.oquturbo.feature.memorygrid.model.MemoryGridState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class MemoryGridAcceptedTapsSemanticsTest {
    @Test
    fun reverseGridKeepsBoundsAndSavedResultOffersModeHistory() =
        runDesktopComposeUiTest(width = 390, height = 844) {
            val initial =
                MemoryGridState(
                    phase = MemoryGridPhase.ShowingSequence,
                    sequence = listOf(0, 4, 8),
                    presentationIndex = 0,
                )
            val state = mutableStateOf(initial)
            var history = false
            setContent {
                OquTurboTheme {
                    MemoryGridScreen(
                        state.value,
                        MemoryGridGameMode.Reverse,
                        {},
                        {},
                        {},
                        onHistoryClick = { history = true },
                    )
                }
            }
            val anchor = onNodeWithContentDescription("Row 1, column 3")
            val bounds = anchor.getUnclippedBoundsInRoot()
            assertEquals(bounds.right - bounds.left, bounds.bottom - bounds.top)
            listOf(
                initial.copy(phase = MemoryGridPhase.AwaitingInput, input = listOf(8)),
                initial.copy(phase = MemoryGridPhase.RoundSuccess, input = listOf(8, 4, 0), score = 3),
                initial.copy(
                    phase = MemoryGridPhase.GameOver,
                    input = listOf(8),
                    failedSelectedCell = 1,
                    expectedCellsAfterMistake = setOf(4),
                    saved = true,
                ),
            ).forEach { phase ->
                runOnIdle { state.value = phase }
                assertEquals(bounds, anchor.getUnclippedBoundsInRoot())
            }
            onNodeWithText("View history · Reverse").performScrollTo().performClick()
            assertTrue(history)
        }

    @Test
    fun awaitingInputAnnouncesAcceptedTapCountAsPoliteLiveRegion() =
        runComposeUiTest {
            setMemoryGridContent(
                MemoryGridState(
                    phase = MemoryGridPhase.AwaitingInput,
                    gridSize = 4,
                    sequence = listOf(0, 1, 0, 2, 3, 4, 5),
                    input = listOf(0, 1, 0),
                ),
            )

            onNodeWithContentDescription("Accepted taps: 3").assertExists()
            onAllNodes(acceptedTapsLiveRegionMatcher).assertCountEquals(1)
        }

    @Test
    fun otherPhasesOmitAcceptedTapCount() =
        runComposeUiTest {
            setMemoryGridContent(
                MemoryGridState(
                    phase = MemoryGridPhase.ShowingSequence,
                    sequence = listOf(0, 1, 2),
                    presentationIndex = 0,
                    input = listOf(0, 1),
                ),
            )

            onNodeWithContentDescription("Accepted taps: 2").assertDoesNotExist()
            onAllNodes(acceptedTapsLiveRegionMatcher).assertCountEquals(0)
        }

    private fun ComposeUiTest.setMemoryGridContent(state: MemoryGridState) {
        setContent {
            OquTurboTheme {
                MemoryGridScreen(
                    state = state,
                    mode = MemoryGridGameMode.Route,
                    onStartClick = {},
                    onCellClick = {},
                    onBackClick = {},
                )
            }
        }
    }

    private companion object {
        val acceptedTapsLiveRegionMatcher =
            SemanticsMatcher.expectValue(
                SemanticsProperties.LiveRegion,
                LiveRegionMode.Polite,
            )
    }
}
