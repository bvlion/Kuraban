package net.ambitious.android.kuraban.core.domain.usecase

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.model.ShareStatus
import net.ambitious.android.kuraban.core.domain.model.StockStatus
import net.ambitious.android.kuraban.core.domain.repository.FakeItemRepository
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SetStockStatusUseCaseTest {
  private val inStockItem =
    Item(id = "1", name = "牛乳", purchasePlace = "スーパー", stockStatus = StockStatus.IN_STOCK)
  private val outOfStockItem =
    Item(id = "2", name = "電池", purchasePlace = "ホームセンター", stockStatus = StockStatus.OUT_OF_STOCK)

  private val repository = FakeItemRepository(listOf(inStockItem, outOfStockItem))
  private val setStockStatus = SetStockStatusUseCase(repository)

  @Test
  fun setsOnlyTheTargetItemToOutOfStock() = runTest {
    setStockStatus(inStockItem.id, StockStatus.OUT_OF_STOCK)

    assertEquals(
      listOf(inStockItem.copy(stockStatus = StockStatus.OUT_OF_STOCK), outOfStockItem),
      repository.allItems.first(),
    )
  }

  @Test
  fun setsOnlyTheTargetItemToInStock() = runTest {
    setStockStatus(outOfStockItem.id, StockStatus.IN_STOCK)

    assertEquals(
      listOf(inStockItem, outOfStockItem.copy(stockStatus = StockStatus.IN_STOCK)),
      repository.allItems.first(),
    )
  }

  @Test
  fun settingOutOfStockItemToInStockSetsOnlyTheTargetItemToNotShared() = runTest {
    repository.setShareStatus(inStockItem.id, ShareStatus.SHARED)
    repository.setShareStatus(outOfStockItem.id, ShareStatus.SHARED)

    setStockStatus(outOfStockItem.id, StockStatus.IN_STOCK)

    assertEquals(
      listOf(
        inStockItem.copy(shareStatus = ShareStatus.SHARED),
        outOfStockItem.copy(stockStatus = StockStatus.IN_STOCK),
      ),
      repository.allItems.first(),
    )
  }

  @Test
  fun settingOutOfStockItemToInStockChangesTheStockAndTheShareCheckAtOnce() = runTest {
    repository.setShareStatus(outOfStockItem.id, ShareStatus.SHARED)
    val emittedLists = mutableListOf<List<Item>>()
    // 途中の状態も取りこぼさないように、書き換えのたびにその場で受け取る
    backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
      repository.allItems.toList(emittedLists)
    }

    setStockStatus(outOfStockItem.id, StockStatus.IN_STOCK)

    // 切り替える前と後だけが流れる。「あり」かつ共有済みは流れない
    assertEquals(
      listOf(
        listOf(inStockItem, outOfStockItem.copy(shareStatus = ShareStatus.SHARED)),
        listOf(inStockItem, outOfStockItem.copy(stockStatus = StockStatus.IN_STOCK)),
      ),
      emittedLists,
    )
  }

  @Test
  fun settingInStockItemToInStockKeepsTheItemShared() = runTest {
    repository.setShareStatus(inStockItem.id, ShareStatus.SHARED)

    setStockStatus(inStockItem.id, StockStatus.IN_STOCK)

    assertEquals(
      listOf(inStockItem.copy(shareStatus = ShareStatus.SHARED), outOfStockItem),
      repository.allItems.first(),
    )
  }

  @Test
  fun settingInStockItemToOutOfStockKeepsTheItemShared() = runTest {
    repository.setShareStatus(inStockItem.id, ShareStatus.SHARED)

    setStockStatus(inStockItem.id, StockStatus.OUT_OF_STOCK)

    assertEquals(
      listOf(
        inStockItem.copy(
          stockStatus = StockStatus.OUT_OF_STOCK,
          shareStatus = ShareStatus.SHARED,
        ),
        outOfStockItem,
      ),
      repository.allItems.first(),
    )
  }

  @Test
  fun changesNothingWhenNoItemHasTheId() = runTest {
    setStockStatus("unknown", StockStatus.IN_STOCK)

    assertEquals(listOf(inStockItem, outOfStockItem), repository.allItems.first())
  }
}
