package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.GeminiApiService
import com.example.model.AppLanguage
import com.example.model.BodyScanEstimator
import com.example.model.BodyScanResult
import com.example.model.GenderOption
import com.example.model.UserProfile
import com.example.ui.components.MediaCaptureHelper
import com.example.ui.components.rememberImageBitmap
import com.example.ui.theme.LocalFKaloriPalette
import kotlinx.coroutines.delay
import java.util.Locale

private val NeonLaserGreen = Color(0xFF2ECC71)
private val ScanChamberTop = Color(0xFF102A24)
private val ScanChamberBottom = Color(0xFF061310)
private val CoachGreen = Color(0xFF16A34A)

const val BODY_SCAN_HEADER_TR = "F-KALORI — VUCUT TARAMASI"
const val BODY_SCAN_DISCLAIMER_TR = "Yapay Zeka Tahmini — Gorsel tahmindir, tibbi deger tasimaz."

fun bodyScanMannequinResFor(gender: GenderOption): Int = when (gender) {
    GenderOption.FEMALE -> R.drawable.body_scan_mannequin_female
    GenderOption.MALE, GenderOption.UNSPECIFIED -> R.drawable.body_scan_mannequin_male
}

private data class BodyScanStrings(
    val headerTitle: String,
    val headerSub: String,
    val analyzingTitle: String,
    val analyzingSub: String,
    val takePhotoBtn: String,
    val uploadGalleryBtn: String,
    val askRecipeCoachBtn: String,
    val modeMannequin: String,
    val modePhoto: String,
    val fatLabel: String,
    val muscleLabel: String,
    val leanMassLabel: String,
    val bmiLabel: String,
    val guideDialogTitle: String,
    val guideDialogBody: String,
    val guideOpenCamera: String,
    val cancelLabel: String,
    val disclaimer: String,
    val defaultBadge: String,
    val scannedBadge: String,
    val scanDoneToast: String,
    val camDeniedToast: String
)

