package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.SettingsRepository
import com.example.model.AppLanguage
import com.example.model.AppTab
import com.example.model.AppThemeMode
import com.example.model.ChatMode
import com.example.ui.FKaloriViewModel
import com.example.ui.components.CoachTourAnchorRegistry
import com.example.ui.components.CoachTourOverlay
import com.example.ui.components.CoachTourStep
import com.example.ui.components.FKaloriHeader
import com.example.ui.components.FloatingGlassBottomBar
import com.example.ui.components.LocalCoachTourAnchors
import com.example.ui.components.OfflineOverlay
import com.example.ui.components.QuickAddSheet
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.AiChatScreen
import com.example.ui.screens.BadgesScreen
import com.example.ui.screens.BodyScanScreen
import com.example.ui.screens.FastingScreen
import com.example.ui.screens.FitnessScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.LabelScannerScreen
import com.example.ui.screens.MarketFinderScreen
import com.example.ui.screens.MealCalorieScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProgramScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.RecipesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShoppingAndPantryScreen
import com.example.ui.screens.TodayDashboardScreen
import com.example.ui.theme.FBackground
import com.example.ui.theme.FCardBorder
import com.example.ui.theme.FInkDark
import com.example.ui.theme.FKaloriTheme
import com.example.ui.theme.FSurfaceWhite
import com.example.ui.theme.LocalFKaloriPalette
import com.example.ui.theme.SunYellow
import com.example.ui.theme.SunYellowBorder
import com.example.ui.theme.SunYellowLight
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bgColor = android.graphics.Color.parseColor("#F3F6F3")
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(bgColor, bgColor),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        setContent {
            FKaloriApp()
        }
    }
}

