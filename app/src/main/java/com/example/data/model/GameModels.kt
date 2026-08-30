package com.example.data.model

data class PuzzleQuestion(
    val id: String,
    val questionBn: String,
    val questionEn: String,
    val category: PuzzleCategory,
    val subject: Subject,
    val minClass: Int, // 1 to 10
    val maxClass: Int, // 1 to 10
    val group: StudentGroup = StudentGroup.GENERAL,
    val difficulty: DifficultyLevel,
    val optionsBn: List<String>,
    val optionsEn: List<String>,
    val correctIndex: Int, // for MCQ, Word, Image, Logic
    val matchingPairsLeft: List<String> = emptyList(), // For Matching Puzzle
    val matchingPairsRight: List<String> = emptyList(), // For Matching Puzzle
    val explanationBn: String,
    val explanationEn: String,
    val hintBn: String,
    val hintEn: String,
    val visualEmoji: String = "",
    val memoryItems: List<String> = emptyList() // For memory games
)

data class UserProfile(
    val id: Int = 1,
    val name: String,
    val grade: Int, // 1 to 10
    val group: StudentGroup = StudentGroup.GENERAL,
    val age: Int,
    val favoriteSubject: Subject = Subject.MATH,
    val language: AppLanguage = AppLanguage.BANGLA,
    val avatarId: String = "student_boy_1",
    val themeId: String = "rainbow",
    val xp: Int = 0,
    val level: Int = 1,
    val streak: Int = 1,
    val lastActiveDate: String = "",
    val lives: Int = 5,
    val lastLifeRefillTime: Long = 0L,
    val hintsLeft: Int = 3,
    val coins: Int = 100,
    val soundEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val unlockedAvatars: List<String> = listOf("student_boy_1", "student_girl_1"),
    val unlockedThemes: List<String> = listOf("rainbow"),
    val isDarkMode: Boolean = false
) {
    fun getLevelTitle(lang: AppLanguage): String {
        return when {
            level >= 50 -> if (lang == AppLanguage.BANGLA) "নলেজ মাস্টার 👑" else "Knowledge Master 👑"
            level >= 30 -> if (lang == AppLanguage.BANGLA) "পাজল এক্সপার্ট 🧠" else "Puzzle Expert 🧠"
            level >= 20 -> if (lang == AppLanguage.BANGLA) "ব্রেন মাস্টার ⚡" else "Brain Master ⚡"
            level >= 10 -> if (lang == AppLanguage.BANGLA) "স্মার্ট প্লেয়ার 🌟" else "Smart Player 🌟"
            level >= 5 -> if (lang == AppLanguage.BANGLA) "লার্নার 📚" else "Learner 📚"
            else -> if (lang == AppLanguage.BANGLA) "বিগিনার 🚀" else "Beginner 🚀"
        }
    }

    fun xpForNextLevel(): Int {
        return level * 200
    }

    fun currentLevelProgressXP(): Int {
        val baseXPForCurrentLevel = (level - 1) * 200
        val current = (xp - baseXPForCurrentLevel).coerceAtLeast(0)
        return current.coerceAtMost(200)
    }
}

data class AchievementItem(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val descBn: String,
    val descEn: String,
    val iconEmoji: String,
    val xpReward: Int,
    val coinReward: Int,
    val targetCount: Int,
    val isUnlocked: Boolean = false,
    val currentProgress: Int = 0
)

data class SubjectStats(
    val subject: Subject,
    val totalAnswered: Int,
    val correctCount: Int
) {
    val accuracyPercent: Int
        get() = if (totalAnswered == 0) 0 else ((correctCount.toDouble() / totalAnswered) * 100).toInt()
}

data class ExamResult(
    val totalQuestions: Int = 20,
    val correctAnswers: Int,
    val scorePercentage: Int,
    val grade: String,
    val xpEarned: Int,
    val coinsEarned: Int,
    val subjectBreakdown: Map<String, Pair<Int, Int>>
)
