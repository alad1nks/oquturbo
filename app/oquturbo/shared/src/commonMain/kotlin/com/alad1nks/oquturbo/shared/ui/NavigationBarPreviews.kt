package com.alad1nks.oquturbo.shared.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.core.ui.component.appBackground
import com.alad1nks.oquturbo.core.ui.preview.ScreenshotPreview
import com.alad1nks.oquturbo.shared.navigation.OquTurboTopLevelDestination

@Composable
private fun TabBarPreview(
    tab: OquTurboTopLevelDestination,
    language: String,
    dark: Boolean,
    header: Boolean = false,
) {
    OquTurboTheme(darkTheme = dark, languageCode = language) {
        Box(Modifier.fillMaxSize().appBackground()) {
            OquTurboNavigationBar(tab, header) {}
        }
    }
}

@Preview(widthDp = 320, heightDp = 64, locale = "en")
@ScreenshotPreview
@Composable
private fun NavigationBarTodayPreview() = TabBarPreview(OquTurboTopLevelDestination.HOME, "en", false)

@Preview(widthDp = 800, heightDp = 96, locale = "en")
@ScreenshotPreview
@Composable
private fun NavigationBarGamesPreview() = TabBarPreview(OquTurboTopLevelDestination.GAMES, "en", true, header = true)

@Preview(widthDp = 320, heightDp = 116, locale = "ru", fontScale = 1.5f)
@ScreenshotPreview
@Composable
private fun NavigationBarProgressPreview() = TabBarPreview(OquTurboTopLevelDestination.STATS, "ru", false)

@Preview(widthDp = 320, heightDp = 116, locale = "kk", fontScale = 1.5f)
@ScreenshotPreview
@Composable
private fun NavigationBarProfilePreview() = TabBarPreview(OquTurboTopLevelDestination.PROFILE, "kk", true)

@Preview(widthDp = 1440, heightDp = 96, locale = "en")
@ScreenshotPreview
@Composable
private fun NavigationBarDesktopPreview() = TabBarPreview(OquTurboTopLevelDestination.HOME, "en", false, header = true)

@Preview(widthDp = 800, heightDp = 148, locale = "kk", fontScale = 2f)
@ScreenshotPreview
@Composable
private fun NavigationBarLargeTextPreview() =
    TabBarPreview(OquTurboTopLevelDestination.STATS, "kk", false, header = true)
