package es.sebas1705.haltera.feature.routines.ui.screenshot

import es.sebas1705.haltera.data.models.Exercise
import es.sebas1705.haltera.data.models.ExerciseCategory
import es.sebas1705.haltera.data.models.ExerciseSource
import es.sebas1705.haltera.data.models.Level
import es.sebas1705.haltera.data.models.LocalizedSteps
import es.sebas1705.haltera.data.models.LocalizedText
import es.sebas1705.haltera.data.models.Muscle
import es.sebas1705.haltera.data.models.TrackingType
import es.sebas1705.haltera.domain.usecases.routinescore.Advice
import es.sebas1705.haltera.domain.usecases.routinescore.BalanceSide
import es.sebas1705.haltera.domain.usecases.routinescore.Criterion
import es.sebas1705.haltera.domain.usecases.routinescore.CriterionId
import es.sebas1705.haltera.domain.usecases.routinescore.Finding
import es.sebas1705.haltera.domain.usecases.routinescore.GroupFrequency
import es.sebas1705.haltera.domain.usecases.routinescore.GroupSets
import es.sebas1705.haltera.domain.usecases.routinescore.MuscleGroup
import es.sebas1705.haltera.domain.usecases.routinescore.Reference
import es.sebas1705.haltera.domain.usecases.routinescore.RepZone
import es.sebas1705.haltera.domain.usecases.routinescore.RoutineFocus
import es.sebas1705.haltera.domain.usecases.routinescore.RoutineScore
import es.sebas1705.haltera.domain.usecases.routinescore.SideRatio
import es.sebas1705.haltera.domain.usecases.routinescore.Verdict
import es.sebas1705.haltera.feature.routines.model.ExerciseIndex
import es.sebas1705.haltera.feature.routines.ui.analysis.RoutineAnalysisState

/** A scored 6-day push / pull / legs routine with a few findings and advice, in [language] ("en" or "es"). */
internal fun analysisState(language: String) = RoutineAnalysisState(
    loading = false,
    language = language,
    name = "Push / Pull / Legs",
    score = sampleScore(),
    index = sampleIndex(),
)

private fun sampleScore() = RoutineScore(
    total = 78,
    verdict = Verdict.GOOD,
    focus = RoutineFocus.HYPERTROPHY,
    criteria = listOf(volumeCriterion(), frequencyCriterion(), balanceCriterion(), repRangesCriterion()),
    weeklySets = WEEKLY_SPLIT.mapValues { it.value.sets },
    sessionsPerWeek = 6.0,
    weeklySplit = WEEKLY_SPLIT,
)

private val WEEKLY_SPLIT: Map<MuscleGroup, GroupSets> = mapOf(
    MuscleGroup.CHEST to GroupSets(MuscleGroup.CHEST, sets = 16.0, direct = 14.0, secondary = 2.0),
    MuscleGroup.BACK to GroupSets(MuscleGroup.BACK, sets = 18.0, direct = 18.0),
    MuscleGroup.SHOULDERS to GroupSets(MuscleGroup.SHOULDERS, sets = 14.0, direct = 10.0, secondary = 4.0),
    MuscleGroup.QUADS to GroupSets(MuscleGroup.QUADS, sets = 12.0, direct = 12.0),
    MuscleGroup.HAMSTRINGS to GroupSets(MuscleGroup.HAMSTRINGS, sets = 4.0, direct = 4.0),
    MuscleGroup.GLUTES to GroupSets(MuscleGroup.GLUTES, sets = 6.0, direct = 2.0, secondary = 4.0),
    MuscleGroup.BICEPS to GroupSets(MuscleGroup.BICEPS, sets = 10.0, direct = 8.0, secondary = 2.0),
    MuscleGroup.TRICEPS to GroupSets(MuscleGroup.TRICEPS, sets = 11.0, direct = 8.0, secondary = 3.0),
)

private fun volumeCriterion() = Criterion(
    id = CriterionId.VOLUME,
    score = 72,
    weight = 20,
    finding = Finding.Volume(
        low = listOf(WEEKLY_SPLIT.getValue(MuscleGroup.HAMSTRINGS)),
        high = emptyList(),
        inRange = 7,
        counted = 8,
    ),
    advice = listOf(
        Advice.AddSets(
            group = MuscleGroup.HAMSTRINGS,
            weeklySets = 4.0,
            addMin = 3,
            addMax = 6,
            exerciseIds = listOf("romanian-deadlift", "leg-curl"),
            day = "Legs",
        ),
    ),
    evidence = listOf(Reference.SCHOENFELD_2017_VOLUME, Reference.PELLAND_2024),
)

private fun frequencyCriterion() = Criterion(
    id = CriterionId.FREQUENCY,
    score = 90,
    weight = 15,
    finding = Finding.Frequency(low = listOf(GroupFrequency(MuscleGroup.HAMSTRINGS, 1.0, 4.0)), checked = 8),
    advice = listOf(Advice.SpreadAcrossDays(MuscleGroup.HAMSTRINGS, perWeek = 1.0, weeklySets = 4.0, day = "Pull A")),
    evidence = listOf(Reference.SCHOENFELD_2016_FREQUENCY),
)

private fun balanceCriterion() = Criterion(
    id = CriterionId.BALANCE,
    score = 64,
    weight = 10,
    finding = Finding.Balance(pushPull = SideRatio(30.0, 40.0), quadsPosterior = SideRatio(12.0, 10.0)),
    advice = listOf(
        Advice.Rebalance(BalanceSide.POSTERIOR, ratio = 1.2, exerciseIds = listOf("leg-curl"), day = "Legs")
    ),
    evidence = listOf(Reference.RALSTON_2017),
)

private fun repRangesCriterion() = Criterion(
    id = CriterionId.REP_RANGES,
    score = 100,
    weight = 10,
    finding = Finding.RepRanges(
        shares = mapOf(RepZone.HEAVY to 0.2, RepZone.MODERATE to 0.6, RepZone.LIGHT to 0.2),
        heavyCompound = true,
    ),
    advice = emptyList(),
    evidence = listOf(Reference.SCHOENFELD_2021_CONTINUUM),
)

private fun sampleIndex() = ExerciseIndex(
    listOf(
        exercise("romanian-deadlift", "Romanian deadlift", "Peso muerto rumano", Muscle.HAMSTRINGS),
        exercise("leg-curl", "Leg curl", "Curl femoral", Muscle.HAMSTRINGS),
    ).associateBy { it.id },
)

private fun exercise(id: String, en: String, es: String, muscle: Muscle) = Exercise(
    id = id,
    name = LocalizedText(en = en, es = es),
    category = ExerciseCategory.STRENGTH,
    level = Level.INTERMEDIATE,
    primaryMuscles = listOf(muscle),
    secondaryMuscles = emptyList(),
    instructions = LocalizedSteps.EMPTY,
    trackingType = TrackingType.WEIGHT_REPS,
    source = ExerciseSource.CATALOG,
)
