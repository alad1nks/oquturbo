@file:Suppress("ktlint:standard:max-line-length")

package com.alad1nks.oquturbo.feature.memorygrid.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboLayout
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboType
import com.alad1nks.oquturbo.core.designsystem.theme.decorativeAccent
import com.alad1nks.oquturbo.core.ui.component.AppBackButton
import com.alad1nks.oquturbo.core.ui.component.AppButton
import com.alad1nks.oquturbo.core.ui.component.GameExitHandler
import com.alad1nks.oquturbo.core.ui.component.GameFeedback
import com.alad1nks.oquturbo.core.ui.component.GameOutcome
import com.alad1nks.oquturbo.core.ui.component.GameResultAction
import com.alad1nks.oquturbo.core.ui.component.GameResultActions
import com.alad1nks.oquturbo.core.ui.component.GameResultCard
import com.alad1nks.oquturbo.core.ui.component.GameResultSummary
import com.alad1nks.oquturbo.core.ui.component.appBackground
import com.alad1nks.oquturbo.core.ui.preview.ScreenshotPreview
import com.alad1nks.oquturbo.feature.memorygrid.model.MemoryGridGameMode
import com.alad1nks.oquturbo.feature.memorygrid.model.MemoryGridPhase
import com.alad1nks.oquturbo.feature.memorygrid.model.MemoryGridState
import com.alad1nks.oquturbo.resources.AppResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun MemoryGridRoute(
    viewModel: MemoryGridViewModel,
    onBackClick: () -> Unit,
    onHistoryClick: () -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    LifecycleResumeEffect(viewModel) {
        onPauseOrDispose { viewModel.interrupt() }
    }
    GameExitHandler(
        enabled = state.phase != MemoryGridPhase.Ready && state.phase != MemoryGridPhase.GameOver,
        onExit = onBackClick,
        paused = state.interrupted,
        onPause = viewModel::interrupt,
        onResume = viewModel::resume,
    )
    MemoryGridScreen(
        state,
        viewModel.mode,
        viewModel::start,
        viewModel::selectCell,
        onBackClick,
        onHistoryClick = onHistoryClick,
        onResumeClick = viewModel::resume,
    )
}

