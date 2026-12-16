package com.kae1en.bench.ui.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.kae1en.bench.AssistState
import com.kae1en.bench.BuildConfig
import com.kae1en.bench.R
import com.kae1en.bench.RootShell
import com.kae1en.bench.ShizukuStatus
import com.kae1en.bench.TouchHelper
import com.kae1en.bench.ui.TouchAccess
import com.kae1en.bench.ui.components.AuroraBackground
import com.kae1en.bench.ui.components.BrandMark
import com.kae1en.bench.ui.components.Chevron
import com.kae1en.bench.ui.components.ContentMaxWidth
import com.kae1en.bench.ui.components.Group
import com.kae1en.bench.ui.components.HudChipShape
import com.kae1en.bench.ui.components.HudSectionLabel
import com.kae1en.bench.ui.components.HudShape
import com.kae1en.bench.ui.components.HudTag
import com.kae1en.bench.ui.components.IconBadge
import com.kae1en.bench.ui.components.ListRow
import com.kae1en.bench.ui.components.RowValue
import com.kae1en.bench.ui.components.StatusDot
import com.kae1en.bench.ui.components.screenPadding
import com.kae1en.bench.ui.theme.AppTheme
import com.kae1en.bench.ui.theme.Space
import com.kae1en.bench.update.UpdateStatus

/** What the status area says for one reading of the assist: a word and a sentence. */
private class Status(val title: String, val hint: String, val isError: Boolean = false)

@Composable
private fun statusFor(snapshot: AssistState.Snapshot): Status = when (snapshot.phase) {
    AssistState.Phase.IDLE -> if (snapshot.failure != null) {
        Status(stringResource(R.string.status_failed), stringResource(failureText(snapshot.failure)), isError = true)
    } else {
        Status(stringResource(R.string.status_ready), stringResource(R.string.hint_ready))
    }
    AssistState.Phase.STARTING ->
        Status(stringResource(R.string.status_starting), stringResource(R.string.hint_starting))
    AssistState.Phase.STOPPING ->
        Status(stringResource(R.string.status_stopping), stringResource(R.string.hint_stopping))
    AssistState.Phase.RUNNING -> {
        val hint = when (val touch = snapshot.touch) {
            is AssistState.Touch.Connected -> if (touch.blocked) R.string.hint_touch_busy else R.string.hint_running_assist
            AssistState.Touch.Starting -> R.string.hint_connecting
            is AssistState.Touch.Unavailable -> unavailableHint(touch.reason)
            AssistState.Touch.Off -> R.string.hint_running_no_assist
        }
        Status(stringResource(R.string.status_running), stringResource(hint))
    }
}

/** The sentence for a touch helper that could not be used: what the player can do depends on why. */
internal fun unavailableHint(reason: Int): Int = when (reason) {
    TouchHelper.Reason.NO_PRIVILEGE -> R.string.hint_running_no_assist
    TouchHelper.Reason.NO_TOUCHSCREEN,
    TouchHelper.Reason.TOUCHSCREEN_DENIED,
    TouchHelper.Reason.VIRTUAL_DEVICE_DENIED -> R.string.hint_touch_denied
    TouchHelper.Reason.GRAB_FAILED -> R.string.hint_touch_busy
    else -> R.string.hint_touch_unreachable
}

/** The sentence that explains why a run ended without the player asking. */
private fun failureText(failure: AssistState.Failure): Int = when (failure) {
    AssistState.Failure.CAPTURE_DENIED -> R.string.capture_denied
    AssistState.Failure.OVERLAY_DENIED -> R.string.overlay_denied
    AssistState.Failure.MODEL_FAILED -> R.string.model_failed
    AssistState.Failure.START_FAILED -> R.string.start_failed
    AssistState.Failure.CAPTURE_ENDED -> R.string.capture_ended
}

/**
 * The first screen: the HUD room with the brand line, a key art stage that carries the state and
 * the big power button, then the modules that lead to the model, the touch access and the settings.
 * On a phone held sideways the stage and the list sit side by side.
 */
