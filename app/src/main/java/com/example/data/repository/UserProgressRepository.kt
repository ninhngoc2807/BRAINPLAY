package com.example.data.repository

import com.example.data.local.UserProgressDao
import com.example.data.local.UserProgressEntity
import com.example.events.GameEvent
import com.example.events.GameEventBus
import kotlinx.coroutines.flow.Flow

interface UserProgressRepository {
    val progressFlow: Flow<UserProgressEntity?>

    suspend fun ensureInitialized(
        initialXp: Int = 140,
        initialCoins: Int = 120,
        initialLevel: Int = 2,
        initialStreak: Int = 3
    )

    suspend fun getProgressSnapshot(): UserProgressEntity

    suspend fun awardProgress(
        xpDelta: Int,
        coinDelta: Int,
        diamondDelta: Int = 0,
        badgeDelta: Int = 0
    ): UserProgressEntity

    suspend fun recordQuestionAttempt(
        isCorrect: Boolean,
        combo: Int,
        xpDelta: Int,
        coinDelta: Int
    ): UserProgressEntity

    suspend fun recordFlashcardReview(xpDelta: Int = 10, coinDelta: Int = 5): UserProgressEntity

    suspend fun addStudyMinutes(minutes: Int): UserProgressEntity

    suspend fun syncFromLegacyProfile(
        xp: Int,
        coins: Int,
        level: Int,
        streakDays: Int
    )

    suspend fun updatePetState(moodState: String, roomTheme: Int? = null): UserProgressEntity

    suspend fun updateTitle(titleVi: String, titleEn: String): UserProgressEntity

    fun computeLevel(xp: Int): Int

    fun computeLeague(xp: Int): String

    fun computeAccuracyPercent(progress: UserProgressEntity): Int
}

class RoomUserProgressRepository(
    private val dao: UserProgressDao
) : UserProgressRepository {

    override val progressFlow: Flow<UserProgressEntity?> = dao.observeUserProgress()

    override suspend fun ensureInitialized(
        initialXp: Int,
        initialCoins: Int,
        initialLevel: Int,
        initialStreak: Int
    ) {
        if (dao.getUserProgressOnce() == null) {
            dao.upsertUserProgress(
                UserProgressEntity(
                    id = 1,
                    xp = initialXp,
                    coins = initialCoins,
                    level = computeLevel(initialXp).coerceAtLeast(initialLevel),
                    streakDays = initialStreak,
                    leagueTier = computeLeague(initialXp)
                )
            )
        }
    }

    override suspend fun getProgressSnapshot(): UserProgressEntity {
        return dao.getUserProgressOnce() ?: UserProgressEntity().also { dao.upsertUserProgress(it) }
    }

    override suspend fun awardProgress(
        xpDelta: Int,
        coinDelta: Int,
        diamondDelta: Int,
        badgeDelta: Int
    ): UserProgressEntity {
        val current = getProgressSnapshot()
        val nextXp = (current.xp + xpDelta).coerceAtLeast(0)
        val nextLevel = computeLevel(nextXp)
        val nextLeague = computeLeague(nextXp)
        val now = System.currentTimeMillis()

        dao.applyCurrencyAndLevelUpdate(
            xpDelta = xpDelta,
            coinDelta = coinDelta,
            diamondDelta = diamondDelta,
            badgeDelta = badgeDelta,
            newLevel = nextLevel,
            newLeague = nextLeague,
            timestamp = now
        )

        if (xpDelta != 0 || coinDelta != 0) {
            GameEventBus.emit(GameEvent.ProgressAwarded(xpDelta = xpDelta, coinDelta = coinDelta))
        }
        if (nextLevel > current.level) {
            GameEventBus.emit(GameEvent.LevelUp(newLevel = nextLevel))
        }
        return getProgressSnapshot()
    }

    override suspend fun recordQuestionAttempt(
        isCorrect: Boolean,
        combo: Int,
        xpDelta: Int,
        coinDelta: Int
    ): UserProgressEntity {
        getProgressSnapshot()
        val now = System.currentTimeMillis()
        dao.incrementQuestionStats(
            correctIncrement = if (isCorrect) 1 else 0,
            comboCandidate = combo,
            timestamp = now
        )
        if (combo > 0 && combo % 5 == 0) {
            GameEventBus.emit(GameEvent.ComboMilestone(combo = combo))
        }
        return if (xpDelta != 0 || coinDelta != 0) {
            awardProgress(
                xpDelta = xpDelta,
                coinDelta = coinDelta,
                diamondDelta = if (isCorrect && combo >= 5 && combo % 5 == 0) 1 else 0
            )
        } else {
            getProgressSnapshot()
        }
    }

    override suspend fun recordFlashcardReview(xpDelta: Int, coinDelta: Int): UserProgressEntity {
        getProgressSnapshot()
        dao.incrementFlashcardReviewed(System.currentTimeMillis())
        return awardProgress(xpDelta = xpDelta, coinDelta = coinDelta)
    }

    override suspend fun addStudyMinutes(minutes: Int): UserProgressEntity {
        getProgressSnapshot()
        if (minutes > 0) {
            dao.addStudyMinutes(minutes, System.currentTimeMillis())
        }
        return getProgressSnapshot()
    }

    override suspend fun syncFromLegacyProfile(
        xp: Int,
        coins: Int,
        level: Int,
        streakDays: Int
    ) {
        val current = getProgressSnapshot()
        dao.upsertUserProgress(
            current.copy(
                xp = xp,
                coins = coins,
                level = computeLevel(xp).coerceAtLeast(level),
                streakDays = streakDays,
                leagueTier = computeLeague(xp),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    override suspend fun updatePetState(moodState: String, roomTheme: Int?): UserProgressEntity {
        val current = getProgressSnapshot()
        val nextTheme = roomTheme ?: current.petRoomTheme
        dao.updatePetVisualState(
            moodState = moodState,
            roomTheme = nextTheme,
            timestamp = System.currentTimeMillis()
        )
        GameEventBus.emit(GameEvent.PetStateUpdated(moodState = moodState))
        return getProgressSnapshot()
    }

    override suspend fun updateTitle(titleVi: String, titleEn: String): UserProgressEntity {
        val current = getProgressSnapshot()
        val updated = current.copy(
            activeTitleVi = titleVi,
            activeTitleEn = titleEn,
            updatedAt = System.currentTimeMillis()
        )
        dao.upsertUserProgress(updated)
        return updated
    }

    override fun computeLevel(xp: Int): Int = (xp.coerceAtLeast(0) / 120) + 1

    override fun computeLeague(xp: Int): String = when {
        xp >= 2400 -> "CHALLENGER"
        xp >= 1500 -> "DIAMOND"
        xp >= 900 -> "PLATINUM"
        xp >= 450 -> "GOLD"
        xp >= 150 -> "SILVER"
        else -> "BRONZE"
    }

    override fun computeAccuracyPercent(progress: UserProgressEntity): Int {
        if (progress.totalQuestionsAnswered <= 0) return 100
        return ((progress.totalCorrectAnswers * 100f) / progress.totalQuestionsAnswered)
            .toInt()
            .coerceIn(0, 100)
    }
}
