package net.ambitious.android.kuraban.feature.items.list

import android.content.Context
import android.content.Intent

internal fun Context.shareText(text: String) {
  val sendIntent = Intent(Intent.ACTION_SEND)
    .setType("text/plain")
    .putExtra(Intent.EXTRA_TEXT, text)
  startActivity(Intent.createChooser(sendIntent, null))
}
