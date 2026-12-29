package net.ambitious.android.kuraban.core.domain.usecase

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.model.StockStatus
import net.ambitious.android.kuraban.core.domain.repository.FakeItemRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AddItemUseCaseTest {
  private val existingItem =
    Item(id = "1", name = "牛乳", purchasePlace = "スーパー", stockStatus = StockStatus.IN_STOCK)

  private val repository = FakeItemRepository(listOf(existingItem))
  private val addItem = AddItemUseCase(repository)

  @Test
  fun addsItemToTheEndWithoutSurroundingSpaces() = runTest {
    addItem(name = " 電池 ", purchasePlace = "　ホームセンター　", stockStatus = StockStatus.OUT_OF_STOCK)

    assertEquals(
      listOf(
        existingItem,
        Item(
          id = "added-2",
          name = "電池",
          purchasePlace = "ホームセンター",
          stockStatus = StockStatus.OUT_OF_STOCK,
        ),
      ),
      repository.allItems.first(),
    )
  }

  @Test
  fun blankPurchasePlaceMeansNotDecided() = runTest {
    addItem(name = "電池", purchasePlace = " ", stockStatus = StockStatus.IN_STOCK)

    assertEquals(null, repository.allItems.first().last().purchasePlace)
  }

  @Test
  fun rejectsBlankName() = runTest {
    val result = runCatching {
      addItem(name = "　", purchasePlace = "スーパー", stockStatus = StockStatus.IN_STOCK)
    }

    assertTrue(result.exceptionOrNull() is IllegalArgumentException)
    assertEquals(listOf(existingItem), repository.allItems.first())
  }
}