@Composable
internal fun MemoryGridScreen(
    state: MemoryGridState,
    mode: MemoryGridGameMode,
    onStartClick: () -> Unit,
    onCellClick: (Int) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    onHistoryClick: () -> Unit = {},
    onResumeClick: () -> Unit = {},
) {
    val title =
        stringResource(
            when (mode) {
                MemoryGridGameMode.Route -> AppResource.String.memory_grid_forward
                MemoryGridGameMode.Reverse -> AppResource.String.memory_grid_reverse_title
                MemoryGridGameMode.Flash -> AppResource.String.memory_grid_flash_title
            },
        )
    val ready = state.phase == MemoryGridPhase.Ready
    val recalling = state.phase == MemoryGridPhase.AwaitingInput && !state.interrupted
    var cursor by remember(recalling, state.gridSize) { mutableIntStateOf(0) }
    val bloom = rememberRecordBloom(state.isNewRecord)
    BoxWithConstraints(
        modifier.fillMaxSize().appBackground().statusBarsPadding().navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val scale = LocalDensity.current.fontScale.coerceAtLeast(1f)
        // Reserve five 48dp cells and four 8dp gaps even when an equal split would squeeze the board.
        val minBoard = 272.dp
        val split = maxWidth >= minBoard + 40.dp + 168.dp && maxHeight < 600.dp * scale
        val boardWidth = maxOf(minBoard, (minOf(maxWidth, 1120.dp) - 40.dp) / 2)
        val boardFirst = maxHeight < 600.dp * scale || state.interrupted
        val spacing =
            when {
                maxHeight <= 340.dp -> 0.dp
                maxHeight < 480.dp -> 4.dp
                else -> 12.dp
            }
        val boardHeight =
            when {
                split -> maxHeight - spacing * 2
                boardFirst -> maxHeight - 180.dp
                else -> maxHeight - 320.dp * scale
            }
        val board: @Composable () -> Unit = {
            if (!state.interrupted) {
                MemoryGridBoard(
                    if (ready && mode == MemoryGridGameMode.Flash) state.copy(gridSize = 4) else state,
                    mode,
                    onCellClick,
                    boardHeight,
                    cursor,
                    { cursor = it },
                )
            }
        }
        val details: @Composable (Modifier) -> Unit = { panel ->
            GridDetails(
                state,
                mode,
                title,
                boardFirst,
                bloom,
                !split && maxHeight < 420.dp,
                onStartClick,
                onBackClick,
                onHistoryClick,
                onResumeClick,
                panel,
            )
        }
        // Only the controls scroll. A timed frame must be visible immediately after start, resume or replay.
        if (split && !state.interrupted) {
            Row(
                Modifier.widthIn(max = 1120.dp).fillMaxSize().padding(horizontal = 12.dp, vertical = spacing),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.width(boardWidth), contentAlignment = Alignment.Center) { board() }
                details(Modifier.weight(1f))
            }
        } else {
            Column(
                Modifier.widthIn(max = OquTurboLayout.playMaxWidth).fillMaxSize()
                    .padding(horizontal = OquTurboLayout.pageGutter, vertical = spacing),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(spacing),
            ) {
                if (!boardFirst) GridHeader(state, mode, title)
                board()
                details(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun GridHeader(state: MemoryGridState, mode: MemoryGridGameMode, title: String) {
    val colors = MaterialTheme.colorScheme
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val score = stringResource(AppResource.String.memory_grid_score)
        val name = stringResource(AppResource.String.memory_grid_title)
        val nextScore =
            if (mode == MemoryGridGameMode.Flash) {
                if (state.phase == MemoryGridPhase.RoundSuccess) {
                    state.score
                } else {
                    state.score + 1
                }
            } else {
                state.sequence.size
            }
        Box(contentAlignment = Alignment.Center) {
            val prefix = "$name   /   $title   /   $score".uppercase()
            if (nextScore.toString().length > state.score.toString().length) {
                Text(
                    "$prefix $nextScore",
                    Modifier.alpha(0f).clearAndSetSemantics {},
                    style = OquTurboType.metadata,
                )
            }
            Text(
                "$prefix ${state.score}",
                style = OquTurboType.metadata,
                color = colors.primary,
                textAlign = TextAlign.Center,
            )
        }
        if (!state.interrupted) PhaseInstructions(state, mode)
    }
}

@Composable
private fun GridDetails(
    state: MemoryGridState,
    mode: MemoryGridGameMode,
    title: String,
    includeHeader: Boolean,
    bloom: () -> Float,
    scrollBack: Boolean,
    onStartClick: () -> Unit,
    onBackClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onResumeClick: () -> Unit,
    modifier: Modifier,
) {
    val ready = state.phase == MemoryGridPhase.Ready
    val gameOver = state.phase == MemoryGridPhase.GameOver
    Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        key(ready || gameOver, state.interrupted) {
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (includeHeader) GridHeader(state, mode, title)
                if (state.interrupted) {
                    GameFeedback(GameOutcome.Interrupted)
                    AppButton(
                        stringResource(AppResource.String.memory_grid_resume),
                        onResumeClick,
                        Modifier.fillMaxWidth(),
                    )
                } else {
                    when (state.phase) {
                        MemoryGridPhase.Ready -> {
                            Best(state)
                            Spacer(Modifier.weight(1f))
                            Text(
                                stringResource(AppResource.String.memory_grid_practice),
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                            )
                            AppButton(
                                stringResource(AppResource.String.memory_grid_start),
                                onStartClick,
                                Modifier.fillMaxWidth(),
                            )
                        }
                        MemoryGridPhase.ShowingSequence ->
                            Text(stringResource(AppResource.String.memory_grid_wait), textAlign = TextAlign.Center)
                        MemoryGridPhase.AwaitingInput -> Best(state)
                        MemoryGridPhase.RoundSuccess -> GameFeedback(GameOutcome.Correct)
                        MemoryGridPhase.GameOver -> {
                            MistakeLegend(mode)
                            ResultPanel(state, mode, title, onStartClick, onHistoryClick, bloom)
                        }
                    }
                }
                if (!ready) Spacer(Modifier.weight(1f))
                if (gameOver && scrollBack) {
                    AppBackButton(onBackClick, contentDescription = stringResource(AppResource.String.memory_grid_back))
                } else if (!gameOver) {
                    AppButton(
                        stringResource(
                            if (ready) AppResource.String.memory_grid_back else AppResource.String.memory_grid_leave,
                        ),
                        onBackClick,
                        Modifier.fillMaxWidth(),
                        selected = false,
                    )
                }
            }
        }
        if (gameOver && !scrollBack) {
            AppBackButton(onBackClick, contentDescription = stringResource(AppResource.String.memory_grid_back))
        }
    }
}

@Composable
private fun Best(state: MemoryGridState) {
    if (state.record > 0) {
        Text(
            stringResource(AppResource.String.memory_grid_best, state.record),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PhaseInstructions(state: MemoryGridState, mode: MemoryGridGameMode) {
    val watch =
        stringResource(
            if (mode == MemoryGridGameMode.Flash) AppResource.String.memory_grid_watch_flash else AppResource.String.memory_grid_watch_order,
        )
    val recall =
        stringResource(
            when (mode) {
                MemoryGridGameMode.Route -> AppResource.String.memory_grid_same
                MemoryGridGameMode.Reverse -> AppResource.String.memory_grid_backward
                MemoryGridGameMode.Flash -> AppResource.String.memory_grid_any
            },
        )
    val count = state.sequence.size
    val accepted = stringResource(AppResource.String.memory_grid_accepted_taps_count, state.input.size)
    // Measure all phase labels together so wrapping cannot displace the board during a round.
    Box(contentAlignment = Alignment.Center) {
        MemoryGridPhase.entries.forEach { phase ->
            val visible = phase == state.phase
            val detail =
                when (phase) {
                    MemoryGridPhase.Ready -> stringResource(mode.ruleResource)
                    MemoryGridPhase.ShowingSequence ->
                        if (mode == MemoryGridGameMode.Flash) {
                            watch
                        } else {
                            stringResource(
                                AppResource.String.memory_grid_count,
                                state.presentationIndex + 1,
                                count,
                                watch,
                            )
                        }
                    MemoryGridPhase.AwaitingInput ->
                        stringResource(
                            AppResource.String.memory_grid_count,
                            state.input.size,
                            count,
                            recall,
                        )
                    MemoryGridPhase.RoundSuccess, MemoryGridPhase.GameOver -> accepted
                }
            Column(
                if (visible) Modifier else Modifier.alpha(0f).clearAndSetSemantics {},
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(phaseHint(phase), style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
                Text(
                    detail,
                    if (visible && phase == MemoryGridPhase.AwaitingInput) {
                        Modifier.semantics {
                            contentDescription = accepted
                            liveRegion = LiveRegionMode.Polite
                        }
                    } else {
                        Modifier
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun MemoryGridBoard(
    state: MemoryGridState,
    mode: MemoryGridGameMode,
    onCellClick: (Int) -> Unit,
    availableHeight: Dp,
    cursor: Int,
    move: (Int) -> Unit,
) {
    val gap = if (state.gridSize == 5) 8.dp else 12.dp
    val highlightedCells = state.highlightedCells(mode)
    val minimum = 48.dp * state.gridSize + gap * (state.gridSize - 1)
    BoxWithConstraints(
        Modifier.widthIn(max = availableHeight.coerceIn(minimum, 520.dp)).fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        // Share whole pixels evenly between rows and columns, leaving any remainder in the gutters.
        val side =
            with(LocalDensity.current) {
                val gaps = gap.roundToPx() * (state.gridSize - 1)
                val cell = ((constraints.maxWidth - gaps) / state.gridSize).coerceAtLeast(0)
                (cell * state.gridSize + gaps).toDp()
            }
        Column(
            modifier = Modifier.size(side).testTag("MemoryGridBoard"),
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            repeat(state.gridSize) { row ->
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(gap)) {
                    repeat(state.gridSize) { column ->
                        val index = row * state.gridSize + column
                        val active = index in highlightedCells
                        val accepted = index in state.input
                        val interactions = remember { MutableInteractionSource() }
                        val focused by interactions.collectIsFocusedAsState()
                        val ordinal = if (active) state.presentationIndex + 1 else state.input.lastIndexOf(index) + 1
                        val wrong = state.phase == MemoryGridPhase.GameOver && state.failedSelectedCell == index
                        val expected = state.phase == MemoryGridPhase.GameOver && index in state.expectedCellsAfterMistake
                        val enabled = state.phase == MemoryGridPhase.AwaitingInput
                        val positionDescription =
                            stringResource(AppResource.String.memory_grid_cell_description, row + 1, column + 1)
                        val roleDescriptions =
                            buildList {
                                if (active) add(stringResource(AppResource.String.memory_grid_marked))
                                if (accepted) add(stringResource(AppResource.String.memory_grid_cell_accepted))
                                if (wrong) add(stringResource(AppResource.String.memory_grid_cell_wrong))
                                if (expected) {
                                    add(
                                        stringResource(
                                            if (mode == MemoryGridGameMode.Flash) {
                                                AppResource.String.memory_grid_cell_remaining
                                            } else {
                                                AppResource.String.memory_grid_cell_expected
                                            },
                                        ),
                                    )
                                }
                            }
                        val description =
                            if (roleDescriptions.isEmpty()) {
                                positionDescription
                            } else {
                                stringResource(
                                    AppResource.String.memory_grid_cell_feedback_description,
                                    positionDescription,
                                    roleDescriptions.joinToString(),
                                )
                            }
                        Surface(
                            modifier =
                                Modifier.weight(1f).fillMaxSize().sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                    .semantics {
                                        contentDescription = description
                                        if (!enabled) disabled()
                                    }
                                    .gridKeyboard(
                                        enabled && index == cursor,
                                        interactions,
                                        { move(adjacentCell(index, state.gridSize, it)) },
                                        { onCellClick(index) },
                                    )
                                    .clickable(
                                        enabled = enabled,
                                        role = Role.Button,
                                        interactionSource = interactions,
                                        indication = null,
                                    ) {
                                        onCellClick(index)
                                    },
                            shape = RoundedCornerShape(12.dp),
                            color =
                                when {
                                    wrong -> MaterialTheme.colorScheme.error
                                    expected -> MaterialTheme.colorScheme.tertiaryContainer
                                    active || accepted -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.surface
                                },
                            border =
                                BorderStroke(
                                    if (focused || wrong || expected) 3.dp else 1.dp,
                                    when {
                                        focused -> if (accepted) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                        wrong -> MaterialTheme.colorScheme.error
                                        expected -> MaterialTheme.colorScheme.tertiary
                                        active || accepted -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.outline
                                    },
                                ),
                        ) {
                            Box {
                                if (active && mode == MemoryGridGameMode.Flash) {
                                    Box(
                                        Modifier.align(
                                            Alignment.Center,
                                        ).size(14.dp).background(MaterialTheme.colorScheme.onPrimary, CircleShape),
                                    )
                                } else if (active || (accepted && !wrong && !expected && state.phase != MemoryGridPhase.GameOver)) {
                                    Text(
                                        ordinal.toString(),
                                        Modifier.align(Alignment.Center),
                                        style = OquTurboType.metadata,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                    )
                                }
                                if (accepted && state.phase == MemoryGridPhase.GameOver) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = null,
                                        tint =
                                            when {
                                                wrong -> MaterialTheme.colorScheme.onError
                                                expected -> MaterialTheme.colorScheme.onTertiaryContainer
                                                else -> MaterialTheme.colorScheme.onPrimary
                                            },
                                        modifier =
                                            Modifier.align(
                                                if (wrong || expected) Alignment.TopEnd else Alignment.Center,
                                            ).size(if (wrong || expected) 14.dp else 24.dp),
                                    )
                                }
                                if (wrong) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onError,
                                        modifier = Modifier.align(Alignment.Center),
                                    )
                                } else if (expected) {
                                    Box(
                                        modifier =
                                            Modifier.align(Alignment.Center).sizeIn(minWidth = 28.dp, minHeight = 28.dp)
                                                .border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape),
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

// Keep a single keyboard stop while preserving each cell's touch and accessibility actions.
@Composable
private fun Modifier.gridKeyboard(
    current: Boolean,
    source: MutableInteractionSource,
    move: (Key) -> Unit,
    select: () -> Unit,
): Modifier {
    val focus = remember { FocusRequester() }
    var pressed by remember(current) { mutableStateOf<Key?>(null) }
    LaunchedEffect(current) {
        if (current) focus.requestFocus()
    }
    return onPreviewKeyEvent { event ->
        when (event.key) {
            Key.Enter, Key.NumPadEnter, Key.Spacebar -> {
                if (event.type == KeyEventType.KeyDown && pressed == null) {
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

private fun adjacentCell(index: Int, size: Int, key: Key): Int =
    when {
        key == Key.DirectionLeft && index % size > 0 -> index - 1
        key == Key.DirectionRight && index % size < size - 1 -> index + 1
        key == Key.DirectionUp && index >= size -> index - size
        key == Key.DirectionDown && index + size < size * size -> index + size
        else -> index
    }

@Composable
private fun MistakeLegend(mode: MemoryGridGameMode) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        LegendItem(AppResource.String.memory_grid_legend_wrong, LegendRole.Wrong)
        LegendItem(
            if (mode == MemoryGridGameMode.Flash) {
                AppResource.String.memory_grid_legend_remaining
            } else {
                AppResource.String.memory_grid_legend_expected
            },
            LegendRole.Expected,
        )
        LegendItem(AppResource.String.memory_grid_legend_accepted, LegendRole.Accepted)
    }
}

@Composable
private fun LegendItem(labelResource: org.jetbrains.compose.resources.StringResource, role: LegendRole) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(
            modifier = Modifier.sizeIn(minWidth = 24.dp, minHeight = 24.dp),
            shape = RoundedCornerShape(6.dp),
            color =
                when (role) {
                    LegendRole.Accepted -> MaterialTheme.colorScheme.primary
                    LegendRole.Wrong -> MaterialTheme.colorScheme.error
                    LegendRole.Expected -> MaterialTheme.colorScheme.tertiaryContainer
                },
            border =
                BorderStroke(
                    if (role == LegendRole.Expected) 3.dp else 1.dp,
                    when (role) {
                        LegendRole.Accepted -> MaterialTheme.colorScheme.primary
                        LegendRole.Wrong -> MaterialTheme.colorScheme.error
                        LegendRole.Expected -> MaterialTheme.colorScheme.tertiary
                    },
                ),
        ) {
            Box(contentAlignment = Alignment.Center) {
                when (role) {
                    LegendRole.Accepted ->
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                        )
                    LegendRole.Wrong ->
                        Icon(
                            Icons.Default.Close,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onError,
                        )
                    LegendRole.Expected ->
                        Box(
                            Modifier.sizeIn(minWidth = 12.dp, minHeight = 12.dp)
                                .border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape),
                        )
                }
            }
        }
        Text(stringResource(labelResource), style = MaterialTheme.typography.labelMedium)
    }
}

private enum class LegendRole { Accepted, Wrong, Expected }

@Composable
private fun ResultPanel(
    state: MemoryGridState,
    mode: MemoryGridGameMode,
    title: String,
    onStartClick: () -> Unit,
    onHistoryClick: () -> Unit,
    bloom: () -> Float,
) {
    GameFeedback(GameOutcome.Wrong)
    if (state.isNewRecord) {
        RecordSun(
            Modifier.size(94.dp).graphicsLayer {
                scaleX = bloom()
                scaleY = scaleX
            },
        )
    }
    GameResultCard(
        GameResultSummary(
            outcome = if (state.isNewRecord) stringResource(AppResource.String.memory_grid_new_record) else title,
            score =
                stringResource(
                    if (mode == MemoryGridGameMode.Flash) AppResource.String.memory_grid_flash_result else AppResource.String.memory_grid_result,
                    state.score,
                ),
            earnedXp =
                if (state.saved == true) {
                    stringResource(
                        AppResource.String.memory_grid_xp,
                        state.correctCellCount,
                    )
                } else {
                    null
                },
            personalBest =
                if (state.record > 0) {
                    stringResource(
                        AppResource.String.memory_grid_best,
                        state.record,
                    )
                } else {
                    null
                },
        ),
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
    Text(
        stringResource(AppResource.String.memory_grid_session_correct_taps, state.correctCellCount),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        style = MaterialTheme.typography.bodyLarge,
        textAlign = TextAlign.Center,
    )
    state.completedDurationMillis?.let {
        Text(
            stringResource(AppResource.String.memory_grid_result_duration, memoryGridDurationText(it)),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
    }
    if (state.saved == false) {
        Text(stringResource(AppResource.String.memory_grid_unsaved), color = MaterialTheme.colorScheme.error)
    }
    val retry = GameResultAction(stringResource(AppResource.String.memory_grid_retry), onStartClick)
    if (state.saved == true) {
        GameResultActions(
            primary = GameResultAction(stringResource(AppResource.String.memory_grid_history, title), onHistoryClick),
            secondary = retry,
        )
    } else {
        GameResultActions(primary = retry)
    }
}

// Keep animation state above both responsive layouts and consume it once per confirmed attempt.
@Composable
private fun rememberRecordBloom(confirmed: Boolean): () -> Float {
    val reduced = rememberCoroutineScope().coroutineContext[MotionDurationScale]?.scaleFactor == 0f
    var played by rememberSaveable(confirmed) { mutableStateOf(false) }
    val scale = remember(confirmed) { Animatable(if (confirmed && !played && !reduced) 0.6f else 1f) }
    LaunchedEffect(confirmed) {
        if (confirmed && !played) {
            played = true
            if (!reduced) scale.animateTo(1f, tween(240))
        }
    }
    return { scale.value }
}

@Composable
private fun RecordSun(modifier: Modifier) {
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
private fun phaseHint(phase: MemoryGridPhase): String =
    stringResource(
        when (phase) {
            MemoryGridPhase.Ready -> AppResource.String.memory_grid_hint_ready
            MemoryGridPhase.ShowingSequence -> AppResource.String.memory_grid_watch
            MemoryGridPhase.AwaitingInput -> AppResource.String.memory_grid_turn
            MemoryGridPhase.RoundSuccess -> AppResource.String.memory_grid_hint_success
            MemoryGridPhase.GameOver -> AppResource.String.memory_grid_hint_mistake
        },
    )

@Preview(name = "Memory Grid — session total Russian Reverse", widthDp = 390, heightDp = 1000, locale = "ru")
@ScreenshotPreview
@Composable
private fun MemoryGridSessionTotalReversePreview() {
    OquTurboTheme {
        MemoryGridScreen(
            state =
                MemoryGridState(
                    phase = MemoryGridPhase.GameOver,
                    sequence = listOf(0, 1, 2, 3),
                    input = listOf(3, 2),
                    score = 3,
                    correctCellCount = 5,
                    failedSelectedCell = 8,
                    expectedCellsAfterMistake = setOf(1),
                ),
            mode = MemoryGridGameMode.Reverse,
            onStartClick = {},
            onCellClick = {},
            onBackClick = {},
        )
    }
}

@Preview(name = "Memory Grid — session total compact Kazakh Flash", widthDp = 320, heightDp = 1100, locale = "kk")
@ScreenshotPreview
@Composable
private fun MemoryGridSessionTotalFlashPreview() {
    OquTurboTheme {
        MemoryGridScreen(
            state =
                MemoryGridState(
                    phase = MemoryGridPhase.GameOver,
                    gridSize = 4,
                    sequence = listOf(0, 1, 2, 3),
                    input = listOf(0, 1),
                    score = 1,
                    correctCellCount = 5,
                    failedSelectedCell = 1,
                    expectedCellsAfterMistake = setOf(2, 3),
                ),
            mode = MemoryGridGameMode.Flash,
            onStartClick = {},
            onCellClick = {},
            onBackClick = {},
        )
    }
}

@Preview(name = "Memory Grid — large session total compact", widthDp = 320, heightDp = 1000)
@ScreenshotPreview
@Composable
private fun MemoryGridLargeSessionTotalPreview() {
    OquTurboTheme {
        MemoryGridScreen(
            state = MemoryGridState(phase = MemoryGridPhase.GameOver, correctCellCount = Int.MAX_VALUE),
            mode = MemoryGridGameMode.Route,
            onStartClick = {},
            onCellClick = {},
            onBackClick = {},
        )
    }
}

private val MemoryGridGameMode.ruleResource
    get() =
        when (this) {
            MemoryGridGameMode.Route -> AppResource.String.memory_grid_rule
            MemoryGridGameMode.Reverse -> AppResource.String.memory_grid_reverse_rule
            MemoryGridGameMode.Flash -> AppResource.String.memory_grid_flash_rule
        }

@Preview(widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun MemoryGridPreview() {
    OquTurboTheme { MemoryGridScreen(MemoryGridState(record = 10), MemoryGridGameMode.Reverse, {}, {}, {}) }
}

@Preview(name = "Memory Grid — accepted taps", widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun MemoryGridAcceptedTapsPreview() {
    OquTurboTheme {
        MemoryGridScreen(
            state =
                MemoryGridState(
                    phase = MemoryGridPhase.AwaitingInput,
                    gridSize = 4,
                    sequence = listOf(0, 1, 0, 2, 3, 4, 5),
                    input = listOf(0, 1, 0),
                    score = 6,
                    record = 8,
                ),
            mode = MemoryGridGameMode.Route,
            onStartClick = {},
            onCellClick = {},
            onBackClick = {},
        )
    }
}

@Preview(name = "Memory Grid — layered mistake", widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun MemoryGridLayeredMistakePreview() {
    OquTurboTheme {
        MemoryGridScreen(
            state =
                MemoryGridState(
                    phase = MemoryGridPhase.GameOver,
                    gridSize = 3,
                    sequence = listOf(0, 1, 2, 4),
                    input = listOf(0, 1),
                    score = 3,
                    correctCellCount = 5,
                    failedSelectedCell = 1,
                    expectedCellsAfterMistake = setOf(2),
                    record = 5,
                ),
            mode = MemoryGridGameMode.Route,
            onStartClick = {},
            onCellClick = {},
            onBackClick = {},
        )
    }
}

@Preview(name = "Memory Grid — new record", widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun MemoryGridNewRecordPreview() {
    OquTurboTheme {
        MemoryGridScreen(
            state =
                MemoryGridState(
                    phase = MemoryGridPhase.GameOver,
                    gridSize = 3,
                    sequence = listOf(0, 1, 2, 4),
                    input = listOf(0, 1),
                    score = 3,
                    correctCellCount = 5,
                    failedSelectedCell = 1,
                    expectedCellsAfterMistake = setOf(2),
                    record = 3,
                    isNewRecord = true,
                    saved = true,
                ),
            mode = MemoryGridGameMode.Route,
            onStartClick = {},
            onCellClick = {},
            onBackClick = {},
        )
    }
}

@Composable
internal fun memoryGridDurationText(durationMillis: Long): String =
    when (val parts = memoryGridDurationDisplayParts(durationMillis)) {
        MemoryGridDurationDisplayParts.LessThanOneSecond ->
            stringResource(AppResource.String.memory_grid_duration_less_than_one_second)
        is MemoryGridDurationDisplayParts.Seconds ->
            pluralStringResource(
                AppResource.Plural.memory_grid_duration_seconds,
                parts.seconds.memoryGridPluralQuantity(),
                parts.seconds,
            )
        is MemoryGridDurationDisplayParts.MinutesSeconds -> {
            val minutes =
                pluralStringResource(
                    AppResource.Plural.memory_grid_duration_minutes,
                    parts.minutes.memoryGridPluralQuantity(),
                    parts.minutes,
                )
            val seconds = parts.seconds ?: return minutes
            stringResource(
                AppResource.String.memory_grid_duration_minutes_seconds,
                minutes,
                pluralStringResource(
                    AppResource.Plural.memory_grid_duration_seconds,
                    seconds.memoryGridPluralQuantity(),
                    seconds,
                ),
            )
        }
    }

@Preview(name = "Memory Grid — duration Route", widthDp = 320, heightDp = 1100, locale = "en")
@ScreenshotPreview
@Composable
private fun MemoryGridDurationRoutePreview() {
    OquTurboTheme {
        MemoryGridScreen(
            state =
                MemoryGridState(
                    phase = MemoryGridPhase.GameOver,
                    gridSize = 3,
                    sequence = listOf(0, 1, 2, 3),
                    input = listOf(0, 1),
                    score = 3,
                    correctCellCount = 5,
                    failedSelectedCell = 8,
                    expectedCellsAfterMistake = setOf(2),
                    isNewRecord = false,
                    completedDurationMillis = 725_300,
                ),
            mode = MemoryGridGameMode.Route,
            onStartClick = {},
            onCellClick = {},
            onBackClick = {},
        )
    }
}

@Preview(name = "Memory Grid — duration Reverse", widthDp = 320, heightDp = 1100, locale = "ru")
@ScreenshotPreview
@Composable
private fun MemoryGridDurationReversePreview() {
    OquTurboTheme {
        MemoryGridScreen(
            state =
                MemoryGridState(
                    phase = MemoryGridPhase.GameOver,
                    gridSize = 3,
                    sequence = listOf(0, 1, 2, 3),
                    input = listOf(3, 2),
                    score = 3,
                    correctCellCount = 5,
                    failedSelectedCell = 8,
                    expectedCellsAfterMistake = setOf(1),
                    isNewRecord = true,
                    saved = true,
                    completedDurationMillis = 61_000,
                ),
            mode = MemoryGridGameMode.Reverse,
            onStartClick = {},
            onCellClick = {},
            onBackClick = {},
        )
    }
}

@Preview(name = "Memory Grid — duration Flash", widthDp = 320, heightDp = 1200, locale = "kk")
@ScreenshotPreview
@Composable
private fun MemoryGridDurationFlashPreview() {
    OquTurboTheme {
        MemoryGridScreen(
            state =
                MemoryGridState(
                    phase = MemoryGridPhase.GameOver,
                    gridSize = 4,
                    sequence = listOf(0, 1, 2, 3),
                    input = listOf(0, 1),
                    score = 1,
                    correctCellCount = 5,
                    failedSelectedCell = 1,
                    expectedCellsAfterMistake = setOf(2, 3),
                    isNewRecord = false,
                    completedDurationMillis = 740_725_000,
                ),
            mode = MemoryGridGameMode.Flash,
            onStartClick = {},
            onCellClick = {},
            onBackClick = {},
        )
    }
}

@Preview(name = "Memory Grid — duration Large", widthDp = 320, heightDp = 1200, locale = "en")
@ScreenshotPreview
@Composable
private fun MemoryGridDurationLargePreview() {
    OquTurboTheme {
        MemoryGridScreen(
            state =
                MemoryGridState(
                    phase = MemoryGridPhase.GameOver,
                    gridSize = 3,
                    sequence = listOf(0, 1, 2, 3),
                    input = listOf(0, 1),
                    score = 3,
                    correctCellCount = Int.MAX_VALUE,
                    failedSelectedCell = 8,
                    expectedCellsAfterMistake = setOf(2),
                    isNewRecord = false,
                    completedDurationMillis = Long.MAX_VALUE,
                ),
            mode = MemoryGridGameMode.Route,
            onStartClick = {},
            onCellClick = {},
            onBackClick = {},
        )
    }
}

@Preview(name = "Memory Grid — duration Early", widthDp = 390, heightDp = 1000, locale = "en")
@ScreenshotPreview
@Composable
private fun MemoryGridDurationEarlyPreview() {
    OquTurboTheme {
        MemoryGridScreen(
            state =
                MemoryGridState(
                    phase = MemoryGridPhase.GameOver,
                    gridSize = 3,
                    sequence = listOf(0, 1, 2, 3),
                    input = listOf(),
                    score = 0,
                    correctCellCount = 0,
                    failedSelectedCell = 8,
                    expectedCellsAfterMistake = setOf(0),
                    isNewRecord = false,
                    completedDurationMillis = 999,
                ),
            mode = MemoryGridGameMode.Route,
            onStartClick = {},
            onCellClick = {},
            onBackClick = {},
        )
    }
}

@Preview(widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun ReverseWatchPreview() {
    OquTurboTheme {
        MemoryGridScreen(
            MemoryGridState(phase = MemoryGridPhase.ShowingSequence, sequence = listOf(0, 4, 8), presentationIndex = 1),
            MemoryGridGameMode.Reverse,
            {},
            {},
            {},
        )
    }
}

@Preview(widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun ReverseTurnPreview() {
    OquTurboTheme {
        MemoryGridScreen(
            MemoryGridState(phase = MemoryGridPhase.AwaitingInput, sequence = listOf(0, 4, 8), input = listOf(8, 4)),
            MemoryGridGameMode.Reverse,
            {},
            {},
            {},
        )
    }
}

@Preview(widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun ForwardSuccessPreview() {
    OquTurboTheme {
        MemoryGridScreen(
            MemoryGridState(
                phase = MemoryGridPhase.RoundSuccess,
                sequence = listOf(0, 4, 8),
                input = listOf(0, 4, 8),
                score = 3,
            ),
            MemoryGridGameMode.Route,
            {},
            {},
            {},
        )
    }
}

@Preview(widthDp = 320, heightDp = 640, locale = "kk", fontScale = 1.5f)
@ScreenshotPreview
@Composable
private fun FlashWatchPreview() {
    OquTurboTheme(darkTheme = true) {
        MemoryGridScreen(
            MemoryGridState(
                phase = MemoryGridPhase.ShowingSequence,
                gridSize = 4,
                sequence = listOf(1, 4, 15),
                presentationIndex = 0,
            ),
            MemoryGridGameMode.Flash,
            {},
            {},
            {},
        )
    }
}

@Preview(widthDp = 800, heightDp = 800)
@ScreenshotPreview
@Composable
private fun GridInterruptedPreview() {
    OquTurboTheme(darkTheme = true) {
        MemoryGridScreen(
            MemoryGridState(
                phase = MemoryGridPhase.ShowingSequence,
                sequence = listOf(0, 4, 8),
                presentationIndex = 0,
                interrupted = true,
            ),
            MemoryGridGameMode.Reverse,
            {},
            {},
            {},
        )
    }
}

@Preview(widthDp = 390, heightDp = 1320)
@ScreenshotPreview
@Composable
private fun ReverseHistoryPreview() {
    OquTurboTheme {
        MemoryGridScreen(
            MemoryGridState(
                phase = MemoryGridPhase.GameOver,
                gridSize = 5,
                sequence = (0..12).toList(),
                failedSelectedCell = 1,
                expectedCellsAfterMistake = setOf(12),
                score = 12,
                record = 12,
                isNewRecord = true,
                saved = true,
                correctCellCount = 8,
                completedDurationMillis = 42_000,
            ),
            MemoryGridGameMode.Reverse,
            {},
            {},
            {},
        )
    }
}

@Preview(widthDp = 800, heightDp = 320)
@ScreenshotPreview
@Composable
private fun GridLandscapePreview() {
    OquTurboTheme {
        MemoryGridScreen(
            MemoryGridState(
                phase = MemoryGridPhase.ShowingSequence,
                gridSize = 5,
                sequence = (0..10).toList(),
                presentationIndex = 10,
                score = 10,
            ),
            MemoryGridGameMode.Route,
            {},
            {},
            {},
        )
    }
}
