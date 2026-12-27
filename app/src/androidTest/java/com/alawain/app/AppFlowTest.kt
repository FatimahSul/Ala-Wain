package com.alawain.app

import android.app.LocaleManager
import android.os.Build
import android.os.LocaleList
import android.view.View
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.core.os.LocaleListCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.alawain.app.data.Appearance
import com.alawain.app.data.ThemeName
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith

/** Drives the real app: the real activity, navigation and saved settings. */
@RunWith(AndroidJUnit4::class)
class AppFlowTest {

    /** Runs before the app opens, so every test starts in English with the default look. */
    @get:Rule(order = 0)
    val cleanStart = object : ExternalResource() {
        override fun before() = resetApp()
        override fun after() = resetApp()
    }

    @get:Rule(order = 1)
    val rule = createAndroidComposeRule<MainActivity>()

    private fun title(text: String) = rule.onNode(hasText(text) and isHeading())

    private fun tab(text: String) =
        rule.onNode(hasText(text) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))

    @Test
    fun bottomBarOpensEveryTab() {
        listOf("Activity", "Insights", "Budget").forEach { name ->
            tab(name).performClick()
            title(name).assertIsDisplayed()
            tab(name).assertIsSelected()
        }
        tab("Home").performClick()
        title("Ala Wain?").assertIsDisplayed()
    }

    @Test
    fun addScreenHidesTheBarAndCancelReturnsHome() {
        rule.onNodeWithContentDescription("Add transaction").performClick()
        title("Add transaction").assertIsDisplayed()
        tab("Home").assertDoesNotExist()

        rule.onNodeWithText("Cancel").performClick()
        title("Ala Wain?").assertIsDisplayed()
    }

    @Test
    fun chosenThemeAndAppearanceStayAfterTheScreenIsRecreated() {
        rule.onNodeWithContentDescription("Settings").performClick()
        rule.onNodeWithText("Sea").assertIsSelected()
        rule.onNodeWithText("Lavender").performClick()
        rule.onNodeWithText("Dark").performClick()

        rule.activityRule.scenario.recreate()

        title("Settings").assertIsDisplayed()
        rule.onNodeWithText("Lavender").assertIsSelected()
        rule.onNodeWithText("Dark").assertIsSelected()
    }

    @Test
    fun switchingToArabicTranslatesAndFlipsTheApp() {
        rule.onNodeWithContentDescription("Settings").performClick()
        rule.onNodeWithText("العربية").performClick()

        rule.waitUntil(timeoutMillis = 10_000) {
            rule.onAllNodesWithText("الإعدادات").fetchSemanticsNodes().isNotEmpty()
        }
        title("الإعدادات").assertIsDisplayed()
        rule.onNodeWithText("العربية").assertIsSelected()
        rule.activityRule.scenario.onActivity { activity ->
            assertEquals(View.LAYOUT_DIRECTION_RTL, activity.resources.configuration.layoutDirection)
        }
    }

    private fun resetApp() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val app = instrumentation.targetContext.applicationContext as AlaWainApplication
        runBlocking {
            app.container.settingsRepository.setTheme(ThemeName.SEA)
            app.container.settingsRepository.setAppearance(Appearance.SYSTEM)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            app.getSystemService(LocaleManager::class.java).applicationLocales = LocaleList.forLanguageTags("en")
        } else {
            instrumentation.runOnMainSync {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("en"))
            }
        }
    }
}
