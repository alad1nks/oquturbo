package com.alad1nks.oquturbo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboLayout
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.core.ui.component.AppBackButton
import com.alad1nks.oquturbo.core.ui.component.GameFeedback
import com.alad1nks.oquturbo.core.ui.component.GameHeader
import com.alad1nks.oquturbo.core.ui.component.GameOutcome
import com.alad1nks.oquturbo.core.ui.component.GameScoreBadge
import com.alad1nks.oquturbo.core.ui.component.appBackground
import com.alad1nks.oquturbo.core.ui.preview.ScreenshotPreview
import com.alad1nks.oquturbo.resources.AppResource
import org.jetbrains.compose.resources.stringResource

@Composable
private fun Gameplay(language: String, dark: Boolean) {
    OquTurboTheme(darkTheme = dark, languageCode = language) {
        Column(
            Modifier.fillMaxSize().appBackground().padding(OquTurboLayout.pageGutter),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (language == "en") {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GameScoreBadge(stringResource(AppResource.String.word_flow_score), "3", Modifier.weight(1f))
                    GameScoreBadge(
                        stringResource(AppResource.String.word_flow_time),
                        "1.8 s",
                        Modifier.weight(1f),
                        urgent = true,
                    )
                }
            } else {
                GameHeader(
                    stringResource(AppResource.String.word_flow_score),
                    "100",
                    stringResource(AppResource.String.word_flow_record),
                    "125",
                ) {
                    AppBackButton({})
                }
            }
            GameFeedback(GameOutcome.Correct)
            GameFeedback(GameOutcome.Wrong, detail = stringResource(AppResource.String.word_flow_wrong_message))
            GameFeedback(GameOutcome.Timeout)
            GameFeedback(GameOutcome.Interrupted)
        }
    }
}

@Preview(widthDp = 390, heightDp = 500, locale = "en")
@ScreenshotPreview
@Composable
private fun GameplayLightPreview() = Gameplay("en", false)

@Preview(widthDp = 800, heightDp = 390, locale = "en")
@ScreenshotPreview
@Composable
private fun GameplayWidePreview() = Gameplay("en", true)

@Preview(widthDp = 320, heightDp = 760, fontScale = 1.5f, locale = "ru")
@ScreenshotPreview
@Composable
private fun GameplayRussianPreview() = Gameplay("ru", false)

@Preview(widthDp = 320, heightDp = 760, fontScale = 1.5f, locale = "kk")
@ScreenshotPreview
@Composable
private fun GameplayKazakhPreview() = Gameplay("kk", true)
