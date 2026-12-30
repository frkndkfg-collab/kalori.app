package com.example.data

import android.content.Context
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.model.AppThemeMode
import com.example.model.BodyScanResult
import com.example.model.CustomExercise
import com.example.model.DailyGoals
import com.example.model.FastingHistoryEntry
import com.example.model.FastingPlan
import com.example.model.FastingState
import com.example.model.GenderOption
import com.example.model.PlannedWorkoutItem
import com.example.model.RecipeCatalogItem
import com.example.model.UserProfile
import com.example.model.WorkoutDifficulty
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class SettingsRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private val _goals = MutableStateFlow(readGoals())
    val goals: StateFlow<DailyGoals> = _goals.asStateFlow()

    private val _fastingState = MutableStateFlow(readFastingState())
    val fastingState: StateFlow<FastingState> = _fastingState.asStateFlow()

    private val _streakDays = MutableStateFlow(computeAndAdvanceStreak())
    val streakDays: StateFlow<Int> = _streakDays.asStateFlow()

    private val _todayWaterMl = MutableStateFlow(readTodayWaterMl())
    val todayWaterMl: StateFlow<Int> = _todayWaterMl.asStateFlow()

    private val _todayManualSteps = MutableStateFlow(readTodayManualSteps())
    val todayManualSteps: StateFlow<Int> = _todayManualSteps.asStateFlow()

    private val _todaySensorSteps = MutableStateFlow(readTodaySensorSteps())
    val todaySensorSteps: StateFlow<Int> = _todaySensorSteps.asStateFlow()

    private val _userProfile = MutableStateFlow(readUserProfile())
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private val _fastingHistory = MutableStateFlow(readFastingHistory())
    val fastingHistory: StateFlow<List<FastingHistoryEntry>> = _fastingHistory.asStateFlow()

    private val _workoutPlan = MutableStateFlow(readWorkoutPlan())
    val workoutPlan: StateFlow<List<PlannedWorkoutItem>> = _workoutPlan.asStateFlow()

    private val _customExercises = MutableStateFlow(readCustomExercises())
    val customExercises: StateFlow<List<CustomExercise>> = _customExercises.asStateFlow()

    private val _programCalorieDoneDates = MutableStateFlow(readStringSetPref(KEY_PROGRAM_CAL_DATES))
    val programCalorieDoneDates: StateFlow<Set<String>> = _programCalorieDoneDates.asStateFlow()

    private val _programWorkoutDoneDates = MutableStateFlow(readStringSetPref(KEY_PROGRAM_SPORT_DATES))
    val programWorkoutDoneDates: StateFlow<Set<String>> = _programWorkoutDoneDates.asStateFlow()

    private val _exerciseImageSlots = MutableStateFlow(readExerciseImageSlots())
    val exerciseImageSlots: StateFlow<Map<String, String>> = _exerciseImageSlots.asStateFlow()

    private val _bodyScanResult = MutableStateFlow(readBodyScanResult())
    val bodyScanResult: StateFlow<BodyScanResult?> = _bodyScanResult.asStateFlow()

    private val _favoriteRecipeIds = MutableStateFlow(readStringSetPref(KEY_FAVORITE_RECIPE_IDS))
    val favoriteRecipeIds: StateFlow<Set<String>> = _favoriteRecipeIds.asStateFlow()

    private val _customFavoriteRecipes = MutableStateFlow(readCustomFavoriteRecipes())
    val customFavoriteRecipes: StateFlow<List<RecipeCatalogItem>> = _customFavoriteRecipes.asStateFlow()

    fun toggleFavoriteRecipe(id: String): Boolean {
        if (id.isBlank()) return false
        val currentFavs = _favoriteRecipeIds.value.toMutableSet()
        val isCustom = _customFavoriteRecipes.value.any { it.id == id }
        val nowFavorite: Boolean
        if (id in currentFavs || isCustom) {
            currentFavs.remove(id)
            if (isCustom) {
                saveCustomFavoriteRecipes(_customFavoriteRecipes.value.filterNot { it.id == id })
            }
            nowFavorite = false
        } else {
            currentFavs.add(id)
            nowFavorite = true
        }
        saveStringSetPref(KEY_FAVORITE_RECIPE_IDS, currentFavs)
        _favoriteRecipeIds.value = currentFavs
        return nowFavorite
    }

    fun addCustomFavoriteRecipe(item: RecipeCatalogItem) {
        val nextList = (listOf(item) + _customFavoriteRecipes.value.filterNot { it.title.equals(item.title, ignoreCase = true) && it.calories == item.calories }).take(60)
        saveCustomFavoriteRecipes(nextList)
        val nextFavs = _favoriteRecipeIds.value.toMutableSet().apply { add(item.id) }
        saveStringSetPref(KEY_FAVORITE_RECIPE_IDS, nextFavs)
        _favoriteRecipeIds.value = nextFavs
    }

    private fun readCustomFavoriteRecipes(): List<RecipeCatalogItem> {
        val raw = prefs.getString(KEY_CUSTOM_FAVORITE_RECIPES_JSON, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id", "").ifBlank { continue }
                    val stepsArr = obj.optJSONArray("aiSteps")
                    val steps = buildList {
                        if (stepsArr != null) {
                            for (j in 0 until stepsArr.length()) {
                                val line = stepsArr.optString(j, "").trim()
                                if (line.isNotBlank()) add(line)
                            }
                        }
                    }
                    add(
                        RecipeCatalogItem(
                            id = id,
                            number = obj.optInt("number", 0),
                            title = obj.optString("title", "AI Özel Tarif"),
                            ingredients = obj.optString("ingredients", ""),
                            calories = obj.optInt("calories", 240).coerceIn(20, 3000),
                            proteinG = obj.optInt("proteinG", 10).coerceIn(0, 250),
                            carbsG = obj.optInt("carbsG", 20).coerceIn(0, 400),
                            fatG = obj.optInt("fatG", 8).coerceIn(0, 200),
                            aiSteps = steps,
                            isFromAiChat = obj.optBoolean("isFromAiChat", true)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveCustomFavoriteRecipes(list: List<RecipeCatalogItem>) {
        val trimmed = list.take(60)
        val arr = JSONArray()
        trimmed.forEach { item ->
            arr.put(
                JSONObject()
                    .put("id", item.id)
                    .put("number", item.number)
                    .put("title", item.title)
                    .put("ingredients", item.ingredients)
                    .put("calories", item.calories)
                    .put("proteinG", item.proteinG)
                    .put("carbsG", item.carbsG)
                    .put("fatG", item.fatG)
                    .put("aiSteps", JSONArray(item.aiSteps))
                    .put("isFromAiChat", item.isFromAiChat)
            )
        }
        prefs.edit().putString(KEY_CUSTOM_FAVORITE_RECIPES_JSON, arr.toString()).apply()
        _customFavoriteRecipes.value = trimmed
    }

    private fun readBodyScanResult(): BodyScanResult? {
        val raw = prefs.getString(KEY_BODY_SCAN_JSON, "").orEmpty()
        if (raw.isBlank()) return null
        return try {
            val obj = JSONObject(raw)
            BodyScanResult(
                bodyFatLowPct = obj.optDouble("bodyFatLowPct", 18.4).toFloat(),
                bodyFatHighPct = obj.optDouble("bodyFatHighPct", 24.2).toFloat(),
                muscleLowPct = obj.optDouble("muscleLowPct", 38.5).toFloat(),
                muscleHighPct = obj.optDouble("muscleHighPct", 42.1).toFloat(),
                leanBodyMassKg = obj.optDouble("leanBodyMassKg", 62.1).toFloat(),
                bmi = obj.optDouble("bmi", 22.1).toFloat(),
                waistHipRatio = obj.optDouble("waistHipRatio", 0.81).toFloat(),
                postureKey = obj.optString("postureKey", "balanced").ifBlank { "balanced" },
                photoUriString = obj.optString("photoUriString", ""),
                usedAiVision = obj.optBoolean("usedAiVision", false),
                scannedAtMillis = obj.optLong("scannedAtMillis", 0L),
                isDefaultEstimate = obj.optBoolean("isDefaultEstimate", false)
            )
        } catch (_: Exception) {
            null
        }
    }

    fun saveBodyScanResult(result: BodyScanResult) {
        val obj = JSONObject().apply {
            put("bodyFatLowPct", result.bodyFatLowPct.toDouble())
            put("bodyFatHighPct", result.bodyFatHighPct.toDouble())
            put("muscleLowPct", result.muscleLowPct.toDouble())
            put("muscleHighPct", result.muscleHighPct.toDouble())
            put("leanBodyMassKg", result.leanBodyMassKg.toDouble())
            put("bmi", result.bmi.toDouble())
            put("waistHipRatio", result.waistHipRatio.toDouble())
            put("postureKey", result.postureKey)
            put("photoUriString", result.photoUriString)
            put("usedAiVision", result.usedAiVision)
            put("scannedAtMillis", result.scannedAtMillis)
            put("isDefaultEstimate", result.isDefaultEstimate)
        }
        prefs.edit().putString(KEY_BODY_SCAN_JSON, obj.toString()).apply()
        _bodyScanResult.value = result
    }

    private fun readExerciseImageSlots(): Map<String, String> {
        val raw = prefs.getString(KEY_EXERCISE_IMAGE_SLOTS_JSON, "{}").orEmpty()
        return try {
            val obj = JSONObject(raw)
            val map = linkedMapOf<String, String>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val v = obj.optString(k, "")
                if (k.isNotBlank() && v.isNotBlank()) {
                    map[k] = v
                }
            }
            map
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun setExerciseImageSlot(exerciseId: String, uri: String?) {
        if (exerciseId.isBlank()) return
        val next = _exerciseImageSlots.value.toMutableMap()
        if (uri.isNullOrBlank()) {
            next.remove(exerciseId)
        } else {
            next[exerciseId] = uri
        }
        val obj = JSONObject()
        next.forEach { (k, v) -> obj.put(k, v) }
        prefs.edit().putString(KEY_EXERCISE_IMAGE_SLOTS_JSON, obj.toString()).apply()
        _exerciseImageSlots.value = next
    }

    private fun readSettings(): AppSettings = AppSettings(
        language = AppLanguage.fromCode(prefs.getString(KEY_LANG, AppLanguage.TR.code)),
        cameraEnabled = prefs.getBoolean(KEY_CAMERA_ENABLED, true),
        micEnabled = prefs.getBoolean(KEY_MIC_ENABLED, true),
        retentionDays = prefs.getInt(KEY_RETENTION_DAYS, 2).let {
            if (it in ALLOWED_RETENTION_DAYS) it else 2
        },
        marketModuleEnabled = prefs.getBoolean(KEY_MARKET_MODULE_ENABLED, true),
        stepSensorEnabled = prefs.getBoolean(KEY_STEP_SENSOR_ENABLED, false),
        addStepsToBurnedCalories = prefs.getBoolean(KEY_ADD_STEPS_TO_BURNED, true),
        themeMode = AppThemeMode.fromKey(prefs.getString(KEY_THEME_MODE, AppThemeMode.WHITE.key)),
        byokApiKey = prefs.getString(KEY_BYOK_API_KEY, "").orEmpty(),
        coachTourCompleted = prefs.getBoolean(KEY_COACH_TOUR_COMPLETED, false),
        developerModeEnabled = prefs.getBoolean(KEY_DEVELOPER_MODE, false)
    )

    private fun readGoals(): DailyGoals = DailyGoals(
        calorieGoal = prefs.getInt(KEY_CALORIE_GOAL, 2000).coerceIn(800, 6000),
        carbGoalG = prefs.getInt(KEY_CARB_GOAL, 220).coerceIn(20, 800),
        proteinGoalG = prefs.getInt(KEY_PROTEIN_GOAL, 120).coerceIn(20, 400),
        fatGoalG = prefs.getInt(KEY_FAT_GOAL, 65).coerceIn(10, 250),
        waterGoalMl = prefs.getInt(KEY_WATER_GOAL, 2500).coerceIn(500, 8000),
        waterReminderEnabled = prefs.getBoolean(KEY_WATER_REMINDER_ENABLED, false),
        waterReminderHours = prefs.getInt(KEY_WATER_REMINDER_HOURS, 2).coerceIn(1, 6),
        targetWeightKg = prefs.getFloat(KEY_TARGET_WEIGHT_KG, 70.0f).coerceIn(25f, 250f),
        stepGoal = prefs.getInt(KEY_STEP_GOAL, 8000).coerceIn(500, 100000)
    )

    private fun readUserProfile(): UserProfile {
        val restRaw = prefs.getString(KEY_PROFILE_REST_DAYS, "6,7").orEmpty()
        val restDays = restRaw.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it in 1..7 }
            .toSet()
        val challengeRaw = prefs.getString(KEY_PROFILE_CHALLENGES, "").orEmpty()
        val challenges = challengeRaw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        val chronicRaw = prefs.getString(KEY_PROFILE_CHRONIC, "").orEmpty()
        val chronicConditions = chronicRaw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        val injuryRaw = prefs.getString(KEY_PROFILE_INJURIES, "").orEmpty()
        val injuries = injuryRaw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        return UserProfile(
            name = prefs.getString(KEY_PROFILE_NAME, "").orEmpty(),
            weightKg = prefs.getFloat(KEY_PROFILE_WEIGHT, 70f).coerceIn(30f, 250f),
            heightCm = prefs.getInt(KEY_PROFILE_HEIGHT, 170).coerceIn(100, 240),
            age = prefs.getInt(KEY_PROFILE_AGE, 25).coerceIn(12, 110),
            gender = GenderOption.fromKey(prefs.getString(KEY_PROFILE_GENDER, GenderOption.UNSPECIFIED.key)),
            targetWeightKg = prefs.getFloat(KEY_TARGET_WEIGHT_KG, 65f).coerceIn(30f, 250f),
            isCompleted = prefs.getBoolean(KEY_PROFILE_COMPLETED, false),
            weeklyPaceKg = prefs.getFloat(KEY_PROFILE_PACE, 0.6f).coerceIn(0.25f, 1.1f),
            activityLevel = prefs.getString(KEY_PROFILE_ACTIVITY, "light").orEmpty().ifBlank { "light" },
            sportLevel = prefs.getString(KEY_PROFILE_SPORT_LEVEL, "beginner").orEmpty().ifBlank { "beginner" },
            restDays = restDays,
            challenges = challenges,
            sleepHours = prefs.getString(KEY_PROFILE_SLEEP, "7_8").orEmpty().ifBlank { "7_8" },
            waterHabit = prefs.getString(KEY_PROFILE_WATER_HABIT, "mid").orEmpty().ifBlank { "mid" },
            preferredFastingPlan = prefs.getString(KEY_PROFILE_FASTING_PREF, "16_8").orEmpty().ifBlank { "16_8" },
            programTotalDays = prefs.getInt(KEY_PROGRAM_TOTAL_DAYS, 60).coerceIn(14, 365),
            programStartDateKey = prefs.getString(KEY_PROGRAM_START_DATE, todayDateKey()).orEmpty().ifBlank { todayDateKey() },
            chronicConditions = chronicConditions,
            injuriesOrJoints = injuries,
            medicationOrSupplements = prefs.getString(KEY_PROFILE_MEDICATION, "none").orEmpty().ifBlank { "none" },
            medicationNote = prefs.getString(KEY_PROFILE_MEDICATION_NOTE, "").orEmpty(),
            dailyWorkoutMinutes = prefs.getInt(KEY_PROFILE_DAILY_WORKOUT_MIN, 25).coerceIn(5, 180),
            carbFrequency = prefs.getString(KEY_PROFILE_CARB_FREQ, "medium").orEmpty().ifBlank { "medium" },
            proteinFrequency = prefs.getString(KEY_PROFILE_PROTEIN_FREQ, "medium").orEmpty().ifBlank { "medium" },
            fatPreference = prefs.getString(KEY_PROFILE_FAT_PREF, "balanced").orEmpty().ifBlank { "balanced" },
            overeatingFrequency = prefs.getString(KEY_PROFILE_OVEREATING, "sometimes").orEmpty().ifBlank { "sometimes" },
            mealPattern = prefs.getString(KEY_PROFILE_MEAL_PATTERN, "three_meals").orEmpty().ifBlank { "three_meals" },
            showOnboardingEmojis = prefs.getBoolean(KEY_PROFILE_SHOW_EMOJIS, true)
        )
    }

    fun saveUserProfile(profile: UserProfile) {
        val safeName = profile.name.trim()
        val safeW = profile.weightKg.coerceIn(30f, 250f)
        val safeH = profile.heightCm.coerceIn(100, 240)
        val safeA = profile.age.coerceIn(12, 110)
        val safeTarget = profile.targetWeightKg.coerceIn(30f, 250f)
        val safePace = profile.weeklyPaceKg.coerceIn(0.25f, 1.1f)
        val safeStart = profile.programStartDateKey.ifBlank { todayDateKey() }
        val safeDays = profile.programTotalDays.coerceIn(14, 365)
        val safeWorkoutMin = profile.dailyWorkoutMinutes.coerceIn(5, 180)
        prefs.edit()
            .putString(KEY_PROFILE_NAME, safeName)
            .putFloat(KEY_PROFILE_WEIGHT, safeW)
            .putInt(KEY_PROFILE_HEIGHT, safeH)
            .putInt(KEY_PROFILE_AGE, safeA)
            .putString(KEY_PROFILE_GENDER, profile.gender.key)
            .putFloat(KEY_TARGET_WEIGHT_KG, safeTarget)
            .putBoolean(KEY_PROFILE_COMPLETED, profile.isCompleted)
            .putFloat(KEY_PROFILE_PACE, safePace)
            .putString(KEY_PROFILE_ACTIVITY, profile.activityLevel)
            .putString(KEY_PROFILE_SPORT_LEVEL, profile.sportLevel)
            .putString(KEY_PROFILE_REST_DAYS, profile.restDays.sorted().joinToString(","))
            .putString(KEY_PROFILE_CHALLENGES, profile.challenges.joinToString(","))
            .putString(KEY_PROFILE_SLEEP, profile.sleepHours)
            .putString(KEY_PROFILE_WATER_HABIT, profile.waterHabit)
            .putString(KEY_PROFILE_FASTING_PREF, profile.preferredFastingPlan)
            .putInt(KEY_PROGRAM_TOTAL_DAYS, safeDays)
            .putString(KEY_PROGRAM_START_DATE, safeStart)
            .putString(KEY_PROFILE_CHRONIC, profile.chronicConditions.joinToString(","))
            .putString(KEY_PROFILE_INJURIES, profile.injuriesOrJoints.joinToString(","))
            .putString(KEY_PROFILE_MEDICATION, profile.medicationOrSupplements)
            .putString(KEY_PROFILE_MEDICATION_NOTE, profile.medicationNote.trim())
            .putInt(KEY_PROFILE_DAILY_WORKOUT_MIN, safeWorkoutMin)
            .putString(KEY_PROFILE_CARB_FREQ, profile.carbFrequency)
            .putString(KEY_PROFILE_PROTEIN_FREQ, profile.proteinFrequency)
            .putString(KEY_PROFILE_FAT_PREF, profile.fatPreference)
            .putString(KEY_PROFILE_OVEREATING, profile.overeatingFrequency)
            .putString(KEY_PROFILE_MEAL_PATTERN, profile.mealPattern)
            .putBoolean(KEY_PROFILE_SHOW_EMOJIS, profile.showOnboardingEmojis)
            .apply()
        _userProfile.value = profile.copy(
            name = safeName,
            weightKg = safeW,
            heightCm = safeH,
            age = safeA,
            targetWeightKg = safeTarget,
            weeklyPaceKg = safePace,
            programTotalDays = safeDays,
            programStartDateKey = safeStart,
            medicationNote = profile.medicationNote.trim(),
            dailyWorkoutMinutes = safeWorkoutMin
        )
        _goals.value = _goals.value.copy(targetWeightKg = safeTarget)
    }

    private fun readFastingState(): FastingState = FastingState(
        plan = FastingPlan.fromKey(prefs.getString(KEY_FASTING_PLAN, FastingPlan.PLAN_16_8.key)),
        durationHours = prefs.getInt(KEY_FASTING_DURATION_HOURS, 16).coerceIn(10, 23),
        lastMealHour = prefs.getInt(KEY_FASTING_LAST_HOUR, 20).coerceIn(0, 23),
        lastMealMinute = prefs.getInt(KEY_FASTING_LAST_MINUTE, 0).coerceIn(0, 59),
        isActive = prefs.getBoolean(KEY_FASTING_ACTIVE, false),
        startedAtMillis = prefs.getLong(KEY_FASTING_STARTED_AT, 0L)
    )

    private fun readTodayWaterMl(): Int {
        val today = todayDateKey()
        val storedDate = prefs.getString(KEY_WATER_DATE, "")
        return if (storedDate == today) prefs.getInt(KEY_WATER_ML, 0).coerceAtLeast(0) else 0
    }

    private fun readTodayManualSteps(): Int {
        val today = todayDateKey()
        return if (prefs.getString(KEY_STEP_DATE, "") == today) {
            prefs.getInt(KEY_MANUAL_STEPS, 0).coerceAtLeast(0)
        } else 0
    }

    private fun readTodaySensorSteps(): Int {
        val today = todayDateKey()
        return if (prefs.getString(KEY_STEP_DATE, "") == today) {
            prefs.getInt(KEY_SENSOR_STEPS, 0).coerceAtLeast(0)
        } else 0
    }

    private fun ensureStepDateCurrent() {
        val today = todayDateKey()
        if (prefs.getString(KEY_STEP_DATE, "") != today) {
            prefs.edit()
                .putString(KEY_STEP_DATE, today)
                .putInt(KEY_MANUAL_STEPS, 0)
                .putInt(KEY_SENSOR_STEPS, 0)
                .remove(KEY_SENSOR_BASELINE)
                .apply()
            _todayManualSteps.value = 0
            _todaySensorSteps.value = 0
        }
    }

    private fun computeAndAdvanceStreak(): Int {
        val today = todayDateKey()
        val lastDate = prefs.getString(KEY_STREAK_LAST_DATE, "") ?: ""
        val currentStreak = prefs.getInt(KEY_STREAK_COUNT, 0).coerceAtLeast(0)
        val isDev = prefs.getBoolean(KEY_DEVELOPER_MODE, false)
        val baseNext = when {
            lastDate == today -> currentStreak.coerceAtLeast(1)
            lastDate == yesterdayDateKey() -> currentStreak + 1
            else -> 1
        }
        val nextStreak = if (isDev) maxOf(baseNext, currentStreak, 30) else baseNext
        prefs.edit()
            .putString(KEY_STREAK_LAST_DATE, today)
            .putInt(KEY_STREAK_COUNT, nextStreak)
            .apply()
        return nextStreak
    }

    fun setLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANG, language.code).apply()
        _settings.value = _settings.value.copy(language = language)
    }

    fun setThemeMode(mode: AppThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.key).apply()
        _settings.value = _settings.value.copy(themeMode = mode)
    }

    fun setByokApiKey(key: String) {
        val clean = key.trim()
        prefs.edit().putString(KEY_BYOK_API_KEY, clean).apply()
        _settings.value = _settings.value.copy(byokApiKey = clean)
    }

    fun setCoachTourCompleted(completed: Boolean) {
        prefs.edit().putBoolean(KEY_COACH_TOUR_COMPLETED, completed).apply()
        _settings.value = _settings.value.copy(coachTourCompleted = completed)
    }

    fun setDeveloperMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DEVELOPER_MODE, enabled).apply()
        _settings.value = _settings.value.copy(developerModeEnabled = enabled)
    }

    fun getRedeemedPromoHashes(): Set<String> = readStringSetPref(KEY_REDEEMED_PROMO_HASHES)

    fun markPromoHashRedeemed(hash: String) {
        if (hash.isBlank()) return
        val next = getRedeemedPromoHashes().toMutableSet().apply { add(hash) }
        saveStringSetPref(KEY_REDEEMED_PROMO_HASHES, next)
    }

    fun activateDeveloperStats() {
        val today = todayDateKey()
        setDeveloperMode(true)
        val boostedStreak = maxOf(_streakDays.value, 30)
        prefs.edit()
            .putString(KEY_STREAK_LAST_DATE, today)
            .putInt(KEY_STREAK_COUNT, boostedStreak)
            .apply()
        _streakDays.value = boostedStreak
        // Fill today's program targets and water target so Patron dashboard stays complete
        setProgramCalorieDone(today, true)
        setProgramWorkoutDone(today, true)
        val goalWater = _goals.value.waterGoalMl.coerceAtLeast(2500)
        if (_todayWaterMl.value < goalWater) {
            prefs.edit()
                .putString(KEY_WATER_DATE, today)
                .putInt(KEY_WATER_ML, goalWater)
                .apply()
            _todayWaterMl.value = goalWater
        }
    }

    fun setCameraEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_CAMERA_ENABLED, enabled).apply()
        _settings.value = _settings.value.copy(cameraEnabled = enabled)
    }

    fun setMicEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_MIC_ENABLED, enabled).apply()
        _settings.value = _settings.value.copy(micEnabled = enabled)
    }

    fun setRetentionDays(days: Int) {
        val safe = if (days in ALLOWED_RETENTION_DAYS) days else 2
        prefs.edit().putInt(KEY_RETENTION_DAYS, safe).apply()
        _settings.value = _settings.value.copy(retentionDays = safe)
    }

    fun setMarketModuleEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_MARKET_MODULE_ENABLED, enabled).apply()
        _settings.value = _settings.value.copy(marketModuleEnabled = enabled)
    }

    fun setStepSensorEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_STEP_SENSOR_ENABLED, enabled).apply()
        _settings.value = _settings.value.copy(stepSensorEnabled = enabled)
    }

    fun setAddStepsToBurnedCalories(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ADD_STEPS_TO_BURNED, enabled).apply()
        _settings.value = _settings.value.copy(addStepsToBurnedCalories = enabled)
    }

    fun saveDailyGoals(goals: DailyGoals) {
        val safe = goals.copy(
            calorieGoal = goals.calorieGoal.coerceIn(800, 6000),
            carbGoalG = goals.carbGoalG.coerceIn(20, 800),
            proteinGoalG = goals.proteinGoalG.coerceIn(20, 400),
            fatGoalG = goals.fatGoalG.coerceIn(10, 250),
            waterGoalMl = goals.waterGoalMl.coerceIn(500, 8000),
            waterReminderHours = goals.waterReminderHours.coerceIn(1, 6),
            targetWeightKg = goals.targetWeightKg.coerceIn(25f, 250f),
            stepGoal = goals.stepGoal.coerceIn(500, 100000)
        )
        prefs.edit()
            .putInt(KEY_CALORIE_GOAL, safe.calorieGoal)
            .putInt(KEY_CARB_GOAL, safe.carbGoalG)
            .putInt(KEY_PROTEIN_GOAL, safe.proteinGoalG)
            .putInt(KEY_FAT_GOAL, safe.fatGoalG)
            .putInt(KEY_WATER_GOAL, safe.waterGoalMl)
            .putBoolean(KEY_WATER_REMINDER_ENABLED, safe.waterReminderEnabled)
            .putInt(KEY_WATER_REMINDER_HOURS, safe.waterReminderHours)
            .putFloat(KEY_TARGET_WEIGHT_KG, safe.targetWeightKg)
            .putInt(KEY_STEP_GOAL, safe.stepGoal)
            .apply()
        _goals.value = safe
    }

    fun setStepGoal(stepGoal: Int) {
        saveDailyGoals(_goals.value.copy(stepGoal = stepGoal))
    }

    fun addManualSteps(delta: Int) {
        ensureStepDateCurrent()
        val next = (_todayManualSteps.value + delta).coerceIn(0, 200000)
        prefs.edit()
            .putString(KEY_STEP_DATE, todayDateKey())
            .putInt(KEY_MANUAL_STEPS, next)
            .apply()
        _todayManualSteps.value = next
    }

    fun setCustomTotalSteps(totalSteps: Int) {
        ensureStepDateCurrent()
        val target = totalSteps.coerceIn(0, 200000)
        val sensorCurrent = _todaySensorSteps.value
        val nextManual = (target - sensorCurrent).coerceAtLeast(0)
        val nextSensor = if (target < sensorCurrent) target else sensorCurrent
        prefs.edit()
            .putString(KEY_STEP_DATE, todayDateKey())
            .putInt(KEY_MANUAL_STEPS, nextManual)
            .putInt(KEY_SENSOR_STEPS, nextSensor)
            .apply()
        _todayManualSteps.value = nextManual
        _todaySensorSteps.value = nextSensor
    }

    fun resetTodaySteps() {
        prefs.edit()
            .putString(KEY_STEP_DATE, todayDateKey())
            .putInt(KEY_MANUAL_STEPS, 0)
            .putInt(KEY_SENSOR_STEPS, 0)
            .remove(KEY_SENSOR_BASELINE)
            .apply()
        _todayManualSteps.value = 0
        _todaySensorSteps.value = 0
    }

    fun updateSensorStepsToday(sensorSteps: Int) {
        ensureStepDateCurrent()
        val safe = sensorSteps.coerceIn(0, 200000)
        prefs.edit()
            .putString(KEY_STEP_DATE, todayDateKey())
            .putInt(KEY_SENSOR_STEPS, safe)
            .apply()
        _todaySensorSteps.value = safe
    }

    fun getSensorBaselineForToday(): Float? {
        ensureStepDateCurrent()
        return if (prefs.contains(KEY_SENSOR_BASELINE)) prefs.getFloat(KEY_SENSOR_BASELINE, 0f) else null
    }

    fun saveSensorBaselineForToday(baseline: Float) {
        prefs.edit()
            .putString(KEY_STEP_DATE, todayDateKey())
            .putFloat(KEY_SENSOR_BASELINE, baseline)
            .apply()
    }

    fun setWaterGoalMl(goalMl: Int) {
        saveDailyGoals(_goals.value.copy(waterGoalMl = goalMl))
    }

    fun setWaterReminder(enabled: Boolean, hours: Int = _goals.value.waterReminderHours) {
        saveDailyGoals(_goals.value.copy(waterReminderEnabled = enabled, waterReminderHours = hours))
    }

    fun setTargetWeightKg(kg: Float) {
        saveDailyGoals(_goals.value.copy(targetWeightKg = kg))
    }

    fun addWaterMl(deltaMl: Int) {
        val today = todayDateKey()
        val current = if (prefs.getString(KEY_WATER_DATE, "") == today) prefs.getInt(KEY_WATER_ML, 0) else 0
        val next = (current + deltaMl).coerceAtLeast(0)
        prefs.edit()
            .putString(KEY_WATER_DATE, today)
            .putInt(KEY_WATER_ML, next)
            .apply()
        _todayWaterMl.value = next
    }

    fun saveFastingState(state: FastingState) {
        val safe = state.copy(
            durationHours = state.durationHours.coerceIn(10, 23),
            lastMealHour = state.lastMealHour.coerceIn(0, 23),
            lastMealMinute = state.lastMealMinute.coerceIn(0, 59)
        )
        prefs.edit()
            .putString(KEY_FASTING_PLAN, safe.plan.key)
            .putInt(KEY_FASTING_DURATION_HOURS, safe.durationHours)
            .putInt(KEY_FASTING_LAST_HOUR, safe.lastMealHour)
            .putInt(KEY_FASTING_LAST_MINUTE, safe.lastMealMinute)
            .putBoolean(KEY_FASTING_ACTIVE, safe.isActive)
            .putLong(KEY_FASTING_STARTED_AT, safe.startedAtMillis)
            .apply()
        _fastingState.value = safe
    }

    private fun readFastingHistory(): List<FastingHistoryEntry> {
        val raw = prefs.getString(KEY_FASTING_HISTORY_JSON, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        FastingHistoryEntry(
                            id = obj.optLong("id", System.currentTimeMillis() + i),
                            planLabel = obj.optString("planLabel", "16:8"),
                            targetHours = obj.optInt("targetHours", 16),
                            startedAtMillis = obj.optLong("startedAtMillis", 0L),
                            endedAtMillis = obj.optLong("endedAtMillis", 0L),
                            elapsedMinutes = obj.optInt("elapsedMinutes", 0),
                            completedTarget = obj.optBoolean("completedTarget", false)
                        )
                    )
                }
            }.sortedByDescending { it.endedAtMillis }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveFastingHistoryList(list: List<FastingHistoryEntry>) {
        val trimmed = list.sortedByDescending { it.endedAtMillis }.take(100)
        val arr = JSONArray()
        trimmed.forEach { entry ->
            arr.put(
                JSONObject()
                    .put("id", entry.id)
                    .put("planLabel", entry.planLabel)
                    .put("targetHours", entry.targetHours)
                    .put("startedAtMillis", entry.startedAtMillis)
                    .put("endedAtMillis", entry.endedAtMillis)
                    .put("elapsedMinutes", entry.elapsedMinutes)
                    .put("completedTarget", entry.completedTarget)
            )
        }
        prefs.edit().putString(KEY_FASTING_HISTORY_JSON, arr.toString()).apply()
        _fastingHistory.value = trimmed
    }

    fun addFastingHistoryEntry(entry: FastingHistoryEntry) {
        saveFastingHistoryList(listOf(entry) + _fastingHistory.value)
    }

    fun deleteFastingHistoryEntry(id: Long) {
        saveFastingHistoryList(_fastingHistory.value.filterNot { it.id == id })
    }

    fun clearFastingHistory() {
        prefs.edit().remove(KEY_FASTING_HISTORY_JSON).apply()
        _fastingHistory.value = emptyList()
    }

    private fun readWorkoutPlan(): List<PlannedWorkoutItem> {
        val raw = prefs.getString(KEY_WORKOUT_PLAN_JSON, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val diffKey = obj.optString("difficulty", WorkoutDifficulty.MEDIUM.key)
                    val diff = WorkoutDifficulty.entries.firstOrNull { it.key == diffKey } ?: WorkoutDifficulty.MEDIUM
                    add(
                        PlannedWorkoutItem(
                            uid = obj.optLong("uid", System.currentTimeMillis() + i),
                            sportId = obj.optString("sportId", ""),
                            name = obj.optString("name", "Spor"),
                            durationMinutes = obj.optInt("durationMinutes", 15).coerceIn(1, 600),
                            sets = obj.optInt("sets", 1).coerceIn(1, 50),
                            reps = obj.optInt("reps", 1).coerceIn(1, 500),
                            difficulty = diff,
                            extraWeightKg = obj.optDouble("extraWeightKg", 0.0).toFloat().coerceIn(0f, 300f),
                            estimatedKcal = obj.optInt("estimatedKcal", 50).coerceIn(1, 5000)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveWorkoutPlan(items: List<PlannedWorkoutItem>) {
        val arr = JSONArray()
        items.take(30).forEach { item ->
            arr.put(
                JSONObject()
                    .put("uid", item.uid)
                    .put("sportId", item.sportId)
                    .put("name", item.name)
                    .put("durationMinutes", item.durationMinutes)
                    .put("sets", item.sets)
                    .put("reps", item.reps)
                    .put("difficulty", item.difficulty.key)
                    .put("extraWeightKg", item.extraWeightKg.toDouble())
                    .put("estimatedKcal", item.estimatedKcal)
            )
        }
        prefs.edit().putString(KEY_WORKOUT_PLAN_JSON, arr.toString()).apply()
        _workoutPlan.value = items.take(30)
    }

    fun clearWorkoutPlan() {
        prefs.edit().remove(KEY_WORKOUT_PLAN_JSON).apply()
        _workoutPlan.value = emptyList()
    }

    private fun readCustomExercises(): List<CustomExercise> {
        val raw = prefs.getString(KEY_CUSTOM_EXERCISES_JSON, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        CustomExercise(
                            id = obj.optLong("id", System.currentTimeMillis() + i),
                            name = obj.optString("name", "Özel Hareket"),
                            kcalPerMin = obj.optDouble("kcalPerMin", 5.5).toFloat().coerceIn(1.5f, 20f),
                            note = obj.optString("note", ""),
                            isHard = obj.optBoolean("isHard", false),
                            isStepBased = obj.optBoolean("isStepBased", false)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun addCustomExercise(exercise: CustomExercise) {
        val next = listOf(exercise) + _customExercises.value
        saveCustomExercises(next)
    }

    fun deleteCustomExercise(id: Long) {
        saveCustomExercises(_customExercises.value.filterNot { it.id == id })
    }

    private fun saveCustomExercises(list: List<CustomExercise>) {
        val trimmed = list.take(50)
        val arr = JSONArray()
        trimmed.forEach { ex ->
            arr.put(
                JSONObject()
                    .put("id", ex.id)
                    .put("name", ex.name)
                    .put("kcalPerMin", ex.kcalPerMin.toDouble())
                    .put("note", ex.note)
                    .put("isHard", ex.isHard)
                    .put("isStepBased", ex.isStepBased)
            )
        }
        prefs.edit().putString(KEY_CUSTOM_EXERCISES_JSON, arr.toString()).apply()
        _customExercises.value = trimmed
    }

    private fun readStringSetPref(key: String): Set<String> {
        val raw = prefs.getString(key, null) ?: return emptySet()
        return try {
            val arr = JSONArray(raw)
            buildSet {
                for (i in 0 until arr.length()) {
                    val v = arr.optString(i)
                    if (v.isNotBlank()) add(v)
                }
            }
        } catch (_: Exception) {
            emptySet()
        }
    }

    private fun saveStringSetPref(key: String, values: Set<String>) {
        val arr = JSONArray()
        values.forEach { arr.put(it) }
        prefs.edit().putString(key, arr.toString()).apply()
    }

    /**
     * Strictly locks past dates: only today (or future if system clock shifted) may be updated automatically.
     * Past missed days remain permanently immutable.
     */
    fun setProgramCalorieDone(dateKey: String, done: Boolean) {
        if (dateKey != todayDateKey()) return
        val next = _programCalorieDoneDates.value.toMutableSet()
        if (done) next.add(dateKey) else next.remove(dateKey)
        saveStringSetPref(KEY_PROGRAM_CAL_DATES, next)
        _programCalorieDoneDates.value = next
    }

    fun setProgramWorkoutDone(dateKey: String, done: Boolean) {
        if (dateKey != todayDateKey()) return
        val next = _programWorkoutDoneDates.value.toMutableSet()
        if (done) next.add(dateKey) else next.remove(dateKey)
        saveStringSetPref(KEY_PROGRAM_SPORT_DATES, next)
        _programWorkoutDoneDates.value = next
    }

    fun exportBackupJson(): String {
        val root = JSONObject()
        val p = _userProfile.value
        root.put("profile", JSONObject().apply {
            put("name", p.name)
            put("weightKg", p.weightKg.toDouble())
            put("heightCm", p.heightCm)
            put("age", p.age)
            put("gender", p.gender.key)
            put("targetWeightKg", p.targetWeightKg.toDouble())
            put("isCompleted", p.isCompleted)
            put("weeklyPaceKg", p.weeklyPaceKg.toDouble())
            put("activityLevel", p.activityLevel)
            put("sportLevel", p.sportLevel)
            put("restDays", p.restDays.sorted().joinToString(","))
            put("challenges", p.challenges.joinToString(","))
            put("sleepHours", p.sleepHours)
            put("waterHabit", p.waterHabit)
            put("preferredFastingPlan", p.preferredFastingPlan)
            put("programTotalDays", p.programTotalDays)
            put("programStartDateKey", p.programStartDateKey)
            put("chronicConditions", p.chronicConditions.joinToString(","))
            put("injuriesOrJoints", p.injuriesOrJoints.joinToString(","))
            put("medicationOrSupplements", p.medicationOrSupplements)
            put("medicationNote", p.medicationNote)
            put("dailyWorkoutMinutes", p.dailyWorkoutMinutes)
            put("carbFrequency", p.carbFrequency)
            put("proteinFrequency", p.proteinFrequency)
            put("fatPreference", p.fatPreference)
            put("overeatingFrequency", p.overeatingFrequency)
            put("mealPattern", p.mealPattern)
            put("showOnboardingEmojis", p.showOnboardingEmojis)
        })
        val g = _goals.value
        root.put("goals", JSONObject().apply {
            put("calorieGoal", g.calorieGoal)
            put("carbGoalG", g.carbGoalG)
            put("proteinGoalG", g.proteinGoalG)
            put("fatGoalG", g.fatGoalG)
            put("waterGoalMl", g.waterGoalMl)
            put("targetWeightKg", g.targetWeightKg.toDouble())
            put("stepGoal", g.stepGoal)
        })
        root.put("themeMode", _settings.value.themeMode.key)
        root.put("coachTourCompleted", _settings.value.coachTourCompleted)
        root.put("developerModeEnabled", _settings.value.developerModeEnabled)
        root.put("redeemedPromoHashes", JSONArray(getRedeemedPromoHashes().toList()))
        root.put("programCalorieDoneDates", JSONArray(_programCalorieDoneDates.value.toList()))
        root.put("programWorkoutDoneDates", JSONArray(_programWorkoutDoneDates.value.toList()))
        root.put("fastingHistoryJson", prefs.getString(KEY_FASTING_HISTORY_JSON, "[]"))
        root.put("customExercisesJson", prefs.getString(KEY_CUSTOM_EXERCISES_JSON, "[]"))
        root.put("exerciseImageSlotsJson", prefs.getString(KEY_EXERCISE_IMAGE_SLOTS_JSON, "{}"))
        root.put("bodyScanJson", prefs.getString(KEY_BODY_SCAN_JSON, ""))
        root.put("favoriteRecipeIds", JSONArray(_favoriteRecipeIds.value.toList()))
        root.put("customFavoriteRecipesJson", prefs.getString(KEY_CUSTOM_FAVORITE_RECIPES_JSON, "[]"))
        return root.toString(2)
    }

    fun importBackupJson(raw: String): Boolean {
        return try {
            val root = JSONObject(raw)
            root.optJSONObject("profile")?.let { obj ->
                val restDays = obj.optString("restDays", "6,7")
                    .split(",").mapNotNull { it.trim().toIntOrNull() }.filter { it in 1..7 }.toSet()
                val challenges = obj.optString("challenges", "")
                    .split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
                saveUserProfile(
                    UserProfile(
                        name = obj.optString("name", ""),
                        weightKg = obj.optDouble("weightKg", 70.0).toFloat(),
                        heightCm = obj.optInt("heightCm", 170),
                        age = obj.optInt("age", 25),
                        gender = GenderOption.fromKey(obj.optString("gender", GenderOption.UNSPECIFIED.key)),
                        targetWeightKg = obj.optDouble("targetWeightKg", 65.0).toFloat(),
                        isCompleted = obj.optBoolean("isCompleted", true),
                        weeklyPaceKg = obj.optDouble("weeklyPaceKg", 0.6).toFloat(),
                        activityLevel = obj.optString("activityLevel", "light"),
                        sportLevel = obj.optString("sportLevel", "beginner"),
                        restDays = restDays,
                        challenges = challenges,
                        sleepHours = obj.optString("sleepHours", "7_8"),
                        waterHabit = obj.optString("waterHabit", "mid"),
                        preferredFastingPlan = obj.optString("preferredFastingPlan", "16_8"),
                        programTotalDays = obj.optInt("programTotalDays", 60),
                        programStartDateKey = obj.optString("programStartDateKey", todayDateKey()),
                        chronicConditions = obj.optString("chronicConditions", "")
                            .split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet(),
                        injuriesOrJoints = obj.optString("injuriesOrJoints", "")
                            .split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet(),
                        medicationOrSupplements = obj.optString("medicationOrSupplements", "none"),
                        medicationNote = obj.optString("medicationNote", ""),
                        dailyWorkoutMinutes = obj.optInt("dailyWorkoutMinutes", 25).coerceIn(5, 180),
                        carbFrequency = obj.optString("carbFrequency", "medium").ifBlank { "medium" },
                        proteinFrequency = obj.optString("proteinFrequency", "medium").ifBlank { "medium" },
                        fatPreference = obj.optString("fatPreference", "balanced").ifBlank { "balanced" },
                        overeatingFrequency = obj.optString("overeatingFrequency", "sometimes").ifBlank { "sometimes" },
                        mealPattern = obj.optString("mealPattern", "three_meals").ifBlank { "three_meals" },
                        showOnboardingEmojis = obj.optBoolean("showOnboardingEmojis", true)
                    )
                )
            }
            root.optJSONObject("goals")?.let { obj ->
                saveDailyGoals(
                    _goals.value.copy(
                        calorieGoal = obj.optInt("calorieGoal", 2000),
                        carbGoalG = obj.optInt("carbGoalG", 220),
                        proteinGoalG = obj.optInt("proteinGoalG", 120),
                        fatGoalG = obj.optInt("fatGoalG", 65),
                        waterGoalMl = obj.optInt("waterGoalMl", 2500),
                        targetWeightKg = obj.optDouble("targetWeightKg", 65.0).toFloat(),
                        stepGoal = obj.optInt("stepGoal", 8000)
                    )
                )
            }
            root.optString("themeMode", "").takeIf { it.isNotBlank() }?.let {
                setThemeMode(AppThemeMode.fromKey(it))
            }
            if (root.has("coachTourCompleted")) {
                setCoachTourCompleted(root.optBoolean("coachTourCompleted", false))
            }
            if (root.has("developerModeEnabled")) {
                setDeveloperMode(root.optBoolean("developerModeEnabled", false))
            }
            root.optJSONArray("redeemedPromoHashes")?.let { arr ->
                val set = buildSet {
                    for (i in 0 until arr.length()) arr.optString(i).takeIf { it.isNotBlank() }?.let(::add)
                }
                saveStringSetPref(KEY_REDEEMED_PROMO_HASHES, set)
            }
            root.optJSONArray("programCalorieDoneDates")?.let { arr ->
                val set = buildSet {
                    for (i in 0 until arr.length()) arr.optString(i).takeIf { it.isNotBlank() }?.let(::add)
                }
                saveStringSetPref(KEY_PROGRAM_CAL_DATES, set)
                _programCalorieDoneDates.value = set
            }
            root.optJSONArray("programWorkoutDoneDates")?.let { arr ->
                val set = buildSet {
                    for (i in 0 until arr.length()) arr.optString(i).takeIf { it.isNotBlank() }?.let(::add)
                }
                saveStringSetPref(KEY_PROGRAM_SPORT_DATES, set)
                _programWorkoutDoneDates.value = set
            }
            root.optString("fastingHistoryJson", "").takeIf { it.isNotBlank() }?.let {
                prefs.edit().putString(KEY_FASTING_HISTORY_JSON, it).apply()
                _fastingHistory.value = readFastingHistory()
            }
            root.optString("customExercisesJson", "").takeIf { it.isNotBlank() }?.let {
                prefs.edit().putString(KEY_CUSTOM_EXERCISES_JSON, it).apply()
                _customExercises.value = readCustomExercises()
            }
            root.optString("exerciseImageSlotsJson", "").takeIf { it.isNotBlank() }?.let {
                prefs.edit().putString(KEY_EXERCISE_IMAGE_SLOTS_JSON, it).apply()
                _exerciseImageSlots.value = readExerciseImageSlots()
            }
            root.optString("bodyScanJson", "").takeIf { it.isNotBlank() }?.let {
                prefs.edit().putString(KEY_BODY_SCAN_JSON, it).apply()
                _bodyScanResult.value = readBodyScanResult()
            }
            root.optJSONArray("favoriteRecipeIds")?.let { arr ->
                val set = buildSet {
                    for (i in 0 until arr.length()) arr.optString(i).takeIf { it.isNotBlank() }?.let(::add)
                }
                saveStringSetPref(KEY_FAVORITE_RECIPE_IDS, set)
                _favoriteRecipeIds.value = set
            }
            root.optString("customFavoriteRecipesJson", "").takeIf { it.isNotBlank() }?.let {
                prefs.edit().putString(KEY_CUSTOM_FAVORITE_RECIPES_JSON, it).apply()
                _customFavoriteRecipes.value = readCustomFavoriteRecipes()
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    fun clearProgramData() {
        prefs.edit()
            .remove(KEY_PROGRAM_CAL_DATES)
            .remove(KEY_PROGRAM_SPORT_DATES)
            .apply()
        _programCalorieDoneDates.value = emptySet()
        _programWorkoutDoneDates.value = emptySet()
    }

    // TEMP_TEST_RESET_START
    /**
     * Temporary full-app reset for QA testing (remove before release by disabling ENABLE_TEMP_TEST_RESET).
     * Clears ALL SharedPreferences keys and resets flows to fresh-install BLACK theme + incomplete onboarding.
     */
    fun resetEntireAppForTesting() {
        prefs.edit().clear().apply()
        _settings.value = readSettings()
        _goals.value = readGoals()
        _fastingState.value = readFastingState()
        _todayWaterMl.value = 0
        _todayManualSteps.value = 0
        _todaySensorSteps.value = 0
        _userProfile.value = readUserProfile()
        _fastingHistory.value = emptyList()
        _workoutPlan.value = emptyList()
        _customExercises.value = emptyList()
        _programCalorieDoneDates.value = emptySet()
        _programWorkoutDoneDates.value = emptySet()
        _exerciseImageSlots.value = emptyMap()
        _bodyScanResult.value = null
        _favoriteRecipeIds.value = emptySet()
        _customFavoriteRecipes.value = emptyList()
        _streakDays.value = 1
    }
    // TEMP_TEST_RESET_END

    fun refreshTodayWaterIfDayChanged() {
        _todayWaterMl.value = readTodayWaterMl()
        _todayManualSteps.value = readTodayManualSteps()
        _todaySensorSteps.value = readTodaySensorSteps()
        _streakDays.value = computeAndAdvanceStreak()
    }

    fun isShoppingSeeded(): Boolean = prefs.getBoolean(KEY_SHOPPING_SEEDED, false)

    fun markShoppingSeeded() {
        prefs.edit().putBoolean(KEY_SHOPPING_SEEDED, true).apply()
    }

    fun getCachedWeather(): CachedWeather? {
        if (!prefs.contains(KEY_WEATHER_TEMP)) return null
        val condition = prefs.getString(KEY_WEATHER_CONDITION, null)?.takeIf { it.isNotBlank() } ?: return null
        return CachedWeather(
            temperatureC = prefs.getInt(KEY_WEATHER_TEMP, 0),
            rainProbability = prefs.getInt(KEY_WEATHER_RAIN, 0),
            conditionWord = condition,
            updatedAtMillis = prefs.getLong(KEY_WEATHER_TIME, 0L)
        )
    }

    fun saveCachedWeather(weather: CachedWeather) {
        prefs.edit()
            .putInt(KEY_WEATHER_TEMP, weather.temperatureC)
            .putInt(KEY_WEATHER_RAIN, weather.rainProbability)
            .putString(KEY_WEATHER_CONDITION, weather.conditionWord)
            .putLong(KEY_WEATHER_TIME, weather.updatedAtMillis)
            .apply()
    }

    fun getLastDailyNotifDate(): String = prefs.getString(KEY_DAILY_NOTIF_DATE, "") ?: ""
    fun getLastDailyNotifIndex(): Int = prefs.getInt(KEY_DAILY_NOTIF_INDEX, -1)

    fun markDailyNotifShown(dateKey: String, index: Int) {
        prefs.edit()
            .putString(KEY_DAILY_NOTIF_DATE, dateKey)
            .putInt(KEY_DAILY_NOTIF_INDEX, index)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "f_kalori_prefs"
        private const val KEY_LANG = "lang"
        private const val KEY_THEME_MODE = "theme_mode_v3"
        private const val KEY_BYOK_API_KEY = "byok_api_key_v1"
        private const val KEY_COACH_TOUR_COMPLETED = "coach_tour_completed_v1"
        private const val KEY_CAMERA_ENABLED = "camera_enabled"
        private const val KEY_MIC_ENABLED = "mic_enabled"
        private const val KEY_RETENTION_DAYS = "retention_days"
        private const val KEY_MARKET_MODULE_ENABLED = "market_module_enabled"
        private const val KEY_SHOPPING_SEEDED = "shopping_seeded"
        private const val KEY_WEATHER_TEMP = "weather_temp_c"
        private const val KEY_WEATHER_RAIN = "weather_rain_prob"
        private const val KEY_WEATHER_CONDITION = "weather_condition_word"
        private const val KEY_WEATHER_TIME = "weather_updated_at"
        private const val KEY_DAILY_NOTIF_DATE = "daily_notif_date"
        private const val KEY_DAILY_NOTIF_INDEX = "daily_notif_index"

        private const val KEY_CALORIE_GOAL = "goal_calorie"
        private const val KEY_CARB_GOAL = "goal_carb_g"
        private const val KEY_PROTEIN_GOAL = "goal_protein_g"
        private const val KEY_FAT_GOAL = "goal_fat_g"
        private const val KEY_WATER_GOAL = "goal_water_ml"
        private const val KEY_WATER_REMINDER_ENABLED = "water_reminder_enabled"
        private const val KEY_WATER_REMINDER_HOURS = "water_reminder_hours"
        private const val KEY_TARGET_WEIGHT_KG = "target_weight_kg"

        private const val KEY_WATER_DATE = "water_date"
        private const val KEY_WATER_ML = "water_ml"

        private const val KEY_FASTING_PLAN = "fasting_plan"
        private const val KEY_FASTING_DURATION_HOURS = "fasting_duration_hours"
        private const val KEY_FASTING_LAST_HOUR = "fasting_last_hour"
        private const val KEY_FASTING_LAST_MINUTE = "fasting_last_minute"
        private const val KEY_FASTING_ACTIVE = "fasting_active"
        private const val KEY_FASTING_STARTED_AT = "fasting_started_at"

        private const val KEY_STREAK_LAST_DATE = "streak_last_date"
        private const val KEY_STREAK_COUNT = "streak_count"

        private const val KEY_STEP_SENSOR_ENABLED = "step_sensor_enabled"
        private const val KEY_ADD_STEPS_TO_BURNED = "add_steps_to_burned"
        private const val KEY_STEP_GOAL = "goal_step_count"
        private const val KEY_STEP_DATE = "step_date"
        private const val KEY_MANUAL_STEPS = "step_manual_count"
        private const val KEY_SENSOR_STEPS = "step_sensor_count"
        private const val KEY_SENSOR_BASELINE = "step_sensor_baseline"

        private const val KEY_PROFILE_NAME = "profile_name"
        private const val KEY_PROFILE_WEIGHT = "profile_weight_kg"
        private const val KEY_PROFILE_HEIGHT = "profile_height_cm"
        private const val KEY_PROFILE_AGE = "profile_age"
        private const val KEY_PROFILE_GENDER = "profile_gender"
        private const val KEY_PROFILE_COMPLETED = "profile_completed"
        private const val KEY_PROFILE_PACE = "profile_weekly_pace_kg"
        private const val KEY_PROFILE_ACTIVITY = "profile_activity_level"
        private const val KEY_PROFILE_SPORT_LEVEL = "profile_sport_level"
        private const val KEY_PROFILE_REST_DAYS = "profile_rest_days"
        private const val KEY_PROFILE_CHALLENGES = "profile_challenges"
        private const val KEY_PROFILE_SLEEP = "profile_sleep_hours"
        private const val KEY_PROFILE_WATER_HABIT = "profile_water_habit"
        private const val KEY_PROFILE_FASTING_PREF = "profile_fasting_pref"
        private const val KEY_PROGRAM_TOTAL_DAYS = "program_total_days"
        private const val KEY_PROGRAM_START_DATE = "program_start_date"
        private const val KEY_PROFILE_CHRONIC = "profile_chronic_conditions"
        private const val KEY_PROFILE_INJURIES = "profile_injuries_joints"
        private const val KEY_PROFILE_MEDICATION = "profile_medication_type"
        private const val KEY_PROFILE_MEDICATION_NOTE = "profile_medication_note"
        private const val KEY_PROFILE_DAILY_WORKOUT_MIN = "profile_daily_workout_minutes"
        private const val KEY_PROFILE_CARB_FREQ = "profile_carb_frequency"
        private const val KEY_PROFILE_PROTEIN_FREQ = "profile_protein_frequency"
        private const val KEY_PROFILE_FAT_PREF = "profile_fat_preference"
        private const val KEY_PROFILE_OVEREATING = "profile_overeating_frequency"
        private const val KEY_PROFILE_MEAL_PATTERN = "profile_meal_pattern"
        private const val KEY_PROFILE_SHOW_EMOJIS = "profile_show_onboarding_emojis"

        private const val KEY_FASTING_HISTORY_JSON = "fasting_history_v1"
        private const val KEY_WORKOUT_PLAN_JSON = "f_kalori_workout_plan_v1"
        private const val KEY_CUSTOM_EXERCISES_JSON = "f_kalori_custom_exercises_v1"
        private const val KEY_PROGRAM_CAL_DATES = "f_kalori_program_cal_dates_v1"
        private const val KEY_PROGRAM_SPORT_DATES = "f_kalori_program_sport_dates_v1"
        private const val KEY_EXERCISE_IMAGE_SLOTS_JSON = "f_kalori_exercise_image_slots_v1"
        private const val KEY_BODY_SCAN_JSON = "f_kalori_body_scan_v1"
        private const val KEY_FAVORITE_RECIPE_IDS = "f_kalori_favorite_recipe_ids_v1"
        private const val KEY_CUSTOM_FAVORITE_RECIPES_JSON = "f_kalori_custom_favorite_recipes_v1"
        private const val KEY_DEVELOPER_MODE = "f_kalori_developer_mode_v1"
        private const val KEY_REDEEMED_PROMO_HASHES = "f_kalori_redeemed_promo_v1"

        val ALLOWED_RETENTION_DAYS = listOf(2, 3, 7)

        fun todayDateKey(): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

        fun yesterdayDateKey(): String {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -1)
            return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
        }
    }
}
