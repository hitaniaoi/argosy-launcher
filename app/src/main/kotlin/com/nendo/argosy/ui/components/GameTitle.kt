package com.nendo.argosy.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints

private val KEEP_TOGETHER_PHRASES = listOf(
    "Dragon Quest",
    "Final Fantasy",
    "Super Mario",
    "Legend of Zelda",
    "Mega Man",
    "Sonic the Hedgehog",
    "Street Fighter",
    "Mortal Kombat",
    "Resident Evil",
    "Metal Gear",
    "Kingdom Hearts",
    "Castlevania"
)

private fun preprocessTitle(text: String): String {
    var result = text
    for (phrase in KEEP_TOGETHER_PHRASES) {
        result = result.replace(phrase, phrase.replace(" ", "\u00A0"))
    }
    return result
}

private fun buildEndWeightedLines(text: String): List<String> {
    val processed = preprocessTitle(text)
    val words = processed.split(" ")
    if (words.size <= 1) return listOf(text)

    var bestSplit = 1
    var bestDiff = Int.MAX_VALUE

    for (splitAt in 1 until words.size) {
        val firstLen = words.subList(0, splitAt).sumOf { it.length } + splitAt - 1
        val lastLen = words.subList(splitAt, words.size).sumOf { it.length } + (words.size - splitAt - 1)

        if (lastLen >= firstLen) {
            val diff = lastLen - firstLen
            if (diff < bestDiff) {
                bestDiff = diff
                bestSplit = splitAt
            }
        }
    }

    val firstPart = words.subList(0, bestSplit).joinToString(" ")
    val lastPart = words.subList(bestSplit, words.size).joinToString(" ")

    return listOf(firstPart, lastPart)
}

private enum class TitleSizeMode {
    NORMAL,
    REDUCED,
    WRAPPED
}

@Composable
fun GameTitle(
    title: String,
    modifier: Modifier = Modifier,
    titleStyle: TextStyle = MaterialTheme.typography.titleMedium,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    entryScale: Float = 0.75f,
    maxLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Ellipsis,
    textAlign: TextAlign? = null,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    titleId: String? = null,
    titleIdColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
    adaptiveSize: Boolean = false,
    reducedScale: Float = 0.85f,
    wrapSeries: Boolean = false,
    wrapMaxLines: Int? = null
) {
    val parsed = remember(title) { parseGameTitle(title) }

    val entryStyle = titleStyle.copy(
        fontSize = titleStyle.fontSize * entryScale,
        fontWeight = FontWeight.Normal
    )

    val titleIdStyle = MaterialTheme.typography.labelSmall.copy(
        fontWeight = FontWeight.Light,
        lineHeight = MaterialTheme.typography.labelSmall.fontSize * TITLE_ID_LINE_HEIGHT_RATIO
    )

    if (parsed.seriesName != null) {
        AdaptiveSeriesTitle(
            seriesName = parsed.seriesName,
            gameName = parsed.gameName,
            modifier = modifier,
            titleStyle = titleStyle,
            entryStyle = entryStyle,
            titleColor = titleColor,
            maxLines = maxLines,
            overflow = overflow,
            textAlign = textAlign,
            horizontalAlignment = horizontalAlignment,
            titleId = titleId,
            titleIdStyle = titleIdStyle,
            titleIdColor = titleIdColor,
            adaptiveSize = adaptiveSize,
            reducedScale = reducedScale,
            wrapSeries = wrapSeries
        )
    } else {
        if (adaptiveSize) {
            AdaptiveSizeTitle(
                text = parsed.gameName,
                modifier = modifier,
                titleStyle = titleStyle,
                titleColor = titleColor,
                reducedScale = reducedScale,
                overflow = overflow,
                textAlign = textAlign,
                horizontalAlignment = horizontalAlignment,
                titleId = titleId,
                titleIdStyle = titleIdStyle,
                titleIdColor = titleIdColor,
                wrapMaxLines = wrapMaxLines
            )
        } else if (titleId != null) {
            TitleIdBelow(
                titleId = titleId,
                titleIdStyle = titleIdStyle,
                titleIdColor = titleIdColor,
                modifier = modifier
            ) {
                Text(
                    text = parsed.gameName,
                    style = titleStyle,
                    color = titleColor,
                    maxLines = maxLines,
                    overflow = overflow,
                    textAlign = textAlign
                )
            }
        } else {
            Text(
                text = parsed.gameName,
                style = titleStyle,
                color = titleColor,
                maxLines = maxLines,
                overflow = overflow,
                textAlign = textAlign,
                modifier = modifier
            )
        }
    }
}

/**
 * Puts the title id on its own line under the title, hard right.
 *
 * Beside the title it competed for the same row, and since the id is never abbreviated the title
 * was the side that lost - a package name could truncate a game's name to a few characters. Its
 * line is tightened so dropping below costs a fraction of a line rather than a whole one.
 */
