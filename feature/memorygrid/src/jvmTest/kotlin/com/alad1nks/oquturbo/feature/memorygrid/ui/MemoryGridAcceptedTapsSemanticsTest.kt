package com.alad1nks.oquturbo.feature.memorygrid.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.test.runDesktopComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.feature.memorygrid.model.MemoryGridGameMode
import com.alad1nks.oquturbo.feature.memorygrid.model.MemoryGridPhase
import com.alad1nks.oquturbo.feature.memorygrid.model.MemoryGridState
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class MemoryGridAcceptedTapsSemanticsTest {
    @Test
    fun shortLandscapeAndLargeKazakhFlashKeepTimedBoardVisible() {
        val original = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("kk"))
            for (width in listOf(800, 568, 540, 320)) {
                checkVisibleBoard(width, 320, 1f, MemoryGridGameMode.Route, 5)
            }
            checkVisibleBoard(320, 640, 1.5f, MemoryGridGameMode.Flash, 4)
        } finally {
            Locale.setDefault(original)
        }
    }

    private fun checkVisibleBoard(
        width: Int,
        height: Int,
        scale: Float,
        mode: MemoryGridGameMode,
        grid: Int,
    ) = runDesktopComposeUiTest(width = width, height = height) {
        val watch =
            MemoryGridState(
                phase = MemoryGridPhase.ShowingSequence,
                gridSize = grid,
                sequence = if (grid == 5) (0..10).toList() else listOf(1, 4, 15),
                presentationIndex = 0,
            )
        var history = false
        var back = false
        val state = mutableStateOf(MemoryGridState())
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f, scale)) {
                OquTurboTheme {
                    MemoryGridScreen(
                        state.value,
                        mode,
                        { state.value = watch },
                        {},
                        { back = true },
                        onHistoryClick = { history = true },
                        onResumeClick = { state.value = watch },
                    )
                }
            }
        }
        onNodeWithText("Бастау").performScrollTo().performClick()
        val board = onNodeWithTag("MemoryGridBoard")
        val bounds = board.getUnclippedBoundsInRoot()
        val side = bounds.right - bounds.left
        assertEquals(side, bounds.bottom - bounds.top)
        assertTrue(side >= 48.dp * grid + (if (grid == 5) 8.dp else 12.dp) * (grid - 1))
        assertTrue(bounds.left >= 0.dp && bounds.right <= width.dp)
        assertTrue(bounds.top >= 0.dp && bounds.bottom <= height.dp)
        runOnIdle { state.value = watch.copy(interrupted = true) }
        board.assertDoesNotExist()
        onNodeWithText("Жалғастыру").performScrollTo().performClick()
        assertEquals(bounds, board.getUnclippedBoundsInRoot())
        runOnIdle { state.value = watch.copy(phase = MemoryGridPhase.AwaitingInput) }
        onNodeWithText("Раундтан шығу").performScrollTo()
        assertEquals(bounds, board.getUnclippedBoundsInRoot())
        runOnIdle {
            state.value =
                watch.copy(
                    phase = MemoryGridPhase.GameOver,
                    score = 12,
                    record = 12,
                    isNewRecord = true,
                    saved = true,
                    completedDurationMillis = 42_000,
                    correctCellCount = 8,
                )
        }
        onNodeWithText("+8 XP").performScrollTo().assertIsDisplayed()
        val historyLabel = if (grid == 5) "Тарих · Тура рет" else "Тарих · Жарқыл"
        onNodeWithText(historyLabel).performScrollTo().assertIsDisplayed().performClick()
        assertTrue(history)
        val exit = onNodeWithContentDescription("Артқа")
        if (width == 320 && height == 320) exit.performScrollTo()
        exit.assertIsDisplayed().performClick()
        assertTrue(back)
        onNodeWithText("Қайта көру").performScrollTo().assertIsDisplayed()
        assertEquals(bounds, board.getUnclippedBoundsInRoot())
        onNodeWithText("Қайта көру").performClick()
        assertEquals(bounds, board.getUnclippedBoundsInRoot())
    }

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
