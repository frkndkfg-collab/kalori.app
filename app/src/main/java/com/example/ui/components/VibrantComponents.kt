package com.example.ui.components

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.outlined.DirectionsRun
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppTab
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.CornflowerBlue
import com.example.ui.theme.FInkDark
import com.example.ui.theme.FSurfaceCard
import com.example.ui.theme.FSurfaceWhite
import com.example.ui.theme.GlassBarBorder
import com.example.ui.theme.GlassBarFill
import com.example.ui.theme.GlassBarShadow
import com.example.ui.theme.WaterAzure

/**
 * Clean Apple-inspired pure white card with soft subtle shadow and generous rounded corners.
 */
@Composable
fun VCard(
    modifier: Modifier = Modifier,
    containerColor: Color = FSurfaceWhite,
    borderColor: Color = Color(0xFFF0F1F4),
    cornerRadius: Dp = 24.dp,
    padding: Dp = 18.dp,
    shadowElevation: Dp = 4.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = shadowElevation,
                shape = shape,
                ambientColor = GlassBarShadow,
                spotColor = GlassBarShadow
            )
            .clip(shape)
            .background(containerColor)
            .border(0.8.dp, borderColor, shape)
            .padding(padding),
        content = content
    )
}

/**
 * Subtle surface-tinted card matching the clean reference layout.
 */
@Composable
fun VGradientCard(
    brush: Brush,
    borderColor: Color,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    padding: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = shape,
                ambientColor = GlassBarShadow,
                spotColor = GlassBarShadow
            )
            .clip(shape)
            .background(brush)
            .border(0.8.dp, borderColor, shape)
            .padding(padding),
        content = content
    )
}

/**
 * Translucent iPhone-style floating frosted glass bottom bar + right Coral Red (+) circle button,
 * closely matched to the user's reference screenshot.
 */
@Composable
fun FloatingGlassBottomBar(
    currentTab: AppTab,
    strings: AppStrings,
    onSelectTab: (AppTab) -> Unit,
    onQuickAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = buildList {
        add(
            GlassNavItem(
                tab = AppTab.TODAY,
                label = strings.navToday,
                selectedDrawable = R.drawable.ic_apple_nutrition,
                unselectedDrawable = R.drawable.ic_apple_nutrition_outlined,
                accentColor = WaterAzure,
                testTag = "nav_tab_today"
            )
        )
        add(
            GlassNavItem(
                tab = AppTab.FITNESS,
                label = strings.navFitness,
                selectedIcon = Icons.AutoMirrored.Filled.DirectionsRun,
                unselectedIcon = Icons.AutoMirrored.Outlined.DirectionsRun,
                accentColor = CornflowerBlue,
                testTag = "nav_tab_fitness"
            )
        )
        add(
            GlassNavItem(
                tab = AppTab.AI_CHAT,
                label = strings.navCoach,
                selectedIcon = Icons.Filled.ChatBubble,
                unselectedIcon = Icons.Outlined.ChatBubbleOutline,
                accentColor = WaterAzure,
                testTag = "nav_tab_coach"
            )
        )
        add(
            GlassNavItem(
                tab = AppTab.PROGRESS,
                label = strings.navProgress,
                selectedIcon = Icons.Filled.BarChart,
                unselectedIcon = Icons.Outlined.BarChart,
                accentColor = CornflowerBlue,
                testTag = "nav_tab_progress"
            )
        )
        add(
            GlassNavItem(
                tab = AppTab.BADGES,
                label = if (strings.navToday == "Nutrition") "Badges" else "Rozetler",
                selectedIcon = Icons.Filled.WorkspacePremium,
                unselectedIcon = Icons.Outlined.WorkspacePremium,
                accentColor = WaterAzure,
                testTag = "nav_tab_badges"
            )
        )
    }

    val topAlpha = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 0.86f else 0.94f
    val glassBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = topAlpha),
            GlassBarFill
        )
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(start = 14.dp, end = 14.dp, bottom = 12.dp, top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .shadow(
                    elevation = 16.dp,
                    shape = CircleShape,
                    ambientColor = GlassBarShadow,
                    spotColor = GlassBarShadow
                )
                .clip(CircleShape)
                .background(glassBrush)
                .border(1.2.dp, GlassBarBorder, CircleShape)
                .padding(horizontal = 6.dp, vertical = 5.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { item ->
                    GlassTabPill(
                        item = item,
                        isSelected = currentTab == item.tab,
                        onClick = { onSelectTab(item.tab) }
                    )
                }
            }
        }

        // Detached Blue (+) Quick Add Circle
        CoachTourAnchorBox(step = CoachTourStep.SCAN_PHOTO) {
            Surface(
                onClick = onQuickAddClick,
                shape = CircleShape,
                color = WaterAzure,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.6f)),
                shadowElevation = 14.dp,
                modifier = Modifier
                    .size(58.dp)
                    .testTag("nav_quick_add_btn")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = strings.quickAddTitle,
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }
    }
}

private data class GlassNavItem(
    val tab: AppTab,
    val label: String,
    val selectedIcon: ImageVector? = null,
    val unselectedIcon: ImageVector? = null,
    val selectedDrawable: Int? = null,
    val unselectedDrawable: Int? = null,
    val accentColor: Color,
    val testTag: String
)

@Composable
private fun GlassTabPill(
    item: GlassNavItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) FSurfaceCard.copy(alpha = 0.9f) else Color.Transparent,
        label = "glassTabBg"
    )
    val iconColor by animateColorAsState(
        targetValue = if (isSelected) item.accentColor else FInkDark,
        label = "glassTabIcon"
    )
    val labelColor by animateColorAsState(
        targetValue = if (isSelected) item.accentColor else FInkDark,
        label = "glassTabText"
    )
    val padHorizontal by animateDpAsState(
        targetValue = if (isSelected) 12.dp else 10.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "glassTabPad"
    )

    Column(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .background(bgColor)
            .semantics {
                role = Role.Tab
                selected = isSelected
            }
            .clickable(onClick = onClick)
            .testTag(item.testTag)
            .padding(horizontal = padHorizontal, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val resId = if (isSelected) item.selectedDrawable else item.unselectedDrawable
        if (resId != null) {
            Icon(
                painter = painterResource(id = resId),
                contentDescription = item.label,
                tint = iconColor,
                modifier = Modifier.size(22.dp)
            )
        } else {
            val vec = if (isSelected) item.selectedIcon else item.unselectedIcon
            if (vec != null) {
                Icon(
                    imageVector = vec,
                    contentDescription = item.label,
                    tint = iconColor,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Spacer(Modifier.height(1.dp))
        Text(
            text = item.label,
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
