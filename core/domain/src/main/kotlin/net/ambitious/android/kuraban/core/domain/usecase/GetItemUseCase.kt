package net.ambitious.android.kuraban.core.domain.usecase

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.repository.ItemRepository

class GetItemUseCase @Inject constructor(
  private val itemRepository: ItemRepository,
) {
  operator fun invoke(itemId: String): Flow<Item?> =
    itemRepository.allItems.map { allItems -> allItems.find { it.id == itemId } }
}
