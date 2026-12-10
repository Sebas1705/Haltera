package es.sebas1705.haltera.navigation

import kotlin.test.Test
import kotlin.test.assertEquals

class ShellNavigationTest {

    @Test
    fun nestedScreensHaveNoTabChrome() {
        assertEquals(ShellNavigation.NONE, shellNavigation(onTabRoot = false, useRail = false))
        assertEquals(ShellNavigation.NONE, shellNavigation(onTabRoot = false, useRail = true))
    }

    @Test
    fun tabRootsUseBottomBarOrRail() {
        assertEquals(ShellNavigation.BOTTOM_BAR, shellNavigation(onTabRoot = true, useRail = false))
        assertEquals(ShellNavigation.RAIL, shellNavigation(onTabRoot = true, useRail = true))
    }
}
