package net.ambitious.android.kuraban.core.domain.usecase

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import net.ambitious.android.kuraban.core.domain.model.AccountStatus
import net.ambitious.android.kuraban.core.domain.repository.AuthRepository

class GetAccountStatusUseCase @Inject constructor(
  private val authRepository: AuthRepository,
) {
  operator fun invoke(): Flow<AccountStatus> = authRepository.accountStatus
}
