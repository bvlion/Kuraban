package net.ambitious.android.kuraban.feature.account

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** [serverClientId] は Firebase が発行するウェブ クライアント ID。 */
@Composable
fun AccountButtonRoute(
  serverClientId: String,
  viewModel: AccountViewModel,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val onSignInClick = rememberOnSignInClick(
    serverClientId = serverClientId,
    onSignIn = viewModel::signInWithGoogle,
    onSignInFailure = viewModel::showSignInFailure,
  )
  AccountButton(
    uiState = uiState,
    onSignInClick = onSignInClick,
    onSignInFailureDismiss = viewModel::dismissSignInFailure,
    onSignOut = viewModel::signOut,
  )
}
