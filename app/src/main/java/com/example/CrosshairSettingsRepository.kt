package com.example

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class CrosshairSettingsRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadFromPrefs())
    val settings: StateFlow<CrosshairSettings> = _settings.asStateFlow()

    private val _customPresets = MutableStateFlow(loadCustomPresets())
    val customPresets: StateFlow<List<CrosshairPreset>> = _customPresets.asStateFlow()

    private val _isOverlayRunning = MutableStateFlow(false)
    val isOverlayRunning: StateFlow<Boolean> = _isOverlayRunning.asStateFlow()

    private fun loadFromPrefs(): CrosshairSettings = CrosshairSettings(
        colorHex = prefs.getString(KEY_COLOR, "#00FF88") ?: "#00FF88",
        armLengthPx = prefs.getFloat(KEY_ARM_LENGTH, 24f),
        gapPx = prefs.getFloat(KEY_GAP, 8f),
        overlaySizeDp = prefs.getInt(KEY_SIZE_DP, 120),
        strokeWidthPx = prefs.getFloat(KEY_STROKE_WIDTH, 3f),
        dotRadiusPx = prefs.getFloat(KEY_DOT_RADIUS, 3.5f),
        showCenterDot = prefs.getBoolean(KEY_SHOW_DOT, true),
        showOutline = prefs.getBoolean(KEY_SHOW_OUTLINE, true),
        opacity = prefs.getFloat(KEY_OPACITY, 1f),
        offsetXDp = prefs.getInt(KEY_OFFSET_X, 0),
        offsetYDp = prefs.getInt(KEY_OFFSET_Y, 0),
        style = CrosshairStyle.fromId(prefs.getString(KEY_STYLE, CrosshairStyle.CROSS.id))
    )

    private fun persistSettings(s: CrosshairSettings) {
        prefs.edit()
            .putString(KEY_COLOR, s.colorHex)
            .putFloat(KEY_ARM_LENGTH, s.armLengthPx)
            .putFloat(KEY_GAP, s.gapPx)
            .putInt(KEY_SIZE_DP, s.overlaySizeDp)
            .putFloat(KEY_STROKE_WIDTH, s.strokeWidthPx)
            .putFloat(KEY_DOT_RADIUS, s.dotRadiusPx)
            .putBoolean(KEY_SHOW_DOT, s.showCenterDot)
            .putBoolean(KEY_SHOW_OUTLINE, s.showOutline)
            .putFloat(KEY_OPACITY, s.opacity)
            .putInt(KEY_OFFSET_X, s.offsetXDp)
            .putInt(KEY_OFFSET_Y, s.offsetYDp)
            .putString(KEY_STYLE, s.style.id)
            .apply()
        _settings.value = s
    }

    fun updateSettings(transform: (CrosshairSettings) -> CrosshairSettings) {
        persistSettings(transform(_settings.value))
    }

    fun updateColor(colorHex: String) {
        updateSettings { it.copy(colorHex = colorHex) }
    }

    fun updateDimensions(armLengthPx: Float, gapPx: Float, overlaySizeDp: Int) {
        updateSettings {
            it.copy(
                armLengthPx = armLengthPx.coerceIn(6f, 64f),
                gapPx = gapPx.coerceIn(0f, 32f),
                overlaySizeDp = overlaySizeDp.coerceIn(72, 220)
            )
        }
    }

    fun applyPreset(settings: CrosshairSettings) {
        persistSettings(settings)
    }

    fun resetToDefault() {
        persistSettings(CrosshairSettings())
    }

    fun setOverlayRunning(running: Boolean) {
        _isOverlayRunning.value = running
    }

    fun saveCustomPreset(name: String): CrosshairPreset? {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return null
        val current = _settings.value
        val preset = CrosshairPreset(
            id = "custom_${UUID.randomUUID()}",
            name = trimmed.take(28),
            subtitle = "${current.style.label} • ${current.armLengthPx.toInt()}px arm",
            settings = current,
            isBuiltIn = false
        )
        val updated = listOf(preset) + _customPresets.value
        _customPresets.value = updated
        persistCustomPresets(updated)
        return preset
    }

    fun deleteCustomPreset(id: String) {
        val updated = _customPresets.value.filterNot { it.id == id }
        _customPresets.value = updated
        persistCustomPresets(updated)
    }

    private fun loadCustomPresets(): List<CrosshairPreset> {
        val raw = prefs.getString(KEY_CUSTOM_PRESETS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val s = obj.getJSONObject("settings")
                    add(
                        CrosshairPreset(
                            id = obj.getString("id"),
                            name = obj.getString("name"),
                            subtitle = obj.optString("subtitle", "Saved reticle"),
                            isBuiltIn = false,
                            settings = CrosshairSettings(
                                colorHex = s.optString("colorHex", "#00FF88"),
                                armLengthPx = s.optDouble("armLengthPx", 24.0).toFloat(),
                                gapPx = s.optDouble("gapPx", 8.0).toFloat(),
                                overlaySizeDp = s.optInt("overlaySizeDp", 120),
                                strokeWidthPx = s.optDouble("strokeWidthPx", 3.0).toFloat(),
                                dotRadiusPx = s.optDouble("dotRadiusPx", 3.5).toFloat(),
                                showCenterDot = s.optBoolean("showCenterDot", true),
                                showOutline = s.optBoolean("showOutline", true),
                                opacity = s.optDouble("opacity", 1.0).toFloat(),
                                offsetXDp = s.optInt("offsetXDp", 0),
                                offsetYDp = s.optInt("offsetYDp", 0),
                                style = CrosshairStyle.fromId(s.optString("style", CrosshairStyle.CROSS.id))
                            )
                        )
                    )
                }
            }
        }.getOrElse { emptyList() }
    }

    private fun persistCustomPresets(presets: List<CrosshairPreset>) {
        val array = JSONArray()
        presets.forEach { preset ->
            val s = preset.settings
            val settingsObj = JSONObject()
                .put("colorHex", s.colorHex)
                .put("armLengthPx", s.armLengthPx.toDouble())
                .put("gapPx", s.gapPx.toDouble())
                .put("overlaySizeDp", s.overlaySizeDp)
                .put("strokeWidthPx", s.strokeWidthPx.toDouble())
                .put("dotRadiusPx", s.dotRadiusPx.toDouble())
                .put("showCenterDot", s.showCenterDot)
                .put("showOutline", s.showOutline)
                .put("opacity", s.opacity.toDouble())
                .put("offsetXDp", s.offsetXDp)
                .put("offsetYDp", s.offsetYDp)
                .put("style", s.style.id)
            array.put(
                JSONObject()
                    .put("id", preset.id)
                    .put("name", preset.name)
                    .put("subtitle", preset.subtitle)
                    .put("settings", settingsObj)
            )
        }
        prefs.edit().putString(KEY_CUSTOM_PRESETS, array.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "crosshair_prefs"
        private const val KEY_COLOR = "color_hex"
        private const val KEY_ARM_LENGTH = "arm_length_px"
        private const val KEY_GAP = "gap_px"
        private const val KEY_SIZE_DP = "size_dp"
        private const val KEY_STROKE_WIDTH = "stroke_width_px"
        private const val KEY_DOT_RADIUS = "dot_radius_px"
        private const val KEY_SHOW_DOT = "show_center_dot"
        private const val KEY_SHOW_OUTLINE = "show_outline"
        private const val KEY_OPACITY = "opacity"
        private const val KEY_OFFSET_X = "offset_x_dp"
        private const val KEY_OFFSET_Y = "offset_y_dp"
        private const val KEY_STYLE = "crosshair_style"
        private const val KEY_CUSTOM_PRESETS = "custom_presets_json"

        @Volatile
        private var instance: CrosshairSettingsRepository? = null

        fun getInstance(context: Context): CrosshairSettingsRepository =
            instance ?: synchronized(this) {
                instance ?: CrosshairSettingsRepository(context).also { instance = it }
            }
    }
}
