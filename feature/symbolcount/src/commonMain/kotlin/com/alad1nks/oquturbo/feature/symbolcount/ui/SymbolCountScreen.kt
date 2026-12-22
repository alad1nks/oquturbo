package com.alad1nks.oquturbo.feature.symbolcount.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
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
import com.alad1nks.oquturbo.core.ui.component.GameResultCard
import com.alad1nks.oquturbo.core.ui.component.GameResultSummary
import com.alad1nks.oquturbo.core.ui.component.GameScoreBadge
import com.alad1nks.oquturbo.core.ui.component.GameStage
import com.alad1nks.oquturbo.core.ui.component.GameStagePanel
import com.alad1nks.oquturbo.core.ui.component.appBackground
import com.alad1nks.oquturbo.core.ui.preview.ScreenshotPreview
import com.alad1nks.oquturbo.feature.symbolcount.model.CountShape
import com.alad1nks.oquturbo.feature.symbolcount.model.SymbolCountBoard
import com.alad1nks.oquturbo.feature.symbolcount.model.SymbolCountFailure
import com.alad1nks.oquturbo.feature.symbolcount.model.SymbolCountGame
import com.alad1nks.oquturbo.feature.symbolcount.model.SymbolCountPhase
import com.alad1nks.oquturbo.feature.symbolcount.model.SymbolCountState
import com.alad1nks.oquturbo.resources.AppResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SymbolCountRoute(viewModel: SymbolCountViewModel, onBackClick: (() -> Unit)?) {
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
        enabled = state.game.phase != SymbolCountPhase.Ready && state.game.phase != SymbolCountPhase.Result,
        onExit = exit,
        paused = state.game.phase == SymbolCountPhase.Paused,
        onPause = viewModel::pause,
        onResume = viewModel::resume,
    )
    SymbolCountScreen(
        state,
        viewModel::start,
        viewModel::selectAnswer,
        exit,
        onPauseClick = viewModel::pause,
        onResumeClick = viewModel::resume,
        onReloadClick = viewModel::loadRecord,
        onRetrySaveClick = viewModel::retrySave,
    )
}

