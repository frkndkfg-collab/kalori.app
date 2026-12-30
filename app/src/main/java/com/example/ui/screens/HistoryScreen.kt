package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.data.CompletedShoppingListEntity
import com.example.data.ScanHistoryEntity
import com.example.data.ShoppingAndPantryRepository
import com.example.model.AppLanguage
import com.example.model.FastingHistoryEntry
import com.example.model.ScanType
import com.example.ui.components.FCard
import com.example.ui.components.FShadowButton
import com.example.ui.components.MandatoryWarningBox
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.FBlack
import com.example.ui.theme.FGrayDivider
import com.example.ui.theme.FGrayMuted
import com.example.ui.theme.FGrayText
import com.example.ui.theme.FSurfaceCard
import com.example.ui.theme.FSurfaceWhite
import com.example.ui.theme.FWarningBorder
import com.example.ui.theme.FurkanBlue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    items: List<ScanHistoryEntity>,
    completedLists: List<CompletedShoppingListEntity>,
    fastingHistory: List<FastingHistoryEntry>,
    retentionDays: Int,
    language: AppLanguage,
    strings: AppStrings,
    onDeleteItem: (Long) -> Unit,
    onClearAll: () -> Unit,
    onDeleteCompletedList: (Long) -> Unit,
    onClearCompletedLists: () -> Unit,
    onDeleteFastingEntry: (Long) -> Unit,
    onClearFastingHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isTr = language == AppLanguage.TR
    val dateFormatter = remember(language) {
        SimpleDateFormat(
            "dd.MM.yyyy HH:mm",
            if (isTr) Locale("tr", "TR") else Locale.US
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Fasting History Card
        FCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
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
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = FSurfaceWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (isTr) "Oruç Geçmişi" else "Fasting History",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (isTr) {
                                "Başlatıp bitirdiğin tüm oruç kayıtları"
                            } else {
                                "All fasting sessions you started and finished"
                            },
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = FGrayText
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = FSurfaceWhite,
                    border = BorderStroke(1.5.dp, FBlack)
                ) {
                    Text(
                        text = "${fastingHistory.size}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FBlack,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            if (fastingHistory.isEmpty()) {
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
                        text = if (isTr) {
                            "Henüz kaydedilmiş oruç yok. Orucu başlatıp bitirdiğinde burada görünür."
                        } else {
                            "No fasting sessions saved yet. Finished fasts will appear here."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = FGrayText,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    fastingHistory.forEach { entry ->
                        FastingHistoryEntryCard(
                            entry = entry,
                            startFormatted = dateFormatter.format(Date(entry.startedAtMillis)),
                            endFormatted = dateFormatter.format(Date(entry.endedAtMillis)),
                            isTr = isTr,
                            onDelete = { onDeleteFastingEntry(entry.id) }
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            FShadowButton(
                onClick = onClearFastingHistory,
                enabled = fastingHistory.isNotEmpty(),
                backgroundColor = FSurfaceWhite,
                pressedColor = FSurfaceCard,
                shadowOffset = 2.dp,
                testTag = "history_clear_fasting_btn",
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isTr) "Oruç Geçmişini Temizle" else "Clear Fasting History",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (fastingHistory.isNotEmpty()) FWarningBorder else FGrayMuted
                )
            }
        }

        FCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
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
                            imageVector = Icons.Filled.History,
                            contentDescription = null,
                            tint = FSurfaceWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = strings.historyTitle,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = strings.historyPrivacyDesc,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = FGrayText
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = FSurfaceWhite,
                    border = BorderStroke(1.5.dp, FBlack)
                ) {
                    Text(
                        text = strings.historyRetentionNote(retentionDays),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = FBlack,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            if (items.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(FSurfaceWhite)
                        .border(2.dp, FGrayDivider, RoundedCornerShape(12.dp))
                        .padding(horizontal = 16.dp, vertical = 28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = null,
                            tint = FGrayMuted,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = strings.historyEmpty,
                            style = MaterialTheme.typography.bodySmall,
                            color = FGrayText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items.forEach { entry ->
                        HistoryEntryCard(
                            entry = entry,
                            formattedDate = dateFormatter.format(Date(entry.timestamp)),
                            strings = strings,
                            onDelete = { onDeleteItem(entry.id) }
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            FShadowButton(
                onClick = onClearAll,
                enabled = items.isNotEmpty(),
                backgroundColor = FSurfaceWhite,
                pressedColor = FSurfaceCard,
                shadowOffset = 2.dp,
                testTag = "history_clear_all_btn",
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = strings.historyClearNow,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (items.isNotEmpty()) FWarningBorder else FGrayMuted
                )
            }
        }

        // Completed Shopping Lists (kept for 24 hours, auto-deleted after 24h)
        FCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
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
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = FSurfaceWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = strings.completedListsTitle,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = strings.completedListsRetentionNote,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = FGrayText
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            if (completedLists.isEmpty()) {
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
                        text = strings.completedListsEmpty,
                        style = MaterialTheme.typography.bodySmall,
                        color = FGrayText,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    completedLists.forEach { list ->
                        CompletedListCard(
                            list = list,
                            formattedDate = dateFormatter.format(Date(list.completedAt)),
                            strings = strings,
                            onDelete = { onDeleteCompletedList(list.id) }
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            FShadowButton(
                onClick = onClearCompletedLists,
                enabled = completedLists.isNotEmpty(),
                backgroundColor = FSurfaceWhite,
                pressedColor = FSurfaceCard,
                shadowOffset = 2.dp,
                testTag = "history_clear_completed_lists_btn",
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = strings.completedListsClearBtn,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (completedLists.isNotEmpty()) FWarningBorder else FGrayMuted
                )
            }
        }

        MandatoryWarningBox(text = strings.warningBox)
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun CompletedListCard(
    list: CompletedShoppingListEntity,
    formattedDate: String,
    strings: AppStrings,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val retentionMs = ShoppingAndPantryRepository.COMPLETED_RETENTION_HOURS * 3_600_000L
    val remainingMs = (retentionMs - (System.currentTimeMillis() - list.completedAt)).coerceAtLeast(0L)
    val remainingHours = (remainingMs / 3_600_000L).toInt()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(FSurfaceWhite)
            .border(2.dp, FurkanBlue, RoundedCornerShape(14.dp))
            .clickable { expanded = !expanded }
            .padding(12.dp)
            .testTag("completed_list_item_${list.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(5.dp),
                        color = FurkanBlue
                    ) {
                        Text(
                            text = strings.completedListsItemCount(list.itemCount),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = FSurfaceWhite,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = formattedDate,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = FGrayMuted
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = list.name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = FBlack,
                    maxLines = if (expanded) 3 else 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = CircleShape,
                color = FSurfaceCard,
                border = BorderStroke(1.5.dp, FBlack)
            ) {
                Text(
                    text = strings.completedListsRemainingHours(remainingHours),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = FBlack,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 8.dp)) {
                HorizontalDivider(thickness = 1.dp, color = FGrayDivider)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "${strings.completedListsItemsLabel}: ${list.itemsSummary}",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = FGrayText,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Delete",
                            tint = FWarningBorder,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryEntryCard(
    entry: ScanHistoryEntity,
    formattedDate: String,
    strings: AppStrings,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val isLabel = ScanType.fromDbValue(entry.type) == ScanType.LABEL

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(FSurfaceWhite)
            .border(2.dp, FBlack, RoundedCornerShape(14.dp))
            .clickable { expanded = !expanded }
            .padding(12.dp)
            .testTag("history_item_${entry.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(5.dp),
                        color = if (isLabel) FurkanBlue else FBlack
                    ) {
                        Text(
                            text = if (isLabel) strings.historyBadgeLabel else strings.historyBadgeMeal,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = FSurfaceWhite,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = formattedDate,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = FGrayMuted
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = entry.productName,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = FBlack,
                    maxLines = if (expanded) 3 else 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = entry.calories,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = FurkanBlue
                )
                Text(
                    text = "${entry.healthScore}/100",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = FGrayText
                )
            }
        }

        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 8.dp)) {
                HorizontalDivider(thickness = 1.dp, color = FGrayDivider)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "${strings.historyPortion}: ${entry.estimatedGram}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = FBlack
                        )
                        Text(
                            text = "${strings.historyMacros}: ${entry.macrosSummary}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = FBlack
                        )
                        Text(
                            text = "${strings.historySummary}: ${entry.shortResult}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = FGrayText
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Delete",
                            tint = FWarningBorder,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FastingHistoryEntryCard(
    entry: FastingHistoryEntry,
    startFormatted: String,
    endFormatted: String,
    isTr: Boolean,
    onDelete: () -> Unit
) {
    val durationText = when {
        entry.elapsedMinutes < 1 -> if (isTr) "< 1 dk" else "< 1 min"
        entry.elapsedMinutes < 60 -> if (isTr) "${entry.elapsedMinutes} dk" else "${entry.elapsedMinutes} min"
        else -> {
            val h = entry.elapsedMinutes / 60
            val m = entry.elapsedMinutes % 60
            if (m == 0) {
                if (isTr) "$h sa" else "${h}h"
            } else {
                if (isTr) "$h sa $m dk" else "${h}h ${m}m"
            }
        }
    }
    val statusText = if (entry.completedTarget) {
        if (isTr) "Tamamlandı" else "Completed"
    } else {
        if (isTr) "Erken Bitti" else "Ended Early"
    }
    val badgeBg = if (entry.completedTarget) FurkanBlue else Color(0xFFFBF3E2)
    val badgeFg = if (entry.completedTarget) FSurfaceWhite else Color(0xFF9E762A)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(FSurfaceWhite)
            .border(2.dp, FBlack, RoundedCornerShape(14.dp))
            .padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp)
            .testTag("fasting_history_item_${entry.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFFE3EFE7)
                ) {
                    Text(
                        text = "${entry.planLabel} (${entry.targetHours}h)",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FurkanBlue,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = badgeBg
                ) {
                    Text(
                        text = statusText,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = badgeFg,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = if (isTr) "Süre: $durationText" else "Duration: $durationText",
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = FBlack
            )
            Text(
                text = "$startFormatted → $endFormatted",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = FGrayText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(
            onClick = onDelete,
            modifier = Modifier.testTag("fasting_history_delete_${entry.id}")
        ) {
            Icon(
                imageVector = Icons.Filled.DeleteOutline,
                contentDescription = if (isTr) "Oruç kaydını sil" else "Delete fasting entry",
                tint = FWarningBorder,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
