package com.alad1nks.oquturbo.feature.kenkozgame.ui

import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.runDesktopComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.feature.kenkozgame.model.KenKozGameMode
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class KenKozViewportTest {
    private val words = listOf("hill", "lake", "field", "oak")
    private val recall =
        KenKozGameUiState(
            mode = KenKozGameMode.Words,
            phase = KenKozGameUiState.Phase.Answering,
            answers = words,
            questionDirection = KenKozGameUiState.Direction.Left,
        )

    @Test
    fun narrowRecallFits() = verifyViewport(320, 680)

    @Test
    fun shortRecallFits() = verifyViewport(800, 320)

    private fun verifyViewport(width: Int, height: Int) =
        runDesktopComposeUiTest(width = width, height = height) {
            val state = mutableStateOf(recall)
            setContent {
                CompositionLocalProvider(LocalDensity provides Density(1f)) {
                    OquTurboTheme {
                        KenKozGameScreen(state.value, {}, {}, {}, {})
                    }
                }
            }
            for (mode in KenKozGameMode.entries) {
                val round = round(mode)
                val labels = labels(round)
                val prompt =
                    when (mode) {
                        KenKozGameMode.Words -> "Which word was on the left?"
                        KenKozGameMode.Characters -> "Which character was on the left?"
                        KenKozGameMode.FindDifference -> "Where was the different word?"
                        KenKozGameMode.WideLine -> "Which word was fourth?"
                    }
                runOnIdle { state.value = round }
                val heights = labels.map { onNodeWithText(it).fetchSemanticsNode().boundsInRoot.height }
                assertTrue(heights.all { it >= 48f }, "Visible answer heights at ${width}x$height = $heights")
                (labels + prompt).forEach {
                    val node = onNodeWithText(it).fetchSemanticsNode()
                    assertEquals(node.size.height.toFloat(), node.boundsInRoot.height, it)
                    assertEquals(node.size.width.toFloat(), node.boundsInRoot.width, it)
                }
            }
        }

    private fun round(mode: KenKozGameMode): KenKozGameUiState {
        val answers =
            when (mode) {
                KenKozGameMode.FindDifference -> KenKozGameUiState.Direction.entries.map { it.name }
                KenKozGameMode.Characters -> listOf("A", "B", "C", "D")
                else -> words
            }
        return recall.copy(mode = mode, answers = answers, wideLineWordIndex = 3)
    }

    private fun labels(state: KenKozGameUiState) =
        if (state.mode == KenKozGameMode.FindDifference) {
            listOf("on top", "on the left", "on the right", "below")
        } else {
            state.answers
        }

    @Test
    fun keyboardKeepsAnswerOrderAndFocusThroughResize() {
        KenKozGameMode.entries.forEach { verifyKeyboard(round(it)) }
    }

    private fun verifyKeyboard(state: KenKozGameUiState) =
        runDesktopComposeUiTest(width = 800, height = 680) {
            val labels = labels(state)
            val wide = mutableStateOf(false)
            val choices = mutableListOf<String>()
            setContent {
                CompositionLocalProvider(LocalDensity provides Density(1f)) {
                    OquTurboTheme {
                        KenKozGameScreen(
                            state,
                            {},
                            {},
                            {},
                            { choices.add(it) },
                            if (wide.value) {
                                Modifier.requiredSize(
                                    800.dp,
                                    320.dp,
                                )
                            } else {
                                Modifier.requiredSize(320.dp, 680.dp)
                            },
                        )
                    }
                }
            }
            onRoot().performKeyInput {
                pressKey(Key.Tab)
            }
            onNodeWithContentDescription("Back").assertIsFocused()
            onRoot().performKeyInput {
                pressKey(Key.Tab)
            }
            onNodeWithText(labels[0]).assertIsFocused()
            onRoot().performKeyInput { pressKey(Key.DirectionDown) }
            onNodeWithText(labels[1]).assertIsFocused()
            runOnIdle { wide.value = true }
            onNodeWithText(labels[1]).assertIsFocused()
            onRoot().performKeyInput {
                pressKey(Key.DirectionLeft)
                pressKey(Key.DirectionRight)
                pressKey(Key.Enter)
                pressKey(Key.Tab)
            }
            onNodeWithText(labels[2]).assertIsFocused()
            onRoot().performKeyInput {
                keyDown(Key.ShiftLeft)
                pressKey(Key.Tab)
                keyUp(Key.ShiftLeft)
            }
            onNodeWithText(labels[1]).assertIsFocused()
            runOnIdle { wide.value = false }
            onNodeWithText(labels[1]).assertIsFocused()
            onRoot().performKeyInput {
                pressKey(Key.DirectionUp)
                pressKey(Key.Spacebar)
            }
            assertEquals(listOf(state.answers[1], state.answers[0]), choices)
        }

    @Test
    fun enlargedLocalizedChoicesRemainReachable() {
        val original = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("ru"))
            runDesktopComposeUiTest(width = 800, height = 320) {
                setContent {
                    CompositionLocalProvider(LocalDensity provides Density(1f)) {
                        OquTurboTheme {
                            KenKozGameScreen(round(KenKozGameMode.FindDifference), {}, {}, {}, {})
                        }
                    }
                }
                listOf("Где находилось отличающееся слово?", "сверху", "слева", "справа", "снизу").forEach {
                    val node = onNodeWithText(it).fetchSemanticsNode()
                    assertEquals(node.size.height.toFloat(), node.boundsInRoot.height, it)
                }
            }
            for ((locale, prompt) in listOf("ru" to "Какое слово было слева?", "kk" to "Қай сөз сол жақта болды?")) {
                Locale.setDefault(Locale.forLanguageTag(locale))
                for ((width, height) in listOf(320 to 680, 800 to 320)) {
                    runDesktopComposeUiTest(width = width, height = height) {
                        setContent {
                            CompositionLocalProvider(LocalDensity provides Density(1f, fontScale = 1.5f)) {
                                OquTurboTheme {
                                    KenKozGameScreen(recall, {}, {}, {}, {})
                                }
                            }
                        }
                        (words + prompt).forEach {
                            val node = onNodeWithText(it).performScrollTo().fetchSemanticsNode()
                            assertEquals(node.size.height.toFloat(), node.boundsInRoot.height, it)
                        }
                    }
                }
            }
        } finally {
            Locale.setDefault(original)
        }
    }
}
