package com.nendo.argosy.ui.screens.home.games

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.res.stringResource
import com.nendo.argosy.core.input.SoundType
import com.nendo.argosy.ui.components.FooterHints
import com.nendo.argosy.ui.components.SetSwitcherModal
import com.nendo.argosy.ui.input.CapturingInputHandler
import com.nendo.argosy.ui.input.InputResult
import com.nendo.argosy.ui.input.ModalInputEffect
import com.nendo.argosy.ui.screens.home.HomeRow
import com.nendo.argosy.ui.screens.home.HomeUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Focus of the list that picks which row Home shows. [focusIndex] is null while the list is closed.
 */
class HomeRowSwitcherController {
    private val _focusIndex = MutableStateFlow<Int?>(null)
    val focusIndex: StateFlow<Int?> = _focusIndex.asStateFlow()

    fun open(currentIndex: Int) {
        _focusIndex.value = currentIndex.coerceAtLeast(0)
    }

    fun close() {
        _focusIndex.value = null
    }

    fun move(delta: Int, rowCount: Int) {
        if (rowCount <= 0) return
        _focusIndex.update { current -> current?.let { (it + delta).mod(rowCount) } }
    }
}

@Composable
internal fun HomeRowSwitcher(
    controller: HomeRowSwitcherController,
    uiState: HomeUiState,
    onSelect: (HomeRow) -> Unit
) {
    val focusIndex by controller.focusIndex.collectAsState()
    val open = focusIndex != null
    val rows = uiState.availableRows
    val currentRows by rememberUpdatedState(rows)
    val currentOnSelect by rememberUpdatedState(onSelect)
    val select = remember(controller) {
        { index: Int ->
            controller.close()
            currentRows.getOrNull(index)?.let { currentOnSelect(it) }
            Unit
        }
    }
    val inputHandler = remember(controller) {
        object : CapturingInputHandler {
            override fun onUp(): InputResult {
                controller.move(-1, currentRows.size)
                return InputResult.HANDLED
            }

            override fun onDown(): InputResult {
                controller.move(1, currentRows.size)
                return InputResult.HANDLED
            }

            override fun onConfirm(): InputResult {
                controller.focusIndex.value?.let(select)
                return InputResult.HANDLED
            }

            override fun onBack(): InputResult {
                controller.close()
                return InputResult.handled(SoundType.CLOSE_MODAL)
            }
        }
    }
    ModalInputEffect(active = open, handler = inputHandler, onInputLost = controller::close)
    if (open) FooterHints(hints = emptyList())

    SetSwitcherModal(
        visible = open,
        labels = if (open) rows.map { uiState.switcherLabelFor(it) } else emptyList(),
        currentIndex = rows.indexOf(uiState.currentRow),
        focusIndex = focusIndex ?: -1,
        onSelect = select,
        onDismiss = controller::close
    )
}

@Composable
private fun HomeUiState.switcherLabelFor(row: HomeRow): String = row.shortLabelRes?.let { stringResource(it) }
    ?: when (row) {
        is HomeRow.Platform -> platforms.getOrNull(row.index)?.displayName
        is HomeRow.MediaLibrary -> mediaLibraries.getOrNull(row.index)?.name
        is HomeRow.PinnedRegular -> row.name
        is HomeRow.PinnedVirtual -> row.name
        else -> null
    }
    ?: shortLabelFor(row)
