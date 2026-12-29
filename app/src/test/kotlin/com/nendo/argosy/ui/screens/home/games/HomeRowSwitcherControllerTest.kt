package com.nendo.argosy.ui.screens.home.games

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HomeRowSwitcherControllerTest {

    private val controller = HomeRowSwitcherController()

    @Test
    fun `opens on the current row and wraps at both ends`() {
        controller.open(2)
        assertEquals(2, controller.focusIndex.value)
        controller.move(1, 3)
        assertEquals(0, controller.focusIndex.value)
        controller.move(-1, 3)
        assertEquals(2, controller.focusIndex.value)
    }

    @Test
    fun `stays closed when moved after closing`() {
        controller.open(0)
        controller.close()
        controller.move(1, 3)
        assertNull(controller.focusIndex.value)
    }
}
