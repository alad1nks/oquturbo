@file:Suppress("ktlint:standard:max-line-length")

package com.alad1nks.oquturbo.feature.wordflow.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboLayout
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.core.ui.component.AppBackButton
import com.alad1nks.oquturbo.core.ui.component.AppButton
import com.alad1nks.oquturbo.core.ui.component.AppButtonState
import com.alad1nks.oquturbo.core.ui.component.GameExitHandler
import com.alad1nks.oquturbo.core.ui.component.GameFeedback
import com.alad1nks.oquturbo.core.ui.component.GameHeader
import com.alad1nks.oquturbo.core.ui.component.GameHeaderActionButton
import com.alad1nks.oquturbo.core.ui.component.GameOutcome
import com.alad1nks.oquturbo.core.ui.component.GameResultCard
import com.alad1nks.oquturbo.core.ui.component.GameStage
import com.alad1nks.oquturbo.core.ui.component.GameStagePanel
import com.alad1nks.oquturbo.core.ui.component.appBackground
import com.alad1nks.oquturbo.core.ui.preview.ScreenshotPreview
import com.alad1nks.oquturbo.feature.wordflow.model.WordFlowFailure
import com.alad1nks.oquturbo.feature.wordflow.model.WordFlowPhase
import com.alad1nks.oquturbo.feature.wordflow.model.WordFlowPrompt
import com.alad1nks.oquturbo.feature.wordflow.model.WordFlowRound
import com.alad1nks.oquturbo.feature.wordflow.model.WordFlowState
import com.alad1nks.oquturbo.feature.wordflow.model.WordFlowTier
import com.alad1nks.oquturbo.resources.AppResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.ceil

internal fun wordFlowBackAction(
    onBackClick: (() -> Unit)?,
    onAbandon: () -> Unit,
): (() -> Unit)? =
    onBackClick?.let { callback ->
        {
            onAbandon()
            callback()
        }
    }

internal fun WordFlowState.difficultyResource(): StringResource? =
    when (tier) {
        WordFlowTier.Easy -> AppResource.String.word_flow_difficulty_easy
        WordFlowTier.Medium -> AppResource.String.word_flow_difficulty_medium
        WordFlowTier.Hard -> AppResource.String.word_flow_difficulty_hard
        null -> null
    }

@Composable
internal fun WordFlowRoute(
    viewModel: WordFlowViewModel,
    onBackClick: (() -> Unit)?,
) {
    val state by viewModel.uiState.collectAsState()
    val exit = wordFlowBackAction(onBackClick, viewModel::abandon)
    GameExitHandler(
        enabled = state.game.phase != WordFlowPhase.Ready && state.game.phase != WordFlowPhase.Result,
        onExit = exit,
        paused = state.game.phase == WordFlowPhase.Paused,
        onPause = if (state.game.phase == WordFlowPhase.Active) viewModel::pause else null,
        onResume = viewModel::resume,
    )
    WordFlowScreen(
        state = state,
        onStartClick = viewModel::start,
        onChoiceClick = viewModel.answerCallback(),
        onPauseClick = viewModel::pause,
        onResumeClick = viewModel::resume,
        onBackClick = exit,
    )
}

