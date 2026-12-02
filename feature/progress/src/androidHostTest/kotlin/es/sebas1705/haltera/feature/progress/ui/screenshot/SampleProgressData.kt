package es.sebas1705.haltera.feature.progress.ui.screenshot

import es.sebas1705.haltera.data.models.Equipment
import es.sebas1705.haltera.data.models.LoadType
import es.sebas1705.haltera.data.models.LocalizedText
import es.sebas1705.haltera.data.models.Muscle
import es.sebas1705.haltera.data.models.SetKind
import es.sebas1705.haltera.data.models.SetLog
import es.sebas1705.haltera.data.models.TrackingType
import es.sebas1705.haltera.domain.usecases.stats.Adherence
import es.sebas1705.haltera.domain.usecases.stats.Comparison
import es.sebas1705.haltera.domain.usecases.stats.DayWindow
import es.sebas1705.haltera.domain.usecases.stats.EpochDays
import es.sebas1705.haltera.domain.usecases.stats.HeatCell
import es.sebas1705.haltera.domain.usecases.stats.Heatmap
import es.sebas1705.haltera.domain.usecases.stats.OverviewStats
import es.sebas1705.haltera.domain.usecases.stats.Periods
import es.sebas1705.haltera.domain.usecases.stats.StatsBucket
import es.sebas1705.haltera.domain.usecases.stats.StatsPeriod
import es.sebas1705.haltera.feature.progress.model.MonthKey
import es.sebas1705.haltera.feature.progress.model.SessionSummary
import es.sebas1705.haltera.feature.progress.model.VariantInfo
import es.sebas1705.haltera.feature.progress.ui.calendar.CalendarState
import es.sebas1705.haltera.feature.progress.ui.overview.OverviewState
import es.sebas1705.haltera.feature.progress.ui.session.ExerciseDetail
import es.sebas1705.haltera.feature.progress.ui.session.SessionDetailState
import kotlinx.datetime.LocalDate

/**
 * Fixed sample data for the Progress screenshots. Every date is derived from [TODAY], never from the clock, so
 * the images are identical on every run.
 */
internal object SampleProgressData {
    /** The "today" of every sample. */
    val TODAY: LocalDate = LocalDate(2026, 11, 30)

    private const val MINUTE_MS = 60_000L
    private const val HOUR_MS = 3_600_000L
    private const val DAY_MS = 86_400_000L
    private const val KG = 1_000L
    private const val HEATMAP_WEEKS = 13
    private val HEAT_THRESHOLDS = listOf(10, 14, 18)

    private val todayEpoch: Int = TODAY.toEpochDays().toInt()

    /** Totals of one week of training. */
    private class WeekTotals(val sessions: Int, val volumeKg: Long, val sets: Int, val minutes: Long)

    private val currentWeeks = listOf(
        WeekTotals(3, 9_200, 36, 150),
        WeekTotals(4, 11_800, 48, 205),
        WeekTotals(3, 10_400, 40, 160),
        WeekTotals(5, 13_600, 60, 265),
    )

    private val previousWeeks = listOf(
        WeekTotals(3, 7_600, 30, 140),
        WeekTotals(3, 8_800, 34, 150),
        WeekTotals(2, 6_100, 22, 100),
        WeekTotals(4, 10_900, 44, 200),
    )

    // region Overview

    /** The overview tab with four weeks of data compared with the four weeks before. */
    fun overview(): OverviewState = OverviewState(
        loading = false,
        period = StatsPeriod.FOUR_WEEKS,
        stats = overviewStats(),
        heatmap = heatmap(),
        hasHistory = true,
        hasActiveRoutine = true,
    )

