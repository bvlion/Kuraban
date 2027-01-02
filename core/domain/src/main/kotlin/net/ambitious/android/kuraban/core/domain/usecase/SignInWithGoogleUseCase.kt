package net.ambitious.android.kuraban.core.domain.usecase

import javax.inject.Inject
import net.ambitious.android.kuraban.core.domain.model.GoogleLinkResult
import net.ambitious.android.kuraban.core.domain.repository.AuthRepository

class SignInWithGoogleUseCase @Inject constructor(
  private val authRepository: AuthRepository,
) {
  suspend operator fun invoke(idToken: String) {
    // 匿名ログインがまだでも、紐づけ先を用意する
    authRepository.signInAnonymouslyIfSignedOut()
    // 紐づけると、匿名で使っていたデータをそのまま引き継げる
    if (authRepository.linkGoogleAccount(idToken) == GoogleLinkResult.ALREADY_REGISTERED) {
      authRepository.signInToRegisteredGoogleAccount(idToken)
    }
  }
}
