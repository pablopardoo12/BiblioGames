package com.bibliogames.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val materialType = Typography()

val Typography = Typography(
    headlineLarge = materialType.headlineLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.6).sp),
    headlineMedium = materialType.headlineMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp),
    titleLarge = materialType.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium = materialType.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    bodyLarge = materialType.bodyLarge.copy(letterSpacing = 0.2.sp),
)
