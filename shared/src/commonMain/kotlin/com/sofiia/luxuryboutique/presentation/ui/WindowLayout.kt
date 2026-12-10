package com.sofiia.luxuryboutique.presentation.ui

import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.window.core.layout.WindowSizeClass

/**
 * Тип розмітки залежно від розміру вікна (WindowSizeClass).
 *
 *  - COMPACT  — телефон у портретній орієнтації (ширина < 600 dp): одна колонка;
 *  - MEDIUM   — планшет у портреті, розкладний телефон (600–840 dp): одна колонка, ширший контент;
 *  - EXPANDED — планшет у ландшафті, комп'ютер, браузер (≥ 840 dp): дві панелі поруч.
 *
 * Окремо враховуємо низьке вікно (телефон у ландшафті, висота < 480 dp):
 * вертикально все не вміщується, тому теж розкладаємо на дві панелі.
 */
enum class WindowLayout {
    COMPACT,
    MEDIUM,
    EXPANDED,
}

@Composable
fun currentWindowLayout(): WindowLayout {
    val windowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass
    return when {
        windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND) -> WindowLayout.EXPANDED
        windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) -> WindowLayout.MEDIUM
        else -> WindowLayout.COMPACT
    }
}

/** Низьке вікно — наприклад, телефон у ландшафтній орієнтації. */
@Composable
fun isCompactHeight(): Boolean {
    val windowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass
    return !windowSizeClass.isHeightAtLeastBreakpoint(WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND)
}

/** Чи розкладати екран на дві панелі поруч. */
@Composable
fun isTwoPaneLayout(): Boolean {
    return currentWindowLayout() == WindowLayout.EXPANDED || isCompactHeight()
}
