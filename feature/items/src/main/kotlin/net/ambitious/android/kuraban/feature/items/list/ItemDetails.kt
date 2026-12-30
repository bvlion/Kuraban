package net.ambitious.android.kuraban.feature.items.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import net.ambitious.android.kuraban.core.domain.model.ShareStatus
import net.ambitious.android.kuraban.feature.items.R

/** 一覧の行で商品名の下に出す、購入場所と共有のチェック。 */
@Composable
internal fun ItemDetails(
  purchasePlace: String?,
  shareStatus: ShareStatus,
) {
  Column {
    if (purchasePlace != null) {
      Text(purchasePlace)
    }
    if (shareStatus == ShareStatus.SHARED) {
      SharedCheck()
    }
  }
}

@Composable
private fun SharedCheck() {
  val color = MaterialTheme.colorScheme.primary
  Row(
    horizontalArrangement = Arrangement.spacedBy(4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      painter = painterResource(R.drawable.ic_check),
      // 隣の文字で伝わるので、読み上げない
      contentDescription = null,
      modifier = Modifier.size(16.dp),
      tint = color,
    )
    Text(text = stringResource(R.string.items_shared), color = color)
  }
}
