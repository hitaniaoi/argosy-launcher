package com.nendo.argosy.ui.screens.home.games

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.nendo.argosy.ui.common.rememberFileImageModel
import com.nendo.argosy.ui.components.GameVideoPlayer
import com.nendo.argosy.ui.screens.home.HomeRowItem
import com.nendo.argosy.ui.screens.home.HomeUiState
import com.nendo.argosy.ui.screens.home.HomeViewModel
import com.nendo.argosy.ui.theme.Dimens
import com.nendo.argosy.ui.theme.Motion
import com.nendo.argosy.ui.theme.motionSpec

private const val PANE_VIDEO_RATIO = 16f / 9f

/**
 * The top of the grid's info pane: the game's background art, and its clip once that is playing.
 */
@Composable
internal fun HomePaneVideo(gameId: Long, uiState: HomeUiState, viewModel: HomeViewModel, muted: Boolean) {
    val game = uiState.gamesSet.items.firstOrNull { it.game.id == gameId }?.game ?: return
    if (game.backgroundPath == null && viewModel.videoClipFor(game) == null) return
    val clip = uiState.videoPreviewClip?.takeIf { uiState.focusedGame?.id == gameId }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val videoAlpha by animateFloatAsState(
        targetValue = if (clip != null && uiState.isVideoPreviewActive) 1f else 0f,
        animationSpec = motionSpec(tween(Motion.durationMedium)),
        label = "pane-video"
    )
    Box(
        modifier = Modifier
            .padding(bottom = Dimens.spacingSm)
            .fillMaxWidth()
            .aspectRatio(PANE_VIDEO_RATIO)
            .clip(RoundedCornerShape(Dimens.radiusControl))
            .background(Color.Black)
    ) {
        AsyncImage(
            model = rememberFileImageModel(game.backgroundPath),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize().graphicsLayer { alpha = 1f - videoAlpha }
        )
        if (clip != null) {
            key(clip.key) {
                GameVideoPlayer(
                    clip = clip,
                    muted = muted,
                    onReady = {
                        viewModel.activateVideoPreview(
                            videoId = clip.key,
                            blocked = false,
                            isResumed = lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
                        )
                    },
                    onError = {
                        if (viewModel.uiState.value.videoPreviewId == clip.key) viewModel.cancelVideoPreviewLoading()
                    },
                    modifier = Modifier.graphicsLayer { alpha = videoAlpha },
                    showsWholeFrame = true
                )
            }
        }
    }
}
