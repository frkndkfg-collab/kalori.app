package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ApiConnectionTestResult
import com.example.data.GeminiApiService
import com.example.model.AppLanguage
import com.example.ui.theme.LocalFKaloriPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

const val MANDATORY_STARTUP_WARNING_TEXT =
    "Bu uygulama kişisel hedef ve günlük takip içindir; tıbbi teşhis veya tedavi yerine geçmez. Yapay zeka özellikleri için kendi API anahtarınızı bağlayabilir, bağlamazsanız yerel planlayıcı ile devam edebilirsiniz. Devam etmeden önce kişisel sağlık durumunuzu göz önünde bulundurun."

const val AI_STUDIO_KEY_URL = "https://aistudio.google.com/apikey"
const val YOUTUBE_KEY_GUIDE_URL = "https://www.youtube.com/results?search_query=gemini+api+key+nasil+alinir"

/**
 * Reusable zero-red screen banner card with a stable `mediaSlot` identifier
 * so future custom illustrations or videos can be swapped cleanly per screen.
 */
@Composable
fun ScreenMediaBannerCard(
    mediaSlot: String,
    drawableRes: Int,
    title: String,
    subtitle: String,
    metricLabel: String? = null,
    progressRatio: Float? = null,
    animateSubtleZoom: Boolean = true,
    modifier: Modifier = Modifier
) {
    val palette = LocalFKaloriPalette.current
    val inf = rememberInfiniteTransition(label = "banner_zoom_$mediaSlot")
    val scale by inf.animateFloat(
        initialValue = 1.0f,
        targetValue = if (animateSubtleZoom) 1.04f else 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "banner_scale"
    )

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("media_banner_$mediaSlot")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                    .background(palette.surfaceCard)
            ) {
                Image(
                    painter = painterResource(id = drawableRes),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Transparent,
                                    Color(0xFF0E1712).copy(alpha = if (palette.isDark) 0.72f else 0.48f)
                                )
                            )
                        )
                )
                if (!metricLabel.isNullOrBlank()) {
                    Surface(
                        shape = CircleShape,
                        color = palette.accent.copy(alpha = 0.94f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = metricLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = subtitle,
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
            if (progressRatio != null) {
                val clamped = progressRatio.coerceIn(0f, 1f)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(7.dp)
                            .clip(CircleShape)
                            .background(palette.surfaceCard)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(clamped)
                                .height(7.dp)
                                .clip(CircleShape)
                                .background(palette.accent)
                        )
                    }
                    Text(
                        text = "%${(clamped * 100).toInt()}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.accent
                    )
                }
            }
        }
    }
}

/**
 * Clean minimal zero-red bar chart for target/progress overview inside any screen.
 */
