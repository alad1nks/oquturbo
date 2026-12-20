package com.alad1nks.oquturbo.feature.home.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.ViewColumn
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.alad1nks.oquturbo.core.data.model.DailyTrainingEntry
import com.alad1nks.oquturbo.core.data.model.GameId
import com.alad1nks.oquturbo.core.data.model.GameModeId
import com.alad1nks.oquturbo.core.data.model.GameSeriesKey
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboLayout
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboType
import com.alad1nks.oquturbo.core.designsystem.theme.decorativeAccent
import com.alad1nks.oquturbo.core.designsystem.theme.success
import com.alad1nks.oquturbo.core.ui.component.AppButton
import com.alad1nks.oquturbo.core.ui.component.AppButtonState
import com.alad1nks.oquturbo.core.ui.component.AppCard
import com.alad1nks.oquturbo.core.ui.component.AppCardTone
import com.alad1nks.oquturbo.core.ui.component.appBackground
import com.alad1nks.oquturbo.core.ui.preview.ScreenshotPreview
import com.alad1nks.oquturbo.resources.AppResource
import kotlinx.coroutines.flow.first
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun HomeRoute(
    viewModel: HomeViewModel,
    onStartTrainingClick: (DailyTrainingEntry) -> Unit,
    onGamesClick: () -> Unit,
    onViewProgressClick: () -> Unit,
    onModeStatisticsClick: (GameSeriesKey) -> Unit,
    onWeeklyReviewClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    LifecycleResumeEffect(viewModel) {
        viewModel.refreshHome()
        onPauseOrDispose {}
    }

    HomeScreen(
        uiState = uiState,
        onStartTrainingClick = { viewModel.startTraining(onStartTrainingClick) },
        onGamesClick = onGamesClick,
        onViewProgressClick = onViewProgressClick,
        onRetryTrainingClick = viewModel::retryDailyTraining,
        onRetryPersonalResultClick = viewModel::retryPersonalResult,
        onRetryPracticeHistoryClick = viewModel::retryPracticeHistory,
        onModeStatisticsClick = onModeStatisticsClick,
        onWeeklyReviewClick = onWeeklyReviewClick,
        modifier = modifier,
    )
}

