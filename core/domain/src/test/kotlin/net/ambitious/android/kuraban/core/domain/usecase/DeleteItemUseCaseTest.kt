package net.ambitious.android.kuraban.core.domain.usecase

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.model.StockStatus
import net.ambitious.android.kuraban.core.domain.repository.FakeItemRepository
import org.junit.Assert.assertEquals
import org.junit.Test

class DeleteItemUseCaseTest {
  private val milk =
    Item(id = "1", name = "牛乳", purchasePlace = "スーパー", stockStatus = StockStatus.IN_STOCK)
  private val battery =
    Item(id = "2", name = "電池", purchasePlace = "ホームセンター", stockStatus = StockStatus.OUT_OF_STOCK)

  private val repository = FakeItemRepository(listOf(milk, battery))
  private val deleteItem = DeleteItemUseCase(repository)

  @Test
  fun deletesOnlyTheTargetItem() = runTest {
    deleteItem(milk.id)

    assertEquals(listOf(battery), repository.allItems.first())
  }

  @Test
  fun changesNothingWhenNoItemHasTheId() = runTest {
    deleteItem("unknown")

    assertEquals(listOf(milk, battery), repository.allItems.first())
  }
}
