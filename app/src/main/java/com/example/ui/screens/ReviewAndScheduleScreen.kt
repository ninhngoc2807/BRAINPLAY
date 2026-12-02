package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.audio.SoundEffectsManager
import com.example.data.local.FlashcardEntity
import com.example.data.local.QuestionEntity
import com.example.data.local.StudyTaskEntity
import com.example.localization.LocalStrings
import com.example.model.AmbientFocusMode
import com.example.model.AppLanguage
import com.example.model.Subject
import com.example.ui.theme.AiOfflineNoticeBanner
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LocalReduceMotion
import com.example.ui.theme.SunGold
import com.example.ui.theme.SunGoldDeep
import com.example.ui.viewmodel.BrainPlayUiState
import com.example.ui.viewmodel.FocusTimerState

@Composable
fun FlashcardReviewPane(
    flashcards: List<FlashcardEntity>,
    language: AppLanguage,
    onReviewFlashcard: (FlashcardEntity, Int) -> Unit,
    onCreateFlashcard: (Subject, Int, String, String, String) -> Unit,
    onDeleteFlashcard: (Long) -> Unit,
    onSpeakText: (String, Boolean) -> Unit
) {
    val strings = LocalStrings.current
    val now = System.currentTimeMillis()
    val dueCards = flashcards.filter { it.nextReviewAt <= now }
    val activeQueue = dueCards.ifEmpty { flashcards }
    var index by remember(activeQueue.size) { mutableIntStateOf(0) }
    var flipped by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }
    val reduceMotion = LocalReduceMotion.current

    val currentCard = activeQueue.getOrNull(index % activeQueue.size.coerceAtLeast(1))

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LiquidGlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Style, contentDescription = null, tint = InfoBlue)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.moduleFlashcards, style = MaterialTheme.typography.titleLarge)
                    }
                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = CircleShape) {
                        Text(
                            text = "${dueCards.size} ${strings.flashcardDueCount}",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                if (dueCards.isEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = strings.flashcardAllCaughtUp,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        SoundEffectsManager.playTap()
                        showCreateDialog = true
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("create_flashcard_btn")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.flashcardCreateBtn)
                }
            }
        }

        if (currentCard != null) {
            item {
                val rotation by animateFloatAsState(
                    targetValue = if (flipped) 180f else 0f,
                    animationSpec = tween(durationMillis = if (reduceMotion) 0 else 320),
                    label = "flashcardFlip"
                )
                val isVi = language == AppLanguage.VI
                val frontText = if (isVi) currentCard.frontVi else currentCard.frontEn
                val backText = if (isVi) currentCard.backVi else currentCard.backEn
                val hintText = if (isVi) currentCard.hintVi else currentCard.hintEn
                val subj = Subject.fromCode(currentCard.subjectCode)
                val visibleText = if (rotation <= 90f) frontText else backText

                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(246.dp)
                        .graphicsLayer {
                            rotationY = rotation
                            cameraDistance = 12f * density
                        }
                        .testTag("flashcard_flip_card"),
                    onClick = {
                        SoundEffectsManager.playFlip()
                        flipped = !flipped
                    }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                if (rotation > 90f) rotationY = 180f
                            }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = CircleShape) {
                                Text(
                                    text = "${strings.subjectName(subj)} · ${strings.gradePrefix} ${currentCard.gradeLevel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = {
                                        onSpeakText(
                                            visibleText,
                                            currentCard.subjectCode == Subject.ENGLISH.code && rotation <= 90f
                                        )
                                    },
                                    modifier = Modifier.size(34.dp).testTag("flashcard_speak_btn")
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = strings.flashcardSpeakLabel,
                                        tint = InfoBlue,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                if (currentCard.isCustom) {
                                    IconButton(
                                        onClick = { onDeleteFlashcard(currentCard.id) },
                                        modifier = Modifier.size(34.dp).testTag("flashcard_delete_btn")
                                    ) {
                                        Icon(
                                            Icons.Rounded.Delete,
                                            contentDescription = strings.adminDeleteBtn,
                                            tint = CoralError,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.align(Alignment.Center).padding(top = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = visibleText,
                                style = MaterialTheme.typography.headlineSmall,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Flip, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (rotation <= 90f) strings.flashcardTapFlip else hintText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val ratings = listOf(
                        Triple(1, strings.rateForgot, CoralError),
                        Triple(3, strings.rateHard, SunGoldDeep),
                        Triple(4, strings.rateGood, InfoBlue),
                        Triple(5, strings.rateEasy, EmeraldPrimary)
                    )
                    ratings.forEach { (q, label, color) ->
                        Button(
                            onClick = {
                                SoundEffectsManager.playTap()
                                onReviewFlashcard(currentCard, q)
                                flipped = false
                                index = (index + 1) % activeQueue.size
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = color),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                            modifier = Modifier.weight(1f).testTag("flash_rate_$q")
                        ) {
                            Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var frontDraft by remember { mutableStateOf("") }
        var backDraft by remember { mutableStateOf("") }
        var hintDraft by remember { mutableStateOf("") }
        var subjDraft by remember { mutableStateOf(Subject.ENGLISH) }
        var gradeDraft by remember { mutableIntStateOf(8) }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text(strings.flashcardCreateTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Subject.entries.forEach { s ->
                            FilterChip(
                                selected = subjDraft == s,
                                onClick = { subjDraft = s },
                                label = { Text(strings.subjectName(s), style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        (1..12).forEach { g ->
                            FilterChip(
                                selected = gradeDraft == g,
                                onClick = { gradeDraft = g },
                                label = { Text("${strings.gradePrefix} $g", style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = frontDraft,
                        onValueChange = { frontDraft = it },
                        label = { Text(strings.flashcardFrontLabel) },
                        modifier = Modifier.fillMaxWidth().testTag("new_flashcard_front")
                    )
                    OutlinedTextField(
                        value = backDraft,
                        onValueChange = { backDraft = it },
                        label = { Text(strings.flashcardBackLabel) },
                        modifier = Modifier.fillMaxWidth().testTag("new_flashcard_back")
                    )
                    OutlinedTextField(
                        value = hintDraft,
                        onValueChange = { hintDraft = it },
                        label = { Text(strings.flashcardHintLabel) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (frontDraft.isNotBlank() && backDraft.isNotBlank()) {
                            onCreateFlashcard(subjDraft, gradeDraft, frontDraft, backDraft, hintDraft)
                            showCreateDialog = false
                        }
                    },
                    modifier = Modifier.testTag("save_flashcard_btn")
                ) {
                    Text(strings.adminSaveBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text(strings.adminCancelBtn) }
            }
        )
    }
}

@Composable
fun MistakeNotebookPane(
    state: BrainPlayUiState,
    onStartMistakeDrill: () -> Unit,
    onExplainWithAi: (QuestionEntity, Int) -> Unit,
    onDismissAiInsight: () -> Unit
) {
    val strings = LocalStrings.current
    val isVi = strings.language == AppLanguage.VI
    val qMap = state.questions.associateBy { it.id }
    val activeMistakes = state.mistakes.filter { !it.isResolved }
    val maxMistakes = (state.weakTopics.maxOfOrNull { it.mistakeCount } ?: 1).coerceAtLeast(1)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LiquidGlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = CoralError)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.mistakeNotebookTitle, style = MaterialTheme.typography.titleLarge)
                    }
                    Surface(color = CoralError.copy(alpha = 0.14f), shape = CircleShape) {
                        Text(
                            text = "${activeMistakes.size} active",
                            style = MaterialTheme.typography.labelSmall,
                            color = CoralError,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                if (activeMistakes.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onStartMistakeDrill,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("drill_mistakes_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = CoralError),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.mistakePracticeDue)
                    }
                }
            }
        }

        if (state.weakTopics.isNotEmpty()) {
            item {
                LiquidGlassCard {
                    Text(strings.mistakeWeakChartTitle, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(10.dp))
                    state.weakTopics.take(5).forEach { stat ->
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${strings.subjectName(stat.subject)} · ${stat.topic}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${stat.mistakeCount}x",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CoralError
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { stat.mistakeCount.toFloat() / maxMistakes },
                                modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                                color = CoralError,
                                trackColor = CoralError.copy(alpha = 0.15f),
                                strokeCap = StrokeCap.Round
                            )
                        }
                    }
                }
            }
        }

        if (activeMistakes.isEmpty()) {
            item {
                LiquidGlassCard {
                    Text(strings.mistakeEmptyTitle, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        strings.mistakeEmptySub,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(activeMistakes, key = { it.id }) { entry ->
                val q = qMap[entry.questionId]
                if (q != null) {
                    LiquidGlassCard(contentPadding = PaddingValues(14.dp)) {
                        Text(
                            text = "${q.topic} · ×${entry.wrongCount} · Streak ${entry.consecutiveCorrect}/2",
                            style = MaterialTheme.typography.labelSmall,
                            color = CoralError
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isVi) q.promptVi else q.promptEn,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { onExplainWithAi(q, entry.lastSelectedIndex) },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = SunGoldDeep, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.mistakeExplainAi)
                        }
                    }
                }
            }
        }
    }

    if (state.isAiLoading || state.aiInsight != null) {
        AlertDialog(
            onDismissRequest = onDismissAiInsight,
            title = { Text(state.aiInsight?.title ?: strings.mistakeExplainAi) },
            text = {
                if (state.isAiLoading) {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (state.aiInsight != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        AiOfflineNoticeBanner(text = strings.aiNoticeBanner)
                        Text(state.aiInsight.body, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onDismissAiInsight) { Text(strings.closeBtn) }
            }
        )
    }
}

@Composable
fun StudySchedulePane(
    tasks: List<StudyTaskEntity>,
    language: AppLanguage,
    onAddTask: (String, Subject, String, Int) -> Unit,
    onToggleTask: (StudyTaskEntity) -> Unit,
    onDeleteTask: (Long) -> Unit
) {
    val strings = LocalStrings.current
    var topicText by remember { mutableStateOf("") }
    var timeText by remember { mutableStateOf("19:30") }
    var durationText by remember { mutableStateOf("25") }
    var selectedSubject by remember { mutableStateOf(Subject.MATH) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LiquidGlassCard {
                Text(strings.scheduleAddTitle, style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = topicText,
                    onValueChange = { topicText = it },
                    label = { Text(strings.scheduleInputLabel) },
                    modifier = Modifier.fillMaxWidth().testTag("schedule_topic_input"),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = timeText,
                        onValueChange = { timeText = it },
                        label = { Text(strings.scheduleTimeLabel) },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = durationText,
                        onValueChange = { durationText = it.filter { ch -> ch.isDigit() } },
                        label = { Text(strings.scheduleDurationLabel) },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Subject.entries.forEach { subj ->
                        FilterChip(
                            selected = selectedSubject == subj,
                            onClick = { selectedSubject = subj },
                            label = { Text(strings.subjectName(subj), style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (topicText.isNotBlank()) {
                            onAddTask(topicText, selectedSubject, timeText, durationText.toIntOrNull() ?: 25)
                            topicText = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("schedule_add_btn"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.scheduleAddBtn)
                }
            }
        }

        if (tasks.isEmpty()) {
            item {
                LiquidGlassCard {
                    Text(
                        strings.scheduleEmpty,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(tasks, key = { it.id }) { task ->
                val title = if (language == AppLanguage.VI) task.titleVi else task.titleEn
                val subj = Subject.fromCode(task.subjectCode)
                LiquidGlassCard(
                    contentPadding = PaddingValues(14.dp),
                    onClick = { onToggleTask(task) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (task.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (task.isCompleted) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleSmall,
                                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                            )
                            Text(
                                text = "${strings.subjectName(subj)} · ${task.scheduledTime} · ${task.durationMinutes} min",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteTask(task.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = strings.adminDeleteBtn, tint = CoralError)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PomodoroFocusPane(
    focusTimer: FocusTimerState,
    onSelectPreset: (Int) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onSelectAmbientMode: (AmbientFocusMode) -> Unit
) {
    val strings = LocalStrings.current
    val reduceMotion = LocalReduceMotion.current
    val totalSeconds = (focusTimer.presetMinutes * 60).coerceAtLeast(1)
    val rawProgress = (focusTimer.secondsRemaining.toFloat() / totalSeconds).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 450),
        label = "focusRingProgress"
    )
    val mins = focusTimer.secondsRemaining / 60
    val secs = focusTimer.secondsRemaining % 60
    val primaryColor = MaterialTheme.colorScheme.primary

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Timer, contentDescription = null, tint = EmeraldPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.focusTitle, style = MaterialTheme.typography.titleLarge)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = strings.focusDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        15 to strings.focusPreset15,
                        25 to strings.focusPreset25,
                        5 to strings.focusPreset5
                    ).forEach { (minutes, label) ->
                        FilterChip(
                            selected = focusTimer.presetMinutes == minutes,
                            onClick = {
                                SoundEffectsManager.playTap()
                                onSelectPreset(minutes)
                            },
                            label = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("focus_preset_$minutes")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(204.dp)) {
                        val strokeWidth = 14.dp.toPx()
                        drawArc(
                            color = primaryColor.copy(alpha = 0.14f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = listOf(EmeraldPrimary, SunGold, InfoBlue, EmeraldPrimary)
                            ),
                            startAngle = -90f,
                            sweepAngle = 360f * animatedProgress,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "%02d:%02d".format(mins, secs),
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            color = if (focusTimer.isRunning) {
                                EmeraldPrimary.copy(alpha = 0.16f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                            },
                            shape = CircleShape
                        ) {
                            Text(
                                text = "${focusTimer.presetMinutes} min",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (focusTimer.isRunning) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = InfoBlue, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.focusAmbientLabel, style = MaterialTheme.typography.labelLarge)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        AmbientFocusMode.OFF to strings.ambientOff,
                        AmbientFocusMode.RAIN to strings.ambientRain,
                        AmbientFocusMode.OCEAN to strings.ambientOcean,
                        AmbientFocusMode.WHITE_NOISE to strings.ambientWhiteNoise
                    ).forEach { (mode, label) ->
                        FilterChip(
                            selected = focusTimer.ambientMode == mode,
                            onClick = { onSelectAmbientMode(mode) },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("ambient_${mode.name.lowercase()}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            SoundEffectsManager.playTap()
                            onToggleTimer()
                        },
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                            .testTag("focus_toggle_btn"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = if (focusTimer.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (focusTimer.isRunning) strings.focusPause else strings.focusStart)
                    }
                    OutlinedButton(
                        onClick = {
                            SoundEffectsManager.playTap()
                            onResetTimer()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("focus_reset_btn"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.focusReset)
                    }
                }
            }
        }
    }
}