@Composable
fun HomeScreen(
    snapshot: AssistState.Snapshot,
    modelName: String?,
    detectsByColour: Boolean,
    touchAccess: TouchAccess,
    updateStatus: UpdateStatus,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onOpenModels: () -> Unit,
    onOpenSettings: () -> Unit,
    onTouchAccess: () -> Unit,
    onOpenProject: () -> Unit,
    onUpdate: () -> Unit,
) {
    val status = statusFor(snapshot)
    AuroraBackground(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val sideBySide = maxWidth > maxHeight && maxWidth >= 600.dp
            val list: @Composable () -> Unit = {
                HomeList(snapshot, modelName, detectsByColour, touchAccess, updateStatus, onOpenModels, onOpenSettings, onTouchAccess, onOpenProject, onUpdate)
            }
            val padding = screenPadding()
            if (sideBySide) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    horizontalArrangement = Arrangement.spacedBy(Space.xl),
                ) {
                    Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        BrandHeader(status)
                        Spacer(Modifier.height(Space.m))
                        HeroStage(status, snapshot.phase, onStart, onStop, Modifier.weight(1f).fillMaxWidth())
                    }
                    Column(
                        modifier = Modifier.weight(1.2f).fillMaxHeight().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Spacer(Modifier.height(Space.l))
                        list()
                        Spacer(Modifier.height(Space.l))
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(padding)
                        .heightIn(min = maxHeight - padding.calculateTopPadding() - padding.calculateBottomPadding()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    BrandHeader(status, Modifier.fillMaxWidth().widthIn(max = ContentMaxWidth))
                    Spacer(Modifier.height(Space.m))
                    HeroStage(status, snapshot.phase, onStart, onStop, Modifier.fillMaxWidth().widthIn(max = ContentMaxWidth).height(342.dp))
                    Spacer(Modifier.height(Space.xl))
                    Box(modifier = Modifier.widthIn(max = ContentMaxWidth)) { list() }
                }
            }
        }
    }
}

/** The brand line: the two diamonds, the name, the state tag and the build number. */
@Composable
private fun BrandHeader(status: Status, modifier: Modifier = Modifier) {
    val palette = AppTheme.palette
    val tint = when {
        status.isError -> palette.danger
        status.title == stringResource(R.string.status_running) -> palette.success
        else -> palette.accent
    }
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        BrandMark(tint = palette.accent)
        Spacer(Modifier.width(Space.m))
        Text(
            text = "BENCH",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.22.em),
            color = palette.text,
        )
        Spacer(Modifier.width(Space.m))
        Box(modifier = Modifier.width(1.dp).height(Space.m).background(palette.separator))
        Spacer(Modifier.width(Space.m))
        StatusDot(tint = tint)
        Spacer(Modifier.width(Space.xs))
        Text(
            text = status.title.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = tint,
            maxLines = 1,
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = "v${BuildConfig.BENCH_VERSION}",
            style = MaterialTheme.typography.labelSmall,
            color = palette.textDim,
        )
    }
}

