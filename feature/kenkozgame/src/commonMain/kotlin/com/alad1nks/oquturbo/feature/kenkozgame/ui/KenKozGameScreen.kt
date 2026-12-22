package com.alad1nks.oquturbo.feature.kenkozgame.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.alad1nks.oquturbo.core.data.model.DailyTrainingEntry
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboLayout
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboType
import com.alad1nks.oquturbo.core.ui.component.AppBackButton
import com.alad1nks.oquturbo.core.ui.component.AppButton
import com.alad1nks.oquturbo.core.ui.component.AppButtonState
import com.alad1nks.oquturbo.core.ui.component.GameExitHandler
import com.alad1nks.oquturbo.core.ui.component.GameHeader
import com.alad1nks.oquturbo.core.ui.component.GameResultCard
import com.alad1nks.oquturbo.core.ui.component.GameStage
import com.alad1nks.oquturbo.core.ui.component.GameStagePanel
import com.alad1nks.oquturbo.core.ui.component.appBackground
import com.alad1nks.oquturbo.core.ui.preview.ScreenshotPreview
import com.alad1nks.oquturbo.feature.kenkozgame.model.KenKozGameMode
import com.alad1nks.oquturbo.resources.AppResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun KenKozGameRoute(
    viewModel: KenKozGameViewModel,
    onBackClick: () -> Unit,
    onTrainingContinue: (DailyTrainingEntry?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()

    val exitPending by viewModel.exitPending.collectAsState()
    GameExitHandler(
        onConfirmationChanged = viewModel::onConfirmationChanged,
        enabled = uiState.phase in listOf(KenKozGameUiState.Phase.Showing, KenKozGameUiState.Phase.Answering),
        onExit = onBackClick,
    )
    KenKozGameScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onStartClick = viewModel::start,
        onTrainingContinueClick = { viewModel.continueTraining(onTrainingContinue) },
        onAnswerClick = viewModel::selectAnswer,
        modifier = modifier.alpha(if (exitPending) 0f else 1f),
    )
}

@Composable
internal fun KenKozGameScreen(
    uiState: KenKozGameUiState,
    onBackClick: () -> Unit,
    onStartClick: () -> Unit,
    onTrainingContinueClick: () -> Unit,
    onAnswerClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val showing = uiState.phase == KenKozGameUiState.Phase.Showing
    BoxWithConstraints(
        modifier.fillMaxSize().appBackground().systemBarsPadding()
            .padding(horizontal = OquTurboLayout.pageGutter, vertical = 12.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        val compact = maxHeight < 560.dp * LocalDensity.current.fontScale
        Column(
            modifier = Modifier.widthIn(max = 640.dp).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                AppBackButton(
                    onClick = onBackClick,
                    contentDescription = stringResource(AppResource.String.kenkoz_game_back),
                )
                Text(
                    text =
                        if (compact && showing) {
                            stringResource(AppResource.String.kenkoz_game_score_value, uiState.score)
                        } else {
                            stringResource(
                                AppResource.String.kenkoz_cue_mode,
                                stringResource(AppResource.String.kenkoz_title),
                                modeTitle(uiState.mode),
                            )
                        },
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = OquTurboType.metadata,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.size(OquTurboLayout.headerActionSize))
            }
            when (uiState.phase) {
                KenKozGameUiState.Phase.Showing -> {
                    if (!compact) {
                        RoundHeader(uiState)
                    }
                    Box(Modifier.weight(1f, fill = false).fillMaxWidth()) {
                        Stimulus(uiState.mode, uiState.items, Modifier.heightIn(max = 240.dp).fillMaxSize())
                    }
                    if (!compact) {
                        CenteredText(instruction(uiState.mode), Modifier.padding(top = 12.dp))
                    }
                }
                KenKozGameUiState.Phase.Answering -> Recall(uiState, onAnswerClick)
                KenKozGameUiState.Phase.Initial -> Ready(uiState, onStartClick)
                KenKozGameUiState.Phase.Mistake -> Result(uiState, onStartClick, onTrainingContinueClick)
            }
        }
    }
}

