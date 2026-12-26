package com.nendo.argosy.ui.screens.home.games

import com.nendo.argosy.data.model.TITLE_SYMBOL_LABEL
import com.nendo.argosy.data.model.titleJumpLabel
import com.nendo.argosy.ui.screens.home.HomeGameUi
import com.nendo.argosy.ui.screens.home.HomeRowItem
import java.text.CollationKey
import java.text.Collator
import java.util.Locale

/**
 * Orders games from A to Z the way the Library does, with titles that start with no letter first.
 * Collation keys are kept between calls, because Home orders its row again on every state change.
 */
internal object HomeTitleOrder {
    private class TitleKey(val label: String, val labelKey: CollationKey, val titleKey: CollationKey)

    private val byTitle: Comparator<TitleKey> =
        compareBy<TitleKey> { it.label != TITLE_SYMBOL_LABEL }
            .thenBy { it.labelKey }
            .thenBy { it.label }
            .thenBy { it.titleKey }

    private val keys = HashMap<String, TitleKey>()
    private var locale: Locale? = null
    private var collator: Collator? = null

    @Synchronized
    fun sorted(items: List<HomeRowItem.Game>): List<HomeRowItem.Game> {
        val collator = currentCollator()
        return items
            .map { it to keyOf(it.game, collator) }
            .sortedWith(compareBy(byTitle) { it.second })
            .map { it.first }
    }

    private fun currentCollator(): Collator {
        val current = Locale.getDefault()
        collator?.takeIf { locale == current }?.let { return it }
        keys.clear()
        locale = current
        return Collator.getInstance(current)
            .apply { strength = Collator.SECONDARY }
            .also { collator = it }
    }

    private fun keyOf(game: HomeGameUi, collator: Collator): TitleKey = keys.getOrPut(game.sortTitle) {
        val label = titleJumpLabel(game.sortTitle)
        TitleKey(label, collator.getCollationKey(label), collator.getCollationKey(game.sortTitle))
    }
}
