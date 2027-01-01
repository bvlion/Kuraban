package net.ambitious.android.kuraban.feature.items.list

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
import net.ambitious.android.kuraban.core.domain.model.ShareStatus
import net.ambitious.android.kuraban.core.domain.model.StockFilter
import net.ambitious.android.kuraban.core.domain.model.StockStatus
import net.ambitious.android.kuraban.core.domain.usecase.GetItemsUseCase
import net.ambitious.android.kuraban.core.domain.usecase.SetShareStatusUseCase
import net.ambitious.android.kuraban.core.domain.usecase.SetStockStatusUseCase

@HiltViewModel
class ItemsViewModel @Inject constructor(
  private val savedStateHandle: SavedStateHandle,
  getItemsUseCase: GetItemsUseCase,
  private val setStockStatusUseCase: SetStockStatusUseCase,
  private val setShareStatusUseCase: SetShareStatusUseCase,
) : ViewModel() {

  private val selectedFilter =
    savedStateHandle.getStateFlow(SELECTED_FILTER_KEY, StockFilter.ALL)

  @OptIn(ExperimentalCoroutinesApi::class)
  val uiState: StateFlow<ItemsUiState> = selectedFilter
    .flatMapLatest { filter ->
      getItemsUseCase(filter).map { filteredItems ->
        ItemsUiState.Success(filteredItems = filteredItems, selectedFilter = filter)
      }
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = ItemsUiState.Loading,
    )

  fun selectFilter(filter: StockFilter) {
    savedStateHandle[SELECTED_FILTER_KEY] = filter
  }

  fun setStockStatus(itemId: String, status: StockStatus) {
    viewModelScope.launch {
      setStockStatusUseCase(itemId, status)
    }
  }

  fun setShareStatus(itemId: String, status: ShareStatus) {
    viewModelScope.launch {
      setShareStatusUseCase(itemId, status)
    }
  }

  internal companion object {
    const val SELECTED_FILTER_KEY = "selectedFilter"

    // 回転などで購読が一瞬途切れても読み直さない猶予。5秒は公式のガイドやサンプルの慣習値
    // https://developer.android.com/topic/libraries/architecture/coroutines
    private const val STOP_TIMEOUT_MILLIS = 5_000L
  }
}
