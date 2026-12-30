package com.example.ui.screens

import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccessAlarm
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BadgeCategory
import com.example.data.BadgeDefinition
import com.example.data.BadgesCatalog
import com.example.data.GeminiApiService
import com.example.R
import com.example.model.AppLanguage
import com.example.ui.components.CompactGoalChartCard
import com.example.ui.components.ScreenMediaBannerCard
import com.example.ui.components.VGradientCard
import com.example.ui.theme.CornflowerBlue
import com.example.ui.theme.CornflowerLight
import com.example.ui.theme.FGrayMuted
import com.example.ui.theme.FGrayText
import com.example.ui.theme.FInkDark
import com.example.ui.theme.FSurfaceCard
import com.example.ui.theme.FSurfaceWhite
import com.example.ui.theme.GlassBarShadow
import com.example.ui.theme.WaterAzure
import com.example.ui.theme.WaterLight
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val BadgeGold = Color(0xFFC9A25B)
private val BadgeGoldLight = Color(0xFFF8F1E1)
private val BadgeNavyDark = Color(0xFF124530)
private val BadgeNavyMid = Color(0xFF267452)
private val GrayscaleFilter: ColorFilter = ColorFilter.colorMatrix(
    ColorMatrix().apply { setToSaturation(0f) }
)

