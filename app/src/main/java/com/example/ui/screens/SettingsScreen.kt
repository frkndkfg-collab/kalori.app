package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.core.content.ContextCompat
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SettingsRepository
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.model.AppThemeMode
import com.example.model.DailyGoals
import com.example.model.GenderOption
import com.example.model.PromoCodeManager
import com.example.model.PromoCodeResult
import com.example.model.UserProfile
import com.example.R
import com.example.ui.components.ByokApiKeyCard
import com.example.ui.components.MandatoryWarningBox
import com.example.ui.components.ScreenMediaBannerCard
import com.example.ui.components.VCard
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.CornflowerBlue
import com.example.ui.theme.CornflowerLight
import com.example.ui.theme.FGrayText
import com.example.ui.theme.FInkDark
import com.example.ui.theme.FSurfaceCard
import com.example.ui.theme.FSurfaceWhite
import com.example.ui.theme.FWarningBorder
import com.example.ui.theme.LocalFKaloriPalette
import com.example.ui.theme.WaterAzure
import com.example.ui.theme.WaterLight

// TEMP_TEST_RESET_START
const val ENABLE_TEMP_TEST_RESET = true
// TEMP_TEST_RESET_END

@Composable
fun SettingsScreen(
    settings: AppSettings,
    goals: DailyGoals,
    userProfile: UserProfile,
    strings: AppStrings,
    onLanguageChange: (AppLanguage) -> Unit,
    onThemeModeChange: (AppThemeMode) -> Unit,
    onSaveByokApiKey: (String) -> Unit,
    onExportBackupJson: () -> String,
    onImportBackupJson: (String) -> Boolean,
    onCameraToggle: (Boolean) -> Unit,
    onMicToggle: (Boolean) -> Unit,
    onRetentionChange: (Int) -> Unit,
    onMarketModuleToggle: (Boolean) -> Unit,
    onStepSensorToggle: (Boolean) -> Unit,
    onAddStepsToBurnedToggle: (Boolean) -> Unit,
    onSaveCalorieGoals: (Int, Int, Int, Int) -> Unit,
    onUpdateProfile: (UserProfile) -> Unit,
    onOpenHistory: () -> Unit,
    onOpenPantry: () -> Unit,
    onRestartCoachTour: () -> Unit = {},
    onClearAllData: () -> Unit,
    onTempResetEntireApp: () -> Unit = {},
    onApplyPromoCode: (String) -> PromoCodeResult = { PromoCodeResult.Invalid },
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val palette = LocalFKaloriPalette.current
    val isTr = settings.language == AppLanguage.TR
    var showCalorieDialog by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var showTempResetDialog by remember { mutableStateOf(false) }
    var apiKeyDraft by remember(settings.byokApiKey) { mutableStateOf(settings.byokApiKey) }
    var promoInput by remember { mutableStateOf("") }
    var promoFeedback by remember { mutableStateOf<String?>(null) }

    val activityPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onStepSensorToggle(true)
        } else {
            onStepSensorToggle(false)
            onToast(
                if (isTr) "Adım sensörü izni verilmedi. Manuel mod aktif."
                else "Step sensor permission denied. Staying in manual mode."
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Screen visual banner (mediaSlot = screen_settings)
        ScreenMediaBannerCard(
            mediaSlot = "screen_settings",
            drawableRes = R.drawable.img_banner_settings_1798478794649,
            title = if (isTr) "Ayarlar & Gizlilik" else "Settings & Privacy",
            subtitle = if (isTr) "Tema, dil, API anahtarı ve yedekleme kontrolü" else "Theme, language, API key, and backup controls",
            metricLabel = if (isTr) "Yerel Koruma" else "Local Safe",
            progressRatio = 1f
        )

        // Profile & Body Info Card (editable; auto-recalculates goals & logs new weight)
        VCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = null,
                        tint = CornflowerBlue,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = if (isTr) "Profil ve Vücut Bilgileri" else "Profile & Body Info",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = FInkDark
                        )
                        val summary = buildString {
                            if (userProfile.name.isNotBlank()) append("${userProfile.name} • ")
                            append("${userProfile.weightKg.toInt()} kg • ${userProfile.heightCm} cm • ${userProfile.age}")
                        }
                        Text(
                            text = summary,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = FGrayText
                        )
                        Text(
                            text = "${userProfile.gender.label(settings.language)} • ${if (isTr) "Hedef" else "Target"}: ${userProfile.targetWeightKg.toInt()} kg",
                            fontSize = 11.sp,
                            color = CornflowerBlue,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Button(
                    onClick = { showProfileDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CornflowerBlue,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("settings_edit_profile_btn")
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.fastingEditBtn, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        // Daily Calorie & Macro Goal Editor (synced with Today gauge & Progress screen)
        VCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.editGoalsDialogTitle,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FInkDark
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${goals.calorieGoal} kcal  •  K ${goals.carbGoalG}g  P ${goals.proteinGoalG}g  Y ${goals.fatGoalG}g",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CornflowerBlue
                    )
                }
                Button(
                    onClick = { showCalorieDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CornflowerBlue,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("settings_edit_calorie_goal_btn")
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.fastingEditBtn, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        // Multi-Language Selector (TR, EN, AR RTL, JA, ZH, RU)
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = strings.settingsLangTitle,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.ink
                )
                val rows = remember { AppLanguage.entries.chunked(2) }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { lang ->
                                val selected = settings.language == lang
                                Button(
                                    onClick = { onLanguageChange(lang) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (selected) palette.accent else palette.surfaceCard,
                                        contentColor = if (selected) (if (palette.isDark) Color(0xFF0A1410) else Color.White) else palette.ink
                                    ),
                                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("settings_lang_${lang.code}")
                                ) {
                                    Text(
                                        text = if (lang.isRtl) "${lang.nativeLabel} (RTL)" else lang.nativeLabel,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Theme Mode Selector (ONLY White & Black — balanced sage/emerald accent, zero red)
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Palette,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = when (settings.language) {
                            AppLanguage.TR -> "Tema Seçimi"
                            AppLanguage.AR -> "المظهر"
                            AppLanguage.JA -> "テーマ"
                            AppLanguage.ZH -> "主题"
                            AppLanguage.RU -> "Тема"
                            else -> "Theme Mode"
                        },
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.ink
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AppThemeMode.entries.forEach { mode ->
                        val selected = settings.themeMode == mode
                        Button(
                            onClick = { onThemeModeChange(mode) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selected) palette.accent else palette.surfaceCard,
                                contentColor = if (selected) (if (palette.isDark) Color(0xFF0A1410) else Color.White) else palette.ink
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("settings_theme_${mode.key}")
                        ) {
                            Text(
                                text = mode.label(settings.language),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Optional BYOK API Key Card (unified with welcome & final onboarding step)
        ByokApiKeyCard(
            apiKeyDraft = apiKeyDraft,
            onApiKeyChange = { apiKeyDraft = it },
            language = settings.language,
            title = if (isTr) "Gemini API Anahtarı (BYOK Opsiyonel)" else "Gemini API Key (Optional)",
            subtitle = if (isTr) {
                "Boş bırakırsan yerel kural tabanlı planlayıcı devreye girer. Anahtar eklediğinde anında test edebilirsin."
            } else {
                "Leave empty to use the local rule-based planner. Test your key instantly when added."
            },
            showSaveButton = true,
            showSkipButton = false,
            onSave = { onSaveByokApiKey(it) },
            onTestSuccess = {
                if (apiKeyDraft.isNotBlank()) onSaveByokApiKey(apiKeyDraft)
            },
            onToast = onToast,
            testTagPrefix = "settings_byok"
        )

        // Permissions & Market Modu Toggle
        VCard {
            Text(
                text = strings.settingsPermTitle,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = FInkDark
            )
            Spacer(Modifier.height(10.dp))
            PermissionRow(
                title = strings.settingsCameraPermTitle,
                desc = strings.settingsCameraPermDesc,
                checked = settings.cameraEnabled,
                onToggle = onCameraToggle,
                testTag = "settings_camera_toggle"
            )
            Spacer(Modifier.height(8.dp))
            PermissionRow(
                title = strings.settingsMicPermTitle,
                desc = strings.settingsMicPermDesc,
                checked = settings.micEnabled,
                onToggle = onMicToggle,
                testTag = "settings_mic_toggle"
            )
            Spacer(Modifier.height(8.dp))
            PermissionRow(
                title = strings.settingsMarketModuleTitle,
                desc = strings.settingsMarketModuleDesc,
                checked = settings.marketModuleEnabled,
                onToggle = onMarketModuleToggle,
                testTag = "settings_market_module_toggle"
            )
            Spacer(Modifier.height(8.dp))
            PermissionRow(
                title = if (isTr) "Telefon Sensörü ile Adım (Opsiyonel)" else "Phone Step Sensor (Optional)",
                desc = if (isTr) {
                    "Varsayılan kapalıdır. Desteklenmezse veya izin verilmezse sessizce manuel modda çalışır."
                } else {
                    "Off by default. Falls back safely to manual mode if unavailable or denied."
                },
                checked = settings.stepSensorEnabled,
                onToggle = { nextEnabled ->
                    if (!nextEnabled) {
                        onStepSensorToggle(false)
                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        val granted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACTIVITY_RECOGNITION
                        ) == PackageManager.PERMISSION_GRANTED
                        if (granted) {
                            onStepSensorToggle(true)
                        } else {
                            activityPermissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                        }
                    } else {
                        onStepSensorToggle(true)
                    }
                },
                testTag = "settings_step_sensor_toggle"
            )
            Spacer(Modifier.height(8.dp))
            PermissionRow(
                title = if (isTr) "Adımları Yakılan Kaloriye Ekle" else "Add Steps to Burned Calories",
                desc = if (isTr) {
                    "Açıkken Yürüyüş/Koşu spor kayıtlarıyla çifte sayım yapmadan adım kalorisi eklenir."
                } else {
                    "Adds non-overlapping step calories without double-counting Walk/Run logs."
                },
                checked = settings.addStepsToBurnedCalories,
                onToggle = onAddStepsToBurnedToggle,
                testTag = "settings_add_steps_burned_toggle"
            )
        }

        // Auto-Delete History Retention Selector (2 / 3 / 7 days)
        VCard {
            Text(
                text = strings.settingsRetentionTitle,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = FInkDark
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = strings.settingsRetentionDesc,
                fontSize = 11.5.sp,
                color = FGrayText
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SettingsRepository.ALLOWED_RETENTION_DAYS.forEach { days ->
                    val selected = settings.retentionDays == days
                    Button(
                        onClick = { onRetentionChange(days) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selected) CornflowerBlue else FSurfaceCard,
                            contentColor = if (selected) Color.White else FInkDark
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("settings_retention_$days")
                    ) {
                        Text(
                            text = strings.retentionOptionLabel(days),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Replay Interactive In-App Coach Tour Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_replay_tour_card")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    Text(
                        text = when (settings.language) {
                            AppLanguage.TR -> "Uygulama İçi Rehber"
                            AppLanguage.AR -> "جولة الدليل التفاعلي"
                            AppLanguage.JA -> "アプリ内ガイド"
                            AppLanguage.ZH -> "应用内导览"
                            AppLanguage.RU -> "Интерактивный гид"
                            else -> "In-App Coach Tour"
                        },
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.ink
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = when (settings.language) {
                            AppLanguage.TR -> "Kalori halkası, su, etiket tarayıcı, 3B manken ve 60 rozet turunu yeniden izle."
                            AppLanguage.AR -> "أعد تشغيل جولة السعرات والماء والماسح والمجسم ثلاثي الأبعاد والشارات."
                            AppLanguage.JA -> "カロリー、水分、スキャナー、3Dマネキン、60バッジの案内をもう一度見る。"
                            AppLanguage.ZH -> "重新查看热量圆环、饮水、扫描仪、3D模型与60枚徽章导览。"
                            AppLanguage.RU -> "Повторно пройти гид по калориям, воде, сканеру, 3D манекену и 60 значкам."
                            else -> "Replay the guided tour for calories, water, scanner, 3D mannequin, and 60 badges."
                        },
                        fontSize = 11.5.sp,
                        color = palette.textSecondary
                    )
                }
                Button(
                    onClick = onRestartCoachTour,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = if (palette.isDark) Color(0xFF0A1410) else Color.White
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("settings_replay_tour_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.HelpOutline,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = when (settings.language) {
                            AppLanguage.TR -> "Turu Tekrar Başlat"
                            AppLanguage.AR -> "إعادة الجولة"
                            AppLanguage.JA -> "再開"
                            AppLanguage.ZH -> "重播导览"
                            AppLanguage.RU -> "Повторить"
                            else -> "Replay Tour"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }

        // Exclusive History Access Card (removed from bottom bar & home header)
        VCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.navHistory,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FInkDark
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (isTr) "Eski tarama ve tamamlanan liste kayıtlarınız." else "Your past scans and completed list records.",
                        fontSize = 11.5.sp,
                        color = FGrayText
                    )
                }
                Button(
                    onClick = onOpenHistory,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CornflowerBlue,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("settings_open_history_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.History,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isTr) "Aç" else "Open",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Pantry Inventory shortcut
        VCard {
            Text(
                text = strings.settingsPantryShortcutTitle,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = FInkDark
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = strings.settingsPantryShortcutDesc,
                fontSize = 11.5.sp,
                color = FGrayText
            )
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onOpenPantry,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = WaterAzure,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("settings_open_pantry_btn")
            ) {
                Icon(
                    imageVector = Icons.Filled.Kitchen,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = strings.settingsPantryShortcutBtn,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Aile (Coming Soon card)
        VCard(modifier = Modifier.testTag("settings_family_soon_card")) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Groups,
                        contentDescription = null,
                        tint = CornflowerBlue,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = strings.settingsFamilyCardTitle,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FInkDark
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = WaterLight
                ) {
                    Text(
                        text = strings.settingsFamilyCardBadge,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = CornflowerBlue,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = strings.settingsFamilyCardNote,
                fontSize = 12.sp,
                color = FGrayText
            )
        }

        // Promosyon Kodu Section (zero codes/hints/placeholders in UI)
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = palette.surface,
            border = BorderStroke(
                width = 1.dp,
                color = if (settings.developerModeEnabled) palette.accent else palette.border
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_promo_code_card")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Key,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = when (settings.language) {
                                AppLanguage.TR -> "Promosyon Kodu"
                                AppLanguage.AR -> "رمز ترويجي"
                                AppLanguage.JA -> "プロモーションコード"
                                AppLanguage.ZH -> "兑换码"
                                AppLanguage.RU -> "Промокод"
                                else -> "Promo Code"
                            },
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.ink
                        )
                    }
                    if (settings.developerModeEnabled) {
                        Surface(
                            shape = CircleShape,
                            color = palette.accentContainer
                        ) {
                            Text(
                                text = if (isTr) "Patron Aktif" else "Dev Active",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.accentStrong,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = promoInput,
                        onValueChange = { raw ->
                            promoInput = PromoCodeManager.sanitizeFieldInput(raw)
                        },
                        singleLine = true,
                        label = {
                            Text(
                                text = if (isTr) "Kod girin" else "Enter code",
                                fontSize = 12.sp
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_promo_code_input")
                    )
                    Button(
                        onClick = {
                            val res = onApplyPromoCode(promoInput)
                            promoFeedback = when (res) {
                                PromoCodeResult.DeveloperUnlocked -> PromoCodeManager.DEVELOPER_WELCOME_MESSAGE
                                is PromoCodeResult.GiftBadge -> {
                                    if (isTr) "Rozet #${res.badgeId.toString().padStart(2, '0')} hediye edildi."
                                    else "Badge #${res.badgeId.toString().padStart(2, '0')} unlocked."
                                }
                                PromoCodeResult.AlreadyRedeemed -> {
                                    if (isTr) "Bu kod daha önce kullanıldı." else "Already used."
                                }
                                PromoCodeResult.Invalid -> {
                                    if (isTr) "Kod doğrulanamadı." else "Invalid code."
                                }
                            }
                            if (res is PromoCodeResult.DeveloperUnlocked || res is PromoCodeResult.GiftBadge) {
                                promoInput = ""
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("settings_promo_apply_btn")
                    ) {
                        Text(
                            text = if (isTr) "Uygula" else "Apply",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                promoFeedback?.let { msg ->
                    Text(
                        text = msg,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.accentStrong,
                        modifier = Modifier.testTag("settings_promo_feedback_text")
                    )
                }
                Text(
                    text = if (isTr) {
                        "Güvenlik notu: Kodlar gizli doğrulama ile kontrol edilir. Unutulursa geri dönüş yoktur; yalnızca sıfırlanmış yeni profil ile devam edilebilir."
                    } else {
                        "Security note: Codes are checked via hidden verification. Forgotten codes cannot be recovered except by starting with a reset profile."
                    },
                    fontSize = 10.5.sp,
                    lineHeight = 14.5.sp,
                    color = palette.textSecondary
                )
                if (settings.developerModeEnabled) {
                    OutlinedButton(
                        onClick = { showTempResetDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, palette.accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_dev_reset_all_btn")
                    ) {
                        Text(
                            text = if (isTr) "Tüm Verileri / Rozetleri Sıfırla"
                            else "Reset All Data & Badges",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.accentStrong
                        )
                    }
                }
            }
        }

        // Local JSON Backup (Export / Import via Clipboard)
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isTr) "JSON Yedekleme" else "JSON Backup",
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.ink
                )
                Text(
                    text = if (isTr) {
                        "Profil, hedefler, tema, özel hareketler, oruç geçmişi ve program işaretlerini kopyalayarak yedekle veya geri yükle."
                    } else {
                        "Copy your profile, goals, theme, custom exercises, fasting history, and program progress as JSON."
                    },
                    fontSize = 11.5.sp,
                    color = palette.textSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val json = onExportBackupJson()
                            clipboard.setText(AnnotatedString(json))
                            onToast(if (isTr) "Yedek JSON panoya kopyalandı." else "Backup JSON copied to clipboard.")
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color.White),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("settings_export_json_btn")
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isTr) "Dışa Aktar" else "Export", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { showImportDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, palette.accent),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("settings_import_json_btn")
                    ) {
                        Icon(Icons.Filled.Restore, contentDescription = null, tint = palette.accent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isTr) "İçe Aktar" else "Import", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                    }
                }
            }
        }

        // Local Data Info + Manual Clear
        VCard {
            Text(
                text = strings.settingsFamilyTitle,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = FInkDark
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = strings.settingsFamilyBody,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = FGrayText
            )
            Spacer(Modifier.height(14.dp))
            OutlinedButton(
                onClick = onClearAllData,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, FWarningBorder.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("settings_clear_data_btn")
            ) {
                Text(
                    text = strings.settingsClearDataBtn,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = FWarningBorder
                )
            }
        }

        // TEMP_TEST_RESET_START
        if (ENABLE_TEMP_TEST_RESET) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = palette.surfaceCard,
                border = BorderStroke(1.2.dp, palette.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isTr) "Geçici Test Sıfırlama" else "Temporary Test Reset",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.ink
                    )
                    Text(
                        text = if (isTr) {
                            "Profil, 15 adımlı kurulum, program günleri, özel hareketler, geçmiş, rozetler, oruç, yemek/spor kayıtları ve API anahtarını sıfırlar."
                        } else {
                            "Wipes profile, onboarding, program dates, custom exercises, history, badges, fasting, logs, and API key."
                        },
                        fontSize = 11.5.sp,
                        color = palette.textSecondary
                    )
                    OutlinedButton(
                        onClick = { showTempResetDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, palette.ink.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("settings_temp_full_reset_btn")
                    ) {
                        Text(
                            text = if (isTr) "Uygulamayı Sıfırla (Geçici Test - Yayın Öncesi Kaldırılacak)"
                            else "Reset App (Temp Test - Remove Before Publish)",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.ink
                        )
                    }
                }
            }
        }
        // TEMP_TEST_RESET_END

        MandatoryWarningBox(text = strings.warningBox)
    }

    // TEMP_TEST_RESET_START
    if (showTempResetDialog && ENABLE_TEMP_TEST_RESET) {
        AlertDialog(
            onDismissRequest = { showTempResetDialog = false },
            containerColor = palette.surface,
            title = {
                Text(
                    text = if (isTr) "Tüm veriler sıfırlansın mı?" else "Reset entire app?",
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.ink
                )
            },
            text = {
                Text(
                    text = if (isTr) {
                        "Tüm yerel kayıtlar, hedefler, program ve profil silinecek ve 15 adımlı kurulum baştan açılacak."
                    } else {
                        "All local records, goals, program, and profile will be wiped and onboarding will restart."
                    },
                    color = palette.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showTempResetDialog = false
                        onTempResetEntireApp()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = if (palette.isDark) Color(0xFF0A1410) else Color.White
                    ),
                    modifier = Modifier.testTag("settings_temp_full_reset_confirm_btn")
                ) {
                    Text(if (isTr) "Evet, Sıfırla" else "Yes, Reset", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTempResetDialog = false }) {
                    Text(strings.shoppingCancel, color = palette.textSecondary)
                }
            }
        )
    }
    // TEMP_TEST_RESET_END

    if (showImportDialog) {
        var jsonInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            containerColor = palette.surface,
            title = {
                Text(
                    text = if (isTr) "JSON Yedek Geri Yükle" else "Restore JSON Backup",
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.ink
                )
            },
            text = {
                OutlinedTextField(
                    value = jsonInput,
                    onValueChange = { jsonInput = it },
                    label = { Text(if (isTr) "Yedek JSON metnini yapıştır" else "Paste backup JSON") },
                    maxLines = 6,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_import_json_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (onImportBackupJson(jsonInput.trim())) {
                            showImportDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color.White),
                    modifier = Modifier.testTag("settings_import_json_confirm_btn")
                ) {
                    Text(if (isTr) "Geri Yükle" else "Restore", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) {
                    Text(strings.shoppingCancel, color = palette.textSecondary)
                }
            }
        )
    }

    if (showCalorieDialog) {
        var calText by remember { mutableStateOf(goals.calorieGoal.toString()) }
        var carbText by remember { mutableStateOf(goals.carbGoalG.toString()) }
        var protText by remember { mutableStateOf(goals.proteinGoalG.toString()) }
        var fatText by remember { mutableStateOf(goals.fatGoalG.toString()) }
        AlertDialog(
            onDismissRequest = { showCalorieDialog = false },
            containerColor = FSurfaceWhite,
            title = { Text(strings.editGoalsDialogTitle, fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = calText,
                        onValueChange = { calText = it.filter(Char::isDigit).take(4) },
                        label = { Text(strings.goalCalorieInput) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = carbText,
                        onValueChange = { carbText = it.filter(Char::isDigit).take(3) },
                        label = { Text(strings.goalCarbsInput) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = protText,
                        onValueChange = { protText = it.filter(Char::isDigit).take(3) },
                        label = { Text(strings.goalProteinInput) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = fatText,
                        onValueChange = { fatText = it.filter(Char::isDigit).take(3) },
                        label = { Text(strings.goalFatInput) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveCalorieGoals(
                            calText.toIntOrNull() ?: goals.calorieGoal,
                            carbText.toIntOrNull() ?: goals.carbGoalG,
                            protText.toIntOrNull() ?: goals.proteinGoalG,
                            fatText.toIntOrNull() ?: goals.fatGoalG
                        )
                        showCalorieDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CornflowerBlue, contentColor = Color.White)
                ) { Text(strings.saveBtn, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showCalorieDialog = false }) { Text(strings.shoppingCancel) }
            }
        )
    }

    if (showProfileDialog) {
        var nameText by remember { mutableStateOf(userProfile.name) }
        var weightText by remember { mutableStateOf(userProfile.weightKg.toInt().toString()) }
        var heightText by remember { mutableStateOf(userProfile.heightCm.toString()) }
        var ageText by remember { mutableStateOf(userProfile.age.toString()) }
        var targetText by remember { mutableStateOf(userProfile.targetWeightKg.toInt().toString()) }
        var genderChoice by remember { mutableStateOf(userProfile.gender) }

        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            containerColor = FSurfaceWhite,
            title = {
                Text(
                    text = if (isTr) "Profil ve Vücut Bilgileri" else "Profile & Body Info",
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = nameText,
                        onValueChange = { nameText = it.take(40) },
                        label = { Text(if (isTr) "İsim" else "Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = weightText,
                            onValueChange = { weightText = it.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(5) },
                            label = { Text(if (isTr) "Kilo (kg)" else "Weight") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = targetText,
                            onValueChange = { targetText = it.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(5) },
                            label = { Text(if (isTr) "Hedef (kg)" else "Target") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = heightText,
                            onValueChange = { heightText = it.filter(Char::isDigit).take(3) },
                            label = { Text(if (isTr) "Boy (cm)" else "Height") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = ageText,
                            onValueChange = { ageText = it.filter(Char::isDigit).take(3) },
                            label = { Text(if (isTr) "Yaş" else "Age") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isTr) "Cinsiyet" else "Gender",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = FInkDark
                        )
                        GenderOption.entries.forEach { opt ->
                            val selected = genderChoice == opt
                            Surface(
                                onClick = { genderChoice = opt },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) CornflowerBlue else FSurfaceCard,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = opt.label(settings.language),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Color.White else FInkDark
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = nameText.trim()
                        if (trimmed.isEmpty()) {
                            onToast(
                                if (isTr) "Lütfen isminizi boş bırakmayın."
                                else "Name cannot be empty."
                            )
                            return@Button
                        }
                        val w = weightText.replace(",", ".").toFloatOrNull() ?: userProfile.weightKg
                        val tw = targetText.replace(",", ".").toFloatOrNull() ?: userProfile.targetWeightKg
                        val h = heightText.toIntOrNull() ?: userProfile.heightCm
                        val a = ageText.toIntOrNull() ?: userProfile.age
                        onUpdateProfile(
                            userProfile.copy(
                                name = trimmed,
                                weightKg = w,
                                heightCm = h,
                                age = a,
                                gender = genderChoice,
                                targetWeightKg = tw,
                                isCompleted = true
                            )
                        )
                        showProfileDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CornflowerBlue, contentColor = Color.White)
                ) { Text(strings.saveBtn, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showProfileDialog = false }) { Text(strings.shoppingCancel) }
            }
        )
    }
}

@Composable
private fun PermissionRow(
    title: String,
    desc: String,
    checked: Boolean,
    onToggle: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (checked) Color(0xFFEBF4EE) else FSurfaceCard.copy(alpha = 0.7f))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = FInkDark
            )
            Text(
                text = desc,
                fontSize = 11.sp,
                color = FGrayText
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = CornflowerBlue,
                checkedBorderColor = CornflowerBlue,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFF9EB0A4),
                uncheckedBorderColor = Color(0xFF7B9082)
            ),
            modifier = Modifier
                .semantics { contentDescription = title }
                .testTag(testTag)
        )
    }
}
