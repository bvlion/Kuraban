package net.ambitious.android.kuraban.feature.items.edit

import net.ambitious.android.kuraban.core.domain.model.Item

sealed interface ItemEditUiState {
  data object Loading : ItemEditUiState

  /** @property originalItem 編集を始めた時点の商品。入力欄の初期値にする。 */
  data class Success(
    val originalItem: Item,
    val saveStatus: SaveStatus,
  ) : ItemEditUiState

  /** 編集する商品がなく、画面を閉じるしかない。 */
  data object ItemNotFound : ItemEditUiState
}

/** 編集した内容の保存の進み具合。 */
enum class SaveStatus {
  EDITING,
  SAVING,

  /** 保存が終わり、画面を閉じてよい。 */
  SAVED,
}
