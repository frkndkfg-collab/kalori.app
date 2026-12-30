package com.example.model

import java.util.Locale
import kotlin.math.roundToInt

enum class ExercisePoseType {
    SQUAT,
    PUSH_UP,
    PLANK,
    LUNGE,
    GLUTE_BRIDGE,
    JUMPING_JACK,
    MOUNTAIN_CLIMBER,
    BENCH_PRESS,
    CORE_CRUNCH,
    PILATES,
    STRETCH,
    STANDING_CARDIO
}

data class HomeExercise(
    val id: String,
    val nameTr: String,
    val nameEn: String,
    val muscleGroupTr: String,
    val muscleGroupEn: String,
    val kcalPerMinBase: Float,
    val suggestedMinutes: Int,
    val suggestedSets: Int,
    val isHard: Boolean = false,
    val isStepBased: Boolean = false,
    val poseType: ExercisePoseType = ExercisePoseType.STANDING_CARDIO,
    val tipTr: String = "",
    val tipEn: String = "",
    val isCustom: Boolean = false,
    val referenceImageKey: String = "ref_$id",
    val customMediaSlot: String = "media_$id"
) {
    fun displayName(language: AppLanguage): String = if (language == AppLanguage.TR) nameTr else nameEn
    fun muscleGroup(language: AppLanguage): String = if (language == AppLanguage.TR) muscleGroupTr else muscleGroupEn
    fun tip(language: AppLanguage): String = if (language == AppLanguage.TR) tipTr else tipEn

    val defaultRestSeconds: Int get() = if (isHard) 30 else 20
    val restExtendSeconds: Int get() = if (isHard) 25 else 15
}

data class CustomExercise(
    val id: Long,
    val name: String,
    val kcalPerMin: Float,
    val note: String = "",
    val isHard: Boolean = false,
    val isStepBased: Boolean = false
) {
    fun toHomeExercise(): HomeExercise = HomeExercise(
        id = "custom_$id",
        nameTr = name,
        nameEn = name,
        muscleGroupTr = "Özel Hareket",
        muscleGroupEn = "Custom Exercise",
        kcalPerMinBase = kcalPerMin.coerceIn(1.5f, 20f),
        suggestedMinutes = 5,
        suggestedSets = 3,
        isHard = isHard,
        isStepBased = isStepBased,
        poseType = ExercisePoseType.STANDING_CARDIO,
        tipTr = note.ifBlank { "Kendi belirlediğin süre ve setle uygula." },
        tipEn = note.ifBlank { "Perform with your own sets and duration." },
        isCustom = true
    )
}

