package com.example.model

import java.util.Locale
import kotlin.math.roundToInt

enum class SportCategory(val key: String, val trLabel: String, val enLabel: String) {
    ALL("all", "Tümü", "All"),
    CARDIO("cardio", "Kardiyo ve Açık Hava", "Cardio & Outdoor"),
    BODYWEIGHT("bodyweight", "Vücut Ağırlığı", "Bodyweight"),
    FLEXIBILITY("flexibility", "Esneklik ve Denge", "Flexibility & Balance");

    fun label(language: AppLanguage): String = if (language == AppLanguage.TR) trLabel else enLabel
}

enum class WorkoutDifficulty(
    val key: String,
    val trLabel: String,
    val enLabel: String,
    val multiplier: Float
) {
    LIGHT("light", "Hafif", "Light", 0.85f),
    MEDIUM("medium", "Orta", "Medium", 1.0f),
    HIGH("high", "Yüksek", "High", 1.25f);

    fun label(language: AppLanguage): String = if (language == AppLanguage.TR) trLabel else enLabel
}

data class SportDefinition(
    val id: String,
    val nameTr: String,
    val nameEn: String,
    val category: SportCategory,
    val met: Float,
    val kcalPerSetRepBase: Float,
    val defaultMinutes: Int,
    val defaultSets: Int,
    val defaultReps: Int,
    val isStepBased: Boolean = false,
    val isTimeHold: Boolean = false
) {
    fun displayName(language: AppLanguage): String = if (language == AppLanguage.TR) nameTr else nameEn
}

data class PlannedWorkoutItem(
    val uid: Long,
    val sportId: String,
    val name: String,
    val durationMinutes: Int,
    val sets: Int,
    val reps: Int,
    val difficulty: WorkoutDifficulty,
    val extraWeightKg: Float,
    val estimatedKcal: Int
)

