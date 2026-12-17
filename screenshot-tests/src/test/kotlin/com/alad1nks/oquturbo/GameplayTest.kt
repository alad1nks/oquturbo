package com.alad1nks.oquturbo

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.core.ui.component.AnimatedGameStateOverlay
import com.alad1nks.oquturbo.core.ui.component.AppBackButton
import com.alad1nks.oquturbo.core.ui.component.AppButton
import com.alad1nks.oquturbo.core.ui.component.GameFeedback
import com.alad1nks.oquturbo.core.ui.component.GameHeader
import com.alad1nks.oquturbo.core.ui.component.GameOutcome
import com.alad1nks.oquturbo.core.ui.component.GameScoreBadge
import com.alad1nks.oquturbo.core.ui.component.GameStateOverlay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalTestApi::class)
class GameplayTest {
    @Test
    fun scoreAndOutcomeChangesKeepTimerAndAnswerStationary() =
        runComposeUiTest {
            val score = mutableStateOf("9")
            val outcome = mutableStateOf<GameOutcome?>(null)
            setContent {
                CompositionLocalProvider(LocalDensity provides Density(1f, 1.5f)) {
                    OquTurboTheme {
                        Column(Modifier.width(280.dp)) {
                            GameHeader(
                                "Score",
                                score.value,
                                "Record",
                                "2147483646",
                            ) { AppBackButton({}) }
                            GameScoreBadge("Timer", "0:13", Modifier.testTag("timer"))
                            AppButton("Answer", {}, Modifier.testTag("answer"))
                            outcome.value?.let { GameFeedback(it) }
                        }
                    }
                }
            }

            fun bounds() = listOf("timer", "answer").map { onNodeWithTag(it).fetchSemanticsNode().boundsInRoot }
            val original = bounds()
            runOnIdle { score.value = "2147483647" }
            for (value in listOf("2147483647", "2147483646")) {
                val text = onNodeWithText(value, useUnmergedTree = true)
                val visible = text.fetchSemanticsNode().boundsInRoot.width
                assertTrue(visible >= text.fetchSemanticsNode().size.width - 1)
            }
            assertEquals(original, bounds())
            runOnIdle { score.value = "9" }
            for (result in GameOutcome.entries) {
                runOnIdle {
                    score.value += "9"
                    outcome.value = result
                }
                assertEquals(original, bounds())
            }
        }

    @Test
    fun overlayCoversImmediatelyBlocksInputAndExitsWithoutRetainedAction() =
        runComposeUiTest {
            val visible = mutableStateOf<Boolean?>(null)
            var game = 0
            var resumes = 0
            var background = Color.Transparent
            setContent {
                OquTurboTheme {
                    background = MaterialTheme.colorScheme.background
                    Box(Modifier.fillMaxSize().testTag("game").background(Color.Magenta).clickable { game++ }) {
                        AnimatedGameStateOverlay(visible.value) { enabled ->
                            GameStateOverlay(
                                "Paused",
                                icon = ImageVector.Builder("Test", 24.dp, 24.dp, 24f, 24f).build(),
                                onClick = { resumes++ },
                                modifier = Modifier.testTag("pause"),
                                enabled = enabled,
                            )
                        }
                    }
                }
            }
            val root = onNodeWithTag("game")
            mainClock.autoAdvance = false

            fun show(enabled: Boolean?) {
                runOnIdle { visible.value = enabled }
                mainClock.advanceTimeByFrame()
            }
            show(false)
            onNodeWithTag("pause", useUnmergedTree = true).assertExists()
            assertEquals(background, root.captureToImage().toPixelMap()[1, 1])
            root.performTouchInput { click() }
            runOnIdle {
                assertEquals(0, game)
                assertEquals(0, resumes)
            }
            show(true)
            root.performTouchInput { click() }
            runOnIdle { assertEquals(1, resumes) }
            show(null)
            onNodeWithTag("pause", useUnmergedTree = true).assertDoesNotExist()
            root.performTouchInput { click() }
            runOnIdle { assertEquals(1, game) }
        }
}
