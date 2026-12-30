package net.ambitious.android.kuraban.feature.items.list

import androidx.lifecycle.SavedStateHandle
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.model.ShareStatus
import net.ambitious.android.kuraban.core.domain.model.StockFilter
import net.ambitious.android.kuraban.core.domain.model.StockStatus
import net.ambitious.android.kuraban.core.domain.repository.FakeItemRepository
import net.ambitious.android.kuraban.core.domain.usecase.GetItemsUseCase
import net.ambitious.android.kuraban.core.domain.usecase.SetShareStatusUseCase
import net.ambitious.android.kuraban.core.domain.usecase.SetStockStatusUseCase
import net.ambitious.android.kuraban.feature.items.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ItemsViewModelTest {
  @get:Rule
  val mainDispatcherRule = MainDispatcherRule()

  private val inStockItem =
    Item(id = "1", name = "牛乳", purchasePlace = "スーパー", stockStatus = StockStatus.IN_STOCK)
  private val outOfStockItem =
    Item(id = "2", name = "電池", purchasePlace = "ホームセンター", stockStatus = StockStatus.OUT_OF_STOCK)
  private val repository = FakeItemRepository(listOf(inStockItem, outOfStockItem))

  private fun createViewModel(savedStateHandle: SavedStateHandle = SavedStateHandle()) =
    ItemsViewModel(
      savedStateHandle = savedStateHandle,
      getItemsUseCase = GetItemsUseCase(repository),
      setStockStatusUseCase = SetStockStatusUseCase(repository),
      setShareStatusUseCase = SetShareStatusUseCase(repository),
    )

  // uiState は購読されている間だけ更新されるため、テストの終わりまで購読し続ける
  private fun TestScope.keepCollectingUiState(viewModel: ItemsViewModel) {
    backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
      viewModel.uiState.collect()
    }
  }

  @Test
  fun uiStateIsLoadingBeforeCollection() = runTest {
    assertEquals(ItemsUiState.Loading, createViewModel().uiState.value)
  }

  @Test
  fun showsAllItemsByDefault() = runTest {
    val viewModel = createViewModel()
    keepCollectingUiState(viewModel)

    assertEquals(
      ItemsUiState.Success(
        filteredItems = listOf(inStockItem, outOfStockItem),
        selectedFilter = StockFilter.ALL,
      ),
      viewModel.uiState.value,
    )
  }

  @Test
  fun selectingFilterSwitchesTheListedItems() = runTest {
    val viewModel = createViewModel()
    keepCollectingUiState(viewModel)

    viewModel.selectFilter(StockFilter.OUT_OF_STOCK_ONLY)
    assertEquals(
      ItemsUiState.Success(
        filteredItems = listOf(outOfStockItem),
        selectedFilter = StockFilter.OUT_OF_STOCK_ONLY,
      ),
      viewModel.uiState.value,
    )

    viewModel.selectFilter(StockFilter.ALL)
    assertEquals(
      ItemsUiState.Success(
        filteredItems = listOf(inStockItem, outOfStockItem),
        selectedFilter = StockFilter.ALL,
      ),
      viewModel.uiState.value,
    )
  }

  @Test
  fun settingStockStatusUpdatesTheItem() = runTest {
    val viewModel = createViewModel()
    keepCollectingUiState(viewModel)

    viewModel.setStockStatus(inStockItem.id, StockStatus.OUT_OF_STOCK)

    assertEquals(
      ItemsUiState.Success(
        filteredItems = listOf(
          inStockItem.copy(stockStatus = StockStatus.OUT_OF_STOCK),
          outOfStockItem,
        ),
        selectedFilter = StockFilter.ALL,
      ),
      viewModel.uiState.value,
    )
  }

  @Test
  fun settingShareStatusUpdatesTheItem() = runTest {
    val viewModel = createViewModel()
    keepCollectingUiState(viewModel)

    viewModel.setShareStatus(outOfStockItem.id, ShareStatus.SHARED)

    assertEquals(
      ItemsUiState.Success(
        filteredItems = listOf(
          inStockItem,
          outOfStockItem.copy(shareStatus = ShareStatus.SHARED),
        ),
        selectedFilter = StockFilter.ALL,
      ),
      viewModel.uiState.value,
    )
  }

  @Test
  fun itemLeavesOutOfStockOnlyListWhenBackInStock() = runTest {
    val viewModel = createViewModel()
    keepCollectingUiState(viewModel)
    viewModel.selectFilter(StockFilter.OUT_OF_STOCK_ONLY)

    viewModel.setStockStatus(outOfStockItem.id, StockStatus.IN_STOCK)

    assertEquals(
      ItemsUiState.Success(
        filteredItems = emptyList(),
        selectedFilter = StockFilter.OUT_OF_STOCK_ONLY,
      ),
      viewModel.uiState.value,
    )
  }

  @Test
  fun restoresSelectedFilterFromSavedState() = runTest {
    val viewModel = createViewModel(
      SavedStateHandle(
        mapOf(ItemsViewModel.SELECTED_FILTER_KEY to StockFilter.OUT_OF_STOCK_ONLY),
      ),
    )
    keepCollectingUiState(viewModel)

    assertEquals(
      ItemsUiState.Success(
        filteredItems = listOf(outOfStockItem),
        selectedFilter = StockFilter.OUT_OF_STOCK_ONLY,
      ),
      viewModel.uiState.value,
    )
  }
}