@Composable
fun BadgesScreen(
    unlockedBadges: Map<Int, Long>,
    language: AppLanguage,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    var selectedCategory by remember { mutableStateOf(BadgeCategory.ALL) }
    var inspectedBadge by remember { mutableStateOf<BadgeDefinition?>(null) }

    // Clean TTS speaker (symbol-free Turkish / English)
    var ttsReady by remember { mutableStateOf(false) }
    var speaking by remember { mutableStateOf(false) }
    val tts = remember(context) {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { status ->
            mainHandler.post {
                if (status == TextToSpeech.SUCCESS) {
                    instance?.language = if (language == AppLanguage.TR) Locale("tr", "TR") else Locale.US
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

    LaunchedEffect(language, ttsReady) {
        if (ttsReady) {
            tts.language = if (language == AppLanguage.TR) Locale("tr", "TR") else Locale.US
        }
    }

    DisposableEffect(tts) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    fun speakBadge(badge: BadgeDefinition, isUnlocked: Boolean) {
        if (!ttsReady) {
            onToast(if (language == AppLanguage.TR) "Sesli okuma kullanılamıyor." else "Speech unavailable.")
            return
        }
        if (speaking) {
            tts.stop()
            speaking = false
            return
        }
        val statusText = if (isUnlocked) {
            "Bu rozeti kazandınız."
        } else {
            "Bu rozet henüz açılmadı."
        }
        val raw = "${badge.id} numaralı rozet. ${badge.title}. $statusText Koşul: ${badge.condition}"
        val cleanSpeech = GeminiApiService.cleanForTts(raw)
        tts.speak(cleanSpeech, TextToSpeech.QUEUE_FLUSH, null, "badge_${badge.id}")
    }

    val unlockedCount = unlockedBadges.size
    val totalCount = BadgesCatalog.ALL_BADGES.size
    val progressRatio = (unlockedCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)

    // Always sorted strictly by badge number (1..40)
    val filteredBadges = remember(selectedCategory) {
        BadgesCatalog.ALL_BADGES
            .filter { selectedCategory == BadgeCategory.ALL || it.category == selectedCategory }
            .sortedBy { it.id }
    }
    val badgeRows = remember(filteredBadges) { filteredBadges.chunked(3) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 136.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 0. Editorial visual banner + category mastery chart
        item {
            ScreenMediaBannerCard(
                mediaSlot = "screen_badges",
                drawableRes = R.drawable.img_banner_badges_1798478794342,
                title = if (language == AppLanguage.TR) "F Gallery • 60 Rozet" else "F Gallery • 60 Badges",
                subtitle = if (language == AppLanguage.TR) "Açılanlar renkli, kilitliler siyah beyaz görünür" else "Unlocked in color, locked in grayscale",
                metricLabel = "$unlockedCount / $totalCount",
                progressRatio = progressRatio
            )
        }
        item {
            val chartBars = remember(unlockedBadges) {
                listOf(
                    BadgeCategory.MEAL to "Yemek",
                    BadgeCategory.SPORT to "Spor",
                    BadgeCategory.FASTING to "Oruç",
                    BadgeCategory.WATER to "Su",
                    BadgeCategory.STREAK to "Seri",
                    BadgeCategory.SPECIAL to "Özel"
                ).map { (cat, label) ->
                    val allCat = BadgesCatalog.ALL_BADGES.filter { it.category == cat }
                    val done = allCat.count { unlockedBadges.containsKey(it.id) }
                    val ratio = if (allCat.isEmpty()) 0f else done.toFloat() / allCat.size.toFloat()
                    label to ratio
                }
            }
            CompactGoalChartCard(
                title = if (language == AppLanguage.TR) "Kategori İlerlemesi" else "Category Progress",
                subtitle = "%${(progressRatio * 100).toInt()}",
                bars = chartBars
            )
        }

        // 1. Header Progress Summary Card
        item {
            VGradientCard(
                brush = Brush.horizontalGradient(listOf(Color(0xFFECF6F0), BadgeGoldLight)),
                borderColor = BadgeGold.copy(alpha = 0.45f),
                cornerRadius = 24.dp,
                padding = 18.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (language == AppLanguage.TR) "Başarı Rozetleri" else "Achievement Badges",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = FInkDark
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = if (language == AppLanguage.TR)
                                "Açılanlar renkli, kilitliler siyah beyaz görünür"
                            else
                                "Unlocked in color, locked in grayscale",
                            fontSize = 12.sp,
                            color = FGrayText
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = FSurfaceWhite,
                        border = BorderStroke(1.2.dp, BadgeGold.copy(alpha = 0.65f)),
                        shadowElevation = 2.dp,
                        modifier = Modifier.testTag("badges_counter_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.WorkspacePremium,
                                contentDescription = null,
                                tint = BadgeGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "$unlockedCount / $totalCount",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = FInkDark
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.8f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressRatio)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(Brush.horizontalGradient(listOf(CornflowerBlue, WaterAzure, BadgeGold)))
                    )
                }
            }
        }

        // 2. Category Filter Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                BadgeCategory.entries.forEach { cat ->
                    val isSelected = selectedCategory == cat
                    val label = if (language == AppLanguage.TR) cat.labelTr else cat.labelEn
                    Surface(
                        onClick = { selectedCategory = cat },
                        shape = CircleShape,
                        color = if (isSelected) CornflowerBlue else FSurfaceWhite,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) CornflowerBlue else Color(0xFFE2E6ED)
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("badge_filter_${cat.name.lowercase()}")
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else FGrayText,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                    }
                }
            }
        }

        // 3. Sorted 3-Column Badge Grid (1..40 strictly in numeric order)
        items(badgeRows, key = { row -> row.first().id }) { rowBadges ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowBadges.forEach { badge ->
                    val unlockedTs = unlockedBadges[badge.id]
                    BadgeGridCard(
                        badge = badge,
                        isUnlocked = unlockedTs != null,
                        onClick = { inspectedBadge = badge },
                        modifier = Modifier.weight(1f)
                    )
                }
                // Fill remaining columns to keep cards equal width
                repeat(3 - rowBadges.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }

    inspectedBadge?.let { badge ->
        val unlockedTs = unlockedBadges[badge.id]
        val isUnlocked = unlockedTs != null
        val earnedDateLabel = unlockedTs?.let {
            SimpleDateFormat("d MMMM yyyy HH:mm", Locale("tr", "TR")).format(Date(it))
        }
        AlertDialog(
            onDismissRequest = {
                if (speaking) {
                    tts.stop()
                    speaking = false
                }
                inspectedBadge = null
            },
            containerColor = FSurfaceWhite,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (isUnlocked) BadgeGoldLight else FSurfaceCard
                    ) {
                        Text(
                            text = "${badge.id}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isUnlocked) Color(0xFF9A6B16) else FGrayMuted,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = badge.title,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FInkDark
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BadgeMedallionVisual(
                        badge = badge,
                        isUnlocked = isUnlocked,
                        size = 108.dp
                    )
                    Surface(
                        shape = CircleShape,
                        color = if (isUnlocked) WaterLight else FSurfaceCard
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = if (isUnlocked) Icons.Filled.Check else Icons.Filled.Lock,
                                contentDescription = null,
                                tint = if (isUnlocked) CornflowerBlue else FGrayMuted,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isUnlocked) "Kazanıldı" else "Henüz kilitli",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isUnlocked) CornflowerBlue else FGrayText
                            )
                        }
                    }
                    Text(
                        text = badge.condition,
                        fontSize = 13.sp,
                        color = FInkDark,
                        textAlign = TextAlign.Center,
                        lineHeight = 19.sp
                    )
                    if (earnedDateLabel != null) {
                        Text(
                            text = "Tarih: $earnedDateLabel",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = FGrayMuted
                        )
                    }
                    Button(
                        onClick = { speakBadge(badge, isUnlocked) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (speaking) FInkDark else CornflowerLight,
                            contentColor = if (speaking) Color.White else CornflowerBlue
                        ),
                        modifier = Modifier.testTag("badge_tts_btn")
                    ) {
                        Icon(
                            imageVector = if (speaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (speaking) "Durdur" else "Sesli Oku",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (speaking) {
                            tts.stop()
                            speaking = false
                        }
                        inspectedBadge = null
                    }
                ) {
                    Text("Kapat", fontWeight = FontWeight.Bold, color = CornflowerBlue)
                }
            }
        )
    }
}

