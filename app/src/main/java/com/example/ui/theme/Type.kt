package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.R

/** Lexend for Latin and Noto Sans Ethiopic for Fidel, merged so mixed lines share one weight and height. */
val HornSans = FontFamily(Font(R.font.horn_regular, FontWeight.Normal), Font(R.font.horn_bold, FontWeight.Bold))

val Typography = Typography().run {
    copy(
        displaySmall = displaySmall.copy(fontFamily = HornSans, fontWeight = FontWeight.Bold),
        headlineLarge = headlineLarge.copy(fontFamily = HornSans, fontWeight = FontWeight.Bold),
        headlineMedium = headlineMedium.copy(fontFamily = HornSans, fontWeight = FontWeight.Bold),
        headlineSmall = headlineSmall.copy(fontFamily = HornSans, fontWeight = FontWeight.Bold),
        titleLarge = titleLarge.copy(fontFamily = HornSans, fontWeight = FontWeight.Bold),
        titleMedium = titleMedium.copy(fontFamily = HornSans, fontWeight = FontWeight.Bold),
        titleSmall = titleSmall.copy(fontFamily = HornSans, fontWeight = FontWeight.Bold),
        bodyLarge = bodyLarge.copy(fontFamily = HornSans),
        bodyMedium = bodyMedium.copy(fontFamily = HornSans),
        bodySmall = bodySmall.copy(fontFamily = HornSans),
        labelLarge = labelLarge.copy(fontFamily = HornSans, fontWeight = FontWeight.Bold),
        labelMedium = labelMedium.copy(fontFamily = HornSans),
        labelSmall = labelSmall.copy(fontFamily = HornSans)
    )
}
