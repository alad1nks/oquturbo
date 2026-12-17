package com.alad1nks.oquturbo.feature.stats.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.ViewColumn
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.alad1nks.oquturbo.feature.stats.model.ActivityStatus
import com.alad1nks.oquturbo.feature.stats.model.ModeTrend
import com.alad1nks.oquturbo.feature.stats.model.StatsGame
import com.alad1nks.oquturbo.feature.stats.model.StatsMode
import com.alad1nks.oquturbo.feature.stats.model.StatsPeriod
import com.alad1nks.oquturbo.feature.stats.model.StatsSkill
import com.alad1nks.oquturbo.feature.stats.model.StatsTrend
import com.alad1nks.oquturbo.feature.stats.model.StatsWeekday
import com.alad1nks.oquturbo.resources.AppResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

internal fun StatsGame.titleResource(): StringResource =
    when (this) {
        StatsGame.NumberSprint -> AppResource.String.remember_number_title
        StatsGame.WideEye -> AppResource.String.kenkoz_title
        StatsGame.DontTap -> AppResource.String.baspa_title
        StatsGame.MemoryGrid -> AppResource.String.memory_grid_title
        StatsGame.WordFlow -> AppResource.String.word_flow_title
        StatsGame.DualFocus -> AppResource.String.dual_focus_title
        StatsGame.RotationMatch -> AppResource.String.rotation_match_title
        StatsGame.NumberTrail -> AppResource.String.number_trail_title
        StatsGame.SymbolCount -> AppResource.String.symbol_count_title
        StatsGame.RuleSwitch -> AppResource.String.rule_switch_title
    }

internal fun StatsGame.icon(): ImageVector =
    when (this) {
        StatsGame.NumberSprint -> Icons.Filled.Bolt
        StatsGame.WideEye -> Icons.Filled.Visibility
        StatsGame.DontTap -> Icons.Filled.Block
        StatsGame.MemoryGrid -> Icons.Filled.GridView
        StatsGame.WordFlow -> Icons.Filled.AutoStories
        StatsGame.DualFocus -> Icons.Filled.ViewColumn
        StatsGame.RotationMatch -> Icons.Filled.RotateRight
        StatsGame.NumberTrail -> Icons.Filled.FormatListNumbered
        StatsGame.SymbolCount -> Icons.Filled.FormatListNumbered
        StatsGame.RuleSwitch -> Icons.Filled.SwapHoriz
    }

internal fun StatsMode.titleResource(): StringResource =
    when (this) {
        StatsMode.Classic -> AppResource.String.remember_number_menu_item_classic_title
        StatsMode.Binary -> AppResource.String.remember_number_menu_item_binary_title
        StatsMode.Custom -> AppResource.String.remember_number_menu_item_custom_title
        StatsMode.Characters -> AppResource.String.kenkoz_game_menu_item_characters_title
        StatsMode.Words -> AppResource.String.kenkoz_game_menu_item_words_title
        StatsMode.FindDifference -> AppResource.String.kenkoz_game_menu_item_find_difference_title
        StatsMode.WideLine -> AppResource.String.kenkoz_game_menu_item_wide_line_title
        StatsMode.Categories -> AppResource.String.baspa_game_menu_categories_title
        StatsMode.Letter -> AppResource.String.baspa_game_menu_letter_title
        StatsMode.WordLength -> AppResource.String.baspa_game_menu_word_length_title
        StatsMode.TextColor -> AppResource.String.baspa_game_menu_text_color_title
        StatsMode.TrueFalse -> AppResource.String.baspa_game_menu_true_false_title
        StatsMode.Math -> AppResource.String.baspa_game_menu_math_title
        StatsMode.SpeedReading -> AppResource.String.baspa_game_menu_speed_reading_title
        StatsMode.Route -> AppResource.String.memory_grid_route_title
        StatsMode.Reverse -> AppResource.String.memory_grid_reverse_title
        StatsMode.Flash -> AppResource.String.memory_grid_flash_title
        StatsMode.Context -> AppResource.String.word_flow_context_mode
        StatsMode.Match -> AppResource.String.dual_focus_match_mode
        StatsMode.Rotation -> AppResource.String.rotation_match_mode
        StatsMode.Ascending -> AppResource.String.number_trail_mode
        StatsMode.Count -> AppResource.String.symbol_count_mode
        StatsMode.Switch -> AppResource.String.rule_switch_mode
    }

