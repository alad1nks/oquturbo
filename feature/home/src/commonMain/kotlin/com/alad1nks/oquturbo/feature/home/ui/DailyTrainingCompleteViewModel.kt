package com.alad1nks.oquturbo.feature.home.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alad1nks.oquturbo.core.data.repository.DailyTrainingRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

internal sealed interface TrainingSummary {
    data object Loading : TrainingSummary

    data object Unavailable : TrainingSummary

    data class Completed(val training: HomeUiState.DailyTraining) : TrainingSummary
}

@OptIn(ExperimentalTime::class)
internal class DailyTrainingCompleteViewModel(
    repository: DailyTrainingRepository,
    clock: Clock = Clock.System,
) : ViewModel() {
    private val summary = MutableStateFlow<TrainingSummary>(TrainingSummary.Loading)
    val state = summary.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeTodayTraining().collectLatest { plan ->
                // Storage need not emit when the UTC day changes while the summary is open.
                if (plan != null && plan.isCompleted) {
                    val end = (plan.epochDay + 1) * MILLIS_PER_DAY
                    val completed = TrainingSummary.Completed(plan.toHomeDailyTraining())
                    while (true) {
                        val remaining = end - clock.now().toEpochMilliseconds()
                        if (remaining <= 0) break
                        summary.value = completed
                        delay(minOf(remaining, DAY_CHECK_INTERVAL))
                    }
                }
                summary.value = TrainingSummary.Unavailable
            }
        }
    }

    private companion object {
        const val MILLIS_PER_DAY = 86_400_000L
        const val DAY_CHECK_INTERVAL = 60_000L
    }
}
