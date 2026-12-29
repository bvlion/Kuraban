package net.ambitious.android.kuraban.feature.items.list

import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.model.StockFilter

sealed interface ItemsUiState {
  data object Loading : ItemsUiState

  /** @property filteredItems [selectedFilter] で絞り込んだ後の、画面に並べる商品。 */
  data class Success(
    val filteredItems: List<Item>,
    val selectedFilter: StockFilter,
  ) : ItemsUiState
}
