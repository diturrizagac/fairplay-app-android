package com.iturrizaga.fairplay

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.material3.Text
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Locale

/**
 * Regression: tapping the birth date button crashed because the date picker dialog
 * received a locale-configured context that is not an Activity. Dialogs need the Activity,
 * so LocalActivity must resolve inside the app's locale provider.
 */
@RunWith(AndroidJUnit4::class)
class LocalizedContentTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun activityIsAvailableForDialogsUnderLocalizedContent() {
        composeRule.setContent {
            LocalizedContent(locale = Locale("es", "PE")) {
                val activity = LocalActivity.current
                Text(text = if (activity != null) "ACTIVITY_AVAILABLE" else "ACTIVITY_MISSING")
            }
        }

        composeRule.onNodeWithText("ACTIVITY_AVAILABLE").assertExists()
    }
}
