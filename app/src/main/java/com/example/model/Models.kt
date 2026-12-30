package com.example.model

import android.net.Uri

enum class AppTab {
    // Primary floating glass bottom bar tabs
    TODAY,
    FITNESS,
    AI_CHAT,
    PROGRESS,
    BADGES,
    MARKET,
    // Secondary screens accessed via header / profile / quick-add (+)
    PROGRAM,
    FASTING,
    MEAL,
    LABEL,
    LIST,
    HISTORY,
    BODY_SCAN,
    RECIPES,
    SETTINGS
}

enum class AppThemeMode(val key: String, val trLabel: String, val enLabel: String) {
    WHITE("white", "Beyaz (Açık)", "White (Light)"),
    BLACK("black", "Siyah (Koyu)", "Black (Dark)");

    fun label(language: AppLanguage): String = when (language) {
        AppLanguage.TR -> trLabel
        AppLanguage.AR -> if (this == WHITE) "أبيض (فاتح)" else "أسود (داكن)"
        AppLanguage.JA -> if (this == WHITE) "ホワイト (ライト)" else "ブラック (ダーク)"
        AppLanguage.ZH -> if (this == WHITE) "白色 (浅色)" else "黑色 (深色)"
        AppLanguage.RU -> if (this == WHITE) "Белая (светлая)" else "Чёрная (тёмная)"
        else -> enLabel
    }

    companion object {
        fun fromKey(key: String?): AppThemeMode =
            entries.firstOrNull { it.key == key } ?: WHITE
    }
}

enum class ListSubTab {
    SHOPPING,
    PANTRY
}

enum class ChatMode {
    CALORIE,
    RECIPE
}

enum class AppLanguage(
    val code: String,
    val nativeLabel: String,
    val isRtl: Boolean = false
) {
    TR("tr", "Türkçe"),
    EN("en", "English"),
    AR("ar", "العربية", isRtl = true),
    JA("ja", "日本語"),
    ZH("zh", "中文"),
    RU("ru", "Русский");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: TR
    }
}

enum class ScanType(val dbValue: String) {
    LABEL("label"),
    MEAL("meal");

    companion object {
        fun fromDbValue(value: String): ScanType =
            if (value == MEAL.dbValue) MEAL else LABEL
    }
}

enum class FastingPlan(val key: String, val label: String, val defaultFastingHours: Int) {
    PLAN_16_8("16_8", "16:8", 16),
    PLAN_16_9("16_9", "16:9", 16),
    CUSTOM("custom", "Özel", 14);

    companion object {
        fun fromKey(key: String?): FastingPlan =
            entries.firstOrNull { it.key == key } ?: PLAN_16_8
    }
}

data class FastingState(
    val plan: FastingPlan = FastingPlan.PLAN_16_8,
    val durationHours: Int = 16,
    val lastMealHour: Int = 20,
    val lastMealMinute: Int = 0,
    val isActive: Boolean = false,
    val startedAtMillis: Long = 0L
) {
    val firstMealHour: Int
        get() = (lastMealHour + durationHours) % 24
    val firstMealMinute: Int
        get() = lastMealMinute
}

data class FastingHistoryEntry(
    val id: Long,
    val planLabel: String,
    val targetHours: Int,
    val startedAtMillis: Long,
    val endedAtMillis: Long,
    val elapsedMinutes: Int,
    val completedTarget: Boolean
)

data class DailyGoals(
    val calorieGoal: Int = 2000,
    val carbGoalG: Int = 220,
    val proteinGoalG: Int = 120,
    val fatGoalG: Int = 65,
    val waterGoalMl: Int = 2500,
    val waterReminderEnabled: Boolean = false,
    val waterReminderHours: Int = 2,
    val targetWeightKg: Float = 70.0f,
    val stepGoal: Int = 8000
)

data class CoachContext(
    val eatenKcal: Int,
    val burnedKcal: Int,
    val calorieGoal: Int,
    val remainingKcal: Int,
    val carbsG: Int,
    val proteinG: Int,
    val fatG: Int,
    val waterMl: Int,
    val waterGoalMl: Int,
    val fastingSummary: String,
    val currentWeightKg: Float?,
    val targetWeightKg: Float,
    val streakDays: Int,
    val todaySteps: Int = 0,
    val stepGoal: Int = 8000,
    val stepKcal: Int = 0,
    val todayWorkoutsSummary: String = "",
    val programSummary: String = ""
)

