package com.kae1en.bench.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kae1en.bench.ui.theme.AppTheme
import com.kae1en.bench.ui.theme.Space

/** The height of one row in a group: tall enough for a thumb. */
val RowHeight = Space.xxl

/** The height of a row where rows are kept close together (see [LocalTightRows]): still about a thumb. */
val RowHeightTight = Space.xl + Space.m

/** The most of a row's width that what sits at its end may take, so a long value never squeezes the title. */
private const val TRAILING_SHARE = 0.45f

/** Collects the rows of a [Group] so the group can put a hairline between them. */
class GroupScope {
    internal val rows = mutableListOf<@Composable () -> Unit>()

    /** Adds one row. */
    fun row(content: @Composable () -> Unit) {
        rows += content
    }
}

/**
 * A cut corner module: an optional HUD label above it, a lit panel of rows, a neon hairline between
 * the rows and an optional footnote under it.
 */
@Composable
fun Group(
    modifier: Modifier = Modifier,
    title: String? = null,
    footer: String? = null,
    content: GroupScope.() -> Unit,
) {
    val rows = GroupScope().apply(content).rows
    Column(modifier = modifier.fillMaxWidth()) {
        if (title != null) {
            HudSectionLabel(
                text = title,
                modifier = Modifier.padding(start = Space.xs, end = Space.xs, bottom = Space.s),
            )
        }
        HudPanel {
            rows.forEachIndexed { index, row ->
                row()
                if (index < rows.lastIndex) {
                    NeonDivider(modifier = Modifier.padding(start = Space.l + Space.xl + Space.m, end = Space.l))
                }
            }
        }
        if (footer != null) {
            Text(
                text = footer,
                style = MaterialTheme.typography.bodySmall,
                color = AppTheme.palette.textDim,
                modifier = Modifier.padding(start = Space.xs, end = Space.xs, top = Space.s),
            )
        }
    }
}

/** A one pixel line in the separator color. */
@Composable
fun Hairline(modifier: Modifier = Modifier) {
    NeonDivider(modifier = modifier)
}

/**
 * One row: an optional leading tile, a title with an optional line under it, and something at the
 * end (a value, a switch, a chevron). It is tappable when `onClick` is given.
 */
@Composable
fun ListRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    titleColor: Color = AppTheme.palette.text,
    enabled: Boolean = true,
    subtitleMaxLines: Int = 2,
    onClick: (() -> Unit)? = null,
) {
    val clickable = if (onClick != null) Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick) else Modifier
    // A row is about as wide as the screen on a phone, which is where a long value is a problem.
    val trailingMax = (LocalConfiguration.current.screenWidthDp * TRAILING_SHARE).dp
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(clickable)
            .heightIn(min = if (LocalTightRows.current) RowHeightTight else RowHeight)
            .padding(horizontal = Space.l, vertical = Space.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(Space.m))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = if (enabled) titleColor else AppTheme.palette.textDim,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = AppTheme.palette.textDim,
                    maxLines = subtitleMaxLines,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(Space.m))
            Row(
                modifier = Modifier.widthIn(max = trailingMax),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Space.s),
            ) {
                trailing()
            }
        }
    }
}

/**
 * The small text at the end of a row, such as the current value. When something follows it there,
 * give it `Modifier.weight(1f, fill = false)` so that it is the one that gives way.
 */
@Composable
fun RowValue(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.titleSmall,
        color = AppTheme.palette.accent,
        textAlign = TextAlign.End,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
}

/** The arrow that says a row opens another screen. */
@Composable
fun Chevron() {
    Icon(
        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
        contentDescription = null,
        tint = AppTheme.palette.accent.copy(alpha = 0.75f),
        modifier = Modifier.size(Space.l),
    )
}

/** A lit cut corner tile with an icon in it, the way every module marks its rows. */
@Composable
fun IconBadge(icon: ImageVector, tint: Color, modifier: Modifier = Modifier) {
    GlowTile(icon = icon, tint = tint, modifier = modifier)
}
