package es.sebas1705.haltera.feature.routines.model

import es.sebas1705.haltera.data.models.Routine
import es.sebas1705.haltera.data.models.RoutineTemplate

/** How many catalogue routines the routines tab suggests below the user's own. */
internal const val SUGGESTION_COUNT = 3

/**
 * The catalogue routines to suggest below the user's own: the first [count] of the catalogue that the user does
 * not have yet, the gentlest levels first. A template counts as owned when one of the user's routines has its name in
 * any language, because a copy keeps the name of the language it was made in and the user may switch language
 * later. The catalogue order breaks ties, so the suggestions are stable between visits.
 */
internal fun suggestTemplates(
    templates: List<RoutineTemplate>,
    mine: List<Routine>,
    count: Int = SUGGESTION_COUNT,
): List<RoutineTemplate> {
    val owned = mine.map { it.name.trim().lowercase() }.toSet()
    return templates
        .filterNot { template -> listOf(template.name.en, template.name.es).any { it.trim().lowercase() in owned } }
        .sortedBy { it.level.ordinal }
        .take(count)
}
