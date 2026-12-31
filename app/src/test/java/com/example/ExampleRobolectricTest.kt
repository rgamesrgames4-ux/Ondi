package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.ui.studio.LivePreviewParser
import com.example.ui.studio.StudioTemplates
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun `studio launches with phone simulator and code editor and switches templates`() {
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Ondi Studio").assertIsDisplayed()
    composeTestRule.onNodeWithTag("phone_simulator_frame").assertIsDisplayed()
    composeTestRule.onNodeWithTag("studio_code_editor_input").assertIsDisplayed()
    composeTestRule.onNodeWithText("Hello Yaqoob").assertIsDisplayed()

    composeTestRule.onNodeWithTag("editor_tab_chat_list").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Whatsapp").assertIsDisplayed()

    composeTestRule.onNodeWithTag("editor_tab_web_preview").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("phone_simulator_webview").assertIsDisplayed()
  }

  @Test
  fun `live parser updates greeting badge dark mode colon syntax and html detection`() {
    val updated = LivePreviewParser.replaceStringInCode(
      StudioTemplates.ONDI_HOME_CODE,
      "greeting",
      "Hello Budi"
    )
    val toggledBadge = LivePreviewParser.toggleBooleanInCode(updated, "showBadge")
    val toggledDark = LivePreviewParser.toggleBooleanInCode(toggledBadge, "darkMode")

    val config = LivePreviewParser.parseOndiConfig(toggledDark)
    assertEquals("Hello Budi", config.greeting)
    assertFalse(config.showBadge)
    assertTrue(config.darkMode)

    val colonConfig = LivePreviewParser.parseOndiConfig(
      """
        greeting: "Halo Dunia"
        theme: "dark"
        mintColor: "#0f8"
      """.trimIndent()
    )
    assertEquals("Halo Dunia", colonConfig.greeting)
    assertTrue(colonConfig.darkMode)
    assertEquals(LivePreviewParser.parseHexColor("#00ff88"), colonConfig.mintColor)
    assertTrue(LivePreviewParser.isHtmlCode(StudioTemplates.WEB_GAME_HTML))
    assertFalse(LivePreviewParser.isHtmlCode(StudioTemplates.ONDI_HOME_CODE))

    val dirtyHtml = """
      ```html
      <!DOCTYPE html>
      <html lang="id">
      <head><meta name="viewport" content="width=device-width, initial-scale=1.0"></head>
      <body><h1>Tebak Angka</h1></body>
      </html>
      ```
      Penjelasan ekstra yang tidak boleh bocor.
    """.trimIndent()
    val cleaned = LivePreviewParser.cleanHtmlForPreview(dirtyHtml, virtualWidthPx = 360)
    assertFalse(cleaned.contains("```"))
    assertFalse(cleaned.contains("Penjelasan ekstra"))
    assertTrue(cleaned.contains("width=360"))
  }
}
