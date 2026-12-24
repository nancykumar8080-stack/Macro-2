package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.MacroAccessibilityService
import com.example.ui.MacroUiState
import com.example.ui.theme.PreviewDarkEnd
import com.example.ui.theme.PreviewDarkStart
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun MacroScreen(
    isAccessibilityConnected: Boolean,
    macroState: MacroUiState,
    onOpenAccessibilitySettings: () -> Unit,
    onTapDurationChange: (Long) -> Unit,
    onRepeatCountChange: (Int) -> Unit,
    onIntervalMsChange: (Long) -> Unit,
    onTargetHit: () -> Unit,
    onRecordDispatch: (String, Boolean) -> Unit,
    onBurstRunningChange: (Boolean) -> Unit,
    onResetCounters: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val localView = LocalView.current
    var showDisclosure by remember { mutableStateOf(false) }
    var targetScreenCenter by remember { mutableStateOf(Offset.Zero) }
    val pulseRadius = remember { Animatable(0f) }
    val pulseAlpha = remember { Animatable(0f) }

    fun triggerRipple() {
        scope.launch {
            pulseRadius.snapTo(0.18f)
            pulseAlpha.snapTo(0.95f)
            launch {
                pulseRadius.animateTo(1f, tween(380))
            }
            pulseAlpha.animateTo(0f, tween(420))
        }
    }

    if (showDisclosure) {
        AlertDialog(
            onDismissRequest = { showDisclosure = false },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.AccessibilityNew,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = { Text("Enable Touch Macro Service") },
            text = {
                Text(
                    text = "NebulaTouch uses Android's Accessibility gesture API solely to dispatch user-initiated tap gestures for the touch test utility. It never reads screen text, captures screenshots, or collects personal data.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDisclosure = false
                        onOpenAccessibilitySettings()
                    },
                    modifier = Modifier.testTag("confirm_accessibility_settings")
                ) {
                    Text("Open Settings")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDisclosure = false }) {
                    Text("Cancel")
                }
            }
        )
    }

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Touch Macro",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Gesture dispatch & calibration pad",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onResetCounters,
                    modifier = Modifier.testTag("reset_macro_counters")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Reset tap counters",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Accessibility Service Status Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = if (isAccessibilityConnected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                else MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isAccessibilityConnected) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                    else MaterialTheme.colorScheme.outline
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isAccessibilityConnected) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceContainerHighest
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isAccessibilityConnected) Icons.Rounded.CheckCircle
                                else Icons.Rounded.AccessibilityNew,
                                contentDescription = null,
                                tint = if (isAccessibilityConnected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isAccessibilityConnected) "Gesture Service Active"
                                else "Gesture Service Off",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isAccessibilityConnected) "Ready to dispatch test taps via Accessibility API."
                                else "Required only to dispatch automated tap gestures.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { showDisclosure = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("open_accessibility_settings_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            if (isAccessibilityConnected) "Manage Accessibility Settings"
                            else "Enable Macro Service"
                        )
                    }
                }
            }

            // Live Metrics Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(
                    label = "DISPATCHED",
                    value = macroState.dispatchedCount.toString(),
                    accent = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = "TARGET HITS",
                    value = macroState.hitCount.toString(),
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = "DURATION",
                    value = "${macroState.tapDurationMs}ms",
                    accent = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
            }

            // Interactive Target Test Pad
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Test Target Pad",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = macroState.lastStatus,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.radialGradient(listOf(PreviewDarkEnd, PreviewDarkStart)))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                            .onGloballyPositioned { coords ->
                                val loc = IntArray(2)
                                localView.getLocationOnScreen(loc)
                                val pos = coords.positionInWindow()
                                targetScreenCenter = Offset(
                                    x = loc[0] + pos.x + coords.size.width / 2f,
                                    y = loc[1] + pos.y + coords.size.height / 2f
                                )
                            }
                            .clickable {
                                onTargetHit()
                                triggerRipple()
                            }
                            .testTag("macro_target_pad"),
                        contentAlignment = Alignment.Center
                    ) {
                        val ringColor = MaterialTheme.colorScheme.primary
                        val secondaryColor = MaterialTheme.colorScheme.secondary
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val maxR = size.minDimension * 0.42f
                            drawCircle(
                                color = Color.White.copy(alpha = 0.08f),
                                radius = maxR,
                                center = center,
                                style = Stroke(width = 1.5f)
                            )
                            drawCircle(
                                color = ringColor.copy(alpha = 0.25f),
                                radius = maxR * 0.56f,
                                center = center,
                                style = Stroke(width = 2f)
                            )
                            if (pulseAlpha.value > 0.01f) {
                                drawCircle(
                                    color = secondaryColor.copy(alpha = pulseAlpha.value),
                                    radius = maxR * pulseRadius.value,
                                    center = center,
                                    style = Stroke(width = 5f)
                                )
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                                    .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.TouchApp,
                                    contentDescription = "Tap test target",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = "TAP OR TEST DISPATCH",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFDDEBF6)
                            )
                            Text(
                                text = "(${targetScreenCenter.x.toInt()}, ${targetScreenCenter.y.toInt()}) px",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF94A6B8)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            val service = MacroAccessibilityService.instance
                            if (service == null) {
                                onRecordDispatch("Service off", false)
                                showDisclosure = true
                                return@Button
                            }
                            if (macroState.isRunningBurst) return@Button
                            val cx = targetScreenCenter.x
                            val cy = targetScreenCenter.y
                            if (cx <= 0f || cy <= 0f) {
                                onRecordDispatch("Target not ready", false)
                                return@Button
                            }
                            scope.launch {
                                onBurstRunningChange(true)
                                val count = macroState.repeatCount
                                repeat(count) { index ->
                                    val ok = service.tapAt(
                                        x = cx,
                                        y = cy,
                                        durationMs = macroState.tapDurationMs,
                                        onResult = { completed ->
                                            if (completed) {
                                                onRecordDispatch("Tap ${index + 1}/$count ok", true)
                                            } else {
                                                onRecordDispatch("Gesture cancelled", false)
                                            }
                                        }
                                    )
                                    if (!ok) {
                                        onRecordDispatch("Dispatch refused", false)
                                    }
                                    if (index < count - 1) {
                                        delay(macroState.intervalMs)
                                    }
                                }
                                onBurstRunningChange(false)
                            }
                        },
                        enabled = !macroState.isRunningBurst,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("dispatch_test_tap_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TouchApp,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.size(8.dp))
                        Text(
                            text = if (macroState.repeatCount > 1) "Dispatch ${macroState.repeatCount}x Tap Burst"
                            else "Dispatch Test Tap",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            // Gesture Timing Controls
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
                    Text(
                        text = "Gesture Parameters",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    MacroSlider(
                        label = "Hold Duration",
                        valueText = "${macroState.tapDurationMs} ms",
                        value = macroState.tapDurationMs.toFloat(),
                        valueRange = 15f..250f,
                        onValueChange = { onTapDurationChange(it.toLong()) },
                        testTag = "slider_tap_duration"
                    )

                    MacroSlider(
                        label = "Burst Count",
                        valueText = "${macroState.repeatCount} tap${if (macroState.repeatCount > 1) "s" else ""}",
                        value = macroState.repeatCount.toFloat(),
                        valueRange = 1f..5f,
                        steps = 3,
                        onValueChange = { onRepeatCountChange(it.toInt()) },
                        testTag = "slider_repeat_count"
                    )

                    MacroSlider(
                        label = "Interval Between Taps",
                        valueText = "${macroState.intervalMs} ms",
                        value = macroState.intervalMs.toFloat(),
                        valueRange = 80f..600f,
                        onValueChange = { onIntervalMsChange(it.toLong()) },
                        testTag = "slider_tap_interval"
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = accent
            )
        }
    }
}

@Composable
private fun MacroSlider(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    testTag: String,
    steps: Int = 0
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(valueText, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            modifier = Modifier.testTag(testTag),
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
            )
        )
    }
}
