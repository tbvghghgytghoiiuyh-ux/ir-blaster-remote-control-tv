package com.irblaster.remote.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val NeonBlue = Color(0xFF00E5FF)
val NeonGreen = Color(0xFF39FF88)
val NeonRed = Color(0xFFFF3D6E)
val GlassFill = Color(0x14FFFFFF)
val TextDim = Color(0xFF8FA3B8)

fun Modifier.glass(radius: Dp = 22.dp, glow: Color = NeonBlue, strength: Float = 0.45f): Modifier =
    this.background(
        Brush.verticalGradient(listOf(Color(0x22FFFFFF), Color(0x08FFFFFF))),
        RoundedCornerShape(radius)
    ).border(
        1.dp,
        Brush.linearGradient(listOf(glow.copy(alpha = strength), NeonGreen.copy(alpha = strength * 0.6f), Color(0x22FFFFFF))),
        RoundedCornerShape(radius)
    )
