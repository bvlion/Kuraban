package net.ambitious.android.kuraban.feature.items.registration

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import net.ambitious.android.kuraban.core.domain.model.StockStatus
import net.ambitious.android.kuraban.core.domain.usecase.AddItemUseCase

@HiltViewModel
class ItemRegistrationViewModel @Inject constructor(
  private val addItemUseCase: AddItemUseCase,
) : ViewModel() {

  private val mutableUiState =
    MutableStateFlow<ItemRegistrationUiState>(ItemRegistrationUiState.Editing)
  val uiState: StateFlow<ItemRegistrationUiState> = mutableUiState.asStateFlow()

  fun addItem(name: String, purchasePlace: String, stockStatus: StockStatus) {
    // ボタンの連打などで、同じ商品が2件登録されないようにする
    if (mutableUiState.value != ItemRegistrationUiState.Editing) return
    mutableUiState.value = ItemRegistrationUiState.Registering
    viewModelScope.launch {
      addItemUseCase(name = name, purchasePlace = purchasePlace, stockStatus = stockStatus)
      mutableUiState.value = ItemRegistrationUiState.Registered
    }
  }
}
