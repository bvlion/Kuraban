package net.ambitious.android.kuraban.core.domain.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.model.StockStatus

class FakeItemRepository(initialItems: List<Item> = emptyList()) : ItemRepository {
  private val items = MutableStateFlow(initialItems)

  override fun observeAllItems(): Flow<List<Item>> = items

  override suspend fun setStockStatus(itemId: String, status: StockStatus) {
    items.update { currentItems ->
      currentItems.map { item -> if (item.id == itemId) item.copy(stockStatus = status) else item }
    }
  }
}
