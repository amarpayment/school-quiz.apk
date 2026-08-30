package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val grade: Int,
    val groupName: String,
    val age: Int,
    val favoriteSubjectId: String,
    val languageCode: String,
    val avatarId: String,
    val themeId: String,
    val xp: Int,
    val level: Int,
    val streak: Int,
    val lastActiveDate: String,
    val lives: Int,
    val lastLifeRefillTime: Long,
    val hintsLeft: Int,
    val coins: Int,
    val soundEnabled: Boolean,
    val notificationsEnabled: Boolean,
    val unlockedAvatarsString: String,
    val unlockedThemesString: String
)

@Entity(tableName = "custom_questions")
data class CustomQuestionEntity(
    @PrimaryKey val id: String,
    val questionBn: String,
    val questionEn: String,
    val categoryId: String,
    val subjectId: String,
    val minClass: Int,
    val maxClass: Int,
    val groupName: String,
    val difficultyId: String,
    val optionsBnJoined: String,
    val optionsEnJoined: String,
    val correctIndex: Int,
    val explanationBn: String,
    val explanationEn: String,
    val hintBn: String,
    val hintEn: String,
    val visualEmoji: String
)

@Entity(tableName = "subject_stats")
data class SubjectStatEntity(
    @PrimaryKey val subjectId: String,
    val totalAnswered: Int,
    val correctCount: Int
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String,
    val isUnlocked: Boolean,
    val currentProgress: Int
)

@Entity(tableName = "daily_challenges")
data class DailyChallengeEntity(
    @PrimaryKey val dateKey: String, // e.g. "2026-08-30"
    val solvedCount: Int,
    val targetCount: Int = 10,
    val isClaimed: Boolean = false
)

@Entity(tableName = "quiz_history")
data class QuizHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val formattedDate: String,
    val modeNameBn: String,
    val modeNameEn: String,
    val subjectNameBn: String,
    val subjectNameEn: String,
    val categoryNameBn: String,
    val categoryNameEn: String,
    val totalQuestions: Int,
    val correctCount: Int,
    val scoreXP: Int,
    val coinsEarned: Int,
    val percentage: Int,
    val passed: Boolean,
    val answersJson: String
)