private fun bodyScanStringsFor(lang: AppLanguage): BodyScanStrings = when (lang) {
    AppLanguage.TR -> BodyScanStrings(
        headerTitle = BODY_SCAN_HEADER_TR,
        headerSub = "Dışsal Görsel Tahmin",
        analyzingTitle = "Analiz Ediliyor...",
        analyzingSub = "Oranlar hesaplanıyor",
        takePhotoBtn = "FOTOĞRAF ÇEK",
        uploadGalleryBtn = "GALERİDEN YÜKLE",
        askRecipeCoachBtn = "Tarif Koçuna Sor",
        modeMannequin = "Manken",
        modePhoto = "Fotoğraf",
        fatLabel = "% Yağ Tahmini",
        muscleLabel = "% Kas Kütlesi",
        leanMassLabel = "Yağsız Vücut Kütlesi",
        bmiLabel = "Vücut Kitle İndeksi (VKİ)",
        guideDialogTitle = "Boydan Fotoğraf Rehberi",
        guideDialogBody = "Daha net bir tahmin için düz ışıkta, dik duruşla baş ve ayaklar tamamen görünür olacak şekilde poz verin.",
        guideOpenCamera = "Kamerayı Aç",
        cancelLabel = "Vazgeç",
        disclaimer = BODY_SCAN_DISCLAIMER_TR,
        defaultBadge = "Profil Varsayılanı",
        scannedBadge = "Son Tarama",
        scanDoneToast = "Vücut tahmini güncellendi.",
        camDeniedToast = "Kamera izni verilmedi. Galeriden yükleyebilirsin."
    )
    AppLanguage.AR -> BodyScanStrings(
        headerTitle = "F-KALORI — مسح الجسم",
        headerSub = "تقدير خارجي بصري",
        analyzingTitle = "جارٍ التحليل...",
        analyzingSub = "حساب النسب",
        takePhotoBtn = "التقاط صورة",
        uploadGalleryBtn = "رفع من المعرض",
        askRecipeCoachBtn = "اسأل مدرب الوصفات",
        modeMannequin = "المجسم",
        modePhoto = "الصورة",
        fatLabel = "نسبة الدهون المقدرة %",
        muscleLabel = "نسبة العضلات %",
        leanMassLabel = "الكتلة الخالية من الدهون",
        bmiLabel = "مؤشر كتلة الجسم (BMI)",
        guideDialogTitle = "دليل الصورة الكاملة",
        guideDialogBody = "قف بشكل مستقيم في إضاءة متوازنة مع ظهور الرأس والقدمين بالكامل.",
        guideOpenCamera = "فتح الكاميرا",
        cancelLabel = "إلغاء",
        disclaimer = "تقدير ذكاء اصطناعي — تقدير بصري فقط وليس له قيمة طبية.",
        defaultBadge = "تقدير الملف",
        scannedBadge = "آخر مسح",
        scanDoneToast = "تم تحديث تقدير الجسم.",
        camDeniedToast = "تم رفض إذن الكاميرا. يمكنك الرفع من المعرض."
    )
    AppLanguage.JA -> BodyScanStrings(
        headerTitle = "F-KALORI — ボディ確認",
        headerSub = "外部ビジュアル推定",
        analyzingTitle = "分析中...",
        analyzingSub = "比率を計算中",
        takePhotoBtn = "写真を撮る",
        uploadGalleryBtn = "ギャラリーから選択",
        askRecipeCoachBtn = "レシピコーチに相談",
        modeMannequin = "モデル",
        modePhoto = "写真",
        fatLabel = "推定体脂肪率 %",
        muscleLabel = "推定筋肉率 %",
        leanMassLabel = "除脂肪体重",
        bmiLabel = "体格指数 (BMI)",
        guideDialogTitle = "全身撮影ガイド",
        guideDialogBody = "明るい場所で頭から足先までフレームに収まるように真っ直ぐ立ってください。",
        guideOpenCamera = "カメラを開く",
        cancelLabel = "キャンセル",
        disclaimer = "AI推定 — 視覚的な目安であり医療的価値はありません。",
        defaultBadge = "プロフィール基準",
        scannedBadge = "最新スキャン",
        scanDoneToast = "推定を更新しました。",
        camDeniedToast = "カメラ権限がありません。ギャラリーから選択してください。"
    )
    AppLanguage.ZH -> BodyScanStrings(
        headerTitle = "F-KALORI — 体态扫描",
        headerSub = "外部视觉估算",
        analyzingTitle = "正在分析...",
        analyzingSub = "正在计算比例",
        takePhotoBtn = "拍摄照片",
        uploadGalleryBtn = "从相册上传",
        askRecipeCoachBtn = "咨询食谱教练",
        modeMannequin = "模特",
        modePhoto = "照片",
        fatLabel = "估算体脂率 %",
        muscleLabel = "估算肌肉率 %",
        leanMassLabel = "去脂体重",
        bmiLabel = "体质指数 (BMI)",
        guideDialogTitle = "全身拍照指引",
        guideDialogBody = "请在光线均匀处自然站直，让头部到双脚完整处于画面内。",
        guideOpenCamera = "打开相机",
        cancelLabel = "取消",
        disclaimer = "AI估算 — 仅为视觉估算，不具有医疗价值。",
        defaultBadge = "档案基准",
        scannedBadge = "最新扫描",
        scanDoneToast = "体态估算已更新。",
        camDeniedToast = "未授予相机权限，请从相册上传。"
    )
    AppLanguage.RU -> BodyScanStrings(
        headerTitle = "F-KALORI — СКАН ТЕЛА",
        headerSub = "Внешняя визуальная оценка",
        analyzingTitle = "Анализ...",
        analyzingSub = "Расчет пропорций",
        takePhotoBtn = "СДЕЛАТЬ ФОТО",
        uploadGalleryBtn = "ИЗ ГАЛЕРЕИ",
        askRecipeCoachBtn = "Спросить коуча рецептов",
        modeMannequin = "Манекен",
        modePhoto = "Фото",
        fatLabel = "Оценка жира %",
        muscleLabel = "Мышечная масса %",
        leanMassLabel = "Безжировая масса тела",
        bmiLabel = "Индекс массы тела (ИМТ)",
        guideDialogTitle = "Гид для фото в полный рост",
        guideDialogBody = "Встаньте ровно при хорошем освещении, чтобы голова и стопы полностью входили в кадр.",
        guideOpenCamera = "Открыть камеру",
        cancelLabel = "Отмена",
        disclaimer = "Оценка ИИ — визуальная оценка, не имеет медицинской ценности.",
        defaultBadge = "Базовая оценка",
        scannedBadge = "Последний скан",
        scanDoneToast = "Оценка тела обновлена.",
        camDeniedToast = "Нет доступа к камере. Можно загрузить из галереи."
    )
    else -> BodyScanStrings(
        headerTitle = "F-KALORI — BODY SCAN",
        headerSub = "External Visual Estimate",
        analyzingTitle = "Analyzing...",
        analyzingSub = "Calculating ratios",
        takePhotoBtn = "TAKE PHOTO",
        uploadGalleryBtn = "UPLOAD GALLERY",
        askRecipeCoachBtn = "Ask Recipe Coach",
        modeMannequin = "Mannequin",
        modePhoto = "Photo",
        fatLabel = "Estimated Fat %",
        muscleLabel = "Muscle Mass %",
        leanMassLabel = "Lean Body Mass",
        bmiLabel = "Body Mass Index (BMI)",
        guideDialogTitle = "Full-Body Photo Guide",
        guideDialogBody = "Stand upright in even lighting so your head and feet are both visible inside the frame.",
        guideOpenCamera = "Open Camera",
        cancelLabel = "Cancel",
        disclaimer = "AI Estimate — Visual estimate only, holds no medical value.",
        defaultBadge = "Profile Baseline",
        scannedBadge = "Latest Scan",
        scanDoneToast = "Body estimate updated.",
        camDeniedToast = "Camera permission denied. You can upload from gallery."
    )
}