/** The key art stage: the operator, the state, the hint and the power button over a lit HUD frame. */
@Composable
private fun HeroStage(status: Status, phase: AssistState.Phase, onStart: () -> Unit, onStop: () -> Unit, modifier: Modifier = Modifier) {
    val palette = AppTheme.palette
    Box(
        modifier = modifier
            .clip(HudShape)
            .border(
                1.dp,
                Brush.linearGradient(listOf(palette.accent.copy(alpha = 0.7f), palette.separator.copy(alpha = 0.3f), palette.accentAlt.copy(alpha = 0.6f))),
                HudShape,
            ),
    ) {
        Image(
            painter = painterResource(R.drawable.bench_hero),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color.Transparent, palette.background.copy(alpha = 0.20f), palette.background.copy(alpha = 0.94f)))),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.horizontalGradient(listOf(palette.background.copy(alpha = 0.88f), Color.Transparent, Color.Transparent))),
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            val line = palette.accent.copy(alpha = 0.05f)
            var y = 0f
            while (y < size.height) {
                drawLine(line, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                y += 7.dp.toPx()
            }
            val tick = palette.accent.copy(alpha = 0.55f)
            val arm = 16.dp.toPx()
            val inset = 10.dp.toPx()
            drawLine(tick, Offset(inset, inset), Offset(inset + arm, inset), 1.5.dp.toPx())
            drawLine(tick, Offset(inset, inset), Offset(inset, inset + arm), 1.5.dp.toPx())
            drawLine(tick, Offset(size.width - inset - arm, size.height - inset), Offset(size.width - inset, size.height - inset), 1.5.dp.toPx())
            drawLine(tick, Offset(size.width - inset, size.height - inset - arm), Offset(size.width - inset, size.height - inset), 1.5.dp.toPx())
        }
        Column(
            modifier = Modifier.fillMaxSize().padding(Space.l),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                HudTag(text = "AIM CORE", tint = palette.accent)
                Spacer(Modifier.width(Space.s))
                HudTag(
                    text = if (phase == AssistState.Phase.RUNNING) "LIVE" else "STANDBY",
                    tint = if (phase == AssistState.Phase.RUNNING) palette.success else palette.textDim,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = "BENCH // 01",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textDim.copy(alpha = 0.8f),
                )
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = status.title.uppercase(),
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (status.isError) palette.danger else palette.text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(Space.xs))
                    Text(
                        text = status.hint,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textDim,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 250.dp),
                    )
                }
                Spacer(Modifier.width(Space.m))
                PowerButton(phase, onStart, onStop)
            }
        }
    }
}

private val PowerSize = 118.dp

/**
 * The power button: a lit disc with a rotating neon sweep ring and a halo that breathes while the
 * assist is starting or running. Ready: accent gradient with a play mark. Running: green with stop.
 */
@Composable
private fun PowerButton(phase: AssistState.Phase, onStart: () -> Unit, onStop: () -> Unit) {
    val palette = AppTheme.palette
    val starting = phase == AssistState.Phase.STARTING
    val idle = phase == AssistState.Phase.IDLE
    val running = phase == AssistState.Phase.RUNNING
    val transition = rememberInfiniteTransition(label = "power")
    val spin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(5200, easing = LinearEasing)),
        label = "spin",
    )
    val pulse by transition.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.62f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse",
    )
    val halo = when {
        starting || running -> pulse
        idle -> 0.10f
        else -> 0.06f
    }
    val fill = when (phase) {
        AssistState.Phase.IDLE -> Brush.linearGradient(listOf(palette.accent, palette.accentAlt))
        AssistState.Phase.RUNNING -> Brush.linearGradient(listOf(palette.success, Color(0xFF0B8F63)))
        else -> Brush.linearGradient(listOf(palette.surfaceHigh, palette.surface))
    }
    val label = stringResource(if (idle) R.string.action_start else R.string.action_stop)
    Box(modifier = Modifier.size(PowerSize + Space.l), contentAlignment = Alignment.Center) {
        Box(modifier = Modifier.size(PowerSize + Space.l).background(palette.accent.copy(alpha = halo * 0.28f), CircleShape))
        Box(
            modifier = Modifier
                .size(PowerSize)
                .rotate(if (idle) 0f else spin)
                .border(
                    2.dp,
                    Brush.sweepGradient(
                        listOf(
                            palette.accent,
                            palette.accentAlt,
                            palette.accent.copy(alpha = 0.05f),
                            palette.accent,
                        )
                    ),
                    CircleShape,
                ),
        )
        Box(
            modifier = Modifier
                .size(PowerSize - Space.l)
                .clip(CircleShape)
                .background(fill)
                .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                .clickable(enabled = phase != AssistState.Phase.STOPPING, role = Role.Button) {
                    if (idle) onStart() else onStop()
                }
                .semantics { contentDescription = label },
            contentAlignment = Alignment.Center,
        ) {
            when {
                starting -> CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(PowerSize - Space.xxl),
                )
                idle -> Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = palette.onAccent,
                    modifier = Modifier.size(Space.xxl),
                )
                else -> Icon(
                    imageVector = Icons.Rounded.Stop,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(Space.xl + Space.s).alpha(if (phase == AssistState.Phase.STOPPING) 0.4f else 1f),
                )
            }
        }
    }
}

