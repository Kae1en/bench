package com.kae1en.bench.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kae1en.bench.ui.theme.AppTheme
import com.kae1en.bench.ui.theme.Space

/** The cut corner shape the whole interface is built from: sharp, angled, esports. */
val HudShape = CutCornerShape(topStart = 18.dp, bottomEnd = 18.dp)

/** The smaller cut for buttons, chips and icon tiles. */
val HudChipShape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp)

/** A small cut for badges that have to stay square. */
val HudSquareShape = CutCornerShape(topStart = 5.dp, bottomEnd = 5.dp)

/**
 * The room every screen sits in: a deep midnight gradient, a faint tactical grid, two slow neon
 * glows drifting behind the content and corner brackets at the edges of the display.
 */
@Composable
fun AuroraBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val palette = AppTheme.palette
    val drift by rememberInfiniteTransition(label = "aurora").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 16000, easing = LinearEasing), RepeatMode.Reverse),
        label = "drift",
    )
    Box(modifier = modifier.background(Brush.verticalGradient(listOf(palette.background, palette.backgroundAlt)))) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val grid = palette.accent.copy(alpha = if (palette.isDark) 0.055f else 0.035f)
            val step = 52.dp.toPx()
            var x = 0f
            while (x <= size.width) {
                drawLine(grid, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                x += step
            }
            var y = 0f
            while (y <= size.height) {
                drawLine(grid, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                y += step
            }
            val glowAlpha = if (palette.isDark) 0.20f else 0.12f
            val radiusOne = size.width * (0.95f + 0.08f * drift)
            val centerOne = Offset(size.width * (0.84f - 0.05f * drift), size.height * 0.05f)
            drawCircle(
                brush = Brush.radialGradient(listOf(palette.accent.copy(alpha = glowAlpha), Color.Transparent), center = centerOne, radius = radiusOne),
                radius = radiusOne,
                center = centerOne,
            )
            val radiusTwo = size.width * 0.92f
            val centerTwo = Offset(size.width * (0.06f + 0.05f * drift), size.height * (0.52f + 0.04f * drift))
            drawCircle(
                brush = Brush.radialGradient(listOf(palette.accentAlt.copy(alpha = glowAlpha * 0.7f), Color.Transparent), center = centerTwo, radius = radiusTwo),
                radius = radiusTwo,
                center = centerTwo,
            )
            val bracket = 26.dp.toPx()
            val stroke = 1.5.dp.toPx()
            val edge = 16.dp.toPx()
            val tint = palette.accent.copy(alpha = 0.32f)
            drawLine(tint, Offset(size.width - edge - bracket, edge), Offset(size.width - edge, edge), stroke)
            drawLine(tint, Offset(size.width - edge, edge), Offset(size.width - edge, edge + bracket), stroke)
            drawLine(tint, Offset(edge, size.height - edge - bracket), Offset(edge, size.height - edge), stroke)
            drawLine(tint, Offset(edge, size.height - edge), Offset(edge + bracket, size.height - edge), stroke)
        }
        content()
    }
}

/**
 * The panel every group of controls sits on: a cut corner slab, a hairline neon edge and a slightly
 * lighter top so it reads as a lit surface rather than a flat card.
 */
@Composable
fun HudPanel(
    modifier: Modifier = Modifier,
    shape: Shape = HudShape,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = AppTheme.palette
    Column(
        modifier = modifier
            .clip(shape)
            .background(Brush.verticalGradient(listOf(palette.surfaceHigh, palette.surface)))
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(
                        palette.accent.copy(alpha = 0.55f),
                        palette.separator.copy(alpha = 0.45f),
                        palette.accentAlt.copy(alpha = 0.40f),
                    )
                ),
                shape,
            )
            .padding(contentPadding),
        content = content,
    )
}

/** A section title in the HUD language: a diamond, an uppercase label and a line that runs out. */
@Composable
fun HudSectionLabel(text: String, modifier: Modifier = Modifier, tint: Color = AppTheme.palette.accent) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(7.dp).rotate(45f).background(tint))
        Spacer(Modifier.width(Space.s))
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = tint,
            maxLines = 1,
        )
        Spacer(Modifier.width(Space.m))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(Brush.horizontalGradient(listOf(tint.copy(alpha = 0.55f), Color.Transparent))),
        )
    }
}

/** A one pixel line with a neon core, used between rows and under the top bar. */
@Composable
fun NeonDivider(modifier: Modifier = Modifier) {
    val palette = AppTheme.palette
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        palette.separator.copy(alpha = 0f),
                        palette.separator,
                        palette.accent.copy(alpha = 0.35f),
                        palette.separator.copy(alpha = 0f),
                    )
                )
            ),
    )
}

/** A cut corner tile with a lit icon in it, the way every module marks its rows. */
@Composable
fun GlowTile(icon: ImageVector, tint: Color, modifier: Modifier = Modifier, size: Dp = Space.xl) {
    Box(
        modifier = modifier
            .size(size)
            .clip(HudSquareShape)
            .background(Brush.linearGradient(listOf(tint.copy(alpha = 0.32f), tint.copy(alpha = 0.08f))))
            .border(1.dp, tint.copy(alpha = 0.55f), HudSquareShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(size * 0.52f),
        )
    }
}

/** A small cut corner tag: a state, a value, an action that is only a word. */
@Composable
fun HudTag(
    text: String,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val clickable = if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier
    Box(
        modifier = modifier
            .then(clickable)
            .clip(HudChipShape)
            .background(tint.copy(alpha = if (AppTheme.palette.isDark) 0.16f else 0.10f))
            .border(1.dp, tint.copy(alpha = 0.48f), HudChipShape)
            .padding(horizontal = Space.m, vertical = Space.xs),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, style = MaterialTheme.typography.labelMedium, color = tint, maxLines = 1)
    }
}

/** The two diamonds that stand for the project. */
@Composable
fun BrandMark(modifier: Modifier = Modifier, tint: Color = AppTheme.palette.accent) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(11.dp)
                .rotate(45f)
                .background(Brush.linearGradient(listOf(tint, AppTheme.palette.accentAlt))),
        )
        Spacer(Modifier.width(6.dp))
        Box(modifier = Modifier.size(5.dp).rotate(45f).background(tint.copy(alpha = 0.5f)))
    }
}

/** A small dot that carries a state, with a soft halo around it. */
@Composable
fun StatusDot(tint: Color, modifier: Modifier = Modifier, size: Dp = 8.dp) {
    Box(modifier = modifier.size(size * 2.4f), contentAlignment = Alignment.Center) {
        Box(modifier = Modifier.size(size * 2.4f).background(tint.copy(alpha = 0.16f), androidx.compose.foundation.shape.CircleShape))
        Box(modifier = Modifier.size(size).background(tint, androidx.compose.foundation.shape.CircleShape))
    }
}

/** The cut corner dialog shell every confirmation in the app uses: neon title, midnight slab, sharp edges. */
@Composable
fun HudDialogShell(
    onDismissRequest: () -> Unit,
    title: String,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val palette = AppTheme.palette
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(text = title.uppercase(), style = MaterialTheme.typography.titleMedium, color = palette.accent) },
        text = content,
        confirmButton = confirmButton,
        dismissButton = dismissButton,
        containerColor = palette.surfaceHigh,
        titleContentColor = palette.text,
        textContentColor = palette.textDim,
        shape = HudShape,
    )
}
