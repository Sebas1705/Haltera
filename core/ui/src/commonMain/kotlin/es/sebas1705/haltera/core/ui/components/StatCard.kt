package es.sebas1705.haltera.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import es.sebas1705.haltera.core.ui.theme.Spacing
import es.sebas1705.haltera.core.ui.theme.tabularFigures

/**
 * A number tile: [label], the [value] in Barlow 28 sp (`headlineMedium`) with an optional [unit] after it, and a
 * [supporting] line (a change, a footnote). The value is the biggest thing on the tile and stays neutral; changes
 * are neutral too (less volume is not "bad" in a logbook). TalkBack reads the tile as one item. With [onClick]
 * the whole tile opens something, such as how the number is calculated.
 */
@Composable
fun StatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    unit: String? = null,
    supporting: String? = null,
    onClick: (() -> Unit)? = null,
) {
    val description = listOfNotNull(label, listOfNotNull(value, unit).joinToString(" "), supporting).joinToString(", ")
    val body: @Composable () -> Unit = {
        Column(
            Modifier.fillMaxWidth().padding(Spacing.md).clearAndSetSemantics {
                contentDescription = description
                if (onClick != null) role = Role.Button
            },
            verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                NumberText(
                    value,
                    Modifier.weight(1f, fill = false).alignByBaseline(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    minFontSize = VALUE_MIN_SIZE,
                )
                unit?.let {
                    Text(
                        it,
                        Modifier.alignByBaseline(),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
            supporting?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall.tabularFigures(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
    if (onClick != null) AppCard(onClick = onClick, modifier = modifier) { body() } else AppCard(modifier) { body() }
}

private val VALUE_MIN_SIZE = 18.sp
