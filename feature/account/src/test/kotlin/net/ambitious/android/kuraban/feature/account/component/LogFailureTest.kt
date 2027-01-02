package net.ambitious.android.kuraban.feature.account.component

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LogFailureTest {
  @Test
  fun idTokenAndEmailAddressAreRemovedFromTheStackTrace() {
    val failure = IllegalStateException(
      "user@example.com is rejected",
      IllegalArgumentException("Unable to parse eyJhbGciOiJub25lIn0.eyJzdWIiOiIxIn0.c2lnbg"),
    )

    val stackTrace = failure.stackTraceWithoutPersonalData()

    assertFalse(stackTrace.contains("user@example.com"))
    assertFalse(stackTrace.contains("eyJ"))
    assertTrue(stackTrace.contains("<email> is rejected"))
    assertTrue(stackTrace.contains("Unable to parse <ID token>"))
  }
}
