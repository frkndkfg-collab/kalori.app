package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WellnessDao {
    // Daily meals
    @Query("SELECT * FROM daily_meals WHERE dateKey = :dateKey ORDER BY timestamp DESC")
    fun observeMealsForDate(dateKey: String): Flow<List<DailyMealEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeal(meal: DailyMealEntity): Long

    @Query("UPDATE daily_meals SET isEaten = :isEaten WHERE id = :id")
    suspend fun setMealEaten(id: Long, isEaten: Boolean)

    @Query("DELETE FROM daily_meals WHERE id = :id")
    suspend fun deleteMealById(id: Long)

    @Query("DELETE FROM daily_meals")
    suspend fun clearAllMeals()

    // Workouts
    @Query("SELECT * FROM workouts WHERE dateKey = :dateKey ORDER BY timestamp DESC")
    fun observeWorkoutsForDate(dateKey: String): Flow<List<WorkoutEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkout(workout: WorkoutEntity): Long

    @Query("DELETE FROM workouts WHERE id = :id")
    suspend fun deleteWorkoutById(id: Long)

    @Query("DELETE FROM workouts")
    suspend fun clearAllWorkouts()

    // Weight entries
    @Query("SELECT * FROM weight_entries ORDER BY timestamp DESC")
    fun observeAllWeightEntries(): Flow<List<WeightEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeightEntry(entry: WeightEntryEntity): Long

    @Query("DELETE FROM weight_entries WHERE id = :id")
    suspend fun deleteWeightEntryById(id: Long)

    @Query("DELETE FROM weight_entries")
    suspend fun clearAllWeightEntries()
}
