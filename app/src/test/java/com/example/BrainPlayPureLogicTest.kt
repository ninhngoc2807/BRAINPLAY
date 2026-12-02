package com.example

import com.example.data.local.FlashcardEntity
import com.example.data.local.MistakeEntryEntity
import com.example.data.local.QuestionEntity
import com.example.data.local.QuestionSrsDao
import com.example.data.local.QuestionSrsEntity
import com.example.data.local.SeedData
import com.example.data.local.UserProgressDao
import com.example.data.local.UserProgressEntity
import com.example.data.repository.BrainPlayRepository
import com.example.data.repository.RoomUserProgressRepository
import com.example.data.repository.SpacedRepetitionEngine
import com.example.events.GameEvent
import com.example.events.GameEventBus
import com.example.model.AccentTheme
import com.example.model.AiPersonality
import com.example.model.MiniGameKind
import com.example.model.PetMoodState
import com.example.model.Subject
import com.example.model.ThemeMode
import com.example.ui.viewmodel.MainViewModel
import com.example.utils.ScientificMathUtils
import com.example.utils.UnitCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max

class BrainPlayPureLogicTest {

    @Test
    fun sm2_spacedRepetition_progressesAndResetsOnForgot() {
        val firstGood = BrainPlayRepository.calculateSm2(
            quality = 4,
            repetitions = 0,
            previousInterval = 0,
            previousEase = 2.5f
        )
        assertEquals(1, firstGood.repetitions)
        assertEquals(1, firstGood.intervalDays)

        val secondGood = BrainPlayRepository.calculateSm2(
            quality = 5,
            repetitions = firstGood.repetitions,
            previousInterval = firstGood.intervalDays,
            previousEase = firstGood.easeFactor
        )
        assertEquals(2, secondGood.repetitions)
        assertEquals(3, secondGood.intervalDays)

        val forgot = BrainPlayRepository.calculateSm2(
            quality = 1,
            repetitions = secondGood.repetitions,
            previousInterval = secondGood.intervalDays,
            previousEase = secondGood.easeFactor
        )
        assertEquals(0, forgot.repetitions)
        assertEquals(1, forgot.intervalDays)
    }

    @Test
    fun weaknessAnalyzer_ranksHighestUnresolvedMistakesFirst() {
        val mathQ = QuestionEntity(
            id = 1L,
            gradeLevel = 8,
            subjectCode = Subject.MATH.code,
            topic = "Algebra",
            difficultyCode = "EASY",
            promptVi = "2x = 6",
            promptEn = "2x = 6",
            optionsJsonVi = """["1","2","3","4"]""",
            optionsJsonEn = """["1","2","3","4"]""",
            correctIndex = 2,
            explanationVi = "",
            explanationEn = "",
            formulaHintVi = "",
            formulaHintEn = ""
        )
        val engQ = mathQ.copy(id = 2L, subjectCode = Subject.ENGLISH.code, topic = "Tenses")

        val mistakes = listOf(
            MistakeEntryEntity(id = 1, questionId = mathQ.id, wrongCount = 4, isResolved = false),
            MistakeEntryEntity(id = 2, questionId = engQ.id, wrongCount = 1, isResolved = false)
        )

        val stats = BrainPlayRepository.computeWeakTopics(mistakes, listOf(mathQ, engQ))
        assertEquals(2, stats.size)
        assertEquals(Subject.MATH, stats.first().subject)
        assertEquals(4, stats.first().mistakeCount)
    }

    @Test
    fun miniGameSeed_isDeterministicForFriendChallenges() {
        val puzzleA = MainViewModel.generateMiniGamePuzzle(MiniGameKind.MATH_BLITZ, seed = 4821, round = 2)
        val puzzleB = MainViewModel.generateMiniGamePuzzle(MiniGameKind.MATH_BLITZ, seed = 4821, round = 2)
        assertEquals(puzzleA.promptEn, puzzleB.promptEn)
        assertEquals(puzzleA.optionsEn, puzzleB.optionsEn)
        assertEquals(puzzleA.correctIndex, puzzleB.correctIndex)
    }

