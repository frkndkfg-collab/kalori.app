package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.WeightEntryEntity
import com.example.ui.components.MandatoryWarningBox
import com.example.ui.components.ScreenMediaBannerCard
import com.example.ui.components.VCard
import com.example.ui.components.VGradientCard
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.CornflowerBlue
import com.example.ui.theme.FGrayMuted
import com.example.ui.theme.FGrayText
import com.example.ui.theme.FInkDark
import com.example.ui.theme.FatEmerald
import com.example.ui.theme.FatEmeraldLight
import com.example.ui.theme.StreakBg
import com.example.ui.theme.StreakFlame
import com.example.ui.theme.SunYellow
import com.example.ui.theme.SunYellowLight
import com.example.model.DailyGoals
import com.example.ui.theme.CarbCaramel
import com.example.ui.theme.WaterAzure
import com.example.ui.theme.WaterLight
import com.example.ui.theme.WeightEmerald
import com.example.ui.theme.WeightEmeraldLight
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@Composable
fun ProgressScreen(
    weightEntries: List<WeightEntryEntity>,
    goals: DailyGoals,
    targetWeightKg: Float,
    streakDays: Int,
    strings: AppStrings,
    onAddWeight: (Float, String) -> Unit,
    onDeleteWeight: (Long) -> Unit,
    onUpdateTargetWeight: (Float) -> Unit,
    onSaveCalorieGoals: (Int, Int, Int, Int) -> Unit,
    onOpenBodyScan: () -> Unit = {},
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val latestWeight = weightEntries.firstOrNull()?.weightKg
    val diffToTarget = latestWeight?.let { it - targetWeightKg }
    var weightInput by remember { mutableStateOf("") }
    var noteInput by remember { mutableStateOf("") }
    var showTargetDialog by remember { mutableStateOf(false) }
    var showCalorieGoalDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 132.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = strings.progressTitle,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = FInkDark
                )
                Text(
                    text = strings.progressSubtitle,
                    fontSize = 12.sp,
                    color = FGrayText
                )
            }
        }

        item {
            val doneRatio = if (latestWeight != null && targetWeightKg > 0f) {
                val dist = abs(latestWeight - targetWeightKg)
                (1f - (dist / 20f)).coerceIn(0.15f, 1f)
            } else 0.25f
            ScreenMediaBannerCard(
                mediaSlot = "screen_progress",
                drawableRes = R.drawable.img_banner_progress_1798478793485,
                title = strings.progressTitle,
                subtitle = strings.progressSubtitle,
                metricLabel = "${streakDays} gün",
                progressRatio = doneRatio
            )
        }

        // AI Body Scan (3D Neon Green Laser) Shortcut Card
        item {
            val palette = com.example.ui.theme.LocalFKaloriPalette.current
            Surface(
                onClick = onOpenBodyScan,
                shape = RoundedCornerShape(20.dp),
                color = palette.accentContainer,
                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("progress_open_body_scan_btn")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF102A24)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccessibilityNew,
                            contentDescription = "AI Body Scan",
                            tint = Color(0xFF2ECC71),
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "AI Vücut Taraması",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.ink
                        )
                        Text(
                            text = "3B lazer tarama, dışsal tahmin ve foto yükleme",
                            fontSize = 11.5.sp,
                            color = palette.textSecondary
                        )
                    }
                }
            }
        }

        // Streak + Weight Summary Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                VGradientCard(
                    brush = Brush.verticalGradient(listOf(WeightEmeraldLight, Color.White)),
                    borderColor = FatEmerald.copy(alpha = 0.35f),
                    padding = 14.dp,
                    modifier = Modifier.weight(1.4f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column {
                            Text(
                                text = strings.weightCurrentLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = WeightEmerald
                            )
                            Text(
                                text = latestWeight?.let {
                                    String.format(Locale.US, "%.1f kg", it)
                                } ?: "-- kg",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = FInkDark
                            )
                        }
                        IconButton(
                            onClick = { showTargetDialog = true },
                            modifier = Modifier.testTag("weight_edit_target_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = strings.weightEditTargetTitle,
                                tint = WeightEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text(
                        text = "${strings.weightTargetLabel}: ${String.format(Locale.US, "%.1f kg", targetWeightKg)}",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = FGrayText
                    )
                    if (diffToTarget != null) {
                        Text(
                            text = if (abs(diffToTarget) < 0.05f) strings.weightGoalReached
                            else if (diffToTarget > 0) strings.weightRemainingToLose(diffToTarget)
                            else strings.weightRemainingToGain(-diffToTarget),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = WeightEmerald
                        )
                    }
                }

                VGradientCard(
                    brush = Brush.verticalGradient(listOf(StreakBg, WaterLight)),
                    borderColor = StreakFlame.copy(alpha = 0.35f),
                    padding = 14.dp,
                    modifier = Modifier.weight(0.95f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(StreakFlame),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "$streakDays",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FInkDark,
                        lineHeight = 28.sp
                    )
                    Text(
                        text = strings.streakDaysLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = StreakFlame
                    )
                }
            }
        }

        // Progress Chart Card
        item {
            VCard {
                Text(
                    text = strings.weightChartTitle,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = FInkDark
                )
                Spacer(Modifier.height(10.dp))
                val chartEntries = remember(weightEntries) { weightEntries.take(14).reversed() }
                if (chartEntries.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = strings.weightChartEmptyHint,
                            fontSize = 12.sp,
                            color = FGrayText
                        )
                    }
                } else {
                    WeightLineChart(
                        entries = chartEntries,
                        targetWeightKg = targetWeightKg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(165.dp)
                    )
                    Spacer(Modifier.height(6.dp))
                    val dateFmt = remember { SimpleDateFormat("d MMM", Locale("tr", "TR")) }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = dateFmt.format(Date(chartEntries.first().timestamp)),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = FGrayMuted
                        )
                        if (chartEntries.size > 2) {
                            Text(
                                text = dateFmt.format(Date(chartEntries[chartEntries.size / 2].timestamp)),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = FGrayMuted
                            )
                        }
                        if (chartEntries.size > 1) {
                            Text(
                                text = dateFmt.format(Date(chartEntries.last().timestamp)),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = FGrayMuted
                            )
                        }
                    }
                }
            }
        }

        // Daily Calorie Goal Editor Card (synced with Today semicircular gauge)
        item {
            VCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.editGoalsDialogTitle,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = FInkDark
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${goals.calorieGoal} kcal  •  K ${goals.carbGoalG}g  P ${goals.proteinGoalG}g  Y ${goals.fatGoalG}g",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CornflowerBlue
                        )
                    }
                    Button(
                        onClick = { showCalorieGoalDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WaterLight,
                            contentColor = CornflowerBlue
                        ),
                        modifier = Modifier.testTag("progress_edit_calorie_goal_btn")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.fastingEditBtn, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        // Log Weight Form
        item {
            VCard {
                Text(
                    text = strings.weightAddTitle,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = FInkDark
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = weightInput,
                        onValueChange = { weightInput = it.replace(',', '.').take(6) },
                        label = { Text("kg") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("weight_input_field")
                    )
                    OutlinedTextField(
                        value = noteInput,
                        onValueChange = { noteInput = it.take(40) },
                        label = { Text(strings.weightNoteHint) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1.4f)
                            .testTag("weight_note_field")
                    )
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        val kg = weightInput.toFloatOrNull()
                        if (kg == null || kg !in 25f..300f) {
                            onToast(strings.weightInvalidToast)
                            return@Button
                        }
                        onAddWeight(kg, noteInput)
                        weightInput = ""
                        noteInput = ""
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CornflowerBlue,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("weight_save_btn")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.weightAddBtn, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                }
            }
        }

        // History Entries
        item {
            Text(
                text = strings.weightHistoryTitle,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = FInkDark
            )
        }

        if (weightEntries.isEmpty()) {
            item {
                VCard(shadowElevation = 2.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(FatEmeraldLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MonitorWeight,
                                contentDescription = null,
                                tint = WeightEmerald
                            )
                        }
                        Text(
                            text = strings.weightEmptyList,
                            fontSize = 12.5.sp,
                            color = FGrayText
                        )
                    }
                }
            }
        } else {
            items(weightEntries, key = { it.id }) { entry ->
                val dateLabel = remember(entry.timestamp) {
                    SimpleDateFormat("d MMM yyyy • HH:mm", Locale("tr", "TR")).format(Date(entry.timestamp))
                }
                VCard(padding = 14.dp, shadowElevation = 2.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = String.format(Locale.US, "%.1f kg", entry.weightKg),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = FInkDark
                            )
                            Text(
                                text = if (entry.note.isNotBlank()) "$dateLabel • ${entry.note}" else dateLabel,
                                fontSize = 11.5.sp,
                                color = FGrayText
                            )
                        }
                        IconButton(
                            onClick = { onDeleteWeight(entry.id) },
                            modifier = Modifier.testTag("weight_delete_${entry.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = strings.deleteBtnLabel,
                                tint = FGrayMuted,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }
        }

        item { MandatoryWarningBox(text = strings.warningBox) }
    }

    if (showTargetDialog) {
        var targetText by remember { mutableStateOf(String.format(Locale.US, "%.1f", targetWeightKg)) }
        AlertDialog(
            onDismissRequest = { showTargetDialog = false },
            title = { Text(strings.weightEditTargetTitle, fontWeight = FontWeight.ExtraBold) },
            text = {
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { targetText = it.replace(',', '.').take(6) },
                    label = { Text("kg") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = targetText.toFloatOrNull()
                        if (parsed != null && parsed in 30f..250f) {
                            onUpdateTargetWeight(parsed)
                        }
                        showTargetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FatEmerald, contentColor = Color.White)
                ) { Text(strings.saveBtn, fontWeight = FontWeight.ExtraBold) }
            },
            dismissButton = {
                TextButton(onClick = { showTargetDialog = false }) { Text(strings.shoppingCancel) }
            }
        )
    }

    if (showCalorieGoalDialog) {
        var calText by remember { mutableStateOf(goals.calorieGoal.toString()) }
        var carbText by remember { mutableStateOf(goals.carbGoalG.toString()) }
        var protText by remember { mutableStateOf(goals.proteinGoalG.toString()) }
        var fatText by remember { mutableStateOf(goals.fatGoalG.toString()) }
        AlertDialog(
            onDismissRequest = { showCalorieGoalDialog = false },
            title = { Text(strings.editGoalsDialogTitle, fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = calText,
                        onValueChange = { calText = it.filter(Char::isDigit).take(4) },
                        label = { Text(strings.goalCalorieInput) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = carbText,
                        onValueChange = { carbText = it.filter(Char::isDigit).take(3) },
                        label = { Text(strings.goalCarbsInput) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = protText,
                        onValueChange = { protText = it.filter(Char::isDigit).take(3) },
                        label = { Text(strings.goalProteinInput) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = fatText,
                        onValueChange = { fatText = it.filter(Char::isDigit).take(3) },
                        label = { Text(strings.goalFatInput) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveCalorieGoals(
                            calText.toIntOrNull() ?: goals.calorieGoal,
                            carbText.toIntOrNull() ?: goals.carbGoalG,
                            protText.toIntOrNull() ?: goals.proteinGoalG,
                            fatText.toIntOrNull() ?: goals.fatGoalG
                        )
                        showCalorieGoalDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CornflowerBlue, contentColor = Color.White)
                ) { Text(strings.saveBtn, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showCalorieGoalDialog = false }) { Text(strings.shoppingCancel) }
            }
        )
    }
}

@Composable
private fun WeightLineChart(
    entries: List<WeightEntryEntity>,
    targetWeightKg: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.padding(vertical = 8.dp, horizontal = 4.dp)) {
        val values = entries.map { it.weightKg } + targetWeightKg
        val minVal = (values.minOrNull() ?: 50f) - 1f
        val maxVal = (values.maxOrNull() ?: 90f) + 1f
        val range = (maxVal - minVal).coerceAtLeast(1f)

        val stepX = if (entries.size > 1) size.width / (entries.size - 1) else size.width / 2f

        fun yFor(weight: Float): Float {
            val norm = (weight - minVal) / range
            return size.height - (norm * size.height)
        }

        // Subtle horizontal guide lines
        for (i in 0..2) {
            val gy = size.height * (i / 2f)
            drawLine(
                color = Color(0xFFECEEF2),
                start = Offset(0f, gy),
                end = Offset(size.width, gy),
                strokeWidth = 1.dp.toPx()
            )
        }

        // Target weight guide line (warm caramel dashed)
        val targetY = yFor(targetWeightKg)
        drawLine(
            color = CarbCaramel.copy(alpha = 0.85f),
            start = Offset(0f, targetY),
            end = Offset(size.width, targetY),
            strokeWidth = 2.dp.toPx(),
            pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
        )

        if (entries.size > 1) {
            val linePath = Path()
            val fillPath = Path()
            entries.forEachIndexed { idx, item ->
                val x = idx * stepX
                val y = yFor(item.weightKg)
                if (idx == 0) {
                    linePath.moveTo(x, y)
                    fillPath.moveTo(x, size.height)
                    fillPath.lineTo(x, y)
                } else {
                    linePath.lineTo(x, y)
                    fillPath.lineTo(x, y)
                }
            }
            fillPath.lineTo((entries.size - 1) * stepX, size.height)
            fillPath.close()

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(WaterAzure.copy(alpha = 0.25f), Color.Transparent)
                )
            )
            drawPath(
                path = linePath,
                color = CornflowerBlue,
                style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        entries.forEachIndexed { idx, item ->
            val x = if (entries.size > 1) idx * stepX else size.width / 2f
            val y = yFor(item.weightKg)
            drawCircle(color = Color.White, radius = 6.5.dp.toPx(), center = Offset(x, y))
            drawCircle(color = WaterAzure, radius = 4.2.dp.toPx(), center = Offset(x, y))
        }
    }
}
