package net.ambitious.android.kuraban.feature.account

import net.ambitious.android.kuraban.core.domain.model.AccountStatus

sealed interface AccountUiState {
  data object Loading : AccountUiState

  data class Success(
    val accountStatus: AccountStatus,
    val signInStatus: SignInStatus,
  ) : AccountUiState
}

enum class SignInStatus {
  READY,
  SIGNING_IN,
  FAILED,
}
