package com.alad1nks.oquturbo.feature.ruleswitch.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.alad1nks.oquturbo.core.ui.component.GameScoreBadge
import com.alad1nks.oquturbo.core.ui.component.GameStage
import com.alad1nks.oquturbo.core.ui.component.GameStagePanel
import com.alad1nks.oquturbo.core.ui.component.appBackground
import com.alad1nks.oquturbo.core.ui.preview.ScreenshotPreview
import com.alad1nks.oquturbo.feature.ruleswitch.model.RuleSwitchBoard
import com.alad1nks.oquturbo.feature.ruleswitch.model.RuleSwitchFailure
import com.alad1nks.oquturbo.feature.ruleswitch.model.RuleSwitchGame
import com.alad1nks.oquturbo.feature.ruleswitch.model.RuleSwitchPhase
import com.alad1nks.oquturbo.feature.ruleswitch.model.RuleSwitchState
import com.alad1nks.oquturbo.feature.ruleswitch.model.SwitchAnswer
import com.alad1nks.oquturbo.feature.ruleswitch.model.SwitchRule
import com.alad1nks.oquturbo.resources.AppResource
import org.jetbrains.compose.resources.stringResource

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
internal fun RuleSwitchRoute(viewModel: RuleSwitchViewModel, onBackClick: (() -> Unit)?) {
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
    val unfinished = state.game.phase in listOf(RuleSwitchPhase.Active, RuleSwitchPhase.Correct, RuleSwitchPhase.Paused)
    val blocked = state.game.phase == RuleSwitchPhase.Result && state.saveStatus != RuleSwitchSaveStatus.Saved
    val exit: () -> Unit = { exitRuleSwitch(viewModel, onBackClick) }
    BackHandler(enabled = unfinished || blocked) { exit() }
    GameExitHandler(
        enabled = unfinished,
        onExit = exit,
        paused = state.game.phase == RuleSwitchPhase.Paused,
        onPause = viewModel::pause,
        onResume = viewModel::resume,
    )
    RuleSwitchScreen(
        state,
        viewModel::start,
        viewModel::selectAnswer,
        onBackClick?.let { exit },
        onPauseClick = viewModel::pause,
        onResumeClick = viewModel::resume,
        onReloadClick = viewModel::loadRecord,
        onRetrySaveClick = viewModel::retrySave,
        onExitClick = exit,
    )
}

// A callback retained from an earlier composition must ask the live attempt before navigating.
internal fun exitRuleSwitch(viewModel: RuleSwitchViewModel, onBackClick: (() -> Unit)?) {
    if (viewModel.abandon()) onBackClick?.invoke()
}

