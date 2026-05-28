package com.oshikatsu.app.ui.common

import androidx.compose.ui.graphics.Color

fun Long.toComposeColor(): Color = Color(this)

val DEFAULT_THEME_COLORS = listOf(
    0xFFE91E63L, 0xFF9C27B0L, 0xFF3F51B5L, 0xFF2196F3L, 0xFF009688L,
    0xFF4CAF50L, 0xFFFF9800L, 0xFFFF5722L, 0xFF795548L, 0xFF607D8BL,
)
