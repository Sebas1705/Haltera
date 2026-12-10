package es.sebas1705.haltera.domain.usecases.session

import es.sebas1705.haltera.data.models.SessionExercise
import es.sebas1705.haltera.data.models.SetKind
import es.sebas1705.haltera.data.models.SetLog
import kotlin.test.Test
import kotlin.test.assertEquals

class PreviousSetsTest {
    private var nextSet = 0

    private fun set(load: Long?, kind: SetKind = SetKind.WORKING, completed: Boolean = true) =
        SetLog("set-${nextSet++}", "e", 0, kind, 8, load, completed = completed)

    private fun last(vararg sets: SetLog) = SessionExercise(
        "last-e",
        "last",
        0,
        "bench.barbell",
        null,
        sets = sets.mapIndexed { i, s -> s.copy(position = i) },
    )

    private fun today(vararg kinds: SetKind) = kinds.map { set(null, it, completed = false) }

    private fun loads(rows: List<SetLog?>) = rows.map { it?.loadGrams }

    @Test
    fun noHistoryGivesAnEmptyColumn() {
        assertEquals(listOf(null, null), PreviousSets.align(today(SetKind.WORKING, SetKind.WORKING), null))
    }

    @Test
    fun rowsPairInOrder() {
        val previous = last(set(100_000), set(105_000), set(107_500))
        val rows = PreviousSets.align(today(SetKind.WORKING, SetKind.WORKING, SetKind.WORKING), previous)
        assertEquals(listOf(100_000L, 105_000L, 107_500L), loads(rows))
    }

    @Test
    fun warmUpsPairWithWarmUpsAndWorkWithWork() {
        val previous = last(set(40_000, SetKind.WARMUP), set(60_000, SetKind.WARMUP), set(100_000), set(100_000))
        val rows = PreviousSets.align(today(SetKind.WARMUP, SetKind.WORKING, SetKind.WORKING), previous)
        assertEquals(listOf(40_000L, 100_000L, 100_000L), loads(rows))
    }

    @Test
    fun dropAndFailureSetsCountAsWork() {
        val previous = last(set(100_000), set(100_000, SetKind.FAILURE), set(70_000, SetKind.DROP))
        val rows = PreviousSets.align(today(SetKind.WORKING, SetKind.WORKING, SetKind.DROP), previous)
        assertEquals(listOf(100_000L, 100_000L, 70_000L), loads(rows))
    }

    @Test
    fun setsLeftUndoneLastTimeAreSkipped() {
        val previous = last(set(100_000), set(200_000, completed = false), set(105_000))
        val rows = PreviousSets.align(today(SetKind.WORKING, SetKind.WORKING), previous)
        assertEquals(listOf(100_000L, 105_000L), loads(rows))
    }

    @Test
    fun extraRowsTodayHaveNoCounterpart() {
        val previous = last(set(100_000))
        val rows = PreviousSets.align(today(SetKind.WARMUP, SetKind.WORKING, SetKind.WORKING), previous)
        assertEquals(listOf(null, 100_000L, null), loads(rows))
    }

    @Test
    fun theOrderFollowsThePositionsNotTheList() {
        val previous = last(set(100_000), set(105_000)).let { e -> e.copy(sets = e.sets.reversed()) }
        assertEquals(
            listOf(100_000L, 105_000L),
            loads(PreviousSets.align(today(SetKind.WORKING, SetKind.WORKING), previous))
        )
    }
}
