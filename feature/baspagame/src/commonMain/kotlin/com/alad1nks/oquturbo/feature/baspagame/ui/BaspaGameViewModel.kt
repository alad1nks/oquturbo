package com.alad1nks.oquturbo.feature.baspagame.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alad1nks.oquturbo.core.data.model.DailyTrainingEntry
import com.alad1nks.oquturbo.core.data.model.GameId
import com.alad1nks.oquturbo.core.data.model.GameModeId
import com.alad1nks.oquturbo.core.data.repository.BaspaGameRepository
import com.alad1nks.oquturbo.core.data.repository.DailyTrainingRepository
import com.alad1nks.oquturbo.core.data.repository.GameActivityRepository
import com.alad1nks.oquturbo.feature.baspagame.model.BaspaGameContent
import com.alad1nks.oquturbo.feature.baspagame.model.BaspaGameMode
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

internal class BaspaGameViewModel(
    private val mode: BaspaGameMode,
    private val content: BaspaGameContent,
    private val trainingEntryId: String?,
    trainingRequiredScore: Int?,
    private val repository: BaspaGameRepository,
    private val gameActivityRepository: GameActivityRepository,
    private val dailyTrainingRepository: DailyTrainingRepository,
    private val chooseMatch: () -> Boolean = { kotlin.random.Random.nextBoolean() },
) : ViewModel() {
    private val _uiState =
        MutableStateFlow(
            BaspaGameUiState(
                mode = mode,
                trainingRequiredScore = trainingRequiredScore,
            ),
        )
    val uiState = _uiState.asStateFlow()
    private val seenWords = mutableListOf<String>()
    private var timerJob: Job? = null
    private var categoryIndex = content.categories.indices.random()
    private var letterIndex = content.letters.indices.random()
    private var wordLengthIndex = content.wordLengths.indices.random()
    private var colorIndex = content.colors.indices.random()
    private var correctAnswers = 0
    private var activeDurationMillis = 0L
    private var activeSegmentStartMark: TimeMark? = null
    private var recordAtSessionStart = 0
    private var sessionInProgress = false
    private var hasContinuedTraining = false
    private var currentAttemptId = 0L

    init {
        require((trainingEntryId == null) == (trainingRequiredScore == null)) {
            "Baspa training id and required score must be provided together"
        }
        require(trainingRequiredScore == null || trainingRequiredScore > 0) {
            "Baspa training required score must be positive"
        }
        viewModelScope.launch {
            val storedRecord = repository.getRecord(mode.name).first() ?: 0
            if (sessionInProgress) {
                recordAtSessionStart = maxOf(recordAtSessionStart, storedRecord)
            }
            val length = content.wordLengths[wordLengthIndex]
            _uiState.update {
                it.copy(
                    exampleMatch = content.allWords.firstOrNull { it.length == length }.orEmpty(),
                    exampleSkip = content.allWords.firstOrNull { it.length != length }.orEmpty(),
                    record = maxOf(it.record, storedRecord),
                    isRecordLoaded = true,
                    categoryName = content.categories[categoryIndex].name,
                    categoryId = content.categories[categoryIndex].id,
                    letter = content.letters[letterIndex],
                    wordLength = content.wordLengths[wordLengthIndex],
                    targetColorName = content.colors[colorIndex].name,
                )
            }
            showNextStimulus()
        }
    }

    fun tap(roundId: Long = _uiState.value.stimulusRoundId) {
        val state = _uiState.value
        if (!state.isCurrentStimulusRound(roundId)) return
        state.mistakeReasonOnTap()?.let(::mistake) ?: success()
    }

    fun togglePause() {
        when (_uiState.value.phase) {
            BaspaGameUiState.Phase.Initial -> {
                if (!_uiState.value.isRecordLoaded) return
                seenWords.clear()
                startSessionTelemetry()
                _uiState.update { it.copy(phase = BaspaGameUiState.Phase.Playing) }
                scheduleNextRound()
            }
            BaspaGameUiState.Phase.Playing -> {
                timerJob?.cancel()
                pauseSessionTelemetry()
                _uiState.update { it.copy(phase = BaspaGameUiState.Phase.Paused) }
            }
            BaspaGameUiState.Phase.Paused -> {
                resumeSessionTelemetry()
                _uiState.update { it.copy(phase = BaspaGameUiState.Phase.Playing) }
                if (_uiState.value.stimulus.isEmpty()) {
                    scheduleNextRound(_uiState.value.decision)
                } else {
                    startTimer()
                }
            }
            BaspaGameUiState.Phase.Mistake -> Unit
        }
    }

    fun restart() {
        seenWords.clear()
        categoryIndex = content.categories.indices.random()
        letterIndex = content.letters.indices.random()
        wordLengthIndex = content.wordLengths.indices.random()
        colorIndex = content.colors.indices.random()
        hasContinuedTraining = false
        startSessionTelemetry()
        _uiState.update {
            it.restartingSession().copy(
                categoryName = content.categories[categoryIndex].name,
                categoryId = content.categories[categoryIndex].id,
                letter = content.letters[letterIndex],
                wordLength = content.wordLengths[wordLengthIndex],
                targetColorName = content.colors[colorIndex].name,
            )
        }
        scheduleNextRound()
    }

    fun continueTraining(onContinue: (DailyTrainingEntry?) -> Unit) {
        val state = _uiState.value
        if (!state.isTrainingCompletionReady || hasContinuedTraining) return

        hasContinuedTraining = true
        _uiState.value = state.copy(isTrainingCompletionReady = false)
        onContinue(state.trainingNextEntry)
    }

    private fun showNextStimulus() {
        val stimulus = createStimulus()
        _uiState.update {
            it.copy(
                stimulus = stimulus.text,
                decision = null,
                previousStimulus = "",
                shouldTap = stimulus.shouldTap,
                stimulusColorId = stimulus.colorId,
                stimulusColorName = stimulus.colorName,
                stimulusRoundId = it.stimulusRoundId + 1,
            )
        }
        if (_uiState.value.phase == BaspaGameUiState.Phase.Playing) startTimer()
    }

    private fun scheduleNextRound(decision: Decision? = null) {
        val delayMillis = if (decision == Decision.RuleChange) CHALLENGE_CHANGE_GAP_MILLIS else WORDS_GAP_MILLIS
        timerJob?.cancel()
        _uiState.update {
            it.copy(
                previousStimulus =
                    if (decision == null || decision == Decision.RuleChange) {
                        ""
                    } else {
                        it.stimulus.ifEmpty {
                            it.previousStimulus
                        }
                    },
                stimulus = "",
                decision = decision,
                roundStart = null,
            )
        }
        timerJob =
            viewModelScope.launch {
                delay(delayMillis.milliseconds)
                if (_uiState.value.phase == BaspaGameUiState.Phase.Playing) {
                    showNextStimulus()
                }
            }
    }

    private fun startTimer() {
        _uiState.update { it.copy(roundStart = TimeSource.Monotonic.markNow()) }
        val stimulusRoundId = _uiState.value.stimulusRoundId
        timerJob =
            viewModelScope.launch {
                delay(_uiState.value.intervalMillis.milliseconds)
                onStimulusTimeout(stimulusRoundId)
            }
    }

    internal fun onStimulusTimeout(stimulusRoundId: Long) {
        val state = _uiState.value
        if (!state.isCurrentStimulusRound(stimulusRoundId) || !sessionInProgress) return
        val mistakeReason = state.mistakeReasonOnTimeout()
        if (mistakeReason != null) {
            mistake(mistakeReason)
        } else {
            correctAnswers++
            scheduleNextRound(Decision.Skip)
        }
    }

    private fun success() {
        timerJob?.cancel()
        if (mode == BaspaGameMode.SpeedReading) seenWords.clear()
        correctAnswers++
        val newScore = _uiState.value.score + 1
        val oldRecord = _uiState.value.record
        val newRecord = maxOf(oldRecord, newScore)
        _uiState.update {
            it.copy(
                score = newScore,
                record = newRecord,
                intervalMillis = (it.intervalMillis * SPEED_FACTOR_PERCENT) / 100,
            )
        }
        if (newScore % CHALLENGE_CHANGE_SCORE == 0 && mode in challengeChangingModes) {
            when (mode) {
                BaspaGameMode.Categories -> changeCategory()
                BaspaGameMode.Letter -> changeLetter()
                BaspaGameMode.WordLength -> changeWordLength()
                BaspaGameMode.TextColor -> changeTextColor()
                else -> Unit
            }
            scheduleNextRound(Decision.RuleChange)
        } else {
            scheduleNextRound(Decision.Tap)
        }
    }

    private fun mistake(reason: BaspaMistakeReason) {
        val mistakeState = transitionToMistake(reason) ?: return
        timerJob?.cancel()
        val sessionDurationMillis = finishSessionTelemetry()
        val sessionScore = mistakeState.score
        val sessionCorrectAnswers = requireNotNull(mistakeState.completedCorrectAnswers)
        val isNewRecord = sessionScore > recordAtSessionStart
        val completedAttemptId = currentAttemptId
        viewModelScope.launch(start = CoroutineStart.UNDISPATCHED) {
            withContext(NonCancellable) {
                val recordedSession =
                    gameActivityRepository.recordCompletedSession(
                        game = GameId.DontTap,
                        mode = mode.toGameModeId(),
                        variantId = null,
                        score = sessionScore,
                        correctAnswers = sessionCorrectAnswers,
                        durationMillis = sessionDurationMillis,
                        isNewRecord = isNewRecord,
                    )
                updateCompletedAttempt(completedAttemptId) {
                    it.copy(isNewRecord = recordedSession.isNewRecord)
                }
                if (recordedSession.isNewRecord) {
                    repository.setRecord(mode.name, recordedSession.score)
                }
                trainingEntryId?.let { entryId ->
                    val trainingPlan = dailyTrainingRepository.completeEntry(entryId, sessionScore)
                    updateCompletedAttempt(completedAttemptId) {
                        it.copy(
                            isTrainingCompletionReady = true,
                            trainingNextEntry = trainingPlan.nextEntry,
                        )
                    }
                }
            }
        }
    }

    private inline fun updateCompletedAttempt(
        attemptId: Long,
        transform: (BaspaGameUiState) -> BaspaGameUiState,
    ) {
        _uiState.update { state ->
            if (attemptId == currentAttemptId && state.phase == BaspaGameUiState.Phase.Mistake) {
                transform(state)
            } else {
                state
            }
        }
    }

    private fun transitionToMistake(reason: BaspaMistakeReason): BaspaGameUiState? {
        while (true) {
            val currentState = _uiState.value
            val mistakeState = currentState.withMistake(reason, sessionInProgress, correctAnswers)
            if (mistakeState === currentState) return null
            if (_uiState.compareAndSet(currentState, mistakeState)) return mistakeState
        }
    }

    private fun startSessionTelemetry() {
        currentAttemptId++
        correctAnswers = 0
        activeDurationMillis = 0L
        recordAtSessionStart = _uiState.value.record
        activeSegmentStartMark = TimeSource.Monotonic.markNow()
        sessionInProgress = true
    }

    private fun pauseSessionTelemetry() {
        val startMark = activeSegmentStartMark ?: return
        activeDurationMillis += startMark.elapsedNow().inWholeMilliseconds
        activeSegmentStartMark = null
    }

    private fun resumeSessionTelemetry() {
        if (sessionInProgress && activeSegmentStartMark == null) {
            activeSegmentStartMark = TimeSource.Monotonic.markNow()
        }
    }

    private fun finishSessionTelemetry(): Long {
        pauseSessionTelemetry()
        sessionInProgress = false
        return activeDurationMillis
    }

    private fun BaspaGameMode.toGameModeId(): GameModeId =
        when (this) {
            BaspaGameMode.Categories -> GameModeId.DontTapCategories
            BaspaGameMode.Letter -> GameModeId.DontTapLetter
            BaspaGameMode.WordLength -> GameModeId.DontTapWordLength
            BaspaGameMode.TextColor -> GameModeId.DontTapTextColor
            BaspaGameMode.TrueFalse -> GameModeId.DontTapTrueFalse
            BaspaGameMode.Math -> GameModeId.DontTapMath
            BaspaGameMode.SpeedReading -> GameModeId.DontTapSpeedReading
        }

    private fun createStimulus(): Stimulus {
        return when (mode) {
            BaspaGameMode.Categories -> categoryWord()
            BaspaGameMode.Letter -> letterWord()
            BaspaGameMode.WordLength -> wordLengthWord()
            BaspaGameMode.TextColor -> {
                val targetColor = content.colors[colorIndex]
                val shouldTap = chooseMatch()
                val displayedColor =
                    if (shouldTap) {
                        targetColor
                    } else {
                        content.colors.filterNot { it.id == targetColor.id }.random()
                    }
                Stimulus(
                    text =
                        if (kotlin.random.Random.nextBoolean()) {
                            content.colors.random().word
                        } else {
                            content.allWords.random()
                        },
                    shouldTap = shouldTap,
                    colorId = displayedColor.id,
                    colorName = displayedColor.name,
                )
            }
            BaspaGameMode.TrueFalse -> content.statements.random().toStimulus()
            BaspaGameMode.Math -> content.equations.random().toStimulus()
            BaspaGameMode.SpeedReading -> speedReadingStimulus()
        }
    }

    private fun categoryWord(): Stimulus {
        val shouldTap = chooseMatch()
        val currentCategory = content.categories[categoryIndex]
        val otherWords = content.categories.filterIndexed { index, _ -> index != categoryIndex }.flatMap { it.words }
        return Stimulus(
            text = if (shouldTap) currentCategory.words.random() else otherWords.random(),
            shouldTap = shouldTap,
        )
    }

    private fun letterWord(): Stimulus {
        val letter = content.letters[letterIndex]
        return stimulusForRule { word -> letter in word }
    }

    private fun wordLengthWord(): Stimulus {
        val length = content.wordLengths[wordLengthIndex]
        return stimulusForRule { word -> word.length == length }
    }

    private fun stimulusForRule(matches: (String) -> Boolean): Stimulus {
        val shouldTap = chooseMatch()
        val words = content.allWords.filter { matches(it) == shouldTap }
        return Stimulus(
            text = words.random(),
            shouldTap = shouldTap,
        )
    }

    private fun changeCategory() {
        val previousIndex = categoryIndex
        categoryIndex = content.categories.indices.filterNot { it == previousIndex }.random()
        _uiState.update {
            it.copy(
                categoryName = content.categories[categoryIndex].name,
                categoryId = content.categories[categoryIndex].id,
            )
        }
    }

    private fun changeLetter() {
        val previousIndex = letterIndex
        letterIndex = content.letters.indices.filterNot { it == previousIndex }.random()
        _uiState.update { it.copy(letter = content.letters[letterIndex]) }
    }

    private fun changeWordLength() {
        val previousIndex = wordLengthIndex
        wordLengthIndex = content.wordLengths.indices.filterNot { it == previousIndex }.random()
        _uiState.update { it.copy(wordLength = content.wordLengths[wordLengthIndex]) }
    }

    private fun changeTextColor() {
        val previousIndex = colorIndex
        colorIndex = content.colors.indices.filterNot { it == previousIndex }.random()
        _uiState.update { it.copy(targetColorName = content.colors[colorIndex].name) }
    }

    private fun speedReadingStimulus(): Stimulus {
        val allWords = content.allWords
        val repeat = seenWords.isNotEmpty() && chooseMatch()
        val word =
            if (repeat) {
                seenWords.random()
            } else {
                allWords.filterNot(
                    seenWords::contains,
                ).ifEmpty { allWords }.random()
            }
        if (!repeat) seenWords += word
        return Stimulus(word, repeat)
    }

    private fun Pair<String, Boolean>.toStimulus() = Stimulus(first, second)

    private data class Stimulus(
        val text: String,
        val shouldTap: Boolean,
        val colorId: String = "",
        val colorName: String = "",
    )

    private companion object {
        const val SPEED_FACTOR_PERCENT = 95L
        const val WORDS_GAP_MILLIS = 300L
        const val CHALLENGE_CHANGE_GAP_MILLIS = 1_000L
        const val CHALLENGE_CHANGE_SCORE = 10
        val challengeChangingModes =
            setOf(
                BaspaGameMode.Categories,
                BaspaGameMode.Letter,
                BaspaGameMode.WordLength,
                BaspaGameMode.TextColor,
            )
    }
}