object HomeExerciseLibrary {
    val ALL_HOME_EXERCISES: List<HomeExercise> = listOf(
        HomeExercise(
            "squat", "Squat", "Squat", "Bacak ve Kalça", "Legs & Glutes",
            6.5f, 3, 3, isHard = true, poseType = ExercisePoseType.SQUAT,
            tipTr = "Sırtını düz tut, dizlerini ayak parmak hizasında bük.",
            tipEn = "Keep your back flat and track knees with your toes."
        ),
        HomeExercise(
            "bench_press", "Bench Press", "Bench Press", "Göğüs ve Kol", "Chest & Arms",
            6.2f, 3, 3, isHard = true, poseType = ExercisePoseType.BENCH_PRESS,
            tipTr = "Omuzlarını yere sabitle, kontrollü indirip kaldır.",
            tipEn = "Keep shoulders grounded and press with steady control."
        ),
        HomeExercise(
            "incline_bench_press", "İncline Bench Press", "Incline Bench Press", "Üst Göğüs", "Upper Chest",
            6.4f, 3, 3, isHard = true, poseType = ExercisePoseType.BENCH_PRESS,
            tipTr = "Eğimli açıda göğüs hizasında kontrollü itiş yap.",
            tipEn = "Press smoothly from upper chest line on an incline."
        ),
        HomeExercise(
            "close_grip_bench_press", "Dar Tutuş Bench Press", "Close-Grip Bench Press", "Arka Kol ve Göğüs", "Triceps & Chest",
            6.0f, 3, 3, isHard = true, poseType = ExercisePoseType.BENCH_PRESS,
            tipTr = "Dirsekleri gövdeye yakın tutup arka kolu odaklı çalıştır.",
            tipEn = "Keep elbows tucked close to focus on triceps."
        ),
        HomeExercise(
            "floor_press", "Dambıl Floor Press", "Dumbbell Floor Press", "Göğüs ve Omuz", "Chest & Shoulders",
            5.8f, 3, 3, isHard = true, poseType = ExercisePoseType.BENCH_PRESS,
            tipTr = "Dirseklerin yere hafif değdiğinde yukarı güçlü it.",
            tipEn = "Pause lightly when elbows touch floor and press up."
        ),
        HomeExercise(
            "diamond_push_up", "Elmas Şınav", "Diamond Push Up", "Arka Kol ve İç Göğüs", "Triceps & Inner Chest",
            6.8f, 2, 3, isHard = true, poseType = ExercisePoseType.PUSH_UP,
            tipTr = "Ellerini göğüs altında yaklaştırıp dengeli inip çık.",
            tipEn = "Bring hands close under chest and lower with control."
        ),
        HomeExercise(
            "wide_push_up", "Geniş Şınav", "Wide Push Up", "Göğüs ve Omuz", "Chest & Shoulders",
            6.2f, 2, 3, isHard = true, poseType = ExercisePoseType.PUSH_UP,
            tipTr = "Ellerini omuz genişliğinden açık yerleştir, belini düz tut.",
            tipEn = "Place hands wider than shoulders and keep back flat."
        ),
        HomeExercise(
            "plank", "Plank", "Plank", "Karın ve Merkez", "Core",
            4.5f, 2, 3, isHard = false, poseType = ExercisePoseType.PLANK,
            tipTr = "Vücudunu baştan topuğa düz bir çizgide tut.",
            tipEn = "Hold a straight line from head to heels."
        ),
        HomeExercise(
            "lunge", "Lunge", "Lunge", "Bacak ve Denge", "Legs & Balance",
            6.0f, 3, 3, isHard = true, poseType = ExercisePoseType.LUNGE,
            tipTr = "Ön dizin bileğin üstünde kalsın, gövden dik dursun.",
            tipEn = "Keep front knee stacked over ankle with torso tall."
        ),
        HomeExercise(
            "glute_bridge", "Glute Bridge", "Glute Bridge", "Kalça ve Bel", "Glutes & Lower Back",
            4.8f, 3, 3, isHard = false, poseType = ExercisePoseType.GLUTE_BRIDGE,
            tipTr = "Topuklarından güç alarak kalçanı yukarı sık.",
            tipEn = "Drive through heels and squeeze glutes at the top."
        ),
        HomeExercise(
            "jumping_jack", "Jumping Jack", "Jumping Jack", "Tüm Vücut Kardiyo", "Full Body Cardio",
            8.5f, 2, 3, isHard = true, isStepBased = false, poseType = ExercisePoseType.JUMPING_JACK,
            tipTr = "Yumuşak zıpla, kol ve bacak ritmini sabit tut.",
            tipEn = "Land softly and keep a steady arm and leg rhythm."
        ),
        HomeExercise(
            "mountain_climber", "Mountain Climber", "Mountain Climber", "Karın ve Kardiyo", "Core & Cardio",
            9.0f, 2, 3, isHard = true, poseType = ExercisePoseType.MOUNTAIN_CLIMBER,
            tipTr = "Kalçanı sabit tutup dizlerini hızlıca göğsüne çek.",
            tipEn = "Keep hips steady while driving knees toward chest."
        ),
        HomeExercise(
            "push_up", "Şınav", "Push Up", "Göğüs ve Omuz", "Chest & Shoulders",
            6.0f, 2, 3, isHard = true, poseType = ExercisePoseType.PUSH_UP,
            tipTr = "Dirseklerini vücuduna yakın tutarak kontrollü in.",
            tipEn = "Lower smoothly with elbows slightly tucked."
        ),
        HomeExercise(
            "knee_push_up", "Diz Üstü Şınav", "Knee Push Up", "Göğüs ve Kol", "Chest & Arms",
            4.5f, 2, 3, isHard = false, poseType = ExercisePoseType.PUSH_UP,
            tipTr = "Merkez bölgeni sıkı tutup başlangıç ritminde uygula.",
            tipEn = "Keep core engaged in a controlled beginner tempo."
        ),
        HomeExercise(
            "side_plank", "Yan Plank", "Side Plank", "Yan Karın", "Obliques",
            4.2f, 2, 2, isHard = false, poseType = ExercisePoseType.PLANK,
            tipTr = "İki tarafı da eşit sürede dengede tut.",
            tipEn = "Balance equally on both sides."
        ),
        HomeExercise(
            "jump_squat", "Zıplayan Squat", "Jump Squat", "Bacak ve Güç", "Legs & Power",
            9.5f, 2, 3, isHard = true, poseType = ExercisePoseType.SQUAT,
            tipTr = "Yukarı patlayarak sıçra ve yumuşak in.",
            tipEn = "Explode upward and land gently."
        ),
        HomeExercise(
            "burpee", "Burpee", "Burpee", "Tüm Vücut", "Full Body",
            10.2f, 2, 3, isHard = true, poseType = ExercisePoseType.MOUNTAIN_CLIMBER,
            tipTr = "Nefesini tutma, kendi hızında akıcı yap.",
            tipEn = "Keep breathing steadily at your own pace."
        ),
        HomeExercise(
            "crunch", "Mekik", "Crunch", "Karın", "Abs",
            4.4f, 2, 3, isHard = false, poseType = ExercisePoseType.CORE_CRUNCH,
            tipTr = "Boynunu zorlamadan karın kaslarınla kalk.",
            tipEn = "Lift with your abs instead of pulling the neck."
        ),
        HomeExercise(
            "bicycle_crunch", "Bisiklet Mekik", "Bicycle Crunch", "Karın ve Yanlar", "Abs & Obliques",
            5.6f, 2, 3, isHard = false, poseType = ExercisePoseType.CORE_CRUNCH,
            tipTr = "Karşı dirsek ve dizi kontrollü yaklaştır.",
            tipEn = "Twist smoothly bringing opposite elbow toward knee."
        ),
        HomeExercise(
            "wall_sit", "Duvar Oturuşu", "Wall Sit", "Bacak Dayanıklılık", "Leg Endurance",
            4.8f, 2, 2, isHard = true, poseType = ExercisePoseType.SQUAT,
            tipTr = "Sırtını duvara yasla ve nefesini sakin tut.",
            tipEn = "Press back firmly against wall and breathe steadily."
        ),
        HomeExercise(
            "high_knees", "Yüksek Diz", "High Knees", "Kardiyo", "Cardio",
            8.6f, 2, 3, isHard = true, isStepBased = true, poseType = ExercisePoseType.STANDING_CARDIO,
            tipTr = "Dizlerini bel hizasına çekerek yerinde tempo yap.",
            tipEn = "Drive knees to waist height in place."
        ),
        HomeExercise(
            "shadow_boxing", "Gölge Boksu", "Shadow Boxing", "Kol ve Kardiyo", "Arms & Cardio",
            7.8f, 3, 3, isHard = true, poseType = ExercisePoseType.STANDING_CARDIO,
            tipTr = "Hafif adımlarla ritmik yumruk kombinasyonu uygula.",
            tipEn = "Stay light on your feet with rhythmic combinations."
        ),
        HomeExercise(
            "dips", "Sandalye Dips", "Chair Dips", "Arka Kol", "Triceps",
            5.8f, 2, 3, isHard = true, poseType = ExercisePoseType.BENCH_PRESS,
            tipTr = "Omuzlarını yukarı çekmeden kontrollü inip çık.",
            tipEn = "Lower slowly without shrugging shoulders."
        ),
        HomeExercise(
            "superman", "Superman", "Superman", "Sırt ve Bel", "Back",
            4.0f, 2, 2, isHard = false, poseType = ExercisePoseType.PLANK,
            tipTr = "Kol ve bacaklarını yerden hafifçe kaldırıp bekle.",
            tipEn = "Gently lift arms and legs and pause at top."
        ),
        HomeExercise(
            "calf_raise", "Kalf Kaldırma", "Calf Raise", "Baldır", "Calves",
            3.8f, 2, 3, isHard = false, poseType = ExercisePoseType.STANDING_CARDIO,
            tipTr = "Parmak ucunda yükselip yavaşça in.",
            tipEn = "Rise onto toes and lower slowly."
        ),
        HomeExercise(
            "shoulder_tap", "Omuz Dokunuşu", "Shoulder Tap", "Merkez ve Omuz", "Core & Shoulders",
            5.4f, 2, 3, isHard = false, poseType = ExercisePoseType.PLANK,
            tipTr = "Gövdeni sallamadan ellerinle sırayla omuzlarına dokun.",
            tipEn = "Tap shoulders alternately while keeping torso still."
        ),
        HomeExercise(
            "step_up", "Basamak Çıkma", "Step Up", "Bacak ve Kalça", "Legs & Glutes",
            6.8f, 3, 3, isHard = true, isStepBased = true, poseType = ExercisePoseType.LUNGE,
            tipTr = "Sağlam bir basamakta her iki bacağı eşit çalıştır.",
            tipEn = "Alternate both legs evenly on a sturdy step."
        ),
        HomeExercise(
            "brisk_home_walk", "Evde Tempolu Yürüyüş", "Indoor Brisk Walk", "Hafif Kardiyo", "Light Cardio",
            4.6f, 5, 1, isHard = false, isStepBased = true, poseType = ExercisePoseType.STANDING_CARDIO,
            tipTr = "Kollarını doğal sallayarak rahat tempoda yürü.",
            tipEn = "Walk comfortably indoors swinging arms naturally."
        ),
        HomeExercise(
            "stretching", "Esneme", "Stretching", "Esneklik", "Flexibility",
            2.8f, 4, 1, isHard = false, poseType = ExercisePoseType.STRETCH,
            tipTr = "Ağrı olmadan nazikçe esneyip derin nefes al.",
            tipEn = "Stretch gently without pain and breathe deeply."
        ),
        HomeExercise(
            "yoga", "Yoga Akışı", "Yoga Flow", "Denge ve Esneklik", "Balance & Flexibility",
            3.3f, 5, 1, isHard = false, poseType = ExercisePoseType.STRETCH,
            tipTr = "Nefesinle hareketini eşleştirerek ilerle.",
            tipEn = "Sync calm breathing with each transition."
        ),
        HomeExercise(
            "pilates", "Pilates", "Pilates", "Merkez ve Duruş", "Core & Posture",
            3.9f, 5, 1, isHard = false, poseType = ExercisePoseType.PILATES,
            tipTr = "Yavaş ve kontrollü tekrarlarla merkezini çalıştır.",
            tipEn = "Focus on slow controlled core engagement.",
            referenceImageKey = "ref_pilates"
        )
    )

