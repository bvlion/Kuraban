package net.ambitious.android.kuraban.core.domain.usecase

import javax.inject.Inject
import net.ambitious.android.kuraban.core.domain.model.StockStatus
import net.ambitious.android.kuraban.core.domain.model.isValidItemName
import net.ambitious.android.kuraban.core.domain.model.normalizeItemName
import net.ambitious.android.kuraban.core.domain.model.normalizePurchasePlace
import net.ambitious.android.kuraban.core.domain.repository.ItemRepository

class AddItemUseCase @Inject constructor(
  private val itemRepository: ItemRepository,
) {
  suspend operator fun invoke(name: String, purchasePlace: String, stockStatus: StockStatus) {
    require(isValidItemName(name)) { "商品名は必須" }
    itemRepository.addItem(
      name = normalizeItemName(name),
      purchasePlace = normalizePurchasePlace(purchasePlace),
      stockStatus = stockStatus,
    )
  }
}
