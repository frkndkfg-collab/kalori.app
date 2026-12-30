package com.example.ui.screens

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LocationHelper
import com.example.data.MarketFinderService
import com.example.model.MarketFinderUiState
import com.example.model.MarketResult
import com.example.ui.components.ApiErrorCard
import com.example.ui.components.FCard
import com.example.ui.components.FCardWhite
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
import com.example.ui.theme.FNoticeText
import com.example.ui.theme.FSurfaceCard
import com.example.ui.theme.FSurfaceWhite
import com.example.ui.theme.FurkanBlue
import com.example.ui.theme.FurkanBlueDark
import com.example.ui.theme.FurkanBlueLight
import java.util.Locale

@Composable
fun MarketFinderScreen(
    uiState: MarketFinderUiState,
    districtQuery: String,
    permissionDeniedOrUnavailable: Boolean,
    strings: AppStrings,
    onDistrictQueryChange: (String) -> Unit,
    onLocationPermissionResult: (Boolean) -> Unit,
    onSearchByGps: () -> Unit,
    onSearchByDistrict: () -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showManualInput by remember(permissionDeniedOrUnavailable) {
        mutableStateOf(permissionDeniedOrUnavailable)
    }
    var selectedBrandFilter by remember { mutableStateOf<String?>(null) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        showManualInput = !granted
        onLocationPermissionResult(granted)
    }

    // Request location permission automatically upon entering Market Bul (if not already fetched)
    LaunchedEffect(Unit) {
        if (uiState is MarketFinderUiState.Idle) {
            if (LocationHelper.hasLocationPermission(context)) {
                onSearchByGps()
            } else {
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }
    }

    fun openGoogleMapsDirections(market: MarketResult) {
        val url = "https://www.google.com/maps/dir/?api=1&destination=${market.latitude},${market.longitude}"
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            onToast(strings.marketMapsError)
        } catch (_: Exception) {
            onToast(strings.marketMapsError)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        FCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                        imageVector = Icons.Filled.Storefront,
                        contentDescription = null,
                        tint = FSurfaceWhite,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.marketTitle,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = strings.marketSubtitle,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = FGrayText
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = FurkanBlueLight,
                border = BorderStroke(1.5.dp, FurkanBlue),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = strings.marketAllowedBrandsLabel,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = FurkanBlueDark,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FShadowButton(
                    onClick = {
                        if (LocationHelper.hasLocationPermission(context)) {
                            showManualInput = false
                            onSearchByGps()
                        } else {
                            locationPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    },
                    backgroundColor = if (!showManualInput) FurkanBlue else FSurfaceWhite,
                    pressedColor = if (!showManualInput) FurkanBlueDark else FSurfaceCard,
                    shadowOffset = 2.dp,
                    testTag = "market_use_gps_btn",
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.MyLocation,
                        contentDescription = null,
                        tint = if (!showManualInput) FSurfaceWhite else FBlack,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = strings.marketUseGpsBtn,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (!showManualInput) FSurfaceWhite else FBlack,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                FShadowButton(
                    onClick = { showManualInput = true },
                    backgroundColor = if (showManualInput) FurkanBlue else FSurfaceWhite,
                    pressedColor = if (showManualInput) FurkanBlueDark else FSurfaceCard,
                    shadowOffset = 2.dp,
                    testTag = "market_manual_toggle_btn",
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = if (showManualInput) FSurfaceWhite else FBlack,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = strings.marketManualToggleBtn,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (showManualInput) FSurfaceWhite else FBlack,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (showManualInput || permissionDeniedOrUnavailable) {
                Spacer(Modifier.height(12.dp))

                if (permissionDeniedOrUnavailable) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(FNoticeBg)
                            .border(1.5.dp, FNoticeBorder, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = strings.marketPermissionNeededDesc,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = FNoticeText,
                            lineHeight = 15.5.sp
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FTextField(
                        value = districtQuery,
                        onValueChange = onDistrictQueryChange,
                        placeholder = strings.marketDistrictPlaceholder,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { onSearchByDistrict() }),
                        testTag = "market_district_input",
                        modifier = Modifier.weight(1f)
                    )
                    FShadowButton(
                        onClick = onSearchByDistrict,
                        backgroundColor = FurkanBlue,
                        pressedColor = FurkanBlueDark,
                        shadowOffset = 2.dp,
                        testTag = "market_district_search_btn",
                        modifier = Modifier.width(86.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = strings.marketSearchDistrictBtn,
                            tint = FSurfaceWhite,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = strings.marketSearchDistrictBtn,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = FSurfaceWhite,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Results Section
        when (uiState) {
            is MarketFinderUiState.Idle -> Unit

            is MarketFinderUiState.Locating,
            is MarketFinderUiState.Loading -> {
                FCardWhite {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            color = FurkanBlue,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = if (uiState is MarketFinderUiState.Locating) {
                                strings.marketLocating
                            } else {
                                strings.marketLoading
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = FBlack
                        )
                    }
                }
            }

            is MarketFinderUiState.Error -> {
                ApiErrorCard(
                    message = uiState.message,
                    testTag = "market_error_card"
                )
            }

            is MarketFinderUiState.Success -> {
                // Hard client-side radius filter: never show branches beyond 1500 m
                val withinRadius = remember(uiState.markets) {
                    uiState.markets
                        .filter { it.distanceMeters <= MarketFinderService.MAX_RADIUS_M }
                        .sortedBy { it.distanceMeters }
                }
                val filteredMarkets = remember(withinRadius, selectedBrandFilter) {
                    if (selectedBrandFilter == null) {
                        withinRadius
                    } else {
                        withinRadius.filter { it.brand == selectedBrandFilter }
                    }
                }

                // Live coordinates (lat, lng, ±acc m) + Konumu Yenile button
                FCardWhite(padding = 12.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            val coordText = String.format(
                                Locale.US,
                                "%.5f, %.5f",
                                uiState.latitude,
                                uiState.longitude
                            )
                            val accSuffix = uiState.accuracyMeters?.let { " • ±$it m" }.orEmpty()
                            Text(
                                text = uiState.locationLabel,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = FBlack,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$coordText$accSuffix",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = FurkanBlue,
                                modifier = Modifier.testTag("market_coordinates_text")
                            )
                        }
                        FShadowButton(
                            onClick = {
                                if (LocationHelper.hasLocationPermission(context)) {
                                    showManualInput = false
                                    onSearchByGps()
                                } else {
                                    locationPermissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                }
                            },
                            backgroundColor = FSurfaceWhite,
                            pressedColor = FSurfaceCard,
                            shadowOffset = 2.dp,
                            testTag = "market_refresh_location_btn",
                            modifier = Modifier.width(134.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = null,
                                tint = FBlack,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = strings.marketRefreshLocationBtn,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = FBlack,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Optional brand filter pills (only the 6 accepted brands)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BrandFilterChip(
                        label = strings.marketFilterAll,
                        active = selectedBrandFilter == null,
                        onClick = { selectedBrandFilter = null }
                    )
                    MarketFinderService.ALLOWED_BRANDS.forEach { brand ->
                        BrandFilterChip(
                            label = brand,
                            active = selectedBrandFilter == brand,
                            onClick = {
                                selectedBrandFilter = if (selectedBrandFilter == brand) null else brand
                            }
                        )
                    }
                }

                FCardWhite(padding = 0.dp) {
                    // Location summary bar + table header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(FSurfaceCard)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = FurkanBlue,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = uiState.locationLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = FBlack,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = FSurfaceWhite,
                            border = BorderStroke(1.5.dp, FBlack)
                        ) {
                            Text(
                                text = "${filteredMarkets.size}",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = FBlack,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    HorizontalDivider(thickness = 2.dp, color = FBlack)

                    if (filteredMarkets.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = strings.marketNoResults,
                                style = MaterialTheme.typography.bodySmall,
                                color = FGrayText,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        // Crisp table header row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(FSurfaceWhite)
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.marketResultsHeader,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = FGrayMuted,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = strings.marketActionCol,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = FGrayMuted,
                                modifier = Modifier.padding(end = 12.dp)
                            )
                        }

                        filteredMarkets.forEachIndexed { index, market ->
                            HorizontalDivider(thickness = 1.dp, color = FGrayDivider)
                            MarketTableRow(
                                market = market,
                                strings = strings,
                                onDirectionsClick = { openGoogleMapsDirections(market) },
                                modifier = Modifier.testTag("market_row_${index}")
                            )
                        }
                    }
                }
            }
        }

        MandatoryWarningBox(text = strings.warningBox)
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun BrandFilterChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = if (active) FurkanBlue else FSurfaceWhite,
        border = BorderStroke(2.dp, FBlack),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (active) FSurfaceWhite else FBlack,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun MarketTableRow(
    market: MarketResult,
    strings: AppStrings,
    onDirectionsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(FSurfaceWhite)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = market.displayName,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = FBlack,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${market.distanceMeters} m",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = FurkanBlue
            )
        }

        FShadowButton(
            onClick = onDirectionsClick,
            backgroundColor = FurkanBlue,
            pressedColor = FurkanBlueDark,
            shadowOffset = 2.dp,
            testTag = "market_directions_${market.id}",
            modifier = Modifier.width(122.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Directions,
                contentDescription = null,
                tint = FSurfaceWhite,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = strings.marketDirectionsBtn,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = FSurfaceWhite,
                maxLines = 1
            )
        }
    }
}
