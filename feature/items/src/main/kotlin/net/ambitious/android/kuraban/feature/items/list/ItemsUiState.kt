package net.ambitious.android.kuraban.feature.items.list

import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.model.StockFilter

sealed interface ItemsUiState {
  data object Loading : ItemsUiState

  data class Success(
    val filteredItems: List<Item>,
    val selectedFilter: StockFilter,
  ) : ItemsUiState
}