    @Test
    fun seedData_formulasAndFlashcards_coverSubjects() {
        val formulas = SeedData.defaultFormulaReferences()
        assertTrue(formulas.size >= 12)
        assertEquals(Subject.entries.toSet(), formulas.map { it.subject }.toSet())
        formulas.forEach { item ->
            assertTrue(item.titleVi.isNotBlank())
            assertTrue(item.titleEn.isNotBlank())
            assertTrue(item.formula.isNotBlank())
        }
        val flashcards = SeedData.defaultFlashcards()
        assertTrue(flashcards.size >= 24)

        val questions = SeedData.defaultQuestions()
        assertTrue(questions.size >= 55)
        assertEquals(Subject.entries.map { it.code }.toSet(), questions.map { it.subjectCode }.toSet())
        assertEquals((1..12).toSet(), questions.map { it.gradeLevel }.toSet())
    }

    @Test
    fun scientificMathUtils_evaluatesExpressionsAndConvertsUnits() {
        val arithmetic = ScientificMathUtils.evaluateExpression("2 + 3 × 4^2").getOrThrow()
        assertEquals(50.0, arithmetic, 1e-6)

        val trig = ScientificMathUtils.evaluateExpression("sin(30) + sqrt(16)").getOrThrow()
        assertEquals(4.5, trig, 1e-6)

        val tempF = ScientificMathUtils.convertUnit(100.0, "°C", "°F", UnitCategory.TEMPERATURE)
        assertEquals(212.0, tempF, 1e-6)

        val speedMs = ScientificMathUtils.convertUnit(72.0, "km/h", "m/s", UnitCategory.SPEED)
        assertEquals(20.0, speedMs, 1e-6)
    }

    @Test
    fun subjectMastery_andMiniGameGenerators_produceValidOutput() {
        val questions = Subject.entries.mapIndexed { idx, subj ->
            QuestionEntity(
                id = (idx + 1).toLong(),
                gradeLevel = 8,
                subjectCode = subj.code,
                topic = "Core",
                difficultyCode = "EASY",
                promptVi = "Q$idx",
                promptEn = "Q$idx",
                optionsJsonVi = """["A","B","C","D"]""",
                optionsJsonEn = """["A","B","C","D"]""",
                correctIndex = 0,
                explanationVi = "",
                explanationEn = "",
                formulaHintVi = "",
                formulaHintEn = ""
            )
        }
        val flashcards = SeedData.defaultFlashcards().mapIndexed { idx, f ->
            f.copy(
                id = (idx + 1).toLong(),
                repetitions = 2
            )
        }
        val stats = BrainPlayRepository.computeSubjectMastery(questions, emptyList(), flashcards)
        assertEquals(Subject.entries.size, stats.size)
        stats.forEach { assertTrue(it.masteryPercent in 18..100) }

        val tilesA = MainViewModel.generateMatchPairTiles(seed = 2026)
        val tilesB = MainViewModel.generateMatchPairTiles(seed = 2026)
        assertEquals(12, tilesA.size)
        assertEquals(tilesA, tilesB)
        assertEquals(6, tilesA.map { it.pairId }.distinct().size)

        val wb = MainViewModel.generateWordBuilderRound(seed = 1234, round = 0, solved = 0)
        assertEquals(wb.targetWord.length, wb.poolLetters.size)
        assertEquals(wb.targetWord.toList().sorted(), wb.poolLetters.sorted())
    }

