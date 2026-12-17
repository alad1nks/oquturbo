package com.alad1nks.oquturbo.feature.memorygridmenu.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.tooling.preview.Preview
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboLayout
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.core.ui.component.AppTopBar
import com.alad1nks.oquturbo.core.ui.component.GameMenuItem
import com.alad1nks.oquturbo.core.ui.component.PageHeader
import com.alad1nks.oquturbo.core.ui.component.appBackground
import com.alad1nks.oquturbo.core.ui.preview.ScreenshotPreview
import com.alad1nks.oquturbo.feature.memorygrid.model.MemoryGridGameMode
import org.jetbrains.compose.resources.stringResource
import com.alad1nks.oquturbo.resources.AppResource.String as Strings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MemoryGridMenuScreen(
    onModeClick: (MemoryGridGameMode) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    bests: Map<MemoryGridGameMode, Int> = emptyMap(),
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    Box(modifier.fillMaxSize().appBackground().nestedScroll(scrollBehavior.nestedScrollConnection)) {
        Column(Modifier.align(Alignment.TopCenter).fillMaxSize()) {
            AppTopBar(
                title = stringResource(Strings.memory_grid_title),
                onBackClick = onBackClick,
                scrollBehavior = scrollBehavior,
            )
            LazyColumn(
                modifier =
                    Modifier.align(
                        Alignment.CenterHorizontally,
                    ).widthIn(max = OquTurboLayout.pageMaxWidth).fillMaxWidth().weight(1f),
                contentPadding =
                    PaddingValues(
                        horizontal = OquTurboLayout.pageGutter,
                        vertical = OquTurboLayout.sectionGap,
                    ),
                verticalArrangement = Arrangement.spacedBy(OquTurboLayout.gap),
            ) {
                item {
                    PageHeader(
                        title = stringResource(Strings.memory_grid_choose),
                        subtitle = stringResource(Strings.memory_grid_practice),
                    )
                }
                MemoryGridGameMode.entries.forEachIndexed { index, mode ->
                    item {
                        val (title, rule) =
                            when (mode) {
                                MemoryGridGameMode.Route ->
                                    Strings.memory_grid_forward to Strings.memory_grid_rule
                                MemoryGridGameMode.Reverse ->
                                    Strings.memory_grid_reverse_title to Strings.memory_grid_reverse_rule
                                MemoryGridGameMode.Flash ->
                                    Strings.memory_grid_flash_title to Strings.memory_grid_flash_rule
                            }
                        GameMenuItem(
                            tile = (index + 1).toString(),
                            skill =
                                bests[mode]?.let { stringResource(Strings.memory_grid_best, it) }
                                    ?: stringResource(
                                        if (mode == MemoryGridGameMode.Flash) {
                                            Strings.memory_grid_rounds
                                        } else {
                                            Strings.memory_grid_length
                                        },
                                    ),
                            title = stringResource(title),
                            rule = stringResource(rule),
                            onClick = { onModeClick(mode) },
                        )
                    }
                }
            }
        }
    }
}

@Preview(widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun MemoryGridMenuPreview() {
    OquTurboTheme { MemoryGridMenuScreen({}, {}, bests = mapOf(MemoryGridGameMode.Reverse to 10)) }
}
