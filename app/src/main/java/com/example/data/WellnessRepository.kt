package com.example.data

import com.example.model.NutritionAnalysis
import kotlinx.coroutines.flow.Flow
import kotlin.math.roundToInt

class WellnessRepository(private val dao: WellnessDao) {

    fun observeMealsForDate(dateKey: String): Flow<List<DailyMealEntity>> =
        dao.observeMealsForDate(dateKey)

    fun observeWorkoutsForDate(dateKey: String): Flow<List<WorkoutEntity>> =
        dao.observeWorkoutsForDate(dateKey)

    fun observeAllWeightEntries(): Flow<List<WeightEntryEntity>> =
        dao.observeAllWeightEntries()

    suspend fun logMealFromAnalysis(
        analysis: NutritionAnalysis,
        dateKey: String = SettingsRepository.todayDateKey(),
        defaultEaten: Boolean = false
    ): Long {
        val meal = DailyMealEntity(
            dateKey = dateKey,
            timestamp = System.currentTimeMillis(),
            name = GeminiApiService.cleanForTts(analysis.productName).ifBlank { "Yemek" },
            portion = GeminiApiService.cleanForTts(analysis.estimatedGram),
            calories = parseNumber(analysis.calories),
            carbsG = parseNumber(analysis.carbs),
            proteinG = parseNumber(analysis.protein),
            fatG = parseNumber(analysis.fat),
            isEaten = defaultEaten,
            sourceType = "photo"
        )
        return dao.insertMeal(meal)
    }

    suspend fun logManualMeal(
        name: String,
        portion: String,
        calories: Int,
        carbsG: Int,
        proteinG: Int,
        fatG: Int,
        isEaten: Boolean = true,
        dateKey: String = SettingsRepository.todayDateKey()
    ): Long {
        return dao.insertMeal(
            DailyMealEntity(
                dateKey = dateKey,
                timestamp = System.currentTimeMillis(),
                name = name.trim(),
                portion = portion.trim(),
                calories = calories.coerceAtLeast(0),
                carbsG = carbsG.coerceAtLeast(0),
                proteinG = proteinG.coerceAtLeast(0),
                fatG = fatG.coerceAtLeast(0),
                isEaten = isEaten,
                sourceType = "manual"
            )
        )
    }

    suspend fun setMealEaten(id: Long, isEaten: Boolean) = dao.setMealEaten(id, isEaten)

    suspend fun deleteMeal(id: Long) = dao.deleteMealById(id)

    suspend fun logWorkout(
        name: String,
        durationMinutes: Int,
        burnedKcal: Int,
        dateKey: String = SettingsRepository.todayDateKey()
    ): Long {
        return dao.insertWorkout(
            WorkoutEntity(
                dateKey = dateKey,
                timestamp = System.currentTimeMillis(),
                name = name.trim(),
                durationMinutes = durationMinutes.coerceIn(1, 600),
                burnedKcal = burnedKcal.coerceIn(1, 5000)
            )
        )
    }

    suspend fun deleteWorkout(id: Long) = dao.deleteWorkoutById(id)

    suspend fun logWeight(
        weightKg: Float,
        note: String = "",
        dateKey: String = SettingsRepository.todayDateKey()
    ): Long {
        return dao.insertWeightEntry(
            WeightEntryEntity(
                dateKey = dateKey,
                timestamp = System.currentTimeMillis(),
                weightKg = weightKg.coerceIn(25f, 300f),
                note = note.trim()
            )
        )
    }

    suspend fun deleteWeight(id: Long) = dao.deleteWeightEntryById(id)

    suspend fun clearAllWellnessData() {
        dao.clearAllMeals()
        dao.clearAllWorkouts()
        dao.clearAllWeightEntries()
    }

    companion object {
        private val NUMBER_REGEX = Regex("""(\d+(?:[.,]\d+)?)""")

        fun parseNumber(raw: String): Int {
            val match = NUMBER_REGEX.find(raw) ?: return 0
            val numeric = match.groupValues[1].replace(',', '.').toFloatOrNull() ?: return 0
            return numeric.roundToInt().coerceAtLeast(0)
        }
    }
}
