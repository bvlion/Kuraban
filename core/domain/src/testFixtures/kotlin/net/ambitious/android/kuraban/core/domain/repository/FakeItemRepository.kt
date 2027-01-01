package net.ambitious.android.kuraban.core.domain.repository

import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.model.ShareStatus
import net.ambitious.android.kuraban.core.domain.model.StockStatus

class FakeItemRepository(initialItems: List<Item> = emptyList()) : ItemRepository {
  private val items = MutableStateFlow(initialItems)

  // 削除の後や並行した追加でも id が重ならないように、件数とは別に数える
  private val nextItemNumber = AtomicInteger(initialItems.size + 1)

  override val allItems: Flow<List<Item>> = items

  override suspend fun addItem(name: String, purchasePlace: String?, stockStatus: StockStatus) {
    val addedItem = Item(
      id = "added-${nextItemNumber.getAndIncrement()}",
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
