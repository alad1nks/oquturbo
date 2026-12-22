package com.alad1nks.oquturbo.core.ui.component

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration
import kotlin.time.TimeMark
import kotlin.time.TimeSource

/** Preserves remaining exposure time for games without a manual pause overlay. */
class ExposureTimer(private val clock: TimeSource) {
    private val suspended = MutableStateFlow(false)
    val paused = suspended.asStateFlow()
    private var pauseStart: TimeMark? = null

    fun setPaused(value: Boolean): Duration {
        if (value == suspended.value) return Duration.ZERO
        val elapsed = pauseStart?.elapsedNow() ?: Duration.ZERO
        pauseStart = if (value) clock.markNow() else null
        suspended.value = value
        return elapsed
    }

    suspend fun waitForExposure(duration: Duration) {
        var remaining = duration
        while (remaining > Duration.ZERO) {
            paused.first { !it }
            val start = clock.markNow()
            withTimeoutOrNull(remaining) { paused.first { it } } ?: return
            remaining -= start.elapsedNow()
        }
        paused.first { !it }
    }
}
