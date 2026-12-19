package com.alad1nks.oquturbo.feature.home.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alad1nks.oquturbo.core.data.model.DailyTrainingEntry
import com.alad1nks.oquturbo.core.data.model.DailyTrainingPlan
import com.alad1nks.oquturbo.core.data.model.GameId
import com.alad1nks.oquturbo.core.data.model.GameModeId
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboLayout
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboType
import com.alad1nks.oquturbo.core.designsystem.theme.success
import com.alad1nks.oquturbo.core.ui.component.AppButton
import com.alad1nks.oquturbo.core.ui.component.appBackground
import com.alad1nks.oquturbo.core.ui.preview.ScreenshotPreview
import com.alad1nks.oquturbo.resources.AppResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DailyTrainingCompleteScreen(
    state: TrainingSummary,
    onHomeClick: () -> Unit,
    onGamesClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxSize().appBackground().systemBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val compact = maxWidth / LocalDensity.current.fontScale < 350.dp
        Column(
            modifier =
                Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .padding(OquTurboLayout.pageGutter),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (state is TrainingSummary.Completed) {
                SummaryContent(state.training, compact)
            } else {
                Spacer(Modifier.weight(1f))
                Text(
                    stringResource(
                        if (state == TrainingSummary.Loading) {
                            AppResource.String.home_training_loading
                        } else {
                            AppResource.String.home_training_unavailable
                        },
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.weight(1f))
            AppButton(
                label = stringResource(AppResource.String.home_training_return_home),
                onClick = onHomeClick,
                modifier = Modifier.fillMaxWidth(),
            )
            if (state is TrainingSummary.Completed) {
                AppButton(
                    label = stringResource(AppResource.String.home_today_explore),
                    onClick = onGamesClick,
                    modifier = Modifier.fillMaxWidth(),
                    selected = false,
                )
            }
        }
    }
}

@Composable
private fun SummaryContent(training: HomeUiState.DailyTraining, compact: Boolean) {
    val colors = MaterialTheme.colorScheme
    Text(
        stringResource(
            AppResource.String.stats_progress_day,
            stringResource(AppResource.String.home_today_training),
            stringResource(AppResource.String.home_training_progress, training.completedCount, training.totalCount),
        ).uppercase(),
        style = OquTurboType.metadata,
        color = colors.primary,
        textAlign = TextAlign.Center,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(training.totalCount) {
            Spacer(Modifier.weight(1f).height(8.dp).background(colors.success, CircleShape))
        }
    }
    Text(
        stringResource(AppResource.String.home_training_congratulations),
        modifier = Modifier.semantics { heading() },
        style = if (compact) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.headlineLarge,
        fontWeight = FontWeight.ExtraBold,
        textAlign = TextAlign.Center,
        color = colors.onBackground,
    )
    CompletionSun()
    training.items.forEachIndexed { index, item ->
        Surface(
            modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
            shape = MaterialTheme.shapes.small,
            color = colors.surface,
        ) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    stringResource(
                        AppResource.String.stats_progress_day,
                        stringResource(AppResource.String.home_training_item_completed),
                        (index + 1).toString().padStart(2, '0'),
                    ).uppercase(),
                    style = OquTurboType.metadata,
                    color = colors.success,
                )
                Text(
                    stringResource(item.game.titleResource()),
                    style = MaterialTheme.typography.titleLarge,
                    lineHeight = 30.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    stringResource(
                        AppResource.String.home_today_goal,
                        stringResource(item.mode.titleResource()),
                        item.requiredScore,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun CompletionSun() {
    val reduced = rememberCoroutineScope().coroutineContext[MotionDurationScale]?.scaleFactor == 0f
    var played by rememberSaveable { mutableStateOf(false) }
    val scale = remember { Animatable(if (played || reduced) 1f else 0.6f) }
    LaunchedEffect(Unit) {
        if (!played) {
            played = true
            if (!reduced) scale.animateTo(1f, tween(240))
        }
    }
    TodaySun(
        Modifier.size(94.dp).graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
        },
    )
}

private fun previewSummary() =
    TrainingSummary.Completed(
        DailyTrainingPlan(
            epochDay = 0,
            entries =
                listOf(
                    DailyTrainingEntry("1", GameId.NumberSprint, GameModeId.NumberSprintClassic, 12, true),
                    DailyTrainingEntry("2", GameId.WideEye, GameModeId.WideEyeWords, 6, true),
                    DailyTrainingEntry("3", GameId.DontTap, GameModeId.DontTapWordLength, 8, true),
                ),
        ).toHomeDailyTraining(),
    )

@Preview(widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun DailyTrainingCompletePreview() {
    OquTurboTheme { DailyTrainingCompleteScreen(previewSummary(), {}, {}) }
}

@Preview(widthDp = 320, heightDp = 1260, locale = "ru", fontScale = 1.5f)
@ScreenshotPreview
@Composable
private fun DailyTrainingRussianPreview() {
    OquTurboTheme { DailyTrainingCompleteScreen(previewSummary(), {}, {}) }
}

@Preview(widthDp = 320, heightDp = 1260, locale = "kk", fontScale = 1.5f)
@ScreenshotPreview
@Composable
private fun DailyTrainingKazakhPreview() {
    OquTurboTheme(darkTheme = true) { DailyTrainingCompleteScreen(previewSummary(), {}, {}) }
}

@Preview(widthDp = 800, heightDp = 844)
@ScreenshotPreview
@Composable
private fun DailyTrainingWidePreview() {
    OquTurboTheme(darkTheme = true) { DailyTrainingCompleteScreen(previewSummary(), {}, {}) }
}

@Preview(widthDp = 390, heightDp = 640)
@ScreenshotPreview
@Composable
private fun DailyTrainingUnavailablePreview() {
    OquTurboTheme { DailyTrainingCompleteScreen(TrainingSummary.Unavailable, {}, {}) }
}

@Preview(widthDp = 390, heightDp = 640)
@ScreenshotPreview
@Composable
private fun DailyTrainingLoadingPreview() {
    OquTurboTheme { DailyTrainingCompleteScreen(TrainingSummary.Loading, {}, {}) }
}
