package es.sebas1705.haltera.core.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import es.sebas1705.haltera.core.ui.theme.Spacing

/**
 * The header of a group of rows or cards: neutral `titleSmall`, marked as a heading for TalkBack. [trailing]
 * holds an optional action (an ⓘ, "See all"). Horizontal padding is the caller's: screens pass their margin.
 */
@Composable
fun SectionHeader(
    text: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    Row(
        modifier.fillMaxWidth().padding(top = Spacing.md, bottom = Spacing.xs).heightIn(min = HEADER_MIN_HEIGHT),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        trailing?.invoke(this)
    }
}

/**
 * An [AppCard] with a title, an optional [subtitle] and an optional [action] at the end of the title row (an
 * [InfoButton], a menu). The content gets the card padding (16 dp).
 */
@Composable
fun SectionCard(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    action: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    AppCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(start = Spacing.md, end = if (action != null) Spacing.xxs else Spacing.md)) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = TITLE_ROW_MIN_HEIGHT).padding(top = Spacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f).padding(vertical = Spacing.xs)) {
                    Text(
                        title,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.semantics { heading() },
                    )
                    subtitle?.let {
                        Text(
                            it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                action?.invoke()
            }
            Spacer(Modifier.height(Spacing.xs))
            Column(
                Modifier.padding(end = if (action != null) Spacing.sm else 0.dp, bottom = Spacing.md),
                content = content,
            )
        }
    }
}

private val HEADER_MIN_HEIGHT = 24.dp
private val TITLE_ROW_MIN_HEIGHT = 48.dp
