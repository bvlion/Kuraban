package net.ambitious.android.kuraban.feature.items.list

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import net.ambitious.android.kuraban.core.domain.model.ShareStatus
import net.ambitious.android.kuraban.feature.items.R

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ItemShareButton(
  itemName: String,
  shareStatus: ShareStatus,
  onClick: () -> Unit,
) {
  IconButton(onClick = onClick, shapes = IconButtonDefaults.shapes()) {
    when (shareStatus) {
      ShareStatus.NOT_SHARED -> Icon(
        painter = painterResource(R.drawable.ic_share),
        contentDescription = stringResource(R.string.items_share_item, itemName),
      )
      ShareStatus.SHARED -> CheckedShareIcon(
        contentDescription = stringResource(R.string.items_clear_share_check, itemName),
      )
    }
  }
}

@Composable
private fun CheckedShareIcon(contentDescription: String) {
  Box(contentAlignment = Alignment.Center) {
    Icon(
      painter = painterResource(R.drawable.ic_share),
      contentDescription = contentDescription,
      // 無効状態（38%）に見えない濃さにする
      tint = LocalContentColor.current.copy(alpha = 0.5f),
    )
    Icon(
      painter = painterResource(R.drawable.ic_check),
      contentDescription = null,
      // 下の共有のアイコン（24dp）に埋もれない大きさにする
      modifier = Modifier.size(40.dp),
      // 押せると分かるように、操作する部品の色にする
      tint = MaterialTheme.colorScheme.primary,
    )
  }
}
