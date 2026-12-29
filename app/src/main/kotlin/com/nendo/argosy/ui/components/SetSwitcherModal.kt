package com.nendo.argosy.ui.components

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.nendo.argosy.R
import com.nendo.argosy.ui.primitives.OptionItem
import com.nendo.argosy.ui.util.scrollEdgeFade

@Composable
fun SetSwitcherModal(
    visible: Boolean,
    labels: List<String>,
    currentIndex: Int,
    focusIndex: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val listState = rememberLazyListState()
    FocusedScroll(listState = listState, focusedIndex = if (visible) focusIndex else -1)
    Modal(
        title = stringResource(R.string.library_switcher_title),
        visible = visible,
        onDismiss = onDismiss
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f, fill = false)
                .scrollEdgeFade(listState)
        ) {
            items(count = labels.size, key = { it }) { index ->
                OptionItem(
                    label = labels[index],
                    isFocused = focusIndex == index,
                    isSelected = currentIndex == index,
                    labelMaxLines = 1,
                    onClick = { onSelect(index) }
                )
            }
        }
    }
}
