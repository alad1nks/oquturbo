package com.alad1nks.oquturbo.feature.remembernumber.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboLayout
import com.alad1nks.oquturbo.resources.AppResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun NumberDisplay(
    value: String,
    length: Int,
    reading: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = colors.surface,
        shape = MaterialTheme.shapes.large,
        border = if (reading) null else BorderStroke(OquTurboLayout.focusStroke, colors.primary),
    ) {
        BoxWithConstraints(
            Modifier.heightIn(min = if (reading) 160.dp else 84.dp).padding(12.dp),
            contentAlignment = Alignment.Center,
        ) {
            val size = minOf(if (reading) 72f else 44f, maxWidth.value / length / LocalDensity.current.fontScale)
            Row(
                modifier =
                    Modifier.clearAndSetSemantics {
                        if (reading) contentDescription = value.toList().joinToString(" ")
                    },
            ) {
                repeat(length) { index ->
                    Text(
                        text = value.getOrNull(index)?.toString() ?: "–",
                        fontSize = size.sp,
                        lineHeight = (size * 1.2f).sp,
                        fontWeight = FontWeight.Bold,
                        color = if (index < value.length) colors.onSurface else colors.outline,
                    )
                }
            }
        }
    }
}

@Composable
internal fun RememberNumberTextField(
    value: String,
    onEdit: ((String) -> String) -> Unit,
    maxLength: Int,
    modifier: Modifier = Modifier,
) {
    val hint = stringResource(AppResource.String.remember_number_recall)
    BasicTextField(
        value = TextFieldValue(value, TextRange(value.length)),
        onValueChange = { next -> onEdit { next.text.filter { it in '0'..'9' }.take(maxLength) } },
        modifier = modifier.semantics { contentDescription = hint },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, showKeyboardOnFocus = false),
        decorationBox = { innerTextField ->
            Box {
                Box(Modifier.size(1.dp).alpha(0f)) { innerTextField() }
                NumberDisplay(value, maxLength, reading = false)
            }
        },
    )
}

@Composable
internal fun RememberNumberKeypad(
    onEdit: ((String) -> String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.widthIn(max = 400.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        for (row in 0..3) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(3) { column ->
                    val key = row * 3 + column + 1
                    val digit = if (key == 11) "0" else key.toString()
                    val icon =
                        when (key) {
                            10 -> Icons.Outlined.Clear
                            12 -> Icons.AutoMirrored.Outlined.Backspace
                            else -> null
                        }
                    val label =
                        when (key) {
                            10 -> stringResource(AppResource.String.remember_number_clear)
                            12 -> stringResource(AppResource.String.remember_number_delete)
                            else -> digit
                        }
                    NumberKey(label, icon, Modifier.weight(1f)) {
                        onEdit { current ->
                            when (key) {
                                10 -> ""
                                12 -> current.dropLast(1)
                                else -> current + digit
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NumberKey(
    label: String,
    icon: ImageVector?,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val interactions = remember { MutableInteractionSource() }
    val focused by interactions.collectIsFocusedAsState()
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 52.dp).semantics { role = Role.Button },
        interactionSource = interactions,
        color = colors.surface,
        shape = MaterialTheme.shapes.small,
        border =
            if (focused) {
                BorderStroke(
                    OquTurboLayout.focusStroke,
                    colors.primary,
                )
            } else {
                BorderStroke(1.dp, colors.outline)
            },
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (icon == null) {
                Text(label, style = MaterialTheme.typography.titleLarge)
            } else {
                Icon(icon, contentDescription = label)
            }
        }
    }
}
