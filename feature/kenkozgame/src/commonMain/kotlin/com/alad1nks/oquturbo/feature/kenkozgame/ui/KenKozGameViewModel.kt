package com.alad1nks.oquturbo.feature.kenkozgame.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alad1nks.oquturbo.core.data.model.DailyTrainingEntry
import com.alad1nks.oquturbo.core.data.model.GameId
import com.alad1nks.oquturbo.core.data.model.GameModeId
import com.alad1nks.oquturbo.core.data.repository.DailyTrainingRepository
import com.alad1nks.oquturbo.core.data.repository.GameActivityRepository
import com.alad1nks.oquturbo.core.data.repository.KenKozGameRepository
import com.alad1nks.oquturbo.core.ui.component.ExposureTimer
import com.alad1nks.oquturbo.feature.kenkozgame.model.KenKozGameMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

internal class KenKozGameViewModel(
    private val mode: KenKozGameMode,
    private val characters: List<String>,
    private val words: List<String>,
    private val differencePairs: List<Pair<String, String>>,
    private val trainingEntryId: String?,
    trainingRequiredScore: Int?,
    private val kenKozGameRepository: KenKozGameRepository,
    private val gameActivityRepository: GameActivityRepository,
    private val dailyTrainingRepository: DailyTrainingRepository,
    private val timeSource: TimeSource = TimeSource.Monotonic,
) : ViewModel() {
    private val _uiState =
        MutableStateFlow(
            KenKozGameUiState(
                mode = mode,
                trainingRequiredScore = trainingRequiredScore,
            ),
        )
    val uiState = _uiState.asStateFlow()

    private var showingDurationMillis = INITIAL_SHOWING_DURATION_MILLIS
    private var roundJob: Job? = null
    private var sessionStartMark: TimeMark? = null
    private var hasContinuedTraining = false
    private var currentAttemptId = 0L

    init {
        require((trainingEntryId == null) == (trainingRequiredScore == null)) {
            "Wide Eye training id and required score must be provided together"
        }
        require(trainingEntryId == null || trainingEntryId.isNotBlank()) {
            "Wide Eye training id must not be blank"
        }
        require(trainingRequiredScore == null || trainingRequiredScore > 0) {
            "Wide Eye training required score must be positive"
        }
        viewModelScope.launch {
            val storedRecord = kenKozGameRepository.getRecord(mode.name).first() ?: 0
            _uiState.update { it.copy(record = maxOf(it.record, storedRecord)) }
        }
    }

    private val exposure = ExposureTimer(timeSource)
    val exitPending = exposure.paused

    fun onConfirmationChanged(visible: Boolean) {
        val elapsed = exposure.setPaused(visible)
        sessionStartMark = sessionStartMark?.plus(elapsed)
    }

    fun start() {
        currentAttemptId++
        showingDurationMillis = INITIAL_SHOWING_DURATION_MILLIS
        sessionStartMark = timeSource.markNow()
        hasContinuedTraining = false
        _uiState.update(KenKozGameUiState::startingSession)
        startRound()
    }

    fun continueTraining(onContinue: (DailyTrainingEntry?) -> Unit) {
        val state = _uiState.value
        if (!state.isTrainingCompletionReady || hasContinuedTraining) return

        hasContinuedTraining = true
        _uiState.value = state.copy(isTrainingCompletionReady = false)
        onContinue(state.trainingNextEntry)
    }

    fun selectAnswer(answer: String) {
        if (exitPending.value) return
        val state = _uiState.value
        if (state.phase != KenKozGameUiState.Phase.Answering) return

        if (answer == state.correctAnswer) {
            showingDurationMillis = (showingDurationMillis * SPEED_FACTOR_PERCENT) / 100
            _uiState.update { it.copy(score = it.score + 1) }
            startRound()
        } else {
            roundJob?.cancel()
            val durationMillis = sessionStartMark?.elapsedNow()?.inWholeMilliseconds
            sessionStartMark = null
            _uiState.update { it.withMistake(answer).copy(completedDurationMillis = durationMillis) }
            if (durationMillis != null) updateRecord(state.score, durationMillis)
        }
    }

    private fun updateRecord(score: Int, sessionDurationMillis: Long) {
        val completedAttemptId = currentAttemptId
        viewModelScope.launch(start = CoroutineStart.UNDISPATCHED) {
            try {
                withContext(NonCancellable) {
                    val storedRecord =
                        try {
                            kenKozGameRepository.getRecord(mode.name).first() ?: 0
                        } catch (error: CancellationException) {
                            throw error
                        } catch (_: Exception) {
                            null
                        }
                    val recordedSession =
                        gameActivityRepository.recordCompletedSession(
                            game = GameId.WideEye,
                            mode = mode.toGameModeId(),
                            variantId = null,
                            score = score,
                            correctAnswers = score,
                            durationMillis = sessionDurationMillis,
                            isNewRecord = storedRecord != null && score > storedRecord,
                        )
                    updateCompletedAttempt(completedAttemptId) {
                        it.copy(
                            record =
                                if (recordedSession.isNewRecord) {
                                    maxOf(it.record, recordedSession.score)
                                } else {
                                    it.record
                                },
                            isNewRecord = recordedSession.isNewRecord,
                        )
                    }
                    if (recordedSession.isNewRecord) {
                        try {
                            kenKozGameRepository.setRecord(mode.name, recordedSession.score)
                        } catch (error: CancellationException) {
                            throw error
                        } catch (_: Exception) {
                            // Activity persistence remains authoritative for the acknowledgement.
                        }
                    }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                // A failed activity write must not make the completed result unusable.
            }
        }
        trainingEntryId?.let { entryId ->
            viewModelScope.launch(start = CoroutineStart.UNDISPATCHED) {
                try {
                    val plan = withContext(NonCancellable) { dailyTrainingRepository.completeEntry(entryId, score) }
                    updateCompletedAttempt(completedAttemptId) {
                        it.copy(
                            trainingNextEntry = plan.nextEntry,
                            isTrainingCompletionReady = true,
                        )
                    }
                } catch (error: CancellationException) {
                    throw error
                } catch (_: Exception) {
                    // Keep the result usable while leaving training continuation disabled.
                }
            }
        }
    }

    private inline fun updateCompletedAttempt(
        attemptId: Long,
        transform: (KenKozGameUiState) -> KenKozGameUiState,
    ) {
        _uiState.update { state ->
            if (attemptId == currentAttemptId && state.phase == KenKozGameUiState.Phase.Mistake) {
                transform(state)
            } else {
                state
            }
        }
    }

    private fun startRound() {
        roundJob?.cancel()
        val round = createRound()
        _uiState.update {
            it.copy(
                phase = KenKozGameUiState.Phase.Showing,
                showingDurationMillis = showingDurationMillis,
                items = round.items,
                answers = round.answers,
                correctAnswer = round.correctAnswer,
                selectedAnswer = null,
                questionDirection = round.questionDirection,
                wideLineWordIndex = round.wideLineWordIndex,
            )
        }
        scheduleQuestion()
    }

    private fun scheduleQuestion() {
        roundJob?.cancel()
        roundJob =
            viewModelScope.launch {
                exposure.waitForExposure(showingDurationMillis.milliseconds)
                _uiState.update { it.copy(phase = KenKozGameUiState.Phase.Answering) }
            }
    }

    private fun createRound(): Round {
        return when (mode) {
            KenKozGameMode.Characters -> createPositionRound(characters.shuffled().take(4))
            KenKozGameMode.Words -> createPositionRound(words.shuffled().take(4))
            KenKozGameMode.FindDifference -> createFindDifferenceRound()
            KenKozGameMode.WideLine -> createWideLineRound()
        }
    }

    private fun createPositionRound(items: List<String>): Round {
        val direction = KenKozGameUiState.Direction.entries.random()
        val correctAnswer = items[direction.ordinal]
        return Round(
            items = items,
            answers = items.shuffled(),
            correctAnswer = correctAnswer,
            questionDirection = direction,
            wideLineWordIndex = null,
        )
    }

    private fun createFindDifferenceRound(): Round {
        val (regular, different) = differencePairs.random()
        val direction = KenKozGameUiState.Direction.entries.random()
        val items = MutableList(4) { regular }.apply { this[direction.ordinal] = different }
        return Round(
            items = items,
            answers = KenKozGameUiState.Direction.entries.map { it.name },
            correctAnswer = direction.name,
            questionDirection = null,
            wideLineWordIndex = null,
        )
    }

    private fun createWideLineRound(): Round {
        val items = words.shuffled().take(4)
        val wordIndex = items.indices.random()
        return Round(
            items = items,
            answers = items.shuffled(),
            correctAnswer = items[wordIndex],
            questionDirection = null,
            wideLineWordIndex = wordIndex,
        )
    }

    private data class Round(
        val items: List<String>,
        val answers: List<String>,
        val correctAnswer: String,
        val questionDirection: KenKozGameUiState.Direction?,
        val wideLineWordIndex: Int?,
    )

    private fun KenKozGameMode.toGameModeId(): GameModeId =
        when (this) {
            KenKozGameMode.Characters -> GameModeId.WideEyeCharacters
            KenKozGameMode.Words -> GameModeId.WideEyeWords
            KenKozGameMode.FindDifference -> GameModeId.WideEyeFindDifference
            KenKozGameMode.WideLine -> GameModeId.WideEyeWideLine
        }

    private companion object {
        const val INITIAL_SHOWING_DURATION_MILLIS = 2_000L
        const val SPEED_FACTOR_PERCENT = 95L
    }
}