object SportsCatalog {
    val ALL_SPORTS: List<SportDefinition> = listOf(
        // Kardiyo ve Açık Hava (12)
        SportDefinition("brisk_walk", "Tempolu Yürüyüş", "Brisk Walking", SportCategory.CARDIO, 4.3f, 0f, 30, 1, 1, isStepBased = true),
        SportDefinition("light_jog", "Hafif Koşu", "Light Jogging", SportCategory.CARDIO, 7.0f, 0f, 25, 1, 1, isStepBased = true),
        SportDefinition("treadmill", "Koşu Bandı", "Treadmill", SportCategory.CARDIO, 7.5f, 0f, 30, 1, 1, isStepBased = true),
        SportDefinition("sprint", "Sprint", "Sprint", SportCategory.CARDIO, 11.5f, 0f, 15, 6, 1, isStepBased = true),
        SportDefinition("cycling", "Bisiklet", "Cycling", SportCategory.CARDIO, 7.5f, 0f, 30, 1, 1),
        SportDefinition("stationary_bike", "Sabit Bisiklet", "Stationary Bike", SportCategory.CARDIO, 6.8f, 0f, 30, 1, 1),
        SportDefinition("jump_rope", "İp Atlama", "Jump Rope", SportCategory.CARDIO, 11.0f, 0.14f, 15, 4, 50),
        SportDefinition("swimming", "Yüzme", "Swimming", SportCategory.CARDIO, 8.0f, 0f, 30, 1, 1),
        SportDefinition("stair_climb", "Merdiven Çıkma", "Stair Climbing", SportCategory.CARDIO, 8.8f, 0.16f, 20, 4, 20, isStepBased = true),
        SportDefinition("elliptical", "Eliptik Bisiklet", "Elliptical", SportCategory.CARDIO, 5.0f, 0f, 30, 1, 1),
        SportDefinition("rowing", "Kürek Çekme", "Rowing", SportCategory.CARDIO, 7.0f, 0f, 25, 1, 1),
        SportDefinition("hiking", "Dağ Yürüyüşü", "Hiking", SportCategory.CARDIO, 6.0f, 0f, 45, 1, 1, isStepBased = true),

        // Vücut Ağırlığı ve Kalistenik (14)
        SportDefinition("push_up", "Şınav", "Push Up", SportCategory.BODYWEIGHT, 5.0f, 0.42f, 15, 3, 12),
        SportDefinition("knee_push_up", "Diz Üstü Şınav", "Knee Push Up", SportCategory.BODYWEIGHT, 3.8f, 0.30f, 15, 3, 12),
        SportDefinition("diamond_push_up", "Elmas Şınav", "Diamond Push Up", SportCategory.BODYWEIGHT, 5.8f, 0.48f, 15, 3, 10),
        SportDefinition("crunch", "Mekik", "Crunch", SportCategory.BODYWEIGHT, 3.8f, 0.25f, 12, 3, 20),
        SportDefinition("reverse_crunch", "Ters Mekik", "Reverse Crunch", SportCategory.BODYWEIGHT, 3.5f, 0.26f, 12, 3, 15),
        SportDefinition("squat", "Squat", "Squat", SportCategory.BODYWEIGHT, 5.0f, 0.38f, 15, 3, 15),
        SportDefinition("jump_squat", "Zıplayan Squat", "Jump Squat", SportCategory.BODYWEIGHT, 8.0f, 0.55f, 12, 3, 12),
        SportDefinition("lunge", "Lunge", "Lunge", SportCategory.BODYWEIGHT, 4.8f, 0.36f, 15, 3, 12),
        SportDefinition("plank", "Plank", "Plank", SportCategory.BODYWEIGHT, 3.5f, 0.22f, 10, 3, 45, isTimeHold = true),
        SportDefinition("side_plank", "Yan Plank", "Side Plank", SportCategory.BODYWEIGHT, 3.5f, 0.20f, 10, 3, 30, isTimeHold = true),
        SportDefinition("burpee", "Burpee", "Burpee", SportCategory.BODYWEIGHT, 9.0f, 0.85f, 12, 3, 10),
        SportDefinition("mountain_climber", "Dağcı Tırmanışı", "Mountain Climber", SportCategory.BODYWEIGHT, 8.0f, 0.32f, 12, 3, 20),
        SportDefinition("glute_bridge", "Kalça Köprüsü", "Glute Bridge", SportCategory.BODYWEIGHT, 3.8f, 0.28f, 12, 3, 15),
        SportDefinition("dips", "Dips", "Dips", SportCategory.BODYWEIGHT, 5.5f, 0.45f, 15, 3, 10),

        // Esneklik ve Denge (4)
        SportDefinition("stretching", "Esneme", "Stretching", SportCategory.FLEXIBILITY, 2.5f, 0f, 20, 1, 1),
        SportDefinition("yoga", "Yoga", "Yoga", SportCategory.FLEXIBILITY, 3.0f, 0f, 30, 1, 1),
        SportDefinition("pilates", "Pilates", "Pilates", SportCategory.FLEXIBILITY, 3.5f, 0f, 30, 1, 1),
        SportDefinition("shadow_boxing", "Gölge Boksu", "Shadow Boxing", SportCategory.FLEXIBILITY, 7.2f, 0f, 20, 4, 1)
    )

    fun byCategory(category: SportCategory): List<SportDefinition> =
        if (category == SportCategory.ALL) ALL_SPORTS else ALL_SPORTS.filter { it.category == category }

    fun findById(id: String?): SportDefinition? =
        if (id.isNullOrBlank()) null else ALL_SPORTS.firstOrNull { it.id == id }

    fun findByName(name: String): SportDefinition? {
        val norm = name.trim().lowercase(Locale("tr", "TR"))
        if (norm.isEmpty()) return null
        return ALL_SPORTS.firstOrNull {
            it.nameTr.lowercase(Locale("tr", "TR")) == norm ||
                it.nameEn.lowercase(Locale.US) == norm
        }
    }
}

