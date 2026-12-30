package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SettingsRepository
import com.example.model.AppLanguage
import com.example.model.DailyGoals
import com.example.model.ProgramDayStatus
import com.example.model.UserProfile
import com.example.ui.components.VCard
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.EmeraldRing
import com.example.ui.theme.FGrayMuted
import com.example.ui.theme.FGrayText
import com.example.ui.theme.FInkDark
import com.example.ui.theme.FSurfaceCard
import com.example.ui.theme.FSurfaceWhite
import com.example.ui.theme.ForestEmerald
import com.example.ui.theme.ForestEmeraldDark
import com.example.ui.theme.LocalFKaloriPalette
import com.example.ui.theme.SageSurface
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

fun buildCurrentMonthProgramDays(
    profile: UserProfile,
    calorieDoneDates: Set<String>,
    workoutDoneDates: Set<String>
): List<ProgramDayStatus> {
    val cal = Calendar.getInstance()
    val todayKey = SettingsRepository.todayDateKey()
    val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    return (1..maxDay).map { dom ->
        val dayCal = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, dom)
        }
        val key = fmt.format(dayCal.time)
        // Map Calendar.MONDAY=2..SUNDAY=1 to ISO 1..7
        val dowIso = when (dayCal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            else -> 7
        }
        ProgramDayStatus(
            dayNumber = dom,
            dateKey = key,
            dayOfMonth = dom,
            isRestDay = profile.restDays.contains(dowIso),
            isToday = key == todayKey,
            isPast = key < todayKey,
            isFuture = key > todayKey,
            calorieDone = calorieDoneDates.contains(key),
            workoutDone = workoutDoneDates.contains(key)
        )
    }
}

/**
 * Compact Program card placed right above Fasting on Dashboard,
 * right below Step Gauge on Fitness, and inside QuickAddSheet.
 */
