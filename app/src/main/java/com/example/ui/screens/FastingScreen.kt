package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.FastingPlan
import com.example.model.FastingState
import com.example.ui.components.CompactGoalChartCard
import com.example.ui.components.MandatoryWarningBox
import com.example.ui.components.ScreenMediaBannerCard
import com.example.ui.components.VCard
import com.example.ui.components.VGradientCard
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.FCardBorder
import com.example.ui.theme.FGrayMuted
import com.example.ui.theme.FGrayText
import com.example.ui.theme.FInkDark
import com.example.ui.theme.FSurfaceCard
import com.example.ui.theme.FSurfaceWhite
import com.example.ui.theme.FastingDayArc
import com.example.ui.theme.FastingNightArc
import com.example.ui.theme.FastingViolet
import com.example.ui.theme.FastingVioletDark
import com.example.ui.theme.CoralDark
import com.example.ui.theme.CornflowerBlue
import com.example.ui.theme.FastingVioletLight
import com.example.ui.theme.SunYellow
import com.example.ui.theme.SunYellowBorder
import com.example.ui.theme.SunYellowLight
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun FastingScreen(
    fastingState: FastingState,
    strings: AppStrings,
    onSaveFasting: (FastingState) -> Unit,
    onToggleFasting: () -> Unit,
    onBack: () -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var draftPlan by remember(fastingState.plan) { mutableStateOf(fastingState.plan) }
    var draftDuration by remember(fastingState.durationHours) { mutableIntStateOf(fastingState.durationHours) }
    var draftLastHour by remember(fastingState.lastMealHour) { mutableIntStateOf(fastingState.lastMealHour) }
    var draftLastMinute by remember(fastingState.lastMealMinute) { mutableIntStateOf(fastingState.lastMealMinute) }

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(fastingState.isActive) {
        if (fastingState.isActive) {
            while (true) {
                nowMillis = System.currentTimeMillis()
                delay(1000L)
            }
        }
    }

    val draftFirstHour = (draftLastHour + draftDuration) % 24
    val targetMillis = fastingState.durationHours * 3600_000L
    val elapsedMillis = if (fastingState.isActive && fastingState.startedAtMillis > 0L) {
        (nowMillis - fastingState.startedAtMillis).coerceAtLeast(0L)
    } else 0L
    val remainingMillis = (targetMillis - elapsedMillis).coerceAtLeast(0L)

    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("fasting_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = strings.backBtnLabel,
                    tint = FInkDark
                )
            }
            Column {
                Text(
                    text = strings.fastingScreenTitle,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = FInkDark
                )
                Text(
                    text = strings.fastingScreenSubtitle,
                    fontSize = 11.5.sp,
                    color = FGrayText
                )
            }
        }

        // Visual banner (mediaSlot = screen_fasting) + window chart
        ScreenMediaBannerCard(
            mediaSlot = "screen_fasting",
            drawableRes = R.drawable.img_banner_fasting_1798478793319,
            title = strings.fastingScreenTitle,
            subtitle = "${draftDuration}s / ${24 - draftDuration}s",
            metricLabel = if (fastingState.isActive) "Aktif" else "Plan",
            progressRatio = if (fastingState.isActive) {
                (elapsedMillis.toFloat() / targetMillis.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
            } else {
                (draftDuration / 24f).coerceIn(0f, 1f)
            }
        )
        CompactGoalChartCard(
            title = "24 Saatlik Pencere Dengesi",
            subtitle = "$draftDuration saat oruç",
            bars = listOf(
                "Oruç" to (draftDuration / 24f),
                "Yeme" to ((24 - draftDuration) / 24f)
            )
        )

        // Plan Selector Chips (16:8, 16:9, Özel Süre)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FastingPlan.entries.forEach { plan ->
                val selected = draftPlan == plan
                val label = when (plan) {
                    FastingPlan.PLAN_16_8 -> "16:8"
                    FastingPlan.PLAN_16_9 -> "16:9"
                    FastingPlan.CUSTOM -> strings.fastingCustomPlan
                }
                Surface(
                    onClick = {
                        draftPlan = plan
                        if (plan != FastingPlan.CUSTOM) {
                            draftDuration = plan.defaultFastingHours
                        }
                    },
                    shape = CircleShape,
                    color = if (selected) FastingViolet else FSurfaceWhite,
                    border = BorderStroke(1.2.dp, if (selected) FastingViolet else FCardBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("fasting_plan_${plan.key}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (selected) Color.White else FInkDark
                        )
                    }
                }
            }
        }

        if (draftPlan == FastingPlan.CUSTOM) {
            VCard(containerColor = FastingVioletLight, borderColor = FastingViolet.copy(alpha = 0.25f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.fastingCustomDurationLabel,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FInkDark
                    )
                    Text(
                        text = "$draftDuration ${strings.hoursShortLabel}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FastingViolet
                    )
                }
                Slider(
                    value = draftDuration.toFloat(),
                    onValueChange = { draftDuration = it.roundToInt().coerceIn(10, 23) },
                    valueRange = 10f..23f,
                    steps = 12,
                    colors = SliderDefaults.colors(
                        thumbColor = FastingViolet,
                        activeTrackColor = FastingViolet,
                        inactiveTrackColor = Color.White
                    )
                )
            }
        }

        // Interactive 24-Hour Circular Fasting Dial
        VGradientCard(
            brush = Brush.verticalGradient(
                colors = listOf(Color.White, Color(0xFFF6F3FF))
            ),
            borderColor = FastingViolet.copy(alpha = 0.25f),
            cornerRadius = 28.dp,
            padding = 18.dp
        ) {
            // Day / Night legend row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.DarkMode,
                        contentDescription = null,
                        tint = FastingNightArc,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = strings.fastingNightLabel,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = FastingNightArc
                    )
                }
                Text(
                    text = strings.fastingDragHint,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = FGrayText
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = strings.fastingDayLabel,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFB45309)
                    )
                    Icon(
                        imageVector = Icons.Filled.LightMode,
                        contentDescription = null,
                        tint = FastingDayArc,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .aspectRatio(1f)
                    .pointerInput(Unit) {
                        detectDragGestures { change, _ ->
                            change.consume()
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val dx = change.position.x - cx
                            val dy = change.position.y - cy
                            // Angle where 00:00 is at top (-90°), increasing clockwise to 24h
                            var deg = (atan2(dy, dx) * (180.0 / PI)) + 90.0
                            if (deg < 0) deg += 360.0
                            val hour = ((deg / 360.0) * 24.0).roundToInt() % 24
                            draftLastHour = hour
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 28.dp.toPx()
                    val outerPad = stroke / 2f + 18.dp.toPx()
                    val diameter = size.minDimension - outerPad * 2f
                    val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                    val arcSize = Size(diameter, diameter)
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val r = diameter / 2f

                    // Base 24h day/night subtle background ring
                    // Night: 18:00 -> 06:00 (180° -> 360° in clock angle offset by -90° => 180° -> 0°)
                    drawArc(
                        color = FastingNightArc.copy(alpha = 0.14f),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Butt)
                    )
                    // Day: 06:00 -> 18:00
                    drawArc(
                        color = FastingDayArc.copy(alpha = 0.22f),
                        startAngle = 0f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Butt)
                    )

                    // 24 Hour tick marks around outer edge
                    for (h in 0 until 24) {
                        val angleRad = ((h / 24.0) * 360.0 - 90.0) * (PI / 180.0)
                        val isMajor = h % 6 == 0
                        val innerTick = r - stroke / 2f - if (isMajor) 10.dp.toPx() else 5.dp.toPx()
                        val outerTick = r - stroke / 2f - 1.dp.toPx()
                        drawLine(
                            color = if (isMajor) FInkDark.copy(alpha = 0.65f) else FGrayMuted.copy(alpha = 0.35f),
                            start = Offset(cx + (cos(angleRad) * innerTick).toFloat(), cy + (sin(angleRad) * innerTick).toFloat()),
                            end = Offset(cx + (cos(angleRad) * outerTick).toFloat(), cy + (sin(angleRad) * outerTick).toFloat()),
                            strokeWidth = if (isMajor) 2.2.dp.toPx() else 1.dp.toPx()
                        )
                    }

                    // Active Fasting Window Arc
                    val startAngleDeg = (draftLastHour / 24f) * 360f - 90f
                    val sweepAngleDeg = (draftDuration / 24f) * 360f
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(FastingViolet, FastingVioletDark, Color(0xFFA78BFA), FastingViolet)
                        ),
                        startAngle = startAngleDeg,
                        sweepAngle = sweepAngleDeg,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )

                    // Start handle (Son Yemek) - draggable violet/white circle
                    val startRad = startAngleDeg * (PI / 180.0)
                    val sx = cx + (cos(startRad) * r).toFloat()
                    val sy = cy + (sin(startRad) * r).toFloat()
                    drawCircle(color = Color.White, radius = 15.dp.toPx(), center = Offset(sx, sy))
                    drawCircle(color = FastingViolet, radius = 11.dp.toPx(), center = Offset(sx, sy))

                    // End handle (İlk Yemek) - sun yellow circle
                    val endRad = (startAngleDeg + sweepAngleDeg) * (PI / 180.0)
                    val ex = cx + (cos(endRad) * r).toFloat()
                    val ey = cy + (sin(endRad) * r).toFloat()
                    drawCircle(color = Color.White, radius = 14.dp.toPx(), center = Offset(ex, ey))
                    drawCircle(color = SunYellow, radius = 10.dp.toPx(), center = Offset(ex, ey))
                }

                // Cardinal hour labels (00, 06, 12, 18)
                Box(modifier = Modifier.fillMaxSize()) {
                    Text(
                        text = "00",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FastingNightArc,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 0.dp)
                    )
                    Text(
                        text = "12",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFB45309),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 0.dp)
                    )
                    Text(
                        text = "18",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FGrayText,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 0.dp)
                    )
                    Text(
                        text = "06",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FGrayText,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 0.dp)
                    )
                }

                // Center Display
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (fastingState.isActive) strings.fastingRunningLabel else strings.fastingPlannedLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = FastingViolet
                    )
                    if (fastingState.isActive) {
                        val remH = remainingMillis / 3600_000L
                        val remM = (remainingMillis % 3600_000L) / 60_000L
                        val remS = (remainingMillis % 60_000L) / 1000L
                        Text(
                            text = if (remainingMillis == 0L) "00:00:00"
                            else String.format(Locale.US, "%02d:%02d:%02d", remH, remM, remS),
                            fontSize = 27.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = FInkDark
                        )
                        Text(
                            text = if (remainingMillis == 0L) strings.fastingCompletedText else strings.fastingLeftLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = FGrayText
                        )
                    } else {
                        Text(
                            text = "$draftDuration ${strings.hoursShortLabel}",
                            fontSize = 30.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = FInkDark
                        )
                        Text(
                            text = "${formatHourMinute(draftLastHour, draftLastMinute)}  →  ${formatHourMinute(draftFirstHour, draftLastMinute)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = FastingVioletDark
                        )
                    }
                }
            }
        }

        // Son Yemek & İlk Yemek steppers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TimeStepperCard(
                title = strings.fastingLastMealShort,
                timeText = formatHourMinute(draftLastHour, draftLastMinute),
                accentColor = FastingViolet,
                bgColor = FastingVioletLight,
                onMinus = { draftLastHour = (draftLastHour + 23) % 24 },
                onPlus = { draftLastHour = (draftLastHour + 1) % 24 },
                modifier = Modifier.weight(1f)
            )
            TimeStepperCard(
                title = strings.fastingFirstMealShort,
                timeText = formatHourMinute(draftFirstHour, draftLastMinute),
                accentColor = CoralDark,
                bgColor = SunYellowLight,
                onMinus = {
                    draftPlan = FastingPlan.CUSTOM
                    draftDuration = (draftDuration - 1).coerceIn(10, 23)
                },
                onPlus = {
                    draftPlan = FastingPlan.CUSTOM
                    draftDuration = (draftDuration + 1).coerceIn(10, 23)
                },
                modifier = Modifier.weight(1f)
            )
        }

        // Save + Start/Stop Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    val nextState = fastingState.copy(
                        plan = draftPlan,
                        durationHours = draftDuration,
                        lastMealHour = draftLastHour,
                        lastMealMinute = draftLastMinute
                    )
                    onSaveFasting(nextState)
                    onToast(strings.fastingSavedToast)
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CornflowerBlue,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("fasting_save_btn")
            ) {
                Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.saveBtn, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
            }

            OutlinedButton(
                onClick = {
                    // Save draft before toggling running state
                    val nextState = fastingState.copy(
                        plan = draftPlan,
                        durationHours = draftDuration,
                        lastMealHour = draftLastHour,
                        lastMealMinute = draftLastMinute
                    )
                    onSaveFasting(nextState)
                    onToggleFasting()
                },
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, FastingViolet),
                modifier = Modifier
                    .weight(1.1f)
                    .height(52.dp)
                    .testTag("fasting_start_stop_btn")
            ) {
                Icon(
                    imageVector = if (fastingState.isActive) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = FastingViolet,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = if (fastingState.isActive) strings.fastingStopBtn else strings.fastingStartBtn,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = FastingVioletDark
                )
            }
        }

        MandatoryWarningBox(text = strings.warningBox)
    }
}

@Composable
private fun TimeStepperCard(
    title: String,
    timeText: String,
    accentColor: Color,
    bgColor: Color,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier
) {
    VCard(
        containerColor = bgColor,
        borderColor = accentColor.copy(alpha = 0.3f),
        padding = 12.dp,
        shadowElevation = 2.dp,
        modifier = modifier
    ) {
        Text(
            text = title,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = accentColor
        )
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onMinus) {
                Icon(
                    imageVector = Icons.Filled.Remove,
                    contentDescription = "$title -1",
                    tint = FInkDark,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = timeText,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = FInkDark
            )
            IconButton(onClick = onPlus) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "$title +1",
                    tint = FInkDark,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
