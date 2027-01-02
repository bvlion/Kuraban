package net.ambitious.android.kuraban.feature.account.anonymoussignin

import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.window.DialogProperties
import net.ambitious.android.kuraban.feature.account.R

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun AnonymousSignInFailureDialog(
  retryStatus: RetryStatus,
  onRetryClick: () -> Unit,
) {
  // 利用者の id がないまま使えないように、閉じる手段は置かない
  AlertDialog(
    onDismissRequest = {},
    properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
    title = { Text(stringResource(R.string.account_anonymous_sign_in_failure_dialog_title)) },
    text = { Text(stringResource(R.string.account_anonymous_sign_in_failure_dialog_message)) },
    confirmButton = {
      TextButton(
        onClick = onRetryClick,
        shapes = ButtonDefaults.shapes(),
        enabled = retryStatus == RetryStatus.READY,
      ) {
        when (retryStatus) {
          RetryStatus.READY ->
            Text(stringResource(R.string.account_anonymous_sign_in_failure_dialog_retry))
          RetryStatus.RETRYING ->
            LoadingIndicator(modifier = Modifier.size(ButtonDefaults.MediumIconSize))
        }
      }
    },
  )
}