@Composable
fun CompactGoalChartCard(
    title: String,
    subtitle: String,
    bars: List<Pair<String, Float>>,
    accentColor: Color? = null,
    barColors: List<Color>? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalFKaloriPalette.current
    val fill = accentColor ?: palette.accent
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier.fillMaxWidth()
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
                    text = title,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.ink
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = fill
                )
            }
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                if (bars.isEmpty()) return@Canvas
                val gap = 10.dp.toPx()
                val totalGap = gap * (bars.size - 1)
                val barW = ((size.width - totalGap) / bars.size).coerceAtLeast(8f)
                bars.forEachIndexed { idx, (_, rawRatio) ->
                    val r = rawRatio.coerceIn(0.08f, 1f)
                    val x = idx * (barW + gap)
                    val barColor = barColors?.getOrNull(idx) ?: fill
                    drawRoundRect(
                        color = palette.surfaceCard,
                        topLeft = Offset(x, 0f),
                        size = Size(barW, size.height),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    val h = size.height * r
                    drawRoundRect(
                        color = if (rawRatio >= 0.85f) barColor else barColor.copy(alpha = 0.82f),
                        topLeft = Offset(x, size.height - h),
                        size = Size(barW, h),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                bars.forEach { (label, _) ->
                    Text(
                        text = label,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

/**
 * Reusable BYOK Gemini API Key Card with:
 * - Strict trim() sanitization & endpoint validator
 * - Expandable "Nasıl alırım?" guide (steps, copy link, AI Studio link, YouTube guide)
 * - Instant "Bağlantıyı Test Et" button showing readable error codes (no raw broken URL)
 * - Optional "Şimdilik Atla" button
 */
@Composable
fun ByokApiKeyCard(
    apiKeyDraft: String,
    onApiKeyChange: (String) -> Unit,
    language: AppLanguage,
    title: String? = null,
    subtitle: String? = null,
    showSaveButton: Boolean = false,
    showSkipButton: Boolean = false,
    onSave: ((String) -> Unit)? = null,
    onSkip: (() -> Unit)? = null,
    onTestSuccess: (() -> Unit)? = null,
    onToast: (String) -> Unit = {},
    testTagPrefix: String = "byok",
    modifier: Modifier = Modifier
) {
    val palette = LocalFKaloriPalette.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val isTr = language == AppLanguage.TR

    var showKey by remember { mutableStateOf(false) }
    var guideExpanded by remember { mutableStateOf(false) }
    var testing by remember { mutableStateOf(false) }
    var testResult by remember { mutableStateOf<ApiConnectionTestResult?>(null) }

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

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = palette.surfaceCard,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Key, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                    Text(
                        text = title ?: if (isTr) "Gemini API Anahtarı (Opsiyonel)" else "Gemini API Key (Optional)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.ink
                    )
                }
                TextButton(
                    onClick = { guideExpanded = !guideExpanded },
                    modifier = Modifier.testTag("${testTagPrefix}_guide_toggle")
                ) {
                    Text(
                        text = if (isTr) "Nasıl alırım?" else "How to get?",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.accent
                    )
                    Icon(
                        imageVector = if (guideExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Text(
                text = subtitle ?: if (isTr) {
                    "Kendi anahtarını bağlarsan canlı yapay zeka açılır. Bağlamazsan yerel kural tabanlı planlayıcı devreye girer."
                } else {
                    "Connect your own key for live AI. Without a key, the local rule-based planner runs smoothly."
                },
                fontSize = 11.sp,
                lineHeight = 16.sp,
                color = palette.textSecondary
            )

            AnimatedVisibility(visible = guideExpanded) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.accentContainer.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isTr) {
                                "1. Google AI Studio bağlantısını aç.\n2. Create API key düğmesine bas.\n3. Oluşan anahtarı kopyala ve aşağıdaki alana yapıştır.\n4. Bağlantıyı Test Et ile doğrula."
                            } else {
                                "1. Open Google AI Studio.\n2. Click Create API key.\n3. Copy the full key and paste it below.\n4. Tap Test Connection to verify."
                            },
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = palette.ink
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(AI_STUDIO_KEY_URL))
                                    onToast(if (isTr) "Bağlantı panoya kopyalandı." else "Link copied to clipboard.")
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (isTr) "Linki Kopyala" else "Copy Link", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(AI_STUDIO_KEY_URL)))
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (isTr) "AI Studio" else "Open", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(YOUTUBE_KEY_GUIDE_URL)))
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isTr) "YouTube Video Rehberi" else "YouTube Video Guide", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            OutlinedTextField(
                value = apiKeyDraft,
                onValueChange = {
                    testResult = null
                    onApiKeyChange(it.trim())
                },
                label = { Text(if (isTr) "API Anahtarı" else "API Key") },
                singleLine = true,
                visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showKey = !showKey }) {
                        Icon(
                            imageVector = if (showKey) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = if (showKey) "Hide key" else "Show key",
                            tint = palette.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                },
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("${testTagPrefix}_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        if (testing) return@OutlinedButton
                        val clean = GeminiApiService.sanitizeApiKey(apiKeyDraft)
                        onApiKeyChange(clean)
                        testing = true
                        testResult = null
                        scope.launch {
                            val res = GeminiApiService.testApiKeyConnection(clean, language)
                            testing = false
                            testResult = res
                            if (res.success) {
                                onTestSuccess?.invoke()
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, palette.accent),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("${testTagPrefix}_test_btn")
                ) {
                    if (testing) {
                        CircularProgressIndicator(
                            color = palette.accent,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        text = if (isTr) "Bağlantıyı Test Et" else "Test Connection",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.accent,
                        maxLines = 1
                    )
                }

                if (showSaveButton && onSave != null) {
                    Button(
                        onClick = {
                            val clean = GeminiApiService.sanitizeApiKey(apiKeyDraft)
                            onApiKeyChange(clean)
                            onSave(clean)
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = if (palette.isDark) Color(0xFF0A1410) else Color.White
                        ),
                        modifier = Modifier
                            .weight(0.9f)
                            .height(48.dp)
                            .testTag("${testTagPrefix}_save_btn")
                    ) {
                        Text(if (isTr) "Kaydet" else "Save", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            testResult?.let { res ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (res.success) palette.accentContainer else palette.surface,
                    border = BorderStroke(
                        1.dp,
                        if (res.success) palette.accent else palette.ink.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("${testTagPrefix}_test_result")
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (res.success) Icons.Filled.Check else Icons.Filled.HealthAndSafety,
                            contentDescription = null,
                            tint = if (res.success) palette.accent else palette.ink,
                            modifier = Modifier.size(16.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            if (!res.errorCode.isNullOrBlank()) {
                                Text(
                                    text = if (res.success) "Durum: OK" else "Kod: ${res.errorCode}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (res.success) palette.accent else palette.ink
                                )
                            }
                            Text(
                                text = res.message,
                                fontSize = 11.sp,
                                color = palette.textSecondary,
                                lineHeight = 15.sp
                            )
                        }
                    }
                }
            }

            if (showSkipButton && onSkip != null) {
                TextButton(
                    onClick = onSkip,
                    modifier = Modifier
                        .align(Alignment.End)
                        .testTag("${testTagPrefix}_skip_btn")
                ) {
                    Text(
                        text = if (isTr) "Şimdilik Atla" else "Skip for now",
                        fontWeight = FontWeight.Bold,
                        color = palette.textSecondary
                    )
                }
            }
        }
    }
}

/**
 * Timed Startup Warning Screen (5-10 seconds configurable, default 10s).
 * Includes the exact disclaimer text, a visual banner, a quick BYOK API key entry
 * with "Şimdilik Atla", and a Continue button locked until countdown finishes.
 */
@Composable
fun TimedWarningGateScreen(
    language: AppLanguage,
    initialApiKey: String,
    defaultCountdownSeconds: Int = 10,
    onSaveApiKey: (String) -> Unit,
    onProceed: () -> Unit,
    onToast: (String) -> Unit
) {
    val palette = LocalFKaloriPalette.current
    val isTr = language == AppLanguage.TR
    var selectedDuration by remember { mutableIntStateOf(defaultCountdownSeconds.coerceIn(5, 10)) }
    var secondsLeft by remember(selectedDuration) { mutableIntStateOf(selectedDuration) }
    var apiKeyDraft by remember { mutableStateOf(initialApiKey) }

    LaunchedEffect(selectedDuration) {
        secondsLeft = selectedDuration
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        }
    }

    val isUnlocked = secondsLeft <= 0
    val ringProgress = ((selectedDuration - secondsLeft).toFloat() / selectedDuration.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ScreenMediaBannerCard(
                    mediaSlot = "screen_warning_welcome",
                    drawableRes = R.drawable.img_banner_welcome_analysis_1798478795205,
                    title = if (isTr) "F Kalori'ye Hoş Geldin" else "Welcome to F Kalori",
                    subtitle = if (isTr) "Kişisel hedef ve günlük denge rehberin" else "Your personal goal and daily balance guide",
                    metricLabel = if (isUnlocked) (if (isTr) "Hazır" else "Ready") else "$secondsLeft sn",
                    progressRatio = ringProgress
                )

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = palette.surface,
                    border = BorderStroke(1.2.dp, palette.accent.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("timed_warning_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(44.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawCircle(
                                        color = palette.accentContainer,
                                        style = Stroke(width = 5.dp.toPx())
                                    )
                                    drawArc(
                                        color = palette.accent,
                                        startAngle = -90f,
                                        sweepAngle = 360f * ringProgress,
                                        useCenter = false,
                                        style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                }
                                Text(
                                    text = if (isUnlocked) "✓" else "$secondsLeft",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    color = palette.accent
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isTr) "Önemli Bilgilendirme" else "Important Notice",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = palette.ink
                                )
                                Text(
                                    text = if (isUnlocked) {
                                        if (isTr) "Süre tamamlandı, devam edebilirsin." else "Countdown complete, you may continue."
                                    } else {
                                        if (isTr) "Devam etmek için lütfen $secondsLeft saniye oku." else "Please wait $secondsLeft seconds before continuing."
                                    },
                                    fontSize = 11.sp,
                                    color = palette.textSecondary
                                )
                            }
                        }

                        Text(
                            text = MANDATORY_STARTUP_WARNING_TEXT,
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Medium,
                            color = palette.ink
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (isTr) "Okuma kilidi:" else "Timer:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textSecondary
                            )
                            listOf(5, 10).forEach { sec ->
                                val selected = selectedDuration == sec
                                Surface(
                                    onClick = { selectedDuration = sec },
                                    shape = CircleShape,
                                    color = if (selected) palette.accent else palette.surfaceCard,
                                    border = BorderStroke(1.dp, if (selected) palette.accent else palette.border),
                                    modifier = Modifier
                                        .height(34.dp)
                                        .clickable { selectedDuration = sec }
                                        .testTag("warning_timer_${sec}s")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp)
                                    ) {
                                        Text(
                                            text = "$sec sn",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) Color.White else palette.ink
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Quick API Key entry on initial start screen + "Şimdilik Atla"
                ByokApiKeyCard(
                    apiKeyDraft = apiKeyDraft,
                    onApiKeyChange = { apiKeyDraft = it },
                    language = language,
                    title = if (isTr) "Hızlı Gemini API Bağlantısı (Opsiyonel)" else "Quick Gemini API Setup (Optional)",
                    subtitle = if (isTr) {
                        "İstersen şimdi API anahtarını bağla ve test et; istemezsen Şimdilik Atla ile yerel planlayıcıda devam et."
                    } else {
                        "Connect and test your API key now, or skip to continue with the local planner."
                    },
                    showSaveButton = true,
                    showSkipButton = true,
                    onSave = {
                        onSaveApiKey(it)
                        onToast(if (isTr) "API anahtarı kaydedildi." else "API key saved.")
                    },
                    onSkip = {
                        apiKeyDraft = ""
                        onSaveApiKey("")
                        onToast(if (isTr) "Yerel planlayıcı ile devam ediliyor." else "Continuing with local planner.")
                    },
                    onToast = onToast,
                    testTagPrefix = "welcome_byok"
                )
            }

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = {
                    if (apiKeyDraft.isNotBlank()) {
                        onSaveApiKey(GeminiApiService.sanitizeApiKey(apiKeyDraft))
                    }
                    onProceed()
                },
                enabled = isUnlocked,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accent,
                    contentColor = if (palette.isDark) Color(0xFF0A1410) else Color.White,
                    disabledContainerColor = palette.surfaceCard,
                    disabledContentColor = palette.textMuted
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("warning_continue_btn")
            ) {
                Text(
                    text = if (isUnlocked) {
                        if (isTr) "Devam" else "Continue"
                    } else {
                        if (isTr) "Devam ($secondsLeft sn)" else "Continue (${secondsLeft}s)"
                    },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                if (isUnlocked) {
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
