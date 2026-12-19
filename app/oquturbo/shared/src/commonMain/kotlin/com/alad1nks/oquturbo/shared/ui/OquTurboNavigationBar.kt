package com.alad1nks.oquturbo.shared.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboLayout
import com.alad1nks.oquturbo.resources.AppResource
import com.alad1nks.oquturbo.shared.navigation.OquTurboTopLevelDestination
import org.jetbrains.compose.resources.stringResource

private val tabShape = RoundedCornerShape(OquTurboLayout.tileRadius)
private val gap = OquTurboLayout.tightGap

internal class NavigationFocus {
    var lastFocused: OquTurboTopLevelDestination? = null
}

@Composable
internal fun OquTurboNavigationBar(
    currentTab: OquTurboTopLevelDestination,
    header: Boolean = false,
    focus: NavigationFocus = remember { NavigationFocus() },
    onNavigateToDestination: (OquTurboTopLevelDestination) -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val wide = maxWidth >= 800.dp
        if (wide && !header) {
            Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.safeDrawing))
        } else if (wide && header) {
            BoxWithConstraints(
                Modifier
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                    )
                    .padding(start = 40.dp, end = 40.dp, top = 32.dp)
                    .widthIn(max = 1120.dp)
                    .fillMaxWidth(),
            ) {
                val tabWidth = 388.dp + (maxWidth - 720.dp) * (92f / 400f)
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        stringResource(AppResource.String.daily_mind_app_name),
                        modifier = Modifier.width(200.dp),
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Box(Modifier.width(tabWidth)) {
                        Tabs(currentTab, focus, onNavigateToDestination)
                    }
                }
            }
        } else if (!header) {
            val gutter = ((maxWidth - 320.dp) / 2).coerceIn(0.dp, OquTurboLayout.pageGutter)
            Box(
                Modifier
                    .windowInsetsPadding(NavigationBarDefaults.windowInsets)
                    .widthIn(max = OquTurboLayout.pageMaxWidth)
                    .padding(horizontal = gutter),
            ) {
                Tabs(currentTab, focus, onNavigateToDestination)
            }
        }
    }
}

@Composable
private fun Tabs(
    currentTab: OquTurboTopLevelDestination,
    focus: NavigationFocus,
    onNavigateToDestination: (OquTurboTopLevelDestination) -> Unit,
) {
    val tabs = OquTurboTopLevelDestination.entries
    val labels = tabs.associateWith { stringResource(it.labelStringResource) }
    val measurer = rememberTextMeasurer()
    val style = MaterialTheme.typography.bodyMedium
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val inset = 6.dp
        val fits =
            with(LocalDensity.current) {
                val available = constraints.maxWidth - 2 * inset.roundToPx()
                val cell = (available - (tabs.size - 1) * gap.roundToPx()) / tabs.size
                labels.values.all { measurer.measure(it, style).size.width <= cell - 2 * gap.roundToPx() }
            }
        Column(
            Modifier
                .background(MaterialTheme.colorScheme.surface, tabShape)
                .focusProperties { onExit = { focus.lastFocused = null } }
                .focusGroup()
                .selectableGroup()
                .padding(horizontal = inset, vertical = OquTurboLayout.textGap),
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            tabs.chunked(if (fits) tabs.size else 2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    row.forEach { tab ->
                        val requester = remember(tab) { FocusRequester() }
                        LaunchedEffect(tab) {
                            if (focus.lastFocused == tab) requester.requestFocus()
                        }
                        NavigationTab(
                            label = labels.getValue(tab),
                            selected = currentTab == tab,
                            onClick = { onNavigateToDestination(tab) },
                            modifier =
                                Modifier.weight(1f).focusRequester(requester).onFocusChanged {
                                    if (it.isFocused) focus.lastFocused = tab
                                },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NavigationTab(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val interactions = remember { MutableInteractionSource() }
    val focused by interactions.collectIsFocusedAsState()
    val pressed by interactions.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) 1f else 0f, tween(120))
    val colors = MaterialTheme.colorScheme
    val background = if (selected) colors.primaryContainer else Color.Transparent
    Box(
        modifier
            .heightIn(min = OquTurboLayout.minTouchTarget)
            .background(lerp(background, colors.primary.copy(alpha = 0.12f), press), tabShape)
            .then(if (focused) Modifier.border(OquTurboLayout.focusStroke, colors.onSurface, tabShape) else Modifier)
            .selectable(
                selected = selected,
                interactionSource = interactions,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            ).padding(gap),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (selected) colors.primary else colors.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
    }
}