@Composable
private fun Recall(state: KenKozGameUiState, onAnswerClick: (String) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val split = maxWidth >= 560.dp && maxHeight < 480.dp
        val spacious = maxHeight >= 680.dp * LocalDensity.current.fontScale
        val gap = if (spacious) 12.dp else 8.dp
        val focus = remember(state.answers) { List(state.answers.size) { FocusRequester() } }
        // Move the same two groups during resize so the focused choice stays composed.
        Layout(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            content = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(gap),
                ) {
                    RoundHeader(state)
                    Surface(shape = MaterialTheme.shapes.medium) {
                        Box(
                            Modifier.fillMaxWidth().heightIn(min = if (spacious) 240.dp else 0.dp)
                                .padding(if (split) 8.dp else 16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Prompt(state)
                        }
                    }
                }
                Column(
                    modifier = Modifier.widthIn(max = 280.dp),
                    verticalArrangement = Arrangement.spacedBy(gap),
                ) {
                    state.answers.forEachIndexed { index, answer ->
                        AppButton(
                            label = answerLabel(state.mode, answer),
                            onClick = { onAnswerClick(answer) },
                            selected = false,
                            modifier =
                                Modifier.fillMaxWidth().focusRequester(focus[index]).onPreviewKeyEvent { event ->
                                    val target =
                                        when (event.key) {
                                            Key.DirectionUp -> index - 1
                                            Key.DirectionDown -> index + 1
                                            Key.DirectionLeft, Key.DirectionRight -> return@onPreviewKeyEvent true
                                            else -> return@onPreviewKeyEvent false
                                        }
                                    if (event.type == KeyEventType.KeyDown) {
                                        focus.getOrNull(target)?.requestFocus()
                                    }
                                    true
                                },
                        )
                    }
                }
            },
        ) { children, constraints ->
            val width = constraints.maxWidth
            val space = gap.roundToPx()
            val loose = constraints.copy(minWidth = 0, minHeight = 0)
            val answers = children[1].measure(loose.copy(maxWidth = if (split) width / 2 else width))
            val promptWidth = if (split) width - answers.width - space else width
            val prompt = children[0].measure(loose.copy(maxWidth = promptWidth))
            val height = if (split) maxOf(prompt.height, answers.height) else prompt.height + space + answers.height
            layout(width, height.coerceAtLeast(constraints.minHeight)) {
                prompt.placeRelative(0, 0)
                if (split) {
                    answers.placeRelative(width - answers.width, 0)
                } else {
                    answers.placeRelative((width - answers.width) / 2, prompt.height + space)
                }
            }
        }
    }
}

@Composable
private fun RoundHeader(state: KenKozGameUiState) {
    val heading =
        when {
            state.phase == KenKozGameUiState.Phase.Answering -> AppResource.String.kenkoz_cue_recall
            state.mode == KenKozGameMode.WideLine -> AppResource.String.kenkoz_cue_across
            else -> AppResource.String.kenkoz_cue_watch
        }
    Text(
        stringResource(heading),
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.onSurface,
    )
    GameHeader(
        scoreLabel = stringResource(AppResource.String.kenkoz_game_score),
        score = state.score.toString(),
        recordLabel = stringResource(AppResource.String.kenkoz_cue_exposure),
        record = stringResource(AppResource.String.kenkoz_cue_millis, state.showingDurationMillis),
        modifier = Modifier.widthIn(max = 320.dp).padding(vertical = 12.dp),
    )
}

