package com.alad1nks.oquturbo.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import oquturbo.core.designsystem.generated.resources.Res
import oquturbo.core.designsystem.generated.resources.ibmplexmono_medium
import oquturbo.core.designsystem.generated.resources.manrope_bold
import oquturbo.core.designsystem.generated.resources.manrope_extrabold
import oquturbo.core.designsystem.generated.resources.manrope_medium
import oquturbo.core.designsystem.generated.resources.notosans_bold
import oquturbo.core.designsystem.generated.resources.notosans_extrabold
import oquturbo.core.designsystem.generated.resources.notosans_medium
import org.jetbrains.compose.resources.Font

@Composable
private fun textFamily(cyrillic: Boolean): FontFamily {
    val medium = Font(if (cyrillic) Res.font.notosans_medium else Res.font.manrope_medium, FontWeight.Medium)
    val bold = Font(if (cyrillic) Res.font.notosans_bold else Res.font.manrope_bold, FontWeight.Bold)
    val extraBold =
        Font(if (cyrillic) Res.font.notosans_extrabold else Res.font.manrope_extrabold, FontWeight.ExtraBold)
    return remember(medium, bold, extraBold) { FontFamily(medium, bold, extraBold) }
}

private fun FontFamily.style(
    size: Int,
    leading: Int,
    weight: FontWeight = FontWeight.Medium,
) = TextStyle(
    fontFamily = this,
    fontSize = size.sp,
    lineHeight = leading.sp,
    fontWeight = weight,
    letterSpacing = 0.sp,
    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
)

@Composable
internal fun oquTurboTypography(languageCode: String): Typography {
    val family = textFamily(languageCode == "ru" || languageCode == "kk")
    return remember(family) {
        val heading = family.style(32, 40, FontWeight.ExtraBold)
        val title = family.style(22, 30, FontWeight.ExtraBold)
        val label = family.style(16, 24, FontWeight.Bold)
        val smallLabel = family.style(14, 20, FontWeight.Bold)
        val body = family.style(16, 24)
        val smallBody = family.style(14, 20)
        Typography(
            displayLarge = family.style(72, 88, FontWeight.ExtraBold),
            displayMedium = heading,
            displaySmall = heading,
            headlineLarge = heading,
            headlineMedium = heading,
            headlineSmall = title,
            titleLarge = title,
            titleMedium = label,
            titleSmall = smallLabel,
            bodyLarge = body,
            bodyMedium = smallBody,
            bodySmall = smallBody,
            labelLarge = label,
            labelMedium = smallLabel,
            labelSmall = smallLabel,
        )
    }
}

object OquTurboType {
    @Composable
    private fun mono() = FontFamily(Font(Res.font.ibmplexmono_medium, FontWeight.Medium))

    val timer: TextStyle
        @Composable get() = mono().style(24, 32)

    val metadata: TextStyle
        @Composable get() = mono().style(14, 20)

    val cyrillic: TextStyle
        @Composable get() = textFamily(cyrillic = true).style(16, 24)
}
