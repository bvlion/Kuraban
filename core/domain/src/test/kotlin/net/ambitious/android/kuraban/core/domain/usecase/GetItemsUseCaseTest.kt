package net.ambitious.android.kuraban.core.domain.usecase

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.model.StockFilter
import net.ambitious.android.kuraban.core.domain.model.StockStatus
import net.ambitious.android.kuraban.core.domain.repository.FakeItemRepository
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GetItemsUseCaseTest {
  private val inStockItem =
    Item(id = "1", name = "牛乳", purchasePlace = "スーパー", stockStatus = StockStatus.IN_STOCK)
  private val outOfStockItem =
    Item(id = "2", name = "電池", purchasePlace = "ホームセンター", stockStatus = StockStatus.OUT_OF_STOCK)

  private val repository = FakeItemRepository(listOf(inStockItem, outOfStockItem))
  private val getItems = GetItemsUseCase(repository)

  @Test
  fun allFilterEmitsEveryItemInRepositoryOrder() = runTest {
    assertEquals(
      listOf(inStockItem, outOfStockItem),
      getItems(StockFilter.ALL).first(),
    )
  }

  @Test
  fun outOfStockOnlyFilterEmitsOnlyOutOfStockItems() = runTest {
    assertEquals(
      listOf(outOfStockItem),
      getItems(StockFilter.OUT_OF_STOCK_ONLY).first(),
    )
  }

  @Test
  fun emitsAgainWhenStockStatusChanges() = runTest {
    val emittedLists = mutableListOf<List<Item>>()
    backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
      getItems(StockFilter.OUT_OF_STOCK_ONLY).toList(emittedLists)
    }

    repository.setStockStatus(outOfStockItem.id, StockStatus.IN_STOCK)

    assertEquals(listOf(listOf(outOfStockItem), emptyList()), emittedLists)
  }
}
