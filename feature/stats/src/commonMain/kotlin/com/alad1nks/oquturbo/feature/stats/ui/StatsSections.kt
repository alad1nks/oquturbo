package com.alad1nks.oquturbo.feature.stats.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.alad1nks.oquturbo.core.designsystem.theme.success
import com.alad1nks.oquturbo.core.ui.component.AppButton
import com.alad1nks.oquturbo.core.ui.component.AppCard
import com.alad1nks.oquturbo.feature.stats.model.ActivityStatus
import com.alad1nks.oquturbo.feature.stats.model.GameStatsRow
import com.alad1nks.oquturbo.feature.stats.model.GameTrend
import com.alad1nks.oquturbo.feature.stats.model.ModeTrend
import com.alad1nks.oquturbo.feature.stats.model.RecentActivity
import com.alad1nks.oquturbo.feature.stats.model.RecentActivityType
import com.alad1nks.oquturbo.feature.stats.model.SkillInsight
import com.alad1nks.oquturbo.feature.stats.model.StatsDayActivity
import com.alad1nks.oquturbo.feature.stats.model.StatsGame
import com.alad1nks.oquturbo.feature.stats.model.StatsMode
import com.alad1nks.oquturbo.feature.stats.model.StatsPeriod
import com.alad1nks.oquturbo.feature.stats.model.StatsSummary
import com.alad1nks.oquturbo.feature.stats.model.StatsTrend
import com.alad1nks.oquturbo.resources.AppResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.absoluteValue

@Composable
internal fun PeriodSelector(
    selectedPeriod: StatsPeriod,
    onPeriodSelected: (StatsPeriod) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    FlowRow(
        modifier = modifier.fillMaxWidth().padding(contentPadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StatsPeriod.entries.forEach { period ->
            AppButton(
                label = stringResource(period.titleResource()),
                selected = selectedPeriod == period,
                onClick = { onPeriodSelected(period) },
            )
        }
    }
}

@Composable
internal fun SummarySection(
    summary: StatsSummary,
    lifetime: Boolean,
    modifier: Modifier = Modifier,
    periodControls: (@Composable () -> Unit)? = null,
) {
    val minutes = pluralStringResource(AppResource.Plural.stats_minutes_count, summary.minutes, summary.minutes)
    val games = stringResource(AppResource.String.stats_progress_journal, summary.games)
    val correct =
        pluralStringResource(
            AppResource.Plural.stats_correct_answers_count,
            summary.correctAnswers,
            summary.correctAnswers,
        )
    Column(modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.primaryContainer) {
            Column(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(if (periodControls == null) 8.dp else 12.dp),
            ) {
                Text(if (lifetime) correct else minutes, style = MaterialTheme.typography.titleLarge)
                if (!lifetime) {
                    Text(games)
                    Text(correct)
                } else if (periodControls != null) {
                    Text(minutes)
                    Text(pluralStringResource(AppResource.Plural.stats_games_count, summary.games, summary.games))
                }
                periodControls?.invoke()
            }
        }
        if (lifetime && periodControls == null) {
            AppCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(minutes, style = MaterialTheme.typography.titleLarge)
                    Text(pluralStringResource(AppResource.Plural.stats_games_count, summary.games, summary.games))
                }
            }
        }
    }
}

