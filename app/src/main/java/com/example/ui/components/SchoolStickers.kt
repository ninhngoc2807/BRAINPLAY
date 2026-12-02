package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Subject
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyberPrimary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.LocalReduceMotion
import com.example.ui.theme.OceanPrimary
import com.example.ui.theme.SunGold
import com.example.ui.theme.SunGoldDeep

enum class FeedbackStickerKind {
    EXCELLENT,
    KEEP_GOING,
    STREAK_FIRE
}

enum class ShopStickerKind {
    BACKPACK,
    TREASURE,
    STAR_BADGE,
    DOUBLE_XP_POTION
}

/**
 * Die-cut 3D/Vector School Sticker with signature thick white notebook-sticker contour,
 * soft shadow, glossy highlight, and spring 3D tilt + bounce on tap.
 */
@Composable
fun SubjectSticker(
    subject: Subject,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    onTap: (() -> Unit)? = null
) {
    val reduceMotion = LocalReduceMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) 1.13f else 1f,
        animationSpec = spring(dampingRatio = 0.52f, stiffness = 420f),
        label = "stickerScale"
    )
    val tiltZ by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) -8f else 0f,
        animationSpec = spring(dampingRatio = 0.52f, stiffness = 420f),
        label = "stickerTilt"
    )

    val (bgTop, bgBottom, accent) = when (subject) {
        Subject.MATH -> Triple(Color(0xFF34D399), Color(0xFF059669), SunGold)
        Subject.SCIENCE -> Triple(Color(0xFFA78BFA), Color(0xFF6D28D9), Color(0xFF38BDF8))
        Subject.ENGLISH -> Triple(Color(0xFF38BDF8), Color(0xFF0284C7), SunGold)
        Subject.LOGIC -> Triple(Color(0xFFFB7185), Color(0xFFE11D48), AmberPrimary)
    }

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                rotationZ = tiltZ
                cameraDistance = 10f * density
                if (pressed && !reduceMotion) rotationY = 10f
            }
            .shadow(elevation = 6.dp, shape = RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White) // Crisp white die-cut sticker border
            .padding(3.5.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(Brush.linearGradient(listOf(bgTop, bgBottom)))
            .then(
                if (onTap != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onTap
                    )
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = this.size.width
            val h = this.size.height

            // Glossy sticker top highlight arc
            drawOval(
                color = Color.White.copy(alpha = 0.28f),
                topLeft = Offset(w * 0.08f, -h * 0.16f),
                size = Size(w * 0.84f, h * 0.44f)
            )

            when (subject) {
                Subject.MATH -> {
                    // Tilted yellow ruler
                    rotate(degrees = -28f, pivot = Offset(w * 0.48f, h * 0.52f)) {
                        drawRoundRect(
                            color = SunGold,
                            topLeft = Offset(w * 0.14f, h * 0.42f),
                            size = Size(w * 0.72f, h * 0.18f),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                        for (t in 1..5) {
                            val tx = w * (0.14f + t * 0.12f)
                            drawLine(
                                color = Color(0xFF92400E),
                                start = Offset(tx, h * 0.42f),
                                end = Offset(tx, h * 0.50f),
                                strokeWidth = 2.4f
                            )
                        }
                    }
                    // 3D glowing cube outline
                    val cube = Path().apply {
                        moveTo(w * 0.50f, h * 0.18f)
                        lineTo(w * 0.74f, h * 0.30f)
                        lineTo(w * 0.74f, h * 0.58f)
                        lineTo(w * 0.50f, h * 0.70f)
                        lineTo(w * 0.26f, h * 0.58f)
                        lineTo(w * 0.26f, h * 0.30f)
                        close()
                    }
                    drawPath(cube, color = Color.White.copy(alpha = 0.24f))
                    drawPath(cube, color = Color.White, style = Stroke(width = 3f))
                }

                Subject.SCIENCE -> {
                    // Erlenmeyer flask + bubbling cyan liquid + orbiting atom arc
                    val flask = Path().apply {
                        moveTo(w * 0.42f, h * 0.20f)
                        lineTo(w * 0.58f, h * 0.20f)
                        lineTo(w * 0.58f, h * 0.38f)
                        lineTo(w * 0.78f, h * 0.76f)
                        lineTo(w * 0.22f, h * 0.76f)
                        lineTo(w * 0.42f, h * 0.38f)
                        close()
                    }
                    val liquid = Path().apply {
                        moveTo(w * 0.31f, h * 0.58f)
                        lineTo(w * 0.69f, h * 0.58f)
                        lineTo(w * 0.77f, h * 0.75f)
                        lineTo(w * 0.23f, h * 0.75f)
                        close()
                    }
                    drawPath(flask, color = Color.White.copy(alpha = 0.26f))
                    drawPath(liquid, color = accent)
                    drawPath(flask, color = Color.White, style = Stroke(width = 3f))
                    // Bubbles & spark
                    drawCircle(color = SunGold, radius = w * 0.055f, center = Offset(w * 0.45f, h * 0.46f))
                    drawCircle(color = Color.White, radius = w * 0.045f, center = Offset(w * 0.57f, h * 0.31f))
                    rotate(degrees = 32f, pivot = Offset(w * 0.50f, h * 0.50f)) {
                        drawOval(
                            color = SunGold.copy(alpha = 0.75f),
                            topLeft = Offset(w * 0.14f, h * 0.38f),
                            size = Size(w * 0.72f, h * 0.24f),
                            style = Stroke(width = 2.4f)
                        )
                    }
                }

                Subject.ENGLISH -> {
                    // Globe circle + latitude/longitude + speech bubble highlight
                    drawCircle(
                        color = Color.White.copy(alpha = 0.24f),
                        radius = w * 0.27f,
                        center = Offset(w * 0.46f, h * 0.54f)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = w * 0.27f,
                        center = Offset(w * 0.46f, h * 0.54f),
                        style = Stroke(width = 3f)
                    )
                    drawOval(
                        color = Color.White.copy(alpha = 0.85f),
                        topLeft = Offset(w * 0.34f, h * 0.27f),
                        size = Size(w * 0.24f, h * 0.54f),
                        style = Stroke(width = 2.2f)
                    )
                    // Speech bubble "Hi"
                    drawRoundRect(
                        color = SunGold,
                        topLeft = Offset(w * 0.48f, h * 0.15f),
                        size = Size(w * 0.38f, h * 0.25f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                }

                Subject.LOGIC -> {
                    // Open book pages + golden scroll star
                    val leftPage = Path().apply {
                        moveTo(w * 0.50f, h * 0.34f)
                        lineTo(w * 0.18f, h * 0.28f)
                        lineTo(w * 0.18f, h * 0.70f)
                        lineTo(w * 0.50f, h * 0.76f)
                        close()
                    }
                    val rightPage = Path().apply {
                        moveTo(w * 0.50f, h * 0.34f)
                        lineTo(w * 0.82f, h * 0.28f)
                        lineTo(w * 0.82f, h * 0.70f)
                        lineTo(w * 0.50f, h * 0.76f)
                        close()
                    }
                    drawPath(leftPage, color = Color.White.copy(alpha = 0.90f))
                    drawPath(rightPage, color = Color.White.copy(alpha = 0.78f))
                    drawLine(
                        color = SunGoldDeep,
                        start = Offset(w * 0.50f, h * 0.34f),
                        end = Offset(w * 0.50f, h * 0.76f),
                        strokeWidth = 3f
                    )
                    // Pen nib sparkle
                    drawCircle(color = SunGold, radius = w * 0.09f, center = Offset(w * 0.70f, h * 0.24f))
                }
            }
        }

        if (subject == Subject.MATH) {
            Text(
                text = "π",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = (size.value * 0.30f).sp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 6.dp, bottom = 3.dp)
            )
        } else if (subject == Subject.ENGLISH) {
            Text(
                text = "Hi!",
                color = Color(0xFF0F172A),
                fontWeight = FontWeight.ExtraBold,
                fontSize = (size.value * 0.20f).sp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 5.dp, end = 6.dp)
            )
        }
    }
}

