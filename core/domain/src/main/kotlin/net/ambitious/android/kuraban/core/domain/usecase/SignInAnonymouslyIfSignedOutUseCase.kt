package net.ambitious.android.kuraban.core.domain.usecase

import javax.inject.Inject
import net.ambitious.android.kuraban.core.domain.repository.AuthRepository

class SignInAnonymouslyIfSignedOutUseCase @Inject constructor(
  private val authRepository: AuthRepository,
) {
  suspend operator fun invoke() {
    authRepository.signInAnonymouslyIfSignedOut()
  }
}
