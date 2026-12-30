package com.example.ui.screens

import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GeminiApiService
import com.example.data.PantryIngredientEntity
import com.example.model.AppLanguage
import com.example.model.PantryRecipeUiState
import com.example.ui.components.ApiErrorCard
import com.example.ui.components.FCard
import com.example.ui.components.FCardWhite
import com.example.ui.components.FShadowButton
import com.example.ui.components.FTextField
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.FBlack
import com.example.ui.theme.FGrayDivider
import com.example.ui.theme.FGrayMuted
import com.example.ui.theme.FGrayText
import com.example.ui.theme.FNoticeBg
import com.example.ui.theme.FNoticeBorder
import com.example.ui.theme.FNoticeText
import com.example.ui.theme.FSurfaceCard
import com.example.ui.theme.FSurfaceWhite
import com.example.ui.theme.FWarningBg
import com.example.ui.theme.FWarningBorder
import com.example.ui.theme.FWarningText
import com.example.ui.theme.FurkanBlue
import com.example.ui.theme.FurkanBlueDark
import com.example.ui.theme.FurkanBlueLight
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PantryInventorySection(
    ingredients: List<PantryIngredientEntity>,
    recipeState: PantryRecipeUiState,
    language: AppLanguage,
    strings: AppStrings,
    onAddIngredients: (String) -> Boolean,
    onDeleteIngredient: (Long) -> Unit,
    onFindRecipe: () -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    var inputText by remember { mutableStateOf("") }

    var ttsReady by remember { mutableStateOf(false) }
    var isSpeaking by remember { mutableStateOf(false) }
    val tts = remember(context) {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { status ->
            mainHandler.post {
                if (status == TextToSpeech.SUCCESS) {
                    val targetLocale = if (language == AppLanguage.TR) Locale("tr", "TR") else Locale.US
                    instance?.language = targetLocale
                    ttsReady = true
                }
            }
        }
        instance.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                mainHandler.post { isSpeaking = true }
            }

            override fun onDone(utteranceId: String?) {
                mainHandler.post { isSpeaking = false }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                mainHandler.post { isSpeaking = false }
            }
        })
        instance
    }

    LaunchedEffect(language, ttsReady) {
        if (ttsReady) {
            val targetLocale = if (language == AppLanguage.TR) Locale("tr", "TR") else Locale.US
            tts.language = targetLocale
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    fun submitIngredient() {
        if (onAddIngredients(inputText)) {
            inputText = ""
        }
    }

    FCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(FurkanBlue)
                    .border(2.dp, FBlack, RoundedCornerShape(9.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Kitchen,
                    contentDescription = null,
                    tint = FSurfaceWhite,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.pantryTitle,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = strings.pantryDesc,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = FGrayText
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = strings.pantryInputPlaceholder,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submitIngredient() }),
                testTag = "pantry_ingredient_input",
                modifier = Modifier.weight(1f)
            )
            FShadowButton(
                onClick = { submitIngredient() },
                backgroundColor = FurkanBlue,
                pressedColor = FurkanBlueDark,
                shadowOffset = 2.dp,
                testTag = "pantry_add_btn",
                modifier = Modifier.width(88.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = strings.pantryAddBtn,
                    tint = FSurfaceWhite,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(3.dp))
                Text(
                    text = strings.pantryAddBtn,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = FSurfaceWhite,
                    maxLines = 1
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        if (ingredients.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(FSurfaceWhite)
                    .border(2.dp, FGrayDivider, RoundedCornerShape(12.dp))
                    .padding(horizontal = 16.dp, vertical = 22.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = strings.pantryEmpty,
                    style = MaterialTheme.typography.bodySmall,
                    color = FGrayText,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ingredients.forEach { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = FSurfaceWhite,
                        border = BorderStroke(2.dp, FBlack),
                        modifier = Modifier.testTag("pantry_chip_${item.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(start = 12.dp, end = 2.dp)
                        ) {
                            Text(
                                text = item.name,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = FBlack
                            )
                            IconButton(
                                onClick = { onDeleteIngredient(item.id) },
                                modifier = Modifier.testTag("pantry_delete_${item.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Delete ${item.name}",
                                    tint = FWarningBorder,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        val isLoading = recipeState is PantryRecipeUiState.Loading
        FShadowButton(
            onClick = {
                if (isSpeaking) {
                    tts.stop()
                    isSpeaking = false
                }
                onFindRecipe()
            },
            enabled = !isLoading,
            backgroundColor = FurkanBlue,
            pressedColor = FurkanBlueDark,
            shadowOffset = 3.dp,
            testTag = "pantry_find_recipe_btn",
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = FSurfaceWhite,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = strings.pantryFindingRecipe,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = FSurfaceWhite
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = FSurfaceWhite,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = strings.pantryFindRecipeBtn,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = FSurfaceWhite
                )
            }
        }
    }

    AnimatedVisibility(visible = recipeState !is PantryRecipeUiState.Idle && recipeState !is PantryRecipeUiState.Loading) {
        when (recipeState) {
            is PantryRecipeUiState.Error -> {
                ApiErrorCard(
                    message = recipeState.message,
                    testTag = "pantry_recipe_error_card"
                )
            }

            is PantryRecipeUiState.Success -> {
                val res = recipeState.result
                val speakableText = GeminiApiService.cleanForTts(
                    buildString {
                        if (res.canMakeRecipe) {
                            append(res.recipeTitle)
                            append(". ")
                            append(res.recipeContent)
                        } else {
                            append(res.recipeContent.ifBlank { strings.pantryImpossibleFallback })
                            if (res.optionalExtras.isNotBlank()) {
                                append(" ")
                                append(strings.pantryOptionalExtrasTitle)
                                append(": ")
                                append(res.optionalExtras)
                            }
                        }
                    }
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (res.canMakeRecipe) {
                        FCardWhite(modifier = Modifier.testTag("pantry_recipe_result_card")) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = FurkanBlueLight,
                                    border = BorderStroke(1.5.dp, FurkanBlue)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.RestaurantMenu,
                                            contentDescription = null,
                                            tint = FurkanBlue,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = strings.pantryRecipeResultTag,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = FurkanBlue
                                        )
                                    }
                                }
                                PantryTtsButton(
                                    isSpeaking = isSpeaking,
                                    strings = strings,
                                    onClick = {
                                        if (isSpeaking) {
                                            tts.stop()
                                            isSpeaking = false
                                        } else if (ttsReady) {
                                            tts.speak(
                                                speakableText,
                                                TextToSpeech.QUEUE_FLUSH,
                                                null,
                                                "pantry_recipe_tts"
                                            )
                                        } else {
                                            onToast(strings.ttsUnavailable)
                                        }
                                    }
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = res.recipeTitle,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = FBlack
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = res.recipeContent,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                fontWeight = FontWeight.Medium,
                                color = FBlack
                            )
                        }
                    } else {
                        // Explicit "not possible" box
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(FWarningBg)
                                .border(2.dp, FWarningBorder, RoundedCornerShape(16.dp))
                                .padding(14.dp)
                                .testTag("pantry_impossible_card")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(FSurfaceWhite)
                                            .border(2.dp, FBlack, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "!",
                                            color = FBlack,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                    Text(
                                        text = res.recipeContent.ifBlank { strings.pantryImpossibleFallback },
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = FWarningText,
                                        lineHeight = 18.sp
                                    )
                                }
                                PantryTtsButton(
                                    isSpeaking = isSpeaking,
                                    strings = strings,
                                    onClick = {
                                        if (isSpeaking) {
                                            tts.stop()
                                            isSpeaking = false
                                        } else if (ttsReady) {
                                            tts.speak(
                                                speakableText,
                                                TextToSpeech.QUEUE_FLUSH,
                                                null,
                                                "pantry_impossible_tts"
                                            )
                                        } else {
                                            onToast(strings.ttsUnavailable)
                                        }
                                    }
                                )
                            }
                        }

                        // Separate note box for 1-2 optional staple ingredients
                        if (res.optionalExtras.isNotBlank()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(FNoticeBg)
                                    .border(2.dp, FNoticeBorder, RoundedCornerShape(16.dp))
                                    .padding(14.dp)
                                    .testTag("pantry_optional_extras_card")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Lightbulb,
                                        contentDescription = null,
                                        tint = FNoticeBorder,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = strings.pantryOptionalExtrasTitle,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = FNoticeText
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = res.optionalExtras,
                                    fontSize = 12.5.sp,
                                    lineHeight = 18.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = FBlack
                                )
                            }
                        }
                    }
                }
            }

            else -> Unit
        }
    }
}

@Composable
private fun PantryTtsButton(
    isSpeaking: Boolean,
    strings: AppStrings,
    onClick: () -> Unit
) {
    val label = if (isSpeaking) strings.ttsStopLabel else strings.ttsSpeakLabel
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("pantry_tts_button")
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(if (isSpeaking) FurkanBlue else FSurfaceCard)
                .border(1.5.dp, FBlack, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = label,
                tint = if (isSpeaking) FSurfaceWhite else FBlack,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
