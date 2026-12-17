package com.alad1nks.oquturbo.feature.memorygrid.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alad1nks.oquturbo.core.data.model.GameId
import com.alad1nks.oquturbo.core.data.model.GameModeId
import com.alad1nks.oquturbo.core.data.repository.GameActivityRepository
import com.alad1nks.oquturbo.feature.memorygrid.model.MemoryGridGame
import com.alad1nks.oquturbo.feature.memorygrid.model.MemoryGridGameMode
import com.alad1nks.oquturbo.feature.memorygrid.model.MemoryGridPhase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.time.TimeSource

internal class MemoryGridViewModel(
    val mode: MemoryGridGameMode,
    private val activityRepository: GameActivityRepository,
    private val game: MemoryGridGame = MemoryGridGame(mode = mode),
    private val timeSource: TimeSource = TimeSource.Monotonic,
) : ViewModel() {
    private val _uiState = MutableStateFlow(game.state)
    val uiState = _uiState.asStateFlow()
    private var presentationJob: Job? = null
    private var startedAt = timeSource.markNow()
    private var completedDurationMillis: Long? = null
    private var record = 0
    private var interrupted = false
    private var saved: Boolean? = null
    private var sessionRecorded = false
    private var completedWithNewRecord = false
    private var currentAttemptId = 0L

    init {
        viewModelScope.launch {
            activityRepository.observeRecords().catch { emit(emptyList()) }.collect { records ->
                record = maxOf(record, records.bestFor(mode) ?: 0)
                publish()
            }
        }
    }

    fun start() {
        presentationJob?.cancel()
        currentAttemptId++
        startedAt = timeSource.markNow()
        completedDurationMillis = null
        interrupted = false
        saved = null
        sessionRecorded = false
        completedWithNewRecord = false
        game.start()
        publish()
        schedulePresentation()
    }

    fun selectCell(cellIndex: Int) {
        if (interrupted || game.state.phase != MemoryGridPhase.AwaitingInput) return
        game.selectCell(cellIndex)
        if (game.state.phase == MemoryGridPhase.GameOver) {
            completedDurationMillis = startedAt.elapsedNow().inWholeMilliseconds.coerceAtLeast(0)
        }
        publish()
        if (game.state.phase == MemoryGridPhase.GameOver) recordSession()
        if (game.state.phase == MemoryGridPhase.RoundSuccess) {
            scheduleNextRound()
        }
    }

    fun interrupt() {
        if (game.state.phase == MemoryGridPhase.Ready || game.state.phase == MemoryGridPhase.GameOver) return
        presentationJob?.cancel()
        interrupted = true
        publish()
    }

    fun resume() {
        if (!interrupted) return
        interrupted = false
        publish()
        when (game.state.phase) {
            MemoryGridPhase.ShowingSequence -> schedulePresentation()
            MemoryGridPhase.RoundSuccess -> scheduleNextRound()
            else -> Unit
        }
    }

    private fun scheduleNextRound() {
        presentationJob?.cancel()
        presentationJob =
            viewModelScope.launch {
                delay(ROUND_SUCCESS_MILLIS)
                game.continueAfterSuccess()
                publish()
                schedulePresentation()
            }
    }

    private fun schedulePresentation() {
        presentationJob?.cancel()
        presentationJob =
            viewModelScope.launch {
                while (game.state.phase == MemoryGridPhase.ShowingSequence) {
                    delay(game.state.cellPresentationMillis)
                    game.advancePresentation()
                    publish()
                }
            }
    }

    private fun publish() {
        _uiState.value =
            game.state.copy(
                record = record,
                interrupted = interrupted,
                saved = saved,
                isNewRecord = completedWithNewRecord,
                completedDurationMillis = completedDurationMillis,
            )
    }

    private fun recordSession() {
        if (sessionRecorded) return
        sessionRecorded = true
        val finishedState = game.state
        val durationMillis = checkNotNull(completedDurationMillis)
        val isNewRecord = finishedState.score > record
        val completedAttemptId = currentAttemptId
        viewModelScope.launch(start = CoroutineStart.UNDISPATCHED) {
            try {
                withContext(NonCancellable) {
                    val recordedSession =
                        activityRepository.recordCompletedSession(
                            game = GameId.MemoryGrid,
                            mode = mode.activityMode,
                            score = finishedState.score,
                            correctAnswers = finishedState.correctCellCount,
                            durationMillis = durationMillis,
                            isNewRecord = isNewRecord,
                        )
                    record = maxOf(record, recordedSession.score)
                    if (completedAttemptId == currentAttemptId && game.state.phase == MemoryGridPhase.GameOver) {
                        completedWithNewRecord = recordedSession.isNewRecord
                        saved = true
                    }
                    publish()
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                if (completedAttemptId == currentAttemptId) {
                    saved = false
                    publish()
                }
            }
        }
    }

    override fun onCleared() {
        presentationJob?.cancel()
        super.onCleared()
    }

    private companion object {
        const val ROUND_SUCCESS_MILLIS = 500L
    }
}

internal val MemoryGridGameMode.activityMode: GameModeId
    get() =
        when (this) {
            MemoryGridGameMode.Route -> GameModeId.MemoryGridRoute
            MemoryGridGameMode.Reverse -> GameModeId.MemoryGridReverse
            MemoryGridGameMode.Flash -> GameModeId.MemoryGridFlash
        }
