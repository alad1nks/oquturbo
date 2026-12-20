package com.alad1nks.oquturbo

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.core.ui.component.AppBackButton
import com.alad1nks.oquturbo.core.ui.component.AppButton
import com.alad1nks.oquturbo.core.ui.component.AppButtonState
import com.alad1nks.oquturbo.core.ui.component.AppCard
import com.alad1nks.oquturbo.resources.AppResource
import org.jetbrains.compose.resources.stringResource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalTestApi::class)
class AppButtonTest {
    @Test
    fun focusContrastLight() = checkFocusContrast(dark = false)

    @Test
    fun focusContrastDark() = checkFocusContrast(dark = true)

    private fun checkFocusContrast(dark: Boolean) =
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalDensity provides Density(1f, 1.5f)) {
                    OquTurboTheme(darkTheme = dark) {
                        Column(Modifier.width(280.dp)) {
                            AppButton("Change reminder time", {}, Modifier.testTag("action"))
                            AppButton("Retry", {}, Modifier.testTag("error"), AppButtonState.Error)
                            AppButton("Even", {}, Modifier.testTag("selected"), selected = true)
                            AppButton("Odd", {}, Modifier.testTag("outlined"), selected = false)
                        }
                    }
                }
            }
            for (tag in listOf("action", "error", "selected", "outlined")) {
                val node = onNodeWithTag(tag)
                val bounds = node.fetchSemanticsNode().boundsInRoot

                fun assertRing(pressed: Boolean) {
                    node.assertIsFocused()
                    assertEquals(bounds, node.fetchSemanticsNode().boundsInRoot)
                    val pixels = node.captureToImage().toPixelMap()
                    val x = pixels.width / 2
                    val inset = if (tag == "outlined" && !pressed) 0 else 2
                    val fill = pixels[x, 7].luminance()
                    if (inset > 0) assertEquals(pixels[x, 7], pixels[x, 0])
                    for (y in inset until inset + 3) {
                        val ring = pixels[x, y].luminance()
                        val ratio = (maxOf(fill, ring) + 0.05f) / (minOf(fill, ring) + 0.05f)
                        assertTrue("$tag dark=$dark pressed=$pressed y=$y contrast=$ratio", ratio >= 3f)
                    }
                }

                node.requestFocus()
                assertRing(pressed = false)
                node.performKeyInput { keyDown(Key.Enter) }
                assertRing(pressed = true)
                node.performKeyInput { keyUp(Key.Enter) }
                assertRing(pressed = false)
            }
        }

    @Test
    fun onlyCompletedEnabledActionsActivate() =
        runComposeUiTest {
            val clicks = mutableListOf<AppButtonState>()
            setContent {
                OquTurboTheme {
                    Column {
                        AppButtonState.entries.forEach { state ->
                            AppButton(state.name, { clicks.add(state) }, Modifier.testTag(state.name), state)
                        }
                    }
                }
            }
            val action = onNodeWithTag("Default")
            action.performTouchInput {
                down(center)
                cancel()
            }
            onNodeWithTag("Disabled").assertIsNotEnabled().performTouchInput { click() }
            onNodeWithTag("Loading")
                .assertIsNotEnabled()
                .assert(
                    SemanticsMatcher.expectValue(
                        SemanticsProperties.ProgressBarRangeInfo,
                        ProgressBarRangeInfo.Indeterminate,
                    ),
                )
                .performTouchInput { click() }
            // Direct semantics activation must also respect the disabled state.
            onNodeWithTag("Disabled").performSemanticsAction(SemanticsActions.OnClick)
            onNodeWithTag("Loading").performSemanticsAction(SemanticsActions.OnClick)
            runOnIdle { assertTrue(clicks.isEmpty()) }
            action.assertHeightIsAtLeast(48.dp).performTouchInput { click() }
            onNodeWithTag("Error").performClick()
            runOnIdle { assertEquals(listOf(AppButtonState.Default, AppButtonState.Error), clicks) }
        }

    @Test
    fun keyboardFocusKeepsSelectionAndLongTextFits() =
        runComposeUiTest {
            var activations = 0
            val label = "Продолжить сегодняшнюю тренировку с игрой «Числовой спринт»"
            setContent {
                CompositionLocalProvider(LocalDensity provides Density(1f, 1.5f)) {
                    OquTurboTheme(darkTheme = true, languageCode = "ru") {
                        Column(Modifier.width(280.dp)) {
                            AppButton(label, {})
                            AppButton("Чётное", { activations++ }, Modifier.testTag("answer"), selected = true)
                        }
                    }
                }
            }
            onNodeWithText(label).requestFocus().assertIsFocused()
            val layouts = mutableListOf<TextLayoutResult>()
            onNodeWithText(label, useUnmergedTree = true)
                .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
            assertTrue(layouts.single().lineCount > 1)
            assertFalse(layouts.single().hasVisualOverflow)
            onNodeWithTag("answer")
                .requestFocus()
                .assertIsFocused()
                .assertIsSelected()
                .performKeyInput { pressKey(Key.Enter) }
            runOnIdle { assertEquals(1, activations) }
        }

    @Test
    fun staticCardsStayInertAndBackHasALocalizedName() =
        runComposeUiTest {
            var back = ""
            var clicks = 0
            setContent {
                OquTurboTheme {
                    back = stringResource(AppResource.String.app_back)
                    Column {
                        AppCard { Text("Static") }
                        AppCard(onClick = { clicks++ }) { Text("Active") }
                        AppBackButton(onClick = { clicks++ })
                    }
                }
            }
            onNodeWithText("Static").assertHasNoClickAction()
            onNodeWithText("Active").assertHeightIsAtLeast(48.dp).performClick()
            onNodeWithContentDescription(back).assertHeightIsAtLeast(48.dp).performClick()
            runOnIdle { assertEquals(2, clicks) }
        }
}
