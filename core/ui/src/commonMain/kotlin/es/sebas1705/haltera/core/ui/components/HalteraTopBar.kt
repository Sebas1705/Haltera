package es.sebas1705.haltera.core.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import es.sebas1705.haltera.core.ui.resources.Res
import es.sebas1705.haltera.core.ui.resources.back
import es.sebas1705.haltera.core.ui.theme.tabularFigures
import androidx.compose.ui.text.TextStyle
import org.jetbrains.compose.resources.stringResource

/**
 * The top bar of every screen: the background colour (no tint when the content scrolls under it), the title in
 * Barlow (`titleLarge`) with an optional [subtitle] (tabular figures, so a live timer does not jitter), a back
 * arrow when [onBack] is set and [actions] at the end.
 * Pass [windowInsets] `WindowInsets(0)` when the parent Scaffold already handles the status bar, and
 * [subtitleStyle] a larger style when the subtitle is the point of the screen (a workout's running time).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalteraTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    subtitleStyle: TextStyle = MaterialTheme.typography.bodySmall,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    windowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
    scrollBehavior: TopAppBarScrollBehavior? = null,
) {
    TopAppBar(
        title = {
            Column {
                Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                subtitle?.let {
                    Text(
                        it,
                        style = subtitleStyle.tabularFigures(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        },
        modifier = modifier,
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.back))
                }
            }
        },
        actions = actions,
        windowInsets = windowInsets,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            scrolledContainerColor = MaterialTheme.colorScheme.background,
        ),
        scrollBehavior = scrollBehavior,
    )
}

/**
 * The ⓘ that opens an explanation: a 48 dp target, the outlined glyph in the neutral variant colour so it never
 * outweighs the number it explains. [contentDescription] names what it explains ("About total volume").
 */
@Composable
fun InfoButton(contentDescription: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(
            Icons.Outlined.Info,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
