package com.alad1nks.oquturbo.feature.profile.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.alad1nks.oquturbo.core.data.model.AppLanguage
import com.alad1nks.oquturbo.core.data.reminders.ReminderActionObserver
import com.alad1nks.oquturbo.core.data.reminders.ReminderPickerLabels
import com.alad1nks.oquturbo.core.data.reminders.ReminderState
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboLayout
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboType
import com.alad1nks.oquturbo.core.ui.component.AppButton
import com.alad1nks.oquturbo.core.ui.component.AppButtonState
import com.alad1nks.oquturbo.core.ui.component.AppCard
import com.alad1nks.oquturbo.core.ui.component.AppCardTone
import com.alad1nks.oquturbo.core.ui.component.AppTopBar
import com.alad1nks.oquturbo.core.ui.component.appBackground
import com.alad1nks.oquturbo.core.ui.preview.ScreenshotPreview
import com.alad1nks.oquturbo.resources.AppResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

@Composable
private fun identitySaveState(viewModel: ProfileViewModel, onBackClick: () -> Unit): IdentitySaveState {
    val saveState by viewModel.saveState.collectAsState()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val entryState by lifecycle.currentStateFlow.collectAsState()
    LaunchedEffect(saveState, entryState) {
        // A popped entry can still be composed while its exit animation runs.
        viewModel.finishIdentitySave(lifecycle.currentState, onBackClick)
    }
    return saveState
}

internal fun ProfileViewModel.finishIdentitySave(entryState: Lifecycle.State, onBackClick: () -> Unit) {
    if (entryState == Lifecycle.State.RESUMED && consumeSavedIdentity()) onBackClick()
}

@Composable
internal fun ProfileEditRouteContent(
    viewModel: ProfileViewModel,
    onBackClick: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    var choosingTitle by rememberSaveable { mutableStateOf(false) }
    if (choosingTitle) {
        ProfileTitlesRouteContent(viewModel, onBackClick)
        return
    }
    val saveState = identitySaveState(viewModel, onBackClick)
    ProfileEditScreen(
        uiState,
        onSave = viewModel::updateIdentity,
        onBackClick,
        saveState,
        onChooseTitle = { choosingTitle = true },
    )
}

@Composable
internal fun ProfileEditScreen(
    uiState: ProfileUiState,
    onSave: (String, PersonalizationId) -> Unit,
    onBackClick: () -> Unit,
    saveState: IdentitySaveState = IdentitySaveState.Idle,
    initialAvatar: PersonalizationId = uiState.avatar,
    onChooseTitle: () -> Unit = {},
) {
    ProfileDetailScaffold(
        title = AppResource.String.profile_edit_title,
        onBackClick = { if (!saveState.busy) onBackClick() },
    ) {
        item {
            if (!uiState.identityReady) {
                androidx.compose.material3.LinearProgressIndicator(Modifier.fillMaxWidth())
                return@item
            }
            var name by rememberSaveable { mutableStateOf(uiState.displayName.orEmpty()) }
            var avatarName by rememberSaveable { mutableStateOf(initialAvatar.name) }
            val selected = PersonalizationId.valueOf(avatarName)
            val preview = selected != uiState.avatar
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                IdentityHeader(
                    stringResource(AppResource.String.profile_edit_avatar_label),
                    selected,
                    stringResource(selected.titleResource()) + " · " +
                        stringResource(
                            if (preview) {
                                AppResource.String.profile_identity_preview
                            } else {
                                AppResource.String.profile_identity_current
                            },
                        ),
                )
                AppCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        uiState.personalization.filter { it.category == PersonalizationCategory.Avatar }.forEach {
                            item ->
                            val status =
                                if (item.isSelected) {
                                    stringResource(AppResource.String.profile_identity_current)
                                } else if (item.isUnlocked) {
                                    null
                                } else {
                                    personalizationAvailabilityText(item)
                                }
                            AppButton(
                                listOfNotNull(stringResource(item.id.titleResource()), status).joinToString(" · "),
                                { avatarName = item.id.name },
                                Modifier.fillMaxWidth(),
                                selected = item.id == selected,
                                state = choiceState(item.isUnlocked, saveState),
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    enabled = !saveState.busy,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(AppResource.String.profile_edit_name_label)) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                )
                uiState.selectedTitle?.let { current ->
                    val label = stringResource(AppResource.String.profile_choose_title)
                    AppButton(
                        "$label · " + stringResource(current.titleResource()),
                        onChooseTitle,
                        Modifier.fillMaxWidth(),
                        state = choiceState(!preview && name == uiState.displayName.orEmpty(), saveState),
                        selected = false,
                    )
                }
                IdentityActions(
                    AppResource.String.profile_save,
                    { onSave(name, selected) },
                    onBackClick,
                    saveState,
                )
            }
        }
    }
}

