package io.github.jgfyyvzss.soarlog.ui

import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.jgfyyvzss.soarlog.MainActivity
import io.github.jgfyyvzss.soarlog.SoarLogApp
import io.github.jgfyyvzss.soarlog.data.LogbookDatabase
import io.github.jgfyyvzss.soarlog.data.LogbookRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Appendix F, Wipe all data: from the button through the sum to the confirmation, then Cancel, and nothing is
 * deleted. Wipe itself is never pressed: Android's clear would end the test process.
 */
@RunWith(AndroidJUnit4::class)
class WipeTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private lateinit var db: LogbookDatabase
    private lateinit var repo: LogbookRepository
    private lateinit var scenario: ActivityScenario<MainActivity>

    @Before fun setUp() = runBlocking {
        val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as SoarLogApp
        db = LogbookDatabase.inMemory(app)
        SoarLogApp.testDatabase = db
        repo = LogbookRepository(db)
        repo.saveGlider(null, "FQM", "Hornet", archived = false)
        repo.saveClub(null, "Test Club")
        scenario = ActivityScenario.launch(MainActivity::class.java)
    }

    @After fun tearDown() {
        scenario.close()
        db.close()
        SoarLogApp.testDatabase = null
    }

    private val question = Regex("""what is (\d+) \+ (\d+)\?""")

    /** The two numbers of the sum on screen. */
    private fun shownSum(): Pair<Int, Int> {
        val node = compose.onNodeWithText("solve this sum", substring = true).fetchSemanticsNode()
        val text = node.config[SemanticsProperties.Text].joinToString("") { it.text }
        val m = question.find(text) ?: error("no sum in \"$text\"")
        return m.groupValues[1].toInt() to m.groupValues[2].toInt()
    }

    private fun answerField(): SemanticsNodeInteraction = compose.onNode(hasSetTextAction() and hasText("Answer"))

    @Test fun cancelAfterThePuzzleDeletesNothing() {
        compose.onNodeWithContentDescription("Settings").performClick()
        compose.onNodeWithText("Wipe all data").performScrollTo().performClick()

        // The sum uses numbers from 1 to 20.
        val (a, b) = shownSum()
        assertTrue(a in 1..20 && b in 1..20)

        // A wrong answer is refused and a different sum is shown.
        answerField().performTextReplacement((a + b + 1).toString())
        compose.onNodeWithText("Continue").performClick()
        compose.onNodeWithText("That is not right. Here is a new sum.").assertExists()
        val next = shownSum()
        assertNotEquals(a to b, next)

        // The right answer opens the final confirmation.
        answerField().performTextReplacement((next.first + next.second).toString())
        compose.onNodeWithText("Continue").performClick()
        compose.onNodeWithText("Everything in the app will be deleted and the app will close.").assertExists()
        compose.onNodeWithText("Backup files in your backup folder are kept.").assertExists()
        compose.onNodeWithText("Google's Auto Backup copy is not affected.").assertExists()
        compose.onNodeWithText("Wipe").assertExists()

        // Cancel closes it, and the logbook is untouched.
        compose.onNodeWithText("Cancel").performClick()
        compose.waitUntil(5_000) {
            compose.onAllNodesWithText("Everything in the app", substring = true).fetchSemanticsNodes().isEmpty()
        }
        runBlocking {
            assertEquals(listOf("FQM"), repo.observeGliders().first().map { it.registration })
            assertEquals(listOf("Test Club"), repo.observeClubs().first().map { it.name })
        }
    }

    @Test fun cancelOnThePuzzleDeletesNothing() {
        compose.onNodeWithContentDescription("Settings").performClick()
        compose.onNodeWithText("Wipe all data").performScrollTo().performClick()
        compose.onNodeWithText("Cancel").performClick()
        compose.waitUntil(5_000) {
            compose.onAllNodesWithText("solve this sum", substring = true).fetchSemanticsNodes().isEmpty()
        }
        runBlocking { assertEquals(1, repo.observeGliders().first().size) }
    }
}
