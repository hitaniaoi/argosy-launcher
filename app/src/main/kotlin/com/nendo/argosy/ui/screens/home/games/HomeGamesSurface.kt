package com.nendo.argosy.ui.screens.home.games

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import com.nendo.argosy.R
import com.nendo.argosy.data.model.SortOption
import com.nendo.argosy.domain.model.HomeLayoutKind
import com.nendo.argosy.ui.common.groupedPluralResource
import com.nendo.argosy.ui.common.labelRes
import com.nendo.argosy.ui.components.materialColor
import com.nendo.argosy.ui.dualscreen.presentationTakesSlotsState
import com.nendo.argosy.ui.gamesview.GamesView
import com.nendo.argosy.ui.gamesview.GamesViewCallbacks
import com.nendo.argosy.ui.gamesview.GamesViewHeaderUi
import com.nendo.argosy.ui.gamesview.GamesViewItem
import com.nendo.argosy.data.model.GameButtonView
import com.nendo.argosy.ui.gamebuttons.gameButtonHints
import com.nendo.argosy.ui.gamesview.GamesViewPaneExtras
import com.nendo.argosy.ui.gamesview.GamesViewRows
import com.nendo.argosy.ui.gamesview.GamesViewSettingsPanel
import com.nendo.argosy.ui.gamesview.GamesViewState
import com.nendo.argosy.ui.screens.home.GameDownloadIndicator
import com.nendo.argosy.ui.screens.home.HomeRow
import com.nendo.argosy.ui.screens.home.HomeRowFallbackContent
import com.nendo.argosy.ui.screens.home.HomeUiState
import com.nendo.argosy.ui.screens.home.HomeViewModel
import com.nendo.argosy.ui.theme.SurfaceRole
import com.nendo.argosy.ui.theme.generated.ComponentDefaults

/**
 * What the screen around the grid settles for it: the room it leaves free, whether the art behind
 * it is dimmed, and whether its video is silent.
 */
internal data class HomeGamesFrame(
    val dimsArt: Boolean,
    val bottomInset: Dp,
    val statusWidth: Dp,
    val videoMuted: Boolean
)

@Composable
internal fun HomeGamesSurface(
    uiState: HomeUiState,
    viewModel: HomeViewModel,
    frame: HomeGamesFrame,
    downloadIndicatorFor: (Long) -> GameDownloadIndicator,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    val controller = viewModel.gamesLayout
    val set = uiState.gamesSet
    val items = remember(set) {
        set.items.mapIndexed { index, item -> GamesViewItem.Game(item.game.toGamesViewGame(), index) }
    }
    val jumpLabels = remember(set) { homeGamesJumpLabels(set) }
    val settings = remember(uiState.gamesConfig, uiState.boxArt3d) {
        uiState.gamesConfig.toGamesViewSettings(uiState.boxArt3d)
    }
    val focusedGame = uiState.focusedGame
    val currentOnConfirm by rememberUpdatedState(onConfirm)
    val currentIndicatorFor by rememberUpdatedState(downloadIndicatorFor)
    val callbacks = remember(viewModel) {
        GamesViewCallbacks(
            onGameClick = { index ->
                controller.navigator.focusGames()
                if (viewModel.focusForTap(index)) currentOnConfirm()
            },
            onGameLongClick = { index ->
                controller.navigator.focusGames()
                viewModel.handleItemLongPress(index)
            },
            onJumpLabelClick = controller::jumpTo,
            onSwitcherClick = controller::openRowSwitcher,
            onViewClick = {},
            onColumnsChange = controller::setLanes,
            onCoverLoadFailed = viewModel::repairCoverImage,
            onMasonryCells = controller::setMasonryCells,
            downloadIndicatorFor = { currentIndicatorFor(it) }
        )
    }
    val row = uiState.currentRow
    Box(modifier = modifier.fillMaxSize()) {
        if (frame.dimsArt) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        materialColor(SurfaceRole.CANVAS).copy(alpha = ComponentDefaults.GamesView.homeArtScrimAlpha)
                    )
            )
        }
        GamesView(
            state = GamesViewState(
                header = GamesViewHeaderUi(
                    title = row.shortLabelRes?.let { stringResource(it) } ?: uiState.shortLabelFor(row),
                    facts = headerFacts(set),
                    platformSlug = uiState.currentPlatform?.slug,
                    hasSwitcher = uiState.availableRows.size > 1,
                    hasViewButton = false,
                    factsBesideTitle = true
                ),
                items = items,
                jumpLabels = jumpLabels,
                currentJumpLabel = focusedGame?.let { homeGamesJumpLabel(it, set.byTitle) }.orEmpty(),
                focusedGameIndex = uiState.focusedGameIndex,
                focus = uiState.gamesFocus,
                settings = settings,
                details = focusedGame?.toGamesViewDetails(),
                isLoading = uiState.isPlatformRowLoading,
                showFocus = !uiState.appBarFocused,
                showPlatformBadge = row !is HomeRow.Platform && row != HomeRow.Steam && row != HomeRow.Android,
                scrollTrigger = row.hashCode(),
                coverOverrides = uiState.repairedCoverPaths,
                paneAllowed = !presentationTakesSlotsState(),
                rowHints = gameButtonHints(GameButtonView.HOME, focusedGame?.isFavorite == true)
            ),
            callbacks = callbacks,
            modifier = Modifier.padding(bottom = frame.bottomInset),
            topEndReserved = frame.statusWidth,
            paneExtras = GamesViewPaneExtras(
                scrollSteps = controller.paneScrollSteps,
                media = if (uiState.videoWallpaperEnabled) {
                    { gameId -> HomePaneVideo(gameId, uiState, viewModel, frame.videoMuted) }
                } else {
                    null
                }
            ),
            empty = { HomeRowFallbackContent(uiState, onSync = { viewModel.syncFromRomm() }) }
        )
    }
}

@Composable
internal fun HomeGamesPopupsHost(uiState: HomeUiState, viewModel: HomeViewModel) {
    val controller = viewModel.gamesLayout
    HomeRowSwitcher(controller.rowSwitcher, uiState, viewModel::selectRow)
    GamesViewSettingsPanel(
        controller = controller.settingsPanel,
        buttons = controller.buttonOverrides,
        title = stringResource(R.string.home_games_settings_title),
        settings = remember(uiState.gamesConfig, uiState.boxArt3d) {
            uiState.gamesConfig.toGamesViewSettings(uiState.boxArt3d)
        },
        offered = if (uiState.layoutKind == HomeLayoutKind.AUTO_GRID) GamesViewRows.HOME else GamesViewRows.BUTTONS_ONLY,
        onChange = controller::writeSettings,
        onDismiss = controller.settingsPanel::close
    )
}

@Composable
private fun headerFacts(set: HomeGamesSet): String {
    val shown = set.items.size
    val count = if (shown < set.total) {
        groupedPluralResource(R.plurals.home_games_header_count_of, set.total, shown, set.total)
    } else {
        groupedPluralResource(R.plurals.home_games_header_count, shown, shown)
    }
    val order = if (set.byTitle) SortOption.TITLE else SortOption.LOCAL_AND_RECENT
    return listOf(count, stringResource(order.labelRes))
        .joinToString(stringResource(R.string.gamesview_fact_separator))
}
