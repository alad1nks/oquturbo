package com.alad1nks.oquturbo.feature.profile.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.alad1nks.oquturbo.core.data.reminders.ReminderActionObserver
import com.alad1nks.oquturbo.core.data.reminders.ReminderAuthorization
import com.alad1nks.oquturbo.core.data.reminders.ReminderCapability
import com.alad1nks.oquturbo.core.data.reminders.ReminderPending
import com.alad1nks.oquturbo.core.data.reminders.ReminderPhase
import com.alad1nks.oquturbo.core.data.reminders.ReminderPickerLabels
import com.alad1nks.oquturbo.core.data.reminders.ReminderState
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboLayout
import com.alad1nks.oquturbo.core.designsystem.theme.success
import com.alad1nks.oquturbo.core.ui.component.AppCard
import com.alad1nks.oquturbo.resources.AppResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ReminderSettingsCard(
    state: ReminderState,
    onEnabled: (Boolean) -> Unit,
    onChooseTime: (ReminderPickerLabels, Boolean) -> Unit,
    onAllow: () -> Unit,
    onSystemSettings: () -> Unit,
    onRetry: () -> Unit,
    actionObserver: ReminderActionObserver? = null,
    scrollObservation: () -> Map<String, String> = { emptyMap() },
) {
    val title = stringResource(AppResource.String.profile_settings_reminders)
    val status =
        stringResource(
            when (state.phase) {
                ReminderPhase.Loading -> AppResource.String.reminder_checking
                ReminderPhase.Off -> AppResource.String.reminder_off
                ReminderPhase.NeedsTime -> AppResource.String.reminder_needs_time
                ReminderPhase.Saving -> AppResource.String.reminder_saving
                ReminderPhase.RequestingPermission -> AppResource.String.reminder_requesting
                ReminderPhase.Scheduled ->
                    if (state.native?.limited == true) {
                        AppResource.String.reminder_limited
                    } else {
                        AppResource.String.reminder_scheduled
                    }
                ReminderPhase.SystemBlocked ->
                    if (state.native?.authorization == ReminderAuthorization.Requestable) {
                        AppResource.String.reminder_permission_needed
                    } else {
                        AppResource.String.reminder_blocked
                    }
                ReminderPhase.ReadError -> AppResource.String.reminder_read_error
                ReminderPhase.ScheduleError -> AppResource.String.reminder_schedule_error
                ReminderPhase.Unconfirmed -> AppResource.String.reminder_save_unconfirmed
                ReminderPhase.CancellationIncomplete -> AppResource.String.reminder_cancel_incomplete
                ReminderPhase.Unsupported ->
                    if (state.capability == ReminderCapability.IosPending) {
                        AppResource.String.reminder_ios_pending6a
                    } else {
                        AppResource.String.reminder_unsupported
                    }
            },
        )
    val picker =
        ReminderPickerLabels(
            stringResource(AppResource.String.reminder_picker_title),
            stringResource(AppResource.String.reminder_picker_local),
            stringResource(AppResource.String.reminder_save_time),
            stringResource(AppResource.String.reminder_cancel),
        )
    val saveEnable = stringResource(AppResource.String.reminder_save_enable)

    fun choose(enable: Boolean) = onChooseTime(if (enable) picker.copy(confirm = saveEnable) else picker, enable)
    val enabled = !state.busy && state.phase != ReminderPhase.CancellationIncomplete
    AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            val headingStyle =
                if (LocalDensity.current.fontScale > 1.25f) {
                    MaterialTheme.typography.titleMedium
                } else {
                    MaterialTheme.typography.titleLarge
                }
            Text(title, style = headingStyle, modifier = Modifier.semantics { heading() })
            if (state.desired != null && state.capability == ReminderCapability.Supported) {
                Switch(
                    state.desired == true,
                    { value ->
                        if (value && state.schedule == null) choose(true) else onEnabled(value)
                    },
                    enabled = enabled,
                    modifier =
                        Modifier.semantics {
                            contentDescription = title
                            stateDescription = status
                        },
                )
            }
            state.timeText?.let { ChosenTime(it) }
            if (state.busy) CircularProgressIndicator(Modifier.size(32.dp))
            val colors = MaterialTheme.colorScheme
            val statusColor =
                when (state.phase) {
                    ReminderPhase.Scheduled -> colors.success
                    ReminderPhase.SystemBlocked ->
                        if (state.native?.authorization == ReminderAuthorization.Requestable) {
                            colors.onSurface
                        } else {
                            colors.error
                        }
                    ReminderPhase.ScheduleError, ReminderPhase.ReadError, ReminderPhase.Unconfirmed,
                    ReminderPhase.CancellationIncomplete,
                    -> colors.error
                    else -> colors.onSurface
                }
            Text(status, style = headingStyle, color = statusColor)
            if (state.phase == ReminderPhase.Off) ReminderText(AppResource.String.reminder_purpose)
            when (state.phase) {
                ReminderPhase.Off -> {
                    if (state.schedule == null) {
                        ReminderAction(
                            AppResource.String.reminder_choose_enable,
                            actionObserver,
                            scrollObservation,
                        ) { choose(true) }
                    } else {
                        ReminderAction(
                            AppResource.String.reminder_change_time,
                            actionObserver,
                            scrollObservation,
                        ) { choose(false) }
                    }
                }
                ReminderPhase.NeedsTime -> {
                    ReminderText(AppResource.String.reminder_not_scheduled)
                    ReminderAction(
                        AppResource.String.reminder_choose_enable,
                        actionObserver,
                        scrollObservation,
                    ) { choose(true) }
                }
                ReminderPhase.Scheduled -> {
                    state.timeText?.let { ReminderText(stringResource(AppResource.String.reminder_around_time, it)) }
                    ReminderText(AppResource.String.reminder_accepted)
                    if (state.native?.limited == true) {
                        ReminderText(AppResource.String.reminder_quiet_hint)
                        ReminderAction(AppResource.String.reminder_system_settings, onClick = onSystemSettings)
                    }
                    ReminderAction(
                        AppResource.String.reminder_change_time,
                        actionObserver,
                        scrollObservation,
                    ) { choose(false) }
                }
                ReminderPhase.SystemBlocked -> {
                    if (state.native?.authorization == ReminderAuthorization.Requestable) {
                        ReminderAction(
                            AppResource.String.reminder_allow,
                            onClick = onAllow,
                        )
                    }
                    ReminderAction(AppResource.String.reminder_system_settings, onClick = onSystemSettings)
                    ReminderAction(
                        AppResource.String.reminder_change_time,
                        actionObserver,
                        scrollObservation,
                        secondary = true,
                    ) { choose(false) }
                }
                ReminderPhase.ScheduleError -> {
                    when (val pending = state.native?.pending) {
                        is ReminderPending.Known ->
                            if (pending.schedule == null) {
                                ReminderText(AppResource.String.reminder_not_scheduled)
                            } else {
                                state.oldPendingTimeText?.let {
                                    ReminderText(
                                        stringResource(AppResource.String.reminder_old_pending, it),
                                    )
                                }
                            }
                        else -> ReminderText(AppResource.String.reminder_pending_unknown)
                    }
                    ReminderAction(AppResource.String.reminder_retry, onClick = onRetry)
                    ReminderAction(
                        AppResource.String.reminder_change_time,
                        actionObserver,
                        scrollObservation,
                    ) { choose(false) }
                }
                ReminderPhase.ReadError, ReminderPhase.Unconfirmed -> {
                    ReminderAction(AppResource.String.reminder_retry, onClick = onRetry)
                    ReminderAction(
                        AppResource.String.reminder_replace_time,
                        actionObserver,
                        scrollObservation,
                        secondary = true,
                    ) {
                        choose(state.desired != false)
                    }
                }
                ReminderPhase.CancellationIncomplete ->
                    ReminderAction(
                        AppResource.String.reminder_retry_cancel,
                        onClick = onRetry,
                    )
                else -> Unit
            }
            when (state.phase) {
                ReminderPhase.Scheduled, ReminderPhase.SystemBlocked, ReminderPhase.NeedsTime,
                ReminderPhase.ScheduleError, ReminderPhase.ReadError, ReminderPhase.Unconfirmed,
                ->
                    ReminderAction(AppResource.String.reminder_turn_off, secondary = true) { onEnabled(false) }
                else -> Unit
            }
            ReminderText(AppResource.String.reminder_experimental)
            if (state.settingsOpenFailed) ReminderText(AppResource.String.reminder_open_settings_error)
            ReminderText(AppResource.String.reminder_os_caveat)
            if (state.capability == ReminderCapability.Supported) {
                ReminderText(
                    AppResource.String.reminder_after_practice,
                )
            }
        }
    }
}

