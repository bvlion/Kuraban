package net.ambitious.android.kuraban.core.domain.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import net.ambitious.android.kuraban.core.domain.model.Item

class FakeItemRepository(initialItems: List<Item> = emptyList()) : ItemRepository {
    private val items = MutableStateFlow(initialItems)

    override fun observeItems(): Flow<List<Item>> = items

    override suspend fun setItemStock(itemId: String, isInStock: Boolean) {
        items.update { current ->
            current.map { if (it.id == itemId) it.copy(isInStock = isInStock) else it }
        }
    }
}