@Composable
fun ProgramOverviewCard(
    profile: UserProfile,
    goals: DailyGoals,
    calorieDoneDates: Set<String>,
    workoutDoneDates: Set<String>,
    language: AppLanguage,
    showStartWorkoutBtn: Boolean = false,
    onOpenProgram: () -> Unit,
    onStartWorkout: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val palette = LocalFKaloriPalette.current
    val isTr = language == AppLanguage.TR
    var showSportMode by remember { mutableStateOf(showStartWorkoutBtn) }
    val todayKey = remember { SettingsRepository.todayDateKey() }
    val days = remember(profile, calorieDoneDates, workoutDoneDates) {
        buildCurrentMonthProgramDays(profile, calorieDoneDates, workoutDoneDates)
    }
    val completedCount = remember(days, showSportMode) {
        days.count { if (showSportMode) it.workoutDone else it.calorieDone }
    }
    val activeDaysCount = remember(days) { days.count { !it.isRestDay }.coerceAtLeast(1) }
    val progressRatio = (completedCount.toFloat() / activeDaysCount.toFloat()).coerceIn(0f, 1f)
    val todayStatus = days.firstOrNull { it.isToday }
    val todayDone = if (showSportMode) (todayStatus?.workoutDone == true) else (todayStatus?.calorieDone == true)

    // Compact 7-day rolling window around today
    val weekWindow = remember(days) {
        val idx = days.indexOfFirst { it.isToday }.coerceAtLeast(0)
        val start = (idx - 3).coerceIn(0, (days.size - 7).coerceAtLeast(0))
        days.subList(start, (start + 7).coerceAtMost(days.size))
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenProgram)
            .testTag("program_overview_card")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(palette.accentContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (isTr) "Programım (${profile.programTotalDays} gün)" else "My Program (${profile.programTotalDays} days)",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.ink
                        )
                        Text(
                            text = "${profile.weightKg.toInt()} kg den ${profile.targetWeightKg.toInt()} kg  •  %${(progressRatio * 100).toInt()}",
                            fontSize = 11.sp,
                            color = palette.textSecondary
                        )
                    }
                }

                // Single-tap Kalori / Spor toggle
                Surface(
                    shape = CircleShape,
                    color = palette.surfaceCard,
                    border = BorderStroke(1.dp, palette.border)
                ) {
                    Row(modifier = Modifier.padding(2.dp)) {
                        listOf(
                            false to (if (isTr) "Kalori" else "Cal"),
                            true to (if (isTr) "Spor" else "Sport")
                        ).forEach { (isSport, label) ->
                            val selected = showSportMode == isSport
                            Surface(
                                onClick = { showSportMode = isSport },
                                shape = CircleShape,
                                color = if (selected) palette.accent else Color.Transparent,
                                modifier = Modifier.testTag(if (isSport) "program_tab_sport" else "program_tab_calorie")
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else palette.textSecondary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 7-day preview with black-and-white check / X / blank marks
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                weekWindow.forEach { day ->
                    val done = if (showSportMode) day.workoutDone else day.calorieDone
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (day.isToday) palette.accentContainer else palette.surfaceCard.copy(alpha = 0.7f))
                            .border(
                                width = if (day.isToday) 1.5.dp else 0.8.dp,
                                color = if (day.isToday) palette.accent else palette.border,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "${day.dayOfMonth}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.ink
                        )
                        BlackWhiteMarkBadge(
                            done = done,
                            isPast = day.isPast,
                            isRest = day.isRestDay
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (todayDone) palette.accent else palette.surfaceCard,
                    border = BorderStroke(1.dp, if (todayDone) palette.accent else palette.border),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("program_today_status_badge")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    ) {
                        Icon(
                            imageVector = if (todayDone) Icons.Filled.Check else if (showSportMode) Icons.Filled.FitnessCenter else Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = if (todayDone) Color.White else palette.accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (todayDone) {
                                if (isTr) "Bugün Otomatik Tamamlandı" else "Completed Automatically"
                            } else {
                                if (showSportMode) (if (isTr) "Spor yapınca otomatik tiklenir" else "Auto-checks after workout")
                                else (if (isTr) "Hedef dolunca otomatik tiklenir" else "Auto-checks when goal met")
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (todayDone) Color.White else palette.textSecondary,
                            maxLines = 1
                        )
                    }
                }
                if (showStartWorkoutBtn) {
                    Button(
                        onClick = onStartWorkout,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("program_start_home_workout_btn")
                    ) {
                        Text(if (isTr) "Başlat" else "Start", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun BlackWhiteMarkBadge(done: Boolean, isPast: Boolean, isRest: Boolean) {
    val palette = LocalFKaloriPalette.current
    val bg = when {
        done -> Color(0xFF141816)
        isPast && !isRest -> Color(0xFFFFFFFF)
        else -> Color.Transparent
    }
    val border = when {
        done -> Color(0xFF141816)
        isPast && !isRest -> Color(0xFF141816)
        isRest -> palette.textMuted.copy(alpha = 0.45f)
        else -> palette.border
    }
    Box(
        modifier = Modifier
            .size(18.dp)
            .clip(CircleShape)
            .background(bg)
            .border(1.2.dp, border, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        when {
            done -> Icon(Icons.Filled.Check, contentDescription = "Tamam", tint = Color.White, modifier = Modifier.size(12.dp))
            isPast && !isRest -> Icon(Icons.Filled.Close, contentDescription = "Yapılmadı", tint = Color(0xFF141816), modifier = Modifier.size(11.dp))
            isRest -> Text("D", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = palette.textMuted)
        }
    }
}

@Composable
fun ProgramScreen(
    profile: UserProfile,
    goals: DailyGoals,
    calorieDoneDates: Set<String>,
    workoutDoneDates: Set<String>,
    language: AppLanguage,
    onOpenFitness: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFKaloriPalette.current
    val isTr = language == AppLanguage.TR
    var showSportMode by remember { mutableStateOf(false) }

    val days = remember(profile, calorieDoneDates, workoutDoneDates) {
        buildCurrentMonthProgramDays(profile, calorieDoneDates, workoutDoneDates)
    }
    val completed = remember(days, showSportMode) {
        days.count { if (showSportMode) it.workoutDone else it.calorieDone }
    }
    val targetDays = remember(days) { days.count { !it.isRestDay }.coerceAtLeast(1) }
    val ratio = (completed.toFloat() / targetDays.toFloat()).coerceIn(0f, 1f)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            VCard {
                Text(
                    text = if (isTr) "Kişisel ${profile.programTotalDays} Günlük Program" else "Personal ${profile.programTotalDays} Day Program",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.ink
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${profile.weightKg.toInt()} kg den ${profile.targetWeightKg.toInt()} kg  •  ${goals.calorieGoal} kcal  •  P ${goals.proteinGoalG}g  •  Su ${goals.waterGoalMl} ml",
                    fontSize = 12.sp,
                    color = palette.textSecondary
                )
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { ratio },
                    color = palette.accent,
                    trackColor = palette.surfaceCard,
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(CircleShape)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (isTr) "Bu ay tamamlanan: $completed / $targetDays aktif gün (%${(ratio * 100).toInt()})"
                    else "Completed this month: $completed / $targetDays active days (${(ratio * 100).toInt()}%)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.accent
                )
            }
        }

        // Single-tap Kalori / Spor Switcher
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    false to (if (isTr) "Kalori Takibi" else "Calorie Track"),
                    true to (if (isTr) "Spor Takibi" else "Workout Track")
                ).forEach { (isSport, label) ->
                    val selected = showSportMode == isSport
                    Surface(
                        onClick = { showSportMode = isSport },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) palette.accent else palette.surface,
                        border = BorderStroke(1.dp, if (selected) palette.accent else palette.border),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag(if (isSport) "program_full_tab_sport" else "program_full_tab_calorie")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (selected) Color.White else palette.ink
                            )
                        }
                    }
                }
            }
        }

        // Month Calendar Matrix
        item {
            VCard {
                Text(
                    text = if (isTr) "Ayın Günleri Matrisi" else "Monthly Progress Matrix",
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.ink
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (isTr) {
                        "Siyah tik: otomatik tamamlandı  •  Çarpı: geçmiş gün kilitli  •  D: dinlenme günü\nManuel işaretleme kapalıdır."
                    } else {
                        "Check: auto-completed  •  X: locked past day  •  D: rest day\nManual toggling is disabled."
                    },
                    fontSize = 11.sp,
                    color = palette.textMuted
                )
                Spacer(Modifier.height(12.dp))
                val rows = remember(days) { days.chunked(7) }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            week.forEach { day ->
                                val done = if (showSportMode) day.workoutDone else day.calorieDone
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (day.isToday) palette.accentContainer else palette.surfaceCard,
                                    border = BorderStroke(
                                        width = if (day.isToday) 1.5.dp else 1.dp,
                                        color = if (day.isToday) palette.accent else palette.border
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(54.dp)
                                        .testTag("program_day_${day.dayOfMonth}")
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = "${day.dayOfMonth}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = palette.ink
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        BlackWhiteMarkBadge(
                                            done = done,
                                            isPast = day.isPast,
                                            isRest = day.isRestDay
                                        )
                                    }
                                }
                            }
                            repeat(7 - week.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = onOpenFitness,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("program_go_fitness_btn")
            ) {
                Icon(Icons.Filled.FitnessCenter, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isTr) "Bugünün Ev Sporuna Geç" else "Start Today's Home Workout",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}