@Composable
internal fun HomeScreen(
    uiState: HomeUiState,
    onStartTrainingClick: () -> Unit,
    onGamesClick: () -> Unit = {},
    onViewProgressClick: () -> Unit = {},
    onRetryTrainingClick: () -> Unit = {},
    onRetryPersonalResultClick: () -> Unit = {},
    onRetryPracticeHistoryClick: () -> Unit = {},
    onModeStatisticsClick: (GameSeriesKey) -> Unit = {},
    onWeeklyReviewClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
) {
    var childReturnIndex by rememberSaveable { mutableIntStateOf(-1) }
    var childReturnOffset by rememberSaveable { mutableIntStateOf(0) }
    var childSection by rememberSaveable { mutableIntStateOf(0) }
    var childWidth by rememberSaveable { mutableIntStateOf(0) }
    // Removing the bottom bar can enlarge the outgoing Home viewport and clamp its list.
    // Restore the exact anchor on return, or the originating section if the width changed.
    val returning = remember { childReturnIndex >= 0 }
    BoxWithConstraints(modifier = modifier.fillMaxSize().appBackground()) {
        val wide = maxWidth >= 800.dp
        val width = constraints.maxWidth
        val gutter = if (wide) 40.dp else OquTurboLayout.pageGutter
        val limit = if (wide) 1120.dp + gutter * 2 else OquTurboLayout.pageMaxWidth
        var practiceHeight by remember { mutableIntStateOf(0) }
        var settledPracticeHeight by remember { mutableIntStateOf(0) }
        val gapPx = with(LocalDensity.current) { OquTurboLayout.gap.roundToPx() }

        LaunchedEffect(Unit) {
            if (returning) {
                val savedIndex = childReturnIndex
                childReturnIndex = -1
                when {
                    childWidth == width -> listState.scrollToItem(savedIndex, childReturnOffset)
                    !wide -> listState.scrollToItem(childSection)
                    else -> {
                        listState.scrollToItem(1)
                        if (childSection == 3) {
                            val height = snapshotFlow { practiceHeight }.first { it > 0 }
                            listState.scrollToItem(1, height + gapPx)
                            // A resized loading card cannot reserve its previous height. Follow its first
                            // settled measurement only while the user stays at our temporary anchor.
                            val index = listState.firstVisibleItemIndex
                            val offset = listState.firstVisibleItemScrollOffset

                            fun atAnchor() =
                                !listState.isScrollInProgress && listState.firstVisibleItemIndex == index &&
                                    listState.firstVisibleItemScrollOffset == offset

                            snapshotFlow { settledPracticeHeight > 0 || !atAnchor() }.first { it }
                            if (atAnchor() && settledPracticeHeight > 0 && settledPracticeHeight != height) {
                                listState.scrollToItem(1, settledPracticeHeight + gapPx)
                            }
                        }
                    }
                }
            }
        }

        fun captureChildReturnPosition(section: Int) {
            if (childReturnIndex < 0) {
                childReturnIndex = listState.firstVisibleItemIndex
                childReturnOffset = listState.firstVisibleItemScrollOffset
                childSection = section
                childWidth = width
            }
        }

        val welcome =
            uiState.noActivity && uiState.personalResult is PersonalResultState.Loaded &&
                uiState.dailyTraining?.completedCount == 0 && !uiState.trainingLoadFailed
        val training: @Composable () -> Unit =
            {
                TrainingCard(
                    welcome = welcome,
                    training = uiState.dailyTraining,
                    focus = uiState.focus,
                    failed = uiState.trainingLoadFailed,
                    starting = uiState.isStartingTraining,
                    onGamesClick = onGamesClick,
                    onViewProgressClick = onViewProgressClick,
                    onRetryTrainingClick = onRetryTrainingClick,
                    onStartTrainingClick = onStartTrainingClick,
                )
            }
        val practice: @Composable () -> Unit =
            {
                PracticeRhythmCard(uiState.practiceRhythm, onRetryPracticeHistoryClick) {
                    captureChildReturnPosition(2)
                    onWeeklyReviewClick()
                }
            }
        val result: @Composable () -> Unit =
            {
                PersonalResultCard(
                    state = uiState.personalResult,
                    onRetryClick = onRetryPersonalResultClick,
                    onModeStatisticsClick = { series ->
                        captureChildReturnPosition(3)
                        onModeStatisticsClick(series)
                    },
                )
            }
        LazyColumn(
            state = listState,
            modifier =
                Modifier.align(Alignment.TopCenter).widthIn(max = limit).fillMaxWidth().statusBarsPadding(),
            contentPadding = PaddingValues(start = gutter, top = 24.dp, end = gutter, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(OquTurboLayout.gap),
        ) {
            item { TodayHeader(uiState, welcome) }
            if (wide) {
                item {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(OquTurboLayout.sectionGap),
                    ) {
                        Box(Modifier.weight(1f)) { training() }
                        Column(
                            Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(OquTurboLayout.gap),
                        ) {
                            Box(
                                Modifier.onGloballyPositioned {
                                    practiceHeight = it.size.height
                                    if (uiState.practiceRhythm != PracticeRhythmState.Loading) {
                                        settledPracticeHeight = it.size.height
                                    }
                                },
                            ) { practice() }
                            result()
                        }
                    }
                }
            } else {
                item { training() }
                item(key = "practice-rhythm") { practice() }
                item(key = "personal-result") { result() }
            }
            item(key = "recent-records") { RecentRecords(records = uiState.recentRecords) }
        }
    }
}

