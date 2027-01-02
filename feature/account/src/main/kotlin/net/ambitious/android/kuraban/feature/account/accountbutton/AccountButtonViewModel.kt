package net.ambitious.android.kuraban.feature.account.accountbutton

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import net.ambitious.android.kuraban.core.domain.usecase.GetAccountStatusUseCase
import net.ambitious.android.kuraban.core.domain.usecase.SignInWithGoogleUseCase
import net.ambitious.android.kuraban.core.domain.usecase.SignOutUseCase
import net.ambitious.android.kuraban.core.ui.UI_STATE_STOP_TIMEOUT_MILLIS
import net.ambitious.android.kuraban.feature.account.component.logFailure

@HiltViewModel
class AccountButtonViewModel @Inject constructor(
  getAccountStatusUseCase: GetAccountStatusUseCase,
  private val signInWithGoogleUseCase: SignInWithGoogleUseCase,
  private val signOutUseCase: SignOutUseCase,
) : ViewModel() {

  private val mutableSignInStatus = MutableStateFlow(SignInStatus.READY)

  val uiState: StateFlow<AccountButtonUiState> =
    combine(getAccountStatusUseCase(), mutableSignInStatus) { accountStatus, signInStatus ->
      AccountButtonUiState.Success(accountStatus = accountStatus, signInStatus = signInStatus)
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(UI_STATE_STOP_TIMEOUT_MILLIS),
      initialValue = AccountButtonUiState.Loading,
    )

  fun signInWithGoogle(idToken: String) {
    if (mutableSignInStatus.value == SignInStatus.SIGNING_IN) return
    mutableSignInStatus.value = SignInStatus.SIGNING_IN
    viewModelScope.launch {
      mutableSignInStatus.value = try {
        signInWithGoogleUseCase(idToken)
        SignInStatus.READY
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        logFailure("Google でのログインに失敗", e)
        SignInStatus.FAILED
      }
    }
  }

  /** ID トークンを取得できなかったときに呼ぶ。 */
  fun showSignInFailure() {
    mutableSignInStatus.value = SignInStatus.FAILED
  }

  fun dismissSignInFailure() {
    mutableSignInStatus.value = SignInStatus.READY
  }

  fun signOut() {
    viewModelScope.launch {
      signOutUseCase()
    }
  }
}