@Composable
private fun Ready(state: KenKozGameUiState, onStartClick: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        Text(
            modeTitle(state.mode),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        state.trainingRequiredScore?.let { CenteredText(stringResource(AppResource.String.kenkoz_cue_target, it)) }
        GameStagePanel(GameStage.Ready) {
            val example =
                when (state.mode) {
                    KenKozGameMode.Characters -> {
                        val characters = stringResource(AppResource.String.kenkoz_game_characters)
                        uniqueStimuli(characters.map(Char::toString)).take(4)
                    }
                    KenKozGameMode.FindDifference -> {
                        val pairs = stringArrayResource(AppResource.Array.kenkoz_game_difference_pairs)
                        val (regular, different) = differenceStimuli(pairs).first()
                        listOf(different, regular, regular, regular)
                    }
                    else -> uniqueStimuli(stringArrayResource(AppResource.Array.kenkoz_game_words)).take(4)
                }
            Stimulus(
                state.mode,
                example,
                Modifier.fillMaxWidth().height(if (state.mode == KenKozGameMode.WideLine) 72.dp else 160.dp),
            )
            CenteredText(instruction(state.mode))
        }
        CenteredText(stringResource(AppResource.String.kenkoz_game_record, state.record))
        AppButton(stringResource(AppResource.String.kenkoz_game_start), onStartClick, Modifier.fillMaxWidth())
    }
}

