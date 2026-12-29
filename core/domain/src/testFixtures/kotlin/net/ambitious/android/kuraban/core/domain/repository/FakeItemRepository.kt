package net.ambitious.android.kuraban.core.domain.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.model.StockStatus

class FakeItemRepository(initialItems: List<Item> = emptyList()) : ItemRepository {
  private val items = MutableStateFlow(initialItems)

  override val allItems: Flow<List<Item>> = items

  override suspend fun addItem(name: String, purchasePlace: String?, stockStatus: StockStatus) {
    items.update { currentItems ->
      // テストで追加後の一覧を組み立てられるように、id は何件目かで決める
      val addedItem = Item(
        id = "added-${currentItems.size + 1}",
        name = name,
        purchasePlace = purchasePlace,
        stockStatus = stockStatus,
      )
      currentItems + addedItem
    }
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
}
