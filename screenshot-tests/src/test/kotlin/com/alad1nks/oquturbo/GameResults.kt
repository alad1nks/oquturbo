package com.alad1nks.oquturbo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboLayout
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.core.ui.component.GameResultAction
import com.alad1nks.oquturbo.core.ui.component.GameResultActions
import com.alad1nks.oquturbo.core.ui.component.GameResultCard
import com.alad1nks.oquturbo.core.ui.component.GameResultSummary
import com.alad1nks.oquturbo.core.ui.component.appBackground
import com.alad1nks.oquturbo.core.ui.preview.ScreenshotPreview

// Component excerpts from Figma 18:245. All localized inputs are test fixtures.
@Composable
private fun ResultExample(
    summary: GameResultSummary,
    primary: String = "Play again",
    secondary: String = "Back to Games",
    language: String = "en",
    dark: Boolean = false,
) {
    OquTurboTheme(darkTheme = dark, languageCode = language) {
        Column(
            Modifier
                .fillMaxSize()
                .appBackground()
                .verticalScroll(rememberScrollState())
                .padding(OquTurboLayout.pageGutter),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(OquTurboLayout.sectionGap),
        ) {
            val width = Modifier.widthIn(max = OquTurboLayout.stateMaxWidth)
            GameResultCard(summary, width)
            GameResultActions(
                primary = GameResultAction(primary) {},
                secondary = GameResultAction(secondary) {},
                modifier = width,
            )
        }
    }
}

private val ordinary =
    GameResultSummary(
        "Your score",
        "9 points",
        "6 correct",
        "00:32",
        "+6 XP",
        "Level 5 · 476 / 500 XP",
        personalBest = "Classic best 14. This round counts as practice. Your daily plan is unchanged.",
    )

private val record =
    GameResultSummary(
        "New personal best",
        "12 points",
        "8 correct",
        "00:42",
        "+8 XP",
        "Level 6 · 4 / 500 XP",
        personalBest = "Reverse best up from 10 to 12. Practice logged. Daily plan stays at 1 of 3.",
    )

@Preview(widthDp = 390, heightDp = 390, locale = "en")
@ScreenshotPreview
@Composable
private fun GameResultFirstPreview() =
    ResultExample(
        GameResultSummary(
            "First score",
            "5 points",
            "4 correct",
            "00:24",
            "+4 XP",
            "Level 1 · 4 / 500 XP",
            personalBest = "Your first Classic best is 5. Play again to compare your scores.",
        ),
    )

@Preview(widthDp = 390, heightDp = 390, locale = "en")
@ScreenshotPreview
@Composable
private fun GameResultOrdinaryPreview() = ResultExample(ordinary)

@Preview(widthDp = 390, heightDp = 390, locale = "en")
@ScreenshotPreview
@Composable
private fun GameResultRecordPreview() = ResultExample(record, "View Reverse history", "Play Reverse again")

@Preview(widthDp = 390, heightDp = 420, locale = "en")
@ScreenshotPreview
@Composable
private fun GameResultMissPreview() =
    ResultExample(
        ordinary.copy(
            outcome = "Below target",
            target = "Classic · Target 12",
            personalBest = "Classic best 14. Your XP counts. Reach 12 to unlock step two.",
        ),
        "Retry Number Sprint",
        "Back to Today",
    )

@Preview(widthDp = 390, heightDp = 420, locale = "en")
@ScreenshotPreview
@Composable
private fun GameResultReachedPreview() =
    ResultExample(
        GameResultSummary(
            "Target reached",
            "12 points",
            "8 correct",
            "00:40",
            "+8 XP",
            "Level 5 · 484 / 500 XP",
            target = "Classic · Target 12",
            personalBest = "Classic best 14. Step saved. Wide Eye is next.",
        ),
        "Continue to Wide Eye",
        "Back to Today",
    )

@Preview(widthDp = 390, heightDp = 390, locale = "en")
@ScreenshotPreview
@Composable
private fun GameResultLevelPreview() =
    ResultExample(
        record.copy(
            outcome = "Level 5 → 6",
            personalBest = "496 / 500 XP + 8 XP takes you to level 6 with 4 XP. Your Reverse best is now 12.",
        ),
        "View Reverse history",
        "Play Reverse again",
    )

@Preview(widthDp = 800, heightDp = 390, locale = "en")
@ScreenshotPreview
@Composable
private fun GameResultWidePreview() = ResultExample(ordinary, dark = true)

@Preview(widthDp = 320, heightDp = 720, fontScale = 1.5f, locale = "en")
@ScreenshotPreview
@Composable
private fun GameResultCompactPreview() =
    ResultExample(record, "View Reverse history", "Play Reverse again", dark = true)

@Preview(widthDp = 320, heightDp = 720, fontScale = 1.5f, locale = "ru")
@ScreenshotPreview
@Composable
private fun GameResultRussianPreview() =
    ResultExample(
        GameResultSummary(
            "Цель не достигнута",
            "9 очков",
            "Верно 6",
            "00:32",
            "+6 XP",
            "Уровень 5 · 476 / 500 XP",
            target = "Цель — 12 очков",
            personalBest = "Рекорд в классическом режиме — 14 очков.",
        ),
        "Повторить числовой спринт",
        "Вернуться к плану на сегодня",
        language = "ru",
    )

@Preview(widthDp = 320, heightDp = 720, fontScale = 1.5f, locale = "kk")
@ScreenshotPreview
@Composable
private fun GameResultKazakhPreview() =
    ResultExample(
        GameResultSummary(
            "Мақсатқа жеттіңіз",
            "12 ұпай",
            "6 дұрыс жауап",
            "00:32",
            "+6 XP",
            "5-деңгей · 476 / 500 XP",
            target = "Мақсат — 12 ұпай",
            personalBest = "Классикалық режимдегі рекордыңыз — 14 ұпай.",
        ),
        "Келесі ойынға өту",
        "Бүгінгі жоспарға оралу",
        language = "kk",
        dark = true,
    )
