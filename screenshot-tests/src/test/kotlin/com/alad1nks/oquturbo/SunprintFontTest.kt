package com.alad1nks.oquturbo

import org.junit.Assert.assertEquals
import org.junit.Test
import java.awt.Font
import java.awt.font.FontRenderContext

class SunprintFontTest {
    private fun bundledFont(name: String): Font {
        val path = "/composeResources/oquturbo.core.designsystem.generated.resources/font/$name.ttf"
        return checkNotNull(javaClass.getResourceAsStream(path)) { path }.use {
            Font.createFont(Font.TRUETYPE_FONT, it)
        }
    }

    @Test
    fun cyrillicWeightsIncludeKazakhLetters() {
        for (weight in listOf("medium", "bold", "extrabold")) {
            val font = bundledFont("notosans_$weight")
            assertEquals(weight, -1, font.canDisplayUpTo("Запомните число. Санды есте сақтаңыз. ӘҒҚҢӨҰҮҺІәғқңөұүһі"))
        }
    }

    @Test
    fun timerDigitsKeepTheSameAdvance() {
        val context = FontRenderContext(null, true, true)
        val timer = bundledFont("ibmplexmono_medium").deriveFont(24f)
        assertEquals(-1, timer.canDisplayUpTo("0123456789:"))
        val widths = ('0'..'9').map { timer.getStringBounds("00:0$it", context).width }
        assertEquals(1, widths.distinct().size)
    }
}
