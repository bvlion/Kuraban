package net.ambitious.android.kuraban.feature.items.component

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner

/** 閉じ始めた画面や隠れ始めた画面は、まだ押せても false になる。 */
internal fun LifecycleOwner.isResumed(): Boolean =
  lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
