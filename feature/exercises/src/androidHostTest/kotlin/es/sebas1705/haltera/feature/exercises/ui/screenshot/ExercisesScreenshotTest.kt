package es.sebas1705.haltera.feature.exercises.ui.screenshot

import androidx.compose.ui.text.intl.Locale
import es.sebas1705.haltera.core.screenshot.ScreenshotDevice
import es.sebas1705.haltera.core.screenshot.ScreenshotTest
import es.sebas1705.haltera.feature.exercises.ui.ExercisesContent
import es.sebas1705.haltera.feature.exercises.ui.detail.ExerciseDetailContent
import org.junit.Test

/**
 * Screenshots of the Exercises feature: the searchable list with its filter bar (phone and tablet) and the detail
 * of one exercise with its records and history. Exercise photos are never loaded: the sample exercise has no
 * frames, so the detail shows the muscle placeholder and the tests need no network. All dates are fixed.
 */
class ExercisesScreenshotTest : ScreenshotTest() {

    @Test
    fun exercisesList() {
        captureScreenshots("exercises_list", setOf(ScreenshotDevice.PHONE, ScreenshotDevice.TABLET)) {
            ExercisesContent(
                state = listState(Locale.current.language),
                onIntent = {},
                onOpenExercise = {},
                onCreateExercise = {},
            )
        }
    }

    @Test
    fun exercisesDetail() {
        captureScreenshots("exercises_detail") {
            ExerciseDetailContent(
                state = detailState(Locale.current.language),
                onBack = {},
                onEdit = {},
                onIntent = {},
            )
        }
    }
}