@Composable
private fun TodayHeader(state: HomeUiState, welcome: Boolean) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            stringResource(
                AppResource.String.home_today_brand,
                stringResource(AppResource.String.home_title),
                stringResource(AppResource.String.stats_today),
            ).uppercase(),
            style = OquTurboType.metadata,
            color = colors.primary,
        )
        if (welcome || state.dailyTraining == null || state.trainingLoadFailed) {
            TodaySun(Modifier.align(Alignment.CenterHorizontally).padding(top = 32.dp).size(124.dp))
            if (welcome) {
                Text(
                    stringResource(AppResource.String.home_today_welcome),
                    Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.headlineLarge,
                )
                Text(
                    stringResource(AppResource.String.home_today_invite),
                    Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    color = colors.onSurfaceVariant,
                )
            }
            Column(Modifier.align(Alignment.CenterHorizontally), horizontalAlignment = Alignment.CenterHorizontally) {
                TodayLevel(state)
            }
        } else {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val title = stringResource(AppResource.String.home_today_training)
                if (maxWidth / LocalDensity.current.fontScale < 300.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        TodaySun(Modifier.size(68.dp))
                        Text(title, style = MaterialTheme.typography.titleLarge)
                        TodayLevel(state)
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(title, style = MaterialTheme.typography.headlineLarge)
                            TodayLevel(state)
                        }
                        TodaySun(Modifier.size(68.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun TodayLevel(state: HomeUiState) {
    val colors = MaterialTheme.colorScheme
    if (state.currentLevelXp != null && state.xpPerLevel != null) {
        val xp =
            stringResource(AppResource.String.profile_xp_format, state.currentLevelXp, state.xpPerLevel)
        Text(
            stringResource(AppResource.String.home_today_level, state.overallLevel, xp),
            style = OquTurboType.metadata,
            color = colors.onSurfaceVariant,
        )
        val rank =
            stringArrayResource(AppResource.Array.profile_rank_names).getOrNull(state.rankNumber - 1)
                ?: stringResource(AppResource.String.profile_rank_neutral_format, state.rankNumber)
        Text(
            stringResource(AppResource.String.home_rank, rank),
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
        )
    }
}

// Normalized geometry from the 96-unit Sunprint illustration.
@Composable
internal fun TodaySun(modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Canvas(modifier) {
        val unit = size.minDimension / 96
        repeat(12) {
            rotate(it * 30f) {
                drawLine(
                    colors.decorativeAccent,
                    Offset(48 * unit, 11 * unit),
                    Offset(48 * unit, 23 * unit),
                    strokeWidth = 12 * unit,
                    cap = StrokeCap.Round,
                )
            }
        }
        drawCircle(colors.onBackground, radius = 25 * unit)
        for (x in listOf(40, 56)) {
            drawOval(colors.background, Offset((x - 3.5f) * unit, 41.5f * unit), Size(7 * unit, 11 * unit))
        }
    }
}

@Composable
private fun TrainingCard(
    focus: HomeFocusState,
    training: HomeUiState.DailyTraining?,
    failed: Boolean,
    starting: Boolean,
    welcome: Boolean,
    onStartTrainingClick: () -> Unit,
    onGamesClick: () -> Unit,
    onViewProgressClick: () -> Unit,
    onRetryTrainingClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    if (failed || training == null || training.items.isEmpty()) {
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                if (failed) {
                    stringResource(AppResource.String.home_training_unavailable)
                } else {
                    stringResource(AppResource.String.home_training_loading)
                },
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
            AppButton(
                label = stringResource(AppResource.String.home_retry_training),
                onClick = onRetryTrainingClick,
                modifier = Modifier.fillMaxWidth(),
                state = if (failed && !starting) AppButtonState.Default else AppButtonState.Loading,
            )
            TrainingFocusStatus(focus)
        }
        return
    }
    val next = training.nextItem
    val count = stringResource(AppResource.String.home_training_progress, training.completedCount, training.totalCount)
    TrainingSurface(welcome) {
        Column(
            Modifier.fillMaxWidth().padding(if (welcome) 0.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (next == null) CompletedTrainingHeader()
            if (!welcome) Text(count.uppercase(), style = OquTurboType.metadata, color = colors.primary)
            if (next != null) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = colors.surface,
                    border = BorderStroke(2.dp, colors.primary),
                ) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            if (welcome) {
                                count
                            } else {
                                stringResource(
                                    AppResource.String.home_today_next,
                                    training.items.indexOf(next) + 1,
                                ).uppercase()
                            },
                            style = OquTurboType.metadata,
                            color = colors.primary,
                        )
                        Text(stringResource(next.game.titleResource()), style = MaterialTheme.typography.titleLarge)
                        Text(
                            stringResource(
                                AppResource.String.home_today_goal,
                                stringResource(next.mode.titleResource()),
                                next.requiredScore,
                            ),
                            color = colors.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
            Column {
                training.items.forEachIndexed { index, item ->
                    if (item != next) TrainingItem(index + 1, item)
                }
            }
            AppButton(
                label =
                    when {
                        next == null -> stringResource(AppResource.String.home_today_explore)
                        training.completedCount == 0 -> stringResource(AppResource.String.home_start_training)
                        else ->
                            stringResource(
                                AppResource.String.home_today_resume,
                                stringResource(next.game.titleResource()),
                            )
                    },
                onClick = if (next == null) onGamesClick else onStartTrainingClick,
                modifier = Modifier.fillMaxWidth(),
                state = if (starting) AppButtonState.Loading else AppButtonState.Default,
            )
            if (next == null) {
                val interactions = remember { MutableInteractionSource() }
                val focused by interactions.collectIsFocusedAsState()
                TextButton(
                    onClick = onViewProgressClick,
                    enabled = !starting,
                    interactionSource = interactions,
                    modifier = Modifier.fillMaxWidth().heightIn(min = OquTurboLayout.minTouchTarget),
                    border = if (focused) BorderStroke(OquTurboLayout.focusStroke, colors.onSurface) else null,
                ) {
                    Text(stringResource(AppResource.String.home_view_progress), textAlign = TextAlign.Center)
                }
            }
            TrainingFocusStatus(focus)
        }
    }
}

@Composable
private fun TrainingSurface(welcome: Boolean, content: @Composable () -> Unit) {
    if (welcome) {
        content()
    } else {
        AppCard(modifier = Modifier.fillMaxWidth(), tone = AppCardTone.Primary) { content() }
    }
}

@Composable
private fun TrainingItem(position: Int, item: HomeUiState.TrainingItem) {
    val completed = stringResource(AppResource.String.home_training_item_completed)
    Row(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
            if (item.isCompleted) stateDescription = completed
        },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(
                AppResource.String.home_today_sequence,
                position,
                stringResource(item.game.titleResource()),
                stringResource(
                    AppResource.String.home_today_goal,
                    stringResource(item.mode.titleResource()),
                    item.requiredScore,
                ),
            ),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (item.isCompleted) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.success)
        }
    }
}

