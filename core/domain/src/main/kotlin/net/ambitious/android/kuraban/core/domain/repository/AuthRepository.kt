package net.ambitious.android.kuraban.core.domain.repository

import kotlinx.coroutines.flow.Flow
import net.ambitious.android.kuraban.core.domain.model.AccountStatus
import net.ambitious.android.kuraban.core.domain.model.GoogleLinkResult

interface AuthRepository {
  /** 内容が変わるたびに流し直す。 */
  val accountStatus: Flow<AccountStatus>

  /** ログイン中なら何もしない。 */
  suspend fun signInAnonymouslyIfSignedOut()

  /**
   * ログイン中のアカウントに紐づける。ログインしていない状態では呼ばない。
   * 別のアカウントに登録済みなら何も変えずに [GoogleLinkResult.ALREADY_REGISTERED] を返す。
   */
  suspend fun linkGoogleAccount(idToken: String): GoogleLinkResult

  /** [linkGoogleAccount] が登録済みと返したアカウントに切り替える。今の利用者は引き継がない。 */
  suspend fun signInToRegisteredGoogleAccount(idToken: String)

  suspend fun signOut()
}
