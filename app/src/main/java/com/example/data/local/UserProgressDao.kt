package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProgressDao {
    @Query("SELECT * FROM user_progress WHERE id = 1")
    fun observeUserProgress(): Flow<UserProgressEntity?>

    @Query("SELECT * FROM user_progress WHERE id = 1")
    suspend fun getUserProgressOnce(): UserProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserProgress(progress: UserProgressEntity)

    @Query(
        """
        UPDATE user_progress
        SET xp = MAX(0, xp + :xpDelta),
            coins = MAX(0, coins + :coinDelta),
            diamonds = MAX(0, diamonds + :diamondDelta),
            knowledgeBadges = MAX(0, knowledgeBadges + :badgeDelta),
            level = :newLevel,
            leagueTier = :newLeague,
            updatedAt = :timestamp
        WHERE id = 1
        """
    )
    suspend fun applyCurrencyAndLevelUpdate(
        xpDelta: Int,
        coinDelta: Int,
        diamondDelta: Int,
        badgeDelta: Int,
        newLevel: Int,
        newLeague: String,
        timestamp: Long
    )

    @Query(
        """
        UPDATE user_progress
        SET totalQuestionsAnswered = totalQuestionsAnswered + 1,
            totalCorrectAnswers = totalCorrectAnswers + :correctIncrement,
            bestCombo = MAX(bestCombo, :comboCandidate),
            updatedAt = :timestamp
        WHERE id = 1
        """
    )
    suspend fun incrementQuestionStats(
        correctIncrement: Int,
        comboCandidate: Int,
        timestamp: Long
    )

    @Query(
        """
        UPDATE user_progress
        SET totalFlashcardsReviewed = totalFlashcardsReviewed + 1,
            updatedAt = :timestamp
        WHERE id = 1
        """
    )
    suspend fun incrementFlashcardReviewed(timestamp: Long)

    @Query(
        """
        UPDATE user_progress
        SET totalStudyMinutes = totalStudyMinutes + :minutes,
            updatedAt = :timestamp
        WHERE id = 1
        """
    )
    suspend fun addStudyMinutes(minutes: Int, timestamp: Long)

    @Query(
        """
        UPDATE user_progress
        SET petMoodState = :moodState,
            petRoomTheme = :roomTheme,
            updatedAt = :timestamp
        WHERE id = 1
        """
    )
    suspend fun updatePetVisualState(moodState: String, roomTheme: Int, timestamp: Long)

    @Query("DELETE FROM user_progress")
    suspend fun clearUserProgress()
}