private fun choiceState(enabled: Boolean, saveState: IdentitySaveState) =
    if (enabled && !saveState.busy) AppButtonState.Default else AppButtonState.Disabled

@Composable
private fun IdentityActions(
    saveLabel: StringResource,
    onSave: () -> Unit,
    onBackClick: () -> Unit,
    saveState: IdentitySaveState,
    enabled: Boolean = true,
) {
    if (saveState == IdentitySaveState.Error) {
        Text(stringResource(AppResource.String.profile_identity_failure), color = MaterialTheme.colorScheme.error)
    }
    AppButton(
        stringResource(saveLabel),
        onSave,
        Modifier.fillMaxWidth(),
        state = if (saveState.busy) AppButtonState.Loading else choiceState(enabled, saveState),
    )
    AppButton(
        stringResource(AppResource.String.profile_identity_cancel),
        onBackClick,
        Modifier.fillMaxWidth(),
        selected = false,
        state = choiceState(true, saveState),
    )
}

@Composable
internal fun ProfileRanksRouteContent(
    viewModel: ProfileViewModel,
    onBackClick: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    ProfileRanksScreen(uiState, onBackClick)
}

@Composable
private fun ProfileRanksScreen(
    uiState: ProfileUiState,
    onBackClick: () -> Unit,
) {
    ProfileDetailScaffold(
        title = AppResource.String.profile_ranks_title,
        onBackClick = onBackClick,
    ) {
        item {
            Text(
                text = stringResource(AppResource.String.profile_ranks_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        uiState.ranks.forEachIndexed { index, rank ->
            item {
                RankListItem(
                    rank = rank,
                    firstLevel = index * ProfileUiState.LEVELS_PER_RANK + 1,
                    lastLevel = (index + 1) * ProfileUiState.LEVELS_PER_RANK,
                    status =
                        when {
                            index < uiState.rankIndex -> RankStatus.Unlocked
                            index == uiState.rankIndex -> RankStatus.Current
                            else -> RankStatus.Locked
                        },
                )
            }
        }
    }
}

@Composable
private fun RankListItem(
    rank: ProfileUiState.Rank,
    firstLevel: Int,
    lastLevel: Int,
    status: RankStatus,
) {
    AppCard(
        modifier = Modifier.fillMaxWidth(),
        compact = true,
        tone = if (status == RankStatus.Current) AppCardTone.Primary else AppCardTone.Neutral,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (status == RankStatus.Locked) Icons.Filled.Lock else Icons.Filled.EmojiEvents,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                val rankNames = stringArrayResource(AppResource.Array.profile_rank_names)
                Text(
                    text = rank.title(rankNames),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(AppResource.String.profile_rank_range_format, firstLevel, lastLevel),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text =
                    stringResource(
                        when (status) {
                            RankStatus.Current -> AppResource.String.profile_rank_current
                            RankStatus.Unlocked -> AppResource.String.profile_rank_unlocked
                            RankStatus.Locked -> AppResource.String.profile_rank_locked
                        },
                    ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

private enum class RankStatus {
    Current,
    Unlocked,
    Locked,
}

private fun titleGroupLabel(earned: Boolean) =
    if (earned) AppResource.String.profile_achievement_earned else AppResource.String.profile_locked

@Composable
internal fun ProfileAchievementsRouteContent(
    viewModel: ProfileViewModel,
    onBackClick: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    LifecycleResumeEffect(viewModel) {
        viewModel.refreshProfile()
        onPauseOrDispose {}
    }
    var choosingTitle by rememberSaveable { mutableStateOf(false) }
    if (choosingTitle) {
        ProfileTitlesRouteContent(viewModel, onBackClick)
    } else {
        ProfileAchievementsScreen(
            uiState,
            onBackClick,
            onRetryPracticeHistory = viewModel::retryPracticeHistory,
            onChooseTitle = { choosingTitle = true },
        )
    }
}

@Composable
internal fun ProfileAchievementsScreen(
    uiState: ProfileUiState,
    onBackClick: () -> Unit,
    onRetryPracticeHistory: () -> Unit = {},
    onChooseTitle: () -> Unit = {},
) {
    ProfileDetailScaffold(
        title = AppResource.String.profile_all_achievements,
        onBackClick = onBackClick,
    ) {
        item {
            IdentityHeader(stringResource(AppResource.String.profile_achievements_title), uiState.avatar, null)
        }
        item {
            AppCard(Modifier.fillMaxWidth(), tone = AppCardTone.Primary) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        stringResource(AppResource.String.profile_titles_title),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    for (earned in listOf(true, false)) {
                        val names =
                            uiState.titles.filter { it.isUnlocked == earned }.map {
                                stringResource(
                                    it.id.titleResource(),
                                )
                            }
                        if (names.isNotEmpty()) {
                            val label = titleGroupLabel(earned)
                            Text(stringResource(label) + " · " + names.joinToString(", "))
                        }
                    }
                }
            }
        }
        item {
            AppButton(
                stringResource(AppResource.String.profile_choose_title),
                onChooseTitle,
                Modifier.fillMaxWidth(),
            )
        }
        uiState.achievements.forEach { achievement ->
            item {
                AchievementCard(
                    achievement = achievement,
                    history = uiState.practiceHistory,
                    onRetryPracticeHistory = onRetryPracticeHistory,
                    showFutureNote = true,
                )
            }
        }
    }
}

@Composable
internal fun ProfileTitlesRouteContent(
    viewModel: ProfileViewModel,
    onBackClick: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    val saveState = identitySaveState(viewModel, onBackClick)
    ProfileTitlesScreen(uiState, viewModel::selectTitle, onBackClick, saveState)
}

@Composable
internal fun ProfileTitlesScreen(
    uiState: ProfileUiState,
    onSelectTitle: (TitleId) -> Unit,
    onBackClick: () -> Unit,
    saveState: IdentitySaveState = IdentitySaveState.Idle,
    initialSelection: TitleId? = null,
) {
    var draft by rememberSaveable { mutableStateOf(initialSelection?.name) }
    val selected = uiState.titles.firstOrNull { it.id.name == draft && it.isUnlocked }?.id ?: uiState.selectedTitle
    ProfileDetailScaffold(
        title = AppResource.String.profile_titles_title,
        onBackClick = { if (!saveState.busy) onBackClick() },
    ) {
        item {
            IdentityHeader(
                stringResource(AppResource.String.profile_choose_title),
                uiState.avatar,
                listOfNotNull(
                    uiState.displayName,
                    selected?.let { stringResource(it.titleResource()) },
                ).joinToString(" · "),
            )
        }
        for (earned in listOf(true, false)) {
            val group = uiState.titles.filter { it.isUnlocked == earned }
            if (group.isEmpty()) continue
            item {
                AppCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            stringResource(
                                titleGroupLabel(earned),
                            ).uppercase(),
                            style = OquTurboType.metadata,
                        )
                        for (title in group) {
                            val status =
                                when {
                                    !earned -> AppResource.String.profile_locked
                                    title.id == uiState.selectedTitle -> AppResource.String.profile_identity_current
                                    else -> null
                                }
                            AppButton(
                                listOfNotNull(
                                    stringResource(title.id.titleResource()),
                                    status?.let { stringResource(it) },
                                ).joinToString(" · "),
                                { draft = title.id.name },
                                Modifier.fillMaxWidth(),
                                state = choiceState(earned && uiState.identityReady, saveState),
                                selected = title.id == selected,
                            )
                        }
                    }
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                IdentityActions(
                    AppResource.String.profile_identity_save,
                    { selected?.let(onSelectTitle) },
                    onBackClick,
                    saveState,
                    enabled = uiState.identityReady && selected != null && selected != uiState.selectedTitle,
                )
            }
        }
    }
}

@Composable
internal fun ProfilePersonalizationRouteContent(
    viewModel: ProfileViewModel,
    onBackClick: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    ProfilePersonalizationScreen(uiState, viewModel::selectPersonalization, onBackClick)
}

@Composable
private fun ProfilePersonalizationScreen(
    uiState: ProfileUiState,
    onSelectPersonalization: (PersonalizationId) -> Unit,
    onBackClick: () -> Unit,
) {
    ProfileDetailScaffold(
        title = AppResource.String.profile_personalization_title,
        onBackClick = onBackClick,
    ) {
        PersonalizationCategory.entries.forEach { category ->
            item {
                Text(
                    text = stringResource(category.titleResource()),
                    style = MaterialTheme.typography.titleLarge,
                )
            }
            uiState.personalization.filter { it.category == category }.forEach { item ->
                item {
                    PersonalizationListItem(
                        item = item,
                        onClick = { onSelectPersonalization(item.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun PersonalizationListItem(
    item: ProfileUiState.PersonalizationItem,
    onClick: () -> Unit,
) {
    AppCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        enabled = item.isUnlocked,
        compact = true,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (item.isUnlocked) item.id.icon() else Icons.Filled.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(item.id.titleResource()),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = personalizationAvailabilityText(item),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (item.isSelected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = stringResource(AppResource.String.profile_unlocked),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun personalizationAvailabilityText(item: ProfileUiState.PersonalizationItem): String {
    if (item.isUnlocked) return stringResource(AppResource.String.profile_unlocked)
    return when (val requirement = item.unlockRequirement) {
        is ProfileUiState.UnlockRequirement.Level ->
            stringResource(AppResource.String.profile_unlock_level_format, requirement.value)

        is ProfileUiState.UnlockRequirement.Trainings ->
            pluralStringResource(
                AppResource.Plural.profile_unlock_training_format,
                requirement.value,
                requirement.value,
            )

        null -> stringResource(AppResource.String.profile_locked)
    }
}

@Composable
internal fun ProfileSettingsRouteContent(
    viewModel: ProfileViewModel,
    onBackClick: () -> Unit,
) {
    val settings by viewModel.settingsUiState.collectAsState()
    val reminder by viewModel.reminderState.collectAsState()
    LaunchedEffect(viewModel) { viewModel.refreshReminders() }
    ProfileSettingsScreen(
        settings,
        viewModel::setLanguage,
        viewModel::setDarkTheme,
        viewModel::setSoundEnabled,
        viewModel::setVibrationEnabled,
        viewModel::setRemindersEnabled,
        onBackClick,
        reminder,
        viewModel::chooseReminderTime,
        viewModel::allowReminderPermission,
        viewModel::openReminderSettings,
        viewModel::retryReminder,
        reminderActionObserver = viewModel.reminderActionObserver,
    )
}

@Composable
internal fun ProfileSettingsScreen(
    settings: ProfileSettingsUiState,
    onLanguageChange: (AppLanguage) -> Unit,
    onDarkThemeChange: (Boolean) -> Unit,
    onSoundChange: (Boolean) -> Unit,
    onVibrationChange: (Boolean) -> Unit,
    onRemindersChange: (Boolean) -> Unit,
    onBackClick: () -> Unit,
    reminder: ReminderState = ReminderState(),
    onChooseTime: (ReminderPickerLabels, Boolean) -> Unit = { _, _ -> },
    onAllowPermission: () -> Unit = {},
    onSystemSettings: () -> Unit = {},
    onRetryReminder: () -> Unit = {},
    listState: LazyListState = rememberLazyListState(),
    reminderActionObserver: ReminderActionObserver? = null,
) {
    var showLanguageDialog by remember { mutableStateOf(false) }

    if (showLanguageDialog) {
        LanguageSelectionDialog(
            selectedLanguage = settings.language,
            onLanguageSelect = { language ->
                showLanguageDialog = false
                onLanguageChange(language)
            },
            onDismissRequest = { showLanguageDialog = false },
        )
    }

    ProfileDetailScaffold(
        title = AppResource.String.profile_settings_title,
        onBackClick = onBackClick,
        listState = listState,
    ) {
        item {
            SettingsValueRow(
                icon = Icons.Filled.Language,
                title = AppResource.String.profile_settings_language,
                value = settings.language.titleResource(),
                onClick = { showLanguageDialog = true },
            )
        }
        item { ThemeChoices(settings.darkThemeEnabled, onDarkThemeChange) }
        item {
            ReminderSettingsCard(
                reminder,
                onRemindersChange,
                onChooseTime,
                onAllowPermission,
                onSystemSettings,
                onRetryReminder,
                actionObserver = reminderActionObserver,
                scrollObservation = {
                    mapOf(
                        "scrollIndex" to listState.firstVisibleItemIndex.toString(),
                        "scrollOffset" to listState.firstVisibleItemScrollOffset.toString(),
                        "scrolling" to listState.isScrollInProgress.toString(),
                    )
                },
            )
        }
        item {
            SettingsSwitchRow(
                icon = Icons.AutoMirrored.Filled.VolumeUp,
                title = AppResource.String.profile_settings_sound,
                checked = settings.soundEnabled,
                onCheckedChange = onSoundChange,
            )
        }
        item {
            SettingsSwitchRow(
                icon = Icons.Filled.Smartphone,
                title = AppResource.String.profile_settings_vibration,
                checked = settings.vibrationEnabled,
                onCheckedChange = onVibrationChange,
            )
        }
        item {
            SettingsInfoRow(
                icon = Icons.Filled.PrivacyTip,
                title = AppResource.String.profile_settings_privacy,
                description = AppResource.String.profile_privacy_description,
            )
        }
        item {
            SettingsInfoRow(
                icon = Icons.Filled.Info,
                title = AppResource.String.profile_settings_about,
                description = AppResource.String.profile_about_description,
            )
        }
    }
}

@Composable
private fun SettingsValueRow(
    icon: ImageVector,
    title: StringResource,
    value: StringResource,
    onClick: () -> Unit,
) {
    SettingsCard(onClick = onClick) {
        ListItem(
            headlineContent = { Text(stringResource(title)) },
            supportingContent = { Text(stringResource(value)) },
            leadingContent = { SettingsIcon(icon) },
            colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
        )
    }
}

@Composable
private fun LanguageSelectionDialog(
    selectedLanguage: AppLanguage,
    onLanguageSelect: (AppLanguage) -> Unit,
    onDismissRequest: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(stringResource(AppResource.String.profile_settings_language)) },
        text = { LanguageOptions(selectedLanguage, onLanguageSelect) },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text(stringResource(AppResource.String.profile_settings_language_cancel))
            }
        },
    )
}

@Composable
private fun LanguageOptions(
    selectedLanguage: AppLanguage,
    onLanguageSelect: (AppLanguage) -> Unit,
) {
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()).selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AppLanguage.entries.forEach { language ->
            AppButton(
                stringResource(language.titleResource()),
                { onLanguageSelect(language) },
                Modifier.fillMaxWidth(),
                selected = language == selectedLanguage,
            )
        }
    }
}

@Composable
private fun ThemeChoices(dark: Boolean, onChange: (Boolean) -> Unit) {
    AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                stringResource(AppResource.String.profile_settings_theme),
                style = MaterialTheme.typography.titleMedium,
            )
            BoxWithConstraints(Modifier.fillMaxWidth().selectableGroup()) {
                val lightLabel = stringResource(AppResource.String.profile_settings_theme_light)
                val darkLabel = stringResource(AppResource.String.profile_settings_theme_dark)
                val gap = Arrangement.spacedBy(8.dp)
                if (maxWidth < 300.dp * LocalDensity.current.fontScale) {
                    Column(verticalArrangement = gap) {
                        AppButton(lightLabel, { onChange(false) }, Modifier.fillMaxWidth(), selected = !dark)
                        AppButton(darkLabel, { onChange(true) }, Modifier.fillMaxWidth(), selected = dark)
                    }
                } else {
                    Row(horizontalArrangement = gap) {
                        AppButton(lightLabel, { onChange(false) }, Modifier.weight(1f), selected = !dark)
                        AppButton(darkLabel, { onChange(true) }, Modifier.weight(1f), selected = dark)
                    }
                }
            }
        }
    }
}

private fun AppLanguage.titleResource(): StringResource =
    when (this) {
        AppLanguage.System -> AppResource.String.profile_settings_system_default
        AppLanguage.English -> AppResource.String.profile_settings_language_english
        AppLanguage.Russian -> AppResource.String.profile_settings_language_russian
        AppLanguage.Kazakh -> AppResource.String.profile_settings_language_kazakh
    }

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: StringResource,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val label = stringResource(title)
    SettingsCard {
        ListItem(
            headlineContent = { Text(label) },
            leadingContent = { SettingsIcon(icon) },
            trailingContent = {
                Switch(
                    modifier = Modifier.semantics { contentDescription = label },
                    checked = checked,
                    onCheckedChange = onCheckedChange,
                )
            },
            colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
        )
    }
}

@Composable
private fun SettingsInfoRow(
    icon: ImageVector,
    title: StringResource,
    description: StringResource,
) {
    SettingsCard {
        ListItem(
            headlineContent = { Text(stringResource(title)) },
            supportingContent = { Text(stringResource(description)) },
            leadingContent = { SettingsIcon(icon) },
            colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
        )
    }
}

@Composable
private fun SettingsIcon(icon: ImageVector) {
    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun SettingsCard(
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val modifier = Modifier.fillMaxWidth()

    if (onClick == null) {
        AppCard(
            modifier = modifier,
            content = { content() },
        )
    } else {
        AppCard(
            onClick = onClick,
            modifier = modifier,
            content = { content() },
        )
    }
}

@Composable
private fun ProfileDetailScaffold(
    title: StringResource,
    onBackClick: () -> Unit,
    listState: LazyListState = rememberLazyListState(),
    content: LazyListScope.() -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize().appBackground()) {
        Column(modifier = Modifier.fillMaxSize()) {
            AppTopBar(
                title = stringResource(title),
                onBackClick = onBackClick,
            )
            LazyColumn(
                state = listState,
                modifier =
                    Modifier.align(
                        Alignment.CenterHorizontally,
                    ).widthIn(max = OquTurboLayout.pageMaxWidth).fillMaxWidth(),
                contentPadding = PaddingValues(OquTurboLayout.pageGutter),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                content = content,
            )
        }
    }
}

@Composable
private fun ProfileUiState.Rank.title(rankNames: List<String>): String =
    rankNames.getOrNull(number - 1) ?: stringResource(AppResource.String.profile_rank_neutral_format, number)

@Preview(widthDp = 390, heightDp = 1000)
@ScreenshotPreview
@Composable
private fun ProfileEditPreview() {
    OquTurboTheme { ProfileEditScreen(ProfileDemoData.midRank, { _, _ -> }, {}) }
}

@Preview(widthDp = 390, heightDp = 1000)
@ScreenshotPreview
@Composable
private fun ProfileAvatarDraftPreview() {
    OquTurboTheme {
        ProfileEditScreen(ProfileDemoData.midRank, { _, _ -> }, {}, initialAvatar = PersonalizationId.FocusAvatar)
    }
}

@Preview(widthDp = 320, heightDp = 1600, locale = "kk", fontScale = 1.5f)
@ScreenshotPreview
@Composable
private fun ProfileTitleDraftPreview() {
    OquTurboTheme(darkTheme = true, languageCode = "kk") {
        ProfileTitlesScreen(ProfileDemoData.midRank, {}, {}, initialSelection = TitleId.Starter)
    }
}

@Preview(widthDp = 390, heightDp = 1000)
@ScreenshotPreview
@Composable
private fun ProfileRanksPreview() {
    OquTurboTheme { ProfileRanksScreen(ProfileDemoData.midRank, {}) }
}

@Preview(widthDp = 390, heightDp = 1000)
@ScreenshotPreview
@Composable
private fun ProfileAchievementsPreview() {
    OquTurboTheme { ProfileAchievementsScreen(ProfileDemoData.midRank, {}) }
}

@Preview(widthDp = 390, heightDp = 1000)
@ScreenshotPreview
@Composable
private fun ProfileTitlesPreview() {
    OquTurboTheme { ProfileTitlesScreen(ProfileDemoData.midRank, {}, {}) }
}

@Preview(widthDp = 390, heightDp = 1000)
@ScreenshotPreview
@Composable
private fun ProfilePersonalizationPreview() {
    OquTurboTheme { ProfilePersonalizationScreen(ProfileDemoData.midRank, {}, {}) }
}

@Preview(widthDp = 390, heightDp = 1000)
@ScreenshotPreview
@Composable
private fun ProfileSettingsPreview() {
    OquTurboTheme { ProfileSettingsScreen(ProfileSettingsUiState(), {}, {}, {}, {}, {}, {}) }
}

@Preview(widthDp = 320, heightDp = 1100, fontScale = 1.5f, locale = "ru")
@ScreenshotPreview
@Composable
private fun ProfileSettingsDarkLargeTextPreview() {
    OquTurboTheme(darkTheme = true) {
        ProfileSettingsScreen(ProfileSettingsUiState(darkThemeEnabled = true), {}, {}, {}, {}, {}, {})
    }
}

@Preview(widthDp = 390, heightDp = 844, locale = "kk")
@ScreenshotPreview
@Composable
private fun ProfileLanguageOptionsPreview() {
    OquTurboTheme {
        Box(
            Modifier.fillMaxSize().appBackground().padding(OquTurboLayout.pageGutter),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                Column(
                    Modifier.padding(OquTurboLayout.pageGutter),
                    verticalArrangement = Arrangement.spacedBy(OquTurboLayout.gap),
                ) {
                    Text(
                        stringResource(AppResource.String.profile_settings_language),
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    LanguageOptions(AppLanguage.Kazakh, {})
                }
            }
        }
    }
}
