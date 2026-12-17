package com.alad1nks.oquturbo.feature.profile.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.alad1nks.oquturbo.core.data.model.GameActivityTotals
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboLayout
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.core.ui.component.AppButton
import com.alad1nks.oquturbo.core.ui.component.appBackground
import com.alad1nks.oquturbo.core.ui.preview.ScreenshotPreview
import com.alad1nks.oquturbo.resources.AppResource
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ProfileRouteContent(
    viewModel: ProfileViewModel,
    onEditProfileClick: () -> Unit,
    onRanksClick: () -> Unit,
    onAchievementsClick: () -> Unit,
    onTitlesClick: () -> Unit,
    onPersonalizationClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onStatsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val totals by viewModel.totals.collectAsState(initial = null)
    var notice by remember { mutableStateOf<IdentityNotice?>(null) }
    val scope = rememberCoroutineScope()
    LifecycleResumeEffect(viewModel) {
        val job =
            scope.launch {
                notice = viewModel.returnNotice()
                delay(4_000)
                notice = null
            }
        viewModel.refreshProfile()
        onPauseOrDispose { job.cancel() }
    }

    ProfileScreen(
        uiState = uiState,
        totals = totals,
        notice = notice,
        onEditProfileClick = {
            viewModel.openingEditor()
            onEditProfileClick()
        },
        onRanksClick = onRanksClick,
        onAchievementsClick = {
            viewModel.openingTitles()
            onAchievementsClick()
        },
        onTitlesClick = {
            viewModel.openingTitles()
            onTitlesClick()
        },
        onPersonalizationClick = onPersonalizationClick,
        onSettingsClick = onSettingsClick,
        onStatsClick = onStatsClick,
        onRetryPracticeHistory = viewModel::retryPracticeHistory,
        modifier = modifier,
    )
}

@Composable
internal fun ProfileScreen(
    uiState: ProfileUiState,
    onEditProfileClick: () -> Unit,
    onRanksClick: () -> Unit,
    onAchievementsClick: () -> Unit,
    onTitlesClick: () -> Unit,
    onPersonalizationClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onStatsClick: () -> Unit,
    modifier: Modifier = Modifier,
    onRetryPracticeHistory: () -> Unit = {},
    totals: GameActivityTotals? = null,
    notice: IdentityNotice? = null,
) {
    val listState = rememberLazyListState()
    LaunchedEffect(notice) {
        if (notice != null) listState.scrollToItem(0)
    }
    val settingsLabel = stringResource(AppResource.String.profile_settings_content_description)
    BoxWithConstraints(modifier = modifier.fillMaxSize().appBackground().statusBarsPadding()) {
        val compact = maxHeight < 720.dp || maxWidth < 390.dp || LocalDensity.current.fontScale > 1f
        LazyColumn(
            state = listState,
            modifier =
                Modifier
                    .align(Alignment.TopCenter)
                    .widthIn(max = OquTurboLayout.pageMaxWidth)
                    .fillMaxWidth(),
            contentPadding =
                PaddingValues(
                    start = OquTurboLayout.pageGutter,
                    top = if (compact) 8.dp else 24.dp,
                    end = OquTurboLayout.pageGutter,
                    bottom = 32.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            if (compact) {
                item {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                        val interactions = remember { MutableInteractionSource() }
                        val focused by interactions.collectIsFocusedAsState()
                        val ring =
                            if (focused) {
                                Modifier.border(
                                    OquTurboLayout.focusStroke,
                                    MaterialTheme.colorScheme.onSurface,
                                    MaterialTheme.shapes.medium,
                                )
                            } else {
                                Modifier
                            }
                        FilledTonalIconButton(
                            onClick = onSettingsClick,
                            modifier = Modifier.size(48.dp).then(ring),
                            interactionSource = interactions,
                            shape = MaterialTheme.shapes.medium,
                        ) {
                            Icon(Icons.Filled.Settings, contentDescription = settingsLabel)
                        }
                    }
                }
            }
            item {
                ProfileHeroCard(uiState, totals, notice, onRanksClick)
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    AppButton(
                        stringResource(AppResource.String.profile_edit_profile),
                        onEditProfileClick,
                        Modifier.fillMaxWidth(),
                    )
                    AppButton(
                        stringResource(AppResource.String.profile_identity_achievements),
                        onAchievementsClick,
                        Modifier.fillMaxWidth(),
                        selected = false,
                    )
                    if (!compact) {
                        AppButton(
                            stringResource(AppResource.String.profile_settings_title),
                            onSettingsClick,
                            Modifier.fillMaxWidth().semantics { contentDescription = settingsLabel },
                            selected = false,
                        )
                    }
                }
            }
            if (uiState.showNewRankBanner) {
                item { NewRankBanner() }
            }
            item {
                ProfileSummarySection(
                    uiState = uiState,
                    onStatsClick = onStatsClick,
                    onAchievementsClick = onAchievementsClick,
                    onRetryPracticeHistory = onRetryPracticeHistory,
                )
            }
            item {
                ProfileAchievementsSection(
                    achievements = uiState.achievements,
                    onAllAchievementsClick = onAchievementsClick,
                    practiceHistory = uiState.practiceHistory,
                    onRetryPracticeHistory = onRetryPracticeHistory,
                )
            }
            item {
                AppButton(
                    stringResource(AppResource.String.profile_choose_title),
                    onTitlesClick,
                    Modifier.fillMaxWidth(),
                    selected = false,
                )
            }
            item {
                ProfilePersonalizationSection(
                    items = uiState.personalization,
                    onClick = onPersonalizationClick,
                )
            }
            item {
                ProfileRecentlyUnlockedSection(recentUnlocks = uiState.recentUnlocks)
            }
        }
    }
}