@Composable
private fun FKaloriApp(
    vm: FKaloriViewModel = viewModel()
) {
    val currentTab by vm.currentTab.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val strings = remember(settings.language) { stringsFor(settings.language) }

    val goals by vm.goals.collectAsStateWithLifecycle()
    val fastingState by vm.fastingState.collectAsStateWithLifecycle()
    val fastingHistory by vm.fastingHistory.collectAsStateWithLifecycle()
    val workoutPlan by vm.workoutPlan.collectAsStateWithLifecycle()
    val customExercises by vm.customExercises.collectAsStateWithLifecycle()
    val exerciseImageSlots by vm.exerciseImageSlots.collectAsStateWithLifecycle()
    val bodyScanResult by vm.bodyScanResult.collectAsStateWithLifecycle()
    val favoriteRecipeIds by vm.favoriteRecipeIds.collectAsStateWithLifecycle()
    val customFavoriteRecipes by vm.customFavoriteRecipes.collectAsStateWithLifecycle()
    val programCalorieDoneDates by vm.programCalorieDoneDates.collectAsStateWithLifecycle()
    val programWorkoutDoneDates by vm.programWorkoutDoneDates.collectAsStateWithLifecycle()
    val streakDays by vm.streakDays.collectAsStateWithLifecycle()
    val todayWaterMl by vm.todayWaterMl.collectAsStateWithLifecycle()
    val todayMeals by vm.todayMeals.collectAsStateWithLifecycle()
    val todayWorkouts by vm.todayWorkouts.collectAsStateWithLifecycle()
    val weightEntries by vm.weightEntries.collectAsStateWithLifecycle()
    val unlockedBadges by vm.unlockedBadges.collectAsStateWithLifecycle()
    val stepBurnSummary by vm.stepBurnSummary.collectAsStateWithLifecycle()
    val stepSensorStatus by vm.stepSensorStatus.collectAsStateWithLifecycle()
    val userProfile by vm.userProfile.collectAsStateWithLifecycle()
    val todayKey = remember { SettingsRepository.todayDateKey() }

    val labelImageUri by vm.labelImageUri.collectAsStateWithLifecycle()
    val labelGram by vm.labelGramInput.collectAsStateWithLifecycle()
    val labelState by vm.labelState.collectAsStateWithLifecycle()

    val mealImageUri by vm.mealImageUri.collectAsStateWithLifecycle()
    val mealGram by vm.mealGramInput.collectAsStateWithLifecycle()
    val mealHasOil by vm.mealHasOil.collectAsStateWithLifecycle()
    val mealState by vm.mealState.collectAsStateWithLifecycle()

    val chatMode by vm.chatMode.collectAsStateWithLifecycle()
    val chatMessages by vm.chatMessages.collectAsStateWithLifecycle()
    val chatInput by vm.chatInput.collectAsStateWithLifecycle()
    val chatAttachmentUri by vm.chatAttachmentUri.collectAsStateWithLifecycle()
    val isChatSending by vm.isChatSending.collectAsStateWithLifecycle()

    val historyItems by vm.historyItems.collectAsStateWithLifecycle()
    val shoppingLists by vm.shoppingLists.collectAsStateWithLifecycle()
    val allShoppingItems by vm.allShoppingItems.collectAsStateWithLifecycle()
    val selectedListId by vm.selectedListId.collectAsStateWithLifecycle()
    val completedShoppingLists by vm.completedShoppingLists.collectAsStateWithLifecycle()
    val listSubTab by vm.listSubTab.collectAsStateWithLifecycle()
    val pantryIngredients by vm.pantryIngredients.collectAsStateWithLifecycle()
    val pantryRecipeState by vm.pantryRecipeState.collectAsStateWithLifecycle()
    val marketState by vm.marketState.collectAsStateWithLifecycle()
    val districtQuery by vm.districtQuery.collectAsStateWithLifecycle()
    val locationDeniedOrUnavailable by vm.locationDeniedOrUnavailable.collectAsStateWithLifecycle()
    val isOfflineOverlayVisible by vm.isOfflineOverlayVisible.collectAsStateWithLifecycle()
    val cachedWeather by vm.cachedWeather.collectAsStateWithLifecycle()
    val greetingText by vm.greetingText.collectAsStateWithLifecycle()
    val dailySweetNotification by vm.dailySweetNotification.collectAsStateWithLifecycle()
    val isCoachTourVisible by vm.isCoachTourVisible.collectAsStateWithLifecycle()
    val coachTourStepIndex by vm.coachTourStepIndex.collectAsStateWithLifecycle()
    val developerBannerMessage by vm.developerBannerMessage.collectAsStateWithLifecycle()

    val tourSteps = remember { CoachTourStep.entries }
    val activeTourStep = if (isCoachTourVisible) tourSteps.getOrNull(coachTourStepIndex) else null
    val tourAnchors = remember { CoachTourAnchorRegistry() }

    var activeToast by remember { mutableStateOf<String?>(null) }
    var showQuickAddSheet by remember { mutableStateOf(false) }
    var isWorkoutPlayerOpen by remember { mutableStateOf(false) }

    LaunchedEffect(isCoachTourVisible, coachTourStepIndex) {
        if (isCoachTourVisible && activeTourStep != null) {
            vm.selectTab(activeTourStep.targetTab)
        }
    }

    LaunchedEffect(vm) {
        vm.toastMessage.collect { msg ->
            activeToast = msg
        }
    }

    LaunchedEffect(activeToast) {
        if (activeToast != null) {
            delay(3200)
            activeToast = null
        }
    }

    BackHandler(enabled = isCoachTourVisible) {
        vm.dismissCoachTour()
    }

    // Back navigation returns from History to Settings, and from other secondary screens to Today
    BackHandler(enabled = !isCoachTourVisible && currentTab != AppTab.TODAY) {
        if (currentTab == AppTab.HISTORY) {
            vm.selectTab(AppTab.SETTINGS)
        } else {
            vm.selectTab(AppTab.TODAY)
        }
    }

    val view = LocalView.current
    val layoutDirection = if (settings.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
    FKaloriTheme(themeMode = settings.themeMode) {
        val palette = LocalFKaloriPalette.current
        SideEffect {
            val window = (view.context as? ComponentActivity)?.window
            if (window != null) {
                window.statusBarColor = palette.background.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !palette.isDark
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !palette.isDark
            }
        }

        if (!userProfile.isCompleted) {
            Box(modifier = Modifier.fillMaxSize()) {
                OnboardingScreen(
                    language = settings.language,
                    initialProfile = userProfile,
                    initialApiKey = settings.byokApiKey,
                    onSaveApiKey = vm::setByokApiKey,
                    onComplete = vm::completeOnboarding,
                    onToast = vm::showToast
                )
            AnimatedVisibility(
                visible = activeToast != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 16.dp, start = 20.dp, end = 20.dp)
                    .widthIn(max = 420.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(FInkDark)
                        .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = activeToast.orEmpty(),
                        color = FSurfaceWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 6.dp)
                    )
                    IconButton(onClick = { activeToast = null }) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Dismiss",
                            tint = FSurfaceWhite,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
            return@FKaloriTheme
        }

        CompositionLocalProvider(LocalCoachTourAnchors provides tourAnchors) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .background(palette.background)
                    .imePadding()
            ) {
                // Subtle cropped F-KALORI logo wallpaper layer (stays crisp in both WHITE and BLACK themes)
                Image(
                    painter = painterResource(id = R.drawable.f_kalori_logo_emblem),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(250.dp)
                        .alpha(if (palette.isDark) 0.06f else 0.04f)
                )

                // Main Screen Content (full-bleed behind the translucent floating bottom bar)
                when (currentTab) {
                    AppTab.TODAY -> TodayDashboardScreen(
                        language = settings.language,
                        greetingText = greetingText,
                        cachedWeather = cachedWeather,
                        streakDays = streakDays,
                        goals = goals,
                        fastingState = fastingState,
                        todayWaterMl = todayWaterMl,
                        todayMeals = todayMeals,
                        todayWorkouts = todayWorkouts,
                        effectiveBurnedKcal = stepBurnSummary.effectiveBurnedKcal,
                        userProfile = userProfile,
                        programCalorieDoneDates = programCalorieDoneDates,
                        programWorkoutDoneDates = programWorkoutDoneDates,
                        strings = strings,
                        onOpenProgram = { vm.selectTab(AppTab.PROGRAM) },
                        onOpenFasting = { vm.selectTab(AppTab.FASTING) },
                        onToggleFasting = vm::toggleFastingActive,
                        onAddWater = vm::addWaterMl,
                        onUpdateWaterGoal = vm::updateWaterGoalMl,
                        onToggleWaterReminder = vm::setWaterReminder,
                        onSaveCalorieGoals = vm::saveCalorieGoals,
                        onToggleMealEaten = vm::toggleMealEaten,
                        onDeleteMeal = vm::deleteDailyMeal,
                        onAddManualMeal = vm::addManualMeal,
                        onOpenPhotoMeal = { vm.selectTab(AppTab.MEAL) },
                        onOpenList = { vm.selectTab(AppTab.LIST) },
                        onOpenProgress = { vm.selectTab(AppTab.PROGRESS) },
                        onOpenSettings = { vm.selectTab(AppTab.SETTINGS) },
                        onToast = vm::showToast,
                        favoriteRecipeIds = favoriteRecipeIds,
                        customFavoriteRecipes = customFavoriteRecipes,
                        onToggleFavoriteRecipe = vm::toggleFavoriteRecipe,
                        onLoadRecipeSteps = vm::loadRecipeSteps,
                        onAskRecipeCoach = vm::askRecipeCoachAbout,
                        activeTourStep = activeTourStep
                    )

                    AppTab.FITNESS -> FitnessScreen(
                        todayWorkouts = todayWorkouts,
                        stepSummary = stepBurnSummary,
                        goals = goals,
                        stepSensorStatus = stepSensorStatus,
                        stepSensorEnabled = settings.stepSensorEnabled,
                        addStepsToBurnedCalories = settings.addStepsToBurnedCalories,
                        userProfile = userProfile,
                        customExercises = customExercises,
                        programCalorieDoneDates = programCalorieDoneDates,
                        programWorkoutDoneDates = programWorkoutDoneDates,
                        language = settings.language,
                        strings = strings,
                        onOpenProgram = { vm.selectTab(AppTab.PROGRAM) },
                        onPlayerVisibilityChange = { isWorkoutPlayerOpen = it },
                        onStepSensorToggle = vm::setStepSensorEnabled,
                        onAddManualSteps = vm::addManualSteps,
                        onSetCustomSteps = vm::setCustomTotalSteps,
                        onResetSteps = vm::resetTodaySteps,
                        onSaveStepGoal = vm::saveStepGoal,
                        onAddWorkout = vm::addWorkout,
                        onAddCustomExercise = vm::addCustomExercise,
                        onDeleteCustomExercise = vm::deleteCustomExercise,
                        exerciseImageSlots = exerciseImageSlots,
                        onSetExerciseImageSlot = vm::setExerciseImageSlot,
                        onDeleteWorkout = vm::deleteWorkout,
                        onToast = vm::showToast,
                        activeTourStep = activeTourStep
                    )

                    AppTab.PROGRAM -> Column(modifier = Modifier.fillMaxSize()) {
                        SecondaryBackHeader(
                            title = if (settings.language == AppLanguage.TR) "Programım" else "My Program",
                            backLabel = strings.backBtnLabel,
                            onBack = { vm.selectTab(AppTab.TODAY) }
                        )
                        ProgramScreen(
                            profile = userProfile,
                            goals = goals,
                            calorieDoneDates = programCalorieDoneDates,
                            workoutDoneDates = programWorkoutDoneDates,
                            language = settings.language,
                            onOpenFitness = { vm.selectTab(AppTab.FITNESS) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                AppTab.PROGRESS -> ProgressScreen(
                    weightEntries = weightEntries,
                    goals = goals,
                    targetWeightKg = goals.targetWeightKg,
                    streakDays = streakDays,
                    strings = strings,
                    onAddWeight = vm::addWeightEntry,
                    onDeleteWeight = vm::deleteWeightEntry,
                    onUpdateTargetWeight = vm::updateTargetWeightKg,
                    onSaveCalorieGoals = vm::saveCalorieGoals,
                    onOpenBodyScan = { vm.selectTab(AppTab.BODY_SCAN) },
                    onToast = vm::showToast
                )

                AppTab.BODY_SCAN -> BodyScanScreen(
                    language = settings.language,
                    userProfile = userProfile,
                    savedResult = bodyScanResult,
                    onSaveResult = vm::saveBodyScanResult,
                    onAskRecipeCoach = {
                        vm.setChatMode(ChatMode.RECIPE, showFeedbackToast = false)
                        vm.selectTab(AppTab.AI_CHAT)
                    },
                    onBack = { vm.selectTab(AppTab.TODAY) },
                    onToast = vm::showToast
                )

                AppTab.RECIPES -> RecipesScreen(
                    language = settings.language,
                    favoriteRecipeIds = favoriteRecipeIds,
                    customFavoriteRecipes = customFavoriteRecipes,
                    onToggleFavorite = vm::toggleFavoriteRecipe,
                    onLoadRecipeSteps = vm::loadRecipeSteps,
                    onAskRecipeCoach = vm::askRecipeCoachAbout,
                    onBack = { vm.selectTab(AppTab.TODAY) },
                    onToast = vm::showToast
                )

                AppTab.BADGES -> BadgesScreen(
                    unlockedBadges = unlockedBadges,
                    language = settings.language,
                    onToast = vm::showToast
                )

                AppTab.FASTING -> FastingScreen(
                    fastingState = fastingState,
                    strings = strings,
                    onSaveFasting = vm::saveFastingState,
                    onToggleFasting = vm::toggleFastingActive,
                    onBack = { vm.selectTab(AppTab.TODAY) },
                    onToast = vm::showToast
                )

                AppTab.AI_CHAT -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                        .padding(bottom = 96.dp)
                ) {
                    FKaloriHeader(
                        strings = strings,
                        chatMode = chatMode,
                        onSelectChatMode = { mode -> vm.setChatMode(mode, showFeedbackToast = true) }
                    )
                    AiChatScreen(
                        chatMode = chatMode,
                        messages = chatMessages,
                        inputText = chatInput,
                        attachmentUri = chatAttachmentUri,
                        isSending = isChatSending,
                        settings = settings,
                        strings = strings,
                        greetingText = greetingText,
                        cachedWeather = cachedWeather,
                        onRefreshWeather = vm::refreshWeatherIfPermitted,
                        onModeChange = { mode -> vm.setChatMode(mode, showFeedbackToast = true) },
                        onInputChange = vm::setChatInput,
                        onAttachmentChange = vm::setChatAttachment,
                        onSend = vm::sendChatMessage,
                        onToast = vm::showToast,
                        onSaveRecipeFromChat = vm::saveRecipeFromChatMessage,
                        onSaveCustomRecipe = vm::saveCustomFavoriteRecipe,
                        modifier = Modifier.weight(1f)
                    )
                }

                AppTab.MEAL -> Column(modifier = Modifier.fillMaxSize()) {
                    SecondaryBackHeader(
                        title = strings.mealTitle,
                        backLabel = strings.backBtnLabel,
                        onBack = { vm.selectTab(AppTab.TODAY) }
                    )
                    MealCalorieScreen(
                        imageUri = mealImageUri,
                        gramInput = mealGram,
                        hasOil = mealHasOil,
                        uiState = mealState,
                        settings = settings,
                        strings = strings,
                        onImageSelected = vm::setMealImage,
                        onGramChange = vm::setMealGram,
                        onOilToggle = vm::setMealHasOil,
                        onAnalyze = vm::runMealAnalysis,
                        onToast = vm::showToast,
                        modifier = Modifier.weight(1f)
                    )
                }

                AppTab.LABEL -> Column(modifier = Modifier.fillMaxSize()) {
                    SecondaryBackHeader(
                        title = strings.labelTitle,
                        backLabel = strings.backBtnLabel,
                        onBack = { vm.selectTab(AppTab.TODAY) }
                    )
                    LabelScannerScreen(
                        imageUri = labelImageUri,
                        gramInput = labelGram,
                        uiState = labelState,
                        settings = settings,
                        strings = strings,
                        onImageSelected = vm::setLabelImage,
                        onGramChange = vm::setLabelGram,
                        onAnalyze = vm::runLabelAnalysis,
                        onToast = vm::showToast,
                        modifier = Modifier.weight(1f)
                    )
                }

                AppTab.HISTORY -> Column(modifier = Modifier.fillMaxSize()) {
                    SecondaryBackHeader(
                        title = strings.historyTitle,
                        backLabel = strings.backBtnLabel,
                        onBack = { vm.selectTab(AppTab.SETTINGS) }
                    )
                    HistoryScreen(
                        items = historyItems,
                        completedLists = completedShoppingLists,
                        fastingHistory = fastingHistory,
                        retentionDays = settings.retentionDays,
                        language = settings.language,
                        strings = strings,
                        onDeleteItem = vm::deleteHistoryItem,
                        onClearAll = vm::clearAllHistory,
                        onDeleteCompletedList = vm::deleteCompletedShoppingList,
                        onClearCompletedLists = vm::clearCompletedShoppingLists,
                        onDeleteFastingEntry = vm::deleteFastingHistoryEntry,
                        onClearFastingHistory = vm::clearFastingHistory,
                        modifier = Modifier.weight(1f)
                    )
                }

                AppTab.LIST -> Column(modifier = Modifier.fillMaxSize()) {
                    SecondaryBackHeader(
                        title = strings.listSubTabShopping,
                        backLabel = strings.backBtnLabel,
                        onBack = { vm.selectTab(AppTab.TODAY) }
                    )
                    ShoppingAndPantryScreen(
                        subTab = listSubTab,
                        shoppingLists = shoppingLists,
                        allItems = allShoppingItems,
                        selectedListId = selectedListId,
                        pantryIngredients = pantryIngredients,
                        pantryRecipeState = pantryRecipeState,
                        language = settings.language,
                        strings = strings,
                        onSelectSubTab = vm::selectListSubTab,
                        onSelectList = vm::selectShoppingList,
                        onCreateList = vm::createShoppingList,
                        onDeleteLists = vm::deleteShoppingLists,
                        onAddItem = vm::addShoppingItem,
                        onToggleItem = vm::toggleShoppingItem,
                        onDeleteItem = vm::deleteShoppingItem,
                        onAddPantryIngredients = vm::addPantryIngredients,
                        onDeletePantryIngredient = vm::deletePantryIngredient,
                        onFindRecipeFromPantry = vm::findRecipeFromPantry,
                        onToast = vm::showToast,
                        modifier = Modifier.weight(1f)
                    )
                }

                AppTab.MARKET -> {
                    if (settings.marketModuleEnabled) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            SecondaryBackHeader(
                                title = strings.marketTitle,
                                backLabel = strings.backBtnLabel,
                                onBack = { vm.selectTab(AppTab.TODAY) }
                            )
                            MarketFinderScreen(
                                uiState = marketState,
                                districtQuery = districtQuery,
                                permissionDeniedOrUnavailable = locationDeniedOrUnavailable,
                                strings = strings,
                                onDistrictQueryChange = vm::setDistrictQuery,
                                onLocationPermissionResult = vm::onLocationPermissionResult,
                                onSearchByGps = vm::searchMarketsByGps,
                                onSearchByDistrict = vm::searchMarketsByDistrict,
                                onToast = vm::showToast,
                                modifier = Modifier
                                    .weight(1f)
                                    .navigationBarsPadding()
                                    .padding(bottom = 96.dp)
                            )
                        }
                    } else {
                        // Safe guard if Market module was disabled
                        vm.selectTab(AppTab.TODAY)
                    }
                }

                AppTab.SETTINGS -> Column(modifier = Modifier.fillMaxSize()) {
                    SecondaryBackHeader(
                        title = strings.navSettings,
                        backLabel = strings.backBtnLabel,
                        onBack = { vm.selectTab(AppTab.TODAY) }
                    )
                    SettingsScreen(
                        settings = settings,
                        goals = goals,
                        userProfile = userProfile,
                        strings = strings,
                        onLanguageChange = vm::setLanguage,
                        onThemeModeChange = vm::setThemeMode,
                        onSaveByokApiKey = vm::setByokApiKey,
                        onExportBackupJson = vm::exportBackupJson,
                        onImportBackupJson = vm::importBackupJson,
                        onCameraToggle = vm::setCameraEnabled,
                        onMicToggle = vm::setMicEnabled,
                        onRetentionChange = vm::setRetentionDays,
                        onMarketModuleToggle = vm::setMarketModuleEnabled,
                        onStepSensorToggle = vm::setStepSensorEnabled,
                        onAddStepsToBurnedToggle = vm::setAddStepsToBurnedCalories,
                        onSaveCalorieGoals = vm::saveCalorieGoals,
                        onUpdateProfile = vm::updateUserProfile,
                        onOpenHistory = { vm.selectTab(AppTab.HISTORY) },
                        onOpenPantry = vm::openPantryFromSettings,
                        onRestartCoachTour = vm::restartCoachTour,
                        onClearAllData = vm::clearAllLocalData,
                        onTempResetEntireApp = vm::resetEntireAppForTesting,
                        onApplyPromoCode = vm::applyPromoCode,
                        onToast = vm::showToast,
                        modifier = Modifier
                            .weight(1f)
                            .navigationBarsPadding()
                            .padding(bottom = 96.dp)
                    )
                }
            }

            // Floating translucent frosted-glass bottom navigation bar (auto-hides during active workouts, body scan & full-screen recipes)
            AnimatedVisibility(
                visible = currentTab != AppTab.BODY_SCAN && currentTab != AppTab.RECIPES && !(currentTab == AppTab.FITNESS && isWorkoutPlayerOpen),
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                FloatingGlassBottomBar(
                    currentTab = currentTab,
                    strings = strings,
                    onSelectTab = vm::selectTab,
                    onQuickAddClick = { showQuickAddSheet = true }
                )
            }
        }

        // Prominent top welcome banner when Patron / Developer Mode is activated
        AnimatedVisibility(
            visible = developerBannerMessage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 8.dp, start = 16.dp, end = 16.dp)
                .widthIn(max = 520.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.accent)
                    .padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = developerBannerMessage.orEmpty(),
                    color = Color.White,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 4.dp)
                )
                IconButton(onClick = vm::dismissDeveloperBanner) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Dismiss",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Crisp floating toast banner
        AnimatedVisibility(
            visible = activeToast != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 64.dp, start = 20.dp, end = 20.dp)
                .widthIn(max = 420.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(FInkDark)
                    .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = activeToast.orEmpty(),
                    color = FSurfaceWhite,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 6.dp)
                )
                IconButton(onClick = { activeToast = null }) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Dismiss",
                        tint = FSurfaceWhite,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Once-daily random sweet notification banner (symbol-free, no reminder CRUD screen)
        AnimatedVisibility(
            visible = dailySweetNotification != null && activeToast == null && !isOfflineOverlayVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 64.dp, start = 20.dp, end = 20.dp)
                .widthIn(max = 420.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SunYellowLight)
                    .border(1.5.dp, SunYellow, RoundedCornerShape(16.dp))
                    .padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = dailySweetNotification.orEmpty(),
                    color = FInkDark,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 17.sp,
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 4.dp)
                )
                IconButton(onClick = vm::dismissDailySweetNotification) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Dismiss daily note",
                        tint = FInkDark,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Full-screen interactive In-App Coach Tour Overlay
        if (activeTourStep != null) {
            val tourEatenKcal = remember(todayMeals) { todayMeals.filter { it.isEaten }.sumOf { it.calories } }
            CoachTourOverlay(
                visible = isCoachTourVisible,
                step = activeTourStep,
                stepIndex = coachTourStepIndex,
                totalSteps = tourSteps.size,
                language = settings.language,
                streakDays = streakDays,
                goals = goals,
                profile = userProfile,
                eatenKcal = tourEatenKcal,
                burnedKcal = stepBurnSummary.effectiveBurnedKcal,
                anchors = tourAnchors,
                onPrev = vm::prevCoachTourStep,
                onNext = { vm.nextCoachTourStep(tourSteps.size) },
                onDismiss = vm::dismissCoachTour
            )
        }

        // Full-screen blue Wi-Fi offline overlay (preserves all local data)
        OfflineOverlay(
            visible = isOfflineOverlayVisible,
            strings = strings,
            onRetry = vm::retryConnectivity
        )
    }
        }

        if (showQuickAddSheet) {
            QuickAddSheet(
                strings = strings,
                language = settings.language,
                marketModuleEnabled = settings.marketModuleEnabled,
                profile = userProfile,
                calorieDoneToday = programCalorieDoneDates.contains(todayKey),
                workoutDoneToday = programWorkoutDoneDates.contains(todayKey),
                onDismiss = { showQuickAddSheet = false },
                onOpenProgram = { vm.selectTab(AppTab.PROGRAM) },
                onScanMeal = { vm.selectTab(AppTab.MEAL) },
                onScanLabel = { vm.selectTab(AppTab.LABEL) },
                onOpenFasting = { vm.selectTab(AppTab.FASTING) },
                onAddWater250 = { vm.addWaterMl(250) },
                onOpenFitness = { vm.selectTab(AppTab.FITNESS) },
                onOpenProgress = { vm.selectTab(AppTab.PROGRESS) },
                onOpenList = { vm.selectTab(AppTab.LIST) },
                onOpenPantry = vm::openPantryFromSettings,
                onOpenMarket = { vm.selectTab(AppTab.MARKET) },
                onOpenBodyScan = { vm.selectTab(AppTab.BODY_SCAN) },
                onOpenRecipes = { vm.selectTab(AppTab.RECIPES) }
            )
        }
    }
    }
}

@Composable
private fun SecondaryBackHeader(
    title: String,
    backLabel: String,
    onBack: () -> Unit
) {
    val palette = LocalFKaloriPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        IconButton(
            onClick = onBack
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = backLabel,
                tint = palette.ink
            )
        }
        Text(
            text = title,
            fontSize = 19.sp,
            fontWeight = FontWeight.ExtraBold,
            color = palette.ink
        )
    }
}
