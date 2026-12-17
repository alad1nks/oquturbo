package com.alad1nks.oquturbo.core.ui.component

import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboLayout
import com.alad1nks.oquturbo.resources.AppResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun GameHeader(
    scoreLabel: String,
    score: String,
    recordLabel: String,
    record: String,
    modifier: Modifier = Modifier,
    leadingContent: (@Composable () -> Unit)? = null,
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        // Reserve space for both metrics before play. Never switch layout when a score gains digits.
        val gap = 12.dp
        val action = if (leadingContent != null) OquTurboLayout.headerActionSize + gap else 0.dp
        val metricWidth = (maxWidth - action - gap) / 2
        if (metricWidth < 96.dp * LocalDensity.current.fontScale) {
            Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                leadingContent?.invoke()
                GameScoreBadge(scoreLabel, score, Modifier.fillMaxWidth())
                GameScoreBadge(recordLabel, record, Modifier.fillMaxWidth())
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(gap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                leadingContent?.invoke()
                GameScoreBadge(scoreLabel, score, Modifier.weight(1f))
                GameScoreBadge(recordLabel, record, Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun GameHeaderActionButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    val interactions = remember { MutableInteractionSource() }
    val focused by interactions.collectIsFocusedAsState()
    val shape = MaterialTheme.shapes.medium
    val ring = if (focused) Modifier.border(appFocusBorder(), shape) else Modifier
    FilledTonalIconButton(
        interactionSource = interactions,
        colors =
            IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
        onClick = onClick,
        modifier = modifier.size(OquTurboLayout.headerActionSize).then(ring),
        shape = shape,
    ) {
        Icon(
            imageVector = icon,
            contentDescription =
                contentDescription ?: if (icon == Icons.Filled.Pause) {
                    stringResource(
                        AppResource.String.word_flow_pause,
                    )
                } else {
                    null
                },
            modifier = Modifier.size(OquTurboLayout.headerIconSize),
        )
    }
}
