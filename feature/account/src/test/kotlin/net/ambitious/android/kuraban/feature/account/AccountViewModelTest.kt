package net.ambitious.android.kuraban.feature.account

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import net.ambitious.android.kuraban.core.domain.model.AccountStatus
import net.ambitious.android.kuraban.core.domain.repository.FakeAuthRepository
import net.ambitious.android.kuraban.core.domain.usecase.GetAccountStatusUseCase
import net.ambitious.android.kuraban.core.domain.usecase.SignInAnonymouslyIfSignedOutUseCase
import net.ambitious.android.kuraban.core.domain.usecase.SignInWithGoogleUseCase
import net.ambitious.android.kuraban.core.domain.usecase.SignOutUseCase
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AccountViewModelTest {
  @get:Rule
  val mainDispatcherRule = MainDispatcherRule()

  private fun createViewModel(repository: FakeAuthRepository) = AccountViewModel(
    getAccountStatusUseCase = GetAccountStatusUseCase(repository),
    signInAnonymouslyIfSignedOutUseCase = SignInAnonymouslyIfSignedOutUseCase(repository),
    signInWithGoogleUseCase = SignInWithGoogleUseCase(repository),
    signOutUseCase = SignOutUseCase(repository),
  )

  private fun TestScope.keepCollectingUiState(viewModel: AccountViewModel) {
    backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
      viewModel.uiState.collect()
    }
  }

  private fun successState(
    accountStatus: AccountStatus,
    signInStatus: SignInStatus = SignInStatus.READY,
  ) = AccountUiState.Success(accountStatus = accountStatus, signInStatus = signInStatus)

  @Test
  fun uiStateIsLoadingBeforeCollection() = runTest {
    assertEquals(AccountUiState.Loading, createViewModel(FakeAuthRepository()).uiState.value)
  }

  @Test
  fun signedOutUserIsSignedInAnonymouslyOnStart() = runTest {
    val viewModel = createViewModel(FakeAuthRepository(initialStatus = AccountStatus.SIGNED_OUT))
    keepCollectingUiState(viewModel)

    assertEquals(successState(AccountStatus.ANONYMOUS), viewModel.uiState.value)
  }

  @Test
  fun failedAnonymousSignInLeavesTheUserSignedOut() = runTest {
    val repository = FakeAuthRepository(initialStatus = AccountStatus.SIGNED_OUT)
    repository.signInFailure = IllegalStateException()
    val viewModel = createViewModel(repository)
    keepCollectingUiState(viewModel)

    assertEquals(successState(AccountStatus.SIGNED_OUT), viewModel.uiState.value)
  }

  @Test
  fun signInWithGoogleRecoversFromFailedAnonymousSignIn() = runTest {
    val repository = FakeAuthRepository(initialStatus = AccountStatus.SIGNED_OUT)
    repository.signInFailure = IllegalStateException()
    val viewModel = createViewModel(repository)
    keepCollectingUiState(viewModel)
    repository.signInFailure = null

    viewModel.signInWithGoogle("new-token")

    assertEquals(successState(AccountStatus.GOOGLE), viewModel.uiState.value)
  }

  @Test
  fun signInWithGoogleLinksTheAnonymousUser() = runTest {
    val repository = FakeAuthRepository(initialStatus = AccountStatus.ANONYMOUS)
    val viewModel = createViewModel(repository)
    keepCollectingUiState(viewModel)

    viewModel.signInWithGoogle("new-token")

    assertEquals(successState(AccountStatus.GOOGLE), viewModel.uiState.value)
    assertEquals(FakeAuthRepository.INITIAL_USER_ID, repository.userId)
  }

  @Test
  fun signsInOnlyOnceWhenRequestedRepeatedly() = runTest {
    val repository = FakeAuthRepository(initialStatus = AccountStatus.ANONYMOUS)
    val pendingLink = CompletableDeferred<Unit>()
    repository.pendingLink = pendingLink
    val viewModel = createViewModel(repository)
    keepCollectingUiState(viewModel)

    viewModel.signInWithGoogle("new-token")
    viewModel.signInWithGoogle("new-token")

    assertEquals(
      successState(AccountStatus.ANONYMOUS, SignInStatus.SIGNING_IN),
      viewModel.uiState.value,
    )
    pendingLink.complete(Unit)
    assertEquals(successState(AccountStatus.GOOGLE), viewModel.uiState.value)
    assertEquals(1, repository.linkCount)
  }

  @Test
  fun failedSignInKeepsTheAnonymousUserAndShowsTheFailure() = runTest {
    val repository = FakeAuthRepository(initialStatus = AccountStatus.ANONYMOUS)
    repository.signInFailure = IllegalStateException()
    val viewModel = createViewModel(repository)
    keepCollectingUiState(viewModel)

    viewModel.signInWithGoogle("new-token")

    assertEquals(
      successState(AccountStatus.ANONYMOUS, SignInStatus.FAILED),
      viewModel.uiState.value,
    )
  }

  @Test
  fun dismissingTheSignInFailureMakesSignInReadyAgain() = runTest {
    val viewModel = createViewModel(FakeAuthRepository(initialStatus = AccountStatus.ANONYMOUS))
    keepCollectingUiState(viewModel)
    viewModel.showSignInFailure()
    assertEquals(
      successState(AccountStatus.ANONYMOUS, SignInStatus.FAILED),
      viewModel.uiState.value,
    )

    viewModel.dismissSignInFailure()

    assertEquals(successState(AccountStatus.ANONYMOUS), viewModel.uiState.value)
  }

  @Test
  fun signOutReturnsToTheAnonymousUser() = runTest {
    val repository = FakeAuthRepository(initialStatus = AccountStatus.GOOGLE)
    val viewModel = createViewModel(repository)
    keepCollectingUiState(viewModel)

    viewModel.signOut()

    assertEquals(successState(AccountStatus.ANONYMOUS), viewModel.uiState.value)
    assertEquals(FakeAuthRepository.ANONYMOUS_USER_ID, repository.userId)
  }

  @Test
  fun signOutLeavesTheUserSignedOutWhenAnonymousSignInFails() = runTest {
    val repository = FakeAuthRepository(initialStatus = AccountStatus.GOOGLE)
    repository.signInFailure = IllegalStateException()
    val viewModel = createViewModel(repository)
    keepCollectingUiState(viewModel)

    viewModel.signOut()

    assertEquals(successState(AccountStatus.SIGNED_OUT), viewModel.uiState.value)
  }
}
