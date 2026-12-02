package com.example.ui.theme

import android.os.Build
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.audio.SoundEffectsManager
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val LiquidSpringEasing = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)
val FluidPageEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

@Composable
fun GlassAmbientBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val ext = LocalBrainPlayColors.current
    val primary = MaterialTheme.colorScheme.primary
    val reduceMotion = LocalReduceMotion.current

    val drift = if (!reduceMotion) {
        val transition = rememberInfiniteTransition(label = "liquidOrbs")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 15000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "orbPhase"
        ).value
    } else {
        0.8f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(ext.backgroundTop, ext.backgroundBottom)
                )
            )
    ) {
        if (!reduceMotion) {
            val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Modifier.fillMaxSize().blur(52.dp)
            } else {
                Modifier.fillMaxSize()
            }

            Canvas(modifier = blurModifier) {
                val w = size.width
                val h = size.height

                // Blob 1: Pastel Sky Blue / Primary liquid orb
                val c1 = Offset(
                    x = w * (0.80f + 0.12f * cos(drift)),
                    y = h * (0.14f + 0.06f * sin(drift))
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            (if (ext.isDark) primary else LiquidSkyBlue).copy(alpha = if (ext.isDark) 0.36f else 0.44f),
                            Color.Transparent
                        ),
                        center = c1,
                        radius = size.minDimension * 0.60f
                    ),
                    center = c1,
                    radius = size.minDimension * 0.60f
                )

                // Blob 2: Peach / Sunshine Gold liquid orb
                val c2 = Offset(
                    x = w * (0.14f + 0.11f * sin(drift * 0.9f)),
                    y = h * (0.42f + 0.08f * cos(drift * 0.8f))
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            (if (ext.isDark) SunGold else LiquidPeach).copy(alpha = if (ext.isDark) 0.22f else 0.40f),
                            Color.Transparent
                        ),
                        center = c2,
                        radius = size.minDimension * 0.52f
                    ),
                    center = c2,
                    radius = size.minDimension * 0.52f
                )

                // Blob 3: Lavender liquid orb
                val c3 = Offset(
                    x = w * (0.76f + 0.14f * sin(drift * 1.1f)),
                    y = h * (0.74f + 0.07f * cos(drift))
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            (if (ext.isDark) OceanPrimary else LiquidLavender).copy(alpha = if (ext.isDark) 0.30f else 0.38f),
                            Color.Transparent
                        ),
                        center = c3,
                        radius = size.minDimension * 0.54f
                    ),
                    center = c3,
                    radius = size.minDimension * 0.54f
                )

                // Blob 4: Mint liquid orb
                val c4 = Offset(
                    x = w * (0.28f + 0.10f * cos(drift * 0.7f)),
                    y = h * (0.88f + 0.05f * sin(drift * 1.2f))
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            primary.copy(alpha = if (ext.isDark) 0.24f else 0.28f),
                            Color.Transparent
                        ),
                        center = c4,
                        radius = size.minDimension * 0.46f
                    ),
                    center = c4,
                    radius = size.minDimension * 0.46f
                )
            }
        }
        content()
    }
}

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(LocalBrainPlayColors.current.cardCornerRadius),
    containerColor: Color = LocalBrainPlayColors.current.glassSurface,
    elevation: Dp = 10.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val ext = LocalBrainPlayColors.current
    val reduceMotion = LocalReduceMotion.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (pressed && onClick != null && !reduceMotion) 0.962f else 1f,
        animationSpec = spring(
            dampingRatio = 0.62f,
            stiffness = 460f
        ),
        label = "liquidGlassScale"
    )

    val borderBrush = Brush.linearGradient(
        colors = listOf(
            ext.glassBorderHighlight,
            ext.glassBorderSubtle,
            SunGold.copy(alpha = if (ext.isDark) 0.22f else 0.34f)
        )
    )

    val specularWash = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = if (ext.isDark) 0.16f else 0.56f),
            Color.White.copy(alpha = if (ext.isDark) 0.03f else 0.14f),
            MaterialTheme.colorScheme.primary.copy(alpha = if (ext.isDark) 0.06f else 0.05f)
        )
    )

    val baseModifier = modifier
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .shadow(
            elevation = if (reduceMotion) 2.dp else elevation,
            shape = shape,
            ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
            spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.20f)
        )
        .clip(shape)
        .background(containerColor)
        .drawBehind {
            drawRect(brush = specularWash)
            // Specular top inner rim highlight (inset 0 1px white glow)
            drawLine(
                color = Color.White.copy(alpha = if (ext.isDark) 0.28f else 0.85f),
                start = Offset(0f, 1.5f),
                end = Offset(size.width, 1.5f),
                strokeWidth = 2.5f
            )
            if (pressed && onClick != null) {
                drawRect(color = Color.White.copy(alpha = if (ext.isDark) 0.08f else 0.20f))
            }
        }
        .border(BorderStroke(1.25.dp, borderBrush), shape)
        .then(
            if (onClick != null) {
                Modifier.clickable(
                    interactionSource = interactionSource,
                    indication = androidx.compose.material3.ripple(),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        SoundEffectsManager.playTap()
                        onClick()
                    }
                )
            } else {
                Modifier
            }
        )

    Column(
        modifier = baseModifier.padding(contentPadding),
        content = content
    )
}