// Preserve a single localized time summary for accessibility and the native reminder flow.
@Composable
private fun ChosenTime(time: String) {
    val label = stringResource(AppResource.String.reminder_time_label, "").trimEnd()
    val caption = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
    val display = MaterialTheme.typography.displayLarge
    val measurer = rememberTextMeasurer()
    BoxWithConstraints {
        val width = measurer.measure(time, display, softWrap = false).size.width.coerceAtLeast(1)
        val scale = (with(LocalDensity.current) { maxWidth.toPx() } / (width + 1)).coerceAtMost(1f)
        val digits = display.copy(fontSize = display.fontSize * scale, lineHeight = display.lineHeight * scale)
        Text(
            buildAnnotatedString {
                withStyle(caption.toParagraphStyle()) {
                    withStyle(caption.toSpanStyle()) { append("$label ") }
                }
                withStyle(digits.toParagraphStyle()) {
                    withStyle(digits.toSpanStyle()) { append(time) }
                }
            },
        )
    }
}

@Composable
private fun ReminderText(resource: StringResource) = ReminderText(stringResource(resource))

@Composable
private fun ReminderText(
    value: String,
) {
    Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
internal fun ReminderAction(
    label: StringResource,
    observer: ReminderActionObserver? = null,
    scrollObservation: () -> Map<String, String> = { emptyMap() },
    secondary: Boolean = false,
    onClick: () -> Unit,
) {
    val observation = rememberReminderActionObservation(observer, scrollObservation)
    val source = observation?.source ?: remember { MutableInteractionSource() }
    val colors = MaterialTheme.colorScheme
    val focused = source.collectIsFocusedAsState().value
    val shape = if (secondary) MaterialTheme.shapes.small else MaterialTheme.shapes.extraLarge
    Box(propagateMinConstraints = true) {
        Button(
            interactionSource = source,
            border =
                when {
                    secondary && focused -> BorderStroke(OquTurboLayout.focusStroke, colors.onSurface)
                    secondary -> BorderStroke(1.dp, colors.outline)
                    else -> null
                },
            colors =
                if (secondary) {
                    ButtonDefaults.buttonColors(containerColor = colors.surface, contentColor = colors.onSurface)
                } else {
                    ButtonDefaults.buttonColors()
                },
            shape = shape,
            contentPadding = PaddingValues(12.dp),
            onClick = {
                observation?.record("picker-ui-click")
                onClick()
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).then(observation.actionBounds()),
        ) {
            Text(
                stringResource(label),
                Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
            )
        }
        if (focused && !secondary) {
            // Keep the fill visible on both sides and draw above the Material focus overlay.
            Box(
                Modifier
                    .matchParentSize()
                    .padding(2.dp)
                    .border(OquTurboLayout.focusStroke, colors.onPrimary, shape),
            )
        }
    }
}
