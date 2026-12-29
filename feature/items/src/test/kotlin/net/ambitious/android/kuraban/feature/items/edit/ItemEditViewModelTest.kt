package net.ambitious.android.kuraban.feature.items.edit

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.model.StockStatus
import net.ambitious.android.kuraban.core.domain.repository.FakeItemRepository
import net.ambitious.android.kuraban.core.domain.usecase.DeleteItemUseCase
import net.ambitious.android.kuraban.core.domain.usecase.GetItemUseCase
import net.ambitious.android.kuraban.core.domain.usecase.UpdateItemUseCase
import net.ambitious.android.kuraban.feature.items.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ItemEditViewModelTest {
  // 読み込み中や保存中の状態を確かめられるように、advanceUntilIdle まで処理を進めないディスパッチャを使う
  @get:Rule
  val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

  private val milk =
    Item(id = "1", name = "牛乳", purchasePlace = "スーパー", stockStatus = StockStatus.OUT_OF_STOCK)
  private val repository = FakeItemRepository(listOf(milk))

  private fun createViewModel(itemId: String = milk.id) =
    ItemEditViewModel(
      itemId = itemId,
      getItemUseCase = GetItemUseCase(repository),
      updateItemUseCase = UpdateItemUseCase(repository),
      deleteItemUseCase = DeleteItemUseCase(repository),
    )

  private fun successState(editStatus: EditStatus) =
    ItemEditUiState.Success(originalItem = milk, editStatus = editStatus)

  @Test
  fun loadsTheItemToEdit() = runTest {
    val viewModel = createViewModel()
    assertEquals(ItemEditUiState.Loading, viewModel.uiState.value)

    advanceUntilIdle()

    assertEquals(successState(EditStatus.EDITING), viewModel.uiState.value)
  }

  @Test
  fun tellsWhenThereIsNoItemToEdit() = runTest {
    val viewModel = createViewModel(itemId = "unknown")

    advanceUntilIdle()

    assertEquals(ItemEditUiState.ItemNotFound, viewModel.uiState.value)
  }

  @Test
  fun becomesSavedAfterTheItemIsUpdated() = runTest {
    val viewModel = createViewModel()
    advanceUntilIdle()

    viewModel.updateItem(name = "低脂肪乳", purchasePlace = "")
    assertEquals(successState(EditStatus.SAVING), viewModel.uiState.value)

    advanceUntilIdle()

    assertEquals(successState(EditStatus.SAVED), viewModel.uiState.value)
    assertEquals(
      listOf(milk.copy(name = "低脂肪乳", purchasePlace = null)),
      repository.allItems.first(),
    )
  }

  @Test
  fun updatesOnlyOnceWhenRequestedRepeatedly() = runTest {
    val viewModel = createViewModel()
    advanceUntilIdle()

    viewModel.updateItem(name = "低脂肪乳", purchasePlace = "スーパー")
    viewModel.updateItem(name = "豆乳", purchasePlace = "スーパー")
    advanceUntilIdle()
    viewModel.updateItem(name = "豆乳", purchasePlace = "スーパー")
    advanceUntilIdle()

    assertEquals(listOf(milk.copy(name = "低脂肪乳")), repository.allItems.first())
  }

  @Test
  fun becomesDeletedAfterTheItemIsDeleted() = runTest {
    val viewModel = createViewModel()
    advanceUntilIdle()

    viewModel.deleteItem()
    assertEquals(successState(EditStatus.DELETING), viewModel.uiState.value)

    advanceUntilIdle()

    assertEquals(successState(EditStatus.DELETED), viewModel.uiState.value)
    assertEquals(emptyList<Item>(), repository.allItems.first())
  }

  @Test
  fun ignoresDeleteWhileSaving() = runTest {
    val viewModel = createViewModel()
    advanceUntilIdle()

    viewModel.updateItem(name = "低脂肪乳", purchasePlace = "スーパー")
    viewModel.deleteItem()
    advanceUntilIdle()

    assertEquals(successState(EditStatus.SAVED), viewModel.uiState.value)
    assertEquals(listOf(milk.copy(name = "低脂肪乳")), repository.allItems.first())
  }

  @Test
  fun ignoresUpdateWhileDeleting() = runTest {
    val viewModel = createViewModel()
    advanceUntilIdle()

    viewModel.deleteItem()
    viewModel.updateItem(name = "低脂肪乳", purchasePlace = "スーパー")
    advanceUntilIdle()

    assertEquals(successState(EditStatus.DELETED), viewModel.uiState.value)
  }

  @Test
  fun ignoresDeleteBeforeTheItemIsLoaded() = runTest {
    val viewModel = createViewModel()

    viewModel.deleteItem()
    advanceUntilIdle()

    assertEquals(listOf(milk), repository.allItems.first())
  }

  @Test
  fun ignoresUpdateBeforeTheItemIsLoaded() = runTest {
    val viewModel = createViewModel()

    viewModel.updateItem(name = "低脂肪乳", purchasePlace = "スーパー")
    advanceUntilIdle()

    assertEquals(listOf(milk), repository.allItems.first())
  }
}