@Composable
internal fun ActivitySection(
    days: List<StatsDayActivity>,
    selectedDay: StatsDayActivity?,
    onDaySelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    showRecentLabel: Boolean = false,
) {
    AppCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (showRecentLabel) {
                Text(
                    stringResource(AppResource.String.stats_progress_recent),
                    style = MaterialTheme.typography.titleLarge,
                )
            }
            val complete = days.count { it.status == ActivityStatus.DailyComplete }
            Text(
                stringResource(AppResource.String.stats_progress_plans, complete),
                style = MaterialTheme.typography.titleLarge,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                days.forEach { day ->
                    val label = stringResource(day.weekday.titleResource())
                    val status = day.status.description()
                    val date = stringResource(AppResource.String.stats_progress_day, label, day.dayNumber.toString())
                    val description = stringResource(AppResource.String.stats_progress_day, date, status)
                    Surface(
                        modifier =
                            Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                .clip(MaterialTheme.shapes.small)
                                .statsFocus()
                                .clickable(role = Role.Button) { onDaySelected(day.id) }
                                .semantics(mergeDescendants = true) { contentDescription = description },
                        shape = MaterialTheme.shapes.small,
                        color =
                            if (day.status == ActivityStatus.DailyComplete) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.background
                            },
                        border =
                            if (selectedDay?.id == day.id) {
                                androidx.compose.foundation.BorderStroke(
                                    2.dp,
                                    MaterialTheme.colorScheme.primary,
                                )
                            } else {
                                null
                            },
                    ) {
                        Column(Modifier.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(label, style = MaterialTheme.typography.labelMedium)
                            Text(
                                day.status.mark(day.dayNumber.toString()),
                                color =
                                    if (day.status == ActivityStatus.DailyComplete) {
                                        MaterialTheme.colorScheme.success
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    },
                            )
                        }
                    }
                }
            }
            ActivityKey(days.map { it.status })
            selectedDay?.let { day ->
                Text(
                    stringResource(
                        AppResource.String.stats_progress_day,
                        weeklyDate(day.id.toLong()),
                        day.status.description(),
                    ),
                    style = MaterialTheme.typography.titleMedium,
                )
                if (day.games > 0) {
                    Text(
                        stringResource(
                            AppResource.String.stats_day_details_summary,
                            stringResource(AppResource.String.stats_progress_journal, day.games),
                            pluralStringResource(AppResource.Plural.stats_minutes_count, day.minutes, day.minutes),
                        ),
                    )
                }
            }
        }
    }
}

