package com.alad1nks.oquturbo.feature.games.ui

import com.alad1nks.oquturbo.feature.games.model.TrainingGame
import kotlin.test.Test
import kotlin.test.assertEquals

class GamesLibraryTest {
    @Test
    fun memoryShowsGridThenSprintAndClearingRestoresAllTen() {
        val state = GamesUiState()
        assertEquals(
            listOf(TrainingGame.MemoryGrid, TrainingGame.NumberSprint),
            state.catalog(GamesUiState.Skill.Memory),
        )
        val all = state.catalog(null)
        assertEquals(10, all.size)
        assertEquals(TrainingGame.entries.toSet(), all.toSet())
        assertEquals(TrainingGame.NumberTrail, all[1])
    }

    @Test
    fun everySkillIncludesPrimaryAndSecondaryMemberships() {
        val state = GamesUiState()
        for (skill in GamesUiState.Skill.entries) {
            val expected = state.games.filter { skill in it.skills }.map { it.game }
            assertEquals(expected.toSet(), state.catalog(skill).toSet())
        }
    }
}
