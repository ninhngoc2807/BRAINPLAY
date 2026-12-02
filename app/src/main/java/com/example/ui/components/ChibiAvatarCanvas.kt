package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.CyberPrimary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.LocalReduceMotion
import com.example.ui.theme.OceanPrimary
import com.example.ui.theme.PastelPrimary
import com.example.ui.theme.SunGold

@Composable
fun ChibiHeroBadge(
    hatIndex: Int,
    outfitIndex: Int,
    size: Dp = 112.dp,
    modifier: Modifier = Modifier
) {
    val outfitColor = when (outfitIndex) {
        1 -> OceanPrimary
        2 -> BerryPrimary
        3 -> AmberPrimary
        4 -> CyberPrimary
        5 -> PastelPrimary
        else -> EmeraldPrimary
    }
    val reduceMotion = LocalReduceMotion.current
    val bobOffset = if (!reduceMotion) {
        val inf = rememberInfiniteTransition(label = "chibiBob")
        inf.animateFloat(
            initialValue = -2.5f,
            targetValue = 2.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(2200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "chibiBobY"
        ).value
    } else 0f

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer { translationY = bobOffset },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(outfitColor.copy(alpha = 0.25f), Color.Transparent)
                    )
                )
                .border(2.5.dp, outfitColor, CircleShape)
                .padding(6.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_chibi_scholar),
                contentDescription = stringResource(id = R.string.cd_chibi_avatar),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        }

        Canvas(
            modifier = Modifier
                .size(size * 0.56f)
                .align(Alignment.TopCenter)
                .offset(y = (-6).dp)
        ) {
            val w = this.size.width
            val h = this.size.height
            when (hatIndex) {
                0 -> {
                    drawLine(
                        color = outfitColor,
                        start = Offset(w * 0.5f, h * 0.55f),
                        end = Offset(w * 0.5f, h * 0.25f),
                        strokeWidth = 6f
                    )
                    drawOval(
                        color = EmeraldPrimary,
                        topLeft = Offset(w * 0.5f, h * 0.12f),
                        size = Size(w * 0.28f, h * 0.16f)
                    )
                }
                1 -> {
                    val path = Path().apply {
                        moveTo(w * 0.22f, h * 0.45f)
                        lineTo(w * 0.30f, h * 0.15f)
                        lineTo(w * 0.50f, h * 0.32f)
                        lineTo(w * 0.70f, h * 0.15f)
                        lineTo(w * 0.78f, h * 0.45f)
                        close()
                    }
                    drawPath(path = path, color = SunGold)
                }
                2 -> {
                    val diamond = Path().apply {
                        moveTo(w * 0.5f, h * 0.08f)
                        lineTo(w * 0.85f, h * 0.25f)
                        lineTo(w * 0.5f, h * 0.40f)
                        lineTo(w * 0.15f, h * 0.25f)
                        close()
                    }
                    drawPath(path = diamond, color = Color(0xFF1E293B))
                    drawRoundRect(
                        color = SunGold,
                        topLeft = Offset(w * 0.80f, h * 0.25f),
                        size = Size(w * 0.06f, h * 0.22f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }
                4 -> {
                    val leftEar = Path().apply {
                        moveTo(w * 0.18f, h * 0.45f)
                        lineTo(w * 0.28f, h * 0.12f)
                        lineTo(w * 0.42f, h * 0.36f)
                        close()
                    }
                    val rightEar = Path().apply {
                        moveTo(w * 0.82f, h * 0.45f)
                        lineTo(w * 0.72f, h * 0.12f)
                        lineTo(w * 0.58f, h * 0.36f)
                        close()
                    }
                    drawPath(path = leftEar, color = CyberPrimary)
                    drawPath(path = rightEar, color = CyberPrimary)
                    drawCircle(color = SunGold, radius = w * 0.04f, center = Offset(w * 0.29f, h * 0.28f))
                    drawCircle(color = SunGold, radius = w * 0.04f, center = Offset(w * 0.71f, h * 0.28f))
                }
                5 -> {
                    val cone = Path().apply {
                        moveTo(w * 0.50f, h * 0.04f)
                        lineTo(w * 0.78f, h * 0.42f)
                        lineTo(w * 0.22f, h * 0.42f)
                        close()
                    }
                    drawPath(path = cone, color = CyberPrimary)
                    drawOval(
                        color = Color(0xFF312E81),
                        topLeft = Offset(w * 0.12f, h * 0.38f),
                        size = Size(w * 0.76f, h * 0.12f)
                    )
                    drawCircle(color = SunGold, radius = w * 0.06f, center = Offset(w * 0.50f, h * 0.26f))
                }
                else -> {
                    drawRoundRect(
                        color = outfitColor,
                        topLeft = Offset(w * 0.20f, h * 0.22f),
                        size = Size(w * 0.60f, h * 0.18f),
                        cornerRadius = CornerRadius(14f, 14f)
                    )
                    drawCircle(
                        color = SunGold,
                        radius = w * 0.07f,
                        center = Offset(w * 0.50f, h * 0.31f)
                    )
                }
            }
        }
    }
}

