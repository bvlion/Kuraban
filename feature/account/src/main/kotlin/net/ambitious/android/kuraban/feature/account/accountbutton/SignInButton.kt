package net.ambitious.android.kuraban.feature.account.accountbutton

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import net.ambitious.android.kuraban.feature.account.R

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun SignInButton(
  enabled: Boolean,
  onClick: () -> Unit,
) {
  IconButton(onClick = onClick, shapes = IconButtonDefaults.shapes(), enabled = enabled) {
    Icon(
      painter = painterResource(R.drawable.ic_login),
      contentDescription = stringResource(R.string.account_sign_in),
    )
  }
}
