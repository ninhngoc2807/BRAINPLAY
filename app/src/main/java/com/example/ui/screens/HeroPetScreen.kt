package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.QuestProgressEntity
import com.example.localization.LocalStrings
import com.example.model.AppLanguage
import com.example.ui.components.ChibiHeroBadge
import com.example.ui.components.ShopItemSticker
import com.example.ui.components.ShopStickerKind
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.SunGoldDeep
import com.example.ui.viewmodel.BrainPlayUiState

@Composable
fun HeroPetScreen(
    state: BrainPlayUiState,
    onUpdateNameAndGrade: (String, Int) -> Unit,
    onSelectOrBuyHat: (Int, Int) -> Unit,
    onSelectOrBuyOutfit: (Int, Int) -> Unit,
    onFeedPet: () -> Unit,
    onPlayPet: () -> Unit,
    onRestPet: () -> Unit,
    onTrainPet: () -> Unit,
    onSelectRoomTheme: (Int) -> Unit,
    onBuyOrUsePetShopItem: (Int, Int) -> Unit,
    onBuyStreakShield: () -> Unit,
    onClaimQuest: (QuestProgressEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val profile = state.profile
    val isVi = state.settings.language == AppLanguage.VI
    var nameDraft by remember(profile.displayName) { mutableStateOf(profile.displayName) }

    val hatItems = listOf(
        Triple(0, if (isVi) "Mầm xanh" else "Sprout", 0),
        Triple(1, if (isVi) "Vương miện (40 xu)" else "Crown (40)", 40),
        Triple(2, if (isVi) "Mũ tốt nghiệp (60 xu)" else "Grad Cap (60)", 60),
        Triple(3, if (isVi) "Kính ngôi sao (80 xu)" else "Star Visor (80)", 80),
        Triple(4, if (isVi) "Tai mèo Cyber (95 xu)" else "Cyber Ears (95)", 95),
        Triple(5, if (isVi) "Mũ Phù Thủy (120 xu)" else "Wizard Hat (120)", 120)
    )

    val outfitItems = listOf(
        Triple(0, if (isVi) "Ngọc lục bảo" else "Emerald", 0),
        Triple(1, if (isVi) "Đại dương (30 xu)" else "Ocean (30)", 30),
        Triple(2, if (isVi) "Hồng dâu (50 xu)" else "Berry (50)", 50),
        Triple(3, if (isVi) "Hoàng kim (70 xu)" else "Amber (70)", 70),
        Triple(4, if (isVi) "Tím Cyber (90 xu)" else "Cyber Violet (90)", 90),
        Triple(5, if (isVi) "Bạc hà Pastel (110 xu)" else "Pastel Mint (110)", 110)
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Chibi Avatar Customizer
        item {
            LiquidGlassCard {
                Text(strings.chibiCustomizeTitle, style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ChibiHeroBadge(
                        hatIndex = profile.avatarHatIndex,
                        outfitIndex = profile.avatarOutfitIndex,
                        size = 104.dp
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = nameDraft,
                            onValueChange = { nameDraft = it },
                            label = { Text(strings.chibiNameLabel) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = { onUpdateNameAndGrade(nameDraft, profile.gradeLevel) },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(strings.chibiSaveName)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(strings.chibiHatLabel, style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    hatItems.forEach { (idx, label, cost) ->
                        val unlocked = (profile.unlockedHatsMask and (1 shl idx)) != 0
                        FilterChip(
                            selected = profile.avatarHatIndex == idx,
                            onClick = { onSelectOrBuyHat(idx, cost) },
                            label = {
                                Text(
                                    text = if (unlocked) label.substringBefore(" (") else label,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("hat_chip_$idx")
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(strings.chibiColorLabel, style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    outfitItems.forEach { (idx, label, cost) ->
                        val unlocked = (profile.unlockedOutfitsMask and (1 shl idx)) != 0
                        FilterChip(
                            selected = profile.avatarOutfitIndex == idx,
                            onClick = { onSelectOrBuyOutfit(idx, cost) },
                            label = {
                                Text(
                                    text = if (unlocked) label.substringBefore(" (") else label,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("outfit_chip_$idx")
                        )
                    }
                }
            }
        }

        // 2. Reactive Virtual Pet Screen (Animated Stage, Moods, My Room, Evolution)
        item {
            VirtualPetScreen(
                petState = state.toVirtualPetUiState(),
                onFeedPet = onFeedPet,
                onPlayPet = onPlayPet,
                onRestPet = onRestPet,
                onTrainPet = onTrainPet,
                onSelectRoomTheme = onSelectRoomTheme
            )
        }

        // 2A. Live Gamification & Study Stats Hub (Room UserProgressEntity)
        item {
            val up = state.userProgress
            val accuracy = if (up.totalQuestionsAnswered > 0) {
                ((up.totalCorrectAnswers * 100f) / up.totalQuestionsAnswered).toInt().coerceIn(0, 100)
            } else 100
            LiquidGlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = SunGoldDeep)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (isVi) "Hồ sơ Thành tích & Giải đấu" else "League & Study Statistics",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isVi) up.activeTitleVi else up.activeTitleEn,
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldPrimary
                            )
                        }
                    }
                    Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = CircleShape) {
                        Text(
                            text = up.leagueTier,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatMiniTile(
                        label = if (isVi) "Chính xác" else "Accuracy",
                        value = "$accuracy%",
                        icon = Icons.Rounded.AutoAwesome,
                        tint = EmeraldPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniTile(
                        label = if (isVi) "Combo tối đa" else "Best Combo",
                        value = "x${up.bestCombo}",
                        icon = Icons.Rounded.Whatshot,
                        tint = SunGoldDeep,
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniTile(
                        label = if (isVi) "Phút học" else "Study Min",
                        value = "${up.totalStudyMinutes}m",
                        icon = Icons.Rounded.Timer,
                        tint = InfoBlue,
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniTile(
                        label = if (isVi) "Kim cương" else "Diamonds",
                        value = "${up.diamonds}",
                        icon = Icons.Rounded.Diamond,
                        tint = InfoBlue,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 2B. Pet Shop & Streak Shield
        item {
            LiquidGlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Storefront, contentDescription = null, tint = EmeraldPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.petShopTitle, style = MaterialTheme.typography.titleLarge)
                    }
                    Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = CircleShape) {
                        Text(
                            text = "${profile.coins} ${strings.coinsLabel}",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                val shopItems = listOf(
                    Triple(0, if (isVi) "Bánh Ngôi Sao (+30 No, +15 Vui, +15 XP)" else "Star Snack (+30 Full, +15 Happy, +15 XP)", 15),
                    Triple(1, if (isVi) "Bóng Pha Lê (+25 Vui, +10 XP)" else "Crystal Ball (+25 Happy, +10 XP)", 25),
                    Triple(2, if (isVi) "Nước Năng Lượng (+40 Năng lượng)" else "Energy Elixir (+40 Energy)", 20),
                    Triple(5, if (isVi) "Trà Sữa Matcha (+35 No, +30 Năng lượng, +18 XP)" else "Matcha Study Boba (+35 Full, +30 Energy, +18 XP)", 35),
                    Triple(6, if (isVi) "Sách Trí Tuệ (+45 XP, +15 Vui)" else "Wisdom Tome (+45 XP, +15 Happy)", 45),
                    Triple(7, if (isVi) "Quả Mọng Siêu Cấp (+50 No, +35 Vui, +35 NL, +30 XP)" else "Mega Booster Berry (+50 Full, +35 Happy, +35 EN, +30 XP)", 65),
                    Triple(3, if (isVi) "Vòng Cổ Hoàng Kim (Phụ kiện)" else "Golden Collar (Accessory)", 60),
                    Triple(4, if (isVi) "Vầng Hào Quang Sao (Phụ kiện)" else "Star Halo (Accessory)", 90),
                    Triple(8, if (isVi) "Đôi Cánh Thiên Thần (Phụ kiện)" else "Angel Wings (Accessory)", 110),
                    Triple(9, if (isVi) "Kính Mát Cyber (Phụ kiện)" else "Cyber Shades (Accessory)", 130)
                )
                shopItems.forEach { (itemId, label, cost) ->
                    val accIndex = when (itemId) {
                        3 -> 1
                        4 -> 2
                        8 -> 3
                        9 -> 4
                        else -> 0
                    }
                    val isAccessory = accIndex > 0
                    val owned = isAccessory && (profile.petAccessoryMask and (1 shl accIndex)) != 0
                    val equipped = isAccessory && profile.petEquippedAccessory == accIndex

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val stickerKind = when (itemId) {
                                0, 5, 7 -> ShopStickerKind.BACKPACK
                                2 -> ShopStickerKind.DOUBLE_XP_POTION
                                1, 6 -> ShopStickerKind.STAR_BADGE
                                else -> ShopStickerKind.TREASURE
                            }
                            ShopItemSticker(kind = stickerKind, size = 38.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { onBuyOrUsePetShopItem(itemId, cost) },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("pet_shop_item_$itemId")
                            ) {
                                val btnLabel = when {
                                    equipped -> if (isVi) "Đang đeo" else "Equipped"
                                    owned -> if (isVi) "Trang bị" else "Equip"
                                    else -> "$cost ${strings.coinsLabel}"
                                }
                                Text(btnLabel, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = EmeraldPrimary.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = EmeraldPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "${strings.streakShieldLabel}: ×${profile.streakShields}",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = if (isVi) "Tự động bảo vệ chuỗi khi lỡ 1 ngày học" else "Auto-saves your streak if you miss a day",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = onBuyStreakShield,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("pet_buy_shield_btn")
                        ) {
                            Text(strings.streakBuyShield, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        // 3. Daily & Weekly Quests
        item {
            LiquidGlassCard {
                Text(strings.questsTitle, style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(10.dp))
                state.quests.forEach { quest ->
                    val title = if (isVi) quest.titleVi else quest.titleEn
                    val canClaim = quest.currentCount >= quest.targetCount && !quest.isClaimed
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${quest.currentCount}/${quest.targetCount} · +${quest.rewardXp} XP · +${quest.rewardCoins} ${strings.coinsLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { (quest.currentCount.toFloat() / quest.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                                    strokeCap = StrokeCap.Round
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Button(
                                onClick = { onClaimQuest(quest) },
                                enabled = canClaim,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (quest.isClaimed) Color.Gray else EmeraldPrimary
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(if (quest.isClaimed) strings.questClaimed else strings.questClaim)
                            }
                        }
                    }
                }
            }
        }

        // 4. Badges Collection
        item {
            LiquidGlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.img_badge_trophy),
                        contentDescription = stringResource(id = R.string.cd_trophy_badge),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(strings.badgesTitle, style = MaterialTheme.typography.headlineSmall)
                }
                Spacer(modifier = Modifier.height(10.dp))
                state.badges.forEach { badge ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (badge.isUnlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = if (badge.isUnlocked) SunGoldDeep else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isVi) badge.titleVi else badge.titleEn,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (badge.isUnlocked) FontWeight.Bold else FontWeight.Normal
                            )
                            Text(
                                text = if (isVi) badge.descVi else badge.descEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (badge.isUnlocked) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldPrimary)
                        }
                    }
                }
            }
        }

        // 5. Recent Activity History
        if (state.activityLogs.isNotEmpty()) {
            item {
                LiquidGlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.activityHistoryTitle, style = MaterialTheme.typography.titleLarge)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    state.activityLogs.take(8).forEach { log ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isVi) log.titleVi else log.titleEn,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            if (log.xpDelta > 0) {
                                Text(
                                    text = "+${log.xpDelta} XP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatMiniTile(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = tint.copy(alpha = 0.12f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
