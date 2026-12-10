package es.sebas1705.haltera.feature.session.ui.screenshot

import androidx.compose.runtime.Composable
import es.sebas1705.haltera.core.screenshot.ScreenshotDevice
import es.sebas1705.haltera.core.screenshot.ScreenshotTest
import es.sebas1705.haltera.data.models.Equipment
import es.sebas1705.haltera.data.models.LoadType
import es.sebas1705.haltera.data.models.LocalizedText
import es.sebas1705.haltera.data.models.Prescription
import es.sebas1705.haltera.data.models.RoutineSlot
import es.sebas1705.haltera.data.models.SetKind
import es.sebas1705.haltera.data.models.SetLog
import es.sebas1705.haltera.data.models.SlotTarget
import es.sebas1705.haltera.data.models.TrackingType
import es.sebas1705.haltera.domain.usecases.progression.IncreaseReason
import es.sebas1705.haltera.domain.usecases.progression.Suggestion
import es.sebas1705.haltera.feature.session.timer.TimerSnapshot
import es.sebas1705.haltera.feature.session.ui.ExerciseCard
import es.sebas1705.haltera.feature.session.ui.ExerciseName
import es.sebas1705.haltera.feature.session.ui.SessionContent
import es.sebas1705.haltera.feature.session.ui.SessionState
import es.sebas1705.haltera.feature.session.ui.uiClock
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

/**
 * Screenshots of the live workout screen: a routine session in progress, the same with the rest timer running, and
 * an empty free session.
 *
 * The screen reads its clock through [uiClock]; it is pinned to [NOW] for the test so the elapsed time and the rest
 * countdown are identical in every run.
 */
class SessionScreenshotTest : ScreenshotTest() {

    private val devices = setOf(ScreenshotDevice.PHONE, ScreenshotDevice.TABLET)

    private val originalClock = uiClock

    @BeforeTest
    fun pinClock() {
        uiClock = { NOW }
    }

    @AfterTest
    fun restoreClock() {
        uiClock = originalClock
    }

    @Test
    fun sessionActive() = captureScreenshots("session_active", devices) {
        Session { now -> routineSession(now) }
    }

    @Test
    fun sessionRestTimer() = captureScreenshots("session_rest_timer", devices) {
        Session { now -> routineSession(now).copy(timer = restTimer(now)) }
    }

    @Test
    fun sessionFreeEmpty() = captureScreenshots("session_free_empty", devices) {
        Session { now -> SessionState(loading = false, sessionId = SESSION_ID, startedAt = now - ELAPSED_MS) }
    }

    @Composable
    private fun Session(build: (now: Long) -> SessionState) {
        SessionContent(state = build(NOW), onEvent = {}, onBack = {}, onFinished = {})
    }

    private fun routineSession(now: Long) = SessionState(
        loading = false,
        sessionId = SESSION_ID,
        dayName = "Push day",
        startedAt = now - ELAPSED_MS,
        cards = listOf(benchPress(now), barbellRow(), overheadPress(), dumbbellCurl()),
    )

    /** 90 s rest, 42.5 s in: 47.5 s left, shown as 0:48. */
    private fun restTimer(now: Long) = TimerSnapshot(
        sessionId = SESSION_ID,
        label = "Bench press",
        restStartsAt = now - 42_500,
        restEndsAt = now + 47_500,
    )

    private fun benchPress(now: Long) = card(
        id = "c1",
        position = 0,
        name = "Bench press" to "Press de banca",
        equipment = Equipment.BARBELL,
        prescription = Prescription.RepRange(6, 8),
        sets = listOf(
            set("c1", 0, 40_000, 8, done = true, now = now, kind = SetKind.WARMUP),
            set("c1", 1, 60_000, 8, done = true, now = now),
            set("c1", 2, 60_000, 7, done = true, now = now),
            set("c1", 3, 60_000, 6),
            set("c1", 4, 60_000, 6),
        ),
    )

    private fun barbellRow() = card(
        id = "c2",
        position = 1,
        name = "Barbell row" to "Remo con barra",
        equipment = Equipment.BARBELL,
        prescription = Prescription.RepRange(8, 10),
        sets = List(3) { set("c2", it, 52_500, 8) },
        suggestion = Suggestion.Increase(50_000, 52_500, IncreaseReason.TOP_OF_RANGE),
    )

    private fun overheadPress() = card(
        id = "c3",
        position = 2,
        name = "Overhead press" to "Press militar",
        equipment = Equipment.BARBELL,
        prescription = Prescription.RepRange(6, 8),
        sets = List(3) { set("c3", it, 40_000, 6) },
    )

    private fun dumbbellCurl() = card(
        id = "c4",
        position = 3,
        name = "Dumbbell curl" to "Curl con mancuernas",
        equipment = Equipment.DUMBBELL,
        loadType = LoadType.DUMBBELL,
        prescription = Prescription.RepRange(10, 12),
        sets = List(3) { set("c4", it, 14_000, 10) },
        // First time with this exercise: the previous column is empty.
        previousDelta = null,
    )

    @Suppress("LongParameterList") // A sample card is described by its name, load and sets.
    private fun card(
        id: String,
        position: Int,
        name: Pair<String, String>,
        equipment: Equipment,
        prescription: Prescription,
        sets: List<SetLog>,
        loadType: LoadType = LoadType.BARBELL,
        suggestion: Suggestion? = null,
        /** Last time's sets were this much lighter; null for an exercise never done before. */
        previousDelta: Long? = 2_500,
    ) = ExerciseCard(
        id = id,
        position = position,
        variantId = "variant-$id",
        slotId = "slot-$id",
        name = ExerciseName(LocalizedText(name.first, name.second), variant = null, equipment = equipment),
        trackingType = TrackingType.WEIGHT_REPS,
        loadType = loadType,
        slot = RoutineSlot(
            id = "slot-$id",
            dayId = "day-1",
            position = position,
            target = SlotTarget.Fixed("variant-$id"),
            sets = sets.size,
            prescription = prescription,
            restBetweenSetsS = 90,
        ),
        suggestion = suggestion,
        sets = sets,
        exerciseId = "exercise-$id",
        previous = sets.map { set -> previousDelta?.let { set.lastTime(it) } },
    )

    /** The same set done last time, [lighter] grams lighter. */
    private fun SetLog.lastTime(
        lighter: Long
    ) = copy(id = "$id-last", loadGrams = loadGrams?.minus(lighter), completed = true)

    @Suppress("LongParameterList") // A sample set: its place, values and state.
    private fun set(
        card: String,
        position: Int,
        grams: Long,
        reps: Int,
        done: Boolean = false,
        now: Long = 0,
        kind: SetKind = SetKind.WORKING,
    ) = SetLog(
        id = "$card-set-$position",
        sessionExerciseId = card,
        position = position,
        kind = kind,
        reps = reps,
        loadGrams = grams,
        completed = done,
        completedAt = if (done) now else null,
    )

    private companion object {
        const val SESSION_ID = "session-1"

        /** 2026-02-10 18:00 UTC; the instant the screen believes it is. */
        const val NOW = 1_770_746_400_000L

        /** 23:30 into the workout. */
        const val ELAPSED_MS = 1_410_000L
    }
}
