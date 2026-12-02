package es.sebas1705.haltera.core.ui.gallery

import es.sebas1705.haltera.core.screenshot.ScreenshotTest
import es.sebas1705.haltera.core.ui.components.ErrorScreen
import org.junit.Test

/**
 * The theme and the shared components in light and dark, English and Spanish: any change to colours, type,
 * shapes or a shared component shows up here first.
 */
class GalleryScreenshotTest : ScreenshotTest() {

    @Test
    fun theme() = captureScreenshots("gallery_theme") { ThemeGallery() }

    @Test
    fun components() = captureScreenshots("gallery_components") { ComponentGallery() }

    @Test
    fun patterns() = captureScreenshots("gallery_patterns") { PatternGallery() }

    @Test
    fun errorScreen() = captureScreenshots("gallery_error") {
        ErrorScreen(message = "Could not load your sessions.", onRetry = {})
    }
}
