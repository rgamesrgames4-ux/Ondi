package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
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
  fun `home screen renders greeting bento cards and seeded chats`() {
    composeTestRule.waitUntil(timeoutMillis = 5_000L) {
      composeTestRule.onAllNodes(androidx.compose.ui.test.hasText("How my reading time changed"))
        .fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithText("Hello Yaqoob").assertIsDisplayed()
    composeTestRule.onNodeWithTag("card_talk_with_ondi").assertIsDisplayed()
    composeTestRule.onNodeWithTag("card_new_chat").assertIsDisplayed()
    composeTestRule.onNodeWithTag("card_search_by_image").assertIsDisplayed()
    composeTestRule.onNodeWithTag("prompt_input_field").assertIsDisplayed()
    composeTestRule.onNodeWithText("How my reading time changed").assertIsDisplayed()
    composeTestRule.onNodeWithText("Ideas for a rainy Sunday").assertIsDisplayed()
  }
}