@Composable
private fun TitleIdBelow(
    titleId: String,
    titleIdStyle: TextStyle,
    titleIdColor: Color,
    modifier: Modifier = Modifier,
    title: @Composable () -> Unit
) {
    Column(modifier = modifier.fillMaxWidth()) {
        title()
        Text(
            text = titleId,
            style = titleIdStyle,
            color = titleIdColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.align(Alignment.End)
        )
    }
}

private const val TITLE_ID_LINE_HEIGHT_RATIO = 1.1f

@Composable
private fun AdaptiveSizeTitle(
    text: String,
    modifier: Modifier,
    titleStyle: TextStyle,
    titleColor: Color,
    reducedScale: Float,
    overflow: TextOverflow,
    textAlign: TextAlign?,
    horizontalAlignment: Alignment.Horizontal,
    titleId: String?,
    titleIdStyle: TextStyle,
    titleIdColor: Color,
    wrapMaxLines: Int?
) {
    val textMeasurer = rememberTextMeasurer()
    val reducedStyle = remember(titleStyle, reducedScale) {
        titleStyle.copy(fontSize = titleStyle.fontSize * reducedScale)
    }
    val wrappedLines = remember(text) { buildEndWeightedLines(text) }

    BoxWithConstraints(modifier = modifier) {
        val maxWidthPx = constraints.maxWidth

        val sizeMode = remember(text, titleStyle, reducedStyle, maxWidthPx) {
            titleSizeMode(textMeasurer, text, titleStyle, reducedStyle, maxWidthPx)
        }

        when (sizeMode) {
            TitleSizeMode.NORMAL -> {
                TitleWithOptionalId(
                    text = text,
                    style = titleStyle,
                    color = titleColor,
                    textAlign = textAlign,
                    titleId = titleId,
                    titleIdStyle = titleIdStyle,
                    titleIdColor = titleIdColor
                )
            }
            TitleSizeMode.REDUCED -> {
                TitleWithOptionalId(
                    text = text,
                    style = reducedStyle,
                    color = titleColor,
                    textAlign = textAlign,
                    titleId = titleId,
                    titleIdStyle = titleIdStyle,
                    titleIdColor = titleIdColor
                )
            }
            TitleSizeMode.WRAPPED -> {
                val linesFit = remember(wrappedLines, reducedStyle, maxWidthPx) {
                    wrappedLines.none { overflowsOneLine(textMeasurer, it, reducedStyle, maxWidthPx) }
                }
                val wrapped: @Composable () -> Unit = if (wrapMaxLines == null || linesFit) {
                    {
                        WrappedTitleLines(
                            wrappedLines, reducedStyle, titleColor, overflow, textAlign, horizontalAlignment
                        )
                    }
                } else {
                    {
                        Text(
                            text = text,
                            style = reducedStyle,
                            color = titleColor,
                            maxLines = wrapMaxLines,
                            overflow = overflow,
                            textAlign = textAlign
                        )
                    }
                }
                if (titleId != null) {
                    TitleIdBelow(
                        titleId = titleId,
                        titleIdStyle = titleIdStyle,
                        titleIdColor = titleIdColor,
                        title = wrapped
                    )
                } else {
                    wrapped()
                }
            }
        }
    }
}

@Composable
private fun WrappedTitleLines(
    lines: List<String>,
    style: TextStyle,
    color: Color,
    overflow: TextOverflow,
    textAlign: TextAlign?,
    horizontalAlignment: Alignment.Horizontal
) {
    Column(horizontalAlignment = horizontalAlignment) {
        lines.forEach { line ->
            Text(
                text = line,
                style = style,
                color = color,
                maxLines = 1,
                overflow = overflow,
                textAlign = textAlign
            )
        }
    }
}

private fun titleSizeMode(
    textMeasurer: androidx.compose.ui.text.TextMeasurer,
    text: String,
    fullStyle: TextStyle,
    reducedStyle: TextStyle,
    maxWidthPx: Int
): TitleSizeMode = when {
    !overflowsOneLine(textMeasurer, text, fullStyle, maxWidthPx) -> TitleSizeMode.NORMAL
    !overflowsOneLine(textMeasurer, text, reducedStyle, maxWidthPx) -> TitleSizeMode.REDUCED
    else -> TitleSizeMode.WRAPPED
}

private fun overflowsOneLine(
    textMeasurer: androidx.compose.ui.text.TextMeasurer,
    text: String,
    style: TextStyle,
    maxWidthPx: Int
): Boolean = textMeasurer.measure(
    text = text,
    style = style,
    maxLines = 1,
    overflow = TextOverflow.Ellipsis,
    constraints = Constraints(maxWidth = maxWidthPx)
).hasVisualOverflow

@Composable
private fun TitleWithOptionalId(
    text: String,
    style: TextStyle,
    color: Color,
    textAlign: TextAlign?,
    titleId: String?,
    titleIdStyle: TextStyle,
    titleIdColor: Color
) {
    if (titleId != null) {
        TitleIdBelow(
            titleId = titleId,
            titleIdStyle = titleIdStyle,
            titleIdColor = titleIdColor
        ) {
            Text(
                text = text,
                style = style,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = textAlign
            )
        }
    } else {
        Text(
            text = text,
            style = style,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = textAlign
        )
    }
}

