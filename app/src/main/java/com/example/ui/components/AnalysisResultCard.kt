package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.NutritionAnalysis
import com.example.model.ScanType
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.FBlack
import com.example.ui.theme.FGrayText
import com.example.ui.theme.FScoreGood
import com.example.ui.theme.FScoreLow
import com.example.ui.theme.FScoreMedium
import com.example.ui.theme.FSurfaceCard
import com.example.ui.theme.FSurfaceWhite
import com.example.ui.theme.FurkanBlue
import com.example.ui.theme.FurkanBlueLight

@Composable
fun AnalysisResultCard(
    analysis: NutritionAnalysis,
    strings: AppStrings,
    modifier: Modifier = Modifier
) {
    val score = analysis.healthScore.coerceIn(0, 100)
    val animatedFraction by animateFloatAsState(
        targetValue = score / 100f,
        animationSpec = tween(durationMillis = 600),
        label = "scoreBarProgress"
    )
    val scoreColor = when {
        score >= 70 -> FScoreGood
        score >= 45 -> FScoreMedium
        else -> FScoreLow
    }

    FCardWhite(modifier = modifier.testTag("analysis_result_card")) {
        // Header: Product/Meal Name + Gram Badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = (if (analysis.type == ScanType.LABEL) strings.tagEstimatedProduct else strings.tagEstimatedMeal).uppercase(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = FurkanBlue,
                    letterSpacing = 0.5.sp
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = analysis.productName,
                    style = MaterialTheme.typography.titleMedium,
                    color = FBlack
                )
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = FSurfaceCard,
                border = BorderStroke(2.dp, FBlack)
            ) {
                Text(
                    text = analysis.estimatedGram,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = FBlack,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    maxLines = 2,
                    textAlign = TextAlign.Center
                )
            }
        }

        if (analysis.oilIncluded != null) {
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = CircleShape,
                color = if (analysis.oilIncluded) FurkanBlueLight else FSurfaceCard,
                border = BorderStroke(1.5.dp, FBlack)
            ) {
                Text(
                    text = if (analysis.oilIncluded) strings.oilAppliedYes else strings.oilAppliedNo,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (analysis.oilIncluded) FurkanBlue else FBlack,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        HorizontalDivider(thickness = 2.dp, color = FBlack)
        Spacer(Modifier.height(12.dp))

        // 3 x 2 Macro Grid matching attached HTML
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MacroTile(
                label = strings.metricCalories,
                value = analysis.calories,
                bgColor = FurkanBlueLight,
                valueColor = FurkanBlue,
                modifier = Modifier.weight(1f)
            )
            MacroTile(
                label = strings.metricProtein,
                value = analysis.protein,
                modifier = Modifier.weight(1f)
            )
            MacroTile(
                label = strings.metricCarbs,
                value = analysis.carbs,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MacroTile(
                label = strings.metricFat,
                value = analysis.fat,
                modifier = Modifier.weight(1f)
            )
            MacroTile(
                label = strings.metricSugar,
                value = analysis.sugar,
                modifier = Modifier.weight(1f)
            )
            MacroTile(
                label = strings.metricSalt,
                value = analysis.salt,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(14.dp))

        // 0-100 Nutrition Balance Score with crisp bordered progress bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(FSurfaceCard)
                .border(2.dp, FBlack, RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.scoreTitle,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = FBlack,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "$score / 100",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = FBlack
                )
            }
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(CircleShape)
                    .background(FSurfaceWhite)
                    .border(2.dp, FBlack, CircleShape)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedFraction)
                        .fillMaxHeight()
                        .background(scoreColor)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = analysis.scoreReason,
                style = MaterialTheme.typography.bodySmall,
                color = FBlack
            )
        }

        Spacer(Modifier.height(14.dp))
        SectionTextBlock(title = strings.sectionFeatures, body = analysis.featuresAndUsage)
        Spacer(Modifier.height(12.dp))
        SectionTextBlock(title = strings.sectionRisks, body = analysis.consumptionAndRisks)
        Spacer(Modifier.height(12.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(FSurfaceCard)
                .border(1.5.dp, FBlack, RoundedCornerShape(12.dp))
                .padding(10.dp)
        ) {
            Text(
                text = strings.sectionAllergens,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = FBlack
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = analysis.allergensAndUnreadable,
                style = MaterialTheme.typography.bodySmall,
                color = FGrayText
            )
        }
    }
}

@Composable
private fun MacroTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    bgColor: Color = FSurfaceCard,
    valueColor: Color = FBlack
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(2.dp, FBlack, RoundedCornerShape(12.dp))
            .padding(horizontal = 6.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = FGrayText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SectionTextBlock(
    title: String,
    body: String
) {
    Column {
        Text(
            text = title,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = FBlack
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
            color = FBlack
        )
    }
}
