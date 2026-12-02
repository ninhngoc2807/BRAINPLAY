package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.QuestionEntity
import com.example.localization.LocalStrings
import com.example.model.AppLanguage
import com.example.model.Difficulty
import com.example.model.Subject
import com.example.ui.theme.AiOfflineNoticeBanner
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.SunGoldDeep
import com.example.ui.viewmodel.BrainPlayUiState

@Composable
fun AdminPortalScreen(
    state: BrainPlayUiState,
    onCloseAdmin: () -> Unit,
    onSaveQuestion: (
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
    ) -> Unit,
    onDeleteQuestion: (Long) -> Unit,
    onRestoreDefaults: () -> Unit,
    onUpdateAdminPin: (String) -> Unit,
    onRequestAiDraft: (Int, Subject, Difficulty) -> Unit,
    onClearAiDraft: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onCloseAdmin() }

    val strings = LocalStrings.current
    val isVi = state.settings.language == AppLanguage.VI
    var activeTab by remember { mutableIntStateOf(0) }
    var editingQuestion by remember { mutableStateOf<QuestionEntity?>(null) }
    var showEditorDialog by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onCloseAdmin) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.closeBtn)
                }
                Text(strings.settingsAdminTitle, style = MaterialTheme.typography.titleLarge)
            }
            OutlinedButton(onClick = onCloseAdmin, shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(strings.closeBtn)
            }
        }

        // Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                strings.adminDashboardTab,
                strings.adminQuestionsTab,
                strings.adminUsersTab,
                strings.adminLogsTab
            ).forEachIndexed { idx, label ->
                FilterChip(
                    selected = activeTab == idx,
                    onClick = { activeTab = idx },
                    label = { Text(label) },
                    modifier = Modifier.testTag("admin_tab_$idx")
                )
            }
        }

        when (activeTab) {
            0 -> AdminDashboardTab(state = state)
            1 -> AdminQuestionsTab(
                state = state,
                isVi = isVi,
                onNewQuestion = {
                    editingQuestion = null
                    showEditorDialog = true
                },
                onEditQuestion = { q ->
                    editingQuestion = q
                    showEditorDialog = true
                },
                onDeleteQuestion = onDeleteQuestion,
                onRestoreDefaults = onRestoreDefaults
            )
            2 -> AdminStudentAndSecurityTab(
                state = state,
                onUpdatePin = onUpdateAdminPin
            )
            else -> AdminLogsTab(state = state, isVi = isVi)
        }
    }

    if (showEditorDialog) {
        QuestionEditorDialog(
            initial = editingQuestion,
            aiDraft = state.aiDraft,
            aiNotice = strings.aiNoticeBanner,
            onRequestAiDraft = onRequestAiDraft,
            onDismiss = {
                onClearAiDraft()
                showEditorDialog = false
            },
            onSave = { id, grade, subj, topic, diff, pVi, pEn, oVi, oEn, cIdx, eVi, eEn, hVi, hEn ->
                onSaveQuestion(id, grade, subj, topic, diff, pVi, pEn, oVi, oEn, cIdx, eVi, eEn, hVi, hEn)
                onClearAiDraft()
                showEditorDialog = false
            }
        )
    }
}

