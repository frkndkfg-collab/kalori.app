package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import android.content.Intent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.GeminiApiService
import com.example.model.AppLanguage
import com.example.model.RecipeCatalogItem
import com.example.model.RecipesCatalog
import com.example.ui.theme.HeartFavoriteRed
import com.example.ui.theme.LocalFKaloriPalette
import com.example.ui.theme.MacroCarbBrown
import com.example.ui.theme.MacroFatYellow
import com.example.ui.theme.MacroProteinRed
import kotlinx.coroutines.delay

private val CoachGreen = Color(0xFF16A34A)

@Composable
fun RecipesCatalogSection(
    language: AppLanguage,
    favoriteRecipeIds: Set<String>,
    customFavoriteRecipes: List<RecipeCatalogItem>,
    onToggleFavorite: (String) -> Unit,
    onLoadRecipeSteps: suspend (RecipeCatalogItem) -> List<String>,
    onAskRecipeCoach: (RecipeCatalogItem) -> Unit = {},
    listHeightDp: Int = 500,
    fillAvailableHeight: Boolean = false,
    textModeExternal: Boolean? = null,
    onToggleTextModeExternal: (() -> Unit)? = null,
    onTabChanged: ((Boolean) -> Unit)? = null,
    onToast: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalFKaloriPalette.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val isTr = language == AppLanguage.TR
    var query by remember { mutableStateOf("") }
    var showFavoritesTab by remember { mutableStateOf(false) }
    var internalTextMode by remember { mutableStateOf(false) }
    val isTextMode = textModeExternal ?: internalTextMode
    val toggleTextMode = onToggleTextModeExternal ?: { internalTextMode = !internalTextMode }
    var selectedRecipe by remember { mutableStateOf<RecipeCatalogItem?>(null) }

    val allRecipes = remember(customFavoriteRecipes) {
        customFavoriteRecipes + RecipesCatalog.ALL_RECIPES
    }
    val favorites = remember(allRecipes, favoriteRecipeIds, customFavoriteRecipes) {
        val customIds = customFavoriteRecipes.map { it.id }.toSet()
        allRecipes.filter { it.id in favoriteRecipeIds || it.id in customIds }
    }
    val activeSource = if (showFavoritesTab) favorites else allRecipes
    val filteredRecipes = remember(activeSource, query) {
        val q = query.trim().lowercase()
        if (q.isBlank()) activeSource
        else activeSource.filter {
            it.title.lowercase().contains(q) || it.ingredients.lowercase().contains(q)
        }
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("recipes_catalog_section")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Section Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.accentContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Restaurant,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (isTr) "TARİFLER (50 EV TARİFİ)" else "RECIPES (50 HOME MEALS)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = palette.ink
                        )
                        Text(
                            text = if (isTr) {
                                "Tarife dokun: AI kalori, makro ve yapılışı çıkarsın"
                            } else {
                                "Tap any meal for AI macros & steps"
                            },
                            fontSize = 10.5.sp,
                            color = palette.textSecondary
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (textModeExternal == null) {
                        Surface(
                            onClick = toggleTextMode,
                            shape = CircleShape,
                            color = if (isTextMode) palette.accent else palette.surfaceCard,
                            border = BorderStroke(1.dp, if (isTextMode) palette.accent else palette.border),
                            modifier = Modifier.testTag("recipes_inline_text_mode_toggle")
                        ) {
                            Text(
                                text = if (isTr) "Metin Modu" else "Text Mode",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isTextMode) Color.White else palette.ink,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = palette.accentContainer
                    ) {
                        Text(
                            text = "${allRecipes.size}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.accentStrong,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Top Tab Switcher: "Favorilerim" & "50 Tarif"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.surfaceCard)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    onClick = {
                        showFavoritesTab = true
                        onTabChanged?.invoke(true)
                    },
                    shape = RoundedCornerShape(10.dp),
                    color = if (showFavoritesTab) palette.surface else Color.Transparent,
                    shadowElevation = if (showFavoritesTab) 2.dp else 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .testTag("recipes_tab_favorites")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = if (showFavoritesTab) HeartFavoriteRed else palette.textMuted,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (isTr) "Favoriler (${favorites.size})" else "Favorites (${favorites.size})",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (showFavoritesTab) palette.ink else palette.textSecondary,
                            maxLines = 1
                        )
                    }
                }
                Surface(
                    onClick = {
                        showFavoritesTab = false
                        onTabChanged?.invoke(false)
                    },
                    shape = RoundedCornerShape(10.dp),
                    color = if (!showFavoritesTab) palette.surface else Color.Transparent,
                    shadowElevation = if (!showFavoritesTab) 2.dp else 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .testTag("recipes_tab_all")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Restaurant,
                            contentDescription = null,
                            tint = if (!showFavoritesTab) palette.accent else palette.textMuted,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (isTr) "Tarifler (${allRecipes.size})" else "Recipes (${allRecipes.size})",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (!showFavoritesTab) palette.ink else palette.textSecondary,
                            maxLines = 1
                        )
                    }
                }
            }

            // Favorites Band right above the Recipes Table when viewing full catalog (hidden in Text Mode)
            AnimatedVisibility(visible = !isTextMode && !showFavoritesTab && favorites.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = HeartFavoriteRed,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (isTr) "Favorilerim (${favorites.size})" else "My Favorites (${favorites.size})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.ink
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .testTag("recipes_favorites_band"),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        favorites.forEach { fav ->
                            FavoriteRecipeMiniCard(
                                item = fav,
                                onClick = { selectedRecipe = fav },
                                onRemoveFav = { onToggleFavorite(fav.id) }
                            )
                        }
                    }
                }
            }

            // Search Box
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = {
                    Text(
                        text = if (isTr) "Tarif veya malzeme ara..." else "Search recipe or ingredient...",
                        fontSize = 12.sp
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("recipes_search_input")
            )

            // Big Scrollable Recipe Table inside card
            if (filteredRecipes.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.surfaceCard.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (showFavoritesTab) {
                            if (isTr) "Henüz favori tarifin yok. Kalbe dokunarak ekleyebilirsin."
                            else "No favorite recipes yet. Tap the heart icon to save one."
                        } else {
                            if (isTr) "Aramana uygun tarif bulunamadı." else "No matching recipes found."
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                val listModifier = if (fillAvailableHeight) {
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.surfaceCard.copy(alpha = 0.45f))
                        .testTag("recipes_scrollable_table")
                } else {
                    Modifier
                        .fillMaxWidth()
                        .height(listHeightDp.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.surfaceCard.copy(alpha = 0.45f))
                        .testTag("recipes_scrollable_table")
                }
                LazyColumn(
                    modifier = listModifier,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredRecipes, key = { it.id }) { item ->
                        val isFav = item.id in favoriteRecipeIds || item.isFromAiChat
                        if (isTextMode) {
                            RecipePlainTextRow(
                                item = item,
                                isTr = isTr,
                                isFavorite = isFav,
                                onClick = { selectedRecipe = item },
                                onToggleFavorite = { onToggleFavorite(item.id) },
                                onCopy = {
                                    val plain = formatRecipePlainText(item, isTr)
                                    clipboard.setText(AnnotatedString(plain))
                                    onToast?.invoke(if (isTr) "Tarif metni kopyalandı." else "Recipe text copied.")
                                },
                                onShare = {
                                    val plain = formatRecipePlainText(item, isTr)
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, plain)
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, item.title))
                                }
                            )
                        } else {
                            RecipeCatalogRowCard(
                                item = item,
                                isFavorite = isFav,
                                onClick = { selectedRecipe = item },
                                onToggleFavorite = { onToggleFavorite(item.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    val openItem = selectedRecipe
    if (openItem != null) {
        RecipeDetailAiDialog(
            item = openItem,
            language = language,
            isFavorite = openItem.id in favoriteRecipeIds || openItem.isFromAiChat,
            onToggleFavorite = { onToggleFavorite(openItem.id) },
            onLoadSteps = onLoadRecipeSteps,
            onAskRecipeCoach = { chosen ->
                selectedRecipe = null
                onAskRecipeCoach(chosen)
            },
            onDismiss = { selectedRecipe = null }
        )
    }
}

@Composable
private fun FavoriteRecipeMiniCard(
    item: RecipeCatalogItem,
    onClick: () -> Unit,
    onRemoveFav: () -> Unit
) {
    val palette = LocalFKaloriPalette.current
    val resId = remember(item.number) { RecipesCatalog.drawableResForNumber(item.number) }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = palette.accentContainer,
        border = BorderStroke(1.dp, HeartFavoriteRed.copy(alpha = 0.45f)),
        modifier = Modifier
            .width(138.dp)
            .testTag("fav_recipe_card_${item.id}")
    ) {
        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(66.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.surface)
            ) {
                if (resId != null) {
                    Image(
                        painter = painterResource(id = resId),
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = item.title,
                        tint = HeartFavoriteRed,
                        modifier = Modifier
                            .size(26.dp)
                            .align(Alignment.Center)
                    )
                }
                IconButton(
                    onClick = onRemoveFav,
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = "Favorite",
                        tint = HeartFavoriteRed,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = item.title,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = palette.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${item.calories} kcal • ${item.proteinG}g P",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = palette.accentStrong
            )
        }
    }
}

@Composable
private fun RecipeCatalogRowCard(
    item: RecipeCatalogItem,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val palette = LocalFKaloriPalette.current
    val resId = remember(item.number) { RecipesCatalog.drawableResForNumber(item.number) }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = palette.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isFavorite) HeartFavoriteRed.copy(alpha = 0.55f) else palette.border
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp)
            .testTag("recipe_card_${item.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Cropped real dish photo from user's catalog poster
            Box(
                modifier = Modifier
                    .size(66.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.surfaceCard)
            ) {
                if (resId != null) {
                    Image(
                        painter = painterResource(id = resId),
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = item.title,
                        tint = palette.accent,
                        modifier = Modifier
                            .size(28.dp)
                            .align(Alignment.Center)
                    )
                }
            }

            // ONLY name, ingredients, calories, protein (no static steps!)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = if (item.number > 0) {
                        "${item.number.toString().padStart(2, '0')}. ${item.title}"
                    } else {
                        item.title
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Malzemeler: ${item.ingredients}",
                    fontSize = 10.5.sp,
                    color = palette.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = palette.accentContainer
                    ) {
                        Text(
                            text = "${item.calories} kcal",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.accentStrong,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = palette.surfaceCard
                    ) {
                        Text(
                            text = "${item.proteinG}g protein",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.ink,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // Favorite heart button (48dp touch target, fills red when active)
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("recipe_fav_btn_${item.id}")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (isFavorite) HeartFavoriteRed else palette.textMuted,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
fun RecipeDetailAiDialog(
    item: RecipeCatalogItem,
    language: AppLanguage,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onLoadSteps: suspend (RecipeCatalogItem) -> List<String>,
    onAskRecipeCoach: (RecipeCatalogItem) -> Unit = {},
    onDismiss: () -> Unit
) {
    val palette = LocalFKaloriPalette.current
    val isTr = language == AppLanguage.TR
    val resId = remember(item.number) { RecipesCatalog.drawableResForNumber(item.number) }

    var steps by remember(item.id) { mutableStateOf(item.aiSteps) }
    var isLoading by remember(item.id) { mutableStateOf(item.aiSteps.isEmpty()) }

    LaunchedEffect(item.id) {
        if (steps.isEmpty()) {
            isLoading = true
            delay(350L)
            steps = onLoadSteps(item).map { GeminiApiService.cleanForTts(it) }
            isLoading = false
        }
    }

    val totalMacroG = (item.proteinG + item.fatG + item.carbsG).coerceAtLeast(1).toFloat()
    val proteinRatio = (item.proteinG / totalMacroG).coerceIn(0.06f, 1f)
    val fatRatio = (item.fatG / totalMacroG).coerceIn(0.06f, 1f)
    val carbRatio = (item.carbsG / totalMacroG).coerceIn(0.06f, 1f)

    val animProt by animateFloatAsState(proteinRatio, tween(650), label = "rec_p")
    val animFat by animateFloatAsState(fatRatio, tween(650), label = "rec_f")
    val animCarb by animateFloatAsState(carbRatio, tween(650), label = "rec_c")

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .heightIn(max = 720.dp)
                .testTag("recipe_detail_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Top Header (Close + Title + Heart)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = item.title,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black,
                        color = palette.ink,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFavorite) HeartFavoriteRed else palette.textMuted
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("recipe_detail_close_btn")) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = palette.ink)
                    }
                }

                // Top Calorie, Protein, Fat, Carb Banner (explicitly at top!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MacroTopChip(
                        label = "Kalori",
                        value = "${item.calories} kcal",
                        color = palette.accent,
                        modifier = Modifier.weight(1f)
                    )
                    MacroTopChip(
                        label = "Protein",
                        value = "${item.proteinG}g",
                        color = MacroProteinRed,
                        modifier = Modifier.weight(1f)
                    )
                    MacroTopChip(
                        label = "Yağ",
                        value = "${item.fatG}g",
                        color = MacroFatYellow,
                        modifier = Modifier.weight(1f)
                    )
                    MacroTopChip(
                        label = "Karb",
                        value = "${item.carbsG}g",
                        color = MacroCarbBrown,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Colored Macro Distribution Indicator Bar (Protein = RED, Fat = YELLOW, Carb = BROWN)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.surfaceCard,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("recipe_macro_color_bar")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (isTr) "Renkli Besin Dağılımı" else "Macro Color Breakdown",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.ink
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(16.dp)
                                .clip(CircleShape)
                                .background(palette.border)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(animProt)
                                    .fillMaxSize()
                                    .background(MacroProteinRed)
                            )
                            Box(
                                modifier = Modifier
                                    .weight(animFat)
                                    .fillMaxSize()
                                    .background(MacroFatYellow)
                            )
                            Box(
                                modifier = Modifier
                                    .weight(animCarb)
                                    .fillMaxSize()
                                    .background(MacroCarbBrown)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            MacroLegendDot("Protein ${item.proteinG}g", MacroProteinRed)
                            MacroLegendDot("Yağ ${item.fatG}g", MacroFatYellow)
                            MacroLegendDot("Karb ${item.carbsG}g", MacroCarbBrown)
                        }
                    }
                }

                // Dish Photo
                if (resId != null) {
                    Image(
                        painter = painterResource(id = resId),
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(1.dp, palette.border, RoundedCornerShape(18.dp))
                    )
                }

                // Ingredients Box
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.accentContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = if (isTr) "Malzemeler" else "Ingredients",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.accentStrong
                        )
                        Text(
                            text = item.ingredients,
                            fontSize = 12.5.sp,
                            color = palette.ink
                        )
                    }
                }

                // AI Preparation Steps Section
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.surfaceCard,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("recipe_ai_steps_section")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isTr) "AI Yapılış Adımları" else "AI Preparation Steps",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.ink
                            )
                        }
                        if (isLoading) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = palette.accent,
                                    strokeWidth = 2.dp
                                )
                                Text(
                                    text = if (isTr) "AI tarif adımlarını hazırlıyor..." else "AI is preparing recipe steps...",
                                    fontSize = 12.sp,
                                    color = palette.textSecondary
                                )
                            }
                        } else {
                            steps.forEachIndexed { idx, stepText ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(palette.accent),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${idx + 1}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color.White
                                        )
                                    }
                                    Text(
                                        text = stepText,
                                        fontSize = 12.5.sp,
                                        lineHeight = 18.sp,
                                        color = palette.ink,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom Green "Tarif Koçuna Sor" Button
                Surface(
                    onClick = { onAskRecipeCoach(item) },
                    shape = RoundedCornerShape(16.dp),
                    color = CoachGreen,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("ask_recipe_coach_btn")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isTr) "Tarif Koçuna Sor" else "Ask Recipe Coach",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MacroTopChip(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalFKaloriPalette.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = palette.ink,
                maxLines = 1
            )
            Text(
                text = label,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = color,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MacroLegendDot(label: String, color: Color) {
    val palette = LocalFKaloriPalette.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            color = palette.ink
        )
    }
}

