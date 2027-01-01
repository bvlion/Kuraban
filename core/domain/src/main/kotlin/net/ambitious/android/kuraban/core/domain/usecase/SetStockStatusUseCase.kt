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
   *
   * チェックを外すときは、ストックの有無とまとめて1回で保存する。片方だけが保存された状態を残さないため。
   */
  suspend operator fun invoke(itemId: String, status: StockStatus) {
    val previousStatus = itemRepository.allItems.first().find { it.id == itemId }?.stockStatus
    if (previousStatus == StockStatus.OUT_OF_STOCK && status == StockStatus.IN_STOCK) {
      itemRepository.setStockAndShareStatus(itemId, status, ShareStatus.NOT_SHARED)
    } else {
      itemRepository.setStockStatus(itemId, status)
    }
  }
}
