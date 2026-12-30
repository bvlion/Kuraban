package net.ambitious.android.kuraban.core.domain.usecase

import javax.inject.Inject
import kotlinx.coroutines.flow.first
import net.ambitious.android.kuraban.core.domain.model.ShareStatus
import net.ambitious.android.kuraban.core.domain.model.StockStatus
import net.ambitious.android.kuraban.core.domain.repository.ItemRepository

class SetStockStatusUseCase @Inject constructor(
  private val itemRepository: ItemRepository,
) {
  /**
   * 指定した商品のストックの有無を書き換える。「なし」から「あり」に切り替えたら、共有のチェックを外す。
   *
   * 「あり」の状態ではなく切り替えを条件にして、もともと「あり」の商品のチェックは残す。
   * 将来「あり」の商品も共有できるようにすると、「あり」のままチェックが付くため。
   */
  suspend operator fun invoke(itemId: String, status: StockStatus) {
    val previousStatus = itemRepository.allItems.first().find { it.id == itemId }?.stockStatus
    itemRepository.setStockStatus(itemId, status)
    if (previousStatus == StockStatus.OUT_OF_STOCK && status == StockStatus.IN_STOCK) {
      itemRepository.setShareStatus(itemId, ShareStatus.NOT_SHARED)
    }
  }
}
