package es.sebas1705.haltera.core.screenshot

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import es.sebas1705.haltera.core.ui.adaptive.ProvideWindowSize
import es.sebas1705.haltera.core.ui.theme.AppTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.util.Locale

/** Android version the screenshots are rendered with; changing it re-records every image. */
const val SCREENSHOT_SDK = 35

/** The window a screenshot is taken in. */
enum class ScreenshotDevice(internal val size: String, internal val density: String) {
    /** A typical phone in portrait (411 × 891 dp). */
    PHONE("w411dp-h891dp", "xhdpi"),

    /** A tablet in landscape (1280 × 800 dp): the expanded width class, navigation rail and two columns. */
    TABLET("w1280dp-h800dp", "mdpi"),

    /** A tablet in portrait (800 x 1280 dp): the medium width class with a navigation rail. */
    TABLET_PORTRAIT("w800dp-h1280dp", "mdpi"),

    /** A phone in landscape (891 x 411 dp): the compact height class, so a navigation rail. */
    PHONE_LANDSCAPE("w891dp-h411dp", "xhdpi"),
}

/** One theme × language × device combination. */
data class ScreenshotVariant(val device: ScreenshotDevice, val language: String, val dark: Boolean) {
    internal val fileSuffix: String
        get() = "${device.name.lowercase()}_${language}_${if (dark) "dark" else "light"}"

    internal val qualifiers: String
        get() = "$language-${device.size}-${if (dark) "night" else "notnight"}-${device.density}"
}

/**
 * Base class for screenshot tests: Robolectric with native graphics on a fixed SDK, so the rendering only depends
 * on the code. Subclasses call [captureScreenshots] from `@Test` functions.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [SCREENSHOT_SDK])
abstract class ScreenshotTest {

    /**
     * Captures [content] inside [AppTheme] once per variant: light and dark, English and Spanish on a phone, plus
     * light and dark English on each extra device in [devices]. Images go to `src/androidHostTest/screenshots/`
     * as `<name>_<device>_<language>_<theme>.png`.
     */
    protected fun captureScreenshots(
        name: String,
        devices: Set<ScreenshotDevice> = setOf(ScreenshotDevice.PHONE),
        content: @Composable () -> Unit,
    ) {
        variantsFor(devices).forEach { variant -> capture(name, variant, content) }
    }

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capture(name: String, variant: ScreenshotVariant, content: @Composable () -> Unit) {
        RuntimeEnvironment.setQualifiers(variant.qualifiers)
        Locale.setDefault(Locale.forLanguageTag(variant.language))
        captureRoboImage(
            filePath = "$SCREENSHOT_DIR/${name}_${variant.fileSuffix}.png",
            roborazziOptions = OPTIONS,
        ) {
            AppTheme(darkTheme = variant.dark) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    ProvideWindowSize(content)
                }
            }
        }
    }

    companion object {
        private const val SCREENSHOT_DIR = "src/androidHostTest/screenshots"

        /**
         * Text is anti-aliased slightly differently on each OS; a tiny share of changed pixels is tolerated so that
         * images recorded on Windows or macOS verify on the Linux CI. A colour or layout change is far above it.
         */
        private const val CHANGE_THRESHOLD = 0.001f

        private val OPTIONS = RoborazziOptions(
            compareOptions = RoborazziOptions.CompareOptions(changeThreshold = CHANGE_THRESHOLD),
        )

        /** Phone: both themes in both languages. Other devices: both themes in English. */
        fun variantsFor(devices: Set<ScreenshotDevice>): List<ScreenshotVariant> = buildList {
            for (device in ScreenshotDevice.entries.filter { it in devices }) {
                val languages = if (device == ScreenshotDevice.PHONE) listOf("en", "es") else listOf("en")
                for (language in languages) {
                    for (dark in listOf(false, true)) add(ScreenshotVariant(device, language, dark))
                }
            }
        }
    }
}
