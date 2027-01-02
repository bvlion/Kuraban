package net.ambitious.android.kuraban.feature.account.accountbutton

import net.ambitious.android.kuraban.core.domain.model.AccountStatus

sealed interface AccountButtonUiState {
  data object Loading : AccountButtonUiState

  data class Success(
    val accountStatus: AccountStatus,
    val signInStatus: SignInStatus,
  ) : AccountButtonUiState
}

enum class SignInStatus {
  READY,
  SIGNING_IN,
  FAILED,
}
