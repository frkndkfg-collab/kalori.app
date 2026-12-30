package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.SettingsRepository
import com.example.model.AppLanguage
import com.example.model.DailyWorkoutScheduler
import com.example.model.GenderOption
import com.example.model.GoalCalculator
import com.example.model.UserProfile
import com.example.ui.components.ByokApiKeyCard
import com.example.ui.components.CompactGoalChartCard
import com.example.ui.components.ScreenMediaBannerCard
import com.example.ui.components.TimedWarningGateScreen
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneLight
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.ForestEmerald
import com.example.ui.theme.LocalFKaloriPalette
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private const val TOTAL_ONBOARDING_STEPS = 20

/**
 * 15-step personalized health-focused onboarding flow:
 * 1 Name, 2 Gender, 3 Age, 4 Height, 5 Current Weight, 6 Target Weight,
 * 7 Weekly Pace, 8 Activity & Sport Level, 9 Chronic Conditions (respectful),
 * 10 Injury/Joint Sensitivity, 11 Medication/Supplements, 12 Sleep,
 * 13 Water Habit, 14 Fasting Preference, 15 Daily Workout Minutes & Rest Days (+ optional BYOK & analysis).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    language: AppLanguage,
    initialProfile: UserProfile,
    initialApiKey: String,
    onSaveApiKey: (String) -> Unit,
    onComplete: (UserProfile) -> Unit,
    onToast: (String) -> Unit
) {
    val palette = LocalFKaloriPalette.current
    val isTr = language == AppLanguage.TR
    val context = LocalContext.current

    var showWarningGate by remember { mutableStateOf(true) }
    var step by remember { mutableIntStateOf(1) }
    var isAnalyzing by remember { mutableStateOf(false) }
    var showSummaryReady by remember { mutableStateOf(false) }
    var analysisProgress by remember { mutableFloatStateOf(0f) }

    var name by remember { mutableStateOf(initialProfile.name) }
    var gender by remember { mutableStateOf(initialProfile.gender) }
    var ageText by remember { mutableStateOf(initialProfile.age.toString()) }
    var heightText by remember { mutableStateOf(initialProfile.heightCm.toString()) }
    var weightText by remember { mutableStateOf(initialProfile.weightKg.toInt().toString()) }
    var targetWeightText by remember { mutableStateOf(initialProfile.targetWeightKg.toInt().toString()) }
    var weeklyPace by remember { mutableFloatStateOf(initialProfile.weeklyPaceKg.coerceIn(0.25f, 1.1f)) }
    var activityLevel by remember { mutableStateOf(initialProfile.activityLevel.ifBlank { "light" }) }
    var sportLevel by remember { mutableStateOf(initialProfile.sportLevel.ifBlank { "beginner" }) }
    var chronicConditions by remember { mutableStateOf(initialProfile.chronicConditions) }
    var injuriesOrJoints by remember { mutableStateOf(initialProfile.injuriesOrJoints) }
    var medicationType by remember { mutableStateOf(initialProfile.medicationOrSupplements.ifBlank { "none" }) }
    var medicationNote by remember { mutableStateOf(initialProfile.medicationNote) }
    var sleepHours by remember { mutableStateOf(initialProfile.sleepHours.ifBlank { "7_8" }) }
    var waterHabit by remember { mutableStateOf(initialProfile.waterHabit.ifBlank { "mid" }) }
    var fastingPref by remember { mutableStateOf(initialProfile.preferredFastingPlan.ifBlank { "16_8" }) }
    var dailyWorkoutMinutes by remember { mutableIntStateOf(initialProfile.dailyWorkoutMinutes.coerceIn(10, 90)) }
    var restDays by remember { mutableStateOf(initialProfile.restDays.ifEmpty { setOf(6, 7) }) }
    var carbFrequency by remember { mutableStateOf(initialProfile.carbFrequency.ifBlank { "medium" }) }
    var proteinFrequency by remember { mutableStateOf(initialProfile.proteinFrequency.ifBlank { "medium" }) }
    var fatPreference by remember { mutableStateOf(initialProfile.fatPreference.ifBlank { "balanced" }) }
    var overeatingFrequency by remember { mutableStateOf(initialProfile.overeatingFrequency.ifBlank { "sometimes" }) }
    var mealPattern by remember { mutableStateOf(initialProfile.mealPattern.ifBlank { "three_meals" }) }
    var showEmojis by remember { mutableStateOf(initialProfile.showOnboardingEmojis) }
    var apiKeyDraft by remember { mutableStateOf(initialApiKey) }

    val parsedAge = (ageText.toIntOrNull() ?: 25).coerceIn(12, 110)
    val parsedHeight = (heightText.toIntOrNull() ?: 170).coerceIn(100, 240)
    val parsedWeight = (weightText.replace(",", ".").toFloatOrNull() ?: 70f).coerceIn(30f, 250f)
    val parsedTarget = (targetWeightText.replace(",", ".").toFloatOrNull() ?: 65f).coerceIn(30f, 250f)

    val previewProfile = remember(
        name, gender, parsedAge, parsedHeight, parsedWeight, parsedTarget,
        weeklyPace, activityLevel, sportLevel, chronicConditions, injuriesOrJoints,
        medicationType, medicationNote, sleepHours, waterHabit, fastingPref,
        dailyWorkoutMinutes, restDays, carbFrequency, proteinFrequency,
        fatPreference, overeatingFrequency, mealPattern, showEmojis
    ) {
        UserProfile(
            name = name.trim(),
            weightKg = parsedWeight,
            heightCm = parsedHeight,
            age = parsedAge,
            gender = gender,
            targetWeightKg = parsedTarget,
            isCompleted = true,
            weeklyPaceKg = weeklyPace,
            activityLevel = activityLevel,
            sportLevel = sportLevel,
            restDays = restDays,
            sleepHours = sleepHours,
            waterHabit = waterHabit,
            preferredFastingPlan = fastingPref,
            programStartDateKey = SettingsRepository.todayDateKey(),
            chronicConditions = chronicConditions,
            injuriesOrJoints = injuriesOrJoints,
            medicationOrSupplements = medicationType,
            medicationNote = medicationNote.trim(),
            dailyWorkoutMinutes = dailyWorkoutMinutes,
            carbFrequency = carbFrequency,
            proteinFrequency = proteinFrequency,
            fatPreference = fatPreference,
            overeatingFrequency = overeatingFrequency,
            mealPattern = mealPattern,
            showOnboardingEmojis = showEmojis
        )
    }
    val calc = remember(previewProfile) { GoalCalculator.calculate(previewProfile) }

    LaunchedEffect(isAnalyzing) {
        if (isAnalyzing) {
            analysisProgress = 0.1f
            delay(350)
            analysisProgress = 0.45f
            delay(450)
            analysisProgress = 0.8f
            delay(450)
            analysisProgress = 1f
            delay(300)
            isAnalyzing = false
            showSummaryReady = true
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = palette.accent,
        unfocusedBorderColor = palette.border,
        focusedLabelColor = palette.accent,
        unfocusedLabelColor = palette.textSecondary,
        focusedTextColor = palette.ink,
        unfocusedTextColor = palette.ink,
        cursorColor = palette.accent,
        focusedContainerColor = palette.surfaceCard,
        unfocusedContainerColor = palette.surfaceCard.copy(alpha = 0.7f)
    )

    if (showWarningGate) {
        TimedWarningGateScreen(
            language = language,
            initialApiKey = apiKeyDraft,
            defaultCountdownSeconds = 10,
            onSaveApiKey = {
                apiKeyDraft = it
                onSaveApiKey(it)
            },
            onProceed = { showWarningGate = false },
            onToast = onToast
        )
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        // Subtle sage/emerald ambient visual backdrop (dark-first, zero red)
        Image(
            painter = painterResource(id = R.drawable.onboarding_bg_emerald_sage_1798470805277),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (palette.isDark) 0.16f else 0.12f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            palette.background.copy(alpha = 0.86f),
                            palette.background.copy(alpha = 0.94f),
                            palette.background.copy(alpha = 0.98f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
            ) {
                // Header with step progress (1 / 15 .. 15 / 15)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (step > 1 && !isAnalyzing && !showSummaryReady) {
                        IconButton(
                            onClick = { step -= 1 },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(palette.surfaceCard)
                                .testTag("onboarding_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isTr) "Geri" else "Back",
                                tint = palette.ink
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.accentContainer)
                                .border(1.dp, palette.accent.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "F",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = palette.accent
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (showSummaryReady || isAnalyzing) {
                                    if (isTr) "Kişisel Plan Hazırlığı" else "Plan Setup"
                                } else {
                                    if (isTr) "Kişisel Analiz  •  Adım $step / $TOTAL_ONBOARDING_STEPS"
                                    else "Personal Setup  •  Step $step / $TOTAL_ONBOARDING_STEPS"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.accent
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    onClick = { showEmojis = !showEmojis },
                                    shape = CircleShape,
                                    color = if (showEmojis) palette.accentContainer else palette.surfaceCard,
                                    border = BorderStroke(1.dp, if (showEmojis) palette.accent else palette.border),
                                    modifier = Modifier
                                        .height(34.dp)
                                        .testTag("onboarding_emoji_toggle")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 10.dp)
                                    ) {
                                        Text(
                                            text = if (showEmojis) "Emoji: Açık" else "Emoji: Kapalı",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (showEmojis) palette.accent else palette.textSecondary
                                        )
                                    }
                                }
                                Text(
                                    text = "${((step.toFloat() / TOTAL_ONBOARDING_STEPS) * 100).roundToInt()}%",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = palette.textSecondary
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { if (showSummaryReady) 1f else step.toFloat() / TOTAL_ONBOARDING_STEPS },
                            color = palette.accent,
                            trackColor = palette.surfaceCard,
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(CircleShape)
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Main Content Card
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = palette.glassCardBg,
                    border = BorderStroke(1.dp, palette.glassCardBorder),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    if (isAnalyzing) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                progress = { analysisProgress },
                                color = palette.accent,
                                trackColor = palette.accentContainer,
                                strokeWidth = 6.dp,
                                modifier = Modifier.size(84.dp)
                            )
                            Spacer(Modifier.height(22.dp))
                            Text(
                                text = if (isTr) "Program Oluşuyor" else "Building Your Plan",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.ink,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = if (isTr) {
                                    "Sağlık hassasiyetlerin, hedef kilon, uyku ve spor sürene göre güvenli günlük planın hesaplanıyor."
                                } else {
                                    "Calculating your safe daily plan from your health needs, target weight, sleep, and workout time."
                                },
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = palette.textSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else if (showSummaryReady) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(22.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            ScreenMediaBannerCard(
                                mediaSlot = "screen_analysis_summary",
                                drawableRes = R.drawable.img_banner_progress_1798478793485,
                                title = if (isTr) "${previewProfile.name}, planın hazır!" else "${previewProfile.name}, your plan is ready!",
                                subtitle = if (isTr) {
                                    "${parsedWeight.toInt()} kg den ${parsedTarget.toInt()} kg hedefi  •  ~${calc.estimatedDays} gün"
                                } else {
                                    "${parsedWeight.toInt()} kg to ${parsedTarget.toInt()} kg  •  ~${calc.estimatedDays} days"
                                },
                                metricLabel = "${calc.calorieGoal} kcal",
                                progressRatio = 1f
                            )

                            CompactGoalChartCard(
                                title = if (isTr) "Makro Hedef Dengesi" else "Macro Target Balance",
                                subtitle = "${calc.calorieGoal} kcal",
                                bars = listOf(
                                    (if (isTr) "Karb" else "Carbs") to (calc.carbGoalG * 4f / calc.calorieGoal.coerceAtLeast(1)),
                                    "Protein" to (calc.proteinGoalG * 4f / calc.calorieGoal.coerceAtLeast(1)),
                                    (if (isTr) "Yağ" else "Fat") to (calc.fatGoalG * 9f / calc.calorieGoal.coerceAtLeast(1))
                                )
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SummaryMetricTile(
                                    label = if (isTr) "Günlük Kalori" else "Daily Calories",
                                    value = "${calc.calorieGoal} kcal",
                                    modifier = Modifier.weight(1f)
                                )
                                SummaryMetricTile(
                                    label = if (isTr) "Günlük Su" else "Water Goal",
                                    value = "${calc.waterGoalMl} ml",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SummaryMetricTile(
                                    label = "Karb",
                                    value = "${calc.carbGoalG} g",
                                    modifier = Modifier.weight(1f)
                                )
                                SummaryMetricTile(
                                    label = "Protein",
                                    value = "${calc.proteinGoalG} g",
                                    modifier = Modifier.weight(1f)
                                )
                                SummaryMetricTile(
                                    label = if (isTr) "Yağ" else "Fat",
                                    value = "${calc.fatGoalG} g",
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = palette.surfaceCard,
                                border = BorderStroke(1.dp, palette.border)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (isTr) "Sağlık ve Güvenlik Özeti" else "Health & Safety Summary",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = palette.ink
                                    )
                                    val chronicLabel = if (chronicConditions.isEmpty()) {
                                        if (isTr) "Belirtilmedi" else "None noted"
                                    } else chronicConditions.joinToString(", ")
                                    val injuryLabel = if (injuriesOrJoints.isEmpty()) {
                                        if (isTr) "Yok" else "None"
                                    } else injuriesOrJoints.joinToString(", ")
                                    Text(
                                        text = if (isTr) {
                                            "Kronik durum: $chronicLabel\nEklem hassasiyeti: $injuryLabel\nGünlük spor süresi: $dailyWorkoutMinutes dk"
                                        } else {
                                            "Health notes: $chronicLabel\nJoint sensitivity: $injuryLabel\nDaily workout: $dailyWorkoutMinutes min"
                                        },
                                        fontSize = 11.5.sp,
                                        lineHeight = 17.sp,
                                        color = palette.textSecondary
                                    )
                                    Text(
                                        text = if (isTr) {
                                            "Bu bilgiler tıbbi tanı yerine geçmez; özel bir durumun varsa hekimine danış."
                                        } else {
                                            "This plan is not medical advice; consult a clinician for medical conditions."
                                        },
                                        fontSize = 10.5.sp,
                                        color = palette.textMuted
                                    )
                                }
                            }

                            // Deterministic diverse daily workout sequence (rule-based, zero consecutive repeats)
                            val deterministicPlan = remember(previewProfile, dailyWorkoutMinutes) {
                                DailyWorkoutScheduler.buildSession(
                                    targetMinutes = dailyWorkoutMinutes,
                                    profile = previewProfile
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = palette.surfaceCard,
                                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.28f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("onboarding_deterministic_workout_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (isTr) "Günlük Antrenman Akışı (Çeşitli)" else "Daily Workout Sequence",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = palette.ink
                                    )
                                    Text(
                                        text = deterministicPlan.formatFlowSummary(language),
                                        fontSize = 11.5.sp,
                                        lineHeight = 17.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.accent
                                    )
                                    Text(
                                        text = if (isTr) {
                                            "Kurallarla oluşturuldu: aynı hareket art arda gelmez. Yapay zeka yalnızca açıklama önerisi sunar, sırayı bozmaz."
                                        } else {
                                            "Rule-based order with zero consecutive repeats. Optional AI only adds coaching notes."
                                        },
                                        fontSize = 10.5.sp,
                                        color = palette.textMuted
                                    )
                                }
                            }

                            // Final step: "Her şey bitti, şimdi API key bağla" unified BYOK card
                            ByokApiKeyCard(
                                apiKeyDraft = apiKeyDraft,
                                onApiKeyChange = { apiKeyDraft = it },
                                language = language,
                                title = if (isTr) "Her şey bitti, şimdi API key bağla" else "All set — connect your API key",
                                subtitle = if (isTr) {
                                    "İstersen kendi Gemini API anahtarını bağla ve anında test et. İstersen atlayıp yerel planlayıcı ile başlayabilirsin."
                                } else {
                                    "Connect and test your Gemini API key now, or skip to start with the local planner."
                                },
                                showSaveButton = false,
                                showSkipButton = true,
                                onSkip = {
                                    apiKeyDraft = ""
                                    onSaveApiKey("")
                                    onToast(if (isTr) "Yerel planlayıcı ile başlanıyor." else "Starting with local planner.")
                                },
                                onToast = onToast,
                                testTagPrefix = "onboarding_byok"
                            )
                        }
                    } else {
                        AnimatedContent(
                            targetState = step,
                            transitionSpec = {
                                (slideInHorizontally { it / 4 } + fadeIn()) togetherWith
                                    (slideOutHorizontally { -it / 4 } + fadeOut())
                            },
                            label = "onboarding_step_anim"
                        ) { s ->
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(22.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                when (s) {
                                    1 -> {
                                        StepTitleBlock(
                                            title = if (isTr) "Hoş geldin! Sana nasıl hitap edelim?" else "Welcome! What should we call you?",
                                            subtitle = if (isTr) "Siyah ve adaçayı yeşili dengesiyle kişisel sağlık programını 15 kısa adımda oluşturalım." else "Let's build your personal wellness plan in 15 quick steps."
                                        )
                                        OutlinedTextField(
                                            value = name,
                                            onValueChange = { name = it.take(40) },
                                            label = { Text(if (isTr) "Adın" else "Your name") },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                                            colors = fieldColors,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("onboarding_name_input")
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = palette.accentContainer,
                                            border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.25f))
                                        ) {
                                            Text(
                                                text = if (isTr) {
                                                    "Verilerin yalnızca cihazında saklanır. Saygılı, yargılamayan ve sağlık odaklı sorularla sana en uygun programı hazırlayacağız."
                                                } else {
                                                    "Your data stays on your device. We use respectful, health-focused questions to tailor your plan."
                                                },
                                                fontSize = 12.sp,
                                                lineHeight = 17.sp,
                                                color = palette.ink,
                                                modifier = Modifier.padding(14.dp)
                                            )
                                        }
                                    }

                                    2 -> {
                                        StepTitleBlock(
                                            title = if (isTr) "Cinsiyet seçimin" else "Your gender option",
                                            subtitle = if (isTr) "Günlük enerji tahmini ve spor hareketi görünümünü kişiselleştirmek için kullanılır." else "Used to personalize daily calorie estimates and workout player appearance."
                                        )
                                        GenderOption.entries.forEach { opt ->
                                            OnboardingChoiceCard(
                                                label = opt.label(language),
                                                selected = gender == opt,
                                                onClick = { gender = opt },
                                                testTag = "onboarding_gender_${opt.key}"
                                            )
                                        }
                                    }

                                    3 -> {
                                        StepTitleBlock(
                                            title = if (isTr) "Kaç yaşındasın?" else "How old are you?",
                                            subtitle = if (isTr) "Bazal metabolizma hızın yaşa göre güvenli biçimde hesaplanır." else "Resting energy expenditure adjusts safely by age."
                                        )
                                        OutlinedTextField(
                                            value = ageText,
                                            onValueChange = { ageText = it.filter(Char::isDigit).take(3) },
                                            label = { Text(if (isTr) "Yaş" else "Age") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            colors = fieldColors,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("onboarding_age_input")
                                        )
                                    }

                                    4 -> {
                                        StepTitleBlock(
                                            title = if (isTr) "Boyun kaç santimetre?" else "What is your height (cm)?",
                                            subtitle = if (isTr) "Günlük enerji ve porsiyon dengesi için gereklidir." else "Used to estimate your daily energy needs."
                                        )
                                        OutlinedTextField(
                                            value = heightText,
                                            onValueChange = { heightText = it.filter(Char::isDigit).take(3) },
                                            label = { Text(if (isTr) "Boy (cm)" else "Height (cm)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            colors = fieldColors,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("onboarding_height_input")
                                        )
                                    }

                                    5 -> {
                                        StepTitleBlock(
                                            title = if (isTr) "Mevcut kilon nedir?" else "What is your current weight?",
                                            subtitle = if (isTr) "İlk ölçümün ilerleme grafiğine otomatik olarak eklenir." else "Your starting entry is added to your progress chart."
                                        )
                                        OutlinedTextField(
                                            value = weightText,
                                            onValueChange = { weightText = it.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(5) },
                                            label = { Text(if (isTr) "Mevcut Kilo (kg)" else "Current Weight (kg)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            singleLine = true,
                                            colors = fieldColors,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("onboarding_weight_input")
                                        )
                                    }

                                    6 -> {
                                        StepTitleBlock(
                                            title = if (isTr) "Ulaşmak istediğin hedef kilo?" else "What is your target weight?",
                                            subtitle = if (isTr) "Sana özel günlük kalori ve tahmini süre bu farka göre planlanır." else "Your calorie goal and timeline adapt to this target."
                                        )
                                        OutlinedTextField(
                                            value = targetWeightText,
                                            onValueChange = { targetWeightText = it.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(5) },
                                            label = { Text(if (isTr) "Hedef Kilo (kg)" else "Target Weight (kg)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            singleLine = true,
                                            colors = fieldColors,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("onboarding_target_weight_input")
                                        )
                                        val diff = abs(parsedWeight - parsedTarget)
                                        Text(
                                            text = if (isTr) {
                                                if (diff < 0.5f) "Kilonu korumaya yönelik dengeli bir plan oluşturulacak."
                                                else "Hedef fark: ${String.format(Locale.US, "%.1f", diff)} kg  •  Tahmini süre: ~${calc.estimatedDays} gün"
                                            } else {
                                                if (diff < 0.5f) "We'll build a balanced maintenance plan."
                                                else "Difference: ${String.format(Locale.US, "%.1f", diff)} kg  •  Est. time: ~${calc.estimatedDays} days"
                                            },
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.accent
                                        )
                                    }

                                    7 -> {
                                        StepTitleBlock(
                                            title = if (isTr) "Haftalık ilerleme tempon nasıl olsun?" else "Choose your weekly pace",
                                            subtitle = if (isTr) "Sürdürülebilir ve sağlıklı tempo kalıcı sonuç sağlar." else "A steady pace supports lasting results.",
                                            icon = Icons.Filled.Speed
                                        )
                                        Text(
                                            text = "${String.format(Locale.US, "%.2f", weeklyPace)} kg / ${if (isTr) "hafta" else "week"}",
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = palette.accent
                                        )
                                        Slider(
                                            value = weeklyPace,
                                            onValueChange = { weeklyPace = (it * 20).roundToInt() / 20f },
                                            valueRange = 0.25f..1.05f,
                                            colors = SliderDefaults.colors(
                                                thumbColor = palette.accent,
                                                activeTrackColor = palette.accent,
                                                inactiveTrackColor = palette.surfaceCard
                                            )
                                        )
                                        Text(
                                            text = if (isTr) {
                                                "Bu tempoyla tahmini süre: ${calc.estimatedDays} gün  •  Önerilen kalori: ${calc.calorieGoal} kcal"
                                            } else {
                                                "Estimated timeline: ${calc.estimatedDays} days  •  Suggested calories: ${calc.calorieGoal} kcal"
                                            },
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = palette.textSecondary
                                        )
                                    }

                                    8 -> {
                                        StepTitleBlock(
                                            title = if (isTr) "Günlük hareket ve spor geçmişin" else "Daily activity & workout experience",
                                            subtitle = if (isTr) "Antrenman önerileri ve kalori hedefi bu seviyeye göre dengelenir." else "Balances your daily burn estimate and suggested movements.",
                                            icon = Icons.Filled.FitnessCenter
                                        )
                                        Text(
                                            text = if (isTr) "Günlük Aktivite" else "Daily Activity",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.textSecondary
                                        )
                                        listOf(
                                            "sedentary" to (if (isTr) "Çoğunlukla masa başı / düşük hareket" else "Mostly seated / low movement"),
                                            "light" to (if (isTr) "Hafif aktif (günde birkaç yürüyüş)" else "Lightly active (daily walks)"),
                                            "active" to (if (isTr) "Aktif (düzenli yürüyüş veya spor)" else "Active (regular movement)")
                                        ).forEach { (key, label) ->
                                            OnboardingChoiceCard(
                                                label = label,
                                                selected = activityLevel == key,
                                                onClick = { activityLevel = key }
                                            )
                                        }
                                        Text(
                                            text = if (isTr) "Ev Sporu Deneyimi" else "Workout Experience",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.textSecondary
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            listOf(
                                                "none" to (if (isTr) "Yeni" else "New"),
                                                "beginner" to (if (isTr) "Başlangıç" else "Beginner"),
                                                "intermediate" to (if (isTr) "Orta" else "Regular")
                                            ).forEach { (key, label) ->
                                                OnboardingCompactChip(
                                                    label = label,
                                                    selected = sportLevel == key,
                                                    onClick = { sportLevel = key },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }

                                    9 -> {
                                        StepTitleBlock(
                                            title = if (isTr) "Paylaşmak istediğin bir sağlık durumun var mı?" else "Any ongoing health conditions?",
                                            subtitle = if (isTr) "Planını daha güvenli oluşturmamız içindir; istersen boş geçebilirsin." else "Helps us keep recommendations mindful and safe.",
                                            icon = Icons.Filled.FavoriteBorder
                                        )
                                        val options = if (isTr) {
                                            listOf("Diyabet", "Tansiyon", "Tiroid", "Astım", "Kolesterol", "Mide hassasiyeti", "Yok")
                                        } else {
                                            listOf("Diabetes", "Blood pressure", "Thyroid", "Asthma", "Cholesterol", "Stomach sensitivity", "None")
                                        }
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            options.forEach { item ->
                                                val noneToken = if (isTr) "Yok" else "None"
                                                val selected = if (item == noneToken) chronicConditions.isEmpty() else chronicConditions.contains(item)
                                                OnboardingFilterChip(
                                                    label = item,
                                                    selected = selected,
                                                    onClick = {
                                                        chronicConditions = if (item == noneToken) {
                                                            emptySet()
                                                        } else {
                                                            if (chronicConditions.contains(item)) chronicConditions - item
                                                            else chronicConditions + item
                                                        }
                                                    },
                                                    testTag = "onboarding_chronic_$item"
                                                )
                                            }
                                        }
                                    }

                                    10 -> {
                                        StepTitleBlock(
                                            title = if (isTr) "Sakatlık veya eklem hassasiyetin var mı?" else "Any injury or joint sensitivity?",
                                            subtitle = if (isTr) "Zorlayıcı hareketlerde sana nazik alternatifler önerebilmemiz için." else "Helps suggest gentler movement alternatives.",
                                            icon = Icons.Filled.Healing
                                        )
                                        val options = if (isTr) {
                                            listOf("Diz", "Bel", "Omuz", "Bilek", "Boyun", "Ayak bileği", "Yok")
                                        } else {
                                            listOf("Knee", "Lower back", "Shoulder", "Wrist", "Neck", "Ankle", "None")
                                        }
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            options.forEach { item ->
                                                val noneToken = if (isTr) "Yok" else "None"
                                                val selected = if (item == noneToken) injuriesOrJoints.isEmpty() else injuriesOrJoints.contains(item)
                                                OnboardingFilterChip(
                                                    label = item,
                                                    selected = selected,
                                                    onClick = {
                                                        injuriesOrJoints = if (item == noneToken) {
                                                            emptySet()
                                                        } else {
                                                            if (injuriesOrJoints.contains(item)) injuriesOrJoints - item
                                                            else injuriesOrJoints + item
                                                        }
                                                    },
                                                    testTag = "onboarding_injury_$item"
                                                )
                                            }
                                        }
                                    }

                                    11 -> {
                                        StepTitleBlock(
                                            title = if (isTr) "Kilo yönetimi ilacı veya takviye kullanıyor musun?" else "Weight-management meds or supplements?",
                                            subtitle = if (isTr) "Tamamen gizlidir ve yalnızca cihazında saklanır." else "Kept private on your device only.",
                                            icon = Icons.Filled.Medication
                                        )
                                        listOf(
                                            "none" to (if (isTr) "Hayır, kullanmıyorum" else "No, none"),
                                            "prescribed" to (if (isTr) "Evet, doktor kontrolünde reçeteli ilaç" else "Yes, prescribed by doctor"),
                                            "supplement" to (if (isTr) "Vitamin veya bitkisel takviye" else "Vitamins or supplements"),
                                            "prefer_not" to (if (isTr) "Belirtmek istemiyorum" else "Prefer not to say")
                                        ).forEach { (key, label) ->
                                            OnboardingChoiceCard(
                                                label = label,
                                                selected = medicationType == key,
                                                onClick = { medicationType = key },
                                                testTag = "onboarding_med_$key"
                                            )
                                        }
                                        if (medicationType == "prescribed" || medicationType == "supplement") {
                                            OutlinedTextField(
                                                value = medicationNote,
                                                onValueChange = { medicationNote = it.take(80) },
                                                label = { Text(if (isTr) "İsteğe bağlı kısa not" else "Optional short note") },
                                                singleLine = true,
                                                colors = fieldColors,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }

                                    12 -> {
                                        StepTitleBlock(
                                            title = if (isTr) "Günde ortalama kaç saat uyuyorsun?" else "Average nightly sleep?",
                                            subtitle = if (isTr) "Uyku düzeni enerji ve toparlanmayı doğrudan etkiler." else "Sleep strongly shapes energy and recovery.",
                                            icon = Icons.Filled.NightlightRound
                                        )
                                        listOf(
                                            "under_6" to (if (isTr) "6 saatten az" else "Less than 6 hours"),
                                            "6_7" to (if (isTr) "6 - 7 saat" else "6 - 7 hours"),
                                            "7_8" to (if (isTr) "7 - 8 saat (dengeli)" else "7 - 8 hours (balanced)"),
                                            "over_8" to (if (isTr) "8 saatten fazla" else "More than 8 hours")
                                        ).forEach { (key, label) ->
                                            OnboardingChoiceCard(
                                                label = label,
                                                selected = sleepHours == key,
                                                onClick = { sleepHours = key }
                                            )
                                        }
                                    }

                                    13 -> {
                                        StepTitleBlock(
                                            title = if (isTr) "Günlük su alışkanlığın nasıl?" else "How is your daily water habit?",
                                            subtitle = if (isTr) "Öneri: ${calc.waterGoalMl} ml. Uygulamada su ekleme tamamen serbesttir, istediğin kadar kaydedebilirsin." else "Suggested: ${calc.waterGoalMl} ml. Water logging is completely flexible and uncapped.",
                                            icon = Icons.Filled.LocalDrink
                                        )
                                        listOf(
                                            "low" to (if (isTr) "Az (günde 1 litreden az)" else "Low (under 1 liter)"),
                                            "mid" to (if (isTr) "Orta (1 - 2 litre arası)" else "Moderate (1 - 2 liters)"),
                                            "high" to (if (isTr) "İyi (2 litre ve üzeri)" else "Good (2+ liters)")
                                        ).forEach { (key, label) ->
                                            OnboardingChoiceCard(
                                                label = label,
                                                selected = waterHabit == key,
                                                onClick = { waterHabit = key }
                                            )
                                        }
                                    }

                                    14 -> {
                                        StepTitleBlock(
                                            title = if (isTr) "Aralıklı oruç tercihin" else "Intermittent fasting preference",
                                            subtitle = if (isTr) "Sağlık durumun uygunsa oruç kadranını otomatik hazırlarız." else "Pre-configures your fasting dial safely.",
                                            icon = Icons.Filled.Schedule
                                        )
                                        listOf(
                                            "16_8" to (if (isTr) "16:8 Dengeli Başlangıç" else "16:8 Balanced"),
                                            "16_9" to (if (isTr) "16:9 Esnek Plan" else "16:9 Flexible"),
                                            "custom" to (if (isTr) "Özel / Oruç yapmak istemiyorum" else "Custom / Skip for now")
                                        ).forEach { (key, label) ->
                                            OnboardingChoiceCard(
                                                label = label,
                                                selected = fastingPref == key,
                                                onClick = { fastingPref = key }
                                            )
                                        }
                                    }

                                    15 -> {
                                        StepTitleBlock(
                                            title = if (isTr) "Günlük spor süresi ve dinlenme günlerin" else "Daily workout time & rest days",
                                            subtitle = if (isTr) "Program takviminde dinlenme günlerin D olarak işaretlenir." else "Rest days are marked on your program matrix.",
                                            icon = Icons.Filled.FitnessCenter
                                        )
                                        Text(
                                            text = if (isTr) "Günde ortalama $dailyWorkoutMinutes dakika" else "About $dailyWorkoutMinutes min / day",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = palette.accent
                                        )
                                        Slider(
                                            value = dailyWorkoutMinutes.toFloat(),
                                            onValueChange = { dailyWorkoutMinutes = ((it / 5f).roundToInt() * 5).coerceIn(10, 90) },
                                            valueRange = 10f..90f,
                                            colors = SliderDefaults.colors(
                                                thumbColor = palette.accent,
                                                activeTrackColor = palette.accent,
                                                inactiveTrackColor = palette.surfaceCard
                                            )
                                        )
                                        Text(
                                            text = if (isTr) "Dinlenme Günleri" else "Rest Days",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.textSecondary
                                        )
                                        val dayPairs = if (isTr) {
                                            listOf(1 to "Pzt", 2 to "Sal", 3 to "Çar", 4 to "Per", 5 to "Cum", 6 to "Cmt", 7 to "Paz")
                                        } else {
                                            listOf(1 to "Mon", 2 to "Tue", 3 to "Wed", 4 to "Thu", 5 to "Fri", 6 to "Sat", 7 to "Sun")
                                        }
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            dayPairs.forEach { (dow, label) ->
                                                val selected = restDays.contains(dow)
                                                OnboardingFilterChip(
                                                    label = label,
                                                    selected = selected,
                                                    onClick = {
                                                        restDays = if (selected) restDays - dow else restDays + dow
                                                    },
                                                    testTag = "onboarding_rest_day_$dow"
                                                )
                                            }
                                        }
                                    }

                                    16 -> {
                                        val optEmoji = { e: String -> if (showEmojis) "$e  " else "" }
                                        AnimatedFoodBanner(
                                            drawableRes = R.drawable.img_food_carbs_bread_1798476640627,
                                            label = if (isTr) "Karbonhidrat & Ekmek" else "Carbs & Bread"
                                        )
                                        StepTitleBlock(
                                            title = if (isTr) "Karbonhidrat ve ekmek tüketim sıklığın?" else "How often do you eat carbs & bread?",
                                            subtitle = if (isTr) "Günlük karbonhidrat dengeni esnek şekilde buna göre ayarlarız." else "Shapes your flexible daily carbohydrate balance.",
                                            icon = Icons.Filled.Speed
                                        )
                                        listOf(
                                            "high" to "${optEmoji("🍞")}${if (isTr) "Çok sık" else "Very often"}",
                                            "medium" to "${optEmoji("🌾")}${if (isTr) "Orta" else "Moderate"}",
                                            "low" to "${optEmoji("🥗")}${if (isTr) "Az" else "Low"}",
                                            "none" to "${optEmoji("✨")}${if (isTr) "Hiç tüketmem" else "Never"}"
                                        ).forEach { (key, label) ->
                                            OnboardingChoiceCard(
                                                label = label,
                                                selected = carbFrequency == key,
                                                onClick = { carbFrequency = key }
                                            )
                                        }
                                    }

                                    17 -> {
                                        val optEmoji = { e: String -> if (showEmojis) "$e  " else "" }
                                        AnimatedFoodBanner(
                                            drawableRes = R.drawable.img_food_protein_plate_1798476642771,
                                            label = if (isTr) "Protein Kaynakları" else "Protein Sources"
                                        )
                                        StepTitleBlock(
                                            title = if (isTr) "Protein tüketim sıklığın?" else "How often do you eat protein?",
                                            subtitle = if (isTr) "Kas koruma ve tokluk için protein hedefini kişiselleştiririz." else "Balances your daily protein target for satiety.",
                                            icon = Icons.Filled.FitnessCenter
                                        )
                                        listOf(
                                            "high" to "${optEmoji("🥚")}${if (isTr) "Çok sık" else "Very often"}",
                                            "medium" to "${optEmoji("🍗")}${if (isTr) "Orta" else "Moderate"}",
                                            "low" to "${optEmoji("🫘")}${if (isTr) "Az" else "Low"}",
                                            "none" to "${optEmoji("🌿")}${if (isTr) "Hiç tüketmem" else "Never"}"
                                        ).forEach { (key, label) ->
                                            OnboardingChoiceCard(
                                                label = label,
                                                selected = proteinFrequency == key,
                                                onClick = { proteinFrequency = key }
                                            )
                                        }
                                    }

                                    18 -> {
                                        val optEmoji = { e: String -> if (showEmojis) "$e  " else "" }
                                        AnimatedFoodBanner(
                                            drawableRes = R.drawable.img_food_healthy_fats_1798476639929,
                                            label = if (isTr) "Esnek Yağ Tercihi" else "Flexible Fat Preference"
                                        )
                                        StepTitleBlock(
                                            title = if (isTr) "Yağ ve yağlı yemek tercihin?" else "What is your fat preference?",
                                            subtitle = if (isTr) "Katı üst sınır koymayız; tercihin doğrultusunda esnek denge kurarız." else "No harsh upper cap; balanced flexibly to your taste.",
                                            icon = Icons.Filled.FavoriteBorder
                                        )
                                        listOf(
                                            "love" to "${optEmoji("🥑")}${if (isTr) "Yağlı yemek severim" else "I enjoy rich foods"}",
                                            "balanced" to "${optEmoji("🫒")}${if (isTr) "Dengeli" else "Balanced"}",
                                            "low" to "${optEmoji("🥒")}${if (isTr) "Az yağlı" else "Low fat"}",
                                            "dislike" to "${optEmoji("🍋")}${if (isTr) "Sevmem" else "Prefer very light"}"
                                        ).forEach { (key, label) ->
                                            OnboardingChoiceCard(
                                                label = label,
                                                selected = fatPreference == key,
                                                onClick = { fatPreference = key }
                                            )
                                        }
                                    }

                                    19 -> {
                                        val optEmoji = { e: String -> if (showEmojis) "$e  " else "" }
                                        AnimatedFoodBanner(
                                            drawableRes = R.drawable.food_satiety_burger_plate_1798470803624,
                                            label = if (isTr) "Porsiyon Farkındalığı" else "Portion Awareness"
                                        )
                                        StepTitleBlock(
                                            title = if (isTr) "Planlanandan fazla yeme sıklığın?" else "How often do you eat past your plan?",
                                            subtitle = if (isTr) "Yargısız şekilde daha sürdürülebilir öğün önerileri sunarız." else "Helps shape gentle, judgment-free meal coaching.",
                                            icon = Icons.Filled.Healing
                                        )
                                        listOf(
                                            "rarely" to "${optEmoji("😌")}${if (isTr) "Nadiren" else "Rarely"}",
                                            "sometimes" to "${optEmoji("🙂")}${if (isTr) "Bazen" else "Sometimes"}",
                                            "often" to "${optEmoji("🤔")}${if (isTr) "Sıklıkla" else "Often"}",
                                            "struggling" to "${optEmoji("💪")}${if (isTr) "Zorlanıyorum" else "Struggling"}",
                                        ).forEach { (key, label) ->
                                            OnboardingChoiceCard(
                                                label = label,
                                                selected = overeatingFrequency == key,
                                                onClick = { overeatingFrequency = key }
                                            )
                                        }
                                    }

                                    20 -> {
                                        val optEmoji = { e: String -> if (showEmojis) "$e  " else "" }
                                        AnimatedFoodBanner(
                                            drawableRes = R.drawable.food_satiety_balanced_bowl_1798470803533,
                                            label = if (isTr) "Günlük Öğün Düzeni" else "Daily Meal Pattern"
                                        )
                                        StepTitleBlock(
                                            title = if (isTr) "Günlük öğün düzenin nasıl?" else "What is your daily meal schedule?",
                                            subtitle = if (isTr) "Su takibi her zaman serbesttir; öğün yapını seç ve planını oluşturalım." else "Pick your rhythm and we will build your plan.",
                                            icon = Icons.Filled.Schedule
                                        )
                                        listOf(
                                            "two_meals" to "${optEmoji("🍽️")}${if (isTr) "2 öğün" else "2 meals"}",
                                            "three_meals" to "${optEmoji("⏰")}${if (isTr) "3 öğün (sabah, öğle, akşam)" else "3 meals (morning, lunch, dinner)"}",
                                            "flexible" to "${optEmoji("🧭")}${if (isTr) "Esnek / Kendi düzenim" else "Flexible / My own rhythm"}"
                                        ).forEach { (key, label) ->
                                            OnboardingChoiceCard(
                                                label = label,
                                                selected = mealPattern == key,
                                                onClick = { mealPattern = key }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Bottom CTA Button
                if (!isAnalyzing) {
                    Button(
                        onClick = {
                            if (showSummaryReady) {
                                onSaveApiKey(apiKeyDraft.trim())
                                onComplete(previewProfile)
                            } else if (step == 1 && name.trim().isEmpty()) {
                                onToast(
                                    if (isTr) "Devam etmek için lütfen adını gir."
                                    else "Please enter your name to continue."
                                )
                            } else if (step < TOTAL_ONBOARDING_STEPS) {
                                step += 1
                            } else {
                                isAnalyzing = true
                            }
                        },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = if (palette.isDark) Color(0xFF0A1410) else Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag(if (showSummaryReady) "onboarding_finish_btn" else "onboarding_next_btn")
                    ) {
                        Text(
                            text = when {
                                showSummaryReady -> if (isTr) "Kaydet ve Başla" else "Save and Start"
                                step == TOTAL_ONBOARDING_STEPS -> if (isTr) "Programımı Oluştur" else "Build My Program"
                                else -> if (isTr) "Devam Et" else "Continue"
                            },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = if (showSummaryReady) Icons.Filled.Check else Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StepTitleBlock(
    title: String,
    subtitle: String,
    icon: ImageVector? = null
) {
    val palette = LocalFKaloriPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.accentContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = palette.accent, modifier = Modifier.size(22.dp))
            }
        }
        Text(
            text = title,
            fontSize = 21.sp,
            fontWeight = FontWeight.ExtraBold,
            lineHeight = 26.sp,
            color = palette.ink
        )
        Text(
            text = subtitle,
            fontSize = 12.5.sp,
            lineHeight = 18.sp,
            color = palette.textSecondary
        )
    }
}

@Composable
private fun OnboardingChoiceCard(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String? = null
) {
    val palette = LocalFKaloriPalette.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) palette.accentContainer else palette.surfaceCard,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) palette.accent else palette.border),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .let { if (testTag != null) it.testTag(testTag) else it }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                color = palette.ink,
                modifier = Modifier.weight(1f)
            )
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(palette.accent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}

@Composable
private fun OnboardingCompactChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFKaloriPalette.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) palette.accent else palette.surfaceCard,
        border = BorderStroke(1.dp, if (selected) palette.accent else palette.border),
        modifier = modifier.height(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) (if (palette.isDark) Color(0xFF0A1410) else Color.White) else palette.ink
            )
        }
    }
}

@Composable
private fun OnboardingFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String? = null
) {
    val palette = LocalFKaloriPalette.current
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) palette.accent else palette.surfaceCard,
        border = BorderStroke(1.dp, if (selected) palette.accent else palette.border),
        modifier = Modifier
            .height(48.dp)
            .let { if (testTag != null) it.testTag(testTag) else it }
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) (if (palette.isDark) Color(0xFF0A1410) else Color.White) else palette.ink
            )
        }
    }
}

@Composable
private fun SummaryMetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalFKaloriPalette.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.surfaceCard,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, fontSize = 10.5.sp, color = palette.textSecondary, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(2.dp))
            Text(text = value, fontSize = 14.sp, color = palette.accent, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun AnimatedFoodBanner(
    drawableRes: Int,
    label: String
) {
    val palette = LocalFKaloriPalette.current
    val inf = rememberInfiniteTransition(label = "food_banner_motion")
    val zoom by inf.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.055f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "food_zoom"
    )
    val driftX by inf.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "food_drift"
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(132.dp)
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, palette.accent.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = label,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = zoom
                    scaleY = zoom
                    translationX = driftX
                }
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Transparent,
                            Color(0xFF0C1510).copy(alpha = 0.56f)
                        )
                    )
                )
        )
        Surface(
            shape = CircleShape,
            color = palette.accent.copy(alpha = 0.92f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp)
        ) {
            Text(
                text = label,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}
