package net.ambitious.android.kuraban.feature.items.edit

import net.ambitious.android.kuraban.core.domain.model.Item

sealed interface ItemEditUiState {
  data object Loading : ItemEditUiState

  data class Success(
    val originalItem: Item,
    val editStatus: EditStatus,
  ) : ItemEditUiState

  data object ItemNotFound : ItemEditUiState
}

enum class EditStatus {
  EDITING,
  SAVING,
  SAVED,
  DELETING,
  DELETED,
}
