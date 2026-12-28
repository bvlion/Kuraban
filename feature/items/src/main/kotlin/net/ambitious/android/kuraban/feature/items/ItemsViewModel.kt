package net.ambitious.android.kuraban.feature.items

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import net.ambitious.android.kuraban.core.domain.usecase.ObserveItemsUseCase
import net.ambitious.android.kuraban.core.domain.usecase.SetItemStockUseCase

@HiltViewModel
class ItemsViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    observeItems: ObserveItemsUseCase,
    private val setItemStock: SetItemStockUseCase,
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<ItemsUiState> = savedStateHandle
        .getStateFlow(OUT_OF_STOCK_ONLY_KEY, false)
        .flatMapLatest { outOfStockOnly ->
            observeItems(outOfStockOnly).map { items ->
                ItemsUiState.Success(items = items, outOfStockOnly = outOfStockOnly)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ItemsUiState.Loading,
        )

    fun setOutOfStockOnly(outOfStockOnly: Boolean) {
        savedStateHandle[OUT_OF_STOCK_ONLY_KEY] = outOfStockOnly
    }

    fun setStock(itemId: String, isInStock: Boolean) {
        viewModelScope.launch {
            setItemStock(itemId, isInStock)
        }
    }

    internal companion object {
        const val OUT_OF_STOCK_ONLY_KEY = "outOfStockOnly"
    }
}
