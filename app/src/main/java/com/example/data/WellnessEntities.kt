package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_meals")
data class DailyMealEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val dateKey: String,
    val timestamp: Long,
    val name: String,
    val portion: String,
    val calories: Int,
    val carbsG: Int,
    val proteinG: Int,
    val fatG: Int,
    val isEaten: Boolean = false,
    val sourceType: String = "photo"
)

@Entity(tableName = "workouts")
data class WorkoutEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val dateKey: String,
    val timestamp: Long,
    val name: String,
    val durationMinutes: Int,
    val burnedKcal: Int
)

@Entity(tableName = "weight_entries")
data class WeightEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val dateKey: String,
    val timestamp: Long,
    val weightKg: Float,
    val note: String = ""
)
