package net.ambitious.android.kuraban.feature.account.accountbutton

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.exceptions.GetCredentialCancellationException
import kotlin.coroutines.cancellation.CancellationException
import net.ambitious.android.kuraban.feature.account.component.logFailure

@Composable
internal fun rememberOnSignInClick(
  serverClientId: String,
  onSignIn: (idToken: String) -> Unit,
  onSignInFailure: () -> Unit,
): () -> Unit {
  val context = LocalContext.current
  val repeatedPressGuard = rememberRepeatedPressGuardWhileRunning()
  return {
    // 選ぶ画面が出る前の連打で、二重に出さない
    repeatedPressGuard {
      try {
        onSignIn(context.requestGoogleIdToken(serverClientId))
      } catch (e: CancellationException) {
        throw e
      } catch (e: GetCredentialCancellationException) {
        // 選ぶ画面を閉じただけなら、画面では知らせない
        logFailure("Google のアカウントの選択を中断", e)
      } catch (e: Exception) {
        logFailure("Google の ID トークンの取得に失敗", e)
        onSignInFailure()
      }
    }
  }
}