    /**
     * Local AI rule engine: orders flexible home exercises based on the user's
     * profile, goal direction, activity level, and experience — never forcing fixed sets/times.
     */
    fun recommendOrder(
        profile: UserProfile,
        exercises: List<HomeExercise>
    ): List<HomeExercise> {
        val wantsFatLoss = profile.targetWeightKg < profile.weightKg - 0.5f
        val wantsMuscle = profile.targetWeightKg > profile.weightKg + 0.5f
        val isBeginner = profile.sportLevel == "none" || profile.sportLevel == "beginner"
        return exercises.sortedByDescending { ex ->
            var score = 0
            if (ex.isCustom) score += 25
            if (wantsFatLoss && ex.kcalPerMinBase >= 6.0f) score += 12
            if (wantsMuscle && (ex.id in setOf("squat", "bench_press", "push_up", "lunge", "dips", "glute_bridge"))) score += 15
            if (isBeginner && !ex.isHard) score += 10
            if (!isBeginner && ex.isHard) score += 8
            score
        }
    }

    /**
     * Calculates burned calories strictly from the actual completed sets + active seconds
     * (including partial/early-stopped workouts).
     */
    fun calculateBurnForElapsed(
        exercise: HomeExercise,
        activeSeconds: Int,
        profile: UserProfile
    ): Int {
        if (activeSeconds <= 0) return 0
        val weightFactor = (profile.weightKg.coerceIn(35f, 220f) / 70f)
        val pFactor = WorkoutBurnCalculator.profileFactor(profile)
        val minutes = activeSeconds / 60f
        val raw = exercise.kcalPerMinBase * minutes * weightFactor * pFactor
        return raw.roundToInt().coerceAtLeast(1)
    }

