package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // User Profile
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getUserProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: UserProfileEntity)

    // Subject Stats
    @Query("SELECT * FROM subject_stats")
    fun getAllSubjectStats(): Flow<List<SubjectStatEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateSubjectStat(stat: SubjectStatEntity)

    @Query("SELECT * FROM subject_stats WHERE subjectId = :subjectId LIMIT 1")
    suspend fun getSubjectStat(subjectId: String): SubjectStatEntity?

    // Achievements
    @Query("SELECT * FROM achievements")
    fun getAllAchievements(): Flow<List<AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateAchievement(achievement: AchievementEntity)

    // Daily Challenge
    @Query("SELECT * FROM daily_challenges WHERE dateKey = :dateKey LIMIT 1")
    fun getDailyChallenge(dateKey: String): Flow<DailyChallengeEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateDailyChallenge(challenge: DailyChallengeEntity)

    // Custom Questions (Admin)
    @Query("SELECT * FROM custom_questions")
    fun getAllCustomQuestions(): Flow<List<CustomQuestionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomQuestion(question: CustomQuestionEntity)

    @Query("DELETE FROM custom_questions WHERE id = :id")
    suspend fun deleteCustomQuestion(id: String)

    // Clear all progress (Settings)
    @Query("DELETE FROM subject_stats")
    suspend fun clearStats()

    @Query("DELETE FROM achievements")
    suspend fun clearAchievements()

    // Quiz History & Previous Results
    @Query("SELECT * FROM quiz_history ORDER BY timestamp DESC")
    fun getAllQuizHistory(): Flow<List<QuizHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizHistory(history: QuizHistoryEntity)

    @Query("DELETE FROM quiz_history")
    suspend fun clearQuizHistory()
}
