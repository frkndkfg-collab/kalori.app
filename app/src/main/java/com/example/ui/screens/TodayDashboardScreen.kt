package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.CachedWeather
import com.example.data.DailyMealEntity
import com.example.data.SettingsRepository
import com.example.data.WorkoutEntity
import com.example.model.AppLanguage
import com.example.model.DailyGoals
import com.example.model.FastingState
import com.example.model.RecipeCatalogItem
import com.example.model.RecipesCatalog
import com.example.model.UserProfile
import com.example.R
import com.example.ui.components.CoachTourAnchorBox
import com.example.ui.components.CoachTourStep
import com.example.ui.components.CompactGoalChartCard
import com.example.ui.components.MandatoryWarningBox
import com.example.ui.components.RecipesCatalogSection
import com.example.ui.components.ScreenMediaBannerCard
import com.example.ui.components.VCard
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.CarbCaramel
import com.example.ui.theme.CoralLight
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CornflowerBlue
import com.example.ui.theme.CornflowerLight
import com.example.ui.theme.FCardBorder
import com.example.ui.theme.FGrayMuted
import com.example.ui.theme.FGrayText
import com.example.ui.theme.FInkDark
import com.example.ui.theme.FSurfaceCard
import com.example.ui.theme.FSurfaceWhite
import com.example.ui.theme.FWarningBorder
import com.example.ui.theme.FastingViolet
import com.example.ui.theme.FastingVioletDark
import com.example.ui.theme.GlassBarShadow
import com.example.ui.theme.MacroCarbBrown
import com.example.ui.theme.MacroFatYellow
import com.example.ui.theme.MacroProteinRed
import com.example.ui.theme.StreakFlame
import com.example.ui.theme.WaterAzure
import com.example.ui.theme.WaterAzureDeep
import com.example.ui.theme.WaterGlassEmpty
import com.example.ui.theme.WaterLightBlue
import com.example.ui.theme.WaterLightBlueDeep
import com.example.ui.theme.WaterLightBlueSoft
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TodayDashboardScreen(
    language: AppLanguage,
    greetingText: String,
    cachedWeather: CachedWeather?,
    streakDays: Int,
    goals: DailyGoals,
    fastingState: FastingState,
    todayWaterMl: Int,
    todayMeals: List<DailyMealEntity>,
    todayWorkouts: List<WorkoutEntity>,
    effectiveBurnedKcal: Int,
    userProfile: UserProfile,
    programCalorieDoneDates: Set<String>,
    programWorkoutDoneDates: Set<String>,
    strings: AppStrings,
    onOpenProgram: () -> Unit,
    onOpenFasting: () -> Unit,
    onToggleFasting: () -> Unit,
    onAddWater: (Int) -> Unit,
    onUpdateWaterGoal: (Int) -> Unit,
    onToggleWaterReminder: (Boolean, Int) -> Unit,
    onSaveCalorieGoals: (Int, Int, Int, Int) -> Unit,
    onToggleMealEaten: (Long, Boolean) -> Unit,
    onDeleteMeal: (Long) -> Unit,
    onAddManualMeal: (String, String, Int, Int, Int, Int, Boolean) -> Unit,
    onOpenPhotoMeal: () -> Unit,
    onOpenList: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenSettings: () -> Unit,
    onToast: (String) -> Unit,
    favoriteRecipeIds: Set<String> = emptySet(),
    customFavoriteRecipes: List<RecipeCatalogItem> = emptyList(),
    onToggleFavoriteRecipe: (String) -> Unit = {},
    onLoadRecipeSteps: suspend (RecipeCatalogItem) -> List<String> = { RecipesCatalog.generateAiStepsLocally(it) },
    onAskRecipeCoach: (RecipeCatalogItem) -> Unit = {},
    activeTourStep: CoachTourStep? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showGoalsDialog by remember { mutableStateOf(false) }
    var showWaterGoalDialog by remember { mutableStateOf(false) }
    var showManualMealDialog by remember { mutableStateOf(false) }

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(fastingState.isActive) {
        if (fastingState.isActive) {
            while (true) {
                nowMillis = System.currentTimeMillis()
                delay(1000L)
            }
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onToggleWaterReminder(true, goals.waterReminderHours)
            onToast(strings.waterReminderOnToast(goals.waterReminderHours))
        } else {
            onToast(strings.waterReminderDeniedToast)
        }
    }

    val eatenMeals = remember(todayMeals) { todayMeals.filter { it.isEaten } }
    val eatenKcal = remember(eatenMeals) { eatenMeals.sumOf { it.calories } }
    val carbsG = remember(eatenMeals) { eatenMeals.sumOf { it.carbsG } }
    val proteinG = remember(eatenMeals) { eatenMeals.sumOf { it.proteinG } }
    val fatG = remember(eatenMeals) { eatenMeals.sumOf { it.fatG } }
    val burnedKcal = effectiveBurnedKcal
    val remainingKcal = goals.calorieGoal - eatenKcal + burnedKcal

    val locale = if (language == AppLanguage.TR) Locale("tr", "TR") else Locale.US
    val dateLabel = remember(language) {
        SimpleDateFormat("EEEE, d MMMM", locale).format(Date())
    }
    val todayTitle = if (language == AppLanguage.TR) "Bugün" else "Today"
    val listState = rememberLazyListState()

    LaunchedEffect(activeTourStep) {
        when (activeTourStep) {
            CoachTourStep.STREAK, CoachTourStep.WEATHER_HEADER -> listState.animateScrollToItem(0)
            CoachTourStep.CALORIE_RING -> listState.animateScrollToItem(2)
            CoachTourStep.WATER -> listState.animateScrollToItem(6)
            CoachTourStep.SCAN_PHOTO -> listState.animateScrollToItem(0)
            else -> Unit
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = 136.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Clean Top Header matched to reference screenshot
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: White calendar circle + "Bugün" + "Cumartesi, 10 Ocak"
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = CornflowerLight,
                            shadowElevation = 2.dp,
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Eco,
                                    contentDescription = "F Kalori",
                                    tint = CornflowerBlue,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = todayTitle,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = FInkDark,
                                lineHeight = 23.sp
                            )
                            Text(
                                text = dateLabel,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = FGrayText
                            )
                        }
                    }

                    // Right: White streak flame pill + Profile circle
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CoachTourAnchorBox(step = CoachTourStep.STREAK) {
                            Surface(
                                shape = CircleShape,
                                color = FSurfaceWhite,
                                shadowElevation = 3.dp,
                                modifier = Modifier.testTag("today_streak_badge")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocalFireDepartment,
                                        contentDescription = strings.streakLabel(streakDays),
                                        tint = StreakFlame,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "$streakDays",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = FInkDark
                                    )
                                }
                            }
                        }

                        Surface(
                            onClick = onOpenProgress,
                            shape = CircleShape,
                            color = FSurfaceWhite,
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("header_profile_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Person,
                                    contentDescription = strings.navProgress,
                                    tint = FInkDark,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }

                // Compact utility strip (Greeting + Weather + List + Settings shortcuts)
                CoachTourAnchorBox(step = CoachTourStep.WEATHER_HEADER) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val greetingLine = if (cachedWeather != null) {
                        "$greetingText • ${cachedWeather.temperatureC}° %${cachedWeather.rainProbability} ${cachedWeather.conditionWord}"
                    } else {
                        greetingText
                    }
                    Text(
                        text = greetingLine,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = FGrayText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        IconButton(
                            onClick = onOpenList,
                            modifier = Modifier.testTag("header_list_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Checklist,
                                contentDescription = strings.navList,
                                tint = FGrayText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("header_settings_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = strings.navSettings,
                                tint = FGrayText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                }
            }
        }

        // 1b. Nutrition Visual Banner & Compact Macro Progress Chart
        item {
            val calRatio = if (goals.calorieGoal > 0) (eatenKcal.toFloat() / goals.calorieGoal.toFloat()).coerceIn(0f, 1f) else 0f
            val carbRatio = if (goals.carbGoalG > 0) (carbsG.toFloat() / goals.carbGoalG.toFloat()).coerceIn(0f, 1f) else 0f
            val proteinRatio = if (goals.proteinGoalG > 0) (proteinG.toFloat() / goals.proteinGoalG.toFloat()).coerceIn(0f, 1f) else 0f
            val fatRatio = if (goals.fatGoalG > 0) (fatG.toFloat() / goals.fatGoalG.toFloat()).coerceIn(0f, 1f) else 0f
            val waterRatio = if (goals.waterGoalMl > 0) (todayWaterMl.toFloat() / goals.waterGoalMl.toFloat()).coerceIn(0f, 1f) else 0f
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ScreenMediaBannerCard(
                    mediaSlot = "screen_nutrition_today",
                    drawableRes = R.drawable.food_satiety_balanced_bowl_1798470803533,
                    title = if (language == AppLanguage.TR) "Günlük Beslenme Dengesi" else "Daily Nutrition Balance",
                    subtitle = if (language == AppLanguage.TR) {
                        "$eatenKcal / ${goals.calorieGoal} kcal • Su $todayWaterMl ml"
                    } else {
                        "$eatenKcal / ${goals.calorieGoal} kcal • Water $todayWaterMl ml"
                    },
                    metricLabel = "${remainingKcal.coerceAtLeast(0)} kcal",
                    progressRatio = calRatio
                )
                CompactGoalChartCard(
                    title = if (language == AppLanguage.TR) "Makro & Su İlerlemesi" else "Macro & Water Progress",
                    subtitle = if (language == AppLanguage.TR) "Günlük Hedef" else "Daily Target",
                    bars = listOf(
                        (if (language == AppLanguage.TR) "Karb" else "Carb") to carbRatio,
                        (if (language == AppLanguage.TR) "Prot" else "Prot") to proteinRatio,
                        (if (language == AppLanguage.TR) "Yağ" else "Fat") to fatRatio,
                        (if (language == AppLanguage.TR) "Su" else "Water") to waterRatio
                    ),
                    barColors = listOf(MacroCarbBrown, MacroProteinRed, MacroFatYellow, WaterLightBlue)
                )
            }
        }

        // 2. Hero Semicircular Calorie Gauge Card (exact Coral Red horseshoe arc + Caramel/Coral/Blue macros)
        item {
            CoachTourAnchorBox(step = CoachTourStep.CALORIE_RING) {
                CalorieArcHeroCard(
                    calorieGoal = goals.calorieGoal,
                    eatenKcal = eatenKcal,
                    burnedKcal = burnedKcal,
                    remainingKcal = remainingKcal,
                    carbsG = carbsG,
                    carbGoalG = goals.carbGoalG,
                    proteinG = proteinG,
                    proteinGoalG = goals.proteinGoalG,
                    fatG = fatG,
                    fatGoalG = goals.fatGoalG,
                    strings = strings,
                    onEditGoals = { showGoalsDialog = true }
                )
            }
        }

        // 2b. Program Overview Card (placed immediately above Fasting card)
        item {
            ProgramOverviewCard(
                profile = userProfile,
                goals = goals,
                calorieDoneDates = programCalorieDoneDates,
                workoutDoneDates = programWorkoutDoneDates,
                language = language,
                showStartWorkoutBtn = false,
                onOpenProgram = onOpenProgram
            )
        }

        // 3. GÜNLÜK (Diary) Container placed immediately above Oruç (Fasting)
        item {
            VCard(padding = 16.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (language == AppLanguage.TR) "GÜNLÜK" else "DIARY",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = FGrayMuted,
                        letterSpacing = 0.8.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            onClick = onOpenPhotoMeal,
                            shape = CircleShape,
                            color = CornflowerLight,
                            modifier = Modifier.testTag("today_scan_meal_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CameraAlt,
                                    contentDescription = strings.btnPhotoMealShort,
                                    tint = CornflowerBlue,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = strings.btnPhotoMealShort,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CornflowerBlue
                                )
                            }
                        }
                        Surface(
                            onClick = { showManualMealDialog = true },
                            shape = CircleShape,
                            color = FSurfaceCard,
                            modifier = Modifier.testTag("today_manual_meal_btn")
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = strings.manualMealAddTitle,
                                    tint = FInkDark,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                if (todayMeals.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(CornflowerLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Restaurant,
                                contentDescription = null,
                                tint = CornflowerBlue,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Text(
                            text = strings.todayMealsEmptyTitle,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = FInkDark
                        )
                        Text(
                            text = strings.todayMealsEmptyDesc,
                            fontSize = 12.sp,
                            color = FGrayText
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        todayMeals.forEach { meal ->
                            DailyMealRow(
                                meal = meal,
                                strings = strings,
                                onToggleEaten = { onToggleMealEaten(meal.id, !meal.isEaten) },
                                onDelete = { onDeleteMeal(meal.id) }
                            )
                        }
                    }
                }
            }
        }

        // 4. ORUÇ Card (white card + Sage/Emerald "Oruca Başla" button)
        item {
            FastingSummaryCard(
                fastingState = fastingState,
                nowMillis = nowMillis,
                language = language,
                strings = strings,
                onEditFasting = onOpenFasting,
                onToggleFasting = onToggleFasting
            )
        }

        // 5. SU Card (white card + bold "750 ml" + 5 tapered azure water glasses!)
        item {
            CoachTourAnchorBox(step = CoachTourStep.WATER) {
                WaterTrackerCard(
                waterMl = todayWaterMl,
                waterGoalMl = goals.waterGoalMl,
                reminderEnabled = goals.waterReminderEnabled,
                reminderHours = goals.waterReminderHours,
                strings = strings,
                onAddWater = onAddWater,
                onEditGoal = { showWaterGoalDialog = true },
                onToggleReminder = { nextEnabled ->
                    if (nextEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        val granted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.POST_NOTIFICATIONS
                        ) == PackageManager.PERMISSION_GRANTED
                        if (!granted) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            return@WaterTrackerCard
                        }
                    }
                    onToggleWaterReminder(nextEnabled, goals.waterReminderHours)
                    if (nextEnabled) {
                        onToast(strings.waterReminderOnToast(goals.waterReminderHours))
                    } else {
                        onToast(strings.waterReminderOffToast)
                    }
                },
                onCycleReminderHours = {
                    val options = listOf(1, 2, 3, 4)
                    val nextIdx = (options.indexOf(goals.waterReminderHours) + 1) % options.size
                    onToggleWaterReminder(goals.waterReminderEnabled, options[nextIdx])
                }
            )
            }
        }

        // 6. Scrollable 50-Recipe Catalog Table with Favorilerim band on top
        item {
            RecipesCatalogSection(
                language = language,
                favoriteRecipeIds = favoriteRecipeIds,
                customFavoriteRecipes = customFavoriteRecipes,
                onToggleFavorite = onToggleFavoriteRecipe,
                onLoadRecipeSteps = onLoadRecipeSteps,
                onAskRecipeCoach = onAskRecipeCoach
            )
        }

        item {
            Spacer(Modifier.height(2.dp))
            MandatoryWarningBox(text = strings.warningBox)
        }
    }

    if (showGoalsDialog) {
        EditGoalsDialog(
            goals = goals,
            strings = strings,
            onDismiss = { showGoalsDialog = false },
            onSave = { cal, c, p, f ->
                onSaveCalorieGoals(cal, c, p, f)
                showGoalsDialog = false
            }
        )
    }

    if (showWaterGoalDialog) {
        EditWaterGoalDialog(
            currentGoalMl = goals.waterGoalMl,
            strings = strings,
            onDismiss = { showWaterGoalDialog = false },
            onSave = { ml ->
                onUpdateWaterGoal(ml)
                showWaterGoalDialog = false
            }
        )
    }

    if (showManualMealDialog) {
        AddManualMealDialog(
            strings = strings,
            onDismiss = { showManualMealDialog = false },
            onAdd = { name, portion, kcal, carbs, protein, fat, eaten ->
                onAddManualMeal(name, portion, kcal, carbs, protein, fat, eaten)
                showManualMealDialog = false
            }
        )
    }
}

