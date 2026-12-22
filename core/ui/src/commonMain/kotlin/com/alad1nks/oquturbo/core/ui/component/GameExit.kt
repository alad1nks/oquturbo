package com.alad1nks.oquturbo.core.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.core.ui.preview.ScreenshotPreview
import com.alad1nks.oquturbo.resources.AppResource
import org.jetbrains.compose.resources.stringResource

private class ExitShortcut {
    var request: (() -> Unit)? = null
}

private val LocalExitShortcut = staticCompositionLocalOf<ExitShortcut?> { null }

/** Only the hub opts in. Standalone games retain their own keyboard handling. */
@Composable
fun GameExitHost(content: @Composable () -> Unit) {
    val shortcut = remember { ExitShortcut() }
    CompositionLocalProvider(LocalExitShortcut provides shortcut) {
        Box(
            Modifier.onPreviewKeyEvent { event ->
                val request = shortcut.request
                if (event.key != Key.Escape || request == null) return@onPreviewKeyEvent false
                // Open on release so a held Escape cannot immediately dismiss the dialog.
                if (event.type == KeyEventType.KeyUp) request()
                true
            },
            propagateMinConstraints = true,
        ) {
            content()
        }
    }
}

@Composable
fun GameExitHandler(
    enabled: Boolean,
    onExit: (() -> Unit)?,
    paused: Boolean = false,
    onPause: (() -> Unit)? = null,
    onResume: () -> Unit = {},
    onConfirmationChanged: ((Boolean) -> Unit)? = null,
) {
    val shortcut = LocalExitShortcut.current ?: return
    if (!enabled || onExit == null) return
    var confirming by remember { mutableStateOf(false) }
    var resumeAfterCancel by remember { mutableStateOf(false) }
    val request by rememberUpdatedState {
        if (!confirming) {
            resumeAfterCancel = !paused
            confirming = true
        }
    }
    LifecycleResumeEffect(shortcut) {
        val callback = { request() }
        shortcut.request = callback
        onPauseOrDispose {
            if (shortcut.request === callback) shortcut.request = null
            resumeAfterCancel = false
        }
    }
    if (confirming) {
        val notify by rememberUpdatedState(onConfirmationChanged)
        DisposableEffect(Unit) {
            notify?.invoke(true)
            onDispose { notify?.invoke(false) }
        }
        // Some games can only pause after correct-answer feedback has ended.
        LaunchedEffect(onPause, paused) {
            if (!paused) onPause?.invoke()
        }
        val cancel = {
            if (confirming) {
                confirming = false
                if (resumeAfterCancel && paused) onResume()
            }
        }
        Dialog(onDismissRequest = cancel) {
            ExitPrompt(cancel) {
                if (confirming) {
                    confirming = false
                    onExit()
                }
            }
        }
    }
}

@Composable
private fun ExitPrompt(onCancel: () -> Unit, onLeave: () -> Unit) {
    val focus = remember { FocusRequester() }
    Surface(
        shape = MaterialTheme.shapes.large,
        modifier =
            Modifier.onPreviewKeyEvent { event ->
                if (event.key != Key.Escape) return@onPreviewKeyEvent false
                if (event.type == KeyEventType.KeyUp) onCancel()
                true
            },
    ) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(AppResource.String.game_exit_title), style = MaterialTheme.typography.headlineSmall)
            Text(stringResource(AppResource.String.game_exit_message))
            AppButton(
                stringResource(AppResource.String.game_exit_cancel),
                onCancel,
                Modifier.fillMaxWidth().focusRequester(focus),
            )
            AppButton(stringResource(AppResource.String.game_exit_leave), onLeave, Modifier.fillMaxWidth())
        }
    }
    LaunchedEffect(focus) { focus.requestFocus() }
}

@androidx.compose.ui.tooling.preview.Preview(name = "Leave game", widthDp = 320, heightDp = 300)
@ScreenshotPreview
@Composable
private fun GameExitPreview() {
    OquTurboTheme { ExitPrompt({}, {}) }
}
