package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PantryIngredientEntity
import com.example.data.ShoppingAndPantryRepository
import com.example.data.ShoppingItemEntity
import com.example.data.ShoppingListEntity
import com.example.model.AppLanguage
import com.example.model.ListSubTab
import com.example.model.PantryRecipeUiState
import com.example.ui.components.FCard
import com.example.ui.components.FShadowButton
import com.example.ui.components.FTextField
import com.example.ui.components.MandatoryWarningBox
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.FBlack
import com.example.ui.theme.FGrayDivider
import com.example.ui.theme.FGrayMuted
import com.example.ui.theme.FGrayText
import com.example.ui.theme.FNoticeBg
import com.example.ui.theme.FNoticeBorder
import com.example.ui.theme.FSurfaceCard
import com.example.ui.theme.FSurfaceWhite
import com.example.ui.theme.FWarningBg
import com.example.ui.theme.FWarningBorder
import com.example.ui.theme.FWarningText
import com.example.ui.theme.FurkanBlue
import com.example.ui.theme.FurkanBlueDark
import com.example.ui.theme.FurkanBlueLight

@Composable
fun ShoppingAndPantryScreen(
    subTab: ListSubTab,
    shoppingLists: List<ShoppingListEntity>,
    allItems: List<ShoppingItemEntity>,
    selectedListId: Long?,
    pantryIngredients: List<PantryIngredientEntity>,
    pantryRecipeState: PantryRecipeUiState,
    language: AppLanguage,
    strings: AppStrings,
    onSelectSubTab: (ListSubTab) -> Unit,
    onSelectList: (Long) -> Unit,
    onCreateList: (String) -> Unit,
    onDeleteLists: (List<Long>) -> Unit,
    onAddItem: (Long, String) -> Boolean,
    onToggleItem: (ShoppingItemEntity) -> Unit,
    onDeleteItem: (ShoppingItemEntity) -> Unit,
    onAddPantryIngredients: (String) -> Boolean,
    onDeletePantryIngredient: (Long) -> Unit,
    onFindRecipeFromPantry: () -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Sub-tab switcher: Alışveriş Listesi | Dolap Envanteri
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SubTabButton(
                label = strings.listSubTabShopping,
                icon = Icons.Filled.ShoppingCart,
                selected = subTab == ListSubTab.SHOPPING,
                onClick = { onSelectSubTab(ListSubTab.SHOPPING) },
                testTag = "list_subtab_shopping",
                modifier = Modifier.weight(1f)
            )
            SubTabButton(
                label = strings.listSubTabPantry,
                icon = Icons.Filled.Kitchen,
                selected = subTab == ListSubTab.PANTRY,
                onClick = { onSelectSubTab(ListSubTab.PANTRY) },
                testTag = "list_subtab_pantry",
                modifier = Modifier.weight(1f)
            )
        }

        if (subTab == ListSubTab.SHOPPING) {
            ShoppingListSection(
                shoppingLists = shoppingLists,
                allItems = allItems,
                selectedListId = selectedListId,
                strings = strings,
                onSelectList = onSelectList,
                onAddItem = onAddItem,
                onToggleItem = onToggleItem,
                onDeleteItem = onDeleteItem,
                onOpenCreateDialog = { showCreateDialog = true },
                onOpenDeleteDialog = { showDeleteDialog = true },
                onToast = onToast
            )
        } else {
            PantryInventorySection(
                ingredients = pantryIngredients,
                recipeState = pantryRecipeState,
                language = language,
                strings = strings,
                onAddIngredients = onAddPantryIngredients,
                onDeleteIngredient = onDeletePantryIngredient,
                onFindRecipe = onFindRecipeFromPantry,
                onToast = onToast
            )
        }

        MandatoryWarningBox(text = strings.warningBox)
        Spacer(Modifier.height(12.dp))
    }

    if (showCreateDialog) {
        CreateShoppingListDialog(
            strings = strings,
            onDismiss = { showCreateDialog = false },
            onConfirm = { name ->
                onCreateList(name)
                showCreateDialog = false
            }
        )
    }

    if (showDeleteDialog) {
        DeleteShoppingListsDialog(
            lists = shoppingLists,
            strings = strings,
            onDismiss = { showDeleteDialog = false },
            onConfirm = { ids ->
                onDeleteLists(ids)
                showDeleteDialog = false
            }
        )
    }
}

