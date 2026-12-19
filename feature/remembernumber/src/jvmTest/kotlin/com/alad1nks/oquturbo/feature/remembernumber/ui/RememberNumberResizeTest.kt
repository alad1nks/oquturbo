package com.alad1nks.oquturbo.feature.remembernumber.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performKeyPress
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.unit.dp
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import java.awt.Canvas
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import java.awt.event.KeyEvent as AwtKeyEvent

@OptIn(ExperimentalTestApi::class, InternalComposeUiApi::class)
class RememberNumberResizeTest {
    @Test
    fun keypadAndKeyboardStayUsableAcrossResizes() =
        runSkikoComposeUiTest(size = Size(1440f, 860f)) {
            val sizes = listOf(320 to 680, 800 to 800, 1440 to 860, 800 to 320, 320 to 480, 320 to 680)
            val viewport = mutableStateOf(sizes.first())
            val answer = mutableStateOf("03")
            setContent {
                val (width, height) = viewport.value
                Box(Modifier.size(width.dp, height.dp)) {
                    OquTurboTheme {
                        RememberNumberScreen(
                            uiState = RememberNumberUiState.Writing(answer.value, 1),
                            focusEvent = Unit,
                            maxLength = 4,
                            writeText = { answer.value = it(answer.value) },
                            onStartClick = {},
                            onBackClick = {},
                            trainingRequiredScore = 12,
                        )
                    }
                }
            }

            onNodeWithContentDescription("Enter the number").requestFocus()
            val failures = mutableListOf<String>()
            for (size in sizes) {
                runOnIdle { viewport.value = size }
                val keys =
                    (0..9).map { onNode(hasText(it.toString()) and hasClickAction()) } +
                        listOf(onNodeWithContentDescription("Clear"), onNodeWithContentDescription("Delete"))
                val bounds = keys.map { it.fetchSemanticsNode().boundsInRoot }
                val span = bounds.maxOf { it.right } - bounds.minOf { it.left }
                val left = bounds.minOf { it.left }
                val field = onNodeWithContentDescription("Enter the number").fetchSemanticsNode().boundsInRoot
                if (size == (800 to 320)) {
                    assertTrue(field.right < left)
                    assertTrue(field.height >= 48)
                } else {
                    assertEquals(size.first / 2f, left + span / 2f, 1f)
                }
                if (span > 400f) failures.add("$size width $span")
                for (rect in bounds) {
                    if (rect.width < 48 || rect.height < 48 || rect.bottom > size.second || rect.right > size.first) {
                        failures.add("$size clipped key $rect")
                    }
                }
                onNodeWithContentDescription("Enter the number").assertIsFocused()
                runOnIdle { assertEquals("03", answer.value) }
                // Desktop text fields insert on AWT KEY_TYPED, separate from press/release.
                val typed = AwtKeyEvent(Canvas(), AwtKeyEvent.KEY_TYPED, 0L, 0, AwtKeyEvent.VK_UNDEFINED, '5')
                onRoot().performKeyPress(KeyEvent(Key.Five, KeyEventType.Unknown, '5'.code, nativeEvent = typed))
                runOnIdle { assertEquals("035", answer.value) }
                onRoot().performKeyInput { pressKey(Key.Backspace) }
                runOnIdle { assertEquals("03", answer.value) }
            }
            assertTrue(failures.isEmpty(), failures.joinToString())
        }
}
