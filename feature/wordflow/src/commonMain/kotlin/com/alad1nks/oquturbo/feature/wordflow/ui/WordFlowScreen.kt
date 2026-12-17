@file:Suppress("ktlint:standard:max-line-length")

package com.alad1nks.oquturbo.feature.wordflow.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboLayout
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.core.ui.component.AppBackButton
import com.alad1nks.oquturbo.core.ui.component.AppButton
import com.alad1nks.oquturbo.core.ui.component.AppButtonState
import com.alad1nks.oquturbo.core.ui.component.GameFeedback
import com.alad1nks.oquturbo.core.ui.component.GameHeader
import com.alad1nks.oquturbo.core.ui.component.GameOutcome
import com.alad1nks.oquturbo.core.ui.component.GameResultCard
import com.alad1nks.oquturbo.core.ui.component.GameScoreBadge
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
    WordFlowScreen(
        state = state,
        onStartClick = viewModel::start,
        onChoiceClick = viewModel.answerCallback(),
        onPauseClick = viewModel::pause,
        onResumeClick = viewModel::resume,
        onBackClick = wordFlowBackAction(onBackClick, viewModel::abandon),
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
    val timed = game.phase == WordFlowPhase.Active || game.phase == WordFlowPhase.CorrectFeedback
    val seconds = ceil((game.round?.remainingTimeMillis ?: 0L) / 1000.0).toInt()
    // Keep the chosen word in view through feedback, then return to the next prompt or review.
    val page = if (timed) WordFlowPhase.Active else game.phase
    val scroll = key(page, game.round?.prompt?.id) { rememberScrollState() }
    BoxWithConstraints(modifier.fillMaxSize().appBackground().statusBarsPadding().navigationBarsPadding()) {
        val fontScale = LocalDensity.current.fontScale
        val compactReading = timed && fontScale > 1f && maxWidth < 360.dp * fontScale
        val short = compactReading || maxHeight < 480.dp * fontScale
        val readingHeight = if (!short && maxHeight >= 800.dp && LocalDensity.current.fontScale <= 1f) 288.dp else 0.dp
        Column(
            Modifier.align(Alignment.TopCenter).widthIn(max = OquTurboLayout.playMaxWidth).fillMaxWidth()
                .then(if (short) Modifier.verticalScroll(scroll) else Modifier)
                .padding(horizontal = OquTurboLayout.pageGutter),
        ) {
            if (compactReading) {
                // Give the prompt room by keeping short score/time values side by side.
                Row(Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GameScoreBadge(
                        stringResource(AppResource.String.word_flow_score),
                        game.score.toString(),
                        Modifier.weight(1f),
                    )
                    GameScoreBadge(
                        stringResource(AppResource.String.word_flow_time),
                        stringResource(AppResource.String.word_flow_seconds, seconds),
                        Modifier.weight(1f),
                    )
                }
            } else {
                GameHeader(
                    scoreLabel = stringResource(AppResource.String.word_flow_score),
                    score = game.score.toString(),
                    recordLabel =
                        stringResource(
                            if (timed) AppResource.String.word_flow_time else AppResource.String.word_flow_record,
                        ),
                    record =
                        if (timed) {
                            stringResource(AppResource.String.word_flow_seconds, seconds)
                        } else if (state.isRecordLoading) {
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
            }
            Column(
                modifier =
                    Modifier.fillMaxWidth()
                        .then(if (short) Modifier else Modifier.verticalScroll(scroll))
                        .padding(bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) content@{
                when (game.phase) {
                    WordFlowPhase.Ready -> ReadyContent(state, onStartClick)
                    WordFlowPhase.Paused -> PausedContent(onResumeClick)
                    WordFlowPhase.Active, WordFlowPhase.CorrectFeedback -> {
                        val round = game.round ?: return@content
                        val description = stringResource(AppResource.String.word_flow_timer_accessibility, seconds)
                        LinearProgressIndicator(
                            progress = { round.remainingTimeMillis.toFloat() / round.totalTimeMillis },
                            modifier = Modifier.fillMaxWidth().semantics { contentDescription = description },
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (compactReading && onBackClick != null) {
                                AppBackButton(
                                    onClick = onBackClick,
                                    contentDescription = stringResource(AppResource.String.word_flow_back),
                                )
                            }
                            if (game.phase == WordFlowPhase.Active) {
                                AppButton(
                                    label = stringResource(AppResource.String.word_flow_pause),
                                    onClick = onPauseClick,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            } else {
                                GameFeedback(GameOutcome.Correct)
                            }
                        }
                        val sentence =
                            round.prompt.sentenceWithBlank(
                                stringResource(AppResource.String.word_flow_blank),
                            )
                        SentenceCard(
                            sentence = sentence,
                            accessibilityDescription =
                                stringResource(
                                    AppResource.String.word_flow_sentence_accessibility,
                                    sentence,
                                ),
                            modifier = Modifier.heightIn(min = readingHeight),
                            compact = this@BoxWithConstraints.maxWidth < 360.dp,
                        )
                        ChoiceList(state, onChoiceClick)
                        Text(stringResource(AppResource.String.word_flow_record_value, state.record))
                    }
                    WordFlowPhase.Result -> ResultContent(state, onStartClick, onChoiceClick, onBackClick)
                }
            }
        }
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
                            fontSize = 18.sp,
                            lineHeight = 26.sp,
                            fontWeight = FontWeight.Bold,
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
private fun ChoiceList(state: WordFlowUiState, onChoiceClick: (String) -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        state.game.round?.choices.orEmpty().forEach { choice -> Choice(state, choice, onChoiceClick) }
    }
}

@Composable
private fun Choice(state: WordFlowUiState, choice: String, onChoiceClick: (String) -> Unit) {
    val game = state.game
    val round = game.round ?: return
    if (game.phase == WordFlowPhase.Active) {
        AppButton(
            label = choice,
            onClick = { onChoiceClick(choice) },
            modifier =
                Modifier.fillMaxWidth().heightIn(min = OquTurboLayout.actionMinHeight).semantics {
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
            if (showCorrect) Icon(Icons.Default.Check, null)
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