@Composable
private fun CompletedTrainingHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            modifier = Modifier.size(40.dp),
            tint = MaterialTheme.colorScheme.success,
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(AppResource.String.home_training_completed),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                text = stringResource(AppResource.String.home_training_completed_message),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f),
            )
        }
    }
}

@Composable
private fun RecentRecords(records: List<HomeUiState.RecentRecord>) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(AppResource.String.home_recent_records),
            style = MaterialTheme.typography.titleLarge,
        )
        AppCard(
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (records.isEmpty()) {
                Text(
                    text = stringResource(AppResource.String.home_no_recent_records),
                    modifier = Modifier.padding(18.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
                    records.forEach { record ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            ) {
                                Box(
                                    modifier = Modifier.size(42.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = record.game.icon(),
                                        contentDescription = null,
                                        modifier = Modifier.size(21.dp),
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = stringResource(record.game.titleResource()),
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                                Text(
                                    text = record.modeTitle(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = record.score.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }
    }
}

internal fun HomeUiState.Game.titleResource(): StringResource =
    when (this) {
        HomeUiState.Game.NumberSprint -> AppResource.String.remember_number_title
        HomeUiState.Game.WideEye -> AppResource.String.kenkoz_title
        HomeUiState.Game.DontTap -> AppResource.String.baspa_title
        HomeUiState.Game.MemoryGrid -> AppResource.String.memory_grid_title
        HomeUiState.Game.WordFlow -> AppResource.String.word_flow_title
        HomeUiState.Game.DualFocus -> AppResource.String.dual_focus_title
        HomeUiState.Game.RotationMatch -> AppResource.String.rotation_match_title
        HomeUiState.Game.NumberTrail -> AppResource.String.number_trail_title
        HomeUiState.Game.SymbolCount -> AppResource.String.symbol_count_title
        HomeUiState.Game.RuleSwitch -> AppResource.String.rule_switch_title
    }

internal fun HomeUiState.Mode.titleResource(): StringResource =
    when (this) {
        HomeUiState.Mode.Classic -> AppResource.String.remember_number_menu_item_classic_title
        HomeUiState.Mode.Binary -> AppResource.String.remember_number_menu_item_binary_title
        HomeUiState.Mode.Custom -> AppResource.String.remember_number_menu_item_custom_title
        HomeUiState.Mode.Characters -> AppResource.String.kenkoz_game_menu_item_characters_title
        HomeUiState.Mode.Words -> AppResource.String.kenkoz_game_menu_item_words_title
        HomeUiState.Mode.FindDifference -> AppResource.String.kenkoz_game_menu_item_find_difference_title
        HomeUiState.Mode.WideLine -> AppResource.String.kenkoz_game_menu_item_wide_line_title
        HomeUiState.Mode.Categories -> AppResource.String.baspa_game_menu_categories_title
        HomeUiState.Mode.Letter -> AppResource.String.baspa_game_menu_letter_title
        HomeUiState.Mode.WordLength -> AppResource.String.baspa_game_menu_word_length_title
        HomeUiState.Mode.TextColor -> AppResource.String.baspa_game_menu_text_color_title
        HomeUiState.Mode.TrueFalse -> AppResource.String.baspa_game_menu_true_false_title
        HomeUiState.Mode.Math -> AppResource.String.baspa_game_menu_math_title
        HomeUiState.Mode.SpeedReading -> AppResource.String.baspa_game_menu_speed_reading_title
        HomeUiState.Mode.Route -> AppResource.String.memory_grid_route_title
        HomeUiState.Mode.Reverse -> AppResource.String.memory_grid_reverse_title
        HomeUiState.Mode.Flash -> AppResource.String.memory_grid_flash_title
        HomeUiState.Mode.Context -> AppResource.String.word_flow_context_mode
        HomeUiState.Mode.Match -> AppResource.String.dual_focus_match_mode
        HomeUiState.Mode.Rotation -> AppResource.String.rotation_match_mode
        HomeUiState.Mode.Ascending -> AppResource.String.number_trail_mode
        HomeUiState.Mode.Count -> AppResource.String.symbol_count_mode
        HomeUiState.Mode.Switch -> AppResource.String.rule_switch_mode
    }

@Composable
private fun HomeUiState.RecentRecord.modeTitle(): String {
    val title = stringResource(mode.titleResource())
    if (mode == HomeUiState.Mode.Context) {
        val language = variantId?.wordFlowLanguageResource()?.let { stringResource(it) } ?: return title
        return "$title · $language"
    }
    val settings = variantId?.toCustomSettings() ?: return title
    return buildString {
        append(title)
        append(" · ")
        append(stringResource(AppResource.String.remember_number_menu_item_custom_dialog_length))
        append(": ")
        append(settings.length)
        append(" · ")
        append(stringResource(AppResource.String.remember_number_menu_item_custom_dialog_available_digits))
        append(": ")
        append(settings.digits)
    }
}

internal fun String.wordFlowLanguageResource(): StringResource? =
    when (this) {
        "en" -> AppResource.String.language_english
        "ru" -> AppResource.String.language_russian
        "kk" -> AppResource.String.language_kazakh
        else -> null
    }

private fun String.toCustomSettings(): CustomSettings? {
    val values =
        split(';').associate { part ->
            val separator = part.indexOf(':')
            if (separator < 1) return null
            part.substring(0, separator) to part.substring(separator + 1)
        }
    return CustomSettings(
        length = values["length"]?.toIntOrNull() ?: return null,
        digits = values["digits"]?.takeIf(String::isNotBlank) ?: return null,
    )
}

private data class CustomSettings(val length: Int, val digits: String)

internal fun HomeUiState.Game.icon(): ImageVector =
    when (this) {
        HomeUiState.Game.NumberSprint -> Icons.Filled.Bolt
        HomeUiState.Game.WideEye -> Icons.Filled.Visibility
        HomeUiState.Game.DontTap -> Icons.Filled.Block
        HomeUiState.Game.MemoryGrid -> Icons.Filled.GridView
        HomeUiState.Game.WordFlow -> Icons.Filled.AutoStories
        HomeUiState.Game.DualFocus -> Icons.Filled.ViewColumn
        HomeUiState.Game.RotationMatch -> Icons.Filled.RotateRight
        HomeUiState.Game.NumberTrail -> Icons.Filled.FormatListNumbered
        HomeUiState.Game.SymbolCount -> Icons.Filled.FormatListNumbered
        HomeUiState.Game.RuleSwitch -> Icons.Filled.SwapHoriz
    }

@Preview(
    name = "Home — new user",
    widthDp = 390,
    heightDp = 1000,
)
@ScreenshotPreview
@Composable
private fun HomeScreenPreview() {
    TrainingStatePreview(completedCount = 0)
}

@Preview(
    name = "Home — populated",
    widthDp = 390,
    heightDp = 1100,
)
@ScreenshotPreview
@Composable
private fun HomeScreenPopulatedPreview() {
    OquTurboTheme {
        HomeScreen(
            uiState =
                HomeUiState(
                    personalResult = previewNoRecentResult(),
                    overallLevel = 17,
                    rankNumber = 4,
                    currentLevelXp = 340,
                    xpPerLevel = 500,
                    dailyTraining = previewDailyTraining(completed = false),
                    recentRecords =
                        listOf(
                            HomeUiState.RecentRecord(
                                game = HomeUiState.Game.NumberSprint,
                                mode = HomeUiState.Mode.Custom,
                                variantId = "length:12;digits:013579",
                                score = 12,
                            ),
                            HomeUiState.RecentRecord(
                                game = HomeUiState.Game.WideEye,
                                mode = HomeUiState.Mode.FindDifference,
                                score = 31,
                            ),
                            HomeUiState.RecentRecord(
                                game = HomeUiState.Game.DontTap,
                                mode = HomeUiState.Mode.SpeedReading,
                                score = 24,
                            ),
                        ),
                ),
            onStartTrainingClick = {},
        )
    }
}

@Preview(
    name = "Home — completed training",
    widthDp = 390,
    heightDp = 1000,
)
@ScreenshotPreview
@Composable
private fun HomeScreenCompletedTrainingPreview() {
    OquTurboTheme {
        HomeScreen(
            uiState =
                HomeUiState(
                    personalResult = previewNoRecentResult(),
                    overallLevel = 21,
                    rankNumber = 5,
                    currentLevelXp = 50,
                    xpPerLevel = 500,
                    dailyTraining = previewDailyTraining(completed = true),
                ),
            onStartTrainingClick = {},
        )
    }
}

internal fun previewDailyTraining(completed: Boolean): HomeUiState.DailyTraining {
    val items =
        listOf(
            previewTrainingItem(
                id = "number-sprint-classic",
                gameId = GameId.NumberSprint,
                modeId = GameModeId.NumberSprintClassic,
                game = HomeUiState.Game.NumberSprint,
                mode = HomeUiState.Mode.Classic,
                requiredScore = 8,
                isCompleted = true,
            ),
            previewTrainingItem(
                id = "wide-eye-words",
                gameId = GameId.WideEye,
                modeId = GameModeId.WideEyeWords,
                game = HomeUiState.Game.WideEye,
                mode = HomeUiState.Mode.Words,
                requiredScore = 12,
                isCompleted = completed,
            ),
            previewTrainingItem(
                id = "dont-tap-math",
                gameId = GameId.DontTap,
                modeId = GameModeId.DontTapMath,
                game = HomeUiState.Game.DontTap,
                mode = HomeUiState.Mode.Math,
                requiredScore = 10,
                isCompleted = completed,
            ),
        )
    return HomeUiState.DailyTraining(items = items)
}

private fun previewTrainingItem(
    id: String,
    gameId: GameId,
    modeId: GameModeId,
    game: HomeUiState.Game,
    mode: HomeUiState.Mode,
    requiredScore: Int,
    isCompleted: Boolean,
) =
    HomeUiState.TrainingItem(
        entry =
            DailyTrainingEntry(
                id = id,
                game = gameId,
                mode = modeId,
                requiredScore = requiredScore,
                isCompleted = isCompleted,
            ),
        game = game,
        mode = mode,
        requiredScore = requiredScore,
        isCompleted = isCompleted,
    )

@Preview(name = "Home Number Trail record", widthDp = 320, heightDp = 1100, locale = "ru")
@ScreenshotPreview
@Composable
private fun NumberTrailHomeRecordPreview() {
    OquTurboTheme {
        HomeScreen(
            uiState =
                HomeUiState(
                    personalResult = previewNoRecentResult(),
                    recentRecords =
                        listOf(
                            HomeUiState.RecentRecord(
                                HomeUiState.Game.NumberTrail,
                                HomeUiState.Mode.Ascending,
                                score = 48,
                            ),
                        ),
                ),
            onStartTrainingClick = {},
        )
    }
}

@Preview(name = "Home Symbol Count record", widthDp = 320, heightDp = 1100, locale = "ru")
@ScreenshotPreview
@Composable
private fun SymbolCountHomeRecordPreview() {
    OquTurboTheme {
        HomeScreen(
            uiState =
                HomeUiState(
                    personalResult = previewNoRecentResult(),
                    recentRecords =
                        listOf(
                            HomeUiState.RecentRecord(
                                HomeUiState.Game.SymbolCount,
                                HomeUiState.Mode.Count,
                                score = 48,
                            ),
                        ),
                ),
            onStartTrainingClick = {},
        )
    }
}

@Preview(name = "Home fresh training", widthDp = 390, heightDp = 1100)
@ScreenshotPreview
@Composable
private fun HomeFreshTrainingPreview() {
    TrainingStatePreview(completedCount = 0, returning = true)
}

@Preview(name = "Home loading training", widthDp = 390, heightDp = 1000)
@ScreenshotPreview
@Composable
private fun HomeLoadingTrainingPreview() {
    OquTurboTheme { HomeScreen(HomeUiState(personalResult = previewNoRecentResult()), {}) }
}

@Preview(name = "Home training error", widthDp = 390, heightDp = 1000)
@ScreenshotPreview
@Composable
private fun HomeTrainingErrorPreview() {
    OquTurboTheme { HomeScreen(HomeUiState(personalResult = previewNoRecentResult(), trainingLoadFailed = true), {}) }
}

@Preview(name = "Home launch pending", widthDp = 390, heightDp = 1100)
@ScreenshotPreview
@Composable
private fun HomeLaunchPendingPreview() {
    TrainingStatePreview(completedCount = 1, starting = true)
}

@Preview(name = "Home partial large Russian", widthDp = 320, heightDp = 1800, locale = "ru", fontScale = 1.5f)
@ScreenshotPreview
@Composable
private fun HomePartialLargeRussianPreview() {
    TrainingStatePreview(completedCount = 1)
}

@Preview(name = "Home completed Kazakh", widthDp = 320, heightDp = 1400, locale = "kk")
@ScreenshotPreview
@Composable
private fun HomeCompletedKazakhPreview() {
    TrainingStatePreview(completedCount = 3)
}

@Preview(name = "Home error Kazakh", widthDp = 320, heightDp = 1100, locale = "kk")
@ScreenshotPreview
@Composable
private fun HomeErrorKazakhPreview() {
    OquTurboTheme { HomeScreen(HomeUiState(personalResult = previewNoRecentResult(), trainingLoadFailed = true), {}) }
}

@Preview(name = "Home wide training", widthDp = 800, heightDp = 1100)
@ScreenshotPreview
@Composable
private fun HomeWideTrainingPreview() {
    TrainingStatePreview(completedCount = 1, showWeek = true)
}

@Preview(name = "Home desktop training", widthDp = 1440, heightDp = 1000)
@ScreenshotPreview
@Composable
private fun HomeDesktopTrainingPreview() {
    TrainingStatePreview(completedCount = 1, showWeek = true)
}

@Preview(name = "Home wide large text", widthDp = 800, heightDp = 1800, locale = "ru", fontScale = 1.5f)
@ScreenshotPreview
@Composable
private fun HomeWideLargeTextPreview() {
    TrainingStatePreview(completedCount = 1, returning = true)
}

@Preview(name = "Home dark error", widthDp = 390, heightDp = 1000)
@ScreenshotPreview
@Composable
private fun HomeDarkErrorPreview() {
    OquTurboTheme(darkTheme = true) {
        HomeScreen(HomeUiState(personalResult = previewNoRecentResult(), trainingLoadFailed = true), {})
    }
}

@Composable
private fun TrainingStatePreview(
    completedCount: Int,
    starting: Boolean = false,
    returning: Boolean = false,
    showWeek: Boolean = returning,
) {
    val training = previewDailyTraining(completed = false)
    OquTurboTheme(darkTheme = returning) {
        HomeScreen(
            uiState =
                HomeUiState(
                    personalResult = previewNoRecentResult(),
                    noActivity = completedCount == 0 && !returning,
                    practiceRhythm = if (showWeek) previewPractice() else PracticeRhythmState.Loading,
                    currentLevelXp =
                        when {
                            returning -> 470
                            completedCount == 0 -> 0
                            else -> 484
                        },
                    xpPerLevel = 500,
                    overallLevel = if (completedCount == 0 && !returning) 1 else 5,
                    dailyTraining =
                        training.copy(
                            items =
                                training.items.mapIndexed { index, item ->
                                    item.copy(isCompleted = index < completedCount)
                                },
                        ),
                    isStartingTraining = starting,
                ),
            onStartTrainingClick = {},
        )
    }
}