@Composable
private fun CalorieArcHeroCard(
    calorieGoal: Int,
    eatenKcal: Int,
    burnedKcal: Int,
    remainingKcal: Int,
    carbsG: Int,
    carbGoalG: Int,
    proteinG: Int,
    proteinGoalG: Int,
    fatG: Int,
    fatGoalG: Int,
    strings: AppStrings,
    onEditGoals: () -> Unit
) {
    val totalBudget = (calorieGoal + burnedKcal).coerceAtLeast(1)
    val rawRatio = (eatenKcal.toFloat() / totalBudget.toFloat()).coerceIn(0f, 1f)
    val totalArcSweep = 220f
    val animatedSweep by animateFloatAsState(
        targetValue = rawRatio * totalArcSweep,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "calorieArcSweep"
    )
    val isOver = remainingKcal < 0

    VCard(padding = 20.dp) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(178.dp)
                .clickable(onClick = onEditGoals),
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

                // Prominent soft sage-gray semicircular horseshoe track
                drawArc(
                    color = Color(0xFFDFE8E1),
                    startAngle = 160f,
                    sweepAngle = totalArcSweep,
                    useCenter = false,
                    topLeft = Offset(left, top),
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                // Balanced sage-to-emerald arc (switches to calm slate charcoal if over budget — zero red)
                val sweepToDraw = if (eatenKcal == 0) 0f else animatedSweep.coerceAtLeast(8f)
                if (sweepToDraw > 0f) {
                    val arcBrush = if (isOver) {
                        Brush.linearGradient(listOf(FWarningBorder, FInkDark))
                    } else {
                        Brush.linearGradient(listOf(CornflowerBlue, WaterAzure))
                    }
                    drawArc(
                        brush = arcBrush,
                        startAngle = 160f,
                        sweepAngle = sweepToDraw,
                        useCenter = false,
                        topLeft = Offset(left, top),
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
            }

            // Left / Center / Right calorie metrics neatly framed by the horseshoe arc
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
                    Text(
                        text = "$eatenKcal",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FInkDark
                    )
                    Text(
                        text = strings.calorieEatenLabel,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = FGrayMuted
                    )
                }

                Column(
                    modifier = Modifier.weight(1.7f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isOver) "+${-remainingKcal}" else "$remainingKcal",
                        fontSize = 38.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isOver) FWarningBorder else FInkDark,
                        lineHeight = 40.sp
                    )
                    Text(
                        text = if (isOver) strings.calorieOverLabel else "kcal kaldı",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isOver) FWarningBorder else FGrayMuted
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "$burnedKcal",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FInkDark
                    )
                    Text(
                        text = strings.calorieBurnedLabel,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = FGrayMuted
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Colored Macro Bars: Karbonhidrat (Brown), Protein (Red), Yağ (Yellow)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            MacroProgressColumn(
                label = "Karbonhidratlar",
                icon = Icons.Filled.Grain,
                currentG = carbsG,
                goalG = carbGoalG,
                color = MacroCarbBrown,
                modifier = Modifier.weight(1f)
            )
            MacroProgressColumn(
                label = strings.metricProtein,
                icon = Icons.Filled.Egg,
                currentG = proteinG,
                goalG = proteinGoalG,
                color = MacroProteinRed,
                modifier = Modifier.weight(1f)
            )
            MacroProgressColumn(
                label = "Yağlar",
                icon = Icons.Filled.WaterDrop,
                currentG = fatG,
                goalG = fatGoalG,
                color = MacroFatYellow,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MacroProgressColumn(
    label: String,
    icon: ImageVector,
    currentG: Int,
    goalG: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    val progress by animateFloatAsState(
        targetValue = (currentG.toFloat() / goalG.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 550),
        label = "macroBar_$label"
    )
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = FGrayText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(Color(0xFFECEEF2))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
        Text(
            text = "$currentG / $goalG g",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Medium,
            color = FGrayText
        )
    }
}

@Composable
private fun FastingSummaryCard(
    fastingState: FastingState,
    nowMillis: Long,
    language: AppLanguage,
    strings: AppStrings,
    onEditFasting: () -> Unit,
    onToggleFasting: () -> Unit
) {
    val targetMillis = fastingState.durationHours * 3600_000L
    val elapsedMillis = if (fastingState.isActive && fastingState.startedAtMillis > 0L) {
        (nowMillis - fastingState.startedAtMillis).coerceAtLeast(0L)
    } else 0L
    val remainingMillis = (targetMillis - elapsedMillis).coerceAtLeast(0L)
    val startStr = formatHourMinute(fastingState.lastMealHour, fastingState.lastMealMinute)
    val endStr = formatHourMinute(fastingState.firstMealHour, fastingState.firstMealMinute)

    VCard(padding = 18.dp) {
        // Top micro-header: blue clock icon + ORUÇ | 16 saat oruç + edit icon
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
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = FastingViolet,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = if (language == AppLanguage.TR) "ORUÇ" else "FASTING",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = FGrayMuted,
                    letterSpacing = 0.8.sp
                )
            }
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onEditFasting)
                    .testTag("today_fasting_edit_btn"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "${fastingState.durationHours} saat oruç",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = FGrayText
                )
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = strings.fastingEditBtn,
                    tint = FGrayMuted,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        // Main row: "Oruç zamanı!" + schedule | Cornflower Blue pill button "Oruca Başla"
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                val titleText = if (fastingState.isActive) {
                    val remH = remainingMillis / 3600_000L
                    val remM = (remainingMillis % 3600_000L) / 60_000L
                    val remS = (remainingMillis % 60_000L) / 1000L
                    if (remainingMillis == 0L) strings.fastingCompletedText
                    else String.format(Locale.US, "%02d:%02d:%02d", remH, remM, remS)
                } else {
                    if (language == AppLanguage.TR) "Oruç zamanı!" else "Time to fast!"
                }
                Text(
                    text = titleText,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = FInkDark
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (language == AppLanguage.TR) "$startStr ile $endStr arası" else "$startStr to $endStr",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = FGrayText
                )
            }

            Button(
                onClick = onToggleFasting,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (fastingState.isActive) FastingVioletDark else FastingViolet,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("today_fasting_toggle_btn")
            ) {
                Text(
                    text = if (fastingState.isActive) strings.fastingStopBtn else strings.fastingStartBtn,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun WaterTrackerCard(
    waterMl: Int,
    waterGoalMl: Int,
    reminderEnabled: Boolean,
    reminderHours: Int,
    strings: AppStrings,
    onAddWater: (Int) -> Unit,
    onEditGoal: () -> Unit,
    onToggleReminder: (Boolean) -> Unit,
    onCycleReminderHours: () -> Unit
) {
    val totalGlasses = 5
    val glassVolumeMl = 250
    val goalGlassCount = (waterGoalMl / glassVolumeMl).coerceAtLeast(1)
    val drunkGlassCount = (waterMl / glassVolumeMl).coerceAtLeast(0)
    val filledCount = if (waterMl <= 0) 0
    else ((waterMl.toFloat() / waterGoalMl.coerceAtLeast(1).toFloat()) * totalGlasses).toInt().coerceIn(0, totalGlasses)

    VCard(padding = 18.dp) {
        // Top micro row: azure droplet + SU | Hedef: 2500 ml + edit pencil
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
                    imageVector = Icons.Filled.WaterDrop,
                    contentDescription = null,
                    tint = WaterLightBlue,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "SU",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = FGrayMuted,
                    letterSpacing = 0.8.sp
                )
            }
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onEditGoal)
                    .testTag("water_edit_goal_btn"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Hedef: $waterGoalMl ml",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = FGrayText
                )
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = strings.waterGoalEditTitle,
                    tint = FGrayMuted,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Main water total in ml and glasses + 5 evenly spaced interactive azure water glasses
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                fontSize = 31.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = FInkDark
                            )
                        ) {
                            append("$waterMl")
                        }
                        withStyle(
                            SpanStyle(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = FGrayText
                            )
                        ) {
                            append(" ml")
                        }
                    }
                )
                Text(
                    text = "$drunkGlassCount / $goalGlassCount bardak su",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = WaterLightBlueDeep,
                    modifier = Modifier.padding(bottom = 5.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 0 until totalGlasses) {
                    val isFilled = i < filledCount
                    val showPlusBadge = i == filledCount && filledCount < totalGlasses
                    TaperedWaterGlass(
                        filled = isFilled,
                        showPlus = showPlusBadge,
                        onClick = {
                            if (isFilled) onAddWater(-glassVolumeMl) else onAddWater(glassVolumeMl)
                        },
                        testTag = "water_glass_$i"
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Quick glass controls + reminder switch (scrolls cleanly on narrow devices)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = { onAddWater(-glassVolumeMl) },
                shape = CircleShape,
                color = FSurfaceCard,
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("water_minus_200")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)) {
                    Text(
                        text = "−1 bardak",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = FGrayText,
                        maxLines = 1
                    )
                }
            }
            Surface(
                onClick = { onAddWater(glassVolumeMl) },
                shape = CircleShape,
                color = WaterLightBlueSoft,
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("water_plus_250")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)) {
                    Text(
                        text = "+1 bardak",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = WaterLightBlueDeep,
                        maxLines = 1
                    )
                }
            }
            Surface(
                onClick = { onAddWater(glassVolumeMl * 2) },
                shape = CircleShape,
                color = WaterLightBlue,
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("water_plus_500")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)) {
                    Text(
                        text = "+2 bardak",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "1 bardak = 250 ml",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = FGrayMuted
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    onClick = { onToggleReminder(!reminderEnabled) },
                    shape = CircleShape,
                    color = if (reminderEnabled) CornflowerLight else FSurfaceCard,
                    modifier = Modifier.testTag("water_reminder_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (reminderEnabled) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsOff,
                            contentDescription = strings.waterReminderLabel,
                            tint = if (reminderEnabled) CornflowerBlue else FGrayMuted,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (reminderEnabled) "Her ${reminderHours}s" else "Hatırlatıcı kapalı",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (reminderEnabled) CornflowerBlue else FGrayText
                        )
                    }
                }
                if (reminderEnabled) {
                    Surface(
                        onClick = onCycleReminderHours,
                        shape = CircleShape,
                        color = FSurfaceCard,
                        modifier = Modifier.testTag("water_reminder_interval_btn")
                    ) {
                        Text(
                            text = "Değiştir",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = FGrayText,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TaperedWaterGlass(
    filled: Boolean,
    showPlus: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(width = 30.dp, height = 40.dp)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(width = 26.dp, height = 34.dp)) {
            val w = size.width
            val h = size.height
            val glassPath = Path().apply {
                moveTo(0f, 0f)
                lineTo(w, 0f)
                lineTo(w * 0.80f, h)
                lineTo(w * 0.20f, h)
                close()
            }
            drawPath(path = glassPath, color = if (filled) WaterLightBlue else WaterGlassEmpty)
            if (filled) {
                val highlightPath = Path().apply {
                    moveTo(w * 0.16f, h * 0.16f)
                    lineTo(w * 0.29f, h * 0.16f)
                    lineTo(w * 0.35f, h * 0.84f)
                    lineTo(w * 0.25f, h * 0.84f)
                    close()
                }
                drawPath(path = highlightPath, color = Color.White.copy(alpha = 0.28f))
            }
        }
        if (showPlus) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(WaterLightBlue),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Add water glass",
                    tint = Color.White,
                    modifier = Modifier.size(11.dp)
                )
            }
        }
    }
}

