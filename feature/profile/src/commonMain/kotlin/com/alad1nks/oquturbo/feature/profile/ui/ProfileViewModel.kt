package com.alad1nks.oquturbo.feature.profile.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alad1nks.oquturbo.core.data.model.AppLanguage
import com.alad1nks.oquturbo.core.data.model.DailyTrainingProgress
import com.alad1nks.oquturbo.core.data.model.DayHistory
import com.alad1nks.oquturbo.core.data.model.PlayerProgress
import com.alad1nks.oquturbo.core.data.model.ProfilePreferences
import com.alad1nks.oquturbo.core.data.practice.calculatePracticeRhythm
import com.alad1nks.oquturbo.core.data.reminders.ReminderActionObserver
import com.alad1nks.oquturbo.core.data.reminders.ReminderController
import com.alad1nks.oquturbo.core.data.reminders.ReminderPickerLabels
import com.alad1nks.oquturbo.core.data.reminders.UnavailableReminderController
import com.alad1nks.oquturbo.core.data.reminders.observeAction
import com.alad1nks.oquturbo.core.data.repository.DailyTrainingRepository
import com.alad1nks.oquturbo.core.data.repository.GameActivityRepository
import com.alad1nks.oquturbo.core.data.repository.ProfileRepository
import com.alad1nks.oquturbo.core.data.repository.SettingsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
internal class ProfileViewModel(
    private val activityRepository: GameActivityRepository,
    private val dailyTrainingRepository: DailyTrainingRepository,
    private val profileRepository: ProfileRepository,
    private val settingsRepository: SettingsRepository,
    private val clock: Clock = Clock.System,
    private val reminders: ReminderController = UnavailableReminderController(),
    val reminderActionObserver: ReminderActionObserver? = null,
) : ViewModel() {
    val reminderState = reminders.state

    fun refreshReminders() = reminders.refresh()

    fun chooseReminderTime(labels: ReminderPickerLabels, enable: Boolean) {
        reminderActionObserver.observeAction("picker-viewmodel-entry")
        reminders.chooseTime(labels, enable)
    }

    fun allowReminderPermission() = reminders.allowPermission()

    fun openReminderSettings() = reminders.openSystemSettings()

    fun retryReminder() = reminders.retry()

    val totals =
        activityRepository.observeTotals().retryWhen { error, _ ->
            if (error is CancellationException) return@retryWhen false
            delay(1_000)
            true
        }
    private val mutableSaveState = MutableStateFlow(IdentitySaveState.Idle)
    val saveState = mutableSaveState.asStateFlow()
    private var previousTitle: TitleId? = null
    private var previousIdentity: ProfileUiState? = null

    fun openingTitles() {
        previousTitle = uiState.value.takeIf { it.identityReady }?.selectedTitle
    }

    fun openingEditor() {
        openingTitles()
        previousIdentity = uiState.value.takeIf { it.identityReady }
    }

    suspend fun returnNotice(): IdentityNotice? {
        val title = previousTitle
        val identity = previousIdentity
        previousTitle = null
        previousIdentity = null
        if (title == null && identity == null) return null
        val updated =
            try {
                profileRepository.observePreferences().first()
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                return null
            }
        val earned = uiState.value.titles.any { it.isUnlocked && it.id.name == updated.selectedTitle }
        return when {
            title != null && updated.selectedTitle != title.name && earned -> IdentityNotice.TitleSaved
            identity != null && identity.avatar.name == updated.selectedAvatar &&
                identity.displayName == updated.displayName ->
                IdentityNotice.AvatarUnchanged
            else -> null
        }
    }

    private var baseState =
        createProfileUiState(
            emptyPlayerProgress(),
            emptyList(),
            ProfilePreferences(),
            emptyList(),
            null,
            DailyTrainingProgress(),
        ).copy(identityReady = false)
    private var historyState: ProfilePracticeState = ProfilePracticeState.Loading
    private val mutableUiState = MutableStateFlow(baseState)
    val uiState = mutableUiState.asStateFlow()
    private var baseJob: Job? = null
    private var historyJob: Job? = null
    private val historyReload = MutableStateFlow(0L)
    private var historyLoading = false
    private var lastHistory: DayHistory? = null
    private var historyEpochDay = currentEpochDay()

    private val baseFlow =
        combine(
            activityRepository.observeProgress(),
            activityRepository.observeRecords(),
            profileRepository.observePreferences(),
            activityRepository.observeSessions(),
            combine(
                dailyTrainingRepository.observeTodayTraining(),
                dailyTrainingRepository.observeProgress(),
            ) { todayTraining, trainingProgress ->
                todayTraining to trainingProgress
            },
        ) { progress, records, preferences, sessions, trainingState ->
            createProfileUiState(
                progress = progress,
                records = records,
                preferences = preferences,
                sessions = sessions,
                todayTraining = trainingState.first,
                trainingProgress = trainingState.second,
            )
        }

    init {
        viewModelScope.launch {
            mutableUiState.subscriptionCount.map { it > 0 }.distinctUntilChanged().collectLatest { subscribed ->
                if (subscribed) {
                    if (baseJob?.isActive != true) {
                        baseJob =
                            viewModelScope.launch {
                                baseFlow.retryWhen { error, _ ->
                                    if (error is CancellationException) return@retryWhen false
                                    delay(1_000)
                                    true
                                }.collect {
                                    baseState = it
                                    renderHistory()
                                }
                            }
                    }
                    if (historyJob?.isActive != true) observeHistory()
                } else {
                    delay(STOP_TIMEOUT_MILLIS)
                    showHistoryLoading()
                    historyJob?.cancelAndJoin()
                    historyJob = null
                    baseJob?.cancelAndJoin()
                    baseJob = null
                }
            }
        }
        viewModelScope.launch {
            while (true) {
                refreshPracticeDay()
                delay(1_000)
            }
        }
    }

    private fun observeHistory() {
        showHistoryLoading()
        historyJob =
            viewModelScope.launch {
                historyReload.collectLatest {
                    showHistoryLoading()
                    activityRepository.observePracticeHistory().retryWhen { error, _ ->
                        if (error is CancellationException) return@retryWhen false
                        historyLoading = false
                        historyState = ProfilePracticeState.Error
                        renderHistory()
                        delay(1_000)
                        true
                    }.collect { history ->
                        historyLoading = false
                        lastHistory = history
                        historyEpochDay = currentEpochDay()
                        historyState = ProfilePracticeState.Ready(calculatePracticeRhythm(history, historyEpochDay))
                        renderHistory()
                    }
                }
            }
    }

    private fun renderHistory() {
        mutableUiState.value = baseState.withPracticeHistory(historyState)
    }

    private fun showHistoryLoading() {
        historyLoading = true
        historyState = ProfilePracticeState.Loading
        renderHistory()
    }

    fun retryPracticeHistory() {
        if (historyLoading || historyState != ProfilePracticeState.Error) return
        showHistoryLoading()
        historyReload.value++
    }

    fun refreshProfile() {
        if (!historyLoading) {
            showHistoryLoading()
            historyReload.value++
        }
        refreshPracticeDay()
    }

    private fun refreshPracticeDay() {
        val today = currentEpochDay()
        if (today == historyEpochDay) return
        historyEpochDay = today
        if (historyState is ProfilePracticeState.Ready) {
            lastHistory?.let {
                historyState = ProfilePracticeState.Ready(calculatePracticeRhythm(it, today))
                renderHistory()
            }
        }
    }

    private fun currentEpochDay(): Long = clock.now().toEpochMilliseconds() / 86_400_000L

    val settingsUiState: StateFlow<ProfileSettingsUiState> =
        combine(
            settingsRepository.getDarkTheme(),
            settingsRepository.getSoundEnabled(),
            settingsRepository.getVibrationEnabled(),
            settingsRepository.getLanguage(),
        ) { darkTheme, sound, vibration, language ->
            ProfileSettingsUiState(
                darkThemeEnabled = darkTheme == true,
                soundEnabled = sound ?: true,
                vibrationEnabled = vibration ?: true,
                language = language,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = ProfileSettingsUiState(),
        )

    fun updateIdentity(
        displayName: String,
        avatarId: PersonalizationId,
    ) {
        val state = uiState.value
        if (!state.identityReady ||
            state.personalization.none {
                it.id == avatarId && it.category == PersonalizationCategory.Avatar && it.isUnlocked
            }
        ) {
            return
        }
        saveIdentity { profileRepository.updateIdentity(displayName, avatarId.name) }
    }

    fun selectTitle(titleId: TitleId) {
        val state = uiState.value
        if (!state.identityReady || state.selectedTitle == titleId ||
            state.titles.none {
                it.id == titleId && it.isUnlocked
            }
        ) {
            return
        }
        saveIdentity { profileRepository.selectTitle(titleId.name) }
    }

    fun consumeSavedIdentity(): Boolean =
        mutableSaveState.compareAndSet(IdentitySaveState.Saved, IdentitySaveState.Idle)

    private fun saveIdentity(write: suspend () -> Unit) {
        if (mutableSaveState.value.busy) return
        mutableSaveState.value = IdentitySaveState.Saving
        viewModelScope.launch {
            try {
                write()
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                mutableSaveState.value = IdentitySaveState.Error
                return@launch
            }
            mutableSaveState.value = IdentitySaveState.Saved
        }
    }

    fun selectPersonalization(itemId: PersonalizationId) {
        val item = uiState.value.personalization.firstOrNull { it.id == itemId && it.isUnlocked } ?: return
        viewModelScope.launch {
            when (item.category) {
                PersonalizationCategory.Avatar -> profileRepository.selectAvatar(item.id.name)
                PersonalizationCategory.AvatarFrame -> profileRepository.selectFrame(item.id.name)
                PersonalizationCategory.CardBackground -> profileRepository.selectBackground(item.id.name)
            }
        }
    }

    fun setDarkTheme(value: Boolean) {
        viewModelScope.launch {
            settingsRepository.setDarkTheme(value)
        }
    }

    fun setLanguage(value: AppLanguage) {
        viewModelScope.launch { settingsRepository.setLanguage(value) }
    }

    fun setSoundEnabled(value: Boolean) {
        viewModelScope.launch { settingsRepository.setSoundEnabled(value) }
    }

    fun setVibrationEnabled(value: Boolean) {
        viewModelScope.launch { settingsRepository.setVibrationEnabled(value) }
    }

    fun setRemindersEnabled(value: Boolean) {
        reminders.setEnabled(value)
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

internal enum class IdentitySaveState {
    Idle,
    Saving,
    Saved,
    Error,
    ;

    val busy: Boolean get() = this == Saving || this == Saved
}

internal enum class IdentityNotice { TitleSaved, AvatarUnchanged }

internal data class ProfileSettingsUiState(
    val darkThemeEnabled: Boolean = false,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val remindersEnabled: Boolean = false,
    val language: AppLanguage = AppLanguage.System,
)

private fun emptyPlayerProgress() =
    PlayerProgress(
        totalCorrectAnswers = 0,
        totalXp = 0,
        level = 1,
        currentLevelXp = 0,
    )
