package net.ambitious.android.kuraban.core.domain.usecase

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.repository.ItemRepository

class GetItemUseCase @Inject constructor(
  private val itemRepository: ItemRepository,
) {
  /** [itemId] の商品を流す。該当する商品がなければ null。一覧が変わるたびに流し直す。 */
  operator fun invoke(itemId: String): Flow<Item?> =
    itemRepository.allItems.map { allItems -> allItems.find { it.id == itemId } }
}
