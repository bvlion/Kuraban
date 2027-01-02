package net.ambitious.android.kuraban.core.data.repository

import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.exceptions.ClearCredentialException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import net.ambitious.android.kuraban.core.domain.model.AccountStatus
import net.ambitious.android.kuraban.core.domain.model.GoogleLinkResult
import net.ambitious.android.kuraban.core.domain.repository.AuthRepository

private const val LOG_TAG = "FirebaseAuthRepository"

@Singleton
internal class FirebaseAuthRepository @Inject constructor(
  private val firebaseAuth: FirebaseAuth,
  @ApplicationContext private val context: Context,
) : AuthRepository {
  // 匿名ログインが後から終わると Google のログインを上書きし得るので、順番に実行する
  private val mutex = Mutex()

  // AuthStateListener は同じユーザーへの紐づけを通知するとは限らないので、トークンの変化を受ける
  override val accountStatus: Flow<AccountStatus> = callbackFlow {
    val listener = FirebaseAuth.IdTokenListener { auth ->
      trySend(auth.currentUser.toAccountStatus())
    }
    firebaseAuth.addIdTokenListener(listener)
    awaitClose { firebaseAuth.removeIdTokenListener(listener) }
  }.distinctUntilChanged()

  override suspend fun signInAnonymouslyIfSignedOut() {
    mutex.withLock {
      if (firebaseAuth.currentUser == null) {
        firebaseAuth.signInAnonymously().await()
      }
    }
  }

  override suspend fun linkGoogleAccount(idToken: String): GoogleLinkResult = mutex.withLock {
    val currentUser = checkNotNull(firebaseAuth.currentUser)
    try {
      currentUser.linkWithCredential(GoogleAuthProvider.getCredential(idToken, null)).await()
      GoogleLinkResult.LINKED
    } catch (_: FirebaseAuthUserCollisionException) {
      GoogleLinkResult.ALREADY_REGISTERED
    }
  }

  override suspend fun signInToRegisteredGoogleAccount(idToken: String) {
    mutex.withLock {
      firebaseAuth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).await()
    }
  }

  override suspend fun signOut() {
    mutex.withLock {
      firebaseAuth.signOut()
      try {
        CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
      } catch (e: ClearCredentialException) {
        // Firebase からはログアウト済みなので、失敗にはしない
        Log.w(LOG_TAG, "資格情報の状態を消せなかった: ${e.type}")
      }
    }
  }

  private fun FirebaseUser?.toAccountStatus(): AccountStatus = when {
    this == null -> AccountStatus.SIGNED_OUT
    isAnonymous -> AccountStatus.SIGNED_IN_ANONYMOUSLY
    else -> AccountStatus.SIGNED_IN_WITH_GOOGLE
  }
}
