package net.ambitious.android.kuraban.core.domain.model

/**
 * 在庫管理の対象となる商品。数量は持たず、ストックの有無だけを扱う。
 *
 * @property purchasePlace 購入場所。決めていなければ null。
 */
data class Item(
  val id: String,
  val name: String,
  val purchasePlace: String?,
  val stockStatus: StockStatus,
)
