package com.nendo.argosy.ui.screens.home.games

import com.nendo.argosy.data.model.localAndRecentJumpLabel
import com.nendo.argosy.data.model.localAndRecentOrder
import com.nendo.argosy.data.model.titleJumpLabel
import com.nendo.argosy.domain.model.GamesLayoutConfig
import com.nendo.argosy.domain.model.GamesLayoutCount
import com.nendo.argosy.domain.model.GamesLayoutDensity
import com.nendo.argosy.domain.model.GamesLayoutMode
import com.nendo.argosy.domain.model.HomeScrollAxis
import com.nendo.argosy.ui.common.GameListDetails
import com.nendo.argosy.ui.gamesview.GamesViewCount
import com.nendo.argosy.ui.gamesview.GamesViewDensity
import com.nendo.argosy.ui.gamesview.GamesViewDetails
import com.nendo.argosy.ui.gamesview.GamesViewGame
import com.nendo.argosy.ui.gamesview.GamesViewLayout
import com.nendo.argosy.ui.gamesview.GamesViewScroll
import com.nendo.argosy.ui.gamesview.GamesViewSettings
import com.nendo.argosy.ui.gamesview.gamesViewAdjacentJumpLabel
import com.nendo.argosy.ui.gamesview.gamesViewCounted
import com.nendo.argosy.ui.screens.home.HomeGameUi
import com.nendo.argosy.ui.screens.home.HomeGameUiSortProps
import com.nendo.argosy.ui.screens.home.HomeRowItem

/**
 * The games one Home door shows on the Games layout: the door's games in Local and Recent order, or
 * from A to Z when [byTitle], cut to the count. [total] is how many the door held before the cut.
 */
data class HomeGamesSet(
    val items: List<HomeRowItem.Game> = emptyList(),
    val total: Int = 0,
    val byTitle: Boolean = false
)

private val HOME_GAMES_ORDER: Comparator<HomeRowItem.Game> =
    compareBy(localAndRecentOrder(HomeGameUiSortProps)) { it.game }

/**
 * Builds the set from a door's [rowItems]. Titles and the View All tile are left out, and games
 * that tie keep the order the door gave them.
 */
fun homeGamesSet(
    rowItems: List<HomeRowItem>,
    count: GamesLayoutCount,
    byTitle: Boolean = false
): HomeGamesSet {
    val games = rowItems.filterIsInstance<HomeRowItem.Game>()
    val ordered = if (byTitle) HomeTitleOrder.sorted(games) else games.sortedWith(HOME_GAMES_ORDER)
    return HomeGamesSet(
        items = gamesViewCounted(ordered, count.toGamesViewCount()),
        total = games.size,
        byTitle = byTitle
    )
}

fun homeGamesJumpLabel(game: HomeGameUi, byTitle: Boolean = false): String =
    if (byTitle) titleJumpLabel(game.sortTitle) else localAndRecentJumpLabel(game, HomeGameUiSortProps)

fun homeGamesJumpLabels(set: HomeGamesSet): List<String> =
    set.items.map { homeGamesJumpLabel(it.game, set.byTitle) }.distinct()

/**
 * The index of the first game of the group [label] names, or -1.
 */
fun homeGamesJumpIndex(set: HomeGamesSet, label: String): Int =
    set.items.indexOfFirst { homeGamesJumpLabel(it.game, set.byTitle) == label }

/**
 * The label [delta] groups from [current]. An A to Z set wraps at both ends, as the Library does.
 */
fun homeGamesAdjacentLabel(set: HomeGamesSet, current: String, delta: Int): String? {
    val labels = homeGamesJumpLabels(set)
    val index = labels.indexOf(current)
    return if (set.byTitle && index >= 0) {
        labels[(index + delta).mod(labels.size)]
    } else {
        gamesViewAdjacentJumpLabel(labels, current, delta)
    }
}