@Composable
private fun BadgeGridCard(
    badge: BadgeDefinition,
    isUnlocked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(18.dp)
    val cardBg = if (isUnlocked) FSurfaceWhite else Color(0xFFF0F2F5)
    val borderBrush = if (isUnlocked) {
        Brush.linearGradient(listOf(CornflowerBlue.copy(alpha = 0.7f), BadgeGold.copy(alpha = 0.85f)))
    } else {
        Brush.linearGradient(listOf(Color(0xFFE0E4EA), Color(0xFFD5DAE3)))
    }

    Column(
        modifier = modifier
            .shadow(
                elevation = if (isUnlocked) 4.dp else 1.dp,
                shape = cardShape,
                ambientColor = GlassBarShadow,
                spotColor = GlassBarShadow
            )
            .clip(cardShape)
            .background(cardBg)
            .border(if (isUnlocked) 1.4.dp else 0.8.dp, borderBrush, cardShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 9.dp)
            .testTag("badge_card_${badge.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top row: badge number + unlocked check or subtle lock dot
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${badge.id}",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (isUnlocked) CornflowerBlue else FGrayMuted
            )
            Box(
                modifier = Modifier
                    .size(15.dp)
                    .clip(CircleShape)
                    .background(if (isUnlocked) BadgeGold else Color(0xFFD8DCE4)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isUnlocked) Icons.Filled.Check else Icons.Filled.Lock,
                    contentDescription = if (isUnlocked) "Kazanıldı" else "Kilitli",
                    tint = Color.White,
                    modifier = Modifier.size(9.dp)
                )
            }
        }

        Spacer(Modifier.height(3.dp))

        BadgeMedallionVisual(
            badge = badge,
            isUnlocked = isUnlocked,
            size = 68.dp
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = badge.title,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (isUnlocked) FInkDark else Color(0xFF6B7280),
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 13.sp,
            modifier = Modifier.height(27.dp)
        )
        Text(
            text = badge.shortDesc,
            fontSize = 9.5.sp,
            color = if (isUnlocked) FGrayText else FGrayMuted,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 11.5.sp
        )
    }
}

