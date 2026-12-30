package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.RecipeCatalogItem
import com.example.ui.components.RecipesCatalogSection
import com.example.ui.theme.LocalFKaloriPalette

/**
 * Full-screen Recipes Mode launched from Quick Add's "Tarifler" button.
 * Supports Favoriler / Tarifler (50 recipes) tabs, Text Mode (copy/share plain text),
 * red favorite hearts, macro color breakdown, and green "Tarif Koçuna Sor".
 */
@Composable
fun RecipesScreen(
    language: AppLanguage,
    favoriteRecipeIds: Set<String>,
    customFavoriteRecipes: List<RecipeCatalogItem>,
    onToggleFavorite: (String) -> Unit,
    onLoadRecipeSteps: suspend (RecipeCatalogItem) -> List<String>,
    onAskRecipeCoach: (RecipeCatalogItem) -> Unit,
    onBack: () -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFKaloriPalette.current
    val isTr = language == AppLanguage.TR
    var textMode by remember { mutableStateOf(false) }
    var showingFavorites by remember { mutableStateOf(false) }

    BackHandler(onBack = onBack)

    val titleText = when {
        showingFavorites -> when (language) {
            AppLanguage.TR -> "Favoriler"
            AppLanguage.AR -> "المفضلة"
            AppLanguage.JA -> "お気に入り"
            AppLanguage.ZH -> "收藏"
            AppLanguage.RU -> "Избранное"
            else -> "Favorites"
        }
        else -> when (language) {
            AppLanguage.TR -> "Tarifler"
            AppLanguage.AR -> "الوصفات"
            AppLanguage.JA -> "レシピ"
            AppLanguage.ZH -> "食谱"
            AppLanguage.RU -> "Рецепты"
            else -> "Recipes"
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("recipes_fullscreen"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("recipes_fullscreen_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = palette.ink
                    )
                }
                Text(
                    text = titleText,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Black,
                    color = palette.ink
                )
            }
            Surface(
                onClick = { textMode = !textMode },
                shape = CircleShape,
                color = if (textMode) palette.accent else palette.surfaceCard,
                border = BorderStroke(1.dp, if (textMode) palette.accent else palette.border),
                modifier = Modifier.testTag("recipes_text_mode_toggle")
            ) {
                Text(
                    text = if (isTr) {
                        if (textMode) "Metin Modu Açık" else "Metin Modu"
                    } else {
                        if (textMode) "Text Mode On" else "Text Mode"
                    },
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (textMode) Color.White else palette.ink,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        RecipesCatalogSection(
            language = language,
            favoriteRecipeIds = favoriteRecipeIds,
            customFavoriteRecipes = customFavoriteRecipes,
            onToggleFavorite = onToggleFavorite,
            onLoadRecipeSteps = onLoadRecipeSteps,
            onAskRecipeCoach = onAskRecipeCoach,
            fillAvailableHeight = true,
            textModeExternal = textMode,
            onToggleTextModeExternal = { textMode = !textMode },
            onTabChanged = { favActive -> showingFavorites = favActive },
            onToast = onToast,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )
    }
}
