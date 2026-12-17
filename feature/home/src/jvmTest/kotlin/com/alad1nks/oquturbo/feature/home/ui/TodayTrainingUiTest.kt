package com.alad1nks.oquturbo.feature.home.ui

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.runDesktopComposeUiTest
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class TodayTrainingUiTest {
    @Test
    fun actionsFollowFirstUnfinishedGameAndNeverRelaunchCompletedPlans() {
        val original = Locale.getDefault()
        try {
            Locale.setDefault(Locale.ENGLISH)
            runDesktopComposeUiTest(width = 390, height = 920) {
                val partial = previewDailyTraining(completed = false)
                val fresh = partial.copy(items = partial.items.map { it.copy(isCompleted = false) })
                val state = mutableStateOf(HomeUiState())
                val actions = mutableListOf<String>()
                setContent {
                    OquTurboTheme {
                        HomeScreen(
                            state.value,
                            onStartTrainingClick = { actions.add("play") },
                            onGamesClick = { actions.add("games") },
                            onViewProgressClick = { actions.add("stats") },
                            onRetryTrainingClick = { actions.add("retry") },
                        )
                    }
                }
                onNodeWithText("Loading training…").assertExists()
                onNodeWithText("Start Training").assertDoesNotExist()
                runOnIdle { state.value = HomeUiState(trainingLoadFailed = true) }
                onNodeWithText("Retry").performClick()
                runOnIdle {
                    state.value =
                        HomeUiState(
                            dailyTraining = fresh,
                            noActivity = true,
                            personalResult = previewNoRecentResult(),
                        )
                }
                onNodeWithText("One small win today").assertExists()
                onNodeWithText("Number Sprint").assertExists()
                onNodeWithText("Start Training").performScrollTo().performClick()
                runOnIdle { state.value = HomeUiState(dailyTraining = partial) }
                onNodeWithText("Resume Wide Eye").performScrollTo().performClick()
                runOnIdle { state.value = state.value.copy(isStartingTraining = true) }
                onNodeWithText("Resume Wide Eye").assertDoesNotExist()
                runOnIdle { state.value = HomeUiState(dailyTraining = previewDailyTraining(completed = true)) }
                onNodeWithText("Explore games").performScrollTo().performClick()
                onNodeWithText("View progress").performScrollTo().performClick()
                assertEquals(listOf("retry", "play", "play", "games", "stats"), actions)
            }
        } finally {
            Locale.setDefault(original)
        }
    }
}
