package com.kae1en.bench.ui.models

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kae1en.bench.ui.theme.AppTheme
import com.kae1en.bench.ui.theme.Space

/** The pairs of colors a model's tile is drawn with: a start and an end of its neon gradient. */
private val TileColors = listOf(
    Color(0xFF19C8FF) to Color(0xFF7C3CFF),
    Color(0xFFC26BFF) to Color(0xFF4A3FC9),
    Color(0xFFFF3D8B) to Color(0xFFFF9A3D),
    Color(0xFFFF9A3D) to Color(0xFFFF3B4E),
    Color(0xFF3DF28A) to Color(0xFF19C8FF),
    Color(0xFF2EE6E6) to Color(0xFF19C8FF),
    Color(0xFF7C6CFF) to Color(0xFFC26BFF),
    Color(0xFFA7B4CC) to Color(0xFF1A2742),
)

/**
 * The tile that stands for a model in a list: the model's own picture when it has one (the file at
 * [picturePath]), otherwise its first letter on a neon gradient that is always the same for the
 * same [id]. Both sit in a cut corner frame with a lit edge.
 */
@Composable
fun ModelIcon(id: String, title: String, modifier: Modifier = Modifier, size: Dp = Space.xxl - Space.xs, picturePath: String? = null) {
    val shape = CutCornerShape(topStart = size * 0.28f, bottomEnd = size * 0.28f)
    val picture = remember(picturePath) { picturePath?.let { BitmapFactory.decodeFile(it)?.asImageBitmap() } }
    if (picture != null) {
        Image(
            bitmap = picture,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(size)
                .clip(shape)
                .border(1.dp, AppTheme.palette.accent.copy(alpha = 0.5f), shape),
        )
        return
    }
    val (from, to) = TileColors[(id.hashCode() and Int.MAX_VALUE) % TileColors.size]
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(Brush.linearGradient(listOf(from, to)))
            .border(1.dp, Color.White.copy(alpha = 0.18f), shape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = title.firstOrNull { it.isLetterOrDigit() }?.uppercase() ?: "?",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
        )
    }
}
