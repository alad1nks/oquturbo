package com.alad1nks.oquturbo.feature.rotationmatch.ui

import com.alad1nks.oquturbo.feature.rotationmatch.model.RotationMatchAnswer
import com.alad1nks.oquturbo.feature.rotationmatch.model.RotationMatchBoard
import com.alad1nks.oquturbo.feature.rotationmatch.model.RotationMatchDifficulty
import com.alad1nks.oquturbo.feature.rotationmatch.model.RotationMatchRound
import com.alad1nks.oquturbo.resources.AppResource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class RotationMatchAnswerResourceTest {
    @Test
    fun explainTheActualTurnOrReflection() {
        val easy = RotationMatchBoard(3, setOf(0, 1, 2, 3))
        val medium = RotationMatchBoard(4, setOf(1, 5, 6, 7, 9, 10))
        val strings = AppResource.String
        for (reference in listOf(easy, medium)) {
            assertTrue(reference.isValidReference())
            val reflected = reference.mirrorHorizontally().rotateClockwise()
            val round =
                RotationMatchRound(
                    reference,
                    reflected,
                    RotationMatchAnswer.Different,
                    if (reference == easy) RotationMatchDifficulty.Easy else RotationMatchDifficulty.Medium,
                    if (reference == easy) 10_000 else 8_000,
                )
            for (turn in 0..3) assertNotEquals(reference.rotateClockwise(turn), reflected)
            assertEquals(strings.rotation_match_result_different_explanation, round.explanation())
            listOf(strings.rotation_match_right, strings.rotation_match_half, strings.rotation_match_left)
                .forEachIndexed { index, expected ->
                    val match =
                        round.copy(
                            candidate = reference.rotateClockwise(index + 1),
                            correctAnswer = RotationMatchAnswer.Match,
                        )
                    assertEquals(expected, match.explanation())
                }
        }
    }
}
