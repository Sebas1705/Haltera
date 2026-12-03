package es.sebas1705.haltera.feature.session

import es.sebas1705.haltera.data.models.LoadType
import es.sebas1705.haltera.data.models.SetLog
import es.sebas1705.haltera.data.models.TrackingType
import es.sebas1705.haltera.feature.session.ui.ExerciseCard
import es.sebas1705.haltera.feature.session.ui.ExerciseName
import es.sebas1705.haltera.feature.session.ui.SessionState
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** The finish dialog warns about dropped sets only when some set is still unticked. */
class PendingSetsTest {
    private fun card(vararg done: Boolean) = ExerciseCard(
        id = "c",
        position = 0,
        variantId = "v",
        slotId = null,
        name = ExerciseName(null, null, null),
        trackingType = TrackingType.WEIGHT_REPS,
        loadType = LoadType.BARBELL,
        slot = null,
        suggestion = null,
        sets = done.mapIndexed { i, d -> SetLog("s$i", "c", i, completed = d) },
    )

    private fun state(vararg cards: ExerciseCard) = SessionState(loading = false, cards = cards.toList())

    @Test
    fun allSetsDoneHasNothingPending() {
        assertFalse(state(card(true, true), card(true)).hasPendingSets)
    }

    @Test
    fun oneUntickedSetIsPending() {
        assertTrue(state(card(true, true), card(true, false)).hasPendingSets)
    }

    @Test
    fun anExerciseWithoutSetsDropsNothing() {
        assertFalse(state(card(), card(true)).hasPendingSets)
    }
}
