package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppTab
import com.example.model.ChatMode
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.FBlack
import com.example.ui.theme.FGrayMuted
import com.example.ui.theme.FSurfaceCard
import com.example.ui.theme.FSurfaceWhite
import com.example.ui.theme.FSwitchOffTrack
import com.example.ui.theme.FWarningBg
import com.example.ui.theme.FWarningBorder
import com.example.ui.theme.FurkanBlue
import com.example.ui.theme.FurkanBlueDark
import com.example.ui.theme.FurkanBlueRing

@Composable
fun FCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = FSurfaceCard,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .border(2.dp, FBlack, RoundedCornerShape(16.dp))
            .padding(16.dp),
        content = content
    )
}

@Composable
fun FCardWhite(
    modifier: Modifier = Modifier,
    padding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(FSurfaceWhite)
            .border(2.dp, FBlack, RoundedCornerShape(16.dp))
            .padding(padding),
        content = content
    )
}

@Composable
fun FShadowButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = FurkanBlue,
    pressedColor: Color = FurkanBlueDark,
    shadowOffset: Dp = 3.dp,
    shape: Shape = RoundedCornerShape(14.dp),
    enabled: Boolean = true,
    testTag: String? = null,
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val effectiveOffset = if (isPressed && enabled) 1.dp else shadowOffset
    val topColor = when {
        !enabled -> FSurfaceCard
        isPressed -> pressedColor
        else -> backgroundColor
    }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .padding(bottom = shadowOffset)
    ) {
        // Hard solid black offset shadow matching CSS box-shadow: 0 3px 0 0 #000000
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = shadowOffset)
                .clip(shape)
                .background(FBlack)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = shadowOffset - effectiveOffset)
                .clip(shape)
                .background(topColor)
                .border(2.dp, FBlack, shape)
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = ripple(bounded = true),
                    onClick = onClick
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

@Composable
fun FTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    testTag: String? = null
) {
    val isFocusedState = remember { androidx.compose.runtime.mutableStateOf(false) }
    val borderColor = if (isFocusedState.value) FurkanBlue else FBlack

    androidx.compose.foundation.text.BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = singleLine,
        textStyle = MaterialTheme.typography.bodyMedium.copy(
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = FBlack
        ),
        cursorBrush = androidx.compose.ui.graphics.SolidColor(FurkanBlue),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .onFocusChanged { isFocusedState.value = it.isFocused }
            .clip(RoundedCornerShape(14.dp))
            .background(FSurfaceWhite)
            .border(2.dp, borderColor, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 12.dp),
        decorationBox = { innerTextField ->
            Box(
                contentAlignment = Alignment.CenterStart,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.5.sp),
                        color = FGrayMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                innerTextField()
            }
        }
    )
}

@Composable
fun FToggleSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    testTag: String? = null
) {
    val trackColor = if (checked) FurkanBlue else FSwitchOffTrack
    val thumbAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clickable(
                role = androidx.compose.ui.semantics.Role.Switch,
                onClickLabel = contentDescription,
                onClick = { onCheckedChange(!checked) }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(50.dp)
                .height(28.dp)
                .clip(CircleShape)
                .background(trackColor)
                .border(2.dp, FBlack, CircleShape)
                .padding(horizontal = 3.dp),
            contentAlignment = thumbAlignment
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(FSurfaceWhite)
                    .border(2.dp, FBlack, CircleShape)
            )
        }
    }
}

@Composable
fun MandatoryWarningBox(
    text: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(FWarningBg)
            .border(2.dp, FWarningBorder, RoundedCornerShape(14.dp))
            .padding(12.dp)
            .testTag("mandatory_warning_box"),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(top = 1.dp)
                .size(24.dp)
                .clip(CircleShape)
                .background(FSurfaceWhite)
                .border(2.dp, FBlack, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "!",
                color = FBlack,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 14.sp
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 11.5.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = FBlack
        )
    }
}

@Composable
fun ApiErrorCard(
    message: String,
    modifier: Modifier = Modifier,
    testTag: String = "api_error_card"
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(FWarningBg)
            .border(2.dp, FWarningBorder, RoundedCornerShape(14.dp))
            .padding(12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(top = 1.dp)
                .size(24.dp)
                .clip(CircleShape)
                .background(FSurfaceWhite)
                .border(2.dp, FBlack, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "!",
                color = FBlack,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 14.sp
            )
        }
        androidx.compose.foundation.text.selection.SelectionContainer {
            Text(
                text = message,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 11.5.sp,
                    lineHeight = 16.5.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = FBlack
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FKaloriHeader(
    strings: AppStrings,
    chatMode: ChatMode,
    onSelectChatMode: (ChatMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(FSurfaceWhite.copy(alpha = 0.96f))
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Soft blue F badge + F Kalori title + subtitle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(FurkanBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "F",
                        color = FSurfaceWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Column {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = FBlack, fontWeight = FontWeight.ExtraBold)) {
                                append("F ")
                            }
                            withStyle(SpanStyle(color = FurkanBlue, fontWeight = FontWeight.ExtraBold)) {
                                append("Kalori")
                            }
                        },
                        fontSize = 17.sp,
                        lineHeight = 19.sp
                    )
                    Text(
                        text = strings.headerSubtitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = FGrayMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Right: Kalori / Tarif soft pill toggle
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                ModeToggleChip(
                    label = strings.modeCalorie,
                    active = chatMode == ChatMode.CALORIE,
                    onClick = { onSelectChatMode(ChatMode.CALORIE) },
                    testTag = "header_mode_calorie"
                )
                ModeToggleChip(
                    label = strings.modeRecipe,
                    active = chatMode == ChatMode.RECIPE,
                    onClick = { onSelectChatMode(ChatMode.RECIPE) },
                    testTag = "header_mode_recipe"
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(FSurfaceCard)
        )
    }
}

@Composable
private fun ModeToggleChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val bgColor = if (active) FurkanBlue else FSurfaceCard
    val textColor = if (active) FSurfaceWhite else FBlack
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .semantics {
                role = Role.Button
                selected = active
            }
            .testTag(testTag)
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            maxLines = 1,
            modifier = Modifier
                .clip(CircleShape)
                .background(bgColor)
                .padding(horizontal = 13.dp, vertical = 7.dp)
        )
    }
}


