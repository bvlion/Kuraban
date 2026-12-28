package net.ambitious.android.kuraban.feature.items

import androidx.lifecycle.SavedStateHandle
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.repository.FakeItemRepository
import net.ambitious.android.kuraban.core.domain.usecase.ObserveItemsUseCase
import net.ambitious.android.kuraban.core.domain.usecase.SetItemStockUseCase
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ItemsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val inStock = Item(id = "1", name = "牛乳", purchasePlace = "スーパー", isInStock = true)
    private val outOfStock = Item(id = "2", name = "電池", purchasePlace = "ホームセンター", isInStock = false)
    private val repository = FakeItemRepository(listOf(inStock, outOfStock))

    private fun createViewModel(savedStateHandle: SavedStateHandle = SavedStateHandle()) =
        ItemsViewModel(
            savedStateHandle = savedStateHandle,
            observeItems = ObserveItemsUseCase(repository),
            setItemStock = SetItemStockUseCase(repository),
        )

    private fun TestScope.collectUiState(viewModel: ItemsViewModel) {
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
        collectUiState(viewModel)

        assertEquals(
            ItemsUiState.Success(items = listOf(inStock, outOfStock), outOfStockOnly = false),
            viewModel.uiState.value,
        )
    }

    @Test
    fun filterCanBeTurnedOnAndOff() = runTest {
        val viewModel = createViewModel()
        collectUiState(viewModel)

        viewModel.setOutOfStockOnly(true)
        assertEquals(
            ItemsUiState.Success(items = listOf(outOfStock), outOfStockOnly = true),
            viewModel.uiState.value,
        )

        viewModel.setOutOfStockOnly(false)
        assertEquals(
            ItemsUiState.Success(items = listOf(inStock, outOfStock), outOfStockOnly = false),
            viewModel.uiState.value,
        )
    }

    @Test
    fun setStockUpdatesTheItem() = runTest {
        val viewModel = createViewModel()
        collectUiState(viewModel)

        viewModel.setStock(inStock.id, isInStock = false)

        assertEquals(
            ItemsUiState.Success(
                items = listOf(inStock.copy(isInStock = false), outOfStock),
                outOfStockOnly = false,
            ),
            viewModel.uiState.value,
        )
    }

    @Test
    fun itemLeavesTheFilteredListWhenBackInStock() = runTest {
        val viewModel = createViewModel()
        collectUiState(viewModel)
        viewModel.setOutOfStockOnly(true)

        viewModel.setStock(outOfStock.id, isInStock = true)

        assertEquals(
            ItemsUiState.Success(items = emptyList(), outOfStockOnly = true),
            viewModel.uiState.value,
        )
    }

    @Test
    fun restoresFilterFromSavedState() = runTest {
        val viewModel = createViewModel(
            SavedStateHandle(mapOf(ItemsViewModel.OUT_OF_STOCK_ONLY_KEY to true)),
        )
        collectUiState(viewModel)

        assertEquals(
            ItemsUiState.Success(items = listOf(outOfStock), outOfStockOnly = true),
            viewModel.uiState.value,
        )
    }
}
