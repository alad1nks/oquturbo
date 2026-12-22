package com.alad1nks.oquturbo.feature.numbertrail.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboLayout
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboType
import com.alad1nks.oquturbo.core.designsystem.theme.success
import com.alad1nks.oquturbo.core.ui.component.AppBackButton
import com.alad1nks.oquturbo.core.ui.component.AppButton
import com.alad1nks.oquturbo.core.ui.component.AppButtonState
import com.alad1nks.oquturbo.core.ui.component.GameExitHandler
import com.alad1nks.oquturbo.core.ui.component.GameHeaderActionButton
import com.alad1nks.oquturbo.core.ui.component.GameResultAction
import com.alad1nks.oquturbo.core.ui.component.GameResultActions
import com.alad1nks.oquturbo.core.ui.component.GameResultCard
import com.alad1nks.oquturbo.core.ui.component.GameResultSummary
import com.alad1nks.oquturbo.core.ui.component.GameStage
import com.alad1nks.oquturbo.core.ui.component.GameStagePanel
import com.alad1nks.oquturbo.core.ui.component.appBackground
import com.alad1nks.oquturbo.core.ui.preview.ScreenshotPreview
import com.alad1nks.oquturbo.feature.numbertrail.model.NumberTrailBoard
import com.alad1nks.oquturbo.feature.numbertrail.model.NumberTrailFailure
import com.alad1nks.oquturbo.feature.numbertrail.model.NumberTrailPhase
import com.alad1nks.oquturbo.feature.numbertrail.model.NumberTrailState
import com.alad1nks.oquturbo.resources.AppResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.ceil