    @Test
    fun userProgressRepository_updatesStatsEconomyLevelLeagueAndEvents() = runBlocking {
        val fakeDao = FakeUserProgressDao()
        val repo = RoomUserProgressRepository(fakeDao)

        repo.ensureInitialized(initialXp = 100, initialCoins = 50, initialLevel = 1, initialStreak = 2)
        val initial = repo.getProgressSnapshot()
        assertEquals(100, initial.xp)
        assertEquals(1, initial.level)
        assertEquals("BRONZE", initial.leagueTier)

        val collectedEvents = mutableListOf<GameEvent>()
        val collectJob = launch(start = kotlinx.coroutines.CoroutineStart.UNDISPATCHED) {
            GameEventBus.events.collect { collectedEvents.add(it) }
        }

        val afterCorrect = repo.recordQuestionAttempt(isCorrect = true, combo = 5, xpDelta = 360, coinDelta = 25)
        assertEquals(460, afterCorrect.xp)
        assertEquals(75, afterCorrect.coins)
        assertEquals(4, afterCorrect.level) // 460 / 120 + 1 = 4
        assertEquals("GOLD", afterCorrect.leagueTier)
        assertEquals(5, afterCorrect.bestCombo)
        assertEquals(1, afterCorrect.totalQuestionsAnswered)
        assertEquals(1, afterCorrect.totalCorrectAnswers)
        assertEquals(16, afterCorrect.diamonds) // default 15 + 1 combo milestone

        val afterWrong = repo.recordQuestionAttempt(isCorrect = false, combo = 0, xpDelta = 0, coinDelta = 0)
        assertEquals(2, afterWrong.totalQuestionsAnswered)
        assertEquals(1, afterWrong.totalCorrectAnswers)
        assertEquals(50, repo.computeAccuracyPercent(afterWrong))

        val afterFlash = repo.recordFlashcardReview(xpDelta = 10, coinDelta = 5)
        assertEquals(1, afterFlash.totalFlashcardsReviewed)
        assertEquals(470, afterFlash.xp)

        val afterMinutes = repo.addStudyMinutes(25)
        assertEquals(25, afterMinutes.totalStudyMinutes)

        val afterPet = repo.updatePetState(PetMoodState.TRAINING.code, roomTheme = 2)
        assertEquals("TRAINING", afterPet.petMoodState)
        assertEquals(2, afterPet.petRoomTheme)

        kotlinx.coroutines.yield()
        collectJob.cancel()
        assertTrue(collectedEvents.any { it is GameEvent.ComboMilestone && it.combo == 5 })
        assertTrue(collectedEvents.any { it is GameEvent.LevelUp && it.newLevel == 4 })
        assertTrue(collectedEvents.any { it is GameEvent.PetStateUpdated && it.moodState == "TRAINING" })
    }

    @Test
    fun personalizationEnums_roundTripCodesCleanly() {
        assertEquals(ThemeMode.AMOLED, ThemeMode.fromCode("AMOLED"))
        assertEquals(AccentTheme.CYBER, AccentTheme.fromCode("CYBER"))
        assertEquals(AccentTheme.PASTEL, AccentTheme.fromCode("PASTEL"))
        assertEquals(PetMoodState.TRAINING, PetMoodState.fromCode("TRAINING"))
        assertEquals(AiPersonality.GENZ, AiPersonality.fromCode("GENZ"))
    }

    @Test
    fun spacedRepetitionEngine_schedulesCorrectAssistedAndWrongAnswers() {
        val t0 = 1_700_000_000_000L

        // 1. Clean first correct -> rep=1, interval=1 day, quality=4
        val rep1 = SpacedRepetitionEngine.computeNextReview(
            previous = null,
            questionId = 101L,
            isCorrect = true,
            usedAssist = false,
            combo = 1,
            nowMs = t0
        )
        assertEquals(1, rep1.repetitions)
        assertEquals(1, rep1.intervalDays)
        assertEquals(4, rep1.lastQuality)
        assertEquals(1, rep1.correctCount)
        assertEquals(0, rep1.lapseCount)
        assertEquals(t0 + SpacedRepetitionEngine.MILLIS_PER_DAY, rep1.nextReviewAt)

        // 2. Second correct with combo >= 3 -> rep=2, interval=6 days, quality=5
        val rep2 = SpacedRepetitionEngine.computeNextReview(
            previous = rep1,
            questionId = 101L,
            isCorrect = true,
            usedAssist = false,
            combo = 4,
            nowMs = t0 + SpacedRepetitionEngine.MILLIS_PER_DAY
        )
        assertEquals(2, rep2.repetitions)
        assertEquals(6, rep2.intervalDays)
        assertEquals(5, rep2.lastQuality)
        assertEquals(2, rep2.correctCount)

        // 3. Assisted correct (hint/50:50) -> quality=3, slower growth
        val repAssisted = SpacedRepetitionEngine.computeNextReview(
            previous = rep1,
            questionId = 102L,
            isCorrect = true,
            usedAssist = true,
            combo = 5,
            nowMs = t0
        )
        assertEquals(2, repAssisted.repetitions)
        assertEquals(2, repAssisted.intervalDays)
        assertEquals(3, repAssisted.lastQuality)

        // 4. Wrong answer -> resets repetitions=0, intervalDays=0, lapseCount+1, 10-min retry
        val tWrong = t0 + 10_000L
        val lapsed = SpacedRepetitionEngine.computeNextReview(
            previous = rep2,
            questionId = 101L,
            isCorrect = false,
            usedAssist = false,
            combo = 0,
            nowMs = tWrong
        )
        assertEquals(0, lapsed.repetitions)
        assertEquals(0, lapsed.intervalDays)
        assertEquals(1, lapsed.lapseCount)
        assertEquals(false, lapsed.lastAnsweredCorrect)
        assertTrue(lapsed.easeFactor < rep2.easeFactor)
        assertEquals(
            tWrong + SpacedRepetitionEngine.SHORT_RETRY_MINUTES * SpacedRepetitionEngine.MILLIS_PER_MINUTE,
            lapsed.nextReviewAt
        )
    }

