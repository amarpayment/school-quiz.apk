package com.example.data.repository

import android.content.Context
import com.example.data.firebase.FirestoreSyncManager
import com.example.data.local.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.*

class GameRepository(context: Context) {
    private val database = AppDatabase.getDatabase(context)
    private val dao = database.appDao()
    val firestoreSyncManager = FirestoreSyncManager()

    val userProfile: Flow<UserProfile?> = dao.getUserProfile().map { entity ->
        entity?.let { mapEntityToProfile(it) }
    }

    val subjectStats: Flow<List<SubjectStats>> = dao.getAllSubjectStats().map { entities ->
        entities.map { entity ->
            val sub = Subject.entries.find { it.id == entity.subjectId } ?: Subject.GENERAL_KNOWLEDGE
            SubjectStats(sub, entity.totalAnswered, entity.correctCount)
        }
    }

    val achievements: Flow<List<AchievementItem>> = dao.getAllAchievements().map { entities ->
        val defaultList = DefaultAchievements.getAll()
        defaultList.map { defaultItem ->
            val found = entities.find { it.id == defaultItem.id }
            if (found != null) {
                defaultItem.copy(isUnlocked = found.isUnlocked, currentProgress = found.currentProgress)
            } else {
                defaultItem
            }
        }
    }

    val customQuestions: Flow<List<PuzzleQuestion>> = dao.getAllCustomQuestions().map { entities ->
        entities.map { mapEntityToQuestion(it) }
    }

    val quizHistory: Flow<List<QuizHistoryEntity>> = dao.getAllQuizHistory()

    suspend fun saveQuizHistory(history: QuizHistoryEntity) {
        dao.insertQuizHistory(history)
    }

    suspend fun clearQuizHistory() {
        dao.clearQuizHistory()
    }

    fun getTodayKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    fun getDailyChallenge(): Flow<DailyChallengeEntity?> {
        return dao.getDailyChallenge(getTodayKey())
    }

    suspend fun initializeOrGetProfile(): UserProfile {
        val existing = dao.getUserProfileOnce()
        if (existing != null) {
            return mapEntityToProfile(existing)
        }
        val initial = UserProfile(
            id = 1,
            name = "",
            grade = 3,
            group = StudentGroup.GENERAL,
            age = 8,
            favoriteSubject = Subject.MATH,
            language = AppLanguage.BANGLA,
            avatarId = "student_boy_1",
            themeId = "rainbow",
            xp = 0,
            level = 1,
            streak = 1,
            lastActiveDate = getTodayKey(),
            lives = 5,
            lastLifeRefillTime = System.currentTimeMillis(),
            hintsLeft = 3,
            coins = 100
        )
        dao.insertOrUpdateProfile(mapProfileToEntity(initial))
        return initial
    }

    suspend fun saveProfile(profile: UserProfile) {
        dao.insertOrUpdateProfile(mapProfileToEntity(profile))
        try {
            firestoreSyncManager.syncProfileToCloud(profile)
        } catch (_: Exception) {
            // Background sync best effort
        }
    }

    suspend fun syncWithCloud(): UserProfile? {
        val cloudProfile = firestoreSyncManager.fetchProfileFromCloud()
        val localProfile = dao.getUserProfileOnce()?.let { mapEntityToProfile(it) }

        if (cloudProfile != null) {
            // Merge progress (taking highest XP and coins)
            val merged = if (localProfile != null) {
                if (cloudProfile.xp >= localProfile.xp) {
                    cloudProfile.copy(
                        unlockedAvatars = (cloudProfile.unlockedAvatars + localProfile.unlockedAvatars).distinct(),
                        unlockedThemes = (cloudProfile.unlockedThemes + localProfile.unlockedThemes).distinct()
                    )
                } else {
                    localProfile.copy(
                        unlockedAvatars = (localProfile.unlockedAvatars + cloudProfile.unlockedAvatars).distinct(),
                        unlockedThemes = (localProfile.unlockedThemes + cloudProfile.unlockedThemes).distinct()
                    )
                }
            } else {
                cloudProfile
            }
            dao.insertOrUpdateProfile(mapProfileToEntity(merged))
            firestoreSyncManager.syncProfileToCloud(merged)
            return merged
        } else if (localProfile != null) {
            firestoreSyncManager.syncProfileToCloud(localProfile)
            return localProfile
        }
        return null
    }

