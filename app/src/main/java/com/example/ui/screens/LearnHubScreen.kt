package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Filter2
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.SoundEffectsManager
import com.example.data.local.FlashcardEntity
import com.example.data.local.QuestionEntity
import com.example.data.repository.SpacedRepetitionEngine
import com.example.localization.LocalStrings
import com.example.model.AmbientFocusMode
import com.example.model.AppLanguage
import com.example.model.LearnMode
import com.example.model.Subject
import com.example.ui.components.FeedbackStickerKind
import com.example.ui.components.MascotFeedbackSticker
import com.example.ui.components.ScienceCalculatorDialog
import com.example.ui.components.ScratchpadDialog
import com.example.ui.components.SubjectSticker
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyberPrimary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LiquidProgressBar
import com.example.ui.theme.LocalReduceMotion
import com.example.ui.theme.SunGoldDeep
import com.example.ui.viewmodel.BrainPlayUiState

@Composable
fun LearnHubScreen(
    state: BrainPlayUiState,
    onSelectMode: (LearnMode) -> Unit,
    onSelectFilters: (Int?, Subject?) -> Unit,
    onStartStageQuiz: () -> Unit,
    onStartSrsReview: () -> Unit,
    onToggleHint: () -> Unit,
    onUseFiftyFifty: () -> Unit,
    onActivateDoubleXp: () -> Unit,
    onSelectQuizOption: (Int) -> Unit,
    onAdvanceQuiz: () -> Unit,
    onCloseQuiz: () -> Unit,
    onReviewFlashcard: (FlashcardEntity, Int) -> Unit,
    onCreateFlashcard: (Subject, Int, String, String, String) -> Unit,
    onDeleteFlashcard: (Long) -> Unit,
    onSpeakText: (String, Boolean) -> Unit,
    onStartMistakeDrill: () -> Unit,
    onExplainMistakeAi: (QuestionEntity, Int) -> Unit,
    onDismissAiInsight: () -> Unit,
    onStartMockExam: () -> Unit,
    onSelectExamAnswer: (Int, Int) -> Unit,
    onNavigateExamQuestion: (Int) -> Unit,
    onSubmitMockExam: () -> Unit,
    onCloseMockExam: () -> Unit,
    onAddStudyTask: (String, Subject, String, Int) -> Unit,
    onToggleStudyTask: (com.example.data.local.StudyTaskEntity) -> Unit,
    onDeleteStudyTask: (Long) -> Unit,
    onSelectFocusPreset: (Int) -> Unit,
    onToggleFocusTimer: () -> Unit,
    onResetFocusTimer: () -> Unit,
    onSelectAmbientMode: (AmbientFocusMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val reduceMotion = LocalReduceMotion.current

    if (state.quizSession.active) {
        BackHandler { onCloseQuiz() }
        StageQuizRunner(
            state = state,
            onToggleHint = onToggleHint,
            onUseFiftyFifty = onUseFiftyFifty,
            onActivateDoubleXp = onActivateDoubleXp,
            onSelectOption = onSelectQuizOption,
            onAdvance = onAdvanceQuiz,
            onSpeakText = onSpeakText,
            onClose = onCloseQuiz,
            modifier = modifier
        )
        return
    }

    if (state.examSession.active) {
        BackHandler { onCloseMockExam() }
        TimedMockExamRunner(
            state = state,
            onSelectAnswer = onSelectExamAnswer,
            onNavigateQuestion = onNavigateExamQuestion,
            onSubmit = onSubmitMockExam,
            onClose = onCloseMockExam,
            modifier = modifier
        )
        return
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Sub-navigation pills for Learn & Review modules
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val tabs = listOf(
                LearnMode.STAGE_QUIZ to strings.tabStage,
                LearnMode.FLASHCARDS to strings.tabFlashcards,
                LearnMode.MISTAKES to strings.tabMistakes,
                LearnMode.MOCK_EXAM to strings.tabExam,
                LearnMode.SCHEDULE to strings.tabSchedule,
                LearnMode.FOCUS_TIMER to strings.tabFocusTimer
            )
            tabs.forEach { (mode, label) ->
                FilterChip(
                    selected = state.learnMode == mode,
                    onClick = {
                        SoundEffectsManager.playTap()
                        onSelectMode(mode)
                    },
                    label = { Text(label) },
                    modifier = Modifier.testTag("learn_tab_${mode.name.lowercase()}")
                )
            }
        }

        AnimatedContent(
            targetState = state.learnMode,
            transitionSpec = {
                if (reduceMotion) {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                } else {
                    (fadeIn(tween(240)) + slideInVertically(tween(240)) { it / 18 }) togetherWith
                        fadeOut(tween(160))
                }
            },
            label = "learnModeTransition",
            modifier = Modifier.weight(1f)
        ) { targetMode ->
            when (targetMode) {
                LearnMode.STAGE_QUIZ -> StageSelectionPane(
                    state = state,
                    onSelectFilters = onSelectFilters,
                    onStartStageQuiz = onStartStageQuiz,
                    onStartSrsReview = onStartSrsReview
                )
                LearnMode.FLASHCARDS -> FlashcardReviewPane(
                    flashcards = state.flashcards,
                    language = state.settings.language,
                    onReviewFlashcard = onReviewFlashcard,
                    onCreateFlashcard = onCreateFlashcard,
                    onDeleteFlashcard = onDeleteFlashcard,
                    onSpeakText = onSpeakText
                )
                LearnMode.MISTAKES -> MistakeNotebookPane(
                    state = state,
                    onStartMistakeDrill = onStartMistakeDrill,
                    onExplainWithAi = onExplainMistakeAi,
                    onDismissAiInsight = onDismissAiInsight
                )
                LearnMode.MOCK_EXAM -> MockExamIntroPane(
                    questionCount = state.questions.size.coerceAtMost(8),
                    onStartMockExam = onStartMockExam
                )
                LearnMode.SCHEDULE -> StudySchedulePane(
                    tasks = state.studyTasks,
                    language = state.settings.language,
                    onAddTask = onAddStudyTask,
                    onToggleTask = onToggleStudyTask,
                    onDeleteTask = onDeleteStudyTask
                )
                LearnMode.FOCUS_TIMER -> PomodoroFocusPane(
                    focusTimer = state.focusTimer,
                    onSelectPreset = onSelectFocusPreset,
                    onToggleTimer = onToggleFocusTimer,
                    onResetTimer = onResetFocusTimer,
                    onSelectAmbientMode = onSelectAmbientMode
                )
            }
        }
    }
}

