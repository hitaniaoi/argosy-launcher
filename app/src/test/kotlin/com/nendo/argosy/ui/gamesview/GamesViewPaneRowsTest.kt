package com.nendo.argosy.ui.gamesview

import org.junit.Assert.assertEquals
import org.junit.Test

class GamesViewPaneRowsTest {

    @Test
    fun `a row that would be cut off is left out`() {
        val heights = listOf(40, 40, 40)

        assertEquals(3, paneRowsThatFit(heights, room = 120))
        assertEquals(2, paneRowsThatFit(heights, room = 119))
        assertEquals(0, paneRowsThatFit(heights, room = 39))
        assertEquals(0, paneRowsThatFit(emptyList(), room = 120))
    }
}
