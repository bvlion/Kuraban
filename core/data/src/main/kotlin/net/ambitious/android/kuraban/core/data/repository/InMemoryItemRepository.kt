package net.ambitious.android.kuraban.core.data.repository

import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.model.ShareStatus
import net.ambitious.android.kuraban.core.domain.model.StockStatus
import net.ambitious.android.kuraban.core.domain.repository.ItemRepository

/** 保存先ができるまでの仮実装。 */
@Singleton
internal class InMemoryItemRepository @Inject constructor() : ItemRepository {
  private val items = MutableStateFlow(SAMPLE_ITEMS)

  override val allItems: Flow<List<Item>> = items.asStateFlow()

  override suspend fun addItem(name: String, purchasePlace: String?, stockStatus: StockStatus) {
    val addedItem = Item(
      id = UUID.randomUUID().toString(),
      name = name,
      purchasePlace = purchasePlace,
      stockStatus = stockStatus,
    )
    items.update { currentItems -> currentItems + addedItem }
  }

  override suspend fun updateItem(itemId: String, name: String, purchasePlace: String?) {
    changeItem(itemId) { item -> item.copy(name = name, purchasePlace = purchasePlace) }
  }

  override suspend fun setStockStatus(itemId: String, status: StockStatus) {
    changeItem(itemId) { item -> item.copy(stockStatus = status) }
  }

  override suspend fun setShareStatus(itemId: String, status: ShareStatus) {
    changeItem(itemId) { item -> item.copy(shareStatus = status) }
  }

  override suspend fun setStockAndShareStatus(
    itemId: String,
    stockStatus: StockStatus,
    shareStatus: ShareStatus,
  ) {
    changeItem(itemId) { item -> item.copy(stockStatus = stockStatus, shareStatus = shareStatus) }
  }

  override suspend fun deleteItem(itemId: String) {
    items.update { currentItems -> currentItems.filterNot { it.id == itemId } }
  }

  private fun changeItem(itemId: String, change: (Item) -> Item) {
    items.update { currentItems ->
      currentItems.map { item -> if (item.id == itemId) change(item) else item }
    }
  }
}
