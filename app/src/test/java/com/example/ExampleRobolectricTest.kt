package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.ui.AuthScreen
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("نمو بلس", appName)
  }

  @Test
  fun `auth screen displays modern google sign in controls and instant studio access`() {
    var authSucceeded = false
    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = true) {
        AuthScreen(
          onAuthSuccess = { authSucceeded = true },
          isDarkTheme = true,
          onToggleTheme = {}
        )
      }
    }

    composeTestRule.onNodeWithTag("auth_theme_toggle").assertIsDisplayed()
    composeTestRule.onNodeWithTag("auth_login_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("google_sign_in_button").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("instant_studio_access_button").performScrollTo().assertIsDisplayed()
  }
}
