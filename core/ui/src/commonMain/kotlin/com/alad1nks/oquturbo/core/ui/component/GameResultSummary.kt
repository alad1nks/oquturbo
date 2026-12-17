package com.alad1nks.oquturbo.core.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboLayout
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboType

/** Localized, labeled values from a completed session. Omit unavailable facts, including practice targets. */
data class GameResultSummary(
    val outcome: String,
    val score: String,
    val correctCount: String? = null,
    val duration: String? = null,
    val earnedXp: String? = null,
    val levelProgress: String? = null,
    val target: String? = null,
    val personalBest: String? = null,
)

@Composable
fun GameResultCard(
    summary: GameResultSummary,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    Column(modifier, verticalArrangement = Arrangement.spacedBy(OquTurboLayout.gap)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.small,
            color = colors.surface,
            contentColor = colors.onSurface,
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(OquTurboLayout.tightGap),
            ) {
                Text(summary.outcome, style = type.labelLarge, color = colors.primary)
                Text(summary.score, style = type.headlineLarge)
                val details = listOfNotNull(summary.correctCount, summary.duration, summary.earnedXp)
                if (details.isNotEmpty()) {
                    Text(details.joinToString(" · "), style = type.bodyMedium)
                }
                summary.levelProgress?.let {
                    Text(it, style = OquTurboType.metadata, color = colors.onSurfaceVariant)
                }
            }
        }
        listOfNotNull(summary.target, summary.personalBest).forEach {
            Text(
                it,
                modifier = Modifier.fillMaxWidth(),
                style = type.bodyLarge,
                color = colors.onBackground,
                textAlign = TextAlign.Center,
            )
        }
    }
}

data class GameResultAction(
    val label: String,
    val onClick: () -> Unit,
)

@Composable
fun GameResultActions(
    primary: GameResultAction,
    modifier: Modifier = Modifier,
    secondary: GameResultAction? = null,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(OquTurboLayout.gap)) {
        AppButton(primary.label, primary.onClick, Modifier.fillMaxWidth())
        if (secondary != null) {
            val interactions = remember { MutableInteractionSource() }
            val focused by interactions.collectIsFocusedAsState()
            val colors = MaterialTheme.colorScheme
            OutlinedButton(
                onClick = secondary.onClick,
                modifier = Modifier.fillMaxWidth().heightIn(min = OquTurboLayout.minTouchTarget),
                shape = MaterialTheme.shapes.small,
                colors =
                    ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.surface,
                        contentColor = colors.onSurface,
                    ),
                border = if (focused) appFocusBorder() else BorderStroke(1.dp, colors.primary),
                interactionSource = interactions,
            ) {
                Text(secondary.label, textAlign = TextAlign.Center, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
