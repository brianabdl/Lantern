package com.lantern.android.ui.theme

/**
 * Terminal palette as plain ARGB ints, so the SystemUI lock screen (plain Views, no Compose)
 * and the Compose theme share one source.
 */
object Palette {
    const val BLACK = 0xFF000000.toInt()
    const val WHITE = 0xFFFFFFFF.toInt()
    const val DIM = 0xFF6E6E6E.toInt()
    const val BORDER = 0xFF9E9E9E.toInt()
    const val TEAL = 0xFF5FAFAF.toInt()
    const val YELLOW = 0xFFD7AF5F.toInt()
    const val GREEN = 0xFF87AF5F.toInt()
}
