package com.alad1nks.oquturbo

import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboLayout
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboType
import com.alad1nks.oquturbo.core.ui.component.AppButton
import com.alad1nks.oquturbo.core.ui.component.AppButtonState
import com.alad1nks.oquturbo.core.ui.component.AppCard
import com.alad1nks.oquturbo.core.ui.component.AppTopBar
import com.alad1nks.oquturbo.core.ui.component.PageHeader
import com.alad1nks.oquturbo.core.ui.component.appBackground
import com.alad1nks.oquturbo.core.ui.preview.ScreenshotPreview
import kotlinx.coroutines.flow.flowOf

@Composable
private fun held(interaction: Interaction) =
    remember {
        object : MutableInteractionSource by MutableInteractionSource() {
            override val interactions = flowOf(interaction)
        }
    }

@Composable
private fun Caption(label: String) {
    Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = OquTurboType.metadata)
}

// Figma 10:134, excluding the separate game feedback example.
@Composable
private fun ControlStates(dark: Boolean) {
    OquTurboTheme(darkTheme = dark, languageCode = "en") {
        Column(
            Modifier.fillMaxSize().appBackground().padding(OquTurboLayout.pageGutter),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val width = Modifier.fillMaxWidth()
            Text("Control states", style = MaterialTheme.typography.titleLarge)
            Caption("DEFAULT")
            AppButton("Start training", {}, width)
            Caption("PRESSED")
            AppButton("Start training", {}, width, interactionSource = held(PressInteraction.Press(Offset.Zero)))
            Caption("FOCUSED")
            AppButton(
                "Continue today’s training with Number Sprint",
                {},
                width,
                interactionSource = held(FocusInteraction.Focus()),
            )
            Caption("SELECTED")
            AppButton("Even", {}, width, selected = true)
            Caption("DISABLED")
            AppButton("Unavailable", {}, width, AppButtonState.Disabled)
            Caption("LOADING")
            AppButton("Start training", {}, width, AppButtonState.Loading)
            Caption("ERROR")
            AppButton("Try again", {}, width, AppButtonState.Error)
        }
    }
}

@Preview(widthDp = 320, heightDp = 738, locale = "en")
@ScreenshotPreview
@Composable
private fun AppControlsLightPreview() = ControlStates(false)

@Preview(widthDp = 320, heightDp = 738, locale = "en")
@ScreenshotPreview
@Composable
private fun AppControlsDarkPreview() = ControlStates(true)

@Composable
private fun HeaderAndAction(language: String, title: String, label: String) {
    OquTurboTheme(darkTheme = language == "kk", languageCode = language) {
        Column(Modifier.fillMaxSize().appBackground()) {
            AppTopBar(title, onBackClick = {})
            Column(
                Modifier.padding(OquTurboLayout.pageGutter),
                verticalArrangement = Arrangement.spacedBy(OquTurboLayout.gap),
            ) {
                AppCard(Modifier.fillMaxWidth()) {
                    PageHeader("Number Sprint", title, Modifier.padding(OquTurboLayout.cardInset))
                }
                AppButton(label, {}, Modifier.fillMaxWidth(), interactionSource = held(FocusInteraction.Focus()))
            }
        }
    }
}

@Preview(widthDp = 320, heightDp = 640, fontScale = 1.5f, locale = "ru")
@ScreenshotPreview
@Composable
private fun AppControlsRussianPreview() =
    HeaderAndAction("ru", "Тренировка", "Продолжить сегодняшнюю тренировку с игрой «Числовой спринт»")

@Preview(widthDp = 320, heightDp = 640, fontScale = 1.5f, locale = "kk")
@ScreenshotPreview
@Composable
private fun AppControlsKazakhPreview() =
    HeaderAndAction("kk", "Жаттығу", "Бүгінгі жаттығуды «Сандар спринті» ойынымен жалғастыру")

@Preview(widthDp = 800, heightDp = 390, locale = "en")
@ScreenshotPreview
@Composable
private fun AppControlsWidePreview() =
    HeaderAndAction("en", "Training", "Continue today’s training with Number Sprint")
