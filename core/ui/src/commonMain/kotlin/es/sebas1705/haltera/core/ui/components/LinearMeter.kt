package es.sebas1705.haltera.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * A static bar for "how much of": steps of a goal, grams of a macro, a share of the volume. [fraction] is clamped
 * to 0..1. Decorative for TalkBack: the number next to it carries the meaning. Animated progress (a loading bar)
 * stays Material's `LinearProgressIndicator`.
 */
@Composable
fun LinearMeter(
    fraction: Float,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    height: Dp = DEFAULT_HEIGHT,
) {
    val shape = RoundedCornerShape(height / 2)
    Box(modifier.fillMaxWidth().height(height).clip(shape).background(trackColor)) {
        val clamped = fraction.coerceIn(0f, 1f)
        if (clamped > 0f) {
            Box(Modifier.fillMaxWidth(clamped).fillMaxHeight().clip(shape).background(color))
        }
    }
}

private val DEFAULT_HEIGHT = 8.dp
