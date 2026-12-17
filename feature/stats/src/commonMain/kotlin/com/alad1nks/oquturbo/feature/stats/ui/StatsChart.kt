package com.alad1nks.oquturbo.feature.stats.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alad1nks.oquturbo.core.data.model.GameSession
import com.alad1nks.oquturbo.core.ui.component.AppButton
import com.alad1nks.oquturbo.feature.stats.data.toStatsGame
import com.alad1nks.oquturbo.feature.stats.data.toStatsMode
import com.alad1nks.oquturbo.feature.stats.model.ModeTrend
import com.alad1nks.oquturbo.resources.AppResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun StatsScoreHistory(trend: ModeTrend, modifier: Modifier = Modifier) {
    val maximum = (trend.scores.maxOrNull() ?: 0).coerceAtLeast(1)
    var selected by remember(trend) { mutableStateOf(trend.sessions.lastIndex) }
    var end by remember(trend) { mutableStateOf(trend.scores.size) }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(AppResource.String.stats_progress_history), style = MaterialTheme.typography.titleMedium)
        if (trend.scores.isEmpty()) Text(stringResource(AppResource.String.stats_progress_no_dates))
        // Keep long retained series accessible without composing the entire journal on first display.
        val first = (end - 5).coerceAtLeast(0)
        for (index in first until end) {
            val score = trend.scores[index]
            val session = trend.sessions.getOrNull(index)
            val points = stringResource(AppResource.String.stats_progress_points, score)
            if (session == null) {
                Text(points)
            } else {
                AppButton(
                    stringResource(
                        AppResource.String.stats_progress_day,
                        weeklyDate(session.completedEpochDay),
                        points,
                    ),
                    onClick = { selected = index },
                    modifier = Modifier.fillMaxWidth(),
                    selected = selected == index,
                )
            }
            Box(
                Modifier.fillMaxWidth((score.toFloat() / maximum).coerceIn(0f, 1f))
                    .height(12.dp).background(MaterialTheme.colorScheme.primary, CircleShape),
            )
            if (session != null && index == selected) SessionSummary(session)
        }
        if (end < trend.scores.size) {
            AppButton(
                stringResource(AppResource.String.stats_progress_newer),
                onClick = {
                    end += 5
                    selected = end - 1
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (first > 0) {
            AppButton(
                stringResource(AppResource.String.stats_progress_older),
                onClick = {
                    end = first
                    selected = end - 1
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun SessionSummary(session: GameSession) {
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.primaryContainer) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                stringResource(session.game.toStatsGame().titleResource()),
                style = MaterialTheme.typography.titleLarge,
            )
            Text(modeTitle(session.mode.toStatsMode(), session.variantId))
            Text(
                stringResource(
                    if (session.isNewRecord) {
                        AppResource.String.stats_new_record_label
                    } else {
                        AppResource.String.stats_progress_ordinary
                    },
                ),
            )
            Text(
                pluralStringResource(
                    AppResource.Plural.stats_correct_answers_count,
                    session.correctAnswers,
                    session.correctAnswers,
                ),
            )
            val seconds = session.durationMillis / 1000
            val duration =
                if (seconds < 1) {
                    stringResource(AppResource.String.memory_grid_duration_less_than_one_second)
                } else {
                    "${(seconds / 60).toString().padStart(2, '0')}:${(seconds % 60).toString().padStart(2, '0')}"
                }
            Text(stringResource(AppResource.String.stats_progress_session, duration, session.correctAnswers))
        }
    }
}
