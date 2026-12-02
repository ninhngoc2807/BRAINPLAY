package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.BrainPlayDatabase
import com.example.data.local.MistakeEntryEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.SeedData
import com.example.data.repository.BrainPlayRepository
import com.example.model.MiniGameKind
import com.example.model.Subject
import com.example.ui.viewmodel.MainViewModel
import com.example.utils.ScientificMathUtils
import com.example.utils.UnitCategory
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BrainPlayLogicTest {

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
        val questions = SeedData.defaultQuestions().mapIndexed { idx, q -> q.copy(id = (idx + 1).toLong()) }
        val mathQ = questions.first { it.subjectCode == Subject.MATH.code }
        val engQ = questions.first { it.subjectCode == Subject.ENGLISH.code }

        val mistakes = listOf(
            MistakeEntryEntity(id = 1, questionId = mathQ.id, wrongCount = 4, isResolved = false),
            MistakeEntryEntity(id = 2, questionId = engQ.id, wrongCount = 1, isResolved = false)
        )

        val stats = BrainPlayRepository.computeWeakTopics(mistakes, questions)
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
    fun seedData_hasValidQuestionsAndOptions() {
        val questions = SeedData.defaultQuestions()
        assertTrue(questions.size >= 30)
        questions.forEach { q ->
            assertTrue(q.optionsVi().size == 4)
            assertTrue(q.optionsEn().size == 4)
            assertTrue(q.correctIndex in 0..3)
        }
    }

    @Test
    fun repository_seedAndBackupRoundTrip_succeeds() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, BrainPlayDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = BrainPlayRepository(db.brainPlayDao(), PreferencesManager(context))
            repo.ensureSeeded()
            val backupJson = repo.exportBackupJson()
            assertTrue(backupJson.contains("Minh Anh"))
            val restoreResult = repo.importBackupJson(backupJson)
            assertTrue(restoreResult.isSuccess)
        } finally {
            db.close()
        }
    }

    @Test
    fun seedData_formulaReferences_coverAllSubjects() {
        val formulas = SeedData.defaultFormulaReferences()
        val coveredSubjects = formulas.map { it.subject }.toSet()
        assertEquals(Subject.entries.toSet(), coveredSubjects)
        formulas.forEach { item ->
            assertTrue(item.titleVi.isNotBlank())
            assertTrue(item.titleEn.isNotBlank())
            assertTrue(item.formula.isNotBlank())
            assertTrue(item.noteVi.isNotBlank())
            assertTrue(item.noteEn.isNotBlank())
        }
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
        val questions = SeedData.defaultQuestions().mapIndexed { idx, q -> q.copy(id = (idx + 1).toLong()) }
        val flashcards = SeedData.defaultFlashcards().mapIndexed { idx, f -> f.copy(id = (idx + 1).toLong(), repetitions = 2) }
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
}
