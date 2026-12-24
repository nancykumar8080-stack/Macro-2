package com.example

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.CenterFocusWeak
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.CenterFocusWeak
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.MainViewModel
import com.example.ui.screens.MacroScreen
import com.example.ui.screens.PresetsScreen
import com.example.ui.screens.ReticleScreen
import com.example.ui.theme.NebulaTouchTheme
import kotlinx.coroutines.launch

private enum class AppDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    RETICLE(
        route = "reticle",
        label = "Reticle",
        selectedIcon = Icons.Rounded.CenterFocusWeak,
        unselectedIcon = Icons.Outlined.CenterFocusWeak
    ),
    PRESETS(
        route = "presets",
        label = "Presets",
        selectedIcon = Icons.Rounded.Bookmarks,
        unselectedIcon = Icons.Outlined.Bookmarks
    ),
    MACRO(
        route = "macro",
        label = "Macro",
        selectedIcon = Icons.Rounded.TouchApp,
        unselectedIcon = Icons.Outlined.TouchApp
    )
}

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            NebulaTouchTheme(darkTheme = true) {
                val lifecycleOwner = LocalLifecycleOwner.current
                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            viewModel.refreshPermissions()
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }

                val snackbarHostState = remember { SnackbarHostState() }
                val scope = rememberCoroutineScope()

                val notificationPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) {
                    viewModel.refreshPermissions()
                }

                NebulaTouchApp(
                    viewModel = viewModel,
                    snackbarHostState = snackbarHostState,
                    onStartOverlay = {
                        if (!Settings.canDrawOverlays(this)) {
                            openOverlaySettings()
                        } else {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !viewModel.permissions.value.hasNotificationPermission
                            ) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            CrosshairForegroundService.start(this)
                            scope.launch {
                                snackbarHostState.showSnackbar("Crosshair overlay started")
                            }
                        }
                    },
                    onStopOverlay = {
                        CrosshairForegroundService.stop(this)
                        scope.launch {
                            snackbarHostState.showSnackbar("Crosshair overlay stopped")
                        }
                    },
                    onRequestOverlayPermission = { openOverlaySettings() },
                    onRequestNotificationPermission = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    },
                    onOpenAccessibilitySettings = {
                        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                    }
                )
            }
        }
    }

    private fun openOverlaySettings() {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:$packageName")
        )
        startActivity(intent)
    }
}

@Composable
private fun NebulaTouchApp(
    viewModel: MainViewModel,
    snackbarHostState: SnackbarHostState,
    onStartOverlay: () -> Unit,
    onStopOverlay: () -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val isOverlayRunning by viewModel.isOverlayRunning.collectAsStateWithLifecycle()
    val backdrop by viewModel.previewBackdrop.collectAsStateWithLifecycle()
    val permissions by viewModel.permissions.collectAsStateWithLifecycle()
    val customPresets by viewModel.customPresets.collectAsStateWithLifecycle()
    val activePresetId by viewModel.activePresetId.collectAsStateWithLifecycle()
    val isAccessibilityConnected by viewModel.isAccessibilityConnected.collectAsStateWithLifecycle()
    val macroState by viewModel.macroState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    var currentDestination by rememberSaveable { mutableStateOf(AppDestination.RETICLE) }

    if (currentDestination != AppDestination.RETICLE) {
        BackHandler {
            currentDestination = AppDestination.RETICLE
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 0.dp
                    ) {
                        AppDestination.entries.forEach { dest ->
                            val selected = currentDestination == dest
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentDestination = dest },
                                modifier = Modifier.testTag("nav_${dest.route}"),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        AppDestination.entries.forEach { dest ->
                            val selected = currentDestination == dest
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentDestination = dest },
                                modifier = Modifier.testTag("rail_${dest.route}"),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (currentDestination) {
                        AppDestination.RETICLE -> ReticleScreen(
                            settings = settings,
                            isOverlayRunning = isOverlayRunning,
                            backdrop = backdrop,
                            permissions = permissions,
                            onBackdropSelected = viewModel::setBackdrop,
                            onStartOverlay = onStartOverlay,
                            onStopOverlay = onStopOverlay,
                            onRequestOverlayPermission = onRequestOverlayPermission,
                            onRequestNotificationPermission = onRequestNotificationPermission,
                            onColorSelected = viewModel::updateColor,
                            onStyleSelected = viewModel::updateStyle,
                            onArmLengthChange = viewModel::updateArmLength,
                            onGapChange = viewModel::updateGap,
                            onOverlaySizeChange = viewModel::updateOverlaySize,
                            onStrokeWidthChange = viewModel::updateStrokeWidth,
                            onDotRadiusChange = viewModel::updateDotRadius,
                            onOpacityChange = viewModel::updateOpacity,
                            onToggleCenterDot = viewModel::toggleCenterDot,
                            onToggleOutline = viewModel::toggleOutline,
                            onNudgeOffset = viewModel::nudgeOffset,
                            onCenterOffset = viewModel::centerOffset,
                            onResetDefault = {
                                viewModel.resetToDefault()
                                scope.launch {
                                    snackbarHostState.showSnackbar("Reset to default reticle")
                                }
                            }
                        )

                        AppDestination.PRESETS -> PresetsScreen(
                            currentSettings = settings,
                            activePresetId = activePresetId,
                            customPresets = customPresets,
                            builtInPresets = viewModel.builtInPresets,
                            onApplyPreset = { preset ->
                                viewModel.applyPreset(preset)
                                scope.launch {
                                    snackbarHostState.showSnackbar("Applied ${preset.name}")
                                }
                            },
                            onSaveCustomPreset = { name ->
                                val saved = viewModel.saveCustomPreset(name)
                                if (saved != null) {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Saved \"${saved.name}\"")
                                    }
                                }
                            },
                            onDeleteCustomPreset = { id ->
                                viewModel.deleteCustomPreset(id)
                                scope.launch {
                                    snackbarHostState.showSnackbar("Deleted preset")
                                }
                            }
                        )

                        AppDestination.MACRO -> MacroScreen(
                            isAccessibilityConnected = isAccessibilityConnected,
                            macroState = macroState,
                            onOpenAccessibilitySettings = onOpenAccessibilitySettings,
                            onTapDurationChange = viewModel::updateTapDuration,
                            onRepeatCountChange = viewModel::updateRepeatCount,
                            onIntervalMsChange = viewModel::updateIntervalMs,
                            onTargetHit = viewModel::recordTargetHit,
                            onRecordDispatch = viewModel::recordDispatch,
                            onBurstRunningChange = viewModel::setBurstRunning,
                            onResetCounters = viewModel::resetMacroCounters
                        )
                    }
                }
            }
        }
    }
}
