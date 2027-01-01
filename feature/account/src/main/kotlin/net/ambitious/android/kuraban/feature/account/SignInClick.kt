package net.ambitious.android.kuraban.feature.account

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.exceptions.GetCredentialCancellationException
import kotlin.coroutines.cancellation.CancellationException

@Composable
internal fun rememberOnSignInClick(
  serverClientId: String,
  onSignIn: (idToken: String) -> Unit,
  onSignInFailure: () -> Unit,
): () -> Unit {
  val context = LocalContext.current
  val launchIfIdle = rememberLaunchIfIdle()
  return {
    // 選ぶ画面が出る前の連打で、二重に出さない
    launchIfIdle {
      try {
        onSignIn(context.requestGoogleIdToken(serverClientId))
      } catch (e: CancellationException) {
        throw e
      } catch (_: GetCredentialCancellationException) {
        // 選ぶ画面を閉じただけなので、何もしない
      } catch (_: Exception) {
        onSignInFailure()
      }
    }
  }
}