@Composable
private fun ProfilePreviewContent(
    uiState: ProfileUiState,
    darkTheme: Boolean = false,
    notice: IdentityNotice? = null,
) {
    OquTurboTheme(darkTheme = darkTheme) {
        ProfileScreen(
            uiState = uiState,
            notice = notice,
            totals =
                if (uiState.hasGameActivity) {
                    GameActivityTotals(310, 22_320_000, (uiState.level - 1) * 500L + uiState.currentLevelXp)
                } else {
                    GameActivityTotals()
                },
            onEditProfileClick = {},
            onRanksClick = {},
            onAchievementsClick = {},
            onTitlesClick = {},
            onPersonalizationClick = {},
            onSettingsClick = {},
            onStatsClick = {},
        )
    }
}

@Preview(
    name = "New user",
    widthDp = 390,
    heightDp = 1000,
)
@ScreenshotPreview
@Composable
private fun ProfileNewUserPreview() {
    ProfilePreviewContent(uiState = ProfileDemoData.newUser)
}

@Preview(
    name = "Mid rank tablet",
    widthDp = 800,
    heightDp = 1100,
)
@ScreenshotPreview
@Composable
private fun ProfileMidRankPreview() {
    ProfilePreviewContent(uiState = ProfileDemoData.midRank)
}

@Preview(
    name = "Near next rank",
    widthDp = 390,
    heightDp = 1000,
)
@ScreenshotPreview
@Composable
private fun ProfileNearRankPreview() {
    ProfilePreviewContent(uiState = ProfileDemoData.nearNextRank)
}

@Preview(name = "New rank")
@Composable
private fun ProfileNewRankPreview() {
    ProfilePreviewContent(uiState = ProfileDemoData.newRank)
}

@Preview(name = "Mixed achievements")
@Composable
private fun ProfileAchievementsPreview() {
    ProfilePreviewContent(uiState = ProfileDemoData.mixedAchievements)
}

@Preview(name = "Starter title only")
@Composable
private fun ProfileStarterTitlePreview() {
    ProfilePreviewContent(uiState = ProfileDemoData.noExtraTitles)
}

@Preview(
    name = "Customized compact dark",
    widthDp = 320,
    heightDp = 760,
)
@ScreenshotPreview
@Composable
private fun ProfileCustomizedDarkPreview() {
    ProfilePreviewContent(
        uiState = ProfileDemoData.customized,
        darkTheme = true,
    )
}

@Preview(widthDp = 390, heightDp = 960)
@ScreenshotPreview
@Composable
private fun ProfileSavedTitlePreview() {
    ProfilePreviewContent(uiState = ProfileDemoData.midRank, notice = IdentityNotice.TitleSaved)
}

@Preview(widthDp = 320, heightDp = 1600, locale = "ru", fontScale = 1.5f)
@ScreenshotPreview
@Composable
private fun ProfileUnchangedAvatarPreview() {
    ProfilePreviewContent(uiState = ProfileDemoData.midRank, notice = IdentityNotice.AvatarUnchanged)
}