@Composable
internal fun NumberTrailRoute(viewModel: NumberTrailViewModel, onBackClick: (() -> Unit)?) {
    val state by viewModel.uiState.collectAsState()
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner, viewModel) {
        val observer =
            LifecycleEventObserver { _, _ ->
                viewModel.setForeground(owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
            }
        owner.lifecycle.addObserver(observer)
        viewModel.setForeground(owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
        onDispose {
            owner.lifecycle.removeObserver(observer)
            viewModel.setForeground(false)
        }
    }
    val exit =
        onBackClick?.let { back ->
            {
                viewModel.abandon()
                back()
            }
        }
    GameExitHandler(
        enabled = state.game.phase != NumberTrailPhase.Ready && state.game.phase != NumberTrailPhase.Result,
        onExit = exit,
        paused = state.game.phase == NumberTrailPhase.Paused,
        onPause = viewModel::pause,
        onResume = viewModel::resume,
    )
    NumberTrailScreen(
        state,
        viewModel::start,
        viewModel::selectAnswer,
        exit,
        onPauseClick = viewModel::pause,
        onResumeClick = viewModel::resume,
        onReloadClick = viewModel::loadRecord,
    )
}

@Composable
internal fun NumberTrailScreen(
    state: NumberTrailUiState,
    onStartClick: () -> Unit,
    onAnswerClick: (Long, Int) -> Unit,
    onBackClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    onPauseClick: () -> Unit = {},
    onResumeClick: () -> Unit = {},
    onReloadClick: () -> Unit = {},
    scrollState: ScrollState? = null,
    initialStep: TrailStep = TrailStep.Feedback,
) {
    val game = state.game
    var step by remember(game.phase, game.board?.id) { mutableStateOf(initialStep) }
    val summary = game.phase == NumberTrailPhase.Result && step == TrailStep.Summary
    val scroll = scrollState ?: key(game.phase, step) { rememberScrollState() }
    BoxWithConstraints(modifier.fillMaxSize().appBackground().statusBarsPadding().navigationBarsPadding()) {
        val horizontal = if (maxWidth < 360.dp) OquTurboLayout.compactGameGutter else OquTurboLayout.pageGutter
        val compact = maxHeight < 760.dp || LocalDensity.current.fontScale > 1.2f
        val gap = if (compact) 8.dp else 20.dp
        val playing = game.phase == NumberTrailPhase.Active || game.phase == NumberTrailPhase.BoardComplete
        val landscape = playing && maxHeight < 600.dp && maxWidth >= 560.dp
        val maxSide =
            when {
                maxWidth >= 1200.dp -> 520.dp
                maxWidth >= 800.dp -> 448.dp
                else -> 400.dp
            }
        val contentWidth =
            when {
                landscape -> OquTurboLayout.pageMaxWidth
                playing -> maxOf(OquTurboLayout.playMaxWidth, maxSide + 24.dp + horizontal * 2)
                else -> OquTurboLayout.playMaxWidth
            }
        val viewport = maxHeight - gap * 2
        val inset = if (maxWidth < 360.dp) 4.dp else 12.dp
        Column(
            Modifier.align(Alignment.TopCenter).widthIn(max = contentWidth).fillMaxWidth()
                .padding(horizontal = horizontal).verticalScroll(scroll).padding(vertical = gap),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            when {
                game.phase == NumberTrailPhase.Ready -> ReadyContent(state, onStartClick, onReloadClick, onBackClick)
                game.phase == NumberTrailPhase.Paused -> {
                    if (onBackClick != null) {
                        AppBackButton(
                            onBackClick,
                            contentDescription = stringResource(AppResource.String.number_trail_back),
                        )
                    }
                    PausedContent(onResumeClick)
                }
                summary -> ResultContent(state, onStartClick, onBackClick, onReloadClick)
                playing -> {
                    val board = game.board ?: return@Column
                    val active = game.phase == NumberTrailPhase.Active
                    TrailPlayLayout(
                        viewport,
                        landscape,
                        maxSide,
                        inset,
                        gap,
                        status = { BoardStatus(game, step, compact, onBackClick, onPauseClick) },
                        board = { PlayingContent(board, active, inset, onAnswerClick) },
                        feedback = { BoardFeedback(board, active) },
                    )
                }
                else -> {
                    BoardStatus(game, step, compact, onBackClick, onPauseClick)
                    BoardResult(game, step) { step = it }
                }
            }
        }
    }
}

internal enum class TrailStep { Feedback, Review, Summary }

@Composable
private fun BoardStatus(
    game: NumberTrailState,
    step: TrailStep,
    compact: Boolean,
    onBackClick: (() -> Unit)?,
    onPauseClick: () -> Unit,
) {
    val board = game.board ?: return
    val active = game.phase == NumberTrailPhase.Active
    val finished = game.phase == NumberTrailPhase.Result
    val strings = AppResource.String
    Row(
        Modifier.fillMaxWidth().heightIn(min = if (finished) 0.dp else OquTurboLayout.headerActionSize),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        if (onBackClick != null) {
            AppBackButton(
                onBackClick,
                contentDescription = stringResource(strings.number_trail_back),
            )
        }
        if (!compact) {
            Text(
                stringResource(strings.number_trail_free),
                Modifier.weight(1f),
                color = MaterialTheme.colorScheme.primary,
                style = OquTurboType.metadata,
                textAlign = TextAlign.Center,
            )
        }
        if (active) {
            GameHeaderActionButton(
                Icons.Filled.Pause,
                onPauseClick,
                contentDescription = stringResource(strings.number_trail_pause),
            )
        }
    }
    val title =
        when {
            finished && step == TrailStep.Review -> stringResource(strings.number_trail_review_title)
            game.failure == NumberTrailFailure.Timeout ->
                stringResource(
                    strings.number_trail_timeout_title,
                )
            finished -> stringResource(strings.number_trail_wrong_title)
            !active -> stringResource(strings.number_trail_board_complete)
            board.target == 1 -> stringResource(strings.number_trail_first)
            else -> stringResource(strings.number_trail_target, board.target)
        }
    Text(
        title,
        Modifier.semantics {
            heading()
            liveRegion = LiveRegionMode.Polite
        },
        style = if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineLarge,
        textAlign = TextAlign.Center,
    )
    val seconds = ceil(board.remainingTimeMillis / 1000.0).toInt()
    Row(
        Modifier.widthIn(max = 316.dp).fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 16.dp),
    ) {
        Metric(
            stringResource(strings.number_trail_score),
            game.score.toString(),
            compact,
            Modifier.weight(1f),
        )
        Metric(
            stringResource(strings.number_trail_left),
            stringResource(strings.number_trail_clock, seconds.toString().padStart(2, '0')),
            compact,
            Modifier.weight(1f),
            seconds <= 3,
        )
    }
}

@Composable
private fun BoardResult(game: NumberTrailState, step: TrailStep, onStep: (TrailStep) -> Unit) {
    val board = game.board ?: return
    val strings = AppResource.String
    val review = step == TrailStep.Review
    val wrong = game.failure == NumberTrailFailure.Wrong
    NumberTrailBoardReview(game, showLegend = review || !wrong)
    Surface(
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            if (wrong) {
                stringResource(
                    strings.number_trail_wrong_detail,
                    requireNotNull(game.selectedNumber),
                    board.target,
                )
            } else {
                stringResource(strings.number_trail_timeout_detail, board.target)
            },
            Modifier.padding(12.dp),
        )
    }
    val next = if (wrong && !review) TrailStep.Review else TrailStep.Summary
    AppButton(
        stringResource(
            if (next == TrailStep.Review) strings.number_trail_review else strings.number_trail_result,
        ),
        {
            onStep(next)
        },
        Modifier.fillMaxWidth(),
    )
}

