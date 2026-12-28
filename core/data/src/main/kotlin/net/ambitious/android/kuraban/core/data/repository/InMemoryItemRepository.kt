package net.ambitious.android.kuraban.core.data.repository

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.repository.ItemRepository

/** メモリ上の仮実装。プロセスが終了すると初期データに戻る。 */
@Singleton
internal class InMemoryItemRepository @Inject constructor() : ItemRepository {
    private val items = MutableStateFlow(SampleItems)

    override fun observeItems(): Flow<List<Item>> = items.asStateFlow()

    override suspend fun setItemStock(itemId: String, isInStock: Boolean) {
        items.update { current ->
            current.map { if (it.id == itemId) it.copy(isInStock = isInStock) else it }
        }
    }
}
