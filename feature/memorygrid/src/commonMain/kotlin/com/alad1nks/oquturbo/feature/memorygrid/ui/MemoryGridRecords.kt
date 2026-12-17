package com.alad1nks.oquturbo.feature.memorygrid.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alad1nks.oquturbo.core.data.model.GameId
import com.alad1nks.oquturbo.core.data.model.GameRecord
import com.alad1nks.oquturbo.core.data.repository.GameActivityRepository
import com.alad1nks.oquturbo.feature.memorygrid.model.MemoryGridGameMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import org.koin.compose.viewmodel.koinViewModel

internal fun List<GameRecord>.bestFor(mode: MemoryGridGameMode): Int? =
    filter { it.game == GameId.MemoryGrid && it.mode == mode.activityMode }.maxOfOrNull { it.score }

internal class MemoryGridRecords(repository: GameActivityRepository) : ViewModel() {
    val bests =
        repository.observeRecords()
            .map {
                records ->
                MemoryGridGameMode.entries.mapNotNull {
                    mode ->
                    records.bestFor(mode)?.let { mode to it }
                }.toMap()
            }
            .catch { emit(emptyMap()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), emptyMap())
}

@Composable
fun memoryGridBests(): Map<MemoryGridGameMode, Int> = koinViewModel<MemoryGridRecords>().bests.collectAsState().value
