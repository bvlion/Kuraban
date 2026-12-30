package net.ambitious.android.kuraban.core.domain.usecase

import javax.inject.Inject
import net.ambitious.android.kuraban.core.domain.model.ShareStatus
import net.ambitious.android.kuraban.core.domain.repository.ItemRepository

class SetShareStatusUseCase @Inject constructor(
  private val itemRepository: ItemRepository,
) {
  suspend operator fun invoke(itemId: String, status: ShareStatus) {
    itemRepository.setShareStatus(itemId, status)
  }
}
