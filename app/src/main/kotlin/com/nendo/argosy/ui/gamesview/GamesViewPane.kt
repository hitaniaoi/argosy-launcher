package com.nendo.argosy.ui.gamesview

import android.text.format.Formatter
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.nendo.argosy.R
import com.nendo.argosy.domain.model.SaveListState
import com.nendo.argosy.ui.common.LocalRunningGames
import com.nendo.argosy.ui.common.rememberResolvedCoverPath
import com.nendo.argosy.ui.components.GameTitle
import com.nendo.argosy.ui.components.gamelist.GameCoverImage
import com.nendo.argosy.ui.screens.home.GameDownloadIndicator
import com.nendo.argosy.ui.theme.Dimens
import com.nendo.argosy.ui.theme.LocalArgosyTheme
import com.nendo.argosy.ui.theme.LocalArgosyType
import com.nendo.argosy.ui.theme.LocalBoxArtStyle
import com.nendo.argosy.ui.theme.Motion
import com.nendo.argosy.ui.theme.generated.ComponentDefaults
import com.nendo.argosy.ui.theme.motionDuration
import com.nendo.argosy.ui.theme.reducedMotion
import com.nendo.argosy.ui.util.scrollEdgeFade
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest

private const val MINUTES_PER_HOUR = 60
private const val PERCENT = 100
private const val PANE_SCROLL_FRACTION = 0.5f

/**
 * What a screen adds to the info pane: [media] held at the top, and [scrollSteps], a sign per step,
 * that scroll the text under it. The pane scrolls only on a screen that passes this.
 */
@Immutable
class GamesViewPaneExtras(
    val scrollSteps: Flow<Int>,
    val media: (@Composable (Long) -> Unit)? = null
)

internal data class PaneFact(val label: String, val value: String, val progress: Float? = null)

@Composable
internal fun GamesViewPane(
    game: GamesViewGame,
    details: GamesViewDetails?,
    isList: Boolean,
    downloadIndicator: GameDownloadIndicator,
    modifier: Modifier = Modifier,
    showCover: Boolean = false,
    extras: GamesViewPaneExtras? = null
) {
    val swapMs = motionDuration(ComponentDefaults.GamesView.paneSwapMs)
    AnimatedContent(
        targetState = game,
        contentKey = { it.id },
        transitionSpec = {
            ContentTransform(
                targetContentEnter = fadeIn(tween(swapMs)),
                initialContentExit = fadeOut(tween(Motion.durationFast))
            )
        },
        label = "games-view-pane",
        modifier = modifier.clipToBounds()
    ) { shown ->
        val body: @Composable () -> Unit = {
            PaneBody(
                game = shown,
                details = details?.takeIf { it.gameId == shown.id },
                isList = isList,
                downloadIndicator = if (shown.id == game.id) downloadIndicator else GameDownloadIndicator.NONE,
                showCover = showCover,
                descriptionMaxLines = if (extras == null) {
                    ComponentDefaults.GamesView.paneDescriptionMaxLines
                } else {
                    Int.MAX_VALUE
                }
            )
        }
        if (extras == null) {
            Column(modifier = Modifier.fillMaxSize()) { body() }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                extras.media?.invoke(shown.id)
                PaneScroller(extras.scrollSteps.takeIf { shown.id == game.id }, body)
            }
        }
    }
}

@Composable
private fun PaneScroller(steps: Flow<Int>?, content: @Composable () -> Unit) {
    val scroll = rememberScrollState()
    val reduced by rememberUpdatedState(reducedMotion())
    LaunchedEffect(steps) {
        steps?.collectLatest { direction ->
            val step = scroll.viewportSize * PANE_SCROLL_FRACTION * direction
            if (reduced) scroll.scrollBy(step) else scroll.animateScrollBy(step)
        }
    }
    Column(modifier = Modifier.fillMaxSize().scrollEdgeFade(scroll).verticalScroll(scroll)) { content() }
}

