package net.ambitious.android.kuraban.feature.account.anonymoussignin

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import net.ambitious.android.kuraban.core.domain.MainDispatcherRule
import net.ambitious.android.kuraban.core.domain.model.AccountStatus
import net.ambitious.android.kuraban.core.domain.repository.FakeAuthRepository
import net.ambitious.android.kuraban.core.domain.usecase.GetAccountStatusUseCase
import net.ambitious.android.kuraban.core.domain.usecase.SignInAnonymouslyIfSignedOutUseCase
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AnonymousSignInViewModelTest {
  @get:Rule
  val mainDispatcherRule = MainDispatcherRule()

  private val readyToRetry = AnonymousSignInUiState.Failed(RetryStatus.READY)

  private fun createViewModel(repository: FakeAuthRepository) = AnonymousSignInViewModel(
    getAccountStatusUseCase = GetAccountStatusUseCase(repository),
    signInAnonymouslyIfSignedOutUseCase = SignInAnonymouslyIfSignedOutUseCase(repository),
  )

  private fun failingRepository() =
    FakeAuthRepository().apply { signInFailure = IllegalStateException() }

  @Test
  fun signedOutUserIsSignedInAnonymouslyOnStart() = runTest {
    val repository = FakeAuthRepository()

    val viewModel = createViewModel(repository)

    assertEquals(AccountStatus.SIGNED_IN_ANONYMOUSLY, repository.accountStatus.first())
    assertEquals(AnonymousSignInUiState.NotFailed, viewModel.uiState.value)
  }

  @Test
  fun signedOutUserIsSignedInAnonymouslyAfterSignOut() = runTest {
    val repository = FakeAuthRepository(initialStatus = AccountStatus.SIGNED_IN_WITH_GOOGLE)
    createViewModel(repository)

    repository.signOut()

    assertEquals(AccountStatus.SIGNED_IN_ANONYMOUSLY, repository.accountStatus.first())
    assertEquals(FakeAuthRepository.ANONYMOUS_USER_ID, repository.userId)
  }

  @Test
  fun failedSignInOnStartShowsTheFailure() = runTest {
    val viewModel = createViewModel(failingRepository())

    assertEquals(readyToRetry, viewModel.uiState.value)
  }

  @Test
  fun failedSignInAfterSignOutShowsTheFailure() = runTest {
    val repository = FakeAuthRepository(initialStatus = AccountStatus.SIGNED_IN_WITH_GOOGLE)
    val viewModel = createViewModel(repository)
    repository.signInFailure = IllegalStateException()

    repository.signOut()

    assertEquals(readyToRetry, viewModel.uiState.value)
  }

  @Test
  fun retryingStaysFailedUntilSignInSucceeds() = runTest {
    val repository = failingRepository()
    val viewModel = createViewModel(repository)
    repository.signInFailure = null
    val pendingSignIn = CompletableDeferred<Unit>()
    repository.pendingAnonymousSignIn = pendingSignIn

    viewModel.retrySignInAnonymously()

    assertEquals(
      AnonymousSignInUiState.Failed(RetryStatus.RETRYING),
      viewModel.uiState.value,
    )
    pendingSignIn.complete(Unit)
    assertEquals(AnonymousSignInUiState.NotFailed, viewModel.uiState.value)
    assertEquals(AccountStatus.SIGNED_IN_ANONYMOUSLY, repository.accountStatus.first())
  }

  @Test
  fun failedRetryBecomesReadyToRetryAgain() = runTest {
    val repository = failingRepository()
    val viewModel = createViewModel(repository)

    viewModel.retrySignInAnonymously()

    assertEquals(readyToRetry, viewModel.uiState.value)
    assertEquals(2, repository.anonymousSignInCount)
  }

  @Test
  fun retriesOnlyOnceWhenRequestedRepeatedly() = runTest {
    val repository = failingRepository()
    val viewModel = createViewModel(repository)
    repository.pendingAnonymousSignIn = CompletableDeferred()

    viewModel.retrySignInAnonymously()
    viewModel.retrySignInAnonymously()

    // 起動時の1回と、再試行の1回
    assertEquals(2, repository.anonymousSignInCount)
  }

  @Test
  fun signingInByOtherMeansClosesTheFailure() = runTest {
    val repository = failingRepository()
    val viewModel = createViewModel(repository)
    repository.signInFailure = null

    repository.signInToRegisteredGoogleAccount("registered-token")

    assertEquals(AnonymousSignInUiState.NotFailed, viewModel.uiState.value)
  }
}
