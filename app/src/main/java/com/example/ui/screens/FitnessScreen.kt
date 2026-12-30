package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.GeminiApiService
import com.example.data.WorkoutEntity
import com.example.model.AppLanguage
import com.example.model.CustomExercise
import com.example.model.DailyGoals
import com.example.model.DailyWorkoutScheduler
import com.example.model.HomeExercise
import com.example.model.HomeExerciseLibrary
import com.example.model.ScheduledWorkoutSession
import com.example.model.StepBurnSummary
import com.example.model.StepSensorStatus
import com.example.model.UserProfile
import com.example.R
import com.example.ui.components.CoachTourAnchorBox
import com.example.ui.components.CoachTourStep
import com.example.ui.components.CompactGoalChartCard
import com.example.ui.components.MandatoryWarningBox
import com.example.ui.components.ScreenMediaBannerCard
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.ForestEmerald
import com.example.ui.theme.LocalFKaloriPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private enum class HomeExerciseFilter(val tr: String, val en: String) {
    ALL("Tümü", "All"),
    RECOMMENDED("Sana Özel", "For You"),
    STRENGTH("Güç", "Strength"),
    CARDIO("Kardiyo", "Cardio"),
    CUSTOM("Özel", "Custom")
}

@Composable
fun FitnessScreen(
    todayWorkouts: List<WorkoutEntity>,
    stepSummary: StepBurnSummary,
    goals: DailyGoals,
    stepSensorStatus: StepSensorStatus,
    stepSensorEnabled: Boolean,
    addStepsToBurnedCalories: Boolean,
    userProfile: UserProfile,
    customExercises: List<CustomExercise>,
    programCalorieDoneDates: Set<String>,
    programWorkoutDoneDates: Set<String>,
    language: AppLanguage,
    strings: AppStrings,
    onOpenProgram: () -> Unit,
    onPlayerVisibilityChange: (Boolean) -> Unit = {},
    onStepSensorToggle: (Boolean) -> Unit,
    onAddManualSteps: (Int) -> Unit,
    onSetCustomSteps: (Int) -> Unit,
    onResetSteps: () -> Unit,
    onSaveStepGoal: (Int) -> Unit,
    onAddWorkout: (String, Int, Int) -> Unit,
    onAddCustomExercise: (CustomExercise) -> Unit,
    onDeleteCustomExercise: (Long) -> Unit,
    exerciseImageSlots: Map<String, String> = emptyMap(),
    onSetExerciseImageSlot: (String, String?) -> Unit = { _, _ -> },
    onDeleteWorkout: (Long) -> Unit,
    onToast: (String) -> Unit,
    activeTourStep: CoachTourStep? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalFKaloriPalette.current
    val stepGoal = goals.stepGoal
    val totalMinutes = remember(todayWorkouts) { todayWorkouts.sumOf { it.durationMinutes } }
    val isTr = language == AppLanguage.TR
    val context = LocalContext.current
    val safeToast: (String) -> Unit = { msg -> onToast(GeminiApiService.cleanForTts(msg)) }

    val activityPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onStepSensorToggle(true)
            safeToast(if (isTr) "Adım sensörü açıldı." else "Step sensor enabled.")
        } else {
            onStepSensorToggle(false)
            safeToast(
                if (isTr) "İzin verilmedi, manuel modda devam ediliyor."
                else "Permission denied, continuing in manual mode."
            )
        }
    }

    val combinedExercises = remember(customExercises, userProfile) {
        val base = HomeExerciseLibrary.ALL_HOME_EXERCISES + customExercises.map { it.toHomeExercise() }
        HomeExerciseLibrary.recommendOrder(userProfile, base)
    }
    var selectedFilter by remember { mutableStateOf(HomeExerciseFilter.ALL) }
    val visibleExercises = remember(combinedExercises, selectedFilter) {
        when (selectedFilter) {
            HomeExerciseFilter.ALL -> combinedExercises
            HomeExerciseFilter.RECOMMENDED -> combinedExercises.take(10)
            HomeExerciseFilter.STRENGTH -> combinedExercises.filter { it.isHard || it.id in setOf("plank", "glute_bridge", "pilates") }
            HomeExerciseFilter.CARDIO -> combinedExercises.filter { it.kcalPerMinBase >= 6.5f || it.id in setOf("jumping_jack", "mountain_climber") }
            HomeExerciseFilter.CUSTOM -> combinedExercises.filter { it.isCustom }
        }
    }

    var sessionTargetMinutes by remember(userProfile.dailyWorkoutMinutes) {
        val preferred = userProfile.dailyWorkoutMinutes
        val snapped = when {
            preferred <= 14 -> 10
            preferred <= 24 -> 20
            else -> 30
        }
        mutableStateOf(snapped)
    }
    val scheduledSession = remember(sessionTargetMinutes, userProfile, combinedExercises) {
        DailyWorkoutScheduler.buildSession(
            targetMinutes = sessionTargetMinutes,
            profile = userProfile,
            library = combinedExercises
        )
    }

    var activePlayerExercise by remember { mutableStateOf<HomeExercise?>(null) }
    var showAddCustomDialog by remember { mutableStateOf(false) }
    var showStepGoalDialog by remember { mutableStateOf(false) }
    var showCustomStepsDialog by remember { mutableStateOf(false) }

    LaunchedEffect(activePlayerExercise) {
        onPlayerVisibilityChange(activePlayerExercise != null)
    }
    DisposableEffect(Unit) {
        onDispose { onPlayerVisibilityChange(false) }
    }
    BackHandler(enabled = activePlayerExercise != null) {
        activePlayerExercise = null
    }

    val listState = rememberLazyListState()
    LaunchedEffect(activeTourStep) {
        if (activeTourStep == CoachTourStep.FITNESS_3D) {
            listState.animateScrollToItem(6)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 136.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Text(
                        text = strings.fitnessTitle,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.ink
                    )
                    Text(
                        text = if (isTr) {
                            "Esnek ev spor kütüphanesi, hibrit adım sayar ve program takibi."
                        } else {
                            "Flexible home exercise library, hybrid steps, and program tracking."
                        },
                        fontSize = 12.sp,
                        color = palette.textSecondary
                    )
                }
            }

            // 0b. Sport Visual Banner & Daily Movement Chart
            item {
                val stepRatio = if (stepGoal > 0) (stepSummary.totalSteps.toFloat() / stepGoal.toFloat()).coerceIn(0f, 1f) else 0f
                val targetMin = userProfile.dailyWorkoutMinutes.coerceAtLeast(10)
                val minRatio = (totalMinutes.toFloat() / targetMin.toFloat()).coerceIn(0f, 1f)
                val burnTarget = 350f
                val burnRatio = (stepSummary.effectiveBurnedKcal.toFloat() / burnTarget).coerceIn(0f, 1f)
                val sessionsRatio = (todayWorkouts.size / 3f).coerceIn(0f, 1f)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ScreenMediaBannerCard(
                        mediaSlot = "screen_fitness_sport",
                        drawableRes = R.drawable.img_mannequin_squat_3d_1798474478152,
                        title = if (isTr) "3B Antrenman & Hareket" else "3D Workout & Movement",
                        subtitle = if (isTr) {
                            "${totalMinutes} dk aktif • ${todayWorkouts.size} kayıt • ${stepSummary.effectiveBurnedKcal} kcal"
                        } else {
                            "${totalMinutes} min active • ${todayWorkouts.size} logs • ${stepSummary.effectiveBurnedKcal} kcal"
                        },
                        metricLabel = "${stepSummary.totalSteps} / $stepGoal",
                        progressRatio = ((stepRatio + minRatio) / 2f).coerceIn(0f, 1f)
                    )
                    CompactGoalChartCard(
                        title = if (isTr) "Günlük Spor Dengesi" else "Daily Activity Balance",
                        subtitle = if (isTr) "Hedef $targetMin dk" else "Target $targetMin min",
                        bars = listOf(
                            (if (isTr) "Adım" else "Steps") to stepRatio,
                            (if (isTr) "Süre" else "Time") to minRatio,
                            (if (isTr) "Yakım" else "Burn") to burnRatio,
                            (if (isTr) "Oturum" else "Sets") to sessionsRatio
                        )
                    )
                }
            }

            // 1. Semicircular Step Gauge Card
            item {
                StepArcHeroCard(
                    totalSteps = stepSummary.totalSteps,
                    stepGoal = stepGoal,
                    estimatedStepKcal = stepSummary.rawStepKcal,
                    status = stepSensorStatus,
                    stepSensorEnabled = stepSensorEnabled,
                    isTr = isTr,
                    onToggleSensor = { nextEnabled ->
                        if (!nextEnabled) {
                            onStepSensorToggle(false)
                            safeToast(if (isTr) "Manuel moda geçildi." else "Switched to manual mode.")
                        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.ACTIVITY_RECOGNITION
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                onStepSensorToggle(true)
                                safeToast(if (isTr) "Adım sensörü açıldı." else "Step sensor enabled.")
                            } else {
                                activityPermissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                            }
                        } else {
                            onStepSensorToggle(true)
                            safeToast(if (isTr) "Adım sensörü açıldı." else "Step sensor enabled.")
                        }
                    },
                    onEditGoal = { showStepGoalDialog = true },
                    onAddSteps = { delta ->
                        onAddManualSteps(delta)
                        safeToast(if (isTr) "$delta adım eklendi." else "$delta steps added.")
                    },
                    onOpenCustomSteps = { showCustomStepsDialog = true }
                )
            }

            // 2. Program Overview Card (placed immediately below Step Gauge)
            item {
                ProgramOverviewCard(
                    profile = userProfile,
                    goals = goals,
                    calorieDoneDates = programCalorieDoneDates,
                    workoutDoneDates = programWorkoutDoneDates,
                    language = language,
                    showStartWorkoutBtn = true,
                    onOpenProgram = onOpenProgram,
                    onStartWorkout = {
                        activePlayerExercise = scheduledSession.items.firstOrNull()?.exercise
                            ?: combinedExercises.firstOrNull()
                    }
                )
            }

            // 2b. Diverse & Duration-Scaled Daily Session Card (10 / 20 / 30 min)
            item {
                BalancedDailySessionCard(
                    session = scheduledSession,
                    selectedMinutes = sessionTargetMinutes,
                    language = language,
                    onSelectMinutes = { sessionTargetMinutes = it },
                    onStartSession = {
                        activePlayerExercise = scheduledSession.items.firstOrNull()?.exercise
                            ?: combinedExercises.firstOrNull()
                    },
                    onStartExercise = { activePlayerExercise = it }
                )
            }

            // 3. Total Burned Card (synced with Dashboard & double-count protection)
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = palette.accentContainer,
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.28f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.fitnessTodayBurnedLabel,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.accent
                                )
                                Text(
                                    text = "${stepSummary.effectiveBurnedKcal} kcal",
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = palette.ink,
                                    modifier = Modifier.testTag("fitness_effective_burned_kcal")
                                )
                                Text(
                                    text = if (isTr) {
                                        "Spor: ${stepSummary.workoutsBurnedKcal} kcal • Adım katkısı: ${stepSummary.extraStepKcal} kcal"
                                    } else {
                                        "Workouts: ${stepSummary.workoutsBurnedKcal} kcal • Steps added: ${stepSummary.extraStepKcal} kcal"
                                    },
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.textSecondary
                                )
                                Text(
                                    text = "$totalMinutes ${strings.minutesShortLabel} • ${todayWorkouts.size} ${strings.fitnessActivityCountLabel}",
                                    fontSize = 11.sp,
                                    color = palette.textMuted
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(palette.accent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        if (addStepsToBurnedCalories && stepSummary.deductedOverlapKcal > 0) {
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = palette.surface.copy(alpha = 0.9f),
                                border = BorderStroke(1.dp, palette.border)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Info,
                                        contentDescription = null,
                                        tint = palette.accent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (isTr) {
                                            "Çifte sayım koruması: Yürüyüş ve koşu ile çakışan ${stepSummary.deductedOverlapKcal} kcal düşüldü."
                                        } else {
                                            "Double-count guard: ${stepSummary.deductedOverlapKcal} kcal overlapping walk/run calories deducted."
                                        },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.ink
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Flexible Home Sports Library Header + Add Custom Exercise
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CoachTourAnchorBox(step = CoachTourStep.FITNESS_3D) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isTr) "Esnek Ev Spor Kütüphanesi" else "Home Exercise Library",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.ink
                            )
                            Text(
                                text = if (isTr) {
                                    "İstediğin hareketi seç, set ve süreni kendin belirle."
                                } else {
                                    "Pick any movement and set your own sets and duration."
                                },
                                fontSize = 11.5.sp,
                                color = palette.textSecondary
                            )
                        }
                        Surface(
                            onClick = { showAddCustomDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            color = palette.accent,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("fitness_add_custom_exercise_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = if (isTr) "Özel hareket ekle" else "Add custom exercise",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (isTr) "Özel Ekle" else "Add Custom",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HomeExerciseFilter.entries.forEach { filter ->
                            val selected = selectedFilter == filter
                            Surface(
                                onClick = { selectedFilter = filter },
                                shape = CircleShape,
                                color = if (selected) palette.accent else palette.surfaceCard,
                                border = BorderStroke(1.dp, if (selected) palette.accent else palette.border),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("exercise_filter_${filter.name.lowercase()}")
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isTr) filter.tr else filter.en,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Color.White else palette.ink
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Exercise Cards (launches full-screen gender-matched modest player)
            if (visibleExercises.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isTr) {
                                "Henüz özel hareket eklemedin. Sağ üstteki Özel Ekle butonunu kullanabilirsin."
                            } else {
                                "No custom exercises yet. Tap Add Custom above to create one."
                            },
                            fontSize = 12.5.sp,
                            color = palette.textSecondary,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            } else {
                items(visibleExercises, key = { it.id }) { exercise ->
                    val estMinKcal = HomeExerciseLibrary.calculateBurnForElapsed(
                        exercise = exercise,
                        activeSeconds = 60,
                        profile = userProfile
                    )
                    HomeExerciseRowCard(
                        exercise = exercise,
                        kcalPerMin = estMinKcal,
                        language = language,
                        onStart = { activePlayerExercise = exercise },
                        onDeleteCustom = if (exercise.isCustom) {
                            {
                                val rawId = exercise.id.removePrefix("custom_").toLongOrNull()
                                if (rawId != null) onDeleteCustomExercise(rawId)
                            }
                        } else null
                    )
                }
            }

            // 5. Logged Workouts List
            item {
                Text(
                    text = strings.fitnessTodayListTitle,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.ink
                )
            }

            if (todayWorkouts.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(palette.accentContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.DirectionsRun,
                                    contentDescription = null,
                                    tint = palette.accent
                                )
                            }
                            Text(
                                text = strings.fitnessEmptyList,
                                fontSize = 12.5.sp,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
            } else {
                items(todayWorkouts, key = { it.id }) { workout ->
                    val timeStr = remember(workout.timestamp) {
                        SimpleDateFormat("HH:mm", Locale.US).format(Date(workout.timestamp))
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(palette.accentContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.FitnessCenter,
                                        contentDescription = null,
                                        tint = palette.accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = workout.name,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = palette.ink
                                    )
                                    Text(
                                        text = "${workout.durationMinutes} ${strings.minutesShortLabel} • $timeStr",
                                        fontSize = 11.5.sp,
                                        color = palette.textSecondary
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "-${workout.burnedKcal} kcal",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = palette.accent
                                )
                                IconButton(
                                    onClick = { onDeleteWorkout(workout.id) },
                                    modifier = Modifier.testTag("workout_delete_${workout.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = strings.deleteBtnLabel,
                                        tint = palette.textMuted,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { MandatoryWarningBox(text = strings.warningBox) }
        }

        // Full-Screen Modest Gender-Matched Exercise Player Overlay
        activePlayerExercise?.let { currentEx ->
            val sessionIdx = scheduledSession.items.indexOfFirst { it.exercise.id == currentEx.id }
            val nextEx = when {
                sessionIdx >= 0 && sessionIdx + 1 < scheduledSession.items.size -> {
                    scheduledSession.items[sessionIdx + 1].exercise
                }
                else -> {
                    val currentIdx = combinedExercises.indexOfFirst { it.id == currentEx.id }
                    combinedExercises
                        .drop((currentIdx + 1).coerceAtLeast(0))
                        .firstOrNull { it.id != currentEx.id && it.poseType != currentEx.poseType }
                        ?: combinedExercises.firstOrNull { it.id != currentEx.id }
                }
            }
            ExercisePlayerOverlay(
                exercise = currentEx,
                nextExercise = nextEx,
                profile = userProfile,
                language = language,
                referenceImageUri = exerciseImageSlots[currentEx.id],
                onSetReferenceImage = { uri -> onSetExerciseImageSlot(currentEx.id, uri) },
                onFinishWorkout = { name, setsDone, activeSeconds, burnedKcal ->
                    val mins = (activeSeconds / 60f).roundToInt().coerceAtLeast(1)
                    val logName = if (isTr) {
                        "$name $setsDone set"
                    } else {
                        "$name $setsDone sets"
                    }
                    onAddWorkout(logName, mins, burnedKcal)
                    activePlayerExercise = null
                    safeToast(
                        if (isTr) "$name kaydedildi. $burnedKcal kcal yakılanlara eklendi."
                        else "$name saved. $burnedKcal kcal added to burned."
                    )
                },
                onDismiss = { activePlayerExercise = null },
                onToast = safeToast
            )
        }
    }

    if (showAddCustomDialog) {
        AddCustomExerciseDialog(
            isTr = isTr,
            onDismiss = { showAddCustomDialog = false },
            onSave = { custom ->
                onAddCustomExercise(custom)
                showAddCustomDialog = false
            }
        )
    }

    if (showStepGoalDialog) {
        var goalText by remember { mutableStateOf(stepGoal.toString()) }
        AlertDialog(
            onDismissRequest = { showStepGoalDialog = false },
            containerColor = palette.surface,
            title = {
                Text(
                    text = if (isTr) "Günlük Adım Hedefi" else "Daily Step Goal",
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.ink
                )
            },
            text = {
                OutlinedTextField(
                    value = goalText,
                    onValueChange = { goalText = it.filter(Char::isDigit).take(6) },
                    label = { Text(if (isTr) "Hedef adım sayısı" else "Target steps") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.testTag("step_goal_dialog_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = goalText.toIntOrNull()?.coerceIn(500, 100000) ?: 8000
                        onSaveStepGoal(parsed)
                        safeToast(if (isTr) "Adım hedefi $parsed olarak güncellendi." else "Step goal updated to $parsed.")
                        showStepGoalDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color.White)
                ) {
                    Text(strings.saveBtn, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showStepGoalDialog = false }) {
                    Text(strings.shoppingCancel)
                }
            }
        )
    }

    if (showCustomStepsDialog) {
        var inputText by remember { mutableStateOf(stepSummary.totalSteps.toString()) }
        AlertDialog(
            onDismissRequest = { showCustomStepsDialog = false },
            containerColor = palette.surface,
            title = {
                Text(
                    text = if (isTr) "Özel Adım Girişi" else "Custom Steps",
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.ink
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isTr) {
                            "Bugünkü toplam adım sayısını doğrudan belirleyebilir veya sıfırlayabilirsiniz."
                        } else {
                            "Set today's total step count directly or reset to zero."
                        },
                        fontSize = 12.sp,
                        color = palette.textSecondary
                    )
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it.filter(Char::isDigit).take(6) },
                        label = { Text(if (isTr) "Toplam adım" else "Total steps") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.testTag("custom_steps_dialog_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = inputText.toIntOrNull()?.coerceIn(0, 200000) ?: stepSummary.totalSteps
                        onSetCustomSteps(parsed)
                        safeToast(if (isTr) "Günlük adım $parsed olarak güncellendi." else "Daily steps set to $parsed.")
                        showCustomStepsDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color.White)
                ) {
                    Text(strings.saveBtn, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                Row {
                    TextButton(
                        onClick = {
                            onResetSteps()
                            safeToast(if (isTr) "Bugünkü adımlar sıfırlandı." else "Today's steps reset.")
                            showCustomStepsDialog = false
                        }
                    ) {
                        Text(if (isTr) "Sıfırla" else "Reset", color = palette.accent)
                    }
                    TextButton(onClick = { showCustomStepsDialog = false }) {
                        Text(strings.shoppingCancel)
                    }
                }
            }
        )
    }
}

@Composable
private fun HomeExerciseRowCard(
    exercise: HomeExercise,
    kcalPerMin: Int,
    language: AppLanguage,
    onStart: () -> Unit,
    onDeleteCustom: (() -> Unit)?
) {
    val palette = LocalFKaloriPalette.current
    val isTr = language == AppLanguage.TR
    Surface(
        onClick = onStart,
        shape = RoundedCornerShape(20.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, if (exercise.isCustom) palette.accent.copy(alpha = 0.4f) else palette.border),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("exercise_card_${exercise.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.accentContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.FitnessCenter,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = exercise.displayName(language),
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (exercise.isHard) {
                        Surface(shape = CircleShape, color = palette.surfaceCard) {
                            Text(
                                text = if (isTr) "Yoğun" else "Hard",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textSecondary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "${exercise.muscleGroup(language)} • ~$kcalPerMin kcal/dk • ${if (isTr) "Mola" else "Rest"} ${exercise.defaultRestSeconds}s",
                    fontSize = 11.sp,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (onDeleteCustom != null) {
                IconButton(onClick = onDeleteCustom) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = if (isTr) "Özel hareketi sil" else "Delete custom exercise",
                        tint = palette.textMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(palette.accent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = if (isTr) "Başlat" else "Start",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun AddCustomExerciseDialog(
    isTr: Boolean,
    onDismiss: () -> Unit,
    onSave: (CustomExercise) -> Unit
) {
    val palette = LocalFKaloriPalette.current
    var name by remember { mutableStateOf("") }
    var kcalText by remember { mutableStateOf("6") }
    var note by remember { mutableStateOf("") }
    var isHard by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        title = {
            Text(
                text = if (isTr) "Özel Hareket Ekle" else "Add Custom Exercise",
                fontWeight = FontWeight.ExtraBold,
                color = palette.ink
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(40) },
                    label = { Text(if (isTr) "Hareket adı" else "Exercise name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_exercise_name_input")
                )
                OutlinedTextField(
                    value = kcalText,
                    onValueChange = { kcalText = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' }.take(4) },
                    label = { Text(if (isTr) "Tahmini yakım (kcal/dk)" else "Est. burn (kcal/min)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_exercise_kcal_input")
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(120) },
                    label = { Text(if (isTr) "Kısa not (opsiyonel)" else "Short note (optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isHard = !isHard }
                ) {
                    Checkbox(
                        checked = isHard,
                        onCheckedChange = { isHard = it },
                        colors = CheckboxDefaults.colors(checkedColor = palette.accent)
                    )
                    Text(
                        text = if (isTr) "Zor hareket (30 sn mola, +25 sn uzatma)" else "Hard exercise (30s rest, +25s extend)",
                        fontSize = 12.sp,
                        color = palette.ink
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val clean = name.trim()
                    if (clean.isEmpty()) return@Button
                    val kcal = kcalText.replace(",", ".").toFloatOrNull()?.coerceIn(1.5f, 20f) ?: 6f
                    onSave(
                        CustomExercise(
                            id = System.currentTimeMillis(),
                            name = clean,
                            kcalPerMin = kcal,
                            note = note.trim(),
                            isHard = isHard
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color.White),
                modifier = Modifier.testTag("custom_exercise_save_btn")
            ) {
                Text(if (isTr) "Kaydet" else "Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isTr) "Vazgeç" else "Cancel", color = palette.textSecondary)
            }
        }
    )
}

@Composable
private fun StepArcHeroCard(
    totalSteps: Int,
    stepGoal: Int,
    estimatedStepKcal: Int,
    status: StepSensorStatus,
    stepSensorEnabled: Boolean,
    isTr: Boolean,
    onToggleSensor: (Boolean) -> Unit,
    onEditGoal: () -> Unit,
    onAddSteps: (Int) -> Unit,
    onOpenCustomSteps: () -> Unit
) {
    val palette = LocalFKaloriPalette.current
    val safeGoal = stepGoal.coerceAtLeast(1)
    val remainingSteps = (safeGoal - totalSteps).coerceAtLeast(0)
    val goalReached = totalSteps >= safeGoal
    val rawRatio = (totalSteps.toFloat() / safeGoal.toFloat()).coerceIn(0f, 1f)
    val totalArcSweep = 220f
    val animatedSweep by animateFloatAsState(
        targetValue = rawRatio * totalArcSweep,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "stepArcSweep"
    )

    val statusText = when (status) {
        StepSensorStatus.ACTIVE -> if (isTr) "Sensör aktif" else "Sensor active"
        StepSensorStatus.MANUAL -> if (isTr) "Manuel mod" else "Manual mode"
        StepSensorStatus.PERMISSION_DENIED -> if (isTr) "İzin verilmedi • Manuel mod" else "Permission denied • Manual mode"
        StepSensorStatus.UNAVAILABLE -> if (isTr) "Sensör desteklenmiyor • Manuel mod" else "Sensor unavailable • Manual mode"
        StepSensorStatus.ERROR -> if (isTr) "Sensör hatası • Manuel mod" else "Sensor error • Manual mode"
    }
    val sensorActive = status == StepSensorStatus.ACTIVE

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(178.dp)
                    .clickable(onClick = onEditGoal)
                    .testTag("step_arc_hero_card"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .size(204.dp)
                        .align(Alignment.Center)
                ) {
                    val strokeWidth = 13.dp.toPx()
                    val diameter = size.minDimension - strokeWidth
                    val left = (size.width - diameter) / 2f
                    val top = (size.height - diameter) / 2f
                    val arcSize = Size(diameter, diameter)

                    drawArc(
                        color = palette.border,
                        startAngle = 160f,
                        sweepAngle = totalArcSweep,
                        useCenter = false,
                        topLeft = Offset(left, top),
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    val sweepToDraw = if (totalSteps == 0) 0f else animatedSweep.coerceAtLeast(8f)
                    if (sweepToDraw > 0f) {
                        drawArc(
                            brush = Brush.linearGradient(listOf(ForestEmerald, EmeraldMint)),
                            startAngle = 160f,
                            sweepAngle = sweepToDraw,
                            useCenter = false,
                            topLeft = Offset(left, top),
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "$safeGoal",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.ink
                            )
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = if (isTr) "Adım hedefini düzenle" else "Edit step goal",
                                tint = palette.accent,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Text(
                            text = if (isTr) "Hedef" else "Goal",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = palette.textMuted
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1.7f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "$totalSteps",
                            fontSize = 36.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.ink,
                            lineHeight = 38.sp,
                            maxLines = 1
                        )
                        Text(
                            text = if (goalReached) {
                                if (isTr) "Hedef tamam" else "Goal reached"
                            } else {
                                if (isTr) "$remainingSteps adım kaldı" else "$remainingSteps left"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (goalReached) palette.accent else palette.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "$estimatedStepKcal",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.accent
                        )
                        Text(
                            text = if (isTr) "Adım kcal" else "Step kcal",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = palette.textMuted
                        )
                    }
                }
            }

            // Inline optional phone step sensor toggle row with high-contrast Switch
            val toggleLabel = if (isTr) "Telefon Sensörü (Opsiyonel)" else "Phone Sensor (Optional)"
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (stepSensorEnabled || sensorActive) palette.accentContainer else palette.surfaceCard,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (stepSensorEnabled || sensorActive) palette.accent.copy(alpha = 0.35f) else palette.border
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("step_sensor_status_pill")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(if (sensorActive) palette.accent else palette.border),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Sensors,
                                contentDescription = null,
                                tint = if (sensorActive) Color.White else palette.accent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = toggleLabel,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = statusText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (sensorActive) palette.accent else palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Switch(
                        checked = stepSensorEnabled,
                        onCheckedChange = onToggleSensor,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = palette.accent,
                            checkedBorderColor = palette.accent,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = Color(0xFF9EB0A4),
                            uncheckedBorderColor = Color(0xFF7B9082)
                        ),
                        modifier = Modifier
                            .semantics { contentDescription = toggleLabel }
                            .testTag("fitness_step_sensor_toggle")
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(500, 1000, 2500).forEach { delta ->
                    Button(
                        onClick = { onAddSteps(delta) },
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accentContainer,
                            contentColor = palette.accent
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("steps_add_$delta")
                    ) {
                        Text(
                            text = "+$delta",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                }
                OutlinedButton(
                    onClick = onOpenCustomSteps,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("steps_custom_btn")
                ) {
                    Text(
                        text = if (isTr) "Özel" else "Custom",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.accent,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun BalancedDailySessionCard(
    session: ScheduledWorkoutSession,
    selectedMinutes: Int,
    language: AppLanguage,
    onSelectMinutes: (Int) -> Unit,
    onStartSession: () -> Unit,
    onStartExercise: (HomeExercise) -> Unit
) {
    val palette = LocalFKaloriPalette.current
    val isTr = language == AppLanguage.TR
    val totalRestMin = (session.totalRestSeconds / 60)
    val totalRestSecRem = session.totalRestSeconds % 60
    val restLabel = if (totalRestMin > 0) {
        if (totalRestSecRem > 0) "${totalRestMin}dk ${totalRestSecRem}sn" else "${totalRestMin}dk"
    } else {
        "${session.totalRestSeconds}sn"
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("balanced_daily_session_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isTr) "Dengeli Günlük Seans" else "Balanced Daily Session",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.ink
                    )
                    Text(
                        text = if (isTr) {
                            "Aynı hareket üst üste gelmez, yorgunluğa göre mola artar."
                        } else {
                            "No consecutive repeats; rests scale with fatigue."
                        },
                        fontSize = 11.5.sp,
                        color = palette.textSecondary
                    )
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(palette.accentContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.FitnessCenter,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Duration selector (10 / 20 / 30 min)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(10, 20, 30).forEach { mins ->
                    val selected = selectedMinutes == mins
                    Surface(
                        onClick = { onSelectMinutes(mins) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) palette.accent else palette.surfaceCard,
                        border = BorderStroke(1.dp, if (selected) palette.accent else palette.border),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("session_duration_$mins")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (isTr) "$mins dk" else "$mins min",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (selected) Color.White else palette.ink
                            )
                        }
                    }
                }
            }

            // Summary strip
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.accentContainer.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.22f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isTr) {
                            "${session.items.size} farklı hareket"
                        } else {
                            "${session.items.size} distinct moves"
                        },
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.ink
                    )
                    Text(
                        text = if (isTr) {
                            "Toplam mola: $restLabel"
                        } else {
                            "Total rest: ${session.totalRestSeconds}s"
                        },
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.accent
                    )
                    Text(
                        text = if (isTr) {
                            "~${session.estimatedTotalMinutes} dk"
                        } else {
                            "~${session.estimatedTotalMinutes} min"
                        },
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.ink
                    )
                }
            }

            // Deterministic flow string preview (never consecutive repeats)
            Text(
                text = session.formatFlowSummary(language),
                fontSize = 10.5.sp,
                lineHeight = 15.sp,
                color = palette.textSecondary,
                modifier = Modifier.testTag("session_flow_summary")
            )

            // Interleaved non-repeating lineup
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                session.items.forEachIndexed { idx, item ->
                    val durMin = item.durationSeconds / 60
                    val durSec = item.durationSeconds % 60
                    val durText = if (durSec > 0) "${durMin}dk ${durSec}sn" else "${durMin}dk"
                    Surface(
                        onClick = { onStartExercise(item.exercise) },
                        shape = RoundedCornerShape(14.dp),
                        color = palette.surfaceCard,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("session_item_${idx}_${item.exercise.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(palette.accentContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = palette.accent
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.exercise.displayName(language),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isTr) {
                                        "${item.exercise.muscleGroup(language)} • ${item.sets} set • $durText"
                                    } else {
                                        "${item.exercise.muscleGroup(language)} • ${item.sets} sets • ${item.durationSeconds}s"
                                    },
                                    fontSize = 11.sp,
                                    color = palette.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (item.restAfterSeconds > 0) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (item.fatigueBreakAfter) palette.accent else palette.surface,
                                    border = BorderStroke(1.dp, palette.border)
                                ) {
                                    Text(
                                        text = if (item.fatigueBreakAfter) {
                                            if (isTr) "Ana mola ${item.restAfterSeconds}sn" else "Break ${item.restAfterSeconds}s"
                                        } else {
                                            if (isTr) "Mola ${item.restAfterSeconds}sn" else "Rest ${item.restAfterSeconds}s"
                                        },
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (item.fatigueBreakAfter) Color.White else palette.textSecondary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onStartSession,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("start_balanced_session_btn")
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isTr) "$selectedMinutes Dakikalık Seansı Başlat" else "Start $selectedMinutes-Min Session",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

