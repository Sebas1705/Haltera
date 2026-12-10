package es.sebas1705.haltera.feature.nutrition.ui.screenshot

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import es.sebas1705.haltera.core.screenshot.ScreenshotDevice
import es.sebas1705.haltera.core.screenshot.ScreenshotTest
import es.sebas1705.haltera.data.models.Food
import es.sebas1705.haltera.data.models.FoodDay
import es.sebas1705.haltera.data.models.FoodSource
import es.sebas1705.haltera.data.models.Meal
import es.sebas1705.haltera.data.models.MealEntry
import es.sebas1705.haltera.data.models.Nutrients
import es.sebas1705.haltera.data.models.NutritionGoals
import es.sebas1705.haltera.feature.nutrition.ui.day.DayContent
import es.sebas1705.haltera.feature.nutrition.ui.day.DayState
import kotlinx.datetime.LocalDate
import kotlin.test.Test

/**
 * Screenshots of the Nutrition day screen, rendered from a fixed [sampleDay] (no ViewModel, no clock): the day is
 * "today", so the date bar shows the localised word instead of a date.
 */
class NutritionScreenshotTest : ScreenshotTest() {

    /** A day with goals set and food logged in all four meals. */
    @Test
    fun day() = captureScreenshots("nutrition_day", setOf(ScreenshotDevice.PHONE, ScreenshotDevice.TABLET)) {
        DayContent(
            state = sampleDay(),
            snackbar = remember { SnackbarHostState() },
            onEvent = {},
            onAddFood = { _, _ -> },
            onOpenEntry = {},
            onOpenGoals = {},
            onOpenStats = {},
        )
    }

    private fun sampleDay(): DayState {
        val date = LocalDate(2026, 11, 30)
        return DayState(
            loading = false,
            date = date,
            today = date,
            day = FoodDay(date, sampleEntries(date)),
            goals = NutritionGoals(kcal = 2_400, proteinG = 160, carbsG = 280, fatG = 75),
        )
    }

    private fun sampleEntries(date: LocalDate): List<MealEntry> = listOf(
        entry(date, Meal.BREAKFAST, 0, 60.0, food("oats", "Oats", "Avena", 372.0, 13.5, 60.0, 7.0)),
        entry(date, Meal.BREAKFAST, 1, 250.0, food("milk", "Whole milk", "Leche entera", 61.0, 3.2, 4.8, 3.3)),
        entry(date, Meal.BREAKFAST, 2, 120.0, food("banana", "Banana", "Plátano", 89.0, 1.1, 22.8, 0.3)),
        entry(date, Meal.LUNCH, 0, 180.0, food("chicken", "Chicken breast", "Pechuga de pollo", 165.0, 31.0, 0.0, 3.6)),
        entry(date, Meal.LUNCH, 1, 200.0, food("rice", "Cooked rice", "Arroz cocido", 130.0, 2.7, 28.0, 0.3)),
        entry(date, Meal.LUNCH, 2, 15.0, food("oil", "Olive oil", "Aceite de oliva", 884.0, 0.0, 0.0, 100.0)),
        entry(date, Meal.DINNER, 0, 150.0, food("salmon", "Salmon", "Salmón", 208.0, 20.0, 0.0, 13.0)),
        entry(date, Meal.SNACK, 0, 170.0, food("yogurt", "Greek yogurt", "Yogur griego", 97.0, 9.0, 4.0, 5.0)),
    )

    private fun food(id: String, nameEn: String, nameEs: String, kcal: Double, p: Double, c: Double, f: Double) = Food(
        id = id,
        source = FoodSource.GENERIC,
        nameEn = nameEn,
        nameEs = nameEs,
        per100 = Nutrients(kcal = kcal, protein = p, carbs = c, fat = f),
    )

    private fun entry(date: LocalDate, meal: Meal, position: Int, grams: Double, food: Food) = MealEntry(
        id = "${meal.name}-$position",
        date = date,
        meal = meal,
        foodId = food.id,
        grams = grams,
        servings = null,
        position = position,
        createdAt = 0,
        food = food,
    )
}