@Composable
internal fun WordFlowScreen(
    state: WordFlowUiState,
    onStartClick: () -> Unit,
    onChoiceClick: (String) -> Unit,
    onBackClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    onPauseClick: () -> Unit = {},
    onResumeClick: () -> Unit = {},
) {
    val game = state.game
    BoxWithConstraints(
        modifier.fillMaxSize().appBackground().statusBarsPadding().navigationBarsPadding(),
    ) {
        if (game.phase == WordFlowPhase.Active || game.phase == WordFlowPhase.CorrectFeedback) {
            TimedRound(
                state,
                onChoiceClick,
                onBackClick,
                onPauseClick,
                wide = maxWidth >= 720.dp && maxWidth > maxHeight,
                compact = maxWidth < 360.dp || maxHeight < 480.dp,
                availableHeight = maxHeight,
                modifier = Modifier.align(Alignment.TopCenter),
            )
            return@BoxWithConstraints
        }
        val scroll = key(game.phase) { rememberScrollState() }
        val short = maxHeight < 480.dp * LocalDensity.current.fontScale
        Column(
            Modifier.align(Alignment.TopCenter).widthIn(max = OquTurboLayout.playMaxWidth).fillMaxWidth()
                .then(if (short) Modifier.verticalScroll(scroll) else Modifier)
                .padding(horizontal = OquTurboLayout.pageGutter),
        ) {
            GameHeader(
                scoreLabel = stringResource(AppResource.String.word_flow_score),
                score = game.score.toString(),
                recordLabel = stringResource(AppResource.String.word_flow_record),
                record =
                    if (state.isRecordLoading) {
                        stringResource(
                            AppResource.String.word_flow_loading_record,
                        )
                    } else {
                        state.record.toString()
                    },
                leadingContent =
                    onBackClick?.let { callback ->
                        {
                            AppBackButton(
                                onClick = callback,
                                contentDescription = stringResource(AppResource.String.word_flow_back),
                            )
                        }
                    },
                modifier = Modifier.padding(vertical = 12.dp),
            )
            Column(
                modifier =
                    Modifier.fillMaxWidth()
                        .then(if (short) Modifier else Modifier.verticalScroll(scroll))
                        .padding(bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when (game.phase) {
                    WordFlowPhase.Ready -> ReadyContent(state, onStartClick)
                    WordFlowPhase.Paused -> PausedContent(onResumeClick)
                    WordFlowPhase.Active, WordFlowPhase.CorrectFeedback -> Unit
                    WordFlowPhase.Result -> ResultContent(state, onStartClick, onChoiceClick, onBackClick)
                }
            }
        }
    }
}

@Composable
private fun TimedRound(
    state: WordFlowUiState,
    onChoiceClick: (String) -> Unit,
    onBackClick: (() -> Unit)?,
    onPauseClick: () -> Unit,
    wide: Boolean,
    compact: Boolean,
    availableHeight: Dp,
    modifier: Modifier,
) {
    val game = state.game
    val round = game.round ?: return
    val sentence = round.prompt.sentenceWithBlank(stringResource(AppResource.String.word_flow_blank))
    val scroll = key(round.prompt.id) { rememberScrollState() }
    // A release can be lost when leaving timed play or switching windows.
    // Keep presses across correct feedback, but never carry them into a replay.
    val held = remember(LocalWindowInfo.current.isWindowFocused) { mutableSetOf<Key>() }
    val shortcuts =
        Modifier.onPreviewKeyEvent { event ->
            val index =
                when (event.key) {
                    Key.One, Key.NumPad1 -> 0
                    Key.Two, Key.NumPad2 -> 1
                    Key.Three, Key.NumPad3 -> 2
                    else -> return@onPreviewKeyEvent false
                }
            if (event.type == KeyEventType.KeyUp) {
                held.remove(event.key)
                return@onPreviewKeyEvent false
            }
            // Repeats from an ignored press must not become answers when the guard changes.
            val firstPress = held.add(event.key)
            if (game.phase != WordFlowPhase.Active || event.isCtrlPressed || event.isAltPressed || event.isMetaPressed || event.isShiftPressed) {
                return@onPreviewKeyEvent false
            }
            if (firstPress) round.choices.getOrNull(index)?.let(onChoiceClick)
            true
        }
    val focus = remember { FocusRequester() }
    LaunchedEffect(game.phase, round.prompt.id) { focus.requestFocus() }
    // Keep a single composition for the answers when a window rotates or resizes.
    // Measure controls first so wrapped prompts can use all remaining space.
    Layout(
        modifier =
            modifier.then(shortcuts).widthIn(max = if (wide) 1120.dp else OquTurboLayout.playMaxWidth)
                .fillMaxWidth().verticalScroll(scroll).padding(horizontal = OquTurboLayout.pageGutter),
        content = {
            TimedHeader(game, round, wide, onBackClick, onPauseClick, focus)
            SentenceCard(
                sentence = sentence,
                accessibilityDescription =
                    stringResource(
                        AppResource.String.word_flow_sentence_accessibility,
                        sentence,
                    ),
                compact = compact,
            )
            ChoiceList(state, onChoiceClick, focus)
        },
    ) { children, constraints ->
        val width = constraints.maxWidth
        val gap = 12.dp.roundToPx()
        val inset = if (wide) 8.dp.roundToPx() else 20.dp.roundToPx()
        val header = children[0].measure(Constraints.fixedWidth(width))
        val answersWidth = if (wide) (width * 0.4f).toInt() else width
        val answers = children[2].measure(Constraints.fixedWidth(answersWidth))
        val top = inset + header.height + gap
        val reserved = availableHeight.roundToPx() - top - inset
        val promptWidth = if (wide) width - answersWidth - gap else width
        val promptHeight = if (wide) maxOf(reserved, answers.height) else reserved - answers.height - gap
        val prompt =
            children[1].measure(
                Constraints.fixedWidth(promptWidth).copy(minHeight = promptHeight.coerceAtLeast(0)),
            )
        val y = if (wide) top + (prompt.height - answers.height) / 2 else top + prompt.height + gap
        layout(width, maxOf(top + prompt.height, y + answers.height) + inset) {
            header.placeRelative(0, inset)
            prompt.placeRelative(0, top)
            answers.placeRelative(width - answersWidth, y)
        }
    }
}

@Composable
private fun TimedHeader(
    game: WordFlowState,
    round: WordFlowRound,
    wide: Boolean,
    onBackClick: (() -> Unit)?,
    onPauseClick: () -> Unit,
    focus: FocusRequester,
) {
    val seconds = ceil(round.remainingTimeMillis / 1000.0).toInt()
    val description = stringResource(AppResource.String.word_flow_timer_accessibility, seconds)
    val metrics: @Composable () -> Unit = {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(AppResource.String.word_flow_score), style = MaterialTheme.typography.bodyLarge)
            Text(game.score.toString(), style = MaterialTheme.typography.labelLarge)
            Text(
                stringResource(AppResource.String.word_flow_seconds, seconds),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
    Column {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBackClick != null) {
                AppBackButton(
                    onClick = onBackClick,
                    contentDescription = stringResource(AppResource.String.word_flow_back),
                )
            }
            Text(
                stringResource(AppResource.String.word_flow_title),
                Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
            )
            if (wide) metrics()
            if (game.phase == WordFlowPhase.Active) {
                GameHeaderActionButton(Icons.Default.Pause, onPauseClick)
            } else {
                Box(
                    Modifier.size(OquTurboLayout.headerActionSize).focusRequester(focus).focusable().semantics {
                        liveRegion = LiveRegionMode.Polite
                    },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Default.Check,
                        stringResource(AppResource.String.word_flow_correct),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
        if (!wide) metrics()
        LinearProgressIndicator(
            progress = { round.remainingTimeMillis.toFloat() / round.totalTimeMillis },
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = description },
        )
    }
}

@Composable
private fun ReadyContent(state: WordFlowUiState, onStartClick: () -> Unit) {
    GameStagePanel(
        stage = GameStage.Ready,
        modifier = Modifier.widthIn(max = OquTurboLayout.playMaxWidth).fillMaxWidth(),
    ) {
        Text(
            stringResource(AppResource.String.word_flow_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
        )
        Text(
            stringResource(AppResource.String.word_flow_ready_title),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Text(
            stringResource(AppResource.String.word_flow_instructions),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Text(
            if (state.isRecordLoading) {
                stringResource(AppResource.String.word_flow_loading_record)
            } else {
                stringResource(AppResource.String.word_flow_record_value, state.record)
            },
            style = MaterialTheme.typography.titleMedium,
        )
        AppButton(
            label = stringResource(AppResource.String.word_flow_start),
            onClick = onStartClick,
            state = if (state.isRecordLoading) AppButtonState.Disabled else AppButtonState.Default,
            modifier = Modifier.fillMaxWidth().heightIn(min = OquTurboLayout.actionMinHeight),
        )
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
        Text(
            stringResource(AppResource.String.word_flow_paused_title),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Text(
            stringResource(AppResource.String.word_flow_paused_message),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        AppButton(
            label = stringResource(AppResource.String.word_flow_resume),
            onClick = onResumeClick,
            modifier = Modifier.fillMaxWidth().heightIn(min = OquTurboLayout.actionMinHeight),
        )
    }
}

@Composable
private fun SentenceCard(
    sentence: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    label: String? = null,
    accessibilityDescription: String? = null,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            Modifier.fillMaxWidth().padding(if (compact) 12.dp else 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        ) {
            if (label != null) {
                Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
            Text(
                sentence,
                modifier =
                    Modifier.semantics {
                        heading()
                        if (accessibilityDescription != null) contentDescription = accessibilityDescription
                    },
                style =
                    if (compact) {
                        MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 16.sp,
                            lineHeight = 21.sp,
                            fontWeight = FontWeight.Normal,
                        )
                    } else {
                        MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                    },
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun ChoiceList(state: WordFlowUiState, onChoiceClick: (String) -> Unit, focus: FocusRequester? = null) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        state.game.round?.choices.orEmpty().forEachIndexed { index, choice ->
            Choice(state, choice, onChoiceClick, if (index == 0) focus else null)
        }
    }
}

@Composable
private fun Choice(state: WordFlowUiState, choice: String, onChoiceClick: (String) -> Unit, focus: FocusRequester?) {
    val game = state.game
    val round = game.round ?: return
    if (game.phase == WordFlowPhase.Active) {
        AppButton(
            label = choice,
            onClick = { onChoiceClick(choice) },
            modifier =
                Modifier.then(
                    if (focus != null) Modifier.focusRequester(focus) else Modifier,
                ).fillMaxWidth().heightIn(min = OquTurboLayout.actionMinHeight).semantics {
                    contentDescription = choice
                },
            selected = false,
        )
        return
    }
    val isCorrect = choice == round.prompt.correctAnswer
    val isSelectedWrong = game.failure == WordFlowFailure.Wrong && choice == game.selectedAnswer
    val showCorrect =
        isCorrect &&
            (game.phase == WordFlowPhase.CorrectFeedback || game.phase == WordFlowPhase.Result)
    val feedback =
        when {
            isSelectedWrong -> stringResource(AppResource.String.word_flow_your_answer)
            showCorrect && game.phase == WordFlowPhase.CorrectFeedback ->
                stringResource(
                    AppResource.String.word_flow_correct,
                )
            showCorrect -> stringResource(AppResource.String.word_flow_correct_answer)
            else -> null
        }
    val choiceDescription =
        if (feedback == null) {
            choice
        } else {
            stringResource(
                AppResource.String.word_flow_choice_accessibility,
                choice,
                feedback,
            )
        }
    Surface(
        modifier =
            Modifier.fillMaxWidth().heightIn(min = OquTurboLayout.actionMinHeight)
                .semantics(mergeDescendants = true) {
                    role = Role.Button
                    contentDescription = choiceDescription
                    disabled()
                },
        shape = MaterialTheme.shapes.small,
        color =
            when {
                isSelectedWrong -> MaterialTheme.colorScheme.error
                showCorrect && game.phase == WordFlowPhase.CorrectFeedback -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.surface
            },
        border =
            BorderStroke(
                1.dp,
                if (showCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
            ),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (showCorrect && game.phase == WordFlowPhase.Result) Icon(Icons.Default.Check, null)
            if (isSelectedWrong) Icon(Icons.Default.Close, null)
            Column(Modifier.weight(1f, fill = false), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(choice, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
                if (feedback != null && game.phase == WordFlowPhase.Result) {
                    Text(feedback, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
private fun ResultContent(
    state: WordFlowUiState,
    onReplayClick: () -> Unit,
    onChoiceClick: (String) -> Unit,
    onBackClick: (() -> Unit)?,
) {
    val game = state.game
    val prompt = game.round?.prompt ?: return
    val difficultyResource = game.difficultyResource() ?: return
    val completedDurationMillis = state.completedDurationMillis ?: return
    val timeout = game.failure == WordFlowFailure.Timeout
    GameFeedback(
        outcome = if (timeout) GameOutcome.Timeout else GameOutcome.Wrong,
        detail =
            stringResource(
                if (timeout) AppResource.String.word_flow_timeout_message else AppResource.String.word_flow_wrong_message,
            ),
    )
    ChoiceList(state, onChoiceClick)
    SentenceCard(
        sentence = prompt.sentence(prompt.correctAnswer),
        label = stringResource(AppResource.String.word_flow_completed_sentence),
    )
    if (state.isNewRecord) {
        Text(
            stringResource(AppResource.String.word_flow_new_record),
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
    }
    GameResultCard(
        primaryText = stringResource(AppResource.String.word_flow_score_value, game.score),
        secondaryText =
            stringResource(
                AppResource.String.word_flow_result_details,
                state.record,
                stringResource(difficultyResource),
                wordFlowDurationText(completedDurationMillis),
            ),
        modifier = Modifier.fillMaxWidth(),
    )
    AppButton(
        label = stringResource(AppResource.String.word_flow_replay),
        onClick = onReplayClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = OquTurboLayout.actionMinHeight),
    )
    if (onBackClick != null) {
        AppButton(
            label = stringResource(AppResource.String.word_flow_back),
            onClick = onBackClick,
            modifier = Modifier.fillMaxWidth().heightIn(min = OquTurboLayout.actionMinHeight),
        )
    }
}

@Composable
private fun wordFlowDurationText(durationMillis: Long): String =
    when (val parts = wordFlowDurationDisplayParts(durationMillis)) {
        WordFlowDurationDisplayParts.LessThanOneSecond ->
            stringResource(AppResource.String.word_flow_duration_less_than_one_second)
        is WordFlowDurationDisplayParts.Seconds ->
            pluralStringResource(
                AppResource.Plural.word_flow_duration_seconds,
                parts.seconds.pluralQuantity(),
                parts.seconds,
            )
        is WordFlowDurationDisplayParts.MinutesSeconds -> {
            val minutes =
                pluralStringResource(
                    AppResource.Plural.word_flow_duration_minutes,
                    parts.minutes.pluralQuantity(),
                    parts.minutes,
                )
            val seconds = parts.seconds ?: return minutes
            stringResource(
                AppResource.String.word_flow_duration_minutes_seconds,
                minutes,
                pluralStringResource(
                    AppResource.Plural.word_flow_duration_seconds,
                    seconds.pluralQuantity(),
                    seconds,
                ),
            )
        }
    }

private fun Long.pluralQuantity(): Int = coerceAtMost(Int.MAX_VALUE.toLong()).toInt()

private val previewPrompt =
    WordFlowPrompt(
        id = "preview",
        tier = WordFlowTier.Easy,
        sentenceTemplate = "The reader placed a bookmark before closing the %1\$s.",
        correctAnswer = "book",
        wrongAnswers = listOf("window", "spoon"),
    )

private val compactKazakhPrompt =
    previewPrompt.copy(
        id = "preview-kk",
        tier = WordFlowTier.Hard,
        sentenceTemplate = "Өлшемдер әртүрлі болғандықтан, зерттеушілер қорытындыны қосымша деректер %1\$s дейін алдын ала деп санады.",
        correctAnswer = "жиналғанға",
        wrongAnswers = listOf("жоғалғанға", "ұмытылғанға"),
    )

private fun previewState(
    phase: WordFlowPhase,
    failure: WordFlowFailure? = null,
    selected: String? = null,
    score: Int = 3,
    isNewRecord: Boolean = false,
    tier: WordFlowTier = WordFlowTier.Easy,
    completedDurationMillis: Long? = null,
) = WordFlowUiState(
    game =
        WordFlowState(
            phase = phase,
            score = score,
            correctAnswers = score,
            round =
                WordFlowRound(
                    previewPrompt.copy(tier = tier),
                    listOf("window", "book", "spoon"),
                    10_000,
                    7_000,
                ),
            selectedAnswer = selected,
            failure = failure,
        ),
    record = maxOf(2, score),
    isRecordLoading = false,
    isNewRecord = isNewRecord,
    completedDurationMillis = completedDurationMillis,
)

private fun compactKazakhState(): WordFlowUiState =
    previewState(WordFlowPhase.Result, WordFlowFailure.Timeout).let { state ->
        state.copy(
            game =
                state.game.copy(
                    round = WordFlowRound(compactKazakhPrompt, compactKazakhPrompt.answers, 6_000, 0),
                ),
            locale = "kk",
            completedDurationMillis = 725_300L,
        )
    }

@Preview(name = "Word Flow — loading", widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun WordFlowLoadingPreview() {
    OquTurboTheme { WordFlowScreen(WordFlowUiState(), {}, {}, null) }
}

@Preview(name = "Word Flow — ready", widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun WordFlowReadyPreview() {
    OquTurboTheme { WordFlowScreen(WordFlowUiState(record = 4, isRecordLoading = false), {}, {}, null) }
}

@Preview(name = "Word Flow — hub ready with Back", widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun WordFlowHubReadyWithBackPreview() {
    OquTurboTheme { WordFlowScreen(WordFlowUiState(record = 4, isRecordLoading = false), {}, {}, {}) }
}

@Preview(name = "Word Flow — active", widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun WordFlowActivePreview() {
    OquTurboTheme { WordFlowScreen(previewState(WordFlowPhase.Active), {}, {}, null) }
}

@Preview(name = "Word Flow — correct feedback", widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun WordFlowCorrectFeedbackPreview() {
    OquTurboTheme {
        WordFlowScreen(previewState(WordFlowPhase.CorrectFeedback, selected = "book"), {}, {}, null)
    }
}

@Preview(name = "Word Flow — wrong", widthDp = 390, heightDp = 1100)
@ScreenshotPreview
@Composable
private fun WordFlowWrongPreview() {
    OquTurboTheme {
        WordFlowScreen(
            previewState(
                WordFlowPhase.Result,
                WordFlowFailure.Wrong,
                "window",
                completedDurationMillis = 15_300L,
            ),
            {},
            {},
            null,
        )
    }
}

@Preview(name = "Word Flow — timeout", widthDp = 390, heightDp = 1100)
@ScreenshotPreview
@Composable
private fun WordFlowTimeoutPreview() {
    OquTurboTheme {
        WordFlowScreen(
            previewState(
                phase = WordFlowPhase.Result,
                failure = WordFlowFailure.Timeout,
                tier = WordFlowTier.Medium,
                completedDurationMillis = 60_000L,
            ),
            {},
            {},
            null,
        )
    }
}

@Preview(name = "Word Flow — result viewport", widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun WordFlowResultViewportPreview() {
    OquTurboTheme {
        WordFlowScreen(
            previewState(
                phase = WordFlowPhase.Result,
                failure = WordFlowFailure.Timeout,
                tier = WordFlowTier.Medium,
                completedDurationMillis = 65_300L,
            ),
            {},
            {},
            {},
        )
    }
}

@Preview(name = "Word Flow — new record", widthDp = 390, heightDp = 1160)
@ScreenshotPreview
@Composable
private fun WordFlowNewRecordPreview() {
    OquTurboTheme {
        WordFlowScreen(
            previewState(
                phase = WordFlowPhase.Result,
                failure = WordFlowFailure.Wrong,
                selected = "window",
                score = 8,
                isNewRecord = true,
                tier = WordFlowTier.Medium,
                completedDurationMillis = 999L,
            ),
            {},
            {},
            null,
        )
    }
}

@Preview(name = "Word Flow — compact Kazakh", widthDp = 320, heightDp = 1320, locale = "kk")
@ScreenshotPreview
@Composable
private fun WordFlowCompactKazakhPreview() {
    OquTurboTheme { WordFlowScreen(compactKazakhState(), {}, {}, {}) }
}

private fun pausePreviewState(locale: String, phase: WordFlowPhase): WordFlowUiState {
    val prompt =
        when (locale) {
            "kk" -> compactKazakhPrompt
            "ru" ->
                previewPrompt.copy(
                    id = "preview-ru",
                    sentenceTemplate = "Читатель положил закладку и закрыл %1\$s.",
                    correctAnswer = "книгу",
                    wrongAnswers = listOf("тарелку", "лампу"),
                )
            else -> previewPrompt
        }
    val hard = locale == "kk"
    return previewState(phase, score = if (hard) 20 else 3).copy(
        game =
            previewState(phase, score = if (hard) 20 else 3).game.copy(
                round =
                    WordFlowRound(
                        prompt,
                        listOf(prompt.wrongAnswers[0], prompt.correctAnswer, prompt.wrongAnswers[1]),
                        if (hard) 6_000 else 10_000,
                        if (hard) 4_000 else 7_000,
                    ),
            ),
        locale = locale,
        record = if (hard) 25 else 5,
    )
}

@Preview(name = "Word Flow — active compact English", widthDp = 320, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun WordFlowActiveCompactEnglishPreview() {
    OquTurboTheme { WordFlowScreen(pausePreviewState("en", WordFlowPhase.Active), {}, {}, {}) }
}

@Preview(name = "Word Flow — active compact Russian", widthDp = 320, heightDp = 844, locale = "ru")
@ScreenshotPreview
@Composable
private fun WordFlowActiveCompactRussianPreview() {
    OquTurboTheme { WordFlowScreen(pausePreviewState("ru", WordFlowPhase.Active), {}, {}, {}) }
}

@Preview(name = "Word Flow — active compact Kazakh", widthDp = 320, heightDp = 844, locale = "kk")
@ScreenshotPreview
@Composable
private fun WordFlowActiveCompactKazakhPreview() {
    OquTurboTheme { WordFlowScreen(pausePreviewState("kk", WordFlowPhase.Active), {}, {}, {}) }
}

@Preview(name = "Word Flow — paused compact English", widthDp = 320, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun WordFlowPausedCompactEnglishPreview() {
    OquTurboTheme { WordFlowScreen(pausePreviewState("en", WordFlowPhase.Paused), {}, {}, {}) }
}

@Preview(name = "Word Flow — paused compact Russian", widthDp = 320, heightDp = 844, locale = "ru")
@ScreenshotPreview
@Composable
private fun WordFlowPausedCompactRussianPreview() {
    OquTurboTheme { WordFlowScreen(pausePreviewState("ru", WordFlowPhase.Paused), {}, {}, {}) }
}

@Preview(name = "Word Flow — paused compact Kazakh", widthDp = 320, heightDp = 844, locale = "kk")
@ScreenshotPreview
@Composable
private fun WordFlowPausedCompactKazakhPreview() {
    OquTurboTheme { WordFlowScreen(pausePreviewState("kk", WordFlowPhase.Paused), {}, {}, {}) }
}

@Preview(name = "Word Flow — paused standalone", widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun WordFlowPausedStandalonePreview() {
    OquTurboTheme { WordFlowScreen(pausePreviewState("en", WordFlowPhase.Paused), {}, {}, null) }
}

@Preview(name = "Long prompt", widthDp = 320, heightDp = 844, locale = "kk", fontScale = 1.5f)
@ScreenshotPreview
@Composable
private fun WordFlowLongPreview() {
    OquTurboTheme(darkTheme = true) { WordFlowScreen(pausePreviewState("kk", WordFlowPhase.Active), {}, {}, {}) }
}

@Preview(name = "Review", widthDp = 320, heightDp = 2200, locale = "kk", fontScale = 1.5f)
@ScreenshotPreview
@Composable
private fun WordFlowReviewPreview() {
    OquTurboTheme(darkTheme = true) { WordFlowScreen(compactKazakhState(), {}, {}, {}) }
}

@Preview(name = "Wide feedback", widthDp = 840, heightDp = 920, locale = "ru", fontScale = 1.5f)
@ScreenshotPreview
@Composable
private fun WordFlowWidePreview() {
    val state = pausePreviewState("ru", WordFlowPhase.CorrectFeedback)
    OquTurboTheme(darkTheme = true) {
        WordFlowScreen(state.copy(game = state.game.copy(selectedAnswer = state.game.round?.prompt?.correctAnswer)), {
        }, {}, null)
    }
}

internal fun longWordFlowPreview(locale: String): WordFlowUiState {
    val sentence =
        when (locale) {
            "kk" -> "Соқпақ екіге бөлініп, тұман айналаны бүркегенде, Мира солтүстікті табу үшін %1\$s қолданды."
            "ru" -> "Когда тропа раздвоилась и туман скрыл ориентиры, Мира взяла %1\$s, чтобы найти север."
            else -> "When the trail split in two and fog hid every landmark, Mira checked which way was north using her %1\$s."
        }
    val answers =
        if (locale == "en") {
            listOf(
                "thermometer",
                "compass",
                "stopwatch",
            )
        } else {
            listOf("термометр", "компас", "секундомер")
        }
    val prompt = WordFlowPrompt("trail", WordFlowTier.Medium, sentence, answers[1], listOf(answers[0], answers[2]))
    return WordFlowUiState(
        game =
            WordFlowState(
                phase = WordFlowPhase.Active,
                score = 6,
                correctAnswers = 6,
                round = WordFlowRound(prompt, answers, 8000, 5000),
            ),
        record = 25,
        locale = locale,
        isRecordLoading = false,
    )
}

@Preview(name = "Narrow trail", widthDp = 320, heightDp = 680, locale = "en", fontScale = 1.5f)
@ScreenshotPreview
@Composable
private fun WordFlowTrailPreview() {
    OquTurboTheme { WordFlowScreen(longWordFlowPreview("en"), {}, {}, {}) }
}

@Preview(name = "Wide trail", widthDp = 800, heightDp = 320, locale = "kk", fontScale = 1.5f)
@ScreenshotPreview
@Composable
private fun WordFlowWideTrailPreview() {
    OquTurboTheme(darkTheme = true) { WordFlowScreen(longWordFlowPreview("kk"), {}, {}, {}) }
}
