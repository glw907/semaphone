package com.semaphone.home

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LayoutTest {
  @Test
  fun readsEveryKindOfLine() {
    val layout =
      parseLayout("home com.android.dialer Phone\nname net.thunderbird.android My Mail\n\nhide org.lineageos.jelly\n")
    assertEquals(
      Layout(
        listOf(Entry("com.android.dialer", "Phone")),
        mapOf("net.thunderbird.android" to "My Mail"),
        setOf("org.lineageos.jelly"),
      ),
      layout,
    )
  }

  @Test
  fun rejectsTheWholeLayoutForOneBadLine() {
    val good = "home com.android.dialer Phone\n"
    val bad =
      listOf(
        "",
        "hide org.lineageos.jelly",
        good + "home com.android.messaging",
        good + "home notapackage Name",
        good + "hide a.b extra",
        good + "move a.b Name",
        good + good,
        (1..7).joinToString("\n") { "home a.b$it Name" },
      )
    for (text in bad) assertNull(text, parseLayout(text))
  }
}
