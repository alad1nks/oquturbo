package com.alad1nks.oquturbo.feature.remembernumber.ui

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class RememberNumberRecallTest {
    @Test
    fun recallRemovesStimulusAndSupportsCorrection() =
        runComposeUiTest {
            val state = mutableStateOf<RememberNumberUiState>(RememberNumberUiState.Reading("5831", 0))
            setContent {
                OquTurboTheme {
                    RememberNumberScreen(
                        uiState = state.value,
                        focusEvent = Unit,
                        maxLength = 4,
                        writeText = { state.value = RememberNumberUiState.Writing(it(state.value.text), 0) },
                        onStartClick = {},
                        onBackClick = {},
                    )
                }
            }
            onNodeWithContentDescription("5 8 3 1").assertExists()
            runOnIdle { state.value = RememberNumberUiState.Writing("", 0) }
            onNodeWithContentDescription("5 8 3 1", useUnmergedTree = true).assertDoesNotExist()
            val zero = onNode(hasText("0") and hasClickAction()).fetchSemanticsNode()
            val seven = onNodeWithText("7").fetchSemanticsNode()
            runOnIdle {
                // Invoke both callbacks from the same frame, before the keypad can recompose.
                requireNotNull(zero.config[SemanticsActions.OnClick].action).invoke()
                requireNotNull(seven.config[SemanticsActions.OnClick].action).invoke()
                assertEquals("07", state.value.text)
            }
            onNodeWithContentDescription("Delete").performClick()
            runOnIdle { assertEquals("0", state.value.text) }
            onNodeWithContentDescription("Clear").performClick()
            runOnIdle { assertEquals("", state.value.text) }
            onNodeWithContentDescription("Enter the number").performTextInput("1x2345")
            runOnIdle { assertEquals("1234", state.value.text) }
        }
}
