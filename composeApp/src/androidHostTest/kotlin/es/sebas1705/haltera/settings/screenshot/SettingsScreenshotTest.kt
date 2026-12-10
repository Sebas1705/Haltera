package es.sebas1705.haltera.settings.screenshot

import es.sebas1705.haltera.core.datastore.UserSettings
import es.sebas1705.haltera.core.screenshot.ScreenshotDevice
import es.sebas1705.haltera.core.screenshot.ScreenshotTest
import es.sebas1705.haltera.core.units.PlateCalculator
import es.sebas1705.haltera.settings.SettingsContent
import es.sebas1705.haltera.settings.SettingsState
import org.junit.Test

/**
 * Screenshots of the Settings screen with its own controls: units, bar weight, plates, rest and screen switches,
 * the name for shared routines and the crash-report switch. The account, data export/import and Health Connect
 * sections own their view models (Koin), so their slots are left empty and they do not appear in the images.
 */
class SettingsScreenshotTest : ScreenshotTest() {

    @Test
    fun settings() {
        captureScreenshots("settings", setOf(ScreenshotDevice.PHONE, ScreenshotDevice.TABLET)) {
            SettingsContent(state = state(), onEvent = {}, onBack = {}, onCredits = {}, onAbout = {})
        }
    }

    private fun state() = SettingsState(
        settings = UserSettings(
            availablePlatesGrams = PlateCalculator.KG_PLATES.filterNot { it == EXCLUDED_PLATE_GRAMS },
            restVibration = false,
            shareName = "Sebas",
        ),
        crashReportsAvailable = true,
        crashReports = true,
    )

    private companion object {
        /** The 1.25 kg plate, so the plate chips show both selected and unselected states. */
        const val EXCLUDED_PLATE_GRAMS = 1_250L
    }
}