@Composable
private fun SubTabButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    FShadowButton(
        onClick = onClick,
        backgroundColor = if (selected) FurkanBlue else FSurfaceWhite,
        pressedColor = if (selected) FurkanBlueDark else FSurfaceCard,
        shadowOffset = 2.dp,
        testTag = testTag,
        modifier = modifier.semantics {
            role = Role.Tab
            this.selected = selected
        }
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) FSurfaceWhite else FBlack,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (selected) FSurfaceWhite else FBlack,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ShoppingListSection(
    shoppingLists: List<ShoppingListEntity>,
    allItems: List<ShoppingItemEntity>,
    selectedListId: Long?,
    strings: AppStrings,
    onSelectList: (Long) -> Unit,
    onAddItem: (Long, String) -> Boolean,
    onToggleItem: (ShoppingItemEntity) -> Unit,
    onDeleteItem: (ShoppingItemEntity) -> Unit,
    onOpenCreateDialog: () -> Unit,
    onOpenDeleteDialog: () -> Unit,
    onToast: (String) -> Unit
) {
    var itemInput by remember { mutableStateOf("") }
    val activeList = remember(shoppingLists, selectedListId) {
        shoppingLists.firstOrNull { it.id == selectedListId } ?: shoppingLists.firstOrNull()
    }
    val activeItems = remember(allItems, activeList?.id) {
        if (activeList == null) emptyList() else allItems.filter { it.listId == activeList.id }
    }
    val maxItems = ShoppingAndPantryRepository.MAX_ITEMS_PER_LIST
    val isAtLimit = activeItems.size >= maxItems
    val isNearLimit = activeItems.size >= maxItems - 5

    // Active lists horizontal selector
    if (shoppingLists.isNotEmpty()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            shoppingLists.forEach { list ->
                val count = allItems.count { it.listId == list.id }
                val isSelected = list.id == activeList?.id
                Surface(
                    shape = CircleShape,
                    color = if (isSelected) FBlack else FSurfaceWhite,
                    border = BorderStroke(2.dp, FBlack),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable { onSelectList(list.id) }
                        .testTag("shopping_list_tab_${list.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = list.name,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isSelected) FSurfaceWhite else FBlack,
                            maxLines = 1
                        )
                        Text(
                            text = "$count/$maxItems",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) FurkanBlueLight else FGrayMuted
                        )
                    }
                }
            }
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
                        imageVector = Icons.Filled.Checklist,
                        contentDescription = null,
                        tint = FSurfaceWhite,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activeList?.name ?: strings.shoppingTitle,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = strings.shoppingSubtitle,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = FGrayText
                    )
                }
            }

            if (activeList != null) {
                val badgeBg = when {
                    isAtLimit -> FWarningBg
                    isNearLimit -> FNoticeBg
                    else -> FSurfaceWhite
                }
                val badgeBorder = when {
                    isAtLimit -> FWarningBorder
                    isNearLimit -> FNoticeBorder
                    else -> FBlack
                }
                val badgeText = when {
                    isAtLimit -> FWarningText
                    isNearLimit -> FNoticeBorder
                    else -> FBlack
                }
                Surface(
                    shape = CircleShape,
                    color = badgeBg,
                    border = BorderStroke(2.dp, badgeBorder),
                    modifier = Modifier.testTag("shopping_counter_badge")
                ) {
                    Text(
                        text = "${activeItems.size}/$maxItems",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = badgeText,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        if (activeList == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(FSurfaceWhite)
                    .border(2.dp, FGrayDivider, RoundedCornerShape(12.dp))
                    .padding(horizontal = 16.dp, vertical = 26.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ShoppingCart,
                        contentDescription = null,
                        tint = FGrayMuted,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = strings.shoppingNoListsTitle,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FBlack,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = strings.shoppingNoListsDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = FGrayText,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            fun tryAddItem() {
                if (isAtLimit) {
                    onToast(strings.shoppingLimitWarning)
                    return
                }
                if (onAddItem(activeList.id, itemInput)) {
                    itemInput = ""
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FTextField(
                    value = itemInput,
                    onValueChange = { itemInput = it },
                    placeholder = strings.shoppingItemPlaceholder,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { tryAddItem() }),
                    testTag = "shopping_item_input",
                    modifier = Modifier.weight(1f)
                )
                FShadowButton(
                    onClick = { tryAddItem() },
                    backgroundColor = if (isAtLimit) FSurfaceCard else FurkanBlue,
                    pressedColor = if (isAtLimit) FSurfaceCard else FurkanBlueDark,
                    shadowOffset = 2.dp,
                    testTag = "shopping_add_item_btn",
                    modifier = Modifier.width(88.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = strings.shoppingAddItemBtn,
                        tint = if (isAtLimit) FGrayMuted else FSurfaceWhite,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = strings.shoppingAddItemBtn,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isAtLimit) FGrayMuted else FSurfaceWhite,
                        maxLines = 1
                    )
                }
            }

            AnimatedVisibility(visible = isAtLimit) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(FWarningBg)
                        .border(2.dp, FWarningBorder, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("shopping_limit_warning_box")
                ) {
                    Text(
                        text = strings.shoppingLimitWarning,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FWarningText
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            if (activeItems.isEmpty()) {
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
                        text = strings.shoppingEmptyItems,
                        style = MaterialTheme.typography.bodySmall,
                        color = FGrayText,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    activeItems.forEach { item ->
                        ShoppingItemRow(
                            item = item,
                            onToggle = { onToggleItem(item) },
                            onDelete = { onDeleteItem(item) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = strings.shoppingCompletedHint,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = FGrayMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    // Bottom buttons: Yeni Alışveriş Listesi Oluştur + Liste Sil
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        FShadowButton(
            onClick = onOpenCreateDialog,
            backgroundColor = FurkanBlue,
            pressedColor = FurkanBlueDark,
            shadowOffset = 3.dp,
            testTag = "shopping_create_list_btn",
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = null,
                tint = FSurfaceWhite,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = strings.shoppingCreateListBtn,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = FSurfaceWhite
            )
        }

        FShadowButton(
            onClick = onOpenDeleteDialog,
            enabled = shoppingLists.isNotEmpty(),
            backgroundColor = FSurfaceWhite,
            pressedColor = FSurfaceCard,
            shadowOffset = 2.dp,
            testTag = "shopping_delete_list_btn",
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Filled.DeleteOutline,
                contentDescription = null,
                tint = if (shoppingLists.isNotEmpty()) FWarningBorder else FGrayMuted,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = strings.shoppingDeleteListBtn,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (shoppingLists.isNotEmpty()) FWarningBorder else FGrayMuted
            )
        }
    }
}

@Composable
private fun ShoppingItemRow(
    item: ShoppingItemEntity,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    // Left-to-right animated blue strikethrough (Compose equivalent of @keyframes transform: scaleX)
    val strikeProgress by animateFloatAsState(
        targetValue = if (item.isChecked) 1f else 0f,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "blue_strikethrough_scaleX"
    )
    var textLayout by remember { mutableStateOf<TextLayoutResult?>(null) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .background(FSurfaceWhite)
            .border(
                width = 2.dp,
                color = if (item.isChecked) FurkanBlue else FBlack,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onToggle)
            .padding(start = 10.dp, end = 2.dp, top = 2.dp, bottom = 2.dp)
            .testTag("shopping_item_${item.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(if (item.isChecked) FurkanBlue else FSurfaceWhite)
                .border(2.dp, if (item.isChecked) FurkanBlue else FBlack, RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (item.isChecked) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = FSurfaceWhite,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = item.name,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Bold,
            color = FBlack,
            onTextLayout = { textLayout = it },
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 8.dp)
                .drawWithContent {
                    drawContent()
                    if (strikeProgress > 0f) {
                        val strokePx = 2.6.dp.toPx()
                        val layout = textLayout
                        if (layout != null && layout.lineCount > 0) {
                            for (line in 0 until layout.lineCount) {
                                val startX = layout.getLineLeft(line)
                                val endX = layout.getLineRight(line)
                                val lineCenterY = (layout.getLineTop(line) + layout.getLineBottom(line)) / 2f
                                val currentEndX = startX + (endX - startX) * strikeProgress
                                drawLine(
                                    color = FurkanBlue,
                                    start = Offset(startX, lineCenterY),
                                    end = Offset(currentEndX, lineCenterY),
                                    strokeWidth = strokePx,
                                    cap = StrokeCap.Round
                                )
                            }
                        } else {
                            val centerY = size.height / 2f
                            drawLine(
                                color = FurkanBlue,
                                start = Offset(0f, centerY),
                                end = Offset(size.width * strikeProgress, centerY),
                                strokeWidth = strokePx,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
        )
        IconButton(
            onClick = onDelete,
            modifier = Modifier.testTag("shopping_item_delete_${item.id}")
        ) {
            Icon(
                imageVector = Icons.Filled.DeleteOutline,
                contentDescription = "Delete ${item.name}",
                tint = FWarningBorder,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
private fun CreateShoppingListDialog(
    strings: AppStrings,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FSurfaceWhite,
        title = {
            Text(
                text = strings.shoppingCreateDialogTitle,
                fontWeight = FontWeight.ExtraBold,
                color = FBlack
            )
        },
        text = {
            FTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = strings.shoppingCreateDialogHint,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = { if (name.isNotBlank()) onConfirm(name) }
                ),
                testTag = "create_list_name_input",
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                onClick = { if (name.isNotBlank()) onConfirm(name) },
                enabled = name.isNotBlank(),
                modifier = Modifier.testTag("create_list_confirm_btn")
            ) {
                Text(
                    text = strings.shoppingCreateConfirm,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (name.isNotBlank()) FurkanBlue else FGrayMuted
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = strings.shoppingCancel,
                    fontWeight = FontWeight.Bold,
                    color = FBlack
                )
            }
        }
    )
}

@Composable
private fun DeleteShoppingListsDialog(
    lists: List<ShoppingListEntity>,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onConfirm: (List<Long>) -> Unit
) {
    val selectedIds = remember { mutableStateListOf<Long>() }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FSurfaceWhite,
        title = {
            Text(
                text = strings.shoppingDeleteDialogTitle,
                fontWeight = FontWeight.ExtraBold,
                color = FBlack
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = strings.shoppingDeleteDialogDesc,
                    fontSize = 12.sp,
                    color = FGrayText
                )
                Spacer(Modifier.height(4.dp))
                lists.forEach { list ->
                    val checked = list.id in selectedIds
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (checked) FWarningBg else FSurfaceCard)
                            .border(
                                1.5.dp,
                                if (checked) FWarningBorder else FBlack,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                if (checked) selectedIds.remove(list.id) else selectedIds.add(list.id)
                            }
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { isChecked ->
                                if (isChecked && list.id !in selectedIds) {
                                    selectedIds.add(list.id)
                                } else if (!isChecked) {
                                    selectedIds.remove(list.id)
                                }
                            },
                            colors = CheckboxDefaults.colors(
                                checkedColor = FWarningBorder,
                                uncheckedColor = FBlack
                            )
                        )
                        Text(
                            text = list.name,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = FBlack,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(selectedIds.toList()) },
                enabled = selectedIds.isNotEmpty(),
                modifier = Modifier.testTag("delete_list_confirm_btn")
            ) {
                Text(
                    text = strings.shoppingDeleteConfirm,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (selectedIds.isNotEmpty()) FWarningBorder else FGrayMuted
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = strings.shoppingCancel,
                    fontWeight = FontWeight.Bold,
                    color = FBlack
                )
            }
        }
    )
}
