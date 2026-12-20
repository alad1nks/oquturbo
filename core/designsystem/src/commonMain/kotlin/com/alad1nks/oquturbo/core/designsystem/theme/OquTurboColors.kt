package com.alad1nks.oquturbo.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

val ColorScheme.success: Color
    get() = if (background.luminance() > 0.5f) Color(0xFF11604E) else Color(0xFF75E5BF)

/** Sunprint accent is decoration only. Use primary or semantic feedback colors for information. */
val ColorScheme.decorativeAccent: Color
    get() = if (background.luminance() > 0.5f) Color(0xFFFF834A) else Color(0xFFFF996A)

// Timed stimuli encode named hues independently of feedback and accent colors.
val ColorScheme.stimulusRed: Color
    get() = if (background.luminance() < 0.5f) Color(0xFFFF8A80) else Color(0xFFB71C1C)

val ColorScheme.stimulusBlue: Color
    get() = if (background.luminance() < 0.5f) Color(0xFF82B1FF) else Color(0xFF0D47A1)

val ColorScheme.stimulusGreen: Color
    get() = if (background.luminance() < 0.5f) Color(0xFF69F0AE) else Color(0xFF1B5E20)

val ColorScheme.stimulusYellow: Color
    get() = if (background.luminance() < 0.5f) Color(0xFFFFD740) else Color(0xFF745900)

val ColorScheme.stimulusPurple: Color
    get() = if (background.luminance() < 0.5f) Color(0xFFD1A7FF) else Color(0xFF6A1B9A)

internal val SunprintLight =
    lightColorScheme(
        primary = Color(0xFF5734C7),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFE8DFFF),
        onPrimaryContainer = Color(0xFF271C45),
        secondary = Color(0xFF655A74),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFEBDDF5),
        onSecondaryContainer = Color(0xFF21182D),
        tertiary = Color(0xFF9A476A),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFFFD8E6),
        onTertiaryContainer = Color(0xFF3E0824),
        error = Color(0xFFAB253C),
        errorContainer = Color(0xFFFFDAD6),
        onErrorContainer = Color(0xFF410002),
        background = Color(0xFFFFF9EF),
        onBackground = Color(0xFF271C45),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF271C45),
        surfaceVariant = Color(0xFFE7E0EC),
        onSurfaceVariant = Color(0xFF645776),
        outline = Color(0xFF78678D),
        outlineVariant = Color(0xFFCBC4CF),
        inverseSurface = Color(0xFF30254C),
        inverseOnSurface = Color(0xFFFFF9EF),
        inversePrimary = Color(0xFFC6B6FF),
        surfaceContainerLowest = Color(0xFFFFF9EF),
        surfaceContainerLow = Color(0xFFFFFFFF),
        surfaceContainer = Color(0xFFFFFFFF),
        surfaceTint = Color.Transparent,
    )

internal val SunprintDark =
    darkColorScheme(
        primary = Color(0xFFC6B6FF),
        onPrimary = Color(0xFF271C45),
        primaryContainer = Color(0xFF493970),
        onPrimaryContainer = Color(0xFFFFF9EF),
        secondary = Color(0xFFCEC3D6),
        onSecondary = Color(0xFF352E3D),
        secondaryContainer = Color(0xFF403847),
        onSecondaryContainer = Color(0xFFECE2F1),
        tertiary = Color(0xFFE7B8D0),
        onTertiary = Color(0xFF482036),
        tertiaryContainer = Color(0xFF62334A),
        onTertiaryContainer = Color(0xFFFFD8E8),
        error = Color(0xFFFFA4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
        background = Color(0xFF1C1533),
        onBackground = Color(0xFFFFF9EF),
        surface = Color(0xFF30254C),
        onSurface = Color(0xFFFFF9EF),
        surfaceVariant = Color(0xFF4A4550),
        onSurfaceVariant = Color(0xFFCBBFE1),
        outline = Color(0xFFA89CC9),
        outlineVariant = Color(0xFF4B4651),
        inverseSurface = Color(0xFFFFF9EF),
        inverseOnSurface = Color(0xFF271C45),
        inversePrimary = Color(0xFF5734C7),
        surfaceDim = Color(0xFF1C1533),
        surfaceBright = Color(0xFF443860),
        surfaceContainerLowest = Color(0xFF1C1533),
        surfaceContainerLow = Color(0xFF241B3D),
        surfaceContainer = Color(0xFF30254C),
        surfaceContainerHigh = Color(0xFF392E55),
        surfaceContainerHighest = Color(0xFF443860),
        surfaceTint = Color.Transparent,
        scrim = Color(0xFF000000),
    )
