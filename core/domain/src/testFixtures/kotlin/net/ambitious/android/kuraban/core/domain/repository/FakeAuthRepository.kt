package net.ambitious.android.kuraban.core.domain.repository

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import net.ambitious.android.kuraban.core.domain.model.AccountStatus
import net.ambitious.android.kuraban.core.domain.model.GoogleLinkResult

class FakeAuthRepository(
  initialStatus: AccountStatus = AccountStatus.SIGNED_OUT,
  private val registeredIdTokens: Set<String> = emptySet(),
) : AuthRepository {
  private val status = MutableStateFlow(initialStatus)

  override val accountStatus: Flow<AccountStatus> = status

  /** データを引き継げたかを確かめるための、ログイン中のアカウントの id。 */
  var userId: String? = if (initialStatus == AccountStatus.SIGNED_OUT) null else INITIAL_USER_ID
    private set

  /** 設定すると、ログインがこの例外で失敗する。 */
  var signInFailure: Exception? = null

  /** 設定すると、匿名ログインは完了させるまで終わらない。 */
  var pendingAnonymousSignIn: CompletableDeferred<Unit>? = null

  /** 設定すると、紐づけは完了させるまで終わらない。 */
  var pendingLink: CompletableDeferred<Unit>? = null

  var linkCount = 0
    private set

  var anonymousSignInCount = 0
    private set

  override suspend fun signInAnonymouslyIfSignedOut() {
    if (userId != null) return
    anonymousSignInCount++
    pendingAnonymousSignIn?.await()
    throwIfSignInFails()
    userId = ANONYMOUS_USER_ID
    status.value = AccountStatus.SIGNED_IN_ANONYMOUSLY
  }

  override suspend fun linkGoogleAccount(idToken: String): GoogleLinkResult {
    checkNotNull(userId)
    linkCount++
    pendingLink?.await()
    throwIfSignInFails()
    if (idToken in registeredIdTokens) return GoogleLinkResult.ALREADY_REGISTERED
    status.value = AccountStatus.SIGNED_IN_WITH_GOOGLE
    return GoogleLinkResult.LINKED
  }

  override suspend fun signInToRegisteredGoogleAccount(idToken: String) {
    throwIfSignInFails()
    userId = REGISTERED_USER_ID
    status.value = AccountStatus.SIGNED_IN_WITH_GOOGLE
  }

  override suspend fun signOut() {
    userId = null
    status.value = AccountStatus.SIGNED_OUT
  }

  private fun throwIfSignInFails() {
    signInFailure?.let { throw it }
  }

  companion object {
    const val INITIAL_USER_ID = "initial-user"
    const val ANONYMOUS_USER_ID = "anonymous-user"
    const val REGISTERED_USER_ID = "registered-user"
  }
}
