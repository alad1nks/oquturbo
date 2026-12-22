package com.alad1nks.oquturbo.feature.rotationmatch.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.focus.onFocusChanged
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
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboLayout
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.core.ui.component.AppBackButton
import com.alad1nks.oquturbo.core.ui.component.AppButton
import com.alad1nks.oquturbo.core.ui.component.AppButtonState
import com.alad1nks.oquturbo.core.ui.component.GameExitHandler
import com.alad1nks.oquturbo.core.ui.component.GameFeedback
import com.alad1nks.oquturbo.core.ui.component.GameHeaderActionButton
import com.alad1nks.oquturbo.core.ui.component.GameOutcome
import com.alad1nks.oquturbo.core.ui.component.GameResultAction
import com.alad1nks.oquturbo.core.ui.component.GameResultActions
import com.alad1nks.oquturbo.core.ui.component.GameResultCard
import com.alad1nks.oquturbo.core.ui.component.GameResultSummary
import com.alad1nks.oquturbo.core.ui.component.GameScoreBadge
import com.alad1nks.oquturbo.core.ui.component.GameStage
import com.alad1nks.oquturbo.core.ui.component.GameStagePanel
import com.alad1nks.oquturbo.core.ui.component.appBackground
import com.alad1nks.oquturbo.core.ui.preview.ScreenshotPreview
import com.alad1nks.oquturbo.feature.rotationmatch.model.RotationMatchAnswer
import com.alad1nks.oquturbo.feature.rotationmatch.model.RotationMatchBoard
import com.alad1nks.oquturbo.feature.rotationmatch.model.RotationMatchDifficulty
import com.alad1nks.oquturbo.feature.rotationmatch.model.RotationMatchFailure
import com.alad1nks.oquturbo.feature.rotationmatch.model.RotationMatchPhase
import com.alad1nks.oquturbo.feature.rotationmatch.model.RotationMatchRound
import com.alad1nks.oquturbo.feature.rotationmatch.model.RotationMatchState
import com.alad1nks.oquturbo.resources.AppResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.ceil

internal fun rotationMatchBackAction(
    onBackClick: (() -> Unit)?,
    onAbandon: () -> Unit,
): (() -> Unit)? =
    onBackClick?.let { callback ->
        {
            onAbandon()
            callback()
        }
    }

internal fun RotationMatchDifficulty.resource(): StringResource =
    when (this) {
        RotationMatchDifficulty.Easy -> AppResource.String.rotation_match_difficulty_easy
        RotationMatchDifficulty.Medium -> AppResource.String.rotation_match_difficulty_medium
        RotationMatchDifficulty.Hard -> AppResource.String.rotation_match_difficulty_hard
    }

@Composable
internal fun RotationMatchRoute(
    viewModel: RotationMatchViewModel,
    onBackClick: (() -> Unit)?,
) {
    val state by viewModel.uiState.collectAsState()
    val exit = rotationMatchBackAction(onBackClick, viewModel::abandon)
    GameExitHandler(
        enabled = state.game.phase != RotationMatchPhase.Ready && state.game.phase != RotationMatchPhase.Result,
        onExit = exit,
        paused = state.game.phase == RotationMatchPhase.Paused,
        onPause = if (state.game.phase == RotationMatchPhase.Active) viewModel::pause else null,
        onResume = viewModel::resume,
    )
    RotationMatchScreen(
        state = state,
        onStartClick = viewModel::start,
        onAnswerClick = viewModel::selectAnswer,
        onPauseClick = viewModel::pause,
        onResumeClick = viewModel::resume,
        onBackClick = exit,
    )
}

