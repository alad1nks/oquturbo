package com.alad1nks.oquturbo.core.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboLayout
import com.alad1nks.oquturbo.resources.AppResource
import org.jetbrains.compose.resources.stringResource

enum class AppButtonState { Default, Disabled, Loading, Error }

@Composable
internal fun appFocusBorder() = BorderStroke(OquTurboLayout.focusStroke, MaterialTheme.colorScheme.onSurface)

/**
 * Leave [selected] null for an action, or supply the current selection for an answer choice.
 * For an error action, supply the recovery label and callback. Loading replaces the label.
 */
@Composable
fun AppButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    state: AppButtonState = AppButtonState.Default,
    selected: Boolean? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val colors = MaterialTheme.colorScheme
    val enabled = state == AppButtonState.Default || state == AppButtonState.Error
    val pressed by interactionSource.collectIsPressedAsState()
    val focused by interactionSource.collectIsFocusedAsState()
    val outlined = selected == false && state == AppButtonState.Default
    // Cap the radius at the two-line pill size so longer translations clear the curved ends.
    val shape = if (selected == null) RoundedCornerShape(36.dp) else MaterialTheme.shapes.small
    val solidFocus = focused && enabled && (!outlined || pressed)
    val border =
        when {
            solidFocus -> null
            focused && enabled -> appFocusBorder()
            outlined && !pressed -> BorderStroke(1.dp, colors.outline)
            else -> null
        }
    // Compose honors MotionDurationScale. Start a choice press at primary rather than
    // crossfading from the surface, so the inverted label stays legible throughout.
    val press by animateFloatAsState(if (pressed && enabled) 1f else 0f, tween(120))
    val fill =
        when {
            !enabled -> colors.primaryContainer
            outlined && !pressed -> colors.surface
            state == AppButtonState.Error -> lerp(colors.error, colors.onSurface, press)
            else -> lerp(colors.primary, colors.onSurface, press)
        }
    val textColor =
        when {
            !enabled -> colors.onSurfaceVariant
            pressed -> colors.background
            outlined -> colors.onSurface
            else -> colors.onPrimary
        }
    Box(
        modifier =
            modifier
                .sizeIn(minWidth = OquTurboLayout.minTouchTarget, minHeight = OquTurboLayout.minTouchTarget)
                .background(fill, shape)
                .then(if (border == null) Modifier else Modifier.border(border, shape))
                .semantics {
                    if (selected != null) this.selected = selected
                    if (state == AppButtonState.Loading) progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
                }.clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    enabled = enabled,
                    onClick = { if (enabled) onClick() },
                ),
        contentAlignment = Alignment.Center,
    ) {
        if (solidFocus) {
            // Keep fill on both sides of the ring, even when the surrounding surface matches onPrimary.
            Box(
                Modifier
                    .matchParentSize()
                    .padding(2.dp)
                    .border(OquTurboLayout.focusStroke, colors.onPrimary, shape),
            )
        }
        Text(
            modifier = Modifier.padding(12.dp),
            text =
                when {
                    state == AppButtonState.Loading -> stringResource(AppResource.String.practice_loading_short)
                    selected == true -> stringResource(AppResource.String.app_selected_label, label)
                    else -> label
                },
            style = MaterialTheme.typography.labelLarge,
            color = textColor,
            textAlign = TextAlign.Center,
        )
    }
}