@Composable
private fun StageSelectionPane(
    state: BrainPlayUiState,
    onSelectFilters: (Int?, Subject?) -> Unit,
    onStartStageQuiz: () -> Unit,
    onStartSrsReview: () -> Unit
) {
    val strings = LocalStrings.current
    val isVi = strings.language == AppLanguage.VI
    val nowMs = System.currentTimeMillis()
    val filtered = state.questions.filter { q ->
        (state.filterGrade == null || q.gradeLevel == state.filterGrade) &&
            (state.filterSubject == null || q.subjectCode == state.filterSubject.code)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LiquidGlassCard {
                Text(strings.learnHubTitle, style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(10.dp))

                // Subject filters
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = state.filterSubject == null,
                        onClick = { onSelectFilters(state.filterGrade, null) },
                        label = { Text(strings.allSubjects) }
                    )
                    Subject.entries.forEach { subj ->
                        FilterChip(
                            selected = state.filterSubject == subj,
                            onClick = { onSelectFilters(state.filterGrade, subj) },
                            label = { Text(strings.subjectName(subj)) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Grade filters (1..12)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = state.filterGrade == null,
                        onClick = { onSelectFilters(null, state.filterSubject) },
                        label = { Text(strings.allGrades) }
                    )
                    (1..12).forEach { g ->
                        FilterChip(
                            selected = state.filterGrade == g,
                            onClick = { onSelectFilters(g, state.filterSubject) },
                            label = { Text("${strings.gradePrefix} $g") }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                if (filtered.isEmpty()) {
                    Text(
                        text = strings.noQuestionsMatch,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onStartStageQuiz,
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("start_stage_quiz_btn"),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("${strings.startQuizBtn} (${filtered.size})")
                        }
                        OutlinedButton(
                            onClick = onStartSrsReview,
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("learn_srs_review_btn"),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Rounded.Psychology, contentDescription = null, tint = CyberPrimary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isVi) "SRS (${state.dueSrsQuestionsCount})" else "SRS (${state.dueSrsQuestionsCount})")
                        }
                    }
                }
            }
        }

        // Question preview cards with SRS state badge + School Sticker
        items(filtered.size) { index ->
            val q = filtered[index]
            val prompt = if (isVi) q.promptVi else q.promptEn
            val subj = Subject.fromCode(q.subjectCode)
            val srs = state.questionSrsMap[q.id]
            val srsStatusText = when {
                srs == null -> if (isVi) "Mới" else "New"
                srs.nextReviewAt <= nowMs -> if (isVi) "Đến hạn ôn" else "Due now"
                srs.repetitions >= 3 -> if (isVi) "Thuộc (${srs.intervalDays}d)" else "Mastered (${srs.intervalDays}d)"
                else -> if (isVi) "Hẹn ${srs.intervalDays}d" else "In ${srs.intervalDays}d"
            }
            val srsBadgeColor = when {
                srs == null -> InfoBlue
                srs.nextReviewAt <= nowMs -> CoralError
                srs.repetitions >= 3 -> EmeraldPrimary
                else -> CyberPrimary
            }
            LiquidGlassCard(contentPadding = PaddingValues(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SubjectSticker(subject = subj, size = 32.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = CircleShape
                        ) {
                            Text(
                                text = "${strings.subjectName(subj)} · ${strings.gradePrefix} ${q.gradeLevel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Surface(
                        color = srsBadgeColor.copy(alpha = 0.14f),
                        shape = CircleShape
                    ) {
                        Text(
                            text = srsStatusText,
                            style = MaterialTheme.typography.labelSmall,
                            color = srsBadgeColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(prompt, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun StageQuizRunner(
    state: BrainPlayUiState,
    onToggleHint: () -> Unit,
    onUseFiftyFifty: () -> Unit,
    onActivateDoubleXp: () -> Unit,
    onSelectOption: (Int) -> Unit,
    onAdvance: () -> Unit,
    onSpeakText: (String, Boolean) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val session = state.quizSession
    val isVi = strings.language == AppLanguage.VI
    var showScratchpad by remember { mutableStateOf(false) }
    var showCalculator by remember { mutableStateOf(false) }

    if (session.finished) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_badge_trophy),
                        contentDescription = stringResource(id = R.string.cd_trophy_badge),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(110.dp)
                            .clip(RoundedCornerShape(24.dp))
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(strings.sessionCompleteTitle, style = MaterialTheme.typography.headlineMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${session.correctCount}/${session.questions.size} · +${session.earnedXp} XP · +${session.earnedCoins} ${strings.coinsLabel}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Button(
                        onClick = onClose,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("quiz_done_btn"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(strings.closeBtn)
                    }
                }
            }
        }
        return
    }

    val question = session.questions.getOrNull(session.currentIndex) ?: return
    val prompt = if (isVi) question.promptVi else question.promptEn
    val options = if (isVi) question.optionsVi() else question.optionsEn()
    val explanation = if (isVi) question.explanationVi else question.explanationEn
    val hint = if (isVi) question.formulaHintVi else question.formulaHintEn
    val progress = (session.currentIndex + 1).toFloat() / session.questions.size.coerceAtLeast(1)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.Close, contentDescription = strings.closeBtn)
            }
            LiquidProgressBar(
                progress = progress,
                color = MaterialTheme.colorScheme.primary,
                height = 10.dp,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = { showScratchpad = true },
                modifier = Modifier.testTag("quiz_scratchpad_btn")
            ) {
                Icon(Icons.Rounded.Draw, contentDescription = strings.scratchpadTitle, tint = EmeraldPrimary)
            }
            IconButton(
                onClick = { showCalculator = true },
                modifier = Modifier.testTag("quiz_calc_btn")
            ) {
                Icon(Icons.Rounded.Calculate, contentDescription = strings.calculatorTitle, tint = MaterialTheme.colorScheme.primary)
            }
            if (session.combo > 1) {
                Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = CircleShape) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = SunGoldDeep, modifier = Modifier.size(16.dp))
                        Text("${session.combo}x", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        LiquidGlassCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${question.topic} · ${strings.gradePrefix} ${question.gradeLevel}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { onSpeakText(prompt, question.subjectCode == Subject.ENGLISH.code) },
                    modifier = Modifier.size(34.dp).testTag("quiz_speak_btn")
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = strings.flashcardSpeakLabel,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(prompt, style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(10.dp))

            // Quick Lifelines Toolbar: 50:50, Formula Hint, x2 XP
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onUseFiftyFifty,
                    enabled = session.selectedOption == null && session.fiftyFiftyRemaining > 0 && session.eliminatedOptions.isEmpty(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("quiz_lifeline_5050")
                ) {
                    Icon(Icons.Rounded.Filter2, contentDescription = null, tint = InfoBlue, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("50:50 (${session.fiftyFiftyRemaining})")
                }
                OutlinedButton(
                    onClick = onToggleHint,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("quiz_lifeline_hint")
                ) {
                    Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = SunGoldDeep, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.hintFormula)
                }
                OutlinedButton(
                    onClick = onActivateDoubleXp,
                    enabled = session.selectedOption == null && !session.doubleXpActive && session.doubleXpRemaining > 0,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("quiz_lifeline_2x")
                ) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, tint = CyberPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (session.doubleXpActive) "2x XP ON" else "2x XP (${session.doubleXpRemaining})")
                }
            }

            AnimatedVisibility(visible = session.showHint) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                ) {
                    Text(
                        text = hint,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }

        options.forEachIndexed { idx, optText ->
            val answered = session.selectedOption != null
            val eliminated = idx in session.eliminatedOptions
            val isSelected = session.selectedOption == idx
            val isCorrectOpt = idx == question.correctIndex
            val bgColor = when {
                eliminated -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.30f)
                !answered -> MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
                isCorrectOpt -> EmeraldPrimary.copy(alpha = 0.18f)
                isSelected -> CoralError.copy(alpha = 0.18f)
                else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
            }
            val borderColor = when {
                eliminated -> MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
                !answered -> MaterialTheme.colorScheme.outline
                isCorrectOpt -> EmeraldPrimary
                isSelected -> CoralError
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { alpha = if (eliminated) 0.42f else 1f }
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(enabled = !answered && !eliminated) { onSelectOption(idx) }
                    .testTag("quiz_option_$idx"),
                shape = RoundedCornerShape(16.dp),
                color = bgColor,
                border = BorderStroke(1.5.dp, borderColor)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${'A' + idx}. $optText",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    if (answered && isCorrectOpt) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldPrimary)
                    }
                }
            }
        }

        AnimatedVisibility(visible = session.selectedOption != null) {
            val isCorrect = session.selectedOption == question.correctIndex
            LiquidGlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isCorrect) strings.correctFeedback else strings.wrongFeedback,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isCorrect) EmeraldPrimary else CoralError,
                        modifier = Modifier.weight(1f)
                    )
                    MascotFeedbackSticker(
                        kind = when {
                            isCorrect && session.combo >= 3 -> FeedbackStickerKind.STREAK_FIRE
                            isCorrect -> FeedbackStickerKind.EXCELLENT
                            else -> FeedbackStickerKind.KEEP_GOING
                        },
                        isVi = isVi
                    )
                }
                session.lastSrsResult?.let { srs ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = CyberPrimary.copy(alpha = 0.14f),
                        shape = CircleShape
                    ) {
                        Text(
                            text = SpacedRepetitionEngine.formatNextReviewLabel(srs, strings.language),
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(explanation, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onAdvance,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("quiz_next_btn"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        if (session.currentIndex + 1 < session.questions.size) strings.nextQuestion
                        else strings.finishSession
                    )
                }
            }
        }
    }

    if (showScratchpad) {
        ScratchpadDialog(onDismiss = { showScratchpad = false })
    }
    if (showCalculator) {
        ScienceCalculatorDialog(onDismiss = { showCalculator = false })
    }
}

