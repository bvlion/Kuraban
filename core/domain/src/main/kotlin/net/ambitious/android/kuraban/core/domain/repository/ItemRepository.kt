package net.ambitious.android.kuraban.core.domain.repository

import kotlinx.coroutines.flow.Flow
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.model.StockStatus

interface ItemRepository {
  /** 絞り込まずに全商品を流す。内容が変わるたびに最新の一覧を流し直す。 */
  fun observeAllItems(): Flow<List<Item>>

  /** 指定した商品のストックの有無を書き換える。該当する商品がなければ何もしない。 */
  suspend fun setStockStatus(itemId: String, status: StockStatus)
}
