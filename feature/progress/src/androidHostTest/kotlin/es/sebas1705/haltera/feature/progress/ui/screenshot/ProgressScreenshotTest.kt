package es.sebas1705.haltera.feature.progress.ui.screenshot

import es.sebas1705.haltera.core.screenshot.ScreenshotDevice
import es.sebas1705.haltera.core.screenshot.ScreenshotTest
import es.sebas1705.haltera.feature.progress.ui.calendar.CalendarContent
import es.sebas1705.haltera.feature.progress.ui.overview.OverviewContent
import es.sebas1705.haltera.feature.progress.ui.session.SessionDetailScaffold
import kotlin.test.Test

/**
 * Screenshots of the Progress screens, rendered from fixed [SampleProgressData] (no ViewModel, no clock).
 * Images land in `src/androidHostTest/screenshots/`.
 */
class ProgressScreenshotTest : ScreenshotTest() {

    /** Overview tab: comparison tiles, weekly charts, heatmap and adherence. */
    @Test
    fun overview() = captureScreenshots("progress_overview", PHONE_AND_TABLET) {
        OverviewContent(SampleProgressData.overview(), onSelectPeriod = {})
    }

    /** Calendar tab: the month grid with the sessions of the selected day. */
    @Test
    fun calendar() = captureScreenshots("progress_calendar", PHONE_AND_TABLET) {
        CalendarContent(SampleProgressData.calendar(), onOpenSession = {}, onIntent = {})
    }

    /** Detail of a finished session with four exercises. */
    @Test
    fun sessionDetail() = captureScreenshots("progress_session_detail", PHONE_AND_TABLET) {
        SessionDetailScaffold(
            state = SampleProgressData.sessionDetail(),
            onBack = {},
            onEditSets = {},
            onOpenExercise = {},
            onIntent = {},
        )
    }

    private companion object {
        val PHONE_AND_TABLET = setOf(ScreenshotDevice.PHONE, ScreenshotDevice.TABLET)
    }
}
