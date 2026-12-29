package net.ambitious.android.kuraban.feature.items.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import net.ambitious.android.kuraban.core.domain.usecase.GetItemUseCase
import net.ambitious.android.kuraban.core.domain.usecase.UpdateItemUseCase

@HiltViewModel(assistedFactory = ItemEditViewModel.Factory::class)
class ItemEditViewModel @AssistedInject constructor(
  @Assisted private val itemId: String,
  getItemUseCase: GetItemUseCase,
  private val updateItemUseCase: UpdateItemUseCase,
) : ViewModel() {

  @AssistedFactory
  interface Factory {
    fun create(itemId: String): ItemEditViewModel
  }

  private val mutableUiState = MutableStateFlow<ItemEditUiState>(ItemEditUiState.Loading)
  val uiState: StateFlow<ItemEditUiState> = mutableUiState.asStateFlow()

  init {
    viewModelScope.launch {
      // 入力欄の初期値にするだけなので、変化は追わずに最初の1回だけ読む
      val item = getItemUseCase(itemId).first()
      mutableUiState.value = if (item == null) {
        ItemEditUiState.ItemNotFound
      } else {
        ItemEditUiState.Success(originalItem = item, saveStatus = SaveStatus.EDITING)
      }
    }
  }

  fun updateItem(name: String, purchasePlace: String) {
    val successState = mutableUiState.value as? ItemEditUiState.Success ?: return
    // ボタンの連打などで、2回保存しないようにする
    if (successState.saveStatus != SaveStatus.EDITING) return
    mutableUiState.value = successState.copy(saveStatus = SaveStatus.SAVING)
    viewModelScope.launch {
      updateItemUseCase(itemId = itemId, name = name, purchasePlace = purchasePlace)
      mutableUiState.value = successState.copy(saveStatus = SaveStatus.SAVED)
    }
  }
}
