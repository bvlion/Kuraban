package net.ambitious.android.kuraban.core.domain.usecase

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import net.ambitious.android.kuraban.core.domain.model.AccountStatus
import net.ambitious.android.kuraban.core.domain.repository.FakeAuthRepository
import org.junit.Assert.assertEquals
import org.junit.Test

class SignInAnonymouslyIfSignedOutUseCaseTest {
  @Test
  fun signedOutUserSignsInAnonymously() = runTest {
    val repository = FakeAuthRepository(initialStatus = AccountStatus.SIGNED_OUT)

    SignInAnonymouslyIfSignedOutUseCase(repository)()

    assertEquals(AccountStatus.SIGNED_IN_ANONYMOUSLY, repository.accountStatus.first())
  }

  @Test
  fun googleAccountStaysSignedIn() = runTest {
    val repository = FakeAuthRepository(initialStatus = AccountStatus.SIGNED_IN_WITH_GOOGLE)

    SignInAnonymouslyIfSignedOutUseCase(repository)()

    assertEquals(AccountStatus.SIGNED_IN_WITH_GOOGLE, repository.accountStatus.first())
    assertEquals(FakeAuthRepository.INITIAL_USER_ID, repository.userId)
  }
}
