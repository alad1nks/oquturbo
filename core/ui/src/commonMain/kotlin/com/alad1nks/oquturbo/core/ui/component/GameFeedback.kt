package com.alad1nks.oquturbo.core.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboLayout
import com.alad1nks.oquturbo.core.designsystem.theme.success
import com.alad1nks.oquturbo.resources.AppResource
import org.jetbrains.compose.resources.stringResource

enum class GameOutcome { Correct, Wrong, Timeout, Interrupted }

/** Place below the answers so wrapping detail never displaces the answer targets. */
@Composable
fun GameFeedback(
    outcome: GameOutcome,
    modifier: Modifier = Modifier,
    detail: String? = null,
) {
    val colors = MaterialTheme.colorScheme
    val (title, icon, accent) =
        when (outcome) {
            GameOutcome.Correct -> Triple(AppResource.String.word_flow_correct, Icons.Filled.Check, colors.success)
            GameOutcome.Wrong -> Triple(AppResource.String.word_flow_wrong_title, Icons.Filled.Close, colors.error)
            GameOutcome.Timeout ->
                Triple(
                    AppResource.String.word_flow_timeout_title,
                    Icons.Filled.Schedule,
                    colors.error,
                )
            GameOutcome.Interrupted ->
                Triple(
                    AppResource.String.word_flow_paused_title,
                    Icons.Filled.Pause,
                    colors.primary,
                )
        }
    Surface(
        modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(2.dp, accent),
        color = colors.surface,
    ) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(OquTurboLayout.textGap)) {
            Icon(icon, contentDescription = null, tint = accent)
            Column(verticalArrangement = Arrangement.spacedBy(OquTurboLayout.tightGap)) {
                Text(stringResource(title), style = MaterialTheme.typography.labelLarge, color = accent)
                detail?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
            }
        }
    }
}
