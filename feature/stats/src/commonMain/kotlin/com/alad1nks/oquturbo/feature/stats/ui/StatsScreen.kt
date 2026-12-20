package com.alad1nks.oquturbo.feature.stats.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboLayout
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboType
import com.alad1nks.oquturbo.core.ui.component.AppButton
import com.alad1nks.oquturbo.core.ui.component.AppCard
import com.alad1nks.oquturbo.core.ui.component.appBackground
import com.alad1nks.oquturbo.feature.stats.model.ModeTrend
import com.alad1nks.oquturbo.feature.stats.model.StatsGame
import com.alad1nks.oquturbo.feature.stats.model.StatsMode
import com.alad1nks.oquturbo.feature.stats.model.StatsPeriod
import com.alad1nks.oquturbo.feature.stats.model.StatsUiState
import com.alad1nks.oquturbo.resources.AppResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun StatsRouteContent(
    viewModel: StatsViewModel,
    onGamesClick: () -> Unit,
    onGameClick: (StatsGame, StatsPeriod) -> Unit,
    onActivityClick: (StatsGame, StatsMode?, StatsPeriod) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()

    StatsScreen(
        uiState = uiState,
        onRetry = viewModel::retry,
        onPeriodSelected = viewModel::selectPeriod,
        onDaySelected = viewModel::selectDay,
        onGameSelected = viewModel::selectGame,
        onModeSelected = viewModel::selectMode,
        onGamesClick = onGamesClick,
        onGameClick = { game -> onGameClick(game, uiState.period) },
        onActivityClick = { game, mode -> onActivityClick(game, mode, uiState.period) },
        modifier = modifier,
    )
}

