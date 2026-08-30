package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.*
import com.example.data.repository.DefaultAchievements
import com.example.data.repository.DefaultQuestionsBank
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("ছোট্ট পাজল", appName)
    }

    @Test
    fun `test user profile xp and level calculations`() {
        val profile = UserProfile(
            name = "Alex",
            grade = 5,
            group = StudentGroup.GENERAL,
            age = 10,
            xp = 450,
            level = 3
        )

        assertEquals("বিগিনার 🚀", profile.getLevelTitle(AppLanguage.BANGLA))
        assertEquals(50, profile.currentLevelProgressXP())
        assertEquals(600, profile.xpForNextLevel())

        val higherProfile = profile.copy(level = 6)
        assertEquals("লার্নার 📚", higherProfile.getLevelTitle(AppLanguage.BANGLA))
    }

    @Test
    fun `test default questions bank coverage`() {
        val questions = DefaultQuestionsBank.questions
        assertTrue("Questions bank should have questions", questions.isNotEmpty())

        val mathQuestions = questions.filter { it.subject == Subject.MATH }
        val scienceQuestions = questions.filter { it.subject == Subject.SCIENCE || it.subject == Subject.PHYSICS || it.subject == Subject.CHEMISTRY || it.subject == Subject.BIOLOGY }
        
        assertTrue("Math questions should exist", mathQuestions.isNotEmpty())
        assertTrue("Science questions should exist", scienceQuestions.isNotEmpty())

        // Check matching puzzles
        val matchingQuestions = questions.filter { it.category == PuzzleCategory.MATCHING_PUZZLE }
        assertTrue("Matching questions should have pairs", matchingQuestions.isNotEmpty())
    }

    @Test
    fun `test default achievements integrity`() {
        val achievements = DefaultAchievements.getAll()
        assertEquals(9, achievements.size)
        assertTrue(achievements.any { it.id == "first_puzzle" })
        assertTrue(achievements.any { it.id == "streak_7" })
    }
}
