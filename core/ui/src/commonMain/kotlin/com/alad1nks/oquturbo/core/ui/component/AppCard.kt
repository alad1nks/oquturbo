package com.alad1nks.oquturbo.core.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.dp
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboLayout

enum class AppCardTone { Neutral, Primary, Secondary, Subdued }

/** Page and subordinate surfaces; callers own content padding and scrolling. */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    tone: AppCardTone = AppCardTone.Neutral,
    containerColor: Color = Color.Unspecified,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier,
        shape = if (compact) MaterialTheme.shapes.small else MaterialTheme.shapes.large,
        colors = appCardColors(tone, containerColor),
        border = appCardBorder(tone),
        elevation = flatCardElevation(),
        content = content,
    )
}

@Composable
fun AppCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    compact: Boolean = false,
    tone: AppCardTone = AppCardTone.Neutral,
    containerColor: Color = Color.Unspecified,
    content: @Composable ColumnScope.() -> Unit,
) {
    val interactions = remember { MutableInteractionSource() }
    val focused by interactions.collectIsFocusedAsState()
    Card(
        onClick = onClick,
        interactionSource = interactions,
        modifier = modifier.sizeIn(minWidth = OquTurboLayout.minTouchTarget, minHeight = OquTurboLayout.minTouchTarget),
        enabled = enabled,
        shape = if (compact) MaterialTheme.shapes.small else MaterialTheme.shapes.large,
        colors = appCardColors(tone, containerColor),
        border = if (focused && enabled) appFocusBorder() else appCardBorder(tone),
        elevation = flatCardElevation(),
        content = content,
    )
}

private val AppCardTone.isAccent get() = this == AppCardTone.Primary || this == AppCardTone.Secondary

@Composable
private fun appCardColors(tone: AppCardTone, containerColor: Color) =
    CardDefaults.cardColors(
        containerColor =
            containerColor.takeOrElse {
                when (tone) {
                    AppCardTone.Neutral -> MaterialTheme.colorScheme.surface
                    AppCardTone.Primary -> MaterialTheme.colorScheme.primaryContainer
                    AppCardTone.Secondary -> MaterialTheme.colorScheme.secondaryContainer
                    AppCardTone.Subdued -> MaterialTheme.colorScheme.surfaceContainerLow
                }
            },
        contentColor =
            when (tone) {
                AppCardTone.Primary -> MaterialTheme.colorScheme.onPrimaryContainer
                AppCardTone.Secondary -> MaterialTheme.colorScheme.onSecondaryContainer
                else -> MaterialTheme.colorScheme.onSurface
            },
    )

@Composable
private fun appCardBorder(tone: AppCardTone): BorderStroke? =
    if (tone.isAccent) {
        null
    } else {
        BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (tone == AppCardTone.Subdued) 0.42f else 0.55f),
        )
    }

@Composable
private fun flatCardElevation() =
    CardDefaults.cardElevation(defaultElevation = 0.dp, focusedElevation = 0.dp, hoveredElevation = 0.dp)
