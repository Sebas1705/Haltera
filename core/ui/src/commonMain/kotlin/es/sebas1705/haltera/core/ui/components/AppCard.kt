package es.sebas1705.haltera.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import es.sebas1705.haltera.core.ui.theme.HalteraTheme

/**
 * The one card of the app: the brand surface (white on the light grey background, graphite on dark) with no border
 * and no shadow. Use [border] only to mark a state (the active exercise, a rest day) and [colors] only for a
 * highlighted card (`accentContainer`) or an error.
 */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    shape: Shape = CardDefaults.shape,
    colors: CardColors = appCardColors(),
    border: BorderStroke? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(modifier, shape, colors, CardDefaults.cardElevation(defaultElevation = 0.dp), border, content)
}

/** A clickable [AppCard]. */
@Composable
fun AppCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = CardDefaults.shape,
    colors: CardColors = appCardColors(),
    border: BorderStroke? = null,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = shape,
        colors = colors,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = border,
        interactionSource = interactionSource,
        content = content,
    )
}

/** [AppCard] colours: [containerColor] defaults to the card surface and the content colour follows it. */
@Composable
fun appCardColors(
    containerColor: Color = HalteraTheme.colors.surface,
    contentColor: Color = if (containerColor == HalteraTheme.colors.surface) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.contentColorFor(containerColor)
    },
): CardColors = CardDefaults.cardColors(containerColor = containerColor, contentColor = contentColor)
