package com.example

enum class CrosshairStyle(val id: String, val label: String) {
    CROSS("cross", "Classic"),
    T_SHAPE("t_shape", "T-Shape"),
    CIRCLE_DOT("circle_dot", "Circle"),
    DIAGONAL_X("diagonal_x", "X-Mark"),
    DOT("dot", "Dot");

    companion object {
        fun fromId(id: String?): CrosshairStyle =
            entries.firstOrNull { it.id == id } ?: CROSS
    }
}

data class CrosshairSettings(
    val colorHex: String = "#00FF88",
    val armLengthPx: Float = 24f,
    val gapPx: Float = 8f,
    val overlaySizeDp: Int = 120,
    val strokeWidthPx: Float = 3f,
    val dotRadiusPx: Float = 3.5f,
    val showCenterDot: Boolean = true,
    val showOutline: Boolean = true,
    val opacity: Float = 1f,
    val offsetXDp: Int = 0,
    val offsetYDp: Int = 0,
    val style: CrosshairStyle = CrosshairStyle.CROSS
)

data class CrosshairPreset(
    val id: String,
    val name: String,
    val subtitle: String,
    val settings: CrosshairSettings,
    val isBuiltIn: Boolean = false
)

object BuiltInPresets {
    val list: List<CrosshairPreset> = listOf(
        CrosshairPreset(
            id = "builtin_mint_classic",
            name = "Mint Classic",
            subtitle = "Balanced 4-arm precision",
            settings = CrosshairSettings(
                colorHex = "#00FF88",
                armLengthPx = 24f,
                gapPx = 8f,
                overlaySizeDp = 120,
                strokeWidthPx = 3f,
                dotRadiusPx = 3.5f,
                showCenterDot = true,
                showOutline = true,
                opacity = 1f,
                style = CrosshairStyle.CROSS
            ),
            isBuiltIn = true
        ),
        CrosshairPreset(
            id = "builtin_cyan_arena",
            name = "Cyan Arena",
            subtitle = "Compact ring with micro dot",
            settings = CrosshairSettings(
                colorHex = "#00E5FF",
                armLengthPx = 22f,
                gapPx = 12f,
                overlaySizeDp = 120,
                strokeWidthPx = 2.8f,
                dotRadiusPx = 3f,
                showCenterDot = true,
                showOutline = true,
                opacity = 0.95f,
                style = CrosshairStyle.CIRCLE_DOT
            ),
            isBuiltIn = true
        ),
        CrosshairPreset(
            id = "builtin_crimson_dot",
            name = "Crimson Pin",
            subtitle = "Zero-clutter high-contrast dot",
            settings = CrosshairSettings(
                colorHex = "#FF3B30",
                armLengthPx = 14f,
                gapPx = 4f,
                overlaySizeDp = 96,
                strokeWidthPx = 3f,
                dotRadiusPx = 6f,
                showCenterDot = true,
                showOutline = true,
                opacity = 1f,
                style = CrosshairStyle.DOT
            ),
            isBuiltIn = true
        ),
        CrosshairPreset(
            id = "builtin_amber_t",
            name = "Amber T-Bar",
            subtitle = "Clear upper sightline",
            settings = CrosshairSettings(
                colorHex = "#FFCC00",
                armLengthPx = 28f,
                gapPx = 9f,
                overlaySizeDp = 132,
                strokeWidthPx = 3.5f,
                dotRadiusPx = 3f,
                showCenterDot = true,
                showOutline = true,
                opacity = 0.95f,
                style = CrosshairStyle.T_SHAPE
            ),
            isBuiltIn = true
        ),
        CrosshairPreset(
            id = "builtin_white_x",
            name = "Ghost X",
            subtitle = "Diagonal reticle for bright maps",
            settings = CrosshairSettings(
                colorHex = "#FFFFFF",
                armLengthPx = 20f,
                gapPx = 7f,
                overlaySizeDp = 112,
                strokeWidthPx = 3f,
                dotRadiusPx = 2.5f,
                showCenterDot = true,
                showOutline = true,
                opacity = 0.88f,
                style = CrosshairStyle.DIAGONAL_X
            ),
            isBuiltIn = true
        ),
        CrosshairPreset(
            id = "builtin_magenta_tight",
            name = "Pulse Micro",
            subtitle = "Tight neon cross for fast tracking",
            settings = CrosshairSettings(
                colorHex = "#FF4FD8",
                armLengthPx = 16f,
                gapPx = 5f,
                overlaySizeDp = 104,
                strokeWidthPx = 4f,
                dotRadiusPx = 2f,
                showCenterDot = false,
                showOutline = true,
                opacity = 1f,
                style = CrosshairStyle.CROSS
            ),
            isBuiltIn = true
        )
    )
}