enum class GenderOption(val key: String, val trLabel: String, val enLabel: String) {
    FEMALE("female", "Kadın", "Female"),
    MALE("male", "Erkek", "Male"),
    UNSPECIFIED("unspecified", "Belirtmek istemiyorum", "Prefer not to say");

    fun label(language: AppLanguage): String = if (language == AppLanguage.TR) trLabel else enLabel

    companion object {
        fun fromKey(key: String?): GenderOption =
            entries.firstOrNull { it.key == key } ?: UNSPECIFIED
    }
}

data class UserProfile(
    val name: String = "",
    val weightKg: Float = 70f,
    val heightCm: Int = 170,
    val age: Int = 25,
    val gender: GenderOption = GenderOption.UNSPECIFIED,
    val targetWeightKg: Float = 65f,
    val isCompleted: Boolean = false,
    val weeklyPaceKg: Float = 0.6f,
    val activityLevel: String = "light",
    val sportLevel: String = "beginner",
    val restDays: Set<Int> = setOf(6, 7),
    val challenges: Set<String> = emptySet(),
    val sleepHours: String = "7_8",
    val waterHabit: String = "mid",
    val preferredFastingPlan: String = "16_8",
    val programTotalDays: Int = 60,
    val programStartDateKey: String = "",
    val chronicConditions: Set<String> = emptySet(),
    val injuriesOrJoints: Set<String> = emptySet(),
    val medicationOrSupplements: String = "none",
    val medicationNote: String = "",
    val dailyWorkoutMinutes: Int = 25,
    val carbFrequency: String = "medium",
    val proteinFrequency: String = "medium",
    val fatPreference: String = "balanced",
    val overeatingFrequency: String = "sometimes",
    val mealPattern: String = "three_meals",
    val showOnboardingEmojis: Boolean = true
)

data class CalculatedGoals(
    val calorieGoal: Int,
    val carbGoalG: Int,
    val proteinGoalG: Int,
    val fatGoalG: Int,
    val waterGoalMl: Int,
    val estimatedDays: Int = 60
)

data class ProgramDayStatus(
    val dayNumber: Int,
    val dateKey: String,
    val dayOfMonth: Int,
    val isRestDay: Boolean,
    val isToday: Boolean,
    val isPast: Boolean,
    val isFuture: Boolean,
    val calorieDone: Boolean,
    val workoutDone: Boolean
)

/**
 * Mifflin-St Jeor BMR/TDEE calculator with safe minimum calorie bounds,
 * balanced macros (45/25/30), and weight-based water goal rounded to 100 ml.
 */
