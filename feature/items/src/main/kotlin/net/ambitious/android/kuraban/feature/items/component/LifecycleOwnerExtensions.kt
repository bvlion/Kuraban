package net.ambitious.android.kuraban.feature.items.component

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner

/** 画面が表示中で、操作を受け付けられる状態か。閉じ始めた画面は false になる。 */
internal fun LifecycleOwner.isResumed(): Boolean =
  lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