@Composable
private fun PaneBody(
    game: GamesViewGame,
    details: GamesViewDetails?,
    isList: Boolean,
    downloadIndicator: GameDownloadIndicator,
    showCover: Boolean,
    descriptionMaxLines: Int
) {
    val theme = LocalArgosyTheme.current
    val type = LocalArgosyType.current
    val tokens = ComponentDefaults.GamesView
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.spacedBy(tokens.paneCoverGapDp.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                if (!isList) {
                    Text(
                        text = gamesViewMetaLine(game),
                        style = type.fact,
                        color = theme.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(Dimens.spacingXs))
                }
                GameTitle(
                    title = game.title,
                    titleStyle = type.hero,
                    titleColor = theme.textPrimary,
                    maxLines = 2,
                    adaptiveSize = true
                )
            }
            if (showCover) PaneCover(game)
        }
        Spacer(modifier = Modifier.height(Dimens.spacingSm))
        PaneRatings(game)
        Spacer(modifier = Modifier.height(Dimens.spacingSm))
        PaneStates(game, details, downloadIndicator)
        val description = details?.description?.takeIf { it.isNotBlank() }
        if (description != null) {
            Spacer(modifier = Modifier.height(tokens.paneBlockGapDp.dp))
            Text(
                text = description,
                style = type.body,
                color = theme.textSecondary,
                maxLines = descriptionMaxLines,
                overflow = TextOverflow.Ellipsis
            )
        }
        val facts = paneFacts(game, details)
        if (facts.isNotEmpty()) {
            Spacer(modifier = Modifier.height(tokens.paneBlockGapDp.dp))
            PaneFactRows(facts)
        }
    }
}

@Composable
private fun PaneCover(game: GamesViewGame) {
    val boxArt = LocalBoxArtStyle.current
    GameCoverImage(
        title = game.title,
        coverPath = rememberResolvedCoverPath(game.id, game.coverPath),
        contentScale = ContentScale.Crop,
        onLoadFailed = null,
        modifier = Modifier
            .width(ComponentDefaults.GamesView.paneCoverWidthDp.dp)
            .aspectRatio(boxArt.aspectRatio)
            .clip(RoundedCornerShape(boxArt.cornerRadiusDp))
    )
}

@Composable
private fun PaneRatings(game: GamesViewGame) {
    val details = game.details
    Row(
        horizontalArrangement = Arrangement.spacedBy(Dimens.spacingMd),
        verticalAlignment = Alignment.CenterVertically
    ) {
        details.rating?.let { rating ->
            PaneMark(
                icon = Icons.Default.Star,
                text = stringResource(R.string.gamesview_pane_rating_value, rating.toInt()),
                description = stringResource(R.string.gamesview_pane_cd_rating)
            )
        }
        if (details.userRating > 0) {
            PaneMark(
                icon = Icons.Default.Person,
                text = stringResource(R.string.gamesview_pane_user_rating_value, details.userRating),
                description = stringResource(R.string.gamesview_pane_cd_user_rating)
            )
        }
        if (details.achievementCount > 0) {
            PaneMark(
                icon = Icons.Default.EmojiEvents,
                text = stringResource(
                    R.string.gamesview_pane_achievements_value,
                    details.earnedAchievementCount,
                    details.achievementCount
                ),
                description = stringResource(R.string.gamesview_pane_label_achievements)
            )
        }
        if (game.isFavorite) {
            PaneMark(
                icon = Icons.Default.Favorite,
                text = stringResource(R.string.gamesview_pane_favorite),
                description = null
            )
        }
    }
}

@Composable
private fun PaneStates(game: GamesViewGame, details: GamesViewDetails?, downloadIndicator: GameDownloadIndicator) {
    val theme = LocalArgosyTheme.current
    val context = LocalContext.current
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.spacingXs)) {
        if (LocalRunningGames.current.isRunning(game.id)) {
            PaneMark(
                icon = Icons.Default.PlayArrow,
                text = stringResource(R.string.gamesview_pane_running),
                description = null,
                tint = theme.statusGood
            )
        }
        when {
            downloadIndicator.isShown -> PaneMark(
                icon = Icons.Default.Download,
                text = stringResource(
                    R.string.gamesview_pane_downloading,
                    (downloadIndicator.progress * PERCENT).toInt()
                ),
                description = null
            )
            game.isDownloaded -> PaneMark(
                icon = Icons.Default.CheckCircle,
                text = listOfNotNull(
                    stringResource(R.string.gamesview_pane_downloaded),
                    details?.sizeBytes?.takeIf { it > 0 }?.let { Formatter.formatShortFileSize(context, it) }
                ).joinToString(stringResource(R.string.gamesview_fact_separator)),
                description = null
            )
            else -> PaneMark(
                icon = Icons.Default.Download,
                text = stringResource(R.string.gamesview_pane_not_downloaded),
                description = null
            )
        }
    }
}

