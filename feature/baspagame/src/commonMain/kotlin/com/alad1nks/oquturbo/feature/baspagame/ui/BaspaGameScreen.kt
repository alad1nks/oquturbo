package com.alad1nks.oquturbo.feature.baspagame.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.alad1nks.oquturbo.core.data.model.DailyTrainingEntry
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboLayout
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboType
import com.alad1nks.oquturbo.core.designsystem.theme.stimulusBlue
import com.alad1nks.oquturbo.core.designsystem.theme.stimulusGreen
import com.alad1nks.oquturbo.core.designsystem.theme.stimulusPurple
import com.alad1nks.oquturbo.core.designsystem.theme.stimulusRed
import com.alad1nks.oquturbo.core.designsystem.theme.stimulusYellow
import com.alad1nks.oquturbo.core.ui.component.AppBackButton
import com.alad1nks.oquturbo.core.ui.component.AppButton
import com.alad1nks.oquturbo.core.ui.component.AppButtonState
import com.alad1nks.oquturbo.core.ui.component.GameExitHandler
import com.alad1nks.oquturbo.core.ui.component.GameFeedback
import com.alad1nks.oquturbo.core.ui.component.GameHeaderActionButton
import com.alad1nks.oquturbo.core.ui.component.GameOutcome
import com.alad1nks.oquturbo.core.ui.component.GameResultCard
import com.alad1nks.oquturbo.core.ui.component.GameStateOverlay
import com.alad1nks.oquturbo.core.ui.component.appBackground
import com.alad1nks.oquturbo.core.ui.preview.ScreenshotPreview
import com.alad1nks.oquturbo.feature.baspagame.model.BaspaGameMode
import com.alad1nks.oquturbo.resources.AppResource
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun BaspaGameRoute(
    viewModel: BaspaGameViewModel,
    onBackClick: () -> Unit,
    onTrainingContinue: (DailyTrainingEntry?) -> Unit,
) {
    val uiState = viewModel.uiState.collectAsState().value
    GameExitHandler(
        enabled = uiState.phase == BaspaGameUiState.Phase.Playing || uiState.phase == BaspaGameUiState.Phase.Paused,
        onExit = onBackClick,
        paused = uiState.phase == BaspaGameUiState.Phase.Paused,
        onPause = viewModel::togglePause,
        onResume = viewModel::togglePause,
    )
    BaspaGameScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onPauseClick = viewModel::togglePause,
        onTap = { viewModel.tap(uiState.stimulusRoundId) },
        onRestart = viewModel::restart,
        onTrainingContinue = { viewModel.continueTraining(onTrainingContinue) },
    )
}

@Composable
internal fun BaspaGameScreen(
    uiState: BaspaGameUiState,
    onBackClick: () -> Unit,
    onPauseClick: () -> Unit,
    onTap: () -> Unit,
    onRestart: () -> Unit,
    onTrainingContinue: () -> Unit,
) {
    Box(Modifier.fillMaxSize().appBackground().systemBarsPadding(), contentAlignment = Alignment.Center) {
        when (uiState.phase) {
            BaspaGameUiState.Phase.Initial -> Ready(uiState, onPauseClick, onBackClick)
            BaspaGameUiState.Phase.Playing -> Play(uiState, onPauseClick, onTap)
            else ->
                Column(Modifier.fillMaxSize()) {
                    AppBackButton(
                        onClick = onBackClick,
                        contentDescription = stringResource(AppResource.String.kenkoz_game_back),
                        modifier = Modifier.padding(start = 20.dp),
                    )
                    if (uiState.phase == BaspaGameUiState.Phase.Paused) {
                        GameStateOverlay(
                            title = stringResource(AppResource.String.baspa_game_continue),
                            icon = Icons.Filled.PlayArrow,
                            onClick = onPauseClick,
                            extraContent = { GameFeedback(GameOutcome.Interrupted) },
                        )
                    } else {
                        MistakeOverlay(uiState, onRestart, onTrainingContinue)
                    }
                }
        }
    }
}

