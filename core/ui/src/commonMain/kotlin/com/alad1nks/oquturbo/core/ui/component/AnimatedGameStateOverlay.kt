package com.alad1nks.oquturbo.core.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** A fade would expose the stimulus on entry and retain a stale action on exit. */
@Composable
fun <T : Any> AnimatedGameStateOverlay(
    state: T?,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit,
) {
    if (state != null) {
        Box(modifier) { content(state) }
    }
}
