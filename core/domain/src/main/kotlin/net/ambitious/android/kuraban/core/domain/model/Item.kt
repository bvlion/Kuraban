package net.ambitious.android.kuraban.core.domain.model

data class Item(
  val id: String,
  val name: String,
  val purchasePlace: String?,
  val stockStatus: StockStatus,
  val shareStatus: ShareStatus = ShareStatus.NOT_SHARED,
)
