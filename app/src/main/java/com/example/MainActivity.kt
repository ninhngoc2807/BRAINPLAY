package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.events.GameEvent
import com.example.localization.LocalStrings
import com.example.localization.stringsFor
import com.example.model.AppLanguage
import com.example.model.AppTab
import com.example.model.LearnMode
import com.example.model.ThemeMode
import com.example.ui.screens.AdminPortalScreen
import com.example.ui.screens.HeroPetScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.LearnHubScreen
import com.example.ui.screens.MiniGamesScreen
import com.example.ui.screens.SettingsAndBackupScreen
import com.example.ui.theme.BrainPlayTheme
import com.example.ui.theme.GlassAmbientBackground
import com.example.ui.theme.LiquidGlassFloatingNavBar
import com.example.ui.theme.LiquidNavItem
import com.example.ui.theme.LocalBrainPlayColors
import com.example.ui.theme.LocalReduceMotion
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val strings = stringsFor(state.settings.language)

            BrainPlayTheme(
                themeMode = state.settings.themeMode,
                accentTheme = state.settings.accentTheme,
                reduceMotion = state.settings.reduceMotion,
                fontScaleMultiplier = state.settings.fontScale,
                cardCornerDp = state.settings.cardCornerDp,
                glassAlpha = state.settings.glassAlpha
            ) {
                CompositionLocalProvider(LocalStrings provides strings) {
                    BrainPlayRootApp(viewModel = viewModel)
                }
            }
        }
    }
}

