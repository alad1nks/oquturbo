package com.alad1nks.oquturbo.feature.remembernumber.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.alad1nks.oquturbo.core.data.model.DailyTrainingEntry
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboLayout
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.core.ui.component.AnimatedGameStateOverlay
import com.alad1nks.oquturbo.core.ui.component.AppBackButton
import com.alad1nks.oquturbo.core.ui.component.GameExitHandler
import com.alad1nks.oquturbo.core.ui.component.GameHeader
import com.alad1nks.oquturbo.core.ui.component.GameResultCard
import com.alad1nks.oquturbo.core.ui.component.GameStateOverlay
import com.alad1nks.oquturbo.core.ui.component.appBackground
import com.alad1nks.oquturbo.core.ui.preview.ScreenshotPreview
import com.alad1nks.oquturbo.resources.AppResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun RememberNumberRoute(
    viewModel: RememberNumberViewModel,
    onBackClick: () -> Unit,
    onTrainingContinue: (DailyTrainingEntry?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val focusEvent by viewModel.focusEvent.collectAsState()
    val record by viewModel.record.collectAsState()

    val exitPending by viewModel.exitPending.collectAsState()
    GameExitHandler(
        onConfirmationChanged = viewModel::onConfirmationChanged,
        enabled = uiState is RememberNumberUiState.Reading || uiState is RememberNumberUiState.Writing,
        onExit = onBackClick,
    )
    RememberNumberScreen(
        uiState = uiState,
        focusEvent = focusEvent,
        maxLength = viewModel.maxLength,
        digits = viewModel.digits,
        record = record,
        writeText = viewModel::writeText,
        onStartClick = viewModel::start,
        onBackClick = onBackClick,
        trainingRequiredScore = viewModel.trainingRequiredScore,
        onTrainingContinueClick = { viewModel.continueTraining(onTrainingContinue) },
        modifier = modifier.alpha(if (exitPending) 0f else 1f),
    )
}

@Composable
internal fun RememberNumberScreen(
    uiState: RememberNumberUiState,
    focusEvent: Unit?,
    maxLength: Int,
    record: Int = 0,
    digits: String = "0123456789",
    writeText: ((String) -> String) -> Unit,
    onStartClick: () -> Unit,
    onBackClick: () -> Unit,
    trainingRequiredScore: Int? = null,
    onTrainingContinueClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val focusRequester = remember { FocusRequester() }
    val scoreText = stringResource(AppResource.String.remember_number_game_score, uiState.score)
    val scoreValue = uiState.score.toString()
    val scoreLabel = scoreText.removeSuffix(scoreValue).trimEnd(' ', ':')
    val recordValue = record.toString()
    val recordLabel =
        stringResource(AppResource.String.remember_number_game_record, record)
            .removeSuffix(recordValue)
            .trimEnd(' ', ':')
    val backContentDescription = stringResource(AppResource.String.kenkoz_game_back)
    val overlayState =
        when (uiState) {
            is RememberNumberUiState.Initial,
            is RememberNumberUiState.Mistake,
            -> uiState
            is RememberNumberUiState.Reading,
            is RememberNumberUiState.Writing,
            -> null
        }

    LaunchedEffect(focusEvent, uiState is RememberNumberUiState.Writing) {
        if (focusEvent != null && uiState is RememberNumberUiState.Writing) {
            focusRequester.requestFocus()
        }
    }

    Box(modifier = modifier.fillMaxSize().appBackground()) {
        if (overlayState == null) {
            BoxWithConstraints(
                Modifier.align(Alignment.Center)
                    .widthIn(max = OquTurboLayout.pageMaxWidth)
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = OquTurboLayout.pageGutter, vertical = 8.dp),
            ) {
                val short = maxHeight < 520.dp * LocalDensity.current.fontScale
                val reading = uiState is RememberNumberUiState.Reading
                val prompt =
                    when {
                        !reading -> AppResource.String.remember_number_recall
                        uiState.score > 0 -> AppResource.String.remember_number_next
                        else -> AppResource.String.remember_number_memorize
                    }
                val back: @Composable () -> Unit = {
                    AppBackButton(onClick = onBackClick, contentDescription = backContentDescription)
                }
                val split = !reading && short && maxWidth >= 520.dp
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        if (short) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                back()
                                Text(scoreText, style = MaterialTheme.typography.titleMedium)
                            }
                        } else {
                            GameHeader(
                                scoreLabel = scoreLabel,
                                score = scoreValue,
                                recordLabel = recordLabel,
                                record = recordValue,
                                leadingContent = back,
                            )
                        }
                        val body = Modifier.weight(1f).widthIn(max = OquTurboLayout.playMaxWidth).fillMaxWidth()
                        if (reading && short) {
                            Column(
                                modifier = body,
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                NumberDisplay(
                                    uiState.text,
                                    maxLength,
                                    reading = true,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                Text(
                                    stringResource(prompt),
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                )
                            }
                        } else {
                            Column(
                                modifier = if (reading) body else body.verticalScroll(rememberScrollState()),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                            ) {
                                if (trainingRequiredScore != null) {
                                    Text(
                                        stringResource(
                                            AppResource.String.remember_number_target,
                                            trainingRequiredScore,
                                        ),
                                    )
                                }
                                Text(
                                    stringResource(prompt),
                                    style = MaterialTheme.typography.headlineSmall,
                                    textAlign = TextAlign.Center,
                                )
                                if (reading) {
                                    NumberDisplay(uiState.text, maxLength, reading = true)
                                } else {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        RememberNumberTextField(
                                            value = uiState.text,
                                            onEdit = writeText,
                                            maxLength = maxLength,
                                            modifier = Modifier.focusRequester(focusRequester),
                                        )
                                        if (!split) RememberNumberKeypad(writeText)
                                    }
                                }
                            }
                        }
                    }
                    if (split) {
                        RememberNumberKeypad(
                            onEdit = writeText,
                            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                        )
                    }
                }
            }
        }
        AnimatedGameStateOverlay(
            state = overlayState,
            modifier = Modifier.fillMaxSize(),
        ) { displayedOverlayState ->
            val displayedMistake = displayedOverlayState as? RememberNumberUiState.Mistake
            val isTrainingResult = displayedMistake != null && trainingRequiredScore != null
            val isTrainingGoalReached =
                displayedMistake != null &&
                    trainingRequiredScore != null &&
                    displayedMistake.score >= trainingRequiredScore

            GameStateOverlay(
                title =
                    when {
                        displayedOverlayState is RememberNumberUiState.Initial ->
                            stringResource(AppResource.String.remember_number_game_start)
                        isTrainingGoalReached ->
                            stringResource(AppResource.String.home_training_goal_reached)
                        isTrainingResult ->
                            stringResource(
                                AppResource.String.home_training_goal_not_reached,
                                trainingRequiredScore,
                            )
                        else -> stringResource(AppResource.String.remember_number_game_try_again)
                    },
                supportingText =
                    if (isTrainingGoalReached) {
                        stringResource(AppResource.String.home_training_goal_reached_message)
                    } else {
                        null
                    },
                icon =
                    when {
                        displayedOverlayState is RememberNumberUiState.Initial -> Icons.Default.PlayArrow
                        isTrainingGoalReached -> Icons.AutoMirrored.Filled.ArrowForward
                        else -> Icons.Default.Replay
                    },
                onClick = if (isTrainingGoalReached) onTrainingContinueClick else onStartClick,
                enabled = !isTrainingResult || displayedMistake.isTrainingResultReady,
                modifier = Modifier.fillMaxSize(),
                extraContent = {
                    if (displayedOverlayState is RememberNumberUiState.Initial) {
                        Text(
                            stringResource(AppResource.String.remember_number_menu_subtitle),
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            stringResource(AppResource.String.remember_number_auto_check),
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            stringResource(AppResource.String.remember_number_configuration, maxLength, digits),
                            textAlign = TextAlign.Center,
                        )
                        Text(stringResource(AppResource.String.remember_number_game_record, record))
                        if (trainingRequiredScore != null) {
                            Text(stringResource(AppResource.String.remember_number_target, trainingRequiredScore))
                        }
                    }
                    if (displayedMistake != null) {
                        val comparison = displayedMistake.answerComparisonOrNull()
                        if (comparison != null) {
                            RememberNumberAnswerCard(
                                comparison = comparison,
                                submittedLabel =
                                    stringResource(
                                        AppResource.String.remember_number_game_your_answer,
                                    ),
                                submittedDescription =
                                    stringResource(
                                        AppResource.String.remember_number_game_your_answer_description,
                                        comparison.submitted.digitSpacedValue,
                                    ),
                                correctLabel =
                                    stringResource(
                                        AppResource.String.remember_number_game_correct_answer,
                                    ),
                                correctDescription =
                                    stringResource(
                                        AppResource.String.remember_number_game_correct_answer_description,
                                        comparison.correct.digitSpacedValue,
                                    ),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        if (uiState is RememberNumberUiState.Mistake && uiState.isNewRecord) {
                            Text(
                                text = stringResource(AppResource.String.remember_number_game_new_record),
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
                            primaryText =
                                stringResource(
                                    AppResource.String.remember_number_game_score,
                                    displayedMistake.score,
                                ),
                            secondaryText =
                                stringResource(
                                    AppResource.String.remember_number_game_record,
                                    displayedMistake.record,
                                ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        displayedMistake.completedDurationMillis?.let { duration ->
                            Text(
                                text =
                                    stringResource(
                                        AppResource.String.remember_number_result_duration,
                                        rememberNumberDurationText(duration),
                                    ),
                                modifier = Modifier.fillMaxWidth(),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                },
            )
        }

        if (overlayState != null) {
            AppBackButton(
                onClick = onBackClick,
                contentDescription = backContentDescription,
                modifier =
                    Modifier
                        .align(Alignment.TopStart)
                        .statusBarsPadding()
                        .padding(start = 24.dp, top = 8.dp),
            )
        }
    }
}

@Preview(
    name = "Number Sprint â€” initial",
    widthDp = 390,
    heightDp = 844,
    showBackground = true,
)
@ScreenshotPreview
@Composable
private fun RememberNumberScreenInitialPreview() {
    OquTurboTheme {
        RememberNumberScreen(
            uiState = RememberNumberUiState.Initial(),
            focusEvent = null,
            maxLength = 4,
            writeText = {},
            onStartClick = {},
            onBackClick = {},
        )
    }
}

@Preview(
    name = "Number Sprint â€” reading",
    widthDp = 390,
    heightDp = 844,
    showBackground = true,
)
@ScreenshotPreview
@Composable
private fun RememberNumberScreenReadingPreview() {
    OquTurboTheme {
        RememberNumberScreen(
            uiState = RememberNumberUiState.Reading(text = "1334", score = 4),
            focusEvent = null,
            maxLength = 4,
            writeText = {},
            onStartClick = {},
            onBackClick = {},
        )
    }
}

@Preview(
    name = "Number Sprint â€” writing",
    widthDp = 390,
    heightDp = 844,
    showBackground = true,
)
@ScreenshotPreview
@Composable
private fun RememberNumberScreenWritingPreview() {
    OquTurboTheme {
        RememberNumberScreen(
            uiState = RememberNumberUiState.Writing(text = "12", score = 4),
            focusEvent = null,
            maxLength = 4,
            writeText = {},
            onStartClick = {},
            onBackClick = {},
        )
    }
}

@Preview(
    name = "Number Sprint â€” mistake",
    widthDp = 390,
    heightDp = 844,
    showBackground = true,
)
@ScreenshotPreview
@Composable
private fun RememberNumberScreenMistakePreview() {
    OquTurboTheme {
        RememberNumberScreen(
            uiState = RememberNumberUiState.Mistake(text = "5381", score = 4, correctText = "5831", record = 7),
            focusEvent = null,
            maxLength = 4,
            writeText = {},
            onStartClick = {},
            onBackClick = {},
        )
    }
}

@Preview(
    name = "Number Sprint â€” new record",
    widthDp = 390,
    heightDp = 844,
    showBackground = true,
)
@ScreenshotPreview
@Composable
private fun RememberNumberScreenNewRecordPreview() {
    OquTurboTheme {
        RememberNumberScreen(
            uiState =
                RememberNumberUiState.Mistake(
                    text = "1234",
                    score = 8,
                    correctText = "1334",
                    record = 8,
                    isNewRecord = true,
                ),
            focusEvent = null,
            maxLength = 4,
            record = 8,
            writeText = {},
            onStartClick = {},
            onBackClick = {},
        )
    }
}

@Preview(
    name = "Number Sprint â€” 10-digit mistake",
    widthDp = 390,
    heightDp = 1000,
    showBackground = true,
)
@ScreenshotPreview
@Composable
private fun RememberNumberScreenTenDigitMistakePreview() {
    OquTurboTheme {
        RememberNumberScreen(
            uiState =
                RememberNumberUiState.Mistake(
                    text = "0123456789",
                    score = 8,
                    correctText = "9123456780",
                    record = 12,
                ),
            focusEvent = null,
            maxLength = 10,
            writeText = {},
            onStartClick = {},
            onBackClick = {},
        )
    }
}

@Composable
internal fun rememberNumberDurationText(durationMillis: Long): String =
    when (val parts = rememberNumberDurationDisplayParts(durationMillis)) {
        RememberNumberDurationDisplayParts.LessThanOneSecond ->
            stringResource(AppResource.String.remember_number_duration_less_than_one_second)
        is RememberNumberDurationDisplayParts.Seconds ->
            pluralStringResource(
                AppResource.Plural.remember_number_duration_seconds,
                parts.seconds.rememberNumberPluralQuantity(),
                parts.seconds,
            )
        is RememberNumberDurationDisplayParts.MinutesSeconds -> {
            val minutes =
                pluralStringResource(
                    AppResource.Plural.remember_number_duration_minutes,
                    parts.minutes.rememberNumberPluralQuantity(),
                    parts.minutes,
                )
            val seconds = parts.seconds
            stringResource(
                AppResource.String.remember_number_duration_minutes_seconds,
                minutes,
                pluralStringResource(
                    AppResource.Plural.remember_number_duration_seconds,
                    seconds.rememberNumberPluralQuantity(),
                    seconds,
                ),
            )
        }
    }

@Preview(name = "Number Sprint â€” duration Ordinary", widthDp = 390, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun RememberNumberDurationOrdinaryPreview() {
    OquTurboTheme {
        RememberNumberScreen(
            uiState =
                RememberNumberUiState.Mistake(
                    text = "1234",
                    correctText = "1334",
                    score = 4,
                    record = 7,
                    isNewRecord = false,
                    isTrainingResultReady = true,
                    completedDurationMillis = 65_999,
                ),
            focusEvent = null,
            maxLength = 4,
            record = 7,
            trainingRequiredScore = null,
            writeText = {},
            onStartClick = {},
            onBackClick = {},
        )
    }
}

@Preview(name = "Number Sprint â€” duration Subsecond", widthDp = 390, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun RememberNumberDurationSubsecondPreview() {
    OquTurboTheme {
        RememberNumberScreen(
            uiState =
                RememberNumberUiState.Mistake(
                    text = "1010",
                    correctText = "1110",
                    score = 0,
                    record = 0,
                    isNewRecord = false,
                    isTrainingResultReady = true,
                    completedDurationMillis = 999,
                ),
            focusEvent = null,
            maxLength = 4,
            record = 0,
            trainingRequiredScore = null,
            writeText = {},
            onStartClick = {},
            onBackClick = {},
        )
    }
}

@Preview(name = "Number Sprint â€” duration ExactMinute", widthDp = 390, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun RememberNumberDurationExactMinutePreview() {
    OquTurboTheme {
        RememberNumberScreen(
            uiState =
                RememberNumberUiState.Mistake(
                    text = "1234",
                    correctText = "1334",
                    score = 8,
                    record = 8,
                    isNewRecord = true,
                    isTrainingResultReady = true,
                    completedDurationMillis = 60_000,
                ),
            focusEvent = null,
            maxLength = 4,
            record = 8,
            trainingRequiredScore = null,
            writeText = {},
            onStartClick = {},
            onBackClick = {},
        )
    }
}

@Preview(name = "Number Sprint â€” duration CompactRussian", widthDp = 320, heightDp = 1100, locale = "ru")
@ScreenshotPreview
@Composable
private fun RememberNumberDurationCompactRussianPreview() {
    OquTurboTheme {
        RememberNumberScreen(
            uiState =
                RememberNumberUiState.Mistake(
                    text = "0123456789",
                    correctText = "9123456780",
                    score = 8,
                    record = 12,
                    isNewRecord = false,
                    isTrainingResultReady = true,
                    completedDurationMillis = 740_725_000,
                ),
            focusEvent = null,
            maxLength = 10,
            record = 12,
            trainingRequiredScore = null,
            writeText = {},
            onStartClick = {},
            onBackClick = {},
        )
    }
}

@Preview(name = "Number Sprint â€” duration CompactKazakhReached", widthDp = 320, heightDp = 1100, locale = "kk")
@ScreenshotPreview
@Composable
private fun RememberNumberDurationCompactKazakhReachedPreview() {
    OquTurboTheme {
        RememberNumberScreen(
            uiState =
                RememberNumberUiState.Mistake(
                    text = "0123456789",
                    correctText = "9123456780",
                    score = 8,
                    record = 12,
                    isNewRecord = false,
                    isTrainingResultReady = true,
                    completedDurationMillis = Long.MAX_VALUE,
                ),
            focusEvent = null,
            maxLength = 10,
            record = 12,
            trainingRequiredScore = 5,
            writeText = {},
            onStartClick = {},
            onBackClick = {},
        )
    }
}

@Preview(name = "Number Sprint â€” duration TrainingPending", widthDp = 320, heightDp = 1000, locale = "ru")
@ScreenshotPreview
@Composable
private fun RememberNumberDurationTrainingPendingPreview() {
    OquTurboTheme {
        RememberNumberScreen(
            uiState =
                RememberNumberUiState.Mistake(
                    text = "1010",
                    correctText = "1110",
                    score = 0,
                    record = 3,
                    isNewRecord = false,
                    isTrainingResultReady = false,
                    completedDurationMillis = 1_999,
                ),
            focusEvent = null,
            maxLength = 4,
            record = 3,
            trainingRequiredScore = 5,
            writeText = {},
            onStartClick = {},
            onBackClick = {},
        )
    }
}

@Preview(name = "Long recall", widthDp = 320, heightDp = 844, locale = "kk", fontScale = 1.5f)
@ScreenshotPreview
@Composable
private fun LongRecallPreview() {
    OquTurboTheme(darkTheme = true) {
        RememberNumberScreen(
            uiState = RememberNumberUiState.Writing("0123456", 1),
            focusEvent = null,
            maxLength = 10,
            writeText = {},
            onStartClick = {},
            onBackClick = {},
        )
    }
}

@Preview(name = "Long stimulus", widthDp = 800, heightDp = 360, locale = "ru")
@ScreenshotPreview
@Composable
private fun LongStimulusPreview() {
    OquTurboTheme {
        RememberNumberScreen(
            uiState = RememberNumberUiState.Reading("0123456789", 0),
            focusEvent = null,
            maxLength = 10,
            writeText = {},
            onStartClick = {},
            onBackClick = {},
        )
    }
}

@Preview(name = "Landscape recall", widthDp = 800, heightDp = 320, locale = "en")
@ScreenshotPreview
@Composable
private fun LandscapeRecallPreview() {
    OquTurboTheme {
        RememberNumberScreen(
            uiState = RememberNumberUiState.Writing("03", 1),
            focusEvent = null,
            maxLength = 4,
            trainingRequiredScore = 12,
            writeText = {},
            onStartClick = {},
            onBackClick = {},
        )
    }
}
