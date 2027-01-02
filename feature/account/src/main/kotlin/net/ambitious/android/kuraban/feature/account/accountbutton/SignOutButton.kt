package net.ambitious.android.kuraban.feature.account.accountbutton

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import net.ambitious.android.kuraban.feature.account.R

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun SignOutButton(onSignOut: () -> Unit) {
  var isConfirming by rememberSaveable { mutableStateOf(false) }

  IconButton(onClick = { isConfirming = true }, shapes = IconButtonDefaults.shapes()) {
    Icon(
      painter = painterResource(R.drawable.ic_logout),
      contentDescription = stringResource(R.string.account_sign_out),
    )
  }
  if (isConfirming) {
    SignOutConfirmationDialog(
      onConfirmClick = {
        isConfirming = false
        onSignOut()
      },
      onDismiss = { isConfirming = false },
    )
  }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SignOutConfirmationDialog(
  onConfirmClick: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(R.string.account_sign_out_dialog_title)) },
    confirmButton = {
      TextButton(onClick = onConfirmClick, shapes = ButtonDefaults.shapes()) {
        Text(stringResource(R.string.account_sign_out))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) {
        Text(stringResource(R.string.account_sign_out_dialog_cancel))
      }
    },
  )
}
