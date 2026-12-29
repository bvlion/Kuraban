package net.ambitious.android.kuraban.core.domain.model

/** 商品をストックの有無で絞り込む条件。 */
enum class StockFilter {
  /** すべての商品 */
  ALL,

  /** ストックがない商品だけ */
  OUT_OF_STOCK_ONLY,
}
