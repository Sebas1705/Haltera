package es.sebas1705.haltera.core.ui.gallery

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import es.sebas1705.haltera.core.ui.components.ErrorScreen
import es.sebas1705.haltera.core.ui.components.PlaceholderScreen
import es.sebas1705.haltera.core.ui.theme.AppTheme

@Composable
private fun PreviewSurface(content: @Composable () -> Unit) {
    AppTheme {
        Surface(color = MaterialTheme.colorScheme.background) { content() }
    }
}

@ThemePreviews
@Composable
internal fun ThemeGalleryPreview() = PreviewSurface {
    ThemeGallery(Modifier.verticalScroll(rememberScrollState()))
}

@ThemePreviews
@Composable
internal fun ComponentGalleryPreview() = PreviewSurface {
    ComponentGallery(Modifier.verticalScroll(rememberScrollState()))
}

@ThemePreviews
@Composable
internal fun ErrorScreenPreview() = PreviewSurface {
    ErrorScreen(message = "Could not load your sessions.", onRetry = {}, modifier = Modifier.fillMaxSize())
}

@ThemePreviews
@Composable
internal fun PlaceholderScreenPreview() = PreviewSurface {
    PlaceholderScreen(title = "No sessions yet", message = "Log a workout to see it here.")
}

@ThemePreviews
@Composable
internal fun PatternGalleryPreview() = PreviewSurface {
    PatternGallery(Modifier.verticalScroll(rememberScrollState()))
}