    @Test
    fun spacedRepetitionEngine_prioritizesDueThenUnseenThenFutureAndSummarizes() {
        val now = 2_000_000_000_000L
        fun makeQ(id: Long) = QuestionEntity(
            id = id,
            gradeLevel = 7,
            subjectCode = Subject.MATH.code,
            topic = "SRS",
            difficultyCode = "MEDIUM",
            promptVi = "Q$id",
            promptEn = "Q$id",
            optionsJsonVi = """["A","B","C","D"]""",
            optionsJsonEn = """["A","B","C","D"]""",
            correctIndex = 0,
            explanationVi = "",
            explanationEn = "",
            formulaHintVi = "",
            formulaHintEn = ""
        )

        val qFuture = makeQ(1L)
        val qUnseen = makeQ(2L)
        val qDueWrong = makeQ(3L)
        val qDueRight = makeQ(4L)
        val qMastered = makeQ(5L)

        val srsMap = mapOf(
            qFuture.id to QuestionSrsEntity(
                questionId = qFuture.id,
                repetitions = 2,
                intervalDays = 4,
                easeFactor = 2.5f,
                lastAnsweredCorrect = true,
                lastReviewedAt = now - 10_000L,
                nextReviewAt = now + SpacedRepetitionEngine.MILLIS_PER_DAY
            ),
            qDueWrong.id to QuestionSrsEntity(
                questionId = qDueWrong.id,
                repetitions = 0,
                intervalDays = 0,
                easeFactor = 1.9f,
                lapseCount = 1,
                lastAnsweredCorrect = false,
                lastReviewedAt = now - 900_000L,
                nextReviewAt = now - 300_000L
            ),
            qDueRight.id to QuestionSrsEntity(
                questionId = qDueRight.id,
                repetitions = 1,
                intervalDays = 1,
                easeFactor = 2.5f,
                lastAnsweredCorrect = true,
                lastReviewedAt = now - 100_000_000L,
                nextReviewAt = now - 100_000L
            ),
            qMastered.id to QuestionSrsEntity(
                questionId = qMastered.id,
                repetitions = 3,
                intervalDays = 8,
                easeFactor = 2.6f,
                lastAnsweredCorrect = true,
                lastReviewedAt = now - 10_000L,
                nextReviewAt = now + 8 * SpacedRepetitionEngine.MILLIS_PER_DAY
            )
        )

        val ordered = SpacedRepetitionEngine.prioritizeQuestions(
            questions = listOf(qFuture, qUnseen, qDueRight, qDueWrong, qMastered),
            srsMap = srsMap,
            nowMs = now
        )
        assertEquals(listOf(3L, 4L, 2L, 1L, 5L), ordered.map { it.id })

        val summary = SpacedRepetitionEngine.summarize(
            questions = listOf(qFuture, qUnseen, qDueRight, qDueWrong, qMastered),
            srsMap = srsMap,
            nowMs = now
        )
        assertEquals(2, summary.dueCount)
        assertEquals(1, summary.masteredCount)
        assertEquals(3, summary.learningCount)
        assertEquals(4, summary.trackedCount)
    }

