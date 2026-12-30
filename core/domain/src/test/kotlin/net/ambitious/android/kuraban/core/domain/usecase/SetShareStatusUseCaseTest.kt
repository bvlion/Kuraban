package net.ambitious.android.kuraban.core.domain.usecase

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.model.ShareStatus
import net.ambitious.android.kuraban.core.domain.model.StockStatus
import net.ambitious.android.kuraban.core.domain.repository.FakeItemRepository
import org.junit.Assert.assertEquals
import org.junit.Test

class SetShareStatusUseCaseTest {
  private val targetItem =
    Item(id = "1", name = "電池", purchasePlace = "ホームセンター", stockStatus = StockStatus.OUT_OF_STOCK)
  private val otherItem =
    Item(id = "2", name = "洗剤", purchasePlace = "ドラッグストア", stockStatus = StockStatus.OUT_OF_STOCK)

  private val repository = FakeItemRepository(listOf(targetItem, otherItem))
  private val setShareStatus = SetShareStatusUseCase(repository)

  @Test
  fun setsOnlyTheTargetItemToShared() = runTest {
    setShareStatus(targetItem.id, ShareStatus.SHARED)

    assertEquals(
      listOf(targetItem.copy(shareStatus = ShareStatus.SHARED), otherItem),
      repository.allItems.first(),
    )
  }

  @Test
  fun setsOnlyTheTargetItemToNotShared() = runTest {
    repository.setShareStatus(targetItem.id, ShareStatus.SHARED)
    repository.setShareStatus(otherItem.id, ShareStatus.SHARED)

    setShareStatus(targetItem.id, ShareStatus.NOT_SHARED)

    assertEquals(
      listOf(targetItem, otherItem.copy(shareStatus = ShareStatus.SHARED)),
      repository.allItems.first(),
    )
  }
}
