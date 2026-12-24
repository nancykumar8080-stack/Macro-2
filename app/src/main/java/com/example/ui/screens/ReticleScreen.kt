package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.CrosshairSettings
import com.example.CrosshairStyle
import com.example.ui.PermissionStatus
import com.example.ui.PreviewBackdrop
import com.example.ui.components.ReticlePreviewCard

private data class ReticleColorOption(
    val label: String,
    val hex: String,
    val color: Color
)

private val reticleColors = listOf(
    ReticleColorOption("Mint", "#00FF88", Color(0xFF00FF88)),
    ReticleColorOption("Cyan", "#00E5FF", Color(0xFF00E5FF)),
    ReticleColorOption("Red", "#FF3B30", Color(0xFFFF3B30)),
    ReticleColorOption("Amber", "#FFCC00", Color(0xFFFFCC00)),
    ReticleColorOption("Magenta", "#FF4FD8", Color(0xFFFF4FD8)),
    ReticleColorOption("White", "#FFFFFF", Color(0xFFFFFFFF))
)

@Composable
fun ReticleScreen(
    settings: CrosshairSettings,
    isOverlayRunning: Boolean,
    backdrop: PreviewBackdrop,
    permissions: PermissionStatus,
    onBackdropSelected: (PreviewBackdrop) -> Unit,
    onStartOverlay: () -> Unit,
    onStopOverlay: () -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onColorSelected: (String) -> Unit,
    onStyleSelected: (CrosshairStyle) -> Unit,
    onArmLengthChange: (Float) -> Unit,
    onGapChange: (Float) -> Unit,
    onOverlaySizeChange: (Int) -> Unit,
    onStrokeWidthChange: (Float) -> Unit,
    onDotRadiusChange: (Float) -> Unit,
    onOpacityChange: (Float) -> Unit,
    onToggleCenterDot: (Boolean) -> Unit,
    onToggleOutline: (Boolean) -> Unit,
    onNudgeOffset: (Int, Int) -> Unit,
    onCenterOffset: () -> Unit,
    onResetDefault: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "NebulaTouch",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Floating crosshair & precision tuning",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onResetDefault,
                    modifier = Modifier.testTag("reset_defaults_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = "Reset reticle defaults",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Live Preview
            ReticlePreviewCard(
                settings = settings,
                isOverlayRunning = isOverlayRunning,
                backdrop = backdrop,
                onBackdropSelected = onBackdropSelected
            )

            // Primary Start / Stop CTA Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onStartOverlay,
                    enabled = !isOverlayRunning,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("start_overlay_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.size(8.dp))
                    Text("Start Overlay", style = MaterialTheme.typography.labelLarge)
                }

                OutlinedButton(
                    onClick = onStopOverlay,
                    enabled = isOverlayRunning,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("stop_overlay_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isOverlayRunning) MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                        else MaterialTheme.colorScheme.outline
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (isOverlayRunning) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Stop,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.size(8.dp))
                    Text("Stop Overlay", style = MaterialTheme.typography.labelLarge)
                }
            }

            // Permission hints
            AnimatedVisibility(visible = !permissions.canDrawOverlays || !permissions.hasNotificationPermission) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!permissions.canDrawOverlays) {
                        PermissionCard(
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.Layers,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary
                                )
                            },
                            title = "Overlay permission required",
                            subtitle = "Enable Display over other apps to show your reticle.",
                            actionLabel = "Grant",
                            onAction = onRequestOverlayPermission,
                            testTag = "grant_overlay_permission_button"
                        )
                    }
                    if (!permissions.hasNotificationPermission) {
                        PermissionCard(
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                            },
                            title = "Notification permission optional",
                            subtitle = "Shows a quick Stop control while the reticle is active.",
                            actionLabel = "Allow",
                            onAction = onRequestNotificationPermission,
                            testTag = "grant_notification_permission_button"
                        )
                    }
                }
            }

            // Reticle Style Section
            SectionCard(title = "Reticle Style") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(CrosshairStyle.entries, key = { it.id }) { style ->
                        val selected = settings.style == style
                        StyleOptionTile(
                            style = style,
                            selected = selected,
                            accentColor = parseHexColor(settings.colorHex),
                            onClick = { onStyleSelected(style) }
                        )
                    }
                }
            }

            // Color Section
            SectionCard(title = "Reticle Color") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(reticleColors, key = { it.hex }) { option ->
                        val selected = settings.colorHex.equals(option.hex, ignoreCase = true)
                        Surface(
                            onClick = { onColorSelected(option.hex) },
                            modifier = Modifier.testTag("color_${option.label.lowercase()}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MaterialTheme.colorScheme.surfaceContainerHighest
                            else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) option.color
                                else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(option.color)
                                        .border(1.dp, Color.Black.copy(alpha = 0.35f), CircleShape)
                                )
                                Text(
                                    text = option.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (selected) MaterialTheme.colorScheme.onSurface
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Precision Sliders Card
            SectionCard(
                title = "Dimensions & Visibility",
                trailing = {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            ) {
                if (settings.style != CrosshairStyle.DOT) {
                    PrecisionSlider(
                        label = "Arm Length",
                        valueText = "${settings.armLengthPx.toInt()} px",
                        value = settings.armLengthPx,
                        valueRange = 6f..64f,
                        onValueChange = onArmLengthChange,
                        testTag = "slider_arm_length"
                    )
                    PrecisionSlider(
                        label = "Center Gap",
                        valueText = "${settings.gapPx.toInt()} px",
                        value = settings.gapPx,
                        valueRange = 0f..32f,
                        onValueChange = onGapChange,
                        testTag = "slider_center_gap"
                    )
                    PrecisionSlider(
                        label = "Line Thickness",
                        valueText = "${String.format("%.1f", settings.strokeWidthPx)} px",
                        value = settings.strokeWidthPx,
                        valueRange = 1.5f..8f,
                        onValueChange = onStrokeWidthChange,
                        testTag = "slider_stroke_width"
                    )
                }

                PrecisionSlider(
                    label = "Overlay Box",
                    valueText = "${settings.overlaySizeDp} dp",
                    value = settings.overlaySizeDp.toFloat(),
                    valueRange = 72f..220f,
                    onValueChange = { onOverlaySizeChange(it.toInt()) },
                    testTag = "slider_overlay_size"
                )

                PrecisionSlider(
                    label = "Opacity",
                    valueText = "${(settings.opacity * 100).toInt()}%",
                    value = settings.opacity,
                    valueRange = 0.25f..1f,
                    onValueChange = onOpacityChange,
                    testTag = "slider_opacity"
                )

                if (settings.showCenterDot || settings.style == CrosshairStyle.DOT) {
                    PrecisionSlider(
                        label = "Center Dot Size",
                        valueText = "${String.format("%.1f", settings.dotRadiusPx)} px",
                        value = settings.dotRadiusPx,
                        valueRange = 1.5f..12f,
                        onValueChange = onDotRadiusChange,
                        testTag = "slider_dot_radius"
                    )
                }

                Spacer(Modifier.height(4.dp))

                ToggleSettingRow(
                    title = "Contrast Outline",
                    subtitle = "Dark halo keeps the reticle legible on bright backgrounds",
                    checked = settings.showOutline,
                    onCheckedChange = onToggleOutline,
                    testTag = "switch_outline"
                )

                if (settings.style != CrosshairStyle.DOT) {
                    ToggleSettingRow(
                        title = "Center Dot",
                        subtitle = "Show a pinpoint anchor dot at the exact middle",
                        checked = settings.showCenterDot,
                        onCheckedChange = onToggleCenterDot,
                        testTag = "switch_center_dot"
                    )
                }
            }

            // Micro-Alignment Card
            SectionCard(title = "Center Calibration") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Micro Offset",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "X: ${settings.offsetXDp} dp   Y: ${settings.offsetYDp} dp",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Nudge 1 dp per tap for device cutouts",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Compact D-pad preserving 48dp touch targets
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        FilledTonalIconButton(
                            onClick = { onNudgeOffset(0, -1) },
                            modifier = Modifier.testTag("nudge_up"),
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                        ) {
                            Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Move reticle up")
                        }
                        Row {
                            FilledTonalIconButton(
                                onClick = { onNudgeOffset(-1, 0) },
                                modifier = Modifier.testTag("nudge_left"),
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                            ) {
                                Icon(Icons.Rounded.KeyboardArrowLeft, contentDescription = "Move reticle left")
                            }
                            FilledTonalIconButton(
                                onClick = onCenterOffset,
                                modifier = Modifier.testTag("nudge_center"),
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            ) {
                                Icon(
                                    Icons.Rounded.CenterFocusStrong,
                                    contentDescription = "Re-center reticle",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            FilledTonalIconButton(
                                onClick = { onNudgeOffset(1, 0) },
                                modifier = Modifier.testTag("nudge_right"),
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                            ) {
                                Icon(Icons.Rounded.KeyboardArrowRight, contentDescription = "Move reticle right")
                            }
                        }
                        FilledTonalIconButton(
                            onClick = { onNudgeOffset(0, 1) },
                            modifier = Modifier.testTag("nudge_down"),
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                        ) {
                            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Move reticle down")
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun StyleOptionTile(
    style: CrosshairStyle,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.testTag("style_${style.id}"),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Canvas(modifier = Modifier.size(28.dp)) {
                val c = Offset(size.width / 2f, size.height / 2f)
                val tint = if (selected) accentColor else Color(0xFF94A6B8)
                val stroke = 2.4.dp.toPx()
                when (style) {
                    CrosshairStyle.CROSS -> {
                        drawLine(tint, Offset(c.x - 11.dp.toPx(), c.y), Offset(c.x - 4.dp.toPx(), c.y), stroke, StrokeCap.Round)
                        drawLine(tint, Offset(c.x + 4.dp.toPx(), c.y), Offset(c.x + 11.dp.toPx(), c.y), stroke, StrokeCap.Round)
                        drawLine(tint, Offset(c.x, c.y - 11.dp.toPx()), Offset(c.x, c.y - 4.dp.toPx()), stroke, StrokeCap.Round)
                        drawLine(tint, Offset(c.x, c.y + 4.dp.toPx()), Offset(c.x, c.y + 11.dp.toPx()), stroke, StrokeCap.Round)
                        drawCircle(tint, 2.dp.toPx(), c)
                    }
                    CrosshairStyle.T_SHAPE -> {
                        drawLine(tint, Offset(c.x - 11.dp.toPx(), c.y), Offset(c.x - 4.dp.toPx(), c.y), stroke, StrokeCap.Round)
                        drawLine(tint, Offset(c.x + 4.dp.toPx(), c.y), Offset(c.x + 11.dp.toPx(), c.y), stroke, StrokeCap.Round)
                        drawLine(tint, Offset(c.x, c.y + 4.dp.toPx()), Offset(c.x, c.y + 11.dp.toPx()), stroke, StrokeCap.Round)
                        drawCircle(tint, 2.dp.toPx(), c)
                    }
                    CrosshairStyle.CIRCLE_DOT -> {
                        drawCircle(tint, 9.dp.toPx(), c, style = Stroke(width = stroke))
                        drawCircle(tint, 2.4.dp.toPx(), c)
                    }
                    CrosshairStyle.DIAGONAL_X -> {
                        val i = 3.5.dp.toPx()
                        val o = 10.dp.toPx()
                        drawLine(tint, Offset(c.x - o, c.y - o), Offset(c.x - i, c.y - i), stroke, StrokeCap.Round)
                        drawLine(tint, Offset(c.x + i, c.y - i), Offset(c.x + o, c.y - o), stroke, StrokeCap.Round)
                        drawLine(tint, Offset(c.x - o, c.y + o), Offset(c.x - i, c.y + i), stroke, StrokeCap.Round)
                        drawLine(tint, Offset(c.x + i, c.y + i), Offset(c.x + o, c.y + o), stroke, StrokeCap.Round)
                    }
                    CrosshairStyle.DOT -> {
                        drawCircle(tint, 5.dp.toPx(), c)
                    }
                }
            }
            Text(
                text = style.label,
                style = MaterialTheme.typography.bodySmall,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                trailing?.invoke()
            }
            content()
        }
    }
}

@Composable
private fun PrecisionSlider(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    testTag: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            modifier = Modifier.testTag(testTag),
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
            )
        )
    }
}

@Composable
private fun ToggleSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun PermissionCard(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String,
    actionLabel: String,
    onAction: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            icon()
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            OutlinedButton(
                onClick = onAction,
                modifier = Modifier.testTag(testTag),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(actionLabel)
            }
        }
    }
}

private fun parseHexColor(hex: String): Color =
    runCatching { Color(android.graphics.Color.parseColor(hex)) }
        .getOrElse { Color(0xFF00FF88) }
