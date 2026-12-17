package com.alad1nks.oquturbo

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.core.ui.component.GameResultAction
import com.alad1nks.oquturbo.core.ui.component.GameResultActions
import com.alad1nks.oquturbo.core.ui.component.GameResultCard
import com.alad1nks.oquturbo.core.ui.component.GameResultSummary
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalTestApi::class)
class GameResultTest {
    @Test
    fun missKeepsScoreSeparateFromCreditAndOnlyDispatchesRequestedActions() =
        runComposeUiTest {
            val events = mutableListOf<String>()
            setContent {
                OquTurboTheme {
                    Column {
                        GameResultCard(
                            GameResultSummary(
                                "Below target",
                                "9 points",
                                "6 correct",
                                "00:32",
                                "+6 XP",
                                target = "Target 12",
                                personalBest = "Classic best 14",
                            ),
                        )
                        GameResultActions(
                            primary = GameResultAction("Retry") { events.add("retry") },
                            secondary = GameResultAction("Back") { events.add("back") },
                        )
                    }
                }
            }
            listOf("Below target", "9 points", "6 correct · 00:32 · +6 XP", "Target 12", "Classic best 14").forEach {
                onNodeWithText(it).assertHasNoClickAction()
            }
            onAllNodes(hasClickAction()).assertCountEquals(2)
            onNodeWithText("Retry").assertHeightIsAtLeast(48.dp).performClick()
            onNodeWithText("Back")
                .assertHeightIsAtLeast(48.dp)
                .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Selected))
                .requestFocus()
                .assertIsFocused()
                .performKeyInput { pressKey(Key.Enter) }
            runOnIdle { assertEquals(listOf("retry", "back"), events) }
        }

    @Test
    fun zeroScoreAndPartialDetailsNeedNoRecordTargetOrExit() =
        runComposeUiTest {
            setContent {
                OquTurboTheme {
                    Column {
                        GameResultCard(GameResultSummary("First score", "0 points", earnedXp = "+0 XP"))
                        GameResultActions(GameResultAction("Replay") {})
                    }
                }
            }
            onNodeWithText("0 points").assertExists()
            onNodeWithText("+0 XP").assertExists()
            onAllNodes(hasClickAction()).assertCountEquals(1)
        }
}