@Composable
fun VirtualPetShowcase(
    petName: String,
    level: Int,
    happiness: Int,
    equippedAccessory: Int = 0,
    size: Dp = 128.dp,
    modifier: Modifier = Modifier
) {
    val stageLabel = when {
        level >= 6 -> "★ Phoenix"
        level >= 4 -> "✦ Guardian"
        level >= 2 -> "✿ Sprout"
        else -> "● Egg"
    }
    val stageTint = when {
        level >= 6 -> SunGold
        level >= 4 -> OceanPrimary
        level >= 2 -> EmeraldPrimary
        else -> BerryPrimary
    }
    val reduceMotion = LocalReduceMotion.current
    val pulse by if (!reduceMotion) {
        val inf = rememberInfiniteTransition(label = "petPulse")
        inf.animateFloat(
            initialValue = 1f,
            targetValue = 1.045f,
            animationSpec = infiniteRepeatable(
                animation = tween(1800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "petScale"
        )
    } else {
        androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(1f) }
    }

    Box(
        modifier = modifier.graphicsLayer {
            scaleX = pulse
            scaleY = pulse
        },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            stageTint.copy(alpha = 0.25f),
                            SunGold.copy(alpha = 0.22f)
                        )
                    )
                )
                .border(2.dp, stageTint.copy(alpha = 0.65f), RoundedCornerShape(28.dp))
                .padding(6.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_pet_sprout),
                contentDescription = stringResource(id = R.string.cd_pet_avatar),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(22.dp))
            )

            if (equippedAccessory > 0) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = this.size.width
                    val h = this.size.height
                    if (equippedAccessory == 1) {
                        // Golden Collar gem at lower neck
                        drawRoundRect(
                            color = SunGold,
                            topLeft = Offset(w * 0.28f, h * 0.72f),
                            size = Size(w * 0.44f, h * 0.08f),
                            cornerRadius = CornerRadius(8f, 8f)
                        )
                        drawCircle(
                            color = EmeraldPrimary,
                            radius = w * 0.055f,
                            center = Offset(w * 0.50f, h * 0.78f)
                        )
                    } else if (equippedAccessory == 2) {
                        // Star Halo above pet head
                        drawOval(
                            color = SunGold.copy(alpha = 0.85f),
                            topLeft = Offset(w * 0.25f, h * 0.05f),
                            size = Size(w * 0.50f, h * 0.14f),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6f)
                        )
                    } else if (equippedAccessory == 3) {
                        // Angel Wings on sides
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
                        drawPath(leftWing, color = Color.White.copy(alpha = 0.90f))
                        drawPath(rightWing, color = Color.White.copy(alpha = 0.90f))
                    } else if (equippedAccessory == 4) {
                        // Cyber Shades across eye line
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

        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = 8.dp),
            shape = CircleShape,
            color = if (happiness >= 70) EmeraldPrimary else SunGold,
            shadowElevation = 4.dp
        ) {
            Text(
                text = "$petName · $stageLabel",
                style = MaterialTheme.typography.labelSmall,
                color = if (happiness >= 70) Color.White else Color(0xFF0F172A),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}
