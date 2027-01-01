package net.ambitious.android.kuraban.core.domain.usecase

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import net.ambitious.android.kuraban.core.domain.model.AccountStatus
import net.ambitious.android.kuraban.core.domain.repository.FakeAuthRepository
import org.junit.Assert.assertEquals
import org.junit.Test

class SignInWithGoogleUseCaseTest {
  @Test
  fun newGoogleAccountIsLinkedToTheAnonymousUser() = runTest {
    val repository = FakeAuthRepository(initialStatus = AccountStatus.ANONYMOUS)

    SignInWithGoogleUseCase(repository)("new-token")

    assertEquals(AccountStatus.GOOGLE, repository.accountStatus.first())
    assertEquals(FakeAuthRepository.INITIAL_USER_ID, repository.userId)
  }

  @Test
  fun registeredGoogleAccountReplacesTheAnonymousUser() = runTest {
    val repository = FakeAuthRepository(
      initialStatus = AccountStatus.ANONYMOUS,
      registeredIdTokens = setOf("registered-token"),
    )

    SignInWithGoogleUseCase(repository)("registered-token")

    assertEquals(AccountStatus.GOOGLE, repository.accountStatus.first())
    assertEquals(FakeAuthRepository.REGISTERED_USER_ID, repository.userId)
  }

  @Test
  fun signedOutUserIsSignedInAnonymouslyBeforeLinking() = runTest {
    val repository = FakeAuthRepository(initialStatus = AccountStatus.SIGNED_OUT)

    SignInWithGoogleUseCase(repository)("new-token")

    assertEquals(AccountStatus.GOOGLE, repository.accountStatus.first())
    assertEquals(FakeAuthRepository.ANONYMOUS_USER_ID, repository.userId)
  }
}