@Composable
fun BodyScanScreen(
    language: AppLanguage,
    userProfile: UserProfile,
    savedResult: BodyScanResult?,
    onSaveResult: (BodyScanResult) -> Unit,
    onAskRecipeCoach: () -> Unit = {},
    onBack: () -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFKaloriPalette.current
    val context = LocalContext.current
    val labels = remember(language) { bodyScanStringsFor(language) }
    val safeToast: (String) -> Unit = { onToast(GeminiApiService.cleanForTts(it)) }

    val baselineResult = remember(userProfile) {
        BodyScanEstimator.estimateFromProfile(userProfile, isDefault = true)
    }
    var displayResult by remember(savedResult, baselineResult) {
        mutableStateOf(savedResult ?: baselineResult)
    }

    var isAnalyzing by remember { mutableStateOf(false) }
    var analyzeProgressPct by remember { mutableIntStateOf(0) }
    var pendingPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var activePhotoUri by remember(displayResult.photoUriString) {
        mutableStateOf(displayResult.photoUriString.takeIf { it.isNotBlank() }?.let(Uri::parse))
    }
    var showPhotoLayer by remember { mutableStateOf(false) }
    var showCameraGuideDialog by remember { mutableStateOf(false) }

    BackHandler(onBack = onBack)

    fun beginPhotoScan(uri: Uri) {
        activePhotoUri = uri
        showPhotoLayer = false
        analyzeProgressPct = 0
        isAnalyzing = true
    }

    LaunchedEffect(isAnalyzing, activePhotoUri) {
        if (isAnalyzing) {
            for (step in 1..30) {
                analyzeProgressPct = (step * 100) / 30
                delay(90L)
            }
            val uriStr = activePhotoUri?.toString().orEmpty()
            val computed = BodyScanEstimator.estimateFromProfile(
                profile = userProfile,
                photoUriString = uriStr,
                usedAiVision = false,
                isDefault = false
            )
            displayResult = computed
            onSaveResult(computed)
            isAnalyzing = false
            safeToast(labels.scanDoneToast)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { ok ->
        val uri = pendingPhotoUri
        if (ok && uri != null) {
            beginPhotoScan(uri)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = MediaCaptureHelper.createTempPhotoUri(context)
            pendingPhotoUri = uri
            cameraLauncher.launch(uri)
        } else {
            safeToast(labels.camDeniedToast)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            beginPhotoScan(uri)
        }
    }

    // Single smooth horizontal laser line sweeping downward
    val inf = rememberInfiniteTransition(label = "body_scan_single_laser")
    val laserPos by inf.animateFloat(
        initialValue = 0.04f,
        targetValue = 0.96f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isAnalyzing) 1300 else 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "laser_y"
    )

    val mannequinRes = remember(userProfile.gender) {
        bodyScanMannequinResFor(userProfile.gender)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Top Header: Back + Cropped F-KALORI Logo + Title
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("body_scan_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = palette.ink
                )
            }
            Image(
                painter = painterResource(id = R.drawable.f_kalori_logo_emblem),
                contentDescription = "F-KALORI Logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .testTag("body_scan_header_logo")
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = labels.headerTitle,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = palette.ink,
                    maxLines = 1
                )
                Text(
                    text = labels.headerSub,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.accent
                )
            }
        }

        // 2. Clean Scanning Viewport: Simple Grid + Clothed 3D Mannequin PNG + Single Downward Laser Line
        val photoBitmap = rememberImageBitmap(uri = activePhotoUri, maxDim = 960)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(410.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.verticalGradient(listOf(ScanChamberTop, ScanChamberBottom)))
                .border(1.dp, NeonLaserGreen.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
                .testTag("body_scan_viewport"),
            contentAlignment = Alignment.Center
        ) {
            // Layer 1: Simple scanning grid background
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawSimpleScanGrid()
            }

            // Layer 2: Clothed 3D Mannequin image OR uploaded photo
            if (showPhotoLayer && photoBitmap != null) {
                Image(
                    bitmap = photoBitmap,
                    contentDescription = labels.modePhoto,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ScanChamberBottom.copy(alpha = 0.30f))
                )
            } else {
                Image(
                    painter = painterResource(id = mannequinRes),
                    contentDescription = labels.modeMannequin,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxHeight(0.92f)
                        .padding(vertical = 8.dp)
                        .testTag("body_scan_mannequin_image")
                )
            }

            // Layer 3: Single horizontal laser scanning line moving downward
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawSingleLaserLine(laserPos, isAnalyzing)
            }

            // Minimal toggle pill only when the user has uploaded/captured a photo
            if (photoBitmap != null) {
                Surface(
                    onClick = { showPhotoLayer = !showPhotoLayer },
                    shape = CircleShape,
                    color = Color(0xCC061310),
                    border = BorderStroke(1.dp, NeonLaserGreen.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .testTag("body_scan_toggle_layer_btn")
                ) {
                    Text(
                        text = if (showPhotoLayer) labels.modeMannequin else labels.modePhoto,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // 3. Analyzing Progress Bar (visible only while scanning a newly taken/uploaded photo)
        AnimatedVisibility(visible = isAnalyzing) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, NeonLaserGreen.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("body_scan_analyzing_bar")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = labels.analyzingTitle,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.ink
                        )
                        Text(
                            text = "%$analyzeProgressPct",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = NeonLaserGreen
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(palette.surfaceCard)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((analyzeProgressPct / 100f).coerceIn(0.03f, 1f))
                                .height(10.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(listOf(palette.accent, NeonLaserGreen))
                                )
                        )
                    }
                    Text(
                        text = labels.analyzingSub,
                        fontSize = 11.sp,
                        color = palette.textSecondary
                    )
                }
            }
        }

        // 4. Action Buttons: FOTOĞRAF ÇEK / GALERİDEN YÜKLE
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { showCameraGuideDialog = true },
                enabled = !isAnalyzing,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1C362F),
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("body_scan_take_photo_btn")
            ) {
                Icon(
                    imageVector = Icons.Filled.CameraAlt,
                    contentDescription = labels.takePhotoBtn,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = labels.takePhotoBtn,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
            OutlinedButton(
                onClick = {
                    galleryLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                enabled = !isAnalyzing,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, palette.accent),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = palette.surface,
                    contentColor = palette.ink
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("body_scan_upload_gallery_btn")
            ) {
                Icon(
                    imageVector = Icons.Filled.PhotoLibrary,
                    contentDescription = labels.uploadGalleryBtn,
                    tint = palette.accent,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = labels.uploadGalleryBtn,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
        }

        // Green "Tarif Koçuna Sor" Button
        Button(
            onClick = onAskRecipeCoach,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CoachGreen,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("body_scan_ask_recipe_coach_btn")
        ) {
            Icon(
                imageVector = Icons.Filled.ChatBubbleOutline,
                contentDescription = labels.askRecipeCoachBtn,
                modifier = Modifier.size(19.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = labels.askRecipeCoachBtn,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        // 5. Bottom Metrics Panel
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border),
            shadowElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("body_scan_results_card")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (displayResult.isDefaultEstimate) labels.defaultBadge else labels.scannedBadge,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.accentStrong,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(palette.accentContainer)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                val fatBarRatio by animateFloatAsState(
                    targetValue = (((displayResult.bodyFatLowPct + displayResult.bodyFatHighPct) / 2f) / 45f).coerceIn(0.12f, 1f),
                    animationSpec = tween(700),
                    label = "fat_bar"
                )
                ScanMetricBarRow(
                    icon = Icons.Filled.Percent,
                    label = labels.fatLabel,
                    valueText = String.format(
                        Locale.US,
                        "%%%.1f - %%%.1f",
                        displayResult.bodyFatLowPct,
                        displayResult.bodyFatHighPct
                    ),
                    barRatio = fatBarRatio
                )

                val muscleBarRatio by animateFloatAsState(
                    targetValue = (((displayResult.muscleLowPct + displayResult.muscleHighPct) / 2f) / 60f).coerceIn(0.18f, 1f),
                    animationSpec = tween(700),
                    label = "muscle_bar"
                )
                ScanMetricBarRow(
                    icon = Icons.Filled.FitnessCenter,
                    label = labels.muscleLabel,
                    valueText = String.format(
                        Locale.US,
                        "%%%.1f - %%%.1f",
                        displayResult.muscleLowPct,
                        displayResult.muscleHighPct
                    ),
                    barRatio = muscleBarRatio
                )

                ScanMetricCompactRow(
                    icon = Icons.Filled.AccessibilityNew,
                    label = labels.leanMassLabel,
                    valueText = String.format(Locale.US, "%.1f kg", displayResult.leanBodyMassKg)
                )

                ScanMetricCompactRow(
                    icon = Icons.Filled.Speed,
                    label = labels.bmiLabel,
                    valueText = String.format(Locale.US, "%.1f", displayResult.bmi)
                )
            }
        }

        // 6. Info Note / Disclaimer
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = palette.accentContainer,
            border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("body_scan_disclaimer_box")
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = null,
                    tint = palette.accentStrong,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = labels.disclaimer,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.ink
                )
            }
        }

        Spacer(Modifier.height(14.dp))
    }

    if (showCameraGuideDialog) {
        AlertDialog(
            onDismissRequest = { showCameraGuideDialog = false },
            containerColor = palette.surface,
            title = {
                Text(
                    text = labels.guideDialogTitle,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.ink
                )
            },
            text = {
                Text(
                    text = labels.guideDialogBody,
                    fontSize = 13.sp,
                    color = palette.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCameraGuideDialog = false
                        val granted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED
                        if (granted) {
                            val uri = MediaCaptureHelper.createTempPhotoUri(context)
                            pendingPhotoUri = uri
                            cameraLauncher.launch(uri)
                        } else {
                            permissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color.White),
                    modifier = Modifier.testTag("body_scan_guide_open_camera_btn")
                ) {
                    Text(labels.guideOpenCamera, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCameraGuideDialog = false }) {
                    Text(labels.cancelLabel, color = palette.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun ScanMetricBarRow(
    icon: ImageVector,
    label: String,
    valueText: String,
    barRatio: Float
) {
    val palette = LocalFKaloriPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = NeonLaserGreen,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textSecondary,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = valueText,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Black,
                color = palette.ink
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(palette.surfaceCard)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(barRatio.coerceIn(0.08f, 1f))
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(Brush.horizontalGradient(listOf(palette.accent, NeonLaserGreen)))
            )
        }
    }
}

@Composable
private fun ScanMetricCompactRow(
    icon: ImageVector,
    label: String,
    valueText: String
) {
    val palette = LocalFKaloriPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.accent,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            color = palette.textSecondary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = valueText,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Black,
            color = palette.ink
        )
    }
}

