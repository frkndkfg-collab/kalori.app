package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.UserProfile
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.LocalFKaloriPalette

// Outer logo/icon colors ONLY (inner screens stay untouched)
private val QaMealGreen = Color(0xFF16A34A)
private val QaLabelTurquoise = Color(0xFF0D9488)
private val QaWaterBlue = Color(0xFF0284C7)
private val QaFastingPurple = Color(0xFF7C3AED)
private val QaSportCobalt = Color(0xFF2563EB)
private val QaWeightAmber = Color(0xFFD97706)
private val QaListSage = Color(0xFF65A30D)
private val QaPantryTeal = Color(0xFF0F766E)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAddSheet(
    strings: AppStrings,
    language: AppLanguage,
    marketModuleEnabled: Boolean,
    profile: UserProfile,
    calorieDoneToday: Boolean,
    workoutDoneToday: Boolean,
    onDismiss: () -> Unit,
    onOpenProgram: () -> Unit,
    onScanMeal: () -> Unit,
    onScanLabel: () -> Unit,
    onOpenFasting: () -> Unit,
    onAddWater250: () -> Unit,
    onOpenFitness: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenList: () -> Unit,
    onOpenPantry: () -> Unit = onOpenList,
    onOpenMarket: () -> Unit,
    onOpenBodyScan: () -> Unit = {},
    onOpenRecipes: () -> Unit = {}
) {
    val palette = LocalFKaloriPalette.current
    val isTr = language == AppLanguage.TR
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = strings.quickAddTitle,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = palette.ink
            )

            // Active Program & Quick Day Completion Strip
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = palette.accentContainer,
                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.25f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onDismiss()
                        onOpenProgram()
                    }
                    .testTag("quick_add_program_strip")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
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
                                imageVector = Icons.Filled.CalendarMonth,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (isTr) {
                                    "Aktif Program (${profile.programTotalDays} gün)"
                                } else {
                                    "Active Program (${profile.programTotalDays} days)"
                                },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.ink
                            )
                        }
                        Text(
                            text = if (isTr) "Tümünü Gör" else "View All",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.accent
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickProgramStatusPill(
                            label = if (isTr) {
                                if (calorieDoneToday) "Kalori Tamam" else "Kalori Bekliyor"
                            } else {
                                if (calorieDoneToday) "Cal Done" else "Cal Pending"
                            },
                            done = calorieDoneToday,
                            testTag = "quick_add_status_calorie",
                            onClick = { onDismiss(); onOpenProgram() },
                            modifier = Modifier.weight(1f)
                        )
                        QuickProgramStatusPill(
                            label = if (isTr) {
                                if (workoutDoneToday) "Spor Tamam" else "Spor Bekliyor"
                            } else {
                                if (workoutDoneToday) "Sport Done" else "Sport Pending"
                            },
                            done = workoutDoneToday,
                            testTag = "quick_add_status_workout",
                            onClick = { onDismiss(); onOpenFitness() },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickAddTile(
                    title = strings.quickAddPhotoMeal,
                    icon = Icons.Filled.CameraAlt,
                    bg = palette.surfaceCard,
                    tint = QaMealGreen,
                    ink = palette.ink,
                    surface = palette.surface,
                    testTag = "quick_add_meal",
                    onClick = { onDismiss(); onScanMeal() },
                    modifier = Modifier.weight(1f)
                )
                QuickAddTile(
                    title = strings.quickAddLabel,
                    icon = Icons.Filled.QrCodeScanner,
                    bg = palette.surfaceCard,
                    tint = QaLabelTurquoise,
                    ink = palette.ink,
                    surface = palette.surface,
                    testTag = "quick_add_label",
                    onClick = { onDismiss(); onScanLabel() },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickAddTile(
                    title = strings.quickAddWater,
                    icon = Icons.Filled.WaterDrop,
                    bg = palette.surfaceCard,
                    tint = QaWaterBlue,
                    ink = palette.ink,
                    surface = palette.surface,
                    testTag = "quick_add_water",
                    onClick = { onDismiss(); onAddWater250() },
                    modifier = Modifier.weight(1f)
                )
                QuickAddTile(
                    title = strings.quickAddFasting,
                    icon = Icons.Filled.Schedule,
                    bg = palette.surfaceCard,
                    tint = QaFastingPurple,
                    ink = palette.ink,
                    surface = palette.surface,
                    testTag = "quick_add_fasting",
                    onClick = { onDismiss(); onOpenFasting() },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickAddTile(
                    title = strings.quickAddWorkout,
                    icon = Icons.Filled.FitnessCenter,
                    bg = palette.surfaceCard,
                    tint = QaSportCobalt,
                    ink = palette.ink,
                    surface = palette.surface,
                    testTag = "quick_add_workout",
                    onClick = { onDismiss(); onOpenFitness() },
                    modifier = Modifier.weight(1f)
                )
                QuickAddTile(
                    title = strings.quickAddWeight,
                    icon = Icons.Filled.MonitorWeight,
                    bg = palette.surfaceCard,
                    tint = QaWeightAmber,
                    ink = palette.ink,
                    surface = palette.surface,
                    testTag = "quick_add_weight",
                    onClick = { onDismiss(); onOpenProgress() },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickAddTile(
                    title = strings.quickAddShoppingList,
                    icon = Icons.Filled.Checklist,
                    bg = palette.surfaceCard,
                    tint = QaListSage,
                    ink = palette.ink,
                    surface = palette.surface,
                    testTag = "quick_add_list",
                    onClick = { onDismiss(); onOpenList() },
                    modifier = Modifier.weight(1f)
                )
                QuickAddTile(
                    title = when (language) {
                        AppLanguage.TR -> "Dolap"
                        AppLanguage.AR -> "المخزن"
                        AppLanguage.JA -> "パントリー"
                        AppLanguage.ZH -> "食材库"
                        AppLanguage.RU -> "Кладовая"
                        else -> "Pantry"
                    },
                    icon = Icons.Filled.Kitchen,
                    bg = palette.surfaceCard,
                    tint = QaPantryTeal,
                    ink = palette.ink,
                    surface = palette.surface,
                    testTag = "quick_add_pantry",
                    onClick = { onDismiss(); onOpenPantry() },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (marketModuleEnabled) {
                    QuickAddTile(
                        title = strings.navMarket,
                        icon = Icons.Filled.Storefront,
                        bg = palette.accentContainer,
                        tint = palette.accent,
                        ink = palette.ink,
                        surface = palette.surface,
                        testTag = "quick_add_market",
                        onClick = { onDismiss(); onOpenMarket() },
                        modifier = Modifier.weight(1f)
                    )
                }
                QuickAddTile(
                    title = when (language) {
                        AppLanguage.TR -> "AI Vücut Taraması"
                        AppLanguage.AR -> "مسح الجسم"
                        AppLanguage.JA -> "AIボディスキャン"
                        AppLanguage.ZH -> "AI 体态扫描"
                        AppLanguage.RU -> "AI Скан тела"
                        else -> "AI Body Scan"
                    },
                    icon = Icons.Filled.AccessibilityNew,
                    bg = palette.accentContainer,
                    tint = palette.accent,
                    ink = palette.ink,
                    surface = palette.surface,
                    testTag = "quick_add_body_scan",
                    onClick = { onDismiss(); onOpenBodyScan() },
                    modifier = Modifier.weight(1f)
                )
            }

            // Clean "Tarifler" button replacing embedded table -> opens Full-Screen Recipes Mode
            QuickAddTile(
                title = when (language) {
                    AppLanguage.TR -> "Tarifler"
                    AppLanguage.AR -> "الوصفات"
                    AppLanguage.JA -> "レシピ"
                    AppLanguage.ZH -> "食谱"
                    AppLanguage.RU -> "Рецепты"
                    else -> "Recipes"
                },
                icon = Icons.Filled.Restaurant,
                bg = palette.accentContainer,
                tint = QaMealGreen,
                ink = palette.ink,
                surface = palette.surface,
                testTag = "quick_add_recipes_btn",
                onClick = { onDismiss(); onOpenRecipes() },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun QuickProgramStatusPill(
    label: String,
    done: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFKaloriPalette.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (done) palette.ink else palette.surface,
        border = BorderStroke(1.dp, if (done) palette.ink else palette.border),
        modifier = modifier
            .height(48.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (done) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = palette.surface,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.size(4.dp))
            }
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (done) palette.surface else palette.ink,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun QuickAddTile(
    title: String,
    icon: ImageVector,
    bg: Color,
    tint: Color,
    ink: Color,
    surface: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(surface),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
        }
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            color = ink
        )
    }
}