    private fun overviewStats(): OverviewStats {
        val current = DayWindow(todayEpoch - 27, todayEpoch)
        val previous = DayWindow(todayEpoch - 55, todayEpoch - 28)
        val buckets = buckets(current, currentWeeks)
        val before = buckets(previous, previousWeeks)
        fun compare(value: (StatsBucket) -> Double) = Comparison(buckets.sumOf(value), before.sumOf(value))
        return OverviewStats(
            period = StatsPeriod.FOUR_WEEKS,
            current = current,
            previous = previous,
            sessions = compare { it.sessions.toDouble() },
            volume = compare { it.volume.toDouble() },
            effectiveSets = compare { it.effectiveSets.toDouble() },
            trainingTimeMillis = compare { it.trainingTimeMillis.toDouble() },
            newPrs = Comparison(5.0, 3.0),
            averageDurationMillis = Comparison(
                buckets.sumOf { it.trainingTimeMillis }.toDouble() / buckets.sumOf { it.sessions },
                before.sumOf { it.trainingTimeMillis }.toDouble() / before.sumOf { it.sessions },
            ),
            buckets = buckets,
            previousBuckets = before,
            adherence = Adherence(plannedPerWeek = 4.0, loggedPerWeek = 3.75),
        )
    }

    /** One weekly bucket per entry of [weeks], oldest first. */
    private fun buckets(window: DayWindow, weeks: List<WeekTotals>): List<StatsBucket> =
        Periods.buckets(window, EpochDays.DAYS_PER_WEEK).zip(weeks) { days, week ->
            StatsBucket(
                window = days,
                sessions = week.sessions,
                volume = week.volumeKg * KG,
                effectiveSets = week.sets,
                trainingTimeMillis = week.minutes * MINUTE_MS,
                timedSessions = week.sessions,
            )
        }

    /** Thirteen weeks of training days, Monday to Sunday, the last week being the one of [TODAY]. */
    private fun heatmap(): Heatmap {
        val lastMonday = EpochDays.weekStart(todayEpoch)
        val weeks = (0 until HEATMAP_WEEKS).map { week ->
            val monday = lastMonday - (HEATMAP_WEEKS - 1 - week) * EpochDays.DAYS_PER_WEEK
            (0 until EpochDays.DAYS_PER_WEEK).map { dayOfWeek -> heatCell(monday + dayOfWeek, week, dayOfWeek) }
        }
        return Heatmap(weeks, HEAT_THRESHOLDS)
    }

    private fun heatCell(day: Int, week: Int, dayOfWeek: Int): HeatCell {
        val regular = dayOfWeek in setOf(0, 2, 4) && !(week % 5 == 4 && dayOfWeek == 2)
        val saturday = dayOfWeek == 5 && week % 3 == 0
        val trains = (regular || saturday) && day <= todayEpoch
        val sets = if (trains) 8 + (week * 7 + dayOfWeek * 3) % 14 else 0
        val level = if (trains) HEAT_THRESHOLDS.count { sets > it } + 1 else 0
        return HeatCell(day, if (trains) 1 else 0, sets, level, future = day > todayEpoch)
    }

    // endregion

    // region Calendar

    /** November 2026 with eight logged sessions; the 27th is selected and holds two of them. */
    fun calendar(): CalendarState {
        val sessions = listOf(
            session("c1", LocalDate(2026, 11, 2), "Push Pull Legs", "Push", 6, 4_100, 62),
            session("c2", LocalDate(2026, 11, 4), "Push Pull Legs", "Pull", 6, 3_800, 58),
            session("c3", LocalDate(2026, 11, 6), "Push Pull Legs", "Legs", 5, 6_200, 71),
            session("c4", LocalDate(2026, 11, 9), "Push Pull Legs", "Push", 6, 4_300, 64),
            session("c5", LocalDate(2026, 11, 13), "Push Pull Legs", "Legs", 5, 6_500, 70),
            session("c6", LocalDate(2026, 11, 16), "Push Pull Legs", "Push", 7, 4_600, 66),
            session("c7", LocalDate(2026, 11, 27), "Push Pull Legs", "Pull", 6, 4_000, 60, hour = 8),
            session("c8", LocalDate(2026, 11, 27), null, null, 3, 1_500, 25, hour = 19),
        )
        return CalendarState(
            month = MonthKey(2026, 11),
            today = TODAY,
            selectedDay = LocalDate(2026, 11, 27),
            sessionsByDay = sessions.groupBy { LocalDate.fromEpochDays((it.startedAt / DAY_MS).toInt()) },
            loading = false,
        )
    }

