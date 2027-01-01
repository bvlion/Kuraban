package net.ambitious.android.kuraban.feature.items.list

import androidx.compose.runtime.Composable
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.model.ShareStatus

@Composable
internal fun rememberOnShareClick(
  onShare: (item: Item) -> Unit,
  onClearShareCheck: (itemId: String) -> Unit,
): (item: Item) -> Unit {
  val repeatedPressGuard = rememberRepeatedPressGuard()
  return { item ->
    repeatedPressGuard(item.id) {
      when (item.shareStatus) {
        ShareStatus.NOT_SHARED -> onShare(item)
        ShareStatus.SHARED -> onClearShareCheck(item.id)
      }
    }
  }
}
