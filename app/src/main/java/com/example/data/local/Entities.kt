package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.json.JSONArray

@Entity(tableName = "student_profile")
data class StudentProfileEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String = "Minh Anh",
    val gradeLevel: Int = 8,
    val xp: Int = 140,
    val coins: Int = 120,
    val level: Int = 2,
    val streakDays: Int = 3,
    val lastStudyEpochDay: Long = 0L,
    val avatarHatIndex: Int = 0,
    val avatarOutfitIndex: Int = 0,
    val unlockedHatsMask: Int = 1, // bitmask: 0 always unlocked
    val unlockedOutfitsMask: Int = 1,
    val petName: String = "Mầm Xanh",
    val petHunger: Int = 80,
    val petHappiness: Int = 85,
    val petEnergy: Int = 90,
    val bestMathBlitz: Int = 0,
    val bestWordSprint: Int = 0,
    val bestLogicLab: Int = 0,
    val streakShields: Int = 1,
    val petAccessoryMask: Int = 0,
    val petEquippedAccessory: Int = 0,
    val bestMatchPairs: Int = 0,
    val bestWordBuilder: Int = 0,
    val bossWins: Int = 0
)

@Entity(tableName = "questions")
data class QuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val gradeLevel: Int,
    val subjectCode: String,
    val topic: String,
    val difficultyCode: String,
    val promptVi: String,
    val promptEn: String,
    val optionsJsonVi: String,
    val optionsJsonEn: String,
    val correctIndex: Int,
    val explanationVi: String,
    val explanationEn: String,
    val formulaHintVi: String,
    val formulaHintEn: String,
    val isCustom: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun optionsVi(): List<String> = parseJsonStringList(optionsJsonVi)
    fun optionsEn(): List<String> = parseJsonStringList(optionsJsonEn)
}

@Entity(tableName = "mistakes")
data class MistakeEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val questionId: Long,
    val wrongCount: Int = 1,
    val consecutiveCorrect: Int = 0,
    val lastSelectedIndex: Int = -1,
    val lastWrongAt: Long = System.currentTimeMillis(),
    val nextReviewAt: Long = System.currentTimeMillis(),
    val intervalDays: Int = 1,
    val easeFactor: Float = 2.5f,
    val isResolved: Boolean = false
)

@Entity(tableName = "flashcards")
data class FlashcardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectCode: String,
    val gradeLevel: Int,
    val frontVi: String,
    val frontEn: String,
    val backVi: String,
    val backEn: String,
    val hintVi: String,
    val hintEn: String,
    val intervalDays: Int = 0,
    val easeFactor: Float = 2.5f,
    val repetitions: Int = 0,
    val nextReviewAt: Long = 0L,
    val lastReviewedAt: Long = 0L,
    val isCustom: Boolean = false
)

@Entity(tableName = "study_tasks")
data class StudyTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val titleVi: String,
    val titleEn: String,
    val subjectCode: String,
    val scheduledTime: String,
    val durationMinutes: Int,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quest_progress")
data class QuestProgressEntity(
    @PrimaryKey val id: String,
    val typeCode: String,
    val titleVi: String,
    val titleEn: String,
    val targetCount: Int,
    val currentCount: Int = 0,
    val rewardXp: Int,
    val rewardCoins: Int,
    val isClaimed: Boolean = false,
    val periodKey: String = "default"
)

@Entity(tableName = "badges")
data class BadgeEntity(
    @PrimaryKey val code: String,
    val titleVi: String,
    val titleEn: String,
    val descVi: String,
    val descEn: String,
    val isUnlocked: Boolean = false,
    val unlockedAt: Long = 0L
)

@Entity(tableName = "activity_logs")
data class ActivityLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val titleVi: String,
    val titleEn: String,
    val xpDelta: Int = 0,
    val coinsDelta: Int = 0,
    val detailText: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

fun encodeJsonStringList(items: List<String>): String =
    items.joinToString(prefix = "[", postfix = "]", separator = ",") { raw ->
        buildString(raw.length + 2) {
            append('"')
            for (ch in raw) {
                when (ch) {
                    '\\' -> append("\\\\")
                    '"' -> append("\\\"")
                    '\n' -> append("\\n")
                    '\r' -> append("\\r")
                    '\t' -> append("\\t")
                    else -> append(ch)
                }
            }
            append('"')
        }
    }

fun parseJsonStringList(json: String): List<String> = try {
    val arr = JSONArray(json)
    List(arr.length()) { index -> arr.optString(index, "") }
} catch (_: Exception) {
    emptyList()
}
