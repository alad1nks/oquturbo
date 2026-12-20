package com.alad1nks.oquturbo.feature.games.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboLayout
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboType
import com.alad1nks.oquturbo.core.ui.component.AppButton
import com.alad1nks.oquturbo.core.ui.component.GameMenuItem
import com.alad1nks.oquturbo.core.ui.component.appBackground
import com.alad1nks.oquturbo.core.ui.preview.ScreenshotPreview
import com.alad1nks.oquturbo.feature.games.model.TrainingGame
import com.alad1nks.oquturbo.feature.games.ui.GamesUiState.Skill
import com.alad1nks.oquturbo.resources.AppResource
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun GamesRoute(
    onGameClick: (TrainingGame) -> Unit,
    modifier: Modifier = Modifier,
) {
    GamesScreen(GamesUiState(), onGameClick, modifier)
}

@Composable
private fun GamesScreen(
    uiState: GamesUiState,
    onGameClick: (TrainingGame) -> Unit,
    modifier: Modifier = Modifier,
    initialSkill: Skill? = null,
) {
    var skillName by rememberSaveable { mutableStateOf(initialSkill?.name) }
    val skill = skillName?.let { Skill.valueOf(it) }
    val games = uiState.catalog(skill)
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val firstFilter = remember { FocusRequester() }
    BoxWithConstraints(modifier = modifier.fillMaxSize().appBackground()) {
        val wide = maxWidth >= 800.dp
        val gap = if (wide) OquTurboLayout.sectionGap else OquTurboLayout.gap
        val gutter = if (wide) 40.dp else OquTurboLayout.pageGutter
        val pageWidth = if (wide) 1200.dp else OquTurboLayout.pageMaxWidth
        val cardWidth =
            with(LocalDensity.current) {
                val content = minOf(constraints.maxWidth, pageWidth.roundToPx()) - 2 * gutter.roundToPx()
                val width = if (wide) (content - gap.roundToPx()) / 2 else content
                width.coerceAtLeast(0).toDp()
            }
        Column(
            modifier =
                Modifier.align(Alignment.TopCenter)
                    .widthIn(max = pageWidth)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .verticalScroll(scroll)
                    .padding(horizontal = gutter, vertical = OquTurboLayout.pageGutter),
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            GamesHeader()
            SkillFilters(skill, firstFilter) { skillName = it?.name }
            if (skill != null) {
                Text(
                    stringResource(
                        AppResource.String.library_count,
                        stringResource(skill.titleResource()),
                        games.size,
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.semantics { heading() },
                )
            }
            // Keep each card in the same composition as its position changes across the breakpoint.
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                maxItemsInEachRow = if (wide) 2 else 1,
                horizontalArrangement = Arrangement.spacedBy(gap),
                verticalArrangement = Arrangement.spacedBy(gap),
            ) {
                for (game in games) {
                    key(game) {
                        val copy = game.libraryCopy()
                        GameMenuItem(
                            tile = stringResource(copy.tile),
                            skill = stringResource(copy.skill),
                            title = stringResource(game.titleResource()),
                            rule = stringResource(copy.rule),
                            onClick = { onGameClick(game) },
                            modifier = Modifier.width(cardWidth),
                        )
                    }
                }
            }
            if (skill != null) {
                AppButton(
                    label = stringResource(AppResource.String.library_all),
                    onClick = {
                        skillName = null
                        firstFilter.requestFocus()
                        scope.launch { scroll.scrollTo(0) }
                    },
                    modifier = Modifier.align(Alignment.CenterHorizontally).widthIn(max = 350.dp).fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun GamesHeader() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            stringResource(AppResource.String.library_practice),
            style = OquTurboType.metadata,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            stringResource(AppResource.String.oquturbo_navigation_games),
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            stringResource(AppResource.String.library_intro),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SkillFilters(skill: Skill?, firstFilter: FocusRequester, onSelect: (Skill?) -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AppButton(
            label = stringResource(AppResource.String.library_all),
            selected = skill == null,
            modifier = Modifier.focusRequester(firstFilter),
            onClick = { onSelect(null) },
        )
        AppButton(
            label = stringResource(Skill.Memory.titleResource()),
            selected = skill == Skill.Memory,
            onClick = { onSelect(Skill.Memory) },
        )
        AppButton(
            label =
                stringResource(
                    if (expanded) AppResource.String.library_show_fewer_skills else AppResource.String.library_skills,
                ),
            selected = false,
            onClick = { expanded = !expanded },
        )
        Skill.entries.filter { it != Skill.Memory && (expanded || skill == it) }.forEach { option ->
            AppButton(
                label = stringResource(option.titleResource()),
                selected = skill == option,
                onClick = { onSelect(option) },
            )
        }
    }
}

private data class LibraryCopy(val skill: StringResource, val rule: StringResource, val tile: StringResource)

private fun TrainingGame.libraryCopy(): LibraryCopy =
    when (this) {
        TrainingGame.MemoryGrid ->
            LibraryCopy(
                AppResource.String.library_memory_grid,
                AppResource.String.library_rule_memory_grid,
                AppResource.String.library_tile_memory_grid,
            )
        TrainingGame.NumberTrail ->
            LibraryCopy(
                AppResource.String.library_number_trail,
                AppResource.String.library_rule_number_trail,
                AppResource.String.library_tile_number_trail,
            )
        TrainingGame.NumberSprint ->
            LibraryCopy(
                AppResource.String.library_number_sprint,
                AppResource.String.library_rule_number_sprint,
                AppResource.String.library_tile_number_sprint,
            )
        TrainingGame.WideEye ->
            LibraryCopy(
                AppResource.String.library_wide_eye,
                AppResource.String.library_rule_wide_eye,
                AppResource.String.library_tile_wide_eye,
            )
        TrainingGame.DontTap ->
            LibraryCopy(
                AppResource.String.library_dont_tap,
                AppResource.String.library_rule_dont_tap,
                AppResource.String.library_tile_dont_tap,
            )
        TrainingGame.WordFlow ->
            LibraryCopy(
                AppResource.String.library_word_flow,
                AppResource.String.library_rule_word_flow,
                AppResource.String.library_tile_word_flow,
            )
        TrainingGame.DualFocus ->
            LibraryCopy(
                AppResource.String.library_dual_focus,
                AppResource.String.library_rule_dual_focus,
                AppResource.String.library_tile_dual_focus,
            )
        TrainingGame.RotationMatch ->
            LibraryCopy(
                AppResource.String.library_rotation_match,
                AppResource.String.library_rule_rotation_match,
                AppResource.String.library_tile_rotation_match,
            )
        TrainingGame.SymbolCount ->
            LibraryCopy(
                AppResource.String.library_symbol_count,
                AppResource.String.library_rule_symbol_count,
                AppResource.String.library_tile_symbol_count,
            )
        TrainingGame.RuleSwitch ->
            LibraryCopy(
                AppResource.String.library_rule_switch,
                AppResource.String.library_rule_rule_switch,
                AppResource.String.library_tile_rule_switch,
            )
    }

private fun TrainingGame.titleResource(): StringResource =
    when (this) {
        TrainingGame.NumberSprint -> AppResource.String.remember_number_title
        TrainingGame.WideEye -> AppResource.String.kenkoz_title
        TrainingGame.DontTap -> AppResource.String.baspa_title
        TrainingGame.MemoryGrid -> AppResource.String.memory_grid_title
        TrainingGame.WordFlow -> AppResource.String.word_flow_title
        TrainingGame.DualFocus -> AppResource.String.dual_focus_title
        TrainingGame.RotationMatch -> AppResource.String.rotation_match_title
        TrainingGame.NumberTrail -> AppResource.String.number_trail_title
        TrainingGame.SymbolCount -> AppResource.String.symbol_count_title
        TrainingGame.RuleSwitch -> AppResource.String.rule_switch_title
    }

private fun GamesUiState.Skill.titleResource(): StringResource =
    when (this) {
        GamesUiState.Skill.Memory -> AppResource.String.games_skill_memory
        GamesUiState.Skill.Attention -> AppResource.String.games_skill_attention
        GamesUiState.Skill.Reaction -> AppResource.String.games_skill_reaction
        GamesUiState.Skill.Reading -> AppResource.String.games_skill_reading
        GamesUiState.Skill.Vision -> AppResource.String.games_skill_vision
    }

@Preview(
    name = "Games — English",
    widthDp = 390,
    heightDp = 1400,
    locale = "en",
)
@ScreenshotPreview
@Composable
private fun GamesScreenPreview() {
    GamesScreenPreviewContent()
}

@Preview(
    name = "Games — Russian",
    widthDp = 390,
    heightDp = 1400,
    locale = "ru",
)
@ScreenshotPreview
@Composable
private fun GamesScreenRussianPreview() {
    GamesScreenPreviewContent()
}

@Preview(
    name = "Games — Kazakh",
    widthDp = 390,
    heightDp = 1400,
    locale = "kk",
)
@ScreenshotPreview
@Composable
private fun GamesScreenKazakhPreview() {
    GamesScreenPreviewContent()
}

@Preview(
    name = "Games — compact Kazakh",
    widthDp = 320,
    heightDp = 1200,
    locale = "kk",
)
@ScreenshotPreview
@Composable
private fun GamesScreenCompactKazakhPreview() {
    GamesScreenPreviewContent()
}

@Composable
private fun GamesScreenPreviewContent() {
    OquTurboTheme {
        GamesScreen(
            uiState = GamesUiState(),
            onGameClick = {},
        )
    }
}

@Preview(name = "Games Number Trail compact Kazakh", widthDp = 320, heightDp = 2200, locale = "kk")
@ScreenshotPreview
@Composable
private fun NumberTrailCatalogCompactPreview() {
    GamesScreenPreviewContent()
}

@Preview(name = "Games Symbol Count compact Kazakh", widthDp = 320, heightDp = 2400, locale = "kk")
@ScreenshotPreview
@Composable
private fun SymbolCountCatalogCompactPreview() {
    OquTurboTheme { GamesScreen(GamesUiState(), {}) }
}

@Preview(name = "Games Rule Switch compact Kazakh", widthDp = 320, heightDp = 2600, locale = "kk")
@ScreenshotPreview
@Composable
private fun RuleSwitchCatalogCompactPreview() {
    OquTurboTheme { GamesScreen(GamesUiState(), {}) }
}

@Preview(name = "Games memory", widthDp = 390, heightDp = 844, locale = "en")
@ScreenshotPreview
@Composable
private fun MemoryFilterPreview() {
    OquTurboTheme { GamesScreen(GamesUiState(), {}, initialSkill = Skill.Memory) }
}

@Preview(name = "Games large text", widthDp = 320, heightDp = 1800, fontScale = 1.5f, locale = "ru")
@ScreenshotPreview
@Composable
private fun MemoryFilterLargePreview() {
    OquTurboTheme(darkTheme = true) { GamesScreen(GamesUiState(), {}, initialSkill = Skill.Memory) }
}

@Preview(name = "Games wide", widthDp = 900, heightDp = 1700, locale = "en")
@ScreenshotPreview
@Composable
private fun WideCatalogPreview() {
    OquTurboTheme(darkTheme = true) { GamesScreen(GamesUiState(), {}) }
}

@Preview(name = "Games tablet", widthDp = 800, heightDp = 1000, locale = "en")
@ScreenshotPreview
@Composable
private fun TabletCatalogPreview() {
    OquTurboTheme { GamesScreen(GamesUiState(), {}) }
}

@Preview(name = "Games desktop memory", widthDp = 1440, heightDp = 860, locale = "en")
@ScreenshotPreview
@Composable
private fun DesktopMemoryPreview() {
    OquTurboTheme { GamesScreen(GamesUiState(), {}, initialSkill = Skill.Memory) }
}
