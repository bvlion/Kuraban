package net.ambitious.android.kuraban.core.domain.usecase

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.model.StockStatus
import net.ambitious.android.kuraban.core.domain.repository.FakeItemRepository
import org.junit.Assert.assertEquals
import org.junit.Test

class SetItemStockStatusUseCaseTest {
  private val inStockItem =
    Item(id = "1", name = "牛乳", purchasePlace = "スーパー", stockStatus = StockStatus.IN_STOCK)
  private val outOfStockItem =
    Item(id = "2", name = "電池", purchasePlace = "ホームセンター", stockStatus = StockStatus.OUT_OF_STOCK)

  private val repository = FakeItemRepository(listOf(inStockItem, outOfStockItem))
  private val setItemStockStatus = SetItemStockStatusUseCase(repository)

  @Test
  fun changesOnlyTheTargetItemToOutOfStock() = runTest {
    setItemStockStatus(inStockItem.id, StockStatus.OUT_OF_STOCK)

    assertEquals(
      listOf(inStockItem.copy(stockStatus = StockStatus.OUT_OF_STOCK), outOfStockItem),
      repository.observeAllItems().first(),
    )
  }

  @Test
  fun changesOnlyTheTargetItemToInStock() = runTest {
    setItemStockStatus(outOfStockItem.id, StockStatus.IN_STOCK)

    assertEquals(
      listOf(inStockItem, outOfStockItem.copy(stockStatus = StockStatus.IN_STOCK)),
      repository.observeAllItems().first(),
    )
  }
}
