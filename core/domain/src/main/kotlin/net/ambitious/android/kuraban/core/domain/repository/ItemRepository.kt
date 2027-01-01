package net.ambitious.android.kuraban.core.domain.repository

import kotlinx.coroutines.flow.Flow
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.model.ShareStatus
import net.ambitious.android.kuraban.core.domain.model.StockStatus

interface ItemRepository {
  /** 絞り込まずに全商品を流す。内容が変わるたびに最新の一覧を流し直す。 */
  val allItems: Flow<List<Item>>

  /** 商品を一覧の末尾に追加する。id は実装が割り当てる。 */
  suspend fun addItem(name: String, purchasePlace: String?, stockStatus: StockStatus)

  /** 指定した商品の商品名と購入場所を書き換える。該当する商品がなければ何もしない。 */
  suspend fun updateItem(itemId: String, name: String, purchasePlace: String?)

  /** 指定した商品のストックの有無を書き換える。該当する商品がなければ何もしない。 */
  suspend fun setStockStatus(itemId: String, status: StockStatus)

  /** 指定した商品の共有のチェックを書き換える。該当する商品がなければ何もしない。 */
  suspend fun setShareStatus(itemId: String, status: ShareStatus)

  /**
   * 指定した商品のストックの有無と共有のチェックを、まとめて1回で書き換える。該当する商品がなければ何もしない。
   * 片方だけが書き換わった状態を、残すことも [allItems] に流すこともしない。
   */
  suspend fun setStockAndShareStatus(
    itemId: String,
    stockStatus: StockStatus,
    shareStatus: ShareStatus,
  )

  /** 指定した商品を削除する。該当する商品がなければ何もしない。 */
  suspend fun deleteItem(itemId: String)
}
