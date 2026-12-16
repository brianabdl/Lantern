package com.lantern.android.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.lantern.android.R

// Bundled: some devices remap the system monospace to a proportional font.
private val Mono = FontFamily(Font(R.font.dejavu_sans_mono))

private fun TextStyle.mono() = copy(fontFamily = Mono, letterSpacing = TextStyle.Default.letterSpacing)

// Terminal look: every style is monospace.
private val Base = Typography()
val Typography = Typography(
    displayLarge = Base.displayLarge.mono(),
    displayMedium = Base.displayMedium.mono(),
    displaySmall = Base.displaySmall.mono(),
    headlineLarge = Base.headlineLarge.mono(),
    headlineMedium = Base.headlineMedium.mono(),
    headlineSmall = Base.headlineSmall.mono(),
    titleLarge = Base.titleLarge.mono(),
    titleMedium = Base.titleMedium.mono(),
    titleSmall = Base.titleSmall.mono(),
    bodyLarge = Base.bodyLarge.mono(),
    bodyMedium = Base.bodyMedium.mono(),
    bodySmall = Base.bodySmall.mono(),
    labelLarge = Base.labelLarge.mono(),
    labelMedium = Base.labelMedium.mono(),
    labelSmall = Base.labelSmall.mono(),
)
