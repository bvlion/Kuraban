package net.ambitious.android.kuraban.core.domain.usecase

import javax.inject.Inject
import net.ambitious.android.kuraban.core.domain.model.StockStatus
import net.ambitious.android.kuraban.core.domain.model.isValidItemName
import net.ambitious.android.kuraban.core.domain.repository.ItemRepository

class AddItemUseCase @Inject constructor(
  private val itemRepository: ItemRepository,
) {
  /**
   * 入力された内容の商品を追加する。前後の空白は取り除く。
   *
   * @param name 商品名。[isValidItemName] を満たす必要がある。
   * @param purchasePlace 購入場所。空白だけなら、決めていないものとして扱う。
   */
  suspend operator fun invoke(name: String, purchasePlace: String, stockStatus: StockStatus) {
    require(isValidItemName(name)) { "商品名は必須" }
    itemRepository.addItem(
      name = name.trim(),
      purchasePlace = purchasePlace.trim().ifEmpty { null },
      stockStatus = stockStatus,
    )
  }
}