@Composable
internal fun ActivityKey(statuses: List<ActivityStatus>) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        statuses.distinct().forEach { status ->
            Text(status.mark(status.description()), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
internal fun ActivityStatus.description(): String =
    stringResource(
        when (this) {
            ActivityStatus.GamesOnly -> AppResource.String.stats_progress_practice
            ActivityStatus.None -> AppResource.String.stats_progress_rest
            else -> titleResource()
        },
    )

@Composable
internal fun ActivityStatus.mark(label: String): String =
    stringResource(
        when (this) {
            ActivityStatus.DailyComplete -> AppResource.String.stats_progress_marks
            ActivityStatus.GamesOnly, ActivityStatus.DailyPartial -> AppResource.String.stats_progress_dot
            ActivityStatus.None -> AppResource.String.stats_progress_dash
            ActivityStatus.Missing -> AppResource.String.stats_progress_question
            ActivityStatus.PracticeUnknownPlan -> AppResource.String.stats_progress_unknown_mark
        },
        label,
    )

internal fun Modifier.statsFocus(): Modifier =
    composed {
        var focused by remember { mutableStateOf(false) }
        onFocusChanged { focused = it.isFocused }
            .then(
                if (focused) {
                    Modifier.border(
                        3.dp,
                        MaterialTheme.colorScheme.onSurface,
                        MaterialTheme.shapes.small,
                    )
                } else {
                    Modifier
                },
            )
    }

@Composable
internal fun DynamicsSection(
    trends: List<GameTrend>,
    selectedGame: StatsGame?,
    selectedModeTrend: ModeTrend?,
    onGameSelected: (StatsGame) -> Unit,
    onModeSelected: (ModeTrend) -> Unit,
    modifier: Modifier = Modifier,
) {
    StatsSection(
        title = stringResource(AppResource.String.stats_dynamics_title),
        modifier = modifier,
        contentPadding = PaddingValues(vertical = StatsCardContentPadding),
    ) {
        Text(
            text = stringResource(AppResource.String.stats_game_label),
            modifier = Modifier.padding(horizontal = StatsCardContentPadding),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SelectorRow {
            items(items = trends, key = { it.game }) { trend ->
                AppButton(
                    selected = selectedGame == trend.game,
                    onClick = { onGameSelected(trend.game) },
                    label = stringResource(trend.game.titleResource()),
                )
            }
        }

        val modes = trends.firstOrNull { it.game == selectedGame }?.modes.orEmpty()
        if (modes.isNotEmpty()) {
            Text(
                text = stringResource(AppResource.String.stats_mode_label),
                modifier = Modifier.padding(horizontal = StatsCardContentPadding),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            SelectorRow {
                items(items = modes, key = { "${it.mode.name}:${it.variantId.orEmpty()}" }) { mode ->
                    AppButton(
                        selected = selectedModeTrend?.sameSeries(mode) == true,
                        onClick = { onModeSelected(mode) },
                        label = mode.title(),
                    )
                }
            }
        }

        if (selectedModeTrend == null) {
            NotEnoughDynamics(modifier = Modifier.padding(horizontal = StatsCardContentPadding))
        } else {
            ModeTrendContent(
                trend = selectedModeTrend,
                horizontalContentPadding = PaddingValues(horizontal = StatsCardContentPadding),
            )
        }
    }
}

@Composable
internal fun ModeTrendContent(
    trend: ModeTrend,
    modifier: Modifier = Modifier,
    horizontalContentPadding: PaddingValues = PaddingValues(),
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (trend.hasNewRecord) {
            Surface(
                modifier = Modifier.padding(horizontalContentPadding),
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Text(
                    text = stringResource(AppResource.String.stats_new_record_label),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
        StatsScoreHistory(trend, Modifier.padding(horizontalContentPadding))
        if (trend.scores.size in 1..2) {
            NotEnoughDynamics(modifier = Modifier.padding(horizontalContentPadding))
        } else if (trend.comparisonPercent == null && trend.scores.isNotEmpty()) {
            Text(stringResource(AppResource.String.stats_progress_compare), Modifier.padding(horizontalContentPadding))
        }
        Column(Modifier.padding(horizontalContentPadding), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TrendMetric(
                label = stringResource(AppResource.String.stats_record),
                value = trend.record,
                modifier = Modifier.fillMaxWidth(),
            )
            TrendMetric(
                label = stringResource(AppResource.String.stats_last_result),
                value = trend.lastResult,
                modifier = Modifier.fillMaxWidth(),
            )
            TrendMetric(
                label = stringResource(AppResource.String.stats_average_result),
                value = trend.averageResult,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        trend.comparisonPercent?.let { comparison ->
            val comparisonText =
                when {
                    comparison > 0 ->
                        stringResource(AppResource.String.stats_comparison_higher, comparison)
                    comparison < 0 ->
                        stringResource(AppResource.String.stats_comparison_lower, comparison.absoluteValue)
                    else -> stringResource(AppResource.String.stats_comparison_same)
                }
            Text(
                text = comparisonText,
                modifier = Modifier.padding(horizontalContentPadding),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun TrendMetric(
    label: String,
    value: Int?,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text =
                    value?.let {
                        stringResource(AppResource.String.stats_progress_points, it)
                    } ?: stringResource(AppResource.String.practice_day_unknown),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
internal fun NotEnoughDynamics(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = stringResource(AppResource.String.stats_not_enough_dynamics_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(AppResource.String.stats_not_enough_dynamics_message),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
internal fun SkillsSection(
    skills: List<SkillInsight>,
    modifier: Modifier = Modifier,
) {
    StatsSection(
        title = stringResource(AppResource.String.stats_skills_title),
        modifier = modifier,
    ) {
        skills.forEach { insight -> SkillRow(insight) }
    }
}

@Composable
private fun SkillRow(insight: SkillInsight) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = stringResource(insight.skill.titleResource()),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text =
                        pluralStringResource(
                            AppResource.Plural.stats_games_count,
                            insight.trainings,
                            insight.trainings,
                        ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (insight.showComparison) {
                    Text(
                        text = insight.description(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (insight.showComparison && insight.trend != StatsTrend.NotEnoughData) {
                Text(
                    text = stringResource(insight.trend.titleResource()),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun SkillInsight.description(): String =
    averageChangePercent?.let { change ->
        if (change >= 0) {
            stringResource(AppResource.String.stats_skill_positive_change, change)
        } else {
            stringResource(AppResource.String.stats_skill_negative_change, change.absoluteValue)
        }
    } ?: stringResource(AppResource.String.stats_skill_not_enough)

@Composable
internal fun GamesStatsSection(
    games: List<GameStatsRow>,
    onGameClick: (StatsGame) -> Unit,
    modifier: Modifier = Modifier,
) {
    StatsSection(
        title = stringResource(AppResource.String.stats_by_games_title),
        modifier = modifier,
    ) {
        games.forEach { row -> GameStatsItem(row = row, onClick = { onGameClick(row.game) }) }
    }
}

@Composable
private fun GameStatsItem(
    row: GameStatsRow,
    onClick: () -> Unit,
) {
    val openDescription = stringResource(AppResource.String.stats_open_details)
    Surface(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .statsFocus().clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = row.game.icon(),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = stringResource(row.game.titleResource()),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text =
                        stringResource(
                            AppResource.String.stats_game_row_summary,
                            pluralStringResource(
                                AppResource.Plural.stats_games_count,
                                row.gamesPlayed,
                                row.gamesPlayed,
                            ),
                            pluralStringResource(
                                AppResource.Plural.stats_modes_count,
                                row.totalModes,
                                row.totalModes,
                            ),
                            pluralStringResource(
                                AppResource.Plural.stats_minutes_count,
                                row.minutes,
                                row.minutes,
                            ),
                        ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text =
                        row.modesWithRecords?.let { count ->
                            pluralStringResource(
                                AppResource.Plural.stats_game_records_modes,
                                row.totalModes,
                                count,
                                row.totalModes,
                            )
                        } ?: stringResource(AppResource.String.stats_progress_records_error),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = openDescription,
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
internal fun RecentHistorySection(
    activities: List<RecentActivity>,
    onActivityClick: (StatsGame, StatsMode?) -> Unit,
    modifier: Modifier = Modifier,
) {
    StatsSection(
        title = stringResource(AppResource.String.stats_recent_history_title),
        modifier = modifier,
    ) {
        activities.forEach { activity ->
            RecentHistoryItem(
                activity = activity,
                onClick = activity.game?.let { game -> ({ onActivityClick(game, activity.mode) }) },
            )
        }
    }
}

@Composable
private fun RecentHistoryItem(
    activity: RecentActivity,
    onClick: (() -> Unit)?,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .statsFocus().clickable(enabled = onClick != null, onClick = { onClick?.invoke() })
                .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
        ) {
            Box(modifier = Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector =
                        if (activity.type == RecentActivityType.DailyTraining) {
                            Icons.Filled.EventAvailable
                        } else {
                            activity.game?.icon() ?: Icons.Filled.History
                        },
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = activity.description(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = activity.timeDescription(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (onClick != null) {
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun RecentActivity.description(): String {
    val gameTitle = game?.let { stringResource(it.titleResource()) }.orEmpty()
    val modeTitle = mode?.let { mode -> modeTitle(mode, variantId) }.orEmpty()
    return when (type) {
        RecentActivityType.NewRecord ->
            stringResource(AppResource.String.stats_history_new_record, gameTitle, modeTitle, score ?: 0)
        RecentActivityType.DailyTraining -> stringResource(AppResource.String.stats_history_daily_completed)
        RecentActivityType.GameResult ->
            stringResource(AppResource.String.stats_history_game_result, gameTitle, modeTitle, score ?: 0)
        RecentActivityType.PersonalBest ->
            stringResource(AppResource.String.stats_history_personal_best, gameTitle, modeTitle, score ?: 0)
    }
}

@Composable
private fun RecentActivity.timeDescription(): String =
    when (daysAgo) {
        0 -> stringResource(AppResource.String.stats_today)
        1 -> stringResource(AppResource.String.stats_yesterday)
        else -> pluralStringResource(AppResource.Plural.stats_days_ago, daysAgo, daysAgo)
    }

private fun ModeTrend.sameSeries(other: ModeTrend): Boolean =
    mode == other.mode && variantId == other.variantId

@Composable
internal fun StatsSection(
    title: String,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(StatsCardContentPadding),
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        AppCard(
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(contentPadding),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                content = content,
            )
        }
    }
}

@Composable
private fun SelectorRow(content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = StatsCardContentPadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        content = content,
    )
}

private val StatsCardContentPadding = 16.dp
