package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Persists per-question Spaced Repetition (SM-2) scheduling state.
 * Updated automatically every time the student answers a question in Quiz, SRS Drill, or Mock Exam.
 */
@Entity(tableName = "question_srs")
data class QuestionSrsEntity(
    @PrimaryKey val questionId: Long,
    val repetitions: Int = 0,
    val intervalDays: Int = 0,
    val easeFactor: Float = 2.5f,
    val lapseCount: Int = 0,
    val correctCount: Int = 0,
    val lastQuality: Int = 0,
    val lastAnsweredCorrect: Boolean = false,
    val lastReviewedAt: Long = 0L,
    val nextReviewAt: Long = 0L
)
