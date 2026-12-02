package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AmbientFocusPlayer
import com.example.audio.SoundEffectsManager
import com.example.audio.TextToSpeechManager
import com.example.data.local.ActivityLogEntity
import com.example.data.local.BadgeEntity
import com.example.data.local.BrainPlayDatabase
import com.example.data.local.FlashcardEntity
import com.example.data.local.MistakeEntryEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.QuestionEntity
import com.example.data.local.QuestionSrsEntity
import com.example.data.local.SeedData
import com.example.data.local.StudentProfileEntity
import com.example.data.local.StudyTaskEntity
import com.example.data.local.QuestProgressEntity
import com.example.data.local.UserProgressEntity
import com.example.data.local.encodeJsonStringList
import com.example.data.repository.AiInsightResponse
import com.example.data.repository.AiQuestionDraft
import com.example.data.repository.AiRepository
import com.example.data.repository.BrainPlayRepository
import com.example.data.repository.PlaceholderAiRepository
import com.example.data.repository.RoomUserProgressRepository
import com.example.data.repository.SpacedRepetitionEngine
import com.example.data.repository.UserProgressRepository
import com.example.events.GameEventBus
import com.example.model.AccentTheme
import com.example.model.AiPersonality
import com.example.model.AmbientFocusMode
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.model.Difficulty
import com.example.model.FormulaReferenceItem
import com.example.model.GlobalSearchResult
import com.example.model.LearnMode
import com.example.model.MiniGameKind
import com.example.model.PetMoodState
import com.example.model.SearchResultKind
import com.example.model.Subject
import com.example.model.SubjectMasteryStat
import com.example.model.ThemeMode
import com.example.model.WeakTopicStat
import com.example.notifications.StudyReminderScheduler
import com.example.ui.screens.VirtualPetUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

data class QuizSessionState(
    val active: Boolean = false,
    val isMistakeDrill: Boolean = false,
    val isSrsReview: Boolean = false,
    val questions: List<QuestionEntity> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOption: Int? = null,
    val showHint: Boolean = false,
    val eliminatedOptions: Set<Int> = emptySet(),
    val doubleXpActive: Boolean = false,
    val fiftyFiftyRemaining: Int = 2,
    val doubleXpRemaining: Int = 2,
    val lastSrsResult: QuestionSrsEntity? = null,
    val combo: Int = 0,
    val correctCount: Int = 0,
    val earnedXp: Int = 0,
    val earnedCoins: Int = 0,
    val finished: Boolean = false
)

data class MockExamState(
    val active: Boolean = false,
    val finished: Boolean = false,
    val questions: List<QuestionEntity> = emptyList(),
    val answers: Map<Int, Int> = emptyMap(),
    val currentIndex: Int = 0,
    val secondsRemaining: Int = 180,
    val score: Int = 0,
    val earnedXp: Int = 0,
    val earnedCoins: Int = 0
)

data class MiniGameQuestion(
    val promptVi: String,
    val promptEn: String,
    val optionsVi: List<String>,
    val optionsEn: List<String>,
    val correctIndex: Int
)

data class MatchPairTile(
    val id: Int,
    val pairId: Int,
    val label: String,
    val isMatched: Boolean = false
)

data class WordBuilderState(
    val targetWord: String = "",
    val hintVi: String = "",
    val hintEn: String = "",
    val poolLetters: List<Char> = emptyList(),
    val pickedIndices: List<Int> = emptyList(),
    val solvedCount: Int = 0
) {
    val builtWord: String
        get() = pickedIndices.mapNotNull { poolLetters.getOrNull(it) }.joinToString("")
}

data class BossBattleState(
    val bossHp: Int = 100,
    val bossMaxHp: Int = 100,
    val playerHearts: Int = 3,
    val questions: List<QuestionEntity> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOption: Int? = null,
    val won: Boolean = false
)

data class MiniGameSessionState(
    val kind: MiniGameKind = MiniGameKind.HUB,
    val active: Boolean = false,
    val finished: Boolean = false,
    val seed: Int = 0,
    val secondsLeft: Int = 60,
    val score: Int = 0,
    val combo: Int = 0,
    val roundIndex: Int = 0,
    val totalRounds: Int = 0,
    val currentPuzzle: MiniGameQuestion? = null,
    val friendTargetScore: Int? = null,
    val lastChallengeCode: String = "",
    val matchPairTiles: List<MatchPairTile> = emptyList(),
    val selectedTileIds: List<Int> = emptyList(),
    val pairsMatchedCount: Int = 0,
    val wordBuilder: WordBuilderState = WordBuilderState(),
    val bossBattle: BossBattleState = BossBattleState()
)

data class FocusTimerState(
    val presetMinutes: Int = 25,
    val secondsRemaining: Int = 25 * 60,
    val isRunning: Boolean = false,
    val ambientMode: AmbientFocusMode = AmbientFocusMode.OFF
)