object WorkoutBurnCalculator {
    /**
     * Gentle profile multiplier based on height, age, and gender.
     * Body weight enters directly in the MET formula.
     */
    fun profileFactor(profile: UserProfile): Float {
        val heightFactor = ((profile.heightCm.coerceIn(120, 220) - 170) * 0.002f)
        val ageFactor = -((profile.age.coerceIn(14, 90) - 28) * 0.002f)
        val genderFactor = when (profile.gender) {
            GenderOption.MALE -> 0.04f
            GenderOption.FEMALE -> -0.04f
            GenderOption.UNSPECIFIED -> 0f
        }
        return (1.0f + heightFactor + ageFactor + genderFactor).coerceIn(0.82f, 1.22f)
    }

    fun estimateCalories(
        met: Float,
        kcalPerSetRepBase: Float,
        minutes: Int,
        sets: Int,
        reps: Int,
        difficulty: WorkoutDifficulty,
        extraWeightKg: Float,
        profile: UserProfile,
        isTimeHold: Boolean = false
    ): Int {
        val safeWeight = profile.weightKg.coerceIn(35f, 220f)
        val safeMinutes = minutes.coerceIn(0, 600)
        val safeSets = sets.coerceIn(1, 50)
        val safeReps = reps.coerceIn(1, 500)
        val safeExtra = extraWeightKg.coerceIn(0f, 300f)

        val pFactor = profileFactor(profile)
        val resistanceFactor = if (safeExtra > 0f) {
            1.0f + ((safeExtra / safeWeight) * 0.35f).coerceIn(0f, 0.45f)
        } else {
            1.0f
        }

        val metBased = ((met.coerceAtLeast(1.5f) * 3.5f * safeWeight) / 200.0f) *
            safeMinutes * difficulty.multiplier * pFactor * resistanceFactor

        val setRepBased = if (kcalPerSetRepBase > 0f) {
            val effectiveUnits = if (isTimeHold) {
                safeSets * (safeReps / 2.0f)
            } else {
                (safeSets * safeReps).toFloat()
            }
            effectiveUnits * kcalPerSetRepBase * (safeWeight / 70.0f) *
                difficulty.multiplier * pFactor * resistanceFactor
        } else {
            0f
        }

        val raw = when {
            safeMinutes > 0 && setRepBased > 0f -> maxOf(metBased, setRepBased)
            setRepBased > 0f -> setRepBased
            else -> metBased
        }
        return raw.roundToInt().coerceIn(1, 5000)
    }

    fun estimateForSport(
        sport: SportDefinition,
        minutes: Int = sport.defaultMinutes,
        sets: Int = sport.defaultSets,
        reps: Int = sport.defaultReps,
        difficulty: WorkoutDifficulty = WorkoutDifficulty.MEDIUM,
        extraWeightKg: Float = 0f,
        profile: UserProfile
    ): Int = estimateCalories(
        met = sport.met,
        kcalPerSetRepBase = sport.kcalPerSetRepBase,
        minutes = minutes,
        sets = sets,
        reps = reps,
        difficulty = difficulty,
        extraWeightKg = extraWeightKg,
        profile = profile,
        isTimeHold = sport.isTimeHold
    )

    /**
     * Symbol-free readable workout name for storage, Coach AI context, and TTS.
     */
    fun formatWorkoutLogName(
        baseName: String,
        sets: Int,
        reps: Int,
        difficulty: WorkoutDifficulty,
        extraWeightKg: Float,
        language: AppLanguage,
        includeSetRep: Boolean
    ): String {
        val cleanBase = baseName.trim().ifBlank {
            if (language == AppLanguage.TR) "Spor" else "Workout"
        }
        val parts = mutableListOf<String>()
        if (includeSetRep && (sets > 1 || reps > 1)) {
            if (language == AppLanguage.TR) {
                parts.add("$sets set $reps tekrar")
            } else {
                parts.add("$sets sets $reps reps")
            }
        }
        parts.add(difficulty.label(language))
        if (extraWeightKg > 0f) {
            val wLabel = if (extraWeightKg % 1f == 0f) extraWeightKg.toInt().toString() else String.format(Locale.US, "%.1f", extraWeightKg)
            parts.add("$wLabel kg")
        }
        return "$cleanBase (${parts.joinToString(", ")})"
    }
}
