package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.GeminiApiService
import com.example.ui.FKaloriViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertTrue("Expected non-blank app_name", appName.isNotBlank())
  }

  @Test
  fun `FKaloriViewModel initializes without throwing`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = FKaloriViewModel(app)
    assertNotNull(vm)
    assertEquals("frkndkfg tarafından geliştiriliyorum", GeminiApiService.CREATOR_ANSWER)
    assertTrue(GeminiApiService.isCreatorQuestion("Seni kim yaptı?"))
    assertTrue(GeminiApiService.isCreatorQuestion("Sahibin kim"))
    assertFalse(GeminiApiService.isCreatorQuestion("Elma kaç kalori"))
  }

  @Test
  fun `cleanForTts removes symbols and emojis`() {
    val cleaned = GeminiApiService.cleanForTts("**Merhaba** #sağlık _bugün_ - test / bir \\ iki 🔥😊 `kod`")
    assertFalse(cleaned.contains("*"))
    assertFalse(cleaned.contains("#"))
    assertFalse(cleaned.contains("_"))
    assertFalse(cleaned.contains("-"))
    assertFalse(cleaned.contains("/"))
    assertFalse(cleaned.contains("\\"))
    assertFalse(cleaned.contains("`"))
    assertFalse(cleaned.contains("🔥"))
    assertFalse(cleaned.contains("😊"))
    assertTrue(cleaned.contains("Merhaba"))
  }

  @Test
  fun `badges catalog has 60 ordered badges and persists under exact key`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val all = com.example.data.BadgesCatalog.ALL_BADGES
    assertEquals(60, all.size)
    assertEquals((1..60).toList(), all.map { it.id })
    assertEquals(60, all.map { it.mediaSlot }.toSet().size)

    val repo = com.example.data.BadgesRepository(context)
    repo.clearAll()
    repo.onLabelScanned()
    assertTrue(repo.unlockedBadges.value.containsKey(2))

    val prefs = context.getSharedPreferences("f_kalori_prefs", Context.MODE_PRIVATE)
    val raw = prefs.getString(com.example.data.BadgesRepository.KEY_BADGES_V1, null)
    assertNotNull(raw)
    assertEquals("f_kalori_badges_v1", com.example.data.BadgesRepository.KEY_BADGES_V1)

    val announcement = GeminiApiService.cleanForTts("Tebrikler, ${all[1].title} rozetini kazandınız.")
    assertFalse(announcement.contains("*"))
    assertFalse(announcement.contains("#"))
    assertFalse(announcement.contains("_"))
    assertFalse(announcement.contains("/"))
    assertFalse(announcement.contains("\\"))
  }

  @Test
  fun `step burn calculator protects against double counting and sensor defaults off`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val settingsRepo = com.example.data.SettingsRepository(context)
    assertFalse(settingsRepo.settings.value.stepSensorEnabled)
    assertEquals(8000, settingsRepo.goals.value.stepGoal)

    // 5000 steps = 200 kcal; Bisiklet (non-step) = 220 kcal -> 420 kcal total
    val cycleSummary = com.example.model.StepBurnCalculator.compute(
      totalSteps = 5000,
      workoutNameAndKcal = listOf("Bisiklet" to 220),
      addStepsToBurned = true
    )
    assertEquals(200, cycleSummary.rawStepKcal)
    assertEquals(200, cycleSummary.extraStepKcal)
    assertEquals(0, cycleSummary.deductedOverlapKcal)
    assertEquals(420, cycleSummary.effectiveBurnedKcal)

    // 5000 steps = 200 kcal; Yürüyüş (step-based) = 140 kcal -> only 60 kcal extra added -> 200 kcal total
    val walkSummary = com.example.model.StepBurnCalculator.compute(
      totalSteps = 5000,
      workoutNameAndKcal = listOf("Yürüyüş" to 140),
      addStepsToBurned = true
    )
    assertEquals(140, walkSummary.deductedOverlapKcal)
    assertEquals(60, walkSummary.extraStepKcal)
    assertEquals(200, walkSummary.effectiveBurnedKcal)

    // Toggle disabled -> only workout calories counted
    val disabledSummary = com.example.model.StepBurnCalculator.compute(
      totalSteps = 5000,
      workoutNameAndKcal = listOf("Bisiklet" to 220),
      addStepsToBurned = false
    )
    assertEquals(0, disabledSummary.extraStepKcal)
    assertEquals(220, disabledSummary.effectiveBurnedKcal)
  }

  @Test
  fun `goal calculator and onboarding profile persist and personalize coach greeting`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val app = context as Application
    val settingsRepo = com.example.data.SettingsRepository(context)

    val profile = com.example.model.UserProfile(
      name = "Ayşe",
      weightKg = 68f,
      heightCm = 165,
      age = 29,
      gender = com.example.model.GenderOption.FEMALE,
      targetWeightKg = 60f,
      isCompleted = true
    )
    val calc = com.example.model.GoalCalculator.calculate(profile)
    assertTrue(calc.calorieGoal >= 1200)
    assertTrue(calc.waterGoalMl in 1500..4500)
    assertTrue(calc.proteinGoalG >= 40)

    settingsRepo.saveUserProfile(profile)
    val reloaded = com.example.data.SettingsRepository(context).userProfile.value
    assertTrue(reloaded.isCompleted)
    assertEquals("Ayşe", reloaded.name)

    val vm = FKaloriViewModel(app)
    val greeting = vm.chatMessages.value.firstOrNull()?.text.orEmpty()
    assertTrue(greeting.startsWith("Merhaba Ayşe"))
    assertFalse(greeting.contains("*"))
    assertFalse(greeting.contains("#"))
    assertFalse(greeting.contains("/"))
  }

  @Test
  fun `fasting history persists newest first and supports delete and clear`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = com.example.data.SettingsRepository(context)
    repo.clearFastingHistory()

    val older = com.example.model.FastingHistoryEntry(
      id = 1001L,
      planLabel = "16:8",
      targetHours = 16,
      startedAtMillis = 1_000_000L,
      endedAtMillis = 1_000_000L + 16 * 3_600_000L,
      elapsedMinutes = 960,
      completedTarget = true
    )
    val newer = com.example.model.FastingHistoryEntry(
      id = 1002L,
      planLabel = "18:6",
      targetHours = 18,
      startedAtMillis = 60_000_000L,
      endedAtMillis = 60_000_000L + 5 * 60_000L,
      elapsedMinutes = 5,
      completedTarget = false
    )
    repo.addFastingHistoryEntry(older)
    repo.addFastingHistoryEntry(newer)

    val reloaded = com.example.data.SettingsRepository(context).fastingHistory.value
    assertEquals(2, reloaded.size)
    assertEquals(1002L, reloaded[0].id)
    assertFalse(reloaded[0].completedTarget)
    assertEquals(1001L, reloaded[1].id)
    assertTrue(reloaded[1].completedTarget)

    repo.deleteFastingHistoryEntry(1002L)
    assertEquals(1, repo.fastingHistory.value.size)
    assertEquals(1001L, repo.fastingHistory.value[0].id)

    repo.clearFastingHistory()
    assertTrue(repo.fastingHistory.value.isEmpty())
  }

  @Test
  fun `sports catalog has 30 classic sports with accurate MET burn and TTS clean names`() {
    val all = com.example.model.SportsCatalog.ALL_SPORTS
    assertEquals(30, all.size)
    assertEquals(12, com.example.model.SportsCatalog.byCategory(com.example.model.SportCategory.CARDIO).size)
    assertEquals(14, com.example.model.SportsCatalog.byCategory(com.example.model.SportCategory.BODYWEIGHT).size)
    assertEquals(4, com.example.model.SportsCatalog.byCategory(com.example.model.SportCategory.FLEXIBILITY).size)

    val lightProfile = com.example.model.UserProfile(weightKg = 55f, heightCm = 160, age = 35, gender = com.example.model.GenderOption.FEMALE)
    val heavyProfile = com.example.model.UserProfile(weightKg = 92f, heightCm = 185, age = 24, gender = com.example.model.GenderOption.MALE)
    val pushUp = com.example.model.SportsCatalog.findById("push_up")!!

    val lightKcal = com.example.model.WorkoutBurnCalculator.estimateForSport(
      sport = pushUp,
      minutes = 15,
      sets = 3,
      reps = 12,
      difficulty = com.example.model.WorkoutDifficulty.LIGHT,
      extraWeightKg = 0f,
      profile = lightProfile
    )
    val highHeavyKcal = com.example.model.WorkoutBurnCalculator.estimateForSport(
      sport = pushUp,
      minutes = 15,
      sets = 3,
      reps = 12,
      difficulty = com.example.model.WorkoutDifficulty.HIGH,
      extraWeightKg = 10f,
      profile = heavyProfile
    )
    assertTrue(highHeavyKcal > lightKcal)

    // Double-count guard covers new cardio step-based sports
    assertTrue(com.example.model.StepBurnCalculator.isStepBasedWorkout("Tempolu Yürüyüş"))
    assertTrue(com.example.model.StepBurnCalculator.isStepBasedWorkout("Hafif Koşu"))
    assertTrue(com.example.model.StepBurnCalculator.isStepBasedWorkout("Koşu Bandı"))
    assertTrue(com.example.model.StepBurnCalculator.isStepBasedWorkout("Sprint"))
    assertTrue(com.example.model.StepBurnCalculator.isStepBasedWorkout("Merdiven Çıkma"))
    assertTrue(com.example.model.StepBurnCalculator.isStepBasedWorkout("Dağ Yürüyüşü"))
    assertFalse(com.example.model.StepBurnCalculator.isStepBasedWorkout("Bisiklet"))
    assertFalse(com.example.model.StepBurnCalculator.isStepBasedWorkout("Şınav"))
    assertFalse(com.example.model.StepBurnCalculator.isStepBasedWorkout("Yoga"))

    // Log name is TTS-safe with no banned symbols
    val logName = com.example.model.WorkoutBurnCalculator.formatWorkoutLogName(
      baseName = "Şınav",
      sets = 3,
      reps = 12,
      difficulty = com.example.model.WorkoutDifficulty.MEDIUM,
      extraWeightKg = 10f,
      language = com.example.model.AppLanguage.TR,
      includeSetRep = true
    )
    assertFalse(logName.contains("*"))
    assertFalse(logName.contains("#"))
    assertFalse(logName.contains("/"))
    assertFalse(logName.contains("\\"))
    assertFalse(logName.contains("_"))
    assertFalse(logName.contains("-"))

    // Workout plan persistence roundtrip
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = com.example.data.SettingsRepository(context)
    repo.clearWorkoutPlan()
    repo.saveWorkoutPlan(
      listOf(
        com.example.model.PlannedWorkoutItem(
          uid = 500L,
          sportId = "burpee",
          name = "Burpee",
          durationMinutes = 12,
          sets = 3,
          reps = 10,
          difficulty = com.example.model.WorkoutDifficulty.HIGH,
          extraWeightKg = 0f,
          estimatedKcal = 140
        )
      )
    )
    assertEquals(1, com.example.data.SettingsRepository(context).workoutPlan.value.size)
    assertEquals("burpee", com.example.data.SettingsRepository(context).workoutPlan.value[0].sportId)
    repo.clearWorkoutPlan()
  }

  @Test
  fun `goal calculator computes dynamic estimated days and respects safe pace`() {
    val slow = com.example.model.UserProfile(
      name = "Deniz",
      weightKg = 80f,
      heightCm = 175,
      age = 28,
      gender = com.example.model.GenderOption.MALE,
      targetWeightKg = 70f,
      weeklyPaceKg = 0.5f,
      activityLevel = "light"
    )
    val fast = slow.copy(weeklyPaceKg = 1.0f)
    val slowCalc = com.example.model.GoalCalculator.calculate(slow)
    val fastCalc = com.example.model.GoalCalculator.calculate(fast)
    assertEquals(140, slowCalc.estimatedDays)
    assertEquals(70, fastCalc.estimatedDays)
    assertTrue(fastCalc.calorieGoal <= slowCalc.calorieGoal)
    assertTrue(fastCalc.calorieGoal >= 1400)
  }

  @Test
  fun `home exercise library orders flexibly calculates partial burn and rest defaults`() {
    val all = com.example.model.HomeExerciseLibrary.ALL_HOME_EXERCISES
    assertTrue(all.size >= 15)

    val squat = all.first { it.id == "squat" }
    assertTrue(squat.isHard)
    assertEquals(30, squat.defaultRestSeconds)
    assertEquals(25, squat.restExtendSeconds)

    val plank = all.first { it.id == "plank" }
    assertFalse(plank.isHard)
    assertEquals(20, plank.defaultRestSeconds)
    assertEquals(15, plank.restExtendSeconds)

    val profile = com.example.model.UserProfile(
      weightKg = 80f,
      targetWeightKg = 70f,
      sportLevel = "beginner"
    )
    val custom = com.example.model.CustomExercise(
      id = 999L,
      name = "Ev Step",
      kcalPerMin = 7.0f,
      note = "Kendi ritmim"
    )
    val ordered = com.example.model.HomeExerciseLibrary.recommendOrder(
      profile,
      all + custom.toHomeExercise()
    )
    assertEquals("custom_999", ordered.first().id)

    val partialBurn = com.example.model.HomeExerciseLibrary.calculateBurnForElapsed(
      exercise = squat,
      activeSeconds = 90,
      profile = profile
    )
    val fullBurn = com.example.model.HomeExerciseLibrary.calculateBurnForElapsed(
      exercise = squat,
      activeSeconds = 180,
      profile = profile
    )
    assertTrue(partialBurn > 0)
    assertTrue(fullBurn > partialBurn)
    assertEquals(0, com.example.model.HomeExerciseLibrary.calculateBurnForElapsed(squat, 0, profile))
  }

  @Test
  fun `theme mode backup json roundtrip and zero red palette tokens`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = com.example.data.SettingsRepository(context)
    val todayKey = com.example.data.SettingsRepository.todayDateKey()
    repo.setThemeMode(com.example.model.AppThemeMode.BLACK)
    repo.setProgramCalorieDone(todayKey, true)
    repo.setProgramWorkoutDone(todayKey, true)
    repo.addCustomExercise(
      com.example.model.CustomExercise(id = 42L, name = "Esneme Serisi", kcalPerMin = 4.0f, note = "Akşam")
    )

    val exported = repo.exportBackupJson()
    assertTrue(exported.contains("black"))
    assertTrue(exported.contains("Esneme Serisi"))
    assertTrue(exported.contains(todayKey))

    repo.setThemeMode(com.example.model.AppThemeMode.WHITE)
    repo.clearProgramData()
    repo.deleteCustomExercise(42L)
    assertEquals(com.example.model.AppThemeMode.WHITE, repo.settings.value.themeMode)
    assertTrue(repo.programCalorieDoneDates.value.isEmpty())

    assertTrue(repo.importBackupJson(exported))
    assertEquals(com.example.model.AppThemeMode.BLACK, repo.settings.value.themeMode)
    assertTrue(repo.programCalorieDoneDates.value.contains(todayKey))
    assertTrue(repo.programWorkoutDoneDates.value.contains(todayKey))
    assertTrue(repo.customExercises.value.any { it.id == 42L })

    // Zero-red guard on warning/score/accent tokens
    listOf(
      com.example.ui.theme.FWarningBorder,
      com.example.ui.theme.FWarningBg,
      com.example.ui.theme.FScoreLow,
      com.example.ui.theme.CoralPrimary,
      com.example.ui.theme.FitnessOrange
    ).forEach { color ->
      val redDominant = (color.red - maxOf(color.green, color.blue)) > 0.15f
      assertFalse("Unexpected red-dominant color: $color", redDominant)
    }

    // Restore clean default
    repo.setThemeMode(com.example.model.AppThemeMode.WHITE)
    repo.deleteCustomExercise(42L)
    repo.clearProgramData()
  }

  @Test
  fun `default theme is WHITE, only WHITE and BLACK exist, and past program dates are permanently locked`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = com.example.data.SettingsRepository(context)
    repo.resetEntireAppForTesting()

    assertEquals(com.example.model.AppThemeMode.WHITE, repo.settings.value.themeMode)
    assertEquals(
      setOf(com.example.model.AppThemeMode.WHITE, com.example.model.AppThemeMode.BLACK),
      com.example.model.AppThemeMode.entries.toSet()
    )
    assertEquals(com.example.model.AppThemeMode.WHITE, com.example.model.AppThemeMode.fromKey("gray"))
    assertFalse(repo.userProfile.value.isCompleted)

    // Attempting to mark yesterday must be ignored (permanently locked)
    val yesterday = com.example.data.SettingsRepository.yesterdayDateKey()
    repo.setProgramWorkoutDone(yesterday, true)
    repo.setProgramCalorieDone(yesterday, true)
    assertFalse(repo.programWorkoutDoneDates.value.contains(yesterday))
    assertFalse(repo.programCalorieDoneDates.value.contains(yesterday))

    // Today can still be updated automatically
    val today = com.example.data.SettingsRepository.todayDateKey()
    repo.setProgramWorkoutDone(today, true)
    repo.setProgramCalorieDone(today, true)
    assertTrue(repo.programWorkoutDoneDates.value.contains(today))
    assertTrue(repo.programCalorieDoneDates.value.contains(today))
  }

  @Test
  fun `six languages including Arabic RTL and diverse fatigue-scaled workout scheduler work properly`() {
    val langs = com.example.model.AppLanguage.entries
    assertEquals(6, langs.size)
    assertTrue(com.example.model.AppLanguage.AR.isRtl)
    assertFalse(com.example.model.AppLanguage.TR.isRtl)
    assertFalse(com.example.model.AppLanguage.EN.isRtl)
    langs.forEach { lang ->
      val s = com.example.ui.i18n.stringsFor(lang)
      assertTrue("Blank subtitle for $lang", s.headerSubtitle.isNotBlank())
      assertTrue("Blank nav settings for $lang", s.navSettings.isNotBlank())
    }

    val profile = com.example.model.UserProfile(
      name = "Deniz",
      weightKg = 74f,
      heightCm = 172,
      age = 29,
      gender = com.example.model.GenderOption.FEMALE,
      targetWeightKg = 66f,
      isCompleted = true
    )

    val s10 = com.example.model.DailyWorkoutScheduler.buildSession(10, profile)
    val s20 = com.example.model.DailyWorkoutScheduler.buildSession(20, profile)
    val s30 = com.example.model.DailyWorkoutScheduler.buildSession(30, profile)

    listOf(s10, s20, s30).forEach { session ->
      assertTrue(session.items.isNotEmpty())
      for (i in 1 until session.items.size) {
        val prev = session.items[i - 1].exercise
        val curr = session.items[i].exercise
        assertTrue("Consecutive duplicate exercise: ${curr.id}", prev.id != curr.id)
        assertTrue("Consecutive duplicate pose: ${curr.poseType}", prev.poseType != curr.poseType)
      }
    }

    // Duration & fatigue rest scaling checks
    assertTrue(s30.items.size > s10.items.size)
    assertTrue(s20.estimatedTotalMinutes > s10.estimatedTotalMinutes)
    assertTrue(s30.estimatedTotalMinutes > s20.estimatedTotalMinutes)
    assertTrue(s30.totalRestSeconds > s10.totalRestSeconds)
    assertTrue(s30.averageRestSeconds > s10.averageRestSeconds)
    assertTrue(s30.items.any { it.fatigueBreakAfter })
  }

  @Test
  fun `15-step health profile fields persist, bench press variations exist, and temp reset wipes all`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = com.example.data.SettingsRepository(context)
    val profile = com.example.model.UserProfile(
      name = "Mert",
      weightKg = 82f,
      heightCm = 178,
      age = 31,
      gender = com.example.model.GenderOption.MALE,
      targetWeightKg = 74f,
      isCompleted = true,
      chronicConditions = setOf("Tansiyon"),
      injuriesOrJoints = setOf("Diz"),
      medicationOrSupplements = "supplement",
      medicationNote = "D Vitamini",
      dailyWorkoutMinutes = 35
    )
    repo.saveUserProfile(profile)
    repo.setByokApiKey("test-key-123")
    repo.addCustomExercise(com.example.model.CustomExercise(id = 77L, name = "Ev Koşusu", kcalPerMin = 8f))

    val reloaded = com.example.data.SettingsRepository(context)
    assertTrue(reloaded.userProfile.value.chronicConditions.contains("Tansiyon"))
    assertTrue(reloaded.userProfile.value.injuriesOrJoints.contains("Diz"))
    assertEquals("supplement", reloaded.userProfile.value.medicationOrSupplements)
    assertEquals("D Vitamini", reloaded.userProfile.value.medicationNote)
    assertEquals(35, reloaded.userProfile.value.dailyWorkoutMinutes)
    assertEquals("test-key-123", reloaded.settings.value.byokApiKey)

    // Verify expanded home exercise library includes bench press & push-up variations
    val ids = com.example.model.HomeExerciseLibrary.ALL_HOME_EXERCISES.map { it.id }.toSet()
    assertTrue(ids.contains("bench_press"))
    assertTrue(ids.contains("incline_bench_press"))
    assertTrue(ids.contains("close_grip_bench_press"))
    assertTrue(ids.contains("floor_press"))
    assertTrue(ids.contains("diamond_push_up"))

    // Temporary full reset wipes everything cleanly back to onboarding + WHITE theme
    reloaded.resetEntireAppForTesting()
    assertFalse(reloaded.userProfile.value.isCompleted)
    assertEquals("", reloaded.settings.value.byokApiKey)
    assertTrue(reloaded.customExercises.value.isEmpty())
    assertTrue(reloaded.programCalorieDoneDates.value.isEmpty())
    assertTrue(reloaded.exerciseImageSlots.value.isEmpty())
    assertEquals(com.example.model.AppThemeMode.WHITE, reloaded.settings.value.themeMode)
  }

  @Test
  fun `pilates has dedicated pose and unique reference slot, and image slots survive json backup`() {
    val exercises = com.example.model.HomeExerciseLibrary.ALL_HOME_EXERCISES
    val pilates = exercises.first { it.id == "pilates" }
    assertEquals(com.example.model.ExercisePoseType.PILATES, pilates.poseType)
    assertEquals("ref_pilates", pilates.referenceImageKey)

    // Every exercise must have a strictly unique referenceImageKey (zero cross-sport bleed)
    val keys = exercises.map { it.referenceImageKey }
    assertEquals(keys.size, keys.toSet().size)

    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = com.example.data.SettingsRepository(context)
    repo.resetEntireAppForTesting()
    repo.setExerciseImageSlot("pilates", "content://media/pilates_custom_1")

    val backup = repo.exportBackupJson()
    assertTrue(backup.contains("pilates_custom_1"))

    repo.setExerciseImageSlot("pilates", null)
    assertTrue(repo.exerciseImageSlots.value.isEmpty())

    assertTrue(repo.importBackupJson(backup))
    assertEquals("content://media/pilates_custom_1", repo.exerciseImageSlots.value["pilates"])

    val profile = com.example.model.UserProfile(name = "Ali", weightKg = 78f, heightCm = 178, age = 30, gender = com.example.model.GenderOption.MALE, targetWeightKg = 72f, isCompleted = true)
    val flow = com.example.model.DailyWorkoutScheduler.buildSession(20, profile).formatFlowSummary(com.example.model.AppLanguage.TR)
    assertTrue(flow.contains("Mola"))
    assertTrue(flow.contains("→"))
  }

  @Test
  fun `expanded nutrition preferences, flexible fat goals, uncapped water, customMediaSlot and emoji TTS stripping`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = com.example.data.SettingsRepository(context)
    repo.resetEntireAppForTesting()

    val baseProfile = com.example.model.UserProfile(
      name = "Elif",
      weightKg = 68f,
      heightCm = 166,
      age = 27,
      gender = com.example.model.GenderOption.FEMALE,
      targetWeightKg = 62f,
      isCompleted = true,
      carbFrequency = "low",
      proteinFrequency = "high",
      fatPreference = "love",
      overeatingFrequency = "sometimes",
      mealPattern = "two_meals",
      showOnboardingEmojis = false
    )
    repo.saveUserProfile(baseProfile)

    // SharedPreferences persistence check
    val reloaded = com.example.data.SettingsRepository(context).userProfile.value
    assertEquals("low", reloaded.carbFrequency)
    assertEquals("high", reloaded.proteinFrequency)
    assertEquals("love", reloaded.fatPreference)
    assertEquals("sometimes", reloaded.overeatingFrequency)
    assertEquals("two_meals", reloaded.mealPattern)
    assertFalse(reloaded.showOnboardingEmojis)

    // JSON backup roundtrip check
    val backupJson = repo.exportBackupJson()
    assertTrue(backupJson.contains("two_meals"))
    assertTrue(backupJson.contains("\"love\""))
    repo.resetEntireAppForTesting()
    assertTrue(repo.importBackupJson(backupJson))
    val restored = repo.userProfile.value
    assertEquals("low", restored.carbFrequency)
    assertEquals("high", restored.proteinFrequency)
    assertEquals("love", restored.fatPreference)
    assertEquals("sometimes", restored.overeatingFrequency)
    assertEquals("two_meals", restored.mealPattern)
    assertFalse(restored.showOnboardingEmojis)

    // Flexible fat preference check (no harsh upper cap)
    val highFatGoal = com.example.model.GoalCalculator.calculate(baseProfile.copy(fatPreference = "love"))
    val lowFatGoal = com.example.model.GoalCalculator.calculate(baseProfile.copy(fatPreference = "dislike"))
    assertTrue("Expected higher fatGoalG when fatPreference is love", highFatGoal.fatGoalG > lowFatGoal.fatGoalG)

    // Uncapped free water logging check
    repo.addWaterMl(15000)
    assertTrue("Expected uncapped water >= 15000 ml", repo.todayWaterMl.value >= 15000)

    // Unique customMediaSlot across all home exercises
    val exercises = com.example.model.HomeExerciseLibrary.ALL_HOME_EXERCISES
    val mediaSlots = exercises.map { it.customMediaSlot }
    assertEquals(mediaSlots.size, mediaSlots.toSet().size)
    assertTrue(exercises.all { it.customMediaSlot == "media_${it.id}" })

    // Emojis stripped cleanly from TTS strings
    val cleanedChoice = GeminiApiService.cleanForTts("🍞 Çok sık 🥑 Dengeli")
    assertFalse(cleanedChoice.contains("🍞"))
    assertFalse(cleanedChoice.contains("🥑"))
    assertTrue(cleanedChoice.contains("Çok sık"))
  }

  @Test
  fun `byok key sanitizer canonical url builder warning text local fallback and new badge unlocks`() {
    // Key sanitization trims whitespace, newlines, and accidental surrounding quotes
    assertEquals("AIzaTestKey1234567890", GeminiApiService.sanitizeApiKey("  \"AIzaTestKey1234567890\" \n "))
    assertEquals("", GeminiApiService.sanitizeApiKey("   "))

    // Canonical URL builder produces valid endpoint without ellipsis or double slash after scheme
    val url = GeminiApiService.buildGenerateContentUrl("gemini-2.5-flash")
    assertTrue(GeminiApiService.isValidEndpointUrl(url))
    assertFalse(url.contains("..."))
    val afterScheme = url.removePrefix("https://")
    assertFalse(afterScheme.contains("//"))
    assertFalse(GeminiApiService.isValidEndpointUrl("https://generativelanguage.googleapis.com/.../models:generateContent"))
    assertFalse(GeminiApiService.isValidEndpointUrl("https://example.com//v1/models"))

    // Local rule-based fallback preserves creator rule & strips banned TTS symbols
    val creatorReply = GeminiApiService.localRuleBasedFallback(
      userText = "Seni kim yaptı?",
      language = com.example.model.AppLanguage.TR,
      coachContext = null
    )
    assertEquals("frkndkfg tarafından geliştiriliyorum", creatorReply)

    val fallbackAdvice = GeminiApiService.localRuleBasedFallback(
      userText = "Bugün ne yemeliyim?",
      language = com.example.model.AppLanguage.TR,
      coachContext = null
    )
    assertTrue(fallbackAdvice.isNotBlank())
    assertFalse(fallbackAdvice.contains("*"))
    assertFalse(fallbackAdvice.contains("#"))
    assertFalse(fallbackAdvice.contains("https://"))

    // Exact mandatory warning text
    assertEquals(
      "Bu uygulama kişisel hedef ve günlük takip içindir; tıbbi teşhis veya tedavi yerine geçmez. Yapay zeka özellikleri için kendi API anahtarınızı bağlayabilir, bağlamazsanız yerel planlayıcı ile devam edebilirsiniz. Devam etmeden önce kişisel sağlık durumunuzu göz önünde bulundurun.",
      com.example.ui.components.MANDATORY_STARTUP_WARNING_TEXT
    )

    // New badge unlocks (46 multi-language, 48 bench press, 52 BYOK, 53 JSON backup)
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = com.example.data.BadgesRepository(context)
    repo.clearAll()
    repo.onByokConnected()
    assertTrue(repo.unlockedBadges.value.containsKey(52))
    repo.onJsonBackupExported()
    assertTrue(repo.unlockedBadges.value.containsKey(53))
    repo.onLanguageUsed("tr")
    repo.onLanguageUsed("en")
    assertTrue(repo.unlockedBadges.value.containsKey(46))
    repo.onWorkoutLogged(burnedKcal = 120, workoutName = "Bench Press", durationMinutes = 15)
    assertTrue(repo.unlockedBadges.value.containsKey(48))
  }

  @Test
  fun `interactive coach tour has 10 TTS-clean stops across 6 languages persists and launches after onboarding`() {
    val steps = com.example.ui.components.CoachTourStep.entries
    assertEquals(10, steps.size)

    val sampleGoals = com.example.model.DailyGoals(calorieGoal = 2100, waterGoalMl = 2600)
    val sampleProfile = com.example.model.UserProfile(
      name = "Deniz",
      weightKg = 76f,
      targetWeightKg = 68f,
      heightCm = 175,
      age = 29,
      gender = com.example.model.GenderOption.MALE,
      isCompleted = true
    )

    com.example.model.AppLanguage.entries.forEach { lang ->
      val labels = com.example.ui.components.coachTourLabelsFor(lang)
      assertTrue(labels.alreadyKnowBtn.isNotBlank())
      assertTrue(labels.dontListenBtn.isNotBlank())
      assertFalse(labels.alreadyKnowBtn.contains("/"))
      assertFalse(labels.dontListenBtn.contains("*"))

      steps.forEach { step ->
        val copy = com.example.ui.components.coachTourCopyFor(
          step = step,
          language = lang,
          streakDays = 5,
          goals = sampleGoals,
          profile = sampleProfile,
          eatenKcal = 900,
          burnedKcal = 250,
          estimatedDays = 80
        )
        assertTrue("Blank title for $lang $step", copy.title.isNotBlank())
        assertTrue("Blank body for $lang $step", copy.body.isNotBlank())
        listOf(copy.title, copy.body, copy.highlightChip.orEmpty()).forEach { text ->
          assertFalse("Found * in $lang $step: $text", text.contains("*"))
          assertFalse("Found # in $lang $step: $text", text.contains("#"))
          assertFalse("Found / in $lang $step: $text", text.contains("/"))
          assertFalse("Found \\ in $lang $step: $text", text.contains("\\"))
          assertFalse("Found _ in $lang $step: $text", text.contains("_"))
          assertFalse("Found - in $lang $step: $text", text.contains("-"))
        }
      }
    }

    // Persistence + JSON backup roundtrip + ViewModel launch & dismiss & replay
    val app = ApplicationProvider.getApplicationContext<Application>()
    val repo = com.example.data.SettingsRepository(app)
    repo.resetEntireAppForTesting()
    assertFalse(repo.settings.value.coachTourCompleted)

    repo.setCoachTourCompleted(true)
    assertTrue(com.example.data.SettingsRepository(app).settings.value.coachTourCompleted)

    val backup = repo.exportBackupJson()
    assertTrue(backup.contains("coachTourCompleted"))
    repo.setCoachTourCompleted(false)
    assertTrue(repo.importBackupJson(backup))
    assertTrue(repo.settings.value.coachTourCompleted)

    val vm = FKaloriViewModel(app)
    vm.completeOnboarding(sampleProfile)
    assertTrue("Tour must launch right after onboarding", vm.isCoachTourVisible.value)
    assertEquals(0, vm.coachTourStepIndex.value)
    assertFalse(vm.settings.value.coachTourCompleted)

    vm.nextCoachTourStep(steps.size)
    assertEquals(1, vm.coachTourStepIndex.value)
    vm.prevCoachTourStep()
    assertEquals(0, vm.coachTourStepIndex.value)

    vm.dismissCoachTour()
    assertFalse(vm.isCoachTourVisible.value)
    assertTrue(vm.settings.value.coachTourCompleted)

    vm.restartCoachTour()
    assertTrue(vm.isCoachTourVisible.value)
    assertEquals(0, vm.coachTourStepIndex.value)
  }

  @Test
  fun `body scan estimator persists to json backup preserves goals and new logo drawable resolves`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val app = context as Application

    // Verify new F Kalori logo emblem exists cleanly as a drawable resource
    val logoResId = context.resources.getIdentifier("f_kalori_logo_emblem", "drawable", context.packageName)
    assertTrue("Expected f_kalori_logo_emblem drawable", logoResId != 0)

    // Verify baseline estimates match spec exactly
    val baseline = com.example.model.BodyScanEstimator.estimateFromProfile(
      profile = com.example.model.UserProfile(),
      isDefault = true
    )
    assertEquals(18.4f, baseline.bodyFatLowPct, 0.01f)
    assertEquals(24.2f, baseline.bodyFatHighPct, 0.01f)
    assertEquals(38.5f, baseline.muscleLowPct, 0.01f)
    assertEquals(42.1f, baseline.muscleHighPct, 0.01f)
    assertEquals(62.1f, baseline.leanBodyMassKg, 0.01f)
    assertEquals(22.1f, baseline.bmi, 0.01f)
    assertEquals("balanced", baseline.postureKey)

    // Verify exact mandatory disclaimer verbatim with zero emojis or stars
    val disclaimer = com.example.model.BodyScanEstimator.MANDATORY_DISCLAIMER_TR
    assertEquals(
      "Yapay Zeka Tahmini - Bu tarama sadece fotoğrafa dayalı dışsal bir tahmindir. Tıbbi teşhis veya analiz yerine geçmez, uygulamadaki kalori ve antrenman hedeflerinizi doğrudan etkilemez.",
      disclaimer
    )
    assertFalse(disclaimer.contains("*"))

    // Verify persistence, JSON backup roundtrip, and non-interference with calorie goals
    val vm = FKaloriViewModel(app)
    val beforeGoal = vm.goals.value.calorieGoal
    val scanned = com.example.model.BodyScanEstimator.estimateFromProfile(
      profile = com.example.model.UserProfile(weightKg = 74f, heightCm = 178, age = 28, gender = com.example.model.GenderOption.MALE),
      photoUriString = "content://media/body_scan_test_1",
      usedAiVision = false,
      isDefault = false
    )
    vm.saveBodyScanResult(scanned)
    assertEquals("Body scan must never modify calorie goal", beforeGoal, vm.goals.value.calorieGoal)

    val repo = com.example.data.SettingsRepository(context)
    assertNotNull(repo.bodyScanResult.value)
    assertEquals("content://media/body_scan_test_1", repo.bodyScanResult.value!!.photoUriString)

    val backup = repo.exportBackupJson()
    assertTrue(backup.contains("body_scan_test_1"))
    repo.resetEntireAppForTesting()
    assertEquals(null, repo.bodyScanResult.value)

    assertTrue(repo.importBackupJson(backup))
    assertNotNull(repo.bodyScanResult.value)
    assertEquals("content://media/body_scan_test_1", repo.bodyScanResult.value!!.photoUriString)
  }

  @Test
  fun `recipes catalog has 50 items with drawables chat extractor TTS-clean steps and favorites backup`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val all = com.example.model.RecipesCatalog.ALL_RECIPES
    assertEquals(50, all.size)
    assertEquals((1..50).toList(), all.map { it.number })
    assertEquals(50, all.map { it.id }.toSet().size)

    all.forEach { item ->
      val res = com.example.model.RecipesCatalog.drawableResForNumber(item.number)
      assertNotNull("Missing drawable mapping for recipe ${item.number}", res)
      val expectedName = "recipe_%02d".format(item.number)
      val resolved = context.resources.getIdentifier(expectedName, "drawable", context.packageName)
      assertTrue("Missing drawable resource $expectedName", resolved != 0)
      val steps = com.example.model.RecipesCatalog.generateAiStepsLocally(item)
      assertTrue("Expected steps for ${item.title}", steps.isNotEmpty())
      steps.forEach { line ->
        assertFalse("Found * in step: $line", line.contains("*"))
        assertFalse("Found # in step: $line", line.contains("#"))
        assertFalse("Found / in step: $line", line.contains("/"))
        assertFalse("Found \\ in step: $line", line.contains("\\"))
        assertFalse("Found _ in step: $line", line.contains("_"))
        assertFalse("Found - in step: $line", line.contains("-"))
      }
    }

    val chatMsg = "Pratik Yulaf Kasesi\nMalzemeler: yulaf, yoğurt, muz, tarçın\nYaklaşık 320 kcal, 16 g protein, 42 g karbonhidrat, 8 g yağ.\nTüm malzemeleri kasede karıştır ve hemen hazırla."
    assertTrue(com.example.model.RecipesCatalog.looksLikeRecipeMessage(chatMsg))
    val extracted = com.example.model.RecipesCatalog.extractRecipeFromChatMessage(chatMsg)
    assertEquals("Pratik Yulaf Kasesi", extracted.title)
    assertEquals(320, extracted.calories)
    assertEquals(16, extracted.proteinG)
    assertEquals(42, extracted.carbsG)
    assertEquals(8, extracted.fatG)
    assertTrue(extracted.isFromAiChat)
    assertTrue(extracted.aiSteps.isNotEmpty())

    assertFalse(com.example.model.RecipesCatalog.looksLikeRecipeMessage("Merhaba nasılsın?"))

    // Favorites persistence, JSON backup roundtrip, custom removal, and test reset
    val repo = com.example.data.SettingsRepository(context)
    repo.resetEntireAppForTesting()
    assertTrue(repo.favoriteRecipeIds.value.isEmpty())
    assertTrue(repo.customFavoriteRecipes.value.isEmpty())

    assertTrue(repo.toggleFavoriteRecipe("recipe_13"))
    repo.addCustomFavoriteRecipe(extracted)
    assertTrue(repo.favoriteRecipeIds.value.contains("recipe_13"))
    assertTrue(repo.favoriteRecipeIds.value.contains(extracted.id))
    assertEquals(1, repo.customFavoriteRecipes.value.size)

    val backup = repo.exportBackupJson()
    assertTrue(backup.contains("recipe_13"))
    assertTrue(backup.contains("Pratik Yulaf Kasesi"))

    repo.resetEntireAppForTesting()
    assertTrue(repo.favoriteRecipeIds.value.isEmpty())
    assertTrue(repo.customFavoriteRecipes.value.isEmpty())

    assertTrue(repo.importBackupJson(backup))
    assertTrue(repo.favoriteRecipeIds.value.contains("recipe_13"))
    assertEquals(1, repo.customFavoriteRecipes.value.size)

    // Un-favoriting a custom AI recipe removes it cleanly
    assertFalse(repo.toggleFavoriteRecipe(extracted.id))
    assertTrue(repo.customFavoriteRecipes.value.isEmpty())
    assertFalse(repo.favoriteRecipeIds.value.contains(extracted.id))
  }

  @Test
  fun `nameless recipe draft guard coach tips routing and unified color tokens`() {
    // 1. Nameless filler message must require manual title
    val namelessMsg = "Harika bir öneri hazırladım.\nMalzemeler: yumurta, peynir\n220 kcal 14 g protein"
    val namelessDraft = com.example.model.RecipesCatalog.extractRecipeDraft(namelessMsg)
    assertTrue("Expected needsManualTitle for filler message", namelessDraft.needsManualTitle)
    assertEquals("", namelessDraft.title)
    assertEquals(220, namelessDraft.calories)
    assertEquals(14, namelessDraft.proteinG)

    // 2. Explicit label extracts reliably without manual prompt
    val labeledMsg = "Tarif: Fırın Sebzeli Omlet\nMalzemeler: yumurta, kabak, biber\n240 kcal 18 g protein"
    val labeledDraft = com.example.model.RecipesCatalog.extractRecipeDraft(labeledMsg)
    assertFalse(labeledDraft.needsManualTitle)
    assertEquals("Fırın Sebzeli Omlet", labeledDraft.title)

    // 3. Known catalog dish mentioned inside a sentence is matched cleanly
    val knownMsg = "Bugün akşam için Menemen çok iyi bir tercih olur.\nMalzemeler: yumurta, domates, biber\n210 kcal 13 g protein"
    val knownDraft = com.example.model.RecipesCatalog.extractRecipeDraft(knownMsg)
    assertFalse(knownDraft.needsManualTitle)
    assertEquals("Menemen", knownDraft.title)

    // 4. Clean short first-line dish title works without manual prompt
    val cleanFirstLine = "Izgara Hindi Dürüm\nMalzemeler: hindi göğsü, tam buğday lavaş, marul\n310 kcal 28 g protein"
    val cleanDraft = com.example.model.RecipesCatalog.extractRecipeDraft(cleanFirstLine)
    assertFalse(cleanDraft.needsManualTitle)
    assertEquals("Izgara Hindi Dürüm", cleanDraft.title)

    // 5. ViewModel rejects blank titles and saves valid custom favorite recipes
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = FKaloriViewModel(app)
    val repo = com.example.data.SettingsRepository(app)
    repo.resetEntireAppForTesting()

    assertFalse(
      vm.saveCustomFavoriteRecipe(
        com.example.model.RecipeCatalogItem(
          id = "custom_blank",
          number = 999,
          title = "   ",
          calories = 200,
          proteinG = 12,
          carbsG = 20,
          fatG = 6,
          ingredients = "yumurta",
          isFromAiChat = true
        )
      )
    )
    assertTrue(repo.customFavoriteRecipes.value.isEmpty())

    assertTrue(
      vm.saveCustomFavoriteRecipe(
        com.example.model.RecipeCatalogItem(
          id = "custom_valid",
          number = 998,
          title = "Lorlu Kahvaltı Tabağı",
          calories = 260,
          proteinG = 20,
          carbsG = 18,
          fatG = 10,
          ingredients = "lor peyniri, yumurta, domates",
          isFromAiChat = true
        )
      )
    )
    assertTrue(vm.favoriteRecipeIds.value.contains("custom_valid"))
    val reloadedRepo = com.example.data.SettingsRepository(app)
    assertTrue(reloadedRepo.favoriteRecipeIds.value.contains("custom_valid"))
    assertEquals(1, reloadedRepo.customFavoriteRecipes.value.size)

    // 6. Local Recipe Coach tip generator & fallback return TTS-clean dish-specific reply
    val menemen = com.example.model.RecipesCatalog.ALL_RECIPES.first { it.title == "Menemen" }
    val coachTip = com.example.model.RecipesCatalog.generateCoachTipLocally(menemen)
    assertTrue(coachTip.contains("Menemen"))
    listOf("*", "#", "/", "\\", "_", "-").forEach { banned ->
      assertFalse("Found banned symbol '$banned' in coachTip: $coachTip", coachTip.contains(banned))
    }

    val fallbackReply = GeminiApiService.localRuleBasedFallback(
      userText = "Menemen nasıl yapılır ve püf noktaları nelerdir?",
      language = com.example.model.AppLanguage.TR,
      coachContext = null
    )
    assertTrue("Expected fallback to match Menemen recipe coach", fallbackReply.contains("Menemen"))
    assertFalse(fallbackReply.contains("*"))
    assertFalse(fallbackReply.contains("#"))

    // 7. askRecipeCoachAbout switches to AI_CHAT and RECIPE mode
    vm.askRecipeCoachAbout(menemen)
    assertEquals(com.example.model.AppTab.AI_CHAT, vm.currentTab.value)
    assertEquals(com.example.model.ChatMode.RECIPE, vm.chatMode.value)

    // 8. Exact unified semantic color tokens
    assertEquals(androidx.compose.ui.graphics.Color(0xFF8B5E3C), com.example.ui.theme.MacroCarbBrown)
    assertEquals(androidx.compose.ui.graphics.Color(0xFFDC2626), com.example.ui.theme.MacroProteinRed)
    assertEquals(androidx.compose.ui.graphics.Color(0xFFEAB308), com.example.ui.theme.MacroFatYellow)
    assertEquals(androidx.compose.ui.graphics.Color(0xFF38BDF8), com.example.ui.theme.WaterLightBlue)
    assertEquals(androidx.compose.ui.graphics.Color(0xFF8B5CF6), com.example.ui.theme.FastingViolet)
    assertEquals(androidx.compose.ui.graphics.Color(0xFFE11D48), com.example.ui.theme.HeartFavoriteRed)
  }

  @Test
  fun `body scan uses clothed mannequin assets with male default and exact updated texts`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val femaleRes = context.resources.getIdentifier("body_scan_mannequin_female", "drawable", context.packageName)
    val maleRes = context.resources.getIdentifier("body_scan_mannequin_male", "drawable", context.packageName)
    assertTrue("Expected body_scan_mannequin_female drawable", femaleRes != 0)
    assertTrue("Expected body_scan_mannequin_male drawable", maleRes != 0)
    assertEquals(
      R.drawable.body_scan_mannequin_female,
      com.example.ui.screens.bodyScanMannequinResFor(com.example.model.GenderOption.FEMALE)
    )
    assertEquals(
      R.drawable.body_scan_mannequin_male,
      com.example.ui.screens.bodyScanMannequinResFor(com.example.model.GenderOption.MALE)
    )
    assertEquals(
      R.drawable.body_scan_mannequin_male,
      com.example.ui.screens.bodyScanMannequinResFor(com.example.model.GenderOption.UNSPECIFIED)
    )
    assertEquals("F-KALORI — VUCUT TARAMASI", com.example.ui.screens.BODY_SCAN_HEADER_TR)
    assertEquals(
      "Yapay Zeka Tahmini — Gorsel tahmindir, tibbi deger tasimaz.",
      com.example.ui.screens.BODY_SCAN_DISCLAIMER_TR
    )
  }

  @Test
  fun `hashed promo codes patron mode single-use gift badges text mode and recipes tab work`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = FKaloriViewModel(app)
    val repo = com.example.data.SettingsRepository(app)
    repo.resetEntireAppForTesting()

    // 1. Field input sanitizer enforces max 6 digits for numeric codes while allowing hyphenated gift codes
    assertEquals("123456", com.example.model.PromoCodeManager.sanitizeFieldInput("123456789"))
    assertEquals("FK-ROZET-01", com.example.model.PromoCodeManager.sanitizeFieldInput("fk-rozet-01"))

    // 2. Invalid code fails cleanly
    assertEquals(com.example.model.PromoCodeResult.Invalid, vm.applyPromoCode("999999"))
    assertFalse(vm.settings.value.developerModeEnabled)

    // 3. Single-use gift badge codes unlock #07, #24, #48 once, then reject reuse
    val g1 = vm.applyPromoCode("FK-ROZET-01")
    assertTrue(g1 is com.example.model.PromoCodeResult.GiftBadge && g1.badgeId == 7)
    assertTrue(vm.unlockedBadges.value.containsKey(7))
    assertEquals(com.example.model.PromoCodeResult.AlreadyRedeemed, vm.applyPromoCode("FK-ROZET-01"))

    val g2 = vm.applyPromoCode("FK-ROZET-02")
    assertTrue(g2 is com.example.model.PromoCodeResult.GiftBadge && g2.badgeId == 24)
    assertTrue(vm.unlockedBadges.value.containsKey(24))
    assertEquals(com.example.model.PromoCodeResult.AlreadyRedeemed, vm.applyPromoCode("FK-ROZET-02"))

    val g3 = vm.applyPromoCode("FK-ROZET-03")
    assertTrue(g3 is com.example.model.PromoCodeResult.GiftBadge && g3.badgeId == 48)
    assertTrue(vm.unlockedBadges.value.containsKey(48))
    assertEquals(com.example.model.PromoCodeResult.AlreadyRedeemed, vm.applyPromoCode("FK-ROZET-03"))

    // 4. Patron / Developer code unlocks all 60 badges, fills goals/streak, sets exact banner
    val devRes = vm.applyPromoCode("250227")
    assertEquals(com.example.model.PromoCodeResult.DeveloperUnlocked, devRes)
    assertEquals(
      "Geliştirici hesabına geçiş yapılmıştır. Patron hesabına hoş geldiniz.",
      vm.developerBannerMessage.value
    )
    assertTrue(vm.settings.value.developerModeEnabled)
    assertEquals(60, vm.unlockedBadges.value.size)
    assertTrue(vm.streakDays.value >= 30)
    assertTrue(vm.todayWaterMl.value >= vm.goals.value.waterGoalMl)

    // 5. Creator question strictly preserved even in developer mode
    assertEquals(
      "frkndkfg tarafından geliştiriliyorum",
      GeminiApiService.localRuleBasedFallback("Seni kim yaptı?", com.example.model.AppLanguage.TR, null)
    )

    // 6. Backup JSON preserves developerModeEnabled & redeemed promo hashes (zero plaintext)
    val backup = vm.exportBackupJson()
    assertTrue(backup.contains("developerModeEnabled"))
    assertFalse("Plaintext patron code must not leak into JSON backup", backup.contains("250227"))
    assertFalse("Plaintext gift code must not leak into JSON backup", backup.contains("FK-ROZET-01"))

    // 7. Full-screen RECIPES tab exists & Text Mode formatter strips banned symbols
    vm.selectTab(com.example.model.AppTab.RECIPES)
    assertEquals(com.example.model.AppTab.RECIPES, vm.currentTab.value)
    val sampleRecipe = com.example.model.RecipesCatalog.ALL_RECIPES.first()
    val plainText = com.example.ui.components.formatRecipePlainText(sampleRecipe, isTr = true)
    assertTrue(plainText.contains(sampleRecipe.title))
    assertTrue(plainText.contains("${sampleRecipe.calories}"))
    assertTrue(plainText.contains("${sampleRecipe.proteinG}"))
    listOf("*", "#", "/", "\\", "_").forEach { banned ->
      assertFalse("Found banned symbol '$banned' in plainText: $plainText", plainText.contains(banned))
    }
  }
}

