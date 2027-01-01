package net.ambitious.android.kuraban.feature.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import net.ambitious.android.kuraban.core.domain.model.AccountStatus
import net.ambitious.android.kuraban.core.domain.usecase.GetAccountStatusUseCase
import net.ambitious.android.kuraban.core.domain.usecase.SignInAnonymouslyIfSignedOutUseCase
import net.ambitious.android.kuraban.core.domain.usecase.SignInWithGoogleUseCase
import net.ambitious.android.kuraban.core.domain.usecase.SignOutUseCase

@HiltViewModel
class AccountViewModel @Inject constructor(
  getAccountStatusUseCase: GetAccountStatusUseCase,
  private val signInAnonymouslyIfSignedOutUseCase: SignInAnonymouslyIfSignedOutUseCase,
  private val signInWithGoogleUseCase: SignInWithGoogleUseCase,
  private val signOutUseCase: SignOutUseCase,
) : ViewModel() {

  private val mutableSignInStatus = MutableStateFlow(SignInStatus.READY)

  val uiState: StateFlow<AccountUiState> =
    combine(getAccountStatusUseCase(), mutableSignInStatus) { accountStatus, signInStatus ->
      AccountUiState.Success(accountStatus = accountStatus, signInStatus = signInStatus)
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = AccountUiState.Loading,
    )

  init {
    viewModelScope.launch {
      // 起動時とログアウトの後が当てはまる
      getAccountStatusUseCase()
        .filter { it == AccountStatus.SIGNED_OUT }
        .collect { signInAnonymously() }
    }
  }

  fun signInWithGoogle(idToken: String) {
    if (mutableSignInStatus.value == SignInStatus.SIGNING_IN) return
    mutableSignInStatus.value = SignInStatus.SIGNING_IN
    viewModelScope.launch {
      mutableSignInStatus.value = try {
        signInWithGoogleUseCase(idToken)
        SignInStatus.READY
      } catch (e: CancellationException) {
        throw e
      } catch (_: Exception) {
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

  private suspend fun signInAnonymously() {
    try {
      signInAnonymouslyIfSignedOutUseCase()
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {
      // 通信できないときなど。起動し直すか Google でログインするときに試し直すので、知らせない
    }
  }

  private companion object {
    // 回転などで購読が一瞬途切れても読み直さない猶予。5秒は公式のガイドやサンプルの慣習値
    // https://developer.android.com/topic/libraries/architecture/coroutines
    const val STOP_TIMEOUT_MILLIS = 5_000L
  }
}
