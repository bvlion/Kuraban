package net.ambitious.android.kuraban.core.domain.usecase

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.repository.ItemRepository

class ObserveItemsUseCase @Inject constructor(
    private val itemRepository: ItemRepository,
) {
    /** @param outOfStockOnly true ならストックなしの商品だけに絞り込む。 */
    operator fun invoke(outOfStockOnly: Boolean): Flow<List<Item>> =
        itemRepository.observeItems().map { items ->
            if (outOfStockOnly) items.filterNot { it.isInStock } else items
        }
}
