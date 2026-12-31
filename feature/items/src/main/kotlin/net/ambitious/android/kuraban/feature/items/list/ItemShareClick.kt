package net.ambitious.android.kuraban.feature.items.list

import androidx.compose.runtime.Composable
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.model.ShareStatus

/**
 * 共有ボタンを押したときに呼ぶ関数を返す。共有していない商品は [onShare] を呼ぶ。
 * 共有済みの商品は [onClearShareCheck] を呼び、共有はしない。
 */
@Composable
internal fun rememberOnShareClick(
  onShare: (item: Item) -> Unit,
  onClearShareCheck: (itemId: String) -> Unit,
): (item: Item) -> Unit {
  // 同じ商品を素早く2回押すと、付けたチェックがすぐ外れたり、外した直後に共有されたりする。
  // そうならないように、商品ごとに受け付ける押下を絞る
  val runIfPressAccepted = rememberRunIfPressAccepted()
  return { item ->
    runIfPressAccepted(item.id) {
      when (item.shareStatus) {
        ShareStatus.NOT_SHARED -> onShare(item)
        ShareStatus.SHARED -> onClearShareCheck(item.id)
      }
    }
  }
}
