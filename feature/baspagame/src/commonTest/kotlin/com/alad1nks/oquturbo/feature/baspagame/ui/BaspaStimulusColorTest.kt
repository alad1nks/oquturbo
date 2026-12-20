package com.alad1nks.oquturbo.feature.baspagame.ui

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals

class BaspaStimulusColorTest {
    @Test
    fun namedStimuliRetainTheirHuesInBothThemes() {
        val light = lightColorScheme()
        val dark = darkColorScheme()
        assertEquals(Color(0xFFB71C1C), light.stimulusColor("red"))
        assertEquals(Color(0xFFFF8A80), dark.stimulusColor("red"))
        assertEquals(Color(0xFF0D47A1), light.stimulusColor("blue"))
        assertEquals(Color(0xFF82B1FF), dark.stimulusColor("blue"))
        assertEquals(Color(0xFF1B5E20), light.stimulusColor("green"))
        assertEquals(Color(0xFF69F0AE), dark.stimulusColor("green"))
        assertEquals(Color(0xFF745900), light.stimulusColor("yellow"))
        assertEquals(Color(0xFFFFD740), dark.stimulusColor("yellow"))
        assertEquals(Color(0xFF6A1B9A), light.stimulusColor("purple"))
        assertEquals(Color(0xFFD1A7FF), dark.stimulusColor("purple"))
    }

    @Test
    fun missingAndUnknownIdsUseTheCurrentSurfaceTextColor() {
        for (scheme in listOf(lightColorScheme(), darkColorScheme())) {
            assertEquals(scheme.onSurface, scheme.stimulusColor(""))
            assertEquals(scheme.onSurface, scheme.stimulusColor("unknown"))
        }
    }
}
