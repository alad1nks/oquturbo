package com.alad1nks.oquturbo.feature.baspagame.ui

import com.alad1nks.oquturbo.core.data.model.DailyTrainingEntry
import com.alad1nks.oquturbo.core.data.model.DailyTrainingPlan
import com.alad1nks.oquturbo.core.data.model.GameId
import com.alad1nks.oquturbo.core.data.model.GameModeId
import com.alad1nks.oquturbo.core.data.repository.BaspaGameRepository
import com.alad1nks.oquturbo.core.data.repository.DailyTrainingRepository
import com.alad1nks.oquturbo.core.data.repository.GameActivityRepository
import com.alad1nks.oquturbo.core.storage.common.Storage
import com.alad1nks.oquturbo.feature.baspagame.model.BaspaGameContent
import com.alad1nks.oquturbo.feature.baspagame.model.BaspaGameMode
import com.alad1nks.oquturbo.feature.baspagame.model.Category
import com.alad1nks.oquturbo.feature.baspagame.model.GameColor
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalTime::class)
class BaspaGameViewModelTest {
    @Test
    fun incorrectTapWinsOverLateTimeoutAndRecordsOrdinarySessionOnce() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            try {
                val storage = RecordingStorage()
                val activityRepository = GameActivityRepository(storage)
                val viewModel = createViewModel(storage = storage, stimulusShouldMatch = false)
                runCurrent()
                startAndShowStimulus(viewModel)
                val stimulusRoundId = viewModel.uiState.value.stimulusRoundId

                viewModel.tap()
                viewModel.onStimulusTimeout(stimulusRoundId)
                runCurrent()

                assertEquals(BaspaMistakeReason.IncorrectTap, viewModel.uiState.value.mistakeReason)
                assertEquals(BaspaGameUiState.Phase.Mistake, viewModel.uiState.value.phase)
                assertEquals(1, storage.gameSessionWriteCount)
                val session = activityRepository.observeSessions().first().single()
                assertEquals(GameId.DontTap, session.game)
                assertEquals(GameModeId.DontTapMath, session.mode)
                assertEquals(0, session.score)
                assertEquals(0, session.correctAnswers)
                assertEquals(session.correctAnswers, viewModel.uiState.value.completedCorrectAnswers)
                assertFalse(session.isNewRecord)
                assertFalse(viewModel.uiState.value.isNewRecord)
                assertEquals(0, storage.dailyTrainingWriteCount)
                assertEquals(0, storage.baspaRecordWriteCount)
            } finally {
                Dispatchers.resetMain()
            }
        }

    @Test
    fun timeoutWinsOverLateTapAndPreservesTrainingPersistence() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            try {
                val storage = RecordingStorage()
                val trainingEntry = storage.installTrainingPlan()
                val activityRepository = GameActivityRepository(storage)
                val viewModel =
                    createViewModel(
                        storage = storage,
                        stimulusShouldMatch = true,
                        trainingEntry = trainingEntry,
                    )
                runCurrent()
                startAndShowStimulus(viewModel)

                viewModel.tap()
                advanceTimeBy(STIMULUS_GAP_MILLIS)
                runCurrent()
                assertEquals(1, viewModel.uiState.value.score)
                assertTrue(viewModel.uiState.value.shouldTap)

                viewModel.onStimulusTimeout(viewModel.uiState.value.stimulusRoundId)
                viewModel.tap()
                runCurrent()

                val state = viewModel.uiState.value
                assertEquals(BaspaMistakeReason.MissedMatch, state.mistakeReason)
                assertEquals(BaspaGameUiState.Phase.Mistake, state.phase)
                assertTrue(state.isTrainingCompletionReady)
                assertEquals(GameId.NumberSprint, assertNotNull(state.trainingNextEntry).game)
                assertEquals(1, storage.gameSessionWriteCount)
                assertEquals(1, storage.dailyTrainingWriteCount)
                assertEquals(1, storage.baspaRecordWriteCount)
                assertEquals(1, storage.baspaRecords.getValue(BaspaGameMode.Math.name).value)
                val session = activityRepository.observeSessions().first().single()
                assertEquals(1, session.score)
                assertEquals(1, session.correctAnswers)
                assertEquals(session.correctAnswers, state.completedCorrectAnswers)
                assertTrue(session.isNewRecord)
                assertTrue(state.isNewRecord)
            } finally {
                Dispatchers.resetMain()
            }
        }

    @Test
    fun restartSynchronouslyClearsNewRecord() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            try {
                val storage = RecordingStorage()
                val viewModel = createViewModel(storage = storage, stimulusShouldMatch = true)
                runCurrent()

                startAndShowStimulus(viewModel)
                viewModel.tap()
                advanceTimeBy(STIMULUS_GAP_MILLIS)
                runCurrent()
                viewModel.onStimulusTimeout(viewModel.uiState.value.stimulusRoundId)
                runCurrent()
                assertTrue(viewModel.uiState.value.isNewRecord)

                viewModel.restart()
                assertNull(viewModel.uiState.value.completedCorrectAnswers)

                assertFalse(viewModel.uiState.value.isNewRecord)
                assertEquals(BaspaGameUiState.Phase.Playing, viewModel.uiState.value.phase)
                viewModel.togglePause()
            } finally {
                Dispatchers.resetMain()
            }
        }

    @Test
    fun repositoryRejectedRecordDoesNotShowNewRecord() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            try {
                val storage = RecordingStorage()
                val activityRepository = GameActivityRepository(storage)
                activityRepository.recordCompletedSession(
                    game = GameId.DontTap,
                    mode = GameModeId.DontTapMath,
                    score = 10,
                    durationMillis = 1,
                    isNewRecord = true,
                )
                val viewModel = createViewModel(storage = storage, stimulusShouldMatch = true)
                runCurrent()

                startAndShowStimulus(viewModel)
                viewModel.tap()
                advanceTimeBy(STIMULUS_GAP_MILLIS)
                runCurrent()
                viewModel.onStimulusTimeout(viewModel.uiState.value.stimulusRoundId)
                runCurrent()

                val sessions = activityRepository.observeSessions().first()
                assertEquals(2, sessions.size)
                assertFalse(sessions.last().isNewRecord)
                assertFalse(viewModel.uiState.value.isNewRecord)
                assertEquals(0, storage.baspaRecordWriteCount)
                assertNull(storage.baspaRecords[BaspaGameMode.Math.name]?.value)
            } finally {
                Dispatchers.resetMain()
            }
        }

    @Test
    fun lateCompletedAttemptCannotMutateReplayOrLaterResult() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            try {
                val sessionWriteGate = CompletableDeferred<Unit>()
                val storage = RecordingStorage(sessionWriteGate)
                val activityRepository = GameActivityRepository(storage)
                val viewModel = createViewModel(storage = storage, stimulusShouldMatch = true)
                runCurrent()

                startAndShowStimulus(viewModel)
                viewModel.tap()
                advanceTimeBy(STIMULUS_GAP_MILLIS)
                runCurrent()
                viewModel.onStimulusTimeout(viewModel.uiState.value.stimulusRoundId)
                runCurrent()
                assertTrue(storage.sessionWriteStarted.isCompleted)
                assertEquals(1, viewModel.uiState.value.completedCorrectAnswers)
                assertEquals(0, storage.gameSessionWriteCount)
                assertFalse(viewModel.uiState.value.isNewRecord)

                viewModel.restart()
                assertNull(viewModel.uiState.value.completedCorrectAnswers)
                assertFalse(viewModel.uiState.value.isNewRecord)
                advanceTimeBy(STIMULUS_GAP_MILLIS)
                runCurrent()
                viewModel.onStimulusTimeout(viewModel.uiState.value.stimulusRoundId)
                runCurrent()

                sessionWriteGate.complete(Unit)
                runCurrent()

                val sessions = activityRepository.observeSessions().first()
                assertEquals(2, sessions.size)
                assertEquals(0, viewModel.uiState.value.completedCorrectAnswers)
                assertEquals(1, sessions.first().correctAnswers)
                assertEquals(0, sessions.last().correctAnswers)
                assertTrue(sessions.first().isNewRecord)
                assertFalse(sessions.last().isNewRecord)
                assertEquals(BaspaGameUiState.Phase.Mistake, viewModel.uiState.value.phase)
                assertFalse(viewModel.uiState.value.isNewRecord)
            } finally {
                Dispatchers.resetMain()
            }
        }

    @Test
    fun textColorStimulusRetainsLocalizedDisplayedColorNameForFeedback() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            try {
                val storage = RecordingStorage()
                val viewModel =
                    createViewModel(
                        storage = storage,
                        stimulusShouldMatch = true,
                        mode = BaspaGameMode.TextColor,
                    )
                runCurrent()
                startAndShowStimulus(viewModel)

                val state = viewModel.uiState.value
                val expectedColorName =
                    testContent(stimulusShouldMatch = true)
                        .colors
                        .single { it.id == state.stimulusColorId }
                        .name
                assertEquals(expectedColorName, state.stimulusColorName)
                if (state.shouldTap) {
                    viewModel.onStimulusTimeout(state.stimulusRoundId)
                } else {
                    viewModel.tap()
                }
                runCurrent()
            } finally {
                Dispatchers.resetMain()
            }
        }

    @Test
    fun lateTimeoutAfterMatchingTapDuringBlankGapIsIgnored() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            try {
                val storage = RecordingStorage()
                val viewModel = createViewModel(storage = storage, stimulusShouldMatch = true)
                runCurrent()
                startAndShowStimulus(viewModel)
                val completedRoundId = viewModel.uiState.value.stimulusRoundId

                viewModel.tap()
                assertEquals("", viewModel.uiState.value.stimulus)
                viewModel.onStimulusTimeout(completedRoundId)
                runCurrent()

                val state = viewModel.uiState.value
                assertEquals(BaspaGameUiState.Phase.Playing, state.phase)
                assertEquals(1, state.score)
                assertEquals(null, state.mistakeReason)
                assertEquals(0, storage.gameSessionWriteCount)

                viewModel.togglePause()
                runCurrent()
            } finally {
                Dispatchers.resetMain()
            }
        }

    @Test
    fun mixedDecisionsFreezeBeforeStorageAndSurvivePauseAndTrainingReadiness() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            try {
                val gate = CompletableDeferred<Unit>()
                val storage = RecordingStorage(gate)
                val entry = storage.installTrainingPlan()
                val equations = mutableListOf("match" to true)
                val viewModel =
                    createViewModel(
                        storage = storage,
                        stimulusShouldMatch = true,
                        trainingEntry = entry,
                        content = testContent(true).copy(equations = equations),
                    )
                runCurrent()
                assertNull(viewModel.uiState.value.completedCorrectAnswers)
                startAndShowStimulus(viewModel)
                repeat(2) {
                    viewModel.tap()
                    advanceTimeBy(STIMULUS_GAP_MILLIS)
                    runCurrent()
                }
                equations[0] = "skip" to false
                // The current matching item remains; pause/resume cannot count it.
                viewModel.togglePause()
                viewModel.onStimulusTimeout(viewModel.uiState.value.stimulusRoundId)
                assertNull(viewModel.uiState.value.completedCorrectAnswers)
                assertEquals(0, storage.gameSessionWriteCount)
                viewModel.togglePause()
                // Finish this attempt separately to keep the mixed sequence deterministic.
                viewModel.onStimulusTimeout(viewModel.uiState.value.stimulusRoundId)
                assertEquals(2, viewModel.uiState.value.completedCorrectAnswers)
                assertFalse(viewModel.uiState.value.isTrainingCompletionReady)
                gate.complete(Unit)
                runCurrent()
                assertEquals(2, viewModel.uiState.value.completedCorrectAnswers)
                assertTrue(viewModel.uiState.value.isTrainingCompletionReady)
                assertTrue(viewModel.uiState.value.isTrainingGoalReached)

                viewModel.restart()
                advanceTimeBy(STIMULUS_GAP_MILLIS)
                runCurrent()
                repeat(3) {
                    val round = viewModel.uiState.value.stimulusRoundId
                    viewModel.onStimulusTimeout(round)
                    viewModel.onStimulusTimeout(round)
                    if (it == 2) equations[0] = "match" to true
                    advanceTimeBy(STIMULUS_GAP_MILLIS)
                    runCurrent()
                }
                repeat(2) {
                    viewModel.tap()
                    advanceTimeBy(STIMULUS_GAP_MILLIS)
                    runCurrent()
                }
                viewModel.onStimulusTimeout(viewModel.uiState.value.stimulusRoundId)
                viewModel.tap()
                runCurrent()
                val state = viewModel.uiState.value
                assertEquals(2, state.score)
                assertEquals(5, state.completedCorrectAnswers)
                val sessions = GameActivityRepository(storage).observeSessions().first()
                assertEquals(2, sessions.size)
                assertEquals(5, sessions.last().correctAnswers)
                assertEquals(state.score, sessions.last().score)
            } finally {
                Dispatchers.resetMain()
            }
        }

    @Test
    fun skipOnlyDecisionsDoNotQualifyTrainingAndPauseAddsNothing() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            try {
                val storage = RecordingStorage()
                val entry = storage.installTrainingPlan()
                val viewModel = createViewModel(storage, stimulusShouldMatch = false, trainingEntry = entry)
                runCurrent()
                startAndShowStimulus(viewModel)
                repeat(3) {
                    viewModel.onStimulusTimeout(viewModel.uiState.value.stimulusRoundId)
                    advanceTimeBy(STIMULUS_GAP_MILLIS)
                    runCurrent()
                }
                viewModel.togglePause()
                viewModel.onStimulusTimeout(viewModel.uiState.value.stimulusRoundId)
                advanceTimeBy(10_000)
                runCurrent()
                assertEquals(0, storage.gameSessionWriteCount)
                assertNull(viewModel.uiState.value.completedCorrectAnswers)
                viewModel.togglePause()
                viewModel.tap()
                assertEquals(3, viewModel.uiState.value.completedCorrectAnswers)
                runCurrent()
                val state = viewModel.uiState.value
                assertEquals(0, state.score)
                assertEquals(3, state.completedCorrectAnswers)
                assertFalse(state.isTrainingGoalReached)
                assertTrue(state.isTrainingCompletionReady)
                assertEquals(entry.id, state.trainingNextEntry?.id)
                val session = GameActivityRepository(storage).observeSessions().first().single()
                assertEquals(3, session.correctAnswers)
                assertEquals(0, session.score)
            } finally {
                Dispatchers.resetMain()
            }
        }

    @Test
    fun speedReadingStartsWithANewWordAndRejectsTapsFromAnEarlierRound() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            try {
                val storage = RecordingStorage()
                val vm =
                    BaspaGameViewModel(
                        mode = BaspaGameMode.SpeedReading,
                        content = testContent(true),
                        trainingEntryId = null,
                        trainingRequiredScore = null,
                        repository = BaspaGameRepository(storage),
                        gameActivityRepository = GameActivityRepository(storage),
                        dailyTrainingRepository = DailyTrainingRepository(storage),
                        chooseMatch = { true },
                    )
                runCurrent()
                startAndShowStimulus(vm)
                val first = vm.uiState.value
                assertFalse(first.shouldTap)
                vm.onStimulusTimeout(first.stimulusRoundId)
                advanceTimeBy(STIMULUS_GAP_MILLIS)
                runCurrent()
                assertEquals(first.stimulus, vm.uiState.value.stimulus)
                assertTrue(vm.uiState.value.shouldTap)
                vm.tap(first.stimulusRoundId)
                assertEquals(0, vm.uiState.value.score)
                vm.onStimulusTimeout(vm.uiState.value.stimulusRoundId)
                runCurrent()
                assertEquals(1, vm.uiState.value.completedCorrectAnswers)
            } finally {
                Dispatchers.resetMain()
            }
        }

    @Test
    fun fourLettersTapAndSkipGiveOnePointAndTwoCorrectDecisions() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            try {
                val storage = RecordingStorage()
                var match = true
                val vm =
                    BaspaGameViewModel(
                        mode = BaspaGameMode.WordLength,
                        content = testContent(true).copy(wordLengths = listOf(4), allWords = listOf("book", "sun")),
                        trainingEntryId = null,
                        trainingRequiredScore = null,
                        repository = BaspaGameRepository(storage),
                        gameActivityRepository = GameActivityRepository(storage),
                        dailyTrainingRepository = DailyTrainingRepository(storage),
                        chooseMatch = { match },
                    )
                runCurrent()
                val state = vm.uiState
                assertEquals("book", state.value.exampleMatch)
                assertEquals("sun", state.value.exampleSkip)
                startAndShowStimulus(vm)
                assertEquals("book", state.value.stimulus)
                assertNotNull(state.value.roundStart)
                vm.tap()
                vm.tap()
                assertEquals(Decision.Tap, state.value.decision)
                assertEquals(1900L, state.value.intervalMillis)
                match = false
                advanceTimeBy(300)
                runCurrent()
                assertNull(state.value.decision)
                assertEquals("sun", state.value.stimulus)
                advanceTimeBy(1900)
                runCurrent()
                assertEquals(Decision.Skip, state.value.decision)
                assertEquals("sun", state.value.previousStimulus)
                assertEquals(1, state.value.score)
                advanceTimeBy(300)
                runCurrent()
                vm.tap()
                runCurrent()
                assertEquals(BaspaMistakeReason.IncorrectTap, state.value.mistakeReason)
                val session = GameActivityRepository(storage).observeSessions().first().single()
                assertEquals(1, session.score)
                assertEquals(2, session.correctAnswers)
            } finally {
                Dispatchers.resetMain()
            }
        }

    private suspend fun TestScope.startAndShowStimulus(viewModel: BaspaGameViewModel) {
        viewModel.togglePause()
        advanceTimeBy(STIMULUS_GAP_MILLIS)
        runCurrent()
        assertEquals(BaspaGameUiState.Phase.Playing, viewModel.uiState.value.phase)
        assertTrue(viewModel.uiState.value.stimulus.isNotEmpty())
    }

    private fun createViewModel(
        storage: RecordingStorage,
        stimulusShouldMatch: Boolean,
        trainingEntry: DailyTrainingEntry? = null,
        mode: BaspaGameMode = BaspaGameMode.Math,
        content: BaspaGameContent = testContent(stimulusShouldMatch),
    ) =
        BaspaGameViewModel(
            mode = mode,
            content = content,
            trainingEntryId = trainingEntry?.id,
            trainingRequiredScore = trainingEntry?.requiredScore,
            repository = BaspaGameRepository(storage),
            gameActivityRepository = GameActivityRepository(storage),
            dailyTrainingRepository = DailyTrainingRepository(storage),
        )

    private fun testContent(stimulusShouldMatch: Boolean) =
        BaspaGameContent(
            categories =
                listOf(
                    Category(id = "animals", name = "animals", words = listOf("CAT")),
                    Category(id = "vehicles", name = "vehicles", words = listOf("CAR")),
                ),
            letters = listOf("A"),
            wordLengths = listOf(3),
            colors =
                listOf(
                    GameColor(id = "red", name = "red", word = "RED"),
                    GameColor(id = "blue", name = "blue", word = "BLUE"),
                ),
            allWords = listOf("CAT", "CAR"),
            statements = listOf("The sky is blue" to true),
            equations = listOf("1 + 1 = 2" to stimulusShouldMatch),
        )

    private class RecordingStorage(
        private val sessionWriteGate: CompletableDeferred<Unit>? = null,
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
        val baspaRecords = mutableMapOf<String, MutableStateFlow<Int?>>()
        private val kenKozRecords = mutableMapOf<String, MutableStateFlow<Int?>>()
        private val rememberNumberRecords = mutableMapOf<Pair<Int, String>, MutableStateFlow<Int?>>()
        var gameSessionWriteCount = 0
            private set
        var dailyTrainingWriteCount = 0
            private set
        var baspaRecordWriteCount = 0
            private set
        val sessionWriteStarted = CompletableDeferred<Unit>()

        fun installTrainingPlan(): DailyTrainingEntry {
            val epochDay = Clock.System.now().toEpochMilliseconds() / MILLIS_PER_DAY
            val dontTapEntry = trainingEntry(epochDay, GameId.DontTap, GameModeId.DontTapMath, requiredScore = 1)
            dailyTrainingJson.value =
                Json.encodeToString(
                    DailyTrainingPlan(
                        epochDay = epochDay,
                        entries =
                            listOf(
                                dontTapEntry,
                                trainingEntry(
                                    epochDay,
                                    GameId.NumberSprint,
                                    GameModeId.NumberSprintClassic,
                                    requiredScore = 5,
                                ),
                                trainingEntry(
                                    epochDay,
                                    GameId.WideEye,
                                    GameModeId.WideEyeCharacters,
                                    requiredScore = 5,
                                ),
                            ),
                    ),
                )
            return dontTapEntry
        }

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

        override fun getGameSessionsJson(): Flow<String?> = gameSessionsJson

        override fun getDailyTrainingJson(): Flow<String?> = dailyTrainingJson

        override fun getDailyTrainingProgressJson(): Flow<String?> = dailyTrainingProgressJson

        override fun getProfilePreferencesJson(): Flow<String?> = profilePreferencesJson

        override fun getBaspaGameRecord(mode: String): Flow<Int?> =
            baspaRecords.getOrPut(mode) { MutableStateFlow(null) }

        override fun getKenKozGameRecord(mode: String): Flow<Int?> =
            kenKozRecords.getOrPut(mode) { MutableStateFlow(null) }

        override fun getRememberNumberRecord(
            maxLength: Int,
            availableDigits: String,
        ): Flow<Int?> =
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
            sessionWriteStarted.complete(Unit)
            sessionWriteGate?.await()
            gameSessionWriteCount++
            gameSessionsJson.value = value
        }

        override suspend fun setDailyTrainingJson(value: String) {
            dailyTrainingWriteCount++
            dailyTrainingJson.value = value
        }

        override suspend fun setDailyTrainingProgressJson(value: String) {
            dailyTrainingProgressJson.value = value
        }

        override suspend fun setProfilePreferencesJson(value: String) {
            profilePreferencesJson.value = value
        }

        override suspend fun setBaspaGameRecord(
            mode: String,
            record: Int,
        ) {
            baspaRecordWriteCount++
            baspaRecords.getOrPut(mode) { MutableStateFlow(null) }.value = record
        }

        override suspend fun setKenKozGameRecord(
            mode: String,
            record: Int,
        ) {
            kenKozRecords.getOrPut(mode) { MutableStateFlow(null) }.value = record
        }

        override suspend fun setRememberNumberRecord(
            maxLength: Int,
            availableDigits: String,
            record: Int,
        ) {
            rememberNumberRecords
                .getOrPut(maxLength to availableDigits) { MutableStateFlow(null) }
                .value = record
        }

        private fun trainingEntry(
            epochDay: Long,
            game: GameId,
            mode: GameModeId,
            requiredScore: Int,
        ) =
            DailyTrainingEntry(
                id = "$epochDay:${game.name}:${mode.name}",
                game = game,
                mode = mode,
                requiredScore = requiredScore,
            )

        private companion object {
            const val MILLIS_PER_DAY = 86_400_000L
        }
    }

    private companion object {
        const val STIMULUS_GAP_MILLIS = 300L
    }
}