@Composable
private fun AdminDashboardTab(state: BrainPlayUiState) {
    val strings = LocalStrings.current
    val customCount = state.questions.count { it.isCustom }
    val activeMistakes = state.mistakes.count { !it.isResolved }
    val resolvedMistakes = state.mistakes.count { it.isResolved }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminMetricCard(
                    label = strings.adminQuestionsTab,
                    value = "${state.questions.size}",
                    sub = "+$customCount custom",
                    modifier = Modifier.weight(1f)
                )
                AdminMetricCard(
                    label = strings.moduleFlashcards,
                    value = "${state.flashcards.size}",
                    sub = "${state.dueFlashcardsCount} due",
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminMetricCard(
                    label = strings.moduleMistakes,
                    value = "$activeMistakes",
                    sub = "$resolvedMistakes resolved",
                    modifier = Modifier.weight(1f)
                )
                AdminMetricCard(
                    label = strings.xpLabel,
                    value = "${state.profile.xp}",
                    sub = "${strings.levelLabel} ${state.profile.level}",
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            LiquidGlassCard {
                Text(strings.mistakeWeakChartTitle, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Subject.entries.forEach { subj ->
                    val qCount = state.questions.count { it.subjectCode == subj.code }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(strings.subjectName(subj), style = MaterialTheme.typography.bodyMedium)
                        Text("$qCount Qs", style = MaterialTheme.typography.titleSmall, color = EmeraldPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminMetricCard(
    label: String,
    value: String,
    sub: String,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary)
        Text(sub, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun AdminQuestionsTab(
    state: BrainPlayUiState,
    isVi: Boolean,
    onNewQuestion: () -> Unit,
    onEditQuestion: (QuestionEntity) -> Unit,
    onDeleteQuestion: (Long) -> Unit,
    onRestoreDefaults: () -> Unit
) {
    val strings = LocalStrings.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onNewQuestion,
                    modifier = Modifier.weight(1f).testTag("admin_add_question_btn"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.adminAddQuestion, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onRestoreDefaults,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(strings.adminResetData, style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        items(state.questions, key = { it.id }) { q ->
            LiquidGlassCard(contentPadding = PaddingValues(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${q.subjectCode} · ${strings.gradePrefix} ${q.gradeLevel} · ${q.topic}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (isVi) q.promptVi else q.promptEn,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    IconButton(onClick = { onEditQuestion(q) }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit")
                    }
                    IconButton(onClick = { onDeleteQuestion(q.id) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = strings.adminDeleteBtn, tint = CoralError)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminStudentAndSecurityTab(
    state: BrainPlayUiState,
    onUpdatePin: (String) -> Unit
) {
    val strings = LocalStrings.current
    var newPin by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LiquidGlassCard {
                Text(state.profile.displayName, style = MaterialTheme.typography.headlineSmall)
                Text(
                    "${strings.gradePrefix} ${state.profile.gradeLevel} · ${strings.levelLabel} ${state.profile.level} · ${state.profile.xp} XP · ${state.profile.coins} ${strings.coinsLabel}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        item {
            LiquidGlassCard {
                Text(strings.adminChangePin, style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { newPin = it.filter { c -> c.isDigit() } },
                    label = { Text("PIN (>= 4 digits)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (newPin.length >= 4) {
                            onUpdatePin(newPin)
                            newPin = ""
                        }
                    },
                    enabled = newPin.length >= 4,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(strings.adminSaveBtn)
                }
            }
        }
    }
}

@Composable
private fun AdminLogsTab(state: BrainPlayUiState, isVi: Boolean) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(state.activityLogs, key = { it.id }) { log ->
            LiquidGlassCard(contentPadding = PaddingValues(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = log.category,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Text(log.detailText, style = MaterialTheme.typography.labelSmall)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(if (isVi) log.titleVi else log.titleEn, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun QuestionEditorDialog(
    initial: QuestionEntity?,
    aiDraft: com.example.data.repository.AiQuestionDraft?,
    aiNotice: String,
    onRequestAiDraft: (Int, Subject, Difficulty) -> Unit,
    onDismiss: () -> Unit,
    onSave: (
        id: Long,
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
    ) -> Unit
) {
    val strings = LocalStrings.current
    var grade by remember { mutableIntStateOf(initial?.gradeLevel ?: 8) }
    var subject by remember { mutableStateOf(initial?.let { Subject.fromCode(it.subjectCode) } ?: Subject.MATH) }
    var difficulty by remember { mutableStateOf(initial?.let { Difficulty.fromCode(it.difficultyCode) } ?: Difficulty.MEDIUM) }
    var topic by remember { mutableStateOf(initial?.topic ?: "") }
    var promptVi by remember { mutableStateOf(initial?.promptVi ?: "") }
    var promptEn by remember { mutableStateOf(initial?.promptEn ?: "") }
    val initOpts = initial?.optionsVi().orEmpty()
    var opt0 by remember { mutableStateOf(initOpts.getOrElse(0) { "" }) }
    var opt1 by remember { mutableStateOf(initOpts.getOrElse(1) { "" }) }
    var opt2 by remember { mutableStateOf(initOpts.getOrElse(2) { "" }) }
    var opt3 by remember { mutableStateOf(initOpts.getOrElse(3) { "" }) }
    var correctIdx by remember { mutableIntStateOf(initial?.correctIndex ?: 0) }
    var explanationVi by remember { mutableStateOf(initial?.explanationVi ?: "") }
    var hintVi by remember { mutableStateOf(initial?.formulaHintVi ?: "") }

    LaunchedEffect(aiDraft) {
        if (aiDraft != null) {
            topic = aiDraft.topic
            promptVi = aiDraft.promptVi
            promptEn = aiDraft.promptEn
            opt0 = aiDraft.optionsVi.getOrElse(0) { "" }
            opt1 = aiDraft.optionsVi.getOrElse(1) { "" }
            opt2 = aiDraft.optionsVi.getOrElse(2) { "" }
            opt3 = aiDraft.optionsVi.getOrElse(3) { "" }
            correctIdx = aiDraft.correctIndex
            explanationVi = aiDraft.explanationVi
            hintVi = aiDraft.formulaHintVi
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.adminAddQuestion) },
        text = {
            LazyColumn(
                modifier = Modifier.height(380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    OutlinedButton(
                        onClick = { onRequestAiDraft(grade, subject, difficulty) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = SunGoldDeep, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.adminAiDraftBtn)
                    }
                    if (aiDraft != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        AiOfflineNoticeBanner(text = aiNotice)
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Subject.entries.forEach { s ->
                            FilterChip(
                                selected = subject == s,
                                onClick = { subject = s },
                                label = { Text(s.code, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = topic,
                        onValueChange = { topic = it },
                        label = { Text("Topic") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = promptVi,
                        onValueChange = { promptVi = it },
                        label = { Text("Prompt (VI)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = promptEn,
                        onValueChange = { promptEn = it },
                        label = { Text("Prompt (EN)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(value = opt0, onValueChange = { opt0 = it }, label = { Text("Option A") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = opt1, onValueChange = { opt1 = it }, label = { Text("Option B") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = opt2, onValueChange = { opt2 = it }, label = { Text("Option C") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = opt3, onValueChange = { opt3 = it }, label = { Text("Option D") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (0..3).forEach { idx ->
                            FilterChip(
                                selected = correctIdx == idx,
                                onClick = { correctIdx = idx },
                                label = { Text("Ans ${'A' + idx}") }
                            )
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = explanationVi,
                        onValueChange = { explanationVi = it },
                        label = { Text("Explanation") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = hintVi,
                        onValueChange = { hintVi = it },
                        label = { Text("Formula Hint") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val opts = listOf(opt0, opt1, opt2, opt3)
                    onSave(
                        initial?.id ?: 0L,
                        grade,
                        subject,
                        topic,
                        difficulty,
                        promptVi,
                        promptEn,
                        opts,
                        opts,
                        correctIdx,
                        explanationVi,
                        explanationVi,
                        hintVi,
                        hintVi
                    )
                },
                modifier = Modifier.testTag("admin_save_question_btn")
            ) {
                Text(strings.adminSaveBtn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.adminCancelBtn) }
        }
    )
}
