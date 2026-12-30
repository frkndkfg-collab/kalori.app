package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsBike
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Pool
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.SportsMma
import androidx.compose.material.icons.filled.Stairs
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.PlannedWorkoutItem
import com.example.model.SportCategory
import com.example.model.SportDefinition
import com.example.model.UserProfile
import com.example.model.WorkoutBurnCalculator
import com.example.model.WorkoutDifficulty
import com.example.ui.components.VCard
import com.example.ui.theme.CornflowerBlue
import com.example.ui.theme.FGrayMuted
import com.example.ui.theme.FGrayText
import com.example.ui.theme.FInkDark
import com.example.ui.theme.FSurfaceCard
import com.example.ui.theme.FSurfaceWhite
import com.example.ui.theme.WaterAzure
import kotlinx.coroutines.delay
import java.util.Locale

internal fun sportIconFor(sport: SportDefinition): ImageVector = when (sport.id) {
    "brisk_walk" -> Icons.AutoMirrored.Filled.DirectionsWalk
    "light_jog", "treadmill", "sprint" -> Icons.AutoMirrored.Filled.DirectionsRun
    "cycling", "stationary_bike", "elliptical" -> Icons.AutoMirrored.Filled.DirectionsBike
    "swimming" -> Icons.Filled.Pool
    "stair_climb" -> Icons.Filled.Stairs
    "hiking" -> Icons.Filled.Terrain
    "shadow_boxing" -> Icons.Filled.SportsMma
    "stretching", "yoga", "pilates" -> Icons.Filled.SelfImprovement
    else -> Icons.Filled.FitnessCenter
}

