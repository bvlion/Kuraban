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

  // 削除の後や並行して追加しても id が重ならないように、件数とは別に数える
  private val nextItemNumber = AtomicInteger(initialItems.size + 1)

  override val allItems: Flow<List<Item>> = items

  override suspend fun addItem(name: String, purchasePlace: String?, stockStatus: StockStatus) {
    // テストで追加後の一覧を組み立てられるように、id は最初の件数からの通し番号にする
    val addedItem = Item(
      id = "added-${nextItemNumber.getAndIncrement()}",
      name = name,
      purchasePlace = purchasePlace,
      stockStatus = stockStatus,
    )
    items.update { currentItems -> currentItems + addedItem }
  }

  override suspend fun updateItem(itemId: String, name: String, purchasePlace: String?) {
    items.update { currentItems ->
      currentItems.map { item ->
        if (item.id == itemId) item.copy(name = name, purchasePlace = purchasePlace) else item
      }
    }
  }

  override suspend fun setStockStatus(itemId: String, status: StockStatus) {
    items.update { currentItems ->
      currentItems.map { item -> if (item.id == itemId) item.copy(stockStatus = status) else item }
    }
  }

  override suspend fun setShareStatus(itemId: String, status: ShareStatus) {
    items.update { currentItems ->
      currentItems.map { item -> if (item.id == itemId) item.copy(shareStatus = status) else item }
    }
  }

  override suspend fun setStockAndShareStatus(
    itemId: String,
    stockStatus: StockStatus,
    shareStatus: ShareStatus,
  ) {
    items.update { currentItems ->
      currentItems.map { item ->
        if (item.id == itemId) {
          item.copy(stockStatus = stockStatus, shareStatus = shareStatus)
        } else {
          item
        }
      }
    }
  }

  override suspend fun deleteItem(itemId: String) {
    items.update { currentItems -> currentItems.filterNot { it.id == itemId } }
  }
}