@Composable
private fun Ready(state: BaspaGameUiState, start: () -> Unit, back: () -> Unit) {
    BoxWithConstraints(Modifier.widthIn(max = OquTurboLayout.stateMaxWidth).fillMaxSize().padding(20.dp)) {
        val height = maxHeight
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = height),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (state.isTraining) {
                    Text(
                        stringResource(AppResource.String.home_today_training),
                        style = OquTurboType.metadata,
                    )
                }
                Text(state.title(), style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
                if (state.isRecordLoaded) {
                    Text(
                        state.ruleText(),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            Surface(Modifier.fillMaxWidth().padding(vertical = 20.dp), shape = RoundedCornerShape(20.dp)) {
                Column(
                    Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (state.mode == BaspaGameMode.WordLength &&
                        state.exampleMatch.isNotBlank() && state.exampleSkip.isNotBlank()
                    ) {
                        Text(
                            stringResource(
                                AppResource.String.baspa_play_example,
                                state.exampleMatch,
                                state.exampleSkip,
                            ),
                            style = MaterialTheme.typography.titleLarge,
                            textAlign = TextAlign.Center,
                        )
                    } else {
                        Text(stringResource(AppResource.String.baspa_game_tap_hint), textAlign = TextAlign.Center)
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                AppButton(
                    stringResource(AppResource.String.baspa_game_start),
                    start,
                    Modifier.fillMaxWidth(),
                    state = if (state.isRecordLoaded) AppButtonState.Default else AppButtonState.Loading,
                )
                AppButton(
                    stringResource(AppResource.String.kenkoz_game_back),
                    back,
                    Modifier.fillMaxWidth(),
                    selected = false,
                )
            }
        }
    }
}

@Composable
private fun BaspaGameUiState.title(): String {
    val name = stringResource(AppResource.String.baspa_title)
    return trainingRequiredScore?.let { stringResource(AppResource.String.baspa_play_target, name, it) } ?: name
}

@Composable
private fun Play(state: BaspaGameUiState, pause: () -> Unit, tap: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    // Keep one focus target through feedback. Repeats must not re-arm a key held across rounds.
    val held = remember { mutableMapOf<Key, Long?>() }
    val keyboard =
        Modifier.onKeyEvent { event ->
            val key = event.key
            if (!focused) return@onKeyEvent false
            when (key) {
                Key.Spacebar, Key.Enter, Key.NumPadEnter, Key.DirectionCenter -> Unit
                else -> return@onKeyEvent false
            }
            val round = state.stimulusRoundId.takeIf { state.stimulus.isNotEmpty() }
            when (event.type) {
                KeyEventType.KeyDown -> if (key !in held) held[key] = round
                KeyEventType.KeyUp -> if (held.remove(key) == round && round != null) tap()
            }
            true
        }.onFocusChanged {
            focused = it.isFocused
            if (!focused) held.clear()
        }.focusable()
    val ring =
        if (focused) {
            Modifier.border(
                OquTurboLayout.focusStroke,
                MaterialTheme.colorScheme.onSurface,
            )
        } else {
            Modifier
        }
    // Drop the gesture handler during gaps without disposing the pause control or scroll state.
    val response =
        if (state.stimulus.isEmpty()) {
            Modifier
        } else {
            Modifier.focusProperties { canFocus = false }.clickable(
                interactionSource = null,
                indication = null,
                onClickLabel = stringResource(AppResource.String.baspa_game_tap_hint),
                onClick = tap,
            )
        }
    BoxWithConstraints(
        Modifier.fillMaxSize().then(ring).then(keyboard).then(response).padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        val compact = maxHeight < 640.dp || LocalDensity.current.fontScale > 1.2f
        val gap = if (compact) 8.dp else 20.dp
        val landscape = maxHeight < 430.dp && maxWidth > 440.dp
        val header = @Composable {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.size(48.dp))
                Text(
                    state.title().uppercase(),
                    Modifier.weight(1f),
                    style = OquTurboType.metadata,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                )
                GameHeaderActionButton(Icons.Filled.Pause, pause)
            }
            Text(
                state.ruleText(),
                style = if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(gap))
            Row(
                Modifier.widthIn(max = 332.dp).fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Metric(
                    stringResource(AppResource.String.baspa_game_score_label),
                    state.score.toString(),
                    Modifier.weight(1f),
                )
                Timer(state, Modifier.weight(1f))
            }
        }
        if (landscape) {
            Row(
                Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    header()
                    Feedback(state)
                }
                Stimulus(state, Modifier.weight(1f).height(300.dp))
            }
        } else {
            Column(
                Modifier.widthIn(max = 520.dp).fillMaxWidth().heightIn(max = 700.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                header()
                Spacer(Modifier.height(gap))
                Stimulus(state, Modifier.weight(1f, fill = false).height(300.dp).fillMaxWidth())
                Spacer(Modifier.height(gap))
                Box(
                    Modifier.fillMaxWidth().height(if (LocalDensity.current.fontScale > 1.2f) 128.dp else 92.dp),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Feedback(state)
                }
                if (state.isTraining && !compact) {
                    Text(
                        stringResource(AppResource.String.home_today_training).uppercase(),
                        style = OquTurboType.metadata,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun Stimulus(state: BaspaGameUiState, modifier: Modifier) {
    Surface(modifier, shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
        Box(Modifier.padding(12.dp), contentAlignment = Alignment.Center) {
            BasicText(
                text = state.stimulus.ifEmpty { state.previousStimulus },
                style =
                    MaterialTheme.typography.headlineLarge.copy(
                        color = MaterialTheme.colorScheme.stimulusColor(state.stimulusColorId),
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        lineHeight = 1.22.em,
                    ),
                autoSize = TextAutoSize.StepBased(minFontSize = 10.sp, maxFontSize = 72.sp, stepSize = 1.sp),
                maxLines = if (state.mode.usesCompactStimulusText()) 4 else 1,
            )
        }
    }
}

@Composable
private fun Feedback(state: BaspaGameUiState) {
    val detail =
        when (state.decision) {
            Decision.Tap -> AppResource.String.baspa_play_tap
            Decision.Skip -> AppResource.String.baspa_play_skip
            Decision.RuleChange -> AppResource.String.baspa_play_change
            null -> null
        }
    if (detail != null) {
        GameFeedback(GameOutcome.Correct, detail = stringResource(detail))
    } else {
        Text(
            stringResource(AppResource.String.baspa_play_hint),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun Timer(state: BaspaGameUiState, modifier: Modifier) {
    val start = state.roundStart
    val remaining by key(start, state.intervalMillis) {
        produceState(state.intervalMillis) {
            if (start != null) {
                while (value > 0) {
                    value = (state.intervalMillis - start.elapsedNow().inWholeMilliseconds).coerceAtLeast(0L)
                    delay(50)
                }
            }
        }
    }
    val tenths = (remaining + 99) / 100
    Metric(
        stringResource(AppResource.String.baspa_play_time),
        stringResource(AppResource.String.baspa_play_seconds, (tenths / 10).toInt(), (tenths % 10).toInt()),
        modifier,
        remaining < 1000,
    )
}

@Composable
private fun Metric(label: String, value: String, modifier: Modifier, urgent: Boolean = false) {
    Surface(modifier, shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surface) {
        Column(
            Modifier.fillMaxHeight().padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text(
                    label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            Text(
                value,
                style = OquTurboType.timer,
                color = if (urgent) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun MistakeOverlay(
    uiState: BaspaGameUiState,
    onRestart: () -> Unit,
    onTrainingContinue: () -> Unit,
) {
    val trainingGoalReached = uiState.isTrainingGoalReached
    GameStateOverlay(
        title =
            when {
                trainingGoalReached -> stringResource(AppResource.String.home_training_goal_reached)
                uiState.isTraining ->
                    stringResource(
                        AppResource.String.home_training_goal_not_reached,
                        requireNotNull(uiState.trainingRequiredScore),
                    )
                else -> stringResource(AppResource.String.baspa_game_try_again)
            },
        supportingText =
            if (trainingGoalReached) {
                stringResource(AppResource.String.home_training_goal_reached_message)
            } else {
                null
            },
        icon = if (trainingGoalReached) Icons.AutoMirrored.Filled.ArrowForward else Icons.Filled.Replay,
        onClick = if (trainingGoalReached) onTrainingContinue else onRestart,
        enabled = !uiState.isTraining || uiState.isTrainingCompletionReady,
        extraContent = {
            MistakeReasonCard(uiState = uiState)
            if (uiState.isNewRecord) {
                Text(
                    text = stringResource(AppResource.String.baspa_game_new_record),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .semantics { liveRegion = LiveRegionMode.Polite },
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
            }
            GameResultCard(
                primaryText = "${stringResource(AppResource.String.baspa_game_score_label)}: ${uiState.score}",
                secondaryText = "${stringResource(AppResource.String.baspa_game_record_label)}: ${uiState.record}",
            )
            uiState.completedCorrectAnswers?.let { completedCorrectAnswers ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = stringResource(AppResource.String.baspa_game_correct_decisions, completedCorrectAnswers),
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = stringResource(AppResource.String.baspa_game_correct_decisions_description),
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        },
    )
}

@Composable
private fun MistakeReasonCard(
    uiState: BaspaGameUiState,
    modifier: Modifier = Modifier,
) {
    val item = uiState.mistakeItemName()
    val rule = uiState.ruleText()
    val message =
        when (requireNotNull(uiState.mistakeReason)) {
            BaspaMistakeReason.IncorrectTap ->
                stringResource(AppResource.String.baspa_game_mistake_incorrect_tap, item, rule)
            BaspaMistakeReason.MissedMatch ->
                stringResource(AppResource.String.baspa_game_mistake_missed_match, item, rule)
        }
    GameFeedback(
        outcome =
            if (uiState.mistakeReason == BaspaMistakeReason.IncorrectTap) GameOutcome.Wrong else GameOutcome.Timeout,
        modifier = modifier,
        detail = message,
    )
}

@Composable
private fun BaspaGameUiState.ruleText(): String =
    when (mode) {
        BaspaGameMode.Categories -> stringResource(mode.ruleResource(), categoryName)
        BaspaGameMode.Letter -> stringResource(mode.ruleResource(), letter)
        BaspaGameMode.WordLength -> stringResource(mode.ruleResource(), wordLength)
        BaspaGameMode.TextColor -> stringResource(mode.ruleResource(), targetColorName)
        else -> stringResource(mode.ruleResource())
    }

@Composable
private fun BaspaGameUiState.mistakeItemName(): String =
    if (mode == BaspaGameMode.TextColor) {
        stringResource(
            AppResource.String.baspa_game_mistake_text_color_item,
            stimulus,
            stimulusColorName,
        )
    } else {
        stimulus
    }

private fun BaspaGameMode.ruleResource(): StringResource =
    when (this) {
        BaspaGameMode.Categories -> AppResource.String.baspa_game_rule_categories
        BaspaGameMode.Letter -> AppResource.String.baspa_game_rule_letter
        BaspaGameMode.WordLength -> AppResource.String.baspa_game_rule_length
        BaspaGameMode.TextColor -> AppResource.String.baspa_game_rule_color
        BaspaGameMode.TrueFalse -> AppResource.String.baspa_game_rule_true
        BaspaGameMode.Math -> AppResource.String.baspa_game_rule_math
        BaspaGameMode.SpeedReading -> AppResource.String.baspa_game_rule_seen
    }

private fun BaspaGameMode.usesCompactStimulusText(): Boolean =
    this == BaspaGameMode.TrueFalse || this == BaspaGameMode.Math

internal fun ColorScheme.stimulusColor(id: String): Color =
    when (id) {
        "red" -> stimulusRed
        "blue" -> stimulusBlue
        "green" -> stimulusGreen
        "yellow" -> stimulusYellow
        "purple" -> stimulusPurple
        else -> onSurface
    }

@Preview(
    name = "Don't Tap — initial",
    widthDp = 390,
    heightDp = 844,
)
@ScreenshotPreview
@Composable
private fun BaspaGameScreenInitialPreview() {
    BaspaGamePreview(
        uiState =
            BaspaGameUiState(
                mode = BaspaGameMode.WordLength,
                wordLength = 4,
                exampleMatch = "book",
                exampleSkip = "sun",
                trainingRequiredScore = 8,
                isRecordLoaded = true,
            ),
    )
}

@Preview(
    name = "Don't Tap — playing",
    widthDp = 390,
    heightDp = 844,
)
@ScreenshotPreview
@Composable
private fun BaspaGameScreenPlayingPreview() {
    BaspaGamePreview(
        uiState =
            BaspaGameUiState(
                mode = BaspaGameMode.Categories,
                stimulus = "CAT",
                categoryName = "animals",
                score = 24,
                record = 57,
                isRecordLoaded = true,
                intervalMillis = 1_500L,
                phase = BaspaGameUiState.Phase.Playing,
            ),
    )
}

@Preview(
    name = "Don't Tap — mistake",
    widthDp = 390,
    heightDp = 844,
)
@ScreenshotPreview
@Composable
private fun BaspaGameScreenMistakePreview() {
    BaspaGamePreview(
        uiState =
            BaspaGameUiState(
                mode = BaspaGameMode.Categories,
                stimulus = "CAR",
                categoryName = "animals",
                shouldTap = false,
                score = 24,
                record = 57,
                isRecordLoaded = true,
                phase = BaspaGameUiState.Phase.Mistake,
                completedCorrectAnswers = 63,
                mistakeReason = BaspaMistakeReason.IncorrectTap,
            ),
    )
}

@Preview(
    name = "Don’t Tap — new record",
    widthDp = 390,
    heightDp = 844,
)
@ScreenshotPreview
@Composable
private fun BaspaGameScreenNewRecordPreview() {
    BaspaGamePreview(
        uiState =
            BaspaGameUiState(
                mode = BaspaGameMode.Categories,
                stimulus = "CAR",
                categoryName = "animals",
                shouldTap = false,
                score = 58,
                record = 58,
                isNewRecord = true,
                isRecordLoaded = true,
                phase = BaspaGameUiState.Phase.Mistake,
                completedCorrectAnswers = 63,
                mistakeReason = BaspaMistakeReason.IncorrectTap,
            ),
    )
}

@Preview(
    name = "Don't Tap — missed match training",
    widthDp = 390,
    heightDp = 844,
    locale = "kk",
)
@ScreenshotPreview
@Composable
private fun BaspaGameScreenMissedMatchTrainingPreview() {
    BaspaGamePreview(
        uiState =
            BaspaGameUiState(
                mode = BaspaGameMode.TextColor,
                stimulus = "ҚЫЗЫЛ",
                targetColorName = "қызыл",
                stimulusColorId = "red",
                stimulusColorName = "қызыл",
                shouldTap = true,
                score = 24,
                record = 57,
                isRecordLoaded = true,
                phase = BaspaGameUiState.Phase.Mistake,
                completedCorrectAnswers = 63,
                mistakeReason = BaspaMistakeReason.MissedMatch,
                trainingRequiredScore = 20,
                isTrainingCompletionReady = true,
            ),
    )
}

@Composable
private fun BaspaGamePreview(uiState: BaspaGameUiState, dark: Boolean = false) {
    OquTurboTheme(darkTheme = dark) {
        BaspaGameScreen(
            uiState = uiState,
            onBackClick = {},
            onPauseClick = {},
            onTap = {},
            onRestart = {},
            onTrainingContinue = {},
        )
    }
}

@Preview(name = "Don't Tap — decisions Mixed", widthDp = 320, heightDp = 640, locale = "en")
@ScreenshotPreview
@Composable
private fun BaspaCorrectDecisionsMixedPreview() {
    BaspaGamePreview(
        uiState =
            BaspaGameUiState(
                mode = BaspaGameMode.Categories,
                stimulus = "CAR",
                categoryName = "animals",
                shouldTap = false,
                score = 2,
                record = 8,
                completedCorrectAnswers = 5,
                isRecordLoaded = true,
                phase = BaspaGameUiState.Phase.Mistake,
                mistakeReason = BaspaMistakeReason.IncorrectTap,
            ),
    )
}

@Preview(name = "Don't Tap — decisions SkipTraining", widthDp = 320, heightDp = 640, locale = "ru")
@ScreenshotPreview
@Composable
private fun BaspaCorrectDecisionsSkipTrainingPreview() {
    BaspaGamePreview(
        uiState =
            BaspaGameUiState(
                mode = BaspaGameMode.Categories,
                stimulus = "МАШИНА",
                categoryName = "животные",
                shouldTap = false,
                score = 0,
                record = 8,
                completedCorrectAnswers = 3,
                isRecordLoaded = true,
                phase = BaspaGameUiState.Phase.Mistake,
                mistakeReason = BaspaMistakeReason.IncorrectTap,
                trainingRequiredScore = 2,
                isTrainingCompletionReady = true,
            ),
    )
}

@Preview(name = "Don't Tap — decisions Qualifying", widthDp = 320, heightDp = 640, locale = "kk")
@ScreenshotPreview
@Composable
private fun BaspaCorrectDecisionsQualifyingPreview() {
    BaspaGamePreview(
        uiState =
            BaspaGameUiState(
                mode = BaspaGameMode.TextColor,
                stimulus = "ҚЫЗЫЛ",
                targetColorName = "қызыл",
                stimulusColorId = "red",
                stimulusColorName = "қызыл",
                shouldTap = true,
                score = 24,
                record = 24,
                completedCorrectAnswers = 123,
                isRecordLoaded = true,
                phase = BaspaGameUiState.Phase.Mistake,
                mistakeReason = BaspaMistakeReason.MissedMatch,
                trainingRequiredScore = 20,
                isTrainingCompletionReady = true,
                isNewRecord = true,
            ),
    )
}

@Preview(name = "Don't Tap — decisions Zero", widthDp = 320, heightDp = 640, locale = "en")
@ScreenshotPreview
@Composable
private fun BaspaCorrectDecisionsZeroPreview() {
    BaspaGamePreview(
        uiState =
            BaspaGameUiState(
                mode = BaspaGameMode.Categories,
                stimulus = "CAR",
                categoryName = "animals",
                shouldTap = false,
                score = 0,
                record = 0,
                completedCorrectAnswers = 0,
                isRecordLoaded = true,
                phase = BaspaGameUiState.Phase.Mistake,
                mistakeReason = BaspaMistakeReason.IncorrectTap,
            ),
    )
}

private val fourLetters =
    BaspaGameUiState(
        mode = BaspaGameMode.WordLength,
        wordLength = 4,
        trainingRequiredScore = 8,
        phase = BaspaGameUiState.Phase.Playing,
        stimulus = "book",
        shouldTap = true,
        isRecordLoaded = true,
    )

@Preview(name = "Four letters Match", widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun BaspaMatchPreview() {
    BaspaGamePreview(fourLetters)
}

@Preview(name = "Four letters Tap", widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun BaspaTapPreview() {
    BaspaGamePreview(
        fourLetters.copy(
            stimulus = "",
            previousStimulus = "book",
            decision = Decision.Tap,
            score = 1,
            intervalMillis = 1900,
        ),
    )
}

@Preview(name = "Four letters Sun", widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun BaspaSunPreview() {
    BaspaGamePreview(
        fourLetters.copy(
            stimulus = "sun",
            shouldTap = false,
            score = 1,
            intervalMillis = 1900,
        ),
    )
}

@Preview(name = "Four letters Skip", widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun BaspaSkipPreview() {
    BaspaGamePreview(
        fourLetters.copy(
            stimulus = "",
            previousStimulus = "sun",
            decision = Decision.Skip,
            shouldTap = false,
            score = 1,
            intervalMillis = 1900,
        ),
    )
}

@Preview(name = "Four letters Paused", widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun BaspaPausedPreview() {
    BaspaGamePreview(
        fourLetters.copy(
            phase = BaspaGameUiState.Phase.Paused,
        ),
    )
}

@Preview(name = "Four letters Compact", widthDp = 320, heightDp = 640, locale = "ru", fontScale = 1.5f)
@ScreenshotPreview
@Composable
private fun BaspaCompactPreview() {
    BaspaGamePreview(
        fourLetters.copy(
            intervalMillis = 900,
        ),
        dark = true,
    )
}

@Preview(name = "Four letters CompactSkip", widthDp = 320, heightDp = 640, locale = "kk", fontScale = 1.5f)
@ScreenshotPreview
@Composable
private fun BaspaCompactSkipPreview() {
    BaspaGamePreview(
        fourLetters.copy(
            stimulus = "",
            previousStimulus = "күн",
            decision = Decision.Skip,
            shouldTap = false,
            intervalMillis = 900,
        ),
        dark = true,
    )
}

@Preview(name = "Four letters Wide", widthDp = 840, heightDp = 640)
@ScreenshotPreview
@Composable
private fun BaspaWidePreview() {
    BaspaGamePreview(
        fourLetters.copy(
            intervalMillis = 900,
        ),
        dark = true,
    )
}

@Preview(name = "Four letters Change", widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun BaspaChangePreview() {
    BaspaGamePreview(
        fourLetters.copy(
            stimulus = "",
            decision = Decision.RuleChange,
            score = 10,
            intervalMillis = 1193,
        ),
    )
}

@Preview(name = "Four letters FalseTap", widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun BaspaFalseTapPreview() {
    BaspaGamePreview(
        fourLetters.copy(
            stimulus = "sun",
            shouldTap = false,
            phase = BaspaGameUiState.Phase.Mistake,
            mistakeReason = BaspaMistakeReason.IncorrectTap,
            completedCorrectAnswers = 2,
            score = 1,
            record = 10,
            isTrainingCompletionReady = true,
        ),
    )
}

@Preview(name = "Four letters Missed", widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun BaspaMissedPreview() {
    BaspaGamePreview(
        fourLetters.copy(
            phase = BaspaGameUiState.Phase.Mistake,
            mistakeReason = BaspaMistakeReason.MissedMatch,
            completedCorrectAnswers = 2,
            score = 1,
            record = 10,
            isTrainingCompletionReady = true,
        ),
    )
}
