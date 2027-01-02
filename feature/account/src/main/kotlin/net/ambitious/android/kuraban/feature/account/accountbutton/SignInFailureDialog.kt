package net.ambitious.android.kuraban.feature.account.accountbutton

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import net.ambitious.android.kuraban.feature.account.R

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun SignInFailureDialog(onDismiss: () -> Unit) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(R.string.account_sign_in_failure_dialog_title)) },
    text = { Text(stringResource(R.string.account_sign_in_failure_dialog_message)) },
    confirmButton = {
      TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) {
        Text(stringResource(R.string.account_sign_in_failure_dialog_close))
      }
    },
  )
}
