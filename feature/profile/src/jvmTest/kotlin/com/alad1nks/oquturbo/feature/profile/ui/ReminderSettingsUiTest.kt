package com.alad1nks.oquturbo.feature.profile.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runDesktopComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import com.alad1nks.oquturbo.core.data.model.AppLanguage
import com.alad1nks.oquturbo.core.data.reminders.ReminderActionObserver
import com.alad1nks.oquturbo.core.data.reminders.ReminderCapability
import com.alad1nks.oquturbo.core.data.reminders.ReminderPhase
import com.alad1nks.oquturbo.core.data.reminders.ReminderState
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.resources.AppResource
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ReminderSettingsUiTest {
    @Test fun themeAndLanguageChoicesReflectStateAndCancelDoesNotSelect() =
        localized("en") {
            runDesktopComposeUiTest(width = 390, height = 820) {
                val settings = mutableStateOf(ProfileSettingsUiState())
                val languages = mutableListOf<AppLanguage>()
                setContent {
                    OquTurboTheme {
                        ProfileSettingsScreen(
                            settings.value,
                            {
                                languages.add(it)
                                settings.value = settings.value.copy(language = it)
                            },
                            { settings.value = settings.value.copy(darkThemeEnabled = it) },
                            {},
                            {},
                            {},
                            {},
                        )
                    }
                }
                onNodeWithText("Light · Selected").assertIsSelected()
                onNodeWithText("Dark").performClick()
                onNodeWithText("Dark · Selected").assertIsSelected()
                onNodeWithText("Light").performClick()
                onNodeWithText("Language").performClick()
                onNodeWithText("Cancel").performClick()
                assertTrue(languages.isEmpty())
                onNodeWithText("Language").performClick()
                onNodeWithText("English").performClick()
                onNodeWithText("English").assertExists()
                assertEquals(listOf(AppLanguage.English), languages)
            }
        }

    @Test fun scheduledTimeIsKeptAsOneSummaryAndChangeDoesNotRequestEnable() =
        localized("en") {
            runDesktopComposeUiTest(width = 320, height = 1600) {
                val actions = mutableListOf<String>()
                setContent {
                    CompositionLocalProvider(LocalDensity provides Density(1f, 1.5f)) {
                        OquTurboTheme {
                            ReminderSettingsCard(
                                reminderPreviewState(ReminderPhase.Scheduled).copy(timeText = "07:30 PM"),
                                { actions.add("enable=$it") },
                                { _, enable -> actions.add("choose=$enable") },
                                {},
                                {},
                                {},
                            )
                        }
                    }
                }
                val layouts = mutableListOf<TextLayoutResult>()
                onNodeWithText("Chosen time: 07:30 PM").assertIsDisplayed().performSemanticsAction(
                    SemanticsActions.GetTextLayoutResult,
                ) { it(layouts) }
                assertEquals(2, layouts.single().lineCount)
                assertFalse(layouts.single().hasVisualOverflow)
                onNodeWithText("Change time").performClick()
                onNodeWithText("Turn reminders off").performClick()
                assertEquals(listOf("choose=false", "enable=false"), actions)
            }
        }

    @Test fun unknownDesiredIsNotOffAndBusyKeepsBackAndOtherSettingsAvailable() =
        localized("en") {
            runDesktopComposeUiTest(width = 390, height = 800) {
                val state = mutableStateOf(ReminderState())
                var back = 0
                setContent {
                    OquTurboTheme {
                        ProfileSettingsScreen(
                            ProfileSettingsUiState(),
                            {},
                            {},
                            {},
                            {},
                            {},
                            { back++ },
                            state.value,
                        )
                    }
                }
                onNode(hasScrollAction()).performScrollToNode(hasText("Checking the setting…"))
                onNodeWithContentDescription("Reminders").assertDoesNotExist()
                for (phase in listOf(ReminderPhase.Saving, ReminderPhase.RequestingPermission)) {
                    runOnIdle { state.value = reminderPreviewState(phase, true) }
                    onNode(hasScrollAction()).performScrollToNode(hasContentDescription("Reminders"))
                    onNodeWithContentDescription("Reminders").assertIsOn().assertIsNotEnabled()
                    onNode(hasScrollAction()).performScrollToNode(hasText("Privacy policy"))
                    onNodeWithText("Privacy policy").assertIsDisplayed()
                }
                onAllNodes(hasClickAction()).onFirst().performClick()
                assertEquals(1, back)
            }
        }

    @Test fun legacyAndCancellationIncompleteExposeDesiredSeparatelyFromActualAvailability() =
        localized("en") {
            runDesktopComposeUiTest(width = 390, height = 1600) {
                val state = mutableStateOf(reminderPreviewState(ReminderPhase.NeedsTime, true, null))
                var enabledIntent: Boolean? = null
                var retry = 0
                setContent {
                    OquTurboTheme {
                        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                            ReminderSettingsCard(
                                state.value,
                                {},
                                { _, enable -> enabledIntent = enable },
                                {},
                                {},
                                { retry++ },
                            )
                        }
                    }
                }
                onNodeWithContentDescription("Reminders").assertIsOn()
                onNodeWithText("Choose time and enable").performClick()
                assertEquals(true, enabledIntent)
                onNodeWithText("Scheduled").assertDoesNotExist()
                runOnIdle { state.value = reminderPreviewState(ReminderPhase.CancellationIncomplete, false) }
                onNodeWithContentDescription("Reminders").assertIsOff().assertIsNotEnabled()
                onNodeWithText("Turning off is not complete.").assertExists()
                onNodeWithText("Retry turning off").performClick()
                assertEquals(1, retry)
                runOnIdle { state.value = ReminderState(ReminderCapability.Unsupported, ReminderPhase.Unsupported) }
                onNodeWithContentDescription("Reminders").assertDoesNotExist()
                onNodeWithText("Choose time and enable").assertDoesNotExist()
            }
        }

    @Test fun narrowRussianAndKazakhRecoveryActionsWrapWithoutOverflow() {
        for ((locale, labels) in listOf(
            "ru" to listOf("Повторить", "Выбрать новое время", "Выключить напоминания"),
            "kk" to listOf("Қайталау", "Жаңа уақыт таңдау", "Еске салғыштарды өшіру"),
        )) localized(locale) {
            runDesktopComposeUiTest(width = 320, height = 640) {
                setContent {
                    CompositionLocalProvider(LocalDensity provides Density(1f, 1.5f)) {
                        OquTurboTheme {
                            ProfileSettingsScreen(ProfileSettingsUiState(), {
                            }, {}, {}, {}, {}, {}, reminderPreviewState(ReminderPhase.ReadError, null, null))
                        }
                    }
                }
                for (label in labels) {
                    onNode(hasScrollAction()).performScrollToNode(hasText(label))
                    val node = onNodeWithText(label).assertIsDisplayed()
                    val layouts = mutableListOf<TextLayoutResult>()
                    node.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
                    assertEquals(1, layouts.size)
                    assertFalse(layouts.single().hasVisualOverflow, label)
                }
            }
        }
    }

    @Test fun optionalAndThrowingObserversPreserveOneRealClick() =
        localized("en") {
            for (observer in listOf(null, ReminderActionObserver { _, _ -> error("observer failure") })) {
                runDesktopComposeUiTest(width = 390, height = 800) {
                    var clicks = 0
                    setContent {
                        OquTurboTheme {
                            ReminderAction(AppResource.String.reminder_change_time, observer) { clicks++ }
                        }
                    }
                    onNodeWithText("Change time").performTouchInput { click() }
                    runOnIdle { assertEquals(1, clicks) }
                }
            }
        }

    @Test fun canceledPressDoesNotForwardAndObserverSurvivesRecompositionDuringPress() =
        localized("en") {
            runDesktopComposeUiTest(width = 390, height = 800) {
                val first = mutableListOf<Pair<String, Map<String, String>>>()
                val second = mutableListOf<Pair<String, Map<String, String>>>()
                val observer = mutableStateOf(ReminderActionObserver { event, fields -> first.add(event to fields) })
                val label = mutableStateOf(AppResource.String.reminder_change_time)
                var clicks = 0
                setContent {
                    OquTurboTheme {
                        ReminderAction(label.value, observer.value) { clicks++ }
                    }
                }
                onNodeWithText("Change time").performTouchInput { down(center) }
                runOnIdle {
                    assertEquals(1, first.count { it.first == "picker-ui-press" })
                    observer.value = ReminderActionObserver { event, fields -> second.add(event to fields) }
                    label.value = AppResource.String.reminder_replace_time
                }
                onNodeWithText("Choose a new time").performTouchInput { up() }
                runOnIdle {
                    assertEquals(1, clicks)
                    assertEquals(1, second.count { it.first == "picker-ui-click" })
                    assertEquals(
                        first.single { it.first == "picker-ui-press" }.second["press"],
                        second.single { it.first == "picker-ui-release" }.second["press"],
                    )
                }
                onNodeWithText("Choose a new time").performTouchInput { down(center) }
                runOnIdle { assertEquals(1, second.count { it.first == "picker-ui-press" }) }
                onNodeWithText("Choose a new time").performTouchInput {
                    moveTo(Offset(center.x, height.toFloat() + 40f))
                    up()
                }
                runOnIdle {
                    assertEquals(1, clicks)
                    assertEquals(1, second.count { it.first == "picker-ui-cancel" })
                    val lastPress = second.last { it.first == "picker-ui-press" }.second["press"]
                    assertEquals(lastPress, second.single { it.first == "picker-ui-cancel" }.second["press"])
                    assertTrue(second.all { it.second.containsKey("left") })
                }
            }
        }

    private fun localized(code: String, block: () -> Unit) {
        val old = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag(code))
            block()
        } finally {
            Locale.setDefault(old)
        }
    }
}
