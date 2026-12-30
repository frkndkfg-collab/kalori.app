package com.example.ui.screens

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.ExercisePoseType
import com.example.model.GenderOption
import com.example.model.HomeExercise
import com.example.model.HomeExerciseLibrary
import com.example.model.UserProfile
import com.example.ui.components.NativeRigged3DMannequinCanvas
import com.example.ui.theme.LocalFKaloriPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.util.Locale

private enum class PlayerPhase {
    CONFIG,
    ACTIVE,
    PAUSED,
    REST,
    SUMMARY
}

/**
 * Full-screen scrollable Real Three.js Rigged 3D Athletic Mannequin Exercise Player.
 * - ZERO static photo zoom/pan: drives a true hierarchical bone/joint rig via WebGL Three.js
 *   (with an offline real-time 3D software-projected bone fallback if WebGL is unavailable).
 * - Strictly preserves user-entered sets & minutes (3 sets always stays 3 sets).
 * - Dedicated per-exercise visual reference slot keyed strictly by exercise ID (no bleed).
 * - Early stop ("Sporu Bitir") logs ONLY exact elapsed active movement calories.
 */
@Composable
fun ExercisePlayerOverlay(
    exercise: HomeExercise,
    nextExercise: HomeExercise?,
    profile: UserProfile,
    language: AppLanguage,
    referenceImageUri: String? = null,
    onSetReferenceImage: (String?) -> Unit = {},
    onFinishWorkout: (name: String, setsDone: Int, activeSeconds: Int, burnedKcal: Int) -> Unit,
    onDismiss: () -> Unit,
    onToast: (String) -> Unit
) {
    val palette = LocalFKaloriPalette.current
    val isTr = language == AppLanguage.TR

    var phase by remember(exercise.id) { mutableStateOf(PlayerPhase.CONFIG) }
    var setsInput by remember(exercise.id) { mutableStateOf(exercise.suggestedSets.coerceIn(1, 20).toString()) }
    var minutesInput by remember(exercise.id) { mutableStateOf(exercise.suggestedMinutes.coerceIn(1, 60).toString()) }

    val configuredSets = (setsInput.toIntOrNull() ?: exercise.suggestedSets).coerceIn(1, 20)
    val configuredMinutes = (minutesInput.toIntOrNull() ?: exercise.suggestedMinutes).coerceIn(1, 60)
    val totalTargetSeconds = configuredMinutes * 60
    val secondsPerSet = (totalTargetSeconds / configuredSets).coerceAtLeast(10)

    var targetSetsLocked by remember(exercise.id) { mutableIntStateOf(configuredSets) }
    var secondsPerSetLocked by remember(exercise.id) { mutableIntStateOf(secondsPerSet) }

    var currentSet by remember(exercise.id) { mutableIntStateOf(1) }
    var completedSets by remember(exercise.id) { mutableIntStateOf(0) }
    var setSecondsLeft by remember(exercise.id) { mutableIntStateOf(secondsPerSet) }
    var restSecondsLeft by remember(exercise.id) { mutableIntStateOf(exercise.defaultRestSeconds) }
    var totalActiveSeconds by remember(exercise.id) { mutableIntStateOf(0) }
    var showEarlyStopDialog by remember(exercise.id) { mutableStateOf(false) }

    val estimatedTotalKcal = remember(exercise, totalTargetSeconds, profile) {
        HomeExerciseLibrary.calculateBurnForElapsed(
            exercise = exercise,
            activeSeconds = totalTargetSeconds,
            profile = profile
        )
    }
    val liveBurnedKcal = remember(exercise, totalActiveSeconds, profile) {
        HomeExerciseLibrary.calculateBurnForElapsed(
            exercise = exercise,
            activeSeconds = totalActiveSeconds,
            profile = profile
        )
    }

    LaunchedEffect(phase, setSecondsLeft, restSecondsLeft, currentSet, targetSetsLocked) {
        when (phase) {
            PlayerPhase.ACTIVE -> {
                if (setSecondsLeft > 0) {
                    delay(1000L)
                    setSecondsLeft -= 1
                    totalActiveSeconds += 1
                } else {
                    val finishedNow = completedSets + 1
                    completedSets = finishedNow
                    if (finishedNow >= targetSetsLocked) {
                        phase = PlayerPhase.SUMMARY
                    } else {
                        restSecondsLeft = exercise.defaultRestSeconds
                        phase = PlayerPhase.REST
                    }
                }
            }
            PlayerPhase.REST -> {
                if (restSecondsLeft > 0) {
                    delay(1000L)
                    restSecondsLeft -= 1
                } else {
                    currentSet += 1
                    setSecondsLeft = secondsPerSetLocked
                    phase = PlayerPhase.ACTIVE
                }
            }
            else -> Unit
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
        unfocusedContainerColor = palette.surfaceCard
    )

    val phaseText = when (phase) {
        PlayerPhase.CONFIG -> if (isTr) "Hazır" else "Ready"
        PlayerPhase.ACTIVE -> if (isTr) "Aktif  •  Set $currentSet / $targetSetsLocked" else "Active  •  Set $currentSet / $targetSetsLocked"
        PlayerPhase.PAUSED -> if (isTr) "Duraklatıldı" else "Paused"
        PlayerPhase.REST -> if (isTr) "Mola Zamanı" else "Rest Time"
        PlayerPhase.SUMMARY -> if (isTr) "Tamamlandı" else "Finished"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .testTag("exercise_player_overlay")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = exercise.displayName(language),
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.ink
                    )
                    Text(
                        text = "${exercise.muscleGroup(language)}  •  $phaseText",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.accent
                    )
                }
                IconButton(
                    onClick = {
                        if (totalActiveSeconds > 0 && phase != PlayerPhase.SUMMARY) {
                            showEarlyStopDialog = true
                        } else {
                            onDismiss()
                        }
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(palette.surfaceCard)
                        .testTag("player_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = if (isTr) "Kapat" else "Close",
                        tint = palette.ink
                    )
                }
            }

            // Real hierarchical Three.js rigged 3D athletic mannequin stage (ZERO photo zooming!)
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(292.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    ThreeJsRiggedMannequinView(
                        poseType = exercise.poseType,
                        exerciseId = exercise.id,
                        gender = profile.gender,
                        isDarkTheme = palette.isDark,
                        isAnimating = phase == PlayerPhase.ACTIVE || phase == PlayerPhase.CONFIG,
                        isResting = phase == PlayerPhase.REST,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("threejs_rigged_mannequin_stage")
                    )

                    // Subtle top-left gender/modesty badge & live burn pill
                    Surface(
                        shape = CircleShape,
                        color = palette.background.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = if (isTr) {
                                when (profile.gender) {
                                    GenderOption.FEMALE -> "Kapalı Spor Modeli • Kadın"
                                    GenderOption.MALE -> "Kapalı Spor Modeli • Erkek"
                                    GenderOption.UNSPECIFIED -> "Kapalı Nötr Spor Modeli"
                                }
                            } else {
                                when (profile.gender) {
                                    GenderOption.FEMALE -> "Modest Athletic • Female"
                                    GenderOption.MALE -> "Modest Athletic • Male"
                                    GenderOption.UNSPECIFIED -> "Modest Neutral Figure"
                                }
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = palette.accentContainer.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = if (phase == PlayerPhase.CONFIG) "~$estimatedTotalKcal kcal" else "$liveBurnedKcal kcal",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.accent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    if (phase == PlayerPhase.REST) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(palette.background.copy(alpha = 0.72f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Filled.SelfImprovement, contentDescription = null, tint = palette.accent, modifier = Modifier.size(34.dp))
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = formatSeconds(restSecondsLeft),
                                    fontSize = 44.sp,
                                    fontWeight = FontWeight.Black,
                                    color = palette.ink
                                )
                                Text(
                                    text = if (isTr) "Nefes al, sonraki set hazırlanıyor" else "Breathe and get ready for next set",
                                    fontSize = 12.sp,
                                    color = palette.textSecondary
                                )
                            }
                        }
                    }
                }
            }

            // Form coaching tip
            if (exercise.tip(language).isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.accentContainer,
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = exercise.tip(language),
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.ink,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }

            // Dedicated per-exercise reference image slot (strictly scoped by exercise.id)
            ExerciseReferenceSlotCard(
                exercise = exercise,
                referenceImageUri = referenceImageUri,
                isTr = isTr,
                onSetReferenceImage = onSetReferenceImage
            )

            when (phase) {
                PlayerPhase.CONFIG -> {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = if (isTr) "Kendi Set ve Süreni Ayarla" else "Set Your Own Sets & Duration",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.ink
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = setsInput,
                                    onValueChange = { setsInput = it.filter(Char::isDigit).take(2) },
                                    label = { Text(if (isTr) "Set Sayısı" else "Sets") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    colors = fieldColors,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("player_sets_input")
                                )
                                OutlinedTextField(
                                    value = minutesInput,
                                    onValueChange = { minutesInput = it.filter(Char::isDigit).take(2) },
                                    label = { Text(if (isTr) "Toplam Dk" else "Total Min") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    colors = fieldColors,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("player_minutes_input")
                                )
                            }
                            Text(
                                text = if (isTr) {
                                    "Plan: $configuredSets set  •  Set başına ${formatSeconds(secondsPerSet)}  •  Mola: ${exercise.defaultRestSeconds} sn"
                                } else {
                                    "Plan: $configuredSets sets  •  ${formatSeconds(secondsPerSet)}/set  •  Rest: ${exercise.defaultRestSeconds}s"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textSecondary
                            )
                            Text(
                                text = if (isTr) {
                                    "Tahmini yakım: ~$estimatedTotalKcal kcal (yalnızca yaptığın süre kadar kaydedilir)"
                                } else {
                                    "Estimated burn: ~$estimatedTotalKcal kcal (only active elapsed time is logged)"
                                },
                                fontSize = 11.sp,
                                color = palette.accent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Button(
                        onClick = {
                            val lockedSets = (setsInput.toIntOrNull() ?: exercise.suggestedSets).coerceIn(1, 20)
                            val lockedMins = (minutesInput.toIntOrNull() ?: exercise.suggestedMinutes).coerceIn(1, 60)
                            val lockedPerSet = ((lockedMins * 60) / lockedSets).coerceAtLeast(10)
                            targetSetsLocked = lockedSets
                            secondsPerSetLocked = lockedPerSet
                            currentSet = 1
                            completedSets = 0
                            setSecondsLeft = lockedPerSet
                            totalActiveSeconds = 0
                            phase = PlayerPhase.ACTIVE
                        },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = if (palette.isDark) Color(0xFF0A1410) else Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("player_start_btn")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isTr) "Başlat" else "Start",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                PlayerPhase.ACTIVE, PlayerPhase.PAUSED -> {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = formatSeconds(setSecondsLeft),
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Black,
                                color = palette.ink,
                                modifier = Modifier.testTag("player_timer_text")
                            )
                            Text(
                                text = if (isTr) {
                                    "Set $currentSet / $targetSetsLocked  •  Aktif süre: ${formatSeconds(totalActiveSeconds)}"
                                } else {
                                    "Set $currentSet / $targetSetsLocked  •  Active: ${formatSeconds(totalActiveSeconds)}"
                                },
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.accent
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                phase = if (phase == PlayerPhase.ACTIVE) PlayerPhase.PAUSED else PlayerPhase.ACTIVE
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accent,
                                contentColor = if (palette.isDark) Color(0xFF0A1410) else Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("player_pause_resume_btn")
                        ) {
                            Icon(
                                imageVector = if (phase == PlayerPhase.ACTIVE) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (phase == PlayerPhase.ACTIVE) (if (isTr) "Duraklat" else "Pause") else (if (isTr) "Devam" else "Resume"),
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                restSecondsLeft = exercise.defaultRestSeconds
                                phase = PlayerPhase.REST
                            },
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, palette.accent),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("player_rest_btn")
                        ) {
                            Text(
                                text = if (isTr) "Mola (${exercise.defaultRestSeconds}sn)" else "Rest (${exercise.defaultRestSeconds}s)",
                                fontWeight = FontWeight.Bold,
                                color = palette.accent
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { showEarlyStopDialog = true },
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("player_finish_early_btn")
                    ) {
                        Icon(Icons.Filled.Stop, contentDescription = null, tint = palette.ink, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isTr) "Sporu Durdur ve Bitir" else "Stop & Finish Workout",
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.ink
                        )
                    }
                }

                PlayerPhase.REST -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                restSecondsLeft += exercise.restExtendSeconds
                                onToast(
                                    if (isTr) "Molaya ${exercise.restExtendSeconds} saniye eklendi."
                                    else "Added ${exercise.restExtendSeconds}s to rest."
                                )
                            },
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, palette.accent),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("player_extend_rest_btn")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, tint = palette.accent, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "+${exercise.restExtendSeconds} ${if (isTr) "sn" else "s"}",
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.accent
                            )
                        }
                        Button(
                            onClick = {
                                if (currentSet < targetSetsLocked) {
                                    currentSet += 1
                                }
                                setSecondsLeft = secondsPerSetLocked
                                phase = PlayerPhase.ACTIVE
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accent,
                                contentColor = if (palette.isDark) Color(0xFF0A1410) else Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("player_skip_rest_btn")
                        ) {
                            Text(if (isTr) "Sete Geç" else "Start Set", fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    OutlinedButton(
                        onClick = { showEarlyStopDialog = true },
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text(
                            text = if (isTr) "Sporu Bitir" else "Finish Workout",
                            fontWeight = FontWeight.Bold,
                            color = palette.ink
                        )
                    }
                }

                PlayerPhase.SUMMARY -> {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = palette.accentContainer,
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(palette.accent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                            }
                            Text(
                                text = if (isTr) "Harika iş çıkardın!" else "Great session!",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.ink
                            )
                            Text(
                                text = if (isTr) {
                                    "Tamamlanan: ${completedSets.coerceAtLeast(1)} / $targetSetsLocked set  •  Süre: ${formatSeconds(totalActiveSeconds)}\nYakılan: $liveBurnedKcal kcal"
                                } else {
                                    "Completed: ${completedSets.coerceAtLeast(1)} / $targetSetsLocked sets  •  Time: ${formatSeconds(totalActiveSeconds)}\nBurned: $liveBurnedKcal kcal"
                                },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Button(
                        onClick = {
                            onFinishWorkout(
                                exercise.displayName(language),
                                completedSets.coerceAtLeast(1),
                                totalActiveSeconds.coerceAtLeast(10),
                                liveBurnedKcal.coerceAtLeast(1)
                            )
                        },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = if (palette.isDark) Color(0xFF0A1410) else Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("player_save_finish_btn")
                    ) {
                        Text(
                            text = if (isTr) "Kaydet ve Kapat" else "Save and Close",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    if (nextExercise != null) {
                        Text(
                            text = if (isTr) "Sıradaki öneri: ${nextExercise.displayName(language)}" else "Next up: ${nextExercise.displayName(language)}",
                            fontSize = 11.5.sp,
                            color = palette.textSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(Modifier.height(28.dp))
        }
    }

    if (showEarlyStopDialog) {
        AlertDialog(
            onDismissRequest = { showEarlyStopDialog = false },
            containerColor = palette.surface,
            title = {
                Text(
                    text = if (isTr) "Sporu bitirmek istiyor musun?" else "Finish workout now?",
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.ink
                )
            },
            text = {
                Text(
                    text = if (isTr) {
                        if (totalActiveSeconds > 0) {
                            "Yalnızca yaptığın ${formatSeconds(totalActiveSeconds)} aktif süreye karşılık gelen $liveBurnedKcal kcal yakılanlara eklenecek."
                        } else {
                            "Henüz aktif süre kaydedilmedi. Çıkarsan kalori eklenmez."
                        }
                    } else {
                        if (totalActiveSeconds > 0) {
                            "Only $liveBurnedKcal kcal from your ${formatSeconds(totalActiveSeconds)} active time will be logged."
                        } else {
                            "No active time recorded yet. Closing will not log calories."
                        }
                    },
                    color = palette.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showEarlyStopDialog = false
                        if (totalActiveSeconds > 0) {
                            onFinishWorkout(
                                exercise.displayName(language),
                                completedSets.coerceAtLeast(1),
                                totalActiveSeconds,
                                liveBurnedKcal.coerceAtLeast(1)
                            )
                        } else {
                            onDismiss()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = if (palette.isDark) Color(0xFF0A1410) else Color.White
                    ),
                    modifier = Modifier.testTag("player_early_stop_confirm_btn")
                ) {
                    Text(
                        text = if (isTr) "Evet, Kaydet ve Bitir" else "Save & Finish",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showEarlyStopDialog = false }) {
                    Text(if (isTr) "Devam Et" else "Keep Going", color = palette.textSecondary)
                }
            }
        )
    }
}

private fun formatSeconds(sec: Int): String {
    val safe = sec.coerceAtLeast(0)
    val m = safe / 60
    val s = safe % 60
    return String.format(Locale.US, "%02d:%02d", m, s)
}

/**
 * Crash-proof native Compose stylized 360-degree orbitable 3D athletic mannequin host.
 */
@Composable
private fun ThreeJsRiggedMannequinView(
    poseType: ExercisePoseType,
    exerciseId: String,
    gender: GenderOption,
    isDarkTheme: Boolean,
    isAnimating: Boolean,
    isResting: Boolean,
    modifier: Modifier = Modifier
) {
    NativeRigged3DMannequinCanvas(
        poseType = poseType,
        exerciseId = exerciseId,
        gender = gender,
        isDarkTheme = isDarkTheme,
        isAnimating = isAnimating,
        isResting = isResting,
        modifier = modifier
    )
}

/**
 * Per-exercise visual reference slot strictly bound to [HomeExercise.id] and
 * [HomeExercise.referenceImageKey] so unrelated sport images never appear.
 * Uses zero-permission Android Photo Picker (PickVisualMedia).
 */
@Composable
private fun ExerciseReferenceSlotCard(
    exercise: HomeExercise,
    referenceImageUri: String?,
    isTr: Boolean,
    onSetReferenceImage: (String?) -> Unit
) {
    val palette = LocalFKaloriPalette.current
    val context = LocalContext.current
    var decodedBitmap by remember(referenceImageUri) { mutableStateOf<android.graphics.Bitmap?>(null) }

    LaunchedEffect(referenceImageUri) {
        decodedBitmap = if (referenceImageUri.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    val uri = Uri.parse(referenceImageUri)
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream)
                    }
                }.getOrNull()
            }
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            onSetReferenceImage(uri.toString())
        }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceCard,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("exercise_ref_slot_${exercise.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val bmp = decodedBitmap
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = exercise.displayName(if (isTr) AppLanguage.TR else AppLanguage.EN),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, palette.border, RoundedCornerShape(10.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.accentContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.SelfImprovement,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isTr) "Özel Medya / Referans Slotu" else "Custom Media Slot",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.ink
                )
                Text(
                    text = if (bmp != null) {
                        "${exercise.customMediaSlot} • ${if (isTr) "Bağlı" else "Attached"}"
                    } else {
                        "${exercise.customMediaSlot} • ${if (isTr) "Video/görsel için hazır" else "Ready for media"}"
                    },
                    fontSize = 10.5.sp,
                    color = palette.textSecondary
                )
            }

            if (referenceImageUri != null) {
                TextButton(
                    onClick = { onSetReferenceImage(null) },
                    modifier = Modifier.testTag("ref_slot_clear_btn")
                ) {
                    Text(
                        text = if (isTr) "Sil" else "Clear",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textSecondary
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    photoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.5f)),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("ref_slot_pick_btn")
            ) {
                Text(
                    text = if (referenceImageUri == null) (if (isTr) "Görsel Ekle" else "Add") else (if (isTr) "Değiştir" else "Change"),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.accent
                )
            }
        }
    }
}

