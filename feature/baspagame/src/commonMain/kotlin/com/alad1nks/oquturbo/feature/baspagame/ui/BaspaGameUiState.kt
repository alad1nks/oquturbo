package com.alad1nks.oquturbo.feature.baspagame.ui

import com.alad1nks.oquturbo.core.data.model.DailyTrainingEntry
import com.alad1nks.oquturbo.feature.baspagame.model.BaspaGameMode
import kotlin.time.TimeMark

internal enum class Decision { Tap, Skip, RuleChange }

internal data class BaspaGameUiState(
    val mode: BaspaGameMode,
    val stimulus: String = "",
    val categoryName: String = "",
    val categoryId: String = "animals",
    val letter: String = "",
    val wordLength: Int = 0,
    val targetColorName: String = "",
    val stimulusColorId: String = "",
    val stimulusColorName: String = "",
    val stimulusRoundId: Long = 0L,
    val shouldTap: Boolean = false,
    val decision: Decision? = null,
    val previousStimulus: String = "",
    val roundStart: TimeMark? = null,
    val exampleMatch: String = "",
    val exampleSkip: String = "",
    val score: Int = 0,
    val completedCorrectAnswers: Int? = null,
    val record: Int = 0,
    val isNewRecord: Boolean = false,
    val isRecordLoaded: Boolean = false,
    val intervalMillis: Long = 2_000L,
    val phase: Phase = Phase.Initial,
    val mistakeReason: BaspaMistakeReason? = null,
    val trainingRequiredScore: Int? = null,
    val isTrainingCompletionReady: Boolean = false,
    val trainingNextEntry: DailyTrainingEntry? = null,
) {
    val isTraining: Boolean
        get() = trainingRequiredScore != null

    val isTrainingGoalReached: Boolean
        get() = trainingRequiredScore?.let { score >= it } == true

    enum class Phase { Initial, Playing, Paused, Mistake }
}

internal enum class BaspaMistakeReason {
    IncorrectTap,
    MissedMatch,
}

internal fun BaspaGameUiState.mistakeReasonOnTap(): BaspaMistakeReason? =
    BaspaMistakeReason.IncorrectTap.takeIf {
        phase == BaspaGameUiState.Phase.Playing && stimulus.isNotEmpty() && !shouldTap
    }

internal fun BaspaGameUiState.mistakeReasonOnTimeout(): BaspaMistakeReason? =
    BaspaMistakeReason.MissedMatch.takeIf { shouldTap }

internal fun BaspaGameUiState.isCurrentStimulusRound(roundId: Long): Boolean =
    phase == BaspaGameUiState.Phase.Playing && stimulus.isNotEmpty() && stimulusRoundId == roundId

internal fun BaspaGameUiState.withMistake(
    reason: BaspaMistakeReason,
    sessionInProgress: Boolean,
    correctAnswers: Int,
): BaspaGameUiState =
    if (phase == BaspaGameUiState.Phase.Playing && sessionInProgress) {
        copy(
            phase = BaspaGameUiState.Phase.Mistake,
            mistakeReason = reason,
            completedCorrectAnswers = correctAnswers,
        )
    } else {
        this
    }

internal fun BaspaGameUiState.restartingSession(): BaspaGameUiState =
    copy(
        score = 0,
        completedCorrectAnswers = null,
        intervalMillis = 2_000L,
        phase = BaspaGameUiState.Phase.Playing,
        mistakeReason = null,
        isNewRecord = false,
        isTrainingCompletionReady = false,
        trainingNextEntry = null,
    )
