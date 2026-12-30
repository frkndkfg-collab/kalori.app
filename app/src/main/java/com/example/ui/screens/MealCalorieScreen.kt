package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.model.AnalysisUiState
import com.example.model.AppSettings
import com.example.ui.components.AnalysisResultCard
import com.example.ui.components.ApiErrorCard
import com.example.ui.components.FCard
import com.example.ui.components.FCardWhite
import com.example.ui.components.FShadowButton
import com.example.ui.components.FTextField
import com.example.ui.components.FToggleSwitch
import com.example.ui.components.MandatoryWarningBox
import com.example.ui.components.MediaCaptureHelper
import com.example.ui.components.ScanImagePreview
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.FBlack
import com.example.ui.theme.FGrayText
import com.example.ui.theme.FSurfaceCard
import com.example.ui.theme.FSurfaceWhite
import com.example.ui.theme.FurkanBlue

@Composable
fun MealCalorieScreen(
    imageUri: Uri?,
    gramInput: String,
    hasOil: Boolean,
    uiState: AnalysisUiState,
    settings: AppSettings,
    strings: AppStrings,
    onImageSelected: (Uri?) -> Unit,
    onGramChange: (String) -> Unit,
    onOilToggle: (Boolean) -> Unit,
    onAnalyze: () -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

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
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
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
                        imageVector = Icons.Filled.CameraAlt,
                        contentDescription = null,
                        tint = FSurfaceWhite,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = strings.mealTitle,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = strings.mealDesc,
                style = MaterialTheme.typography.bodySmall,
                color = FGrayText
            )

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FShadowButton(
                    onClick = { launchCamera() },
                    backgroundColor = FSurfaceWhite,
                    pressedColor = FSurfaceCard,
                    shadowOffset = 2.dp,
                    testTag = "meal_camera_btn",
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CameraAlt,
                        contentDescription = null,
                        tint = FurkanBlue,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = strings.btnCamera,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = FBlack,
                        maxLines = 1
                    )
                }

                FShadowButton(
                    onClick = {
                        galleryLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    backgroundColor = FSurfaceWhite,
                    pressedColor = FSurfaceCard,
                    shadowOffset = 2.dp,
                    testTag = "meal_gallery_btn",
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PhotoLibrary,
                        contentDescription = null,
                        tint = FBlack,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = strings.btnGallery,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = FBlack,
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
                    clearTestTag = "meal_clear_image_btn"
                )
            }

            Spacer(Modifier.height(14.dp))

            // Optional Gram Input
            Text(
                text = strings.gramLabel,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = FBlack
            )
            Spacer(Modifier.height(6.dp))
            FTextField(
                value = gramInput,
                onValueChange = onGramChange,
                placeholder = strings.gramHintMeal,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                testTag = "meal_gram_input",
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = strings.gramHelper,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = FGrayText
            )

            Spacer(Modifier.height(14.dp))

            // EXCLUSIVE TOGGLE SWITCH FOR MEAL SCREEN: "İçinde Yağ Var mı?"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(FSurfaceWhite)
                    .border(2.dp, FBlack, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    Text(
                        text = strings.oilToggleTitle,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FBlack
                    )
                    Text(
                        text = if (hasOil) strings.oilToggleOn else strings.oilToggleOff,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (hasOil) FurkanBlue else FGrayText
                    )
                }
                FToggleSwitch(
                    checked = hasOil,
                    onCheckedChange = onOilToggle,
                    contentDescription = strings.oilToggleTitle,
                    testTag = "meal_oil_toggle"
                )
            }

            Spacer(Modifier.height(16.dp))

            FShadowButton(
                onClick = onAnalyze,
                enabled = uiState !is AnalysisUiState.Loading,
                testTag = "meal_analyze_btn",
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = FSurfaceWhite,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = strings.btnAnalyzeMeal,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = FSurfaceWhite
                )
            }
        }

        when (uiState) {
            is AnalysisUiState.Loading -> {
                FCardWhite(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(color = FurkanBlue, strokeWidth = 3.dp)
                        Text(
                            text = strings.mealLoadingTitle,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = strings.mealLoadingDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = FGrayText
                        )
                    }
                }
            }
            is AnalysisUiState.Success -> {
                AnalysisResultCard(analysis = uiState.result, strings = strings)
            }
            is AnalysisUiState.Error -> {
                ApiErrorCard(message = uiState.message, testTag = "meal_error_card")
            }
            AnalysisUiState.Idle -> Unit
        }

        MandatoryWarningBox(text = strings.warningBox)
        Spacer(Modifier.height(12.dp))
    }
}
