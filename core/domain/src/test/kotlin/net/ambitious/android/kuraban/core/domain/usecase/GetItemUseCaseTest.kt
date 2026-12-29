package net.ambitious.android.kuraban.core.domain.usecase

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.model.StockStatus
import net.ambitious.android.kuraban.core.domain.repository.FakeItemRepository
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GetItemUseCaseTest {
  private val milk =
    Item(id = "1", name = "牛乳", purchasePlace = "スーパー", stockStatus = StockStatus.IN_STOCK)
  private val battery =
    Item(id = "2", name = "電池", purchasePlace = "ホームセンター", stockStatus = StockStatus.OUT_OF_STOCK)

  private val repository = FakeItemRepository(listOf(milk, battery))
  private val getItem = GetItemUseCase(repository)

  @Test
  fun emitsTheItemWithTheId() = runTest {
    assertEquals(battery, getItem(battery.id).first())
  }

  @Test
  fun emitsNullWhenNoItemHasTheId() = runTest {
    assertEquals(null, getItem("unknown").first())
  }

  @Test
  fun emitsAgainWhenTheItemChanges() = runTest {
    val emittedItems = mutableListOf<Item?>()
    backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
      getItem(battery.id).toList(emittedItems)
    }

    repository.setStockStatus(battery.id, StockStatus.IN_STOCK)

    assertEquals(listOf(battery, battery.copy(stockStatus = StockStatus.IN_STOCK)), emittedItems)
  }
}