    @Test
    fun fakeQuestionSrsDao_persistsAndReportsDueCounts() = runBlocking {
        val dao = FakeQuestionSrsDao()
        val now = 3_000_000_000_000L
        val dueEntry = SpacedRepetitionEngine.computeNextReview(
            previous = null,
            questionId = 77L,
            isCorrect = false,
            nowMs = now - 900_000L
        )
        dao.upsertQuestionSrs(dueEntry)
        val fetched = dao.getQuestionSrsById(77L)
        assertEquals(0, fetched?.repetitions)
        assertEquals(1, dao.getDueQuestionCount(now))
        assertEquals(1, dao.observeAllQuestionSrs().first().size)
    }

    private class FakeQuestionSrsDao : QuestionSrsDao {
        private val map = linkedMapOf<Long, QuestionSrsEntity>()
        private val flow = MutableStateFlow<List<QuestionSrsEntity>>(emptyList())

        override fun observeAllQuestionSrs(): Flow<List<QuestionSrsEntity>> = flow

        override suspend fun getAllQuestionSrsOnce(): List<QuestionSrsEntity> = map.values.toList()

        override suspend fun getQuestionSrsById(questionId: Long): QuestionSrsEntity? = map[questionId]

        override suspend fun getDueQuestionCount(nowMs: Long): Int =
            map.values.count { it.nextReviewAt <= nowMs }

        override suspend fun upsertQuestionSrs(entry: QuestionSrsEntity) {
            map[entry.questionId] = entry
            flow.value = map.values.toList()
        }

        override suspend fun insertQuestionSrsList(entries: List<QuestionSrsEntity>) {
            entries.forEach { map[it.questionId] = it }
            flow.value = map.values.toList()
        }

        override suspend fun clearQuestionSrs() {
            map.clear()
            flow.value = emptyList()
        }
    }

    private class FakeUserProgressDao : UserProgressDao {
        private val flow = MutableStateFlow<UserProgressEntity?>(null)

        override fun observeUserProgress(): Flow<UserProgressEntity?> = flow

        override suspend fun getUserProgressOnce(): UserProgressEntity? = flow.value

        override suspend fun upsertUserProgress(progress: UserProgressEntity) {
            flow.value = progress
        }

        override suspend fun applyCurrencyAndLevelUpdate(
            xpDelta: Int,
            coinDelta: Int,
            diamondDelta: Int,
            badgeDelta: Int,
            newLevel: Int,
            newLeague: String,
            timestamp: Long
        ) {
            val cur = flow.value ?: return
            flow.value = cur.copy(
                xp = max(0, cur.xp + xpDelta),
                coins = max(0, cur.coins + coinDelta),
                diamonds = max(0, cur.diamonds + diamondDelta),
                knowledgeBadges = max(0, cur.knowledgeBadges + badgeDelta),
                level = newLevel,
                leagueTier = newLeague,
                updatedAt = timestamp
            )
        }

        override suspend fun incrementQuestionStats(
            correctIncrement: Int,
            comboCandidate: Int,
            timestamp: Long
        ) {
            val cur = flow.value ?: return
            flow.value = cur.copy(
                totalQuestionsAnswered = cur.totalQuestionsAnswered + 1,
                totalCorrectAnswers = cur.totalCorrectAnswers + correctIncrement,
                bestCombo = max(cur.bestCombo, comboCandidate),
                updatedAt = timestamp
            )
        }

        override suspend fun incrementFlashcardReviewed(timestamp: Long) {
            val cur = flow.value ?: return
            flow.value = cur.copy(
                totalFlashcardsReviewed = cur.totalFlashcardsReviewed + 1,
                updatedAt = timestamp
            )
        }

        override suspend fun addStudyMinutes(minutes: Int, timestamp: Long) {
            val cur = flow.value ?: return
            flow.value = cur.copy(
                totalStudyMinutes = cur.totalStudyMinutes + minutes,
                updatedAt = timestamp
            )
        }

        override suspend fun updatePetVisualState(moodState: String, roomTheme: Int, timestamp: Long) {
            val cur = flow.value ?: return
            flow.value = cur.copy(
                petMoodState = moodState,
                petRoomTheme = roomTheme,
                updatedAt = timestamp
            )
        }

        override suspend fun clearUserProgress() {
            flow.value = null
        }
    }
}
