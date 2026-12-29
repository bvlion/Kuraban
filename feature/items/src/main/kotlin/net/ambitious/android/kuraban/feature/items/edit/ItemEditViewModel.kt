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
import net.ambitious.android.kuraban.core.domain.usecase.DeleteItemUseCase
import net.ambitious.android.kuraban.core.domain.usecase.GetItemUseCase
import net.ambitious.android.kuraban.core.domain.usecase.UpdateItemUseCase

@HiltViewModel(assistedFactory = ItemEditViewModel.Factory::class)
class ItemEditViewModel @AssistedInject constructor(
  @Assisted private val itemId: String,
  getItemUseCase: GetItemUseCase,
  private val updateItemUseCase: UpdateItemUseCase,
  private val deleteItemUseCase: DeleteItemUseCase,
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
        ItemEditUiState.Success(originalItem = item, editStatus = EditStatus.EDITING)
      }
    }
  }

  fun updateItem(name: String, purchasePlace: String) {
    finishEditing(inProgress = EditStatus.SAVING, finished = EditStatus.SAVED) {
      updateItemUseCase(itemId = itemId, name = name, purchasePlace = purchasePlace)
    }
  }

  fun deleteItem() {
    finishEditing(inProgress = EditStatus.DELETING, finished = EditStatus.DELETED) {
      deleteItemUseCase(itemId)
    }
  }

  /** 保存と削除は、合わせて1回だけ実行する。ボタンの連打などで重ならないようにする。 */
  private fun finishEditing(
    inProgress: EditStatus,
    finished: EditStatus,
    changeItem: suspend () -> Unit,
  ) {
    val successState = mutableUiState.value as? ItemEditUiState.Success ?: return
    if (successState.editStatus != EditStatus.EDITING) return
    mutableUiState.value = successState.copy(editStatus = inProgress)
    viewModelScope.launch {
      changeItem()
      mutableUiState.value = successState.copy(editStatus = finished)
    }
  }
}
