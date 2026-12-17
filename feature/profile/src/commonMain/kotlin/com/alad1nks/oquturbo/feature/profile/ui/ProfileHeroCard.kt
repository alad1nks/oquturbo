package com.alad1nks.oquturbo.feature.profile.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.alad1nks.oquturbo.core.data.model.GameActivityTotals
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboType
import com.alad1nks.oquturbo.core.designsystem.theme.decorativeAccent
import com.alad1nks.oquturbo.core.designsystem.theme.success
import com.alad1nks.oquturbo.core.ui.component.AppCard
import com.alad1nks.oquturbo.core.ui.component.AppCardTone
import com.alad1nks.oquturbo.resources.AppResource
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ProfileHeroCard(
    uiState: ProfileUiState,
    totals: GameActivityTotals?,
    notice: IdentityNotice?,
    onRanksClick: () -> Unit,
) {
    val first = !uiState.hasGameActivity && uiState.displayName.isNullOrBlank()
    val name =
        if (first) {
            stringResource(AppResource.String.profile_identity_first)
        } else {
            uiState.displayName ?: stringResource(AppResource.String.profile_player_name)
        }
    val subtitle =
        if (first) {
            stringResource(AppResource.String.profile_identity_prompt)
        } else {
            uiState.selectedTitle?.let { stringResource(it.titleResource()) }
        }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        IdentityHeader(name, uiState.avatar, subtitle)
        notice?.let {
            Text(
                stringResource(
                    if (it == IdentityNotice.TitleSaved) {
                        AppResource.String.profile_identity_saved
                    } else {
                        AppResource.String.profile_identity_unchanged
                    },
                ),
                Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
                color = MaterialTheme.colorScheme.success,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium,
            )
        }
        RankProgress(uiState, onRanksClick)
        if (totals != null) {
            AppCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        stringResource(AppResource.String.profile_identity_lifetime),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    if (totals.sessionCount == 0L && !uiState.hasGameActivity) {
                        Text(stringResource(AppResource.String.profile_identity_empty))
                    } else {
                        val minutes = totals.durationMillis / 60_000
                        Text(
                            stringResource(
                                AppResource.String.profile_identity_totals,
                                totals.correctAnswers.toString(),
                                totals.sessionCount.toString(),
                            ) + "\n" +
                                stringResource(
                                    AppResource.String.profile_identity_time,
                                    uiState.completedTrainings.toString(),
                                    (minutes / 60).toString(),
                                    (minutes % 60).toString(),
                                ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun IdentityHeader(title: String, avatar: PersonalizationId, subtitle: String?) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val brand = stringResource(AppResource.String.daily_mind_app_name)
        val profile = stringResource(AppResource.String.profile_title)
        Text(
            "$brand    /    $profile".uppercase(),
            style = OquTurboType.metadata,
            color = colors.primary,
            textAlign = TextAlign.Center,
        )
        Text(
            title,
            Modifier.semantics {
                heading()
            },
            style = MaterialTheme.typography.headlineLarge,
            textAlign = TextAlign.Center,
        )
        ProfileAvatar(avatar)
        subtitle?.let {
            Text(it, style = MaterialTheme.typography.titleLarge, color = colors.primary, textAlign = TextAlign.Center)
        }
    }
}

@Composable
internal fun ProfileAvatar(avatar: PersonalizationId) {
    val description = stringResource(avatar.titleResource())
    val colors = MaterialTheme.colorScheme
    if (avatar != PersonalizationId.DefaultAvatar) {
        Icon(avatar.icon(), description, Modifier.size(72.dp), tint = colors.primary)
        return
    }
    // Sunprint vector geometry in a 72-unit view box.
    Canvas(Modifier.size(72.dp).semantics { contentDescription = description }) {
        val unit = size.width / 72f
        repeat(12) { index ->
            rotate(30f * index) {
                drawLine(
                    colors.decorativeAccent,
                    Offset(center.x, 8.25f * unit),
                    Offset(center.x, 17.25f * unit),
                    9f * unit,
                    StrokeCap.Round,
                )
            }
        }
        drawCircle(colors.onBackground, 18.75f * unit)
        for (x in listOf(27.375f, 39.375f)) {
            drawOval(colors.background, Offset(x * unit, 31.125f * unit), Size(5.25f * unit, 8.25f * unit))
        }
    }
}

@Composable
private fun RankProgress(state: ProfileUiState, onRanksClick: () -> Unit) {
    val twilight = state.personalization.any { it.isSelected && it.id == PersonalizationId.TwilightBackground }
    val rank = stringResource(AppResource.String.profile_rank_neutral_format, state.rankIndex + 1)
    val rankName = stringArrayResource(AppResource.Array.profile_rank_names).getOrNull(state.rankIndex)
    val range =
        if (state.isBeyondKnownRankRange) {
            stringResource(AppResource.String.profile_highest_rank)
        } else {
            stringResource(
                AppResource.String.profile_rank_range_format,
                state.currentRankFirstLevel,
                state.currentRankLastLevel,
            )
        }
    AppCard(
        onClick = onRanksClick,
        modifier = Modifier.fillMaxWidth(),
        tone = if (twilight) AppCardTone.Secondary else AppCardTone.Primary,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                listOfNotNull(rank, rankName, range).joinToString("  /  ").uppercase(),
                style = OquTurboType.metadata,
                color = MaterialTheme.colorScheme.primary,
            )
            val level = stringResource(AppResource.String.profile_overall_level_format, state.normalizedLevel)
            val xp = stringResource(AppResource.String.profile_xp_format, state.currentLevelXp, state.nextLevelXp)
            Text("$level  ·  $xp", style = MaterialTheme.typography.titleLarge)
            val remaining = (state.nextLevelXp - state.currentLevelXp).coerceAtLeast(0)
            val nextLevel =
                when {
                    !state.hasGameActivity -> stringResource(AppResource.String.profile_identity_xp, state.nextLevelXp)
                    else ->
                        stringResource(
                            AppResource.String.profile_identity_next,
                            remaining,
                            state.normalizedLevel + 1,
                        )
                }
            val nextRank =
                if (state.nextRank == null || !state.hasGameActivity) {
                    null
                } else {
                    stringResource(AppResource.String.profile_identity_rank, state.currentRankLastLevel + 1)
                }
            Text(listOfNotNull(nextLevel, nextRank).joinToString(" "), style = MaterialTheme.typography.bodyLarge)
        }
    }
}