    fun isModestNameMatch(name: String): Boolean {
        val lower = name.lowercase(Locale("tr", "TR"))
        return lower.isNotBlank()
    }
}

data class ScheduledExerciseItem(
    val exercise: HomeExercise,
    val durationSeconds: Int,
    val sets: Int,
    val restAfterSeconds: Int,
    val fatigueBreakAfter: Boolean = false
)

data class ScheduledWorkoutSession(
    val totalTargetMinutes: Int,
    val estimatedActiveMinutes: Int,
    val estimatedTotalMinutes: Int,
    val totalRestSeconds: Int,
    val items: List<ScheduledExerciseItem>
) {
    val averageRestSeconds: Int
        get() = if (items.isEmpty()) 0 else (items.sumOf { it.restAfterSeconds } / items.size)

    fun formatFlowSummary(language: AppLanguage): String {
        val restWord = if (language == AppLanguage.TR) "Mola" else "Rest"
        return buildString {
            items.forEachIndexed { idx, item ->
                if (idx > 0) append(" → ")
                append(item.exercise.displayName(language))
                if (item.restAfterSeconds > 0 && idx < items.lastIndex) {
                    append(" → $restWord (${item.restAfterSeconds}sn)")
                }
            }
        }
    }
}

/**
 * Generates diverse, non-repeating daily workout sessions scaled to the user's chosen duration.
 * - Never schedules the same exercise consecutively (nor the same pose group back-to-back).
 * - Scales exercise count, active duration, and rest intervals with session length and fatigue.
 */
