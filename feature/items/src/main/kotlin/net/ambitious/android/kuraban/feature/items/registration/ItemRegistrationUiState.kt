package net.ambitious.android.kuraban.feature.items.registration



sealed interface ItemRegistrationUiState {
  data object Editing : ItemRegistrationUiState

  data object Registering : ItemRegistrationUiState

  /** 登録が終わり、画面を閉じてよい。 */
  data object Registered : ItemRegistrationUiState
}
