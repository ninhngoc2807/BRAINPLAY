package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.PetMoodState
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyberPrimary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LocalReduceMotion
import com.example.ui.theme.OceanPrimary
import com.example.ui.theme.SunGold
import com.example.ui.theme.SunGoldDeep
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

/**
 * Immutable UI state model backing [VirtualPetScreen] so the layout updates
 * dynamically whenever Room [UserProgressEntity] or [StudentProfileEntity] emits.
 */
@Immutable
data class VirtualPetUiState(
    val petName: String = "Mầm Xanh",
    val level: Int = 2,
    val xp: Int = 140,
    val coins: Int = 120,
    val diamonds: Int = 15,
    val hunger: Int = 80,
    val happiness: Int = 85,
    val energy: Int = 90,
    val moodState: PetMoodState = PetMoodState.HAPPY,
    val equippedAccessory: Int = 0,
    val roomTheme: Int = 0,
    val streakDays: Int = 3,
    val totalQuestionsAnswered: Int = 0,
    val accuracyPercent: Int = 100,
    val leagueTier: String = "SILVER",
    val activeTitle: String = "Diligent Scholar",
    val language: AppLanguage = AppLanguage.VI
)

/**
 * Dedicated, reactive Compose screen/section displaying the user's virtual pet
 * with state-driven animations (breathing, mood aura, tap bounce, animated stat bars,
 * and floating particles) ready for real-time dynamic updates.
 */