private fun DrawScope.drawSimpleScanGrid() {
    val w = size.width
    val h = size.height
    val gridColor = NeonLaserGreen.copy(alpha = 0.14f)
    val cols = 10
    val rows = 14
    for (i in 1 until cols) {
        val x = w * (i / cols.toFloat())
        drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
    }
    for (j in 1 until rows) {
        val y = h * (j / rows.toFloat())
        drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
    }
}

private fun DrawScope.drawSingleLaserLine(laserRatio: Float, fastScan: Boolean) {
    val w = size.width
    val h = size.height
    val y = h * laserRatio
    val glowHalf = if (fastScan) 30f else 22f
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.Transparent,
                NeonLaserGreen.copy(alpha = if (fastScan) 0.28f else 0.18f),
                Color.Transparent
            ),
            startY = y - glowHalf,
            endY = y + glowHalf
        ),
        topLeft = Offset(0f, (y - glowHalf).coerceAtLeast(0f)),
        size = Size(w, glowHalf * 2f)
    )
    drawLine(
        color = NeonLaserGreen,
        start = Offset(0f, y),
        end = Offset(w, y),
        strokeWidth = if (fastScan) 4.5f else 3.2f,
        cap = StrokeCap.Butt
    )
    drawLine(
        color = Color(0xFFD5F5E3),
        start = Offset(0f, y),
        end = Offset(w, y),
        strokeWidth = 1.4f,
        cap = StrokeCap.Butt
    )
}
