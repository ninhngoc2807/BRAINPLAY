package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.audio.SoundEffectsManager
import com.example.data.local.ActivityLogEntity
import com.example.localization.LocalStrings
import com.example.model.AppLanguage
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.SunGold
import com.example.ui.theme.SunGoldDeep
import com.example.utils.ScientificMathUtils
import com.example.utils.UnitCategory

private data class DrawStroke(
    val points: List<Offset>,
    val color: Color,
    val widthPx: Float
)

@Composable
fun ScratchpadDialog(onDismiss: () -> Unit) {
    val strings = LocalStrings.current
    val strokes = remember { mutableStateListOf<DrawStroke>() }
    val activePoints = remember { mutableStateListOf<Offset>() }
    val defaultInk = MaterialTheme.colorScheme.onSurface
    val palette = listOf(defaultInk, EmeraldPrimary, InfoBlue, CoralError)
    var selectedColorIdx by remember { mutableIntStateOf(0) }
    var thickStroke by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Draw, contentDescription = null, tint = EmeraldPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.scratchpadTitle, style = MaterialTheme.typography.titleMedium)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = strings.closeBtn)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    palette.forEachIndexed { idx, color ->
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (selectedColorIdx == idx) 2.5.dp else 1.dp,
                                    color = if (selectedColorIdx == idx) SunGold else Color.Gray.copy(alpha = 0.4f),
                                    shape = CircleShape
                                )
                                .clickable { selectedColorIdx = idx }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = thickStroke,
                        onClick = { thickStroke = !thickStroke },
                        label = { Text(if (thickStroke) "Bold" else "Fine", style = MaterialTheme.typography.labelSmall) }
                    )
                    IconButton(
                        onClick = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) }
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = strings.scratchpadUndo)
                    }
                    IconButton(
                        onClick = {
                            strokes.clear()
                            activePoints.clear()
                        }
                    ) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = strings.scratchpadClear, tint = CoralError)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(310.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                    .pointerInput(selectedColorIdx, thickStroke) {
                        detectDragGestures(
                            onDragStart = { start ->
                                activePoints.clear()
                                activePoints.add(start)
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                activePoints.add(change.position)
                            },
                            onDragEnd = {
                                if (activePoints.isNotEmpty()) {
                                    strokes.add(
                                        DrawStroke(
                                            points = activePoints.toList(),
                                            color = palette[selectedColorIdx],
                                            widthPx = if (thickStroke) 12f else 6f
                                        )
                                    )
                                    activePoints.clear()
                                }
                            },
                            onDragCancel = { activePoints.clear() }
                        )
                    }
                    .testTag("scratchpad_canvas")
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    fun drawPointsList(pts: List<Offset>, color: Color, width: Float) {
                        if (pts.size < 2) {
                            pts.firstOrNull()?.let { drawCircle(color, radius = width / 2f, center = it) }
                            return
                        }
                        val path = Path().apply {
                            moveTo(pts.first().x, pts.first().y)
                            for (i in 1 until pts.size) {
                                lineTo(pts[i].x, pts[i].y)
                            }
                        }
                        drawPath(
                            path = path,
                            color = color,
                            style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                    strokes.forEach { s -> drawPointsList(s.points, s.color, s.widthPx) }
                    if (activePoints.isNotEmpty()) {
                        drawPointsList(
                            activePoints,
                            palette[selectedColorIdx],
                            if (thickStroke) 12f else 6f
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ScienceCalculatorDialog(onDismiss: () -> Unit) {
    val strings = LocalStrings.current
    val isVi = strings.language == AppLanguage.VI
    var tabIdx by remember { mutableIntStateOf(0) }
    var expr by remember { mutableStateOf("") }
    var resultText by remember { mutableStateOf("0") }

    var unitCategory by remember { mutableStateOf(UnitCategory.LENGTH) }
    val units = ScientificMathUtils.unitsFor(unitCategory)
    var fromUnit by remember(unitCategory) { mutableStateOf(units.first()) }
    var toUnit by remember(unitCategory) { mutableStateOf(units.getOrElse(1) { units.first() }) }
    var unitInput by remember { mutableStateOf("10") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Calculate, contentDescription = null, tint = InfoBlue)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.calculatorTitle, style = MaterialTheme.typography.titleMedium)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = strings.closeBtn)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = tabIdx == 0,
                    onClick = { tabIdx = 0 },
                    label = { Text(strings.calcTabSci) },
                    modifier = Modifier.weight(1f).testTag("calc_tab_sci")
                )
                FilterChip(
                    selected = tabIdx == 1,
                    onClick = { tabIdx = 1 },
                    label = { Text(strings.calcTabUnits) },
                    modifier = Modifier.weight(1f).testTag("calc_tab_units")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (tabIdx == 0) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = expr.ifBlank { "0" },
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = resultText,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("calc_result_text")
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))

                val rows = listOf(
                    listOf("sin(", "cos(", "tan(", "√("),
                    listOf("log(", "^", "π", "÷"),
                    listOf("7", "8", "9", "×"),
                    listOf("4", "5", "6", "-"),
                    listOf("1", "2", "3", "+"),
                    listOf("0", ".", "(", ")")
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    rows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            row.forEach { token ->
                                OutlinedButton(
                                    onClick = {
                                        SoundEffectsManager.playTap()
                                        expr += token
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(vertical = 8.dp),
                                    modifier = Modifier.weight(1f).height(42.dp)
                                ) {
                                    Text(token, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                SoundEffectsManager.playTap()
                                expr = ""
                                resultText = "0"
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(44.dp)
                        ) {
                            Text("C", color = CoralError, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                SoundEffectsManager.playTap()
                                if (expr.isNotEmpty()) expr = expr.dropLast(1)
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(44.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = "Backspace", modifier = Modifier.size(18.dp))
                        }
                        Button(
                            onClick = {
                                SoundEffectsManager.playCorrect()
                                val eval = ScientificMathUtils.evaluateExpression(expr)
                                resultText = eval.fold(
                                    onSuccess = { ScientificMathUtils.formatResult(it) },
                                    onFailure = { "Error" }
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(2f).height(44.dp).testTag("calc_equals_btn")
                        ) {
                            Text("=", style = MaterialTheme.typography.titleLarge)
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    UnitCategory.entries.forEach { cat ->
                        val catLabel = when (cat) {
                            UnitCategory.LENGTH -> if (isVi) "Độ dài" else "Length"
                            UnitCategory.MASS -> if (isVi) "Khối lượng" else "Mass"
                            UnitCategory.SPEED -> if (isVi) "Vận tốc" else "Speed"
                            UnitCategory.TEMPERATURE -> if (isVi) "Nhiệt độ" else "Temp"
                            UnitCategory.ENERGY -> if (isVi) "Năng lượng" else "Energy"
                        }
                        FilterChip(
                            selected = unitCategory == cat,
                            onClick = { unitCategory = cat },
                            label = { Text(catLabel, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = unitInput,
                    onValueChange = { ch ->
                        unitInput = ch.filter { it.isDigit() || it == '.' || it == '-' }
                    },
                    label = { Text(if (isVi) "Giá trị" else "Value") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(if (isVi) "Từ đơn vị:" else "From:", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    units.forEach { u ->
                        FilterChip(
                            selected = fromUnit == u,
                            onClick = { fromUnit = u },
                            label = { Text(u) }
                        )
                    }
                }
                Text(if (isVi) "Sang đơn vị:" else "To:", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    units.forEach { u ->
                        FilterChip(
                            selected = toUnit == u,
                            onClick = { toUnit = u },
                            label = { Text(u) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                val num = unitInput.toDoubleOrNull() ?: 0.0
                val converted = ScientificMathUtils.convertUnit(num, fromUnit, toUnit, unitCategory)
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${ScientificMathUtils.formatResult(num)} $fromUnit = ${ScientificMathUtils.formatResult(converted)} $toUnit",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun StreakCalendarDialog(
    streakDays: Int,
    streakShields: Int,
    activityLogs: List<ActivityLogEntity>,
    onBuyShield: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val todayDay = System.currentTimeMillis() / 86_400_000L
    val countsByDay = remember(activityLogs) {
        activityLogs.groupingBy { it.timestamp / 86_400_000L }.eachCount()
    }
    val days = (27 downTo 0).map { offset -> todayDay - offset }

    Dialog(onDismissRequest = onDismiss) {
        LiquidGlassCard(contentPadding = PaddingValues(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = Color(0xFFF97316))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.streakCalendarTitle, style = MaterialTheme.typography.titleMedium)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = strings.closeBtn)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 4 rows x 7 columns heatmap
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                days.chunked(7).forEach { week ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        week.forEach { epochDay ->
                            val count = countsByDay[epochDay] ?: if (epochDay == todayDay && streakDays > 0) 1 else 0
                            val bg = when {
                                count >= 3 -> EmeraldPrimary
                                count == 2 -> EmeraldPrimary.copy(alpha = 0.65f)
                                count == 1 -> EmeraldPrimary.copy(alpha = 0.35f)
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(bg)
                                    .border(
                                        BorderStroke(
                                            width = if (epochDay == todayDay) 1.6.dp else 0.6.dp,
                                            color = if (epochDay == todayDay) SunGoldDeep else Color.Transparent
                                        ),
                                        RoundedCornerShape(8.dp)
                                    )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = InfoBlue)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(strings.streakShieldLabel, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "×$streakShields · $streakDays ${strings.streakLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Button(
                        onClick = onBuyShield,
                        colors = ButtonDefaults.buttonColors(containerColor = InfoBlue),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("buy_streak_shield_btn")
                    ) {
                        Text(strings.streakBuyShield, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}