fun GamesLayoutCount.toGamesViewCount(): GamesViewCount = when (this) {
    GamesLayoutCount.FIVE -> GamesViewCount.FIVE
    GamesLayoutCount.TEN -> GamesViewCount.TEN
    GamesLayoutCount.TWENTY -> GamesViewCount.TWENTY
    GamesLayoutCount.THIRTY -> GamesViewCount.THIRTY
    GamesLayoutCount.FORTY -> GamesViewCount.FORTY
    GamesLayoutCount.ALL -> GamesViewCount.ALL
}

private fun GamesViewCount.toGamesLayoutCount(): GamesLayoutCount = when (this) {
    GamesViewCount.FIVE -> GamesLayoutCount.FIVE
    GamesViewCount.TEN -> GamesLayoutCount.TEN
    GamesViewCount.TWENTY -> GamesLayoutCount.TWENTY
    GamesViewCount.THIRTY -> GamesLayoutCount.THIRTY
    GamesViewCount.FORTY -> GamesLayoutCount.FORTY
    GamesViewCount.ALL -> GamesLayoutCount.ALL
}

fun GamesLayoutConfig.toGamesViewSettings(boxArt3d: Boolean): GamesViewSettings = GamesViewSettings(
    layout = when (mode) {
        GamesLayoutMode.GRID -> GamesViewLayout.GRID
        GamesLayoutMode.LIST -> GamesViewLayout.LIST
    },
    density = when (density) {
        GamesLayoutDensity.LARGE -> GamesViewDensity.LARGE
        GamesLayoutDensity.MEDIUM -> GamesViewDensity.MEDIUM
        GamesLayoutDensity.SMALL -> GamesViewDensity.SMALL
    },
    showTitles = showTitles,
    showPane = showPane,
    boxArt3d = boxArt3d,
    scroll = when (scrollAxis) {
        HomeScrollAxis.VERTICAL -> GamesViewScroll.VERTICAL
        HomeScrollAxis.HORIZONTAL -> GamesViewScroll.HORIZONTAL
    },
    count = count.toGamesViewCount()
)

fun GamesViewSettings.toGamesLayoutConfig(): GamesLayoutConfig = GamesLayoutConfig(
    mode = when (layout) {
        GamesViewLayout.GRID -> GamesLayoutMode.GRID
        GamesViewLayout.LIST -> GamesLayoutMode.LIST
    },
    density = when (density) {
        GamesViewDensity.LARGE -> GamesLayoutDensity.LARGE
        GamesViewDensity.MEDIUM -> GamesLayoutDensity.MEDIUM
        GamesViewDensity.SMALL -> GamesLayoutDensity.SMALL
    },
    scrollAxis = when (scroll) {
        GamesViewScroll.VERTICAL -> HomeScrollAxis.VERTICAL
        GamesViewScroll.HORIZONTAL -> HomeScrollAxis.HORIZONTAL
    },
    count = count.toGamesLayoutCount(),
    showTitles = showTitles,
    showPane = showPane
)

fun HomeGameUi.toGamesViewGame(): GamesViewGame = GamesViewGame(
    id = id,
    title = title,
    platformId = platformId,
    platformSlug = platformSlug,
    platformName = platformDisplayName,
    coverPath = coverPath,
    boxSpinePath = boxSpinePath,
    box3dPath = box3dPath,
    gradientColors = gradientColors,
    isFavorite = isFavorite,
    isDownloaded = isDownloaded,
    playableWithoutFile = playableWithoutFile,
    isRommGame = isRommGame,
    needsInstall = needsInstall,
    details = GameListDetails(
        releaseYear = releaseYear,
        genre = genre?.split(",")?.firstOrNull()?.trim()?.takeIf { it.isNotEmpty() },
        rating = rating,
        userRating = userRating,
        userDifficulty = userDifficulty,
        achievementCount = achievementCount,
        earnedAchievementCount = earnedAchievementCount,
        playTimeMinutes = playTimeMinutes,
        timeToBeatMainSec = timeToBeatMainSec,
        igdbId = igdbId,
        lastPlayedEpochMilli = lastPlayedAt
    )
)

fun HomeGameUi.toGamesViewDetails(): GamesViewDetails = GamesViewDetails(
    gameId = id,
    description = description,
    developer = developer,
    players = players,
    playCount = playCount
)
