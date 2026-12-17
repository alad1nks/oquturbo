package com.alad1nks.oquturbo.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboLayout
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboType
import com.alad1nks.oquturbo.core.ui.preview.ScreenshotPreview

@Composable
fun GameMenuItem(
    tile: String,
    skill: String,
    title: String,
    rule: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppCard(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        BoxWithConstraints(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
            val colors = MaterialTheme.colorScheme
            val stacked = maxWidth < 260.dp * LocalDensity.current.fontScale
            val details: @Composable () -> Unit = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(skill, style = OquTurboType.metadata, color = colors.primary)
                    Text(title, style = MaterialTheme.typography.titleLarge)
                    Text(rule, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                }
            }
            if (stacked) {
                Box(Modifier.padding(horizontal = 12.dp)) { details() }
            } else {
                Row(
                    modifier = Modifier.padding(end = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier =
                            Modifier
                                .width(64.dp)
                                .heightIn(min = 80.dp)
                                .background(colors.primaryContainer, MaterialTheme.shapes.medium)
                                .clearAndSetSemantics {},
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(tile, style = OquTurboType.metadata, color = colors.onPrimaryContainer)
                    }
                    details()
                }
            }
        }
    }
}

@Composable
fun GameMenuItem(
    imageVector: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier.padding(OquTurboLayout.gap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GameMenuItemIcon(imageVector = imageVector)
            Spacer(modifier = Modifier.width(OquTurboLayout.gap))
            GameMenuItemTitleAndSubtitle(
                title = title,
                subtitle = subtitle,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun GameMenuItemIcon(
    imageVector: ImageVector,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.size(OquTurboLayout.menuIconTileSize),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = imageVector,
                contentDescription = null,
                modifier = Modifier.size(OquTurboLayout.menuIconSize),
            )
        }
    }
}

@Composable
private fun GameMenuItemTitleAndSubtitle(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(OquTurboLayout.tightGap),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(
    name = "Game menu item",
    widthDp = 390,
    heightDp = 120,
)
@ScreenshotPreview
@Composable
private fun GameMenuItemItemPreview() {
    OquTurboTheme {
        Surface {
            GameMenuItem(
                imageVector = Icons.Outlined.Timer,
                title = "Game Title",
                subtitle = "Game Subtitle",
                onClick = {},
                modifier = Modifier.padding(OquTurboLayout.gap),
            )
        }
    }
}

@Preview(
    name = "Game menu items — matching height",
    widthDp = 720,
    heightDp = 220,
)
@ScreenshotPreview
@Composable
private fun GameMenuItemsMatchingHeightPreview() {
    OquTurboTheme {
        Surface {
            Row(
                modifier = Modifier.height(IntrinsicSize.Min).padding(OquTurboLayout.gap),
                horizontalArrangement = Arrangement.spacedBy(OquTurboLayout.gap),
            ) {
                GameMenuItem(
                    imageVector = Icons.Outlined.Timer,
                    title = "Short title",
                    subtitle = "Short subtitle",
                    onClick = {},
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                GameMenuItem(
                    imageVector = Icons.Outlined.Timer,
                    title = "A deliberately long game title",
                    subtitle = "A longer subtitle that wraps onto multiple lines at this width",
                    onClick = {},
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }
        }
    }
}