@Composable
internal fun RotationMatchScreen(
    state: RotationMatchUiState,
    onStartClick: () -> Unit,
    onAnswerClick: (Long, RotationMatchAnswer) -> Unit,
    onBackClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    onPauseClick: () -> Unit = {},
    onResumeClick: () -> Unit = {},
) {
    val game = state.game
    val strings = AppResource.String
    val windowFocused = LocalWindowInfo.current.isWindowFocused
    val held = remember(windowFocused) { mutableSetOf<Key>() }
    val keyboard = remember { FocusRequester() }
    val choices = remember { RotationMatchAnswer.entries.associateWith { FocusRequester() } }
    val lastChoice = remember(game.phase, game.round?.id) { mutableStateOf(RotationMatchAnswer.Match) }
    val shortcuts =
        Modifier.onPreviewKeyEvent { event ->
            val answer =
                when (event.key) {
                    Key.M -> RotationMatchAnswer.Match
                    Key.D -> RotationMatchAnswer.Different
                    else -> return@onPreviewKeyEvent false
                }
            if (event.type == KeyEventType.KeyUp) {
                held.remove(event.key)
                return@onPreviewKeyEvent false
            }
            if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
            // A press begun during feedback or with a modifier cannot answer a later round.
            val fresh = held.add(event.key)
            if (!windowFocused || game.phase != RotationMatchPhase.Active ||
                event.isAltPressed || event.isCtrlPressed || event.isShiftPressed || event.isMetaPressed
            ) {
                return@onPreviewKeyEvent false
            }
            if (fresh) onAnswerClick(requireNotNull(game.round).id, answer)
            true
        }
    BoxWithConstraints(
        modifier.fillMaxSize().appBackground().statusBarsPadding().navigationBarsPadding()
            .then(shortcuts).focusRequester(keyboard).focusTarget(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val compact = maxHeight < 700.dp || LocalDensity.current.fontScale > 1.2f
        val inset = if (maxWidth < 360.dp) OquTurboLayout.compactGameGutter else OquTurboLayout.pageGutter
        val playing = game.phase == RotationMatchPhase.Active || game.phase == RotationMatchPhase.CorrectFeedback
        val landscape = maxWidth >= 560.dp && maxWidth > maxHeight && playing
        LaunchedEffect(game.phase, game.round?.id, landscape, windowFocused) {
            if (game.phase == RotationMatchPhase.Active) {
                choices.getValue(lastChoice.value).requestFocus()
            } else {
                // Keep receiving key releases when an answer disappears.
                keyboard.requestFocus()
            }
        }
        val actions: @Composable () -> Unit = {
            Column(
                Modifier.fillMaxWidth().heightIn(min = 108.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (game.phase == RotationMatchPhase.Active) {
                    val round = requireNotNull(game.round)
                    key(round.id) {
                        RotationMatchAnswer.entries.forEach { answer ->
                            AppButton(
                                stringResource(answer.resource()),
                                { onAnswerClick(round.id, answer) },
                                Modifier.fillMaxWidth().focusRequester(choices.getValue(answer))
                                    .onFocusChanged { if (it.isFocused) lastChoice.value = answer },
                                selected = false,
                            )
                        }
                    }
                } else {
                    Feedback(game)
                }
            }
        }
        if (landscape) {
            LandscapePlay(game, onBackClick, onPauseClick, maxHeight < 320.dp || maxWidth < 720.dp, actions)
            return@BoxWithConstraints
        }
        val viewport = maxHeight
        key(if (playing) RotationMatchPhase.Active else game.phase) {
            Column(
                Modifier.widthIn(max = OquTurboLayout.playMaxWidth).fillMaxWidth()
                    .verticalScroll(rememberScrollState()).heightIn(min = viewport)
                    .padding(horizontal = inset, vertical = if (compact) 8.dp else 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 16.dp),
            ) {
                val gap = Modifier.weight(1f)
                if (game.phase != RotationMatchPhase.Result) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (onBackClick != null) {
                            AppBackButton(onBackClick, contentDescription = stringResource(strings.rotation_match_back))
                        }
                        Text(
                            if (playing) {
                                stringResource(requireNotNull(game.round).difficulty.resource())
                            } else {
                                stringResource(strings.rotation_match_practice)
                            },
                            Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelLarge,
                        )
                        if (playing) {
                            if (game.phase == RotationMatchPhase.Active) {
                                GameHeaderActionButton(
                                    Icons.Default.Pause,
                                    onPauseClick,
                                    contentDescription = stringResource(strings.rotation_match_pause),
                                )
                            } else {
                                Spacer(Modifier.size(OquTurboLayout.headerActionSize))
                            }
                        }
                    }
                }
                when (game.phase) {
                    RotationMatchPhase.Ready -> {
                        Title(stringResource(strings.rotation_match_title))
                        Text(
                            if (state.isRecordLoading) {
                                stringResource(strings.rotation_match_loading_record)
                            } else {
                                stringResource(strings.rotation_match_record_value, state.record)
                            },
                        )
                        Spacer(gap)
                        Title(stringResource(strings.rotation_match_question))
                        PatternPair(exampleRound)
                        Text(stringResource(strings.rotation_match_example), textAlign = TextAlign.Center)
                        Spacer(gap)
                        if (onBackClick != null) {
                            Text(
                                stringResource(strings.rotation_match_plan),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                        AppButton(
                            stringResource(strings.rotation_match_start),
                            onStartClick,
                            Modifier.fillMaxWidth(),
                            if (state.isRecordLoading) AppButtonState.Disabled else AppButtonState.Default,
                        )
                        if (onBackClick != null) {
                            AppButton(
                                stringResource(strings.rotation_match_back_to_games),
                                onBackClick,
                                Modifier.fillMaxWidth(),
                                selected = false,
                            )
                        }
                    }
                    RotationMatchPhase.Active, RotationMatchPhase.CorrectFeedback -> {
                        val round = requireNotNull(game.round)
                        Metrics(game.score, round)
                        Spacer(gap)
                        if (viewport >= 520.dp && LocalDensity.current.fontScale < 1.8f) {
                            Title(stringResource(strings.rotation_match_question))
                        }
                        PatternPair(round, if (compact) 280.dp else 348.dp)
                        if (!compact) {
                            Text(
                                stringResource(strings.rotation_match_mirror_rule),
                                textAlign = TextAlign.Center,
                            )
                        }
                        Spacer(gap)
                        actions()
                    }
                    RotationMatchPhase.Paused -> {
                        Spacer(gap)
                        PausedContent(onResumeClick)
                        Spacer(gap)
                    }
                    RotationMatchPhase.Result -> ResultContent(state, onStartClick, onBackClick)
                }
            }
        }
    }
}

@Composable
private fun LandscapePlay(
    game: RotationMatchState,
    onBackClick: (() -> Unit)?,
    onPauseClick: () -> Unit,
    inlineMetrics: Boolean,
    actions: @Composable () -> Unit,
) {
    val round = requireNotNull(game.round)
    val strings = AppResource.String
    Column(
        Modifier.widthIn(max = 1120.dp).fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBackClick != null) {
                AppBackButton(onBackClick, contentDescription = stringResource(strings.rotation_match_back))
            }
            Text(
                stringResource(round.difficulty.resource()),
                Modifier.weight(1f),
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
            )
            Box(Modifier.weight(3f)) { Metrics(game.score, round, inlineMetrics) }
            if (game.phase == RotationMatchPhase.Active) {
                GameHeaderActionButton(
                    Icons.Default.Pause,
                    onPauseClick,
                    contentDescription = stringResource(strings.rotation_match_pause),
                )
            } else {
                Spacer(Modifier.size(OquTurboLayout.headerActionSize))
            }
        }
        Row(
            Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BoxWithConstraints(Modifier.weight(1.5f), contentAlignment = Alignment.Center) {
                PatternPair(round, minOf(612.dp, maxHeight * 2 + 12.dp))
            }
            Box(Modifier.weight(1f).verticalScroll(rememberScrollState())) { actions() }
        }
    }
}

