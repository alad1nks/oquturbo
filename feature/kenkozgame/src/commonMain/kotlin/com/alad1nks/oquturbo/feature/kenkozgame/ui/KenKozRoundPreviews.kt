package com.alad1nks.oquturbo.feature.kenkozgame.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.core.ui.preview.ScreenshotPreview
import com.alad1nks.oquturbo.feature.kenkozgame.model.KenKozGameMode

private val difference =
    KenKozGameUiState(
        mode = KenKozGameMode.FindDifference,
        phase = KenKozGameUiState.Phase.Showing,
        items = listOf("coat", "boat", "boat", "boat"),
        answers = KenKozGameUiState.Direction.entries.map { it.name },
        correctAnswer = KenKozGameUiState.Direction.Top.name,
        score = 3,
        showingDurationMillis = 1714L,
    )

@Preview(widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun DifferenceShowing() = RoundPreview(difference)

@Preview(widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun DifferenceRecall() = RoundPreview(difference.copy(phase = KenKozGameUiState.Phase.Answering))

@Preview(widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun DifferenceReview() = RoundPreview(difference.withMistake(KenKozGameUiState.Direction.Right.name))

@Preview(widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun WordsShowing() {
    RoundPreview(
        KenKozGameUiState(
            mode = KenKozGameMode.Words,
            phase = KenKozGameUiState.Phase.Showing,
            items = listOf("sky", "lake", "hill", "oak"),
        ),
    )
}

@Preview(widthDp = 720, heightDp = 320, locale = "kk", fontScale = 1.5f)
@ScreenshotPreview
@Composable
private fun CharactersLandscape() {
    RoundPreview(
        KenKozGameUiState(
            mode = KenKozGameMode.Characters,
            phase = KenKozGameUiState.Phase.Showing,
            items = listOf("Ә", "Ү", "І", "Ң"),
        ),
        dark = true,
    )
}

@Preview(widthDp = 320, heightDp = 640, locale = "ru", fontScale = 1.5f)
@ScreenshotPreview
@Composable
private fun WideLineNarrow() {
    RoundPreview(
        KenKozGameUiState(
            mode = KenKozGameMode.WideLine,
            phase = KenKozGameUiState.Phase.Showing,
            items = listOf("дом", "река", "море", "дорога"),
        ),
        dark = true,
    )
}

@Preview(widthDp = 320, heightDp = 680, locale = "ru")
@ScreenshotPreview
@Composable
private fun RecallNarrow() = RoundPreview(difference.copy(phase = KenKozGameUiState.Phase.Answering))

@Preview(widthDp = 800, heightDp = 320, locale = "kk")
@ScreenshotPreview
@Composable
private fun RecallLandscape() {
    RoundPreview(
        difference.copy(phase = KenKozGameUiState.Phase.Answering),
        dark = true,
    )
}

@Composable
private fun RoundPreview(state: KenKozGameUiState, dark: Boolean = false) {
    OquTurboTheme(darkTheme = dark) {
        KenKozGameScreen(state, {}, {}, {}, {})
    }
}
