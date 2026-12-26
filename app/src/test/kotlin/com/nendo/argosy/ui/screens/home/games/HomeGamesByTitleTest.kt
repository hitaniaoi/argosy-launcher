package com.nendo.argosy.ui.screens.home.games

import com.nendo.argosy.domain.model.GamesLayoutConfig
import com.nendo.argosy.domain.model.GamesLayoutCount
import com.nendo.argosy.domain.model.HomeLayoutKind
import com.nendo.argosy.ui.screens.home.HomeGameUi
import com.nendo.argosy.ui.screens.home.HomeRow
import com.nendo.argosy.ui.screens.home.HomeRowItem
import com.nendo.argosy.ui.screens.home.HomeUiState
import com.nendo.argosy.ui.screens.home.keepingFocusOn
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HomeGamesByTitleTest {

    private fun game(id: Long, title: String, installed: Boolean = false, lastPlayed: Long? = null) = HomeGameUi(
        id = id,
        title = title,
        sortTitle = title,
        platformId = 7,
        platformSlug = "snes",
        platformDisplayName = "SNES",
        platformShortName = "SNES",
        coverPath = null,
        backgroundPath = null,
        developer = null,
        releaseYear = null,
        genre = null,
        isFavorite = false,
        isDownloaded = installed,
        lastPlayedAt = lastPlayed
    )

    private val zelda = game(1, "Zelda", installed = true, lastPlayed = 90)
    private val metroid = game(2, "metroid", installed = true)
    private val mario = game(3, "Mario")
    private val actraiser = game(4, "ActRaiser")
    private val digits = game(5, "1942")

    private fun items(vararg games: HomeGameUi) = games.map { HomeRowItem.Game(it) }

    private val door = items(zelda, metroid, mario, actraiser, digits)

    private fun grid(count: GamesLayoutCount, row: HomeRow, focus: Int = 0) = HomeUiState(
        layoutKind = HomeLayoutKind.AUTO_GRID,
        currentRow = row,
        steamGames = door.map { it.game },
        recentGames = door.map { it.game },
        gamesConfig = GamesLayoutConfig(count = count),
        focusedGameIndex = focus
    )

    private fun HomeUiState.ids() = currentItems.map { (it as HomeRowItem.Game).game.id }

    @Test
    fun `a set by title runs from symbols to z whatever is installed or played`() {
        val set = homeGamesSet(door, GamesLayoutCount.ALL, byTitle = true)

        assertEquals(listOf(5L, 4L, 3L, 2L, 1L), set.items.map { it.game.id })
        assertEquals(listOf("#", "A", "M", "Z"), homeGamesJumpLabels(set))
        assertEquals(2, homeGamesJumpIndex(set, "M"))
    }

    @Test
    fun `letters step both ways and wrap at the ends`() {
        val set = homeGamesSet(door, GamesLayoutCount.ALL, byTitle = true)

        assertEquals("Z", homeGamesAdjacentLabel(set, "M", 1))
        assertEquals("A", homeGamesAdjacentLabel(set, "M", -1))
        assertEquals("#", homeGamesAdjacentLabel(set, "Z", 1))
        assertEquals("Z", homeGamesAdjacentLabel(set, "#", -1))
    }

    @Test
    fun `groups outside a set by title still stop at the ends`() {
        val set = homeGamesSet(door, GamesLayoutCount.ALL)

        assertNull(homeGamesAdjacentLabel(set, homeGamesJumpLabels(set).last(), 1))
    }

    @Test
    fun `only a platform row that shows every game runs by title`() {
        val byTitle = listOf(5L, 4L, 3L, 2L, 1L)

        assertEquals(byTitle, grid(GamesLayoutCount.ALL, HomeRow.Steam).ids())
        assertEquals(1L, grid(GamesLayoutCount.TWENTY, HomeRow.Steam).ids().first())
        assertEquals(1L, grid(GamesLayoutCount.ALL, HomeRow.Continue).ids().first())
    }

    @Test
    fun `a cursor on the first game stays at the top when earlier titles arrive`() {
        val leading = grid(GamesLayoutCount.ALL, HomeRow.Steam).copy(steamGames = listOf(metroid, zelda))
        val whole = leading.copy(steamGames = door.map { it.game })

        assertEquals(0, whole.keepingFocusOn(leading.reloadAnchorId).focusedGameIndex)
    }

    @Test
    fun `a cursor further in follows its game when earlier titles arrive`() {
        val leading = grid(GamesLayoutCount.ALL, HomeRow.Steam, focus = 1).copy(steamGames = listOf(metroid, zelda))
        val whole = leading.copy(steamGames = door.map { it.game })

        assertEquals(zelda.id, whole.keepingFocusOn(leading.reloadAnchorId).focusedGame?.id)
    }
}
