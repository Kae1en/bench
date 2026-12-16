package com.kae1en.bench.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.kae1en.bench.ui.theme.AppTheme
import com.kae1en.bench.ui.theme.Space

/** A row with a switch at the end. Tapping anywhere on the row flips it. */
@Composable
fun SwitchRow(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, subtitle: String? = null) {
    val palette = AppTheme.palette
    ListRow(
        title = title,
        subtitle = subtitle,
        // The row is the switch for a screen reader: it announces the title, "switch" and on or off.
        modifier = Modifier.toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange),
        trailing = {
            Switch(
                checked = checked,
                onCheckedChange = null,   // the row handles the tap, so the switch is only drawn
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = palette.accent,
                    checkedBorderColor = Color.Transparent,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = palette.raised,
                    uncheckedBorderColor = Color.Transparent,
                ),
            )
        },
    )
}

/** The thumb of a slider: a white disc the finger holds. */
private val SliderThumbSize = Space.xl - Space.xs

/** The smallest height of a slider where rows are kept close together: the thumb with a little around it. */
private val SliderTargetTight = 40.dp

/** A row with a title, its value at the end, and a slider under them. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SliderRow(
    title: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    valueText: String,
    onValueChange: (Float) -> Unit,
    steps: Int = 0,
) {
    val palette = AppTheme.palette
    val tight = LocalTightRows.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = if (tight) Space.xs else Space.s),
    ) {
        // The slider below carries the title and the value for a screen reader, so this line is only drawn.
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = Space.l).clearAndSetSemantics { },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = palette.text,
                modifier = Modifier.weight(1f),
            )
            RowValue(valueText)
        }
        val colors = SliderDefaults.colors(
            thumbColor = Color.White,
            activeTrackColor = palette.accent,
            inactiveTrackColor = palette.raised,
            activeTickColor = Color.Transparent,
            inactiveTickColor = Color.Transparent,
        )
        val smallestTarget = if (tight) SliderTargetTight else LocalMinimumInteractiveComponentSize.current
        // A slider keeps half a thumb free at each end of its track, so it is given that much more room than
        // the text above it: the ends of the track then sit under the ends of the text.
        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides smallestTarget) {
            Slider(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier
                    .padding(horizontal = Space.l - SliderThumbSize / 2)
                    .semantics {
                        contentDescription = title
                        stateDescription = valueText
                    },
                valueRange = range,
                steps = steps,
                colors = colors,
                thumb = {
                    Box(
                        modifier = Modifier
                            .size(SliderThumbSize - Space.xs)
                            .rotate(45f)
                            .clip(HudSquareShape)
                            .background(Brush.linearGradient(listOf(palette.accent, palette.accentAlt)))
                            .border(2.dp, Color.White.copy(alpha = 0.92f), HudSquareShape),
                    )
                },
                track = { state ->
                    SliderDefaults.Track(
                        sliderState = state,
                        colors = colors,
                        enabled = true,
                        thumbTrackGapSize = 0.dp,
                        trackInsideCornerSize = 0.dp,
                        drawStopIndicator = null,
                        drawTick = { _, _ -> },
                        modifier = Modifier.height(Space.s - 2.dp),
                    )
                },
            )
        }
    }
}

/** A row with a title and a segmented control under it. Exactly one option is selected. */
@Composable
fun SegmentedRow(title: String, options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Space.l, vertical = if (LocalTightRows.current) Space.s else Space.m),
        verticalArrangement = Arrangement.spacedBy(Space.s),
    ) {
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = AppTheme.palette.text)
        Segmented(options = options, selected = selected, onSelect = onSelect)
    }
}