object GoalCalculator {
    fun calculate(profile: UserProfile): CalculatedGoals {
        val w = profile.weightKg.coerceIn(30f, 250f)
        val h = profile.heightCm.coerceIn(100, 240)
        val a = profile.age.coerceIn(12, 110)

        val baseBmr = (10.0 * w) + (6.25 * h) - (5.0 * a)
        val bmr = when (profile.gender) {
            GenderOption.MALE -> baseBmr + 5.0
            GenderOption.FEMALE -> baseBmr - 161.0
            GenderOption.UNSPECIFIED -> baseBmr - 78.0
        }
        val activityMultiplier = when (profile.activityLevel) {
            "sedentary" -> 1.2
            "active" -> 1.55
            else -> 1.375
        }
        val tdee = bmr * activityMultiplier

        val diff = profile.targetWeightKg - w
        val safePace = profile.weeklyPaceKg.coerceIn(0.25f, 1.1f)
        val dailyAdjustment = (safePace * 7700.0) / 7.0
        val rawCal = when {
            diff <= -0.5f -> tdee - dailyAdjustment.coerceAtMost(750.0)
            diff >= 0.5f -> tdee + (dailyAdjustment * 0.65).coerceAtMost(500.0)
            else -> tdee
        }
        val minCal = when (profile.gender) {
            GenderOption.FEMALE -> 1200
            GenderOption.MALE -> 1400
            GenderOption.UNSPECIFIED -> 1300
        }
        val calorieGoal = ((kotlin.math.round(rawCal / 10.0) * 10.0).toInt()).coerceIn(minCal, 4500)
        // Flexible preference-aware macro split (no harsh upper caps on healthy fats)
        var pRatio = when (profile.proteinFrequency) {
            "high" -> 0.30
            "low" -> 0.22
            "none" -> 0.20
            else -> 0.27
        }
        var fRatio = when (profile.fatPreference) {
            "love" -> 0.35
            "low" -> 0.24
            "dislike" -> 0.20
            else -> 0.30
        }
        val carbBias = when (profile.carbFrequency) {
            "high" -> 0.06
            "low" -> -0.06
            "none" -> -0.10
            else -> 0.0
        }
        var cRatio = (1.0 - pRatio - fRatio + carbBias).coerceIn(0.22, 0.58)
        val sumRatio = pRatio + fRatio + cRatio
        pRatio /= sumRatio
        fRatio /= sumRatio
        cRatio /= sumRatio

        val proteinGoalG = kotlin.math.round((calorieGoal * pRatio) / 4.0).toInt().coerceIn(45, 450)
        val carbGoalG = kotlin.math.round((calorieGoal * cRatio) / 4.0).toInt().coerceIn(40, 700)
        val fatGoalG = kotlin.math.round((calorieGoal * fRatio) / 9.0).toInt().coerceIn(25, 300)
        val rawWater = (w * 32.0).toInt()
        val waterGoalMl = ((kotlin.math.round(rawWater / 100.0) * 100.0).toInt()).coerceIn(1500, 4500)
        val kgDiff = kotlin.math.abs(w - profile.targetWeightKg)
        val estimatedDays = if (kgDiff < 0.5f) {
            30
        } else {
            kotlin.math.ceil((kgDiff / safePace) * 7.0).toInt().coerceIn(14, 365)
        }

        return CalculatedGoals(
            calorieGoal = calorieGoal,
            carbGoalG = carbGoalG,
            proteinGoalG = proteinGoalG,
            fatGoalG = fatGoalG,
            waterGoalMl = waterGoalMl,
            estimatedDays = estimatedDays
        )
    }
}

data class NutritionAnalysis(
    val type: ScanType,
    val productName: String,
    val estimatedGram: String,
    val calories: String,
    val protein: String,
    val carbs: String,
    val fat: String,
    val sugar: String,
    val salt: String,
    val healthScore: Int,
    val scoreReason: String,
    val featuresAndUsage: String,
    val consumptionAndRisks: String,
    val allergensAndUnreadable: String,
    val oilIncluded: Boolean? = null
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val imageUri: Uri? = null,
    val isError: Boolean = false
)

data class AppSettings(
    val language: AppLanguage = AppLanguage.TR,
    val cameraEnabled: Boolean = true,
    val micEnabled: Boolean = true,
    val retentionDays: Int = 2,
    val marketModuleEnabled: Boolean = true,
    val stepSensorEnabled: Boolean = false,
    val addStepsToBurnedCalories: Boolean = true,
    val themeMode: AppThemeMode = AppThemeMode.WHITE,
    val byokApiKey: String = "",
    val coachTourCompleted: Boolean = false,
    val developerModeEnabled: Boolean = false
)

enum class StepSensorStatus {
    MANUAL,
    ACTIVE,
    PERMISSION_DENIED,
    UNAVAILABLE,
    ERROR
}

data class StepBurnSummary(
    val totalSteps: Int,
    val rawStepKcal: Int,
    val workoutsBurnedKcal: Int,
    val stepBasedWorkoutKcal: Int,
    val extraStepKcal: Int,
    val deductedOverlapKcal: Int,
    val effectiveBurnedKcal: Int
)

/**
 * Pure calculator preventing double-counting between logged step-based workouts
 * (Yürüyüş, Koşu, Walk, Run, Jogging) and daily step calories.
 */
