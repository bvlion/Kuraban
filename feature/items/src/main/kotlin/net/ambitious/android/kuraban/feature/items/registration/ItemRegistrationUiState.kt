package net.ambitious.android.kuraban.feature.items.registration

sealed interface ItemRegistrationUiState {
  data object Editing : ItemRegistrationUiState

  data object Registering : ItemRegistrationUiState

  data object Registered : ItemRegistrationUiState
}
