package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.GeminiApiService
import com.example.model.AnalysisUiState
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.model.NutritionAnalysis
import com.example.ui.components.AnalysisResultCard
import com.example.ui.components.ApiErrorCard
import com.example.ui.components.FTextField
import com.example.ui.components.MandatoryWarningBox
import com.example.ui.components.MediaCaptureHelper
import com.example.ui.components.ScanImagePreview
import com.example.ui.components.VCard
import com.example.ui.i18n.AppStrings
import androidx.compose.ui.graphics.Brush
import com.example.ui.components.VGradientCard
import com.example.ui.theme.CornflowerBlue
import com.example.ui.theme.CornflowerLight
import com.example.ui.theme.FCardBorder
import com.example.ui.theme.FGrayText
import com.example.ui.theme.FInkDark
import com.example.ui.theme.FSurfaceWhite
import com.example.ui.theme.WaterAzure
import com.example.ui.theme.WaterAzureDeep
import com.example.ui.theme.WaterLight
import java.util.Locale

/**
 * Food nutrition label scanner screen ONLY.
 * Unrelated object/barcode scanner mode has been removed as requested.
 */
@Composable
fun LabelScannerScreen(
    imageUri: Uri?,
    gramInput: String,
    uiState: AnalysisUiState,
    settings: AppSettings,
    strings: AppStrings,
    onImageSelected: (Uri?) -> Unit,
    onGramChange: (String) -> Unit,
    onAnalyze: () -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    var ttsReady by remember { mutableStateOf(false) }
    var speaking by remember { mutableStateOf(false) }
    val tts = remember(context) {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { status ->
            mainHandler.post {
                if (status == TextToSpeech.SUCCESS) {
                    instance?.language = if (settings.language == AppLanguage.TR) Locale("tr", "TR") else Locale.US
                    ttsReady = true
                }
            }
        }
        instance.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                mainHandler.post { speaking = true }
            }

            override fun onDone(utteranceId: String?) {
                mainHandler.post { speaking = false }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                mainHandler.post { speaking = false }
            }
        })
        instance
    }

    LaunchedEffect(settings.language, ttsReady) {
        if (ttsReady) {
            tts.language = if (settings.language == AppLanguage.TR) Locale("tr", "TR") else Locale.US
        }
    }

    DisposableEffect(tts) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    fun toggleSpeak(analysis: NutritionAnalysis) {
        if (!ttsReady) {
            onToast(strings.ttsUnavailable)
            return
        }
        if (speaking) {
            tts.stop()
            speaking = false
            return
        }
        tts.stop()
        tts.language = if (settings.language == AppLanguage.TR) Locale("tr", "TR") else Locale.US
        val cleanSpeech = buildCleanLabelSpeech(analysis, strings)
        val result = tts.speak(cleanSpeech, TextToSpeech.QUEUE_FLUSH, null, "label_result")
        if (result == TextToSpeech.ERROR) {
            speaking = false
            onToast(strings.ttsUnavailable)
        } else {
            speaking = true
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onImageSelected(uri)
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) onImageSelected(uri)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = MediaCaptureHelper.createTempPhotoUri(context)
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            onToast(strings.cameraPermissionDenied)
        }
    }

    fun launchCamera() {
        if (!settings.cameraEnabled) {
            onToast(strings.cameraDisabledInSettings)
            return
        }
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) {
            val uri = MediaCaptureHelper.createTempPhotoUri(context)
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 132.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        VGradientCard(
            brush = Brush.verticalGradient(listOf(Color(0xFFEDF6F0), FSurfaceWhite)),
            borderColor = CornflowerBlue.copy(alpha = 0.25f),
            cornerRadius = 24.dp,
            padding = 18.dp
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(WaterLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.QrCodeScanner,
                        contentDescription = null,
                        tint = WaterAzureDeep,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Text(
                    text = strings.labelTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = FInkDark
                )
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = strings.labelDesc,
                style = MaterialTheme.typography.bodySmall,
                color = FGrayText
            )

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { launchCamera() },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, CornflowerBlue.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("label_camera_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.CameraAlt,
                        contentDescription = null,
                        tint = CornflowerBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = strings.btnCamera,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CornflowerBlue,
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = {
                        galleryLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, FCardBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("label_gallery_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.PhotoLibrary,
                        contentDescription = null,
                        tint = WaterAzureDeep,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = strings.btnGallery,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = FInkDark,
                        maxLines = 1
                    )
                }
            }

            if (imageUri != null) {
                Spacer(Modifier.height(12.dp))
                ScanImagePreview(
                    uri = imageUri,
                    clearContentDescription = strings.btnClearImage,
                    onClear = { onImageSelected(null) },
                    clearTestTag = "label_clear_image_btn"
                )
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = strings.gramLabel,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = FInkDark
            )
            Spacer(Modifier.height(6.dp))
            FTextField(
                value = gramInput,
                onValueChange = onGramChange,
                placeholder = strings.gramHintLabel,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                testTag = "label_gram_input",
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = strings.gramHelper,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = FGrayText
            )

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = onAnalyze,
                enabled = uiState !is AnalysisUiState.Loading,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CornflowerBlue,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("label_analyze_btn")
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = strings.btnAnalyzeLabel,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        when (uiState) {
            is AnalysisUiState.Loading -> {
                VCard {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(color = WaterAzure, strokeWidth = 3.dp)
                        Text(
                            text = strings.labelLoadingTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = FInkDark
                        )
                        Text(
                            text = strings.labelLoadingDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = FGrayText
                        )
                    }
                }
            }
            is AnalysisUiState.Success -> {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AnalysisResultCard(analysis = uiState.result, strings = strings)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Surface(
                            onClick = { toggleSpeak(uiState.result) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (speaking) CornflowerBlue else CornflowerLight,
                            border = BorderStroke(1.dp, CornflowerBlue.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("label_tts_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (speaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = if (speaking) strings.ttsStopLabel else strings.ttsSpeakLabel,
                                    tint = if (speaking) Color.White else CornflowerBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (speaking) strings.ttsStopLabel else strings.ttsSpeakLabel,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (speaking) Color.White else CornflowerBlue
                                )
                            }
                        }
                    }
                }
            }
            is AnalysisUiState.Error -> {
                ApiErrorCard(message = uiState.message, testTag = "label_error_card")
            }
            AnalysisUiState.Idle -> Unit
        }

        MandatoryWarningBox(text = strings.warningBox)
    }
}

private fun buildCleanLabelSpeech(analysis: NutritionAnalysis, strings: AppStrings): String {
    val raw = buildString {
        append(analysis.productName).append(". ")
        append(strings.metricCalories).append(" ").append(analysis.calories).append(". ")
        append(strings.metricProtein).append(" ").append(analysis.protein).append(", ")
        append(strings.metricCarbs).append(" ").append(analysis.carbs).append(", ")
        append(strings.metricFat).append(" ").append(analysis.fat).append(". ")
        append(strings.scoreTitle).append(" ").append(analysis.healthScore).append(" bölü 100. ")
        append(analysis.scoreReason).append(" ")
        append(analysis.featuresAndUsage).append(" ")
        append(analysis.consumptionAndRisks).append(" ")
        append(analysis.allergensAndUnreadable)
    }
    return GeminiApiService.cleanForTts(raw)
}
