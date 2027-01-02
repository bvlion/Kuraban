package net.ambitious.android.kuraban.feature.account.accountbutton

import androidx.compose.runtime.Composable
import net.ambitious.android.kuraban.core.domain.model.AccountStatus

@Composable
internal fun AccountButton(
  uiState: AccountButtonUiState,
  onSignInClick: () -> Unit,
  onSignInFailureDismiss: () -> Unit,
  onSignOut: () -> Unit,
) {
  when (uiState) {
    // 読み込み中も場所を取り、周りのボタンが動かないようにする
    AccountButtonUiState.Loading -> SignInButton(enabled = false, onClick = onSignInClick)
    is AccountButtonUiState.Success -> {
      if (uiState.accountStatus == AccountStatus.SIGNED_IN_WITH_GOOGLE) {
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
