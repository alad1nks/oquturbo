package com.alad1nks.oquturbo.feature.home.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.runDesktopComposeUiTest
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.core.designsystem.theme.decorativeAccent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class DailyTrainingMilestoneTest {
    @Test
    fun lightSunBloomsOnce() = checkSun(dark = false, durationScale = 1f)

    @Test
    fun darkSunBloomsOnce() = checkSun(dark = true, durationScale = 1f)

    @Test
    fun reducedMotionShowsFinalSunImmediately() = checkSun(dark = false, durationScale = 0f)

    private fun checkSun(dark: Boolean, durationScale: Float) {
        val motion =
            object : MotionDurationScale {
                override val scaleFactor = durationScale
            }
        runDesktopComposeUiTest(390, 844, effectContext = motion) {
            mainClock.autoAdvance = false
            var state by mutableStateOf<TrainingSummary>(TrainingSummary.Loading)
            var visible by mutableStateOf(true)
            var accent = Color.Unspecified
            setContent {
                OquTurboTheme(darkTheme = dark) {
                    accent = MaterialTheme.colorScheme.decorativeAccent
                    val holder = rememberSaveableStateHolder()
                    if (visible) {
                        holder.SaveableStateProvider("summary") {
                            DailyTrainingCompleteScreen(state, {}, {})
                        }
                    }
                }
            }

            fun rays(): Int {
                val pixels = onRoot().captureToImage().toPixelMap()
                var count = 0
                for (y in 0 until pixels.height) {
                    for (x in 0 until pixels.width) {
                        if (pixels[x, y] == accent) count++
                    }
                }
                return count
            }

            fun textBounds() =
                onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text))
                    .fetchSemanticsNodes()
                    .map { it.boundsInRoot }

            mainClock.advanceTimeByFrame()
            assertEquals(0, rays())
            runOnIdle { state = TrainingSummary.Completed(previewDailyTraining(completed = true)) }
            mainClock.advanceTimeByFrame()
            val start = rays()
            val bounds = textBounds()
            assertTrue(bounds.isNotEmpty())
            mainClock.advanceTimeBy(128)
            val middle = rays()
            assertEquals(bounds, textBounds())
            mainClock.advanceTimeBy(128)
            val end = rays()
            assertTrue(end > 0)
            assertEquals(bounds, textBounds())
            if (durationScale == 0f) {
                assertEquals(end, start)
                assertEquals(end, middle)
            } else {
                assertTrue(start in 1 until middle && middle < end, "rays $start $middle $end")
            }
            runOnIdle { visible = false }
            mainClock.advanceTimeByFrame()
            runOnIdle { visible = true }
            mainClock.advanceTimeByFrame()
            assertEquals(end, rays())
        }
    }
}