@Composable
private fun Title(label: String) {
    Text(
        label,
        Modifier.semantics { heading() },
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
    )
}

@Composable
private fun Metrics(score: Int, round: RotationMatchRound, inlineMetrics: Boolean = false) {
    val seconds = ceil(round.remainingTimeMillis / 1000.0).toInt()
    val urgent = seconds <= 2
    val timerDescription = stringResource(AppResource.String.rotation_match_timer_accessibility, seconds)
    val scoreLabel = stringResource(AppResource.String.rotation_match_score)
    val timeLabel =
        stringResource(
            if (urgent) AppResource.String.rotation_match_hurry else AppResource.String.rotation_match_time_left,
        )
    val clock = "00:" + seconds.toString().padStart(2, '0')
    val timer = Modifier.semantics { contentDescription = timerDescription }
    if (inlineMetrics) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(AppResource.String.rotation_match_score_value, score),
                Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelLarge,
            )
            Text(
                clock,
                timer,
                color = if (urgent) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleMedium,
            )
        }
        return
    }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        // Reserve all five timer glyphs and both badge insets, even before urgency starts.
        val badgeWidth = (maxWidth - 12.dp) / 2
        if (badgeWidth < 24.dp + 76.dp * LocalDensity.current.fontScale) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GameScoreBadge(scoreLabel, score.toString(), Modifier.fillMaxWidth())
                GameScoreBadge(timeLabel, clock, timer.fillMaxWidth(), urgent = urgent)
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GameScoreBadge(scoreLabel, score.toString(), Modifier.weight(1f))
                GameScoreBadge(timeLabel, clock, timer.weight(1f), urgent = urgent)
            }
        }
    }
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
            stringResource(AppResource.String.rotation_match_paused_title),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Text(
            stringResource(AppResource.String.rotation_match_paused_message),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        AppButton(stringResource(AppResource.String.rotation_match_resume), onResumeClick, Modifier.fillMaxWidth())
    }
}

