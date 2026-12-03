package es.sebas1705.haltera.feature.routines.ui.screenshot

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.ui.text.intl.Locale
import es.sebas1705.haltera.core.screenshot.ScreenshotDevice
import es.sebas1705.haltera.core.screenshot.ScreenshotTest
import es.sebas1705.haltera.data.models.DayKind
import es.sebas1705.haltera.data.models.Level
import es.sebas1705.haltera.data.models.LocalizedText
import es.sebas1705.haltera.data.models.RestMode
import es.sebas1705.haltera.data.models.RestPolicy
import es.sebas1705.haltera.data.models.Routine
import es.sebas1705.haltera.data.models.RoutineDay
import es.sebas1705.haltera.data.models.RoutineTemplate
import es.sebas1705.haltera.data.models.TemplateDay
import es.sebas1705.haltera.domain.usecases.routinescore.RoutineFocus
import es.sebas1705.haltera.domain.usecases.routinescore.RoutineScore
import es.sebas1705.haltera.domain.usecases.routinescore.Verdict
import es.sebas1705.haltera.feature.routines.ui.analysis.RoutineAnalysisContent
import es.sebas1705.haltera.feature.routines.ui.list.RoutinesContent
import es.sebas1705.haltera.feature.routines.ui.list.RoutinesState
import org.junit.Test

/**
 * Screenshots of the Routines feature: the list of my routines (one active, scored) on phone and tablet, and the
 * analysis of a routine with its criteria cards and weekly sets chart. All data is fixed, so the images never
 * depend on the clock, the database or the network.
 */
class RoutinesScreenshotTest : ScreenshotTest() {

    @Test
    fun routinesList() {
        captureScreenshots("routines_list", setOf(ScreenshotDevice.PHONE, ScreenshotDevice.TABLET)) {
            RoutinesContent(
                state = listState(Locale.current.language),
                snackbar = remember { SnackbarHostState() },
                onCreate = {},
                onOpenRoutine = {},
                onOpenCatalogue = {},
                onOpenTemplate = {},
                onImport = {},
                onIntent = {},
                exportItems = { _, _ -> },
            )
        }
    }

    @Test
    fun routinesAnalysis() {
        captureScreenshots("routines_analysis") {
            RoutineAnalysisContent(state = analysisState(Locale.current.language), onBack = {})
        }
    }

    private fun listState(language: String) = RoutinesState(
        loading = false,
        language = language,
        suggestions = suggestions,
        routines = listOf(
            routine(
                "push-pull-legs",
                "Push / Pull / Legs",
                "Six days a week, linear progression.",
                active = true,
                days = SIX_DAY_CYCLE
            ),
            routine(
                "upper-lower",
                "Upper / Lower",
                "Four days, two rest days between blocks.",
                days = UPPER_LOWER_CYCLE
            ),
            routine(
                "full-body",
                "Full body 3x",
                "",
                days = FULL_BODY_CYCLE,
                policy = RestPolicy(mode = RestMode.FLEXIBLE, restDaysPerWeek = 4),
            ),
        ),
        scores = mapOf(
            "push-pull-legs" to listScore(84, Verdict.GOOD),
            "upper-lower" to listScore(91, Verdict.EXCELLENT),
            "full-body" to listScore(63, Verdict.FAIR),
        ),
    )

    private fun listScore(total: Int, verdict: Verdict) = RoutineScore(
        total = total,
        verdict = verdict,
        focus = RoutineFocus.HYPERTROPHY,
        criteria = emptyList(),
        weeklySets = emptyMap(),
        sessionsPerWeek = 4.0,
    )

    private fun routine(
        id: String,
        name: String,
        description: String,
        days: List<DayKind>,
        active: Boolean = false,
        policy: RestPolicy = RestPolicy(),
    ) = Routine(
        id = id,
        name = name,
        description = description,
        isActive = active,
        restPolicy = policy,
        days = days.mapIndexed { index, kind ->
            RoutineDay(id = "$id-$index", routineId = id, position = index, name = "Day ${index + 1}", kind = kind)
        },
    )

    private val suggestions = listOf(
        template("starting-strength", "Starting Strength", "Starting Strength", Level.BEGINNER, 3),
        template("ppl", "Push / Pull / Legs", "Empuje / Tirón / Pierna", Level.INTERMEDIATE, 6),
        template("upper-lower", "Upper / Lower split", "Torso / Pierna", Level.INTERMEDIATE, 4),
    )

    private fun template(id: String, en: String, es: String, level: Level, trainingDays: Int) = RoutineTemplate(
        id = id,
        version = 1,
        name = LocalizedText(en = en, es = es),
        description = LocalizedText(en = "", es = ""),
        credit = "Haltera",
        level = level,
        days = List(trainingDays) { TemplateDay(LocalizedText("Day ${it + 1}", "Día ${it + 1}")) },
    )

    private companion object {
        val T = DayKind.TRAINING
        val R = DayKind.REST
        val SIX_DAY_CYCLE = listOf(T, T, T, T, T, T, R)
        val UPPER_LOWER_CYCLE = listOf(T, T, R, T, T, R, R)
        val FULL_BODY_CYCLE = listOf(T, T, T)
    }
}