@Composable
fun LiquidProgressBar(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
    trackColor: Color = color.copy(alpha = 0.16f),
    height: Dp = 9.dp
) {
    val reduceMotion = LocalReduceMotion.current
    val clamped = progress.coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = clamped,
        animationSpec = if (reduceMotion) {
            tween(0)
        } else {
            tween(durationMillis = 520, easing = FluidPageEasing)
        },
        label = "liquidProgress"
    )
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
    ) {
        val corner = CornerRadius(size.height / 2f, size.height / 2f)
        drawRoundRect(color = trackColor, cornerRadius = corner)
        val fillWidth = (size.width * animatedFraction).coerceAtLeast(if (animatedFraction > 0f) size.height else 0f)
        if (fillWidth > 0f) {
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(color, color.copy(alpha = 0.82f), SunGold.copy(alpha = 0.88f))
                ),
                size = Size(fillWidth, size.height),
                cornerRadius = corner
            )
            // Specular sheen stripe along upper third of the liquid fill
            drawRoundRect(
                color = Color.White.copy(alpha = 0.42f),
                topLeft = Offset(size.height * 0.25f, size.height * 0.18f),
                size = Size((fillWidth - size.height * 0.5f).coerceAtLeast(0f), size.height * 0.26f),
                cornerRadius = corner
            )
        }
    }
}

data class LiquidNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun LiquidGlassFloatingNavBar(
    items: List<LiquidNavItem>,
    selectedRoute: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalBrainPlayColors.current
    val haptic = LocalHapticFeedback.current
    val reduceMotion = LocalReduceMotion.current
    val selectedIndex = items.indexOfFirst { it.route == selectedRoute }.coerceAtLeast(0)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        val pillShape = RoundedCornerShape(30.dp)
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (reduceMotion) 4.dp else 16.dp,
                    shape = pillShape,
                    ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                    spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)
                )
                .clip(pillShape)
                .background(ext.glassSurfaceElevated)
                .drawBehind {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (ext.isDark) 0.14f else 0.62f),
                                Color.Transparent
                            )
                        )
                    )
                }
                .border(
                    width = 1.4.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(ext.glassBorderHighlight, ext.glassBorderSubtle)
                    ),
                    shape = pillShape
                )
                .padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            val count = items.size.coerceAtLeast(1)
            val tabWidth = maxWidth / count
            val indicatorOffset by animateDpAsState(
                targetValue = tabWidth * selectedIndex,
                animationSpec = if (reduceMotion) {
                    tween(0)
                } else {
                    spring(dampingRatio = 0.68f, stiffness = 420f)
                },
                label = "slidingGlassPill"
            )

            // Sliding Liquid Glass Pill Indicator
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(tabWidth)
                    .height(52.dp)
                    .padding(horizontal = 2.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = if (ext.isDark) 0.34f else 0.18f),
                                MaterialTheme.colorScheme.primary.copy(alpha = if (ext.isDark) 0.22f else 0.10f)
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = ext.glassBorderHighlight.copy(alpha = if (ext.isDark) 0.30f else 0.78f),
                        shape = RoundedCornerShape(22.dp)
                    )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val selected = selectedRoute == item.route
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected && !reduceMotion) 1.14f else 1f,
                        animationSpec = spring(dampingRatio = 0.58f, stiffness = 440f),
                        label = "navIconScale"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 52.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                SoundEffectsManager.playTap()
                                onSelect(item.route)
                            }
                            .padding(vertical = 6.dp, horizontal = 2.dp)
                            .testTag("nav_${item.route}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.label,
                            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(22.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AnimatedCounterText(
    targetValue: Int,
    suffix: String = "",
    style: TextStyle = MaterialTheme.typography.labelLarge,
    color: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val animatedValue by animateIntAsState(
        targetValue = targetValue,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 420, easing = FastOutSlowInEasing),
        label = "counterAnim"
    )
    Text(
        text = "$animatedValue$suffix",
        style = style,
        color = color,
        modifier = modifier
    )
}

@Composable
fun StatBadgePill(
    icon: ImageVector,
    label: String,
    tint: Color,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    val ext = LocalBrainPlayColors.current
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = containerColor.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, Brush.linearGradient(listOf(ext.glassBorderHighlight, tint.copy(alpha = 0.35f))))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun AiOfflineNoticeBanner(
    text: String,
    modifier: Modifier = Modifier,
    isAiBanner: Boolean = true
) {
    val bg = if (isAiBanner) {
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
    } else {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
    }
    val iconColor = if (isAiBanner) {
        SunGoldDeep
    } else {
        MaterialTheme.colorScheme.primary
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = BorderStroke(1.dp, iconColor.copy(alpha = 0.38f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isAiBanner) Icons.Rounded.AutoAwesome else Icons.Rounded.Info,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
