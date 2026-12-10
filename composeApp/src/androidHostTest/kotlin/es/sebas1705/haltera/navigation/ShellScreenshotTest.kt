package es.sebas1705.haltera.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import es.sebas1705.haltera.core.screenshot.ScreenshotDevice
import es.sebas1705.haltera.core.screenshot.ScreenshotTest
import es.sebas1705.haltera.core.ui.adaptive.LocalWindowSize
import org.junit.Test

/** The app shell: bottom bar on phones, full-height rail with logo and Settings on tablets and landscape phones. */
class ShellScreenshotTest : ScreenshotTest() {

    @Test
    fun shell() {
        val devices = setOf(ScreenshotDevice.PHONE, ScreenshotDevice.TABLET_PORTRAIT, ScreenshotDevice.PHONE_LANDSCAPE)
        captureScreenshots("shell", devices) { Shell() }
    }

    @Composable
    private fun Shell() {
        ShellLayout(
            selected = Tab.PROGRESS,
            useRail = LocalWindowSize.current.useNavigationRail,
            onSelectTab = {},
            onOpenSettings = {},
        ) { modifier ->
            Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Content") }
        }
    }
}
