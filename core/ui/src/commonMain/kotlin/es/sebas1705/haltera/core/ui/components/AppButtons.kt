package es.sebas1705.haltera.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonElevation
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import es.sebas1705.haltera.core.ui.theme.HalteraTheme

/**
 * The Material text button in the accent for text (`accentText`). Material `primary` is the iron-orange fill,
 * which is too light for text on light backgrounds (docs/BRAND.md, "Using the accent").
 */
@Composable
fun AppTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ButtonDefaults.textShape,
    colors: ButtonColors = appTextButtonColors(),
    elevation: ButtonElevation? = null,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.TextButtonContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    TextButton(onClick, modifier, enabled, shape, colors, elevation, border, contentPadding, interactionSource, content)
}

/** Text-button colours in the accent for text. */
@Composable
fun appTextButtonColors(): ButtonColors = ButtonDefaults.textButtonColors(contentColor = HalteraTheme.colors.accentText)
