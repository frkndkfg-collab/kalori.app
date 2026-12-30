package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

/**
 * Persistent 40-badge achievement store saved under exact key "f_kalori_badges_v1"
 * mirroring the localStorage contract.
 */
class BadgesRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private var state: BadgeStorageState = loadState()

    private val _unlockedBadges = MutableStateFlow(state.unlockedTimestamps.toMap())
    val unlockedBadges: StateFlow<Map<Int, Long>> = _unlockedBadges.asStateFlow()

    private val _newlyUnlocked = MutableSharedFlow<BadgeDefinition>(extraBufferCapacity = 8)
    val newlyUnlocked: SharedFlow<BadgeDefinition> = _newlyUnlocked.asSharedFlow()

    private fun loadState(): BadgeStorageState {
        val raw = prefs.getString(KEY_BADGES_V1, null) ?: return BadgeStorageState()
        return try {
            val json = JSONObject(raw)
            val unlocked = mutableMapOf<Int, Long>()
            val uObj = json.optJSONObject("unlocked")
            if (uObj != null) {
                val keys = uObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val id = k.toIntOrNull()
                    if (id != null && id in 1..60) {
                        unlocked[id] = uObj.optLong(k, System.currentTimeMillis())
                    }
                }
            }
            BadgeStorageState(
                unlockedTimestamps = unlocked,
                distinctMealNames = readStringSet(json.optJSONArray("distinctMealNames")),
                totalLabelScans = json.optInt("totalLabelScans", 0),
                calorieBandDates = readStringSet(json.optJSONArray("calorieBandDates")),
                totalBurnedKcal = json.optInt("totalBurnedKcal", 0),
                workoutDates = readStringSet(json.optJSONArray("workoutDates")),
                calorieDeductionCount = json.optInt("calorieDeductionCount", 0),
                completedFastsCount = json.optInt("completedFastsCount", 0),
                nightDisciplineDates = readStringSet(json.optJSONArray("nightDisciplineDates")),
                waterGoalDates = readStringSet(json.optJSONArray("waterGoalDates")),
                waterReminderDates = readStringSet(json.optJSONArray("waterReminderDates")),
                weightWeekKeys = readStringSet(json.optJSONArray("weightWeekKeys")),
                initialWeightKg = if (json.has("initialWeightKg") && !json.isNull("initialWeightKg")) {
                    json.optDouble("initialWeightKg").toFloat()
                } else null,
                coachChatsCount = json.optInt("coachChatsCount", 0),
                coachRevisionDone = json.optBoolean("coachRevisionDone", false),
                weeklyReviewDone = json.optBoolean("weeklyReviewDone", false),
                customCalorieGoalSet = json.optBoolean("customCalorieGoalSet", false),
                customFastingSet = json.optBoolean("customFastingSet", false),
                plankMinutesTotal = json.optInt("plankMinutesTotal", 0),
                squatSessionsCount = json.optInt("squatSessionsCount", 0),
                visitedLanguages = readStringSet(json.optJSONArray("visitedLanguages"))
            )
        } catch (_: Exception) {
            BadgeStorageState()
        }
    }

    private fun saveState() {
        val json = JSONObject().apply {
            val uObj = JSONObject()
            state.unlockedTimestamps.forEach { (id, ts) -> uObj.put(id.toString(), ts) }
            put("unlocked", uObj)
            put("distinctMealNames", JSONArray(state.distinctMealNames.toList()))
            put("totalLabelScans", state.totalLabelScans)
            put("calorieBandDates", JSONArray(state.calorieBandDates.toList()))
            put("totalBurnedKcal", state.totalBurnedKcal)
            put("workoutDates", JSONArray(state.workoutDates.toList()))
            put("calorieDeductionCount", state.calorieDeductionCount)
            put("completedFastsCount", state.completedFastsCount)
            put("nightDisciplineDates", JSONArray(state.nightDisciplineDates.toList()))
            put("waterGoalDates", JSONArray(state.waterGoalDates.toList()))
            put("waterReminderDates", JSONArray(state.waterReminderDates.toList()))
            put("weightWeekKeys", JSONArray(state.weightWeekKeys.toList()))
            if (state.initialWeightKg != null) put("initialWeightKg", state.initialWeightKg!!.toDouble())
            put("coachChatsCount", state.coachChatsCount)
            put("coachRevisionDone", state.coachRevisionDone)
            put("weeklyReviewDone", state.weeklyReviewDone)
            put("customCalorieGoalSet", state.customCalorieGoalSet)
            put("customFastingSet", state.customFastingSet)
            put("plankMinutesTotal", state.plankMinutesTotal)
            put("squatSessionsCount", state.squatSessionsCount)
            put("visitedLanguages", JSONArray(state.visitedLanguages.toList()))
        }
        prefs.edit().putString(KEY_BADGES_V1, json.toString()).apply()
        _unlockedBadges.value = state.unlockedTimestamps.toMap()
    }

    private fun unlock(badgeId: Int): Boolean {
        if (badgeId !in 1..60 || state.unlockedTimestamps.containsKey(badgeId)) return false
        state.unlockedTimestamps[badgeId] = System.currentTimeMillis()
        BadgesCatalog.byId(badgeId)?.let { def ->
            _newlyUnlocked.tryEmit(def)
        }
        // Check #40 Master Badge whenever any badge unlocks
        if (badgeId != 40 && state.unlockedTimestamps.size >= 25 && !state.unlockedTimestamps.containsKey(40)) {
            state.unlockedTimestamps[40] = System.currentTimeMillis()
            BadgesCatalog.byId(40)?.let { _newlyUnlocked.tryEmit(it) }
        }
        return true
    }

    fun evaluateStreak(streakDays: Int) {
        var changed = false
        if (streakDays >= 3) changed = unlock(31) || changed
        if (streakDays >= 7) {
            changed = unlock(32) || changed
            changed = unlock(41) || changed
        }
        if (streakDays >= 14) changed = unlock(33) || changed
        if (streakDays >= 30) changed = unlock(34) || changed
        if (streakDays >= 100) changed = unlock(35) || changed
        if (changed) saveState()
    }

    fun onMealLoggedOrEaten(
        mealName: String,
        calories: Int,
        isEaten: Boolean,
        todayEatenKcal: Int,
        todayCarbsG: Int,
        todayProteinG: Int,
        todayFatG: Int,
        calorieGoal: Int,
        carbGoalG: Int,
        proteinGoalG: Int,
        fatGoalG: Int,
        lastMealHour: Int
    ) {
        var changed = true
        val norm = mealName.trim().lowercase(Locale("tr", "TR"))
        if (norm.isNotEmpty()) {
            state.distinctMealNames.add(norm)
        }
        if (isEaten) {
            unlock(1)
            if (calories in 1..399) unlock(5)
            // Macro & calorie band checks
            if (todayProteinG >= proteinGoalG && proteinGoalG > 0) unlock(4)
            val carbsNear = carbGoalG > 0 && todayCarbsG.toFloat() / carbGoalG in 0.8f..1.2f
            val protNear = proteinGoalG > 0 && todayProteinG.toFloat() / proteinGoalG in 0.8f..1.2f
            val fatNear = fatGoalG > 0 && todayFatG.toFloat() / fatGoalG in 0.8f..1.2f
            if (carbsNear && protNear && fatNear) unlock(3)

            val today = SettingsRepository.todayDateKey()
            if (calorieGoal > 0 && todayEatenKcal.toFloat() / calorieGoal in 0.8f..1.1f) {
                state.calorieBandDates.add(today)
                if (consecutiveDaysCount(state.calorieBandDates) >= 5) unlock(8)
            }
            val hourNow = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            if (hourNow < 10) unlock(55)
            if (hourNow >= 18 && calorieGoal > 0 && todayEatenKcal.toFloat() / calorieGoal in 0.8f..1.1f) {
                unlock(56)
            }
            if (hourNow < lastMealHour) {
                state.nightDisciplineDates.add(today)
                if (consecutiveDaysCount(state.nightDisciplineDates) >= 5) unlock(19)
            }
            if (calorieGoal > 0 && todayEatenKcal >= calorieGoal) {
                unlock(50)
                unlock(51)
            }
        }
        if (state.distinctMealNames.size >= 10) unlock(6)
        if (changed) saveState()
    }

    fun onLabelScanned() {
        state.totalLabelScans += 1
        unlock(2)
        if (state.totalLabelScans >= 25) unlock(7)
        saveState()
    }

    fun onWorkoutLogged(burnedKcal: Int, workoutName: String = "", durationMinutes: Int = 0) {
        val today = SettingsRepository.todayDateKey()
        state.totalBurnedKcal += burnedKcal.coerceAtLeast(0)
        state.workoutDates.add(today)
        state.calorieDeductionCount += 1

        unlock(9)
        if (state.totalBurnedKcal >= 1000) unlock(10)
        if (state.totalBurnedKcal >= 5000) unlock(11)
        if (burnedKcal > 400) unlock(12)
        if (recent7DaysCount(state.workoutDates) >= 5) unlock(13)
        if (state.calorieDeductionCount >= 10) unlock(14)

        val lower = workoutName.lowercase(Locale("tr", "TR"))
        if (lower.contains("plank")) {
            state.plankMinutesTotal += durationMinutes.coerceAtLeast(0)
            if (state.plankMinutesTotal >= 4) unlock(43)
        }
        if (lower.contains("bench")) unlock(48)
        if (lower.contains("squat")) {
            state.squatSessionsCount += 1
            if (state.squatSessionsCount >= 3) unlock(49)
        }
        saveState()
    }

    fun onByokConnected() {
        if (unlock(52)) saveState()
    }

    fun onJsonBackupExported() {
        if (unlock(53)) saveState()
    }

    fun onLanguageUsed(languageCode: String) {
        state.visitedLanguages.add(languageCode)
        var changed = true
        if (state.visitedLanguages.size >= 2) unlock(46)
        if (changed) saveState()
    }

    fun onProgramOpened(completedDaysCount: Int) {
        var changed = unlock(57)
        changed = unlock(54) || changed
        if (completedDaysCount >= 20) changed = unlock(60) || changed
        if (changed) saveState()
    }

    fun onEarlyStopHonestLogged() {
        if (unlock(42)) saveState()
    }

    fun onMannequin360Inspected() {
        if (unlock(58)) saveState()
    }

    fun onDiverseWorkoutCompleted() {
        if (unlock(59)) saveState()
    }

    fun onRestDayObserved() {
        if (unlock(47)) saveState()
    }

    fun onStepsUpdated(totalSteps: Int, stepKcalDelta: Int, addToBurned: Boolean) {
        var changed = false
        if (totalSteps >= 1000) {
            changed = unlock(9) || changed
        }
        if (addToBurned && stepKcalDelta > 0) {
            state.totalBurnedKcal += stepKcalDelta
            changed = true
            if (state.totalBurnedKcal >= 1000) unlock(10)
            if (state.totalBurnedKcal >= 5000) unlock(11)
        }
        if (changed) saveState()
    }

    fun onFastingCompleted(durationHours: Int, planKey: String) {
        state.completedFastsCount += 1
        unlock(15)
        if ((planKey == "16_8" || planKey == "16_9") && durationHours >= 16) unlock(16)
        if (durationHours >= 18) unlock(17)
        if (durationHours >= 24) unlock(18)
        if (state.completedFastsCount >= 5) unlock(44)
        if (state.completedFastsCount >= 10) unlock(20)
        saveState()
    }

    fun onWaterUpdated(todayWaterMl: Int, waterGoalMl: Int, reminderEnabled: Boolean) {
        val today = SettingsRepository.todayDateKey()
        if (todayWaterMl > 0) {
            unlock(21)
            if (Calendar.getInstance().get(Calendar.HOUR_OF_DAY) < 10) unlock(55)
        }
        if (todayWaterMl >= waterGoalMl && waterGoalMl > 0) {
            unlock(22)
            if (todayWaterMl > waterGoalMl) unlock(45)
            state.waterGoalDates.add(today)
            if (consecutiveDaysCount(state.waterGoalDates) >= 3) unlock(23)
            if (state.waterGoalDates.size >= 14) unlock(24)
        }
        if (reminderEnabled) {
            state.waterReminderDates.add(today)
            if (state.waterReminderDates.size >= 7) unlock(25)
        }
        saveState()
    }

    fun onWeightLogged(weightKg: Float, targetWeightKg: Float, totalEntriesCount: Int) {
        val weekKey = currentWeekKey()
        state.weightWeekKeys.add(weekKey)
        if (state.initialWeightKg == null) {
            state.initialWeightKg = weightKg
        }
        unlock(26)
        if (totalEntriesCount >= 5) unlock(27)

        val start = state.initialWeightKg ?: weightKg
        val totalDistance = abs(start - targetWeightKg)
        val movedTowardTarget = if (start >= targetWeightKg) (start - weightKg) else (weightKg - start)
        if (movedTowardTarget >= 1f) unlock(28)
        if (totalDistance >= 0.5f && movedTowardTarget >= totalDistance * 0.5f) unlock(29)
        if (state.weightWeekKeys.size >= 4) unlock(30)
        saveState()
    }

    fun onCoachChatSent(userPrompt: String) {
        state.coachChatsCount += 1
        unlock(36)
        val lower = userPrompt.lowercase(Locale("tr", "TR"))
        if (lower.contains("haftalık") || lower.contains("haftalik") || lower.contains("değerlendirme") || lower.contains("özet")) {
            state.weeklyReviewDone = true
            unlock(38)
        }
        saveState()
    }

    fun onCustomCalorieGoalSaved() {
        state.customCalorieGoalSet = true
        if (state.coachChatsCount > 0) {
            state.coachRevisionDone = true
            unlock(37)
        }
        checkSpecialCustomPlan()
        saveState()
    }

    fun onCustomFastingSaved() {
        state.customFastingSet = true
        checkSpecialCustomPlan()
        saveState()
    }

    private fun checkSpecialCustomPlan() {
        if (state.customCalorieGoalSet && state.customFastingSet) {
            unlock(39)
        }
    }

    fun grantBadgeById(badgeId: Int): Boolean {
        val unlocked = unlock(badgeId)
        if (unlocked) saveState()
        return unlocked
    }

    fun unlockAllBadges(): Int {
        val now = System.currentTimeMillis()
        var newlyAdded = 0
        for (id in 1..60) {
            if (!state.unlockedTimestamps.containsKey(id)) {
                state.unlockedTimestamps[id] = now
                newlyAdded += 1
            }
        }
        saveState()
        return newlyAdded
    }

    fun clearAll() {
        state = BadgeStorageState()
        prefs.edit().remove(KEY_BADGES_V1).apply()
        _unlockedBadges.value = emptyMap()
    }

    private fun readStringSet(arr: JSONArray?): MutableSet<String> {
        val out = mutableSetOf<String>()
        if (arr != null) {
            for (i in 0 until arr.length()) {
                val s = arr.optString(i)
                if (s.isNotBlank()) out.add(s)
            }
        }
        return out
    }

    private fun consecutiveDaysCount(dateKeys: Set<String>): Int {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        var streak = 0
        for (i in 0..365) {
            val key = fmt.format(cal.time)
            if (dateKeys.contains(key)) {
                streak += 1
                cal.add(Calendar.DAY_OF_YEAR, -1)
            } else {
                break
            }
        }
        return streak
    }

    private fun recent7DaysCount(dateKeys: Set<String>): Int {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        var count = 0
        for (i in 0 until 7) {
            if (dateKeys.contains(fmt.format(cal.time))) count += 1
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return count
    }

    private fun currentWeekKey(): String {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val week = cal.get(Calendar.WEEK_OF_YEAR)
        return String.format(Locale.US, "%04d-W%02d", year, week)
    }

    companion object {
        private const val PREFS_NAME = "f_kalori_prefs"
        const val KEY_BADGES_V1 = "f_kalori_badges_v1"
    }
}

private data class BadgeStorageState(
    val unlockedTimestamps: MutableMap<Int, Long> = mutableMapOf(),
    val distinctMealNames: MutableSet<String> = mutableSetOf(),
    var totalLabelScans: Int = 0,
    val calorieBandDates: MutableSet<String> = mutableSetOf(),
    var totalBurnedKcal: Int = 0,
    val workoutDates: MutableSet<String> = mutableSetOf(),
    var calorieDeductionCount: Int = 0,
    var completedFastsCount: Int = 0,
    val nightDisciplineDates: MutableSet<String> = mutableSetOf(),
    val waterGoalDates: MutableSet<String> = mutableSetOf(),
    val waterReminderDates: MutableSet<String> = mutableSetOf(),
    val weightWeekKeys: MutableSet<String> = mutableSetOf(),
    var initialWeightKg: Float? = null,
    var coachChatsCount: Int = 0,
    var coachRevisionDone: Boolean = false,
    var weeklyReviewDone: Boolean = false,
    var customCalorieGoalSet: Boolean = false,
    var customFastingSet: Boolean = false,
    var plankMinutesTotal: Int = 0,
    var squatSessionsCount: Int = 0,
    val visitedLanguages: MutableSet<String> = mutableSetOf()
)