/** The control itself: a track with one raised segment under the selected option. */
@Composable
fun Segmented(options: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val palette = AppTheme.palette
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(HudChipShape)
            .background(palette.raised)
            .border(1.dp, palette.separator.copy(alpha = 0.8f), HudChipShape)
            .padding(3.dp),
    ) {
        options.forEachIndexed { index, label ->
            val isSelected = index == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = Space.xl + Space.xs)
                    .clip(HudSquareShape)
                    .background(
                        if (isSelected) Brush.linearGradient(listOf(palette.accent, palette.accentAlt))
                        else SolidColor(Color.Transparent)
                    )
                    .clickable(role = Role.RadioButton) { onSelect(index) }
                    .semantics { this.selected = isSelected },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label.uppercase(),
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isSelected) palette.onAccent else palette.textDim,
                    modifier = Modifier.padding(horizontal = Space.s),
                )
            }
        }
    }
}

/** One color the player can pick. */
data class Swatch(val name: String, val color: Color)

/** How many color choices stand in one line, so ten of them make two even lines. */
private const val SwatchesPerLine = 5

/** A row with a title and round color choices in even lines. The selected one has a ring and a check. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SwatchRow(title: String, swatches: List<Swatch>, selected: Int, onSelect: (Int) -> Unit) {
    val palette = AppTheme.palette
    val tight = LocalTightRows.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Space.l, vertical = if (tight) Space.s else Space.m),
        verticalArrangement = Arrangement.spacedBy(if (tight) Space.s else Space.m),
    ) {
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = palette.text)
        FlowRow(
            maxItemsInEachRow = SwatchesPerLine,
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(if (tight) Space.s else Space.m),
            modifier = Modifier.fillMaxWidth(),
        ) {
            swatches.forEachIndexed { index, swatch ->
                val isSelected = index == selected
                Box(
                    modifier = Modifier
                        .size(Space.xl + Space.s)
                        .clip(CircleShape)
                        .background(swatch.color)
                        // A thin outline keeps a color close to the card's own (white on white) in view.
                        .border(
                            if (isSelected) BorderStroke(3.dp, palette.accentAlt) else BorderStroke(Space.hairline, palette.separator),
                            CircleShape,
                        )
                        .clickable(role = Role.RadioButton) { onSelect(index) }
                        .semantics {
                            contentDescription = swatch.name
                            this.selected = isSelected
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = if (swatch.color.luminance() > 0.6f) Color.Black else Color.White,
                            modifier = Modifier.size(Space.l),
                        )
                    }
                }
            }
        }
    }
}

private fun Color.luminance(): Float = 0.2126f * red + 0.7152f * green + 0.0722f * blue

/** A wide pill button: filled for the main action, or tinted for a quiet one. */
@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    container: Color = AppTheme.palette.accent,
    content: Color = AppTheme.palette.onAccent,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    val palette = AppTheme.palette
    val shape = HudChipShape
    val brush = Brush.linearGradient(
        listOf(
            if (enabled) container else container.copy(alpha = 0.35f),
            if (enabled) palette.accentAlt else palette.accentAlt.copy(alpha = 0.25f),
        )
    )
    Box(
        modifier = modifier
            .heightIn(min = Space.xxl)
            .shadow(if (enabled) Space.m else 0.dp, shape, clip = false, ambientColor = palette.accent, spotColor = palette.accentAlt)
            .clip(shape)
            .background(brush)
            .border(1.dp, Color.White.copy(alpha = 0.18f), shape)
            .clickable(enabled = enabled && !loading, role = Role.Button, onClick = onClick)
            .padding(horizontal = Space.xl),
        contentAlignment = Alignment.Center,
    ) {
        if (loading) {
            CircularProgressIndicator(color = content, strokeWidth = 2.dp, modifier = Modifier.size(Space.l))
        } else {
            Text(text = text.uppercase(), style = MaterialTheme.typography.labelLarge, color = content)
        }
    }
}

/** A small tinted pill for an action at the end of a row, such as Get or Use. */
@Composable
fun SmallPill(text: String, onClick: () -> Unit, enabled: Boolean = true, destructive: Boolean = false) {
    val palette = AppTheme.palette
    val tint = if (destructive) palette.danger else palette.accent
    HudTag(
        text = text.uppercase(),
        tint = tint,
        modifier = Modifier.alpha(if (enabled) 1f else 0.4f),
        onClick = if (enabled) onClick else null,
    )
}
