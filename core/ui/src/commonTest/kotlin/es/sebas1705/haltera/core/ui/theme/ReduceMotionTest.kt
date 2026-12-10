package es.sebas1705.haltera.core.ui.theme

import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class ReduceMotionTest {

    @Test
    fun animatorScaleZeroMeansReduceMotion() {
        assertTrue(isReduceMotion(0f))
    }

    @Test
    fun normalOrUnreadableScaleKeepsMotion() {
        assertFalse(isReduceMotion(1f))
        assertFalse(isReduceMotion(0.5f))
        assertFalse(isReduceMotion(null))
    }

    @Test
    fun reducedMotionSnaps() {
        assertEquals(snap<Float>(), motionSpec(true, tween(300)))
    }

    @Test
    fun normalMotionKeepsTheGivenSpec() {
        val spec = tween<Float>(300)
        assertEquals(spec, motionSpec(false, spec))
        assertNotEquals(snap<Float>(), motionSpec(false, spec))
    }
}