@Composable
internal fun StatsScreen(
    uiState: StatsUiState,
    onRetry: () -> Unit = {},
    onPeriodSelected: (StatsPeriod) -> Unit,
    onDaySelected: (Int) -> Unit,
    onGameSelected: (StatsGame) -> Unit,
    onModeSelected: (ModeTrend) -> Unit,
    onGamesClick: () -> Unit,
    onGameClick: (StatsGame) -> Unit,
    onActivityClick: (StatsGame, StatsMode?) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize().appBackground()) {
        val wide = maxWidth >= 800.dp
        val inset = Modifier.padding(horizontal = if (wide) 40.dp else OquTurboLayout.pageGutter)
        LazyColumn(
            modifier =
                Modifier
                    .align(Alignment.TopCenter)
                    .widthIn(max = if (wide) 1200.dp else OquTurboLayout.pageMaxWidth)
                    .fillMaxWidth()
                    .statusBarsPadding(),
            contentPadding = PaddingValues(top = 24.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            val data = uiState.snapshot
            val lifetime = uiState.period == StatsPeriod.AllTime
            val paired =
                wide && !data.loading && !data.unavailable && !data.isNewUser &&
                    data.hasActivity && data.activityDays.isNotEmpty()
            item {
                Column(inset, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        stringResource(
                            AppResource.String.stats_progress_day,
                            stringResource(AppResource.String.oquturbo_navigation_progress),
                            stringResource(uiState.period.titleResource()),
                        ).uppercase(),
                        style = OquTurboType.metadata,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    val active = data.activityDays.count { it.practiced }
                    Text(
                        when {
                            data.loading -> stringResource(AppResource.String.practice_history_loading)
                            data.unavailable -> stringResource(AppResource.String.stats_progress_unavailable)
                            data.isNewUser -> stringResource(AppResource.String.stats_empty_title)
                            lifetime -> stringResource(AppResource.String.stats_progress_lifetime)
                            else -> stringResource(AppResource.String.stats_progress_active, active)
                        },
                        style =
                            if (data.unavailable && LocalDensity.current.fontScale > 1.25f) {
                                MaterialTheme.typography.headlineSmall
                            } else {
                                MaterialTheme.typography.headlineLarge
                            },
                    )
                    if (!paired) PeriodSelector(uiState.period, onPeriodSelected)
                    Text(
                        stringResource(AppResource.String.stats_progress_scope),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            if (data.loading) return@LazyColumn
            if (data.unavailable || data.historyError) {
                item { HistoryError(onRetry, inset) }
            }
            if (data.recordsError) item { RecordsError(onRetry, inset) }
            if (data.unavailable) return@LazyColumn
            if (paired) {
                item {
                    Row(inset.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        SummarySection(data.summary, lifetime, Modifier.weight(1f)) {
                            PeriodSelector(uiState.period, onPeriodSelected)
                        }
                        ActivitySection(
                            days = data.activityDays,
                            selectedDay = uiState.selectedDay,
                            onDaySelected = onDaySelected,
                            modifier = Modifier.weight(1f),
                            showRecentLabel = lifetime,
                        )
                    }
                }
            } else if (!data.isNewUser && lifetime) {
                item { SummarySection(data.summary, true, inset) }
                item {
                    Text(
                        stringResource(AppResource.String.stats_progress_recent),
                        inset,
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
            }
            if (!paired && !data.isNewUser && data.activityDays.isNotEmpty()) {
                item { ActivitySection(data.activityDays, uiState.selectedDay, onDaySelected, inset) }
            }
            when {
                data.isNewUser -> item { NewUserEmptyState(onGamesClick, inset) }
                !data.hasActivity ->
                    item {
                        if (data.activityDays.any { it.practiced } || data.historyError || data.recordsError) {
                            Text(stringResource(AppResource.String.stats_progress_no_dates), inset)
                        } else {
                            PeriodEmptyState(inset)
                        }
                    }
                else -> {
                    if (!paired && !lifetime) item { SummarySection(data.summary, false, inset) }
                    item {
                        DynamicsSection(
                            trends = uiState.snapshot.trends,
                            selectedGame = uiState.selectedGame,
                            selectedModeTrend = uiState.selectedModeTrend,
                            onGameSelected = onGameSelected,
                            onModeSelected = onModeSelected,
                            modifier = inset,
                        )
                    }
                    if (uiState.snapshot.skills.isNotEmpty()) {
                        item {
                            SkillsSection(
                                skills = uiState.snapshot.skills,
                                modifier = inset,
                            )
                        }
                    }
                    if (uiState.snapshot.games.isNotEmpty()) {
                        item {
                            GamesStatsSection(
                                games = uiState.snapshot.games,
                                onGameClick = onGameClick,
                                modifier = inset,
                            )
                        }
                    }
                    if (uiState.snapshot.recentActivity.isNotEmpty()) {
                        item {
                            RecentHistorySection(
                                activities = uiState.snapshot.recentActivity,
                                onActivityClick = onActivityClick,
                                modifier = inset,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NewUserEmptyState(
    onGamesClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.primaryContainer) {
            Text(stringResource(AppResource.String.stats_empty_message), Modifier.fillMaxWidth().padding(16.dp))
        }
        AppCard(Modifier.fillMaxWidth()) {
            Text(stringResource(AppResource.String.stats_progress_start), Modifier.padding(16.dp))
        }
        AppButton(stringResource(AppResource.String.stats_go_to_games), onGamesClick, Modifier.fillMaxWidth())
    }
}

@Composable
internal fun HistoryError(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        AppCard(Modifier.fillMaxWidth()) {
            Text(
                stringResource(AppResource.String.stats_progress_missing),
                Modifier.padding(16.dp),
                color = MaterialTheme.colorScheme.error,
            )
        }
        AppButton(stringResource(AppResource.String.practice_history_retry), onRetry, Modifier.fillMaxWidth())
    }
}

@Composable
private fun PeriodEmptyState(modifier: Modifier = Modifier) {
    EmptyStateCard(
        icon = Icons.Filled.Equalizer,
        title = stringResource(AppResource.String.stats_period_empty_title),
        message = stringResource(AppResource.String.stats_period_empty_message),
        modifier = modifier,
    )
}

@Composable
private fun EmptyStateCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    action: @Composable (() -> Unit)? = null,
) {
    AppCard(
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = OquTurboLayout.pageGutter, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(52.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            action?.invoke()
        }
    }
}

@Composable
internal fun RecordsError(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(AppResource.String.stats_progress_records_error), color = MaterialTheme.colorScheme.error)
        AppButton(stringResource(AppResource.String.practice_history_retry), onRetry, Modifier.fillMaxWidth())
    }
}
