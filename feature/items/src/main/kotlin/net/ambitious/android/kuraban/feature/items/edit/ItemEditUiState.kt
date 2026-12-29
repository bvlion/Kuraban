package net.ambitious.android.kuraban.feature.items.edit

import net.ambitious.android.kuraban.core.domain.model.Item

sealed interface ItemEditUiState {
  data object Loading : ItemEditUiState

  /** @property originalItem 編集を始めた時点の商品。入力欄の初期値にする。 */
  data class Success(
    val originalItem: Item,
    val editStatus: EditStatus,
  ) : ItemEditUiState

  /** 編集する商品がなく、画面を閉じるしかない。 */
  data object ItemNotFound : ItemEditUiState
}

/** 入力を受け付けているか、保存や削除がどこまで進んだか。 */
enum class EditStatus {
  EDITING,
  SAVING,

  /** 保存が終わり、画面を閉じてよい。 */
  SAVED,

  DELETING,

  /** 削除が終わり、画面を閉じてよい。 */
  DELETED,
}
