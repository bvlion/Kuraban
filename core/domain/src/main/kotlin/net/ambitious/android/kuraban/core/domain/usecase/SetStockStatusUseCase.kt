package net.ambitious.android.kuraban.core.domain.usecase

import javax.inject.Inject
import kotlinx.coroutines.flow.first
import net.ambitious.android.kuraban.core.domain.model.ShareStatus
import net.ambitious.android.kuraban.core.domain.model.StockStatus
import net.ambitious.android.kuraban.core.domain.repository.ItemRepository

class SetStockStatusUseCase @Inject constructor(
  private val itemRepository: ItemRepository,
) {
  suspend operator fun invoke(itemId: String, status: StockStatus) {
    val previousStatus = itemRepository.allItems.first().find { it.id == itemId }?.stockStatus
    // 状態ではなく切り替えで外す。「あり」の商品も共有できるようにしたとき、付けたチェックを残すため
    if (previousStatus == StockStatus.OUT_OF_STOCK && status == StockStatus.IN_STOCK) {
      itemRepository.setStockAndShareStatus(itemId, status, ShareStatus.NOT_SHARED)
    } else {
      itemRepository.setStockStatus(itemId, status)
    }
  }
}
