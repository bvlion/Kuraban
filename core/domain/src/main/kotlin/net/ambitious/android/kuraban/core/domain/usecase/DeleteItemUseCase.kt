package net.ambitious.android.kuraban.core.domain.usecase

import javax.inject.Inject
import net.ambitious.android.kuraban.core.domain.repository.ItemRepository

class DeleteItemUseCase @Inject constructor(
  private val itemRepository: ItemRepository,
) {
  suspend operator fun invoke(itemId: String) {
    itemRepository.deleteItem(itemId)
  }
}
