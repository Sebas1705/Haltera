package es.sebas1705.haltera.feature.exercises.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import es.sebas1705.haltera.core.ui.theme.displayFontFamily
import es.sebas1705.haltera.feature.exercises.model.frameUrl
import es.sebas1705.haltera.feature.exercises.ui.common.FrameImages

private val THUMBNAIL_SIZE = 48.dp

/**
 * The 48 dp leading tile of an exercise row. It shows the first frame when it is already on the device
 * and otherwise a neutral tile with [initial] (the primary muscle's initial). Decorative: the row's text names
 * the exercise. It never downloads anything: 800+ exercises must not cost mobile data just to scroll.
 */
@Composable
internal fun ExerciseThumbnail(framePath: String?, initial: String, modifier: Modifier = Modifier) {
    var loaded by remember(framePath) { mutableStateOf(false) }
    Box(
        modifier = modifier
            .size(THUMBNAIL_SIZE)
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clearAndSetSemantics { },
        contentAlignment = Alignment.Center,
    ) {
        if (!loaded) {
            Text(
                text = initial,
                style = MaterialTheme.typography.titleLarge,
                fontFamily = displayFontFamily(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (framePath != null) CachedFrame(framePath, onLoaded = { loaded = true })
    }
}

@Composable
private fun CachedFrame(framePath: String, onLoaded: () -> Unit) {
    val context = LocalPlatformContext.current
    val loader = remember(context) { FrameImages.loader(context) }
    val request = remember(framePath, context) {
        ImageRequest.Builder(context)
            .data(frameUrl(framePath))
            // Cache only: a frame that was never opened in the detail screen stays the neutral tile.
            .networkCachePolicy(CachePolicy.DISABLED)
            .build()
    }
    AsyncImage(
        model = request,
        contentDescription = null,
        imageLoader = loader,
        contentScale = ContentScale.Crop,
        onSuccess = { onLoaded() },
        modifier = Modifier.fillMaxSize(),
    )
}