@Composable
internal fun RuleSwitchScreen(
    state: RuleSwitchUiState,
    onStartClick: () -> Unit,
    onAnswerClick: (Long, SwitchAnswer) -> Unit,
    onBackClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    onPauseClick: () -> Unit = {},
    onResumeClick: () -> Unit = {},
    onReloadClick: () -> Unit = {},
    onRetrySaveClick: () -> Unit = {},
    onExitClick: () -> Unit = {},
    initiallyShowSummary: Boolean = false,
) {
    val phase = state.game.phase
    val terminal = phase == RuleSwitchPhase.Result
    var summary by rememberSaveable(terminal, state.game.board?.id) { mutableStateOf(initiallyShowSummary) }
    val playing = phase == RuleSwitchPhase.Active || phase == RuleSwitchPhase.Correct
    val reviewing = terminal && !summary
    val board = state.game.board
    // Track a press across feedback and board changes until the matching release.
    val held = remember { mutableSetOf<Key>() }
    val keyboard = remember { FocusRequester() }
    val accepting = phase == RuleSwitchPhase.Active && state.isForeground
    val windowFocused = LocalWindowInfo.current.isWindowFocused
    LaunchedEffect(windowFocused, state.isForeground) {
        // A release outside this window may never reach Compose.
        if (!windowFocused || !state.isForeground) held.clear()
    }
    LaunchedEffect(phase, summary, board?.id, windowFocused, state.isForeground) {
        // Keep receiving releases when the focused action disappears, including on pause and review.
        if (state.isForeground) keyboard.requestFocus()
    }
    BoxWithConstraints(
        modifier.fillMaxSize().appBackground().statusBarsPadding().navigationBarsPadding()
            .onPreviewKeyEvent { event ->
                val index =
                    when (event.key) {
                        Key.DirectionLeft -> 0
                        Key.DirectionRight -> 1
                        else -> return@onPreviewKeyEvent false
                    }
                when (event.type) {
                    KeyEventType.KeyUp -> held.remove(event.key)
                    KeyEventType.KeyDown -> {
                        if (held.add(event.key) && accepting && board != null) {
                            onAnswerClick(board.id, board.options[index])
                        }
                        playing
                    }
                    else -> false
                }
            }
            .focusRequester(keyboard).focusTarget(),
    ) {
        val short = maxHeight < 480.dp && maxWidth >= 480.dp && (playing || reviewing)
        val compact = maxHeight < 760.dp || LocalDensity.current.fontScale > 1.2f
        val horizontal = if (maxWidth < 360.dp) OquTurboLayout.compactGameGutter else OquTurboLayout.pageGutter
        val scroll = key(playing || reviewing, summary, phase == RuleSwitchPhase.Paused) { rememberScrollState() }
        Column(
            Modifier.align(Alignment.TopCenter).widthIn(max = if (short) 520.dp else 390.dp).fillMaxWidth()
                .padding(horizontal = horizontal)
                .verticalScroll(scroll).padding(vertical = if (compact) 4.dp else 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 16.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (reviewing && onBackClick != null) {
                    Spacer(Modifier.size(OquTurboLayout.backActionSize))
                } else if (onBackClick != null && !terminal) {
                    AppBackButton(onBackClick, contentDescription = stringResource(AppResource.String.rule_switch_back))
                }
                Text(
                    stringResource(AppResource.String.rule_switch_practice),
                    Modifier.weight(1f),
                    style = OquTurboType.metadata,
                    color = MaterialTheme.colorScheme.primary,
                )
                if (reviewing) {
                    Spacer(Modifier.size(OquTurboLayout.headerActionSize))
                } else if (playing) {
                    GameHeaderActionButton(
                        Icons.Filled.Pause,
                        onPauseClick,
                        modifier = Modifier.testTag("pause"),
                        contentDescription = stringResource(AppResource.String.rule_switch_pause),
                    )
                }
            }
            when {
                phase == RuleSwitchPhase.Ready -> ReadyContent(state, onStartClick, onReloadClick, compact)
                phase == RuleSwitchPhase.Paused -> PausedContent(onResumeClick, state.isForeground)
                terminal && summary ->
                    ResultContent(state, onStartClick, onBackClick, onReloadClick, onRetrySaveClick)
                else -> {
                    PlayingContent(state, onAnswerClick, compact, short)
                    if (terminal) {
                        AppButton(
                            stringResource(AppResource.String.rule_switch_see),
                            { summary = true },
                            Modifier.fillMaxWidth().testTag("see-result"),
                        )
                    }
                }
            }
            if (state.game.phase in listOf(RuleSwitchPhase.Active, RuleSwitchPhase.Correct, RuleSwitchPhase.Paused)) {
                OutlinedButton(onExitClick, Modifier.fillMaxWidth().heightIn(min = OquTurboLayout.actionMinHeight)) {
                    Text(
                        stringResource(
                            if (onBackClick != null) {
                                AppResource.String.rule_switch_back
                            } else {
                                AppResource.String.rule_switch_exit
                            },
                        ),
                    )
                }
            }
            Box(Modifier.size(12.dp))
        }
    }
}

