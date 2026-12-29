package net.ambitious.android.kuraban.core.domain.usecase

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.model.StockFilter
import net.ambitious.android.kuraban.core.domain.model.StockStatus
import net.ambitious.android.kuraban.core.domain.repository.ItemRepository

class ObserveFilteredItemsUseCase @Inject constructor(
  private val itemRepository: ItemRepository,
) {
  /** [filter] に合う商品を流す。内容が変わるたびに流し直す。並び順はRepositoryのまま。 */
  operator fun invoke(filter: StockFilter): Flow<List<Item>> =
    itemRepository.observeAllItems().map { allItems ->
      when (filter) {
        StockFilter.ALL -> allItems
        StockFilter.OUT_OF_STOCK_ONLY -> allItems.filter { it.stockStatus == StockStatus.OUT_OF_STOCK }
      }
    }
}
