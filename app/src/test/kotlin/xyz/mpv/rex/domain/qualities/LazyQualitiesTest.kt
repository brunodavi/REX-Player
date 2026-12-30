package xyz.mpv.rex.domain.qualities

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LazyQualitiesTest {
  @Test
  fun `qualities url appends the convention suffix`() {
    assertEquals(
      "http://127.0.0.1:37263/ep/1/qualities",
      LazyQualities.qualitiesUrl("http://127.0.0.1:37263/ep/1"),
    )
    assertEquals(
      "http://127.0.0.1:37263/ep/1/qualities",
      LazyQualities.qualitiesUrl("http://127.0.0.1:37263/ep/1/"),
    )
  }

  @Test
  fun `parses labels heights and relative urls`() {
    val body =
      """
      [{"label":"HD","height":720,"url":"/ep/1/q/0"},
       {"label":"SD","height":480,"url":"/ep/1/q/1"}]
      """.trimIndent()
    val qualities = LazyQualities.parse(body, "http://127.0.0.1:37263/ep/1")
    assertEquals(2, qualities.size)
    assertEquals("HD", qualities[0].label)
    assertEquals(720, qualities[0].height)
    assertEquals("http://127.0.0.1:37263/ep/1/q/0", qualities[0].videoUrl)
    assertEquals("SD", qualities[1].label)
    assertEquals("http://127.0.0.1:37263/ep/1/q/1", qualities[1].videoUrl)
  }

  @Test
  fun `missing label and height fall back to defaults`() {
    val qualities =
      LazyQualities.parse(
        """[{"url":"/ep/2/q/0"}]""",
        "http://127.0.0.1:37263/ep/2",
      )
    assertEquals("Server 1", qualities[0].label)
    assertEquals(0, qualities[0].height)
  }

  @Test
  fun `empty list parses to no qualities`() {
    assertTrue(
      LazyQualities.parse("[]", "http://127.0.0.1:37263/ep/1").isEmpty(),
    )
  }
}
