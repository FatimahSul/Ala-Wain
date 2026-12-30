package com.alawain.app

import android.app.LocaleManager
import android.os.Build
import android.os.LocaleList
import android.view.View
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeTimeoutException
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.printToLog
import androidx.core.os.LocaleListCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.alawain.app.data.Appearance
import com.alawain.app.data.ThemeName
import com.alawain.app.domain.Category
import com.alawain.app.domain.Cycle
import com.alawain.app.domain.Transaction
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Drives the real app: the real activity, navigation, database and saved settings.
 * It starts by deleting every transaction in the debug app, so don't keep real data there.
 */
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
    fun entryScreenHidesTheBarAndCancelReturnsHome() {
        rule.onNodeWithContentDescription("Add transaction").performClick()
        title("New transaction").assertIsDisplayed()
        tab("Home").assertDoesNotExist()

        rule.onNodeWithText("Cancel").performClick()
        title("Ala Wain?").assertIsDisplayed()
    }

    @Test
    fun anExpenseCanBeAddedEditedDeletedAndBroughtBack() {
        tab("Activity").performClick()
        rule.onNodeWithText("Add the first one").performClick()

        // Saving too early explains what is missing.
        press("Save it")
        rule.onNodeWithText("Pick a category").assertExists()

        rule.onNodeWithContentDescription("Amount").performTextInput("45.5")
        rule.onNodeWithText("Dining").performScrollTo().performClick()
        rule.onNodeWithContentDescription("Note").performScrollTo().performTextInput("Lunch")
        press("Save it")
        waitForRow("Lunch", "45.50")

        listRow("Lunch").performClick()
        title("Edit transaction").assertIsDisplayed()
        rule.onNodeWithContentDescription("Amount").performTextReplacement("50")
        press("Save changes")
        waitForRow("Lunch", "50")

        listRow("Lunch").performClick()
        rule.onNodeWithText("Delete transaction").performScrollTo().performClick()
        waitFor("Undo")
        waitForRows(0, "Lunch")
        rule.onNodeWithText("Undo").performClick()
        waitForRow("Lunch", "50")
    }

    @Test
    fun homeShowsWhereTheMoneyWentAndFollowsThePayday() {
        rule.onNodeWithText("Add the first one").performClick()
        rule.onNodeWithContentDescription("Amount").performTextInput("90")
        rule.onNodeWithText("Transport").performScrollTo().performClick()
        press("Save it")
        waitFor("Where did it go?")
        rule.onNodeWithText("100% of spending", substring = true).assertExists()
        rule.onNodeWithText("90 went to Transport").assertExists()

        rule.onNodeWithContentDescription("Settings").performClick()
        rule.onNodeWithText("Day 1 of every month").performClick()
        rule.onNodeWithText("27").performClick()
        waitFor("Day 27 of every month")
        rule.onNodeWithText("Done").performClick()
        val cycle = Cycle.containing(LocalDate.now(), 27)
        val format = DateTimeFormatter.ofPattern("d MMMM", Locale.ENGLISH)
        waitFor("${format.format(cycle.start)} to ${format.format(cycle.end)}")
    }

    @Test
    fun aBudgetWarnsOnceAndShowsWhatIsLeft() {
        tab("Budget").performClick()
        rule.onNodeWithText("Set a budget").performClick()
        rule.onNodeWithContentDescription("Amount").performTextInput("100")
        rule.onNodeWithText("Save").performClick()
        waitFor("Change the budget")

        addExpense("85", "Transport")
        waitFor("Easy does it! 15 SAR left in your budget")
        rule.onNodeWithText("85% spent").assertExists()

        addExpense("20", "Dining")
        waitFor("You’re 5 SAR over budget")
        rule.onNodeWithText("105% spent").assertExists()
    }

    @Test
    fun insightsFollowWhatIsRecorded() {
        tab("Insights").performClick()
        waitFor("Nothing’s gone anywhere yet")

        val today = LocalDate.now()
        runBlocking {
            listOf(Category.DINING, Category.DINING, Category.DINING, Category.DINING, Category.TRANSPORT)
                .forEach { container.transactionRepository.save(expense(it, riyals = 30, today)) }
        }
        waitFor("Dining takes the lead")
        rule.onNodeWithText("150 SAR in total").assertExists()
        rule.onNodeWithText("The comparison shows up when your next cycle starts.").assertExists()

        tab("Home").performClick()
        waitFor("Dining takes the lead")
        rule.onNodeWithText("Dining takes the lead").performScrollTo().performClick()
        title("Insights").assertIsDisplayed()
    }

    @Test
    fun sampleDataFillsTheAppAndLeavesMineAlone() {
        addExpense("90", "Transport")
        waitFor("90 went to Transport")
        rule.onNodeWithContentDescription("Settings").performClick()
        rule.onNodeWithText("See it with sample data").performScrollTo().performClick()

        waitFor("This is sample data")
        rule.onNodeWithText("90 went to Transport").assertDoesNotExist()
        addExpense("7", "Health")
        tab("Insights").performClick()
        waitFor("Compared with other cycles")
        rule.onNodeWithText("The comparison shows up when your next cycle starts.").assertDoesNotExist()

        rule.onNodeWithText("Back to my data").performClick()
        waitFor("90 went to Transport")
        rule.onNodeWithText("This is sample data").assertDoesNotExist()
        rule.onNodeWithText("100% of spending", substring = true).assertExists()
    }

    @Test
    fun deletingEverythingAsksFirst() {
        addExpense("90", "Transport")
        waitFor("90 went to Transport")
        rule.onNodeWithContentDescription("Settings").performClick()
        rule.onNodeWithText("Delete all my data").performScrollTo().performClick()
        rule.onNodeWithText("Cancel").performClick()
        rule.onNodeWithText("Done").performScrollTo().performClick()
        waitFor("90 went to Transport")

        rule.onNodeWithContentDescription("Settings").performClick()
        rule.onNodeWithText("Delete all my data").performScrollTo().performClick()
        rule.onNodeWithText("Delete everything").performClick()
        waitFor("Nothing’s gone anywhere yet")
    }

    private fun expense(category: Category, riyals: Long, date: LocalDate) = Transaction(
        type = category.type,
        amountHalalas = riyals * 100,
        category = category,
        date = date,
        createdAt = 0,
    )

    @Test
    fun firstLaunchAsksOnceAndSavesTheAnswers() {
        runBlocking { container.settingsRepository.setSetupDone(false) }
        waitFor("Know where your money goes")
        rule.onNodeWithText("Payday").performScrollTo().performClick()
        press("Let’s go")
        waitFor("Type your budget, or go on without one")
        rule.onNodeWithContentDescription("What’s your monthly budget?").performScrollTo().performTextInput("4000")
        press("Let’s go")

        waitFor("Nothing’s gone anywhere yet")
        tab("Budget").performClick()
        waitFor("Change the budget")
        assertEquals(27, runBlocking { container.settingsRepository.settings.first().cycleStartDay })
    }

    @Test
    fun chosenThemeAndAppearanceStayAfterTheScreenIsRecreated() {
        rule.onNodeWithContentDescription("Settings").performClick()
        rule.onNodeWithText("Sea").assertIsSelected()
        rule.onNodeWithText("Lavender").performScrollTo().performClick()
        rule.onNodeWithText("Dark").performScrollTo().performClick()

        rule.activityRule.scenario.recreate()

        title("Settings").assertIsDisplayed()
        rule.onNodeWithText("Lavender").assertIsSelected()
        rule.onNodeWithText("Dark").assertIsSelected()
    }

    @Test
    fun switchingToArabicTranslatesAndFlipsTheApp() {
        rule.onNodeWithContentDescription("Settings").performClick()
        rule.onNodeWithText("العربية").performScrollTo().performClick()

        waitFor("الإعدادات")
        title("الإعدادات").assertIsDisplayed()
        rule.onNodeWithText("العربية").assertIsSelected()
        rule.activityRule.scenario.onActivity { activity ->
            assertEquals(View.LAYOUT_DIRECTION_RTL, activity.resources.configuration.layoutDirection)
        }
    }

    /** A row in the activity list, and not the note field, which can hold the same words. */
    private fun isListRow(vararg texts: String): SemanticsMatcher =
        texts.fold(hasClickAction() and !hasSetTextAction()) { row, text -> row and hasText(text) }

    private fun listRow(vararg texts: String) = rule.onNode(isListRow(*texts))

    /** Saving happens in the background, so the list takes a moment to follow. */
    private fun waitForRows(count: Int, vararg texts: String) = waitUntil {
        rule.onAllNodes(isListRow(*texts)).fetchSemanticsNodes().size == count
    }

    private fun waitForRow(vararg texts: String) {
        waitForRows(1, *texts)
        listRow(*texts).assertIsDisplayed()
    }

    /**
     * For the button above the keyboard. It moves while the keyboard slides in, and a finger tap would land
     * where the button used to be, so this presses the button itself.
     */
    private fun press(text: String) = rule.onNodeWithText(text).performSemanticsAction(SemanticsActions.OnClick)

    private val container: AppContainer
        get() = (InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as AlaWainApplication)
            .container

    private fun addExpense(amount: String, category: String) {
        rule.onNodeWithContentDescription("Add transaction").performClick()
        rule.onNodeWithContentDescription("Amount").performTextInput(amount)
        rule.onNodeWithText(category).performScrollTo().performClick()
        press("Save it")
    }

    private fun waitFor(text: String) = waitUntil {
        rule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
    }

    /** When time runs out, writes what was on screen to the test's log, to show why. */
    private fun waitUntil(condition: () -> Boolean) = try {
        rule.waitUntil(timeoutMillis = 10_000, condition = condition)
    } catch (timeout: ComposeTimeoutException) {
        rule.onAllNodes(isRoot()).printToLog("SCREEN")
        throw timeout
    }

    /** The debug app keeps its own data, apart from a release build on the same device. */
    private fun resetApp() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val app = instrumentation.targetContext.applicationContext as AlaWainApplication
        runBlocking {
            app.container.dataManager.deleteOwn()
            app.container.dataManager.showOwn()
            app.container.settingsRepository.setTheme(ThemeName.SEA)
            app.container.settingsRepository.setAppearance(Appearance.SYSTEM)
            app.container.settingsRepository.setCycleStartDay(1)
            app.container.settingsRepository.setBudgetAlerts(true)
            app.container.settingsRepository.setSetupDone(true)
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