@Composable
fun VirtualPetScreen(
    petState: VirtualPetUiState,
    onFeedPet: () -> Unit,
    onPlayPet: () -> Unit,
    onRestPet: () -> Unit,
    onTrainPet: () -> Unit,
    onSelectRoomTheme: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isVi = petState.language == AppLanguage.VI
    val reduceMotion = LocalReduceMotion.current

    var interactionBurstCount by remember { mutableIntStateOf(0) }
    var isTappingPet by remember { mutableStateOf(false) }

    LaunchedEffect(interactionBurstCount) {
        if (interactionBurstCount > 0) {
            isTappingPet = true
            delay(360L)
            isTappingPet = false
        }
    }

    val effectiveMood = remember(petState.moodState, petState.hunger, petState.energy) {
        when {
            petState.hunger < 30 -> PetMoodState.HUNGRY
            petState.energy < 25 -> PetMoodState.SLEEPY
            else -> petState.moodState
        }
    }

    val moodAccentColor by animateColorAsState(
        targetValue = when (effectiveMood) {
            PetMoodState.HAPPY -> EmeraldPrimary
            PetMoodState.EXCITED -> SunGoldDeep
            PetMoodState.HUNGRY -> CoralError
            PetMoodState.SLEEPY -> InfoBlue
            PetMoodState.TRAINING -> CyberPrimary
        },
        animationSpec = tween(420),
        label = "petMoodColor"
    )

    val roomGradientColors = when (petState.roomTheme) {
        1 -> listOf(CyberPrimary.copy(alpha = 0.22f), InfoBlue.copy(alpha = 0.16f))
        2 -> listOf(BerryPrimary.copy(alpha = 0.20f), AmberPrimary.copy(alpha = 0.16f))
        else -> listOf(EmeraldPrimary.copy(alpha = 0.20f), SunGold.copy(alpha = 0.16f))
    }

    // Continuous idle animation (breathing & float)
    val idleTransition = rememberInfiniteTransition(label = "petIdleLoop")
    val idleBob by if (!reduceMotion) {
        idleTransition.animateFloat(
            initialValue = -5f,
            targetValue = 5f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = when (effectiveMood) {
                        PetMoodState.EXCITED, PetMoodState.TRAINING -> 950
                        PetMoodState.SLEEPY -> 2600
                        else -> 1650
                    },
                    easing = FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Reverse
            ),
            label = "petIdleBob"
        )
    } else {
        remember { mutableStateOf(0f) }
    }

    val particlePhase by if (!reduceMotion) {
        idleTransition.animateFloat(
            initialValue = 0f,
            targetValue = 6.28318f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "petParticlePhase"
        )
    } else {
        remember { mutableStateOf(0f) }
    }

    val tapScale by animateFloatAsState(
        targetValue = when {
            reduceMotion -> 1f
            isTappingPet -> 1.11f
            effectiveMood == PetMoodState.EXCITED -> 1.04f
            effectiveMood == PetMoodState.SLEEPY -> 0.96f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "petTapScale"
    )

    val tiltDegrees by animateFloatAsState(
        targetValue = when {
            reduceMotion -> 0f
            isTappingPet -> -4f
            effectiveMood == PetMoodState.TRAINING -> 3f
            effectiveMood == PetMoodState.SLEEPY -> -2.5f
            else -> 0f
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
        label = "petTilt"
    )

    val xpInLevel = (petState.xp % 120) / 120f
    val animatedXpProgress by animateFloatAsState(
        targetValue = xpInLevel.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 500, easing = FastOutSlowInEasing),
        label = "petXpAnim"
    )

    val stageTitle = when {
        petState.level >= 6 -> if (isVi) "★ Phượng Hoàng Tri Thức" else "★ Knowledge Phoenix"
        petState.level >= 4 -> if (isVi) "✦ Hộ Vệ Rừng Xanh" else "✦ Emerald Guardian"
        petState.level >= 2 -> if (isVi) "✿ Mầm Non Thông Thái" else "✿ Wise Sprout"
        else -> if (isVi) "● Trứng Ánh Sáng" else "● Radiant Egg"
    }

    val moodBadgeText = when (effectiveMood) {
        PetMoodState.HAPPY -> if (isVi) "Vui vẻ · Sẵn sàng học" else "Happy · Ready to Learn"
        PetMoodState.EXCITED -> if (isVi) "Hào hứng · Combo tăng tốc!" else "Excited · Feeling Energized!"
        PetMoodState.HUNGRY -> if (isVi) "Đói bụng · Cần bánh sao" else "Hungry · Needs a Snack"
        PetMoodState.SLEEPY -> if (isVi) "Buồn ngủ · Cần nghỉ ngơi" else "Sleepy · Time to Rest"
        PetMoodState.TRAINING -> if (isVi) "Đang luyện tập · +XP" else "Training · Boosting XP!"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("virtual_pet_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Animated Pet Stage Card
        LiquidGlassCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = petState.petName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$stageTitle · Lv.${petState.level}",
                        style = MaterialTheme.typography.labelLarge,
                        color = moodAccentColor
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CurrencyChip(
                        icon = Icons.Rounded.MonetizationOn,
                        value = petState.coins.toString(),
                        tint = SunGoldDeep
                    )
                    CurrencyChip(
                        icon = Icons.Rounded.Diamond,
                        value = petState.diamonds.toString(),
                        tint = InfoBlue
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Interactive Animated Stage Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.verticalGradient(roomGradientColors))
                    .border(
                        width = 1.5.dp,
                        color = moodAccentColor.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .clickable { interactionBurstCount++ }
                    .testTag("pet_interactive_stage"),
                contentAlignment = Alignment.Center
            ) {
                // Background ambient particles reacting to state
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    for (i in 0 until 5) {
                        val angle = particlePhase + i * 1.25f
                        val cx = w * (0.16f + 0.17f * i) + cos(angle) * 10f
                        val cy = h * (0.24f + ((i % 3) * 0.20f)) + sin(angle * 1.3f) * 9f
                        drawCircle(
                            color = moodAccentColor.copy(alpha = if (isTappingPet) 0.48f else 0.22f),
                            radius = if (isTappingPet) 9f else 5.5f,
                            center = Offset(cx, cy)
                        )
                    }
                    // Subtle room floor horizon
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.25f),
                        topLeft = Offset(w * 0.25f, h * 0.78f),
                        size = Size(w * 0.50f, 12f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                }

                // Pet Sprite + Accessory Overlay with spring/idle transforms
                Box(
                    modifier = Modifier
                        .size(136.dp)
                        .graphicsLayer {
                            translationY = idleBob
                            scaleX = tapScale
                            scaleY = tapScale
                            rotationZ = tiltDegrees
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(30.dp))
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(moodAccentColor.copy(alpha = 0.30f), Color.Transparent)
                                )
                            )
                            .border(2.dp, moodAccentColor.copy(alpha = 0.75f), RoundedCornerShape(30.dp))
                            .padding(6.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_pet_sprout),
                            contentDescription = stringResource(id = R.string.cd_pet_avatar),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(24.dp))
                        )
                        if (petState.equippedAccessory > 0) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height
                                if (petState.equippedAccessory == 1) {
                                    drawRoundRect(
                                        color = SunGold,
                                        topLeft = Offset(w * 0.28f, h * 0.73f),
                                        size = Size(w * 0.44f, h * 0.08f),
                                        cornerRadius = CornerRadius(8f, 8f)
                                    )
                                    drawCircle(
                                        color = EmeraldPrimary,
                                        radius = w * 0.055f,
                                        center = Offset(w * 0.50f, h * 0.78f)
                                    )
                                } else if (petState.equippedAccessory == 2) {
                                    drawOval(
                                        color = SunGold.copy(alpha = 0.90f),
                                        topLeft = Offset(w * 0.24f, h * 0.04f),
                                        size = Size(w * 0.52f, h * 0.14f),
                                        style = Stroke(width = 6f)
                                    )
                                } else if (petState.equippedAccessory == 3) {
                                    val leftWing = Path().apply {
                                        moveTo(w * 0.18f, h * 0.48f)
                                        lineTo(w * 0.02f, h * 0.30f)
                                        lineTo(w * 0.06f, h * 0.62f)
                                        close()
                                    }
                                    val rightWing = Path().apply {
                                        moveTo(w * 0.82f, h * 0.48f)
                                        lineTo(w * 0.98f, h * 0.30f)
                                        lineTo(w * 0.94f, h * 0.62f)
                                        close()
                                    }
                                    drawPath(leftWing, color = Color.White.copy(alpha = 0.92f))
                                    drawPath(rightWing, color = Color.White.copy(alpha = 0.92f))
                                } else if (petState.equippedAccessory == 4) {
                                    drawRoundRect(
                                        color = Color(0xFF0F172A).copy(alpha = 0.92f),
                                        topLeft = Offset(w * 0.22f, h * 0.37f),
                                        size = Size(w * 0.24f, h * 0.11f),
                                        cornerRadius = CornerRadius(8f, 8f)
                                    )
                                    drawRoundRect(
                                        color = Color(0xFF0F172A).copy(alpha = 0.92f),
                                        topLeft = Offset(w * 0.54f, h * 0.37f),
                                        size = Size(w * 0.24f, h * 0.11f),
                                        cornerRadius = CornerRadius(8f, 8f)
                                    )
                                    drawLine(
                                        color = CyberPrimary,
                                        start = Offset(w * 0.22f, h * 0.40f),
                                        end = Offset(w * 0.78f, h * 0.40f),
                                        strokeWidth = 5f
                                    )
                                }
                            }
                        }
                    }
                }

                // Live Mood Pill at Top Left
                AnimatedContent(
                    targetState = moodBadgeText,
                    transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    label = "petMoodPill"
                ) { text ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, moodAccentColor.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = text,
                            style = MaterialTheme.typography.labelSmall,
                            color = moodAccentColor,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                // Passive Skill Tag at Bottom Right
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.92f),
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = SunGoldDeep,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isVi) "Nội tại: +10% XP" else "Passive: +10% XP",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Level Evolution XP Progress Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isVi) "Tiến độ tiến hóa (Lv.${petState.level})" else "Evolution Progress (Lv.${petState.level})",
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    text = "${petState.xp % 120}/120 XP",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { animatedXpProgress },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                color = moodAccentColor,
                trackColor = moodAccentColor.copy(alpha = 0.16f),
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Animated Vital Stat Bars
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AnimatedPetVitalBar(
                    label = if (isVi) "No bụng" else "Fullness",
                    value = petState.hunger,
                    color = EmeraldPrimary,
                    reduceMotion = reduceMotion
                )
                AnimatedPetVitalBar(
                    label = if (isVi) "Vui vẻ" else "Happiness",
                    value = petState.happiness,
                    color = SunGoldDeep,
                    reduceMotion = reduceMotion
                )
                AnimatedPetVitalBar(
                    label = if (isVi) "Năng lượng" else "Energy",
                    value = petState.energy,
                    color = InfoBlue,
                    reduceMotion = reduceMotion
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Interactive Care & Training Actions (>=48dp touch targets)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        interactionBurstCount++
                        onFeedPet()
                    },
                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).testTag("pet_feed_btn"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Rounded.Restaurant, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = if (isVi) "Cho ăn" else "Feed",
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = {
                        interactionBurstCount++
                        onPlayPet()
                    },
                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).testTag("pet_play_btn"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Rounded.SportsEsports, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = if (isVi) "Chơi" else "Play",
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = {
                        interactionBurstCount++
                        onRestPet()
                    },
                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).testTag("pet_rest_btn"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Rounded.Bedtime, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = if (isVi) "Ngủ" else "Rest",
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Button(
                    onClick = {
                        interactionBurstCount++
                        onTrainPet()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberPrimary),
                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).testTag("pet_train_btn"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Rounded.FitnessCenter, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = if (isVi) "Tập" else "Train",
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // My Room Decor Theme Selector
            Text(
                text = if (isVi) "Trang trí Phòng Học (My Room)" else "My Room Atmosphere",
                style = MaterialTheme.typography.titleSmall
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val roomLabels = listOf(
                    0 to if (isVi) "Vườn Xanh" else "Mint Garden",
                    1 to if (isVi) "Đêm Ngàn Sao" else "Starlight Desk",
                    2 to if (isVi) "Ánh Hoàng Hôn" else "Sunset Loft"
                )
                roomLabels.forEach { (idx, label) ->
                    FilterChip(
                        selected = petState.roomTheme == idx,
                        onClick = { onSelectRoomTheme(idx) },
                        label = { Text(label) },
                        modifier = Modifier.testTag("pet_room_chip_$idx")
                    )
                }
            }
        }

        // 2. Dynamic Mood Diary & UserProgress Summary Card
        LiquidGlassCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Favorite, contentDescription = null, tint = BerryPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isVi) "Nhật ký & Giải đấu" else "Mood Diary & League",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = CircleShape) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = SunGoldDeep, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(petState.leagueTier, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (isVi) {
                    "\"${petState.petName}\" rất tự hào vì bạn đã giữ chuỗi ${petState.streakDays} ngày, trả lời ${petState.totalQuestionsAnswered} câu hỏi với độ chính xác ${petState.accuracyPercent}%!"
                } else {
                    "\"${petState.petName}\" is cheering for your ${petState.streakDays}-day streak, ${petState.totalQuestionsAnswered} questions answered, and ${petState.accuracyPercent}% accuracy!"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            // Evolution Stages Preview
            val stages = listOf(
                1 to if (isVi) "Lv1 Trứng" else "Lv1 Egg",
                2 to if (isVi) "Lv2 Mầm" else "Lv2 Sprout",
                4 to if (isVi) "Lv4 Hộ vệ" else "Lv4 Guardian",
                6 to if (isVi) "Lv6 Phượng" else "Lv6 Phoenix"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                stages.forEach { (reqLv, stageLabel) ->
                    val reached = petState.level >= reqLv
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = if (reached) EmeraldPrimary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = if (reached) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                                contentDescription = stageLabel,
                                tint = if (reached) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = stageLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (reached) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CurrencyChip(
    icon: ImageVector,
    value: String,
    tint: Color
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
        shape = CircleShape
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(value, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AnimatedPetVitalBar(
    label: String,
    value: Int,
    color: Color,
    reduceMotion: Boolean
) {
    val animatedProgress by animateFloatAsState(
        targetValue = (value / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 450, easing = FastOutSlowInEasing),
        label = "vitalBar_$label"
    )
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall)
            Text("$value%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(3.dp))
        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
            color = color,
            trackColor = color.copy(alpha = 0.16f),
            strokeCap = StrokeCap.Round
        )
    }
}