data class BrainPlayUiState(
    val isLoading: Boolean = true,
    val settings: AppSettings = AppSettings(),
    val profile: StudentProfileEntity = SeedData.defaultProfile(),
    val userProgress: UserProgressEntity = UserProgressEntity(),
    val questions: List<QuestionEntity> = emptyList(),
    val questionSrsMap: Map<Long, QuestionSrsEntity> = emptyMap(),
    val mistakes: List<MistakeEntryEntity> = emptyList(),
    val flashcards: List<FlashcardEntity> = emptyList(),
    val studyTasks: List<StudyTaskEntity> = emptyList(),
    val quests: List<QuestProgressEntity> = emptyList(),
    val badges: List<BadgeEntity> = emptyList(),
    val activityLogs: List<ActivityLogEntity> = emptyList(),
    val weakTopics: List<WeakTopicStat> = emptyList(),
    val subjectMastery: List<SubjectMasteryStat> = emptyList(),
    val searchQuery: String = "",
    val learnMode: LearnMode = LearnMode.STAGE_QUIZ,
    val filterGrade: Int? = null,
    val filterSubject: Subject? = null,
    val quizSession: QuizSessionState = QuizSessionState(),
    val examSession: MockExamState = MockExamState(),
    val miniGame: MiniGameSessionState = MiniGameSessionState(),
    val focusTimer: FocusTimerState = FocusTimerState(),
    val aiInsight: AiInsightResponse? = null,
    val isAiLoading: Boolean = false,
    val aiDraft: AiQuestionDraft? = null,
    val isAdminUnlocked: Boolean = false,
    val adminPinError: Boolean = false,
    val statusMessage: String? = null,
    val isStatusError: Boolean = false
) {
    val dueSrsQuestionsCount: Int
        get() = SpacedRepetitionEngine.summarize(questions, questionSrsMap).dueCount

    val masteredSrsQuestionsCount: Int
        get() = SpacedRepetitionEngine.summarize(questions, questionSrsMap).masteredCount
    fun toVirtualPetUiState(): VirtualPetUiState {
        val total = userProgress.totalQuestionsAnswered
        val accuracy = if (total > 0) {
            ((userProgress.totalCorrectAnswers * 100f) / total).toInt().coerceIn(0, 100)
        } else 100
        return VirtualPetUiState(
            petName = profile.petName,
            level = profile.level.coerceAtLeast(userProgress.level),
            xp = profile.xp,
            coins = profile.coins,
            diamonds = userProgress.diamonds,
            hunger = profile.petHunger,
            happiness = profile.petHappiness,
            energy = profile.petEnergy,
            moodState = PetMoodState.fromCode(userProgress.petMoodState),
            equippedAccessory = profile.petEquippedAccessory,
            roomTheme = userProgress.petRoomTheme,
            streakDays = profile.streakDays,
            totalQuestionsAnswered = total,
            accuracyPercent = accuracy,
            leagueTier = userProgress.leagueTier,
            activeTitle = if (settings.language == AppLanguage.VI) userProgress.activeTitleVi else userProgress.activeTitleEn,
            language = settings.language
        )
    }
    val dueMistakesCount: Int
        get() {
            val now = System.currentTimeMillis()
            return mistakes.count { !it.isResolved && it.nextReviewAt <= now }
        }

    val dueFlashcardsCount: Int
        get() {
            val now = System.currentTimeMillis()
            return flashcards.count { it.nextReviewAt <= now }
        }

    fun searchResults(): List<GlobalSearchResult> {
        val q = searchQuery.trim().lowercase()
        if (q.isBlank()) return emptyList()
        val lang = settings.language
        val results = mutableListOf<GlobalSearchResult>()
        val mistakeIds = mistakes.filter { !it.isResolved }.map { it.questionId }.toSet()

        questions.forEach { item ->
            val prompt = if (lang == AppLanguage.VI) item.promptVi else item.promptEn
            if (prompt.lowercase().contains(q) || item.topic.lowercase().contains(q)) {
                results += GlobalSearchResult(
                    id = item.id,
                    kind = if (item.id in mistakeIds) SearchResultKind.MISTAKE else SearchResultKind.QUESTION,
                    title = prompt,
                    subtitle = "${item.topic} • ${item.gradeLevel}",
                    subject = Subject.fromCode(item.subjectCode)
                )
            }
        }
        flashcards.forEach { card ->
            val front = if (lang == AppLanguage.VI) card.frontVi else card.frontEn
            val back = if (lang == AppLanguage.VI) card.backVi else card.backEn
            if (front.lowercase().contains(q) || back.lowercase().contains(q)) {
                results += GlobalSearchResult(
                    id = card.id,
                    kind = SearchResultKind.FLASHCARD,
                    title = front,
                    subtitle = back,
                    subject = Subject.fromCode(card.subjectCode)
                )
            }
        }
        return results.take(15)
    }
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = PreferencesManager(application)
    private val db = BrainPlayDatabase.getInstance(application)
    private val repository = BrainPlayRepository(db.brainPlayDao(), prefs, db.questionSrsDao())
    private val userProgressRepository: UserProgressRepository = RoomUserProgressRepository(db.userProgressDao())
    val aiRepository: AiRepository = PlaceholderAiRepository()
    val gameEvents = GameEventBus.events

    private val _localState = MutableStateFlow(BrainPlayUiState())

    private val ttsManager = TextToSpeechManager(application)

    private var examTimerJob: Job? = null
    private var gameTimerJob: Job? = null
    private var focusTimerJob: Job? = null

    private val coreDataFlow = combine(
        prefs.settingsFlow,
        repository.profileFlow,
        repository.questionsFlow,
        repository.mistakesFlow,
        repository.flashcardsFlow
    ) { settings, profile, questions, mistakes, flashcards ->
        SoundEffectsManager.setEnabled(settings.soundEnabled)
        CoreBundle(
            settings = settings,
            profile = profile ?: SeedData.defaultProfile(),
            questions = questions,
            mistakes = mistakes,
            flashcards = flashcards
        )
    }

    private val secondaryDataFlow = combine(
        repository.studyTasksFlow,
        repository.questsFlow,
        repository.badgesFlow,
        repository.activityLogsFlow,
        userProgressRepository.progressFlow
    ) { tasks, quests, badges, logs, progress ->
        SecondaryBundle(
            studyTasks = tasks,
            quests = quests,
            badges = badges,
            activityLogs = logs,
            userProgress = progress ?: UserProgressEntity()
        )
    }

    val uiState: StateFlow<BrainPlayUiState> = combine(
        coreDataFlow,
        secondaryDataFlow,
        repository.questionSrsFlow,
        _localState
    ) { core, sec, srsList, local ->
        val srsMap = srsList.associateBy { it.questionId }
        local.copy(
            isLoading = false,
            settings = core.settings,
            profile = core.profile,
            userProgress = sec.userProgress,
            questions = core.questions,
            questionSrsMap = srsMap,
            mistakes = core.mistakes,
            flashcards = core.flashcards,
            studyTasks = sec.studyTasks,
            quests = sec.quests,
            badges = sec.badges,
            activityLogs = sec.activityLogs,
            weakTopics = BrainPlayRepository.computeWeakTopics(core.mistakes, core.questions),
            subjectMastery = BrainPlayRepository.computeSubjectMastery(
                core.questions,
                core.mistakes,
                core.flashcards
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BrainPlayUiState(isLoading = true)
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            val profile = db.brainPlayDao().getProfileOnce() ?: SeedData.defaultProfile()
            userProgressRepository.ensureInitialized(
                initialXp = profile.xp,
                initialCoins = profile.coins,
                initialLevel = profile.level,
                initialStreak = profile.streakDays
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        AmbientFocusPlayer.stop()
        ttsManager.shutdown()
    }

    fun speakText(text: String, forceEnglish: Boolean = false) {
        val currentSettings = uiState.value.settings
        ttsManager.speak(
            text = text,
            language = currentSettings.language,
            forceEnglish = forceEnglish,
            speechRate = currentSettings.ttsSpeed
        )
    }

    fun updateSearchQuery(query: String) {
        _localState.update { it.copy(searchQuery = query) }
    }

    fun setLearnMode(mode: LearnMode) {
        _localState.update { it.copy(learnMode = mode) }
    }

    fun setFilters(grade: Int?, subject: Subject?) {
        _localState.update { it.copy(filterGrade = grade, filterSubject = subject) }
    }

    fun clearStatusMessage() {
        _localState.update { it.copy(statusMessage = null, isStatusError = false) }
    }

    // ---- Stage Quiz, SRS Adaptive Review & Mistake Drill ----
    fun startStageQuiz(gradeOverride: Int? = null, subjectOverride: Subject? = null) {
        val current = uiState.value
        val grade = gradeOverride ?: current.filterGrade
        val subject = subjectOverride ?: current.filterSubject
        val filtered = current.questions.filter { q ->
            (grade == null || q.gradeLevel == grade) &&
                (subject == null || q.subjectCode == subject.code)
        }
        val pool = SpacedRepetitionEngine.prioritizeQuestions(
            questions = filtered.shuffled(),
            srsMap = current.questionSrsMap
        ).take(8)

        _localState.update {
            it.copy(
                filterGrade = grade,
                filterSubject = subject,
                learnMode = LearnMode.STAGE_QUIZ,
                quizSession = QuizSessionState(
                    active = pool.isNotEmpty(),
                    isMistakeDrill = false,
                    isSrsReview = false,
                    questions = pool
                )
            )
        }
    }

    fun startSrsReviewSession() {
        val current = uiState.value
        val prioritized = SpacedRepetitionEngine.prioritizeQuestions(
            questions = current.questions,
            srsMap = current.questionSrsMap
        ).take(8)
        if (prioritized.isEmpty()) return

        _localState.update {
            it.copy(
                learnMode = LearnMode.STAGE_QUIZ,
                quizSession = QuizSessionState(
                    active = true,
                    isMistakeDrill = false,
                    isSrsReview = true,
                    questions = prioritized
                )
            )
        }
    }

    fun startMistakeDrill() {
        val current = uiState.value
        val qMap = current.questions.associateBy { it.id }
        val dueOrActive = current.mistakes
            .filter { !it.isResolved }
            .sortedBy { it.nextReviewAt }
            .mapNotNull { qMap[it.questionId] }
            .take(6)

        if (dueOrActive.isEmpty()) return
        _localState.update {
            it.copy(
                learnMode = LearnMode.STAGE_QUIZ,
                quizSession = QuizSessionState(
                    active = true,
                    isMistakeDrill = true,
                    isSrsReview = true,
                    questions = dueOrActive
                )
            )
        }
    }

    fun toggleQuizHint() {
        SoundEffectsManager.playFlip()
        _localState.update {
            it.copy(quizSession = it.quizSession.copy(showHint = !it.quizSession.showHint))
        }
    }

    fun useFiftyFiftyLifeline() {
        val session = _localState.value.quizSession
        if (!session.active || session.selectedOption != null || session.fiftyFiftyRemaining <= 0) return
        if (session.eliminatedOptions.isNotEmpty()) return
        val question = session.questions.getOrNull(session.currentIndex) ?: return
        val wrongIndices = (0..3).filter { it != question.correctIndex }.shuffled().take(2).toSet()
        SoundEffectsManager.playFlip()
        _localState.update {
            it.copy(
                quizSession = session.copy(
                    eliminatedOptions = wrongIndices,
                    fiftyFiftyRemaining = session.fiftyFiftyRemaining - 1
                )
            )
        }
    }

    fun activateDoubleXpLifeline() {
        val session = _localState.value.quizSession
        if (!session.active || session.selectedOption != null || session.doubleXpActive || session.doubleXpRemaining <= 0) return
        SoundEffectsManager.playCelebration()
        _localState.update {
            it.copy(
                quizSession = session.copy(
                    doubleXpActive = true,
                    doubleXpRemaining = session.doubleXpRemaining - 1
                )
            )
        }
    }

    fun selectQuizOption(index: Int) {
        val session = _localState.value.quizSession
        if (!session.active || session.selectedOption != null) return
        if (index in session.eliminatedOptions) return
        val question = session.questions.getOrNull(session.currentIndex) ?: return
        val isCorrect = index == question.correctIndex
        val nextCombo = if (isCorrect) session.combo + 1 else 0
        val baseXp = if (isCorrect) 20 + (nextCombo - 1) * 5 else 0
        val xp = if (session.doubleXpActive) baseXp * 2 else baseXp
        val coins = if (isCorrect) 10 + (if (nextCombo >= 3) 5 else 0) else 0
        val usedAssist = session.showHint || session.eliminatedOptions.isNotEmpty()

        if (isCorrect) SoundEffectsManager.playCorrect() else SoundEffectsManager.playWrong()

        _localState.update {
            it.copy(
                quizSession = session.copy(
                    selectedOption = index,
                    combo = nextCombo,
                    correctCount = session.correctCount + if (isCorrect) 1 else 0,
                    earnedXp = session.earnedXp + xp,
                    earnedCoins = session.earnedCoins + coins
                )
            )
        }

        viewModelScope.launch {
            val updatedSrs = repository.recordQuestionAttempt(
                question = question,
                selectedIndex = index,
                isCorrect = isCorrect,
                xpEarned = xp,
                coinsEarned = coins,
                usedAssist = usedAssist,
                combo = nextCombo
            )
            _localState.update { cur ->
                if (cur.quizSession.questions.getOrNull(cur.quizSession.currentIndex)?.id == question.id) {
                    cur.copy(quizSession = cur.quizSession.copy(lastSrsResult = updatedSrs))
                } else cur
            }
            userProgressRepository.recordQuestionAttempt(
                isCorrect = isCorrect,
                combo = nextCombo,
                xpDelta = xp,
                coinDelta = coins
            )
        }
    }

    fun advanceQuizQuestion() {
        val session = _localState.value.quizSession
        if (session.currentIndex + 1 < session.questions.size) {
            _localState.update {
                it.copy(
                    quizSession = session.copy(
                        currentIndex = session.currentIndex + 1,
                        selectedOption = null,
                        showHint = false,
                        eliminatedOptions = emptySet(),
                        doubleXpActive = false,
                        lastSrsResult = null
                    )
                )
            }
        } else {
            SoundEffectsManager.playCelebration()
            _localState.update {
                it.copy(quizSession = session.copy(finished = true))
            }
            viewModelScope.launch {
                repository.logSessionComplete(
                    category = if (session.isSrsReview) "SRS" else "QUIZ",
                    titleVi = "Vượt màn ${session.correctCount}/${session.questions.size} câu đúng",
                    titleEn = "Stage cleared: ${session.correctCount}/${session.questions.size} correct",
                    xpDelta = 0,
                    coinsDelta = 0,
                    detailText = "+${session.earnedXp} XP"
                )
            }
        }
    }

    fun closeQuizSession() {
        _localState.update { it.copy(quizSession = QuizSessionState()) }
    }

    // ---- Flashcards ----
    fun reviewFlashcard(card: FlashcardEntity, quality: Int) {
        viewModelScope.launch {
            repository.reviewFlashcard(card, quality)
            userProgressRepository.recordFlashcardReview(xpDelta = 10, coinDelta = 5)
        }
    }

    fun createCustomFlashcard(
        subject: Subject,
        grade: Int,
        front: String,
        back: String,
        hint: String
    ) {
        if (front.isBlank() || back.isBlank()) return
        SoundEffectsManager.playCorrect()
        viewModelScope.launch {
            repository.createCustomFlashcard(subject, grade, front, back, hint)
            val isVi = uiState.value.settings.language == AppLanguage.VI
            _localState.update {
                it.copy(
                    statusMessage = if (isVi) "Đã tạo Flashcard mới (+10 XP)!" else "Custom flashcard created (+10 XP)!",
                    isStatusError = false
                )
            }
        }
    }

    fun deleteFlashcard(id: Long) {
        SoundEffectsManager.playTap()
        viewModelScope.launch {
            repository.deleteFlashcard(id)
        }
    }

    // ---- Timed Mock Exam ----
    fun startMockExam() {
        val current = uiState.value
        val pool = current.questions.shuffled().take(8)
        if (pool.isEmpty()) return

        examTimerJob?.cancel()
        _localState.update {
            it.copy(
                learnMode = LearnMode.MOCK_EXAM,
                examSession = MockExamState(
                    active = true,
                    finished = false,
                    questions = pool,
                    secondsRemaining = 180
                )
            )
        }
        examTimerJob = viewModelScope.launch {
            while (true) {
                delay(1_000L)
                val exam = _localState.value.examSession
                if (!exam.active || exam.finished) break
                if (exam.secondsRemaining <= 1) {
                    submitMockExam()
                    break
                } else {
                    _localState.update {
                        it.copy(examSession = exam.copy(secondsRemaining = exam.secondsRemaining - 1))
                    }
                }
            }
        }
    }

    fun selectExamAnswer(questionIdx: Int, optionIdx: Int) {
        _localState.update { state ->
            val updated = state.examSession.answers.toMutableMap()
            updated[questionIdx] = optionIdx
            state.copy(examSession = state.examSession.copy(answers = updated))
        }
    }

    fun navigateExamQuestion(index: Int) {
        _localState.update { state ->
            state.copy(
                examSession = state.examSession.copy(
                    currentIndex = index.coerceIn(0, (state.examSession.questions.size - 1).coerceAtLeast(0))
                )
            )
        }
    }

    fun submitMockExam() {
        examTimerJob?.cancel()
        val exam = _localState.value.examSession
        if (!exam.active || exam.finished) return

        var correct = 0
        val misses = mutableListOf<Pair<QuestionEntity, Int>>()
        exam.questions.forEachIndexed { idx, q ->
            val chosen = exam.answers[idx] ?: -1
            if (chosen == q.correctIndex) {
                correct++
            } else {
                misses += q to chosen
            }
        }
        val xp = correct * 25 + 20
        val coins = correct * 12 + 10

        _localState.update {
            it.copy(
                examSession = exam.copy(
                    finished = true,
                    score = correct,
                    earnedXp = xp,
                    earnedCoins = coins
                )
            )
        }

        viewModelScope.launch {
            exam.questions.forEachIndexed { idx, q ->
                val chosen = exam.answers[idx] ?: -1
                val hit = chosen == q.correctIndex
                repository.recordQuestionAttempt(
                    question = q,
                    selectedIndex = chosen,
                    isCorrect = hit,
                    xpEarned = 0,
                    coinsEarned = 0,
                    usedAssist = false,
                    combo = if (hit) 1 else 0
                )
            }
            repository.logSessionComplete(
                category = "EXAM",
                titleVi = "Thi thử đạt $correct/${exam.questions.size}",
                titleEn = "Mock Exam scored $correct/${exam.questions.size}",
                xpDelta = xp,
                coinsDelta = coins,
                detailText = "${exam.secondsRemaining}s left"
            )
            userProgressRepository.awardProgress(xpDelta = xp, coinDelta = coins)
        }
    }

    fun closeMockExam() {
        examTimerJob?.cancel()
        _localState.update { it.copy(examSession = MockExamState()) }
    }

    // ---- Study Schedule ----
    fun addStudyTask(title: String, subject: Subject, time: String, durationMinutes: Int) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.addStudyTask(title.trim(), subject, time, durationMinutes)
        }
    }

    fun toggleStudyTask(task: StudyTaskEntity) {
        viewModelScope.launch {
            repository.toggleStudyTask(task)
        }
    }

    fun deleteStudyTask(id: Long) {
        viewModelScope.launch {
            repository.deleteStudyTask(id)
        }
    }

    // ---- AI Tutor Insights ----
    fun explainMistakeWithAi(question: QuestionEntity, selectedIndex: Int) {
        val lang = uiState.value.settings.language
        viewModelScope.launch {
            _localState.update { it.copy(isAiLoading = true) }
            val result = aiRepository.explainMistake(question, selectedIndex, lang)
            _localState.update { it.copy(isAiLoading = false, aiInsight = result) }
        }
    }

    fun generateWeaknessPlanWithAi(stat: WeakTopicStat) {
        val lang = uiState.value.settings.language
        viewModelScope.launch {
            _localState.update { it.copy(isAiLoading = true) }
            val result = aiRepository.generateWeaknessPlan(
                weakSubject = stat.subject,
                weakTopic = stat.topic,
                mistakeCount = stat.mistakeCount,
                language = lang
            )
            _localState.update { it.copy(isAiLoading = false, aiInsight = result) }
        }
    }

    fun dismissAiInsight() {
        _localState.update { it.copy(aiInsight = null) }
    }

    // ---- Educational Mini-Games & Friend Challenge ----
    fun startMiniGame(kind: MiniGameKind, customSeed: Int? = null, targetScore: Int? = null) {
        gameTimerJob?.cancel()
        val seed = customSeed ?: Random.nextInt(1000, 9999)
        val duration = when (kind) {
            MiniGameKind.MATH_BLITZ -> 60
            MiniGameKind.WORD_SPRINT -> 90
            MiniGameKind.LOGIC_LAB -> 120
            MiniGameKind.MATCH_PAIRS -> 60
            MiniGameKind.WORD_BUILDER -> 75
            MiniGameKind.BOSS_BATTLE -> 180
            else -> 60
        }

        if (kind == MiniGameKind.MATCH_PAIRS) {
            val tiles = generateMatchPairTiles(seed)
            _localState.update {
                it.copy(
                    miniGame = MiniGameSessionState(
                        kind = kind,
                        active = true,
                        seed = seed,
                        secondsLeft = duration,
                        totalRounds = 6,
                        matchPairTiles = tiles
                    )
                )
            }
            launchGameTimer()
            return
        }

        if (kind == MiniGameKind.WORD_BUILDER) {
            val firstWb = generateWordBuilderRound(seed, round = 0, solved = 0)
            _localState.update {
                it.copy(
                    miniGame = MiniGameSessionState(
                        kind = kind,
                        active = true,
                        seed = seed,
                        secondsLeft = duration,
                        totalRounds = 8,
                        wordBuilder = firstWb
                    )
                )
            }
            launchGameTimer()
            return
        }

        if (kind == MiniGameKind.BOSS_BATTLE) {
            val current = uiState.value
            val qMap = current.questions.associateBy { it.id }
            val mistakeQuestions = current.mistakes
                .filter { !it.isResolved }
                .mapNotNull { qMap[it.questionId] }
                .distinctBy { it.id }
            val extra = current.questions.filter { q -> mistakeQuestions.none { it.id == q.id } }.shuffled()
            val battlePool = (mistakeQuestions + extra).take(8)
            if (battlePool.isEmpty()) return

            _localState.update {
                it.copy(
                    miniGame = MiniGameSessionState(
                        kind = kind,
                        active = true,
                        seed = seed,
                        secondsLeft = duration,
                        totalRounds = battlePool.size,
                        bossBattle = BossBattleState(
                            bossHp = 100,
                            bossMaxHp = 100,
                            playerHearts = 3,
                            questions = battlePool,
                            currentIndex = 0
                        )
                    )
                )
            }
            launchGameTimer()
            return
        }

        val totalRounds = if (kind == MiniGameKind.LOGIC_LAB) 5 else 999
        val firstPuzzle = generateMiniGamePuzzle(kind, seed, round = 0)

        _localState.update {
            it.copy(
                miniGame = MiniGameSessionState(
                    kind = kind,
                    active = true,
                    finished = false,
                    seed = seed,
                    secondsLeft = duration,
                    score = 0,
                    combo = 0,
                    roundIndex = 0,
                    totalRounds = totalRounds,
                    currentPuzzle = firstPuzzle,
                    friendTargetScore = targetScore,
                    lastChallengeCode = ""
                )
            )
        }
        launchGameTimer()
    }

    private fun launchGameTimer() {
        gameTimerJob = viewModelScope.launch {
            while (true) {
                delay(1_000L)
                val mg = _localState.value.miniGame
                if (!mg.active || mg.finished) break
                if (mg.secondsLeft <= 1) {
                    finishMiniGame()
                    break
                } else {
                    _localState.update {
                        it.copy(miniGame = mg.copy(secondsLeft = mg.secondsLeft - 1))
                    }
                }
            }
        }
    }

    fun tapMatchPairTile(tileId: Int) {
        val mg = _localState.value.miniGame
        if (!mg.active || mg.finished || mg.kind != MiniGameKind.MATCH_PAIRS) return
        val tile = mg.matchPairTiles.firstOrNull { it.id == tileId } ?: return
        if (tile.isMatched || tileId in mg.selectedTileIds) return

        SoundEffectsManager.playFlip()
        val currentSelected = mg.selectedTileIds
        if (currentSelected.isEmpty()) {
            _localState.update {
                it.copy(miniGame = mg.copy(selectedTileIds = listOf(tileId)))
            }
        } else if (currentSelected.size == 1) {
            val firstTile = mg.matchPairTiles.firstOrNull { it.id == currentSelected.first() }
            if (firstTile != null && firstTile.pairId == tile.pairId) {
                SoundEffectsManager.playCorrect()
                val updatedTiles = mg.matchPairTiles.map {
                    if (it.id == firstTile.id || it.id == tile.id) it.copy(isMatched = true) else it
                }
                val nextMatched = mg.pairsMatchedCount + 1
                val nextCombo = mg.combo + 1
                val pts = 15 + (nextCombo - 1) * 5
                val allCleared = updatedTiles.all { it.isMatched }
                if (allCleared) {
                    // Respawn fresh board with bonus points if time left!
                    val nextRound = mg.roundIndex + 1
                    val freshTiles = generateMatchPairTiles(mg.seed + nextRound * 13)
                    _localState.update {
                        it.copy(
                            miniGame = mg.copy(
                                score = mg.score + pts + 20,
                                combo = nextCombo,
                                roundIndex = nextRound,
                                pairsMatchedCount = nextMatched,
                                selectedTileIds = emptyList(),
                                matchPairTiles = freshTiles
                            )
                        )
                    }
                } else {
                    _localState.update {
                        it.copy(
                            miniGame = mg.copy(
                                score = mg.score + pts,
                                combo = nextCombo,
                                pairsMatchedCount = nextMatched,
                                selectedTileIds = emptyList(),
                                matchPairTiles = updatedTiles
                            )
                        )
                    }
                }
            } else {
                SoundEffectsManager.playWrong()
                _localState.update {
                    it.copy(
                        miniGame = mg.copy(
                            combo = 0,
                            selectedTileIds = listOf(firstTile?.id ?: tileId, tileId)
                        )
                    )
                }
                viewModelScope.launch {
                    delay(420L)
                    _localState.update { latest ->
                        if (latest.miniGame.selectedTileIds.size == 2) {
                            latest.copy(miniGame = latest.miniGame.copy(selectedTileIds = emptyList()))
                        } else latest
                    }
                }
            }
        }
    }

    fun tapWordBuilderPoolLetter(poolIndex: Int) {
        val mg = _localState.value.miniGame
        if (!mg.active || mg.finished || mg.kind != MiniGameKind.WORD_BUILDER) return
        val wb = mg.wordBuilder
        if (poolIndex in wb.pickedIndices || poolIndex !in wb.poolLetters.indices) return

        SoundEffectsManager.playTap()
        val nextPicked = wb.pickedIndices + poolIndex
        val updatedWb = wb.copy(pickedIndices = nextPicked)

        if (updatedWb.builtWord.length == wb.targetWord.length) {
            if (updatedWb.builtWord.equals(wb.targetWord, ignoreCase = true)) {
                SoundEffectsManager.playCorrect()
                val nextCombo = mg.combo + 1
                val pts = 18 + (nextCombo - 1) * 4
                val nextRound = mg.roundIndex + 1
                val nextWb = generateWordBuilderRound(mg.seed, nextRound, wb.solvedCount + 1)
                _localState.update {
                    it.copy(
                        miniGame = mg.copy(
                            score = mg.score + pts,
                            combo = nextCombo,
                            roundIndex = nextRound,
                            wordBuilder = nextWb
                        )
                    )
                }
            } else {
                SoundEffectsManager.playWrong()
                _localState.update {
                    it.copy(
                        miniGame = mg.copy(
                            combo = 0,
                            wordBuilder = updatedWb
                        )
                    )
                }
                viewModelScope.launch {
                    delay(450L)
                    _localState.update { latest ->
                        latest.copy(
                            miniGame = latest.miniGame.copy(
                                wordBuilder = latest.miniGame.wordBuilder.copy(pickedIndices = emptyList())
                            )
                        )
                    }
                }
            }
        } else {
            _localState.update { it.copy(miniGame = mg.copy(wordBuilder = updatedWb)) }
        }
    }

    fun tapWordBuilderUndo() {
        val mg = _localState.value.miniGame
        if (mg.wordBuilder.pickedIndices.isEmpty()) return
        SoundEffectsManager.playTap()
        _localState.update {
            it.copy(
                miniGame = mg.copy(
                    wordBuilder = mg.wordBuilder.copy(pickedIndices = mg.wordBuilder.pickedIndices.dropLast(1))
                )
            )
        }
    }

    fun clearWordBuilderInput() {
        val mg = _localState.value.miniGame
        if (mg.wordBuilder.pickedIndices.isEmpty()) return
        SoundEffectsManager.playTap()
        _localState.update {
            it.copy(miniGame = mg.copy(wordBuilder = mg.wordBuilder.copy(pickedIndices = emptyList())))
        }
    }

    fun answerBossBattle(optionIndex: Int) {
        val mg = _localState.value.miniGame
        val boss = mg.bossBattle
        if (!mg.active || mg.finished || boss.selectedOption != null) return
        val q = boss.questions.getOrNull(boss.currentIndex) ?: return
        val isCorrect = optionIndex == q.correctIndex

        if (isCorrect) SoundEffectsManager.playCorrect() else SoundEffectsManager.playWrong()

        val nextCombo = if (isCorrect) mg.combo + 1 else 0
        val dmg = if (isCorrect) 18 + (nextCombo - 1) * 4 else 0
        val nextHp = (boss.bossHp - dmg).coerceAtLeast(0)
        val nextHearts = if (isCorrect) boss.playerHearts else (boss.playerHearts - 1).coerceAtLeast(0)
        val pts = if (isCorrect) 15 + nextCombo * 3 else 0

        _localState.update {
            it.copy(
                miniGame = mg.copy(
                    score = mg.score + pts,
                    combo = nextCombo,
                    bossBattle = boss.copy(
                        bossHp = nextHp,
                        playerHearts = nextHearts,
                        selectedOption = optionIndex,
                        won = nextHp == 0
                    )
                )
            )
        }

        viewModelScope.launch {
            repository.recordQuestionAttempt(q, optionIndex, isCorrect, xpEarned = 0, coinsEarned = 0)
        }
    }

    fun advanceBossBattle() {
        val mg = _localState.value.miniGame
        val boss = mg.bossBattle
        if (boss.bossHp <= 0 || boss.playerHearts <= 0 || boss.currentIndex + 1 >= boss.questions.size) {
            val defeatedBoss = boss.bossHp <= 0 || (boss.playerHearts > 0 && mg.score >= 60)
            _localState.update {
                it.copy(
                    miniGame = mg.copy(
                        bossBattle = boss.copy(won = defeatedBoss)
                    )
                )
            }
            finishMiniGame()
        } else {
            _localState.update {
                it.copy(
                    miniGame = mg.copy(
                        bossBattle = boss.copy(
                            currentIndex = boss.currentIndex + 1,
                            selectedOption = null
                        )
                    )
                )
            }
        }
    }

    fun answerMiniGame(selectedIndex: Int) {
        val mg = _localState.value.miniGame
        val puzzle = mg.currentPuzzle ?: return
        if (!mg.active || mg.finished) return

        val isCorrect = selectedIndex == puzzle.correctIndex
        if (isCorrect) SoundEffectsManager.playCorrect() else SoundEffectsManager.playWrong()
        val nextCombo = if (isCorrect) mg.combo + 1 else 0
        val points = if (isCorrect) 10 + (nextCombo - 1) * 3 else 0
        val nextRound = mg.roundIndex + 1

        if (mg.kind == MiniGameKind.LOGIC_LAB && nextRound >= mg.totalRounds) {
            _localState.update {
                it.copy(
                    miniGame = mg.copy(
                        score = mg.score + points,
                        combo = nextCombo,
                        roundIndex = nextRound
                    )
                )
            }
            finishMiniGame()
        } else {
            val nextPuzzle = generateMiniGamePuzzle(mg.kind, mg.seed, nextRound)
            _localState.update {
                it.copy(
                    miniGame = mg.copy(
                        score = mg.score + points,
                        combo = nextCombo,
                        roundIndex = nextRound,
                        currentPuzzle = nextPuzzle
                    )
                )
            }
        }
    }

    fun finishMiniGame() {
        gameTimerJob?.cancel()
        val mg = _localState.value.miniGame
        if (!mg.active || mg.finished) return
        SoundEffectsManager.playCelebration()

        val tag = when (mg.kind) {
            MiniGameKind.MATH_BLITZ -> "MATH"
            MiniGameKind.WORD_SPRINT -> "WORD"
            MiniGameKind.MATCH_PAIRS -> "PAIRS"
            MiniGameKind.WORD_BUILDER -> "BUILDER"
            MiniGameKind.BOSS_BATTLE -> "BOSS"
            else -> "LOGIC"
        }
        val code = "BP-$tag-${mg.seed}-${mg.score}"
        val bossBonus = mg.kind == MiniGameKind.BOSS_BATTLE && mg.bossBattle.won
        val xp = if (bossBonus) 80 else (mg.score / 2).coerceAtLeast(15)
        val coins = if (bossBonus) 50 else (mg.score / 4).coerceAtLeast(10)

        _localState.update {
            it.copy(
                miniGame = mg.copy(
                    finished = true,
                    lastChallengeCode = code
                )
            )
        }

        viewModelScope.launch {
            if (mg.kind == MiniGameKind.BOSS_BATTLE) {
                if (mg.bossBattle.won) {
                    repository.recordBossBattleWin()
                }
            } else {
                repository.updateMiniGameBest(tag, mg.score)
            }
            repository.logSessionComplete(
                category = "MINIGAME",
                titleVi = if (mg.kind == MiniGameKind.BOSS_BATTLE) {
                    if (mg.bossBattle.won) "Hạ gục Boss cuối tuần!" else "Thử sức Săn Boss"
                } else {
                    "Mini-game $tag đạt ${mg.score} điểm"
                },
                titleEn = if (mg.kind == MiniGameKind.BOSS_BATTLE) {
                    if (mg.bossBattle.won) "Defeated Weekly Boss!" else "Boss Battle Attempt"
                } else {
                    "Mini-game $tag scored ${mg.score} pts"
                },
                xpDelta = xp,
                coinsDelta = coins,
                detailText = code
            )
            userProgressRepository.awardProgress(
                xpDelta = xp,
                coinDelta = coins,
                diamondDelta = if (bossBonus) 3 else 0
            )
        }
    }

    fun launchFriendChallengeFromCode(rawCode: String): Boolean {
        val parts = rawCode.trim().uppercase().split("-")
        if (parts.size != 4 || parts[0] != "BP") return false
        val kind = when (parts[1]) {
            "MATH" -> MiniGameKind.MATH_BLITZ
            "WORD" -> MiniGameKind.WORD_SPRINT
            "LOGIC" -> MiniGameKind.LOGIC_LAB
            "PAIRS" -> MiniGameKind.MATCH_PAIRS
            "BUILDER" -> MiniGameKind.WORD_BUILDER
            else -> return false
        }
        val seed = parts[2].toIntOrNull() ?: return false
        val target = parts[3].toIntOrNull() ?: return false
        startMiniGame(kind, customSeed = seed, targetScore = target)
        return true
    }

    fun exitMiniGame() {
        gameTimerJob?.cancel()
        _localState.update { it.copy(miniGame = MiniGameSessionState()) }
    }

    // ---- Chibi, Pet & Quests ----
    fun updateProfileNameAndGrade(name: String, grade: Int) {
        viewModelScope.launch {
            repository.updateStudentNameAndGrade(name, grade)
        }
    }

    fun selectOrBuyHat(index: Int, cost: Int) {
        viewModelScope.launch {
            val ok = repository.selectOrBuyHat(index, cost)
            if (!ok) {
                val msg = if (uiState.value.settings.language == AppLanguage.VI) {
                    "Bạn chưa đủ Xu để mở khóa phụ kiện này."
                } else {
                    "Not enough Coins to unlock this headgear."
                }
                _localState.update { it.copy(statusMessage = msg, isStatusError = true) }
            }
        }
    }

    fun selectOrBuyOutfit(index: Int, cost: Int) {
        viewModelScope.launch {
            val ok = repository.selectOrBuyOutfit(index, cost)
            if (!ok) {
                val msg = if (uiState.value.settings.language == AppLanguage.VI) {
                    "Bạn chưa đủ Xu để mở khóa trang phục này."
                } else {
                    "Not enough Coins to unlock this outfit."
                }
                _localState.update { it.copy(statusMessage = msg, isStatusError = true) }
            }
        }
    }

    fun feedPet() {
        viewModelScope.launch {
            val ok = repository.feedPet()
            if (ok) {
                SoundEffectsManager.playPetHappy()
                userProgressRepository.updatePetState(PetMoodState.HAPPY.code)
                db.brainPlayDao().getProfileOnce()?.let { p ->
                    userProgressRepository.syncFromLegacyProfile(p.xp, p.coins, p.level, p.streakDays)
                }
            } else {
                val msg = if (uiState.value.settings.language == AppLanguage.VI) {
                    "Cần 10 Xu để cho thú cưng ăn!"
                } else {
                    "Need 10 Coins to feed your pet!"
                }
                _localState.update { it.copy(statusMessage = msg, isStatusError = true) }
            }
        }
    }

    fun playWithPet() {
        SoundEffectsManager.playPetHappy()
        viewModelScope.launch {
            repository.playWithPet()
            userProgressRepository.updatePetState(PetMoodState.EXCITED.code)
            db.brainPlayDao().getProfileOnce()?.let { p ->
                userProgressRepository.syncFromLegacyProfile(p.xp, p.coins, p.level, p.streakDays)
            }
        }
    }

    fun restPet() {
        SoundEffectsManager.playFlip()
        viewModelScope.launch {
            repository.restPet()
            userProgressRepository.updatePetState(PetMoodState.SLEEPY.code)
        }
    }

    fun trainPet() {
        viewModelScope.launch {
            val ok = repository.trainPet()
            val isVi = uiState.value.settings.language == AppLanguage.VI
            if (ok) {
                SoundEffectsManager.playCelebration()
                userProgressRepository.updatePetState(PetMoodState.TRAINING.code)
                db.brainPlayDao().getProfileOnce()?.let { p ->
                    userProgressRepository.syncFromLegacyProfile(p.xp, p.coins, p.level, p.streakDays)
                }
                _localState.update {
                    it.copy(
                        statusMessage = if (isVi) "Thú cưng luyện tập hăng say! +15 XP & +8 Xu" else "Pet training complete! +15 XP & +8 Coins",
                        isStatusError = false
                    )
                }
            } else {
                _localState.update {
                    it.copy(
                        statusMessage = if (isVi) "Thú cưng cần nghỉ ngơi (tối thiểu 15% năng lượng)." else "Pet needs rest first (at least 15% energy).",
                        isStatusError = true
                    )
                }
            }
        }
    }

    fun selectPetRoomTheme(themeIndex: Int) {
        SoundEffectsManager.playTap()
        viewModelScope.launch {
            userProgressRepository.updatePetState(
                moodState = uiState.value.userProgress.petMoodState,
                roomTheme = themeIndex.coerceIn(0, 2)
            )
        }
    }

    fun claimQuest(quest: QuestProgressEntity) {
        SoundEffectsManager.playCelebration()
        viewModelScope.launch {
            repository.claimQuest(quest)
            userProgressRepository.awardProgress(
                xpDelta = quest.rewardXp,
                coinDelta = quest.rewardCoins,
                diamondDelta = 1
            )
        }
    }

    fun buyStreakShield() {
        viewModelScope.launch {
            val ok = repository.buyStreakShield()
            val isVi = uiState.value.settings.language == AppLanguage.VI
            if (ok) {
                SoundEffectsManager.playCelebration()
                db.brainPlayDao().getProfileOnce()?.let { p ->
                    userProgressRepository.syncFromLegacyProfile(p.xp, p.coins, p.level, p.streakDays)
                }
                _localState.update {
                    it.copy(
                        statusMessage = if (isVi) "Đã trang bị thêm +1 Khiên bảo vệ Streak!" else "+1 Streak Shield equipped!",
                        isStatusError = false
                    )
                }
            } else {
                _localState.update {
                    it.copy(
                        statusMessage = if (isVi) "Cần 50 Xu để mua Khiên bảo vệ Streak." else "Need 50 Coins for a Streak Shield.",
                        isStatusError = true
                    )
                }
            }
        }
    }

    fun buyOrUsePetShopItem(itemId: Int, cost: Int) {
        viewModelScope.launch {
            val ok = repository.buyOrUsePetShopItem(itemId, cost)
            val isVi = uiState.value.settings.language == AppLanguage.VI
            if (ok) {
                SoundEffectsManager.playPetHappy()
                db.brainPlayDao().getProfileOnce()?.let { p ->
                    userProgressRepository.syncFromLegacyProfile(p.xp, p.coins, p.level, p.streakDays)
                }
            } else {
                _localState.update {
                    it.copy(
                        statusMessage = if (isVi) "Chưa đủ Xu cho vật phẩm này." else "Not enough Coins for this pet item.",
                        isStatusError = true
                    )
                }
            }
        }
    }

    // ---- Pomodoro Focus Timer & Ambient Audio ----
    fun selectFocusPreset(minutes: Int) {
        focusTimerJob?.cancel()
        AmbientFocusPlayer.stop()
        val mode = _localState.value.focusTimer.ambientMode
        _localState.update {
            it.copy(
                focusTimer = FocusTimerState(
                    presetMinutes = minutes,
                    secondsRemaining = minutes * 60,
                    isRunning = false,
                    ambientMode = mode
                )
            )
        }
    }

    fun setAmbientFocusMode(mode: AmbientFocusMode) {
        SoundEffectsManager.playTap()
        val current = _localState.value.focusTimer
        _localState.update {
            it.copy(focusTimer = current.copy(ambientMode = mode))
        }
        if (current.isRunning && mode != AmbientFocusMode.OFF) {
            AmbientFocusPlayer.start(mode)
        } else {
            AmbientFocusPlayer.stop()
        }
    }

    fun toggleFocusTimer() {
        val current = _localState.value.focusTimer
        if (current.isRunning) {
            focusTimerJob?.cancel()
            AmbientFocusPlayer.stop()
            _localState.update { it.copy(focusTimer = current.copy(isRunning = false)) }
        } else {
            _localState.update { it.copy(focusTimer = current.copy(isRunning = true)) }
            if (current.ambientMode != AmbientFocusMode.OFF) {
                AmbientFocusPlayer.start(current.ambientMode)
            }
            focusTimerJob?.cancel()
            focusTimerJob = viewModelScope.launch {
                while (true) {
                    delay(1_000L)
                    val timer = _localState.value.focusTimer
                    if (!timer.isRunning) break
                    if (timer.secondsRemaining <= 1) {
                        AmbientFocusPlayer.stop()
                        SoundEffectsManager.playCelebration()
                        val preset = timer.presetMinutes
                        _localState.update {
                            it.copy(
                                focusTimer = FocusTimerState(preset, preset * 60, false, timer.ambientMode),
                                statusMessage = if (uiState.value.settings.language == AppLanguage.VI) {
                                    "Hoàn thành phiên tập trung ${preset}p! +25 XP & +15 Xu"
                                } else {
                                    "Completed ${preset}m focus session! +25 XP & +15 Coins"
                                },
                                isStatusError = false
                            )
                        }
                        repository.logSessionComplete(
                            category = "FOCUS",
                            titleVi = "Hoàn thành Pomodoro ${preset} phút",
                            titleEn = "Completed ${preset}m Focus Timer",
                            xpDelta = 25,
                            coinsDelta = 15,
                            detailText = "${preset}m"
                        )
                        userProgressRepository.addStudyMinutes(preset)
                        userProgressRepository.awardProgress(xpDelta = 25, coinDelta = 15)
                        break
                    } else {
                        _localState.update {
                            it.copy(focusTimer = timer.copy(secondsRemaining = timer.secondsRemaining - 1))
                        }
                    }
                }
            }
        }
    }

    fun resetFocusTimer() {
        focusTimerJob?.cancel()
        AmbientFocusPlayer.stop()
        val current = _localState.value.focusTimer
        val preset = current.presetMinutes
        _localState.update {
            it.copy(focusTimer = FocusTimerState(preset, preset * 60, false, current.ambientMode))
        }
    }

    // ---- Settings & Backup ----
    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch { prefs.setLanguage(lang) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefs.setThemeMode(mode) }
    }

    fun setAccentTheme(accent: AccentTheme) {
        viewModelScope.launch { prefs.setAccentTheme(accent) }
    }

    fun setReduceMotion(reduce: Boolean) {
        viewModelScope.launch { prefs.setReduceMotion(reduce) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        SoundEffectsManager.setEnabled(enabled)
        if (enabled) SoundEffectsManager.playTap()
        viewModelScope.launch { prefs.setSoundEnabled(enabled) }
    }

    fun setReminderEnabled(enabled: Boolean) {
        val currentSettings = uiState.value.settings
        val appContext = getApplication<Application>()
        if (enabled) {
            StudyReminderScheduler.scheduleDailyReminder(
                appContext,
                currentSettings.reminderTime,
                currentSettings.language
            )
        } else {
            StudyReminderScheduler.cancelDailyReminder(appContext)
        }
        viewModelScope.launch { prefs.setReminderEnabled(enabled) }
    }

    fun setReminderTime(timeHhMm: String) {
        val currentSettings = uiState.value.settings
        val appContext = getApplication<Application>()
        if (currentSettings.reminderEnabled) {
            StudyReminderScheduler.scheduleDailyReminder(
                appContext,
                timeHhMm,
                currentSettings.language
            )
        }
        viewModelScope.launch { prefs.setReminderTime(timeHhMm) }
    }

    fun setDefaultGrade(grade: Int) {
        viewModelScope.launch {
            prefs.setSelectedGrade(grade)
            repository.updateStudentNameAndGrade(uiState.value.profile.displayName, grade)
        }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch { prefs.setFontScale(scale) }
    }

    fun setCardCornerDp(dp: Int) {
        viewModelScope.launch { prefs.setCardCornerDp(dp) }
    }

    fun setGlassAlpha(alpha: Float) {
        viewModelScope.launch { prefs.setGlassAlpha(alpha) }
    }

    fun setDailyGoalMinutes(minutes: Int) {
        viewModelScope.launch { prefs.setDailyGoalMinutes(minutes) }
    }

    fun setAiPersonality(personality: AiPersonality) {
        viewModelScope.launch { prefs.setAiPersonality(personality) }
    }

    fun setCurriculumOnlyMode(enabled: Boolean) {
        viewModelScope.launch { prefs.setCurriculumOnlyMode(enabled) }
    }

    fun setTtsSpeed(speed: Float) {
        viewModelScope.launch { prefs.setTtsSpeed(speed) }
    }

    suspend fun exportBackupJson(): String = repository.exportBackupJson()

    fun importBackupJson(json: String) {
        viewModelScope.launch {
            val res = repository.importBackupJson(json)
            val isVi = uiState.value.settings.language == AppLanguage.VI
            if (res.isSuccess) {
                _localState.update {
                    it.copy(
                        statusMessage = if (isVi) "Khôi phục dữ liệu thành công!" else "Backup restored successfully!",
                        isStatusError = false
                    )
                }
            } else {
                _localState.update {
                    it.copy(
                        statusMessage = if (isVi) "Tệp JSON không hợp lệ." else "Invalid backup JSON format.",
                        isStatusError = true
                    )
                }
            }
        }
    }

    // ---- Admin Portal ----
    fun unlockAdmin(pin: String) {
        val hash = PreferencesManager.sha256(pin.trim())
        if (hash == uiState.value.settings.adminPinHash) {
            _localState.update { it.copy(isAdminUnlocked = true, adminPinError = false) }
        } else {
            _localState.update { it.copy(adminPinError = true) }
        }
    }

    fun lockAdmin() {
        _localState.update { it.copy(isAdminUnlocked = false, adminPinError = false, aiDraft = null) }
    }

    fun updateAdminPin(newPin: String) {
        if (newPin.trim().length < 4) return
        viewModelScope.launch {
            prefs.updateAdminPin(newPin)
            val isVi = uiState.value.settings.language == AppLanguage.VI
            _localState.update {
                it.copy(
                    statusMessage = if (isVi) "Đã cập nhật mã PIN quản trị." else "Admin PIN updated.",
                    isStatusError = false
                )
            }
        }
    }

    fun saveQuestionFromAdmin(
        existingId: Long,
        grade: Int,
        subject: Subject,
        topic: String,
        difficulty: Difficulty,
        promptVi: String,
        promptEn: String,
        optionsVi: List<String>,
        optionsEn: List<String>,
        correctIndex: Int,
        explanationVi: String,
        explanationEn: String,
        hintVi: String,
        hintEn: String
    ) {
        if (promptVi.isBlank() && promptEn.isBlank()) return
        val safePromptVi = promptVi.ifBlank { promptEn }
        val safePromptEn = promptEn.ifBlank { promptVi }
        val safeOptsVi = optionsVi.mapIndexed { i, s -> s.ifBlank { optionsEn.getOrNull(i).orEmpty().ifBlank { "Option ${i + 1}" } } }
        val safeOptsEn = optionsEn.mapIndexed { i, s -> s.ifBlank { optionsVi.getOrNull(i).orEmpty().ifBlank { "Option ${i + 1}" } } }

        viewModelScope.launch {
            repository.saveQuestion(
                QuestionEntity(
                    id = existingId,
                    gradeLevel = grade.coerceIn(1, 12),
                    subjectCode = subject.code,
                    topic = topic.ifBlank { "General" },
                    difficultyCode = difficulty.code,
                    promptVi = safePromptVi,
                    promptEn = safePromptEn,
                    optionsJsonVi = encodeJsonStringList(safeOptsVi),
                    optionsJsonEn = encodeJsonStringList(safeOptsEn),
                    correctIndex = correctIndex.coerceIn(0, 3),
                    explanationVi = explanationVi.ifBlank { explanationEn },
                    explanationEn = explanationEn.ifBlank { explanationVi },
                    formulaHintVi = hintVi.ifBlank { hintEn },
                    formulaHintEn = hintEn.ifBlank { hintVi },
                    isCustom = true
                )
            )
        }
    }

    fun deleteQuestionFromAdmin(id: Long) {
        viewModelScope.launch { repository.deleteQuestion(id) }
    }

    fun restoreDefaultCurriculum() {
        viewModelScope.launch {
            repository.restoreDefaultCurriculum()
            val isVi = uiState.value.settings.language == AppLanguage.VI
            _localState.update {
                it.copy(
                    statusMessage = if (isVi) "Đã khôi phục bộ đề mặc định." else "Default curriculum restored.",
                    isStatusError = false
                )
            }
        }
    }

    fun requestAiQuestionDraft(grade: Int, subject: Subject, difficulty: Difficulty) {
        val lang = uiState.value.settings.language
        viewModelScope.launch {
            val draft = aiRepository.draftSampleQuestion(grade, subject, difficulty, lang)
            _localState.update { it.copy(aiDraft = draft) }
        }
    }

    fun clearAiDraft() {
        _localState.update { it.copy(aiDraft = null) }
    }

    private data class CoreBundle(
        val settings: AppSettings,
        val profile: StudentProfileEntity,
        val questions: List<QuestionEntity>,
        val mistakes: List<MistakeEntryEntity>,
        val flashcards: List<FlashcardEntity>
    )

    private data class SecondaryBundle(
        val studyTasks: List<StudyTaskEntity>,
        val quests: List<QuestProgressEntity>,
        val badges: List<BadgeEntity>,
        val activityLogs: List<ActivityLogEntity>,
        val userProgress: UserProgressEntity
    )

    companion object {
        private val vocabPairs = listOf(
            "Resilient" to "Kiên cường",
            "Hypothesis" to "Giả thuyết",
            "Velocity" to "Vận tốc",
            "Equation" to "Phương trình",
            "Ecosystem" to "Hệ sinh thái",
            "Analyze" to "Phân tích",
            "Sustainable" to "Bền vững",
            "Algorithm" to "Thuật toán",
            "Breakthrough" to "Đột phá",
            "Gravity" to "Trọng lực",
            "Fraction" to "Phân số",
            "Molecule" to "Phân tử",
            "Democracy" to "Dân chủ",
            "Perspective" to "Góc nhìn",
            "Achievement" to "Thành tựu",
            "Curiosity" to "Sự tò mò"
        )

        fun generateMiniGamePuzzle(kind: MiniGameKind, seed: Int, round: Int): MiniGameQuestion {
            val rng = Random(seed * 97 + round * 31)
            return when (kind) {
                MiniGameKind.MATH_BLITZ -> {
                    val levelBoost = (round / 4) * 5
                    val op = rng.nextInt(3)
                    val a = rng.nextInt(4, 18 + levelBoost)
                    val b = rng.nextInt(2, 12 + levelBoost / 2)
                    val (expr, ans) = when (op) {
                        0 -> "$a + $b = ?" to (a + b)
                        1 -> "${a + b} - $b = ?" to a
                        else -> {
                            val m1 = rng.nextInt(3, 13)
                            val m2 = rng.nextInt(3, 13)
                            "$m1 × $m2 = ?" to (m1 * m2)
                        }
                    }
                    val distractors = mutableSetOf<Int>()
                    while (distractors.size < 3) {
                        val delta = listOf(-4, -3, -2, -1, 1, 2, 3, 4, 5, 10).random(rng)
                        val candidate = (ans + delta).coerceAtLeast(1)
                        if (candidate != ans) distractors.add(candidate)
                    }
                    val allOpts = (distractors.toList() + ans).shuffled(rng)
                    val correctIdx = allOpts.indexOf(ans)
                    val optStrings = allOpts.map { it.toString() }
                    MiniGameQuestion(
                        promptVi = expr,
                        promptEn = expr,
                        optionsVi = optStrings,
                        optionsEn = optStrings,
                        correctIndex = correctIdx
                    )
                }

                MiniGameKind.WORD_SPRINT -> {
                    val idx = (seed + round * 3) % vocabPairs.size
                    val target = vocabPairs[idx]
                    val others = vocabPairs.filterIndexed { i, _ -> i != idx }.shuffled(rng).take(3)
                    val choices = (others + target).shuffled(rng)
                    val correctIdx = choices.indexOf(target)
                    MiniGameQuestion(
                        promptVi = "Nghĩa của từ \"${target.first}\" là gì?",
                        promptEn = "Choose Vietnamese meaning for \"${target.first}\":",
                        optionsVi = choices.map { it.second },
                        optionsEn = choices.map { it.second },
                        correctIndex = correctIdx
                    )
                }

                else -> {
                    // LOGIC_LAB: 5 distinct deterministic sequence/deduction puzzles
                    when (round % 5) {
                        0 -> {
                            val step = rng.nextInt(2, 6)
                            val start = rng.nextInt(2, 10)
                            val seq = List(4) { i -> start + step * (i * (i + 1) / 2) }
                            val ans = start + step * (4 * 5 / 2)
                            buildLogicQuestion(
                                "Tìm số tiếp theo: ${seq.joinToString(", ")}, ___",
                                "Find next number: ${seq.joinToString(", ")}, ___",
                                ans,
                                rng
                            )
                        }
                        1 -> {
                            val base = rng.nextInt(2, 5)
                            val seq = List(4) { i -> Math.pow(base.toDouble(), (i + 1).toDouble()).toInt() }
                            val ans = Math.pow(base.toDouble(), 5.0).toInt()
                            buildLogicQuestion(
                                "Quy luật lũy thừa: ${seq.joinToString(", ")}, ___",
                                "Power sequence: ${seq.joinToString(", ")}, ___",
                                ans,
                                rng
                            )
                        }
                        2 -> {
                            val a = rng.nextInt(2, 6)
                            val b = rng.nextInt(3, 8)
                            val s1 = a
                            val s2 = b
                            val s3 = a + b
                            val s4 = s2 + s3
                            val ans = s3 + s4
                            buildLogicQuestion(
                                "Dãy cộng dồn: $s1, $s2, $s3, $s4, ___",
                                "Additive sequence: $s1, $s2, $s3, $s4, ___",
                                ans,
                                rng
                            )
                        }
                        3 -> {
                            val k = rng.nextInt(3, 9)
                            val ans = k * k
                            val shown = listOf(1, 4, 9, 16, 25, 36).take(4)
                            MiniGameQuestion(
                                promptVi = "Nếu ▲ = $k thì ▲ × ▲ + $k bằng bao nhiêu?",
                                promptEn = "If ▲ = $k, what is ▲ × ▲ + $k?",
                                optionsVi = listOf("${ans + k}", "${ans}", "${ans - k}", "${k * 3}").shuffled(rng).also {},
                                optionsEn = emptyList(),
                                correctIndex = 0
                            ).let {
                                val realAns = ans + k
                                buildLogicQuestion(
                                    "Nếu ▲ = $k thì ▲ × ▲ + $k = ?",
                                    "If ▲ = $k, what is ▲ × ▲ + $k?",
                                    realAns,
                                    rng
                                )
                            }
                        }
                        else -> {
                            val n = rng.nextInt(5, 10)
                            val ans = n * (n - 1) / 2
                            buildLogicQuestion(
                                "Có $n đội bóng đấu vòng tròn 1 lượt. Tổng số trận đấu là?",
                                "$n teams play each other once. Total matches?",
                                ans,
                                rng
                            )
                        }
                    }
                }
            }
        }

        private fun buildLogicQuestion(
            promptVi: String,
            promptEn: String,
            ans: Int,
            rng: Random
        ): MiniGameQuestion {
            val distractors = mutableSetOf<Int>()
            while (distractors.size < 3) {
                val cand = (ans + listOf(-6, -4, -2, 2, 4, 6, 8, 10).random(rng)).coerceAtLeast(1)
                if (cand != ans) distractors.add(cand)
            }
            val opts = (distractors.toList() + ans).shuffled(rng)
            val idx = opts.indexOf(ans)
            val strOpts = opts.map { it.toString() }
            return MiniGameQuestion(
                promptVi = promptVi,
                promptEn = promptEn,
                optionsVi = strOpts,
                optionsEn = strOpts,
                correctIndex = idx
            )
        }

        private val matchPairPool = listOf(
            "a² - b²" to "(a-b)(a+b)",
            "sin²α + cos²α" to "1",
            "I = U / R" to "Ohm's Law",
            "F = m · a" to "Newton II",
            "Resilient" to "Kiên cường",
            "Velocity" to "Vận tốc",
            "Pythagore" to "a² + b² = c²",
            "H₂O" to "Nước / Water",
            "Hypothesis" to "Giả thuyết",
            "Δ = b² - 4ac" to "Discriminant",
            "C(n, 2)" to "n(n-1)/2",
            "Ecosystem" to "Hệ sinh thái"
        )

        fun generateMatchPairTiles(seed: Int): List<MatchPairTile> {
            val rng = Random(seed)
            val chosen = matchPairPool.shuffled(rng).take(6)
            val tiles = mutableListOf<MatchPairTile>()
            var idCounter = 0
            chosen.forEachIndexed { pairIdx, (left, right) ->
                tiles += MatchPairTile(id = idCounter++, pairId = pairIdx, label = left)
                tiles += MatchPairTile(id = idCounter++, pairId = pairIdx, label = right)
            }
            return tiles.shuffled(rng)
        }

        private val wordBuilderBank = listOf(
            Triple("PLANET", "Hành tinh", "Orbits a star in space"),
            Triple("ENERGY", "Năng lượng", "Measured in Joules"),
            Triple("BINARY", "Nhị phân", "Base-2 computer digits"),
            Triple("ORBIT", "Quỹ đạo", "Curved path around a planet"),
            Triple("SOLVE", "Giải quyết", "Find the answer to an equation"),
            Triple("FORCE", "Lực", "Mass times acceleration"),
            Triple("LOGIC", "Tư duy", "Reasoning with valid steps"),
            Triple("GRAPH", "Đồ thị", "Visual plot of points or functions"),
            Triple("ATOMS", "Nguyên tử", "Building blocks of matter"),
            Triple("RATIO", "Tỉ số", "Comparison of two quantities")
        )

        fun generateWordBuilderRound(seed: Int, round: Int, solved: Int): WordBuilderState {
            val rng = Random(seed + round * 17)
            val entry = wordBuilderBank[(seed + round) % wordBuilderBank.size]
            val letters = entry.first.toList().shuffled(rng)
            return WordBuilderState(
                targetWord = entry.first,
                hintVi = entry.second,
                hintEn = entry.third,
                poolLetters = letters,
                pickedIndices = emptyList(),
                solvedCount = solved
            )
        }
    }
}