/**
 * Die-cut Mascot Feedback Sticker ("Xuất sắc!", "Cố lên!", "Chuỗi học tập!")
 */
@Composable
fun MascotFeedbackSticker(
    kind: FeedbackStickerKind,
    isVi: Boolean,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) 1.09f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
        label = "feedbackStickerScale"
    )

    val (label, bgColor, iconBg) = when (kind) {
        FeedbackStickerKind.EXCELLENT -> Triple(
            if (isVi) "Xuất sắc!" else "Awesome!",
            EmeraldPrimary,
            SunGold
        )
        FeedbackStickerKind.KEEP_GOING -> Triple(
            if (isVi) "Cố lên nào!" else "Keep Going!",
            CoralError,
            AmberPrimary
        )
        FeedbackStickerKind.STREAK_FIRE -> Triple(
            if (isVi) "Chuỗi học tập!" else "Streak Hero!",
            CyberPrimary,
            SunGold
        )
    }

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                rotationZ = if (pressed && !reduceMotion) -3f else -1.5f
            }
            .shadow(elevation = 6.dp, shape = CircleShape)
            .border(3.dp, Color.White, CircleShape)
            .clickable(interactionSource = interactionSource, indication = null) {},
        shape = CircleShape,
        color = bgColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when (kind) {
                        FeedbackStickerKind.EXCELLENT -> "★"
                        FeedbackStickerKind.KEEP_GOING -> "!"
                        FeedbackStickerKind.STREAK_FIRE -> "⚡"
                    },
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF0F172A),
                    fontSize = 12.sp
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