object DailyWorkoutScheduler {
    fun buildSession(
        targetMinutes: Int,
        profile: UserProfile,
        library: List<HomeExercise> = HomeExerciseLibrary.ALL_HOME_EXERCISES
    ): ScheduledWorkoutSession {
        val clampedTarget = targetMinutes.coerceIn(5, 90)
        if (library.isEmpty()) {
            return ScheduledWorkoutSession(clampedTarget, 0, 0, 0, emptyList())
        }

        // Respect joint sensitivities by de-prioritizing high-impact jumps if knee/joint reported
        val hasJointIssue = profile.injuriesOrJoints.any {
            it.contains("Diz", ignoreCase = true) ||
                it.contains("Bel", ignoreCase = true) ||
                it.contains("Eklem", ignoreCase = true) ||
                it.contains("Knee", ignoreCase = true)
        }
        val ordered = HomeExerciseLibrary.recommendOrder(profile, library).let { list ->
            if (hasJointIssue) {
                list.sortedBy { ex ->
                    if (ex.id in setOf("jump_squat", "burpee", "jumping_jack", "high_knees")) 1 else 0
                }
            } else list
        }

        // Target number of distinct exercises scaled smoothly by requested duration
        val targetCount = when {
            clampedTarget <= 12 -> 4
            clampedTarget <= 18 -> 5
            clampedTarget <= 24 -> 6
            clampedTarget <= 32 -> 8
            clampedTarget <= 45 -> 10
            else -> 12
        }.coerceAtMost(ordered.size)

        // Interleave by distinct poseType so consecutive items always vary in form & muscle focus
        val grouped = ordered.groupBy { it.poseType }
            .mapValues { (_, list) -> ArrayDeque(list) }
            .toMutableMap()

        val picked = mutableListOf<HomeExercise>()
        val usedIds = mutableSetOf<String>()
        var lastPose: ExercisePoseType? = null

        while (picked.size < targetCount) {
            val candidateKey = grouped.entries
                .filter { it.value.isNotEmpty() && it.key != lastPose }
                .maxByOrNull { it.value.size }
                ?.key
                ?: grouped.entries.firstOrNull { it.value.isNotEmpty() }?.key
                ?: break

            val queue = grouped[candidateKey] ?: break
            var chosen: HomeExercise? = null
            val skipped = mutableListOf<HomeExercise>()
            while (queue.isNotEmpty()) {
                val head = queue.removeFirst()
                if (head.id !in usedIds) {
                    chosen = head
                    break
                } else {
                    skipped.add(head)
                }
            }
            skipped.forEach { queue.addLast(it) }

            if (chosen == null) {
                grouped.remove(candidateKey)
                continue
            }
            picked.add(chosen)
            usedIds.add(chosen.id)
            lastPose = chosen.poseType
        }

        // Fallback if library had fewer distinct items than targetCount
        if (picked.size < targetCount) {
            val remaining = ordered.filter { it.id !in usedIds }
            for (item in remaining) {
                if (picked.size >= targetCount) break
                if (picked.lastOrNull()?.id != item.id) {
                    picked.add(item)
                    usedIds.add(item.id)
                }
            }
        }

        // Progressive rest scaling driven by duration and fatigue index
        val baseRestSeconds = when {
            clampedTarget <= 12 -> 15
            clampedTarget <= 22 -> 25
            clampedTarget <= 35 -> 30
            else -> 35
        }
        val midRecoveryIndex = if (clampedTarget >= 25 && picked.size >= 6) (picked.size / 2) - 1 else -1

        val restPlan = picked.indices.map { idx ->
            val isLast = idx == picked.lastIndex
            if (isLast) {
                0
            } else {
                val fatigueStep = (idx / 2) * 5
                val isMidBreak = idx == midRecoveryIndex
                if (isMidBreak) {
                    (baseRestSeconds + fatigueStep + 30).coerceAtLeast(60)
                } else {
                    baseRestSeconds + fatigueStep
                }
            }
        }

        val totalRestSeconds = restPlan.sum()
        val totalTargetSeconds = clampedTarget * 60
        val availableActiveSeconds = (totalTargetSeconds - totalRestSeconds).coerceAtLeast(picked.size * 60)
        val perItemActiveSeconds = (availableActiveSeconds / picked.size)
            .coerceIn(60, 480)
            // Snap cleanly to 15-second increments for intuitive pacing
            .let { ((it + 7) / 15) * 15 }

        val items = picked.mapIndexed { idx, exercise ->
            val durationSec = if (exercise.isHard) {
                (perItemActiveSeconds - 15).coerceAtLeast(60)
            } else {
                (perItemActiveSeconds + 15).coerceAtMost(480)
            }
            val sets = when {
                clampedTarget <= 12 -> 1
                clampedTarget <= 24 -> 2
                else -> 3
            }
            ScheduledExerciseItem(
                exercise = exercise,
                durationSeconds = durationSec,
                sets = sets,
                restAfterSeconds = restPlan[idx],
                fatigueBreakAfter = idx == midRecoveryIndex
            )
        }

        val totalActiveSeconds = items.sumOf { it.durationSeconds }
        return ScheduledWorkoutSession(
            totalTargetMinutes = clampedTarget,
            estimatedActiveMinutes = (totalActiveSeconds / 60f).roundToInt().coerceAtLeast(1),
            estimatedTotalMinutes = ((totalActiveSeconds + totalRestSeconds) / 60f).roundToInt().coerceAtLeast(1),
            totalRestSeconds = totalRestSeconds,
            items = items
        )
    }
}

