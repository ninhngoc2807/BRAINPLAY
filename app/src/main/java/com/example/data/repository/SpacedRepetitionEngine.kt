package com.example.data.repository

import com.example.data.local.QuestionEntity
import com.example.data.local.QuestionSrsEntity
import com.example.model.AppLanguage
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Pure, deterministic Spaced Repetition (SM-2 adapted) scheduling engine for BrainPlay questions.
 *
 * - Wrong answers reset repetitions to 0, decrease easeFactor (floor 1.3), and schedule a short
 *   10-minute reinforcement window so students revisit the concept before ending their session.
 * - Assisted correct answers (used Hint or 50:50) map to quality = 3 (Hard) with slower interval growth.
 * - Clean correct answers map to quality = 4 (Good), or quality = 5 (Easy) on combo streaks >= 3.
 */
object SpacedRepetitionEngine {

    const val MILLIS_PER_MINUTE = 60_000L
    const val MILLIS_PER_DAY = 86_400_000L
    const val SHORT_RETRY_MINUTES = 10L

    data class SrsSummary(
        val dueCount: Int,
        val masteredCount: Int,
        val learningCount: Int,
        val trackedCount: Int
    )

    fun evaluateQuality(
        isCorrect: Boolean,
        usedAssist: Boolean = false,
        combo: Int = 0
    ): Int = when {
        !isCorrect -> 1
        usedAssist -> 3
        combo >= 3 -> 5
        else -> 4
    }

    fun computeNextReview(
        previous: QuestionSrsEntity?,
        questionId: Long,
        isCorrect: Boolean,
        usedAssist: Boolean = false,
        combo: Int = 0,
        nowMs: Long = System.currentTimeMillis()
    ): QuestionSrsEntity {
        val quality = evaluateQuality(isCorrect = isCorrect, usedAssist = usedAssist, combo = combo)
        val prevEase = previous?.easeFactor ?: 2.5f
        val prevReps = previous?.repetitions ?: 0
        val prevInterval = previous?.intervalDays ?: 0
        val prevLapses = previous?.lapseCount ?: 0
        val prevCorrect = previous?.correctCount ?: 0

        val qDelta = 5 - quality
        val rawEase = prevEase + (0.1f - qDelta * (0.08f + qDelta * 0.02f))
        val newEase = rawEase.coerceIn(1.3f, 3.0f)

        return if (!isCorrect) {
            QuestionSrsEntity(
                questionId = questionId,
                repetitions = 0,
                intervalDays = 0,
                easeFactor = newEase,
                lapseCount = prevLapses + 1,
                correctCount = prevCorrect,
                lastQuality = quality,
                lastAnsweredCorrect = false,
                lastReviewedAt = nowMs,
                nextReviewAt = nowMs + SHORT_RETRY_MINUTES * MILLIS_PER_MINUTE
            )
        } else {
            val nextReps = prevReps + 1
            val nextInterval = when {
                nextReps == 1 -> 1
                nextReps == 2 && quality == 3 -> 2
                nextReps == 2 && quality == 5 -> 6
                nextReps == 2 -> 4
                quality == 3 -> max(3, (prevInterval * newEase * 0.85f).roundToInt())
                quality == 5 -> max(7, (prevInterval * newEase * 1.15f).roundToInt())
                else -> max(4, (prevInterval * newEase).roundToInt())
            }.coerceAtMost(180)

            QuestionSrsEntity(
                questionId = questionId,
                repetitions = nextReps,
                intervalDays = nextInterval,
                easeFactor = newEase,
                lapseCount = prevLapses,
                correctCount = prevCorrect + 1,
                lastQuality = quality,
                lastAnsweredCorrect = true,
                lastReviewedAt = nowMs,
                nextReviewAt = nowMs + nextInterval * MILLIS_PER_DAY
            )
        }
    }

    /**
     * Orders questions for an adaptive SRS session:
     * 1) Due questions (overdue & lower ease factor first)
     * 2) Unseen questions
     * 3) Future scheduled questions sorted by earliest nextReviewAt
     */
    fun prioritizeQuestions(
        questions: List<QuestionEntity>,
        srsMap: Map<Long, QuestionSrsEntity>,
        nowMs: Long = System.currentTimeMillis()
    ): List<QuestionEntity> {
        val due = mutableListOf<Pair<QuestionEntity, QuestionSrsEntity>>()
        val unseen = mutableListOf<QuestionEntity>()
        val scheduledFuture = mutableListOf<Pair<QuestionEntity, QuestionSrsEntity>>()

        questions.forEach { q ->
            val srs = srsMap[q.id]
            when {
                srs == null -> unseen += q
                srs.nextReviewAt <= nowMs -> due += q to srs
                else -> scheduledFuture += q to srs
            }
        }

        val sortedDue = due
            .sortedWith(
                compareBy<Pair<QuestionEntity, QuestionSrsEntity>> { it.second.lastAnsweredCorrect }
                    .thenBy { it.second.nextReviewAt }
                    .thenBy { it.second.easeFactor }
            )
            .map { it.first }

        val sortedFuture = scheduledFuture
            .sortedBy { it.second.nextReviewAt }
            .map { it.first }

        return sortedDue + unseen + sortedFuture
    }

    fun summarize(
        questions: List<QuestionEntity>,
        srsMap: Map<Long, QuestionSrsEntity>,
        nowMs: Long = System.currentTimeMillis()
    ): SrsSummary {
        var due = 0
        var mastered = 0
        var learning = 0
        questions.forEach { q ->
            val srs = srsMap[q.id] ?: return@forEach
            if (srs.nextReviewAt <= nowMs) {
                due++
            }
            if (srs.repetitions >= 3 && srs.intervalDays >= 6) {
                mastered++
            } else {
                learning++
            }
        }
        return SrsSummary(
            dueCount = due,
            masteredCount = mastered,
            learningCount = learning,
            trackedCount = due + mastered + learning - due.coerceAtMost(0) // tracked = mastered + learning
        ).let {
            it.copy(trackedCount = mastered + learning)
        }
    }

    fun formatNextReviewLabel(
        srs: QuestionSrsEntity,
        language: AppLanguage
    ): String {
        val isVi = language == AppLanguage.VI
        return if (!srs.lastAnsweredCorrect || srs.intervalDays <= 0) {
            if (isVi) "SRS: Ôn lại sau $SHORT_RETRY_MINUTES phút" else "SRS: Retry in $SHORT_RETRY_MINUTES min"
        } else if (srs.intervalDays == 1) {
            if (isVi) "SRS: Hẹn ôn sau 1 ngày (Lv.${srs.repetitions})" else "SRS: Next review in 1 day (Rep ${srs.repetitions})"
        } else {
            if (isVi) "SRS: Hẹn ôn sau ${srs.intervalDays} ngày (Lv.${srs.repetitions})" else "SRS: Next review in ${srs.intervalDays} days (Rep ${srs.repetitions})"
        }
    }
}