/**
 * Die-cut School Shop & Inventory Sticker (Backpack, Treasure Chest, Star Medal, x2 XP Potion).
 */
@Composable
fun ShopItemSticker(
    kind: ShopStickerKind,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    val (bg, accent) = when (kind) {
        ShopStickerKind.BACKPACK -> EmeraldPrimary to SunGold
        ShopStickerKind.TREASURE -> AmberPrimary to Color(0xFFFDE047)
        ShopStickerKind.STAR_BADGE -> OceanPrimary to SunGold
        ShopStickerKind.DOUBLE_XP_POTION -> CyberPrimary to Color(0xFF38BDF8)
    }

    Box(
        modifier = modifier
            .size(size)
            .shadow(4.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .padding(2.5.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = this.size.width
            val h = this.size.height
            when (kind) {
                ShopStickerKind.BACKPACK -> {
                    drawRoundRect(
                        color = accent,
                        topLeft = Offset(w * 0.24f, h * 0.26f),
                        size = Size(w * 0.52f, h * 0.54f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.30f, h * 0.52f),
                        size = Size(w * 0.40f, h * 0.20f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
                ShopStickerKind.TREASURE -> {
                    drawRoundRect(
                        color = Color(0xFF92400E),
                        topLeft = Offset(w * 0.18f, h * 0.34f),
                        size = Size(w * 0.64f, h * 0.44f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    drawRoundRect(
                        color = accent,
                        topLeft = Offset(w * 0.18f, h * 0.46f),
                        size = Size(w * 0.64f, h * 0.10f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }
                ShopStickerKind.STAR_BADGE -> {
                    drawCircle(color = accent, radius = w * 0.28f, center = Offset(w * 0.50f, h * 0.50f))
                    drawCircle(color = Color.White, radius = w * 0.14f, center = Offset(w * 0.50f, h * 0.50f))
                }
                ShopStickerKind.DOUBLE_XP_POTION -> {
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.38f, h * 0.16f),
                        size = Size(w * 0.24f, h * 0.16f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    drawCircle(color = accent, radius = w * 0.26f, center = Offset(w * 0.50f, h * 0.58f))
                }
            }
        }
        if (kind == ShopStickerKind.DOUBLE_XP_POTION) {
            Text(
                text = "2x",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp,
                color = Color.White,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}
