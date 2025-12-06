package com.radiumix.colorpicker

import android.graphics.Color
import kotlin.math.max
import kotlin.math.min

object ColorUtils {

    /**
     * Convert RGB to HEX
     */
    fun rgbToHex(red: Int, green: Int, blue: Int): String {
        return String.format("#%02X%02X%02X", red, green, blue)
    }

    /**
     * Convert RGB to HSL
     */
    fun rgbToHsl(red: Int, green: Int, blue: Int): Triple<Int, Int, Int> {
        val r = red / 255.0f
        val g = green / 255.0f
        val b = blue / 255.0f

        val max = max(r, max(g, b))
        val min = min(r, min(g, b))
        val delta = max - min

        var h = 0f
        val s: Float
        val l = (max + min) / 2

        if (delta == 0f) {
            h = 0f
            s = 0f
        } else {
            s = if (l < 0.5f) {
                delta / (max + min)
            } else {
                delta / (2.0f - max - min)
            }

            when (max) {
                r -> h = ((g - b) / delta + (if (g < b) 6 else 0)) / 6
                g -> h = ((b - r) / delta + 2) / 6
                b -> h = ((r - g) / delta + 4) / 6
            }
        }

        return Triple(
            (h * 360).toInt(),
            (s * 100).toInt(),
            (l * 100).toInt()
        )
    }

    //HSV conversion
    fun rgbToHsv(red: Int, green: Int, blue: Int): Triple<Int, Int, Int> {
        val hsv = FloatArray(3)
        Color.RGBToHSV(red, green, blue, hsv)

        return Triple(
            hsv[0].toInt(),           // Hue (0-360)
            (hsv[1] * 100).toInt(),   // Saturation (0-100)
            (hsv[2] * 100).toInt()    // Value (0-100)
        )
    }

    /**
     * Format HSL as string
     */
    fun formatHsl(hsl: Triple<Int, Int, Int>): String {
        return "hsl(${hsl.first}, ${hsl.second}%, ${hsl.third}%)"
    }

    //HSV formatter
    fun formatHsv(hsv: Triple<Int, Int, Int>): String {
        return "hsv(${hsv.first}, ${hsv.second}%, ${hsv.third}%)"
    }

    /**
     * Format RGB as string
     */
    fun formatRgb(red: Int, green: Int, blue: Int): String {
        return "rgb($red, $green, $blue)"
    }

    // Create complete ColorInfo object
    fun createColorInfo(color: Int): ColorInfo {
        val red = Color.red(color)
        val green = Color.green(color)
        val blue = Color.blue(color)

        return ColorInfo(
            color = color,
            hex = rgbToHex(red, green, blue),
            rgb = formatRgb(red, green, blue),
            hsl = formatHsl(rgbToHsl(red, green, blue)),
            hsv = formatHsv(rgbToHsv(red, green, blue))
        )
    }
}
