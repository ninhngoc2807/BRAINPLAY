package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.SoundEffectsManager
import com.example.data.local.SeedData
import com.example.data.repository.BrainPlayRepository
import com.example.data.repository.SpacedRepetitionEngine
import com.example.localization.LocalStrings
import com.example.model.AppLanguage
import com.example.model.LearnMode
import com.example.model.SearchResultKind
import com.example.model.Subject
import com.example.ui.components.ChibiHeroBadge
import com.example.ui.components.ScienceCalculatorDialog
import com.example.ui.components.ShopItemSticker
import com.example.ui.components.ShopStickerKind
import com.example.ui.components.StreakCalendarDialog
import com.example.ui.components.SubjectSticker
import com.example.ui.theme.AiOfflineNoticeBanner
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyberPrimary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LiquidProgressBar
import com.example.ui.theme.LocalBrainPlayColors
import com.example.ui.theme.StatBadgePill
import com.example.ui.theme.SunGold
import com.example.ui.theme.SunGoldDeep
import com.example.ui.viewmodel.BrainPlayUiState

@Composable
fun HomeDashboardScreen(
    state: BrainPlayUiState,
    onSearchChange: (String) -> Unit,
    onOpenLearnMode: (LearnMode) -> Unit,
    onStartSubjectStage: (Subject) -> Unit,
    onStartSrsReview: () -> Unit,
    onStartMistakeDrill: () -> Unit,
    onOpenMiniGames: () -> Unit,
    onOpenPetHub: () -> Unit,
    onAskAiWeakness: () -> Unit,
    onDismissAiInsight: () -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onCycleTheme: () -> Unit,
    onBuyStreakShield: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val profile = state.profile
    val levelProgress = BrainPlayRepository.xpProgressInLevel(profile.xp)
    val weakest = state.weakTopics.firstOrNull()
    var showFormulaSheet by remember { mutableStateOf(false) }
    var showCalculator by remember { mutableStateOf(false) }
    var showStreakCalendar by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Header HUD: Avatar, Name, Sound Toggle, Streak, XP, Coins
        item {
            LiquidGlassCard(
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ChibiHeroBadge(
                        hatIndex = profile.avatarHatIndex,
                        outfitIndex = profile.avatarOutfitIndex,
                        size = 64.dp,
                        modifier = Modifier.clickable { onOpenPetHub() }
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${strings.greetingHello} ${profile.displayName}!",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${strings.gradePrefix} ${profile.gradeLevel} · ${strings.levelLabel} ${profile.level}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LiquidProgressBar(
                            progress = levelProgress,
                            color = MaterialTheme.colorScheme.primary,
                            height = 9.dp
                        )
                    }
                    IconButton(
                        onClick = {
                            SoundEffectsManager.playTap()
                            onCycleTheme()
                        },
                        modifier = Modifier.testTag("home_theme_toggle_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Brightness6,
                            contentDescription = strings.settingsThemeMode,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = { onToggleSound(!state.settings.soundEnabled) },
                        modifier = Modifier.testTag("home_sound_toggle_btn")
                    ) {
                        Icon(
                            imageVector = if (state.settings.soundEnabled) {
                                Icons.AutoMirrored.Rounded.VolumeUp
                            } else {
                                Icons.AutoMirrored.Rounded.VolumeOff
                            },
                            contentDescription = strings.settingsSoundTitle,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatBadgePill(
                        icon = Icons.Rounded.LocalFireDepartment,
                        label = "${profile.streakDays}d (${profile.streakShields}🛡)",
                        tint = Color(0xFFF97316),
                        containerColor = Color(0xFFFFEDD5),
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .clickable {
                                SoundEffectsManager.playTap()
                                showStreakCalendar = true
                            }
                            .testTag("home_streak_pill")
                    )
                    StatBadgePill(
                        icon = Icons.Rounded.Bolt,
                        label = "${profile.xp} ${strings.xpLabel}",
                        tint = EmeraldPrimary,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    StatBadgePill(
                        icon = Icons.Rounded.MonetizationOn,
                        label = "${profile.coins} ${strings.coinsLabel}",
                        tint = SunGoldDeep,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 2. Global System Search Bar
        item {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("global_search_input"),
                placeholder = { Text(strings.searchPlaceholder) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.searchQuery.isNotBlank()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = strings.closeBtn)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.62f)
                )
            )
        }

        // Global Search Results Overlay Card
        if (state.searchQuery.isNotBlank()) {
            item {
                val results = state.searchResults()
                LiquidGlassCard {
                    if (results.isEmpty()) {
                        Text(
                            text = strings.searchNoResults,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        results.forEach { hit ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        SoundEffectsManager.playTap()
                                        when (hit.kind) {
                                            SearchResultKind.FLASHCARD -> onOpenLearnMode(LearnMode.FLASHCARDS)
                                            SearchResultKind.MISTAKE -> onOpenLearnMode(LearnMode.MISTAKES)
                                            SearchResultKind.QUESTION -> onStartSubjectStage(hit.subject)
                                        }
                                    }
                                    .padding(vertical = 10.dp, horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = when (hit.kind) {
                                        SearchResultKind.FLASHCARD -> Icons.Rounded.Style
                                        SearchResultKind.MISTAKE -> Icons.Rounded.ErrorOutline
                                        SearchResultKind.QUESTION -> Icons.Rounded.MenuBook
                                    },
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = hit.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${strings.subjectName(hit.subject)} · ${hit.subtitle}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Hero Banner Card + Quick Cheat Sheet CTA
        item {
            val isDark = LocalBrainPlayColors.current.isDark
            LiquidGlassCard(
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                ) {
                    Image(
                        painter = painterResource(
                            id = if (isDark) R.drawable.img_banner_dark else R.drawable.img_banner_light
                        ),
                        contentDescription = stringResource(id = R.string.cd_hero_banner),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(bottomEnd = 16.dp),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Text(
                            text = "BrainPlay · ${strings.gradePrefix} ${profile.gradeLevel}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = strings.heroTitle,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.heroSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                SoundEffectsManager.playTap()
                                onStartSrsReview()
                            },
                            modifier = Modifier
                                .weight(1.35f)
                                .height(48.dp)
                                .testTag("home_start_stage_button"),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (state.dueSrsQuestionsCount > 0) {
                                    if (state.settings.language == AppLanguage.VI) {
                                        "Ôn SRS (${state.dueSrsQuestionsCount})"
                                    } else {
                                        "SRS Review (${state.dueSrsQuestionsCount})"
                                    }
                                } else strings.startQuestCta,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                SoundEffectsManager.playFlip()
                                showFormulaSheet = true
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("home_formula_sheet_btn"),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Rounded.Functions, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.formulaSheetOpen, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = {
                                SoundEffectsManager.playTap()
                                showCalculator = true
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("home_calc_btn"),
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp)
                        ) {
                            Icon(Icons.Rounded.Calculate, contentDescription = strings.calculatorTitle, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }

        // 3B. Smart Spaced Repetition (SRS) Summary Card
        item {
            val isVi = state.settings.language == AppLanguage.VI
            val srsSummary = remember(state.questions, state.questionSrsMap) {
                SpacedRepetitionEngine.summarize(state.questions, state.questionSrsMap)
            }
            LiquidGlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        ShopItemSticker(kind = ShopStickerKind.STAR_BADGE, size = 46.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isVi) "Lịch ôn tập thông minh (SRS)" else "Smart Spaced Repetition (SRS)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isVi) {
                                    "Đến hạn: ${srsSummary.dueCount} · Đã nhớ sâu: ${srsSummary.masteredCount}/${state.questions.size}"
                                } else {
                                    "Due now: ${srsSummary.dueCount} · Mastered: ${srsSummary.masteredCount}/${state.questions.size}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Button(
                        onClick = {
                            SoundEffectsManager.playTap()
                            onStartSrsReview()
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberPrimary),
                        modifier = Modifier.height(48.dp).testTag("home_srs_review_btn")
                    ) {
                        Text(if (isVi) "Ôn ngay" else "Review")
                    }
                }
            }
        }

        // 4. Weakest Topic Spotlight ("Học đúng chỗ hổng") + AI Coach
        item {
            LiquidGlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Psychology,
                            contentDescription = null,
                            tint = if (weakest != null) CoralError else EmeraldPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.weakSpotTitle,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    if (state.dueMistakesCount > 0) {
                        Surface(
                            color = CoralError.copy(alpha = 0.14f),
                            shape = CircleShape
                        ) {
                            Text(
                                text = "${state.dueMistakesCount} ${strings.dueReviewsLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CoralError,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (weakest == null) {
                    Text(
                        text = strings.weakSpotEmpty,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = "${strings.subjectName(weakest.subject)}: ${weakest.topic} (${weakest.unresolvedCount} active)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                SoundEffectsManager.playTap()
                                onStartMistakeDrill()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_drill_mistakes_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = CoralError),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(strings.weakSpotAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        FilledTonalButton(
                            onClick = {
                                SoundEffectsManager.playTap()
                                onAskAiWeakness()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_ai_coach_btn"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.aiCoachButton, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // 5. Quick Learning Modules Grid (including Focus Timer)
        item {
            Text(
                text = strings.quickModulesTitle,
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickModuleTile(
                        title = strings.moduleStageQuiz,
                        subtitle = "${state.questions.size} Qs",
                        icon = Icons.Rounded.MenuBook,
                        tint = EmeraldPrimary,
                        onClick = { onOpenLearnMode(LearnMode.STAGE_QUIZ) },
                        modifier = Modifier.weight(1f).testTag("tile_stage_quiz")
                    )
                    QuickModuleTile(
                        title = strings.moduleFlashcards,
                        subtitle = "${state.dueFlashcardsCount} ${strings.dueReviewsLabel}",
                        icon = Icons.Rounded.Style,
                        tint = InfoBlue,
                        onClick = { onOpenLearnMode(LearnMode.FLASHCARDS) },
                        modifier = Modifier.weight(1f).testTag("tile_flashcards")
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickModuleTile(
                        title = strings.moduleMistakes,
                        subtitle = "${state.mistakes.count { !it.isResolved }} active",
                        icon = Icons.Rounded.ErrorOutline,
                        tint = CoralError,
                        onClick = { onOpenLearnMode(LearnMode.MISTAKES) },
                        modifier = Modifier.weight(1f).testTag("tile_mistakes")
                    )
                    QuickModuleTile(
                        title = strings.moduleMockExam,
                        subtitle = "3:00 min",
                        icon = Icons.Rounded.Timer,
                        tint = SunGoldDeep,
                        onClick = { onOpenLearnMode(LearnMode.MOCK_EXAM) },
                        modifier = Modifier.weight(1f).testTag("tile_mock_exam")
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickModuleTile(
                        title = strings.tabFocusTimer,
                        subtitle = "25:00 Pomodoro",
                        icon = Icons.Rounded.HourglassTop,
                        tint = EmeraldPrimary,
                        onClick = { onOpenLearnMode(LearnMode.FOCUS_TIMER) },
                        modifier = Modifier.weight(1f).testTag("tile_focus_timer")
                    )
                    QuickModuleTile(
                        title = strings.moduleMiniGames,
                        subtitle = "2–5 min",
                        icon = Icons.Rounded.SportsEsports,
                        tint = SunGoldDeep,
                        onClick = onOpenMiniGames,
                        modifier = Modifier.weight(1f).testTag("tile_minigames")
                    )
                }
            }
        }

        // 6. Subject Sticker Grid (2-Column Mobile-First Selection + Mastery)
        if (state.subjectMastery.isNotEmpty()) {
            item {
                val isVi = state.settings.language == AppLanguage.VI
                Text(
                    text = strings.skillMasteryTitle,
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    state.subjectMastery.chunked(2).forEach { rowStats ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowStats.forEach { stat ->
                                val color = when (stat.subject) {
                                    Subject.MATH -> EmeraldPrimary
                                    Subject.ENGLISH -> InfoBlue
                                    Subject.SCIENCE -> AmberPrimary
                                    Subject.LOGIC -> BerryPrimary
                                }
                                val practicedCount = state.questions.count { q ->
                                    q.subjectCode == stat.subject.code && state.questionSrsMap.containsKey(q.id)
                                }
                                LiquidGlassCard(
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("home_subject_card_${stat.subject.code.lowercase()}"),
                                    onClick = { onStartSubjectStage(stat.subject) },
                                    contentPadding = PaddingValues(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        SubjectSticker(
                                            subject = stat.subject,
                                            size = 48.dp
                                        )
                                        Text(
                                            text = "${stat.masteryPercent}%",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = color
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = strings.subjectName(stat.subject),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = if (isVi) {
                                            "Đã luyện $practicedCount/${stat.totalQuestions} câu"
                                        } else {
                                            "$practicedCount/${stat.totalQuestions} practiced"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    LiquidProgressBar(
                                        progress = (stat.masteryPercent / 100f).coerceIn(0f, 1f),
                                        color = color,
                                        height = 7.dp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 7. Weekly Study Activity Spark Chart
        item {
            val recentLogs = state.activityLogs.take(7).reversed()
            val barValues = if (recentLogs.isEmpty()) {
                listOf(15, 25, 20, 40, 30, 50, 45)
            } else {
                recentLogs.map { it.xpDelta.coerceAtLeast(10) }
            }
            val maxBar = (barValues.maxOrNull() ?: 50).coerceAtLeast(20)
            val primaryColor = MaterialTheme.colorScheme.primary

            LiquidGlassCard(onClick = { onOpenLearnMode(LearnMode.SCHEDULE) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.weeklyProgressTitle, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${state.studyTasks.count { !it.isCompleted }} tasks",
                        style = MaterialTheme.typography.labelSmall,
                        color = primaryColor
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                ) {
                    val count = barValues.size.coerceAtLeast(1)
                    val gap = 14.dp.toPx()
                    val barW = ((size.width - gap * (count - 1)) / count).coerceAtLeast(10f)
                    barValues.forEachIndexed { i, v ->
                        val ratio = (v.toFloat() / maxBar).coerceIn(0.18f, 1f)
                        val barH = size.height * ratio
                        val left = i * (barW + gap)
                        val top = size.height - barH
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(primaryColor, SunGold)
                            ),
                            topLeft = Offset(left, top),
                            size = Size(barW, barH),
                            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                        )
                    }
                }
            }
        }

        // 7. Today's Schedule Preview
        item {
            val nextTask = state.studyTasks.firstOrNull { !it.isCompleted }
            if (nextTask != null) {
                LiquidGlassCard(onClick = { onOpenLearnMode(LearnMode.SCHEDULE) }) {
                    Text(
                        text = strings.todayScheduleTitle,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val title = if (strings.language == AppLanguage.VI) nextTask.titleVi else nextTask.titleEn
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(title, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "${nextTask.scheduledTime} · ${nextTask.durationMinutes} min",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                    }
                }
            }
        }
    }

    // Formula & Grammar Cheat Sheet Dialog
    if (showFormulaSheet) {
        val isVi = state.settings.language == AppLanguage.VI
        var subjFilter by remember { mutableStateOf<Subject?>(null) }
        val items = remember(subjFilter) {
            SeedData.defaultFormulaReferences().filter { subjFilter == null || it.subject == subjFilter }
        }
        AlertDialog(
            onDismissRequest = { showFormulaSheet = false },
            title = { Text(strings.formulaSheetTitle) },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = subjFilter == null,
                            onClick = { subjFilter = null },
                            label = { Text(strings.allSubjects) }
                        )
                        Subject.entries.forEach { s ->
                            FilterChip(
                                selected = subjFilter == s,
                                onClick = { subjFilter = s },
                                label = { Text(strings.subjectName(s)) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(
                        modifier = Modifier.height(320.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(items.size) { idx ->
                            val item = items[idx]
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = if (isVi) item.titleVi else item.titleEn,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = item.formula,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = if (isVi) item.noteVi else item.noteEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showFormulaSheet = false }) { Text(strings.closeBtn) }
            }
        )
    }

    if (showCalculator) {
        ScienceCalculatorDialog(onDismiss = { showCalculator = false })
    }

    if (showStreakCalendar) {
        StreakCalendarDialog(
            streakDays = profile.streakDays,
            streakShields = profile.streakShields,
            activityLogs = state.activityLogs,
            onBuyShield = onBuyStreakShield,
            onDismiss = { showStreakCalendar = false }
        )
    }

    // AI Insight Dialog
    if (state.isAiLoading || state.aiInsight != null) {
        AlertDialog(
            onDismissRequest = onDismissAiInsight,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = SunGoldDeep)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(state.aiInsight?.title ?: strings.aiCoachButton)
                }
            },
            text = {
                if (state.isAiLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else if (state.aiInsight != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        AiOfflineNoticeBanner(text = strings.aiNoticeBanner, isAiBanner = true)
                        Text(
                            text = state.aiInsight.body,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onDismissAiInsight) {
                    Text(strings.closeBtn)
                }
            }
        )
    }
}

@Composable
private fun QuickModuleTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Surface(
            color = tint.copy(alpha = 0.16f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = title, tint = tint)
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}
