package com.alad1nks.oquturbo.feature.stats.ui

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.runDesktopComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.feature.stats.demo.DemoStatsFixtures
import com.alad1nks.oquturbo.feature.stats.model.StatsPeriod
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class StatsWidthTest {
    @Test
    fun largeKazakhLabelsWrapWithinTabletColumns() {
        val original = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("kk"))
            runDesktopComposeUiTest(width = 800, height = 800) {
                setContent {
                    CompositionLocalProvider(LocalDensity provides Density(1f, 1.5f)) {
                        OquTurboTheme {
                            StatsScreen(
                                uiState = DemoStatsFixtures.populated(),
                                onPeriodSelected = {},
                                onDaySelected = {},
                                onGameSelected = {},
                                onModeSelected = {},
                                onGamesClick = {},
                                onGameClick = {},
                                onActivityClick = { _, _ -> },
                            )
                        }
                    }
                }
                listOf("7 күн · Таңдалды", "Расталған орындалған жоспарлар:", "07.09.2025").forEach { text ->
                    val node = onNodeWithText(text, substring = true).performScrollTo().assertIsDisplayed()
                    val layouts = mutableListOf<TextLayoutResult>()
                    node.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
                    val layout = layouts.single()
                    // Desktop FlowRow can measure a wider paragraph than the wrapped button.
                    // Check actual rendered lines, including the final character, against the text box.
                    assertFalse(layout.didOverflowHeight, text)
                    assertEquals(layout.layoutInput.text.length, layout.getLineEnd(layout.lineCount - 1))
                    repeat(layout.lineCount) { line ->
                        assertFalse(layout.isLineEllipsized(line), text)
                        val width = layout.getLineRight(line) - layout.getLineLeft(line)
                        assertTrue(width <= layout.size.width + 1f, "$text, line $line, $width vs ${layout.size.width}")
                    }
                }
            }
        } finally {
            Locale.setDefault(original)
        }
    }

    @Test
    fun progressReflowsInPlaceAndKeepsPeriodAndDaySelection() {
        val original = Locale.getDefault()
        try {
            Locale.setDefault(Locale.ENGLISH)
            runDesktopComposeUiTest(width = 1440, height = 860) {
                var viewport by mutableStateOf(320 to 734)
                var state by mutableStateOf(DemoStatsFixtures.populated())
                setContent {
                    CompositionLocalProvider(LocalDensity provides Density(1f)) {
                        OquTurboTheme {
                            StatsScreen(
                                uiState = state,
                                onPeriodSelected = {
                                    state =
                                        state.copy(
                                            period = it,
                                            snapshot = DemoStatsFixtures.snapshot(it),
                                        )
                                },
                                onDaySelected = { state = state.copy(selectedDayId = it) },
                                onGameSelected = {},
                                onModeSelected = {},
                                onGamesClick = {},
                                onGameClick = {},
                                onActivityClick = { _, _ -> },
                                modifier = Modifier.size(viewport.first.dp, viewport.second.dp),
                            )
                        }
                    }
                }
                val days = onNodeWithText("Confirmed plans completed:", substring = true)
                assertEquals(36f, days.fetchSemanticsNode().boundsInRoot.left)
                runOnIdle { viewport = 800 to 800 }
                assertEquals(56f, onNodeWithText("7 days · Selected").fetchSemanticsNode().boundsInRoot.left)
                assertEquals(428f, days.fetchSemanticsNode().boundsInRoot.left)
                runOnIdle { viewport = 1440 to 860 }
                assertEquals(176f, onNodeWithText("7 days · Selected").fetchSemanticsNode().boundsInRoot.left)
                assertEquals(748f, days.fetchSemanticsNode().boundsInRoot.left)

                fun press(key: Key) {
                    onRoot().performKeyInput { pressKey(key) }
                    waitForIdle()
                }
                press(Key.Tab)
                onNodeWithText("7 days · Selected").assertIsFocused()
                press(Key.Tab)
                press(Key.Enter)
                onNodeWithText("30 days · Selected").assertIsSelected()
                press(Key.Tab)
                press(Key.Spacebar)
                onNodeWithText("All time · Selected").assertIsSelected()
                press(Key.Tab)
                press(Key.Enter)
                val day = state.snapshot.activityDays.first().id
                assertEquals(day, state.selectedDayId)
                onNodeWithText("Activity · Last 28 days").assertIsDisplayed()
                repeat(28) { press(Key.Tab) }
                onNodeWithText("Number Sprint · Selected").assertIsFocused()
                for (size in listOf(800 to 320, 320 to 480, 800 to 800, 320 to 734)) {
                    runOnIdle { viewport = size }
                    waitForIdle()
                    assertEquals(StatsPeriod.AllTime, state.period)
                    assertEquals(day, state.selectedDayId)
                    val page = onAllNodes(hasScrollToIndexAction()).onFirst()
                    page.performScrollToIndex(0)
                    page.performScrollToNode(hasText("All time · Selected"))
                    onNodeWithText("All time · Selected").assertIsSelected()
                    page.performScrollToNode(hasText("2025-09-01", substring = true))
                    onNodeWithText("2025-09-01", substring = true).performScrollTo().assertIsDisplayed()
                }
            }
        } finally {
            Locale.setDefault(original)
        }
    }
}
