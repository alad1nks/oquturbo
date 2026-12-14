package com.alad1nks.oquturbo.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.intl.Locale

private val OquTurboShapes =
    Shapes(
        extraSmall = RoundedCornerShape(OquTurboLayout.tileRadius),
        small = RoundedCornerShape(OquTurboLayout.tileRadius),
        medium = RoundedCornerShape(OquTurboLayout.cardRadius),
        large = RoundedCornerShape(OquTurboLayout.cardRadius),
        extraLarge = RoundedCornerShape(OquTurboLayout.sheetRadius),
    )

@Composable
fun OquTurboTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    OquTurboTheme(darkTheme, Locale.current.language, content)
}

@Composable
fun OquTurboTheme(
    darkTheme: Boolean,
    languageCode: String?,
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) SunprintDark else SunprintLight
    MaterialTheme(
        colorScheme = colors,
        typography = oquTurboTypography(languageCode ?: Locale.current.language),
        shapes = OquTurboShapes,
    ) {
        CompositionLocalProvider(LocalContentColor provides colors.onBackground, content = content)
    }
}
