package com.quillwrite.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

val RedraftTypography = Typography(
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp
    )
)

fun scaledTypography(factor: Float): Typography {
    fun TextStyle.scaled(): TextStyle {
        val size = scaleUnit(fontSize, factor)
        val height = if (lineHeight == TextUnit.Unspecified) lineHeight else scaleUnit(lineHeight, factor)
        return copy(fontSize = size, lineHeight = height)
    }
    return RedraftTypography.copy(
        headlineSmall = RedraftTypography.headlineSmall.scaled(),
        titleLarge = RedraftTypography.titleLarge.scaled(),
        titleMedium = RedraftTypography.titleMedium.scaled(),
        bodyLarge = RedraftTypography.bodyLarge.scaled(),
        bodyMedium = RedraftTypography.bodyMedium.scaled(),
        labelLarge = RedraftTypography.labelLarge.scaled()
    )
}

private fun scaleUnit(unit: TextUnit, factor: Float): TextUnit {
    return (unit.value * factor).sp
}
