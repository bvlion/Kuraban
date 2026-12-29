package net.ambitious.android.kuraban.core.domain.usecase

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.model.StockStatus
import net.ambitious.android.kuraban.core.domain.repository.FakeItemRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateItemUseCaseTest {
  private val milk =
    Item(id = "1", name = "牛乳", purchasePlace = "スーパー", stockStatus = StockStatus.IN_STOCK)
  private val battery =
    Item(id = "2", name = "電池", purchasePlace = "ホームセンター", stockStatus = StockStatus.OUT_OF_STOCK)

  private val repository = FakeItemRepository(listOf(milk, battery))
  private val updateItem = UpdateItemUseCase(repository)

  @Test
  fun updatesOnlyTheTargetItemWithoutSurroundingSpaces() = runTest {
    updateItem(itemId = battery.id, name = " 単3電池 ", purchasePlace = "　ドラッグストア　")

    assertEquals(
      listOf(milk, battery.copy(name = "単3電池", purchasePlace = "ドラッグストア")),
      repository.allItems.first(),
    )
  }

  @Test
  fun blankPurchasePlaceMeansNotDecided() = runTest {
    updateItem(itemId = milk.id, name = "牛乳", purchasePlace = " ")

    assertEquals(listOf(milk.copy(purchasePlace = null), battery), repository.allItems.first())
  }

  @Test
  fun rejectsBlankName() = runTest {
    val result = runCatching {
      updateItem(itemId = milk.id, name = "　", purchasePlace = "スーパー")
    }

    assertTrue(result.exceptionOrNull() is IllegalArgumentException)
    assertEquals(listOf(milk, battery), repository.allItems.first())
  }

  @Test
  fun changesNothingWhenNoItemHasTheId() = runTest {
    updateItem(itemId = "unknown", name = "米", purchasePlace = "スーパー")

    assertEquals(listOf(milk, battery), repository.allItems.first())
  }
}
