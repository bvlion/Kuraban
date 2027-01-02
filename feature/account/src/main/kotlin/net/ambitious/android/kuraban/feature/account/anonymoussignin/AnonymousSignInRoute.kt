package net.ambitious.android.kuraban.feature.account.anonymoussignin

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun AnonymousSignInRoute(viewModel: AnonymousSignInViewModel = hiltViewModel()) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  when (val state = uiState) {
    AnonymousSignInUiState.NotFailed -> Unit
    is AnonymousSignInUiState.Failed -> AnonymousSignInFailureDialog(
      retryStatus = state.retryStatus,
      onRetryClick = viewModel::retrySignInAnonymously,
    )
  }
}
