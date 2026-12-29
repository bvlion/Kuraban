package net.ambitious.android.kuraban.core.data.repository

import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.model.StockStatus.IN_STOCK
import net.ambitious.android.kuraban.core.domain.model.StockStatus.OUT_OF_STOCK

internal val SAMPLE_ITEMS = listOf(
  Item(id = "1", name = "牛乳", purchasePlace = "スーパー", stockStatus = IN_STOCK),
  Item(id = "2", name = "トイレットペーパー", purchasePlace = "ドラッグストア", stockStatus = OUT_OF_STOCK),
  Item(id = "3", name = "食器用洗剤", purchasePlace = "ドラッグストア", stockStatus = IN_STOCK),
  Item(id = "4", name = "米", purchasePlace = "スーパー", stockStatus = IN_STOCK),
  Item(id = "5", name = "単3電池", purchasePlace = "ホームセンター", stockStatus = OUT_OF_STOCK),
  Item(id = "6", name = "コーヒー豆", purchasePlace = "専門店", stockStatus = IN_STOCK),
)