object StepBurnCalculator {
    const val KCAL_PER_STEP = 0.04

    fun estimateStepCalories(steps: Int): Int =
        kotlin.math.round(steps.coerceAtLeast(0) * KCAL_PER_STEP).toInt()

    fun isStepBasedWorkout(name: String): Boolean {
        val lower = name.lowercase(java.util.Locale("tr", "TR"))
        return lower.contains("yürüyüş") ||
            lower.contains("yuruyus") ||
            lower.contains("koşu") ||
            lower.contains("kosu") ||
            lower.contains("sprint") ||
            lower.contains("merdiven") ||
            lower.contains("treadmill") ||
            lower.contains("stair") ||
            lower.contains("hike") ||
            lower.contains("hiking") ||
            lower.contains("adım") ||
            lower.contains("adim") ||
            lower.contains("walk") ||
            lower.contains("run") ||
            lower.contains("jog")
    }

    fun compute(
        totalSteps: Int,
        workoutNameAndKcal: List<Pair<String, Int>>,
        addStepsToBurned: Boolean
    ): StepBurnSummary {
        val safeSteps = totalSteps.coerceAtLeast(0)
        val rawStepKcal = estimateStepCalories(safeSteps)
        val workoutsBurned = workoutNameAndKcal.sumOf { it.second.coerceAtLeast(0) }
        val stepBasedWorkoutKcal = workoutNameAndKcal
            .filter { isStepBasedWorkout(it.first) }
            .sumOf { it.second.coerceAtLeast(0) }

        if (!addStepsToBurned) {
            return StepBurnSummary(
                totalSteps = safeSteps,
                rawStepKcal = rawStepKcal,
                workoutsBurnedKcal = workoutsBurned,
                stepBasedWorkoutKcal = stepBasedWorkoutKcal,
                extraStepKcal = 0,
                deductedOverlapKcal = 0,
                effectiveBurnedKcal = workoutsBurned
            )
        }

        val deducted = minOf(rawStepKcal, stepBasedWorkoutKcal)
        val extraStepKcal = (rawStepKcal - stepBasedWorkoutKcal).coerceAtLeast(0)
        return StepBurnSummary(
            totalSteps = safeSteps,
            rawStepKcal = rawStepKcal,
            workoutsBurnedKcal = workoutsBurned,
            stepBasedWorkoutKcal = stepBasedWorkoutKcal,
            extraStepKcal = extraStepKcal,
            deductedOverlapKcal = deducted,
            effectiveBurnedKcal = workoutsBurned + extraStepKcal
        )
    }
}

sealed interface AnalysisUiState {
    data object Idle : AnalysisUiState
    data object Loading : AnalysisUiState
    data class Success(val result: NutritionAnalysis) : AnalysisUiState
    data class Error(val message: String) : AnalysisUiState
}

data class PantryRecipeResult(
    val canMakeRecipe: Boolean,
    val recipeTitle: String,
    val recipeContent: String,
    val optionalExtras: String
)

sealed interface PantryRecipeUiState {
    data object Idle : PantryRecipeUiState
    data object Loading : PantryRecipeUiState
    data class Success(val result: PantryRecipeResult) : PantryRecipeUiState
    data class Error(val message: String) : PantryRecipeUiState
}

data class MarketResult(
    val id: String,
    val brand: String,
    val displayName: String,
    val distanceMeters: Int,
    val latitude: Double,
    val longitude: Double
)

sealed interface MarketFinderUiState {
    data object Idle : MarketFinderUiState
    data object Locating : MarketFinderUiState
    data object Loading : MarketFinderUiState
    data class Success(
        val locationLabel: String,
        val latitude: Double,
        val longitude: Double,
        val accuracyMeters: Int?,
        val markets: List<MarketResult>,
        val usedManualDistrict: Boolean
    ) : MarketFinderUiState
    data class Error(
        val message: String,
        val isNetworkError: Boolean
    ) : MarketFinderUiState
}

