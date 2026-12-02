package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.localization.LocalStrings
import com.example.model.AppLanguage
import com.example.model.MiniGameKind
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.SunGoldDeep
import com.example.ui.viewmodel.BrainPlayUiState

@Composable
fun MiniGamesScreen(
    state: BrainPlayUiState,
    onStartMiniGame: (MiniGameKind) -> Unit,
    onAnswerMiniGame: (Int) -> Unit,
    onTapMatchPair: (Int) -> Unit,
    onTapWordBuilderLetter: (Int) -> Unit,
    onWordBuilderUndo: () -> Unit,
    onWordBuilderClear: () -> Unit,
    onAnswerBoss: (Int) -> Unit,
    onAdvanceBoss: () -> Unit,
    onExitMiniGame: () -> Unit,
    onLaunchChallengeCode: (String) -> Boolean,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val mg = state.miniGame

    if (mg.active) {
        BackHandler { onExitMiniGame() }
        MiniGameRunner(
            state = state,
            onAnswer = onAnswerMiniGame,
            onTapMatchPair = onTapMatchPair,
            onTapWordBuilderLetter = onTapWordBuilderLetter,
            onWordBuilderUndo = onWordBuilderUndo,
            onWordBuilderClear = onWordBuilderClear,
            onAnswerBoss = onAnswerBoss,
            onAdvanceBoss = onAdvanceBoss,
            onExit = onExitMiniGame,
            modifier = modifier
        )
        return
    }

    var challengeCodeInput by remember { mutableStateOf("") }
    var codeInvalid by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(strings.miniGamesTitle, style = MaterialTheme.typography.headlineMedium)
        }

        item {
            LiquidGlassCard(contentPadding = PaddingValues(0.dp)) {
                Image(
                    painter = painterResource(id = R.drawable.img_arena_showcase),
                    contentDescription = stringResource(id = R.string.cd_arena_showcase),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp)
                )
            }
        }

        item {
            MiniGameHubCard(
                title = strings.gameBossTitle,
                description = strings.gameBossDesc,
                bestScore = state.profile.bossWins,
                bestLabel = if (state.settings.language == AppLanguage.VI) "Chiến thắng" else "Wins",
                icon = Icons.Rounded.Whatshot,
                tint = CoralError,
                onPlay = { onStartMiniGame(MiniGameKind.BOSS_BATTLE) },
                testTag = "play_boss_battle_btn"
            )
        }

        item {
            MiniGameHubCard(
                title = strings.gamePairsTitle,
                description = strings.gamePairsDesc,
                bestScore = state.profile.bestMatchPairs,
                icon = Icons.Rounded.GridView,
                tint = BerryPrimary,
                onPlay = { onStartMiniGame(MiniGameKind.MATCH_PAIRS) },
                testTag = "play_match_pairs_btn"
            )
        }

        item {
            MiniGameHubCard(
                title = strings.gameWordBuilderTitle,
                description = strings.gameWordBuilderDesc,
                bestScore = state.profile.bestWordBuilder,
                icon = Icons.Rounded.Spellcheck,
                tint = InfoBlue,
                onPlay = { onStartMiniGame(MiniGameKind.WORD_BUILDER) },
                testTag = "play_word_builder_btn"
            )
        }

        item {
            MiniGameHubCard(
                title = strings.gameMathTitle,
                description = strings.gameMathDesc,
                bestScore = state.profile.bestMathBlitz,
                icon = Icons.Rounded.Calculate,
                tint = EmeraldPrimary,
                onPlay = { onStartMiniGame(MiniGameKind.MATH_BLITZ) },
                testTag = "play_math_blitz_btn"
            )
        }

        item {
            MiniGameHubCard(
                title = strings.gameWordTitle,
                description = strings.gameWordDesc,
                bestScore = state.profile.bestWordSprint,
                icon = Icons.Rounded.Translate,
                tint = InfoBlue,
                onPlay = { onStartMiniGame(MiniGameKind.WORD_SPRINT) },
                testTag = "play_word_sprint_btn"
            )
        }

        item {
            MiniGameHubCard(
                title = strings.gameLogicTitle,
                description = strings.gameLogicDesc,
                bestScore = state.profile.bestLogicLab,
                icon = Icons.Rounded.Extension,
                tint = SunGoldDeep,
                onPlay = { onStartMiniGame(MiniGameKind.LOGIC_LAB) },
                testTag = "play_logic_lab_btn"
            )
        }

        // Friend Challenge Card
        item {
            LiquidGlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Group, contentDescription = null, tint = SunGoldDeep)
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(strings.gameFriendTitle, style = MaterialTheme.typography.titleLarge)
                        Text(
                            strings.gameFriendDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = challengeCodeInput,
                    onValueChange = {
                        challengeCodeInput = it
                        codeInvalid = false
                    },
                    label = { Text(strings.friendJoinCode) },
                    isError = codeInvalid,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("friend_code_input")
                )
                if (codeInvalid) {
                    Text(
                        text = "Format: BP-MATH-1234-80 / BP-PAIRS-... / BP-BUILDER-...",
                        style = MaterialTheme.typography.bodySmall,
                        color = CoralError
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        val ok = onLaunchChallengeCode(challengeCodeInput)
                        if (!ok) codeInvalid = true
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("friend_join_btn"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.gamePlayBtn)
                }
            }
        }
    }
}

