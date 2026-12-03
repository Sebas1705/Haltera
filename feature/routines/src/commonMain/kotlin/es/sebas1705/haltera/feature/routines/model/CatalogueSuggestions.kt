package es.sebas1705.haltera.feature.routines.model

import es.sebas1705.haltera.data.models.Routine
import es.sebas1705.haltera.data.models.RoutineTemplate

/** How many catalogue routines the routines tab suggests below the user's own. */
internal const val SUGGESTION_COUNT = 3

/**
 * The catalogue routines to suggest below the user's own: the first [count] of the catalogue that the user does
 * not have yet (no routine of theirs has the same name in [language]), the gentlest levels first. The catalogue
 * order breaks ties, so the suggestions are stable between visits.
 */
internal fun suggestTemplates(
    templates: List<RoutineTemplate>,
    mine: List<Routine>,
    language: String,
    count: Int = SUGGESTION_COUNT,
): List<RoutineTemplate> {
    val owned = mine.map { it.name.trim().lowercase() }.toSet()
    return templates
        .filterNot { it.name.get(language).trim().lowercase() in owned }
        .sortedBy { it.level.ordinal }
        .take(count)
}