data class BodyScanResult(
    val bodyFatLowPct: Float = 18.4f,
    val bodyFatHighPct: Float = 24.2f,
    val muscleLowPct: Float = 38.5f,
    val muscleHighPct: Float = 42.1f,
    val leanBodyMassKg: Float = 62.1f,
    val bmi: Float = 22.1f,
    val waistHipRatio: Float = 0.81f,
    val postureKey: String = "balanced",
    val photoUriString: String = "",
    val usedAiVision: Boolean = false,
    val scannedAtMillis: Long = 0L,
    val isDefaultEstimate: Boolean = true
)

object BodyScanEstimator {
    const val MANDATORY_DISCLAIMER_TR =
        "Yapay Zeka Tahmini - Bu tarama sadece fotoğrafa dayalı dışsal bir tahmindir. Tıbbi teşhis veya analiz yerine geçmez, uygulamadaki kalori ve antrenman hedeflerinizi doğrudan etkilemez."

    fun estimateFromProfile(
        profile: UserProfile,
        photoUriString: String = "",
        usedAiVision: Boolean = false,
        isDefault: Boolean = true
    ): BodyScanResult {
        val hM = (profile.heightCm.coerceIn(120, 230) / 100f)
        val w = profile.weightKg.coerceIn(35f, 220f)
        val rawBmi = (w / (hM * hM)).coerceIn(15.0f, 45.0f)
        val bmi = kotlin.math.round(rawBmi * 10f) / 10f

        // Compute realistic non-medical external estimate ranges
        val isMale = profile.gender == GenderOption.MALE
        val baseFat = if (isMale) {
            (1.20f * bmi) + (0.23f * profile.age.coerceIn(14, 95)) - 16.2f
        } else {
            (1.20f * bmi) + (0.23f * profile.age.coerceIn(14, 95)) - 8.4f
        }
        val fatCenter = baseFat.coerceIn(10f, 42f)
        val fatLow = if (isDefault && photoUriString.isBlank()) 18.4f else kotlin.math.round((fatCenter - 2.9f).coerceAtLeast(8f) * 10f) / 10f
        val fatHigh = if (isDefault && photoUriString.isBlank()) 24.2f else kotlin.math.round((fatCenter + 2.9f).coerceAtMost(48f) * 10f) / 10f

        val muscleBase = if (isMale) 43.0f else 36.5f
        val sportBonus = when (profile.sportLevel) {
            "advanced" -> 2.8f
            "intermediate" -> 1.4f
            else -> 0f
        }
        val muscleMid = (muscleBase + sportBonus - (bmi - 22f).coerceAtLeast(0f) * 0.45f).coerceIn(26f, 52f)
        val muscleLow = if (isDefault && photoUriString.isBlank()) 38.5f else kotlin.math.round((muscleMid - 1.8f) * 10f) / 10f
        val muscleHigh = if (isDefault && photoUriString.isBlank()) 42.1f else kotlin.math.round((muscleMid + 1.8f) * 10f) / 10f

        val avgFatRatio = ((fatLow + fatHigh) / 2f) / 100f
        val leanKg = if (isDefault && photoUriString.isBlank()) {
            62.1f
        } else {
            kotlin.math.round((w * (1f - avgFatRatio)).coerceIn(28f, 120f) * 10f) / 10f
        }
        val whr = if (isDefault && photoUriString.isBlank()) {
            0.81f
        } else {
            val base = if (isMale) 0.84f else 0.77f
            kotlin.math.round((base + ((bmi - 22f) * 0.008f)).coerceIn(0.68f, 1.04f) * 100f) / 100f
        }
        val displayBmi = if (isDefault && photoUriString.isBlank()) 22.1f else bmi

        return BodyScanResult(
            bodyFatLowPct = fatLow,
            bodyFatHighPct = fatHigh,
            muscleLowPct = muscleLow,
            muscleHighPct = muscleHigh,
            leanBodyMassKg = leanKg,
            bmi = displayBmi,
            waistHipRatio = whr,
            postureKey = "balanced",
            photoUriString = photoUriString,
            usedAiVision = usedAiVision,
            scannedAtMillis = if (isDefault && photoUriString.isBlank()) 0L else System.currentTimeMillis(),
            isDefaultEstimate = isDefault && photoUriString.isBlank()
        )
    }
}
