package net.ambitious.android.kuraban.feature.account.anonymoussignin

sealed interface AnonymousSignInUiState {
  data object NotFailed : AnonymousSignInUiState

  data class Failed(val retryStatus: RetryStatus) : AnonymousSignInUiState
}

enum class RetryStatus {
  READY,
  RETRYING,
}