@Composable
private fun MockExamIntroPane(
    questionCount: Int,
    onStartMockExam: () -> Unit
) {
    val strings = LocalStrings.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Timer, contentDescription = null, tint = SunGoldDeep, modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(strings.mockExamTitle, style = MaterialTheme.typography.headlineSmall)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(strings.mockExamDesc, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onStartMockExam,
                enabled = questionCount > 0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("start_mock_exam_btn"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("$questionCount Q · ${strings.mockExamStart}")
            }
        }
    }
}

@Composable
private fun TimedMockExamRunner(
    state: BrainPlayUiState,
    onSelectAnswer: (Int, Int) -> Unit,
    onNavigateQuestion: (Int) -> Unit,
    onSubmit: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val exam = state.examSession
    val isVi = strings.language == AppLanguage.VI
    var showScratchpad by remember { mutableStateOf(false) }
    var showCalculator by remember { mutableStateOf(false) }

    if (exam.finished) {
        Box(
            modifier = modifier.fillMaxSize().padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_badge_trophy),
                        contentDescription = stringResource(id = R.string.cd_trophy_badge),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(100.dp).clip(RoundedCornerShape(22.dp))
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(strings.sessionCompleteTitle, style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = "${exam.score}/${exam.questions.size} · +${exam.earnedXp} XP · +${exam.earnedCoins} ${strings.coinsLabel}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onClose,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(strings.closeBtn)
                    }
                }
            }
        }
        return
    }

    val q = exam.questions.getOrNull(exam.currentIndex) ?: return
    val opts = if (isVi) q.optionsVi() else q.optionsEn()
    val mins = exam.secondsRemaining / 60
    val secs = exam.secondsRemaining % 60

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.Close, contentDescription = strings.closeBtn)
            }
            Surface(
                color = if (exam.secondsRemaining < 30) CoralError.copy(alpha = 0.16f) else MaterialTheme.colorScheme.secondaryContainer,
                shape = CircleShape
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "%02d:%02d".format(mins, secs),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { showScratchpad = true }) {
                    Icon(Icons.Rounded.Draw, contentDescription = strings.scratchpadTitle, tint = EmeraldPrimary)
                }
                IconButton(onClick = { showCalculator = true }) {
                    Icon(Icons.Rounded.Calculate, contentDescription = strings.calculatorTitle, tint = MaterialTheme.colorScheme.primary)
                }
                Button(
                    onClick = onSubmit,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(strings.mockExamSubmit)
                }
            }
        }

        // Question navigator pills
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            exam.questions.indices.forEach { idx ->
                val isCurrent = idx == exam.currentIndex
                val isAnswered = exam.answers.containsKey(idx)
                FilterChip(
                    selected = isCurrent,
                    onClick = { onNavigateQuestion(idx) },
                    label = {
                        Text(
                            text = if (isAnswered) "${idx + 1} ✓" else "${idx + 1}",
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        LiquidGlassCard {
            Text(
                text = "Q${exam.currentIndex + 1}/${exam.questions.size} · ${q.topic}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(if (isVi) q.promptVi else q.promptEn, style = MaterialTheme.typography.titleLarge)
        }

        opts.forEachIndexed { optIdx, text ->
            val selected = exam.answers[exam.currentIndex] == optIdx
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSelectAnswer(exam.currentIndex, optIdx) },
                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                border = BorderStroke(
                    1.5.dp,
                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "${'A' + optIdx}. $text",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(
                onClick = { onNavigateQuestion(exam.currentIndex - 1) },
                enabled = exam.currentIndex > 0
            ) {
                Text("←")
            }
            OutlinedButton(
                onClick = { onNavigateQuestion(exam.currentIndex + 1) },
                enabled = exam.currentIndex + 1 < exam.questions.size
            ) {
                Text("→")
            }
        }
    }

    if (showScratchpad) {
        ScratchpadDialog(onDismiss = { showScratchpad = false })
    }
    if (showCalculator) {
        ScienceCalculatorDialog(onDismiss = { showCalculator = false })
    }
}