@Composable
private fun PatternPair(round: RotationMatchRound, maxWidth: Dp = 348.dp) {
    Row(
        modifier = Modifier.widthIn(max = maxWidth).fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        PatternPanel(
            label = stringResource(AppResource.String.rotation_match_reference),
            board = round.reference,
            modifier = Modifier.weight(1f),
        )
        PatternPanel(
            label = stringResource(AppResource.String.rotation_match_candidate),
            board = round.candidate,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun PatternPanel(
    label: String,
    board: RotationMatchBoard,
    modifier: Modifier = Modifier,
) {
    val boardDescription =
        stringResource(
            AppResource.String.rotation_match_board_accessibility,
            label,
            board.size,
        )
    Surface(
        modifier =
            modifier.aspectRatio(1f).semantics {
                contentDescription = boardDescription
            },
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            Modifier.fillMaxSize().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            repeat(board.size) { row ->
                Row(
                    Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    repeat(board.size) { column ->
                        val index = row * board.size + column
                        val isFilled = index in board.filledCells
                        PatternCell(
                            description =
                                stringResource(
                                    AppResource.String.rotation_match_cell_accessibility,
                                    label,
                                    row + 1,
                                    column + 1,
                                    stringResource(
                                        if (isFilled) {
                                            AppResource.String.rotation_match_filled
                                        } else {
                                            AppResource.String.rotation_match_empty
                                        },
                                    ),
                                ),
                            filled = isFilled,
                            modifier = Modifier.weight(1f).fillMaxSize(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PatternCell(
    description: String,
    filled: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.semantics { contentDescription = description },
        shape = RoundedCornerShape(6.dp),
        color =
            if (filled) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            },
    ) {}
}

private fun RotationMatchAnswer.resource(): StringResource =
    when (this) {
        RotationMatchAnswer.Match -> AppResource.String.rotation_match_match
        RotationMatchAnswer.Different -> AppResource.String.rotation_match_different
    }

internal fun RotationMatchRound.explanation(): StringResource =
    when {
        correctAnswer == RotationMatchAnswer.Different -> AppResource.String.rotation_match_result_different_explanation
        reference.rotateClockwise() == candidate -> AppResource.String.rotation_match_right
        reference.rotateClockwise(2) == candidate -> AppResource.String.rotation_match_half
        reference.rotateClockwise(3) == candidate -> AppResource.String.rotation_match_left
        else -> AppResource.String.rotation_match_result_match_explanation
    }

@Composable
private fun Feedback(game: RotationMatchState) {
    val round = requireNotNull(game.round)
    val strings = AppResource.String
    val correct = stringResource(round.correctAnswer.resource())
    val explanation = stringResource(round.explanation())
    val chosen =
        game.selectedAnswer?.let {
            stringResource(
                strings.rotation_match_answer_accessibility,
                stringResource(strings.rotation_match_your_answer),
                stringResource(it.resource()),
            )
        }
    val solution =
        stringResource(
            strings.rotation_match_answer_accessibility,
            stringResource(strings.rotation_match_correct_answer),
            correct,
        )
    GameFeedback(
        outcome =
            when (game.failure) {
                RotationMatchFailure.Timeout -> GameOutcome.Timeout
                RotationMatchFailure.Wrong -> GameOutcome.Wrong
                null -> GameOutcome.Correct
            },
        detail = listOfNotNull(chosen, solution.takeIf { game.failure != null }, explanation).joinToString("\n"),
    )
}

@Composable
private fun ResultContent(
    state: RotationMatchUiState,
    onReplayClick: () -> Unit,
    onBackClick: (() -> Unit)?,
) {
    val game = state.game
    val round = game.round ?: return
    val duration = state.completedDurationMillis ?: return
    val strings = AppResource.String
    Title(stringResource(strings.rotation_match_complete))
    Text(stringResource(round.difficulty.resource()))
    PatternPair(round)
    Feedback(game)
    GameResultCard(
        GameResultSummary(
            outcome =
                stringResource(
                    if (state.isNewRecord) strings.rotation_match_new_record else strings.rotation_match_title,
                ),
            score = stringResource(strings.rotation_match_score_value, game.score),
            correctCount = stringResource(strings.rotation_match_count, game.correctAnswers),
            duration = rotationMatchDurationText(duration),
            earnedXp = if (state.isSaved) stringResource(strings.rotation_match_xp, game.correctAnswers) else null,
            personalBest =
                stringResource(
                    strings.rotation_match_record_value,
                    if (state.isSaved) state.record else state.previousRecord,
                ),
        ),
    )
    GameResultActions(
        primary = GameResultAction(stringResource(strings.rotation_match_play_again), onReplayClick),
        secondary = onBackClick?.let { GameResultAction(stringResource(strings.rotation_match_back_to_games), it) },
    )
}

@Composable
private fun rotationMatchDurationText(durationMillis: Long): String =
    when (val parts = rotationMatchDurationDisplayParts(durationMillis)) {
        RotationMatchDurationDisplayParts.LessThanOneSecond ->
            stringResource(AppResource.String.rotation_match_duration_less_than_one_second)
        is RotationMatchDurationDisplayParts.Seconds ->
            pluralStringResource(
                AppResource.Plural.rotation_match_duration_seconds,
                parts.seconds.pluralQuantity(),
                parts.seconds,
            )
        is RotationMatchDurationDisplayParts.MinutesSeconds -> {
            val minutes =
                pluralStringResource(
                    AppResource.Plural.rotation_match_duration_minutes,
                    parts.minutes.pluralQuantity(),
                    parts.minutes,
                )
            val seconds = parts.seconds ?: return minutes
            stringResource(
                AppResource.String.rotation_match_duration_minutes_seconds,
                minutes,
                pluralStringResource(
                    AppResource.Plural.rotation_match_duration_seconds,
                    seconds.pluralQuantity(),
                    seconds,
                ),
            )
        }
    }

internal sealed interface RotationMatchDurationDisplayParts {
    data object LessThanOneSecond : RotationMatchDurationDisplayParts

    data class Seconds(val seconds: Long) : RotationMatchDurationDisplayParts

    data class MinutesSeconds(
        val minutes: Long,
        val seconds: Long?,
    ) : RotationMatchDurationDisplayParts
}

internal fun rotationMatchDurationDisplayParts(durationMillis: Long): RotationMatchDurationDisplayParts {
    val seconds = durationMillis.coerceAtLeast(0) / 1_000
    if (seconds == 0L) return RotationMatchDurationDisplayParts.LessThanOneSecond
    if (seconds < 60L) return RotationMatchDurationDisplayParts.Seconds(seconds)
    return RotationMatchDurationDisplayParts.MinutesSeconds(
        minutes = seconds / 60,
        seconds = (seconds % 60).takeIf { it > 0 },
    )
}

private fun Long.pluralQuantity(): Int = coerceAtMost(Int.MAX_VALUE.toLong()).toInt()

private val exampleReference = RotationMatchBoard(3, setOf(0, 1, 2, 3))
private val exampleRound =
    RotationMatchRound(
        reference = exampleReference,
        candidate = exampleReference.rotateClockwise(),
        correctAnswer = RotationMatchAnswer.Match,
        difficulty = RotationMatchDifficulty.Easy,
        totalTimeMillis = 10_000,
        remainingTimeMillis = 7_200,
    )

private fun previewState(
    phase: RotationMatchPhase,
    difficulty: RotationMatchDifficulty = RotationMatchDifficulty.Easy,
    failure: RotationMatchFailure? = null,
    answer: RotationMatchAnswer? = null,
    score: Int = 0,
    isNewRecord: Boolean = false,
    loading: Boolean = false,
    durationMillis: Long? = null,
): RotationMatchUiState {
    val size =
        when (difficulty) {
            RotationMatchDifficulty.Easy -> 3
            RotationMatchDifficulty.Medium -> 4
            RotationMatchDifficulty.Hard -> 5
        }
    val filled =
        when (difficulty) {
            RotationMatchDifficulty.Easy -> setOf(0, 1, 2, 3)
            RotationMatchDifficulty.Medium -> setOf(1, 5, 6, 7, 9, 10)
            RotationMatchDifficulty.Hard -> setOf(1, 6, 7, 8, 11, 12, 16, 21)
        }
    val reference = RotationMatchBoard(size, filled)
    val correct =
        if (failure == RotationMatchFailure.Wrong) {
            RotationMatchAnswer.Different
        } else {
            RotationMatchAnswer.Match
        }
    val candidate =
        if (correct == RotationMatchAnswer.Match) {
            reference.rotateClockwise(if (difficulty == RotationMatchDifficulty.Medium) 3 else 1)
        } else {
            reference.mirrorHorizontally().rotateClockwise()
        }
    val total =
        when (difficulty) {
            RotationMatchDifficulty.Easy -> 10_000L
            RotationMatchDifficulty.Medium -> 8_000L
            RotationMatchDifficulty.Hard -> 6_000L
        }
    return RotationMatchUiState(
        game =
            RotationMatchState(
                phase = phase,
                score = score,
                correctAnswers = score,
                round =
                    RotationMatchRound(
                        reference,
                        candidate,
                        correct,
                        difficulty,
                        total,
                        if (failure == RotationMatchFailure.Timeout) {
                            0
                        } else if (difficulty == RotationMatchDifficulty.Medium) {
                            2_000
                        } else {
                            total / 2
                        },
                    ),
                selectedAnswer = answer,
                failure = failure,
            ),
        record = if (isNewRecord) score else maxOf(7, score),
        previousRecord = if (isNewRecord) 4 else maxOf(7, score),
        isSaved = phase == RotationMatchPhase.Result,
        isRecordLoading = loading,
        isNewRecord = isNewRecord,
        completedDurationMillis = durationMillis,
    )
}

@Preview(name = "Rotation Match — loading standalone", widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun RotationMatchLoadingStandalonePreview() {
    OquTurboTheme { RotationMatchScreen(RotationMatchUiState(), {}, { _, _ -> }, null) }
}

@Preview(name = "Rotation Match — ready English hub", widthDp = 390, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun RotationMatchReadyEnglishHubPreview() {
    OquTurboTheme {
        RotationMatchScreen(
            RotationMatchUiState(record = 7, isRecordLoading = false),
            {},
            { _, _ -> },
            {},
        )
    }
}

@Preview(name = "Rotation Match — ready Russian hub", widthDp = 390, heightDp = 900, locale = "ru")
@ScreenshotPreview
@Composable
private fun RotationMatchReadyRussianHubPreview() {
    OquTurboTheme {
        RotationMatchScreen(
            RotationMatchUiState(record = 7, isRecordLoading = false),
            {},
            { _, _ -> },
            {},
        )
    }
}

@Preview(name = "Rotation Match — active Easy", widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun RotationMatchActiveEasyPreview() {
    OquTurboTheme { RotationMatchScreen(previewState(RotationMatchPhase.Active), {}, { _, _ -> }, null) }
}

@Preview(name = "Rotation Match — active Medium", widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun RotationMatchActiveMediumPreview() {
    OquTurboTheme {
        RotationMatchScreen(
            previewState(RotationMatchPhase.Active, RotationMatchDifficulty.Medium, score = 6),
            {},
            { _, _ -> },
            null,
        )
    }
}

@Preview(name = "Rotation Match — active Hard", widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun RotationMatchActiveHardPreview() {
    OquTurboTheme {
        RotationMatchScreen(
            previewState(RotationMatchPhase.Active, RotationMatchDifficulty.Hard, score = 11),
            {},
            { _, _ -> },
            null,
        )
    }
}

@Preview(name = "Rotation Match — correct feedback", widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun RotationMatchCorrectFeedbackPreview() {
    OquTurboTheme {
        RotationMatchScreen(
            previewState(RotationMatchPhase.CorrectFeedback, answer = RotationMatchAnswer.Match, score = 3),
            {},
            { _, _ -> },
            null,
        )
    }
}

@Preview(name = "Rotation Match — wrong", widthDp = 390, heightDp = 1100)
@ScreenshotPreview
@Composable
private fun RotationMatchWrongPreview() {
    OquTurboTheme {
        RotationMatchScreen(
            previewState(
                RotationMatchPhase.Result,
                failure = RotationMatchFailure.Wrong,
                answer = RotationMatchAnswer.Match,
                score = 3,
                durationMillis = 12_300,
            ),
            {},
            { _, _ -> },
            {},
        )
    }
}

@Preview(name = "Rotation Match — result viewport", widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun RotationMatchResultViewportPreview() {
    OquTurboTheme {
        RotationMatchScreen(
            previewState(
                RotationMatchPhase.Result,
                failure = RotationMatchFailure.Wrong,
                answer = RotationMatchAnswer.Match,
                score = 3,
                durationMillis = 12_300,
            ),
            {},
            { _, _ -> },
            {},
        )
    }
}

@Preview(name = "Rotation Match — timeout", widthDp = 390, heightDp = 1100)
@ScreenshotPreview
@Composable
private fun RotationMatchTimeoutPreview() {
    OquTurboTheme {
        RotationMatchScreen(
            previewState(
                RotationMatchPhase.Result,
                difficulty = RotationMatchDifficulty.Medium,
                failure = RotationMatchFailure.Timeout,
                score = 7,
                durationMillis = 65_300,
            ),
            {},
            { _, _ -> },
            null,
        )
    }
}

@Preview(name = "Rotation Match — new record", widthDp = 390, heightDp = 1160)
@ScreenshotPreview
@Composable
private fun RotationMatchNewRecordPreview() {
    OquTurboTheme {
        RotationMatchScreen(
            previewState(
                RotationMatchPhase.Result,
                failure = RotationMatchFailure.Wrong,
                answer = RotationMatchAnswer.Match,
                difficulty = RotationMatchDifficulty.Medium,
                score = 8,
                isNewRecord = true,
                durationMillis = 125_000,
            ),
            {},
            { _, _ -> },
            null,
        )
    }
}

@Preview(name = "Rotation Match — hard active compact Kazakh", widthDp = 320, heightDp = 844, locale = "kk")
@ScreenshotPreview
@Composable
private fun RotationMatchHardActiveCompactKazakhPreview() {
    OquTurboTheme {
        RotationMatchScreen(
            previewState(RotationMatchPhase.Active, RotationMatchDifficulty.Hard, score = 11),
            {},
            { _, _ -> },
            null,
        )
    }
}

@Preview(name = "Rotation Match — long result compact Kazakh", widthDp = 320, heightDp = 1300, locale = "kk")
@ScreenshotPreview
@Composable
private fun RotationMatchLongResultCompactKazakhPreview() {
    OquTurboTheme {
        RotationMatchScreen(
            previewState(
                RotationMatchPhase.Result,
                RotationMatchDifficulty.Hard,
                RotationMatchFailure.Wrong,
                RotationMatchAnswer.Match,
                score = 12,
                durationMillis = 725_300,
            ),
            {},
            { _, _ -> },
            {},
        )
    }
}

@Preview(name = "Rotation Match — result Russian", widthDp = 390, heightDp = 1200, locale = "ru")
@ScreenshotPreview
@Composable
private fun RotationMatchResultRussianPreview() {
    OquTurboTheme {
        RotationMatchScreen(
            previewState(
                RotationMatchPhase.Result,
                failure = RotationMatchFailure.Timeout,
                difficulty = RotationMatchDifficulty.Medium,
                score = 5,
                durationMillis = 62_000,
            ),
            {},
            { _, _ -> },
            {},
        )
    }
}

@Preview(name = "Rotation Match — ActiveCompactEnglishHub", widthDp = 320, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun RotationMatchActiveCompactEnglishHubPreview() {
    OquTurboTheme {
        RotationMatchScreen(
            previewState(RotationMatchPhase.Active, RotationMatchDifficulty.Hard, score = 11),
            {},
            { _, _ -> },
            {},
        )
    }
}

@Preview(name = "Rotation Match — ActiveCompactRussianHub", widthDp = 320, heightDp = 844, locale = "ru")
@ScreenshotPreview
@Composable
private fun RotationMatchActiveCompactRussianHubPreview() {
    OquTurboTheme {
        RotationMatchScreen(
            previewState(RotationMatchPhase.Active, RotationMatchDifficulty.Hard, score = 11),
            {},
            { _, _ -> },
            {},
        )
    }
}

@Preview(name = "Rotation Match — PausedEnglishHub", widthDp = 390, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun RotationMatchPausedEnglishHubPreview() {
    OquTurboTheme {
        RotationMatchScreen(
            previewState(RotationMatchPhase.Paused, RotationMatchDifficulty.Hard, score = 11),
            {},
            { _, _ -> },
            {},
        )
    }
}

@Preview(name = "Rotation Match — PausedCompactEnglishStandalone", widthDp = 320, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun RotationMatchPausedCompactEnglishStandalonePreview() {
    OquTurboTheme {
        RotationMatchScreen(
            previewState(RotationMatchPhase.Paused, RotationMatchDifficulty.Hard, score = 11),
            {},
            { _, _ -> },
            null,
        )
    }
}

@Preview(name = "Rotation Match — PausedCompactRussianHub", widthDp = 320, heightDp = 844, locale = "ru")
@ScreenshotPreview
@Composable
private fun RotationMatchPausedCompactRussianHubPreview() {
    OquTurboTheme {
        RotationMatchScreen(
            previewState(RotationMatchPhase.Paused, RotationMatchDifficulty.Hard, score = 11),
            {},
            { _, _ -> },
            {},
        )
    }
}

@Preview(name = "Rotation Match — PausedCompactKazakhStandalone", widthDp = 320, heightDp = 844, locale = "kk")
@ScreenshotPreview
@Composable
private fun RotationMatchPausedCompactKazakhStandalonePreview() {
    OquTurboTheme {
        RotationMatchScreen(
            previewState(RotationMatchPhase.Paused, RotationMatchDifficulty.Hard, score = 11),
            {},
            { _, _ -> },
            null,
        )
    }
}

@Preview(name = "Rotation Match dark wide", widthDp = 844, heightDp = 480, locale = "en")
@ScreenshotPreview
@Composable
private fun RotationMatchWidePreview() {
    OquTurboTheme(darkTheme = true) {
        RotationMatchScreen(previewState(RotationMatchPhase.Active, RotationMatchDifficulty.Medium, score = 6), {
        }, { _, _ -> }, {})
    }
}

@Preview(name = "Rotation Match large", widthDp = 320, heightDp = 640, locale = "kk", fontScale = 1.5f)
@ScreenshotPreview
@Composable
private fun RotationMatchLargePreview() {
    OquTurboTheme {
        RotationMatchScreen(previewState(RotationMatchPhase.Active, RotationMatchDifficulty.Hard, score = 12), {
        }, { _, _ -> }, {})
    }
}

@Preview(name = "Rotation Match enlarged timer", widthDp = 320, heightDp = 720, locale = "en", fontScale = 2f)
@ScreenshotPreview
@Composable
private fun RotationMatchEnlargedTimerPreview() {
    OquTurboTheme {
        RotationMatchScreen(
            previewState(RotationMatchPhase.Active, RotationMatchDifficulty.Medium, score = 6),
            {},
            { _, _ -> },
            {},
        )
    }
}

@Preview(name = "Rotation Match short Russian", widthDp = 800, heightDp = 320, locale = "ru", fontScale = 2f)
@ScreenshotPreview
@Composable
private fun RotationMatchShortPreview() {
    OquTurboTheme {
        RotationMatchScreen(
            previewState(RotationMatchPhase.Active, RotationMatchDifficulty.Medium, score = 6),
            {},
            { _, _ -> },
            {},
        )
    }
}