    suspend fun updateStreak(currentProfile: UserProfile): UserProfile {
        val today = getTodayKey()
        val lastDate = currentProfile.lastActiveDate
        if (lastDate.isEmpty()) {
            val updated = currentProfile.copy(streak = 1, lastActiveDate = today)
            saveProfile(updated)
            return updated
        }
        if (lastDate == today) {
            return currentProfile
        }

        // Check if yesterday
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val yesterday = sdf.format(cal.time)

        val newStreak = if (lastDate == yesterday) currentProfile.streak + 1 else 1
        val updated = currentProfile.copy(streak = newStreak, lastActiveDate = today, hintsLeft = 3)
        saveProfile(updated)
        return updated
    }

    suspend fun getQuestionsForStudent(
        profile: UserProfile,
        category: PuzzleCategory? = null,
        subject: Subject? = null,
        mode: GameMode = GameMode.PRACTICE
    ): List<PuzzleQuestion> {
        val allQuestions = DefaultQuestionsBank.questions.toMutableList()
        val custom = dao.getAllCustomQuestions().firstOrNull() ?: emptyList()
        allQuestions.addAll(custom.map { mapEntityToQuestion(it) })

        val grade = profile.grade
        val group = profile.group

        var filtered = allQuestions.filter { q ->
            val gradeMatch = grade in q.minClass..q.maxClass || (grade <= 3 && q.minClass <= 3) || (grade in 4..6 && q.minClass in 4..6) || (grade >= 7 && q.minClass >= 6)
            val groupMatch = if (grade >= 9 && q.group != StudentGroup.GENERAL) {
                q.group == group || q.group == StudentGroup.GENERAL
            } else {
                q.group == StudentGroup.GENERAL
            }
            gradeMatch && groupMatch
        }

        if (category != null) {
            filtered = filtered.filter { it.category == category }
        }

        if (subject != null) {
            filtered = filtered.filter { it.subject == subject }
        }

        if (filtered.isEmpty()) {
            filtered = allQuestions
        }

        return filtered.shuffled()
    }

    suspend fun recordAnswerResult(
        profile: UserProfile,
        question: PuzzleQuestion,
        isCorrect: Boolean,
        timeTakenSeconds: Int,
        usedHint: Boolean,
        comboStreak: Int
    ): Pair<UserProfile, Int> { // returns Pair(updatedProfile, xpEarned)
        var xpEarned = 0
        var coinsEarned = 0

        if (isCorrect) {
            // XP Calculation
            val baseXP = question.difficulty.baseXP
            val speedBonus = if (timeTakenSeconds < 10) 10 else if (timeTakenSeconds < 20) 5 else 0
            val comboBonus = (comboStreak * 5).coerceAtMost(30)
            xpEarned = baseXP + speedBonus + comboBonus
            coinsEarned = (xpEarned / 5).coerceAtLeast(2)
        }

        val newXP = profile.xp + xpEarned
        val newLevel = (newXP / 200) + 1
        val newCoins = profile.coins + coinsEarned
        val newLives = if (!isCorrect) (profile.lives - 1).coerceAtLeast(0) else profile.lives

        val updatedProfile = profile.copy(
            xp = newXP,
            level = newLevel,
            coins = newCoins,
            lives = newLives
        )
        saveProfile(updatedProfile)

        // Update subject stats
        val currentStat = dao.getSubjectStat(question.subject.id)
        val newTotal = (currentStat?.totalAnswered ?: 0) + 1
        val newCorrect = (currentStat?.correctCount ?: 0) + (if (isCorrect) 1 else 0)
        dao.updateSubjectStat(SubjectStatEntity(question.subject.id, newTotal, newCorrect))

        // Update daily challenge
        val todayKey = getTodayKey()
        if (isCorrect) {
            val daily = dao.getDailyChallenge(todayKey).firstOrNull()
            val currentSolved = daily?.solvedCount ?: 0
            dao.updateDailyChallenge(
                DailyChallengeEntity(
                    dateKey = todayKey,
                    solvedCount = currentSolved + 1,
                    targetCount = 10,
                    isClaimed = daily?.isClaimed ?: false
                )
            )
        }

        // Check Achievements
        checkAndUnlockAchievements(updatedProfile, newCorrect, question.subject)

        return Pair(updatedProfile, xpEarned)
    }