@Composable
private fun DailyMealRow(
    meal: DailyMealEntity,
    strings: AppStrings,
    onToggleEaten: () -> Unit,
    onDelete: () -> Unit
) {
    val toggleBg by animateColorAsState(
        targetValue = if (meal.isEaten) CornflowerBlue else FSurfaceCard,
        label = "mealEatenBg"
    )
    val toggleContent by animateColorAsState(
        targetValue = if (meal.isEaten) Color.White else FGrayText,
        label = "mealEatenContent"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 2.dp, shape = RoundedCornerShape(16.dp), ambientColor = GlassBarShadow)
            .clip(RoundedCornerShape(16.dp))
            .background(if (meal.isEaten) Color(0xFFECF6F0) else Color(0xFFF7FAF8))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Rounded blue-themed food thumbnail box
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (meal.isEaten) CornflowerLight else FSurfaceCard),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Restaurant,
                contentDescription = null,
                tint = if (meal.isEaten) CornflowerBlue else FGrayMuted,
                modifier = Modifier.size(20.dp)
            )
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = meal.name,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = FInkDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.LocalFireDepartment,
                    contentDescription = null,
                    tint = if (meal.isEaten) WaterAzure else FGrayMuted,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "${meal.calories} kalori",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = FGrayText
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            Surface(
                onClick = onToggleEaten,
                shape = CircleShape,
                color = toggleBg,
                border = if (meal.isEaten) null else BorderStroke(1.dp, FCardBorder),
                modifier = Modifier.testTag("meal_eaten_toggle_${meal.id}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = if (meal.isEaten) Icons.Filled.Check else Icons.Filled.Close,
                        contentDescription = if (meal.isEaten) strings.mealEatenYes else strings.mealEatenNo,
                        tint = toggleContent,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = if (meal.isEaten) strings.mealEatenYes else strings.mealEatenNo,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = toggleContent
                    )
                }
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("meal_delete_${meal.id}")
            ) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = strings.deleteBtnLabel,
                    tint = FGrayMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun EditGoalsDialog(
    goals: DailyGoals,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (Int, Int, Int, Int) -> Unit
) {
    var cal by remember { mutableStateOf(goals.calorieGoal.toString()) }
    var carbs by remember { mutableStateOf(goals.carbGoalG.toString()) }
    var protein by remember { mutableStateOf(goals.proteinGoalG.toString()) }
    var fat by remember { mutableStateOf(goals.fatGoalG.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.editGoalsDialogTitle, fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = cal,
                    onValueChange = { cal = it.filter(Char::isDigit).take(4) },
                    label = { Text(strings.goalCalorieInput) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = carbs,
                    onValueChange = { carbs = it.filter(Char::isDigit).take(3) },
                    label = { Text(strings.goalCarbsInput) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = protein,
                    onValueChange = { protein = it.filter(Char::isDigit).take(3) },
                    label = { Text(strings.goalProteinInput) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = fat,
                    onValueChange = { fat = it.filter(Char::isDigit).take(3) },
                    label = { Text(strings.goalFatInput) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        cal.toIntOrNull() ?: goals.calorieGoal,
                        carbs.toIntOrNull() ?: goals.carbGoalG,
                        protein.toIntOrNull() ?: goals.proteinGoalG,
                        fat.toIntOrNull() ?: goals.fatGoalG
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = CornflowerBlue, contentColor = Color.White)
            ) { Text(strings.saveBtn, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.shoppingCancel) }
        }
    )
}

@Composable
private fun EditWaterGoalDialog(
    currentGoalMl: Int,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    var goalText by remember { mutableStateOf(currentGoalMl.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.waterGoalEditTitle, fontWeight = FontWeight.ExtraBold) },
        text = {
            OutlinedTextField(
                value = goalText,
                onValueChange = { goalText = it.filter(Char::isDigit).take(4) },
                label = { Text("ml") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )
        },
        confirmButton = {
            Button(
                onClick = { onSave(goalText.toIntOrNull() ?: currentGoalMl) },
                colors = ButtonDefaults.buttonColors(containerColor = WaterAzure, contentColor = Color.White)
            ) { Text(strings.saveBtn, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.shoppingCancel) }
        }
    )
}

@Composable
private fun AddManualMealDialog(
    strings: AppStrings,
    onDismiss: () -> Unit,
    onAdd: (String, String, Int, Int, Int, Int, Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var portion by remember { mutableStateOf("1 porsiyon") }
    var kcal by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.manualMealAddTitle, fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(strings.manualMealNameHint) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = portion,
                    onValueChange = { portion = it },
                    label = { Text(strings.historyPortion) },
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = kcal,
                        onValueChange = { kcal = it.filter(Char::isDigit).take(4) },
                        label = { Text("kcal") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = carbs,
                        onValueChange = { carbs = it.filter(Char::isDigit).take(3) },
                        label = { Text("K(g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = protein,
                        onValueChange = { protein = it.filter(Char::isDigit).take(3) },
                        label = { Text("P(g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fat,
                        onValueChange = { fat = it.filter(Char::isDigit).take(3) },
                        label = { Text("Y(g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val safeName = name.trim().ifBlank { return@Button }
                    onAdd(
                        safeName,
                        portion,
                        kcal.toIntOrNull() ?: 0,
                        carbs.toIntOrNull() ?: 0,
                        protein.toIntOrNull() ?: 0,
                        fat.toIntOrNull() ?: 0,
                        true
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = CornflowerBlue, contentColor = Color.White)
            ) { Text(strings.shoppingAddItemBtn, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.shoppingCancel) }
        }
    )
}

internal fun formatHourMinute(hour: Int, minute: Int): String =
    String.format(Locale.US, "%02d:%02d", hour % 24, minute % 60)
