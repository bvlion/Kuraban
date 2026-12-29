package net.ambitious.android.kuraban.core.domain.usecase

import javax.inject.Inject
import net.ambitious.android.kuraban.core.domain.model.isValidItemName
import net.ambitious.android.kuraban.core.domain.model.normalizeItemName
import net.ambitious.android.kuraban.core.domain.model.normalizePurchasePlace
import net.ambitious.android.kuraban.core.domain.repository.ItemRepository

class UpdateItemUseCase @Inject constructor(
  private val itemRepository: ItemRepository,
) {
  /**
   * 指定した商品を入力された内容に書き換える。ストックの有無は変えない。
   *
   * @param name 商品名。[isValidItemName] を満たす必要がある。[normalizeItemName] で整える。
   * @param purchasePlace 購入場所。[normalizePurchasePlace] で整える。
   */
  suspend operator fun invoke(itemId: String, name: String, purchasePlace: String) {
    require(isValidItemName(name)) { "商品名は必須" }
    itemRepository.updateItem(
      itemId = itemId,
      name = normalizeItemName(name),
      purchasePlace = normalizePurchasePlace(purchasePlace),
    )
  }
}