    private suspend fun checkAndUnlockAchievements(profile: UserProfile, totalSubjectCorrect: Int, subject: Subject) {
        if (profile.xp >= 20) {
            dao.updateAchievement(AchievementEntity("first_puzzle", true, 1))
        }
        if (profile.xp >= 150) {
            dao.updateAchievement(AchievementEntity("ten_correct", true, 10))
        }
        if (profile.xp >= 800) {
            dao.updateAchievement(AchievementEntity("fifty_correct", true, 50))
        }
        if (profile.streak >= 3) {
            dao.updateAchievement(AchievementEntity("streak_3", true, 3))
        }
        if (profile.streak >= 7) {
            dao.updateAchievement(AchievementEntity("streak_7", true, 7))
        }
        if (subject == Subject.MATH && totalSubjectCorrect >= 10) {
            dao.updateAchievement(AchievementEntity("math_champ", true, 10))
        }
        if (subject == Subject.SCIENCE && totalSubjectCorrect >= 10) {
            dao.updateAchievement(AchievementEntity("science_star", true, 10))
        }
    }

    suspend fun buyStoreItem(profile: UserProfile, itemId: String, itemType: String, cost: Int): UserProfile? {
        if (profile.coins < cost) return null
        val updatedCoins = profile.coins - cost
        val updated = if (itemType == "avatar") {
            val list = profile.unlockedAvatars.toMutableList()
            if (!list.contains(itemId)) list.add(itemId)
            profile.copy(coins = updatedCoins, avatarId = itemId, unlockedAvatars = list)
        } else {
            val list = profile.unlockedThemes.toMutableList()
            if (!list.contains(itemId)) list.add(itemId)
            profile.copy(coins = updatedCoins, themeId = itemId, unlockedThemes = list)
        }
        saveProfile(updated)
        return updated
    }

    suspend fun refillLives(profile: UserProfile): UserProfile {
        val updated = profile.copy(lives = 5)
        saveProfile(updated)
        return updated
    }

    suspend fun useHint(profile: UserProfile): UserProfile? {
        if (profile.hintsLeft <= 0) return null
        val updated = profile.copy(hintsLeft = profile.hintsLeft - 1)
        saveProfile(updated)
        return updated
    }

    suspend fun addCustomQuestion(question: PuzzleQuestion) {
        dao.insertCustomQuestion(mapQuestionToEntity(question))
    }

    suspend fun deleteCustomQuestion(id: String) {
        dao.deleteCustomQuestion(id)
    }

    suspend fun resetAllProgress(profile: UserProfile): UserProfile {
        dao.clearStats()
        dao.clearAchievements()
        val resetProfile = profile.copy(
            xp = 0,
            level = 1,
            streak = 1,
            lives = 5,
            hintsLeft = 3,
            coins = 100
        )
        saveProfile(resetProfile)
        return resetProfile
    }