@Composable
private fun BadgeMedallionVisual(
    badge: BadgeDefinition,
    isUnlocked: Boolean,
    size: Dp
) {
    if (badge.drawableResId != null) {
        // Badges 21-40: real extracted medallion artwork!
        // Unlocked -> full normal vibrant color; Locked -> grayscale (black & white)!
        Image(
            painter = painterResource(id = badge.drawableResId),
            contentDescription = badge.title,
            contentScale = ContentScale.Fit,
            colorFilter = if (isUnlocked) null else GrayscaleFilter,
            modifier = Modifier
                .size(size)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(14.dp))
                .alpha(if (isUnlocked) 1f else 0.78f)
        )
    } else {
        // Badges 1-20: matching cohesive blue-and-gold circular medallion emblems
        // Unlocked -> vibrant navy/blue/gold; Locked -> grayscale slate!
        val outerRingBrush = if (isUnlocked) {
            if (badge.id in listOf(8, 11, 14, 18, 20)) {
                Brush.linearGradient(listOf(Color(0xFFF3C969), BadgeGold, Color(0xFFB88424)))
            } else {
                Brush.linearGradient(listOf(Color(0xFF9EC5F8), CornflowerBlue, BadgeNavyMid))
            }
        } else {
            Brush.linearGradient(listOf(Color(0xFFCBD0D8), Color(0xFF9CA3AF)))
        }
        val innerFillBrush = if (isUnlocked) {
            Brush.radialGradient(listOf(WaterAzure, BadgeNavyMid, BadgeNavyDark))
        } else {
            Brush.radialGradient(listOf(Color(0xFFB0B7C3), Color(0xFF7D8592), Color(0xFF5D6470)))
        }
        val iconTint = if (isUnlocked) {
            if (badge.id in listOf(3, 8, 10, 11, 12, 18, 20)) BadgeGoldLight else Color.White
        } else {
            Color(0xFFE5E7EB)
        }

        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(outerRingBrush)
                .padding(size * 0.08f)
                .alpha(if (isUnlocked) 1f else 0.8f),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(innerFillBrush),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconForBadgeId(badge.id),
                    contentDescription = badge.title,
                    tint = iconTint,
                    modifier = Modifier.size(size * 0.44f)
                )
            }
        }
    }
}

private fun iconForBadgeId(id: Int): ImageVector = when (id) {
    1 -> Icons.Filled.Restaurant
    2 -> Icons.Filled.QrCodeScanner
    3 -> Icons.Filled.Balance
    4 -> Icons.Filled.Egg
    5 -> Icons.Filled.Verified
    6 -> Icons.Filled.ListAlt
    7 -> Icons.Filled.EmojiEvents
    8 -> Icons.Filled.WorkspacePremium
    9 -> Icons.AutoMirrored.Filled.DirectionsRun
    10 -> Icons.Filled.LocalFireDepartment
    11 -> Icons.Filled.LocalFireDepartment
    12 -> Icons.Filled.Speed
    13 -> Icons.Filled.DirectionsBike
    14 -> Icons.Filled.TrendingDown
    15 -> Icons.Filled.Schedule
    16 -> Icons.Filled.HourglassTop
    17 -> Icons.Filled.AccessAlarm
    18 -> Icons.Filled.Bedtime
    19 -> Icons.Filled.NightlightRound
    20 -> Icons.Filled.Link
    41 -> Icons.Filled.Link
    42 -> Icons.Filled.Verified
    43 -> Icons.Filled.AccessAlarm
    44 -> Icons.Filled.HourglassTop
    45 -> Icons.Filled.LocalFireDepartment
    46 -> Icons.Filled.ListAlt
    47 -> Icons.Filled.Bedtime
    48 -> Icons.Filled.FitnessCenter
    49 -> Icons.AutoMirrored.Filled.DirectionsRun
    50 -> Icons.Filled.Lock
    51 -> Icons.Filled.Check
    52 -> Icons.Filled.Verified
    53 -> Icons.Filled.WorkspacePremium
    54 -> Icons.Filled.NightlightRound
    55 -> Icons.Filled.Schedule
    56 -> Icons.Filled.Balance
    57 -> Icons.Filled.ListAlt
    58 -> Icons.Filled.Speed
    59 -> Icons.Filled.TrendingDown
    60 -> Icons.Filled.EmojiEvents
    else -> Icons.Filled.FitnessCenter
}
