package net.ambitious.android.kuraban.feature.account.accountbutton

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import net.ambitious.android.kuraban.core.domain.MainDispatcherRule
import net.ambitious.android.kuraban.core.domain.model.AccountStatus
import net.ambitious.android.kuraban.core.domain.repository.FakeAuthRepository
import net.ambitious.android.kuraban.core.domain.usecase.GetAccountStatusUseCase
import net.ambitious.android.kuraban.core.domain.usecase.SignInWithGoogleUseCase
import net.ambitious.android.kuraban.core.domain.usecase.SignOutUseCase
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AccountButtonViewModelTest {
  @get:Rule
  val mainDispatcherRule = MainDispatcherRule()

  private fun createViewModel(repository: FakeAuthRepository) = AccountButtonViewModel(
    getAccountStatusUseCase = GetAccountStatusUseCase(repository),
    signInWithGoogleUseCase = SignInWithGoogleUseCase(repository),
    signOutUseCase = SignOutUseCase(repository),
  )

  private fun TestScope.keepCollectingUiState(viewModel: AccountButtonViewModel) {
    backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
      viewModel.uiState.collect()
    }
  }

  private fun successState(
    accountStatus: AccountStatus,
    signInStatus: SignInStatus = SignInStatus.READY,
  ) = AccountButtonUiState.Success(accountStatus = accountStatus, signInStatus = signInStatus)

  private fun anonymousRepository() =
    FakeAuthRepository(initialStatus = AccountStatus.SIGNED_IN_ANONYMOUSLY)

  @Test
  fun uiStateIsLoadingBeforeCollection() = runTest {
    assertEquals(AccountButtonUiState.Loading, createViewModel(FakeAuthRepository()).uiState.value)
  }

  @Test
  fun signInWithGoogleLinksTheAnonymousUser() = runTest {
    val repository = anonymousRepository()
    val viewModel = createViewModel(repository)
    keepCollectingUiState(viewModel)

    viewModel.signInWithGoogle("new-token")

    assertEquals(successState(AccountStatus.SIGNED_IN_WITH_GOOGLE), viewModel.uiState.value)
    assertEquals(FakeAuthRepository.INITIAL_USER_ID, repository.userId)
  }

  @Test
  fun signsInOnlyOnceWhenRequestedRepeatedly() = runTest {
    val repository = anonymousRepository()
    val pendingLink = CompletableDeferred<Unit>()
    repository.pendingLink = pendingLink
    val viewModel = createViewModel(repository)
    keepCollectingUiState(viewModel)

    viewModel.signInWithGoogle("new-token")
    viewModel.signInWithGoogle("new-token")

    assertEquals(
      successState(AccountStatus.SIGNED_IN_ANONYMOUSLY, SignInStatus.SIGNING_IN),
      viewModel.uiState.value,
    )
    pendingLink.complete(Unit)
    assertEquals(successState(AccountStatus.SIGNED_IN_WITH_GOOGLE), viewModel.uiState.value)
    assertEquals(1, repository.linkCount)
  }

  @Test
  fun failedSignInKeepsTheAnonymousUserAndShowsTheFailure() = runTest {
    val repository = anonymousRepository()
    repository.signInFailure = IllegalStateException()
    val viewModel = createViewModel(repository)
    keepCollectingUiState(viewModel)

    viewModel.signInWithGoogle("new-token")

    assertEquals(
      successState(AccountStatus.SIGNED_IN_ANONYMOUSLY, SignInStatus.FAILED),
      viewModel.uiState.value,
    )
  }

  @Test
  fun dismissingTheSignInFailureMakesSignInReadyAgain() = runTest {
    val viewModel = createViewModel(anonymousRepository())
    keepCollectingUiState(viewModel)
    viewModel.showSignInFailure()
    assertEquals(
      successState(AccountStatus.SIGNED_IN_ANONYMOUSLY, SignInStatus.FAILED),
      viewModel.uiState.value,
    )

    viewModel.dismissSignInFailure()

    assertEquals(successState(AccountStatus.SIGNED_IN_ANONYMOUSLY), viewModel.uiState.value)
  }

  @Test
  fun signOutSignsOutTheGoogleAccount() = runTest {
    val viewModel = createViewModel(
      FakeAuthRepository(initialStatus = AccountStatus.SIGNED_IN_WITH_GOOGLE),
    )
    keepCollectingUiState(viewModel)

    viewModel.signOut()

    assertEquals(successState(AccountStatus.SIGNED_OUT), viewModel.uiState.value)
  }
}
