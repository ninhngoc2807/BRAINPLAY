package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.localization.LocalStrings
import com.example.model.AccentTheme
import com.example.model.AiPersonality
import com.example.model.AppLanguage
import com.example.model.ThemeMode
import com.example.ui.theme.AiOfflineNoticeBanner
import com.example.ui.theme.CoralError
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.viewmodel.BrainPlayUiState
import kotlinx.coroutines.launch

@Composable
fun SettingsAndBackupScreen(
    state: BrainPlayUiState,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetAccentTheme: (AccentTheme) -> Unit,
    onSetReduceMotion: (Boolean) -> Unit,
    onSetSoundEnabled: (Boolean) -> Unit,
    onSetReminderEnabled: (Boolean) -> Unit,
    onSetReminderTime: (String) -> Unit,
    onSetDefaultGrade: (Int) -> Unit,
    onSetFontScale: (Float) -> Unit,
    onSetCardCornerDp: (Int) -> Unit,
    onSetGlassAlpha: (Float) -> Unit,
    onSetDailyGoalMinutes: (Int) -> Unit,
    onSetAiPersonality: (AiPersonality) -> Unit,
    onSetCurriculumOnlyMode: (Boolean) -> Unit,
    onSetTtsSpeed: (Float) -> Unit,
    onExportBackupJson: suspend () -> String,
    onImportBackupJson: (String) -> Unit,
    onUnlockAdmin: (String) -> Unit,
    onShowAdminPortal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val isVi = state.settings.language == AppLanguage.VI
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    var showExportDialog by remember { mutableStateOf(false) }
    var exportedJsonText by remember { mutableStateOf("") }
    var showImportDialog by remember { mutableStateOf(false) }
    var importJsonInput by remember { mutableStateOf("") }
    var showAdminPinDialog by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onSetReminderEnabled(granted)
    }

    val createDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val json = onExportBackupJson()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray())
                }
            }
        }
    }

    val openDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            if (!content.isNullOrBlank()) {
                onImportBackupJson(content)
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_launcher_raw),
                    contentDescription = stringResource(id = R.string.cd_app_logo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Text(strings.settingsTitle, style = MaterialTheme.typography.headlineMedium)
            }
        }

        // AI Status Notice
        item {
            AiOfflineNoticeBanner(text = strings.aiNoticeBanner, isAiBanner = true)
        }

        // 1. Personalization
        item {
            LiquidGlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.settingsAppearance, style = MaterialTheme.typography.titleLarge)
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(strings.settingsLanguage, style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = state.settings.language == AppLanguage.VI,
                        onClick = { onSetLanguage(AppLanguage.VI) },
                        label = { Text("Tiếng Việt") },
                        modifier = Modifier.testTag("lang_vi_chip")
                    )
                    FilterChip(
                        selected = state.settings.language == AppLanguage.EN,
                        onClick = { onSetLanguage(AppLanguage.EN) },
                        label = { Text("English") },
                        modifier = Modifier.testTag("lang_en_chip")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(strings.settingsThemeMode, style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = state.settings.themeMode == mode,
                            onClick = { onSetThemeMode(mode) },
                            label = { Text(strings.themeModeName(mode)) },
                            modifier = Modifier.testTag("theme_${mode.code.lowercase()}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(strings.settingsAccent, style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AccentTheme.entries.forEach { accent ->
                        FilterChip(
                            selected = state.settings.accentTheme == accent,
                            onClick = { onSetAccentTheme(accent) },
                            label = { Text(strings.accentThemeName(accent)) },
                            modifier = Modifier.testTag("accent_${accent.code.lowercase()}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(strings.settingsGradeLabel, style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (1..12).forEach { g ->
                        FilterChip(
                            selected = state.settings.selectedGrade == g,
                            onClick = { onSetDefaultGrade(g) },
                            label = { Text("${strings.gradePrefix} $g") },
                            modifier = Modifier.testTag("grade_chip_$g")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isVi) "Cỡ chữ giao diện" else "Font Scale",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "${(state.settings.fontScale * 100).toInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = state.settings.fontScale,
                    onValueChange = onSetFontScale,
                    valueRange = 0.85f..1.30f,
                    modifier = Modifier.testTag("font_scale_slider")
                )

                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isVi) "Độ mờ Kính lỏng (Liquid Glass)" else "Liquid Glass Opacity",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "${(state.settings.glassAlpha * 100).toInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = state.settings.glassAlpha,
                    onValueChange = onSetGlassAlpha,
                    valueRange = 0.35f..0.95f,
                    modifier = Modifier.testTag("glass_alpha_slider")
                )

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isVi) "Độ bo góc thẻ kính" else "Card Corner Radius",
                    style = MaterialTheme.typography.titleSmall
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        12 to if (isVi) "Sắc nét (12dp)" else "Crisp (12dp)",
                        20 to if (isVi) "Cân bằng (20dp)" else "Balanced (20dp)",
                        28 to if (isVi) "Mềm mại (28dp)" else "Pillowy (28dp)"
                    ).forEach { (dp, label) ->
                        FilterChip(
                            selected = kotlin.math.abs(state.settings.cardCornerDp - dp) <= 4,
                            onClick = { onSetCardCornerDp(dp) },
                            label = { Text(label) },
                            modifier = Modifier.testTag("corner_chip_$dp")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.BatterySaver, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(strings.settingsReduceMotion, style = MaterialTheme.typography.titleSmall)
                            Text(
                                strings.settingsReduceMotionSub,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = state.settings.reduceMotion,
                        onCheckedChange = onSetReduceMotion,
                        modifier = Modifier.testTag("reduce_motion_switch")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(strings.settingsSoundTitle, style = MaterialTheme.typography.titleSmall)
                            Text(
                                strings.settingsSoundSub,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = state.settings.soundEnabled,
                        onCheckedChange = onSetSoundEnabled,
                        modifier = Modifier.testTag("sound_enabled_switch")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (isVi) "Mục tiêu học mỗi ngày" else "Daily Study Goal",
                    style = MaterialTheme.typography.titleSmall
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(15, 30, 60, 120).forEach { mins ->
                        FilterChip(
                            selected = state.settings.dailyGoalMinutes == mins,
                            onClick = { onSetDailyGoalMinutes(mins) },
                            label = { Text(if (isVi) "$mins phút" else "${mins}m") },
                            modifier = Modifier.testTag("daily_goal_chip_$mins")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (isVi) "Phong cách Trợ lý & Tốc độ đọc (TTS)" else "Coach Style & TTS Speed",
                    style = MaterialTheme.typography.titleSmall
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AiPersonality.entries.forEach { style ->
                        val label = when (style) {
                            AiPersonality.ENCOURAGING -> if (isVi) "Động viên" else "Encouraging"
                            AiPersonality.SERIOUS -> if (isVi) "Nghiêm túc" else "Focused"
                            AiPersonality.GENZ -> "Gen Z"
                        }
                        FilterChip(
                            selected = state.settings.aiPersonality == style,
                            onClick = { onSetAiPersonality(style) },
                            label = { Text(label) },
                            modifier = Modifier.testTag("ai_style_${style.code.lowercase()}")
                        )
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(0.75f, 1.0f, 1.25f, 1.5f).forEach { speed ->
                        FilterChip(
                            selected = kotlin.math.abs(state.settings.ttsSpeed - speed) < 0.05f,
                            onClick = { onSetTtsSpeed(speed) },
                            label = { Text("${speed}x") },
                            modifier = Modifier.testTag("tts_speed_${(speed * 100).toInt()}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isVi) "Bám sát SGK Kết nối tri thức" else "Curriculum-Aligned Focus",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = if (isVi) "Ưu tiên bài tập chuẩn chương trình lớp 1–12" else "Prioritize standard K–12 curriculum topics",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = state.settings.curriculumOnlyMode,
                        onCheckedChange = onSetCurriculumOnlyMode,
                        modifier = Modifier.testTag("curriculum_only_switch")
                    )
                }
            }
        }

        // 1B. Daily Study Reminder Notifications
        item {
            LiquidGlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(strings.reminderTitle, style = MaterialTheme.typography.titleSmall)
                            Text(
                                strings.reminderSub,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = state.settings.reminderEnabled,
                        onCheckedChange = { enabled ->
                            if (!enabled) {
                                onSetReminderEnabled(false)
                            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    onSetReminderEnabled(true)
                                } else {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            } else {
                                onSetReminderEnabled(true)
                            }
                        },
                        modifier = Modifier.testTag("reminder_enabled_switch")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(strings.reminderTimeLabel, style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("19:00", "19:30", "20:00", "20:30", "21:00").forEach { timePreset ->
                        FilterChip(
                            selected = state.settings.reminderTime == timePreset,
                            onClick = { onSetReminderTime(timePreset) },
                            label = { Text(timePreset) },
                            modifier = Modifier.testTag("reminder_time_${timePreset.replace(":", "")}")
                        )
                    }
                }
            }
        }

        // 2. Backup & Restore
        item {
            LiquidGlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Backup, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.settingsBackupTitle, style = MaterialTheme.typography.titleLarge)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            scope.launch {
                                exportedJsonText = onExportBackupJson()
                                showExportDialog = true
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("export_json_btn"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.settingsExportJson, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showImportDialog = true },
                        modifier = Modifier.weight(1f).testTag("import_json_btn"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.settingsImportJson, maxLines = 1)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { createDocLauncher.launch("brainplay_backup.json") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(strings.settingsExportToFile, style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = { openDocLauncher.launch(arrayOf("application/json", "text/plain")) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.settingsImportFromFile, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // 3. Protected Admin Portal Entry
        item {
            LiquidGlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.settingsAdminTitle, style = MaterialTheme.typography.titleLarge)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    strings.settingsAdminDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (state.isAdminUnlocked) {
                            onShowAdminPortal()
                        } else {
                            pinInput = ""
                            showAdminPinDialog = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("open_admin_portal_btn"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(strings.settingsOpenAdmin)
                }
            }
        }
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text(strings.settingsExportJson) },
            text = {
                OutlinedTextField(
                    value = exportedJsonText,
                    onValueChange = {},
                    readOnly = true,
                    maxLines = 10,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    clipboard.setText(AnnotatedString(exportedJsonText))
                    showExportDialog = false
                }) {
                    Text("Copy & ${strings.closeBtn}")
                }
            }
        )
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text(strings.settingsImportJson) },
            text = {
                OutlinedTextField(
                    value = importJsonInput,
                    onValueChange = { importJsonInput = it },
                    placeholder = { Text(strings.settingsPasteJsonHint) },
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onImportBackupJson(importJsonInput)
                    showImportDialog = false
                }) {
                    Text(strings.settingsImportJson)
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) {
                    Text(strings.adminCancelBtn)
                }
            }
        )
    }

    if (showAdminPinDialog) {
        AlertDialog(
            onDismissRequest = { showAdminPinDialog = false },
            title = { Text(strings.adminPinPrompt) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(strings.adminPinHint, style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { pinInput = it.filter { c -> c.isDigit() } },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        isError = state.adminPinError,
                        modifier = Modifier.fillMaxWidth().testTag("admin_pin_input")
                    )
                    if (state.adminPinError) {
                        Text(strings.adminWrongPin, color = CoralError, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUnlockAdmin(pinInput)
                        if (com.example.data.local.PreferencesManager.sha256(pinInput.trim()) == state.settings.adminPinHash) {
                            showAdminPinDialog = false
                            onShowAdminPortal()
                        }
                    },
                    modifier = Modifier.testTag("admin_pin_unlock_btn")
                ) {
                    Text(strings.adminUnlock)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAdminPinDialog = false }) {
                    Text(strings.adminCancelBtn)
                }
            }
        )
    }
}
