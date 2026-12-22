@file:Suppress("ktlint:standard:max-line-length")

package com.alad1nks.oquturbo.feature.dualfocus.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboLayout
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.core.designsystem.theme.success
import com.alad1nks.oquturbo.core.ui.component.AppButton
import com.alad1nks.oquturbo.core.ui.component.AppButtonState
import com.alad1nks.oquturbo.core.ui.component.GameExitHandler
import com.alad1nks.oquturbo.core.ui.component.GameResultAction
import com.alad1nks.oquturbo.core.ui.component.GameResultActions
import com.alad1nks.oquturbo.core.ui.component.GameResultCard
import com.alad1nks.oquturbo.core.ui.component.GameResultSummary
import com.alad1nks.oquturbo.core.ui.component.appBackground
import com.alad1nks.oquturbo.core.ui.preview.ScreenshotPreview
import com.alad1nks.oquturbo.feature.dualfocus.model.DualFocusCard
import com.alad1nks.oquturbo.feature.dualfocus.model.DualFocusFailure
import com.alad1nks.oquturbo.feature.dualfocus.model.DualFocusGame
import com.alad1nks.oquturbo.feature.dualfocus.model.DualFocusLane
import com.alad1nks.oquturbo.feature.dualfocus.model.DualFocusPhase
import com.alad1nks.oquturbo.feature.dualfocus.model.DualFocusResult
import com.alad1nks.oquturbo.feature.dualfocus.model.DualFocusShape
import com.alad1nks.oquturbo.feature.dualfocus.model.DualFocusState
import com.alad1nks.oquturbo.resources.AppResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

internal fun dualFocusBackAction(onBackClick: (() -> Unit)?, onAbandon: () -> Unit): (() -> Unit)? =
    onBackClick?.let { callback ->
        {
            onAbandon()
            callback()
        }
    }

@Composable
internal fun DualFocusRoute(viewModel: DualFocusViewModel, onBackClick: (() -> Unit)?) {
    val state by viewModel.uiState.collectAsState()
    val exit = dualFocusBackAction(onBackClick, viewModel::abandon)
    GameExitHandler(
        enabled = state.game.phase != DualFocusPhase.Ready && state.game.phase != DualFocusPhase.Result,
        onExit = exit,
        paused = state.game.phase == DualFocusPhase.Paused,
        onPause = viewModel::pause,
        onResume = viewModel::resume,
    )
    DualFocusScreen(
        state,
        viewModel::start,
        viewModel::tap,
        exit,
        onPauseClick = viewModel::pause,
        onResumeClick = viewModel::resume,
    )
}

