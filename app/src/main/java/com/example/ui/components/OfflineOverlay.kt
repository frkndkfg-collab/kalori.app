package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.ChampagneBorder
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.EmeraldRing
import com.example.ui.theme.FBackground
import com.example.ui.theme.FGrayText
import com.example.ui.theme.FInkDark
import com.example.ui.theme.FSurfaceWhite
import com.example.ui.theme.ForestEmerald
import com.example.ui.theme.MintSurface

/**
 * Full-screen emerald frosted-glass offline overlay shown only when internet connectivity is lost.
 * Automatically disappears when connectivity returns; preserves all local data.
 */
@Composable
fun OfflineOverlay(
    visible: Boolean,
    strings: AppStrings,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            FBackground.copy(alpha = 0.96f),
                            MintSurface.copy(alpha = 0.98f)
                        )
                    )
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .padding(horizontal = 24.dp)
                .testTag("offline_overlay"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 380.dp)
                    .fillMaxWidth()
                    .shadow(
                        elevation = 16.dp,
                        shape = RoundedCornerShape(28.dp),
                        ambientColor = ForestEmerald.copy(alpha = 0.14f),
                        spotColor = ForestEmerald.copy(alpha = 0.16f)
                    )
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color(0xF2FFFFFF))
                    .border(1.2.dp, EmeraldRing.copy(alpha = 0.6f), RoundedCornerShape(28.dp))
                    .padding(horizontal = 24.dp, vertical = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(MintSurface, Color(0xFFDCEEE3)))
                        )
                        .border(2.dp, ChampagneBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.WifiOff,
                        contentDescription = strings.offlineTitle,
                        tint = ForestEmerald,
                        modifier = Modifier.size(38.dp)
                    )
                }

                Text(
                    text = strings.offlineTitle,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = FInkDark,
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp
                )

                Text(
                    text = strings.offlineSubtitle,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = FGrayText,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )

                Spacer(Modifier.height(4.dp))

                Button(
                    onClick = onRetry,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ForestEmerald,
                        contentColor = FSurfaceWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("offline_retry_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = null,
                        tint = FSurfaceWhite,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.size(8.dp))
                    Text(
                        text = strings.offlineRetryBtn,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FSurfaceWhite
                    )
                }

                Text(
                    text = "Yerel verileriniz güvende tutuluyor.",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = EmeraldMint
                )
            }
        }
    }
}
