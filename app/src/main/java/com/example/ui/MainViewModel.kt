package com.example.ui

import android.app.Application
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuiltInPresets
import com.example.CrosshairPreset
import com.example.CrosshairSettings
import com.example.CrosshairSettingsRepository
import com.example.CrosshairStyle
import com.example.MacroAccessibilityService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

enum class PreviewBackdrop(val label: String) {
    DARK("Dark"),
    DAY("Daylight"),
    DESERT("Sand")
}

data class PermissionStatus(
    val canDrawOverlays: Boolean = false,
    val hasNotificationPermission: Boolean = true,
    val isAccessibilityEnabled: Boolean = false
)

data class MacroUiState(
    val tapDurationMs: Long = 40L,
    val repeatCount: Int = 1,
    val intervalMs: Long = 160L,
    val dispatchedCount: Int = 0,
    val hitCount: Int = 0,
    val lastStatus: String = "Ready",
    val isRunningBurst: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CrosshairSettingsRepository.getInstance(application)

    val settings: StateFlow<CrosshairSettings> = repository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), repository.settings.value)

    val customPresets: StateFlow<List<CrosshairPreset>> = repository.customPresets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), repository.customPresets.value)

    val isOverlayRunning: StateFlow<Boolean> = repository.isOverlayRunning
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), repository.isOverlayRunning.value)

    val isAccessibilityConnected: StateFlow<Boolean> = MacroAccessibilityService.isConnected
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MacroAccessibilityService.isConnected.value)

    val builtInPresets: List<CrosshairPreset> = BuiltInPresets.list

    private val _previewBackdrop = MutableStateFlow(PreviewBackdrop.DARK)
    val previewBackdrop: StateFlow<PreviewBackdrop> = _previewBackdrop.asStateFlow()

    private val _permissions = MutableStateFlow(PermissionStatus())
    val permissions: StateFlow<PermissionStatus> = _permissions.asStateFlow()

    private val _macroState = MutableStateFlow(MacroUiState())
    val macroState: StateFlow<MacroUiState> = _macroState.asStateFlow()

    private val _activePresetId = MutableStateFlow<String?>(null)
    val activePresetId: StateFlow<String?> = _activePresetId.asStateFlow()

    init {
        refreshPermissions()
    }

    fun refreshPermissions() {
        val ctx = getApplication<Application>()
        val overlayGranted = Settings.canDrawOverlays(ctx)
        val notifGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                ctx,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        val accessibilityActive = MacroAccessibilityService.instance != null
        _permissions.value = PermissionStatus(
            canDrawOverlays = overlayGranted,
            hasNotificationPermission = notifGranted,
            isAccessibilityEnabled = accessibilityActive
        )
    }

    fun setBackdrop(backdrop: PreviewBackdrop) {
        _previewBackdrop.value = backdrop
    }

    fun updateColor(hex: String) {
        _activePresetId.value = null
        repository.updateColor(hex)
    }

    fun updateStyle(style: CrosshairStyle) {
        _activePresetId.value = null
        repository.updateSettings { it.copy(style = style) }
    }

    fun updateArmLength(armPx: Float) {
        _activePresetId.value = null
        repository.updateSettings { it.copy(armLengthPx = armPx.coerceIn(6f, 64f)) }
    }

    fun updateGap(gapPx: Float) {
        _activePresetId.value = null
        repository.updateSettings { it.copy(gapPx = gapPx.coerceIn(0f, 32f)) }
    }

    fun updateOverlaySize(sizeDp: Int) {
        _activePresetId.value = null
        repository.updateSettings { it.copy(overlaySizeDp = sizeDp.coerceIn(72, 220)) }
    }

    fun updateStrokeWidth(widthPx: Float) {
        _activePresetId.value = null
        repository.updateSettings { it.copy(strokeWidthPx = widthPx.coerceIn(1.5f, 8f)) }
    }

    fun updateDotRadius(radiusPx: Float) {
        _activePresetId.value = null
        repository.updateSettings { it.copy(dotRadiusPx = radiusPx.coerceIn(1.5f, 12f)) }
    }

    fun updateOpacity(opacity: Float) {
        _activePresetId.value = null
        repository.updateSettings { it.copy(opacity = opacity.coerceIn(0.25f, 1f)) }
    }

    fun toggleCenterDot(enabled: Boolean) {
        _activePresetId.value = null
        repository.updateSettings { it.copy(showCenterDot = enabled) }
    }

    fun toggleOutline(enabled: Boolean) {
        _activePresetId.value = null
        repository.updateSettings { it.copy(showOutline = enabled) }
    }

    fun nudgeOffset(dx: Int, dy: Int) {
        repository.updateSettings {
            it.copy(
                offsetXDp = (it.offsetXDp + dx).coerceIn(-120, 120),
                offsetYDp = (it.offsetYDp + dy).coerceIn(-120, 120)
            )
        }
    }

    fun centerOffset() {
        repository.updateSettings { it.copy(offsetXDp = 0, offsetYDp = 0) }
    }

    fun applyPreset(preset: CrosshairPreset) {
        _activePresetId.value = preset.id
        repository.applyPreset(preset.settings)
    }

    fun saveCustomPreset(name: String): CrosshairPreset? {
        val saved = repository.saveCustomPreset(name)
        if (saved != null) {
            _activePresetId.value = saved.id
        }
        return saved
    }

    fun deleteCustomPreset(id: String) {
        if (_activePresetId.value == id) _activePresetId.value = null
        repository.deleteCustomPreset(id)
    }

    fun resetToDefault() {
        _activePresetId.value = null
        repository.resetToDefault()
    }

    fun updateTapDuration(durationMs: Long) {
        _macroState.update { it.copy(tapDurationMs = durationMs.coerceIn(15L, 250L)) }
    }

    fun updateRepeatCount(count: Int) {
        _macroState.update { it.copy(repeatCount = count.coerceIn(1, 5)) }
    }

    fun updateIntervalMs(intervalMs: Long) {
        _macroState.update { it.copy(intervalMs = intervalMs.coerceIn(80L, 600L)) }
    }

    fun recordTargetHit() {
        _macroState.update { it.copy(hitCount = it.hitCount + 1) }
    }

    fun recordDispatch(status: String, increment: Boolean = true) {
        _macroState.update {
            it.copy(
                dispatchedCount = if (increment) it.dispatchedCount + 1 else it.dispatchedCount,
                lastStatus = status
            )
        }
    }

    fun setBurstRunning(running: Boolean) {
        _macroState.update { it.copy(isRunningBurst = running) }
    }

    fun resetMacroCounters() {
        _macroState.update {
            it.copy(dispatchedCount = 0, hitCount = 0, lastStatus = "Counters cleared")
        }
    }
}
