package es.sebas1705.haltera.feature.today.ui.screenshot

import es.sebas1705.haltera.core.screenshot.ScreenshotDevice
import es.sebas1705.haltera.core.screenshot.ScreenshotTest
import es.sebas1705.haltera.core.units.WeightUnit
import es.sebas1705.haltera.data.models.BodyWeightEntry
import es.sebas1705.haltera.data.models.Equipment
import es.sebas1705.haltera.data.models.LocalizedText
import es.sebas1705.haltera.data.models.Nutrients
import es.sebas1705.haltera.data.models.NutritionGoals
import es.sebas1705.haltera.data.models.Prescription
import es.sebas1705.haltera.feature.today.ui.DayOptionUi
import es.sebas1705.haltera.feature.today.ui.NextDayUi
import es.sebas1705.haltera.feature.today.ui.PlanUi
import es.sebas1705.haltera.feature.today.ui.SlotUi
import es.sebas1705.haltera.feature.today.ui.TodayNutritionContent
import es.sebas1705.haltera.feature.today.ui.TodayNutritionState
import es.sebas1705.haltera.feature.today.ui.TodayScreen
import es.sebas1705.haltera.feature.today.ui.TodayState
import es.sebas1705.haltera.feature.today.ui.TodayStepsContent
import es.sebas1705.haltera.feature.today.ui.TodayStepsState
import es.sebas1705.haltera.feature.today.ui.WeekDayUi
import es.sebas1705.haltera.feature.today.ui.WeekUi
import org.junit.Test

/**
 * Screenshots of the Today tab: a routine day planned for today with the week summary, the steps and nutrition
 * cards and the latest body weight (phone and tablet two-column layout), and the empty state without a routine.
 * All data is fixed (the week of Monday 30 November 2026), so the images never depend on the clock.
 */
class TodayScreenshotTest : ScreenshotTest() {

    @Test
    fun todayPlan() {
        captureScreenshots("today_plan", setOf(ScreenshotDevice.PHONE, ScreenshotDevice.TABLET)) {
            TodayScreen(
                state = planState(),
                onIntent = {},
                nutrition = { TodayNutritionContent(NUTRITION, onOpen = {}) },
                steps = { TodayStepsContent(STEPS) },
            )
        }
    }

    @Test
    fun todayNoRoutine() {
        captureScreenshots("today_no_routine") {
            TodayScreen(
                state = TodayState(planLoaded = true, week = emptyWeek()),
                onIntent = {},
            )
        }
    }

    private fun planState() = TodayState(
        planLoaded = true,
        plan = plan(),
        week = trainedWeek(),
        latestWeight = BodyWeightEntry(id = "w1", measuredAt = MEASURED_AT, weightGrams = WEIGHT_GRAMS),
        unit = WeightUnit.KG,
    )

    private fun plan() = PlanUi(
        routineId = "ppl",
        routineName = "Push Pull Legs",
        next = NextDayUi(
            dayIndex = 0,
            dayCount = 3,
            dayName = "Push",
            planSaysRest = false,
            exercises = listOf(
                slot("s1", "Bench press", "Press de banca", Equipment.BARBELL, 4, Prescription.RepRange(6, 8)),
                slot("s2", "Overhead press", "Press militar", Equipment.DUMBBELL, 3, Prescription.RepRange(8, 10)),
                slot(
                    "s3",
                    "Incline dumbbell press",
                    "Press inclinado con mancuernas",
                    Equipment.DUMBBELL,
                    3,
                    Prescription.RepRange(8, 12)
                ),
                slot(
                    "s4",
                    "Cable lateral raise",
                    "Elevaciones laterales en polea",
                    Equipment.CABLE,
                    3,
                    Prescription.Reps(15)
                ),
                slot(
                    "s5",
                    "Triceps pushdown",
                    "Extensión de tríceps en polea",
                    Equipment.CABLE,
                    3,
                    Prescription.RepRange(10, 15)
                ),
            ),
        ),
        days = listOf(
            DayOptionUi(0, "Push", isRest = false),
            DayOptionUi(1, "Pull", isRest = false),
            DayOptionUi(2, "Legs", isRest = false),
        ),
    )

    private fun slot(
        id: String,
        en: String,
        es: String,
        equipment: Equipment,
        sets: Int,
        prescription: Prescription,
    ) = SlotUi(
        slotId = id,
        name = LocalizedText(en = en, es = es),
        equipment = equipment,
        flexible = false,
        sets = sets,
        prescription = prescription,
    )

    /** Monday 30 November to Sunday 6 December 2026; today is Wednesday, with Monday and Tuesday trained. */
    private fun trainedWeek() = WeekUi(
        days = weekDays(trained = setOf(1, 2)),
        sessionCount = 2,
        setCount = 38,
    )

    private fun emptyWeek() = WeekUi(days = weekDays(trained = emptySet()))

    private fun weekDays(trained: Set<Int>) = (1..DAYS_IN_WEEK).map { iso ->
        WeekDayUi(
            isoDayOfWeek = iso,
            dayOfMonth = DAYS_OF_MONTH[iso - 1],
            isToday = iso == TODAY_ISO_DAY,
            trained = iso in trained,
        )
    }

    private companion object {
        const val DAYS_IN_WEEK = 7

        /** Monday 30 November, then 1 to 6 December. */
        val DAYS_OF_MONTH = listOf(30, 1, 2, 3, 4, 5, 6)
        const val TODAY_ISO_DAY = 3
        const val WEIGHT_GRAMS = 78_400L
        const val MEASURED_AT = 1_764_460_800_000L
        const val STEP_COUNT = 6_234L

        val STEPS = TodayStepsState(visible = true, steps = STEP_COUNT, goal = 8_000)

        val NUTRITION = TodayNutritionState(
            totals = Nutrients(kcal = 1_650.0, protein = 112.0, carbs = 190.0, fat = 52.0),
            logged = true,
            goals = NutritionGoals(kcal = 2_400, proteinG = 150, carbsG = 270, fatG = 70),
        )
    }
}
