package com.example.data.repository

import com.example.data.local.ActivityLogEntity
import com.example.data.local.BadgeEntity
import com.example.data.local.BrainPlayDao
import com.example.data.local.FlashcardEntity
import com.example.data.local.MistakeEntryEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.QuestProgressEntity
import com.example.data.local.QuestionSrsDao
import com.example.data.local.QuestionSrsEntity
import com.example.data.local.SeedData
import com.example.data.local.StudentProfileEntity
import com.example.data.local.StudyTaskEntity
import com.example.data.local.QuestionEntity
import com.example.model.QuestType
import com.example.model.Subject
import com.example.model.SubjectMasteryStat
import com.example.model.WeakTopicStat
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.max
import kotlin.math.roundToInt

class BrainPlayRepository(
    private val dao: BrainPlayDao,
    private val prefs: PreferencesManager,
    private val questionSrsDao: QuestionSrsDao? = null
) {
    val profileFlow: Flow<StudentProfileEntity?> = dao.observeProfile()
    val questionsFlow: Flow<List<QuestionEntity>> = dao.observeAllQuestions()
    val questionSrsFlow: Flow<List<QuestionSrsEntity>> =
        questionSrsDao?.observeAllQuestionSrs() ?: flowOf(emptyList())
    val mistakesFlow: Flow<List<MistakeEntryEntity>> = dao.observeMistakes()
    val flashcardsFlow: Flow<List<FlashcardEntity>> = dao.observeFlashcards()
    val studyTasksFlow: Flow<List<StudyTaskEntity>> = dao.observeStudyTasks()
    val questsFlow: Flow<List<QuestProgressEntity>> = dao.observeQuests()
    val badgesFlow: Flow<List<BadgeEntity>> = dao.observeBadges()
    val activityLogsFlow: Flow<List<ActivityLogEntity>> = dao.observeActivityLogs()

    suspend fun ensureSeeded() {
        if (dao.getProfileOnce() == null) {
            dao.upsertProfile(SeedData.defaultProfile())
        }
        val existingQuestions = dao.getAllQuestionsOnce()
        val defaultQuestions = SeedData.defaultQuestions()
        if (existingQuestions.isEmpty()) {
            dao.insertQuestions(defaultQuestions)
        } else {
            val existingPrompts = existingQuestions.map { it.promptVi }.toSet()
            val missingQuestions = defaultQuestions.filter { it.promptVi !in existingPrompts }
            if (missingQuestions.isNotEmpty()) {
                dao.insertQuestions(missingQuestions)
            }
        }
        val existingFlashcards = dao.getFlashcardsOnce()
        val defaultFlashcards = SeedData.defaultFlashcards()
        if (existingFlashcards.isEmpty()) {
            dao.insertFlashcards(defaultFlashcards)
        } else {
            val existingFronts = existingFlashcards.map { it.frontVi }.toSet()
            val missingCards = defaultFlashcards.filter { it.frontVi !in existingFronts }
            if (missingCards.isNotEmpty()) {
                dao.insertFlashcards(missingCards)
            }
        }
        if (dao.getStudyTasksOnce().isEmpty()) {
            dao.insertStudyTasks(SeedData.defaultStudyTasks())
        }
        if (dao.getQuestsOnce().isEmpty()) {
            dao.upsertQuests(SeedData.defaultQuests())
        }
        val existingBadges = dao.getBadgesOnce()
        val defaultBadges = SeedData.defaultBadges()
        if (existingBadges.isEmpty()) {
            dao.upsertBadges(defaultBadges)
        } else {
            val existingCodes = existingBadges.map { it.code }.toSet()
            val missing = defaultBadges.filter { it.code !in existingCodes }
            if (missing.isNotEmpty()) {
                dao.upsertBadges(missing)
            }
        }
    }

    suspend fun recordQuestionAttempt(
        question: QuestionEntity,
        selectedIndex: Int,
        isCorrect: Boolean,
        xpEarned: Int,
        coinsEarned: Int,
        usedAssist: Boolean = false,
        combo: Int = 0
    ): QuestionSrsEntity {
        val now = System.currentTimeMillis()
        val prevSrs = questionSrsDao?.getQuestionSrsById(question.id)
        val nextSrs = SpacedRepetitionEngine.computeNextReview(
            previous = prevSrs,
            questionId = question.id,
            isCorrect = isCorrect,
            usedAssist = usedAssist,
            combo = combo,
            nowMs = now
        )
        questionSrsDao?.upsertQuestionSrs(nextSrs)

        if (isCorrect) {
            awardProgress(xpDelta = xpEarned, coinsDelta = coinsEarned)
            incrementQuest("daily_quiz_5", 1)

            val existingMistake = dao.getMistakeByQuestionId(question.id)
            if (existingMistake != null && !existingMistake.isResolved) {
                val newStreak = existingMistake.consecutiveCorrect + 1
                val resolved = newStreak >= 2
                val sm2 = calculateSm2(
                    quality = 4,
                    repetitions = newStreak,
                    previousInterval = existingMistake.intervalDays,
                    previousEase = existingMistake.easeFactor
                )
                dao.upsertMistake(
                    existingMistake.copy(
                        consecutiveCorrect = newStreak,
                        intervalDays = sm2.intervalDays,
                        easeFactor = sm2.easeFactor,
                        nextReviewAt = now + sm2.intervalDays * 86_400_000L,
                        isResolved = resolved
                    )
                )
                if (resolved) {
                    incrementQuest("weekly_mistake_3", 1)
                    unlockBadge("MISTAKE_SLAYER")
                }
            }
        } else {
            val existingMistake = dao.getMistakeByQuestionId(question.id)
            val updated = if (existingMistake != null) {
                existingMistake.copy(
                    wrongCount = existingMistake.wrongCount + 1,
                    consecutiveCorrect = 0,
                    lastSelectedIndex = selectedIndex,
                    lastWrongAt = now,
                    nextReviewAt = nextSrs.nextReviewAt,
                    intervalDays = nextSrs.intervalDays.coerceAtLeast(1),
                    easeFactor = nextSrs.easeFactor,
                    isResolved = false
                )
            } else {
                MistakeEntryEntity(
                    questionId = question.id,
                    wrongCount = 1,
                    consecutiveCorrect = 0,
                    lastSelectedIndex = selectedIndex,
                    lastWrongAt = now,
                    nextReviewAt = nextSrs.nextReviewAt,
                    intervalDays = 1,
                    easeFactor = nextSrs.easeFactor,
                    isResolved = false
                )
            }
            dao.upsertMistake(updated)
        }
        return nextSrs
    }

    suspend fun logSessionComplete(
        category: String,
        titleVi: String,
        titleEn: String,
        xpDelta: Int,
        coinsDelta: Int,
        detailText: String
    ) {
        if (xpDelta != 0 || coinsDelta != 0) {
            awardProgress(xpDelta, coinsDelta)
        }
        dao.insertActivityLog(
            ActivityLogEntity(
                category = category,
                titleVi = titleVi,
                titleEn = titleEn,
                xpDelta = xpDelta,
                coinsDelta = coinsDelta,
                detailText = detailText
            )
        )
        if (category == "EXAM") {
            incrementQuest("weekly_exam_2", 1)
        }
        if (category == "MINIGAME") {
            incrementQuest("daily_minigame_1", 1)
        }
    }

    suspend fun reviewFlashcard(card: FlashcardEntity, quality: Int) {
        val now = System.currentTimeMillis()
        val sm2 = calculateSm2(
            quality = quality,
            repetitions = card.repetitions,
            previousInterval = card.intervalDays,
            previousEase = card.easeFactor
        )
        dao.updateFlashcard(
            card.copy(
                intervalDays = sm2.intervalDays,
                easeFactor = sm2.easeFactor,
                repetitions = sm2.repetitions,
                nextReviewAt = now + sm2.intervalDays * 86_400_000L,
                lastReviewedAt = now
            )
        )
        awardProgress(xpDelta = 10, coinsDelta = 5)
        incrementQuest("daily_flash_5", 1)
    }

    suspend fun createCustomFlashcard(
        subject: Subject,
        grade: Int,
        front: String,
        back: String,
        hint: String
    ) {
        val cleanFront = front.trim()
        val cleanBack = back.trim()
        if (cleanFront.isBlank() || cleanBack.isBlank()) return
        dao.insertFlashcard(
            FlashcardEntity(
                subjectCode = subject.code,
                gradeLevel = grade.coerceIn(1, 12),
                frontVi = cleanFront,
                frontEn = cleanFront,
                backVi = cleanBack,
                backEn = cleanBack,
                hintVi = hint.trim(),
                hintEn = hint.trim(),
                nextReviewAt = System.currentTimeMillis(),
                isCustom = true
            )
        )
        unlockBadge("CARD_CREATOR")
        awardProgress(xpDelta = 10, coinsDelta = 5)
    }

    suspend fun deleteFlashcard(id: Long) {
        dao.deleteFlashcardById(id)
    }

    suspend fun addStudyTask(title: String, subject: Subject, time: String, durationMinutes: Int) {
        dao.insertStudyTask(
            StudyTaskEntity(
                titleVi = title,
                titleEn = title,
                subjectCode = subject.code,
                scheduledTime = time.ifBlank { "19:30" },
                durationMinutes = durationMinutes.coerceIn(5, 180)
            )
        )
    }

    suspend fun toggleStudyTask(task: StudyTaskEntity) {
        val nextDone = !task.isCompleted
        dao.updateStudyTask(task.copy(isCompleted = nextDone))
        if (nextDone) {
            awardProgress(xpDelta = 15, coinsDelta = 10)
        }
    }

    suspend fun deleteStudyTask(id: Long) {
        dao.deleteStudyTaskById(id)
    }

    suspend fun claimQuest(quest: QuestProgressEntity) {
        if (quest.isClaimed || quest.currentCount < quest.targetCount) return
        dao.updateQuest(quest.copy(isClaimed = true))
        awardProgress(quest.rewardXp, quest.rewardCoins)
        dao.insertActivityLog(
            ActivityLogEntity(
                category = "QUEST",
                titleVi = "Nhận thưởng: ${quest.titleVi}",
                titleEn = "Claimed: ${quest.titleEn}",
                xpDelta = quest.rewardXp,
                coinsDelta = quest.rewardCoins
            )
        )
    }

    suspend fun updateStudentNameAndGrade(name: String, grade: Int) {
        val profile = dao.getProfileOnce() ?: SeedData.defaultProfile()
        dao.upsertProfile(
            profile.copy(
                displayName = name.trim().ifBlank { profile.displayName },
                gradeLevel = grade.coerceIn(1, 12)
            )
        )
        prefs.setSelectedGrade(grade)
    }

    suspend fun selectOrBuyHat(index: Int, cost: Int): Boolean {
        val profile = dao.getProfileOnce() ?: return false
        val bit = 1 shl index
        return if ((profile.unlockedHatsMask and bit) != 0) {
            dao.upsertProfile(profile.copy(avatarHatIndex = index))
            true
        } else if (profile.coins >= cost) {
            dao.upsertProfile(
                profile.copy(
                    coins = profile.coins - cost,
                    unlockedHatsMask = profile.unlockedHatsMask or bit,
                    avatarHatIndex = index
                )
            )
            true
        } else {
            false
        }
    }

    suspend fun selectOrBuyOutfit(index: Int, cost: Int): Boolean {
        val profile = dao.getProfileOnce() ?: return false
        val bit = 1 shl index
        return if ((profile.unlockedOutfitsMask and bit) != 0) {
            dao.upsertProfile(profile.copy(avatarOutfitIndex = index))
            true
        } else if (profile.coins >= cost) {
            dao.upsertProfile(
                profile.copy(
                    coins = profile.coins - cost,
                    unlockedOutfitsMask = profile.unlockedOutfitsMask or bit,
                    avatarOutfitIndex = index
                )
            )
            true
        } else {
            false
        }
    }

    suspend fun feedPet(): Boolean {
        val profile = dao.getProfileOnce() ?: return false
        if (profile.coins < 10) return false
        val newHappiness = (profile.petHappiness + 12).coerceAtMost(100)
        dao.upsertProfile(
            profile.copy(
                coins = profile.coins - 10,
                petHunger = (profile.petHunger + 25).coerceAtMost(100),
                petHappiness = newHappiness,
                xp = profile.xp + 10,
                level = computeLevel(profile.xp + 10)
            )
        )
        if (newHappiness >= 95) unlockBadge("PET_GUARDIAN")
        return true
    }

    suspend fun playWithPet() {
        val profile = dao.getProfileOnce() ?: return
        val newHappiness = (profile.petHappiness + 18).coerceAtMost(100)
        dao.upsertProfile(
            profile.copy(
                petHappiness = newHappiness,
                petEnergy = (profile.petEnergy - 10).coerceAtLeast(10),
                petHunger = (profile.petHunger - 8).coerceAtLeast(15),
                xp = profile.xp + 12,
                level = computeLevel(profile.xp + 12)
            )
        )
        if (newHappiness >= 95) unlockBadge("PET_GUARDIAN")
    }

    suspend fun restPet() {
        val profile = dao.getProfileOnce() ?: return
        dao.upsertProfile(
            profile.copy(
                petEnergy = (profile.petEnergy + 30).coerceAtMost(100),
                petHappiness = (profile.petHappiness + 5).coerceAtMost(100)
            )
        )
    }

    suspend fun trainPet(): Boolean {
        val profile = dao.getProfileOnce() ?: return false
        if (profile.petEnergy < 15) return false
        val nextXp = profile.xp + 15
        val nextHappiness = (profile.petHappiness + 10).coerceAtMost(100)
        dao.upsertProfile(
            profile.copy(
                xp = nextXp,
                coins = profile.coins + 8,
                level = computeLevel(nextXp),
                petEnergy = (profile.petEnergy - 12).coerceAtLeast(10),
                petHunger = (profile.petHunger - 8).coerceAtLeast(10),
                petHappiness = nextHappiness
            )
        )
        if (nextHappiness >= 95) unlockBadge("PET_GUARDIAN")
        return true
    }

    suspend fun buyStreakShield(): Boolean {
        val profile = dao.getProfileOnce() ?: return false
        if (profile.coins < 50) return false
        dao.upsertProfile(
            profile.copy(
                coins = profile.coins - 50,
                streakShields = (profile.streakShields + 1).coerceAtMost(5)
            )
        )
        dao.insertActivityLog(
            ActivityLogEntity(
                category = "SHOP",
                titleVi = "Mua Khiên bảo vệ Streak",
                titleEn = "Purchased Streak Shield",
                coinsDelta = -50
            )
        )
        return true
    }

    suspend fun buyOrUsePetShopItem(itemId: Int, cost: Int): Boolean {
        val profile = dao.getProfileOnce() ?: return false
        return when (itemId) {
            0 -> {
                if (profile.coins < cost) return false
                val nextHp = (profile.petHappiness + 15).coerceAtMost(100)
                val nextXp = profile.xp + 15
                dao.upsertProfile(
                    profile.copy(
                        coins = profile.coins - cost,
                        petHunger = (profile.petHunger + 30).coerceAtMost(100),
                        petHappiness = nextHp,
                        xp = nextXp,
                        level = computeLevel(nextXp)
                    )
                )
                dao.insertActivityLog(
                    ActivityLogEntity(
                        category = "SHOP",
                        titleVi = "Dùng Bánh Ngôi Sao cho thú cưng",
                        titleEn = "Used Star Snack for pet",
                        xpDelta = 15,
                        coinsDelta = -cost
                    )
                )
                if (nextHp >= 95) unlockBadge("PET_GUARDIAN")
                true
            }
            1 -> {
                if (profile.coins < cost) return false
                val nextHp = (profile.petHappiness + 25).coerceAtMost(100)
                val nextXp = profile.xp + 10
                dao.upsertProfile(
                    profile.copy(
                        coins = profile.coins - cost,
                        petHappiness = nextHp,
                        xp = nextXp,
                        level = computeLevel(nextXp)
                    )
                )
                dao.insertActivityLog(
                    ActivityLogEntity(
                        category = "SHOP",
                        titleVi = "Dùng Bóng Pha Lê cho thú cưng",
                        titleEn = "Used Crystal Ball for pet",
                        xpDelta = 10,
                        coinsDelta = -cost
                    )
                )
                if (nextHp >= 95) unlockBadge("PET_GUARDIAN")
                true
            }
            2 -> {
                if (profile.coins < cost) return false
                val nextHp = (profile.petHappiness + 10).coerceAtMost(100)
                dao.upsertProfile(
                    profile.copy(
                        coins = profile.coins - cost,
                        petEnergy = (profile.petEnergy + 40).coerceAtMost(100),
                        petHappiness = nextHp
                    )
                )
                dao.insertActivityLog(
                    ActivityLogEntity(
                        category = "SHOP",
                        titleVi = "Dùng Nước Năng Lượng cho thú cưng",
                        titleEn = "Used Energy Elixir for pet",
                        coinsDelta = -cost
                    )
                )
                if (nextHp >= 95) unlockBadge("PET_GUARDIAN")
                true
            }
            5 -> {
                if (profile.coins < cost) return false
                val nextHp = (profile.petHappiness + 10).coerceAtMost(100)
                val nextXp = profile.xp + 18
                dao.upsertProfile(
                    profile.copy(
                        coins = profile.coins - cost,
                        petHunger = (profile.petHunger + 35).coerceAtMost(100),
                        petEnergy = (profile.petEnergy + 30).coerceAtMost(100),
                        petHappiness = nextHp,
                        xp = nextXp,
                        level = computeLevel(nextXp)
                    )
                )
                dao.insertActivityLog(
                    ActivityLogEntity(
                        category = "SHOP",
                        titleVi = "Dùng Trà Sữa Matcha Học Tập",
                        titleEn = "Used Matcha Study Boba",
                        xpDelta = 18,
                        coinsDelta = -cost
                    )
                )
                if (nextHp >= 95) unlockBadge("PET_GUARDIAN")
                true
            }
            6 -> {
                if (profile.coins < cost) return false
                val nextHp = (profile.petHappiness + 15).coerceAtMost(100)
                val nextXp = profile.xp + 45
                dao.upsertProfile(
                    profile.copy(
                        coins = profile.coins - cost,
                        petHappiness = nextHp,
                        xp = nextXp,
                        level = computeLevel(nextXp)
                    )
                )
                dao.insertActivityLog(
                    ActivityLogEntity(
                        category = "SHOP",
                        titleVi = "Đọc Sách Trí Tuệ cùng thú cưng",
                        titleEn = "Read Wisdom Tome with pet",
                        xpDelta = 45,
                        coinsDelta = -cost
                    )
                )
                if (nextHp >= 95) unlockBadge("PET_GUARDIAN")
                true
            }
            7 -> {
                if (profile.coins < cost) return false
                val nextHp = (profile.petHappiness + 35).coerceAtMost(100)
                val nextXp = profile.xp + 30
                dao.upsertProfile(
                    profile.copy(
                        coins = profile.coins - cost,
                        petHunger = (profile.petHunger + 50).coerceAtMost(100),
                        petEnergy = (profile.petEnergy + 35).coerceAtMost(100),
                        petHappiness = nextHp,
                        xp = nextXp,
                        level = computeLevel(nextXp)
                    )
                )
                dao.insertActivityLog(
                    ActivityLogEntity(
                        category = "SHOP",
                        titleVi = "Dùng Quả Mọng Siêu Cấp",
                        titleEn = "Used Mega Booster Berry",
                        xpDelta = 30,
                        coinsDelta = -cost
                    )
                )
                if (nextHp >= 95) unlockBadge("PET_GUARDIAN")
                true
            }
            3, 4, 8, 9 -> {
                val accIndex = when (itemId) {
                    3 -> 1 // Golden Collar
                    4 -> 2 // Star Halo
                    8 -> 3 // Angel Wings
                    9 -> 4 // Cyber Shades
                    else -> 0
                }
                val bit = 1 shl accIndex
                if ((profile.petAccessoryMask and bit) != 0) {
                    val toggled = if (profile.petEquippedAccessory == accIndex) 0 else accIndex
                    dao.upsertProfile(profile.copy(petEquippedAccessory = toggled))
                    true
                } else if (profile.coins >= cost) {
                    dao.upsertProfile(
                        profile.copy(
                            coins = profile.coins - cost,
                            petAccessoryMask = profile.petAccessoryMask or bit,
                            petEquippedAccessory = accIndex
                        )
                    )
                    dao.insertActivityLog(
                        ActivityLogEntity(
                            category = "SHOP",
                            titleVi = "Mở khóa phụ kiện thú cưng #$accIndex",
                            titleEn = "Unlocked pet accessory #$accIndex",
                            coinsDelta = -cost
                        )
                    )
                    true
                } else {
                    false
                }
            }
            else -> false
        }
    }

    suspend fun recordBossBattleWin() {
        val profile = dao.getProfileOnce() ?: return
        dao.upsertProfile(profile.copy(bossWins = profile.bossWins + 1))
        unlockBadge("BOSS_HUNTER")
    }

    suspend fun updateMiniGameBest(gameType: String, score: Int) {
        val profile = dao.getProfileOnce() ?: return
        val updated = when (gameType) {
            "MATH" -> profile.copy(bestMathBlitz = max(profile.bestMathBlitz, score))
            "WORD" -> profile.copy(bestWordSprint = max(profile.bestWordSprint, score))
            "PAIRS" -> profile.copy(bestMatchPairs = max(profile.bestMatchPairs, score))
            "BUILDER" -> profile.copy(bestWordBuilder = max(profile.bestWordBuilder, score))
            else -> profile.copy(bestLogicLab = max(profile.bestLogicLab, score))
        }
        dao.upsertProfile(updated)
        if (score >= 60) unlockBadge("SPEED_GENIUS")
    }

    // Admin Question CRUD
    suspend fun saveQuestion(question: QuestionEntity) {
        if (question.id == 0L) {
            dao.insertQuestion(question.copy(isCustom = true))
            dao.insertActivityLog(
                ActivityLogEntity(
                    category = "ADMIN",
                    titleVi = "Admin thêm câu hỏi: ${question.topic}",
                    titleEn = "Admin added question: ${question.topic}"
                )
            )
        } else {
            dao.updateQuestion(question)
            dao.insertActivityLog(
                ActivityLogEntity(
                    category = "ADMIN",
                    titleVi = "Admin cập nhật câu hỏi #${question.id}",
                    titleEn = "Admin updated question #${question.id}"
                )
            )
        }
    }

    suspend fun deleteQuestion(id: Long) {
        dao.deleteQuestionById(id)
        dao.insertActivityLog(
            ActivityLogEntity(
                category = "ADMIN",
                titleVi = "Admin xóa câu hỏi #$id",
                titleEn = "Admin deleted question #$id"
            )
        )
    }

    suspend fun restoreDefaultCurriculum() {
        dao.deleteDefaultQuestions()
        dao.insertQuestions(SeedData.defaultQuestions())
        dao.insertActivityLog(
            ActivityLogEntity(
                category = "ADMIN",
                titleVi = "Khôi phục bộ đề mặc định",
                titleEn = "Restored default curriculum"
            )
        )
    }

    // Backup & Restore JSON
    suspend fun exportBackupJson(): String {
        val profile = dao.getProfileOnce() ?: SeedData.defaultProfile()
        val questions = dao.getAllQuestionsOnce().filter { it.isCustom }
        val mistakes = dao.getMistakesOnce()
        val tasks = dao.getStudyTasksOnce()

        val root = JSONObject()
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())

        val pJson = JSONObject().apply {
            put("displayName", profile.displayName)
            put("gradeLevel", profile.gradeLevel)
            put("xp", profile.xp)
            put("coins", profile.coins)
            put("level", profile.level)
            put("streakDays", profile.streakDays)
            put("avatarHatIndex", profile.avatarHatIndex)
            put("avatarOutfitIndex", profile.avatarOutfitIndex)
            put("unlockedHatsMask", profile.unlockedHatsMask)
            put("unlockedOutfitsMask", profile.unlockedOutfitsMask)
            put("petName", profile.petName)
            put("petHunger", profile.petHunger)
            put("petHappiness", profile.petHappiness)
            put("petEnergy", profile.petEnergy)
            put("bestMathBlitz", profile.bestMathBlitz)
            put("bestWordSprint", profile.bestWordSprint)
            put("bestLogicLab", profile.bestLogicLab)
            put("streakShields", profile.streakShields)
            put("petAccessoryMask", profile.petAccessoryMask)
            put("petEquippedAccessory", profile.petEquippedAccessory)
            put("bestMatchPairs", profile.bestMatchPairs)
            put("bestWordBuilder", profile.bestWordBuilder)
            put("bossWins", profile.bossWins)
        }
        root.put("profile", pJson)

        val customCards = dao.getFlashcardsOnce().filter { it.isCustom }
        val fArr = JSONArray()
        customCards.forEach { f ->
            fArr.put(
                JSONObject().apply {
                    put("subjectCode", f.subjectCode)
                    put("gradeLevel", f.gradeLevel)
                    put("frontVi", f.frontVi)
                    put("frontEn", f.frontEn)
                    put("backVi", f.backVi)
                    put("backEn", f.backEn)
                    put("hintVi", f.hintVi)
                    put("hintEn", f.hintEn)
                }
            )
        }
        root.put("customFlashcards", fArr)

        val qArr = JSONArray()
        questions.forEach { q ->
            qArr.put(
                JSONObject().apply {
                    put("gradeLevel", q.gradeLevel)
                    put("subjectCode", q.subjectCode)
                    put("topic", q.topic)
                    put("difficultyCode", q.difficultyCode)
                    put("promptVi", q.promptVi)
                    put("promptEn", q.promptEn)
                    put("optionsJsonVi", q.optionsJsonVi)
                    put("optionsJsonEn", q.optionsJsonEn)
                    put("correctIndex", q.correctIndex)
                    put("explanationVi", q.explanationVi)
                    put("explanationEn", q.explanationEn)
                    put("formulaHintVi", q.formulaHintVi)
                    put("formulaHintEn", q.formulaHintEn)
                }
            )
        }
        root.put("customQuestions", qArr)

        val mArr = JSONArray()
        mistakes.forEach { m ->
            mArr.put(
                JSONObject().apply {
                    put("questionId", m.questionId)
                    put("wrongCount", m.wrongCount)
                    put("consecutiveCorrect", m.consecutiveCorrect)
                    put("lastSelectedIndex", m.lastSelectedIndex)
                    put("nextReviewAt", m.nextReviewAt)
                    put("intervalDays", m.intervalDays)
                    put("easeFactor", m.easeFactor.toDouble())
                    put("isResolved", m.isResolved)
                }
            )
        }
        root.put("mistakes", mArr)

        val tArr = JSONArray()
        tasks.forEach { t ->
            tArr.put(
                JSONObject().apply {
                    put("titleVi", t.titleVi)
                    put("titleEn", t.titleEn)
                    put("subjectCode", t.subjectCode)
                    put("scheduledTime", t.scheduledTime)
                    put("durationMinutes", t.durationMinutes)
                    put("isCompleted", t.isCompleted)
                }
            )
        }
        root.put("studyTasks", tArr)

        val srsList = questionSrsDao?.getAllQuestionSrsOnce().orEmpty()
        val srsArr = JSONArray()
        srsList.forEach { s ->
            srsArr.put(
                JSONObject().apply {
                    put("questionId", s.questionId)
                    put("repetitions", s.repetitions)
                    put("intervalDays", s.intervalDays)
                    put("easeFactor", s.easeFactor.toDouble())
                    put("lapseCount", s.lapseCount)
                    put("correctCount", s.correctCount)
                    put("lastQuality", s.lastQuality)
                    put("lastAnsweredCorrect", s.lastAnsweredCorrect)
                    put("lastReviewedAt", s.lastReviewedAt)
                    put("nextReviewAt", s.nextReviewAt)
                }
            )
        }
        root.put("questionSrs", srsArr)

        dao.insertActivityLog(
            ActivityLogEntity(
                category = "BACKUP",
                titleVi = "Xuất bản sao lưu JSON",
                titleEn = "Exported JSON backup"
            )
        )
        return root.toString(2)
    }

    suspend fun importBackupJson(rawJson: String): Result<Unit> {
        return try {
            val root = JSONObject(rawJson.trim())
            val pJson = root.getJSONObject("profile")
            val restoredProfile = StudentProfileEntity(
                id = 1,
                displayName = pJson.optString("displayName", "Minh Anh"),
                gradeLevel = pJson.optInt("gradeLevel", 8).coerceIn(1, 12),
                xp = pJson.optInt("xp", 0).coerceAtLeast(0),
                coins = pJson.optInt("coins", 0).coerceAtLeast(0),
                level = computeLevel(pJson.optInt("xp", 0).coerceAtLeast(0)),
                streakDays = pJson.optInt("streakDays", 1).coerceAtLeast(1),
                lastStudyEpochDay = System.currentTimeMillis() / 86_400_000L,
                avatarHatIndex = pJson.optInt("avatarHatIndex", 0),
                avatarOutfitIndex = pJson.optInt("avatarOutfitIndex", 0),
                unlockedHatsMask = pJson.optInt("unlockedHatsMask", 1),
                unlockedOutfitsMask = pJson.optInt("unlockedOutfitsMask", 1),
                petName = pJson.optString("petName", "Mầm Xanh"),
                petHunger = pJson.optInt("petHunger", 80).coerceIn(0, 100),
                petHappiness = pJson.optInt("petHappiness", 85).coerceIn(0, 100),
                petEnergy = pJson.optInt("petEnergy", 90).coerceIn(0, 100),
                bestMathBlitz = pJson.optInt("bestMathBlitz", 0),
                bestWordSprint = pJson.optInt("bestWordSprint", 0),
                bestLogicLab = pJson.optInt("bestLogicLab", 0),
                streakShields = pJson.optInt("streakShields", 1).coerceAtLeast(0),
                petAccessoryMask = pJson.optInt("petAccessoryMask", 0),
                petEquippedAccessory = pJson.optInt("petEquippedAccessory", 0),
                bestMatchPairs = pJson.optInt("bestMatchPairs", 0),
                bestWordBuilder = pJson.optInt("bestWordBuilder", 0),
                bossWins = pJson.optInt("bossWins", 0)
            )
            dao.upsertProfile(restoredProfile)

            val fArr = root.optJSONArray("customFlashcards")
            if (fArr != null && fArr.length() > 0) {
                val restoredCards = (0 until fArr.length()).map { idx ->
                    val obj = fArr.getJSONObject(idx)
                    FlashcardEntity(
                        subjectCode = obj.optString("subjectCode", Subject.MATH.code),
                        gradeLevel = obj.optInt("gradeLevel", 8),
                        frontVi = obj.optString("frontVi", ""),
                        frontEn = obj.optString("frontEn", ""),
                        backVi = obj.optString("backVi", ""),
                        backEn = obj.optString("backEn", ""),
                        hintVi = obj.optString("hintVi", ""),
                        hintEn = obj.optString("hintEn", ""),
                        isCustom = true
                    )
                }
                dao.insertFlashcards(restoredCards)
            }

            val qArr = root.optJSONArray("customQuestions")
            if (qArr != null && qArr.length() > 0) {
                val restoredQuestions = (0 until qArr.length()).map { idx ->
                    val obj = qArr.getJSONObject(idx)
                    QuestionEntity(
                        gradeLevel = obj.optInt("gradeLevel", 8),
                        subjectCode = obj.optString("subjectCode", Subject.MATH.code),
                        topic = obj.optString("topic", "Custom"),
                        difficultyCode = obj.optString("difficultyCode", "MEDIUM"),
                        promptVi = obj.optString("promptVi", ""),
                        promptEn = obj.optString("promptEn", ""),
                        optionsJsonVi = obj.optString("optionsJsonVi", "[]"),
                        optionsJsonEn = obj.optString("optionsJsonEn", "[]"),
                        correctIndex = obj.optInt("correctIndex", 0),
                        explanationVi = obj.optString("explanationVi", ""),
                        explanationEn = obj.optString("explanationEn", ""),
                        formulaHintVi = obj.optString("formulaHintVi", ""),
                        formulaHintEn = obj.optString("formulaHintEn", ""),
                        isCustom = true
                    )
                }
                dao.insertQuestions(restoredQuestions)
            }

            val tArr = root.optJSONArray("studyTasks")
            if (tArr != null) {
                dao.clearStudyTasks()
                val tasks = (0 until tArr.length()).map { idx ->
                    val obj = tArr.getJSONObject(idx)
                    StudyTaskEntity(
                        titleVi = obj.optString("titleVi", ""),
                        titleEn = obj.optString("titleEn", ""),
                        subjectCode = obj.optString("subjectCode", Subject.MATH.code),
                        scheduledTime = obj.optString("scheduledTime", "19:30"),
                        durationMinutes = obj.optInt("durationMinutes", 20),
                        isCompleted = obj.optBoolean("isCompleted", false)
                    )
                }
                if (tasks.isNotEmpty()) dao.insertStudyTasks(tasks)
            }

            val srsArr = root.optJSONArray("questionSrs")
            if (srsArr != null && srsArr.length() > 0 && questionSrsDao != null) {
                val restoredSrs = (0 until srsArr.length()).map { idx ->
                    val obj = srsArr.getJSONObject(idx)
                    QuestionSrsEntity(
                        questionId = obj.getLong("questionId"),
                        repetitions = obj.optInt("repetitions", 0),
                        intervalDays = obj.optInt("intervalDays", 0),
                        easeFactor = obj.optDouble("easeFactor", 2.5).toFloat().coerceIn(1.3f, 3.0f),
                        lapseCount = obj.optInt("lapseCount", 0),
                        correctCount = obj.optInt("correctCount", 0),
                        lastQuality = obj.optInt("lastQuality", 0),
                        lastAnsweredCorrect = obj.optBoolean("lastAnsweredCorrect", false),
                        lastReviewedAt = obj.optLong("lastReviewedAt", 0L),
                        nextReviewAt = obj.optLong("nextReviewAt", 0L)
                    )
                }
                questionSrsDao.insertQuestionSrsList(restoredSrs)
            }

            dao.insertActivityLog(
                ActivityLogEntity(
                    category = "BACKUP",
                    titleVi = "Khôi phục dữ liệu từ JSON thành công",
                    titleEn = "Restored data from JSON backup"
                )
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun awardProgress(xpDelta: Int, coinsDelta: Int) {
        val profile = dao.getProfileOnce() ?: SeedData.defaultProfile()
        val today = System.currentTimeMillis() / 86_400_000L
        var shieldsLeft = profile.streakShields
        val nextStreak = when {
            profile.lastStudyEpochDay == 0L -> max(1, profile.streakDays)
            profile.lastStudyEpochDay == today -> profile.streakDays
            profile.lastStudyEpochDay == today - 1 -> profile.streakDays + 1
            shieldsLeft > 0 -> {
                shieldsLeft -= 1
                profile.streakDays + 1
            }
            else -> 1
        }
        val nextXp = (profile.xp + xpDelta).coerceAtLeast(0)
        val nextLevel = computeLevel(nextXp)
        dao.upsertProfile(
            profile.copy(
                xp = nextXp,
                coins = (profile.coins + coinsDelta).coerceAtLeast(0),
                level = nextLevel,
                streakDays = nextStreak,
                streakShields = shieldsLeft,
                lastStudyEpochDay = today
            )
        )
        if (nextLevel >= 3) {
            unlockBadge("STREAK_MASTER")
        }
    }

    private suspend fun incrementQuest(questId: String, delta: Int) {
        val quests = dao.getQuestsOnce()
        val target = quests.firstOrNull { it.id == questId } ?: return
        if (target.currentCount < target.targetCount) {
            dao.updateQuest(
                target.copy(currentCount = (target.currentCount + delta).coerceAtMost(target.targetCount))
            )
        }
    }

    private suspend fun unlockBadge(code: String) {
        val badges = dao.getBadgesOnce()
        val target = badges.firstOrNull { it.code == code } ?: return
        if (!target.isUnlocked) {
            dao.upsertBadges(
                badges.map {
                    if (it.code == code) it.copy(isUnlocked = true, unlockedAt = System.currentTimeMillis()) else it
                }
            )
        }
    }

    companion object {
        fun computeLevel(xp: Int): Int = (xp / 120) + 1

        fun xpProgressInLevel(xp: Int): Float = ((xp % 120) / 120f).coerceIn(0f, 1f)

        data class Sm2Result(
            val repetitions: Int,
            val intervalDays: Int,
            val easeFactor: Float
        )

        /**
         * SM-2 Spaced Repetition calculation.
         * quality: 1 = Forgot, 3 = Hard, 4 = Good, 5 = Easy
         */
        fun calculateSm2(
            quality: Int,
            repetitions: Int,
            previousInterval: Int,
            previousEase: Float
        ): Sm2Result {
            val q = quality.coerceIn(0, 5)
            val newEase = (previousEase + (0.1f - (5 - q) * (0.08f + (5 - q) * 0.02f)))
                .coerceAtLeast(1.3f)

            return if (q < 3) {
                Sm2Result(repetitions = 0, intervalDays = 1, easeFactor = newEase)
            } else {
                val nextReps = repetitions + 1
                val nextInterval = when (nextReps) {
                    1 -> 1
                    2 -> 3
                    else -> max(4, (previousInterval * newEase).roundToInt())
                }
                Sm2Result(repetitions = nextReps, intervalDays = nextInterval, easeFactor = newEase)
            }
        }

        fun computeWeakTopics(
            mistakes: List<MistakeEntryEntity>,
            questions: List<QuestionEntity>
        ): List<WeakTopicStat> {
            val now = System.currentTimeMillis()
            val qMap = questions.associateBy { it.id }
            return mistakes
                .mapNotNull { m -> qMap[m.questionId]?.let { q -> m to q } }
                .groupBy { (_, q) -> Subject.fromCode(q.subjectCode) to q.topic }
                .map { (key, entries) ->
                    WeakTopicStat(
                        subject = key.first,
                        topic = key.second,
                        mistakeCount = entries.sumOf { it.first.wrongCount },
                        unresolvedCount = entries.count { !it.first.isResolved },
                        dueCount = entries.count { !it.first.isResolved && it.first.nextReviewAt <= now }
                    )
                }
                .sortedWith(compareByDescending<WeakTopicStat> { it.unresolvedCount }.thenByDescending { it.mistakeCount })
        }

        fun computeSubjectMastery(
            questions: List<QuestionEntity>,
            mistakes: List<MistakeEntryEntity>,
            flashcards: List<FlashcardEntity>
        ): List<SubjectMasteryStat> {
            val qMap = questions.associateBy { it.id }
            return Subject.entries.map { subject ->
                val subjectQuestions = questions.filter { it.subjectCode == subject.code }
                val unresolvedForSubject = mistakes.count { m ->
                    !m.isResolved && qMap[m.questionId]?.subjectCode == subject.code
                }
                val resolvedForSubject = mistakes.count { m ->
                    m.isResolved && qMap[m.questionId]?.subjectCode == subject.code
                }
                val subjectCards = flashcards.filter { it.subjectCode == subject.code }
                val masteredCards = subjectCards.count { it.repetitions >= 2 }

                val totalUnits = (subjectQuestions.size + subjectCards.size).coerceAtLeast(1)
                val baseScore = 48 + resolvedForSubject * 8 + masteredCards * 12 - unresolvedForSubject * 10
                val cardBonus = if (subjectCards.isNotEmpty()) {
                    (masteredCards * 30) / subjectCards.size
                } else 0
                val mastery = (baseScore + cardBonus).coerceIn(18, 100)

                SubjectMasteryStat(
                    subject = subject,
                    totalQuestions = subjectQuestions.size,
                    unresolvedMistakes = unresolvedForSubject,
                    masteredFlashcards = masteredCards,
                    totalFlashcards = subjectCards.size.coerceAtLeast(totalUnits - subjectQuestions.size),
                    masteryPercent = mastery
                )
            }
        }
    }
}
