package com.helium.launcher.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.helium.launcher.ui.components.HeliumCard
import com.helium.launcher.ui.components.PillButton
import com.helium.launcher.ui.theme.Helium

@Composable
fun OnboardingOverlay(
    isDefaultHome: Boolean,
    onSetHome: () -> Unit,
    onFinish: () -> Unit,
) {
    val palette = Helium.palette

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        palette.background.first(),
                        palette.background[1],
                        palette.background.last(),
                    )
                )
            ),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val radius = size.minDimension * 0.95f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.glowA, Color.Transparent),
                    center = Offset(size.width * 0.75f, size.height * 0.12f),
                    radius = radius,
                ),
                radius = radius,
                center = Offset(size.width * 0.75f, size.height * 0.12f),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(28.dp))

            HeliumMark(96.dp)

            Spacer(Modifier.height(22.dp))
            Text(
                text = "Helium",
                color = palette.text,
                fontSize = 38.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = 6.sp,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "A lighter way to use your phone",
                color = palette.textDim,
                fontSize = 12.5.sp,
                letterSpacing = 0.4.sp,
            )

            Spacer(Modifier.height(34.dp))

            FeatureRow(
                icon = Icons.Rounded.Search,
                title = "Every app, one swipe",
                body = "Scroll up from home to search everything, sorted by what you actually use.",
            )
            Spacer(Modifier.height(12.dp))
            FeatureRow(
                icon = Icons.Rounded.AutoAwesome,
                title = "Helium AI on hold",
                body = "Hold any empty spot on the home screen and Gemini-powered Helium AI opens.",
            )
            Spacer(Modifier.height(12.dp))
            FeatureRow(
                icon = Icons.Rounded.Wallpaper,
                title = "Yours, down to the glass",
                body = "Five full themes, live widgets and any photo as your wallpaper.",
            )

            Spacer(Modifier.weight(1f))

            HeliumCard(
                modifier = Modifier.fillMaxWidth(),
                corner = 22.dp,
                contentPadding = 16.dp,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (isDefaultHome) palette.accent else palette.textDim)
                    )
                    Spacer(Modifier.width(9.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "Home app",
                            color = palette.text,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = if (isDefaultHome) {
                                "Helium is ready to use"
                            } else {
                                "Android will ask you to choose Helium"
                            },
                            color = palette.textDim,
                            fontSize = 10.5.sp,
                        )
                    }
                    if (!isDefaultHome) {
                        PillButton(text = "Set", onClick = onSetHome)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            PillButton(
                text = "Start using Helium",
                onClick = onFinish,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = "You can change all of this later in Settings.",
                color = palette.textDim,
                fontSize = 10.sp,
            )

            Spacer(Modifier.height(22.dp))
        }
    }
}

@Composable
private fun FeatureRow(
    icon: ImageVector,
    title: String,
    body: String,
) {
    val palette = Helium.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(palette.surface)
            .border(1.dp, palette.border, RoundedCornerShape(20.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(palette.surfaceHigh),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(19.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                color = palette.text,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = body,
                color = palette.textDim,
                fontSize = 10.5.sp,
                lineHeight = 15.sp,
            )
        }
    }
}

@Composable
private fun HeliumMark(diameter: Dp) {
    val palette = Helium.palette
    Box(modifier = Modifier.size(diameter), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            drawCircle(color = palette.accent.copy(alpha = 0.14f), radius = radius)
            drawCircle(
                color = palette.accent,
                radius = radius * 0.62f,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
            )
            drawCircle(color = palette.accent, radius = radius * 0.16f)
            drawCircle(
                color = Color.White.copy(alpha = 0.85f),
                radius = radius * 0.07f,
                center = Offset(size.width * 0.74f, size.height * 0.28f),
            )
        }
    }
}