@Composable
internal fun SportCatalogSection(
    sports: List<SportDefinition>,
    selectedCategory: SportCategory,
    activeSportId: String?,
    plannedSportIds: Set<String>,
    profile: UserProfile,
    language: AppLanguage,
    onSelectCategory: (SportCategory) -> Unit,
    onSelectSport: (SportDefinition) -> Unit,
    onQuickTogglePlan: (SportDefinition) -> Unit
) {
    val isTr = language == AppLanguage.TR
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isTr) "30 Klasik Spor Modu" else "30 Classic Sports",
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = FInkDark
            )
            Surface(
                shape = CircleShape,
                color = Color(0xFFE3EFE7)
            ) {
                Text(
                    text = "${sports.size}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CornflowerBlue,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }
        }

        // Category Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SportCategory.entries.forEach { category ->
                val selected = category == selectedCategory
                FilterChip(
                    selected = selected,
                    onClick = { onSelectCategory(category) },
                    label = {
                        Text(
                            text = category.label(language),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CornflowerBlue,
                        selectedLabelColor = Color.White,
                        containerColor = FSurfaceWhite,
                        labelColor = FInkDark
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = CornflowerBlue.copy(alpha = 0.35f),
                        selectedBorderColor = CornflowerBlue
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("sport_category_${category.key}")
                )
            }
        }

        // Horizontal 2-row compact scrollable cards so all 30 sports are fast to browse on mobile
        val rows = remember(sports) { sports.chunked(2) }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            rows.forEach { pair ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { sport ->
                        val est = WorkoutBurnCalculator.estimateForSport(sport = sport, profile = profile)
                        val isActive = sport.id == activeSportId
                        val inPlan = plannedSportIds.contains(sport.id)
                        SportCatalogCard(
                            sport = sport,
                            estimatedKcal = est,
                            isActive = isActive,
                            inPlan = inPlan,
                            language = language,
                            onSelect = { onSelectSport(sport) },
                            onTogglePlan = { onQuickTogglePlan(sport) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SportCatalogCard(
    sport: SportDefinition,
    estimatedKcal: Int,
    isActive: Boolean,
    inPlan: Boolean,
    language: AppLanguage,
    onSelect: () -> Unit,
    onTogglePlan: () -> Unit
) {
    val isTr = language == AppLanguage.TR
    val subText = if (sport.category == SportCategory.BODYWEIGHT && sport.defaultSets > 1) {
        if (sport.isTimeHold) {
            "${sport.defaultSets} set ${sport.defaultReps} sn"
        } else {
            "${sport.defaultSets} set ${sport.defaultReps} tekrar"
        }
    } else {
        "${sport.defaultMinutes} dk"
    }

    Surface(
        onClick = onSelect,
        shape = RoundedCornerShape(16.dp),
        color = if (isActive) Color(0xFFE3F1E8) else FSurfaceWhite,
        border = BorderStroke(
            width = if (isActive || inPlan) 1.5.dp else 1.dp,
            color = when {
                isActive -> CornflowerBlue
                inPlan -> WaterAzure
                else -> Color(0xFFD5E0D9)
            }
        ),
        modifier = Modifier
            .width(166.dp)
            .testTag("sport_card_${sport.id}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(if (isActive) CornflowerBlue else Color(0xFFE5EFE8)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = sportIconFor(sport),
                        contentDescription = sport.displayName(language),
                        tint = if (isActive) Color.White else CornflowerBlue,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Surface(
                    onClick = onTogglePlan,
                    shape = CircleShape,
                    color = if (inPlan) CornflowerBlue else FSurfaceCard,
                    modifier = Modifier.testTag("sport_plan_toggle_${sport.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = if (inPlan) Icons.Filled.Check else Icons.Filled.Add,
                            contentDescription = if (inPlan) {
                                if (isTr) "Plandan çıkar" else "Remove from plan"
                            } else {
                                if (isTr) "Plana ekle" else "Add to plan"
                            },
                            tint = if (inPlan) Color.White else CornflowerBlue,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = if (inPlan) (if (isTr) "Planda" else "Added") else (if (isTr) "Plan" else "Plan"),
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (inPlan) Color.White else CornflowerBlue
                        )
                    }
                }
            }
            Text(
                text = sport.displayName(language),
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = FInkDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$subText  MET ${String.format(Locale.US, "%.1f", sport.met)}",
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = FGrayText,
                maxLines = 1
            )
            Text(
                text = "~$estimatedKcal kcal",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = WaterAzure
            )
        }
    }
}

@Composable
internal fun WorkoutPlanAndTimerCard(
    planItems: List<PlannedWorkoutItem>,
    defaultTimerMinutes: Int,
    defaultTargetSets: Int,
    language: AppLanguage,
    onRemovePlanItem: (Long) -> Unit,
    onClearPlan: () -> Unit,
    onSavePlanDone: (Int) -> Unit,
    onToast: (String) -> Unit
) {
    val isTr = language == AppLanguage.TR
    var isCountdownMode by remember { mutableStateOf(true) }
    var targetMinutesText by remember { mutableStateOf(defaultTimerMinutes.coerceAtLeast(1).toString()) }
    var targetSetsText by remember { mutableStateOf(defaultTargetSets.coerceAtLeast(1).toString()) }
    var completedSets by remember { mutableIntStateOf(0) }
    var isRunning by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }

    val planTotalMinutes = remember(planItems) { planItems.sumOf { it.durationMinutes } }
    val planTotalKcal = remember(planItems) { planItems.sumOf { it.estimatedKcal } }
    val planTotalSets = remember(planItems) { planItems.sumOf { it.sets } }

    LaunchedEffect(planTotalMinutes, planTotalSets) {
        if (!isRunning && elapsedSeconds == 0 && planItems.isNotEmpty()) {
            targetMinutesText = planTotalMinutes.coerceAtLeast(1).toString()
            targetSetsText = planTotalSets.coerceAtLeast(1).toString()
        }
    }

    val targetMinutes = targetMinutesText.toIntOrNull()?.coerceIn(1, 300) ?: 15
    val targetSets = targetSetsText.toIntOrNull()?.coerceIn(1, 50) ?: 3
    val targetSeconds = targetMinutes * 60

    LaunchedEffect(isRunning, isCountdownMode, targetSeconds) {
        while (isRunning) {
            delay(1000L)
            elapsedSeconds += 1
            if (isCountdownMode && elapsedSeconds >= targetSeconds) {
                isRunning = false
                onToast(
                    if (isTr) "Süre tamamlandı, kaydı kaydetmek için Yaptım butonuna dokun."
                    else "Timer finished, tap Done to log your workout."
                )
            }
        }
    }

    val displayedSeconds = if (isCountdownMode) {
        (targetSeconds - elapsedSeconds).coerceAtLeast(0)
    } else {
        elapsedSeconds
    }
    val clockText = remember(displayedSeconds) {
        val m = displayedSeconds / 60
        val s = displayedSeconds % 60
        String.format(Locale.US, "%02d:%02d", m, s)
    }

    VCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE3EFE7)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Timer,
                        contentDescription = null,
                        tint = CornflowerBlue,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Column {
                    Text(
                        text = if (isTr) "Antrenman Planı ve Zamanlayıcı" else "Workout Plan & Timer",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FInkDark
                    )
                    Text(
                        text = if (planItems.isEmpty()) {
                            if (isTr) "Yukarıdan spor ekleyebilir veya serbest zamanlayıcı başlatabilirsin."
                            else "Add sports above or start a free timer."
                        } else {
                            if (isTr) "${planItems.size} hareket • $planTotalMinutes dk • ~$planTotalKcal kcal"
                            else "${planItems.size} moves • $planTotalMinutes min • ~$planTotalKcal kcal"
                        },
                        fontSize = 11.sp,
                        color = FGrayText
                    )
                }
            }
            if (planItems.isNotEmpty()) {
                TextButton(
                    onClick = {
                        onClearPlan()
                        completedSets = 0
                        elapsedSeconds = 0
                        isRunning = false
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        text = if (isTr) "Temizle" else "Clear",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = CornflowerBlue
                    )
                }
            }
        }

        if (planItems.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                planItems.forEach { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = FSurfaceCard.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, Color(0xFFD5E0D9))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 10.dp, end = 2.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = FInkDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isTr) {
                                        "${item.sets} set ${item.reps} tekrar • ${item.durationMinutes} dk • ~${item.estimatedKcal} kcal"
                                    } else {
                                        "${item.sets} sets ${item.reps} reps • ${item.durationMinutes} min • ~${item.estimatedKcal} kcal"
                                    },
                                    fontSize = 10.5.sp,
                                    color = FGrayText
                                )
                            }
                            IconButton(
                                onClick = { onRemovePlanItem(item.uid) },
                                modifier = Modifier.testTag("plan_remove_${item.uid}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = if (isTr) "Plandan çıkar" else "Remove item",
                                    tint = FGrayMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Timer mode switch
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                true to (if (isTr) "Geri Sayım" else "Countdown"),
                false to (if (isTr) "Kronometre" else "Stopwatch")
            ).forEach { (countdown, label) ->
                val active = isCountdownMode == countdown
                Surface(
                    onClick = {
                        isCountdownMode = countdown
                        isRunning = false
                        elapsedSeconds = 0
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = if (active) CornflowerBlue else FSurfaceCard,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag(if (countdown) "timer_mode_countdown" else "timer_mode_stopwatch")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (active) Color.White else FInkDark
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = targetMinutesText,
                onValueChange = { targetMinutesText = it.filter(Char::isDigit).take(3) },
                label = { Text(if (isTr) "Hedef süre dk" else "Target min") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("timer_minutes_input")
            )
            OutlinedTextField(
                value = targetSetsText,
                onValueChange = { targetSetsText = it.filter(Char::isDigit).take(2) },
                label = { Text(if (isTr) "Hedef set" else "Target sets") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("timer_sets_input")
            )
        }

        Spacer(Modifier.height(12.dp))

        // Live clock + Set counter
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFFEAF3ED),
            border = BorderStroke(1.dp, CornflowerBlue.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = clockText,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CornflowerBlue,
                    modifier = Modifier.testTag("workout_timer_clock")
                )
                Text(
                    text = if (isTr) "Tamamlanan Set: $completedSets / $targetSets" else "Completed Sets: $completedSets / $targetSets",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = FInkDark,
                    modifier = Modifier.testTag("workout_set_counter")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { isRunning = !isRunning },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CornflowerBlue,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("timer_start_pause_btn")
                    ) {
                        Icon(
                            imageVector = if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (isRunning) (if (isTr) "Duraklat" else "Pause") else (if (isTr) "Başlat" else "Start"),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            if (completedSets < targetSets) {
                                completedSets += 1
                                if (completedSets >= targetSets) {
                                    onToast(if (isTr) "Tüm setler tamamlandı, harikasın." else "All sets completed, great job.")
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, WaterAzure),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("timer_complete_set_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = WaterAzure,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (isTr) "Set Bitti" else "Set Done",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = WaterAzure,
                            maxLines = 1
                        )
                    }
                    IconButton(
                        onClick = {
                            isRunning = false
                            elapsedSeconds = 0
                            completedSets = 0
                        },
                        modifier = Modifier.testTag("timer_reset_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = if (isTr) "Sıfırla" else "Reset",
                            tint = CornflowerBlue
                        )
                    }
                }
            }
        }

        if (planItems.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = {
                    val elapsedMins = if (elapsedSeconds >= 60) (elapsedSeconds / 60).coerceAtLeast(1) else 0
                    onSavePlanDone(elapsedMins)
                    isRunning = false
                    elapsedSeconds = 0
                    completedSets = 0
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = WaterAzure,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("plan_save_done_btn")
            ) {
                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isTr) "Planı Yaptım / Kaydet" else "Complete Plan / Save",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.5.sp
                )
            }
        }
    }
}