/** The list under the hero: an update when there is one, the modules, and a line about the project. */
@Composable
private fun HomeList(
    snapshot: AssistState.Snapshot,
    modelName: String?,
    detectsByColour: Boolean,
    touchAccess: TouchAccess,
    updateStatus: UpdateStatus,
    onOpenModels: () -> Unit,
    onOpenSettings: () -> Unit,
    onTouchAccess: () -> Unit,
    onOpenProject: () -> Unit,
    onUpdate: () -> Unit,
) {
    val palette = AppTheme.palette
    val route = (snapshot.touch as? AssistState.Touch.Connected)?.route
    val ready = route != null || touchAccess.ready
    val touchValue = when {
        route == TouchHelper.Route.ROOT -> stringResource(R.string.touch_root)
        route == TouchHelper.Route.SHIZUKU -> stringResource(R.string.touch_shizuku)
        touchAccess.shizuku == ShizukuStatus.READY -> stringResource(R.string.touch_shizuku)
        touchAccess.root == RootShell.Status.ALLOWED -> stringResource(R.string.touch_root)
        else -> stringResource(R.string.touch_not_set_up)
    }
    Column(verticalArrangement = Arrangement.spacedBy(Space.l)) {
        UpdateBanner(updateStatus, onUpdate)
        HudSectionLabel(text = "CORE MODULES", modifier = Modifier.padding(start = Space.xs, end = Space.xs))
        Group {
            row {
                // With a colour to look for there is no model: the row says so and leads to where that is chosen.
                ListRow(
                    title = stringResource(if (detectsByColour) R.string.row_detection else R.string.row_model),
                    leading = { IconBadge(Icons.Rounded.Memory, if (modelName != null || detectsByColour) palette.accent else palette.warning) },
                    trailing = {
                        RowValue(
                            if (detectsByColour) stringResource(R.string.detect_by_colour) else modelName ?: stringResource(R.string.model_none),
                            Modifier.weight(1f, fill = false),
                        )
                        Chevron()
                    },
                    onClick = if (detectsByColour) onOpenSettings else onOpenModels,
                )
            }
            row {
                ListRow(
                    title = stringResource(R.string.row_touch_access),
                    leading = { IconBadge(Icons.Rounded.TouchApp, if (ready) palette.success else palette.warning) },
                    trailing = {
                        RowValue(touchValue, Modifier.weight(1f, fill = false))
                        Chevron()
                    },
                    onClick = onTouchAccess,
                )
            }
            row {
                ListRow(
                    title = stringResource(R.string.row_settings),
                    leading = { IconBadge(Icons.Rounded.Settings, palette.textDim) },
                    trailing = { Chevron() },
                    onClick = onOpenSettings,
                )
            }
        }
        ProjectLink(onOpenProject)
    }
}

/** The line under the list: the GitHub mark and a few words, in a cut corner HUD plate. */
@Composable
private fun ProjectLink(onClick: () -> Unit) {
    val palette = AppTheme.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(HudChipShape)
            .border(1.dp, palette.separator.copy(alpha = 0.7f), HudChipShape)
            .background(palette.surface.copy(alpha = 0.55f))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = Space.l, vertical = Space.m),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_github),
            contentDescription = null,
            tint = palette.accent,
            modifier = Modifier.size(Space.l - Space.xs),
        )
        Spacer(Modifier.width(Space.s))
        Text(
            text = stringResource(R.string.open_source).uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = palette.textDim,
        )
    }
}
