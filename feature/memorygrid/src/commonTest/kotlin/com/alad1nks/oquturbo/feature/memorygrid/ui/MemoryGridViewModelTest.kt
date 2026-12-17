package com.alad1nks.oquturbo.feature.memorygrid.ui

import androidx.lifecycle.ViewModelStore
import com.alad1nks.oquturbo.core.data.model.GameId
import com.alad1nks.oquturbo.core.data.model.GameModeId
import com.alad1nks.oquturbo.core.data.repository.GameActivityRepository
import com.alad1nks.oquturbo.core.storage.common.Storage
import com.alad1nks.oquturbo.feature.memorygrid.model.MemoryGridGame
import com.alad1nks.oquturbo.feature.memorygrid.model.MemoryGridGameMode
import com.alad1nks.oquturbo.feature.memorygrid.model.MemoryGridPhase
import com.alad1nks.oquturbo.feature.memorygrid.model.MemoryGridSequenceGenerator
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class MemoryGridViewModelTest {
    @Test
    fun reverseHistoryAndCancelledReplayUseOnlyCompletedSessions() =
        runTest {
            withTestMain {
                val storage = RecordingStorage()
                val repository = GameActivityRepository(storage)
                for (score in listOf(8, 10)) {
                    repository.recordCompletedSession(
                        game = GameId.MemoryGrid,
                        mode = GameModeId.MemoryGridReverse,
                        score = score,
                        durationMillis = 42_000,
                        isNewRecord = true,
                    )
                }
                val viewModel = createViewModel(MemoryGridGameMode.Reverse, repository)
                val store = ViewModelStore()
                store.put("reverse", viewModel)
                runCurrent()
                assertEquals(10, viewModel.uiState.value.record)
                viewModel.start()
                for (length in 3..13) {
                    advanceTimeBy(length * MemoryGridGame.presentationMillisFor(length))
                    runCurrent()
                    assertEquals(MemoryGridPhase.AwaitingInput, viewModel.uiState.value.phase)
                    if (length == 13) break
                    (length - 1 downTo 0).forEach(viewModel::selectCell)
                    advanceTimeBy(500)
                    runCurrent()
                }
                assertEquals(10, viewModel.uiState.value.record)
                viewModel.selectCell(0)
                runCurrent()
                assertEquals(true, viewModel.uiState.value.saved)
                assertTrue(viewModel.uiState.value.isNewRecord)
                val sessions = repository.observeSessions().first()
                assertEquals(listOf(8, 10, 12), sessions.map { it.score })
                assertTrue(sessions.all { it.mode == GameModeId.MemoryGridReverse })
                assertEquals(75, sessions.last().correctAnswers)
                viewModel.start()
                assertEquals(12, viewModel.uiState.value.record)
                store.clear()
                runCurrent()
                assertEquals(3, storage.gameSessionWriteCount)
                assertNull(storage.getDailyTrainingJson().first())
            }
        }

    @Test
    fun interruptedWatchAndPartialInputStayFrozenUntilResume() =
        runTest {
            withTestMain {
                val storage = RecordingStorage()
                val viewModel = createViewModel(repository = GameActivityRepository(storage))
                viewModel.start()
                viewModel.interrupt()
                advanceTimeBy(5_000)
                assertTrue(viewModel.uiState.value.interrupted)
                assertEquals(0, viewModel.uiState.value.presentationIndex)
                viewModel.resume()
                advanceTimeBy(2_100)
                runCurrent()
                viewModel.selectCell(0)
                viewModel.interrupt()
                viewModel.selectCell(8)
                assertEquals(listOf(0), viewModel.uiState.value.input)
                viewModel.resume()
                viewModel.selectCell(1)
                viewModel.selectCell(2)
                assertEquals(3, viewModel.uiState.value.score)
                assertEquals(0, viewModel.uiState.value.record)
                viewModel.interrupt()
                advanceTimeBy(1_000)
                assertEquals(MemoryGridPhase.RoundSuccess, viewModel.uiState.value.phase)
                viewModel.resume()
                advanceTimeBy(500)
                runCurrent()
                assertEquals(MemoryGridPhase.ShowingSequence, viewModel.uiState.value.phase)
                assertEquals(0, storage.gameSessionWriteAttempts)
                viewModel.interrupt()
            }
        }

    @Test
    fun delayedReverseBestReachesReplayWithoutRestoringPreviousResult() =
        runTest {
            withTestMain {
                val gate = CompletableDeferred<Unit>()
                val storage = RecordingStorage(gate)
                val repository = GameActivityRepository(storage)
                val mode = MemoryGridGameMode.Reverse
                val viewModel = createViewModel(mode, repository)
                completeOneRoundThenFail(viewModel, mode)
                assertEquals(0, viewModel.uiState.value.record)
                viewModel.start()
                gate.complete(Unit)
                runCurrent()
                assertEquals(3, viewModel.uiState.value.record)
                assertNull(viewModel.uiState.value.saved)
                assertFalse(viewModel.uiState.value.isNewRecord)
                val records = repository.observeRecords().first()
                assertEquals(3, records.bestFor(mode))
                assertNull(records.bestFor(MemoryGridGameMode.Route))
                assertNull(records.bestFor(MemoryGridGameMode.Flash))
                viewModel.interrupt()
                assertEquals(1, storage.gameSessionWriteCount)
            }
        }

    @Test
    fun confirmedRecordShowsAcknowledgementAndPreservesSessionPayload() =
        runTest {
            withTestMain {
                val storage = RecordingStorage()
                val repository = GameActivityRepository(storage)
                val viewModel = createViewModel(repository = repository)
                runCurrent()

                completeOneRoundThenFail(viewModel)
                runCurrent()

                val session = repository.observeSessions().first().single()
                assertEquals(GameId.MemoryGrid, session.game)
                assertEquals(GameModeId.MemoryGridRoute, session.mode)
                assertEquals(3, session.score)
                assertEquals(5, session.correctAnswers)
                assertEquals(session.correctAnswers, viewModel.uiState.value.correctCellCount)
                assertEquals(session.durationMillis, viewModel.uiState.value.completedDurationMillis)
                assertTrue(session.isNewRecord)
                assertTrue(viewModel.uiState.value.isNewRecord)
                assertEquals(1, storage.gameSessionWriteCount)
            }
        }

    @Test
    fun repositoryRejectedRecordDoesNotShowAcknowledgement() =
        runTest {
            withTestMain {
                val storage = RecordingStorage()
                val repository = GameActivityRepository(storage)
                val viewModel = createViewModel(repository = repository)
                runCurrent()
                repository.recordCompletedSession(
                    game = GameId.MemoryGrid,
                    mode = GameModeId.MemoryGridRoute,
                    score = 10,
                    durationMillis = 1,
                    isNewRecord = true,
                )

                completeOneRoundThenFail(viewModel)
                runCurrent()

                val sessions = repository.observeSessions().first()
                assertEquals(2, sessions.size)
                assertFalse(sessions.last().isNewRecord)
                assertFalse(viewModel.uiState.value.isNewRecord)
            }
        }

    @Test
    fun acknowledgementRemainsAbsentWhilePersistenceIsPending() =
        runTest {
            withTestMain {
                val gate = CompletableDeferred<Unit>()
                val storage = RecordingStorage(gate)
                val viewModel = createViewModel(repository = GameActivityRepository(storage))
                runCurrent()

                completeOneRoundThenFail(viewModel)
                runCurrent()

                assertTrue(storage.sessionWriteStarted.isCompleted)
                assertEquals(MemoryGridPhase.GameOver, viewModel.uiState.value.phase)
                assertFalse(viewModel.uiState.value.isNewRecord)
                assertEquals(0, storage.gameSessionWriteCount)
                assertEquals(5_260L, viewModel.uiState.value.completedDurationMillis)
                assertEquals(5, viewModel.uiState.value.correctCellCount)
                assertEquals(1, storage.gameSessionWriteAttempts)
                assertEquals(5_260L, viewModel.uiState.value.completedDurationMillis)
                advanceTimeBy(60_000)
                viewModel.selectCell(7)
                assertEquals(5_260L, viewModel.uiState.value.completedDurationMillis)

                gate.complete(Unit)
                runCurrent()
                assertTrue(viewModel.uiState.value.isNewRecord)
                assertEquals(5, viewModel.uiState.value.correctCellCount)
                assertEquals(1, storage.gameSessionWriteCount)
            }
        }

    @Test
    fun persistenceFailureKeepsGameOverUsableAndRetryStartsCleanAttempt() =
        runTest {
            withTestMain {
                val storage =
                    RecordingStorage(
                        sessionWriteFailure = IllegalStateException("write failed"),
                    )
                val viewModel = createViewModel(repository = GameActivityRepository(storage))
                runCurrent()

                completeOneRoundThenFail(viewModel)
                runCurrent()

                assertTrue(storage.sessionWriteStarted.isCompleted)
                assertEquals(0, storage.gameSessionWriteCount)
                assertEquals(5_260L, viewModel.uiState.value.completedDurationMillis)
                assertEquals(5, viewModel.uiState.value.correctCellCount)
                assertEquals(1, storage.gameSessionWriteAttempts)
                assertEquals(MemoryGridPhase.GameOver, viewModel.uiState.value.phase)
                assertFalse(viewModel.uiState.value.isNewRecord)

                viewModel.start()

                val replayState = viewModel.uiState.value
                assertEquals(MemoryGridPhase.ShowingSequence, replayState.phase)
                assertNull(replayState.completedDurationMillis)
                assertEquals(0, replayState.score)
                assertEquals(0, replayState.correctCellCount)
                assertTrue(replayState.input.isEmpty())
                assertFalse(replayState.isNewRecord)
                advanceTimeBy(2_100)
                runCurrent()
                viewModel.selectCell(8)
                runCurrent()
                assertEquals(MemoryGridPhase.GameOver, viewModel.uiState.value.phase)
                assertEquals(0, viewModel.uiState.value.correctCellCount)
                assertEquals(2, storage.gameSessionWriteAttempts)
                assertFalse(viewModel.uiState.value.isNewRecord)
            }
        }

    @Test
    fun retrySynchronouslyClearsAcknowledgement() =
        runTest {
            withTestMain {
                val viewModel = createViewModel(repository = GameActivityRepository(RecordingStorage()))
                runCurrent()
                completeOneRoundThenFail(viewModel)
                runCurrent()
                assertTrue(viewModel.uiState.value.isNewRecord)

                viewModel.start()

                assertFalse(viewModel.uiState.value.isNewRecord)
                assertEquals(MemoryGridPhase.ShowingSequence, viewModel.uiState.value.phase)
                advanceTimeBy(2_100)
                runCurrent()
                viewModel.selectCell(8)
                runCurrent()
            }
        }

    @Test
    fun lateCompletionCannotMutateReplayOrLaterGameOver() =
        runTest {
            withTestMain {
                val gate = CompletableDeferred<Unit>()
                val storage = RecordingStorage(gate)
                val repository = GameActivityRepository(storage)
                val viewModel = createViewModel(repository = repository)
                runCurrent()

                completeOneRoundThenFail(viewModel)
                runCurrent()
                assertFalse(viewModel.uiState.value.isNewRecord)

                viewModel.start()
                assertFalse(viewModel.uiState.value.isNewRecord)
                advanceTimeBy(123)
                completeCurrentAttemptOneRoundThenFail(viewModel)
                runCurrent()
                assertEquals(5_383L, viewModel.uiState.value.completedDurationMillis)
                assertFalse(viewModel.uiState.value.isNewRecord)

                gate.complete(Unit)
                runCurrent()

                val sessions = repository.observeSessions().first()
                assertEquals(2, sessions.size)
                assertEquals(listOf(5_260L, 5_383L), sessions.map { it.durationMillis })
                assertEquals(5_383L, viewModel.uiState.value.completedDurationMillis)
                assertTrue(sessions.first().isNewRecord)
                assertFalse(sessions.last().isNewRecord)
                assertEquals(MemoryGridPhase.GameOver, viewModel.uiState.value.phase)
                assertFalse(viewModel.uiState.value.isNewRecord)
            }
        }

    @Test
    fun repeatedTerminalInputWritesSessionExactlyOnce() =
        runTest {
            withTestMain {
                val storage = RecordingStorage()
                val viewModel = createViewModel(repository = GameActivityRepository(storage))
                runCurrent()

                completeOneRoundThenFail(viewModel)
                viewModel.selectCell(7)
                viewModel.selectCell(6)
                runCurrent()

                assertEquals(1, storage.gameSessionWriteCount)
            }
        }

    @Test
    fun allModesKeepTheirSeriesAndScoreSemantics() =
        runTest {
            withTestMain {
                val expectations =
                    listOf(
                        Triple(MemoryGridGameMode.Route, GameModeId.MemoryGridRoute, 3),
                        Triple(MemoryGridGameMode.Reverse, GameModeId.MemoryGridReverse, 3),
                        Triple(MemoryGridGameMode.Flash, GameModeId.MemoryGridFlash, 1),
                    )

                expectations.forEach { (mode, expectedMode, expectedScore) ->
                    val storage = RecordingStorage()
                    val repository = GameActivityRepository(storage)
                    val viewModel = createViewModel(mode = mode, repository = repository)
                    runCurrent()

                    completeOneRoundThenFail(viewModel, mode)
                    runCurrent()

                    val session = repository.observeSessions().first().single()
                    assertEquals(expectedMode, session.mode)
                    assertEquals(expectedScore, session.score)
                    assertEquals(5, session.correctAnswers)
                    assertEquals(session.correctAnswers, viewModel.uiState.value.correctCellCount)
                    assertEquals(if (mode == MemoryGridGameMode.Flash) 3_265L else 5_260L, session.durationMillis)
                    assertEquals(session.durationMillis, viewModel.uiState.value.completedDurationMillis)
                }
            }
        }

    @Test
    fun unfinishedAttemptsNeverWriteAndLateSaveCannotRestoreDurationDuringRetry() =
        runTest {
            withTestMain {
                val gate = CompletableDeferred<Unit>()
                val storage = RecordingStorage(gate)
                val repository = GameActivityRepository(storage)
                val viewModel = createViewModel(repository = repository)
                assertNull(viewModel.uiState.value.completedDurationMillis)
                viewModel.start()
                advanceTimeBy(2_100)
                runCurrent()
                assertNull(viewModel.uiState.value.completedDurationMillis)
                assertEquals(0, storage.gameSessionWriteAttempts)
                viewModel.start()
                assertEquals(0, storage.gameSessionWriteAttempts)
                advanceTimeBy(2_100)
                runCurrent()
                viewModel.selectCell(8)
                assertEquals(2_100L, viewModel.uiState.value.completedDurationMillis)
                viewModel.start()
                gate.complete(Unit)
                runCurrent()
                assertNull(viewModel.uiState.value.completedDurationMillis)
                advanceTimeBy(2_100)
                runCurrent()
                viewModel.selectCell(8)
                runCurrent()
                assertEquals(2, storage.gameSessionWriteCount)
            }
        }

    @Test
    fun lateRecordLoadingPreservesCapturedDuration() =
        runTest {
            withTestMain {
                val gate = CompletableDeferred<Unit>()
                val storage = RecordingStorage(sessionReadGate = gate)
                val repository = GameActivityRepository(storage)
                val viewModel = createViewModel(repository = repository)
                completeOneRoundThenFail(viewModel)
                assertEquals(5_260L, viewModel.uiState.value.completedDurationMillis)
                advanceTimeBy(30_000)
                gate.complete(Unit)
                runCurrent()
                assertEquals(5_260L, viewModel.uiState.value.completedDurationMillis)
                assertEquals(5_260L, repository.observeSessions().first().single().durationMillis)
            }
        }

    @Test
    fun leavingBeforeTerminalSelectionDoesNotRecordActivity() =
        runTest {
            withTestMain {
                val storage = RecordingStorage()
                val viewModel = createViewModel(repository = GameActivityRepository(storage))
                val store = ViewModelStore()
                store.put("memory-grid", viewModel)
                viewModel.start()
                advanceTimeBy(2_100)
                runCurrent()
                viewModel.selectCell(0)
                store.clear()
                advanceTimeBy(30_000)
                runCurrent()
                assertEquals(0, storage.gameSessionWriteAttempts)
                assertNull(viewModel.uiState.value.completedDurationMillis)
            }
        }

    private suspend fun TestScope.withTestMain(block: suspend TestScope.() -> Unit) {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            block()
        } finally {
            Dispatchers.resetMain()
        }
    }

    private fun TestScope.completeOneRoundThenFail(
        viewModel: MemoryGridViewModel,
        mode: MemoryGridGameMode = MemoryGridGameMode.Route,
    ) {
        viewModel.start()
        completeCurrentAttemptOneRoundThenFail(viewModel, mode)
    }

    private fun TestScope.completeCurrentAttemptOneRoundThenFail(
        viewModel: MemoryGridViewModel,
        mode: MemoryGridGameMode = MemoryGridGameMode.Route,
    ) {
        advanceTimeBy(2_100)
        runCurrent()
        val firstRoundInput =
            when (mode) {
                MemoryGridGameMode.Route,
                MemoryGridGameMode.Flash,
                -> listOf(0, 1, 2)
                MemoryGridGameMode.Reverse -> listOf(2, 1, 0)
            }
        firstRoundInput.forEach(viewModel::selectCell)
        assertEquals(MemoryGridPhase.RoundSuccess, viewModel.uiState.value.phase)

        advanceTimeBy(500)
        runCurrent()
        advanceTimeBy(if (mode == MemoryGridGameMode.Flash) 665 else 2_660)
        runCurrent()
        assertEquals(MemoryGridPhase.AwaitingInput, viewModel.uiState.value.phase)
        val finalRoundInput = if (mode == MemoryGridGameMode.Reverse) listOf(3, 2) else listOf(0, 1)
        finalRoundInput.forEach(viewModel::selectCell)
        viewModel.selectCell(8)
        assertEquals(MemoryGridPhase.GameOver, viewModel.uiState.value.phase)
    }

    private fun TestScope.createViewModel(
        mode: MemoryGridGameMode = MemoryGridGameMode.Route,
        repository: GameActivityRepository,
    ): MemoryGridViewModel {
        val generator =
            MemoryGridSequenceGenerator { _, length, _ ->
                (0 until length).toList()
            }
        return MemoryGridViewModel(
            mode = mode,
            activityRepository = repository,
            timeSource = testScheduler.timeSource,
            game = MemoryGridGame(sequenceGenerator = generator, mode = mode),
        )
    }

    private class RecordingStorage(
        private val sessionWriteGate: CompletableDeferred<Unit>? = null,
        private val sessionWriteFailure: Exception? = null,
        private val sessionReadGate: CompletableDeferred<Unit>? = null,
    ) : Storage {
        private val darkTheme = MutableStateFlow<Boolean?>(null)
        private val languageCode = MutableStateFlow<String?>(null)
        private val soundEnabled = MutableStateFlow<Boolean?>(null)
        private val vibrationEnabled = MutableStateFlow<Boolean?>(null)
        private val remindersEnabled = MutableStateFlow<Boolean?>(null)
        private val gameSessionsJson = MutableStateFlow<String?>(null)
        private val dailyTrainingJson = MutableStateFlow<String?>(null)
        private val dailyTrainingProgressJson = MutableStateFlow<String?>(null)
        private val profilePreferencesJson = MutableStateFlow<String?>(null)
        private val baspaRecords = mutableMapOf<String, MutableStateFlow<Int?>>()
        private val kenKozRecords = mutableMapOf<String, MutableStateFlow<Int?>>()
        private val rememberNumberRecords = mutableMapOf<Pair<Int, String>, MutableStateFlow<Int?>>()
        var gameSessionWriteCount = 0
            private set
        var gameSessionWriteAttempts = 0
            private set
        val sessionWriteStarted = CompletableDeferred<Unit>()

        override fun getWeeklyFocusJson(): Flow<String?> = kotlinx.coroutines.flow.flowOf(null)

        override suspend fun setWeeklyFocusJson(value: String) = Unit

        override fun getDarkTheme(): Flow<Boolean?> = darkTheme

        override fun getLanguageCode(): Flow<String?> = languageCode

        override fun getSoundEnabled(): Flow<Boolean?> = soundEnabled

        override fun getVibrationEnabled(): Flow<Boolean?> = vibrationEnabled

        override fun getRemindersScheduleJson(): kotlinx.coroutines.flow.Flow<String?> =
            kotlinx.coroutines.flow.flowOf(
                null,
            )

        override suspend fun setRemindersScheduleJson(value: String) = Unit

        override fun getRemindersEnabled(): Flow<Boolean?> = remindersEnabled

        override fun getGameSessionsJson(): Flow<String?> =
            flow {
                sessionReadGate?.await()
                emitAll(gameSessionsJson)
            }

        override fun getDailyTrainingJson(): Flow<String?> = dailyTrainingJson

        override fun getDailyTrainingProgressJson(): Flow<String?> = dailyTrainingProgressJson

        override fun getProfilePreferencesJson(): Flow<String?> = profilePreferencesJson

        override fun getBaspaGameRecord(mode: String): Flow<Int?> =
            baspaRecords.getOrPut(mode) { MutableStateFlow(null) }

        override fun getKenKozGameRecord(mode: String): Flow<Int?> =
            kenKozRecords.getOrPut(mode) { MutableStateFlow(null) }

        override fun getRememberNumberRecord(maxLength: Int, availableDigits: String): Flow<Int?> =
            rememberNumberRecords.getOrPut(maxLength to availableDigits) { MutableStateFlow(null) }

        override suspend fun setDarkTheme(value: Boolean) {
            darkTheme.value = value
        }

        override suspend fun setLanguageCode(value: String) {
            languageCode.value = value
        }

        override suspend fun setSoundEnabled(value: Boolean) {
            soundEnabled.value = value
        }

        override suspend fun setVibrationEnabled(value: Boolean) {
            vibrationEnabled.value = value
        }

        override suspend fun setRemindersEnabled(value: Boolean) {
            remindersEnabled.value = value
        }

        override suspend fun setGameSessionsJson(value: String) {
            gameSessionWriteAttempts++
            sessionWriteStarted.complete(Unit)
            sessionWriteFailure?.let { throw it }
            sessionWriteGate?.await()
            gameSessionWriteCount++
            gameSessionsJson.value = value
        }

        override suspend fun setDailyTrainingJson(value: String) {
            dailyTrainingJson.value = value
        }

        override suspend fun setDailyTrainingProgressJson(value: String) {
            dailyTrainingProgressJson.value = value
        }

        override suspend fun setProfilePreferencesJson(value: String) {
            profilePreferencesJson.value = value
        }

        override suspend fun setBaspaGameRecord(mode: String, record: Int) {
            baspaRecords.getOrPut(mode) { MutableStateFlow(null) }.value = record
        }

        override suspend fun setKenKozGameRecord(mode: String, record: Int) {
            kenKozRecords.getOrPut(mode) { MutableStateFlow(null) }.value = record
        }

        override suspend fun setRememberNumberRecord(maxLength: Int, availableDigits: String, record: Int) {
            rememberNumberRecords.getOrPut(maxLength to availableDigits) { MutableStateFlow(null) }.value = record
        }
    }
}