    // endregion

    // region Session detail

    /** A finished Push session: four exercises with warm-up, working, drop and failure sets, and a skipped set. */
    fun sessionDetail(): SessionDetailState {
        val summary = session("s1", LocalDate(2026, 11, 27), "Push Pull Legs", "Push", 4, 6_480, 68)
        return SessionDetailState(
            loading = false,
            summary = summary,
            endedAt = summary.startedAt + 68 * MINUTE_MS,
            notes = "Felt strong today. Bench moved fast, shoulders a bit tight.",
            exercises = listOf(
                exercise("e1", "Bench press", "Press de banca", Equipment.BARBELL, benchSets(), 3_760),
                exercise(
                    "e2",
                    "Incline dumbbell press",
                    "Press inclinado con mancuernas",
                    Equipment.DUMBBELL,
                    inclineSets(),
                    1_680,
                ),
                exercise(
                    "e3",
                    "Overhead press",
                    "Press militar",
                    Equipment.BARBELL,
                    overheadSets(),
                    1_040,
                    notes = "Strict, no leg drive.",
                ),
                exercise(
                    "e4",
                    "Triceps pushdown",
                    "Extensión de tríceps en polea",
                    Equipment.CABLE,
                    pushdownSets(),
                    1_040,
                ),
            ),
        )
    }

    private fun benchSets() = listOf(
        set(1, 8, 40.0, kind = SetKind.WARMUP),
        set(2, 5, 70.0),
        set(3, 5, 80.0, rpe = 8.0),
        set(4, 5, 82.5, rpe = 9.0),
        set(5, 7, 70.0, kind = SetKind.DROP),
    )

    private fun inclineSets() = listOf(
        set(1, 10, 26.0),
        set(2, 9, 26.0),
        set(3, 8, 26.0, kind = SetKind.FAILURE, rpe = 10.0),
    )

    private fun overheadSets() = listOf(set(1, 6, 45.0), set(2, 6, 45.0), set(3, 5, 45.0, completed = false))

    private fun pushdownSets() = listOf(set(1, 12, 30.0), set(2, 12, 30.0), set(3, 10, 32.5))

    private fun set(
        number: Int,
        reps: Int,
        kg: Double,
        kind: SetKind = SetKind.WORKING,
        rpe: Double? = null,
        completed: Boolean = true,
    ) = SetLog(
        id = "set$number-$kg",
        sessionExerciseId = "se",
        position = number,
        kind = kind,
        reps = reps,
        loadGrams = (kg * KG).toLong(),
        rpe = rpe,
        completed = completed,
    )

    private fun exercise(
        id: String,
        nameEn: String,
        nameEs: String,
        equipment: Equipment,
        sets: List<SetLog>,
        volumeKg: Long,
        notes: String = "",
    ) = ExerciseDetail(
        id = id,
        variant = VariantInfo(
            variantId = "v-$id",
            exerciseId = "x-$id",
            exerciseName = LocalizedText(en = nameEn, es = nameEs),
            variantName = null,
            equipment = equipment,
            loadType = LoadType.BARBELL,
            trackingType = TrackingType.WEIGHT_REPS,
            primaryMuscles = listOf(Muscle.CHEST),
        ),
        notes = notes,
        sets = sets,
        volumeGrams = volumeKg * KG,
    )

    // endregion

    @Suppress("LongParameterList") // A plain builder of one sample row.
    private fun session(
        id: String,
        day: LocalDate,
        routine: String?,
        dayName: String?,
        exercises: Int,
        volumeKg: Long,
        minutes: Long,
        hour: Int = 18,
    ) = SessionSummary(
        id = id,
        startedAt = day.toEpochDays() * DAY_MS + hour * HOUR_MS,
        durationMillis = minutes * MINUTE_MS,
        routineName = routine,
        dayName = dayName,
        exerciseCount = exercises,
        volumeGrams = volumeKg * KG,
    )
}
