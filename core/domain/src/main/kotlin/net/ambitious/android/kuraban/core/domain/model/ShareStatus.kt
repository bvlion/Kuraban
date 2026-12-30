package net.ambitious.android.kuraban.core.domain.model

/**
 * 商品の共有のチェック。共有ボタンを押したら付ける。共有先を選んだかは問わない。
 * 手動で外すか、ストックを「あり」に切り替えると外れる。
 */
enum class ShareStatus {
  NOT_SHARED,
  SHARED,
}
