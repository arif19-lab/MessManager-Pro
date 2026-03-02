package com.example.myfirstapp.ui.theme

import androidx.compose.ui.graphics.Color

object DashboardColors {
    // Light Theme Colors
    val lightThemeColors = listOf(
        Pair(Color(0xFF81D4FA), Color(0xFF03A9F4)), // Light Blue
        Pair(Color(0xFFC5E1A5), Color(0xFF8BC34A)), // Light Green
        Pair(Color(0xFFFFF59D), Color(0xFFFFEB3B)), // Yellow
        Pair(Color(0xFFF48FB1), Color(0xFFE91E63)), // Pink
        Pair(Color(0xFFCE93D8), Color(0xFF9C27B0)), // Purple
        Pair(Color(0xFFB2DFDB), Color(0xFF009688)), // Teal
        Pair(Color(0xFFFFCC80), Color(0xFFFF9800)), // Orange
        Pair(Color(0xFFBCAAA4), Color(0xFF795548)), // Brown
    )

    // Dark Theme Colors
    val darkThemeColors = listOf(
        Pair(Color(0xFF0277BD), Color(0xFF01579B)), // Dark Blue
        Pair(Color(0xFF558B2F), Color(0xFF33691E)), // Dark Green
        Pair(Color(0xFFF9A825), Color(0xFFF57F17)), // Dark Yellow
        Pair(Color(0xFFC2185B), Color(0xFF880E4F)), // Dark Pink
        Pair(Color(0xFF6A1B9A), Color(0xFF4A148C)), // Dark Purple
        Pair(Color(0xFF00695C), Color(0xFF004D40)), // Dark Teal
        Pair(Color(0xFFE65100), Color(0xFFBF360C)), // Dark Orange
        Pair(Color(0xFF5D4037), Color(0xFF3E2723)), // Dark Brown
    )

    fun getGradient(index: Int, isDarkTheme: Boolean): List<Color> {
        val colors = if (isDarkTheme) darkThemeColors else lightThemeColors
        val colorPair = colors[index % colors.size]
        return listOf(colorPair.first, colorPair.second)
    }
}