@Composable
internal fun SymbolCountScreen(
    state: SymbolCountUiState,
    onStartClick: () -> Unit,
    onAnswerClick: (Long, Int) -> Unit,
    onBackClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    onPauseClick: () -> Unit = {},
    onResumeClick: () -> Unit = {},
    onReloadClick: () -> Unit = {},
    onRetrySaveClick: () -> Unit = {},
) {
    val game = state.game
    val active = game.phase == SymbolCountPhase.Active
    val requester = remember { FocusRequester() }
    // A physical press survives transitions, but permission to answer belongs to one active board.
    val held = remember { mutableSetOf<Key>() }
    val armed = remember(game.phase, game.board?.id) { mutableSetOf<Key>() }
    val shortcuts =
        Modifier.onPreviewKeyEvent { event ->
            val board = game.board
            val number = event.key.answerNumber() ?: return@onPreviewKeyEvent false
            val modified = event.isCtrlPressed || event.isAltPressed || event.isShiftPressed || event.isMetaPressed
            val eligible = active && board != null && number in board.options && !modified
            when (event.type) {
                KeyEventType.KeyDown -> {
                    if (held.add(event.key) && eligible) armed.add(event.key)
                    eligible
                }
                KeyEventType.KeyUp -> {
                    held.remove(event.key)
                    val accepted = armed.remove(event.key) && eligible
                    if (accepted && board != null) onAnswerClick(board.id, number)
                    accepted
                }
                else -> false
            }
        }
    BoxWithConstraints(
        modifier.fillMaxSize().appBackground().statusBarsPadding().navigationBarsPadding()
            .then(shortcuts).focusRequester(requester).focusTarget(),
    ) {
        val playing = active || game.phase == SymbolCountPhase.Correct
        val availableHeight = maxHeight
        val compact = availableHeight < 720.dp || LocalDensity.current.fontScale > 1.2f
        val split = maxWidth >= 640.dp && availableHeight < 560.dp
        LaunchedEffect(game.phase, game.board?.id) {
            if (active || held.isNotEmpty()) requester.requestFocus()
        }
        if (playing) {
            PlayingContent(
                state,
                onAnswerClick,
                onPauseClick,
                onBackClick,
                availableHeight,
                compact,
                split,
                Modifier.align(Alignment.TopCenter),
            )
            return@BoxWithConstraints
        }
        val scroll = key(game.phase) { rememberScrollState() }
        Column(
            Modifier.align(Alignment.TopCenter).widthIn(max = OquTurboLayout.playMaxWidth).fillMaxWidth()
                .padding(horizontal = OquTurboLayout.pageGutter)
                .verticalScroll(scroll)
                .padding(vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            when (game.phase) {
                SymbolCountPhase.Ready -> ReadyContent(state, onStartClick, onReloadClick)
                SymbolCountPhase.Paused -> PausedContent(onResumeClick)
                SymbolCountPhase.Result -> ResultContent(state, onStartClick, onReloadClick, onRetrySaveClick)
                else -> Unit
            }
            if (onBackClick != null) {
                AppButton(
                    stringResource(AppResource.String.symbol_count_back),
                    onBackClick,
                    Modifier.fillMaxWidth(),
                    selected = false,
                )
            }
        }
    }
}

@Composable
private fun ReadyContent(
    state: SymbolCountUiState,
    onStartClick: () -> Unit,
    onReloadClick: () -> Unit,
) {
    val strings = AppResource.String
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    Text(
        stringResource(strings.symbol_count_practice),
        style = OquTurboType.metadata,
        color = colors.primary,
        textAlign = TextAlign.Center,
    )
    Text(
        stringResource(strings.symbol_count_ready_title),
        Modifier.semantics { heading() },
        style = type.headlineLarge,
        textAlign = TextAlign.Center,
    )
    Text(stringResource(strings.games_skill_attention), style = type.titleLarge, color = colors.primary)
    Column(
        Modifier.fillMaxWidth().background(colors.surface, MaterialTheme.shapes.medium).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf(CountShape.Circle, CountShape.Triangle, CountShape.Square, CountShape.Circle).forEach {
                SymbolGlyph(it, Modifier.size(36.dp))
            }
        }
        Text(stringResource(strings.symbol_count_example), style = type.titleMedium, textAlign = TextAlign.Center)
    }
    Text(stringResource(strings.symbol_count_guide), style = type.bodyLarge, textAlign = TextAlign.Center)
    Text(stringResource(strings.symbol_count_instructions), style = type.bodyLarge, textAlign = TextAlign.Center)
    Text(
        when {
            state.recordLoadFailed -> stringResource(strings.symbol_count_record_unavailable)
            state.isRecordLoading -> stringResource(strings.symbol_count_loading_record)
            else -> stringResource(strings.symbol_count_record_value, state.record)
        },
        style = type.titleMedium,
        textAlign = TextAlign.Center,
    )
    AppButton(
        stringResource(if (state.recordLoadFailed) strings.symbol_count_retry_load else strings.symbol_count_start),
        if (state.recordLoadFailed) onReloadClick else onStartClick,
        Modifier.fillMaxWidth(),
        state = if (state.isRecordLoading) AppButtonState.Disabled else AppButtonState.Default,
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
            stringResource(AppResource.String.symbol_count_paused_title),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Text(
            stringResource(AppResource.String.symbol_count_paused_message),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        AppButton(stringResource(AppResource.String.symbol_count_resume), onResumeClick, Modifier.fillMaxWidth())
    }
}

@Composable
private fun clock(seconds: Long): String =
    stringResource(
        AppResource.String.symbol_count_clock,
        (seconds / 60).toString().padStart(2, '0'),
        (seconds % 60).toString().padStart(2, '0'),
    )

@Composable
private fun PlayingContent(
    state: SymbolCountUiState,
    onAnswerClick: (Long, Int) -> Unit,
    onPauseClick: () -> Unit,
    onBackClick: (() -> Unit)?,
    height: Dp,
    compact: Boolean,
    split: Boolean,
    modifier: Modifier,
) {
    val board = state.game.board ?: return
    val active = state.game.phase == SymbolCountPhase.Active
    val scale = LocalDensity.current.fontScale
    val reserved = if (compact) 208.dp + 156.dp * scale else 440.dp
    val gap = if (compact) 8.dp else 16.dp
    val scroll = key(state.game.phase, split) { rememberScrollState() }
    // Keep both groups in composition across resizes so Tab focus stays on the same choice.
    FlowRow(
        modifier.widthIn(max = if (split) OquTurboLayout.pageMaxWidth else OquTurboLayout.playMaxWidth)
            .fillMaxWidth()
            .padding(horizontal = OquTurboLayout.pageGutter)
            .then(if (split) Modifier else Modifier.verticalScroll(scroll))
            .padding(vertical = if (compact) 4.dp else 20.dp),
        horizontalArrangement = Arrangement.spacedBy(OquTurboLayout.gap),
        verticalArrangement = Arrangement.spacedBy(gap),
        maxItemsInEachRow = if (split) 2 else 1,
    ) {
        Column(
            Modifier.fillMaxWidth(if (split) 0.45f else 1f)
                .align(Alignment.CenterVertically)
                .then(if (split) Modifier.verticalScroll(scroll) else Modifier),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            GameControls(state, board, onPauseClick, onBackClick)
            if (split) AnswerPrompt(board, active)
        }
        Column(
            Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            val field =
                if (split) {
                    Modifier.weight(
                        1f,
                    )
                } else {
                    Modifier.height((height - reserved).coerceIn(120.dp, 300.dp))
                }
            SymbolField(board, field.fillMaxWidth(), review = !active)
            Answers(board, if (active) onAnswerClick else null, state.game.selectedNumber)
            if (!split) AnswerPrompt(board, active)
        }
    }
}

private fun Key.answerNumber(): Int? =
    when (this) {
        Key.One, Key.NumPad1 -> 1
        Key.Two, Key.NumPad2 -> 2
        Key.Three, Key.NumPad3 -> 3
        Key.Four, Key.NumPad4 -> 4
        Key.Five, Key.NumPad5 -> 5
        Key.Six, Key.NumPad6 -> 6
        Key.Seven, Key.NumPad7 -> 7
        Key.Eight, Key.NumPad8 -> 8
        else -> null
    }

@Composable
private fun GameControls(
    state: SymbolCountUiState,
    board: SymbolCountBoard,
    onPauseClick: () -> Unit,
    onBackClick: (() -> Unit)?,
) {
    val strings = AppResource.String
    val colors = MaterialTheme.colorScheme
    val urgent = board.remainingTimeMillis <= 3000
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (onBackClick != null) {
            AppBackButton(onBackClick, contentDescription = stringResource(strings.symbol_count_back))
        }
        Box(Modifier.weight(1f))
        GameHeaderActionButton(
            Icons.Filled.Pause,
            onPauseClick,
            contentDescription = stringResource(strings.symbol_count_pause),
        )
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        GameScoreBadge(stringResource(strings.symbol_count_score), state.game.score.toString(), Modifier.weight(1f))
        GameScoreBadge(
            stringResource(if (urgent) strings.symbol_count_hurry else strings.symbol_count_time),
            clock((board.remainingTimeMillis + 999) / 1000),
            Modifier.weight(1f),
            urgent = urgent,
        )
    }
    TargetPrompt(board.target)
    Text(
        stringResource(strings.symbol_count_guide),
        color = colors.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun AnswerPrompt(board: SymbolCountBoard, active: Boolean) {
    val colors = MaterialTheme.colorScheme
    if (active) {
        Text(stringResource(AppResource.String.symbol_count_choose), textAlign = TextAlign.Center)
    } else {
        Row(
            Modifier.border(2.dp, colors.success, MaterialTheme.shapes.small).padding(8.dp)
                .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Default.Check, null, Modifier.size(20.dp), tint = colors.success)
            Text(stringResource(AppResource.String.symbol_count_correct), color = colors.success)
            Text(board.actualCount.toString(), color = colors.success)
        }
    }
}

@Composable
private fun Answers(board: SymbolCountBoard, onAnswerClick: ((Long, Int) -> Unit)?, selected: Int?) {
    val colors = MaterialTheme.colorScheme
    key(board.id) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            board.options.forEach { value ->
                val description = stringResource(AppResource.String.symbol_count_answer_description, value)
                val modifier =
                    Modifier.weight(1f).heightIn(min = 48.dp).testTag("answer-$value")
                        .semantics { contentDescription = description }
                if (onAnswerClick != null) {
                    AppButton(value.toString(), { onAnswerClick(board.id, value) }, modifier, selected = false)
                } else {
                    val correct = value == board.actualCount
                    val wrong = value == selected && !correct
                    val fill =
                        when {
                            correct -> colors.primary
                            wrong -> colors.error
                            else -> colors.surface
                        }
                    Box(
                        modifier.background(fill, MaterialTheme.shapes.small).semantics { disabled() },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            value.toString(),
                            color =
                                when {
                                    correct -> colors.onPrimary
                                    wrong -> colors.onError
                                    else -> colors.onSurface
                                },
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun shapeName(shape: CountShape): String =
    stringResource(
        when (shape) {
            CountShape.Circle -> AppResource.String.symbol_count_circle
            CountShape.Square -> AppResource.String.symbol_count_square
            CountShape.Triangle -> AppResource.String.symbol_count_triangle
            CountShape.Diamond -> AppResource.String.symbol_count_diamond
        },
    )

@Composable
private fun TargetPrompt(shape: CountShape) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        SymbolGlyph(shape, Modifier.size(32.dp))
        Text(
            stringResource(AppResource.String.symbol_count_target, shapeName(shape)),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.testTag("target"),
        )
    }
}

@Composable
private fun SymbolField(board: SymbolCountBoard, modifier: Modifier, review: Boolean) {
    val description = stringResource(AppResource.String.symbol_count_field_description, board.size)
    Box(
        modifier.testTag("field").semantics { contentDescription = description }
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
            .padding(8.dp),
    ) {
        SymbolFieldCells(board, review)
    }
}

@Composable
private fun SymbolFieldCells(board: SymbolCountBoard, review: Boolean) {
    Column(Modifier.fillMaxSize()) {
        repeat(board.size) { row ->
            Row(Modifier.weight(1f).fillMaxWidth()) {
                repeat(board.size) { column ->
                    val shape = board.shapes[row * board.size + column]
                    val label =
                        stringResource(
                            if (review) {
                                if (shape == board.target) {
                                    AppResource.String.symbol_count_review_cell_match
                                } else {
                                    AppResource.String.symbol_count_review_cell_other
                                }
                            } else {
                                AppResource.String.symbol_count_cell_description
                            },
                            row + 1,
                            column + 1,
                            shapeName(shape),
                        )
                    Box(
                        Modifier.weight(1f).fillMaxSize()
                            .then(if (review) Modifier.testTag("review-cell-$row-$column") else Modifier)
                            .semantics { contentDescription = label },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (review && shape == board.target) {
                            val number = board.shapes.take(row * board.size + column + 1).count { it == board.target }
                            BoxWithConstraints(
                                Modifier.size(36.dp)
                                    .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                    .testTag("review-match-$row-$column"),
                                contentAlignment = Alignment.Center,
                            ) {
                                val digitSize =
                                    with(LocalDensity.current) { (minOf(maxWidth, maxHeight) * 0.55f).toSp() }
                                Text(
                                    number.toString(),
                                    style = OquTurboType.timer.copy(fontSize = digitSize, lineHeight = digitSize),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        } else {
                            SymbolGlyph(shape, Modifier.size(38.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SymbolGlyph(shape: CountShape, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.onSurface
    Canvas(modifier) {
        val edge = size.minDimension * 0.64f
        val left = (size.width - edge) / 2
        val top = (size.height - edge) / 2
        when (shape) {
            CountShape.Circle -> drawCircle(color, edge / 2)
            CountShape.Square -> drawRect(color, Offset(left, top), Size(edge, edge))
            CountShape.Triangle, CountShape.Diamond -> {
                val path =
                    Path().apply {
                        moveTo(size.width / 2, top)
                        if (shape == CountShape.Triangle) {
                            lineTo(left + edge, top + edge)
                            lineTo(left, top + edge)
                        } else {
                            lineTo(left + edge, size.height / 2)
                            lineTo(size.width / 2, top + edge)
                            lineTo(left, size.height / 2)
                        }
                        close()
                    }
                drawPath(path, color)
            }
        }
    }
}

@Composable
private fun ResultContent(
    state: SymbolCountUiState,
    onRetry: () -> Unit,
    onReloadClick: () -> Unit,
    onRetrySaveClick: () -> Unit,
) {
    val game = state.game
    val board = game.board ?: return
    val target = board.actualCount
    val timeout = game.failure == SymbolCountFailure.Timeout
    Column(
        Modifier.fillMaxWidth().testTag("result-announcement").semantics(mergeDescendants = true) {
            liveRegion = LiveRegionMode.Polite
        },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(if (timeout) Icons.Default.Timer else Icons.Default.Close, null, Modifier.size(40.dp))
        Text(
            stringResource(
                if (timeout) {
                    AppResource.String.symbol_count_timeout_title
                } else {
                    AppResource.String.symbol_count_wrong_title
                },
            ),
            Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
        )
        TargetPrompt(board.target)
        Text(
            if (timeout) {
                stringResource(AppResource.String.symbol_count_timeout_detail, target)
            } else {
                stringResource(
                    AppResource.String.symbol_count_wrong_detail,
                    requireNotNull(game.selectedNumber),
                    target,
                )
            },
            textAlign = TextAlign.Center,
        )
        when (state.saveStatus) {
            SymbolCountSaveStatus.Pending ->
                Text(
                    stringResource(AppResource.String.symbol_count_saving_result),
                    textAlign = TextAlign.Center,
                )
            SymbolCountSaveStatus.Failed ->
                Text(
                    stringResource(AppResource.String.symbol_count_save_failed),
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                )
            else ->
                if (state.isNewRecord) {
                    Text(
                        stringResource(AppResource.String.symbol_count_new_record),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                }
        }
        if (state.recordLoadFailed) {
            Text(
                stringResource(AppResource.String.symbol_count_record_unavailable),
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
            )
        }
    }
    Text(
        stringResource(AppResource.String.symbol_count_review_explanation),
        modifier = Modifier.testTag("review-explanation"),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
    SymbolField(board, Modifier.widthIn(max = 280.dp).fillMaxWidth().aspectRatio(1f), review = true)
    Answers(board, null, game.selectedNumber)
    val strings = AppResource.String
    val saved = state.saveStatus == SymbolCountSaveStatus.Saved
    GameResultCard(
        GameResultSummary(
            outcome = stringResource(strings.symbol_count_complete),
            score = stringResource(strings.symbol_count_score_value, game.score),
            duration = stringResource(strings.symbol_count_duration, clock(game.activeDurationMillis / 1000)),
            earnedXp = if (saved) stringResource(strings.symbol_count_xp, game.correctAnswers) else null,
            personalBest =
                if (state.recordLoadFailed || state.isRecordLoading) {
                    null
                } else {
                    stringResource(
                        strings.symbol_count_record_value,
                        state.record,
                    )
                },
        ),
        Modifier.fillMaxWidth(),
    )
    val failed = state.saveStatus == SymbolCountSaveStatus.Failed
    val blocked = state.isRecordLoading || state.saveStatus == SymbolCountSaveStatus.Pending
    AppButton(
        stringResource(
            when {
                failed -> strings.symbol_count_retry_save
                state.recordLoadFailed -> strings.symbol_count_retry_load
                else -> strings.symbol_count_retry
            },
        ),
        when {
            failed -> onRetrySaveClick
            state.recordLoadFailed -> onReloadClick
            else -> onRetry
        },
        Modifier.fillMaxWidth(),
        state = if (blocked) AppButtonState.Disabled else AppButtonState.Default,
    )
}

internal fun symbolCountPreviewState(
    phase: SymbolCountPhase = SymbolCountPhase.Ready,
    size: Int = 3,
    failure: SymbolCountFailure? = null,
    save: SymbolCountSaveStatus = SymbolCountSaveStatus.None,
): SymbolCountUiState {
    val score = (size - 3) * 5
    val shapes =
        when (size) {
            4 -> listOf(2, 0, 1, 2, 0, 1, 2, 1, 1, 2, 0, 0, 2, 1, 2, 1).map { CountShape.entries[it] }
            else ->
                List(size * size) { index ->
                    val targets = if (size == 3) setOf(1, 3, 7) else setOf(2, 5, 9, 11, 18, 21)
                    if (index in targets) CountShape.Circle else CountShape.entries[1 + index % 3]
                }
        }
    val options =
        when (size) {
            3 -> listOf(1, 3, 4, 2)
            4 -> listOf(2, 3, 4, 5)
            else -> listOf(4, 5, 6, 7)
        }
    val total = SymbolCountGame.timeFor(score)
    val remaining =
        when {
            failure == SymbolCountFailure.Timeout -> 0L
            size == 5 -> 2000L
            else -> 12000L
        }
    return SymbolCountUiState(
        game =
            SymbolCountState(
                phase = phase,
                board = SymbolCountBoard(1, size, shapes, CountShape.Circle, options, total, remaining),
                score = if (phase == SymbolCountPhase.Correct) score + 1 else score,
                activeDurationMillis = score * 3000L + total - remaining,
                failure = failure,
                selectedNumber =
                    when {
                        failure == SymbolCountFailure.Wrong -> if (size == 3) 2 else options[1]
                        phase == SymbolCountPhase.Correct -> shapes.count { it == CountShape.Circle }
                        else -> null
                    },
            ),
        record = maxOf(7, score),
        isRecordLoading = false,
        saveStatus = save,
    )
}

@Preview(name = "Symbol Count ReadyHub", widthDp = 390, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun SymbolCountReadyHubPreview() {
    OquTurboTheme { SymbolCountScreen(symbolCountPreviewState(), {}, { _, _ -> }, {}) }
}

@Preview(name = "Symbol Count ReadyStandalone", widthDp = 390, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun SymbolCountReadyStandalonePreview() {
    OquTurboTheme { SymbolCountScreen(symbolCountPreviewState(), {}, { _, _ -> }, null) }
}

@Preview(name = "Symbol Count ReadyRu", widthDp = 320, heightDp = 844, locale = "ru")
@ScreenshotPreview
@Composable
private fun SymbolCountReadyRuPreview() {
    OquTurboTheme { SymbolCountScreen(symbolCountPreviewState(), {}, { _, _ -> }, {}) }
}

@Preview(name = "Symbol Count ReadyKk", widthDp = 320, heightDp = 844, locale = "kk")
@ScreenshotPreview
@Composable
private fun SymbolCountReadyKkPreview() {
    OquTurboTheme { SymbolCountScreen(symbolCountPreviewState(), {}, { _, _ -> }, {}) }
}

@Preview(name = "Symbol Count Loading", widthDp = 320, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun SymbolCountLoadingPreview() {
    OquTurboTheme { SymbolCountScreen(SymbolCountUiState(), {}, { _, _ -> }, null) }
}

@Preview(name = "Symbol Count LoadError", widthDp = 320, heightDp = 844, locale = "ru")
@ScreenshotPreview
@Composable
private fun SymbolCountLoadErrorPreview() {
    OquTurboTheme {
        SymbolCountScreen(SymbolCountUiState(isRecordLoading = false, recordLoadFailed = true), {}, { _, _ -> }, null)
    }
}

@Preview(name = "Symbol Count Active3", widthDp = 390, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun SymbolCountActive3Preview() {
    OquTurboTheme { SymbolCountScreen(symbolCountPreviewState(SymbolCountPhase.Active, 3), {}, { _, _ -> }, {}) }
}

@Preview(name = "Symbol Count Active4", widthDp = 390, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun SymbolCountActive4Preview() {
    OquTurboTheme { SymbolCountScreen(symbolCountPreviewState(SymbolCountPhase.Active, 4), {}, { _, _ -> }, {}) }
}

@Preview(name = "Symbol Count Active5", widthDp = 390, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun SymbolCountActive5Preview() {
    OquTurboTheme { SymbolCountScreen(symbolCountPreviewState(SymbolCountPhase.Active, 5), {}, { _, _ -> }, {}) }
}

@Preview(name = "Symbol Count Compacten", widthDp = 320, heightDp = 640, locale = "en")
@ScreenshotPreview
@Composable
private fun SymbolCountCompactenPreview() {
    OquTurboTheme { SymbolCountScreen(symbolCountPreviewState(SymbolCountPhase.Active, 5), {}, { _, _ -> }, {}) }
}

@Preview(name = "Symbol Count Compactru", widthDp = 320, heightDp = 640, locale = "ru")
@ScreenshotPreview
@Composable
private fun SymbolCountCompactruPreview() {
    OquTurboTheme { SymbolCountScreen(symbolCountPreviewState(SymbolCountPhase.Active, 5), {}, { _, _ -> }, {}) }
}

@Preview(name = "Symbol Count Compactkk", widthDp = 320, heightDp = 640, locale = "kk")
@ScreenshotPreview
@Composable
private fun SymbolCountCompactkkPreview() {
    OquTurboTheme { SymbolCountScreen(symbolCountPreviewState(SymbolCountPhase.Active, 5), {}, { _, _ -> }, {}) }
}

@Preview(name = "Symbol Count Correct", widthDp = 320, heightDp = 640, locale = "en")
@ScreenshotPreview
@Composable
private fun SymbolCountCorrectPreview() {
    OquTurboTheme { SymbolCountScreen(symbolCountPreviewState(SymbolCountPhase.Correct, 4), {}, { _, _ -> }, {}) }
}

@Preview(name = "Symbol Count PausedRu", widthDp = 320, heightDp = 640, locale = "ru")
@ScreenshotPreview
@Composable
private fun SymbolCountPausedRuPreview() {
    OquTurboTheme { SymbolCountScreen(symbolCountPreviewState(SymbolCountPhase.Paused), {}, { _, _ -> }, {}) }
}

@Preview(name = "Symbol Count PausedKk", widthDp = 320, heightDp = 640, locale = "kk")
@ScreenshotPreview
@Composable
private fun SymbolCountPausedKkPreview() {
    OquTurboTheme { SymbolCountScreen(symbolCountPreviewState(SymbolCountPhase.Paused), {}, { _, _ -> }, null) }
}

@Preview(name = "Symbol Count Wrong", widthDp = 320, heightDp = 844, locale = "ru")
@ScreenshotPreview
@Composable
private fun SymbolCountWrongPreview() {
    OquTurboTheme {
        SymbolCountScreen(
            symbolCountPreviewState(
                SymbolCountPhase.Result,
                4,
                SymbolCountFailure.Wrong,
                SymbolCountSaveStatus.Saved,
            ),
            {
            },
            { _, _ -> },
            {},
        )
    }
}

@Preview(name = "Symbol Count Timeout", widthDp = 320, heightDp = 844, locale = "kk")
@ScreenshotPreview
@Composable
private fun SymbolCountTimeoutPreview() {
    OquTurboTheme {
        SymbolCountScreen(
            symbolCountPreviewState(
                SymbolCountPhase.Result,
                5,
                SymbolCountFailure.Timeout,
                SymbolCountSaveStatus.Saved,
            ),
            {
            },
            { _, _ -> },
            null,
        )
    }
}

@Preview(name = "Symbol Count Pending", widthDp = 320, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun SymbolCountPendingPreview() {
    OquTurboTheme {
        SymbolCountScreen(
            symbolCountPreviewState(
                SymbolCountPhase.Result,
                4,
                SymbolCountFailure.Wrong,
                SymbolCountSaveStatus.Pending,
            ),
            {
            },
            { _, _ -> },
            null,
        )
    }
}

@Preview(name = "Symbol Count SaveError", widthDp = 320, heightDp = 844, locale = "ru")
@ScreenshotPreview
@Composable
private fun SymbolCountSaveErrorPreview() {
    OquTurboTheme {
        SymbolCountScreen(
            symbolCountPreviewState(
                SymbolCountPhase.Result,
                4,
                SymbolCountFailure.Wrong,
                SymbolCountSaveStatus.Failed,
            ),
            {
            },
            { _, _ -> },
            null,
        )
    }
}

@Preview(name = "Symbol Count NewRecord", widthDp = 320, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun SymbolCountNewRecordPreview() {
    OquTurboTheme {
        SymbolCountScreen(
            symbolCountPreviewState(
                SymbolCountPhase.Result,
                5,
                SymbolCountFailure.Wrong,
                SymbolCountSaveStatus.Saved,
            ).copy(record = 10, isNewRecord = true),
            {
            },
            { _, _ -> },
            null,
        )
    }
}

@Preview(name = "Symbol Count dark", widthDp = 320, heightDp = 640, locale = "en")
@ScreenshotPreview
@Composable
private fun SymbolCountDarkPreview() {
    OquTurboTheme(darkTheme = true) {
        SymbolCountScreen(symbolCountPreviewState(SymbolCountPhase.Active, 5), {}, { _, _ -> }, {})
    }
}

@Preview(name = "Symbol Count large text", widthDp = 320, heightDp = 640, locale = "ru", fontScale = 1.5f)
@ScreenshotPreview
@Composable
private fun SymbolCountLargeTextPreview() {
    val state = symbolCountPreviewState(SymbolCountPhase.Active, 5)
    OquTurboTheme {
        SymbolCountScreen(state.copy(game = state.game.copy(score = 12345), record = 23456), {}, { _, _ -> }, {})
    }
}

@Preview(name = "Symbol Count large result", widthDp = 320, heightDp = 844, locale = "kk", fontScale = 2f)
@ScreenshotPreview
@Composable
private fun SymbolCountLargeResultPreview() {
    OquTurboTheme {
        SymbolCountScreen(
            symbolCountPreviewState(
                SymbolCountPhase.Result,
                5,
                SymbolCountFailure.Wrong,
                SymbolCountSaveStatus.Saved,
            ).copy(record = 10),
            {},
            { _, _ -> },
            {},
        )
    }
}

internal fun symbolCountReviewPreviewState(size: Int, failure: SymbolCountFailure): SymbolCountUiState {
    val state = symbolCountPreviewState(SymbolCountPhase.Result, size, failure, SymbolCountSaveStatus.Saved)
    val board = requireNotNull(state.game.board)
    val targets = if (size == 3) setOf(4) else setOf(0, 1, 4, 8, 12, 16, 20, 24)
    return state.copy(
        game =
            state.game.copy(
                board =
                    board.copy(
                        options = if (size == 5) listOf(4, 5, 6, 8) else board.options,
                        shapes =
                            board.shapes.mapIndexed { index, shape ->
                                if (index in targets) board.target else CountShape.entries[1 + shape.ordinal % 3]
                            },
                    ),
            ),
    )
}

@Preview(name = "Symbol Count review compact", widthDp = 320, heightDp = 640, locale = "en")
@ScreenshotPreview
@Composable
private fun SymbolCountReviewCompactPreview() {
    OquTurboTheme {
        SymbolCountScreen(symbolCountReviewPreviewState(3, SymbolCountFailure.Wrong), {}, { _, _ -> }, {})
    }
}

@Preview(name = "Symbol Count review timeout", widthDp = 320, heightDp = 1000, locale = "kk")
@ScreenshotPreview
@Composable
private fun SymbolCountReviewTimeoutPreview() {
    OquTurboTheme {
        SymbolCountScreen(symbolCountReviewPreviewState(5, SymbolCountFailure.Timeout), {}, { _, _ -> }, null)
    }
}

@Preview(name = "Symbol Count review large", widthDp = 320, heightDp = 1400, locale = "ru", fontScale = 1.5f)
@ScreenshotPreview
@Composable
private fun SymbolCountReviewLargePreview() {
    OquTurboTheme {
        SymbolCountScreen(symbolCountReviewPreviewState(5, SymbolCountFailure.Wrong), {}, { _, _ -> }, {})
    }
}

@Preview(name = "Symbol Count review dark", widthDp = 320, heightDp = 1000, locale = "en")
@ScreenshotPreview
@Composable
private fun SymbolCountReviewDarkPreview() {
    OquTurboTheme(darkTheme = true) {
        SymbolCountScreen(symbolCountReviewPreviewState(5, SymbolCountFailure.Wrong), {}, { _, _ -> }, {})
    }
}

@Preview(name = "Symbol Count wide", widthDp = 800, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun SymbolCountWidePreview() {
    OquTurboTheme { SymbolCountScreen(symbolCountPreviewState(SymbolCountPhase.Active, 4), {}, { _, _ -> }, null) }
}

@Preview(name = "Symbol Count landscape", widthDp = 800, heightDp = 320, locale = "en")
@ScreenshotPreview
@Composable
private fun SymbolCountLandscapePreview() {
    OquTurboTheme {
        SymbolCountScreen(symbolCountPreviewState(SymbolCountPhase.Active, 5), {}, { _, _ -> }, {})
    }
}

@Preview(name = "Symbol Count landscape correct", widthDp = 800, heightDp = 320, locale = "ru")
@ScreenshotPreview
@Composable
private fun SymbolCountLandscapeCorrectPreview() {
    OquTurboTheme(darkTheme = true, languageCode = "ru") {
        SymbolCountScreen(symbolCountPreviewState(SymbolCountPhase.Correct, 4), {}, { _, _ -> }, null)
    }
}
