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
  /**
   * 入力された内容の商品を追加する。
   *
   * @param name 商品名。[isValidItemName] を満たす必要がある。[normalizeItemName] で整える。
   * @param purchasePlace 購入場所。[normalizePurchasePlace] で整える。
   */
  suspend operator fun invoke(name: String, purchasePlace: String, stockStatus: StockStatus) {
    require(isValidItemName(name)) { "商品名は必須" }
    itemRepository.addItem(
      name = normalizeItemName(name),
      purchasePlace = normalizePurchasePlace(purchasePlace),
      stockStatus = stockStatus,
    )
  }
}
