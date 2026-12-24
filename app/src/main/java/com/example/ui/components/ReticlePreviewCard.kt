package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.CrosshairSettings
import com.example.CrosshairView
import com.example.ui.PreviewBackdrop
import com.example.ui.theme.PreviewDarkEnd
import com.example.ui.theme.PreviewDarkStart
import com.example.ui.theme.PreviewDesertEnd
import com.example.ui.theme.PreviewDesertStart
import com.example.ui.theme.PreviewSkyEnd
import com.example.ui.theme.PreviewSkyStart

@Composable
fun ReticlePreviewCard(
    settings: CrosshairSettings,
    isOverlayRunning: Boolean,
    backdrop: PreviewBackdrop,
    onBackdropSelected: (PreviewBackdrop) -> Unit,
    modifier: Modifier = Modifier
) {
    val startColor by animateColorAsState(
        targetValue = when (backdrop) {
            PreviewBackdrop.DARK -> PreviewDarkStart
            PreviewBackdrop.DAY -> PreviewSkyStart
            PreviewBackdrop.DESERT -> PreviewDesertStart
        },
        animationSpec = tween(220),
        label = "preview_start"
    )
    val endColor by animateColorAsState(
        targetValue = when (backdrop) {
            PreviewBackdrop.DARK -> PreviewDarkEnd
            PreviewBackdrop.DAY -> PreviewSkyEnd
            PreviewBackdrop.DESERT -> PreviewDesertEnd
        },
        animationSpec = tween(220),
        label = "preview_end"
    )
    val gridColor = when (backdrop) {
        PreviewBackdrop.DARK -> Color.White.copy(alpha = 0.06f)
        PreviewBackdrop.DAY -> Color(0xFF0E1B2A).copy(alpha = 0.09f)
        PreviewBackdrop.DESERT -> Color(0xFF3E2914).copy(alpha = 0.10f)
    }
    val hudTint = when (backdrop) {
        PreviewBackdrop.DARK -> Color(0xFFDDEBF6)
        PreviewBackdrop.DAY -> Color(0xFF0F2133)
        PreviewBackdrop.DESERT -> Color(0xFF2B1C0E)
    }

    val pulse = rememberInfiniteTransition(label = "live_pulse")
    val pulseAlpha by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("reticle_preview_card"),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp)
                    .background(Brush.radialGradient(listOf(endColor, startColor)))
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val step = 28.dp.toPx()
                    var x = step
                    while (x < size.width) {
                        drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), 1f)
                        x += step
                    }
                    var y = step
                    while (y < size.height) {
                        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), 1f)
                        y += step
                    }
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                    drawLine(
                        color = gridColor.copy(alpha = (gridColor.alpha * 2.2f).coerceAtMost(0.35f)),
                        start = Offset(0f, cy),
                        end = Offset(size.width, cy),
                        strokeWidth = 1.5f,
                        pathEffect = dash
                    )
                    drawLine(
                        color = gridColor.copy(alpha = (gridColor.alpha * 2.2f).coerceAtMost(0.35f)),
                        start = Offset(cx, 0f),
                        end = Offset(cx, size.height),
                        strokeWidth = 1.5f,
                        pathEffect = dash
                    )
                    drawCircle(
                        color = gridColor.copy(alpha = (gridColor.alpha * 2f).coerceAtMost(0.28f)),
                        radius = size.minDimension * 0.34f,
                        center = Offset(cx, cy),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5f)
                    )
                }

                // Actual CrosshairView so preview renders identically to overlay
                AndroidView(
                    factory = { context -> CrosshairView(context) },
                    update = { view -> view.applySettings(settings) },
                    modifier = Modifier
                        .offset(
                            x = (settings.offsetXDp * 0.5f).dp,
                            y = (settings.offsetYDp * 0.5f).dp
                        )
                        .size(settings.overlaySizeDp.dp)
                )

                // Top status pill
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.Black.copy(alpha = 0.42f))
                        .border(
                            1.dp,
                            if (isOverlayRunning) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                            else Color.White.copy(alpha = 0.16f),
                            RoundedCornerShape(50)
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .alpha(if (isOverlayRunning) pulseAlpha else 1f)
                            .clip(CircleShape)
                            .background(
                                if (isOverlayRunning) MaterialTheme.colorScheme.primary
                                else Color(0xFF94A6B8)
                            )
                    )
                    Text(
                        text = if (isOverlayRunning) "OVERLAY LIVE" else "PREVIEW",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isOverlayRunning) MaterialTheme.colorScheme.primary else Color(0xFFEAF2F8)
                    )
                }

                // Offset telemetry pill
                Text(
                    text = "Δ ${settings.offsetXDp}, ${settings.offsetYDp} dp",
                    style = MaterialTheme.typography.labelSmall,
                    color = hudTint.copy(alpha = 0.85f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(14.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (backdrop == PreviewBackdrop.DARK) Color.Black.copy(alpha = 0.36f)
                            else Color.White.copy(alpha = 0.42f)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )

                // Dimensions telemetry bottom-left
                Text(
                    text = "${settings.style.label.uppercase()}  •  ${settings.overlaySizeDp}dp  •  ${(settings.opacity * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = hudTint.copy(alpha = 0.85f),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                )
            }

            // Backdrop switcher strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Contrast Test",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    PreviewBackdrop.entries.forEach { option ->
                        val selected = backdrop == option
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("backdrop_${option.name.lowercase()}")
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primaryContainer
                                    else Color.Transparent
                                )
                                .border(
                                    width = if (selected) 1.dp else 0.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                                    else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onBackdropSelected(option) }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MiniReticleThumbnail(
    settings: CrosshairSettings,
    modifier: Modifier = Modifier
) {
    val scaled = settings.copy(
        armLengthPx = (settings.armLengthPx * 0.72f).coerceIn(6f, 22f),
        gapPx = (settings.gapPx * 0.65f).coerceIn(0f, 12f),
        strokeWidthPx = (settings.strokeWidthPx * 0.85f).coerceIn(2f, 4.5f),
        dotRadiusPx = (settings.dotRadiusPx * 0.85f).coerceIn(2f, 6f)
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.radialGradient(
                    listOf(PreviewDarkEnd, PreviewDarkStart)
                )
            )
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            factory = { ctx -> CrosshairView(ctx) },
            update = { view -> view.applySettings(scaled) },
            modifier = Modifier.size(56.dp)
        )
    }
}
