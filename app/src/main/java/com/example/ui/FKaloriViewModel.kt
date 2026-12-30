package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.BadgesRepository
import com.example.data.CachedWeather
import com.example.data.CompletedShoppingListEntity
import com.example.data.DailySweetNotifications
import com.example.data.GeminiApiException
import com.example.data.GeminiApiService
import com.example.data.GeminiErrorKind
import com.example.data.LocationHelper
import com.example.data.MarketFinderException
import com.example.data.MarketFinderService
import com.example.data.NetworkMonitor
import com.example.data.PantryIngredientEntity
import com.example.data.ScanHistoryEntity
import com.example.data.ScanHistoryRepository
import com.example.data.SettingsRepository
import com.example.data.ShoppingAndPantryRepository
import com.example.data.ShoppingItemEntity
import com.example.data.ShoppingListEntity
import com.example.data.StepCounterManager
import com.example.data.WeatherService
import com.example.data.DailyMealEntity
import com.example.data.WeightEntryEntity
import com.example.data.WellnessRepository
import com.example.data.WorkoutEntity
import com.example.model.AnalysisUiState
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.model.AppTab
import com.example.model.AppThemeMode
import com.example.model.BodyScanEstimator
import com.example.model.BodyScanResult
import com.example.model.ChatMessage
import com.example.model.ChatMode
import com.example.model.CoachContext
import com.example.model.CustomExercise
import com.example.model.DailyGoals
import com.example.model.FastingHistoryEntry
import com.example.model.FastingPlan
import com.example.model.FastingState
import com.example.model.GoalCalculator
import com.example.model.ListSubTab
import com.example.model.MarketFinderUiState
import com.example.model.PantryRecipeUiState
import com.example.model.PlannedWorkoutItem
import com.example.model.PromoCodeManager
import com.example.model.PromoCodeResult
import com.example.model.RecipeCatalogItem
import com.example.model.RecipesCatalog
import com.example.model.StepBurnCalculator
import com.example.model.StepBurnSummary
import com.example.model.StepSensorStatus
import com.example.model.UserProfile
import com.example.ui.i18n.stringsFor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class FKaloriViewModel(application: Application) : AndroidViewModel(application) {
    private val settingsRepo = SettingsRepository(application)
    private val db = AppDatabase.getInstance(application)
    private val historyRepo = ScanHistoryRepository(db.scanHistoryDao())
    private val shoppingRepo = ShoppingAndPantryRepository(db.shoppingAndPantryDao())
    private val wellnessRepo = WellnessRepository(db.wellnessDao())
    private val badgesRepo = BadgesRepository(application)
    private val geminiService = GeminiApiService()
    private val marketFinderService = MarketFinderService()
    private val weatherService = WeatherService()
    private val networkMonitor = NetworkMonitor(application)

    // Weather & time-based greeting (cached silently; never triggers offline overlay on failure)
    private val _cachedWeather = MutableStateFlow<CachedWeather?>(settingsRepo.getCachedWeather())
    val cachedWeather: StateFlow<CachedWeather?> = _cachedWeather.asStateFlow()

    private val _greetingText = MutableStateFlow(WeatherService.greetingForCurrentTime())
    val greetingText: StateFlow<String> = _greetingText.asStateFlow()

    // Once-daily random sweet notification (30 symbol-free Turkish sentences)
    private val _dailySweetNotification = MutableStateFlow<String?>(null)
    val dailySweetNotification: StateFlow<String?> = _dailySweetNotification.asStateFlow()

    private val _networkErrorActive = MutableStateFlow(false)
    val isOfflineOverlayVisible: StateFlow<Boolean> = combine(
        networkMonitor.isOnline,
        _networkErrorActive
    ) { isOnline, hasNetworkError ->
        !isOnline || hasNetworkError
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = !networkMonitor.isOnline.value
    )

    // Market Bul state
    private val _marketState = MutableStateFlow<MarketFinderUiState>(MarketFinderUiState.Idle)
    val marketState: StateFlow<MarketFinderUiState> = _marketState.asStateFlow()
    private val _districtQuery = MutableStateFlow("")
    val districtQuery: StateFlow<String> = _districtQuery.asStateFlow()
    private val _locationDeniedOrUnavailable = MutableStateFlow(false)
    val locationDeniedOrUnavailable: StateFlow<Boolean> = _locationDeniedOrUnavailable.asStateFlow()
    private var lastSearchWasDistrict = false

    val settings: StateFlow<AppSettings> = settingsRepo.settings
    val goals: StateFlow<DailyGoals> = settingsRepo.goals
    val fastingState: StateFlow<FastingState> = settingsRepo.fastingState
    val fastingHistory: StateFlow<List<FastingHistoryEntry>> = settingsRepo.fastingHistory
    val workoutPlan: StateFlow<List<PlannedWorkoutItem>> = settingsRepo.workoutPlan
    val streakDays: StateFlow<Int> = settingsRepo.streakDays
    val todayWaterMl: StateFlow<Int> = settingsRepo.todayWaterMl
    val userProfile: StateFlow<UserProfile> = settingsRepo.userProfile
    val unlockedBadges: StateFlow<Map<Int, Long>> = badgesRepo.unlockedBadges
    val customExercises: StateFlow<List<CustomExercise>> = settingsRepo.customExercises
    val exerciseImageSlots: StateFlow<Map<String, String>> = settingsRepo.exerciseImageSlots
    val bodyScanResult: StateFlow<BodyScanResult?> = settingsRepo.bodyScanResult
    val favoriteRecipeIds: StateFlow<Set<String>> = settingsRepo.favoriteRecipeIds
    val customFavoriteRecipes: StateFlow<List<RecipeCatalogItem>> = settingsRepo.customFavoriteRecipes
    val programCalorieDoneDates: StateFlow<Set<String>> = settingsRepo.programCalorieDoneDates
    val programWorkoutDoneDates: StateFlow<Set<String>> = settingsRepo.programWorkoutDoneDates

    private val _developerBannerMessage = MutableStateFlow<String?>(null)
    val developerBannerMessage: StateFlow<String?> = _developerBannerMessage.asStateFlow()

    val todayMeals: StateFlow<List<DailyMealEntity>> = wellnessRepo
        .observeMealsForDate(SettingsRepository.todayDateKey())
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val todayWorkouts: StateFlow<List<WorkoutEntity>> = wellnessRepo
        .observeWorkoutsForDate(SettingsRepository.todayDateKey())
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val weightEntries: StateFlow<List<WeightEntryEntity>> = wellnessRepo
        .observeAllWeightEntries()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _stepSensorStatus = MutableStateFlow(StepSensorStatus.MANUAL)
    val stepSensorStatus: StateFlow<StepSensorStatus> = _stepSensorStatus.asStateFlow()

    private val stepCounterManager = StepCounterManager(
        context = application,
        settingsRepo = settingsRepo,
        onStatusChanged = { status ->
            _stepSensorStatus.value = status
        }
    )

    val stepBurnSummary: StateFlow<StepBurnSummary> = combine(
        settingsRepo.todayManualSteps,
        settingsRepo.todaySensorSteps,
        todayWorkouts,
        settings
    ) { manualSteps, sensorSteps, workouts, appSettings ->
        val totalSteps = (manualSteps + sensorSteps).coerceAtLeast(0)
        StepBurnCalculator.compute(
            totalSteps = totalSteps,
            workoutNameAndKcal = workouts.map { it.name to it.burnedKcal },
            addStepsToBurned = appSettings.addStepsToBurnedCalories
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StepBurnCalculator.compute(
            totalSteps = settingsRepo.todayManualSteps.value + settingsRepo.todaySensorSteps.value,
            workoutNameAndKcal = emptyList(),
            addStepsToBurned = settings.value.addStepsToBurnedCalories
        )
    )

    val historyItems: StateFlow<List<ScanHistoryEntity>> = historyRepo.history
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Shopping Lists & Completed (24h) & Pantry
    val shoppingLists: StateFlow<List<ShoppingListEntity>> = shoppingRepo.lists
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allShoppingItems: StateFlow<List<ShoppingItemEntity>> = shoppingRepo.allItems
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val completedShoppingLists: StateFlow<List<CompletedShoppingListEntity>> = shoppingRepo.completedLists
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val pantryIngredients: StateFlow<List<PantryIngredientEntity>> = shoppingRepo.pantryIngredients
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _listSubTab = MutableStateFlow(ListSubTab.SHOPPING)
    val listSubTab: StateFlow<ListSubTab> = _listSubTab.asStateFlow()

    private val _selectedListId = MutableStateFlow<Long?>(null)
    val selectedListId: StateFlow<Long?> = _selectedListId.asStateFlow()

    private val _pantryRecipeState = MutableStateFlow<PantryRecipeUiState>(PantryRecipeUiState.Idle)
    val pantryRecipeState: StateFlow<PantryRecipeUiState> = _pantryRecipeState.asStateFlow()

    private val completionJobs = mutableMapOf<Long, Job>()

    private val _currentTab = MutableStateFlow(AppTab.TODAY)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _chatMode = MutableStateFlow(ChatMode.CALORIE)
    val chatMode: StateFlow<ChatMode> = _chatMode.asStateFlow()

    // Food Label Scanner State (object/barcode scanner removed)
    private val _labelImageUri = MutableStateFlow<Uri?>(null)
    val labelImageUri: StateFlow<Uri?> = _labelImageUri.asStateFlow()
    private val _labelGramInput = MutableStateFlow("")
    val labelGramInput: StateFlow<String> = _labelGramInput.asStateFlow()
    private val _labelState = MutableStateFlow<AnalysisUiState>(AnalysisUiState.Idle)
    val labelState: StateFlow<AnalysisUiState> = _labelState.asStateFlow()

    // Meal Calorie State (includes exclusive oil toggle)
    private val _mealImageUri = MutableStateFlow<Uri?>(null)
    val mealImageUri: StateFlow<Uri?> = _mealImageUri.asStateFlow()
    private val _mealGramInput = MutableStateFlow("")
    val mealGramInput: StateFlow<String> = _mealGramInput.asStateFlow()
    private val _mealHasOil = MutableStateFlow(false)
    val mealHasOil: StateFlow<Boolean> = _mealHasOil.asStateFlow()
    private val _mealState = MutableStateFlow<AnalysisUiState>(AnalysisUiState.Idle)
    val mealState: StateFlow<AnalysisUiState> = _mealState.asStateFlow()

    // Chat State (separate histories per mode so Kalori and Tarif stay distinct and crisp)
    private val _messagesByMode = MutableStateFlow(createInitialMessages(settings.value.language))
    val chatMessages: StateFlow<List<ChatMessage>> = combine(_chatMode, _messagesByMode) { mode, map ->
        map[mode].orEmpty()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = _messagesByMode.value[ChatMode.CALORIE].orEmpty()
    )

    private val _chatInput = MutableStateFlow("")
    val chatInput: StateFlow<String> = _chatInput.asStateFlow()
    private val _chatAttachmentUri = MutableStateFlow<Uri?>(null)
    val chatAttachmentUri: StateFlow<Uri?> = _chatAttachmentUri.asStateFlow()
    private val _isChatSending = MutableStateFlow(false)
    val isChatSending: StateFlow<Boolean> = _isChatSending.asStateFlow()

    // Transient toast events
    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    init {
        geminiService.byokApiKeyOverride = settings.value.byokApiKey
        purgeExpiredHistory()
        viewModelScope.launch {
            shoppingRepo.purgeExpiredCompletedLists()
            val defaultName = stringsFor(settings.value.language).shoppingDefaultListName
            shoppingRepo.ensureDefaultListIfNeeded(
                alreadySeeded = settingsRepo.isShoppingSeeded(),
                defaultName = defaultName,
                onSeeded = { settingsRepo.markShoppingSeeded() }
            )
        }
        viewModelScope.launch {
            shoppingLists.collect { lists ->
                val currentSelected = _selectedListId.value
                if (currentSelected == null || lists.none { it.id == currentSelected }) {
                    _selectedListId.value = lists.firstOrNull()?.id
                }
            }
        }
        // Automatically dismiss the offline overlay once internet connectivity returns
        viewModelScope.launch {
            networkMonitor.isOnline.collect { online ->
                if (online && _networkErrorActive.value) {
                    _networkErrorActive.value = false
                }
            }
        }
        // Trigger once-daily sweet notification and refresh greeting/weather
        checkAndShowDailySweetNotification()
        refreshWeatherIfPermitted()
        // Evaluate streak badges and emit symbol-free unlock notifications
        badgesRepo.evaluateStreak(streakDays.value)
        viewModelScope.launch {
            badgesRepo.newlyUnlocked.collect { badge ->
                val announcement = if (settings.value.language == AppLanguage.TR) {
                    "Tebrikler, ${badge.title} rozetini kazandınız."
                } else {
                    "Congratulations, you unlocked the ${badge.title} badge."
                }
                showToast(GeminiApiService.cleanForTts(announcement))
            }
        }
        // Only start optional phone step sensor after initial render if user explicitly enabled it
        if (settings.value.stepSensorEnabled) {
            viewModelScope.launch {
                delay(600L)
                if (settings.value.stepSensorEnabled) {
                    stepCounterManager.start()
                }
            }
        }
    }

    private fun checkAndShowDailySweetNotification() {
        val today = DailySweetNotifications.todayKey()
        if (settingsRepo.getLastDailyNotifDate() == today) return
        val prevIdx = settingsRepo.getLastDailyNotifIndex()
        val chosenIdx = DailySweetNotifications.pickRandomIndex(prevIdx)
        val cleanText = GeminiApiService.cleanForTts(DailySweetNotifications.POOL[chosenIdx])
        settingsRepo.markDailyNotifShown(today, chosenIdx)
        _dailySweetNotification.value = cleanText
    }

    fun dismissDailySweetNotification() {
        _dailySweetNotification.value = null
    }

    fun refreshGreeting() {
        _greetingText.value = WeatherService.greetingForCurrentTime()
    }

    fun refreshWeatherIfPermitted() {
        refreshGreeting()
        if (!LocationHelper.hasLocationPermission(getApplication())) return
        viewModelScope.launch {
            val coords = LocationHelper.getCurrentCoordinates(getApplication()) ?: return@launch
            val fresh = weatherService.fetchWeather(coords.latitude, coords.longitude)
            if (fresh != null) {
                settingsRepo.saveCachedWeather(fresh)
                _cachedWeather.value = fresh
            }
        }
    }

    override fun onCleared() {
        stepCounterManager.stop()
        networkMonitor.unregister()
        super.onCleared()
    }

    private fun handlePotentialNetworkError(error: Throwable) {
        if (error is GeminiApiException &&
            (error.kind == GeminiErrorKind.NETWORK_DNS || error.kind == GeminiErrorKind.NETWORK_CONNECTION)
        ) {
            _networkErrorActive.value = true
        }
        if (error is MarketFinderException && error.isNetworkError) {
            _networkErrorActive.value = true
        }
    }

    fun retryConnectivity() {
        val online = networkMonitor.refresh()
        if (!online) {
            showToast(stringsFor(settings.value.language).offlineStillOfflineToast)
            return
        }
        _networkErrorActive.value = false
        if (_currentTab.value == AppTab.MARKET) {
            if (lastSearchWasDistrict && _districtQuery.value.isNotBlank()) {
                searchMarketsByDistrict()
            } else if (LocationHelper.hasLocationPermission(getApplication())) {
                searchMarketsByGps()
            }
        }
    }

    // Market Bul actions
    fun setDistrictQuery(query: String) {
        _districtQuery.value = query
    }

    fun onLocationPermissionResult(granted: Boolean) {
        if (granted) {
            _locationDeniedOrUnavailable.value = false
            searchMarketsByGps()
            refreshWeatherIfPermitted()
        } else {
            _locationDeniedOrUnavailable.value = true
            _marketState.value = MarketFinderUiState.Idle
        }
    }

    fun searchMarketsByGps() {
        val language = settings.value.language
        lastSearchWasDistrict = false
        viewModelScope.launch {
            _marketState.value = MarketFinderUiState.Locating
            val coords = LocationHelper.getCurrentCoordinates(getApplication())
            if (coords == null) {
                _locationDeniedOrUnavailable.value = true
                _marketState.value = MarketFinderUiState.Idle
                return@launch
            }
            _locationDeniedOrUnavailable.value = false
            _marketState.value = MarketFinderUiState.Loading
            try {
                val results = marketFinderService.findNearbyMarkets(
                    latitude = coords.latitude,
                    longitude = coords.longitude,
                    language = language,
                    radiusMeters = MarketFinderService.MAX_RADIUS_M
                )
                val label = if (language == AppLanguage.TR) "Mevcut Konumunuz" else "Your Location"
                _marketState.value = MarketFinderUiState.Success(
                    locationLabel = label,
                    latitude = coords.latitude,
                    longitude = coords.longitude,
                    accuracyMeters = coords.accuracyMeters,
                    markets = results,
                    usedManualDistrict = false
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handlePotentialNetworkError(e)
                val msg = e.message?.takeIf { it.isNotBlank() } ?: e::class.java.simpleName
                _marketState.value = MarketFinderUiState.Error(
                    message = msg,
                    isNetworkError = e is MarketFinderException && e.isNetworkError
                )
            }
        }
    }

    fun searchMarketsByDistrict() {
        val query = _districtQuery.value.trim()
        val language = settings.value.language
        if (query.isEmpty()) {
            showToast(
                if (language == AppLanguage.TR) "Lütfen ilçe veya semt adı girin."
                else "Please enter a district or neighborhood."
            )
            return
        }
        lastSearchWasDistrict = true
        viewModelScope.launch {
            _marketState.value = MarketFinderUiState.Loading
            try {
                val geo = marketFinderService.geocodeDistrict(query, language)
                val results = marketFinderService.findNearbyMarkets(
                    latitude = geo.latitude,
                    longitude = geo.longitude,
                    language = language,
                    radiusMeters = MarketFinderService.MAX_RADIUS_M
                )
                _marketState.value = MarketFinderUiState.Success(
                    locationLabel = geo.displayLabel,
                    latitude = geo.latitude,
                    longitude = geo.longitude,
                    accuracyMeters = null,
                    markets = results,
                    usedManualDistrict = true
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handlePotentialNetworkError(e)
                val msg = e.message?.takeIf { it.isNotBlank() } ?: e::class.java.simpleName
                _marketState.value = MarketFinderUiState.Error(
                    message = msg,
                    isNetworkError = e is MarketFinderException && e.isNetworkError
                )
            }
        }
    }

    private fun createGreeting(language: AppLanguage, mode: ChatMode): ChatMessage {
        val userName = settingsRepo.userProfile.value.name.trim()
        val rawText = if (language == AppLanguage.TR) {
            if (userName.isNotEmpty()) {
                if (mode == ChatMode.CALORIE) {
                    "Merhaba $userName, bugün kalori, su, spor ve oruç hedeflerinde sana nasıl yardımcı olabilirim?"
                } else {
                    "Merhaba $userName, tarif modundayım. Elindeki malzemeleri söyle, sana dengeli ve pratik bir tarif hazırlayayım."
                }
            } else {
                val strings = stringsFor(language)
                if (mode == ChatMode.CALORIE) strings.chatInitialGreeting else strings.chatInitialGreetingRecipe
            }
        } else {
            if (userName.isNotEmpty()) {
                if (mode == ChatMode.CALORIE) {
                    "Hello $userName, how can I help you with your calories, water, workouts, and fasting today?"
                } else {
                    "Hello $userName, I am in Recipe mode. Share your ingredients and I will suggest a balanced recipe."
                }
            } else {
                val strings = stringsFor(language)
                if (mode == ChatMode.CALORIE) strings.chatInitialGreeting else strings.chatInitialGreetingRecipe
            }
        }
        return ChatMessage(
            id = "greeting_${mode.name.lowercase()}_${language.code}",
            isUser = false,
            text = GeminiApiService.cleanForTts(rawText)
        )
    }

    private fun refreshInitialGreetingsIfUntouched() {
        val lang = settings.value.language
        val currentMap = _messagesByMode.value
        _messagesByMode.value = currentMap.mapValues { (mode, list) ->
            if (list.size == 1 && !list.first().isUser) {
                listOf(createGreeting(lang, mode))
            } else {
                list
            }
        }
    }

    private val _isCoachTourVisible = MutableStateFlow(false)
    val isCoachTourVisible: StateFlow<Boolean> = _isCoachTourVisible.asStateFlow()

    private val _coachTourStepIndex = MutableStateFlow(0)
    val coachTourStepIndex: StateFlow<Int> = _coachTourStepIndex.asStateFlow()

    fun completeOnboarding(profile: UserProfile) {
        saveProfileAndApplyGoals(profile, isOnboarding = true)
        settingsRepo.setCoachTourCompleted(false)
        _currentTab.value = AppTab.TODAY
        _coachTourStepIndex.value = 0
        _isCoachTourVisible.value = true
    }

    fun restartCoachTour() {
        _currentTab.value = AppTab.TODAY
        _coachTourStepIndex.value = 0
        _isCoachTourVisible.value = true
    }

    fun dismissCoachTour() {
        _isCoachTourVisible.value = false
        settingsRepo.setCoachTourCompleted(true)
        _currentTab.value = AppTab.TODAY
    }

    fun nextCoachTourStep(totalSteps: Int) {
        val next = _coachTourStepIndex.value + 1
        if (next >= totalSteps) {
            dismissCoachTour()
        } else {
            _coachTourStepIndex.value = next
        }
    }

    fun prevCoachTourStep() {
        if (_coachTourStepIndex.value > 0) {
            _coachTourStepIndex.value -= 1
        }
    }

    fun updateUserProfile(profile: UserProfile) {
        saveProfileAndApplyGoals(profile, isOnboarding = false)
    }

    private fun saveProfileAndApplyGoals(profile: UserProfile, isOnboarding: Boolean) {
        val prelimProfile = profile.copy(
            name = profile.name.trim(),
            weightKg = profile.weightKg.coerceIn(30f, 250f),
            heightCm = profile.heightCm.coerceIn(100, 240),
            age = profile.age.coerceIn(12, 110),
            targetWeightKg = profile.targetWeightKg.coerceIn(30f, 250f),
            isCompleted = true
        )
        val calculated = GoalCalculator.calculate(prelimProfile)
        val safeProfile = prelimProfile.copy(
            programTotalDays = if (profile.programTotalDays > 0 && !isOnboarding) profile.programTotalDays else calculated.estimatedDays,
            programStartDateKey = profile.programStartDateKey.ifBlank { SettingsRepository.todayDateKey() }
        )
        settingsRepo.saveUserProfile(safeProfile)
        if (isOnboarding) {
            val prefPlan = FastingPlan.fromKey(safeProfile.preferredFastingPlan)
            settingsRepo.saveFastingState(
                fastingState.value.copy(
                    plan = prefPlan,
                    durationHours = prefPlan.defaultFastingHours
                )
            )
        }

        settingsRepo.saveDailyGoals(
            goals.value.copy(
                calorieGoal = calculated.calorieGoal,
                carbGoalG = calculated.carbGoalG,
                proteinGoalG = calculated.proteinGoalG,
                fatGoalG = calculated.fatGoalG,
                waterGoalMl = calculated.waterGoalMl,
                targetWeightKg = safeProfile.targetWeightKg
            )
        )

        viewModelScope.launch {
            val note = if (settings.value.language == AppLanguage.TR) {
                if (isOnboarding) "Başlangıç ölçümü" else "Profil güncellemesi"
            } else {
                if (isOnboarding) "Initial measurement" else "Profile update"
            }
            val newTotalCount = weightEntries.value.size + 1
            wellnessRepo.logWeight(safeProfile.weightKg, note)
            badgesRepo.onWeightLogged(safeProfile.weightKg, safeProfile.targetWeightKg, newTotalCount)
        }

        refreshInitialGreetingsIfUntouched()
        val toast = if (settings.value.language == AppLanguage.TR) {
            if (isOnboarding) {
                "Hoş geldin ${safeProfile.name}. Günlük hedefin ${calculated.calorieGoal} kcal olarak ayarlandı."
            } else {
                "Profil güncellendi. Yeni hedefin ${calculated.calorieGoal} kcal."
            }
        } else {
            if (isOnboarding) {
                "Welcome ${safeProfile.name}. Your daily target is set to ${calculated.calorieGoal} kcal."
            } else {
                "Profile updated. New daily target is ${calculated.calorieGoal} kcal."
            }
        }
        showToast(GeminiApiService.cleanForTts(toast))
    }

    private fun createInitialMessages(language: AppLanguage): Map<ChatMode, List<ChatMessage>> = mapOf(
        ChatMode.CALORIE to listOf(createGreeting(language, ChatMode.CALORIE)),
        ChatMode.RECIPE to listOf(createGreeting(language, ChatMode.RECIPE))
    )

    private fun appendMessage(mode: ChatMode, message: ChatMessage) {
        val currentMap = _messagesByMode.value
        val updatedList = currentMap[mode].orEmpty() + message
        _messagesByMode.value = currentMap + (mode to updatedList)
    }

    fun showToast(message: String) {
        _toastMessage.tryEmit(message)
    }

    fun selectTab(tab: AppTab) {
        if (tab == AppTab.MARKET && !settings.value.marketModuleEnabled) {
            return
        }
        _currentTab.value = tab
        if (tab == AppTab.HISTORY || tab == AppTab.LIST) {
            purgeExpiredHistory()
        }
        if (tab == AppTab.PROGRAM) {
            badgesRepo.onProgramOpened(
                completedDaysCount = maxOf(
                    programCalorieDoneDates.value.size,
                    programWorkoutDoneDates.value.size
                )
            )
        }
        if (tab == AppTab.AI_CHAT || tab == AppTab.TODAY) {
            refreshGreeting()
            settingsRepo.refreshTodayWaterIfDayChanged()
        }
    }

    fun selectListSubTab(subTab: ListSubTab) {
        _listSubTab.value = subTab
    }

    fun openPantryFromSettings() {
        _listSubTab.value = ListSubTab.PANTRY
        _currentTab.value = AppTab.LIST
    }

    fun selectShoppingList(listId: Long) {
        _selectedListId.value = listId
    }

    fun setChatMode(mode: ChatMode, showFeedbackToast: Boolean = false) {
        if (_chatMode.value == mode) return
        _chatMode.value = mode
        if (_currentTab.value != AppTab.AI_CHAT) {
            _currentTab.value = AppTab.AI_CHAT
        }
        if (showFeedbackToast) {
            val strings = stringsFor(settings.value.language)
            showToast(if (mode == ChatMode.CALORIE) strings.modeSwitchedToCalorie else strings.modeSwitchedToRecipe)
        }
    }

    // Food Label Scanner actions
    fun setLabelImage(uri: Uri?) {
        _labelImageUri.value = uri
    }

    fun setLabelGram(value: String) {
        _labelGramInput.value = value.filter { it.isDigit() }.take(5)
    }

    fun runLabelAnalysis() {
        val strings = stringsFor(settings.value.language)
        val uri = _labelImageUri.value
        if (uri == null) {
            showToast(strings.labelPhotoRequired)
            return
        }
        val gram = _labelGramInput.value.toIntOrNull()?.takeIf { it > 0 }
        viewModelScope.launch {
            _labelState.value = AnalysisUiState.Loading
            try {
                val result = geminiService.analyzeLabel(
                    context = getApplication(),
                    imageUri = uri,
                    gramOverride = gram,
                    language = settings.value.language
                )
                _labelState.value = AnalysisUiState.Success(result)
                historyRepo.saveAnalysis(result, settings.value.retentionDays)
                badgesRepo.onLabelScanned()
                showToast(strings.analysisSavedToast)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handlePotentialNetworkError(e)
                val errorText = e.message?.takeIf { it.isNotBlank() } ?: e::class.java.simpleName
                _labelState.value = AnalysisUiState.Error(errorText)
                showToast(errorText.lineSequence().firstOrNull().orEmpty())
            }
        }
    }

    // Wellness: Goals, Water, Fasting, Meals, Workouts, Weight
    fun saveCalorieGoals(calorieGoal: Int, carbGoalG: Int, proteinGoalG: Int, fatGoalG: Int) {
        settingsRepo.saveDailyGoals(
            goals.value.copy(
                calorieGoal = calorieGoal,
                carbGoalG = carbGoalG,
                proteinGoalG = proteinGoalG,
                fatGoalG = fatGoalG
            )
        )
        badgesRepo.onCustomCalorieGoalSaved()
        syncTodayCalorieGoalStatus(calorieGoalOverride = calorieGoal)
        showToast(stringsFor(settings.value.language).goalsSavedToast)
    }

    fun addWaterMl(deltaMl: Int) {
        settingsRepo.addWaterMl(deltaMl)
        badgesRepo.onWaterUpdated(
            todayWaterMl = todayWaterMl.value,
            waterGoalMl = goals.value.waterGoalMl,
            reminderEnabled = goals.value.waterReminderEnabled
        )
        showToast(stringsFor(settings.value.language).waterAddedToast(deltaMl))
    }

    fun updateWaterGoalMl(goalMl: Int) {
        settingsRepo.setWaterGoalMl(goalMl)
        badgesRepo.onWaterUpdated(
            todayWaterMl = todayWaterMl.value,
            waterGoalMl = goalMl,
            reminderEnabled = goals.value.waterReminderEnabled
        )
        showToast(stringsFor(settings.value.language).goalsSavedToast)
    }

    fun setWaterReminder(enabled: Boolean, hours: Int) {
        settingsRepo.setWaterReminder(enabled, hours)
        badgesRepo.onWaterUpdated(
            todayWaterMl = todayWaterMl.value,
            waterGoalMl = goals.value.waterGoalMl,
            reminderEnabled = enabled
        )
    }

    fun saveFastingState(state: FastingState) {
        val prev = fastingState.value
        settingsRepo.saveFastingState(state)
        if (state.plan != prev.plan || state.durationHours != prev.durationHours || state.lastMealHour != prev.lastMealHour) {
            badgesRepo.onCustomFastingSaved()
        }
    }

    fun toggleFastingActive() {
        val current = fastingState.value
        val strings = stringsFor(settings.value.language)
        if (current.isActive) {
            val now = System.currentTimeMillis()
            val elapsedMillis = (now - current.startedAtMillis).coerceAtLeast(0L)
            if (current.startedAtMillis > 0L) {
                val elapsedMinutes = (elapsedMillis / 60_000L).toInt()
                val completedTarget = elapsedMillis >= current.durationHours * 3_600_000L
                settingsRepo.addFastingHistoryEntry(
                    FastingHistoryEntry(
                        id = now,
                        planLabel = current.plan.label,
                        targetHours = current.durationHours,
                        startedAtMillis = current.startedAtMillis,
                        endedAtMillis = now,
                        elapsedMinutes = elapsedMinutes,
                        completedTarget = completedTarget
                    )
                )
                if (elapsedMillis >= 60_000L) {
                    val elapsedHours = (elapsedMillis / 3600_000L).toInt()
                    badgesRepo.onFastingCompleted(elapsedHours, current.plan.key)
                }
            }
            settingsRepo.saveFastingState(current.copy(isActive = false, startedAtMillis = 0L))
            showToast(strings.fastingStoppedToast)
        } else {
            settingsRepo.saveFastingState(
                current.copy(isActive = true, startedAtMillis = System.currentTimeMillis())
            )
            showToast(strings.fastingStartedToast)
        }
    }

    fun deleteFastingHistoryEntry(id: Long) {
        settingsRepo.deleteFastingHistoryEntry(id)
    }

    fun clearFastingHistory() {
        settingsRepo.clearFastingHistory()
    }

    fun toggleMealEaten(mealId: Long, isEaten: Boolean) {
        viewModelScope.launch {
            wellnessRepo.setMealEaten(mealId, isEaten)
            val currentMeals = todayMeals.value
            val target = currentMeals.firstOrNull { it.id == mealId }
            val updatedEaten = currentMeals.filter { meal ->
                if (meal.id == mealId) isEaten else meal.isEaten
            }
            val g = goals.value
            badgesRepo.onMealLoggedOrEaten(
                mealName = target?.name.orEmpty(),
                calories = target?.calories ?: 0,
                isEaten = isEaten,
                todayEatenKcal = updatedEaten.sumOf { it.calories },
                todayCarbsG = updatedEaten.sumOf { it.carbsG },
                todayProteinG = updatedEaten.sumOf { it.proteinG },
                todayFatG = updatedEaten.sumOf { it.fatG },
                calorieGoal = g.calorieGoal,
                carbGoalG = g.carbGoalG,
                proteinGoalG = g.proteinGoalG,
                fatGoalG = g.fatGoalG,
                lastMealHour = fastingState.value.lastMealHour
            )
            syncTodayCalorieGoalStatus(eatenKcalOverride = updatedEaten.sumOf { it.calories })
        }
    }

    fun deleteDailyMeal(mealId: Long) {
        viewModelScope.launch {
            wellnessRepo.deleteMeal(mealId)
            val remainingEaten = todayMeals.value.filter { it.id != mealId && it.isEaten }.sumOf { it.calories }
            syncTodayCalorieGoalStatus(eatenKcalOverride = remainingEaten)
        }
    }

    fun addManualMeal(
        name: String,
        portion: String,
        calories: Int,
        carbsG: Int,
        proteinG: Int,
        fatG: Int,
        isEaten: Boolean
    ) {
        viewModelScope.launch {
            wellnessRepo.logManualMeal(name, portion, calories, carbsG, proteinG, fatG, isEaten)
            val currentEaten = todayMeals.value.filter { it.isEaten }
            val g = goals.value
            badgesRepo.onMealLoggedOrEaten(
                mealName = name,
                calories = calories,
                isEaten = isEaten,
                todayEatenKcal = currentEaten.sumOf { it.calories } + if (isEaten) calories else 0,
                todayCarbsG = currentEaten.sumOf { it.carbsG } + if (isEaten) carbsG else 0,
                todayProteinG = currentEaten.sumOf { it.proteinG } + if (isEaten) proteinG else 0,
                todayFatG = currentEaten.sumOf { it.fatG } + if (isEaten) fatG else 0,
                calorieGoal = g.calorieGoal,
                carbGoalG = g.carbGoalG,
                proteinGoalG = g.proteinGoalG,
                fatGoalG = g.fatGoalG,
                lastMealHour = fastingState.value.lastMealHour
            )
            val nextEaten = currentEaten.sumOf { it.calories } + if (isEaten) calories else 0
            syncTodayCalorieGoalStatus(eatenKcalOverride = nextEaten)
            showToast(stringsFor(settings.value.language).mealAddedToTodayToast)
        }
    }

    private fun syncTodayCalorieGoalStatus(
        eatenKcalOverride: Int? = null,
        calorieGoalOverride: Int? = null
    ) {
        val eatenKcal = eatenKcalOverride ?: todayMeals.value.filter { it.isEaten }.sumOf { it.calories }
        val goal = calorieGoalOverride ?: goals.value.calorieGoal
        settingsRepo.setProgramCalorieDone(
            SettingsRepository.todayDateKey(),
            goal > 0 && eatenKcal >= goal
        )
    }

    fun addWorkout(name: String, durationMinutes: Int, burnedKcal: Int) {
        viewModelScope.launch {
            wellnessRepo.logWorkout(name, durationMinutes, burnedKcal)
            badgesRepo.onWorkoutLogged(burnedKcal, workoutName = name, durationMinutes = durationMinutes)
            settingsRepo.setProgramWorkoutDone(SettingsRepository.todayDateKey(), true)
        }
    }

    fun logWorkoutPlanBatch(entries: List<Triple<String, Int, Int>>) {
        if (entries.isEmpty()) return
        viewModelScope.launch {
            entries.forEach { (name, durationMinutes, burnedKcal) ->
                wellnessRepo.logWorkout(name, durationMinutes, burnedKcal)
                badgesRepo.onWorkoutLogged(burnedKcal, workoutName = name, durationMinutes = durationMinutes)
            }
            if (entries.size >= 2) {
                badgesRepo.onDiverseWorkoutCompleted()
            }
            settingsRepo.setProgramWorkoutDone(SettingsRepository.todayDateKey(), true)
            settingsRepo.clearWorkoutPlan()
        }
    }

    fun addWorkoutPlanItem(item: PlannedWorkoutItem) {
        settingsRepo.saveWorkoutPlan(settingsRepo.workoutPlan.value + item)
    }

    fun removeWorkoutPlanItem(uid: Long) {
        settingsRepo.saveWorkoutPlan(settingsRepo.workoutPlan.value.filterNot { it.uid == uid })
    }

    fun clearWorkoutPlan() {
        settingsRepo.clearWorkoutPlan()
    }

    fun deleteWorkout(id: Long) {
        viewModelScope.launch {
            wellnessRepo.deleteWorkout(id)
        }
    }

    fun addWeightEntry(weightKg: Float, note: String) {
        viewModelScope.launch {
            val newTotalCount = weightEntries.value.size + 1
            wellnessRepo.logWeight(weightKg, note)
            badgesRepo.onWeightLogged(weightKg, goals.value.targetWeightKg, newTotalCount)
            showToast(stringsFor(settings.value.language).weightSavedToast)
        }
    }

    fun deleteWeightEntry(id: Long) {
        viewModelScope.launch {
            wellnessRepo.deleteWeight(id)
        }
    }

    fun updateTargetWeightKg(kg: Float) {
        settingsRepo.setTargetWeightKg(kg)
        showToast(stringsFor(settings.value.language).goalsSavedToast)
    }

    // Meal actions
    fun setMealImage(uri: Uri?) {
        _mealImageUri.value = uri
    }

    fun setMealGram(value: String) {
        _mealGramInput.value = value.filter { it.isDigit() }.take(5)
    }

    fun setMealHasOil(hasOil: Boolean) {
        _mealHasOil.value = hasOil
    }

    fun runMealAnalysis() {
        val strings = stringsFor(settings.value.language)
        val uri = _mealImageUri.value
        if (uri == null) {
            showToast(strings.mealPhotoRequired)
            return
        }
        val gram = _mealGramInput.value.toIntOrNull()?.takeIf { it > 0 }
        val oil = _mealHasOil.value
        viewModelScope.launch {
            _mealState.value = AnalysisUiState.Loading
            try {
                val result = geminiService.analyzeMeal(
                    context = getApplication(),
                    imageUri = uri,
                    gramOverride = gram,
                    hasOil = oil,
                    language = settings.value.language
                )
                _mealState.value = AnalysisUiState.Success(result)
                historyRepo.saveAnalysis(result, settings.value.retentionDays)
                // Add scanned meal to Today's list so user can mark "Yedim" / "Yemedim"
                wellnessRepo.logMealFromAnalysis(result, defaultEaten = false)
                val currentEaten = todayMeals.value.filter { it.isEaten }
                val g = goals.value
                val parsedCalories = Regex("""\d+""").find(result.calories)?.value?.toIntOrNull() ?: 0
                badgesRepo.onMealLoggedOrEaten(
                    mealName = result.productName,
                    calories = parsedCalories,
                    isEaten = false,
                    todayEatenKcal = currentEaten.sumOf { it.calories },
                    todayCarbsG = currentEaten.sumOf { it.carbsG },
                    todayProteinG = currentEaten.sumOf { it.proteinG },
                    todayFatG = currentEaten.sumOf { it.fatG },
                    calorieGoal = g.calorieGoal,
                    carbGoalG = g.carbGoalG,
                    proteinGoalG = g.proteinGoalG,
                    fatGoalG = g.fatGoalG,
                    lastMealHour = fastingState.value.lastMealHour
                )
                showToast(strings.mealAddedToTodayToast)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handlePotentialNetworkError(e)
                val errorText = e.message?.takeIf { it.isNotBlank() } ?: e::class.java.simpleName
                _mealState.value = AnalysisUiState.Error(errorText)
                showToast(errorText.lineSequence().firstOrNull().orEmpty())
            }
        }
    }

    // Chat actions
    fun setChatInput(text: String) {
        _chatInput.value = text
    }

    fun setChatAttachment(uri: Uri?) {
        _chatAttachmentUri.value = uri
    }

    fun sendChatMessage(overrideText: String? = null) {
        if (_isChatSending.value) return
        val strings = stringsFor(settings.value.language)
        val activeMode = _chatMode.value
        val rawText = (overrideText ?: _chatInput.value).trim()
        val attachUri = _chatAttachmentUri.value
        if (rawText.isEmpty() && attachUri == null) return

        val displayText = if (rawText.isNotEmpty()) rawText else strings.chatPhotoOnlyPrompt
        val historySnapshot = _messagesByMode.value[activeMode].orEmpty()
        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = displayText,
            imageUri = attachUri
        )
        appendMessage(activeMode, userMsg)
        if (overrideText == null) _chatInput.value = ""
        _chatAttachmentUri.value = null
        _isChatSending.value = true

        viewModelScope.launch {
            try {
                // Deterministic identity rule check
                if (GeminiApiService.isCreatorQuestion(displayText)) {
                    appendMessage(
                        activeMode,
                        ChatMessage(
                            id = UUID.randomUUID().toString(),
                            isUser = false,
                            text = GeminiApiService.CREATOR_ANSWER
                        )
                    )
                    return@launch
                }

                badgesRepo.onCoachChatSent(displayText)

                // Live personalized Weight Loss Coach context
                val eaten = todayMeals.value.filter { it.isEaten }
                val eatenKcal = eaten.sumOf { it.calories }
                val stepSummary = stepBurnSummary.value
                val burnedKcal = stepSummary.effectiveBurnedKcal
                val g = goals.value
                val fast = fastingState.value
                val fastingSummary = if (fast.isActive) {
                    val elapsedH = ((System.currentTimeMillis() - fast.startedAtMillis).coerceAtLeast(0L) / 3600_000L)
                    "${fast.durationHours} saatlik oruç aktif, $elapsedH saattir devam ediyor"
                } else {
                    "oruc aktif degil, plan ${fast.durationHours} saat, son yemek ${fast.lastMealHour}:00"
                }
                val workoutsSummary = if (todayWorkouts.value.isEmpty()) {
                    if (settings.value.language == AppLanguage.TR) "henüz spor kaydı yok" else "no workouts logged yet"
                } else {
                    todayWorkouts.value.joinToString(", ") { w ->
                        val cleanName = GeminiApiService.cleanForTts(w.name)
                        if (settings.value.language == AppLanguage.TR) {
                            "$cleanName ${w.durationMinutes} dakika ${w.burnedKcal} kcal"
                        } else {
                            "$cleanName ${w.durationMinutes} min ${w.burnedKcal} kcal"
                        }
                    }
                }
                val p = userProfile.value
                val todayKey = SettingsRepository.todayDateKey()
                val calDoneCount = programCalorieDoneDates.value.size
                val sportDoneCount = programWorkoutDoneDates.value.size
                val calToday = if (programCalorieDoneDates.value.contains(todayKey)) "tamam" else "henüz işaretlenmedi"
                val sportToday = if (programWorkoutDoneDates.value.contains(todayKey)) "tamam" else "henüz işaretlenmedi"
                val healthNotes = buildList {
                    if (p.chronicConditions.isNotEmpty()) add("sağlık durumu: ${p.chronicConditions.joinToString(", ")}")
                    if (p.injuriesOrJoints.isNotEmpty()) add("eklem hassasiyeti: ${p.injuriesOrJoints.joinToString(", ")}")
                    if (p.medicationOrSupplements != "none" && p.medicationOrSupplements != "prefer_not") {
                        add("ilaç/takviye: ${p.medicationOrSupplements}${if (p.medicationNote.isNotBlank()) " (${p.medicationNote})" else ""}")
                    }
                    add("günlük spor süresi: ${p.dailyWorkoutMinutes} dk")
                }.joinToString(", ")
                val programSummary = if (settings.value.language == AppLanguage.TR) {
                    "${p.programTotalDays} günlük program, toplam $calDoneCount kalori günü ve $sportDoneCount spor günü tamamlandı, bugün kalori durumu $calToday, bugün spor durumu $sportToday, haftalık tempo ${p.weeklyPaceKg} kg, $healthNotes"
                } else {
                    "${p.programTotalDays} day program, $calDoneCount calorie days and $sportDoneCount sport days completed, today calorie $calToday, today sport $sportToday, pace ${p.weeklyPaceKg} kg per week, $healthNotes"
                }
                val coachContext = CoachContext(
                    eatenKcal = eatenKcal,
                    burnedKcal = burnedKcal,
                    calorieGoal = g.calorieGoal,
                    remainingKcal = g.calorieGoal - eatenKcal + burnedKcal,
                    carbsG = eaten.sumOf { it.carbsG },
                    proteinG = eaten.sumOf { it.proteinG },
                    fatG = eaten.sumOf { it.fatG },
                    waterMl = todayWaterMl.value,
                    waterGoalMl = g.waterGoalMl,
                    fastingSummary = fastingSummary,
                    currentWeightKg = weightEntries.value.firstOrNull()?.weightKg,
                    targetWeightKg = g.targetWeightKg,
                    streakDays = streakDays.value,
                    todaySteps = stepSummary.totalSteps,
                    stepGoal = g.stepGoal,
                    stepKcal = stepSummary.rawStepKcal,
                    todayWorkoutsSummary = workoutsSummary,
                    programSummary = programSummary
                )

                val reply = geminiService.sendChatMessage(
                    context = getApplication(),
                    history = historySnapshot,
                    userText = displayText,
                    imageUri = attachUri,
                    mode = activeMode,
                    language = settings.value.language,
                    coachContext = coachContext
                )
                appendMessage(
                    activeMode,
                    ChatMessage(
                        id = UUID.randomUUID().toString(),
                        isUser = false,
                        text = reply
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handlePotentialNetworkError(e)
                val eatenNow = todayMeals.value.filter { it.isEaten }
                val gNow = goals.value
                val fallbackCtx = CoachContext(
                    eatenKcal = eatenNow.sumOf { it.calories },
                    burnedKcal = stepBurnSummary.value.effectiveBurnedKcal,
                    calorieGoal = gNow.calorieGoal,
                    remainingKcal = gNow.calorieGoal - eatenNow.sumOf { it.calories } + stepBurnSummary.value.effectiveBurnedKcal,
                    carbsG = eatenNow.sumOf { it.carbsG },
                    proteinG = eatenNow.sumOf { it.proteinG },
                    fatG = eatenNow.sumOf { it.fatG },
                    waterMl = todayWaterMl.value,
                    waterGoalMl = gNow.waterGoalMl,
                    fastingSummary = "",
                    currentWeightKg = weightEntries.value.firstOrNull()?.weightKg,
                    targetWeightKg = gNow.targetWeightKg,
                    streakDays = streakDays.value,
                    todaySteps = stepBurnSummary.value.totalSteps,
                    stepGoal = gNow.stepGoal,
                    stepKcal = stepBurnSummary.value.rawStepKcal
                )
                val fallbackReply = GeminiApiService.localRuleBasedFallback(
                    userText = displayText,
                    language = settings.value.language,
                    coachContext = fallbackCtx
                )
                appendMessage(
                    activeMode,
                    ChatMessage(
                        id = UUID.randomUUID().toString(),
                        isUser = false,
                        text = fallbackReply
                    )
                )
                val shortCode = (e as? GeminiApiException)?.kind?.labelTr ?: e::class.java.simpleName
                showToast(
                    if (settings.value.language == AppLanguage.TR) "Yerel planlayıcı devrede ($shortCode)."
                    else "Local planner active ($shortCode)."
                )
            } finally {
                _isChatSending.value = false
            }
        }
    }

    // History & Completed Shopping Lists actions
    fun purgeExpiredHistory() {
        viewModelScope.launch {
            historyRepo.purgeExpired(settings.value.retentionDays)
            shoppingRepo.purgeExpiredCompletedLists()
        }
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch {
            historyRepo.deleteById(id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            historyRepo.clearAll()
            showToast(stringsFor(settings.value.language).historyClearedToast)
        }
    }

    fun deleteCompletedShoppingList(id: Long) {
        viewModelScope.launch {
            shoppingRepo.deleteCompletedList(id)
        }
    }

    fun clearCompletedShoppingLists() {
        viewModelScope.launch {
            shoppingRepo.clearAllCompletedLists()
            showToast(stringsFor(settings.value.language).completedListsClearedToast)
        }
    }

    // Shopping List actions
    fun createShoppingList(name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val newId = shoppingRepo.createList(clean)
            _selectedListId.value = newId
            showToast(stringsFor(settings.value.language).shoppingListCreatedToast(clean))
        }
    }

    fun deleteShoppingLists(listIds: List<Long>) {
        if (listIds.isEmpty()) return
        listIds.forEach { id ->
            completionJobs.remove(id)?.cancel()
        }
        viewModelScope.launch {
            shoppingRepo.deleteLists(listIds)
            showToast(stringsFor(settings.value.language).shoppingListDeletedToast(listIds.size))
        }
    }

    fun addShoppingItem(listId: Long, name: String): Boolean {
        val clean = name.trim()
        if (clean.isEmpty()) return false
        val currentCount = allShoppingItems.value.count { it.listId == listId }
        val strings = stringsFor(settings.value.language)
        if (currentCount >= ShoppingAndPantryRepository.MAX_ITEMS_PER_LIST) {
            showToast(strings.shoppingLimitWarning)
            return false
        }
        completionJobs.remove(listId)?.cancel()
        viewModelScope.launch {
            when (shoppingRepo.addItem(listId, clean)) {
                ShoppingAndPantryRepository.AddItemResult.LIMIT_REACHED -> {
                    showToast(strings.shoppingLimitWarning)
                }
                else -> Unit
            }
        }
        return true
    }

    fun toggleShoppingItem(item: ShoppingItemEntity) {
        val newChecked = !item.isChecked
        completionJobs.remove(item.listId)?.cancel()
        viewModelScope.launch {
            shoppingRepo.setItemChecked(item.id, newChecked)
            if (newChecked && shoppingRepo.isListFullyCompleted(item.listId)) {
                // Allow the left-to-right blue strikethrough animation to finish before archiving
                val job = launch {
                    delay(480L)
                    val archived = shoppingRepo.completeAndArchiveList(item.listId)
                    if (archived != null) {
                        val strings = stringsFor(settings.value.language)
                        showToast(strings.shoppingListCompletedToast(archived.name))
                    }
                    completionJobs.remove(item.listId)
                }
                completionJobs[item.listId] = job
            }
        }
    }

    fun deleteShoppingItem(item: ShoppingItemEntity) {
        completionJobs.remove(item.listId)?.cancel()
        viewModelScope.launch {
            shoppingRepo.deleteItem(item.id)
            if (shoppingRepo.isListFullyCompleted(item.listId)) {
                val job = launch {
                    delay(350L)
                    val archived = shoppingRepo.completeAndArchiveList(item.listId)
                    if (archived != null) {
                        val strings = stringsFor(settings.value.language)
                        showToast(strings.shoppingListCompletedToast(archived.name))
                    }
                    completionJobs.remove(item.listId)
                }
                completionJobs[item.listId] = job
            }
        }
    }

    // Pantry Inventory actions
    fun addPantryIngredients(rawInput: String): Boolean {
        if (rawInput.trim().isEmpty()) return false
        viewModelScope.launch {
            val added = shoppingRepo.addPantryIngredients(rawInput)
            if (added > 0) {
                showToast(stringsFor(settings.value.language).pantryAddedToast(added))
            }
        }
        return true
    }

    fun deletePantryIngredient(id: Long) {
        viewModelScope.launch {
            shoppingRepo.deletePantryIngredient(id)
        }
    }

    fun findRecipeFromPantry() {
        val strings = stringsFor(settings.value.language)
        val ingredients = pantryIngredients.value.map { it.name }
        if (ingredients.isEmpty()) {
            showToast(strings.pantryNeedIngredientsToast)
            return
        }
        viewModelScope.launch {
            _pantryRecipeState.value = PantryRecipeUiState.Loading
            try {
                val result = geminiService.findRecipeFromPantry(
                    ingredients = ingredients,
                    language = settings.value.language
                )
                _pantryRecipeState.value = PantryRecipeUiState.Success(result)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handlePotentialNetworkError(e)
                val errorText = e.message?.takeIf { it.isNotBlank() } ?: e::class.java.simpleName
                _pantryRecipeState.value = PantryRecipeUiState.Error(errorText)
                showToast(errorText.lineSequence().firstOrNull().orEmpty())
            }
        }
    }

    // Settings actions
    fun setLanguage(language: AppLanguage) {
        settingsRepo.setLanguage(language)
        badgesRepo.onLanguageUsed(language.code)
        val currentMap = _messagesByMode.value
        val updated = currentMap.mapValues { (mode, list) ->
            if (list.size == 1 && !list.first().isUser) {
                listOf(createGreeting(language, mode))
            } else {
                list
            }
        }
        _messagesByMode.value = updated
    }

    fun setCameraEnabled(enabled: Boolean) {
        settingsRepo.setCameraEnabled(enabled)
        showToast(stringsFor(settings.value.language).settingsPermSaved)
    }

    fun setMicEnabled(enabled: Boolean) {
        settingsRepo.setMicEnabled(enabled)
        showToast(stringsFor(settings.value.language).settingsPermSaved)
    }

    fun setRetentionDays(days: Int) {
        settingsRepo.setRetentionDays(days)
        purgeExpiredHistory()
        showToast(stringsFor(settings.value.language).settingsRetentionSaved(days))
    }

    fun setMarketModuleEnabled(enabled: Boolean) {
        settingsRepo.setMarketModuleEnabled(enabled)
        if (!enabled && _currentTab.value == AppTab.MARKET) {
            _currentTab.value = AppTab.TODAY
        }
        showToast(stringsFor(settings.value.language).settingsPermSaved)
    }

    // Hybrid Step Counter actions
    fun setStepSensorEnabled(enabled: Boolean) {
        if (!enabled) {
            stepCounterManager.stop()
            settingsRepo.setStepSensorEnabled(false)
            _stepSensorStatus.value = StepSensorStatus.MANUAL
            showToast(
                if (settings.value.language == AppLanguage.TR) "Adım sensörü kapatıldı. Manuel mod aktif."
                else "Step sensor disabled. Manual mode active."
            )
            return
        }
        val status = stepCounterManager.start()
        if (status == StepSensorStatus.ACTIVE) {
            settingsRepo.setStepSensorEnabled(true)
            showToast(
                if (settings.value.language == AppLanguage.TR) "Telefon adım sensörü aktif."
                else "Phone step sensor active."
            )
        } else {
            // Gracefully fall back to manual mode without crashing
            settingsRepo.setStepSensorEnabled(false)
            val fallbackMsg = if (settings.value.language == AppLanguage.TR) {
                when (status) {
                    StepSensorStatus.PERMISSION_DENIED -> "Sensör izni verilmedi. Manuel mod kullanılacak."
                    StepSensorStatus.UNAVAILABLE -> "Bu cihazda adım sensörü bulunamadı. Manuel mod aktif."
                    else -> "Sensör başlatılamadı. Manuel mod aktif."
                }
            } else {
                when (status) {
                    StepSensorStatus.PERMISSION_DENIED -> "Sensor permission denied. Staying in manual mode."
                    StepSensorStatus.UNAVAILABLE -> "No step sensor available. Staying in manual mode."
                    else -> "Sensor unavailable. Staying in manual mode."
                }
            }
            showToast(fallbackMsg)
        }
    }

    fun setAddStepsToBurnedCalories(enabled: Boolean) {
        settingsRepo.setAddStepsToBurnedCalories(enabled)
        showToast(stringsFor(settings.value.language).settingsPermSaved)
    }

    fun saveStepGoal(stepGoal: Int) {
        settingsRepo.setStepGoal(stepGoal)
    }

    fun addManualSteps(delta: Int) {
        val prevKcal = StepBurnCalculator.estimateStepCalories(
            settingsRepo.todayManualSteps.value + settingsRepo.todaySensorSteps.value
        )
        settingsRepo.addManualSteps(delta)
        val newTotal = settingsRepo.todayManualSteps.value + settingsRepo.todaySensorSteps.value
        val newKcal = StepBurnCalculator.estimateStepCalories(newTotal)
        badgesRepo.onStepsUpdated(
            totalSteps = newTotal,
            stepKcalDelta = (newKcal - prevKcal).coerceAtLeast(0),
            addToBurned = settings.value.addStepsToBurnedCalories
        )
    }

    fun setCustomTotalSteps(totalSteps: Int) {
        val prevKcal = StepBurnCalculator.estimateStepCalories(
            settingsRepo.todayManualSteps.value + settingsRepo.todaySensorSteps.value
        )
        settingsRepo.setCustomTotalSteps(totalSteps)
        val newTotal = settingsRepo.todayManualSteps.value + settingsRepo.todaySensorSteps.value
        val newKcal = StepBurnCalculator.estimateStepCalories(newTotal)
        badgesRepo.onStepsUpdated(
            totalSteps = newTotal,
            stepKcalDelta = (newKcal - prevKcal).coerceAtLeast(0),
            addToBurned = settings.value.addStepsToBurnedCalories
        )
    }

    fun resetTodaySteps() {
        settingsRepo.resetTodaySteps()
    }

    fun setThemeMode(mode: AppThemeMode) {
        settingsRepo.setThemeMode(mode)
    }

    fun setByokApiKey(key: String) {
        val clean = GeminiApiService.sanitizeApiKey(key)
        settingsRepo.setByokApiKey(clean)
        geminiService.byokApiKeyOverride = clean
        if (clean.isNotEmpty()) {
            badgesRepo.onByokConnected()
        }
        showToast(
            if (settings.value.language == AppLanguage.TR) "API anahtarı güncellendi."
            else "API key updated."
        )
    }

    fun addCustomExercise(exercise: CustomExercise) {
        settingsRepo.addCustomExercise(exercise)
        showToast(
            if (settings.value.language == AppLanguage.TR) "${exercise.name} kütüphaneye eklendi."
            else "${exercise.name} added to library."
        )
    }

    fun deleteCustomExercise(id: Long) {
        settingsRepo.deleteCustomExercise(id)
    }

    fun setExerciseImageSlot(exerciseId: String, uri: String?) {
        settingsRepo.setExerciseImageSlot(exerciseId, uri)
    }

    fun saveBodyScanResult(result: BodyScanResult) {
        // Strictly external motivational estimate — NEVER modifies calorie/workout goals
        settingsRepo.saveBodyScanResult(result)
    }

    fun toggleFavoriteRecipe(id: String) {
        val added = settingsRepo.toggleFavoriteRecipe(id)
        val isTr = settings.value.language == AppLanguage.TR
        showToast(
            if (isTr) {
                if (added) "Tarif favorilerine eklendi." else "Tarif favorilerden çıkarıldı."
            } else {
                if (added) "Recipe added to favorites." else "Recipe removed from favorites."
            }
        )
    }

    fun saveRecipeFromChatMessage(text: String) {
        val draft = RecipesCatalog.extractRecipeDraft(text)
        if (draft.title.isBlank()) return
        val extracted = RecipesCatalog.extractRecipeFromChatMessage(text, manualTitleOverride = draft.title)
        saveCustomFavoriteRecipe(extracted)
    }

    fun saveCustomFavoriteRecipe(item: RecipeCatalogItem): Boolean {
        val safeTitle = item.title.trim()
        if (safeTitle.isBlank()) return false
        val safeItem = item.copy(title = safeTitle)
        settingsRepo.addCustomFavoriteRecipe(safeItem)
        val isTr = settings.value.language == AppLanguage.TR
        val msg = if (isTr) {
            "${safeItem.title} favori tariflerine eklendi."
        } else {
            "${safeItem.title} saved to your favorite recipes."
        }
        showToast(GeminiApiService.cleanForTts(msg))
        return true
    }

    fun askRecipeCoachAbout(item: RecipeCatalogItem) {
        val isTr = settings.value.language == AppLanguage.TR
        _chatMode.value = ChatMode.RECIPE
        _currentTab.value = AppTab.AI_CHAT
        val prompt = if (isTr) {
            "${item.title} nasıl yapılır ve püf noktaları nelerdir?"
        } else {
            "How do I make ${item.title} and what are the best tips?"
        }
        sendChatMessage(overrideText = prompt)
    }

    suspend fun loadRecipeSteps(item: RecipeCatalogItem): List<String> =
        geminiService.generateRecipeSteps(item, settings.value.language)

    fun dismissDeveloperBanner() {
        _developerBannerMessage.value = null
    }

    fun applyPromoCode(rawInput: String): PromoCodeResult {
        val result = PromoCodeManager.evaluate(
            rawInput = rawInput,
            alreadyRedeemedHashes = settingsRepo.getRedeemedPromoHashes()
        )
        val isTr = settings.value.language == AppLanguage.TR
        when (result) {
            PromoCodeResult.DeveloperUnlocked -> {
                settingsRepo.activateDeveloperStats()
                badgesRepo.unlockAllBadges()
                _developerBannerMessage.value = PromoCodeManager.DEVELOPER_WELCOME_MESSAGE
                showToast(PromoCodeManager.DEVELOPER_WELCOME_MESSAGE)
            }
            is PromoCodeResult.GiftBadge -> {
                settingsRepo.markPromoHashRedeemed(result.codeHash)
                badgesRepo.grantBadgeById(result.badgeId)
                val badgeNo = result.badgeId.toString().padStart(2, '0')
                val msg = if (isTr) {
                    "Tebrikler, rozet $badgeNo hediye edildi ve hesabına eklendi."
                } else {
                    "Congratulations, badge $badgeNo has been gifted to your account."
                }
                showToast(GeminiApiService.cleanForTts(msg))
            }
            PromoCodeResult.AlreadyRedeemed -> {
                showToast(
                    if (isTr) "Bu promosyon kodu daha önce kullanıldı."
                    else "This promotion code has already been redeemed."
                )
            }
            PromoCodeResult.Invalid -> {
                showToast(
                    if (isTr) "Geçersiz promosyon kodu."
                    else "Invalid promotion code."
                )
            }
        }
        return result
    }

    fun setProgramCalorieDone(dateKey: String, done: Boolean) {
        settingsRepo.setProgramCalorieDone(dateKey, done)
    }

    fun setProgramWorkoutDone(dateKey: String, done: Boolean) {
        settingsRepo.setProgramWorkoutDone(dateKey, done)
    }

    fun exportBackupJson(): String {
        badgesRepo.onJsonBackupExported()
        return settingsRepo.exportBackupJson()
    }

    fun importBackupJson(raw: String): Boolean {
        val ok = settingsRepo.importBackupJson(raw)
        if (ok) {
            geminiService.byokApiKeyOverride = settings.value.byokApiKey
            showToast(
                if (settings.value.language == AppLanguage.TR) "Yedek başarıyla geri yüklendi."
                else "Backup restored successfully."
            )
        } else {
            showToast(
                if (settings.value.language == AppLanguage.TR) "Geçersiz yedek dosyası."
                else "Invalid backup data."
            )
        }
        return ok
    }

    fun clearAllLocalData() {
        viewModelScope.launch {
            historyRepo.clearAll()
            shoppingRepo.clearAllCompletedLists()
            wellnessRepo.clearAllWellnessData()
            badgesRepo.clearAll()
            settingsRepo.clearFastingHistory()
            settingsRepo.clearWorkoutPlan()
            settingsRepo.clearProgramData()
            settingsRepo.resetTodaySteps()
            _messagesByMode.value = createInitialMessages(settings.value.language)
            _labelState.value = AnalysisUiState.Idle
            _mealState.value = AnalysisUiState.Idle
            _pantryRecipeState.value = PantryRecipeUiState.Idle
            _labelImageUri.value = null
            _mealImageUri.value = null
            _labelGramInput.value = ""
            _mealGramInput.value = ""
            showToast(stringsFor(settings.value.language).settingsAllDataCleared)
        }
    }

    // TEMP_TEST_RESET_START
    fun resetEntireAppForTesting() {
        viewModelScope.launch {
            stepCounterManager.stop()
            historyRepo.clearAll()
            shoppingRepo.clearAllCompletedLists()
            wellnessRepo.clearAllWellnessData()
            badgesRepo.clearAll()
            settingsRepo.resetEntireAppForTesting()
            geminiService.byokApiKeyOverride = ""
            _stepSensorStatus.value = StepSensorStatus.MANUAL
            _messagesByMode.value = createInitialMessages(settings.value.language)
            _labelState.value = AnalysisUiState.Idle
            _mealState.value = AnalysisUiState.Idle
            _pantryRecipeState.value = PantryRecipeUiState.Idle
            _labelImageUri.value = null
            _mealImageUri.value = null
            _labelGramInput.value = ""
            _mealGramInput.value = ""
            _isCoachTourVisible.value = false
            _coachTourStepIndex.value = 0
            _developerBannerMessage.value = null
            _currentTab.value = AppTab.TODAY
            showToast(
                if (settings.value.language == AppLanguage.TR) "Uygulama test için tamamen sıfırlandı."
                else "App completely reset for testing."
            )
        }
    }
    // TEMP_TEST_RESET_END
}
