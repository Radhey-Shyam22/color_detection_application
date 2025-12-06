package com.radiumix.colorpicker

data class ColorInfo(
    val color: Int,
    val hex: String,
    val rgb: String,
    val hsl: String,
    val hsv: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class PaletteColor(
    val name: String,
    val color: Int,
    val hex: String
)

data class ColorPalette(
    val colors: List<ColorInfo>,
    val timestamp: Long = System.currentTimeMillis()
)
