package com.nendo.argosy.ui.screens.home

import com.nendo.argosy.data.preferences.VideoWallpaperStyle
import com.nendo.argosy.domain.model.GamesLayoutConfig
import com.nendo.argosy.domain.model.HomeLayoutKind
import com.nendo.argosy.ui.components.GameVideoClip
import kotlinx.coroutines.delay

internal suspend fun scheduleHomeVideoPreview(
    state: HomeUiState,
    blocked: Boolean,
    suppressed: Boolean,
    reducedMotion: Boolean,
    alreadyPlayed: Boolean,
    clipFor: (HomeGameUi) -> GameVideoClip?,
    canStart: (Long) -> Boolean,
    deactivate: () -> Unit,
    start: (Long, GameVideoClip) -> Unit
) {
    deactivate()
    if (!state.videoWallpaperEnabled || !playsHomeVideo(state.layoutKind) ||
        blocked || suppressed || reducedMotion || alreadyPlayed
    ) return
    val game = state.focusedGame ?: return
    if (game.downloadIndicator.isActive) return
    val clip = clipFor(game) ?: return
    delay(state.videoWallpaperDelayMs)
    if (canStart(game.id)) start(game.id, clip)
}

internal fun homeVideoPreviewBlocked(
    overlayOpen: Boolean,
    menuOpen: Boolean,
    style: VideoWallpaperStyle
): Boolean = overlayOpen || (menuOpen && style == VideoWallpaperStyle.FULL_SCREEN)

/**
 * Whether the preview plays inside the grid's info pane, leaving the rest of Home as it is.
 */
internal val HomeUiState.videoInPane: Boolean
    get() = playsVideoInPane(layoutKind, gamesConfig)

internal fun playsVideoInPane(kind: HomeLayoutKind, grid: GamesLayoutConfig): Boolean =
    kind == HomeLayoutKind.AUTO_GRID && grid.showPane

internal fun playsHomeVideo(kind: HomeLayoutKind): Boolean = when (kind) {
    HomeLayoutKind.CAROUSEL, HomeLayoutKind.COLUMNS, HomeLayoutKind.AUTO_GRID -> true
    HomeLayoutKind.CUSTOM_GRID -> false
}
