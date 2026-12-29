package net.ambitious.android.kuraban.feature.items.registration

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.model.StockStatus
import net.ambitious.android.kuraban.core.domain.repository.FakeItemRepository
import net.ambitious.android.kuraban.core.domain.usecase.AddItemUseCase
import net.ambitious.android.kuraban.feature.items.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ItemRegistrationViewModelTest {
  // 登録中の状態を確かめられるように、advanceUntilIdle まで登録を進めないディスパッチャを使う
  @get:Rule
  val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

  private val repository = FakeItemRepository()
  private val viewModel = ItemRegistrationViewModel(AddItemUseCase(repository))

  private val addedItem =
    Item(id = "added-1", name = "牛乳", purchasePlace = "スーパー", stockStatus = StockStatus.OUT_OF_STOCK)

  private fun addMilk() {
    viewModel.addItem(name = "牛乳", purchasePlace = "スーパー", stockStatus = StockStatus.OUT_OF_STOCK)
  }

  @Test
  fun uiStateIsEditingAtFirst() = runTest {
    assertEquals(ItemRegistrationUiState.Editing, viewModel.uiState.value)
  }

  @Test
  fun becomesRegisteredAfterTheItemIsAdded() = runTest {
    addMilk()
    assertEquals(ItemRegistrationUiState.Registering, viewModel.uiState.value)

    advanceUntilIdle()

    assertEquals(ItemRegistrationUiState.Registered, viewModel.uiState.value)
    assertEquals(listOf(addedItem), repository.allItems.first())
  }

  @Test
  fun addsOnlyOnceWhenRequestedRepeatedly() = runTest {
    addMilk()
    addMilk()
    advanceUntilIdle()
    addMilk()
    advanceUntilIdle()

    assertEquals(listOf(addedItem), repository.allItems.first())
  }
}
