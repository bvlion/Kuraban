package net.ambitious.android.kuraban.core.domain.usecase

import javax.inject.Inject
import net.ambitious.android.kuraban.core.domain.model.isValidItemName
import net.ambitious.android.kuraban.core.domain.model.normalizeItemName
import net.ambitious.android.kuraban.core.domain.model.normalizePurchasePlace
import net.ambitious.android.kuraban.core.domain.repository.ItemRepository

class UpdateItemUseCase @Inject constructor(
  private val itemRepository: ItemRepository,
) {
  suspend operator fun invoke(itemId: String, name: String, purchasePlace: String) {
    require(isValidItemName(name)) { "商品名は必須" }
    itemRepository.updateItem(
      itemId = itemId,
      name = normalizeItemName(name),
      purchasePlace = normalizePurchasePlace(purchasePlace),
    )
  }
}
