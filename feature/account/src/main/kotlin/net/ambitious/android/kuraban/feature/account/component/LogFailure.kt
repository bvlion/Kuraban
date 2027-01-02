package net.ambitious.android.kuraban.feature.account.component

import android.util.Log

private const val LOG_TAG = "Account"

private val EMAIL_ADDRESS = Regex("""[^\s@<>()\[\]:,;"]+@[\w-]+(\.[\w-]+)+""")

// ID トークン（JWT）は、{" を Base64 にした eyJ で始まる
private val ID_TOKEN = Regex("""eyJ[\w-]+(\.[\w-]*)*""")

internal fun logFailure(message: String, failure: Throwable) {
  Log.w(LOG_TAG, "$message\n${failure.stackTraceWithoutPersonalData()}")
}

// 例外の文言に何が入るかは決まっていないので、ログに出す前に伏せる
internal fun Throwable.stackTraceWithoutPersonalData(): String =
  stackTraceToString().replace(ID_TOKEN, "<ID token>").replace(EMAIL_ADDRESS, "<email>")
