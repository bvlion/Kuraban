package net.ambitious.android.kuraban.core.domain.usecase

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.repository.FakeItemRepository
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ObserveItemsUseCaseTest {
  private val inStock = Item(id = "1", name = "牛乳", purchasePlace = "スーパー", isInStock = true)
  private val outOfStock = Item(id = "2", name = "電池", purchasePlace = "ホームセンター", isInStock = false)

  private val repository = FakeItemRepository(listOf(inStock, outOfStock))
  private val observeItems = ObserveItemsUseCase(repository)

  @Test
  fun returnsAllItemsInRepositoryOrderWhenNotFiltered() = runTest {
    assertEquals(listOf(inStock, outOfStock), observeItems(outOfStockOnly = false).first())
  }

  @Test
  fun returnsOnlyOutOfStockItemsWhenFiltered() = runTest {
    assertEquals(listOf(outOfStock), observeItems(outOfStockOnly = true).first())
  }

  @Test
  fun emitsAgainWhenStockChanges() = runTest {
    val emissions = mutableListOf<List<Item>>()
    backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
      observeItems(outOfStockOnly = true).toList(emissions)
    }

    repository.setItemStock(outOfStock.id, isInStock = true)

    assertEquals(listOf(listOf(outOfStock), emptyList()), emissions)
  }
}