private data class NavDestinationItem(
    val tab: AppTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
private fun BrainPlayRootApp(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = LocalStrings.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppTab.HOME.route
    val snackbarHostState = remember { SnackbarHostState() }
    var showAdminPortal by rememberSaveable { mutableStateOf(false) }
    var quickMenuExpanded by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.gameEvents.collect { event ->
            val isVi = state.settings.language == AppLanguage.VI
            when (event) {
                is GameEvent.LevelUp -> snackbarHostState.showSnackbar(
                    if (isVi) "Chúc mừng! Thăng cấp Lv.${event.newLevel}!" else "Level Up! Reached Lv.${event.newLevel}!"
                )
                is GameEvent.ComboMilestone -> snackbarHostState.showSnackbar(
                    if (isVi) "Chuỗi Combo x${event.combo}! (+1 Kim cương)" else "Combo Streak x${event.combo}! (+1 Diamond)"
                )
                else -> Unit
            }
        }
    }

    val navItems = listOf(
        NavDestinationItem(AppTab.HOME, strings.navHome, Icons.Rounded.Home, Icons.Outlined.Home),
        NavDestinationItem(AppTab.LEARN, strings.navLearn, Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
        NavDestinationItem(AppTab.GAMES, strings.navGames, Icons.Rounded.SportsEsports, Icons.Outlined.SportsEsports),
        NavDestinationItem(AppTab.PET, strings.navPet, Icons.Rounded.Pets, Icons.Outlined.Pets),
        NavDestinationItem(AppTab.SETTINGS, strings.navSettings, Icons.Rounded.Settings, Icons.Outlined.Settings)
    )

    val navigateToTab: (AppTab) -> Unit = { tab ->
        showAdminPortal = false
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    GlassAmbientBackground {
        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator()
                    Text(strings.loadingText, style = MaterialTheme.typography.bodyMedium)
                }
            }
            return@GlassAmbientBackground
        }

        if (showAdminPortal && state.isAdminUnlocked) {
            Scaffold(
                containerColor = Color.Transparent,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter
                ) {
                    AdminPortalScreen(
                        state = state,
                        onCloseAdmin = {
                            showAdminPortal = false
                            viewModel.lockAdmin()
                        },
                        onSaveQuestion = viewModel::saveQuestionFromAdmin,
                        onDeleteQuestion = viewModel::deleteQuestionFromAdmin,
                        onRestoreDefaults = viewModel::restoreDefaultCurriculum,
                        onUpdateAdminPin = viewModel::updateAdminPin,
                        onRequestAiDraft = viewModel::requestAiQuestionDraft,
                        onClearAiDraft = viewModel::clearAiDraft,
                        modifier = Modifier.widthIn(max = 860.dp)
                    )
                }
            }
            return@GlassAmbientBackground
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWideScreen = maxWidth >= 600.dp
            val ext = LocalBrainPlayColors.current

            if (isWideScreen) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    NavigationRail(
                        containerColor = ext.glassSurfaceElevated,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.weight(0.2f))
                        navItems.forEach { item ->
                            val selected = currentRoute == item.tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                modifier = Modifier.testTag("nav_${item.tab.route}")
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    Scaffold(
                        containerColor = Color.Transparent,
                        snackbarHost = { SnackbarHost(snackbarHostState) }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            BrainPlayNavHost(
                                navController = navController,
                                viewModel = viewModel,
                                state = state,
                                navigateToTab = navigateToTab,
                                onOpenAdminPortal = { showAdminPortal = true },
                                modifier = Modifier.widthIn(max = 840.dp)
                            )
                        }
                    }
                }
            } else {
                val hideFloatingNav = (currentRoute == AppTab.LEARN.route &&
                    (state.quizSession.active || state.examSession.active)) ||
                    (currentRoute == AppTab.GAMES.route && state.miniGame.active)

                Box(modifier = Modifier.fillMaxSize()) {
                    BrainPlayNavHost(
                        navController = navController,
                        viewModel = viewModel,
                        state = state,
                        navigateToTab = navigateToTab,
                        onOpenAdminPortal = { showAdminPortal = true },
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.displayCutout))
                    )

                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = if (hideFloatingNav) 18.dp else 96.dp)
                    )

                    if (!hideFloatingNav) {
                        QuickMenuFloatingPanel(
                            expanded = quickMenuExpanded,
                            isVi = state.settings.language == AppLanguage.VI,
                            reduceMotion = state.settings.reduceMotion,
                            themeMode = state.settings.themeMode,
                            onToggleExpand = { quickMenuExpanded = !quickMenuExpanded },
                            onOpenMistakes = {
                                quickMenuExpanded = false
                                viewModel.setLearnMode(LearnMode.MISTAKES)
                                navigateToTab(AppTab.LEARN)
                            },
                            onOpenFocus = {
                                quickMenuExpanded = false
                                viewModel.setLearnMode(LearnMode.FOCUS_TIMER)
                                navigateToTab(AppTab.LEARN)
                            },
                            onToggleReduceMotion = {
                                viewModel.setReduceMotion(!state.settings.reduceMotion)
                            },
                            onCycleTheme = {
                                val next = when (state.settings.themeMode) {
                                    ThemeMode.SYSTEM -> ThemeMode.LIGHT
                                    ThemeMode.LIGHT -> ThemeMode.DARK
                                    ThemeMode.DARK -> ThemeMode.AMOLED
                                    ThemeMode.AMOLED -> ThemeMode.SYSTEM
                                }
                                viewModel.setThemeMode(next)
                            },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .navigationBarsPadding()
                                .padding(end = 16.dp, bottom = 92.dp)
                        )

                        LiquidGlassFloatingNavBar(
                            items = navItems.map {
                                LiquidNavItem(
                                    route = it.tab.route,
                                    label = it.label,
                                    selectedIcon = it.selectedIcon,
                                    unselectedIcon = it.unselectedIcon
                                )
                            },
                            selectedRoute = currentRoute,
                            onSelect = { route ->
                                quickMenuExpanded = false
                                AppTab.entries.find { it.route == route }?.let(navigateToTab)
                            },
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BrainPlayNavHost(
    navController: androidx.navigation.NavHostController,
    viewModel: MainViewModel,
    state: com.example.ui.viewmodel.BrainPlayUiState,
    navigateToTab: (AppTab) -> Unit,
    onOpenAdminPortal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    NavHost(
        navController = navController,
        startDestination = AppTab.HOME.route,
        enterTransition = {
            if (reduceMotion) EnterTransition.None
            else fadeIn(tween(240)) + scaleIn(initialScale = 0.98f, animationSpec = tween(240))
        },
        exitTransition = {
            if (reduceMotion) ExitTransition.None else fadeOut(tween(160))
        },
        popEnterTransition = {
            if (reduceMotion) EnterTransition.None
            else fadeIn(tween(240)) + scaleIn(initialScale = 0.98f, animationSpec = tween(240))
        },
        popExitTransition = {
            if (reduceMotion) ExitTransition.None else fadeOut(tween(160))
        },
        modifier = modifier.fillMaxSize()
    ) {
        composable(AppTab.HOME.route) {
            HomeDashboardScreen(
                state = state,
                onSearchChange = viewModel::updateSearchQuery,
                onOpenLearnMode = { mode ->
                    viewModel.setLearnMode(mode)
                    navigateToTab(AppTab.LEARN)
                },
                onStartSubjectStage = { subject ->
                    viewModel.startStageQuiz(subjectOverride = subject)
                    navigateToTab(AppTab.LEARN)
                },
                onStartSrsReview = {
                    viewModel.startSrsReviewSession()
                    navigateToTab(AppTab.LEARN)
                },
                onStartMistakeDrill = {
                    viewModel.startMistakeDrill()
                    navigateToTab(AppTab.LEARN)
                },
                onOpenMiniGames = { navigateToTab(AppTab.GAMES) },
                onOpenPetHub = { navigateToTab(AppTab.PET) },
                onAskAiWeakness = {
                    state.weakTopics.firstOrNull()?.let { viewModel.generateWeaknessPlanWithAi(it) }
                },
                onDismissAiInsight = viewModel::dismissAiInsight,
                onToggleSound = viewModel::setSoundEnabled,
                onCycleTheme = {
                    val next = when (state.settings.themeMode) {
                        ThemeMode.SYSTEM -> ThemeMode.LIGHT
                        ThemeMode.LIGHT -> ThemeMode.DARK
                        ThemeMode.DARK -> ThemeMode.AMOLED
                        ThemeMode.AMOLED -> ThemeMode.SYSTEM
                    }
                    viewModel.setThemeMode(next)
                },
                onBuyStreakShield = viewModel::buyStreakShield
            )
        }

        composable(AppTab.LEARN.route) {
            LearnHubScreen(
                state = state,
                onSelectMode = viewModel::setLearnMode,
                onSelectFilters = viewModel::setFilters,
                onStartStageQuiz = { viewModel.startStageQuiz() },
                onStartSrsReview = { viewModel.startSrsReviewSession() },
                onToggleHint = viewModel::toggleQuizHint,
                onUseFiftyFifty = viewModel::useFiftyFiftyLifeline,
                onActivateDoubleXp = viewModel::activateDoubleXpLifeline,
                onSelectQuizOption = viewModel::selectQuizOption,
                onAdvanceQuiz = viewModel::advanceQuizQuestion,
                onCloseQuiz = viewModel::closeQuizSession,
                onReviewFlashcard = viewModel::reviewFlashcard,
                onCreateFlashcard = viewModel::createCustomFlashcard,
                onDeleteFlashcard = viewModel::deleteFlashcard,
                onSpeakText = viewModel::speakText,
                onStartMistakeDrill = viewModel::startMistakeDrill,
                onExplainMistakeAi = viewModel::explainMistakeWithAi,
                onDismissAiInsight = viewModel::dismissAiInsight,
                onStartMockExam = viewModel::startMockExam,
                onSelectExamAnswer = viewModel::selectExamAnswer,
                onNavigateExamQuestion = viewModel::navigateExamQuestion,
                onSubmitMockExam = viewModel::submitMockExam,
                onCloseMockExam = viewModel::closeMockExam,
                onAddStudyTask = viewModel::addStudyTask,
                onToggleStudyTask = viewModel::toggleStudyTask,
                onDeleteStudyTask = viewModel::deleteStudyTask,
                onSelectFocusPreset = viewModel::selectFocusPreset,
                onToggleFocusTimer = viewModel::toggleFocusTimer,
                onResetFocusTimer = viewModel::resetFocusTimer,
                onSelectAmbientMode = viewModel::setAmbientFocusMode
            )
        }

        composable(AppTab.GAMES.route) {
            MiniGamesScreen(
                state = state,
                onStartMiniGame = { kind -> viewModel.startMiniGame(kind) },
                onAnswerMiniGame = viewModel::answerMiniGame,
                onTapMatchPair = viewModel::tapMatchPairTile,
                onTapWordBuilderLetter = viewModel::tapWordBuilderPoolLetter,
                onWordBuilderUndo = viewModel::tapWordBuilderUndo,
                onWordBuilderClear = viewModel::clearWordBuilderInput,
                onAnswerBoss = viewModel::answerBossBattle,
                onAdvanceBoss = viewModel::advanceBossBattle,
                onExitMiniGame = viewModel::exitMiniGame,
                onLaunchChallengeCode = viewModel::launchFriendChallengeFromCode
            )
        }

        composable(AppTab.PET.route) {
            HeroPetScreen(
                state = state,
                onUpdateNameAndGrade = viewModel::updateProfileNameAndGrade,
                onSelectOrBuyHat = viewModel::selectOrBuyHat,
                onSelectOrBuyOutfit = viewModel::selectOrBuyOutfit,
                onFeedPet = viewModel::feedPet,
                onPlayPet = viewModel::playWithPet,
                onRestPet = viewModel::restPet,
                onTrainPet = viewModel::trainPet,
                onSelectRoomTheme = viewModel::selectPetRoomTheme,
                onBuyOrUsePetShopItem = viewModel::buyOrUsePetShopItem,
                onBuyStreakShield = viewModel::buyStreakShield,
                onClaimQuest = viewModel::claimQuest
            )
        }

        composable(AppTab.SETTINGS.route) {
            SettingsAndBackupScreen(
                state = state,
                onSetLanguage = viewModel::setLanguage,
                onSetThemeMode = viewModel::setThemeMode,
                onSetAccentTheme = viewModel::setAccentTheme,
                onSetReduceMotion = viewModel::setReduceMotion,
                onSetSoundEnabled = viewModel::setSoundEnabled,
                onSetReminderEnabled = viewModel::setReminderEnabled,
                onSetReminderTime = viewModel::setReminderTime,
                onSetDefaultGrade = viewModel::setDefaultGrade,
                onSetFontScale = viewModel::setFontScale,
                onSetCardCornerDp = viewModel::setCardCornerDp,
                onSetGlassAlpha = viewModel::setGlassAlpha,
                onSetDailyGoalMinutes = viewModel::setDailyGoalMinutes,
                onSetAiPersonality = viewModel::setAiPersonality,
                onSetCurriculumOnlyMode = viewModel::setCurriculumOnlyMode,
                onSetTtsSpeed = viewModel::setTtsSpeed,
                onExportBackupJson = viewModel::exportBackupJson,
                onImportBackupJson = viewModel::importBackupJson,
                onUnlockAdmin = viewModel::unlockAdmin,
                onShowAdminPortal = onOpenAdminPortal
            )
        }
    }
}

@Composable
private fun QuickMenuFloatingPanel(
    expanded: Boolean,
    isVi: Boolean,
    reduceMotion: Boolean,
    themeMode: ThemeMode,
    onToggleExpand: () -> Unit,
    onOpenMistakes: () -> Unit,
    onOpenFocus: () -> Unit,
    onToggleReduceMotion: () -> Unit,
    onCycleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalBrainPlayColors.current
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.9f) + slideInVertically { it / 3 },
            exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.9f) + slideOutVertically { it / 3 }
        ) {
            Surface(
                color = ext.glassSurfaceElevated,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, ext.glassBorderHighlight),
                shadowElevation = 10.dp
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    QuickMenuItemChip(
                        label = if (isVi) "Sổ tay lỗi sai" else "Mistake Drill",
                        icon = Icons.Rounded.AutoFixHigh,
                        onClick = onOpenMistakes,
                        testTag = "quick_menu_mistakes"
                    )
                    QuickMenuItemChip(
                        label = if (isVi) "Pomodoro Tập trung" else "Focus Timer",
                        icon = Icons.Rounded.Timer,
                        onClick = onOpenFocus,
                        testTag = "quick_menu_focus"
                    )
                    QuickMenuItemChip(
                        label = if (reduceMotion) {
                            if (isVi) "Hiệu năng: Bật" else "Perf Mode: On"
                        } else {
                            if (isVi) "Hiệu năng: Tắt" else "Perf Mode: Off"
                        },
                        icon = Icons.Rounded.BatterySaver,
                        onClick = onToggleReduceMotion,
                        testTag = "quick_menu_perf"
                    )
                    QuickMenuItemChip(
                        label = if (isVi) "Giao diện: ${themeMode.code}" else "Theme: ${themeMode.code}",
                        icon = Icons.Rounded.DarkMode,
                        onClick = onCycleTheme,
                        testTag = "quick_menu_theme"
                    )
                }
            }
        }

        SmallFloatingActionButton(
            onClick = onToggleExpand,
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(48.dp).testTag("quick_menu_fab")
        ) {
            Icon(
                imageVector = if (expanded) Icons.Rounded.Close else Icons.Rounded.Bolt,
                contentDescription = if (isVi) "Menu nhanh" else "Quick Menu"
            )
        }
    }
}

@Composable
private fun QuickMenuItemChip(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
        modifier = Modifier.testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Medium)
        }
    }
}