    // Mapping Helpers
    private fun mapProfileToEntity(p: UserProfile): UserProfileEntity {
        return UserProfileEntity(
            id = p.id,
            name = p.name,
            grade = p.grade,
            groupName = p.group.id,
            age = p.age,
            favoriteSubjectId = p.favoriteSubject.id,
            languageCode = p.language.code,
            avatarId = p.avatarId,
            themeId = p.themeId,
            xp = p.xp,
            level = p.level,
            streak = p.streak,
            lastActiveDate = p.lastActiveDate,
            lives = p.lives,
            lastLifeRefillTime = p.lastLifeRefillTime,
            hintsLeft = p.hintsLeft,
            coins = p.coins,
            soundEnabled = p.soundEnabled,
            notificationsEnabled = p.notificationsEnabled,
            unlockedAvatarsString = p.unlockedAvatars.joinToString(","),
            unlockedThemesString = p.unlockedThemes.joinToString(",")
        )
    }

    private fun mapEntityToProfile(e: UserProfileEntity): UserProfile {
        return UserProfile(
            id = e.id,
            name = e.name,
            grade = e.grade,
            group = StudentGroup.fromId(e.groupName),
            age = e.age,
            favoriteSubject = Subject.entries.find { it.id == e.favoriteSubjectId } ?: Subject.MATH,
            language = if (e.languageCode == "en") AppLanguage.ENGLISH else AppLanguage.BANGLA,
            avatarId = e.avatarId,
            themeId = e.themeId,
            xp = e.xp,
            level = e.level,
            streak = e.streak,
            lastActiveDate = e.lastActiveDate,
            lives = e.lives,
            lastLifeRefillTime = e.lastLifeRefillTime,
            hintsLeft = e.hintsLeft,
            coins = e.coins,
            soundEnabled = e.soundEnabled,
            notificationsEnabled = e.notificationsEnabled,
            unlockedAvatars = e.unlockedAvatarsString.split(",").filter { it.isNotBlank() },
            unlockedThemes = e.unlockedThemesString.split(",").filter { it.isNotBlank() }
        )
    }

    private fun mapQuestionToEntity(q: PuzzleQuestion): CustomQuestionEntity {
        return CustomQuestionEntity(
            id = q.id,
            questionBn = q.questionBn,
            questionEn = q.questionEn,
            categoryId = q.category.id,
            subjectId = q.subject.id,
            minClass = q.minClass,
            maxClass = q.maxClass,
            groupName = q.group.id,
            difficultyId = q.difficulty.id,
            optionsBnJoined = q.optionsBn.joinToString("|||"),
            optionsEnJoined = q.optionsEn.joinToString("|||"),
            correctIndex = q.correctIndex,
            explanationBn = q.explanationBn,
            explanationEn = q.explanationEn,
            hintBn = q.hintBn,
            hintEn = q.hintEn,
            visualEmoji = q.visualEmoji
        )
    }

    private fun mapEntityToQuestion(e: CustomQuestionEntity): PuzzleQuestion {
        return PuzzleQuestion(
            id = e.id,
            questionBn = e.questionBn,
            questionEn = e.questionEn,
            category = PuzzleCategory.entries.find { it.id == e.categoryId } ?: PuzzleCategory.MULTIPLE_CHOICE,
            subject = Subject.entries.find { it.id == e.subjectId } ?: Subject.GENERAL_KNOWLEDGE,
            minClass = e.minClass,
            maxClass = e.maxClass,
            group = StudentGroup.fromId(e.groupName),
            difficulty = DifficultyLevel.entries.find { it.id == e.difficultyId } ?: DifficultyLevel.EASY,
            optionsBn = e.optionsBnJoined.split("|||"),
            optionsEn = e.optionsEnJoined.split("|||"),
            correctIndex = e.correctIndex,
            explanationBn = e.explanationBn,
            explanationEn = e.explanationEn,
            hintBn = e.hintBn,
            hintEn = e.hintEn,
            visualEmoji = e.visualEmoji
        )
    }
}