@Composable
private fun ReadyContent(
    state: RuleSwitchUiState,
    onStartClick: () -> Unit,
    onReloadClick: () -> Unit,
    compact: Boolean,
) {
    val strings = AppResource.String
    Text(
        stringResource(strings.rule_switch_title),
        Modifier.semantics { heading() },
        style = MaterialTheme.typography.headlineLarge,
        textAlign = TextAlign.Center,
    )
    Text(stringResource(strings.rule_switch_guide), textAlign = TextAlign.Center)
    Surface(
        Modifier.fillMaxWidth().heightIn(min = if (compact) 160.dp else 300.dp),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        ) {
            Text(stringResource(strings.rule_switch_example), style = OquTurboType.metadata)
            RulePrompt(SwitchRule.Parity)
            Digit(4, compact)
            Text(answerName(SwitchAnswer.Even), color = MaterialTheme.colorScheme.primary)
            NextRule(SwitchRule.Parity)
        }
    }
    Text(stringResource(strings.rule_switch_end), textAlign = TextAlign.Center)
    Text(
        when {
            state.recordLoadFailed -> stringResource(strings.rule_switch_record_unavailable)
            state.isRecordLoading -> stringResource(strings.rule_switch_loading_record)
            else -> stringResource(strings.rule_switch_record_value, state.record)
        },
        style = MaterialTheme.typography.titleMedium,
        textAlign = TextAlign.Center,
    )
    if (state.recordLoadFailed) {
        AppButton(stringResource(strings.rule_switch_retry_load), onReloadClick, Modifier.fillMaxWidth())
    }
    AppButton(
        stringResource(strings.rule_switch_start),
        onStartClick,
        Modifier.fillMaxWidth(),
        if (state.isRecordLoading || state.recordLoadFailed) AppButtonState.Disabled else AppButtonState.Default,
    )
}

@Composable
private fun PausedContent(onResumeClick: () -> Unit, foreground: Boolean) {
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
            stringResource(AppResource.String.rule_switch_paused_title),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Text(
            stringResource(AppResource.String.rule_switch_paused_message),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Button(
            onClick = onResumeClick,
            enabled = foreground,
            modifier = Modifier.fillMaxWidth().heightIn(min = OquTurboLayout.actionMinHeight),
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null)
            Text(stringResource(AppResource.String.rule_switch_resume))
        }
    }
}

