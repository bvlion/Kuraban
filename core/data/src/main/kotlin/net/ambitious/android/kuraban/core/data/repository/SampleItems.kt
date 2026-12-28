package net.ambitious.android.kuraban.core.data.repository

import net.ambitious.android.kuraban.core.domain.model.Item

internal val SampleItems = listOf(
    Item(id = "1", name = "牛乳", purchasePlace = "スーパー", isInStock = true),
    Item(id = "2", name = "トイレットペーパー", purchasePlace = "ドラッグストア", isInStock = false),
    Item(id = "3", name = "食器用洗剤", purchasePlace = "ドラッグストア", isInStock = true),
    Item(id = "4", name = "米", purchasePlace = "スーパー", isInStock = true),
    Item(id = "5", name = "単3電池", purchasePlace = "ホームセンター", isInStock = false),
    Item(id = "6", name = "コーヒー豆", purchasePlace = "専門店", isInStock = true),
)
