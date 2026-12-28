package net.ambitious.android.kuraban.feature.items

import net.ambitious.android.kuraban.core.domain.model.Item

sealed interface ItemsUiState {
    data object Loading : ItemsUiState

    data class Success(
        val items: List<Item>,
        val outOfStockOnly: Boolean,
    ) : ItemsUiState
}