@Composable
private fun AdaptiveSeriesTitle(
    seriesName: String,
    gameName: String,
    modifier: Modifier,
    titleStyle: TextStyle,
    entryStyle: TextStyle,
    titleColor: Color,
    maxLines: Int,
    overflow: TextOverflow,
    textAlign: TextAlign?,
    horizontalAlignment: Alignment.Horizontal,
    titleId: String?,
    titleIdStyle: TextStyle,
    titleIdColor: Color,
    adaptiveSize: Boolean,
    reducedScale: Float,
    wrapSeries: Boolean
) {
    val textMeasurer = rememberTextMeasurer()
    val reducedTitleStyle = remember(titleStyle, reducedScale) {
        titleStyle.copy(fontSize = titleStyle.fontSize * reducedScale)
    }
    val reducedEntryStyle = remember(entryStyle, reducedScale) {
        entryStyle.copy(fontSize = entryStyle.fontSize * reducedScale)
    }

    if (!adaptiveSize) {
        SeriesTitleContent(
            seriesName = seriesName,
            gameName = gameName,
            modifier = modifier,
            titleStyle = titleStyle,
            entryStyle = entryStyle,
            titleColor = titleColor,
            maxLines = maxLines,
            overflow = overflow,
            textAlign = textAlign,
            horizontalAlignment = horizontalAlignment,
            titleId = titleId,
            titleIdStyle = titleIdStyle,
            titleIdColor = titleIdColor
        )
    } else {
        BoxWithConstraints(modifier = modifier) {
            val maxWidthPx = constraints.maxWidth

            val sizeMode = remember(seriesName, titleStyle, reducedTitleStyle, maxWidthPx) {
                titleSizeMode(textMeasurer, seriesName, titleStyle, reducedTitleStyle, maxWidthPx)
            }
            val needsReduction = sizeMode != TitleSizeMode.NORMAL

            val effectiveTitleStyle = if (needsReduction) reducedTitleStyle else titleStyle
            val effectiveEntryStyle = if (needsReduction) reducedEntryStyle else entryStyle

            if (wrapSeries && sizeMode == TitleSizeMode.WRAPPED && titleId == null) {
                val wrappedLines = remember(seriesName) { buildEndWeightedLines(seriesName) }
                Column(horizontalAlignment = horizontalAlignment) {
                    WrappedTitleLines(
                        wrappedLines, effectiveTitleStyle, titleColor, overflow, textAlign, horizontalAlignment
                    )
                    Text(
                        text = gameName,
                        style = effectiveEntryStyle,
                        color = titleColor.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = overflow,
                        textAlign = textAlign
                    )
                }
                return@BoxWithConstraints
            }

            SeriesTitleContent(
                seriesName = seriesName,
                gameName = gameName,
                modifier = Modifier,
                titleStyle = effectiveTitleStyle,
                entryStyle = effectiveEntryStyle,
                titleColor = titleColor,
                maxLines = maxLines,
                overflow = overflow,
                textAlign = textAlign,
                horizontalAlignment = horizontalAlignment,
                titleId = titleId,
                titleIdStyle = titleIdStyle,
                titleIdColor = titleIdColor
            )
        }
    }
}

@Composable
private fun SeriesTitleContent(
    seriesName: String,
    gameName: String,
    modifier: Modifier,
    titleStyle: TextStyle,
    entryStyle: TextStyle,
    titleColor: Color,
    maxLines: Int,
    overflow: TextOverflow,
    textAlign: TextAlign?,
    horizontalAlignment: Alignment.Horizontal,
    titleId: String?,
    titleIdStyle: TextStyle,
    titleIdColor: Color
) {
    var seriesLines by remember(seriesName, titleStyle) { mutableIntStateOf(1) }
    val lines: @Composable () -> Unit = {
        Text(
            text = seriesName,
            style = titleStyle,
            color = titleColor,
            maxLines = maxLines,
            overflow = overflow,
            textAlign = textAlign,
            onTextLayout = { seriesLines = it.lineCount }
        )
        Text(
            text = gameName,
            style = entryStyle,
            color = titleColor.copy(alpha = 0.8f),
            maxLines = titleEntryLines(maxLines, seriesLines),
            overflow = overflow,
            textAlign = textAlign
        )
    }
    if (titleId != null) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = horizontalAlignment
            ) {
                lines()
            }
            Text(
                text = titleId,
                style = titleIdStyle,
                color = titleIdColor
            )
        }
    } else {
        Column(
            modifier = modifier,
            horizontalAlignment = horizontalAlignment
        ) {
            lines()
        }
    }
}

internal fun titleEntryLines(maxLines: Int, seriesLines: Int): Int =
    (maxLines + 1 - seriesLines).coerceAtLeast(1)