@Composable
internal fun DualFocusScreen(
    state: DualFocusUiState,
    onStartClick: () -> Unit,
    onCardClick: (DualFocusLane, Long) -> Unit,
    onBackClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    onPauseClick: () -> Unit = {},
    onResumeClick: () -> Unit = {},
    scrollState: ScrollState = rememberScrollState(),
    initialSummary: Boolean = false,
) {
    val game = state.game
    val ready = game.phase == DualFocusPhase.Ready
    val paused = game.phase == DualFocusPhase.Paused
    val active = game.phase == DualFocusPhase.Active
    var summary by remember(game.phase) { mutableStateOf(initialSummary) }
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    val strings = AppResource.String
    // A press belongs to the phase where it started, even when the release comes after replay.
    val windowFocused = LocalWindowInfo.current.isWindowFocused
    // Common KeyEvent has no repeat flag. If a release was lost, skip the next press until key-up
    // rather than letting an auto-repeat answer a new card or pause a resumed attempt.
    val held = remember { mutableMapOf<Key, Boolean>() }
    val keyboard = remember { FocusRequester() }
    var focusedLane by remember { mutableStateOf<DualFocusLane?>(null) }
    LaunchedEffect(game.phase, summary, windowFocused) {
        if (!ready && windowFocused) keyboard.requestFocus()
    }
    // Only reclaim focus when the previously focused lane disappeared.
    val lostLane = focusedLane?.let { it !in game.cards } == true
    LaunchedEffect(game.cards.keys) {
        if (active && lostLane && windowFocused) keyboard.requestFocus()
    }
    val shortcuts =
        Modifier.onPreviewKeyEvent { event ->
            val key = event.key
            val lane =
                when (key) {
                    Key.DirectionLeft -> DualFocusLane.One
                    Key.DirectionRight -> DualFocusLane.Two
                    Key.Spacebar -> null
                    else -> return@onPreviewKeyEvent false
                }
            if (event.type == KeyEventType.KeyUp) return@onPreviewKeyEvent held.remove(key) == true
            if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
            val plain = !event.isAltPressed && !event.isCtrlPressed && !event.isMetaPressed && !event.isShiftPressed
            val consume = active && plain && windowFocused
            held[key]?.let { return@onPreviewKeyEvent it || consume }
            held[key] = consume
            if (consume) {
                if (lane == null) {
                    onPauseClick()
                } else if (lane != state.correctFeedbackLane) {
                    game.cards[lane]?.let { card -> onCardClick(lane, card.id) }
                }
            }
            consume
        }
    BoxWithConstraints(
        modifier.fillMaxSize().appBackground().statusBarsPadding().navigationBarsPadding().then(
            shortcuts,
        ).then(if (ready) Modifier else Modifier.focusRequester(keyboard).focusTarget()),
        contentAlignment = Alignment.TopCenter,
    ) {
        val compact = maxHeight < 740.dp || LocalDensity.current.fontScale > 1.15f || maxWidth < 360.dp
        val short = maxHeight < 480.dp || (maxHeight < 600.dp && LocalDensity.current.fontScale > 1.3f)
        val gap =
            if (short) {
                4.dp
            } else if (compact) {
                8.dp
            } else {
                16.dp
            }
        val scroll = if (ready) scrollState else key(game.phase, summary) { rememberScrollState() }
        Column(
            Modifier.widthIn(max = OquTurboLayout.playMaxWidth).fillMaxWidth()
                .then(
                    if (active) Modifier.fillMaxHeight() else Modifier.verticalScroll(scroll).heightIn(min = maxHeight),
                )
                .padding(horizontal = if (compact) 12.dp else 20.dp, vertical = gap),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(gap, if (active) Alignment.Top else Alignment.CenterVertically),
        ) {
            if (!compact || !active) {
                Text(
                    stringResource(strings.dual_focus_practice),
                    style = type.labelMedium,
                    color = colors.primary,
                    textAlign = TextAlign.Center,
                )
            }
            if (summary && game.result != null) {
                ResultContent(state, onStartClick, onBackClick)
                return@Column
            }
            val title = stringResource(if (paused) strings.dual_focus_paused_title else strings.dual_focus_title)
            Row(
                Modifier.fillMaxWidth().heightIn(min = if (compact) 32.dp else 80.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!ready) {
                    Surface(shape = MaterialTheme.shapes.small) {
                        Text(
                            stringResource(strings.dual_focus_score_value, game.score),
                            Modifier.padding(8.dp),
                            style = type.titleMedium,
                        )
                    }
                }
                if (active && compact) {
                    AppButton(stringResource(strings.dual_focus_pause), onPauseClick)
                } else {
                    Text(
                        title,
                        Modifier.semantics {
                            heading()
                        },
                        style = if (ready) type.headlineLarge else type.titleLarge,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            Row(
                Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 14.dp),
            ) {
                DualFocusLane.entries.forEach { lane ->
                    LanePanel(
                        state,
                        lane,
                        compact,
                        short,
                        onCardClick,
                        Modifier.weight(1f).fillMaxHeight().onFocusChanged {
                            if (it.hasFocus) {
                                focusedLane = lane
                            } else if (focusedLane == lane) {
                                focusedLane = null
                            }
                        },
                    )
                }
            }
            val correct = state.correctFeedbackLane.takeIf { active }
            val failure = game.result
            val message =
                when {
                    failure != null ->
                        stringResource(
                            if (failure.failure == DualFocusFailure.WrongTap) strings.dual_focus_wrong_title else strings.dual_focus_missed_title,
                        )
                    paused -> stringResource(strings.dual_focus_paused_message)
                    correct != null -> stringResource(strings.dual_focus_correct)
                    ready && state.isRecordLoading -> stringResource(strings.dual_focus_loading_record)
                    else -> stringResource(strings.dual_focus_match_rule)
                }
            val detail =
                when {
                    failure != null ->
                        stringResource(
                            strings.dual_focus_failure_detail,
                            laneLabel(failure.lane),
                            shapeLabel(failure.targetShape),
                            shapeLabel(failure.shownShape ?: failure.targetShape),
                        )
                    paused -> null
                    correct != null -> tappedLabel(correct)
                    ready -> stringResource(strings.dual_focus_example)
                    else -> stringResource(strings.dual_focus_ignore)
                }
            val accent =
                when {
                    failure != null -> colors.error
                    correct != null -> colors.success
                    else -> colors.onSurface
                }
            val feedback = failure != null || correct != null
            Surface(
                Modifier.fillMaxWidth().heightIn(
                    min = if (compact) 48.dp else 76.dp,
                ).semantics { liveRegion = LiveRegionMode.Polite },
                shape = MaterialTheme.shapes.small,
                color = if (feedback) colors.surface else Color.Transparent,
                border = if (feedback) BorderStroke(2.dp, accent) else null,
            ) {
                Column(
                    Modifier.then(
                        if (active && compact) Modifier.verticalScroll(rememberScrollState()) else Modifier,
                    ).padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(message, style = type.titleMedium, color = accent, textAlign = TextAlign.Center)
                    if (!short || !active) {
                        detail?.let {
                            Text(
                                it,
                                style = type.bodyMedium,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
            when {
                ready ->
                    AppButton(
                        stringResource(strings.dual_focus_start),
                        onStartClick,
                        Modifier.fillMaxWidth(),
                        if (state.isRecordLoading) AppButtonState.Disabled else AppButtonState.Default,
                    )
                paused -> AppButton(stringResource(strings.dual_focus_resume), onResumeClick, Modifier.fillMaxWidth())
                failure != null ->
                    AppButton(
                        stringResource(strings.dual_focus_review),
                        { summary = true },
                        Modifier.fillMaxWidth(),
                    )
                !compact -> AppButton(stringResource(strings.dual_focus_pause), onPauseClick, Modifier.fillMaxWidth())
            }
            if (onBackClick != null && (ready || paused)) {
                val source = remember { MutableInteractionSource() }
                val focused by source.collectIsFocusedAsState()
                OutlinedButton(
                    onBackClick,
                    Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    interactionSource = source,
                    border = BorderStroke(if (focused) 3.dp else 1.dp, colors.onSurface),
                ) {
                    Text(stringResource(if (paused) strings.dual_focus_leave else strings.dual_focus_back_to_games))
                }
            }
            if (ready && !state.isRecordLoading) {
                Text(
                    stringResource(strings.dual_focus_record_value, state.record),
                    style = type.bodyMedium,
                )
            }
        }
    }
}

@Composable
private fun tappedLabel(
    lane: DualFocusLane,
) = stringResource(
    if (lane == DualFocusLane.One) AppResource.String.dual_focus_tapped_left else AppResource.String.dual_focus_tapped_right,
)

@Composable
private fun LanePanel(
    state: DualFocusUiState,
    lane: DualFocusLane,
    compact: Boolean,
    short: Boolean,
    onCardClick: (DualFocusLane, Long) -> Unit,
    modifier: Modifier,
) {
    val game = state.game
    val left = lane == DualFocusLane.One
    val strings = AppResource.String
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    val active = game.phase == DualFocusPhase.Active
    val paused = game.phase == DualFocusPhase.Paused
    val target = game.targets[lane] ?: return
    val card = game.cards[lane]
    val correct = active && state.correctFeedbackLane == lane
    val wrong = game.result?.lane == lane && game.result.failure == DualFocusFailure.WrongTap
    val shown =
        when {
            paused -> null
            game.phase == DualFocusPhase.Ready -> game.targets[DualFocusLane.One]
            correct -> target
            else -> card?.shownShape
        }
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val tap = stringResource(if (left) strings.dual_focus_tap_left else strings.dual_focus_tap_right)
    val tapped = tappedLabel(lane)
    val label =
        when {
            paused -> stringResource(strings.dual_focus_paused_title)
            correct || wrong -> tapped
            else -> tap
        }
    val heading = stringResource(if (left) strings.dual_focus_left else strings.dual_focus_right)
    val desc =
        shown?.let {
            stringResource(
                strings.dual_focus_card_accessibility,
                heading,
                shapeLabel(it),
                shapeLabel(target),
                stringResource(if (it == target) strings.dual_focus_match else strings.dual_focus_non_match),
            )
        } ?: stringResource(strings.dual_focus_target_description, heading, shapeLabel(target))
    val click =
        if (active && card != null) {
            Modifier.clickable(
                interactionSource = source,
                indication = null,
                role = Role.Button,
            ) { onCardClick(lane, card.id) }
        } else {
            Modifier
        }
    Surface(
        modifier.semantics(mergeDescendants = true) { contentDescription = desc }.then(click),
        shape = MaterialTheme.shapes.medium,
        border = if (focused) BorderStroke(3.dp, colors.onSurface) else null,
    ) {
        Column(
            Modifier.padding(if (compact) 6.dp else 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 14.dp, Alignment.CenterVertically),
        ) {
            if (!short) Text(heading, style = type.labelMedium, textAlign = TextAlign.Center)
            ShapeGlyph(target, colors.primary, Modifier.size(if (compact) 24.dp else 30.dp))
            if (!short) Text(shapeLabel(target), style = type.labelLarge, textAlign = TextAlign.Center)
            Surface(
                Modifier.fillMaxWidth().height(
                    if (short) {
                        64.dp
                    } else if (compact) {
                        112.dp
                    } else {
                        176.dp
                    },
                ),
                color = colors.primaryContainer,
                shape = MaterialTheme.shapes.medium,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (shown != null) {
                        ShapeGlyph(shown, colors.onPrimaryContainer, Modifier.size(if (short) 48.dp else 72.dp))
                    } else {
                        Text(
                            stringResource(if (paused) strings.dual_focus_hidden else strings.dual_focus_waiting),
                            style = type.bodyMedium,
                        )
                    }
                }
            }
            val fill =
                when {
                    wrong -> colors.error
                    correct -> colors.primary
                    paused -> colors.primaryContainer
                    else -> colors.surface
                }
            Surface(
                Modifier.fillMaxWidth().heightIn(min = 48.dp),
                color = fill,
                shape = MaterialTheme.shapes.small,
                border = if (paused || correct || wrong) null else BorderStroke(1.dp, colors.outline),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    // Measure both localized states so feedback never moves either lane.
                    if (active) {
                        Text(
                            if (correct) tap else tapped,
                            Modifier.alpha(0f).clearAndSetSemantics {},
                            style = type.labelLarge,
                        )
                    }
                    Text(label, style = type.labelLarge, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
private fun ResultContent(state: DualFocusUiState, onReplayClick: () -> Unit, onBackClick: (() -> Unit)?) {
    val strings = AppResource.String
    Text(
        stringResource(strings.dual_focus_complete),
        Modifier.semantics {
            heading()
        },
        style = MaterialTheme.typography.headlineLarge,
        textAlign = TextAlign.Center,
    )
    GameResultCard(
        GameResultSummary(
            outcome =
                stringResource(
                    if (state.isNewRecord) strings.dual_focus_new_record else strings.dual_focus_title,
                ),
            score = stringResource(strings.dual_focus_score_value, state.game.score),
            correctCount = stringResource(strings.dual_focus_count, state.game.correctAnswers),
            duration = durationText(state.durationMillis),
            earnedXp = if (state.isSaved) stringResource(strings.dual_focus_xp, state.game.correctAnswers) else null,
            personalBest =
                stringResource(
                    strings.dual_focus_record_value,
                    if (state.isSaved) state.record else state.previousRecord,
                ),
        ),
    )
    if (state.isSaved && onBackClick != null) {
        Text(
            stringResource(strings.dual_focus_logged),
            textAlign = TextAlign.Center,
        )
    }
    GameResultActions(
        primary = GameResultAction(stringResource(strings.dual_focus_replay), onReplayClick),
        secondary = onBackClick?.let { GameResultAction(stringResource(strings.dual_focus_back_to_games), it) },
    )
}

@Composable
private fun durationText(durationMillis: Long): String =
    when (val parts = durationDisplayParts(durationMillis)) {
        DurationDisplayParts.LessThanOneSecond ->
            stringResource(AppResource.String.dual_focus_duration_less_than_one_second)
        is DurationDisplayParts.Seconds ->
            pluralStringResource(
                AppResource.Plural.dual_focus_duration_seconds,
                parts.seconds.pluralQuantity(),
                parts.seconds,
            )
        is DurationDisplayParts.MinutesSeconds -> {
            val minutes =
                pluralStringResource(
                    AppResource.Plural.dual_focus_duration_minutes,
                    parts.minutes.pluralQuantity(),
                    parts.minutes,
                )
            val seconds = parts.seconds ?: return minutes
            stringResource(
                AppResource.String.dual_focus_duration_minutes_seconds,
                minutes,
                pluralStringResource(
                    AppResource.Plural.dual_focus_duration_seconds,
                    seconds.pluralQuantity(),
                    seconds,
                ),
            )
        }
    }

private fun Long.pluralQuantity(): Int = coerceAtMost(Int.MAX_VALUE.toLong()).toInt()

@Composable
private fun laneLabel(
    lane: DualFocusLane,
) = stringResource(
    if (lane == DualFocusLane.One) AppResource.String.dual_focus_lane_one else AppResource.String.dual_focus_lane_two,
)

@Composable
private fun shapeLabel(shape: DualFocusShape) =
    stringResource(
        when (shape) {
            DualFocusShape.Circle -> AppResource.String.dual_focus_shape_circle
            DualFocusShape.Square -> AppResource.String.dual_focus_shape_square
            DualFocusShape.Triangle -> AppResource.String.dual_focus_shape_triangle
            DualFocusShape.Diamond -> AppResource.String.dual_focus_shape_diamond
        },
    )

@Composable
private fun ShapeGlyph(shape: DualFocusShape, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        when (shape) {
            DualFocusShape.Circle -> drawCircle(color)
            DualFocusShape.Square -> drawRect(color)
            DualFocusShape.Triangle ->
                polygon(
                    listOf(
                        Offset(size.width / 2, size.height * 0.08f),
                        Offset(size.width * 0.9f, size.height * 0.88f),
                        Offset(size.width * 0.1f, size.height * 0.88f),
                    ),
                    color,
                )
            DualFocusShape.Diamond ->
                polygon(
                    listOf(
                        Offset(size.width / 2, size.height * 0.05f),
                        Offset(size.width * 0.95f, size.height / 2),
                        Offset(size.width / 2, size.height * 0.95f),
                        Offset(size.width * 0.05f, size.height / 2),
                    ),
                    color,
                )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.polygon(points: List<Offset>, color: Color) {
    val path =
        Path().apply {
            moveTo(points.first().x, points.first().y)
            points.drop(1).forEach { lineTo(it.x, it.y) }
            close()
        }
    drawPath(path, color)
}

private fun previewState(
    failure: DualFocusFailure? = null,
    score: Int = 3,
    durationMillis: Long = 4_300,
): DualFocusUiState {
    val targets = mapOf(DualFocusLane.One to DualFocusShape.Circle, DualFocusLane.Two to DualFocusShape.Square)
    val shown = if (score >= 15 || failure != null) DualFocusShape.Square else DualFocusShape.Circle
    val windowMillis = DualFocusGame.timingFor(score).windowMillis
    val laneOneAppearedAtMillis = if (score >= 15) 500L else 0L
    val cards =
        mapOf(
            DualFocusLane.One to
                DualFocusCard(
                    1,
                    DualFocusLane.One,
                    shown,
                    DualFocusShape.Circle,
                    laneOneAppearedAtMillis,
                    laneOneAppearedAtMillis + windowMillis,
                ),
            DualFocusLane.Two to
                DualFocusCard(
                    2,
                    DualFocusLane.Two,
                    shown,
                    DualFocusShape.Square,
                    700,
                    700 + windowMillis,
                ),
        )
    val result =
        failure?.let {
            DualFocusResult(
                it,
                if (it == DualFocusFailure.WrongTap) DualFocusLane.One else DualFocusLane.Two,
                if (it == DualFocusFailure.WrongTap) DualFocusShape.Circle else DualFocusShape.Square,
                if (it == DualFocusFailure.WrongTap) shown else null,
            )
        }
    return DualFocusUiState(
        DualFocusState(
            if (failure == null) DualFocusPhase.Active else DualFocusPhase.Result,
            score,
            score,
            targets,
            cards,
            result = result,
            nowMillis = 800,
        ),
        record = maxOf(5, score),
        previousRecord = 5,
        durationMillis = durationMillis,
        isRecordLoading = false,
        isNewRecord = score > 5,
        isSaved = failure != null,
    )
}

private fun readyPreviewState(): DualFocusUiState =
    DualFocusUiState(
        game = DualFocusState(targets = previewState().game.targets),
        record = 4,
        isRecordLoading = false,
    )

private fun pausedPreviewState(): DualFocusUiState =
    previewState(score = 15).copy(
        correctFeedbackLane = DualFocusLane.One,
        game = previewState(score = 15).game.copy(phase = DualFocusPhase.Paused),
    )

@Preview(name = "Dual Focus — loading", widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun DualFocusLoadingPreview() {
    OquTurboTheme { DualFocusScreen(readyPreviewState().copy(isRecordLoading = true), {}, { _, _ -> }, null) }
}

@Preview(name = "Dual Focus — ready", widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun DualFocusReadyPreview() {
    OquTurboTheme { DualFocusScreen(readyPreviewState(), {}, { _, _ -> }, {}) }
}

@Preview(name = "Dual Focus — early active", widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun DualFocusEarlyActivePreview() {
    OquTurboTheme { DualFocusScreen(previewState(), {}, { _, _ -> }, null) }
}

@Preview(name = "Dual Focus — overlap fast", widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun DualFocusOverlapFastPreview() {
    OquTurboTheme { DualFocusScreen(previewState(score = 15), {}, { _, _ -> }, null) }
}

@Preview(name = "Dual Focus — correct feedback", widthDp = 390, heightDp = 844)
@ScreenshotPreview
@Composable
private fun DualFocusCorrectFeedbackPreview() {
    OquTurboTheme {
        DualFocusScreen(
            previewState().copy(
                correctFeedbackLane = DualFocusLane.One,
                game = previewState().game.copy(cards = previewState().game.cards - DualFocusLane.One),
            ),
            {
            },
            { _, _ -> },
            null,
        )
    }
}

@Preview(name = "Dual Focus — paused compact", widthDp = 320, heightDp = 844)
@ScreenshotPreview
@Composable
private fun DualFocusPausedCompactPreview() {
    OquTurboTheme {
        DualFocusScreen(
            pausedPreviewState(),
            {},
            { _, _ -> },
            {},
            onResumeClick = {},
        )
    }
}

@Preview(name = "Dual Focus — paused standalone", widthDp = 390, heightDp = 844)
@Composable
private fun DualFocusPausedStandalonePreview() {
    OquTurboTheme {
        DualFocusScreen(
            pausedPreviewState(),
            {},
            { _, _ -> },
            null,
            onResumeClick = {},
        )
    }
}

@Preview(name = "Dual Focus — paused Russian compact", widthDp = 320, heightDp = 844, locale = "ru")
@ScreenshotPreview
@Composable
private fun DualFocusPausedRussianCompactPreview() {
    OquTurboTheme { DualFocusScreen(pausedPreviewState(), {}, { _, _ -> }, {}, onResumeClick = {}) }
}

@Preview(name = "Dual Focus — paused Kazakh compact", widthDp = 320, heightDp = 844, locale = "kk")
@ScreenshotPreview
@Composable
private fun DualFocusPausedKazakhCompactPreview() {
    OquTurboTheme { DualFocusScreen(pausedPreviewState(), {}, { _, _ -> }, {}, onResumeClick = {}) }
}

@Preview(name = "Dual Focus — wrong", widthDp = 390, heightDp = 1000)
@ScreenshotPreview
@Composable
private fun DualFocusWrongPreview() {
    OquTurboTheme { DualFocusScreen(previewState(DualFocusFailure.WrongTap), {}, { _, _ -> }, {}) }
}

@Preview(name = "Dual Focus — missed", widthDp = 390, heightDp = 1000)
@ScreenshotPreview
@Composable
private fun DualFocusMissedPreview() {
    OquTurboTheme { DualFocusScreen(previewState(DualFocusFailure.MissedTarget), {}, { _, _ -> }, {}) }
}

@Preview(name = "Dual Focus — new record compact", widthDp = 320, heightDp = 1000)
@ScreenshotPreview
@Composable
private fun DualFocusNewRecordCompactPreview() {
    OquTurboTheme {
        DualFocusScreen(
            previewState(DualFocusFailure.WrongTap, score = 6, durationMillis = 725_300),
            {},
            { _, _ -> },
            {},
            initialSummary = true,
        )
    }
}

@Preview(name = "Dual Focus — ready Russian", widthDp = 390, heightDp = 844, locale = "ru")
@ScreenshotPreview
@Composable
private fun DualFocusReadyRussianPreview() {
    OquTurboTheme { DualFocusScreen(readyPreviewState(), {}, { _, _ -> }, null) }
}

@Preview(name = "Dual Focus — result Russian", widthDp = 390, heightDp = 1000, locale = "ru")
@ScreenshotPreview
@Composable
private fun DualFocusResultRussianPreview() {
    OquTurboTheme {
        DualFocusScreen(
            previewState(DualFocusFailure.WrongTap, durationMillis = 120_000),
            {},
            { _, _ -> },
            {},
            initialSummary = true,
        )
    }
}

@Preview(name = "Dual Focus — result Kazakh", widthDp = 320, heightDp = 1000, locale = "kk")
@ScreenshotPreview
@Composable
private fun DualFocusResultKazakhPreview() {
    OquTurboTheme {
        DualFocusScreen(
            previewState(DualFocusFailure.MissedTarget, durationMillis = 65_300),
            {},
            { _, _ -> },
            {},
            initialSummary = true,
        )
    }
}

@Preview(
    name = "Dual Focus — ready compact large text",
    widthDp = 320,
    heightDp = 1100,
    fontScale = 1.5f,
    locale = "kk",
)
@ScreenshotPreview
@Composable
private fun DualFocusReadyCompactLargeTextPreview() {
    OquTurboTheme { DualFocusScreen(readyPreviewState(), {}, { _, _ -> }, {}) }
}

@Preview(
    name = "Dual Focus — ready scrolled compact large text",
    widthDp = 320,
    heightDp = 640,
    fontScale = 1.5f,
    locale = "ru",
)
@ScreenshotPreview
@Composable
private fun DualFocusReadyScrolledCompactLargeTextPreview() {
    val scrollState = rememberScrollState()
    LaunchedEffect(scrollState.maxValue) { scrollState.scrollTo(scrollState.maxValue) }
    OquTurboTheme {
        DualFocusScreen(
            state = readyPreviewState(),
            onStartClick = {},
            onCardClick = { _, _ -> },
            onBackClick = {},
            scrollState = scrollState,
        )
    }
}

@Preview(name = "Dual Focus wide", widthDp = 800, heightDp = 390)
@ScreenshotPreview
@Composable
private fun DualFocusWidePreview() {
    OquTurboTheme(darkTheme = true) { DualFocusScreen(previewState(), {}, { _, _ -> }, null) }
}

@Preview(name = "Dual Focus large", widthDp = 320, heightDp = 640, locale = "kk", fontScale = 1.5f)
@ScreenshotPreview
@Composable
private fun DualFocusLargePreview() {
    OquTurboTheme { DualFocusScreen(previewState(), {}, { _, _ -> }, null) }
}
