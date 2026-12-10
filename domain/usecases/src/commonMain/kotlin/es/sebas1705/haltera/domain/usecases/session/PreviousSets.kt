package es.sebas1705.haltera.domain.usecases.session

import es.sebas1705.haltera.data.models.SessionExercise
import es.sebas1705.haltera.data.models.SetKind
import es.sebas1705.haltera.data.models.SetLog

/**
 * The "previous" column of the session's set table: for each row of today, the set done in the same place the
 * last time ([LastPerformance.latest]).
 *
 * Warm-ups pair with the warm-ups done last time and every other row (working, drop, to failure) with the other
 * completed sets, both in order. Sets left unticked last time say nothing and are skipped, so "set 2" means
 * the second set actually done. A row without a counterpart (more sets than last time) gets null.
 */
object PreviousSets {
    fun align(current: List<SetLog>, previous: SessionExercise?): List<SetLog?> {
        val done = previous?.sets.orEmpty().filter { it.completed }.sortedBy { it.position }
        val warmups = done.filter { it.kind == SetKind.WARMUP }
        val work = done.filter { it.kind != SetKind.WARMUP }
        var warmupIndex = 0
        var workIndex = 0
        return current.map { set ->
            if (set.kind == SetKind.WARMUP) warmups.getOrNull(warmupIndex++) else work.getOrNull(workIndex++)
        }
    }
}
