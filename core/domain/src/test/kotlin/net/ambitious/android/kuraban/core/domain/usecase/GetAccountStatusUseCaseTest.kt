package net.ambitious.android.kuraban.core.domain.usecase

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import net.ambitious.android.kuraban.core.domain.model.AccountStatus
import net.ambitious.android.kuraban.core.domain.repository.FakeAuthRepository
import org.junit.Assert.assertEquals
import org.junit.Test

class GetAccountStatusUseCaseTest {
  @Test
  fun returnsTheCurrentAccountStatus() = runTest {
    val repository = FakeAuthRepository(initialStatus = AccountStatus.SIGNED_IN_ANONYMOUSLY)

    assertEquals(AccountStatus.SIGNED_IN_ANONYMOUSLY, GetAccountStatusUseCase(repository)().first())
  }
}
