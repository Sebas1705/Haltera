package es.sebas1705.haltera.feature.exercises.ui.screenshot

import es.sebas1705.haltera.core.units.WeightUnit
import es.sebas1705.haltera.data.models.Equipment
import es.sebas1705.haltera.data.models.ExerciseCategory
import es.sebas1705.haltera.data.models.Level
import es.sebas1705.haltera.data.models.LoadType
import es.sebas1705.haltera.data.models.Muscle
import es.sebas1705.haltera.data.models.TrackingType
import es.sebas1705.haltera.feature.exercises.ui.ExerciseRow
import es.sebas1705.haltera.feature.exercises.ui.ExercisesState
import es.sebas1705.haltera.feature.exercises.ui.detail.ExerciseDetail
import es.sebas1705.haltera.feature.exercises.ui.detail.ExerciseDetailState
import es.sebas1705.haltera.feature.exercises.ui.detail.HistoryRow
import es.sebas1705.haltera.feature.exercises.ui.detail.LoadText
import es.sebas1705.haltera.feature.exercises.ui.detail.RecordRow
import es.sebas1705.haltera.feature.exercises.ui.detail.RecordRowKind
import es.sebas1705.haltera.feature.exercises.ui.detail.TopSet
import es.sebas1705.haltera.feature.exercises.ui.detail.VariantOption

/** [this] in English, or [spanish] when [language] is "es": the catalogue stores both, the UI shows one. */
private fun String.or(language: String, spanish: String) = if (language == "es") spanish else this

/** The strength exercises that start the catalogue list, named in [language] ("en" or "es"). */
internal fun listState(language: String) = ExercisesState(
    category = ExerciseCategory.STRENGTH,
    loading = false,
    items = listOf(
        row(
            "bench-press",
            "Bench press".or(language, "Press de banca"),
            Muscle.CHEST,
            Equipment.BARBELL,
            Equipment.DUMBBELL
        ),
        row(
            "back-squat",
            "Back squat".or(language, "Sentadilla trasera"),
            Muscle.QUADRICEPS,
            Equipment.BARBELL,
            Equipment.SMITH
        ),
        row(
            "cable-fly",
            "Low-to-high cable fly".or(language, "Aperturas en polea"),
            Muscle.CHEST,
            Equipment.CABLE,
            custom = true
        ),
        row(
            "deadlift",
            "Deadlift".or(language, "Peso muerto"),
            Muscle.HAMSTRINGS,
            Equipment.BARBELL,
            Equipment.TRAP_BAR
        ),
        row(
            "overhead-press",
            "Overhead press".or(language, "Press militar"),
            Muscle.SHOULDERS,
            Equipment.BARBELL,
            Equipment.DUMBBELL
        ),
        row(
            "lat-pulldown",
            "Lat pulldown".or(language, "Jalón al pecho"),
            Muscle.LATS,
            Equipment.CABLE,
            Equipment.MACHINE
        ),
        row("barbell-row", "Barbell row".or(language, "Remo con barra"), Muscle.MIDDLE_BACK, Equipment.BARBELL),
        row(
            "hip-thrust",
            "Hip thrust".or(language, "Empuje de cadera"),
            Muscle.GLUTES,
            Equipment.BARBELL,
            Equipment.MACHINE
        ),
        row(
            "biceps-curl",
            "Biceps curl".or(language, "Curl de bíceps"),
            Muscle.BICEPS,
            Equipment.DUMBBELL,
            Equipment.EZ_BAR
        ),
        row(
            "pushdown",
            "Triceps pushdown".or(language, "Extensión de tríceps en polea"),
            Muscle.TRICEPS,
            Equipment.CABLE
        ),
        row("pull-up", "Pull-up".or(language, "Dominadas"), Muscle.LATS, Equipment.BODYWEIGHT),
        row("calf-raise", "Standing calf raise".or(language, "Elevación de talones"), Muscle.CALVES, Equipment.MACHINE),
    ),
)

private fun row(id: String, name: String, muscle: Muscle, vararg equipment: Equipment, custom: Boolean = false) =
    ExerciseRow(id = id, name = name, mainMuscle = muscle, equipment = equipment.toList(), custom = custom)

/** The bench press with two variants, instructions, records and four sessions of history, in [language]. */
internal fun detailState(language: String) = ExerciseDetailState(
    loading = false,
    unit = WeightUnit.KG,
    detail = ExerciseDetail(
        id = "bench-press",
        name = "Bench press".or(language, "Press de banca"),
        category = ExerciseCategory.STRENGTH,
        level = Level.INTERMEDIATE,
        trackingType = TrackingType.WEIGHT_REPS,
        custom = false,
        primaryMuscles = listOf(Muscle.CHEST),
        secondaryMuscles = listOf(Muscle.SHOULDERS, Muscle.TRICEPS),
        variants = listOf(
            VariantOption("bench-press.barbell", Equipment.BARBELL, name = null),
            VariantOption("bench-press.dumbbell", Equipment.DUMBBELL, name = null),
        ),
        selectedVariantId = "bench-press.barbell",
        loadType = LoadType.BARBELL,
        // No frames: the detail shows the muscle placeholder instead of loading photos from the network.
        frames = emptyList(),
        steps = steps(language),
    ),
    records = records(),
    history = history(),
)

private fun steps(language: String) = if (language == "es") {
    listOf(
        "Túmbate en el banco con los pies firmes en el suelo y los omóplatos juntos.",
        "Baja la barra de forma controlada hasta rozar la parte media del pecho.",
        "Empuja hasta extender los brazos sin despegar la espalda del banco.",
    )
} else {
    listOf(
        "Lie on the bench with your feet flat on the floor and your shoulder blades squeezed together.",
        "Lower the bar under control until it touches the middle of your chest.",
        "Press back up until your arms are extended, keeping your back on the bench.",
    )
}

private fun kg(value: String) = LoadText(value, isLevel = false)

private fun records() = listOf(
    RecordRow(RecordRowKind.HEAVIEST_LOAD, kg("100"), count = null, at = NOV_23),
    RecordRow(RecordRowKind.ESTIMATED_ONE_RM, kg("112.5"), count = null, at = NOV_23),
    RecordRow(RecordRowKind.MOST_REPS, load = null, count = 12, at = NOV_09),
    RecordRow(RecordRowKind.SESSION_VOLUME, kg("4,320"), count = null, at = NOV_30),
)

private fun history() = listOf(
    session("s4", NOV_30, sets = 4, load = "97.5", reps = 6),
    session("s3", NOV_23, sets = 5, load = "100", reps = 5),
    session("s2", NOV_16, sets = 4, load = "95", reps = 8),
    session("s1", NOV_09, sets = 4, load = "90", reps = 12),
)

private fun session(id: String, at: Long, sets: Int, load: String, reps: Int) =
    HistoryRow(id, at, sets, TopSet(kg(load), reps = reps, durationS = null, distanceM = null))

/** Noon UTC on Monday 30 November 2026, so the date reads the same in every time zone; one week apart each. */
private const val NOV_30 = 1_796_040_000_000L
private const val WEEK_MS = 7 * 86_400_000L
private const val NOV_23 = NOV_30 - WEEK_MS
private const val NOV_16 = NOV_30 - 2 * WEEK_MS
private const val NOV_09 = NOV_30 - 3 * WEEK_MS
