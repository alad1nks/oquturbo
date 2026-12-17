package com.alad1nks.oquturbo.feature.remembernumbermenu.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboLayout
import com.alad1nks.oquturbo.core.ui.component.AppButton
import com.alad1nks.oquturbo.core.ui.component.AppCard
import com.alad1nks.oquturbo.core.ui.component.AppCardTone
import com.alad1nks.oquturbo.core.ui.component.PageHeader
import com.alad1nks.oquturbo.resources.AppResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun RememberNumberMenuContentColumn(
    mode: SprintMode,
    onModeChange: (SprintMode) -> Unit,
    record: Int?,
    onPlayClick: (Int, String) -> Unit,
    onCustomClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = OquTurboLayout.pageGutter, vertical = OquTurboLayout.sectionGap),
        verticalArrangement = Arrangement.spacedBy(OquTurboLayout.gap),
    ) {
        item {
            PageHeader(
                title = stringResource(AppResource.String.remember_number_menu_title),
                subtitle = stringResource(AppResource.String.remember_number_menu_subtitle),
            )
        }
        item {
            SprintMode.entries.forEach { option ->
                val title =
                    when (option) {
                        SprintMode.Classic -> AppResource.String.remember_number_menu_item_classic_title
                        SprintMode.Binary -> AppResource.String.remember_number_menu_item_binary_title
                        SprintMode.Custom -> AppResource.String.remember_number_menu_item_custom_title
                    }
                AppButton(
                    label = stringResource(title),
                    onClick = { onModeChange(option) },
                    selected = mode == option,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                )
            }
        }
        item {
            val description =
                when (mode) {
                    SprintMode.Classic -> AppResource.String.remember_number_menu_item_classic_subtitle
                    SprintMode.Binary -> AppResource.String.remember_number_menu_item_binary_subtitle
                    SprintMode.Custom -> AppResource.String.remember_number_menu_item_custom_subtitle
                }
            AppCard(tone = AppCardTone.Primary, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(description),
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    textAlign = TextAlign.Center,
                )
                if (record != null && mode != SprintMode.Custom) {
                    Text(
                        text = stringResource(AppResource.String.remember_number_game_record, record),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
        item {
            AppButton(
                label =
                    stringResource(
                        if (mode == SprintMode.Custom) {
                            AppResource.String.remember_number_menu_item_custom_dialog_title
                        } else {
                            AppResource.String.remember_number_menu_item_custom_dialog_play_button
                        },
                    ),
                onClick = {
                    val digits = mode.digits
                    if (digits == null) onCustomClick() else onPlayClick(4, digits)
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