@Composable
internal fun ModeTrend.title(): String = modeTitle(mode, variantId)

@Composable
internal fun modeTitle(
    mode: StatsMode,
    variantId: String?,
): String {
    val title = stringResource(mode.titleResource())
    if (mode == StatsMode.Context) {
        val language = variantId?.wordFlowLanguageResource()?.let { stringResource(it) } ?: return title
        return "$title · $language"
    }
    val customSettings = variantId?.toCustomSettings() ?: return title
    return buildString {
        append(title)
        append(" · ")
        append(stringResource(AppResource.String.remember_number_menu_item_custom_dialog_length))
        append(": ")
        append(customSettings.length)
        append(" · ")
        append(stringResource(AppResource.String.remember_number_menu_item_custom_dialog_available_digits))
        append(": ")
        append(customSettings.digits)
    }
}

private fun String.wordFlowLanguageResource(): StringResource? =
    when (this) {
        "en" -> AppResource.String.language_english
        "ru" -> AppResource.String.language_russian
        "kk" -> AppResource.String.language_kazakh
        else -> null
    }

private fun String.toCustomSettings(): CustomSettings? {
    val values =
        split(';').associate { part ->
            val separator = part.indexOf(':')
            if (separator < 1) return null
            part.substring(0, separator) to part.substring(separator + 1)
        }
    return CustomSettings(
        length = values["length"]?.toIntOrNull() ?: return null,
        digits = values["digits"]?.takeIf(String::isNotBlank) ?: return null,
    )
}

private data class CustomSettings(
    val length: Int,
    val digits: String,
)

internal fun StatsPeriod.titleResource(): StringResource =
    when (this) {
        StatsPeriod.SevenDays -> AppResource.String.stats_period_7_days
        StatsPeriod.ThirtyDays -> AppResource.String.stats_period_30_days
        StatsPeriod.AllTime -> AppResource.String.stats_period_all_time
    }

internal fun StatsWeekday.titleResource(): StringResource =
    when (this) {
        StatsWeekday.Monday -> AppResource.String.stats_weekday_mon
        StatsWeekday.Tuesday -> AppResource.String.stats_weekday_tue
        StatsWeekday.Wednesday -> AppResource.String.stats_weekday_wed
        StatsWeekday.Thursday -> AppResource.String.stats_weekday_thu
        StatsWeekday.Friday -> AppResource.String.stats_weekday_fri
        StatsWeekday.Saturday -> AppResource.String.stats_weekday_sat
        StatsWeekday.Sunday -> AppResource.String.stats_weekday_sun
    }

internal fun ActivityStatus.titleResource(): StringResource =
    when (this) {
        ActivityStatus.DailyComplete -> AppResource.String.stats_activity_completed
        ActivityStatus.DailyPartial -> AppResource.String.stats_activity_started
        ActivityStatus.GamesOnly -> AppResource.String.stats_activity_games_only
        ActivityStatus.Missing -> AppResource.String.practice_day_unknown
        ActivityStatus.PracticeUnknownPlan -> AppResource.String.stats_progress_unknown
        ActivityStatus.None -> AppResource.String.stats_activity_none
    }

internal fun StatsSkill.titleResource(): StringResource =
    when (this) {
        StatsSkill.Memory -> AppResource.String.stats_skill_memory
        StatsSkill.Attention -> AppResource.String.stats_skill_attention
        StatsSkill.Reaction -> AppResource.String.stats_skill_reaction
        StatsSkill.PeripheralVision -> AppResource.String.stats_skill_peripheral_vision
        StatsSkill.RecognitionSpeed -> AppResource.String.stats_skill_recognition_speed
        StatsSkill.Reading -> AppResource.String.stats_skill_reading
        StatsSkill.VisualPerception -> AppResource.String.stats_skill_visual_perception
    }

internal fun StatsTrend.titleResource(): StringResource =
    when (this) {
        StatsTrend.Growing -> AppResource.String.stats_trend_growing
        StatsTrend.Declining -> AppResource.String.stats_trend_declining
        StatsTrend.Stable -> AppResource.String.stats_trend_stable
        StatsTrend.NotEnoughData -> AppResource.String.stats_skill_not_enough
    }
