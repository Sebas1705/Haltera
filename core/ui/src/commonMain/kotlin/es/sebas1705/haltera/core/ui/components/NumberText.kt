package es.sebas1705.haltera.core.ui.components

import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import es.sebas1705.haltera.core.ui.theme.tabularFigures

/**
 * Text for numbers (loads, reps, times, totals): always with tabular figures, so digits line up and a running
 * timer does not jitter. With [minFontSize] a long value shrinks down to it to fit one line instead of being cut;
 * never below [MIN_READABLE_SIZE].
 */
@Composable
fun NumberText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    maxLines: Int = 1,
    minFontSize: TextUnit = TextUnit.Unspecified,
) {
    val tabular = style.tabularFigures()
    if (minFontSize == TextUnit.Unspecified) {
        Text(text, modifier, color = color, style = tabular, maxLines = maxLines, overflow = TextOverflow.Ellipsis)
    } else {
        val min = if (minFontSize.value < MIN_READABLE_SIZE.value) MIN_READABLE_SIZE else minFontSize
        BasicText(
            text,
            modifier,
            style = tabular.copy(color = color.takeOrElse { tabular.color.takeOrElse { LocalContentColor.current } }),
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            autoSize = TextAutoSize.StepBased(minFontSize = min, maxFontSize = tabular.fontSize),
        )
    }
}

/** The smallest size a shrinking number may reach (docs/BRAND.md, accessibility). */
val MIN_READABLE_SIZE = 12.sp
