package net.ambitious.android.kuraban.core.ui

// 回転などで購読が一瞬途切れても読み直さない猶予。5秒は公式のガイドやサンプルの慣習値
// https://developer.android.com/topic/libraries/architecture/coroutines
const val UI_STATE_STOP_TIMEOUT_MILLIS = 5_000L
