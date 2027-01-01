package net.ambitious.android.kuraban.feature.account

import androidx.compose.runtime.Composable
import net.ambitious.android.kuraban.core.domain.model.AccountStatus

@Composable
internal fun AccountButton(
  uiState: AccountUiState,
  onSignInClick: () -> Unit,
  onSignInFailureDismiss: () -> Unit,
  onSignOut: () -> Unit,
) {
  when (uiState) {
    // 読み込み中も場所を取り、周りのボタンが動かないようにする
    AccountUiState.Loading -> SignInButton(enabled = false, onClick = onSignInClick)
    is AccountUiState.Success -> {
      if (uiState.accountStatus == AccountStatus.GOOGLE) {
        SignOutButton(onSignOut = onSignOut)
      } else {
        SignInButton(
          enabled = uiState.signInStatus != SignInStatus.SIGNING_IN,
          onClick = onSignInClick,
        )
      }
      if (uiState.signInStatus == SignInStatus.FAILED) {
        SignInFailureDialog(onDismiss = onSignInFailureDismiss)
      }
    }
  }
}
