package com.alad1nks.oquturbo.feature.kenkozgame.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class KenKozStimuliTest {
    @Test
    fun duplicatesCannotOccupyTwoPositionsInOneRound() {
        val choices = listOf("шам", "тас", "бас", "көл")
        assertEquals(choices, uniqueStimuli(listOf("шам", " шам ", "") + choices))
        assertEquals(listOf("A", "B", "C", "D"), uniqueStimuli("AABCCD".map(Char::toString)))
        assertFailsWith<IllegalArgumentException> { uniqueStimuli(listOf("A", "B", "C", "A")) }
    }

    @Test
    fun everyUsablePairHasAnOddWord() {
        val pairs = differenceStimuli(listOf("always,always", "boat, coat", "шам, шам"))
        assertEquals(listOf("boat" to "coat"), pairs)
        assertFailsWith<IllegalArgumentException> { differenceStimuli(listOf("always,always")) }
        assertFailsWith<IllegalArgumentException> { differenceStimuli(listOf("boat,")) }
    }
}