@Composable
private fun BoardFeedback(board: NumberTrailBoard, active: Boolean) {
    val strings = AppResource.String
    if (!active || board.target == 4) {
        Surface(
            shape = MaterialTheme.shapes.small,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.success),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                stringResource(
                    if (active) strings.number_trail_streak else strings.number_trail_next_board,
                ),
                Modifier.padding(12.dp),
            )
        }
    } else if (board.target == 1) {
        Text(stringResource(strings.number_trail_description), textAlign = TextAlign.Center)
    }
    Text(
        stringResource(strings.number_trail_found, board.target - 1, board.numbers.size),
        style = OquTurboType.metadata,
    )
}

@Composable
private fun Metric(label: String, value: String, compact: Boolean, modifier: Modifier, urgent: Boolean = false) {
    Surface(modifier, shape = MaterialTheme.shapes.small) {
        Column(
            Modifier.padding(vertical = if (compact) 4.dp else 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            Text(
                value,
                style = if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.headlineSmall,
                color = if (urgent) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun ReadyContent(
    state: NumberTrailUiState,
    onStartClick: () -> Unit,
    onReloadClick: () -> Unit,
    onBackClick: (() -> Unit)?,
) {
    val strings = AppResource.String
    val colors = MaterialTheme.colorScheme
    if (onBackClick != null) {
        val source = remember { MutableInteractionSource() }
        val focused by source.collectIsFocusedAsState()
        OutlinedButton(
            onBackClick,
            Modifier.fillMaxWidth().heightIn(min = 48.dp),
            interactionSource = source,
            border = BorderStroke(if (focused) OquTurboLayout.focusStroke else 1.dp, colors.onSurface),
        ) {
            Text(stringResource(strings.number_trail_back_games))
        }
    }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(stringResource(strings.number_trail_skill), style = OquTurboType.metadata, color = colors.primary)
        Text(
            stringResource(strings.number_trail_title),
            Modifier.semantics {
                heading()
            },
            style = MaterialTheme.typography.headlineLarge,
        )
        if (onBackClick != null) Text(stringResource(strings.number_trail_practice))
    }
    Surface(shape = MaterialTheme.shapes.medium) {
        Column(
            Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(stringResource(strings.number_trail_example), style = OquTurboType.metadata, color = colors.primary)
            listOf(3, 1, 2, 4, 6, 5, 8, 9, 7).chunked(3).forEach { numbers ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    numbers.forEach { n ->
                        Surface(
                            Modifier.weight(1f),
                            shape = MaterialTheme.shapes.small,
                            color = if (n == 1) colors.primary else colors.surface,
                            border = BorderStroke(1.dp, colors.outline),
                        ) {
                            Box(Modifier.heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
                                Text(n.toString(), style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                }
            }
        }
    }
    Text(stringResource(strings.number_trail_instructions), Modifier.fillMaxWidth())
    Text(
        when {
            state.recordLoadFailed -> stringResource(strings.number_trail_record_unavailable)
            state.isRecordLoading -> stringResource(strings.number_trail_loading_record)
            else -> stringResource(strings.number_trail_record_value, state.record)
        },
    )
    AppButton(
        stringResource(if (state.recordLoadFailed) strings.number_trail_retry_load else strings.number_trail_start),
        if (state.recordLoadFailed) onReloadClick else onStartClick,
        Modifier.fillMaxWidth(),
        if (state.isRecordLoading) AppButtonState.Disabled else AppButtonState.Default,
    )
}

@Composable
private fun PausedContent(onResumeClick: () -> Unit) {
    GameStagePanel(
        stage = GameStage.Paused,
        modifier =
            Modifier.widthIn(max = OquTurboLayout.stateMaxWidth).fillMaxWidth().semantics {
                liveRegion = LiveRegionMode.Polite
            },
    ) {
        Surface(
            modifier = Modifier.size(72.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Filled.Pause,
                    contentDescription = null,
                    modifier = Modifier.size(36.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
        Text(
            stringResource(AppResource.String.number_trail_paused_title),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Text(
            stringResource(AppResource.String.number_trail_paused_message),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        AppButton(stringResource(AppResource.String.number_trail_resume), onResumeClick, Modifier.fillMaxWidth())
    }
}

// One tab stop for the whole grid. Accepted cells can be crossed, but never selected.
@Composable
private fun Modifier.trailKeyboard(
    current: Boolean,
    boardId: Long,
    source: MutableInteractionSource,
    move: (Key) -> Unit,
    select: () -> Unit,
): Modifier {
    val focus = remember { FocusRequester() }
    var pressed by remember(boardId, current) { mutableStateOf<Key?>(null) }
    LaunchedEffect(current, boardId) {
        if (current) focus.requestFocus()
    }
    return onPreviewKeyEvent { event ->
        when (event.key) {
            Key.Enter, Key.NumPadEnter, Key.Spacebar -> {
                if (event.type == KeyEventType.KeyDown) {
                    pressed = event.key
                } else if (event.type == KeyEventType.KeyUp && pressed == event.key) {
                    pressed = null
                    select()
                }
            }
            Key.DirectionLeft, Key.DirectionRight, Key.DirectionUp, Key.DirectionDown -> {
                if (event.type == KeyEventType.KeyDown) {
                    pressed = null
                    move(event.key)
                }
            }
            else -> return@onPreviewKeyEvent false
        }
        true
    }.onFocusChanged { if (!it.isFocused) pressed = null }
        .focusRequester(focus).focusable(current, source)
        .focusProperties { canFocus = false }
}

private fun moveCursor(index: Int, size: Int, key: Key): Int =
    when {
        key == Key.DirectionLeft && index % size > 0 -> index - 1
        key == Key.DirectionRight && index % size < size - 1 -> index + 1
        key == Key.DirectionUp && index >= size -> index - size
        key == Key.DirectionDown && index + size < size * size -> index + size
        else -> index
    }

// Measure the status first. A vertically scrollable parent otherwise offers the grid unlimited height.
// Keep the same children composed across breakpoints so a resize never detaches keyboard focus.
@Composable
private fun TrailPlayLayout(
    availableHeight: Dp,
    sideBySide: Boolean,
    maxSide: Dp,
    inset: Dp,
    gap: Dp,
    status: @Composable () -> Unit,
    board: @Composable () -> Unit,
    feedback: @Composable () -> Unit,
) {
    Layout(
        content = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(gap),
            ) {
                status()
            }
            board()
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(gap),
            ) {
                feedback()
            }
        },
    ) { children, constraints ->
        val width = constraints.maxWidth
        val height = availableHeight.roundToPx()
        val space = gap.roundToPx()
        val padding = 2 * inset.roundToPx()
        val minimum = 216.dp.roundToPx() + padding
        val statusWidth = if (sideBySide) minOf(width / 2, 316.dp.roundToPx()) else width
        val textConstraints = constraints.copy(minWidth = statusWidth, maxWidth = statusWidth)
        val header = children[0].measure(textConstraints)
        val footer = children[2].measure(textConstraints)
        val room =
            if (sideBySide) {
                minOf(width - statusWidth - space, height)
            } else {
                height - header.height - space
            }
        val size = minOf(width, maxSide.roundToPx() + padding, room.coerceAtLeast(minimum))
        val grid = children[1].measure(Constraints.fixedWidth(size))
        if (sideBySide) {
            val start = (width - statusWidth - space - size) / 2
            layout(width, maxOf(header.height + space + footer.height, grid.height)) {
                header.placeRelative(start, 0)
                grid.placeRelative(start + statusWidth + space, 0)
                footer.placeRelative(start, header.height + space)
            }
        } else {
            layout(width, header.height + grid.height + footer.height + 2 * space) {
                header.placeRelative(0, 0)
                grid.placeRelative((width - size) / 2, header.height + space)
                footer.placeRelative(0, header.height + grid.height + 2 * space)
            }
        }
    }
}

@Composable
private fun PlayingContent(board: NumberTrailBoard, active: Boolean, inset: Dp, onAnswerClick: (Long, Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    val largeText = LocalDensity.current.fontScale > 1.2f
    var cursor by remember(board.id) {
        mutableIntStateOf(board.numbers.indexOfFirst { it >= board.target }.coerceAtLeast(0))
    }
    Surface(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
        BoxWithConstraints(Modifier.fillMaxWidth().padding(inset), contentAlignment = Alignment.Center) {
            val boardWidth = maxWidth.coerceAtLeast(216.dp)
            val horizontalScroll = rememberScrollState()
            Box(if (maxWidth < 216.dp) Modifier.horizontalScroll(horizontalScroll) else Modifier) {
                Column(Modifier.width(boardWidth).aspectRatio(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(board.size) { row ->
                        Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            repeat(board.size) { column ->
                                val index = row * board.size + column
                                val number = board.numbers[index]
                                val completed = number < board.target
                                val source = remember { MutableInteractionSource() }
                                val focused by source.collectIsFocusedAsState()
                                val description =
                                    stringResource(AppResource.String.number_trail_tile_description, number)
                                val completedDescription =
                                    stringResource(AppResource.String.number_trail_tile_completed)
                                Surface(
                                    Modifier.weight(1f).fillMaxSize().semantics {
                                        role = Role.Button
                                        contentDescription = description
                                        if (completed) stateDescription = completedDescription
                                        if (!active || completed) disabled()
                                    }.trailKeyboard(
                                        current = active && index == cursor,
                                        boardId = board.id,
                                        source = source,
                                        move = { cursor = moveCursor(index, board.size, it) },
                                        select = { if (active && !completed) onAnswerClick(board.id, index) },
                                    ).clickable(
                                        interactionSource = source,
                                        indication = androidx.compose.foundation.LocalIndication.current,
                                        enabled = active && !completed,
                                    ) {
                                        onAnswerClick(board.id, index)
                                    },
                                    shape = MaterialTheme.shapes.small,
                                    color = if (completed) colors.primary else colors.surface,
                                    border =
                                        BorderStroke(
                                            if (focused) OquTurboLayout.focusStroke else 1.dp,
                                            if (focused && completed) {
                                                colors.onPrimary
                                            } else if (focused) {
                                                colors.onSurface
                                            } else {
                                                colors.outline
                                            },
                                        ),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            number.toString(),
                                            style =
                                                when {
                                                    board.size == 4 && largeText -> type.titleMedium
                                                    board.size == 4 -> type.titleLarge
                                                    else -> type.headlineSmall
                                                },
                                            fontWeight = FontWeight.Bold,
                                        )
                                        if (completed) {
                                            Icon(
                                                Icons.Default.Check,
                                                null,
                                                Modifier.align(Alignment.TopEnd).padding(2.dp).size(14.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultContent(
    state: NumberTrailUiState,
    onRetry: () -> Unit,
    onBackClick: (() -> Unit)?,
    onReloadClick: () -> Unit,
) {
    val game = state.game
    val strings = AppResource.String
    Text(
        stringResource(strings.number_trail_finished),
        Modifier.semantics {
            heading()
        },
        style = MaterialTheme.typography.headlineLarge,
        textAlign = TextAlign.Center,
    )
    GameResultCard(
        GameResultSummary(
            outcome = stringResource(strings.number_trail_title),
            score = stringResource(strings.number_trail_points, game.score),
            correctCount = stringResource(strings.number_trail_correct, game.correctAnswers),
            earnedXp =
                if (state.saveStatus == NumberTrailSaveStatus.Saved) {
                    stringResource(
                        strings.number_trail_xp,
                        game.correctAnswers,
                    )
                } else {
                    null
                },
            personalBest =
                if (!state.recordLoadFailed && !state.isRecordLoading) {
                    stringResource(
                        strings.number_trail_record_value,
                        state.record,
                    )
                } else {
                    null
                },
        ),
        Modifier.fillMaxWidth(),
    )
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            stringResource(AppResource.String.number_trail_completed_boards, game.completedBoards),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Text(
            stringResource(
                AppResource.String.number_trail_active_time,
                numberTrailDurationText(game.activeDurationMillis),
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
    when (state.saveStatus) {
        NumberTrailSaveStatus.Pending ->
            Text(
                stringResource(AppResource.String.number_trail_saving_result),
                textAlign = TextAlign.Center,
            )
        NumberTrailSaveStatus.Failed ->
            Text(
                stringResource(AppResource.String.number_trail_save_failed),
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
            )
        else ->
            if (state.isNewRecord) {
                Text(
                    stringResource(AppResource.String.number_trail_new_record),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
            }
    }
    if (state.recordLoadFailed) {
        Text(
            stringResource(AppResource.String.number_trail_record_unavailable),
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
        )
    }
    val label = if (state.recordLoadFailed) strings.number_trail_retry_load else strings.number_trail_retry
    val primary =
        GameResultAction(
            stringResource(label),
            if (state.recordLoadFailed) onReloadClick else onRetry,
        )
    if (state.isRecordLoading) {
        AppButton(primary.label, primary.onClick, Modifier.fillMaxWidth(), AppButtonState.Disabled)
        if (onBackClick != null) {
            AppBackButton(
                onBackClick,
                contentDescription = stringResource(strings.number_trail_back),
            )
        }
    } else {
        GameResultActions(
            primary,
            secondary =
                onBackClick?.let {
                    GameResultAction(stringResource(strings.number_trail_back_games), it)
                },
        )
    }
}

private fun previewState(
    phase: NumberTrailPhase = NumberTrailPhase.Ready,
    size: Int = 2,
    target: Int = 1,
    failure: NumberTrailFailure? = null,
    save: NumberTrailSaveStatus = NumberTrailSaveStatus.None,
    newRecord: Boolean = false,
): NumberTrailUiState =
    NumberTrailUiState(
        game =
            NumberTrailState(
                phase = phase,
                board =
                    NumberTrailBoard(
                        1,
                        size,
                        if (size == 3) listOf(3, 1, 2, 4, 6, 5, 8, 9, 7) else (1..size * size).reversed().toList(),
                        when (size) {
                            2 -> 12_000
                            3 -> 20_000
                            else -> 30_000
                        },
                        when {
                            failure == NumberTrailFailure.Timeout -> 0
                            size == 2 -> 7_400
                            size == 3 -> 12_400
                            else -> 17_400
                        },
                        target,
                    ),
                score =
                    when (size) {
                        2 -> 0
                        3 -> 12
                        else -> 39
                    } + target - 1,
                completedBoards =
                    when (size) {
                        2 -> 0
                        3 -> 3
                        else -> 6
                    },
                failure = failure,
                selectedNumber = if (failure == NumberTrailFailure.Wrong) 12 else null,
            ),
        record = if (newRecord) 39 + target - 1 else 67,
        isRecordLoading = false,
        isNewRecord = newRecord,
        saveStatus = save,
    )

@Preview(name = "Number Trail ReadyHub", widthDp = 390, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun NumberTrailReadyHubPreview() {
    OquTurboTheme { NumberTrailScreen(previewState(), {}, { _, _ -> }, {}) }
}

@Preview(name = "Number Trail LoadingStandalone", widthDp = 390, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun NumberTrailLoadingStandalonePreview() {
    OquTurboTheme { NumberTrailScreen(NumberTrailUiState(), {}, { _, _ -> }, null) }
}

@Preview(name = "Number Trail Readyru", widthDp = 320, heightDp = 844, locale = "ru")
@ScreenshotPreview
@Composable
private fun NumberTrailReadyruPreview() {
    OquTurboTheme { NumberTrailScreen(previewState(), {}, { _, _ -> }, {}) }
}

@Preview(name = "Number Trail Readykk", widthDp = 320, heightDp = 844, locale = "kk")
@ScreenshotPreview
@Composable
private fun NumberTrailReadykkPreview() {
    OquTurboTheme { NumberTrailScreen(previewState(), {}, { _, _ -> }, {}) }
}

@Preview(name = "Number Trail Active2", widthDp = 390, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun NumberTrailActive2Preview() {
    OquTurboTheme { NumberTrailScreen(previewState(NumberTrailPhase.Active, 2, 1), {}, { _, _ -> }, {}) }
}

@Preview(name = "Number Trail Active3", widthDp = 390, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun NumberTrailActive3Preview() {
    OquTurboTheme { NumberTrailScreen(previewState(NumberTrailPhase.Active, 3, 4), {}, { _, _ -> }, {}) }
}

@Preview(name = "Number Trail Active4en", widthDp = 320, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun NumberTrailActive4enPreview() {
    OquTurboTheme { NumberTrailScreen(previewState(NumberTrailPhase.Active, 4, 10), {}, { _, _ -> }, {}) }
}

@Preview(name = "Number Trail Active4ru", widthDp = 320, heightDp = 844, locale = "ru")
@ScreenshotPreview
@Composable
private fun NumberTrailActive4ruPreview() {
    OquTurboTheme { NumberTrailScreen(previewState(NumberTrailPhase.Active, 4, 10), {}, { _, _ -> }, {}) }
}

@Preview(name = "Number Trail Active4kk", widthDp = 320, heightDp = 844, locale = "kk")
@ScreenshotPreview
@Composable
private fun NumberTrailActive4kkPreview() {
    OquTurboTheme { NumberTrailScreen(previewState(NumberTrailPhase.Active, 4, 10), {}, { _, _ -> }, {}) }
}

@Preview(name = "Number Trail BoardComplete", widthDp = 390, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun NumberTrailBoardCompletePreview() {
    OquTurboTheme { NumberTrailScreen(previewState(NumberTrailPhase.BoardComplete, 3, 10), {}, { _, _ -> }, {}) }
}

@Preview(name = "Number Trail Pauseden", widthDp = 320, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun NumberTrailPausedenPreview() {
    OquTurboTheme { NumberTrailScreen(previewState(NumberTrailPhase.Paused, 4, 10), {}, { _, _ -> }, null) }
}

@Preview(name = "Number Trail Pausedru", widthDp = 320, heightDp = 844, locale = "ru")
@ScreenshotPreview
@Composable
private fun NumberTrailPausedruPreview() {
    OquTurboTheme { NumberTrailScreen(previewState(NumberTrailPhase.Paused, 4, 10), {}, { _, _ -> }, null) }
}

@Preview(name = "Number Trail Pausedkk", widthDp = 320, heightDp = 844, locale = "kk")
@ScreenshotPreview
@Composable
private fun NumberTrailPausedkkPreview() {
    OquTurboTheme { NumberTrailScreen(previewState(NumberTrailPhase.Paused, 4, 10), {}, { _, _ -> }, null) }
}

@Preview(name = "Number Trail PausedHub", widthDp = 390, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun NumberTrailPausedHubPreview() {
    OquTurboTheme { NumberTrailScreen(previewState(NumberTrailPhase.Paused), {}, { _, _ -> }, {}) }
}

@Preview(name = "Number Trail Wrong", widthDp = 320, heightDp = 844, locale = "ru")
@ScreenshotPreview
@Composable
private fun NumberTrailWrongPreview() {
    OquTurboTheme {
        NumberTrailScreen(
            previewState(
                NumberTrailPhase.Result,
                4,
                10,
                NumberTrailFailure.Wrong,
                NumberTrailSaveStatus.Saved,
            ),
            {
            },
            { _, _ -> },
            {},
        )
    }
}

@Preview(name = "Number Trail Timeout", widthDp = 320, heightDp = 844, locale = "kk")
@ScreenshotPreview
@Composable
private fun NumberTrailTimeoutPreview() {
    OquTurboTheme {
        NumberTrailScreen(
            previewState(
                NumberTrailPhase.Result,
                failure = NumberTrailFailure.Timeout,
                save = NumberTrailSaveStatus.Saved,
            ),
            {
            },
            { _, _ -> },
            null,
        )
    }
}

@Preview(name = "Number Trail NewRecord", widthDp = 390, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun NumberTrailNewRecordPreview() {
    OquTurboTheme {
        NumberTrailScreen(
            previewState(
                NumberTrailPhase.Result,
                4,
                10,
                NumberTrailFailure.Wrong,
                NumberTrailSaveStatus.Saved,
                true,
            ),
            {
            },
            { _, _ -> },
            null,
            initialStep = TrailStep.Summary,
        )
    }
}

@Preview(name = "Number Trail SavePending", widthDp = 320, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun NumberTrailSavePendingPreview() {
    OquTurboTheme {
        NumberTrailScreen(
            previewState(
                NumberTrailPhase.Result,
                4,
                10,
                NumberTrailFailure.Wrong,
                NumberTrailSaveStatus.Pending,
            ),
            {
            },
            { _, _ -> },
            null,
            initialStep = TrailStep.Summary,
        )
    }
}

@Preview(name = "Number Trail SaveFailed", widthDp = 320, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun NumberTrailSaveFailedPreview() {
    OquTurboTheme {
        NumberTrailScreen(
            previewState(
                NumberTrailPhase.Result,
                4,
                10,
                NumberTrailFailure.Wrong,
                NumberTrailSaveStatus.Failed,
            ),
            {
            },
            { _, _ -> },
            null,
            initialStep = TrailStep.Summary,
        )
    }
}

@Preview(name = "Number Trail large font short", widthDp = 320, heightDp = 600, fontScale = 1.5f, locale = "ru")
@ScreenshotPreview
@Composable
private fun NumberTrailLargeFontPreview() {
    OquTurboTheme { NumberTrailScreen(previewState(NumberTrailPhase.Active, 4, 10), {}, { _, _ -> }, {}) }
}

@Preview(name = "Number Trail large scores", widthDp = 320, heightDp = 844, locale = "ru", fontScale = 1.5f)
@ScreenshotPreview
@Composable
private fun NumberTrailLargeScoresPreview() {
    val state = previewState(NumberTrailPhase.Active, 4, 10)
    OquTurboTheme {
        NumberTrailScreen(state.copy(game = state.game.copy(score = 12345), record = 23456), {}, { _, _ -> }, {})
    }
}

@Preview(name = "Number Trail review first wrong", widthDp = 320, heightDp = 1400, locale = "en")
@ScreenshotPreview
@Composable
private fun NumberTrailReviewFirstPreview() {
    val state = previewState(NumberTrailPhase.Result, 2, 1, NumberTrailFailure.Wrong, NumberTrailSaveStatus.Saved)
    OquTurboTheme { NumberTrailScreen(state.copy(game = state.game.copy(selectedNumber = 4)), {}, { _, _ -> }, {}) }
}

@Preview(name = "Number Trail review partial dark", widthDp = 320, heightDp = 1500, locale = "en")
@ScreenshotPreview
@Composable
private fun NumberTrailReviewDarkPreview() {
    val state = previewState(NumberTrailPhase.Result, 3, 5, NumberTrailFailure.Wrong, NumberTrailSaveStatus.Saved)
    OquTurboTheme(darkTheme = true) {
        NumberTrailScreen(state.copy(game = state.game.copy(selectedNumber = 9)), {
        }, { _, _ -> }, {}, initialStep = TrailStep.Review)
    }
}

@Preview(name = "Number Trail review large en", widthDp = 320, heightDp = 1800, locale = "en", fontScale = 1.5f)
@Preview(name = "Number Trail review large ru", widthDp = 320, heightDp = 1800, locale = "ru", fontScale = 1.5f)
@Preview(name = "Number Trail review large kk", widthDp = 320, heightDp = 1800, locale = "kk", fontScale = 1.5f)
@ScreenshotPreview
@Composable
private fun NumberTrailReviewLargePreview() {
    OquTurboTheme {
        NumberTrailScreen(
            previewState(
                NumberTrailPhase.Result,
                4,
                16,
                NumberTrailFailure.Timeout,
                NumberTrailSaveStatus.Saved,
            ),
            {
            },
            { _, _ -> },
            {},
        )
    }
}

@Preview(name = "Number Trail wrong fourth", widthDp = 390, heightDp = 844, locale = "en")
@Preview(name = "Number Trail wide wrong fourth", widthDp = 800, heightDp = 900, locale = "en")
@ScreenshotPreview
@Composable
private fun NumberTrailFourthPreview() {
    val state = previewState(NumberTrailPhase.Result, 3, 4, NumberTrailFailure.Wrong, NumberTrailSaveStatus.Saved)
    OquTurboTheme { NumberTrailScreen(state.copy(game = state.game.copy(selectedNumber = 6)), {}, { _, _ -> }, {}) }
}

@Composable
internal fun numberTrailDurationText(durationMillis: Long): String =
    when (val parts = numberTrailDurationDisplayParts(durationMillis)) {
        NumberTrailDurationDisplayParts.LessThanOneSecond ->
            stringResource(AppResource.String.number_trail_duration_less_than_one_second)
        is NumberTrailDurationDisplayParts.Seconds ->
            pluralStringResource(
                AppResource.Plural.number_trail_duration_seconds,
                parts.seconds.numberTrailPluralQuantity(),
                parts.seconds,
            )
        is NumberTrailDurationDisplayParts.MinutesSeconds -> {
            val minutes =
                pluralStringResource(
                    AppResource.Plural.number_trail_duration_minutes,
                    parts.minutes.numberTrailPluralQuantity(),
                    parts.minutes,
                )
            val seconds = parts.seconds ?: return minutes
            stringResource(
                AppResource.String.number_trail_duration_minutes_seconds,
                minutes,
                pluralStringResource(
                    AppResource.Plural.number_trail_duration_seconds,
                    seconds.numberTrailPluralQuantity(),
                    seconds,
                ),
            )
        }
    }

@Preview(name = "Number Trail Short", widthDp = 800, heightDp = 320, locale = "en")
@ScreenshotPreview
@Composable
private fun NumberTrailShortPreview() {
    OquTurboTheme { NumberTrailScreen(previewState(NumberTrailPhase.Active, 4, 10), {}, { _, _ -> }, {}) }
}

@Preview(name = "Number Trail Tablet", widthDp = 800, heightDp = 846, locale = "en")
@ScreenshotPreview
@Composable
private fun NumberTrailTabletPreview() {
    OquTurboTheme { NumberTrailScreen(previewState(NumberTrailPhase.Active, 3, 4), {}, { _, _ -> }, {}) }
}

@Preview(name = "Number Trail Desktop", widthDp = 1440, heightDp = 918, locale = "en")
@ScreenshotPreview
@Composable
private fun NumberTrailDesktopPreview() {
    OquTurboTheme { NumberTrailScreen(previewState(NumberTrailPhase.Active, 3, 4), {}, { _, _ -> }, {}) }
}
