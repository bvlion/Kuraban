package net.ambitious.android.kuraban.feature.account.accountbutton

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

/** Google のアカウントを選ぶ画面を出す。[Context] には Activity を渡す。 */
internal suspend fun Context.requestGoogleIdToken(serverClientId: String): String {
  val request = GetCredentialRequest.Builder()
    .addCredentialOption(GetSignInWithGoogleOption.Builder(serverClientId).build())
    .build()
  val credential = CredentialManager.create(this).getCredential(this, request).credential
  check(
    credential is CustomCredential &&
      credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL,
  ) { "想定外の資格情報: ${credential.type}" }
  return GoogleIdTokenCredential.createFrom(credential.data).idToken
}