fun formatRecipePlainText(item: RecipeCatalogItem, isTr: Boolean): String {
    val raw = if (isTr) {
        "${item.title}. Malzemeler: ${item.ingredients}. Kalori: ${item.calories} kcal. Protein: ${item.proteinG} g."
    } else {
        "${item.title}. Ingredients: ${item.ingredients}. Calories: ${item.calories} kcal. Protein: ${item.proteinG} g."
    }
    return GeminiApiService.cleanForTts(raw)
}

@Composable
private fun RecipePlainTextRow(
    item: RecipeCatalogItem,
    isTr: Boolean,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    val palette = LocalFKaloriPalette.current
    val cleanTitle = remember(item.title) { GeminiApiService.cleanForTts(item.title) }
    val cleanIngredients = remember(item.ingredients) { GeminiApiService.cleanForTts(item.ingredients) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(palette.surface)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("recipe_text_row_${item.id}"),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (item.number > 0) "${item.number}. $cleanTitle" else cleanTitle,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = palette.ink,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("recipe_text_fav_btn_${item.id}")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (isFavorite) HeartFavoriteRed else palette.textMuted,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
        Text(
            text = if (isTr) "Malzemeler: $cleanIngredients" else "Ingredients: $cleanIngredients",
            fontSize = 12.sp,
            color = palette.textSecondary
        )
        Text(
            text = if (isTr) {
                "Kalori: ${item.calories} kcal, Protein: ${item.proteinG} g"
            } else {
                "Calories: ${item.calories} kcal, Protein: ${item.proteinG} g"
            },
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = palette.ink
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                onClick = onCopy,
                shape = RoundedCornerShape(10.dp),
                color = palette.surfaceCard,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.testTag("recipe_copy_btn_${item.id}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = palette.ink, modifier = Modifier.size(13.dp))
                    Text(
                        text = if (isTr) "Kopyala" else "Copy",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.ink
                    )
                }
            }
            Surface(
                onClick = onShare,
                shape = RoundedCornerShape(10.dp),
                color = palette.surfaceCard,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.testTag("recipe_share_btn_${item.id}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, tint = palette.accent, modifier = Modifier.size(13.dp))
                    Text(
                        text = if (isTr) "Paylaş" else "Share",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.accent
                    )
                }
            }
        }
    }
}

