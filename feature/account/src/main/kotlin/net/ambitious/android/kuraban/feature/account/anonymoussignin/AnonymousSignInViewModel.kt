package net.ambitious.android.kuraban.feature.account.anonymoussignin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import net.ambitious.android.kuraban.core.domain.model.AccountStatus
import net.ambitious.android.kuraban.core.domain.usecase.GetAccountStatusUseCase
import net.ambitious.android.kuraban.core.domain.usecase.SignInAnonymouslyIfSignedOutUseCase
import net.ambitious.android.kuraban.feature.account.component.logFailure

@HiltViewModel
class AnonymousSignInViewModel @Inject constructor(
  getAccountStatusUseCase: GetAccountStatusUseCase,
  private val signInAnonymouslyIfSignedOutUseCase: SignInAnonymouslyIfSignedOutUseCase,
) : ViewModel() {

  private val mutableUiState =
    MutableStateFlow<AnonymousSignInUiState>(AnonymousSignInUiState.NotFailed)
  val uiState: StateFlow<AnonymousSignInUiState> = mutableUiState.asStateFlow()

  init {
    viewModelScope.launch {
      getAccountStatusUseCase().collect { accountStatus ->
        // ログインしていないのは、起動時とログアウトの後
        if (accountStatus == AccountStatus.SIGNED_OUT) {
          signInAnonymously()
        } else {
          mutableUiState.value = AnonymousSignInUiState.NotFailed
        }
      }
    }
  }

  fun retrySignInAnonymously() {
    if (mutableUiState.value != AnonymousSignInUiState.Failed(RetryStatus.READY)) return
    mutableUiState.value = AnonymousSignInUiState.Failed(RetryStatus.RETRYING)
    viewModelScope.launch {
      signInAnonymously()
    }
  }

  private suspend fun signInAnonymously() {
    mutableUiState.value = try {
      signInAnonymouslyIfSignedOutUseCase()
      AnonymousSignInUiState.NotFailed
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      logFailure("匿名ログインに失敗", e)
      AnonymousSignInUiState.Failed(RetryStatus.READY)
    }
  }
}
