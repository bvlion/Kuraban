package net.ambitious.android.kuraban.core.domain.repository

import kotlinx.coroutines.flow.Flow
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.model.ShareStatus
import net.ambitious.android.kuraban.core.domain.model.StockStatus

/** id を指定する操作は、該当する商品がなければ何もしない。 */
interface ItemRepository {
  /** 内容が変わるたびに流し直す。 */
  val allItems: Flow<List<Item>>

  /** 一覧の末尾に追加する。id は実装が割り当てる。 */
  suspend fun addItem(name: String, purchasePlace: String?, stockStatus: StockStatus)

  suspend fun updateItem(itemId: String, name: String, purchasePlace: String?)

  suspend fun setStockStatus(itemId: String, status: StockStatus)

  suspend fun setShareStatus(itemId: String, status: ShareStatus)

  /** 片方だけが書き換わった状態は、保存も [allItems] に流すこともしない。 */
  suspend fun setStockAndShareStatus(
    itemId: String,
    stockStatus: StockStatus,
    shareStatus: ShareStatus,
  )

  suspend fun deleteItem(itemId: String)
}