@Composable
private fun PlayingContent(
    state: RuleSwitchUiState,
    onAnswerClick: (Long, SwitchAnswer) -> Unit,
    compact: Boolean,
    short: Boolean,
) {
    val game = state.game
    val board = game.board ?: return
    val strings = AppResource.String
    val colors = MaterialTheme.colorScheme
    val active = game.phase == RuleSwitchPhase.Active
    val correct = game.phase == RuleSwitchPhase.Correct
    val tenths = (board.remainingTimeMillis + 99) / 100
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        val badge = Modifier.weight(1f).fillMaxHeight().heightIn(min = 80.dp)
        GameScoreBadge(stringResource(strings.rule_switch_score), game.score.toString(), badge.testTag("score"))
        GameScoreBadge(
            stringResource(strings.rule_switch_left),
            seconds(tenths),
            badge.testTag("time"),
            urgent = !correct && board.remainingTimeMillis < 2000,
        )
    }
    Surface(
        Modifier.fillMaxWidth().heightIn(
            min =
                if (short) {
                    72.dp
                } else if (compact) {
                    132.dp
                } else {
                    264.dp
                },
        ),
        shape = MaterialTheme.shapes.large,
        color = colors.surface,
    ) {
        val content = Modifier.padding(8.dp).semantics { liveRegion = LiveRegionMode.Polite }
        if (short) {
            Row(
                content,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally),
            ) {
                RulePrompt(board.rule, Modifier.weight(1f, fill = false))
                Digit(board.digit, compact)
            }
        } else {
            Column(
                content,
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 20.dp, Alignment.CenterVertically),
            ) {
                RulePrompt(board.rule)
                Digit(board.digit, compact)
            }
        }
    }
    key(board.id) {
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            for (value in board.options) {
                val source = remember { MutableInteractionSource() }
                val focused by source.collectIsFocusedAsState()
                val selected = game.selectedAnswer == value
                val fill =
                    when {
                        !selected -> colors.surface
                        correct -> colors.primary
                        else -> colors.error
                    }
                val ink =
                    when {
                        !selected -> colors.onSurface
                        correct -> colors.onPrimary
                        else -> colors.onError
                    }
                OutlinedButton(
                    onClick = { onAnswerClick(board.id, value) },
                    enabled = active,
                    interactionSource = source,
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, if (selected) fill else colors.primary),
                    colors =
                        ButtonDefaults.outlinedButtonColors(
                            containerColor = fill,
                            contentColor = ink,
                            disabledContainerColor = fill,
                            disabledContentColor = ink,
                        ),
                    contentPadding = PaddingValues(8.dp),
                    modifier =
                        Modifier.weight(1f).fillMaxHeight().heightIn(min = 60.dp)
                            .answerFocus(focused, MaterialTheme.shapes.small, colors.onSurface)
                            .testTag("answer-$value"),
                ) {
                    Text(answerName(value), textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
    val accent =
        when {
            active -> colors.onSurfaceVariant
            correct -> colors.success
            else -> colors.error
        }
    Surface(
        Modifier.fillMaxWidth().heightIn(min = if (compact) 72.dp else 96.dp),
        shape = MaterialTheme.shapes.medium,
        color = colors.surface,
        border = if (active) null else BorderStroke(2.dp, accent),
    ) {
        Column(
            Modifier.padding(8.dp).semantics { liveRegion = LiveRegionMode.Polite },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        ) {
            when {
                active -> Text(stringResource(strings.rule_switch_hint), textAlign = TextAlign.Center, color = accent)
                correct -> {
                    Text(stringResource(strings.rule_switch_correct), color = accent, fontWeight = FontWeight.Bold)
                    Text(stringResource(strings.rule_switch_correct_answer, answerName(board.correctAnswer)))
                    NextRule(board.rule)
                }
                else -> {
                    Text(failureTitle(game), color = accent, fontWeight = FontWeight.Bold)
                    game.selectedAnswer?.let {
                        Text(stringResource(strings.rule_switch_chosen, answerName(it)), Modifier.testTag("chosen"))
                    }
                    Text(stringResource(strings.rule_switch_correct_answer, answerName(board.correctAnswer)))
                }
            }
        }
    }
}

private fun Modifier.answerFocus(focused: Boolean, shape: Shape, color: Color): Modifier {
    if (!focused) return this
    return drawBehind {
        val stroke = OquTurboLayout.focusStroke.toPx()
        val outline = shape.createOutline(Size(size.width + stroke, size.height + stroke), layoutDirection, this)
        translate(-stroke / 2, -stroke / 2) {
            drawOutline(outline, color, style = Stroke(stroke))
        }
    }
}

@Composable
private fun seconds(tenths: Long) = stringResource(AppResource.String.rule_switch_seconds, tenths / 10, tenths % 10)

@Composable
private fun failureTitle(game: RuleSwitchState): String =
    stringResource(
        if (game.failure == RuleSwitchFailure.Timeout) {
            AppResource.String.rule_switch_timeout_title
        } else {
            AppResource.String.rule_switch_wrong_title
        },
    )

@Composable
private fun Digit(digit: Int, compact: Boolean) {
    Text(
        digit.toString(),
        Modifier.testTag("digit"),
        style = MaterialTheme.typography.displayLarge,
        fontSize = if (compact) 48.sp else 72.sp,
        lineHeight = if (compact) 56.sp else 84.sp,
    )
}

@Composable
private fun NextRule(rule: SwitchRule) {
    val strings = AppResource.String
    val next = if (rule == SwitchRule.Parity) strings.rule_switch_magnitude else strings.rule_switch_parity
    Text(stringResource(strings.rule_switch_next, stringResource(next)), textAlign = TextAlign.Center)
}

@Composable
private fun answerName(answer: SwitchAnswer): String =
    stringResource(
        when (answer) {
            SwitchAnswer.Even -> AppResource.String.rule_switch_even
            SwitchAnswer.Odd -> AppResource.String.rule_switch_odd
            SwitchAnswer.Below -> AppResource.String.rule_switch_below
            SwitchAnswer.Above -> AppResource.String.rule_switch_above
        },
    )

@Composable
private fun RulePrompt(rule: SwitchRule, modifier: Modifier = Modifier) {
    Text(
        stringResource(
            if (rule == SwitchRule.Parity) {
                AppResource.String.rule_switch_parity
            } else {
                AppResource.String.rule_switch_magnitude
            },
        ),
        modifier.testTag("rule"),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun ResultContent(
    state: RuleSwitchUiState,
    onRetry: () -> Unit,
    onBackClick: (() -> Unit)?,
    onReloadClick: () -> Unit,
    onRetrySaveClick: () -> Unit,
) {
    val game = state.game
    val strings = AppResource.String
    val saved = state.saveStatus == RuleSwitchSaveStatus.Saved
    Column(
        Modifier.fillMaxWidth().testTag("result-announcement").semantics(mergeDescendants = true) {
            liveRegion = LiveRegionMode.Polite
        },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            failureTitle(game),
            Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
        )
        GameResultCard(
            GameResultSummary(
                outcome =
                    stringResource(
                        if (saved && state.isNewRecord) strings.rule_switch_new_record else strings.rule_switch_title,
                    ),
                score = stringResource(strings.rule_switch_score_value, game.score),
                correctCount = stringResource(strings.rule_switch_count, game.correctAnswers),
                duration = stringResource(strings.rule_switch_duration, seconds(game.activeDurationMillis / 100)),
                earnedXp = if (saved) stringResource(strings.rule_switch_xp, game.correctAnswers) else null,
                personalBest =
                    if (state.recordLoadFailed) {
                        null
                    } else {
                        stringResource(
                            strings.rule_switch_record_value,
                            state.record,
                        )
                    },
            ),
        )
        when {
            state.saveStatus == RuleSwitchSaveStatus.Pending -> Text(stringResource(strings.rule_switch_saving_result))
            state.saveStatus == RuleSwitchSaveStatus.Failed ->
                Text(stringResource(strings.rule_switch_save_failed), color = MaterialTheme.colorScheme.error)
            state.recordLoadFailed ->
                Text(stringResource(strings.rule_switch_record_unavailable), color = MaterialTheme.colorScheme.error)
        }
    }
    when {
        state.saveStatus == RuleSwitchSaveStatus.Failed ->
            AppButton(stringResource(strings.rule_switch_retry_save), onRetrySaveClick, Modifier.fillMaxWidth())
        !saved || state.isRecordLoading ->
            AppButton(
                stringResource(strings.rule_switch_retry),
                onRetry,
                Modifier.fillMaxWidth(),
                AppButtonState.Disabled,
            )
        else ->
            GameResultActions(
                primary =
                    if (state.recordLoadFailed) {
                        GameResultAction(stringResource(strings.rule_switch_retry_load), onReloadClick)
                    } else {
                        GameResultAction(stringResource(strings.rule_switch_retry), onRetry)
                    },
                secondary = onBackClick?.let { GameResultAction(stringResource(strings.rule_switch_back), it) },
            )
    }
}

internal fun ruleSwitchPreviewState(
    phase: RuleSwitchPhase = RuleSwitchPhase.Ready,
    size: Int = 3,
    failure: RuleSwitchFailure? = null,
    save: RuleSwitchSaveStatus = RuleSwitchSaveStatus.None,
): RuleSwitchUiState {
    val roundScore =
        when (size) {
            3 -> 0
            4 -> 5
            else -> 10
        }
    val rule = if (roundScore % 2 == 0) SwitchRule.Parity else SwitchRule.Magnitude
    return RuleSwitchUiState(
        game =
            RuleSwitchState(
                phase = phase,
                board =
                    RuleSwitchBoard(
                        1,
                        if (rule == SwitchRule.Parity) 8 else 3,
                        rule,
                        RuleSwitchGame.timeFor(roundScore),
                        if (failure == RuleSwitchFailure.Timeout) 0 else 3000,
                    ),
                score = roundScore + if (phase == RuleSwitchPhase.Correct) 1 else 0,
                failure = failure,
                activeDurationMillis = 12500,
                selectedAnswer =
                    if (phase == RuleSwitchPhase.Correct) {
                        if (rule == SwitchRule.Parity) SwitchAnswer.Even else SwitchAnswer.Below
                    } else if (failure == RuleSwitchFailure.Wrong) {
                        if (rule == SwitchRule.Parity) SwitchAnswer.Odd else SwitchAnswer.Above
                    } else {
                        null
                    },
            ),
        record = 7,
        isRecordLoading = false,
        saveStatus = save,
    )
}

@Preview(name = "Rule Switch ReadyHub", widthDp = 390, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun RuleSwitchReadyHubPreview() {
    OquTurboTheme { RuleSwitchScreen(ruleSwitchPreviewState(), {}, { _, _ -> }, {}) }
}

@Preview(name = "Rule Switch ReadyStandalone", widthDp = 390, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun RuleSwitchReadyStandalonePreview() {
    OquTurboTheme { RuleSwitchScreen(ruleSwitchPreviewState(), {}, { _, _ -> }, null) }
}

@Preview(name = "Rule Switch ReadyRu", widthDp = 320, heightDp = 640, locale = "ru")
@ScreenshotPreview
@Composable
private fun RuleSwitchReadyRuPreview() {
    OquTurboTheme { RuleSwitchScreen(ruleSwitchPreviewState(), {}, { _, _ -> }, {}) }
}

@Preview(name = "Rule Switch ReadyKk", widthDp = 320, heightDp = 640, locale = "kk")
@ScreenshotPreview
@Composable
private fun RuleSwitchReadyKkPreview() {
    OquTurboTheme { RuleSwitchScreen(ruleSwitchPreviewState(), {}, { _, _ -> }, {}) }
}

@Preview(name = "Rule Switch Loading", widthDp = 320, heightDp = 640, locale = "en")
@ScreenshotPreview
@Composable
private fun RuleSwitchLoadingPreview() {
    OquTurboTheme { RuleSwitchScreen(RuleSwitchUiState(), {}, { _, _ -> }, null) }
}

@Preview(name = "Rule Switch LoadError", widthDp = 320, heightDp = 640, locale = "ru")
@ScreenshotPreview
@Composable
private fun RuleSwitchLoadErrorPreview() {
    OquTurboTheme {
        RuleSwitchScreen(RuleSwitchUiState(isRecordLoading = false, recordLoadFailed = true), {}, { _, _ -> }, null)
    }
}

@Preview(name = "Rule Switch Active3", widthDp = 390, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun RuleSwitchActive3Preview() {
    OquTurboTheme { RuleSwitchScreen(ruleSwitchPreviewState(RuleSwitchPhase.Active, 3), {}, { _, _ -> }, {}) }
}

@Preview(name = "Rule Switch Active4", widthDp = 390, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun RuleSwitchActive4Preview() {
    OquTurboTheme { RuleSwitchScreen(ruleSwitchPreviewState(RuleSwitchPhase.Active, 4), {}, { _, _ -> }, {}) }
}

@Preview(name = "Rule Switch Active5", widthDp = 390, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun RuleSwitchActive5Preview() {
    OquTurboTheme { RuleSwitchScreen(ruleSwitchPreviewState(RuleSwitchPhase.Active, 5), {}, { _, _ -> }, {}) }
}

@Preview(name = "Rule Switch Compacten", widthDp = 320, heightDp = 640, locale = "en")
@ScreenshotPreview
@Composable
private fun RuleSwitchCompactenPreview() {
    OquTurboTheme { RuleSwitchScreen(ruleSwitchPreviewState(RuleSwitchPhase.Active, 5), {}, { _, _ -> }, {}) }
}

@Preview(name = "Rule Switch Compactru", widthDp = 320, heightDp = 640, locale = "ru")
@ScreenshotPreview
@Composable
private fun RuleSwitchCompactruPreview() {
    OquTurboTheme { RuleSwitchScreen(ruleSwitchPreviewState(RuleSwitchPhase.Active, 5), {}, { _, _ -> }, {}) }
}

@Preview(name = "Rule Switch Compactkk", widthDp = 320, heightDp = 640, locale = "kk")
@ScreenshotPreview
@Composable
private fun RuleSwitchCompactkkPreview() {
    OquTurboTheme { RuleSwitchScreen(ruleSwitchPreviewState(RuleSwitchPhase.Active, 5), {}, { _, _ -> }, {}) }
}

@Preview(name = "Rule Switch Correct", widthDp = 320, heightDp = 640, locale = "en")
@ScreenshotPreview
@Composable
private fun RuleSwitchCorrectPreview() {
    OquTurboTheme { RuleSwitchScreen(ruleSwitchPreviewState(RuleSwitchPhase.Correct, 4), {}, { _, _ -> }, {}) }
}

@Preview(name = "Rule Switch PausedRu", widthDp = 320, heightDp = 640, locale = "ru")
@ScreenshotPreview
@Composable
private fun RuleSwitchPausedRuPreview() {
    OquTurboTheme { RuleSwitchScreen(ruleSwitchPreviewState(RuleSwitchPhase.Paused), {}, { _, _ -> }, {}) }
}

@Preview(name = "Rule Switch PausedKk", widthDp = 320, heightDp = 640, locale = "kk")
@ScreenshotPreview
@Composable
private fun RuleSwitchPausedKkPreview() {
    OquTurboTheme {
        val state = ruleSwitchPreviewState(RuleSwitchPhase.Paused)
        RuleSwitchScreen(
            state.copy(game = state.game.copy(returnPhase = RuleSwitchPhase.Correct, score = 1)),
            {},
            { _, _ -> },
            null,
        )
    }
}

@Preview(name = "Rule Switch Wrong", widthDp = 320, heightDp = 640, locale = "ru")
@ScreenshotPreview
@Composable
private fun RuleSwitchWrongPreview() {
    OquTurboTheme {
        RuleSwitchScreen(
            ruleSwitchPreviewState(
                RuleSwitchPhase.Result,
                4,
                RuleSwitchFailure.Wrong,
                RuleSwitchSaveStatus.Saved,
            ),
            {
            },
            { _, _ -> },
            {},
        )
    }
}

@Preview(name = "Rule Switch Timeout", widthDp = 320, heightDp = 640, locale = "kk")
@ScreenshotPreview
@Composable
private fun RuleSwitchTimeoutPreview() {
    OquTurboTheme {
        RuleSwitchScreen(
            ruleSwitchPreviewState(
                RuleSwitchPhase.Result,
                3,
                RuleSwitchFailure.Timeout,
                RuleSwitchSaveStatus.Saved,
            ),
            {
            },
            { _, _ -> },
            null,
        )
    }
}

@Preview(name = "Rule Switch Pending", widthDp = 320, heightDp = 640, locale = "en")
@ScreenshotPreview
@Composable
private fun RuleSwitchPendingPreview() {
    OquTurboTheme {
        RuleSwitchScreen(
            ruleSwitchPreviewState(
                RuleSwitchPhase.Result,
                4,
                RuleSwitchFailure.Wrong,
                RuleSwitchSaveStatus.Pending,
            ),
            {
            },
            { _, _ -> },
            null,
            initiallyShowSummary = true,
        )
    }
}

@Preview(name = "Rule Switch SaveError", widthDp = 320, heightDp = 640, locale = "ru")
@ScreenshotPreview
@Composable
private fun RuleSwitchSaveErrorPreview() {
    OquTurboTheme {
        RuleSwitchScreen(
            ruleSwitchPreviewState(
                RuleSwitchPhase.Result,
                4,
                RuleSwitchFailure.Wrong,
                RuleSwitchSaveStatus.Failed,
            ),
            {
            },
            { _, _ -> },
            null,
            initiallyShowSummary = true,
        )
    }
}

@Preview(name = "Rule Switch NewRecord", widthDp = 320, heightDp = 640, locale = "en")
@ScreenshotPreview
@Composable
private fun RuleSwitchNewRecordPreview() {
    OquTurboTheme {
        RuleSwitchScreen(
            ruleSwitchPreviewState(
                RuleSwitchPhase.Result,
                5,
                RuleSwitchFailure.Wrong,
                RuleSwitchSaveStatus.Saved,
            ).copy(record = 10, isNewRecord = true),
            {
            },
            { _, _ -> },
            null,
            initiallyShowSummary = true,
        )
    }
}

@Preview(name = "Rule Switch dark", widthDp = 320, heightDp = 640, locale = "en")
@ScreenshotPreview
@Composable
private fun RuleSwitchDarkPreview() {
    OquTurboTheme(darkTheme = true) {
        RuleSwitchScreen(ruleSwitchPreviewState(RuleSwitchPhase.Active, 5), {}, { _, _ -> }, {})
    }
}

@Preview(name = "Rule Switch large text", widthDp = 320, heightDp = 640, locale = "ru", fontScale = 1.5f)
@ScreenshotPreview
@Composable
private fun RuleSwitchLargeTextPreview() {
    val state = ruleSwitchPreviewState(RuleSwitchPhase.Active, 5)
    OquTurboTheme {
        RuleSwitchScreen(state.copy(game = state.game.copy(score = 12344), record = 23456), {}, { _, _ -> }, {})
    }
}

@Preview(name = "Rule Switch large result", widthDp = 320, heightDp = 640, locale = "kk", fontScale = 2f)
@ScreenshotPreview
@Composable
private fun RuleSwitchLargeResultPreview() {
    OquTurboTheme {
        RuleSwitchScreen(
            ruleSwitchPreviewState(
                RuleSwitchPhase.Result,
                5,
                RuleSwitchFailure.Wrong,
                RuleSwitchSaveStatus.Saved,
            ).copy(record = 10),
            {},
            { _, _ -> },
            {},
            initiallyShowSummary = true,
        )
    }
}

@Preview(name = "Rule Switch Magnitude en", widthDp = 320, heightDp = 640, locale = "en")
@ScreenshotPreview
@Composable
private fun RuleSwitchMagnitudeenPreview() {
    OquTurboTheme { RuleSwitchScreen(ruleSwitchPreviewState(RuleSwitchPhase.Active, 4), {}, { _, _ -> }, null) }
}

@Preview(name = "Rule Switch Magnitude ru", widthDp = 320, heightDp = 640, locale = "ru")
@ScreenshotPreview
@Composable
private fun RuleSwitchMagnituderuPreview() {
    OquTurboTheme { RuleSwitchScreen(ruleSwitchPreviewState(RuleSwitchPhase.Active, 4), {}, { _, _ -> }, null) }
}

@Preview(name = "Rule Switch Magnitude kk", widthDp = 320, heightDp = 640, locale = "kk")
@ScreenshotPreview
@Composable
private fun RuleSwitchMagnitudekkPreview() {
    OquTurboTheme { RuleSwitchScreen(ruleSwitchPreviewState(RuleSwitchPhase.Active, 4), {}, { _, _ -> }, null) }
}

@Preview(name = "Rule Switch wide", widthDp = 800, heightDp = 390)
@ScreenshotPreview
@Composable
private fun RuleSwitchWidePreview() {
    OquTurboTheme { RuleSwitchScreen(ruleSwitchPreviewState(RuleSwitchPhase.Active, 4), {}, { _, _ -> }, {}) }
}

@Preview(name = "Rule Switch short Russian", widthDp = 800, heightDp = 320, locale = "ru")
@ScreenshotPreview
@Composable
private fun RuleSwitchShortPreview() {
    OquTurboTheme { RuleSwitchScreen(ruleSwitchPreviewState(RuleSwitchPhase.Active, 4), {}, { _, _ -> }, {}) }
}

@Preview(name = "Rule Switch terminal", widthDp = 390, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun RuleSwitchTerminalPreview() {
    OquTurboTheme {
        RuleSwitchScreen(
            ruleSwitchPreviewState(RuleSwitchPhase.Result, 3, RuleSwitchFailure.Wrong, RuleSwitchSaveStatus.Saved),
            {},
            { _, _ -> },
            {},
        )
    }
}
