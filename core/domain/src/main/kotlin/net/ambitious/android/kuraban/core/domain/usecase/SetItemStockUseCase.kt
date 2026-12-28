package net.ambitious.android.kuraban.core.domain.usecase

import javax.inject.Inject
import net.ambitious.android.kuraban.core.domain.repository.ItemRepository

class SetItemStockUseCase @Inject constructor(
    private val itemRepository: ItemRepository,
) {
    suspend operator fun invoke(itemId: String, isInStock: Boolean) {
        itemRepository.setItemStock(itemId, isInStock)
    }
}