@Composable
private fun PaneMark(icon: ImageVector, text: String, description: String?, tint: Color? = null) {
    val theme = LocalArgosyTheme.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.spacingXs)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = tint ?: theme.textSecondary,
            modifier = Modifier.size(Dimens.iconXs)
        )
        Text(
            text = text,
            style = LocalArgosyType.current.body,
            color = tint ?: theme.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun paneFacts(game: GamesViewGame, details: GamesViewDetails?): List<PaneFact> {
    val list = game.details
    val facts = mutableListOf<PaneFact>()
    if (list.playTimeMinutes > 0) {
        facts += PaneFact(stringResource(R.string.gamesview_pane_label_time_played), playTimeText(list.playTimeMinutes))
    }
    if (details != null && details.playCount > 0) {
        facts += PaneFact(stringResource(R.string.gamesview_pane_label_plays), details.playCount.toString())
    }
    list.lastPlayedEpochMilli?.let {
        facts += PaneFact(stringResource(R.string.gamesview_pane_label_last_played), relativeDay(it))
    }
    details?.saveState?.let {
        facts += PaneFact(stringResource(R.string.gamesview_pane_label_saves), stringResource(it.paneLabelRes()))
    }
    list.completion?.let {
        facts += PaneFact(
            stringResource(R.string.gamesview_pane_label_completion),
            stringResource(R.string.gamesview_pane_percent, it.percent),
            progress = it.percent / PERCENT.toFloat()
        )
    }
    if (list.achievementCount > 0) {
        facts += PaneFact(
            stringResource(R.string.gamesview_pane_label_achievements),
            stringResource(
                R.string.gamesview_pane_achievements_value,
                list.earnedAchievementCount,
                list.achievementCount
            ),
            progress = list.earnedAchievementCount / list.achievementCount.toFloat()
        )
    }
    details?.players?.takeIf { it.isNotBlank() }?.let {
        facts += PaneFact(stringResource(R.string.gamesview_pane_label_players), it)
    }
    details?.developer?.takeIf { it.isNotBlank() }?.let {
        facts += PaneFact(stringResource(R.string.gamesview_pane_label_developer), it)
    }
    return facts
}

@Composable
private fun playTimeText(minutes: Int): String =
    if (minutes >= MINUTES_PER_HOUR) {
        stringResource(
            R.string.gamesview_duration_hours_minutes,
            minutes / MINUTES_PER_HOUR,
            minutes % MINUTES_PER_HOUR
        )
    } else {
        stringResource(R.string.gamesview_duration_minutes, minutes)
    }

private fun SaveListState.paneLabelRes(): Int = when (this) {
    SaveListState.SYNCED -> R.string.gamesview_pane_save_synced
    SaveListState.LOCAL_AHEAD -> R.string.gamesview_pane_save_local_ahead
    SaveListState.SERVER_AHEAD -> R.string.gamesview_pane_save_server_ahead
    SaveListState.NEEDS_ATTENTION -> R.string.gamesview_pane_save_needs_attention
}

/**
 * The leading [facts] that fit the height left in the pane, each drawn whole.
 */
@Composable
private fun PaneFactRows(facts: List<PaneFact>) {
    Layout(content = { facts.forEach { fact -> PaneFactRow(fact) } }) { measurables, constraints ->
        val rowConstraints = constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity)
        val rows = measurables.map { it.measure(rowConstraints) }
        val shown = rows.take(paneRowsThatFit(rows.map { it.height }, constraints.maxHeight))
        layout(constraints.maxWidth, shown.sumOf { it.height }) {
            var top = 0
            shown.forEach { row ->
                row.placeRelative(0, top)
                top += row.height
            }
        }
    }
}

internal fun paneRowsThatFit(heights: List<Int>, room: Int): Int =
    heights.runningReduce(Int::plus).count { it <= room }

@Composable
private fun PaneFactRow(fact: PaneFact) {
    val theme = LocalArgosyTheme.current
    val type = LocalArgosyType.current
    val tokens = ComponentDefaults.GamesView
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimens.borderThin)
                .background(theme.hairlineLow)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = tokens.paneFactRowPaddingDp.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.spacingMd)
        ) {
            Text(
                text = fact.label,
                style = type.body,
                color = theme.textSecondary,
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )
            if (fact.progress != null) {
                val barShape = RoundedCornerShape(Dimens.radiusPill)
                Box(
                    modifier = Modifier
                        .width(tokens.paneBarWidthDp.dp)
                        .height(tokens.paneBarHeightDp.dp)
                        .background(theme.hairlineHigh, barShape)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fact.progress.coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .background(theme.accent, barShape)
                    )
                }
            }
            Text(
                text = fact.value,
                style = type.body,
                color = theme.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