@Composable
private fun Result(state: KenKozGameUiState, retry: () -> Unit, continueTraining: () -> Unit) {
    val goal = state.trainingRequiredScore
    val reached = goal != null && state.score >= goal
    val enabled = goal == null || state.isTrainingCompletionReady
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            stringResource(AppResource.String.kenkoz_cue_review),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        if (state.items.isNotEmpty()) {
            Prompt(state)
            Stimulus(state.mode, state.items, Modifier.fillMaxWidth().height(160.dp))
        }
        AnswerFeedbackCard(
            selectedAnswerLabel = stringResource(AppResource.String.kenkoz_game_your_answer),
            selectedAnswer = answerFeedbackValue(state.mode, state.selectedAnswer),
            correctAnswerLabel = stringResource(AppResource.String.kenkoz_game_correct_answer),
            correctAnswer = answerFeedbackValue(state.mode, state.correctAnswer),
            modifier = Modifier.fillMaxWidth(),
        )
        if (state.isNewRecord) {
            Text(
                stringResource(AppResource.String.kenkoz_game_new_record),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleMedium,
            )
        }
        GameResultCard(
            primaryText = stringResource(AppResource.String.kenkoz_game_score_value, state.score),
            secondaryText = stringResource(AppResource.String.kenkoz_game_record, state.record),
            modifier = Modifier.fillMaxWidth(),
        )
        state.completedDurationMillis?.let {
            CenteredText(stringResource(AppResource.String.kenkoz_result_duration, kenKozDurationText(it)))
        }
        if (reached) {
            CenteredText(stringResource(AppResource.String.home_training_goal_reached))
            if (state.trainingNextEntry != null) {
                CenteredText(stringResource(AppResource.String.home_training_goal_reached_message))
            }
        }
        AppButton(
            label =
                when {
                    reached -> stringResource(AppResource.String.kenkoz_cue_continue)
                    goal != null -> stringResource(AppResource.String.home_training_goal_not_reached, goal)
                    else -> stringResource(AppResource.String.kenkoz_game_try_again)
                },
            onClick = if (reached) continueTraining else retry,
            state = if (enabled) AppButtonState.Default else AppButtonState.Disabled,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun CenteredText(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier = modifier.fillMaxWidth(),
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun Prompt(state: KenKozGameUiState) {
    Text(
        questionText(state),
        style = MaterialTheme.typography.titleLarge,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurface,
    )
}

@Composable
private fun modeTitle(mode: KenKozGameMode) =
    stringResource(
        when (mode) {
            KenKozGameMode.Characters -> AppResource.String.kenkoz_game_menu_item_characters_title
            KenKozGameMode.Words -> AppResource.String.kenkoz_game_menu_item_words_title
            KenKozGameMode.FindDifference -> AppResource.String.kenkoz_game_menu_item_find_difference_title
            KenKozGameMode.WideLine -> AppResource.String.kenkoz_game_menu_item_wide_line_title
        },
    )

@Composable
private fun instruction(mode: KenKozGameMode) =
    stringResource(
        when (mode) {
            KenKozGameMode.Characters -> AppResource.String.kenkoz_cue_characters
            KenKozGameMode.Words -> AppResource.String.kenkoz_cue_words
            KenKozGameMode.FindDifference -> AppResource.String.kenkoz_cue_difference
            KenKozGameMode.WideLine -> AppResource.String.kenkoz_cue_line
        },
    )

@Composable
private fun Stimulus(mode: KenKozGameMode, items: List<String>, modifier: Modifier) {
    Surface(modifier, shape = MaterialTheme.shapes.medium) {
        if (items.size != 4) return@Surface
        if (mode == KenKozGameMode.WideLine) {
            Row(
                Modifier.fillMaxSize().padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEach { Item(it, Modifier.weight(1f)) }
            }
        } else {
            Column(Modifier.fillMaxSize().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Item(items[0], Modifier.weight(1f))
                Row(Modifier.fillMaxWidth().weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Item(items[1], Modifier.weight(1f))
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                    Item(items[2], Modifier.weight(1f))
                }
                Item(items[3], Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun Item(value: String, modifier: Modifier) {
    Box(modifier, contentAlignment = Alignment.Center) {
        BasicText(
            text = value,
            modifier = Modifier.fillMaxWidth(),
            style =
                OquTurboType.timer.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    lineHeight = 1.2.em,
                ),
            autoSize = TextAutoSize.StepBased(minFontSize = 6.sp, maxFontSize = 24.sp),
            maxLines = 1,
        )
    }
}

@Composable
private fun questionText(uiState: KenKozGameUiState): String {
    return when (uiState.mode) {
        KenKozGameMode.Characters ->
            stringResource(
                AppResource.String.kenkoz_game_question_character,
                directionLabel(requireNotNull(uiState.questionDirection)),
            )
        KenKozGameMode.Words ->
            stringResource(
                AppResource.String.kenkoz_game_question_word,
                directionLabel(requireNotNull(uiState.questionDirection)),
            )
        KenKozGameMode.FindDifference -> stringResource(AppResource.String.kenkoz_game_question_difference)
        KenKozGameMode.WideLine ->
            stringResource(
                AppResource.String.kenkoz_game_question_wide_line,
                wideLinePositionLabel(requireNotNull(uiState.wideLineWordIndex)),
            )
    }
}

@Composable
private fun wideLinePositionLabel(index: Int): String {
    val resource =
        when (index) {
            0 -> AppResource.String.kenkoz_game_position_first
            1 -> AppResource.String.kenkoz_game_position_second
            2 -> AppResource.String.kenkoz_game_position_third
            3 -> AppResource.String.kenkoz_game_position_fourth
            else -> error("Unsupported Wide Line word index: $index")
        }
    return stringResource(resource)
}

@Composable
private fun answerLabel(
    mode: KenKozGameMode,
    answer: String,
): String {
    return if (mode == KenKozGameMode.FindDifference) {
        directionLabel(KenKozGameUiState.Direction.valueOf(answer))
    } else {
        answer
    }
}

@Composable
private fun answerFeedbackValue(
    mode: KenKozGameMode,
    answer: String?,
): String? {
    val value = answer?.takeIf(String::isNotBlank) ?: return null
    if (mode != KenKozGameMode.FindDifference) return value

    val direction = KenKozGameUiState.Direction.entries.firstOrNull { it.name == value } ?: return null
    return directionLabel(direction)
}

@Composable
private fun directionLabel(direction: KenKozGameUiState.Direction): String {
    return stringResource(
        when (direction) {
            KenKozGameUiState.Direction.Top -> AppResource.String.kenkoz_game_direction_top
            KenKozGameUiState.Direction.Left -> AppResource.String.kenkoz_game_direction_left
            KenKozGameUiState.Direction.Right -> AppResource.String.kenkoz_game_direction_right
            KenKozGameUiState.Direction.Bottom -> AppResource.String.kenkoz_game_direction_bottom
        },
    )
}

@Preview(
    name = "Wide Eye â€” initial",
    widthDp = 390,
    heightDp = 844,
)
@ScreenshotPreview
@Composable
private fun KenKozGameScreenInitialPreview() {
    OquTurboTheme {
        KenKozGameScreen(
            uiState = KenKozGameUiState(mode = KenKozGameMode.Words),
            onBackClick = {},
            onStartClick = {},
            onTrainingContinueClick = {},
            onAnswerClick = {},
        )
    }
}

@Preview(
    name = "Wide Eye â€” answering",
    widthDp = 390,
    heightDp = 844,
)
@ScreenshotPreview
@Composable
private fun KenKozGameScreenAnsweringPreview() {
    OquTurboTheme {
        KenKozGameScreen(
            uiState =
                KenKozGameUiState(
                    mode = KenKozGameMode.Words,
                    score = 27,
                    phase = KenKozGameUiState.Phase.Answering,
                    items = listOf("sky", "lake", "hill", "oak"),
                    answers = listOf("hill", "lake", "oak", "sky"),
                    correctAnswer = "lake",
                    questionDirection = KenKozGameUiState.Direction.Left,
                ),
            onBackClick = {},
            onStartClick = {},
            onTrainingContinueClick = {},
            onAnswerClick = {},
        )
    }
}

@Preview(
    name = "Wide Eye â€” mistake",
    widthDp = 390,
    heightDp = 844,
)
@ScreenshotPreview
@Composable
private fun KenKozGameScreenMistakePreview() {
    OquTurboTheme {
        KenKozGameScreen(
            uiState =
                KenKozGameUiState(
                    mode = KenKozGameMode.Words,
                    score = 4,
                    record = 7,
                    phase = KenKozGameUiState.Phase.Mistake,
                    items = listOf("mountain", "morning", "hill", "lake"),
                    questionDirection = KenKozGameUiState.Direction.Top,
                    correctAnswer = "mountain",
                    selectedAnswer = "morning",
                ),
            onBackClick = {},
            onStartClick = {},
            onTrainingContinueClick = {},
            onAnswerClick = {},
        )
    }
}

@Preview(
    name = "Wide Eye â€” new record",
    widthDp = 390,
    heightDp = 844,
)
@ScreenshotPreview
@Composable
private fun KenKozGameScreenNewRecordPreview() {
    OquTurboTheme {
        KenKozGameScreen(
            uiState =
                KenKozGameUiState(
                    mode = KenKozGameMode.Words,
                    score = 8,
                    record = 8,
                    isNewRecord = true,
                    phase = KenKozGameUiState.Phase.Mistake,
                    items = listOf("mountain", "morning", "hill", "lake"),
                    questionDirection = KenKozGameUiState.Direction.Top,
                    correctAnswer = "mountain",
                    selectedAnswer = "morning",
                ),
            onBackClick = {},
            onStartClick = {},
            onTrainingContinueClick = {},
            onAnswerClick = {},
        )
    }
}

@Composable
internal fun kenKozDurationText(durationMillis: Long): String =
    when (val parts = kenKozDurationDisplayParts(durationMillis)) {
        KenKozDurationDisplayParts.LessThanOneSecond ->
            stringResource(AppResource.String.kenkoz_duration_less_than_one_second)
        is KenKozDurationDisplayParts.Seconds ->
            pluralStringResource(
                AppResource.Plural.kenkoz_duration_seconds,
                parts.seconds.kenKozPluralQuantity(),
                parts.seconds,
            )
        is KenKozDurationDisplayParts.MinutesSeconds -> {
            val minutes =
                pluralStringResource(
                    AppResource.Plural.kenkoz_duration_minutes,
                    parts.minutes.kenKozPluralQuantity(),
                    parts.minutes,
                )
            val seconds = parts.seconds
            stringResource(
                AppResource.String.kenkoz_duration_minutes_seconds,
                minutes,
                pluralStringResource(
                    AppResource.Plural.kenkoz_duration_seconds,
                    seconds.kenKozPluralQuantity(),
                    seconds,
                ),
            )
        }
    }
