package com.alad1nks.oquturbo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboLayout
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboType
import com.alad1nks.oquturbo.core.ui.preview.ScreenshotPreview

// Figma 8:3 and 8:16. These are simultaneous type samples, independent of the application locale.
@Composable
private fun SunprintSpecimen(
    dark: Boolean,
    compact: Boolean = false,
) {
    OquTurboTheme(darkTheme = dark, languageCode = "en") {
        val colors = MaterialTheme.colorScheme
        val type = MaterialTheme.typography
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(colors.background, MaterialTheme.shapes.extraLarge)
                    .padding(if (compact) OquTurboLayout.pageGutter else 32.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text("NUMBER SPRINT     /     01 OF 03", style = OquTurboType.metadata, color = colors.primary)
            Text("Memorize", style = type.headlineLarge)
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .background(colors.surface, MaterialTheme.shapes.medium)
                        .padding(horizontal = if (compact) 8.dp else 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(OquTurboLayout.textGap),
            ) {
                Text("4827", style = type.displayLarge)
                Text(if (compact) "00:01" else "00:02", style = OquTurboType.timer, color = colors.primary)
                Text("0123456789", style = OquTurboType.metadata, color = colors.onSurfaceVariant)
            }
            Text("Remember the number.", style = type.bodyLarge)
            Text("Запомните число.", style = OquTurboType.cyrillic)
            Text("Санды есте сақтаңыз.", style = OquTurboType.cyrillic)
            val alphabet = "ӘҒҚҢӨҰҮҺІ".toList().joinToString(if (compact) "  " else "   ")
            Text(alphabet, style = OquTurboType.cyrillic, color = colors.primary)
            val ring =
                if (compact) {
                    Modifier.border(OquTurboLayout.focusStroke, colors.primary, CircleShape).padding(6.dp)
                } else {
                    Modifier
                }
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .then(ring)
                        .background(colors.primary, CircleShape)
                        .heightIn(min = OquTurboLayout.actionMinHeight)
                        .padding(OquTurboLayout.gap),
                contentAlignment = Alignment.Center,
            ) {
                Text("Start training", style = type.labelLarge, color = colors.onPrimary)
            }
        }
    }
}

@Preview(widthDp = 390, heightDp = 612, locale = "en")
@ScreenshotPreview
@Composable
private fun SunprintLightPreview() = SunprintSpecimen(dark = false)

@Preview(widthDp = 390, heightDp = 612, locale = "en")
@ScreenshotPreview
@Composable
private fun SunprintDarkPreview() = SunprintSpecimen(dark = true)

@Preview(widthDp = 320, heightDp = 920, fontScale = 1.5f, locale = "ru")
@ScreenshotPreview
@Composable
private fun SunprintLightFocusPreview() = SunprintSpecimen(dark = false, compact = true)

@Preview(widthDp = 320, heightDp = 920, fontScale = 1.5f, locale = "kk")
@ScreenshotPreview
@Composable
private fun SunprintDarkFocusPreview() = SunprintSpecimen(dark = true, compact = true)
