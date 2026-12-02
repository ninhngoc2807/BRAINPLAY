package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity storing the student's core progression, multi-tier economy,
 * study statistics, and virtual pet companion state.
 */
@Entity(tableName = "user_progress")
data class UserProgressEntity(
    @PrimaryKey val id: Int = 1,
    val xp: Int = 140,
    val coins: Int = 120,
    val diamonds: Int = 15,
    val knowledgeBadges: Int = 2,
    val level: Int = 2,
    val streakDays: Int = 3,
    val totalQuestionsAnswered: Int = 0,
    val totalCorrectAnswers: Int = 0,
    val totalFlashcardsReviewed: Int = 0,
    val totalStudyMinutes: Int = 0,
    val bestCombo: Int = 0,
    val leagueTier: String = "SILVER",
    val activeTitleVi: String = "Học sinh Chăm chỉ",
    val activeTitleEn: String = "Diligent Scholar",
    val petMoodState: String = "HAPPY",
    val petRoomTheme: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)