@Composable
private fun MiniGameHubCard(
    title: String,
    description: String,
    bestScore: Int,
    icon: ImageVector,
    tint: Color,
    onPlay: () -> Unit,
    testTag: String,
    bestLabel: String? = null
) {
    val strings = LocalStrings.current
    LiquidGlassCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = tint.copy(alpha = 0.16f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(28.dp))
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = CircleShape) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = SunGoldDeep, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${bestLabel ?: strings.gameBestScore}: $bestScore", style = MaterialTheme.typography.labelMedium)
                }
            }
            Button(
                onClick = onPlay,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag(testTag),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text(strings.gamePlayBtn)
            }
        }
    }
}

@Composable
private fun MiniGameRunner(
    state: BrainPlayUiState,
    onAnswer: (Int) -> Unit,
    onTapMatchPair: (Int) -> Unit,
    onTapWordBuilderLetter: (Int) -> Unit,
    onWordBuilderUndo: () -> Unit,
    onWordBuilderClear: () -> Unit,
    onAnswerBoss: (Int) -> Unit,
    onAdvanceBoss: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val mg = state.miniGame
    val isVi = state.settings.language == AppLanguage.VI
    val clipboard = LocalClipboardManager.current

    if (mg.finished) {
        val target = mg.friendTargetScore
        Box(
            modifier = modifier.fillMaxSize().padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = if (mg.kind == MiniGameKind.BOSS_BATTLE && mg.bossBattle.won) {
                            Icons.Rounded.Whatshot
                        } else {
                            Icons.Rounded.EmojiEvents
                        },
                        contentDescription = null,
                        tint = if (mg.kind == MiniGameKind.BOSS_BATTLE && !mg.bossBattle.won) CoralError else SunGoldDeep,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(strings.sessionCompleteTitle, style = MaterialTheme.typography.headlineMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    if (mg.kind == MiniGameKind.BOSS_BATTLE) {
                        Text(
                            text = if (mg.bossBattle.won) strings.bossVictoryMsg else strings.bossDefeatMsg,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (mg.bossBattle.won) EmeraldPrimary else CoralError,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    Text(
                        text = "${strings.friendYourScore}: ${mg.score}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (target != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${strings.friendChallengeTarget}: $target",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (mg.score >= target) strings.friendWinMsg else strings.friendLoseMsg,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (mg.score >= target) EmeraldPrimary else CoralError,
                            textAlign = TextAlign.Center
                        )
                    }
                    if (mg.kind != MiniGameKind.BOSS_BATTLE) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(strings.friendCodeLabel, style = MaterialTheme.typography.labelSmall)
                                    Text(mg.lastChallengeCode, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { clipboard.setText(AnnotatedString(mg.lastChallengeCode)) }
                                ) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = strings.friendCodeLabel, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onExit,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("minigame_done_btn"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(strings.closeBtn)
                    }
                }
            }
        }
        return
    }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onExit, modifier = Modifier.size(48.dp).testTag("minigame_exit_btn")) {
                Icon(Icons.Rounded.Close, contentDescription = strings.closeBtn)
            }
            Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = CircleShape) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${mg.secondsLeft}s", style = MaterialTheme.typography.titleSmall)
                }
            }
            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = CircleShape) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${strings.gameScoreLabel}: ${mg.score} (${mg.combo}x)", style = MaterialTheme.typography.titleSmall)
                }
            }
        }

        when (mg.kind) {
            MiniGameKind.MATCH_PAIRS -> {
                MatchPairsRunner(
                    state = state,
                    onTapTile = onTapMatchPair
                )
            }

            MiniGameKind.WORD_BUILDER -> {
                WordBuilderRunner(
                    state = state,
                    onTapLetter = onTapWordBuilderLetter,
                    onUndo = onWordBuilderUndo,
                    onClear = onWordBuilderClear
                )
            }

            MiniGameKind.BOSS_BATTLE -> {
                BossBattleRunner(
                    state = state,
                    onAnswerBoss = onAnswerBoss,
                    onAdvanceBoss = onAdvanceBoss
                )
            }

            else -> {
                val puzzle = mg.currentPuzzle ?: return
                val opts = if (isVi) puzzle.optionsVi else puzzle.optionsEn
                val prompt = if (isVi) puzzle.promptVi else puzzle.promptEn

                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    if (mg.kind == MiniGameKind.LOGIC_LAB) {
                        Text(
                            text = "Puzzle ${mg.roundIndex + 1}/${mg.totalRounds}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    Text(
                        text = prompt,
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp)
                    )
                }

                opts.forEachIndexed { idx, opt ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onAnswer(idx) }
                            .testTag("minigame_opt_$idx"),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = opt,
                            style = MaterialTheme.typography.titleLarge,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 16.dp, horizontal = 12.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchPairsRunner(
    state: BrainPlayUiState,
    onTapTile: (Int) -> Unit
) {
    val mg = state.miniGame
    val strings = LocalStrings.current
    val isVi = state.settings.language == AppLanguage.VI

    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = strings.gamePairsTitle,
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (isVi) "Đã ghép: ${mg.pairsMatchedCount} cặp · Màn ${mg.roundIndex + 1}" else "Matched: ${mg.pairsMatchedCount} pairs · Board ${mg.roundIndex + 1}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        mg.matchPairTiles.chunked(3).forEach { rowTiles ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowTiles.forEach { tile ->
                    val isSelected = tile.id in mg.selectedTileIds
                    val isMismatch = isSelected && mg.selectedTileIds.size == 2
                    val bgColor = when {
                        tile.isMatched -> EmeraldPrimary.copy(alpha = 0.18f)
                        isMismatch -> CoralError.copy(alpha = 0.18f)
                        isSelected -> SunGoldDeep.copy(alpha = 0.22f)
                        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
                    }
                    val borderColor = when {
                        tile.isMatched -> EmeraldPrimary
                        isMismatch -> CoralError
                        isSelected -> SunGoldDeep
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(82.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = !tile.isMatched) { onTapTile(tile.id) }
                            .testTag("pair_tile_${tile.id}"),
                        shape = RoundedCornerShape(16.dp),
                        color = bgColor,
                        border = BorderStroke(if (isSelected || tile.isMatched) 2.dp else 1.dp, borderColor)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize().padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                if (tile.isMatched) {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = EmeraldPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                }
                                Text(
                                    text = tile.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordBuilderRunner(
    state: BrainPlayUiState,
    onTapLetter: (Int) -> Unit,
    onUndo: () -> Unit,
    onClear: () -> Unit
) {
    val strings = LocalStrings.current
    val mg = state.miniGame
    val wb = mg.wordBuilder
    val isVi = state.settings.language == AppLanguage.VI

    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(strings.gameWordBuilderTitle, style = MaterialTheme.typography.titleMedium)
            Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = CircleShape) {
                Text(
                    text = if (isVi) "Đã giải: ${wb.solvedCount}" else "Solved: ${wb.solvedCount}",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = if (isVi) "Gợi ý: ${wb.hintVi}" else "Clue: ${wb.hintEn}",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )
        if (isVi && wb.hintEn.isNotBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = wb.hintEn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    // Target Letter Slots
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
    ) {
        val built = wb.builtWord
        val isWrongFull = built.length == wb.targetWord.length && !built.equals(wb.targetWord, ignoreCase = true)
        repeat(wb.targetWord.length) { slotIdx ->
            val ch = built.getOrNull(slotIdx)
            Surface(
                modifier = Modifier.size(46.dp),
                shape = RoundedCornerShape(12.dp),
                color = when {
                    isWrongFull -> CoralError.copy(alpha = 0.2f)
                    ch != null -> EmeraldPrimary.copy(alpha = 0.16f)
                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                },
                border = BorderStroke(
                    1.5.dp,
                    if (isWrongFull) CoralError else if (ch != null) EmeraldPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = ch?.toString() ?: "",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
    ) {
        OutlinedButton(
            onClick = onUndo,
            enabled = wb.pickedIndices.isNotEmpty(),
            modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("wb_undo_btn"),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(strings.scratchpadUndo)
        }
        OutlinedButton(
            onClick = onClear,
            enabled = wb.pickedIndices.isNotEmpty(),
            modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("wb_clear_btn"),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(strings.scratchpadClear)
        }
    }

    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            wb.poolLetters.forEachIndexed { idx, ch ->
                val used = idx in wb.pickedIndices
                Surface(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = !used) { onTapLetter(idx) }
                        .testTag("wb_letter_$idx"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (used) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    else MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(
                        1.5.dp,
                        if (used) Color.Transparent else MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                    )
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (used) "" else ch.toString(),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BossBattleRunner(
    state: BrainPlayUiState,
    onAnswerBoss: (Int) -> Unit,
    onAdvanceBoss: () -> Unit
) {
    val mg = state.miniGame
    val boss = mg.bossBattle
    val q = boss.questions.getOrNull(boss.currentIndex) ?: return
    val isVi = state.settings.language == AppLanguage.VI
    val strings = LocalStrings.current
    val options = if (isVi) q.optionsVi() else q.optionsEn()

    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Whatshot, contentDescription = null, tint = CoralError)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isVi) "Boss Tri Thức" else "Knowledge Boss",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                repeat(3) { heartIdx ->
                    Icon(
                        imageVector = if (heartIdx < boss.playerHearts) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = null,
                        tint = if (heartIdx < boss.playerHearts) CoralError else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Boss HP", style = MaterialTheme.typography.labelSmall)
            Text("${boss.bossHp}/${boss.bossMaxHp}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { (boss.bossHp / boss.bossMaxHp.toFloat()).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape),
            color = CoralError,
            trackColor = CoralError.copy(alpha = 0.16f),
            strokeCap = StrokeCap.Round
        )
    }

    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "${boss.currentIndex + 1}/${boss.questions.size} · ${q.topic}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (isVi) q.promptVi else q.promptEn,
            style = MaterialTheme.typography.titleLarge
        )
    }

    options.forEachIndexed { idx, opt ->
        val selected = boss.selectedOption
        val isCorrect = idx == q.correctIndex
        val bgColor = when {
            selected == null -> MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
            isCorrect -> EmeraldPrimary.copy(alpha = 0.18f)
            selected == idx -> CoralError.copy(alpha = 0.18f)
            else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
        }
        val borderColor = when {
            selected == null -> MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            isCorrect -> EmeraldPrimary
            selected == idx -> CoralError
            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable(enabled = selected == null) { onAnswerBoss(idx) }
                .testTag("boss_opt_$idx"),
            shape = RoundedCornerShape(16.dp),
            color = bgColor,
            border = BorderStroke(1.5.dp, borderColor)
        ) {
            Text(
                text = opt,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(vertical = 15.dp, horizontal = 14.dp)
            )
        }
    }

    if (boss.selectedOption != null) {
        Button(
            onClick = onAdvanceBoss,
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("boss_next_btn"),
            shape = RoundedCornerShape(14.dp)
        ) {
            val finishedNext = boss.bossHp <= 0 || boss.playerHearts <= 0 || boss.currentIndex + 1 >= boss.questions.size
            Text(if (finishedNext) strings.finishSession else strings.nextQuestion)
        }
    }
}
